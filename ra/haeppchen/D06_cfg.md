# D06 · Control Flow Graph und Basic Blocks

6 min · zurück: [D05](D05_best_worst_case.md) · weiter: [E01](E01_bpb_1bit.md)

## Ziel
Ein Programm in Basic Blocks zerlegen und als Control Flow Graph zeichnen.

## Erklärung
Ein **Basic Block** ist eine Folge von Befehlen, die nur am Anfang betreten und nur am Ende verlassen wird. Also:
- Ein Block **beginnt** beim ersten Befehl, bei jedem **Sprungziel** (Label, das angesprungen wird) und beim Befehl **nach einem Sprung**.
- Ein Block **endet** mit einem Sprungbefehl oder vor einem Sprungziel.

Der **Control Flow Graph** (CFG) hat einen Knoten pro Basic Block (beschriftet mit den Zeilennummern) und eine Kante für jeden möglichen Übergang: Sprungziel und, bei bedingten Sprüngen, der Fall-Through.

Warum interessiert das? Scheduling-Verfahren sortieren nur **innerhalb** eines Basic Blocks frei um. Große Basic Blocks bedeuten mehr Parallelität (G05: bedingte Befehle vergrößern sie).

## Aufgabe
Zerlege das Programm aus D05 in Basic Blocks und gib die Kanten an:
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

<details><summary>Lösung</summary>

Blöcke: **1–2**, **3–4**, **5**, **6–8**, **9–10**.

Kanten: 1–2 → 3–4; 3–4 → 5 (beq verzweigt nicht) und 3–4 → 6–8 (verzweigt); 5 → 6–8; 6–8 → 3–4 (bne verzweigt) und 6–8 → 9–10; 9–10 → (Rücksprung zum Aufrufer).

Begründung: 3 ist Sprungziel (`loop`), 5 folgt auf einen Sprung, 6 ist Sprungziel (`next`), 9 folgt auf einen Sprung.
</details>

## Klausur
In fast jeder Klausur: **F21 A1 F2** (1, 2 / 3–6 / 7 / 8, 9 / 10, 11), **F23 A2 F5**, **F24 A2 F4**, **F25 A2 F2**, **F20 A1 F2**, **F19 A1 F5**.

## Kurzfragen
<details><summary>Was ist ein Basic Block?</summary>

Eine Befehlsfolge mit genau einem Eingang (erster Befehl) und einem Ausgang (letzter Befehl): kein Sprungziel mitten drin, kein Sprung vor dem Ende.
</details>

<details><summary>Wo beginnt ein neuer Basic Block?</summary>

Am Programmanfang, an jedem Sprungziel und beim Befehl direkt nach einem Sprungbefehl.
</details>

<details><summary>Warum sind große Basic Blocks gut für das Scheduling?</summary>

Innerhalb eines Basic Blocks dürfen Befehle frei (nur durch Datenabhängigkeiten beschränkt) umsortiert und parallel ausgeführt werden. Mehr Befehle pro Block = mehr Parallelität.
</details>
