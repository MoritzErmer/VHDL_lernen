# F06 · Befehls-Cache: Zeilen eines Unterprogramms und Trefferquote

10 min · zurück: [F05](F05_assoziativitaet.md) · weiter: [G01](G01_abhaengigkeiten.md)

## Ziel
Bestimmen, welche Cache-Zeilen ein Programmstück belegt, und die Trefferquote als Formel abhängig von der Schleifenzahl angeben.

## Erklärung
Ein Unterprogramm belegt aufeinanderfolgende Wortadressen. Es liegt meist **nicht** am Zeilenanfang, deshalb sind erste und letzte Zeile nur teilweise belegt.

Vorgehen:
1. Erste und letzte Adresse des Programms bestimmen (Anzahl Befehle = Anzahl Worte, Pseudobefehle zählen ggf. doppelt).
2. Für beide Adressen Index und Tag bestimmen, alle Zeilen dazwischen auch.
3. Misses beim ersten Durchlauf: eine pro belegter Zeile (wenn der Cache groß genug ist und nichts kollidiert).
4. Zugriffe zählen: jeder ausgeführte Befehl = ein Befehlsspeicherzugriff. Hit Rate = (Zugriffe − Misses) / Zugriffe.

## Aufgabe
Befehls-Cache direct mapped, 128 Zeilen à 8 Worte. Ein Unterprogramm mit 20 Befehlen beginnt bei $00004A3E. Es führt 6 Befehle vor der Schleife aus, dann N Iterationen zu je 10 Befehlen, dann 4 Befehle.
1. Welche Zeilen (Index, Tag) belegt es?
2. Wie viele Misses gibt es beim ersten Aufruf?
3. Hit Rate in Abhängigkeit von N? Wert für N = 10?

<details><summary>Lösung</summary>

1. Letzte Adresse $4A3E + 19 = $4A51. Zeilenadressen $947 bis $94A: **Index $47, $48, $49, $4A, jeweils Tag $12**. Index $47 enthält nur die letzten zwei Worte der Zeile, $4A nur die ersten zwei.
2. **4 Misses** (compulsory).
3. Zugriffe 6 + 10N + 4 = 10N + 10. Hit Rate = (10N + 6) / (10N + 10). Für N = 10: 106/110 ≈ **96,4 %**.
</details>

## Klausur
**F24 A1 F3/F4** (Index und Tag aller Zeilen des Unterprogramms `encrypt`, 4 Misses, Trefferquote 100·(9L − 6)/(9L − 2) %), **F25 A1 F1** und **F26 A2 F1** (wie viele Worte belegt das Programm).

## Kurzfragen
<details><summary>Ein Unterprogramm beginnt bei $000188FF, Cache 128 Zeilen à 8 Worte. Was ist an der ersten Zeile besonders? (F24 A1 F3)</summary>

Die Adresse hat Offset 7: Nur das letzte Wort der Zeile (Index $1F, Tag $62) gehört zum Unterprogramm.
</details>

<details><summary>Wie viele Befehlsspeicherzugriffe macht eine Schleife mit 9 Befehlen bei L − 2 Durchläufen?</summary>

9 · (L − 2), jeder ausgeführte Befehl wird einmal geholt.
</details>

<details><summary>Wie viele Worte belegt ein Programmfragment im Programmspeicher?</summary>

So viele Worte wie Befehle (jeder IKR-RISC-II-Befehl ist ein Wort). Daten und Pseudobefehle, die zu mehreren Befehlen werden, gesondert zählen.
</details>

<details><summary>Warum ist die Trefferquote eines Befehls-Caches bei Schleifen sehr hoch?</summary>

Die Schleifenbefehle werden immer wieder geholt (zeitliche Lokalität), nur der erste Durchlauf verursacht Misses.
</details>
