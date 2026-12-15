# H05 · Value Prediction und Trace Cache

8 min · zurück: [H04](H04_store_load_buffer.md) · weiter: [I01](I01_jvm.md)

## Ziel
Zwei weiterführende Techniken der Superskalar-Kapitel erklären können.

## Erklärung
**Value Prediction:** Manche Befehle liefern immer wieder denselben Wert (z. B. Loads von Konstanten, Zähler mit fester Schrittweite). Ein **Value Prediction Cache (VPC)**, adressiert mit der Befehlsadresse, liefert einen vorhergesagten Ergebniswert. Abhängige Befehle rechnen damit sofort weiter, die RAW-Kette wird gebrochen.
- Lesen des VPC in **IF oder DC**: Dafür braucht man nur den PC, der Wert wird frühestens in EX gebraucht.
- Die Einheit, die den Wert wirklich berechnet (z. B. ALU), vergleicht ihn mit der Vorhersage und vermerkt das Ergebnis im ROB.
- Kommt ein falsch vorhergesagter Befehl vorne im ROB an, werden alle Folgebefehle gelöscht und neu ausgeführt (→ H03).

**Trace Cache:** Speichert *dynamische* Befehlsfolgen (Traces) über genommene Sprünge hinweg, so dass ein superskalarer Prozessor pro Takt viele Befehle holen kann, obwohl sie im Speicher nicht hintereinander liegen. Ein Eintrag enthält:
- Startadresse,
- das Sprungverhalten bei der Aufzeichnung (z. B. *taken, not taken*): Der Trace ist nur gültig, wenn die aktuelle Vorhersage dazu passt,
- die Befehle,
- die Adresse des Befehls **nach** dem Trace.

## Aufgabe
Eine Schleife `loop: ldd …; blt r5,isNeg; …; bne r2,loop` wird mit überwiegend positiven Werten durchlaufen.
1. Welcher Trace mit zwei bedingten Sprüngen liegt nahe? Welches Sprungverhalten wird gespeichert?
2. Was passiert, wenn das Array jetzt negative Werte enthält?

<details><summary>Lösung</summary>

1. Ab `loop` bis zum Ende inklusive `bne`, gespeichert: `blt` not taken, `bne` taken. Folgeadresse: `loop`.
2. Die Vorhersage für `blt` wird *taken*, der gespeicherte Trace passt nicht mehr zur Vorhersage und ist ungültig. Es muss normal aus dem Befehls-Cache geholt (und ggf. ein neuer Trace aufgezeichnet) werden.
</details>

## Klausur
**F25 A1 F15–F17** (Value Prediction: in welchen Stufen VPC lesen, was die ALU tut, Korrektur über ROB), **F21 A2 F11** (Trace Cache: Felder P und Q, weiterer Trace mit Startadresse), **F21 A2 F9/F10** (BTC bei Befehlsgruppen).

## Kurzfragen
<details><summary>In welchen Pipeline-Stufen ist das Lesen eines Value Prediction Cache sinnvoll? (F25 A1 F17a)</summary>

In IF und DC: Man braucht nur die Befehlsadresse im PC, der Wert wird frühestens in EX gebraucht.
</details>

<details><summary>Was tun die Ausführungseinheiten bei einem Befehl mit vorhergesagtem Wert? (F25 A1 F17b)</summary>

Sie berechnen das Ergebnis trotzdem, vergleichen es mit der Vorhersage und vermerken im ROB, ob sie richtig war.
</details>

<details><summary>Welche Information braucht ein Trace-Cache-Eintrag, damit ein Trace eindeutig ist? (F21 A2 F11a)</summary>

Ob die bedingten Sprünge im Trace bei der Aufzeichnung verzweigt haben. Gültig nur, wenn das zur aktuellen Vorhersage passt.
</details>

<details><summary>Was sollte neben den Befehlen noch im Trace-Cache-Eintrag stehen? (F21 A2 F11b)</summary>

Die Adresse des Befehls, der auf den Trace folgt.
</details>

<details><summary>Warum hilft ein zweiter Lese-Port am BTC nicht, einen zweiten Sprung in derselben Befehlsgruppe vorherzusagen? (F21 A2 F9a)</summary>

Ob der zweite Sprung überhaupt ausgeführt wird, hängt vom ersten, als verzweigt vorhergesagten Sprung ab.
</details>
