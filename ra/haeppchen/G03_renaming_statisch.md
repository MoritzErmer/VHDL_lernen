# G03 · Statisches Register Renaming und Loop Unrolling ⭐

12 min · zurück: [G02](G02_statischer_schedule.md) · weiter: [G04](G04_bedingte_befehle.md)

## Ziel
Namensabhängigkeiten durch Umbenennen entfernen und zwei Schleifendurchläufe zusammenlegen.

## Erklärung
**Statisches Register Renaming:** Der Compiler gibt jedem neu geschriebenen Wert ein freies Register. Alle *späteren* Leser bekommen den neuen Namen. Danach gibt es nur noch RAW.

**Loop Unrolling:** k Iterationen werden zu einer zusammengefasst:
1. Schleifenkörper k-mal hintereinander schreiben.
2. Schleifen-Overhead reduzieren: Zeiger und Zähler nur einmal um k erhöhen, Adress-Offsets anpassen (0, 1, …).
3. Nur sinnvoll, wenn die Anzahl der Iterationen durch k teilbar ist (sonst Restschleife).

Vorteile: weniger Sprünge und Zählerbefehle, größere Basic Blocks für den Scheduler. Aber: Die abgerollten Kopien benutzen dieselben Register. Erst **Renaming** macht sie unabhängig. Und gegen **RAW-Ketten über die Iterationen** hilft beides nicht.

## Aufgabe
Die Schleife aus G02 (N gerade) wird zweifach abgerollt:
```ikr
 1 loop: ldd  r4 := (r1,0)
 2       lsl  r4 := r4
 3       add  r4 := r4,r3
 4       std  (r2,0) := r4
 5       ldd  r4 := (r1,1)
 6       lsl  r4 := r4
 7       add  r4 := r4,r3
 8       std  (r2,1) := r4
 9       addi r1 := r1,#2
10       addi r2 := r2,#2
11       addi r6 := r6,#-2
12       bne  r6,loop
```
1. Schedule ohne Renaming? Takte pro ursprünglicher Iteration?
2. Benenne r4 in Zeile 5–8 so um, dass die beiden Hälften unabhängig sind.
3. Schedule danach? Takte pro ursprünglicher Iteration?

<details><summary>Lösung</summary>

1. Zeile 5 hat WAR mit 4 (r4) und WAW mit 3: frühestens im Takt von 4.

| Takt | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
|---|---|---|---|---|---|---|---|---|---|
| Befehle | 1, 11 | – | 2 | 3 | 4, 5, 9 | – | 6 | 7 | 8, 10, 12 |

9 Takte für 2 Iterationen = **4,5 Takte** pro Iteration (vorher 5).

2. In Zeile 5–8 r4 durch ein freies Register ersetzen, z. B. r7:
`ldd r7 := (r1,1)`, `lsl r7 := r7`, `add r7 := r7,r3`, `std (r2,1) := r7`.

3.

| Takt | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|
| Befehle | 1, 5, 9, 11 | – | 2, 6 | 3, 7 | 4, 8, 10, 12 |

5 Takte für 2 Iterationen = **2,5 Takte** pro Iteration. Befehl 9 darf jetzt in Takt 1 (nur noch WAR zu 1 und 5), Befehl 10 muss wegen WAR zu 4 und 8 in Takt 5.
</details>

## Klausur
**F21 A1 F8/F9** (Loop Unrolling von `mult`, enttäuschendes Ergebnis wegen RAW-Ketten, Renaming bringt dort nichts), **F23 A2 F8** (statisches Renaming, Sequenz angeben), **F22 A1 F6c**.

## Kurzfragen
<details><summary>Warum eignet sich eine Schleife mit konstant 32 Iterationen gut für Loop Unrolling? (F21 A1 F8a)</summary>

Die Anzahl der Iterationen ist konstant und gerade (auch durch 4, 8, 16 teilbar), es braucht keine Restschleife.
</details>

<details><summary>Warum bringt Loop Unrolling manchmal kaum etwas? (F21 A1 F8e)</summary>

Wenn echte Datenabhängigkeiten (RAW) zwischen den Iterationen die Parallelität begrenzen.
</details>

<details><summary>Warum bringt statisches Register Renaming bei einer reinen RAW-Kette keinen Vorteil? (F21 A1 F9)</summary>

Renaming entfernt nur Namensabhängigkeiten (WAR, WAW). Wird das Scheduling von RAW begrenzt, bleibt alles gleich.
</details>

<details><summary>Was sind die Vorteile von Loop Unrolling?</summary>

Weniger Schleifen-Overhead (Zähler, Sprünge, Straftakte), größerer Basic Block mit mehr Befehlen zum Parallelisieren.
</details>

<details><summary>Was kostet Loop Unrolling?</summary>

Mehr Programmspeicher, mehr Register (für Renaming), eine Restschleife, wenn die Iterationszahl nicht durch k teilbar ist.
</details>
