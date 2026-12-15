# G01 · RAW, WAR, WAW: der Abhängigkeitsgraph ⭐

10 min · zurück: [F06](F06_befehls_cache.md) · weiter: [G02](G02_statischer_schedule.md)

## Ziel
Für eine Befehlsfolge alle Datenabhängigkeiten finden, richtig benennen und als Graph zeichnen.

## Erklärung
Zwei Befehle i (früher) und j (später) können über ein Register voneinander abhängen:

| Art | Name im Skript | Bedingung | Echt? |
|---|---|---|---|
| **RAW** (read after write) | direkte Datenabhängigkeit | j liest, was i schreibt | ja, Wert fließt |
| **WAR** (write after read) | Antiabhängigkeit | j schreibt, was i noch liest | nein, nur Namenskonflikt |
| **WAW** (write after write) | Ausgangsabhängigkeit | j schreibt dasselbe Register wie i | nein, nur Namenskonflikt |

WAR und WAW heißen **Namensabhängigkeiten**: Mit einem anderen Register für j wären sie weg (→ G03).

Klausurregeln für den Graphen:
- Kante von i nach j, Knoten mit der Zeilennummer beschriften.
- Zuerst RAW, dann in anderer Farbe WAR, dann WAW.
- Eine WAR- oder WAW-Kante nur einzeichnen, wenn zwischen den beiden Knoten nicht schon eine direkte Kante besteht.
- Nur die *nächste* Abhängigkeit zählt: Liest j den Wert, den k zwischen i und j überschrieben hat, hängt j von k ab, nicht von i.

## Aufgabe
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
Gib alle RAW-, WAR- und WAW-Kanten einer Iteration an.

<details><summary>Lösung</summary>

- **RAW:** 1→2 (r4), 2→3 (r4), 3→4 (r4), 7→8 (r6).
- **WAR:** 1→5 (r1), 4→6 (r2). (2→3 über r4 entfällt, da schon RAW.)
- **WAW:** 1→3 (r4). (1→2 und 2→3 entfallen, da schon RAW.)

Der längste Pfad (kritischer Pfad) ist 1→2→3→4.
</details>

## Klausur
In fast jeder Klausur: **F25 A1 F12** (Graph mit RAW, dann WAR, dann WAW in anderer Farbe), **F23 A2 F7**, **F22 A1 F4/F5**, **F21 A2 F6a**, **F24 A2** und **F26 A2 F9a** (zwei Iterationen, nur RAW).

## Kurzfragen
<details><summary>Was ist eine Antiabhängigkeit?</summary>

WAR: Ein späterer Befehl schreibt ein Register, das ein früherer Befehl noch lesen muss.
</details>

<details><summary>Was ist eine Ausgangsabhängigkeit?</summary>

WAW: Zwei Befehle schreiben dasselbe Register, die Reihenfolge der Schreibvorgänge muss erhalten bleiben.
</details>

<details><summary>Welche Abhängigkeiten lassen sich durch Register Renaming entfernen?</summary>

Nur WAR und WAW (Namensabhängigkeiten). RAW ist echt, der Wert fließt tatsächlich.
</details>

<details><summary>Dürfen zwei Befehle, die nur über WAR verbunden sind, im selben Takt ausgeführt werden? (F21 A1 F6a)</summary>

Ja. Der frühere Befehl liest seine Operanden zu Beginn, der spätere schreibt erst am Ende.
</details>

<details><summary>Warum darf ein Befehl, der über RAW von einem anderen abhängt, nicht in dieselbe Gruppe? (F21 A1 F6b)</summary>

Er braucht das Ergebnis, das der andere erst im selben Takt berechnet.
</details>

<details><summary>Was ist der kritische Pfad im Abhängigkeitsgraphen?</summary>

Der längste Pfad über RAW-Kanten (mit Latenzen). Er bestimmt die minimale Ausführungszeit bei unendlich vielen Ausführungseinheiten.
</details>
