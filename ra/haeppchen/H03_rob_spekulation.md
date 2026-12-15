# H03 · Reorder-Buffer und Spekulation

8 min · zurück: [H02](H02_dynamischer_schedule.md) · weiter: [H04](H04_store_load_buffer.md)

## Ziel
Erklären, wie der Reorder-Buffer spekulative Ausführung absichert und was bei einer Fehlvorhersage gelöscht wird.

## Erklärung
**Spekulation:** Der Prozessor führt Befehle hinter einem noch nicht entschiedenen Sprung schon aus (am vorhergesagten Ziel). Basic Blocks werden dynamisch größer, mehr Befehle laufen gleichzeitig.

**Reorder-Buffer (ROB):** Ringpuffer in Programmreihenfolge.
- Jeder dekodierte Befehl bekommt hinten einen Eintrag.
- Ergebnisse werden zunächst nur in den ROB geschrieben (*completed*).
- Erst wenn ein Befehl **vorne** im ROB ankommt und fertig ist, verändert er den architekturellen Zustand (*committed*): Register bzw. Speicher.
- Ist er ein falsch vorhergesagter Sprung (oder ein falsch vorhergesagter Wert), werden **alle jüngeren Befehle** gelöscht: in Pipeline-Registern, RS, ROB, Load-Buffer und die noch nicht committeten Stores im Store-Buffer.

Damit sind auch **präzise Interrupts** möglich: Alle älteren Befehle sind fertig, kein jüngerer hat etwas verändert.

Ohne Sprungvorhersage ist ein ROB wenig sinnvoll: Er existiert, um spekulative Ergebnisse zurückzuhalten.

## Aufgabe
Ein ROB enthält (vorne zuerst): `ldd` (fertig), `bne` (fertig, *falsch vorhergesagt*), `add` (fertig), `std` (wartet), `addi` (fertig).
1. Was wird im nächsten Takt committet?
2. Was passiert mit `add`, `std` und `addi`?
3. Wie erkennt der Prozessor, welcher Befehl älter ist?

<details><summary>Lösung</summary>

1. `ldd` und dann `bne` (beide fertig und vorne).
2. Sie liegen hinter dem falsch vorhergesagten Sprung und werden gelöscht, obwohl `add` und `addi` schon fertig waren. Danach wird am richtigen Ziel weitergeholt.
3. Über die Position im ROB: Je älter ein Befehl, desto kleiner sein ROB-Index (bei unendlich großem ROB), bzw. Abstand zum Lesezeiger.
</details>

## Klausur
**F25 A1 F15/F16** (warum Spekulation, wie der ROB falsch vorhergesagte Werte korrigiert), **H20 A2 F11** (ROB ohne Sprungvorhersage nicht sinnvoll), **F26 A2 F11/F12** (was wird gelöscht, Alter von Befehlen), **F19 A2 F11** (was ein unendlicher ROB pro Takt committet), **F20 A2 F13** (Pseudo-ROB).

## Kurzfragen
<details><summary>Warum verwendet man Spekulation? (F25 A1 F15a)</summary>

Befehle mit Sprungabhängigkeit können schon ausgeführt werden, bevor feststeht, ob der Sprung verzweigt. Basic Blocks werden dynamisch größer, mehr Befehle laufen parallel.
</details>

<details><summary>Wie stellt der Reorder-Buffer sicher, dass falsch vorhergesagte Werte korrigiert werden? (F25 A1 F16)</summary>

Befehle ändern den architekturellen Zustand erst vorne im ROB. Kommt dort ein falsch vorhergesagter Befehl an, werden alle nachfolgenden Befehle gelöscht und neu ausgeführt.
</details>

<details><summary>Warum ist ein Reorder-Buffer ohne Sprungvorhersage nicht sinnvoll? (H20 A2 F11)</summary>

Er hält spekulative Ergebnisse zurück, bis sie den Zustand ändern dürfen. Grundlage der Spekulation ist die Sprungvorhersage.
</details>

<details><summary>Was muss bei einer Fehlspekulation gelöscht werden? (F26 A2 F11a)</summary>

Alle jüngeren Befehle in Pipeline-Registern, Reservation Stations, Reorder-Buffer und Load-Buffer sowie die noch nicht committeten Einträge im Store-Buffer.
</details>

<details><summary>Warum darf der Store-Buffer nicht komplett gelöscht werden? (F26 A2 F11b)</summary>

Er kann schon committete Stores enthalten. Die gehören zum architekturellen Zustand und müssen noch in den Speicher.
</details>
