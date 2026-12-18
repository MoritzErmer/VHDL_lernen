# Lern-Häppchen – Projektregeln

Lernmaterial für die Klausur „Entwurf digitaler Systeme“ (VHDL) plus Android-App für beide Fächer
(VHDL + Rechnerarchitektur aus `MoritzErmer/Rechnerarchtektur_Lernen`). Struktur und Release-Pipeline
nach dem Muster von DesignLanguages.

- `haeppchen/`: die Lerneinheiten (Markdown, Format siehe vorhandene Dateien; Reihenfolge/Blöcke aus `README.md`).
- `am_rechner/`: VHDL-Beispiele mit Testbenches, alle mit GHDL geprüft (`./am_rechner/alle_testen.sh`).
- `content/haeppchen.json`: von `tools/build_content.py` erzeugt (alle Fächer), wird in die APK gepackt.
- `app/`: Android-App (Kotlin/Compose). Inhalte werden nativ gerendert, nie als HTML/WebView.

Konventionen: UI-Texte Deutsch, Code/Kommentare Englisch. Versionen nur in `gradle/libs.versions.toml`.
VHDL-Code im Stil des Skripts (`clk'event and clk = '1'`, `res_n`, `end entity …;`).

```bash
python3 tools/build_content.py --ra ../moritzermer/rechnerarchtektur_lernen   # Inhalte neu bauen
./gradlew :app:testDebugUnitTest -q                                           # Logik-Tests
./gradlew :app:testDebugUnitTest -Pscreenshots -q                             # Screenshots nach docs/screenshots
./gradlew :app:assembleDebug -q
./am_rechner/alle_testen.sh                                                   # VHDL-Beispiele (GHDL)
```
Nach sichtbaren Änderungen Screenshots neu erzeugen und ansehen (kein Emulator nötig).
Bei HTTP 429 von Maven Central: warten und wiederholen.

## Klausurbezug und Kurzfragen
- Jedes Häppchen nennt unter `## Klausur` die Altklausuren (Kürzel F24 = Frühjahr 2024, H20 = Herbst 2020); `build_content.py` liest die Kürzel für die Altklausuren-Übersicht der App aus.
- Gilt genauso für die RA-Häppchen im Repo Rechnerarchtektur_Lernen.
- `## Kurzfragen` enthält Karteikarten als `<details><summary>Frage (F24 A1 F2)</summary>Antwort</details>`; die Quelle in Klammern am Ende ist optional.
  Die Karten-ID hängt am Fragetext: Frage umformulieren = neue Karte (Lernstand der alten geht verloren).
- Formeln (nur Fächer in `MATH_COURSES` von `build_content.py`, derzeit `rt`): inline `$K_{w} = 1$`, als Block
  `$$\frac{K}{1 + pT}$$` (mehrzeilig: `\\` trennt Zeilen, `&` richtet Spalten aus). Syntax siehe `logic/Math.kt`
  (Indizes `_`, Exponenten `^`, `\frac`, `\sqrt`, griechische Buchstaben; Leerzeichen bleiben erhalten).
  In Tabellen `\vert` statt `|`. Code-Chips (Backticks) nur für echten Code.
- Prüfungsfragen nur sinngemäß und in eigenen Worten übernehmen, nie die Prüfungs-PDFs oder Musterlösungen ins Repo.

## Sicherheit (öffentliches Repo)
- Niemals Signaturschlüssel, Passwörter oder Tokens committen. Der Release-Schlüssel liegt nur in den
  GitHub-Secrets `VHDL_KEYSTORE_BASE64` / `VHDL_KEYSTORE_PASSWORD`; `.github/release-cert-sha256.txt` ist
  nur der öffentliche Fingerabdruck.
- Keine Vorlesungsskripte oder Prüfungs-PDFs ins Repo (Urheberrecht); nur eigene Aufgaben mit Quellenangabe.
- Die App lädt nur per HTTPS von github.com und validiert die Inhalte (`ContentParser`).

## Release-Notes
Jeder Release listet automatisch unter „Neu in dieser Version“ die Commit-Nachrichten seit dem vorigen Release
(`.github/workflows/release.yml`). Deshalb: Commit-Nachrichten auf Deutsch und für Nutzer verständlich schreiben –
kurzer Titel, darunter Stichpunkte, was neu oder anders ist. Reine Inhaltsänderungen (`haeppchen/`) veröffentlicht
`content.yml` ohne neue APK; die App lädt sie im WLAN.

## Builds und Releases: Raspberry Pi statt GitHub Actions

Gilt für alle Repositories von MoritzErmer (Stand 18.12.2026), auch für automatisierte Sitzungen
wie Claude Code:

- GitHub Actions wird nicht für Builds oder Releases genutzt, das Freikontingent ist aufgebraucht.
  Gebaut und veröffentlicht wird lokal auf Moritz' Raspberry Pi 5 (`raspi-5`), der mit einem
  Fine-grained Token Zugriff auf alle seine Repos hat.
- Eingerichtet wird der Pi mit `release/pi/setup.sh` aus `MoritzErmer/Custom-Launcher` (Daten und
  Protokolle in `~/.glas-build` auf dem Pi). Je Repo läuft dort ein systemd-Timer, der neue Commits
  baut und das Release veröffentlicht; alle Timer teilen sich die Sperre `~/.glas-build/machine.lock`.
  Derzeit baut der Pi die Android-App (Custom-Launcher, jeder Push auf `main`) und Glasdesktop
  (Windows-Desktop, jeder Merge auf den Default-Branch).
- Ist der Pi nicht erreichbar, wird stattdessen lokal auf Moritz' Windows-Laptop gebaut und
  veröffentlicht, ebenfalls ohne GitHub Actions (für Glasdesktop gibt es dafür
  `scripts/local-release-setup.ps1` und `scripts/local-release.mjs` im Repo Windows-Desktop).
- Workflows unter `.github/workflows/` starten nur mit `workflow_dispatch` (von Hand), nie mit `push`,
  `pull_request`, `schedule` oder ähnlichen Auslösern. Neue Workflows nur so anlegen.
- Grüne GitHub-Checks sind kein Merge-Kriterium mehr: vor Push oder Merge lokal bauen und testen.
- Bei Repos, die auf dem Pi bauen, endet jede fertige App-Änderung in einem Release. Commits mit
  `[skip ci]` baut der Pi nicht, deshalb `[skip ci]` nur für reine Doku-Änderungen verwenden.
- Dieses Repo baut noch nicht auf dem Pi. Braucht es Builds oder Releases, bekommt es einen eigenen
  Timer auf dem Pi nach dem Muster von `release/pi/setup.sh`, keinen automatisch startenden Workflow.
- Noch automatisch ausgelöste Workflows, beim nächsten Anfassen auf `workflow_dispatch` umstellen: `ci.yml` (push, pull_request), `content.yml` (push, schedule), `release.yml` (push).
- Was oben zu `.github/workflows/release.yml` steht, beschreibt den bisherigen Weg. Releases dieses
  Repos sollen künftig ebenfalls auf dem Pi gebaut werden; bis dahin nur von Hand über „Run workflow“.
