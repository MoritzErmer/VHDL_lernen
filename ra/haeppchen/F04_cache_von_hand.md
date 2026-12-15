# F04 · Cache-Inhalt von Hand verfolgen ⭐

15 min · zurück: [F03](F03_schreibstrategien.md) · weiter: [F05](F05_assoziativitaet.md)

## Ziel
Für eine Folge von Datenzugriffen Hit/Miss, die Ursache jedes Misses und den Cache-Inhalt mit valid, tag und dirty angeben. Das ist der Kern fast jeder Cache-Klausuraufgabe.

## Erklärung
Vorgehen pro Zugriff:
1. Index und Tag bestimmen (→ F02).
2. Zeile valid und Tag gleich? **Hit**. Sonst **Miss**.
3. Bei Miss mit Copy Back: dirty Worte der alten Zeile zurückschreiben, neue Zeile laden, dirty = 0000.
4. Bei Store: Wort schreiben, sein Dirty-Bit setzen.

Ursachen von Misses (die **3 C**):

| Miss | Ursache |
|---|---|
| **Compulsory** (Kaltstart) | Der Block war noch nie im Cache. |
| **Conflict** | Der Block war schon da, wurde aber von einem Block mit *gleichem Index* verdrängt, obwohl der Cache insgesamt groß genug wäre. |
| **Capacity** | Der Block wurde verdrängt, weil der Cache insgesamt zu klein ist (würde auch vollassoziativ passieren). |

Hits ordnest du zu: **zeitlich**, wenn genau dieses Wort schon einmal benutzt wurde; **räumlich**, wenn nur ein Nachbarwort der Zeile vorher benutzt wurde.

## Aufgabe
Daten-Cache, direct mapped, 4 Zeilen à 4 Worte, Copy Back, Write Allocate, ein Dirty-Bit pro Wort, anfangs leer. Die Schleife `C[i] := A[i] + B[i]` mit A ab $104, B ab $122, C ab $140 macht pro Iteration `load A[i]`, `load B[i]`, `store C[i]`.

1. Gib die Zugriffsfolge der ersten drei Iterationen an.
2. Bestimme für jeden Zugriff Index, Tag, Hit/Miss und Ursache (Miss: compulsory/conflict/capacity; Hit: zeitlich/räumlich).
3. Gib den Cache-Inhalt (tag, valid, dirty) nach der dritten Iteration an.

<details><summary>Lösung</summary>

1. load $104, load $122, store $140, load $105, load $123, store $141, load $106, load $124, store $142.
2. (Index = Bits 3..2, Tag = Adresse ÷ 16)

| Zugriff | Index | Tag | Ergebnis |
|---|---|---|---|
| load $104 | 1 | $10 | Miss, compulsory |
| load $122 | 0 | $12 | Miss, compulsory |
| store $140 | 0 | $14 | Miss, compulsory (verdrängt $12, dirty 1000) |
| load $105 | 1 | $10 | Hit, räumlich |
| load $123 | 0 | $12 | Miss, **conflict** ($140 wird zurückgeschrieben) |
| store $141 | 0 | $14 | Miss, **conflict** (dirty 0100) |
| load $106 | 1 | $10 | Hit, räumlich |
| load $124 | 1 | $12 | Miss, compulsory (Block $124–$127 neu, verdrängt $10) |
| store $142 | 0 | $14 | Hit, räumlich (dirty 0110) |

3 Hits, 6 Misses, keine Capacity Misses (der Cache wäre groß genug, B und C kollidieren nur im Index 0).

3.

| Index | tag | valid | dirty |
|---|---|---|---|
| 0 | $14 | 1 | 0110 |
| 1 | $12 | 1 | 0000 |
| 2 | – | 0 | – |
| 3 | – | 0 | – |
</details>

## Klausur
**F25 A1 F7–F10** (genau diese Aufgabenart: Zugriffsfolge, Cache-Inhalt nach Iteration 1, 2, 3 und am Ende, Hit/Miss mit Lokalität und Miss-Ursache), **F24 A1 F6** (zwölf Datenzugriffe, Hit zeitlich oder räumlich), **F26 A2 F7c/d** (gibt es je einen Conflict- oder Capacity-Miss?), **F26 A2 F8** (Ausführungszeit mit 11 Takten Miss-Latenz).

## Kurzfragen
<details><summary>Was ist ein Compulsory Miss?</summary>

Der erste Zugriff auf einen Block, der noch nie im Cache war (Kaltstart).
</details>

<details><summary>Was ist ein Conflict Miss?</summary>

Der Block war schon im Cache, wurde aber von einem anderen Block mit gleichem Index verdrängt, obwohl insgesamt genug Platz wäre.
</details>

<details><summary>Was ist ein Capacity Miss?</summary>

Der Block wurde verdrängt, weil die Kapazität des ganzen Caches nicht für die benötigten Daten reicht. Tritt auch bei vollassoziativem Cache auf.
</details>

<details><summary>Ein Programm braucht immer nur die zwei zuletzt geschriebenen Worte. Gibt es Conflict oder Capacity Misses? (F26 A2 F7c/d)</summary>

Nein. Die beiden Worte passen immer konfliktfrei in den Cache, eine verdrängte Zeile wird nicht mehr gebraucht.
</details>

<details><summary>Ein Load liest ein Wort, das zwei Iterationen vorher geschrieben wurde. Warum gibt es nie einen Miss? (F26 A2 F7a)</summary>

Wegen des Zugriffsmusters kann die Zeile seither nicht verdrängt worden sein (Write Allocate hat sie beim Store geladen).
</details>

<details><summary>Wie bezieht man Cache Misses in die Takte ein? (F26 A2 F8)</summary>

Takte ohne Misses berechnen, dann pro Miss die Miss-Latenz addieren (z. B. 11 Takte). Die Anzahl der Misses kann von der Lage des Arrays abhängen (Adresse mod Zeilenlänge).
</details>
