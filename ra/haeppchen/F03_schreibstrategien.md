# F03 · Schreiben: Write Through, Copy Back, Write Allocate

8 min · zurück: [F02](F02_tag_index_offset.md) · weiter: [F04](F04_cache_von_hand.md)

## Ziel
Die Schreibstrategien unterscheiden und an einem Cache-Bild erkennen, welche verwendet wird.

## Erklärung
**Wann wird der Hauptspeicher aktualisiert?**

| Strategie | Bei Store-Hit | Braucht |
|---|---|---|
| **Write Through** | Cache *und* Hauptspeicher werden geschrieben | keine Dirty-Bits (oft einen Schreibpuffer) |
| **Copy Back** (Write Back) | Nur der Cache wird geschrieben, Wort als **dirty** markiert | **Dirty-Bits**; vor dem Ersetzen werden dirty Worte zurückgeschrieben |

**Was passiert bei einem Store-Miss?**

| Strategie | Verhalten |
|---|---|
| **Write Allocate** | Zeile wird geladen, dann im Cache geschrieben (passt zu Copy Back) |
| **No Write Allocate** | Nur der Hauptspeicher wird geschrieben, der Cache bleibt unverändert |

**Dirty-Bits pro Wort** statt pro Zeile: Beim Verdrängen müssen nur die wirklich geänderten Worte zurückgeschrieben werden, nicht immer die ganze Zeile.

Erkennungsregel in der Klausur: Hat das Cache-Bild eine Spalte *dirty*, ist es **Copy Back**.

## Aufgabe
Cache mit 4 Zeilen à 4 Worten, Copy Back, Write Allocate, ein Dirty-Bit pro Wort. Zeile 2 enthält Tag $13, valid 1, dirty 1000.
1. Was bedeutet dirty 1000?
2. Ein Load auf eine andere Adresse mit Index 2 kommt. Was passiert, bevor die neue Zeile geladen wird?
3. Wie viele Worte müssten bei *einem* Dirty-Bit pro Zeile zurückgeschrieben werden?

<details><summary>Lösung</summary>

1. Wort 0 der Zeile wurde geschrieben und ist neuer als der Hauptspeicher, Worte 1–3 stimmen mit dem Speicher überein.
2. Nur Wort 0 wird in den Hauptspeicher zurückgeschrieben (Adresse aus Tag $13, Index 2, Offset 0), danach wird die neue Zeile geladen.
3. Alle 4 Worte, weil man nicht weiß, welches geändert wurde.
</details>

## Klausur
**F25 A1 F6b/d** (Write Through oder Copy Back? Vorteil von vier Dirty-Bits pro Zeile), **F26 A2 F6** (Braucht der Cache Dirty-Bits? Ja, wegen Write Back), **F26 A2 F7b** (wann muss erstmals eine Zeile zurückgeschrieben werden).

## Kurzfragen
<details><summary>Woran erkennt man an einem Cache-Bild, dass Copy Back verwendet wird? (F25 A1 F6b)</summary>

Der Cache hat Dirty-Bits. Sie kennzeichnen Worte, die aktueller sind als im Hauptspeicher.
</details>

<details><summary>Welchen Vorteil haben vier Dirty-Bits pro Zeile gegenüber einem? (F25 A1 F6d)</summary>

Beim Ersetzen muss nicht immer die ganze Zeile zurückgeschrieben werden, sondern nur die geänderten Worte.
</details>

<details><summary>Benötigt ein Write-Back-Cache Dirty-Bits? (F26 A2 F6)</summary>

Ja. Sonst wüsste man beim Verdrängen nicht, ob die Zeile in den Hauptspeicher zurückgeschrieben werden muss.
</details>

<details><summary>Was macht Write Allocate bei einem Store-Miss?</summary>

Die Zeile wird zuerst in den Cache geladen und dann im Cache beschrieben.
</details>

<details><summary>Nachteil von Write Through?</summary>

Jeder Store erzeugt einen Hauptspeicherzugriff, viel Busverkehr. Abhilfe: Schreibpuffer.
</details>
