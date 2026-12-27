#!/usr/bin/env bash
# Release build on the Raspberry Pi (build hub, release/pi/hub.sh in MoritzErmer/Custom-Launcher).
# The hub runs this script for every new commit on the default branch, in a working copy of exactly that commit.
# Same steps as .github/workflows/release.yml (which now only runs by hand): lessons of all subjects, tests,
# signed release APK, certificate check, haeppchen.json with a pointer to the APK, GitHub release "vX.Y.N".
#
# Signing key (not in this public repository): ~/.glas-build/keys/vhdl-release.jks, password in
# ~/.glas-build/keys/vhdl-release.pass (one line, chmod 600). The key itself only exists as the GitHub secret
# VHDL_KEYSTORE_BASE64, so it comes to the Pi once, encrypted for this Pi only:
#   1. Without a key, this script creates a key pair (~/.glas-build/keys/transfer.pem, never leaves the Pi) and
#      publishes its public half as pre-release "pi-key-import" (asset pi-transfer.pub), then stops.
#   2. The workflow "Signaturschluessel an den Pi" (.github/workflows/key-to-pi.yml, started by hand) encrypts
#      keystore and password with that public key and attaches vhdl-release.enc to the same release.
#   3. The next run here decrypts it, stores the key and deletes the release again.
#      The hub gives up on a commit after three failed attempts. If the key arrives later than that, start the next
#      run with `~/.glas-build/hub/hub.sh --force VHDL_lernen` on the Pi or with a new commit (not only .md or docs/).
# The certificate check further below makes sure it is the right key.
set -euo pipefail
# shellcheck source=/dev/null
. "$GLAS_LIB"

KEYS="$GLAS_HOME/keys"
mkdir -p "$KEYS" && chmod 700 "$KEYS"
API="/repos/$GLAS_OWNER/$GLAS_REPO"
IMPORT_TAG="pi-key-import"

import_key() {
  if [ ! -f "$KEYS/transfer.pem" ]; then
    (umask 077 && openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:4096 -out "$KEYS/transfer.pem.tmp" 2>/dev/null) \
      && mv -f "$KEYS/transfer.pem.tmp" "$KEYS/transfer.pem" || glas_die "Schluesselpaar fuer die Uebergabe anlegen"
  fi
  local pub="$GLAS_WORK/pi-transfer.pub" rel id enc tmp
  openssl pkey -in "$KEYS/transfer.pem" -pubout -out "$pub"
  rel="$(glas_api "$API/releases/tags/$IMPORT_TAG" 2>/dev/null || true)"
  id="$(printf '%s' "$rel" | jq -r '.id // empty' 2>/dev/null || true)"
  if [ -z "$id" ]; then
    rel="$(jq -n --arg tag "$IMPORT_TAG" --arg sha "$GLAS_SHA" \
      '{tag_name: $tag, target_commitish: $sha, name: "Pi: Signaturschluessel erwartet", prerelease: true,
        body: "Der Pi wartet auf den Release-Schluessel. Workflow \"Signaturschluessel an den Pi\" von Hand starten. Wird danach automatisch geloescht."}' \
      | glas_api "$API/releases" -X POST -H "Content-Type: application/json" --data @-)" || glas_die "Release $IMPORT_TAG anlegen"
    id="$(printf '%s' "$rel" | jq -r .id)"
  fi
  enc="$(printf '%s' "$rel" | jq -r '.assets[] | select(.name == "vhdl-release.enc") | .url' | head -1)"
  if [ -z "$enc" ]; then
    # Publish (or refresh) the public key so the workflow can encrypt for this Pi.
    local old up
    old="$(printf '%s' "$rel" | jq -r '.assets[] | select(.name == "pi-transfer.pub") | .id' | head -1)"
    [ -n "$old" ] && glas_api "$API/releases/assets/$old" -X DELETE > /dev/null 2>&1 || true
    up="$(printf '%s' "$rel" | jq -r .upload_url | sed 's/{.*}//')"
    glas_api "$up?name=pi-transfer.pub" -X POST -H "Content-Type: application/octet-stream" --data-binary @"$pub" > /dev/null \
      || glas_die "Oeffentlichen Schluessel hochladen"
    return 1
  fi
  tmp="$(mktemp -d)"
  trap 'rm -rf "$tmp"' RETURN
  curl -fsSL --retry 3 -H "Authorization: Bearer $(glas_token)" -H "Accept: application/octet-stream" "$enc" -o "$tmp/bundle.tar" \
    || glas_die "vhdl-release.enc laden"
  tar -xf "$tmp/bundle.tar" -C "$tmp" key.enc data.enc || glas_die "vhdl-release.enc ist kaputt"
  openssl pkeyutl -decrypt -inkey "$KEYS/transfer.pem" -pkeyopt rsa_padding_mode:oaep -pkeyopt rsa_oaep_md:sha256 \
    -in "$tmp/key.enc" -out "$tmp/aes.key" || glas_die "Entschluesseln (falsches Schluesselpaar?)"
  openssl enc -d -aes-256-cbc -pbkdf2 -iter 200000 -pass file:"$tmp/aes.key" -in "$tmp/data.enc" -out "$tmp/data.tar" \
    || glas_die "Entschluesseln der Daten"
  mkdir -p "$tmp/out" && tar -xf "$tmp/data.tar" -C "$tmp/out" vhdl-release.jks vhdl-release.pass || glas_die "Inhalt unvollstaendig"
  chmod 600 "$tmp/out/"*
  glas_write "$KEYS/vhdl-release.pass" < "$tmp/out/vhdl-release.pass" && chmod 600 "$KEYS/vhdl-release.pass"
  glas_write "$KEYS/vhdl-release.jks" < "$tmp/out/vhdl-release.jks" && chmod 600 "$KEYS/vhdl-release.jks"
  glas_api "$API/releases/$id" -X DELETE > /dev/null 2>&1 || true
  glas_api "$API/git/refs/tags/$IMPORT_TAG" -X DELETE > /dev/null 2>&1 || true
  glas_log "Signaturschluessel uebernommen"
}

if [ ! -s "$KEYS/vhdl-release.jks" ] || [ ! -s "$KEYS/vhdl-release.pass" ]; then
  import_key || glas_die "Signaturschluessel fehlt: Workflow \"Signaturschluessel an den Pi\" von Hand starten (Release $IMPORT_TAG)"
fi
export VHDL_KEYSTORE_FILE="$KEYS/vhdl-release.jks"
VHDL_KEYSTORE_PASSWORD="$(tr -d '\r\n' < "$KEYS/vhdl-release.pass")"
export VHDL_KEYSTORE_PASSWORD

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

glas_gradle . -- --no-daemon :app:testDebugUnitTest :app:assembleRelease "-PversionName=$V" "-PversionCode=$CODE"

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
