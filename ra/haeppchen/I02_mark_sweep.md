# I02 · Garbage Collection: Mark & Sweep ⭐

12 min · zurück: [I01](I01_jvm.md) · weiter: [I03](I03_tricolor.md)

## Ziel
Die Mark-Phase mit Mark-Stack Schritt für Schritt von Hand durchführen und die freigegebenen Objekte angeben.

## Erklärung
Begriffe:
- **totes Objekt:** wird vom Programm sicher nie mehr verwendet. Ideal wäre, tote Objekte freizugeben (früher, und tote Objekte können erreichbar bleiben). Nicht realisierbar: Man müsste das zukünftige Verhalten des Programms kennen.
- **unerreichbares Objekt:** von der **Wurzelmenge** (Register, Stapel, globale Variable) aus über keinen Pfad erreichbar. Das prüft ein GC.
- Jeder GC braucht die **Größe** jedes Objekts und die **Positionen der Zeiger** darin. In C geht das kaum: Worte sind nicht eindeutig als Zeiger erkennbar, Zeiger dürfen mitten in Objekte zeigen.

**Mark & Sweep:**
1. *Mark:* Alle von der Wurzelmenge direkt erreichten Objekte markieren und auf den **Mark-Stack** legen. Dann wiederholt: oberstes Objekt herunternehmen, seine Zeiger von links nach rechts durchgehen, unmarkierte Ziele markieren und auflegen.
2. *Sweep:* Den ganzen Heap durchlaufen, unmarkierte Objekte freigeben, Markierungen löschen.

Zyklen sind kein Problem. Nachteil: Das Programm (Mutator) steht während des GC (→ I03).

## Aufgabe
Wurzelmenge zeigt auf A und D. Zeiger: A → B, C; B → E; C → A; D → C; F → G; G → F. Objekt H hat keine Zeiger auf sich.
1. Führe die Mark-Phase durch (Schritt, neu markiert, Mark-Stack mit oberstem Element rechts).
2. Welche Objekte gibt die Sweep-Phase frei?

<details><summary>Lösung</summary>

1.

| Schritt | neu markiert | Mark-Stack |
|---|---|---|
| 1 | A, D | A, D |
| 2 | C (aus D) | A, C |
| 3 | – (C → A schon markiert) | A |
| 4 | B (aus A, C schon markiert) | B |
| 5 | E | E |
| 6 | – | – |

2. **F, G und H.** F und G zeigen aufeinander, sind aber unerreichbar.
</details>

## Klausur
**F22 A2 F1–F4** (totes vs. unerreichbares Objekt, welche Informationen braucht jeder GC, warum kein GC für C, Mark-Phase mit Mark-Stack Schritt für Schritt, Sweep).

## Kurzfragen
<details><summary>Was ist ein totes Objekt, was ein unerreichbares? (F22 A2 F1a)</summary>

Tot: wird vom Programm sicher nicht mehr verwendet. Unerreichbar: von der Wurzelmenge aus über keinen Pfad mehr erreichbar.
</details>

<details><summary>Warum wäre es wünschenswert, tote Objekte zu erkennen, und warum geht es nicht? (F22 A2 F1b/c)</summary>

Objekte sterben meist, bevor sie unerreichbar werden, und können sogar erreichbar bleiben: Man könnte Speicher früher freigeben. Dafür müsste man aber das zukünftige Programmverhalten kennen.
</details>

<details><summary>Welche Informationen über Objekte braucht jeder Garbage Collector? (F22 A2 F2)</summary>

Die Größe jedes Objekts und an welchen Stellen im Objekt Zeiger stehen.
</details>

<details><summary>Warum ist ein GC für C schwierig bis unmöglich? (F22 A2 F3)</summary>

Worte lassen sich nicht eindeutig als Zeiger erkennen, und Zeiger können auf beliebige Stellen in einem Objekt zeigen. Man müsste jeder Adresse den Objektanfang zuordnen können.
</details>

<details><summary>Was gehört zur Wurzelmenge?</summary>

Zeiger in Registern, auf dem Stapel und in globalen Variablen.
</details>
