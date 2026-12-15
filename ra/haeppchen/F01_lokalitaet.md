# F01 · Warum Caches funktionieren: Lokalität

5 min · zurück: [E06](E06_return_stack.md) · weiter: [F02](F02_tag_index_offset.md)

## Ziel
Erklären, warum ein kleiner schneller Speicher fast alle Zugriffe bedienen kann, und die Grundbegriffe Hit, Miss, Zeile und Nutzkapazität sicher verwenden.

## Erklärung
Der Hauptspeicher ist viel langsamer als der Prozessor. Ein **Cache** hält Kopien der zuletzt benutzten Speicherworte nahe am Prozessor. Das klappt, weil Programme **Lokalität** zeigen:

- **Zeitliche Lokalität:** Ein Wort, auf das gerade zugegriffen wurde, wird bald *wieder* gebraucht (Schleifenvariablen, Befehle einer Schleife, Stapel).
- **Räumliche Lokalität:** Nach einem Wort werden bald die *Nachbarworte* gebraucht (Arrays, Befehle hintereinander).

Damit räumliche Lokalität hilft, lädt der Cache nie einzelne Worte, sondern ganze **Zeilen** (Blöcke) von z. B. 4 oder 8 Worten.

| Begriff | Bedeutung |
|---|---|
| **Cache Hit** | Das Wort liegt im Cache, kurze Latenz. |
| **Cache Miss** | Das Wort fehlt, die ganze Zeile wird aus dem Hauptspeicher geholt (z. B. 11 Takte statt 1). |
| **Nutzkapazität** | Zeilen × Worte pro Zeile (ohne Tag-, Valid- und Dirty-Bits). |
| **Hit Rate** | Hits / alle Zugriffe. |

Beim IKR RISC II gibt es getrennte **Befehls-** und **Daten-Caches** (Harvard-Architektur im Prozessor): Jeder Befehl verursacht einen Befehlsspeicherzugriff, nur `ldr/ldd/str/std` zusätzlich einen Datenspeicherzugriff.

## Aufgabe
1. Ein Cache hat 128 Zeilen zu je 8 Worten. Welche Nutzkapazität hat er in Worten und in Byte (32-Bit-Worte)?
2. Ordne zu (zeitlich oder räumlich): a) der Befehl `addi r1 := r1, #1` in einer Schleife wird zum 2. Mal geholt; b) `ldd` liest `A[i+1]` nach `A[i]`; c) `std` schreibt auf das Wort, das kurz vorher mit `ldd` gelesen wurde.
3. Eine Schleife mit 10 Befehlen läuft 100 Mal, alle Befehle liegen in 2 Zeilen. Wie hoch ist die Hit Rate im Befehls-Cache, wenn er anfangs leer ist?

<details><summary>Lösung</summary>

1. 128 · 8 = **1024 Worte = 4 KiB**.
2. a) zeitlich, b) räumlich (wenn `A[i+1]` in derselben Zeile liegt), c) zeitlich.
3. 1000 Zugriffe, 2 Misses (je Zeile einer): (1000 − 2) / 1000 = **99,8 %**.
</details>

## Klausur
In jeder neueren Klausur mit Cache-Aufgabe: **F24 A1 F2/F4/F6**, **F25 A1 F6/F10**, **F26 A2 F5–F8**. Fast immer gefragt: Nutzkapazität, Hit auf zeitliche oder räumliche Lokalität zurückführen.

## Kurzfragen
<details><summary>Was ist zeitliche Lokalität?</summary>

Auf ein Speicherwort, auf das zugegriffen wurde, wird mit hoher Wahrscheinlichkeit bald wieder zugegriffen.
</details>

<details><summary>Was ist räumliche Lokalität?</summary>

Nach einem Zugriff wird mit hoher Wahrscheinlichkeit bald auf benachbarte Speicherworte zugegriffen. Deshalb lädt ein Cache ganze Zeilen.
</details>

<details><summary>Welche Nutzkapazität hat ein Cache mit 4 Zeilen zu je 4 Worten? (F25 A1 F6a)</summary>

16 Worte bzw. 64 Byte.
</details>

<details><summary>Wie viele Zeilen hat ein Cache mit 1024 Worten Nutzkapazität und 8 Worten pro Zeile? (F24 A1 F2a)</summary>

1024 / 8 = 128 Zeilen.
</details>

<details><summary>Warum hat ein Befehl wie `add` keinen Zugriff auf den Daten-Cache, aber auf den Befehls-Cache?</summary>

Jeder Befehl muss aus dem Speicher geholt werden (Befehls-Cache). Auf Daten im Speicher greifen nur Load- und Store-Befehle zu.
</details>
