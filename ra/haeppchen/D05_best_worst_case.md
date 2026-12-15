# D05 · Best case, worst case und Gesamtzeit

8 min · zurück: [D04](D04_takte_iteration.md) · weiter: [D06](D06_cfg.md)

## Ziel
Für ein Unterprogramm mit datenabhängigen Sprüngen die kürzeste und längste Laufzeit angeben und sagen, bei welchen Eingaben sie eintreten.

## Erklärung
Hat der Schleifenkörper ein `if`, hängt die Iterationsdauer von den Daten ab. Klausurfragen:
- *Wie lange dauert das Unterprogramm im „best case“? Für welchen Wert welches Parameterregisters?*
- *… im „worst case“?*

Vorgehen:
1. Iterationsdauer für jeden Pfad bestimmen (D04).
2. Wie oft läuft die Schleife? Ist sie fix (z.B. 32 Bits) oder datenabhängig?
3. Best case: immer der kurze Pfad. Worst case: immer der lange Pfad.
4. Die letzte Iteration gesondert behandeln (Schleifensprung verzweigt nicht).
5. Befehle davor und danach plus `jmp r31` (2 Straftakte) addieren.

## Aufgabe
Ein Unterprogramm zählt die gesetzten Bits in `r1` (immer 32 Durchläufe):
```ikr
1  pop:   add  r3 := r0,r0
2         addi r4 := r0,#32
3  loop:  and0i r5 := r1,#1
4         beq  r5,next
5         addi r3 := r3,#1
6  next:  lsr  r1 := r1
7         addi r4 := r4,#-1
8         bne  r4,loop
9         add  r1 := r3,r0
10        jmp  r31
```
1. Takte einer Iteration, wenn das Bit gesetzt ist bzw. nicht gesetzt ist (Schleife läuft weiter)?
2. Best case: wie viele Takte, für welchen Wert von r1?
3. Worst case: wie viele Takte, für welchen Wert von r1?

<details><summary>Lösung</summary>

1. Bit gesetzt: Zeilen 3–8 = 6 Befehle, **6 + 2 bne = 8 Takte**. Bit nicht gesetzt: 5 Befehle, **5 + 2 beq + 2 bne = 9 Takte**. Keine Loads, also keine Bubbles.
2. Best case: alle Bits gesetzt, **r1 = $FFFFFFFF**: 2 + 31 · 8 + 6 + 2 + 2 jmp = **260 Takte** (letzte Iteration 6 Befehle, bne verzweigt nicht; dann `add` und `jmp`).
3. Worst case: kein Bit gesetzt, **r1 = 0**: 2 + 31 · 9 + (5 + 2 beq) + 2 + 2 jmp = **292 Takte**.

Der Simulator zeigt 264 und 296, also jeweils 4 Takte mehr für den Pipeline-Auslauf.

Spannend: Hier ist „Bit gesetzt“ schneller, obwohl ein Befehl mehr läuft. Der Sprung über Zeile 5 kostet 2 Straftakte, Zeile 5 selbst nur einen Takt. Genau das nutzt Branchless Programming (C04).
</details>

## Klausur
**F21 A1 F5c/d** (Multiplikation mit 32 Durchläufen: best case 292 Takte für r2 = $FFFFFFFF, worst case 324 für r2 = 0), **F20 A1 F6** (jede Iteration einzeln, gesamt 76 Takte), **F23 A1 F2d**.

## Kurzfragen
<details><summary>Warum kann eine Iteration mit einem Befehl mehr schneller sein?</summary>

Weil der übersprungene Befehl nur einen Takt kostet, der verzweigende Sprung darüber aber 2 Straftakte.
</details>

<details><summary>Was muss man bei der letzten Iteration einer fußgesteuerten Schleife beachten?</summary>

Der Schleifensprung am Ende verzweigt nicht mehr: keine 2 Straftakte für ihn.
</details>

<details><summary>Welche Straftakte gehören ans Ende jeder Gesamtrechnung für ein Unterprogramm?</summary>

Die 2 Straftakte von `jmp r31` (Rücksprung, dynamisches Ziel, entschieden in EX).
</details>
