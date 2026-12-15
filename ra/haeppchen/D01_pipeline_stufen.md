# D01 · Die 5-Stufen-Pipeline

5 min · zurück: [C04](C04_branchless.md) · weiter: [D02](D02_forwarding.md)

## Ziel
Die fünf Stufen des IKR RISC II benennen und erklären, warum Pipelining den Durchsatz erhöht, aber nicht die Latenz eines Befehls verkürzt.

## Erklärung
Jeder Befehl läuft durch fünf Stufen, jede dauert einen Takt:

| Stufe | Name | Was passiert |
|---|---|---|
| IF | Instruction Fetch | Befehl aus dem Befehls-Cache holen, PC + 1 |
| DC | Decode | Befehl dekodieren, Register lesen, `bra`/`bsr` ausführen |
| EX | Execute | ALU rechnet, bedingte Sprünge und `jmp`/`jsr` entscheiden |
| ME | Memory | `ldd`/`ldr` lesen, `std`/`str` schreiben (Daten-Cache) |
| WB | Write Back | Ergebnis ins Zielregister schreiben |

Ohne Pipeline braucht jeder Befehl 5 Takte. Mit Pipeline startet in **jedem Takt** ein neuer Befehl:
- **Latenz** eines Befehls: weiterhin 5 Takte
- **Durchsatz**: ideal 1 Befehl pro Takt, also **CPI = 1**

Klausur-Konvention beim Takte zählen: **1 Takt pro Befehl**, dazu Wartetakte (Bubbles) und Straftakte von Sprüngen. Das Auffüllen der Pipeline (4 Takte) wird in den Musterlösungen nicht mitgezählt.

Warum ist RISC dafür gebaut? Alle Befehle sind ein Wort lang, haben ein festes Format und greifen nur mit Load/Store auf den Speicher zu. So braucht jeder Befehl in jeder Stufe gleich lange.

## Aufgabe
1. Ein Programm hat 1000 Befehle ohne Abhängigkeiten und ohne Sprünge. Wie viele Takte braucht es ohne Pipeline, wie viele mit (Auffüllen mitgezählt)?
2. Warum wird der Speedup nie ganz 5?
3. In welcher Stufe steht der Befehl `ldd r5 := (r1,0)` im 3. Takt, wenn er im 1. Takt geholt wurde?

<details><summary>Lösung</summary>

1. Ohne Pipeline 5 · 1000 = **5000** Takte. Mit Pipeline 1000 + 4 = **1004** Takte (4 Takte, bis der letzte Befehl durch WB ist).
2. Auffüllen und Leeren der Pipeline, und vor allem **Hazards**: Datenabhängigkeiten (Read after Load), Sprünge und Speicherzugriffe, die länger als einen Takt dauern.
3. Takt 1 IF, Takt 2 DC, Takt 3 **EX** (hier wird die Adresse `r1 + 0` berechnet, gelesen wird erst in ME).
</details>

## Klausur
Das Pipeline-Modell steckt in jeder Aufgabe mit „Wie viele Takte benötigt …“, z.B. F21, F23, F25, F26.

## Kurzfragen
<details><summary>Welche fünf Stufen hat die Pipeline des IKR RISC II?</summary>

IF (Fetch), DC (Decode), EX (Execute), ME (Memory), WB (Write Back).
</details>

<details><summary>Verkürzt Pipelining die Bearbeitungszeit (Latenz) eines einzelnen Befehls?</summary>

Nein. Ein Befehl braucht weiterhin 5 Takte. Pipelining erhöht den **Durchsatz**: ideal wird in jedem Takt ein Befehl fertig (CPI = 1).
</details>

<details><summary>In welcher Stufe wird ein bedingter Sprung entschieden, in welcher ein bra?</summary>

`beq`/`bne`/… und `jmp`/`jsr` in **EX**, `bra`/`bsr` schon in **DC** (das Ziel steht im Befehl).
</details>

<details><summary>Welche Eigenschaften eines RISC-Befehlssatzes machen Pipelining einfach?</summary>

Feste Befehlslänge (1 Wort), wenige einheitliche Befehlsformate, Load/Store-Architektur (Speicherzugriff nur in ME), viele Register, einfache Adressierungsarten.
</details>
