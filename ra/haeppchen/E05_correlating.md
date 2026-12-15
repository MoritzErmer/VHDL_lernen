# E05 · Correlating Branch Predictor

7 min · zurück: [E04](E04_btc.md) · weiter: [E06](E06_return_stack.md)

## Ziel
Erkennen, wann Sprünge korreliert sind, und einen Predictor mit globaler Sprunghistorie von Hand durchspielen.

## Erklärung
Oft hängt ein Sprung davon ab, was **vorherige Sprünge** getan haben:
```c
if (x % 4 != 0) { ... }    // Sprung A
if (x % 2 != 0) { ... }    // Sprung B: ist x durch 4 teilbar, ist es auch gerade
```
Ein **Correlating Branch Predictor** zeichnet das Verhalten der letzten n Sprünge in einem n-Bit-Register auf (**Global Branch History**). Die History wählt einen von 2ⁿ BPBs (bzw. Spalten) aus, die unteren Adressbits den Eintrag darin.

Beispiel n = 1: zwei BPBs. Hat der **zuletzt ausgeführte** Sprung (egal welcher!) nicht verzweigt, nimm BPB0, sonst BPB1. So bekommt Sprung B eine eigene Vorhersage für den Fall „A hat gerade nicht verzweigt“.

Wie viele History-Bits braucht man? So viele, wie Sprünge vor dem betrachteten Sprung relevant sind.

## Aufgabe
```c
if (aa == 2) aa = 0;       // Sprung 1: verzweigt, wenn aa != 2
if (bb == 2) bb = 0;       // Sprung 2: verzweigt, wenn bb != 2
if (aa != bb) { ... }      // Sprung 3: verzweigt, wenn aa == bb
```
1. Wie sind die Sprünge korreliert?
2. Wie viele Bit Global Branch History braucht man mindestens, um das voll zu nutzen?
3. Wann sagt der Correlating Predictor Sprung 3 besser voraus als ein einfacher BPB?

<details><summary>Lösung</summary>

1. Verzweigen Sprung 1 und 2 **beide nicht**, wurden `aa` und `bb` beide auf 0 gesetzt. Dann ist `aa == bb`, und Sprung 3 verzweigt **sicher**.
2. **2 Bit**: Für Sprung 3 muss man das Verhalten von Sprung 1 **und** Sprung 2 kennen.
3. Wenn Sprung 1 und 2 beide nicht verzweigen: Dann landet Sprung 3 immer im selben Eintrag (History „NN“), der schnell auf *taken* lernt.
</details>

## Klausur
**F23 A1 F9–F12**: zwei BPBs mit 1 Bit Global History von Hand (Tabelle nach jeder Iteration), dann die Korrelation „durch 4 teilbar ⇒ gerade“ erklären, und genau das Beispiel oben (aus Hennessy/Patterson) mit 2 Bit History.

## Kurzfragen
<details><summary>Was speichert die Global Branch History?</summary>

Das Verhalten (verzweigt/nicht verzweigt) der letzten n ausgeführten bedingten Sprünge, egal welche Sprünge das waren, als n-Bit-Schieberegister.
</details>

<details><summary>Wozu dient die Global Branch History beim Correlating Predictor?</summary>

Sie wählt einen von 2ⁿ Prediction-Buffern (bzw. Einträgen) aus. So bekommt ein Sprung je nach Verhalten der vorherigen Sprünge eine eigene Vorhersage.
</details>

<details><summary>Wie viel besser sind Correlating Predictors typischerweise?</summary>

Laut Skript bis zu 50 % weniger Fehlvorhersagen als ein Predictor ohne Korrelation.
</details>
