# E01 · Branch Prediction Buffer mit 1 Bit

7 min · zurück: [D06](D06_cfg.md) · weiter: [E02](E02_bpb_2bit.md)

## Ziel
Einen 1-Bit-Prediction-Buffer von Hand durchspielen und Fehlvorhersagen zählen.

## Erklärung
**Statische** Vorhersage (zur Übersetzungszeit) ist schwach: *always not taken* (das macht die Pipeline mit Canceling Branches), *always taken*, Rückwärtssprünge als taken (Schleifenende), oder spezielle Befehle „branch likely“.

**Dynamisch** besser: Ein **Branch Prediction Buffer** (BPB) ist ein kleiner Speicher mit 2^k Einträgen, adressiert mit den unteren k Bits der Befehlsadresse (wie ein Direct-Mapped Cache, aber **ohne Tag**).

1-Bit-Eintrag: **1** = beim letzten Mal verzweigt → Vorhersage *taken*, **0** = nicht verzweigt → *not taken*. Nach der Ausführung wird das Bit auf das tatsächliche Verhalten gesetzt.

Mit Vorhersage gilt: **richtig vorhergesagt 0 Straftakte, falsch vorhergesagt 2 Straftakte.**

Schwäche: Ein Schleifensprung, der fast immer verzweigt, wird **pro Abweichung zweimal** falsch vorhergesagt (beim Verlassen der Schleife und beim nächsten Eintritt).

## Aufgabe
Schleife aus D04, Array A = {4, −2, −7, 5, 0, −1}, BPB zu Beginn gelöscht (alle 0), keine Kollisionen.
```ikr
2  loop:   ldd  r5 := (r1,0)
3          bge  r5,skip
4          addi r3 := r3,#1
5  skip:   addi r1 := r1,#1
6          addi r2 := r2,#-1
7          bne  r2,loop
```
1. Gib für `bge` und `bne` je Iteration Verhalten (T/N) und Vorhersage an.
2. Wie viele Fehlvorhersagen insgesamt? Wie viele Straftakte?

<details><summary>Lösung</summary>

| Iteration | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|---|
| Element | 4 | −2 | −7 | 5 | 0 | −1 |
| bge verzweigt | T | N | N | T | T | N |
| Vorhersage bge | N ✗ | T ✗ | N ✓ | N ✗ | T ✓ | T ✗ |
| bne verzweigt | T | T | T | T | T | N |
| Vorhersage bne | N ✗ | T ✓ | T ✓ | T ✓ | T ✓ | T ✗ |

2. `bge` 4 falsch, `bne` 2 falsch: **6 Fehlvorhersagen = 12 Straftakte**. Ohne Vorhersage wären es 3 · 2 (bge) + 5 · 2 (bne) = 16 Straftakte.
</details>

## Klausur
**F23 A1 F6**: BPB-Tabelle nach jeder Iteration für drei Sprünge (Zeilen = Einträge, Spalten = Iterationen), dann Fehlvorhersagen zählen und interpretieren.

## Kurzfragen
<details><summary>Warum hat ein Branch Prediction Buffer keine Tags?</summary>

Er ist bewusst billig: Er speichert nur 1 oder 2 Bit pro Eintrag. Ohne Tag weiß er nicht sicher, ob ein Eintrag zum aktuellen Sprung gehört. Eine Kollision liefert dann eben eine schlechtere Vorhersage, aber kein falsches Ergebnis.
</details>

<details><summary>Welches Problem hat ein 1-Bit-Predictor bei Schleifensprüngen?</summary>

Eine einmalige Abweichung (Schleifenende) ändert sofort das Bit: Beim Verlassen und beim nächsten Wiedereintritt in die Schleife wird je einmal falsch vorhergesagt, also zweimal pro Abweichung.
</details>

<details><summary>Nenne vier Verfahren der statischen Sprungvorhersage.</summary>

Always not taken, always taken, implizit (Rückwärtssprünge taken, Vorwärtssprünge not taken) und explizit (Befehlsvarianten „branch likely“/„branch unlikely“ vom Compiler gewählt).
</details>

<details><summary>Wie viele Straftakte kostet ein Sprung mit dynamischer Vorhersage?</summary>

Richtig vorhergesagt 0, falsch vorhergesagt 2 (die Entscheidung fällt erst in EX).
</details>
