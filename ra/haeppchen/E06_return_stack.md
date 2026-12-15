# E06 · Return Address Stack

4 min · zurück: [E05](E05_correlating.md) · weiter: [F01](F01_lokalitaet.md)

## Ziel
Erklären, warum `jmp r31` den Branch Target Cache überfordert und wie ein Return Address Stack hilft.

## Erklärung
Ein Unterprogramm wird von mehreren Stellen aufgerufen. Sein `jmp r31` springt jedes Mal an eine **andere** Adresse zurück. Der BTC merkt sich nur das letzte Ziel und liegt damit oft daneben.

**Return Address Prediction**:
- separater Opcode `rts` (wirkt wie `jmp`, wird aber anders vorhergesagt)
- **Return Address Stack** mit 4–16 Einträgen im Prozessor
- bei jedem `bsr`/`jsr`: Rücksprungadresse auf den Stack legen
- `rts` vorhersagen mit dem obersten Eintrag, beim Ausführen entfernen
- schon 4–8 Einträge liefern über 90 % Treffer

## Aufgabe
Ein Programm ruft `up` zuerst von Adresse $200, dann von $310 aus mit `bsr` auf; `up` ruft selbst `sub` mit `bsr` auf. Alle Rücksprünge mit `jmp r31`.
1. Wie oft sagt ein BTC die Rücksprünge aus `up` richtig voraus?
2. Und ein Return Address Stack mit 4 Einträgen?

<details><summary>Lösung</summary>

1. Erster Rücksprung: BTC hat noch keinen Eintrag (Miss → *not taken*, falsch). Zweiter: BTC sagt $201 voraus, richtig wäre $311: falsch. **0 von 2.**
2. Beide richtig: Bei `bsr` an $200 liegt $201 oben, der Aufruf von `sub` legt seine Adresse darüber und nimmt sie beim Rücksprung wieder weg. **2 von 2.**
</details>

## Klausur
**F26 A1 F4b**: „Der Sprung in Zeile 12 (`jmp r31`) ist mit einem Return Address Stack gut vorhersagbar.“

## Kurzfragen
<details><summary>Warum sagt ein Branch Target Cache Rücksprünge aus Unterprogrammen schlecht voraus?</summary>

Ein Unterprogramm wird von verschiedenen Stellen aufgerufen, das Ziel von `jmp r31` wechselt. Der BTC kennt nur das Ziel der letzten Ausführung.
</details>

<details><summary>Wie arbeitet ein Return Address Stack?</summary>

Bei jedem `bsr`/`jsr` wird die Rücksprungadresse auf einen kleinen internen Stapel gelegt; ein Rücksprung (`rts`) wird mit dem obersten Eintrag vorhergesagt, der dann entfernt wird.
</details>

<details><summary>Warum braucht man für Return Address Prediction einen eigenen Opcode rts?</summary>

Damit der Prozessor Rücksprünge von anderen dynamischen Sprüngen (`jmp rb`) unterscheiden und anders vorhersagen kann.
</details>
