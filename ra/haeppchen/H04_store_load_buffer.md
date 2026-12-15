# H04 · Store-Buffer, Load-Buffer und Speicherabhängigkeiten

10 min · zurück: [H03](H03_rob_spekulation.md) · weiter: [H05](H05_value_prediction_trace.md)

## Ziel
Erklären, wie ein out-of-order-Prozessor Abhängigkeiten über Speicherworte korrekt behandelt.

## Erklärung
Über Register hilft Renaming, über den Speicher nicht: Die Adresse steht erst nach der Adressrechnung fest.

**Store-Buffer:** Stores schreiben zunächst in einen Puffer (Adresse, Wert, Alter). Erst nach dem Commit gehen sie in den Cache. Deshalb:
- **RAW über Speicher:** Ein Load muss auch im Store-Buffer suchen. Berücksichtigt werden nur Stores mit **gleicher Adresse**, die **älter** als der Load sind; bei mehreren der **jüngste** davon (Forwarding aus dem Store-Buffer).
- **WAR über Speicher:** Erledigt sich dadurch, dass nur *ältere* Stores berücksichtigt werden. Ein jüngerer Store kann einem älteren Load nichts unterschieben.
- **WAW:** Der Store-Buffer schreibt in Programmreihenfolge in den Cache.

Problem bleibt: Ein älterer Store kann noch in seiner RS warten oder seine Adresse wird gerade berechnet, er steht also noch nicht im Store-Buffer. Lösung: **Load-Buffer** mit spekulativ ausgeführten Loads und ihren Adressen. Kommt später ein älterer Store mit derselben Adresse, wird der Load als **fehlspekuliert** markiert, er und alle jüngeren Befehle werden gelöscht und **neu ausgeführt** (anders als ein Sprung, der ja korrekt ausgeführt wurde).

## Aufgabe
Store-Buffer (älteste zuerst): `std x3 → $200 = 5`, `std x9 → $204 = 7`, `std x12 → $200 = 9`, `std x20 → $200 = 1`.
1. Load x15 liest $200. Welchen Wert bekommt er?
2. Load x10 liest $204?
3. Load x8 liest $200?

<details><summary>Lösung</summary>

1. Ältere Stores auf $200: x3 und x12. Der jüngste davon ist x12: **9**. (x20 ist jünger als der Load.)
2. Älterer Store auf $204: x9: **7**.
3. Älterer Store auf $200: nur x3: **5**.
</details>

## Klausur
**F24 A1 F10–F12** (warum Loads den Store-Buffer durchsuchen, welche Einträge, WAR, warum das nicht reicht), **F26 A2 F10–F12** (Fehler beim Ignorieren von Speicherabhängigkeiten, Load-Buffer-Belegung, fehlspekulierter Load, Alter über ROB-Index), **H20 A2 F12b** (kein Forwarding wie in der ME-Stufe).

## Kurzfragen
<details><summary>Warum müssen Loads auf den Store-Buffer zugreifen? (F24 A1 F10a)</summary>

Ältere Stores, die das zu ladende Wort überschreiben, können noch im Store-Buffer stehen und haben den Speicher (Cache) noch nicht aktualisiert.
</details>

<details><summary>Welche Store-Buffer-Einträge sind für einen Load relevant? (F24 A1 F10b)</summary>

Nur Stores auf dieselbe Adresse, die älter als der Load sind. Bei mehreren der jüngste. Das Alter folgt aus den Namen bzw. der ROB-Position.
</details>

<details><summary>Wodurch behandelt der Store-Buffer WAR über Speicherworte korrekt? (F24 A1 F11)</summary>

Beim Forwarding aus dem Store-Buffer werden nur ältere Stores berücksichtigt.
</details>

<details><summary>Warum reicht der Store-Buffer allein nicht? (F24 A1 F12)</summary>

Ein älterer Store kann noch in einer RS warten oder seine Adresse gerade berechnen und steht noch nicht im Store-Buffer.
</details>

<details><summary>Warum müssen fehlspekulierte Loads neu ausgeführt werden, falsch vorhergesagte Sprünge aber nicht? (F26 A2 F11c)</summary>

Der Sprung wurde korrekt ausgeführt, sein Ziel ist bekannt. Der Load hat einen falschen Wert geladen und muss wiederholt werden.
</details>
