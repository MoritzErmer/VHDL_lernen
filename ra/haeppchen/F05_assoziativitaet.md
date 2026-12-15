# F05 · Satzassoziativ, LRU und Pseudo-LRU

10 min · zurück: [F04](F04_cache_von_hand.md) · weiter: [F06](F06_befehls_cache.md)

## Ziel
Ersetzungsstrategien in einem satzassoziativen Cache anwenden und erklären, warum man für 4 Wege Pseudo-LRU nimmt.

## Erklärung
Ein **m-fach satzassoziativer** Cache hat pro Index m Wege. Ein Block kann in jedem Weg seines Satzes liegen, also weniger Conflict Misses als direct mapped, aber viel billiger als vollassoziativ.

Bei einem Miss muss ein Weg ersetzt werden. Freie (invalid) Wege werden zuerst belegt. Sonst:
- **LRU** (Least Recently Used): den am längsten nicht benutzten Weg. Für m = 2 genügt **ein Bit** pro Satz.
- **Pseudo-LRU** für m = 4 mit **drei Bits** pro Satz als Baum: b0 wählt die Hälfte (Wege 0/1 oder 2/3), b1 den Weg in der linken, b2 in der rechten Hälfte. Bei jedem Zugriff auf Weg w werden die Bits auf dem Pfad so gesetzt, dass sie **von w weg** zeigen. Opfer: den Bits von der Wurzel aus folgen.

Echtes LRU für 4 Wege bräuchte die ganze Reihenfolge (4! = 24 Möglichkeiten, also 5 Bit) und aufwendige Logik.

## Aufgabe
4-fach satzassoziativ, ein Satz, anfangs leer. Zugriffe: a, b, c, d (belegen Wege 0, 1, 2, 3), dann a, dann neuer Block e.
Bits: b0 = 0 heißt „links ersetzen“, 1 „rechts“; b1 = 0 Weg 0, 1 Weg 1; b2 = 0 Weg 2, 1 Weg 3.
1. Gib (b0, b1, b2) nach jedem Zugriff an.
2. Welchen Block ersetzt Pseudo-LRU für e, welchen echtes LRU?

<details><summary>Lösung</summary>

1. a (Weg 0): b0 = 1, b1 = 1 → (1, 1, 0). b (Weg 1): b0 = 1, b1 = 0 → (1, 0, 0). c (Weg 2): b0 = 0, b2 = 1 → (0, 0, 1). d (Weg 3): b0 = 0, b2 = 0 → (0, 0, 0). a (Weg 0): b0 = 1, b1 = 1 → **(1, 1, 0)**.
2. PLRU: b0 = 1 → rechts, b2 = 0 → **Weg 2, Block c**. Echtes LRU: Reihenfolge der letzten Benutzung b, c, d, a → **b**. PLRU ist nur eine Näherung.
</details>

## Klausur
**F23 A2** (Unterprogramm `get_plru_element`, das den PLRU-Baum durchläuft, mit Takten, CFG, Renaming und Schedule), **F24/F25** Fragen zu Cache-Organisation. Im Skript: LRU für m = 2 exakt mit einem Bit, für m = 4 näherungsweise mit drei Bits.

## Kurzfragen
<details><summary>Wie viele Bits braucht LRU pro Satz bei 2 Wegen?</summary>

Ein Bit: Es zeigt auf den Weg, der als nächstes ersetzt wird.
</details>

<details><summary>Wie viele Bits braucht Pseudo-LRU pro Satz bei 4 Wegen?</summary>

Drei Bits, als Binärbaum (eines für die Hälfte, je eines pro Hälfte).
</details>

<details><summary>Vorteil satzassoziativ gegenüber direct mapped?</summary>

Weniger adressbedingte Konflikte (Conflict Misses), weil ein Block in mehreren Wegen liegen kann.
</details>

<details><summary>Vorteil satzassoziativ gegenüber vollassoziativ?</summary>

Wesentlich effizienter implementierbar: nur m Tag-Vergleicher statt einer pro Zeile, LRU für kleine m billig.
</details>

<details><summary>Wie werden die PLRU-Bits bei einem Zugriff auf Weg 2 gesetzt?</summary>

b0 zeigt nach links (weg von der rechten Hälfte), b2 zeigt auf Weg 3. b1 bleibt.
</details>
