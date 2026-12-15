# A02 · Blockschaltbild lesen

5 min · zurück: [A01](A01_regelkreis_sprache.md) · weiter: [A03](A03_uef_aus_bsb.md)

## Ziel
Die Bausteine eines regelungstechnischen Blockschaltbilds (BSB) erkennen und als Gleichung hinschreiben.

## Erklärung
Ein Block bedeutet: **Ausgang = Übertragungsfunktion · Eingang**.

![Grundglieder, Summierstelle und Verzweigung](../../diagrams/RT_A02_glieder.svg)

| Glied | Block | Zeitbereich |
|---|---|---|
| P-Glied | `a = K·e` | sofort, keine Verzögerung |
| PT₁-Glied | `a = e/(1 + pT)` | `e = a + T·da/dt` |
| I-Glied | `a = e/(pT)` | `T·da/dt = e` |

- **Summierstelle** (Kreis): Ausgang = Summe der Eingänge mit ihren Vorzeichen. Ohne Zeichen ist `+` gemeint.
- **Verzweigung** (Punkt): das Signal geht unverändert in beide Richtungen.
- Ein Block mit `1/(1 + pT)` ist **eine Zustandsgröße**: sein Ausgang hat Gedächtnis. Zähle die Blöcke mit p, dann kennst du die **Ordnung n**.

Trick für alles Weitere: Schreibe **pro Block eine Gleichung** und **pro Summierstelle eine Gleichung**. Dann nur noch einsetzen.

## Aufgabe
Eine Strecke: y geht in `1/(1 + pT₂)`, Ausgang x₂. Von x₂ wird z abgezogen, das Ergebnis geht in `1/(pT₁)`, Ausgang x₁ = x.
1. Schreibe die Gleichungen für x₂ und x₁.
2. Welche Ordnung hat die Strecke?

<details><summary>Lösung</summary>

1. `x₂ = y/(1 + pT₂)` und `x₁ = (x₂ − z)/(pT₁)`
   im Zeitbereich: `y = x₂ + T₂·dx₂/dt` und `x₂ − z = T₁·dx₁/dt`.
2. Zwei Blöcke mit Zeitverhalten → **n = 2**, zwei Zustandsgrößen x₁, x₂.
</details>

## Klausur
Grundlage jeder Aufgabe. Direkt gefragt: Differenzialgleichungen aus dem BSB, z. B. **H24 A1 F1.4**, **H26 A1 F1.1**.
