# F02 · Adresse zerlegen: Tag, Index, Offset ⭐

8 min · zurück: [F01](F01_lokalitaet.md) · weiter: [F03](F03_schreibstrategien.md)

## Ziel
Für einen Cache die Breite von Tag, Index und Offset bestimmen und eine Adresse in diese Felder zerlegen.

## Erklärung
Beim IKR RISC II sind Adressen **Wortadressen** mit 32 Bit. Ein Cache mit Z Zeilen (bzw. Sätzen) zu je W Worten zerlegt jede Adresse so:

| Feld | Breite | Bedeutung |
|---|---|---|
| **Offset** | log₂(W) Bit (unten) | Welches Wort in der Zeile |
| **Index** | log₂(Anzahl Sätze) Bit | Welche Zeile bzw. welcher Satz |
| **Tag** | Rest: 32 − Index − Offset | Wird mit dem gespeicherten Tag verglichen |

- **Direct Mapped:** Anzahl Sätze = Anzahl Zeilen.
- **m-fach satzassoziativ:** Anzahl Sätze = Zeilen / m, das Tag wird um log₂(m) Bit breiter.
- **Vollassoziativ:** kein Index, Tag = 32 − Offset.

Rechenweg: Adresse binär hinschreiben, von rechts Offset abschneiden, dann Index, der Rest ist das Tag. Hex bequemer: *Zeilenadresse* = Adresse ÷ W, Index = Zeilenadresse mod Sätze, Tag = Zeilenadresse ÷ Sätze.

## Aufgabe
Daten-Cache mit 512 Worten Nutzkapazität, 4 Worte pro Zeile.
1. Direct Mapped: Breite von Tag, Index und Offset?
2. Zerlege $00012345 und $0000A07F.
3. Jetzt 2-fach satzassoziativ: Breiten und Zerlegung von $00012345?

<details><summary>Lösung</summary>

1. 512 / 4 = 128 Zeilen: **Offset 2, Index 7, Tag 23 Bit**.
2. $00012345: Offset = 5 mod 4 = **1**; Zeilenadresse $48D1, Index = $48D1 mod 128 = **$51**, Tag = $48D1 / 128 = **$91**.
   $0000A07F: Offset **3**; Zeilenadresse $281F, Index **$1F**, Tag **$50**.
3. 64 Sätze: **Offset 2, Index 6, Tag 24 Bit**. $00012345: Offset **1**, Index $48D1 mod 64 = **$11**, Tag $48D1 / 64 = **$123**.
</details>

## Klausur
**F24 A1 F2b** (1024 Worte, 8 Worte/Zeile: Index 7, Offset 3, Tag 22), **F24 A1 F3/F5** (Index und Tag aller Zeilen, die ein Unterprogramm bzw. einen Datenblock enthalten), **F25 A1 F6c** (4 Zeilen à 4 Worte: Tag 28, Index 2, Offset 2), **F26 A2 F5** (8 Zeilen à 4 Worte: Tag 27, Index 3, Offset 2).

## Kurzfragen
<details><summary>Cache mit 128 Zeilen à 8 Worten, direct mapped, 32-Bit-Wortadressen: Feldbreiten? (F24 A1 F2b)</summary>

Offset 3 Bit, Index 7 Bit, Tag 22 Bit.
</details>

<details><summary>Cache mit 4 Zeilen à 4 Worten, direct mapped: Feldbreiten? (F25 A1 F6c)</summary>

Tag 28 Bit, Index 2 Bit, Offset 2 Bit.
</details>

<details><summary>Cache mit 8 Zeilen à 4 Worten, direct mapped: Feldbreiten? (F26 A2 F5)</summary>

Tag 27 Bit, Index 3 Bit, Offset 2 Bit.
</details>

<details><summary>Was ändert sich an den Feldern, wenn derselbe Cache 2-fach satzassoziativ wird?</summary>

Halb so viele Sätze: Index 1 Bit schmaler, Tag 1 Bit breiter. Offset bleibt.
</details>

<details><summary>Warum braucht ein vollassoziativer Cache keinen Index?</summary>

Jede Zeile kann jeden Block aufnehmen. Es wird in allen Zeilen gleichzeitig das Tag verglichen.
</details>

<details><summary>Cache 128 Zeilen à 8 Worte: Adresse $000188FF. Index und Offset?</summary>

Zeilenadresse $311F, Index $1F, Tag $62, Offset 7 (letztes Wort der Zeile).
</details>
