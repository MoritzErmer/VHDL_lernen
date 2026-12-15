# A02 · Blockschaltbild lesen

5 min · zurück: [A01](A01_regelkreis_sprache.md) · weiter: [A03](A03_uef_aus_bsb.md)

## Ziel
Die Bausteine eines regelungstechnischen Blockschaltbilds (BSB) erkennen und als Gleichung hinschreiben.

## Erklärung
Ein Block bedeutet: **Ausgang = Übertragungsfunktion · Eingang**.

![Grundglieder, Summierstelle und Verzweigung](../../diagrams/RT_A02_glieder.svg)

| Glied | Block | Zeitbereich |
|---|---|---|
| P-Glied | $a = K·e$ | sofort, keine Verzögerung |
| $PT_{1}$-Glied | $a = e/(1 + pT)$ | $e = a + T·da/dt$ |
| I-Glied | $a = e/(pT)$ | $T·da/dt = e$ |

- **Summierstelle** (Kreis): Ausgang = Summe der Eingänge mit ihren Vorzeichen. Ohne Zeichen ist $+$ gemeint.
- **Verzweigung** (Punkt): das Signal geht unverändert in beide Richtungen.
- Ein Block mit $1/(1 + pT)$ ist **eine Zustandsgröße**: sein Ausgang hat Gedächtnis. Zähle die Blöcke mit p, dann kennst du die **Ordnung n**.

Trick für alles Weitere: Schreibe **pro Block eine Gleichung** und **pro Summierstelle eine Gleichung**. Dann nur noch einsetzen.

## Aufgabe
Eine Strecke: y geht in $1/(1 + pT_{2})$, Ausgang $x_{2}$. Von $x_{2}$ wird z abgezogen, das Ergebnis geht in $1/(pT_{1})$, Ausgang $x_{1}$ = x.
1. Schreibe die Gleichungen für $x_{2}$ und $x_{1}$.
2. Welche Ordnung hat die Strecke?

<details><summary>Lösung</summary>

1. $x_{2} = y/(1 + pT_{2})$ und $x_{1} = (x_{2} − z)/(pT_{1})$
   im Zeitbereich: $y = x_{2} + T_{2}·dx_{2}/dt$ und $x_{2} − z = T_{1}·dx_{1}/dt$.
2. Zwei Blöcke mit Zeitverhalten → **n = 2**, zwei Zustandsgrößen $x_{1}$, $x_{2}$.
</details>

## Klausur
Grundlage jeder Aufgabe. Direkt gefragt: Differenzialgleichungen aus dem BSB, z. B. **H24 A1 F1.4**, **H26 A1 F1.1**.
