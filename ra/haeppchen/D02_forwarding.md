# D02 · Forwarding: woher kommt der Operand?

7 min · zurück: [D01](D01_pipeline_stufen.md) · weiter: [D03](D03_read_after_load.md)

## Ziel
Für jeden Befehl angeben, ob er einen Operanden aus dem Pipeline-Register hinter EX oder hinter ME „forwardet“.

## Erklärung
Ein Ergebnis steht erst in WB im Register. Braucht der nächste Befehl den Wert schon in EX, wird er **vorbei am Registersatz** weitergereicht (Forwarding):

| Abstand zum erzeugenden Befehl | Quelle des Operanden |
|---|---|
| direkt davor (ALU-Befehl) | Pipeline-Register **hinter EX** |
| zwei Befehle davor | Pipeline-Register **hinter ME** |
| drei oder mehr davor | normal aus dem Registersatz |

Bei einem **Load** liegt der Wert erst hinter ME vor. Folgt der Verbraucher direkt, muss er einen Takt warten (**Read after Load**, 1 Bubble, D03) und holt den Wert dann hinter ME.

Rezept für Klausurfragen „Welche Befehle forwarden … aus dem Pipeline-Register hinter der Execute-Stufe?“:
1. Für jeden Befehl die Quellregister notieren.
2. Den **letzten** Befehl suchen, der dieses Register vorher schreibt, und den Abstand zählen (übersprungene Befehle durch Sprünge beachten!).
3. Bei Schleifen: Gilt es **in jeder Iteration** oder nur in der ersten (Wert kommt vor der Schleife)?

## Aufgabe
```ikr
1  mul:   add  r3 := r0,r0
2         addi r4 := r0,#8
3  loop:  add  r3 := r3,r3
4         and0i r5 := r2,#1
5         beq  r5,next
6         add  r3 := r3,r1
7  next:  lsr  r2 := r2
8         addi r4 := r4,#-1
9         bne  r4,loop
```
1. Welche Befehle forwarden aus dem Register hinter EX (Zeile, Register, welche Iterationen)?
2. Welche aus dem Register hinter ME?

<details><summary>Lösung</summary>

1. Hinter **EX**: **Zeile 5** (`r5` von Zeile 4, jede Iteration) und **Zeile 9** (`r4` von Zeile 8, jede Iteration).
2. Hinter **ME**: nur **Zeile 3** (`r3` von Zeile 1, Zeile 2 liegt dazwischen), und zwar **nur in der ersten Iteration**. Später kommt `r3` von Zeile 6 oder von Zeile 3 der vorigen Iteration, das ist mindestens drei Befehle her.

Nicht verwechseln: Zeile 6 liest `r3` von Zeile 3 mit zwei Befehlen dazwischen (Abstand 3), das kommt schon aus dem Registersatz. Zeile 8 liest `r4` in der ersten Iteration von Zeile 2, danach von Zeile 8 der Vor-Iteration: beides weit genug weg.
</details>

## Klausur
**F21 A1 F4**, **F20 A1 F5**, **H18 A1 F2**: genau diese Tabelle (Zeile, Register, Iterationen). Frage 4c dazu: Bringt Umsortieren hier etwas? Nur wenn es Load-Latenzen zu verbergen gibt.

## Kurzfragen
<details><summary>Was ist Forwarding?</summary>

Ein Ergebnis wird aus einem Pipeline-Register (hinter EX oder ME) direkt an den Eingang der ALU geführt, bevor es in WB ins Register geschrieben ist. So müssen abhängige ALU-Befehle nicht warten.
</details>

<details><summary>Ein ALU-Befehl braucht das Ergebnis des direkt davor stehenden ALU-Befehls. Wie viele Takte Verlust?</summary>

Keinen. Der Wert kommt per Forwarding aus dem Pipeline-Register hinter EX.
</details>

<details><summary>Ab welchem Abstand braucht ein Befehl kein Forwarding mehr?</summary>

Ab drei Befehlen Abstand (zwei Befehle dazwischen): Dann ist der Erzeuger in WB, während der Verbraucher in DC den Registersatz liest, und der Wert ist rechtzeitig im Register.
</details>

<details><summary>Kann Umsortieren ein Programm ohne Load-Befehle auf der klassischen 5-Stufen-Pipeline schneller machen? (F21 A1 F4)</summary>

Nein. Ohne Loads gibt es keine Read-after-Load-Bubbles, alle anderen Abhängigkeiten löst Forwarding ohne Verlust. Es gibt keine Latenz, die man verbergen könnte.
</details>
