# H02 · Dynamischer Schedule und eingeschwungener Zustand

12 min · zurück: [H01](H01_tomasulo.md) · weiter: [H03](H03_rob_spekulation.md)

## Ziel
Für umbenannte Befehle mehrerer Iterationen angeben, was in welchem Takt ausgeführt wird, und den Durchsatz im eingeschwungenen Zustand bestimmen.

## Erklärung
Idealisierter Prozessor wie in der Klausur: unendlich viele RS und Ausführungseinheiten, beliebig viele Befehle pro Takt laden und dekodieren, alle Sprünge richtig vorhergesagt. Dann gilt nur noch RAW:
- Ein Befehl läuft einen Takt nach dem Takt, in dem sein letzter Operand berechnet wurde.
- Nach einem **Load** zwei Takte später (Latenz 2).

Weil Befehle späterer Iterationen nicht warten müssen, überlappen sich die Iterationen. Nach ein paar Takten wiederholt sich das Muster: **eingeschwungener Zustand**. Dann gilt: Takte pro Iteration = Länge der längsten Kette *zwischen* Iterationen (z. B. Zeigererhöhung), nicht die Länge des Schleifenkörpers.

## Aufgabe
Die umbenannte Schleife aus H01, drei Iterationen a, b, c.
1. Gib an, welche Befehle in welchem Takt ausgeführt werden.
2. Wie viele Takte braucht eine Iteration im eingeschwungenen Zustand, wie viele Befehle pro Takt? Vergleiche mit dem statischen Schedule aus G02.

<details><summary>Lösung</summary>

1. 1, 5, 6, 7 einer Iteration hängen nur von 5, 6, 7 der vorigen ab (je 1 Takt). 2 kommt 2 Takte nach 1 (Load), 3 und 4 je einen Takt später, 8 einen Takt nach 7.

| Takt | Befehle |
|---|---|
| 1 | 1a, 5a, 6a, 7a |
| 2 | 8a, 1b, 5b, 6b, 7b |
| 3 | 2a, 8b, 1c, 5c, 6c, 7c |
| 4 | 3a, 2b, 8c |
| 5 | 4a, 3b, 2c |
| 6 | 4b, 3c |
| 7 | 4c |

2. Bei vielen Iterationen beginnt jeden Takt eine neue Iteration: **1 Takt pro Iteration**, ab Takt 5 laufen pro Takt **8 Befehle** (je einer aus 1 bis 8, aus verschiedenen Iterationen). Statisch waren es 5 Takte pro Iteration.
</details>

## Klausur
**F23 A2 F10c–f** (Schedule, ab welcher Iteration eingeschwungen, Befehle pro Takt, Takte pro Iteration), **F22 A1 F8/F9** (kritischer Pfad, dann nur 4 Ausführungseinheiten), **F21 A2 F7/F8** (Reihenfolge für drei Arrays, wie viele Load/Store-Einheiten nötig), **F20 A2 F8**, **F26 A2 F10a**, **F24 A2**.

## Kurzfragen
<details><summary>Was bestimmt die Takte pro Iteration im eingeschwungenen Zustand?</summary>

Die längste RAW-Kette von einer Iteration zur nächsten (schleifenübergreifende Abhängigkeit), nicht die Länge des Körpers.
</details>

<details><summary>Warum verbessert Spekulation die Leistung bei einer Schleife? (F25 A1 F15b)</summary>

Befehle mehrerer Iterationen können gleichzeitig bearbeitet werden, ohne auf das Ergebnis des Schleifensprungs zu warten.
</details>

<details><summary>Warum hilft Register Renaming nicht, wenn nur RAW das Scheduling begrenzt? (F25 A1 F14b)</summary>

Renaming entfernt nur Namensabhängigkeiten. (Die Reservation Stations erlauben aber out-of-order-Ausführung, das kann trotzdem helfen.)
</details>

<details><summary>Wie bestimmt man, wie viele Einheiten eines Typs eine reale Implementierung mindestens braucht? (F21 A2 F8)</summary>

Im idealen Schedule die maximale Anzahl dieser Befehle in einem Takt zählen (z. B. Loads und Stores, Sprünge, Befehle pro Takt dekodieren).
</details>
