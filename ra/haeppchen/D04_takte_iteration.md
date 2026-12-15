# D04 · Takte pro Iteration: das Rezept ⭐

8 min · zurück: [D03](D03_read_after_load.md) · weiter: [D05](D05_best_worst_case.md)

## Ziel
Die Takte einer Schleifeniteration sicher zählen, für jeden Pfad durch die Schleife.

## Erklärung
Ohne Sprungvorhersage arbeitet die Pipeline mit **Canceling Branches**: Sie holt immer die nachfolgenden Befehle und verwirft sie, wenn ein Sprung verzweigt.

| Befehl | Straftakte, wenn er verzweigt |
|---|---|
| `beq` `bne` `blt` `bgt` `ble` `bge` | 2 |
| `jmp`, `jsr` | 2 |
| `bra`, `bsr` | 1 |
| nicht verzweigender bedingter Sprung | 0 |

Rezept:
1. Pfad festlegen: welche Sprünge verzweigen in diesem Fall?
2. Befehle **auf diesem Pfad** zählen (übersprungene nicht!).
3. **+ 1** pro Read-after-Load-Bubble auf dem Pfad.
4. **+ Straftakte** der verzweigenden Sprünge.
5. Schreib es wie die Musterlösung: `7 + 1 RAL + 2 bne = 10 Takte`.

Für das ganze Programm: Befehle vor der Schleife + Summe aller Iterationen (letzte Iteration: Schleifensprung verzweigt nicht) + Befehle danach mit `jmp r31` (+ 2).

## Aufgabe
Programm aus D03 (ursprüngliche Reihenfolge):
```ikr
1  count:  add  r3 := r0,r0
2  loop:   ldd  r5 := (r1,0)
3          bge  r5,skip
4          addi r3 := r3,#1
5  skip:   addi r1 := r1,#1
6          addi r2 := r2,#-1
7          bne  r2,loop
8          add  r1 := r3,r0
9          jmp  r31
```
1. Takte einer Iteration mit negativem Element (Schleife läuft weiter)?
2. Mit Element ≥ 0?
3. Takte für das ganze Unterprogramm mit A = {4, −2, −7, 5, 0, −1} (r2 = 6)?

<details><summary>Lösung</summary>

1. Negativ: `bge` verzweigt nicht, Zeilen 2–7 = 6 Befehle. **6 + 1 RAL + 2 bne = 9 Takte.**
2. ≥ 0: Zeile 4 übersprungen, 5 Befehle. **5 + 1 RAL + 2 bge + 2 bne = 10 Takte.**
3. Iterationen: 4 → 10, −2 → 9, −7 → 9, 5 → 10, 0 → 10, letzte −1: 6 + 1 RAL = 7 (bne verzweigt nicht).
   **1 + 10 + 9 + 9 + 10 + 10 + 7 + 1 + 1 + 2 jmp = 60 Takte.**

Im Simulator (`./sim.sh`, mit 4 Takten Auslauf): 64.
</details>

## Klausur
In jeder Klausur. **F21 A1 F5** (9 bzw. 10 Takte, best/worst case 292/324), **F23 A1 F2** (14/13/12 Takte), **F24 A2 F5**, **F25 A1 F4** („9 + 2 bne = 11 Takte“, gesamt 87), **F26 A1**. Immer den Rechenweg hinschreiben, er gibt Punkte.

## Kurzfragen
<details><summary>Wie viele Straftakte kostet ein verzweigender bedingter Sprung ohne Sprungvorhersage?</summary>

2 Takte (Entscheidung in EX, zwei bereits geholte Befehle werden verworfen).
</details>

<details><summary>Wie viele Straftakte kosten bra und jmp ohne Sprungvorhersage?</summary>

`bra`/`bsr`: 1 Takt (Ziel in DC bekannt). `jmp`/`jsr`: 2 Takte (Ziel erst in EX bekannt).
</details>

<details><summary>Was bedeutet „Canceling Branches“?</summary>

Die Pipeline holt nach einem Sprung einfach die folgenden Befehle (predict not taken). Verzweigt der Sprung, werden diese Befehle annulliert. Das kostet die Straftakte.
</details>

<details><summary>Wie setzt sich die Taktzahl einer Iteration zusammen?</summary>

Anzahl ausgeführter Befehle auf dem Pfad + Read-after-Load-Bubbles + Straftakte der verzweigenden Sprünge.
</details>
