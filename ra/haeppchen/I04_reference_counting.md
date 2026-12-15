# I04 · Reference Counting, Copying und Generationen

10 min · zurück: [I03](I03_tricolor.md) · weiter: [U01](U01_stapel_warum.md)

## Ziel
Referenzzähler angeben, die Zyklen-Schwäche erklären und die Ideen von Copying und Generational GC kennen.

## Erklärung
**Reference Counting:** Jedes Objekt zählt die Zeiger auf sich (auch aus der Wurzelmenge). Bei jeder Zeigerkopie: Zähler des neuen Ziels +1, des alten Ziels −1. Erreicht ein Zähler 0, wird das Objekt sofort freigegeben, und die Zähler seiner Ziele sinken (kann kaskadieren).
- Vorteil: Speicher wird sofort frei, kein Anhalten des Programms.
- Nachteil: **Zyklen** werden nie freigegeben (Zähler bleibt ≥ 1). Zusatzcode bei jeder Zeigeroperation.
- **Deferred Reference Counting:** Zeiger in Registern und auf dem Stapel werden nicht gezählt (spart den meisten Code). Erreicht ein Zähler 0, darf das Objekt erst gelöscht werden, wenn auch Stapel und Register keinen Zeiger mehr darauf haben.

**Copying Collection:** Heap in Fromspace und Tospace teilen. Alle erreichbaren Objekte in den Tospace kopieren (danach kompakt, keine Fragmentierung), dann Rollen tauschen. Kosten proportional zu den *lebenden* Objekten, aber nur die halbe Speicherkapazität nutzbar.

**Generational GC:** Die meisten Objekte sterben jung. Heap nach Alter in Generationen teilen, die junge Generation häufig sammeln, die alte selten. Zeiger von alt nach jung müssen (per Write Barrier) gemerkt werden.

## Aufgabe
Graph aus I02: Wurzel → A, Wurzel → D; A → B, C; B → E; C → A; D → C; F → G; G → F; H ohne Zeiger.
1. Gib alle Referenzzähler an.
2. Der Wurzelzeiger auf D wird gelöscht. Was wird freigegeben?
3. Danach wird auch der Wurzelzeiger auf A gelöscht. Was passiert?

<details><summary>Lösung</summary>

1. A: 2 (Wurzel, C), B: 1, C: 2 (A, D), D: 1, E: 1, F: 1, G: 1, H: 0 (wäre schon freigegeben).
2. D → 0, wird freigegeben, dadurch C → 1. Nichts weiter.
3. A → 1 (C zeigt noch darauf). A und C bilden einen Zyklus und werden **nie** freigegeben, ebenso B und E und schon vorher F und G. Mark & Sweep würde alle finden.
</details>

## Klausur
**F22 A2 F8–F12** (Zähler inkl. Wurzelmenge, was wird gelöscht, Problem zyklischer Strukturen, wo Code zum Anpassen eingefügt werden muss, IKR-RISC-II-Code dafür, Deferred Reference Counting).

## Kurzfragen
<details><summary>Welches Problem hat Reference Counting? (F22 A2 F9c)</summary>

Speicher von zyklischen Strukturen wird nie zurückgegeben, weil die Zähler nicht auf 0 fallen.
</details>

<details><summary>Was muss Code beim Kopieren eines Zeigers tun?</summary>

Zähler des neuen Ziels erhöhen (wenn nicht Null-Zeiger), Zähler des alten Ziels erniedrigen und bei 0 das Objekt löschen.
</details>

<details><summary>Was muss man bei Deferred Reference Counting beachten, wenn ein Zähler 0 wird? (F22 A2 F12b)</summary>

Das Objekt darf erst gelöscht werden, wenn auch Stapel und Registersatz keine Referenz mehr darauf enthalten.
</details>

<details><summary>Vorteil und Nachteil von Copying Collection?</summary>

Vorteil: Heap danach kompakt, Aufwand nur für lebende Objekte. Nachteil: Nur die halbe Kapazität nutzbar, Objekte werden verschoben.
</details>

<details><summary>Warum lohnt sich Generational Garbage Collection?</summary>

Die meisten Objekte sterben jung. Häufiges Sammeln der kleinen jungen Generation gibt viel Speicher mit wenig Aufwand frei.
</details>
