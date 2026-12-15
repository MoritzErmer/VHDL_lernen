# G04 · Bedingte Befehle und if-Conversion

10 min · zurück: [G03](G03_renaming_statisch.md) · weiter: [H01](H01_tomasulo.md)

## Ziel
Einen bedingten Sprung einer if-Anweisung durch bedingte Befehle ersetzen und Vor- und Nachteile nennen.

## Erklärung
Ein **bedingter Befehl** (Predication) wird nur wirksam, wenn sein Prädikat wahr ist. Schreibweise wie in der Klausur:
- `(r6) add r3 := r3,r1` schreibt nur, wenn r6 ≠ 0,
- `(!r6) addi r4 := r4,#1` schreibt nur, wenn r6 = 0.

**if-Conversion:** Die Befehle von then- und else-Zweig werden hintereinander geschrieben, jeweils mit Prädikat bzw. negiertem Prädikat. Der Sprung fällt weg.

| Vorteile | Nachteile |
|---|---|
| Sprungabhängigkeit wird zu Datenabhängigkeit | ISA braucht ein weiteres Quellregister (z. B. **5 Bit** mehr), passt kaum in 32-Bit-Befehlsworte |
| weniger Sprünge, keine Fehlvorhersagen bei schlecht vorhersagbaren if-Sprüngen | Befehle beider Zweige werden ausgeführt („unnütz“) |
| größere Basic Blocks, mehr Parallelität beim Scheduling | Prädikat-Register nötig |

**Nur if/else-Sprünge** lassen sich ersetzen. Der Schleifensprung nicht: Er bestimmt, *wie oft* Befehle ausgeführt werden.

## Aufgabe
Die Schleife ersetzt jedes Element 0 im Array durch 1:
```ikr
1 loop: ldd  r5 := (r1,0)
2       bne  r5,next
3       addi r5 := r0,#1
4       std  (r1,0) := r5
5 next: addi r1 := r1,#1
6       addi r2 := r2,#-1
7       bne  r2,loop
```
1. Welcher Sprung kann durch bedingte Befehle ersetzt werden?
2. Schreibe den Schleifenkörper mit bedingten Befehlen. Achtung bei Zeile 3!
3. Takte pro Iteration vorher (Element ≠ 0 und = 0) und nachher, mit RAL und Straftakten wie im Skript?

<details><summary>Lösung</summary>

1. `bne r5,next` (Zeile 2) gehört zu einer if-Anweisung. `bne r2,loop` ist der Schleifensprung.
2.
```ikr
1 loop: ldd  r5 := (r1,0)
2 (!r5) addi r6 := r0,#1
3 (!r5) std  (r1,0) := r6
4       addi r1 := r1,#1
5       addi r2 := r2,#-1
6       bne  r2,loop
```
Nicht `r5` überschreiben: Sonst wäre das Prädikat für den Store schon falsch.
3. Vorher: Element ≠ 0: 5 Befehle + 1 RAL + 2 (bne next) + 2 (bne loop) = **10**. Element = 0: 7 + 1 RAL + 2 = **10**. Nachher immer 6 + 1 RAL + 2 = **9** Takte, und kein schwer vorhersagbarer Sprung mehr.
</details>

## Klausur
**F23 A2 F12–F15** (welcher Sprung ersetzbar, Schleifenkörper mit bedingten Befehlen, CFG, Schedule, 5 Bit für das Prädikat-Register), **F21 A1 F10–F12** (Wofür? Problem auf ISA-Ebene: vierter Register-Operand. Ist das Beispiel geeignet?), **F24 A2** (bedingte Befehle).

## Kurzfragen
<details><summary>Wofür verwendet man bedingte Befehle und welche Vorteile bringen sie? (F21 A1 F10a)</summary>

if/else ohne bedingte Sprünge (if-Conversion). Sprungabhängigkeiten werden Datenabhängigkeiten, Basic Blocks werden größer, schlecht vorhersagbare Sprünge fallen weg.
</details>

<details><summary>Welches Problem gibt es auf ISA-Ebene bei bedingten Befehlen? (F21 A1 F10b, F23 A2 F15)</summary>

Jeder Befehl braucht einen weiteren (meist vierten) Registeroperanden für das Prädikat, also z. B. 5 Bit mehr. Das passt nicht in 32-Bit-Befehlsworte mit 32 Registern.
</details>

<details><summary>Warum kann der Schleifensprung nicht durch bedingte Befehle ersetzt werden? (F23 A2 F12)</summary>

Er prüft die Schleifenbedingung und bestimmt die Anzahl der Durchläufe. Nur if-then-else-Sprünge lassen sich ersetzen.
</details>

<details><summary>Warum bringt ein bedingter Befehl manchmal nur die Straftakte als Vorteil? (F21 A1 F12)</summary>

Wenn Datenabhängigkeiten die Parallelität begrenzen, nützt der größere Basic Block nichts, es bleibt nur der Wegfall der Sprung-Straftakte.
</details>

<details><summary>Warum werden if-Sprünge oft falsch vorhergesagt?</summary>

Sie hängen von Daten ab und haben oft keine Vorzugsrichtung (anders als Schleifensprünge).
</details>
