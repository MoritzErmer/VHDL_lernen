# E04 · Branch Target Cache und Dimensionierung

7 min · zurück: [E03](E03_vorhersagbar.md) · weiter: [E05](E05_correlating.md)

## Ziel
Erklären, was ein Branch Target Cache zusätzlich bringt, und BPB/BTC so groß wählen, dass alle Sprünge einer Schleife kollisionsfrei hineinpassen.

## Erklärung
Ein reiner BPB sagt nur *ob*, das Ziel kennt die Pipeline erst in DC: auch ein richtig vorhergesagter Sprung kostet dann noch **1 Takt**.

Der **Branch Target Cache** (BTC) sitzt in **IF**, parallel zum Befehls-Cache:
- Eintrag: **Valid**, **Tag** (obere Adressbits), **Predicted PC** (Sprungziel)
- enthält nur Sprünge, die als *taken* vorhergesagt werden; **Miss = predict not taken**
- richtig vorhergesagt: Sprung in einem Takt, **0 Straftakte**
- allein so genau wie ein 1-Bit-BPB; deshalb oft **BTC + separater BPB** in IF
- nutzbar auch für `bra` (immer richtig) und `jmp`/`jsr` (Annahme: Ziel wie beim letzten Mal)

**Dimensionierung** (Direct-Mapped, Index = untere Adressbits): Zwei Sprünge kollidieren, wenn ihre Adressen modulo N gleich sind. Die Startadresse spielt keine Rolle, nur die **Abstände** der Sprungbefehle.
- In den BPB müssen **alle bedingten** Sprünge.
- In den BTC müssen alle **verzweigenden** Sprünge (auch `bra`, ggf. `jmp`).
- Darum oft N(BPB) > M(BTC), zumal ein BPB billiger ist (kein Tag, kein Ziel).

## Aufgabe
Schleife aus E03: bedingte Sprünge in Zeile 1 und 4, `bra` in Zeile 6 und 10. Die Einträge werden mit (Adresse mod N) bzw. (Adresse mod M) gewählt.
1. Wie groß muss N (BPB, 1 Bit) mindestens sein, damit beide bedingten Sprünge kollisionsfrei passen?
2. Wie groß muss M (BTC) mindestens sein, damit alle vier Sprünge kollisionsfrei passen?

<details><summary>Lösung</summary>

1. Abstand der Zeilen 1 und 4: 3. Mit N = 2: 1 mod 2 = 1, 4 mod 2 = 0, passt. **N = 2.**
2. Zeilen 1, 4, 6, 10. M = 4: 1, 0, 2, 2 → Kollision 6/10. M = 5: 1, 4, 1, 0 → Kollision 1/6. M = 6: 1, 4, 0, 4 → Kollision. M = 7: 1, 4, 6, 3 → passt. **M = 7.**

(Die Einträge hängen nur von den Abständen ab: Verschiebt man das Programm, verschieben sich alle Indizes gleich.)
</details>

## Klausur
**F23 A1 F5** (N = 2, M = 4 und die Frage, warum man N > M wählt), **F21 A2 F4/F5** (N ≥ 3, Startadresse egal; Takte mit BPB und BTC für drei Arrays, gelöscht oder vorbelegt).

## Kurzfragen
<details><summary>Was speichert ein Eintrag im Branch Target Cache?</summary>

Valid-Bit, Tag (obere Bits der Sprungadresse) und das vorhergesagte Sprungziel (Predicted PC).
</details>

<details><summary>Was bedeutet ein Miss im Branch Target Cache?</summary>

Vorhersage *not taken*: Die Pipeline holt den nächsten Befehl (PC + 1).
</details>

<details><summary>Warum wählt man den BPB oft größer als den BTC? (F23 A1 F5c)</summary>

In den BPB müssen alle bedingten Sprünge, nicht nur die verzweigenden. Außerdem ist ein BPB billiger (kein Tag, kein Sprungziel, nur 1–2 Bit).
</details>

<details><summary>Spielt die Startadresse eines Programms für die Kollisionsfreiheit im BPB eine Rolle? (F21 A2 F4b)</summary>

Nein, nur die Abstände der Sprungbefehle zueinander.
</details>

<details><summary>Warum kostet ein richtig vorhergesagter Sprung mit reinem BPB trotzdem einen Takt?</summary>

Das Sprungziel ist erst in DC bekannt. Erst der Branch Target Cache liefert das Ziel schon in IF.
</details>
