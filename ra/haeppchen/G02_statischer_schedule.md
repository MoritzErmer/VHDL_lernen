# G02 · Statischer Schedule von Hand

10 min · zurück: [G01](G01_abhaengigkeiten.md) · weiter: [G03](G03_renaming_statisch.md)

## Ziel
Befehle in Gruppen parallel ausführbarer Befehle einteilen und die Takte zählen.

## Erklärung
Beim **statischen Scheduling** ordnet der Compiler die Befehle so an, dass der Prozessor Gruppen unabhängiger Befehle in einem Takt ausführt (VLIW oder statisch superskalar).

Regeln wie in der Klausur (idealer Prozessor, unendlich viele Einheiten):
- **RAW:** j frühestens einen Takt nach i, nach einem **Load zwei** Takte danach (Latenz 2).
- **WAR:** j frühestens im selben Takt wie i.
- **WAW:** j frühestens einen Takt nach i.
- Der Schleifensprung kommt in die letzte Gruppe (darf sie mit anderen teilen).
- Ein Befehl soll „so früh wie möglich“ stehen. Leere Takte mit „–“ markieren.

Variante „ohne Umsortieren“: Gruppen dürfen nur aus Befehlen bestehen, die im Code direkt aufeinander folgen.

## Aufgabe
Die Schleife aus G01:
```ikr
1 loop: ldd  r4 := (r1,0)
2       lsl  r4 := r4
3       add  r4 := r4,r3
4       std  (r2,0) := r4
5       addi r1 := r1,#1
6       addi r2 := r2,#1
7       addi r6 := r6,#-1
8       bne  r6,loop
```
1. Gib einen Schedule mit minimaler Takt-Zahl an.
2. Warum darf Befehl 6 nicht in den ersten Takt?
3. Wie viele Takte braucht eine Iteration?

<details><summary>Lösung</summary>

1.

| Takt | Befehle |
|---|---|
| 1 | 1, 5, 7 |
| 2 | – (Load-Latenz) |
| 3 | 2 |
| 4 | 3 |
| 5 | 4, 6, 8 |

2. WAR 4→6: Befehl 4 liest r2, Befehl 6 überschreibt es. 6 darf frühestens im Takt von 4 stehen. (5 darf trotz WAR 1→5 in Takt 1, das ist derselbe Takt.)
3. **5 Takte**, bestimmt durch den kritischen Pfad 1→2→3→4 (2 + 1 + 1 + 1).
</details>

## Klausur
**F21 A1 F6/F7** (Gruppen ohne und mit Umsortieren, Takte im Fall „beq verzweigt“ bzw. „nicht“), **F22 A1 F6** (Schedule so früh wie möglich, Takte), **F23 A2 F9** und **F14b**, **F24 A2**.

## Kurzfragen
<details><summary>Was ist statisches Scheduling?</summary>

Der Compiler legt fest, welche Befehle parallel ausgeführt werden. Die Hardware prüft keine Abhängigkeiten.
</details>

<details><summary>Warum können ein bedingter Sprung und ein nachfolgender Befehl parallel ausgeführt werden? Was braucht der Prozessor dafür? (F21 A1 F6c)</summary>

Beide sind gleichzeitig in ihren Execute-Stufen. Verzweigt der Sprung, darf der nachfolgende Befehl den architekturellen Zustand nicht ändern (kein Register, kein Speicher schreiben).
</details>

<details><summary>Kann Umsortieren eine klassische 5-Stufen-Pipeline beschleunigen, wenn es keine Load-Befehle gibt? (F21 A1 F4c)</summary>

Nein. Ohne Loads gibt es keine Latenzen (RAL), die man durch Umsortieren verbergen könnte, Forwarding löst alles andere.
</details>

<details><summary>Wie viele Takte braucht ein Schedule mit unendlich vielen Einheiten mindestens?</summary>

So viele, wie der kritische Pfad im Abhängigkeitsgraphen lang ist (Latenzen aufsummiert).
</details>
