#!/usr/bin/env bash
# Release build on the Raspberry Pi (build hub, release/pi/hub.sh in MoritzErmer/Custom-Launcher).
# The hub runs this script for every new commit on the default branch, in a working copy of exactly that commit.
# Same steps as .github/workflows/release.yml (which now only runs by hand): lessons of all subjects, tests,
# signed release APK, certificate check, haeppchen.json with a pointer to the APK, GitHub release "vX.Y.N".
#
# Signing key (not in this public repository; it lies on the Pi). Looked for, in this order:
#   $VHDL_KEYSTORE_FILE, ~/.glas-build/keys/vhdl-release.jks, then any *vhdl*/*lern*/*haeppchen* .jks/.keystore
#   below ~/.glas-build and ~ (depth 4). Password: $VHDL_KEYSTORE_PASSWORD, or a file next to the key named
#   <key>.pass, vhdl-release.pass or keystore.pass (one line). The certificate check below makes sure it is the
#   right key, so a wrong guess fails loudly instead of publishing an APK that cannot update the app.
set -euo pipefail
# shellcheck source=/dev/null
. "$GLAS_LIB"

find_key() {
  local f
  for f in "${VHDL_KEYSTORE_FILE:-}" "$GLAS_HOME/keys/vhdl-release.jks"; do
    [ -n "$f" ] && [ -f "$f" ] && { echo "$f"; return 0; }
  done
  find "$GLAS_HOME" "$HOME" -maxdepth 4 -type f \( -iname '*vhdl*.jks' -o -iname '*vhdl*.keystore' -o -iname '*lern*.jks' \
    -o -iname '*lern*.keystore' -o -iname '*haeppchen*.jks' -o -iname '*haeppchen*.keystore' \) \
    -not -path '*/work/*' -not -path '*/repos/*' 2>/dev/null | head -1
}
VHDL_KEYSTORE_FILE="$(find_key)"
[ -n "$VHDL_KEYSTORE_FILE" ] || glas_die "Signaturschluessel nicht gefunden (siehe Kommentar in release/pi/build.sh)"
export VHDL_KEYSTORE_FILE
if [ -z "${VHDL_KEYSTORE_PASSWORD:-}" ]; then
  KDIR="$(dirname "$VHDL_KEYSTORE_FILE")"
  for pf in "$VHDL_KEYSTORE_FILE.pass" "${VHDL_KEYSTORE_FILE%.*}.pass" "$KDIR/vhdl-release.pass" "$KDIR/keystore.pass"; do
    [ -f "$pf" ] && { VHDL_KEYSTORE_PASSWORD="$(tr -d '\r\n' < "$pf")"; break; }
  done
fi
[ -n "${VHDL_KEYSTORE_PASSWORD:-}" ] || glas_die "Passwort zu $VHDL_KEYSTORE_FILE fehlt (Datei $VHDL_KEYSTORE_FILE.pass anlegen)"
export VHDL_KEYSTORE_PASSWORD
glas_log "Signaturschluessel: $VHDL_KEYSTORE_FILE"

glas_need java android

# Lessons of all subjects (Rechnerarchitektur lives in its own repository, default branch).
rm -rf "$GLAS_WORK/ra"
git clone --quiet --depth 1 https://github.com/MoritzErmer/Rechnerarchtektur_Lernen "$GLAS_WORK/ra"
python3 tools/build_content.py --ra "$GLAS_WORK/ra" --revision "$(date +%s)"

# Version MAJOR.MINOR.N: N continues after the highest release so far (the old workflow used its run number).
BASE="$(tr -d '[:space:]' < VERSION)"
[[ "$BASE" =~ ^[0-9]{1,2}\.[0-9]{1,2}$ ]] || glas_die "VERSION muss MAJOR.MINOR enthalten, ist '$BASE'"
LAST="$(glas_api "/repos/$GLAS_OWNER/$GLAS_REPO/releases?per_page=100" \
  | jq -r --arg b "v$BASE." '[.[].tag_name | select(startswith($b)) | ltrimstr($b) | tonumber? ] | max // 0')"
N=$((LAST + 1))
IFS=. read -r MAJ MIN <<< "$BASE"
V="$BASE.$N"
CODE=$((MAJ * 10000000 + MIN * 100000 + N))
glas_log "Version $V (Code $CODE)"

glas_gradle -- --no-daemon :app:testDebugUnitTest :app:assembleRelease "-PversionName=$V" "-PversionCode=$CODE"

# Only a release signed with the known key can be installed over the previous version.
DIST="$GLAS_WORK/dist"
rm -rf "$DIST" && mkdir -p "$DIST"
APK="$DIST/Lern-Haeppchen-$V.apk"
cp app/build/outputs/apk/release/app-release.apk "$APK"
(cd "$DIST" && sha256sum "Lern-Haeppchen-$V.apk" > "Lern-Haeppchen-$V.apk.sha256")
BT="$(ls -d "$ANDROID_HOME"/build-tools/*/ | sort -V | tail -1)"
VERIFY="$("${BT}apksigner" verify --verbose --print-certs "$APK")"
grep -q "Verified using v2 scheme (APK Signature Scheme v2): true" <<< "$VERIFY" || glas_die "APK-Signatur (v2) ungueltig"
CERT="$(grep -m1 'certificate SHA-256 digest' <<< "$VERIFY" | awk '{print $NF}')"
EXPECTED="$(tr -d '[:space:]' < .github/release-cert-sha256.txt | tr 'A-F' 'a-f')"
[ "$CERT" = "$EXPECTED" ] || glas_die "Signaturschluessel passt nicht zum hinterlegten Fingerabdruck ($CERT != $EXPECTED)"

python3 tools/stamp_content.py content/haeppchen.json "$DIST/haeppchen.json" \
  --app-code "$CODE" --app-name "$V" --app-url "https://github.com/$GLAS_OWNER/$GLAS_REPO/releases/tag/v$V"

# Release notes: commit messages (title and bullet points) since the previous release, as in the old workflow.
PREV="v$BASE.$LAST"
FROM="$(glas_tag_commit "$PREV")"
if [ -n "$FROM" ] && git cat-file -e "$FROM^{commit}" 2>/dev/null; then RANGE="$FROM..HEAD"; else RANGE="-n 20 HEAD"; fi
NOTES="$GLAS_WORK/notes.md"
{
  echo "## Neu in dieser Version"
  echo
  # shellcheck disable=SC2086
  git log --format='### %s%n%n%b' $RANGE \
    | awk '/^### Merge (branch|remote-tracking|pull request)/{skip=1; next} /^### /{skip=0} !skip' \
    | { grep -vE '^(Co-Authored-By|Claude-Session|Signed-off-by):' || true; } | sed -e 's/ \[skip ci\]//' | cat -s | head -c 30000
  echo
  [ -n "$FROM" ] && { echo "_Änderungen seit \`$PREV\`._"; echo; }
  echo "## Installation"
  echo
  echo "\`Lern-Haeppchen-$V.apk\` auf dem Handy herunterladen und öffnen (Installation aus unbekannten Quellen erlauben)."
  echo "Updates einfach darüber installieren. Neue Lern-Inhalte lädt die App selbst über WLAN (\`haeppchen.json\`)."
  echo
  echo "Prüfsumme: \`Lern-Haeppchen-$V.apk.sha256\` · Zertifikat (SHA-256): \`$CERT\`"
  echo
  echo "Gebaut auf dem Raspberry Pi · Commit: \`${GLAS_SHA:0:7}\`"
} > "$NOTES"

glas_release "v$V" "Lern-Häppchen $V" --notes "$NOTES" "$DIST"/*
