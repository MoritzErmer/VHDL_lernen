# A02 · Blockschaltbild lesen

5 min · zurück: [A01](A01_regelkreis_sprache.md) · weiter: [A03](A03_uef_aus_bsb.md)

## Ziel
Bausteine eines Blockschaltbilds (BSB) erkennen und als Gleichung schreiben.

## Erklärung
Grundregel: **Ausgang = Übertragungsfunktion · Eingang**

![Grundglieder, Summierstelle und Verzweigung](../../diagrams/RT_A02_glieder.svg)

| Glied | Block | Zeitbereich |
|---|---|---|
| P | $a = K·e$ | sofort |
| $PT_{1}$ | $a = \frac{e}{1 + pT}$ | $e = a + T·\dot{a}$ |
| I | $a = \frac{e}{pT}$ | $T·\dot{a} = e$ |

- **Summierstelle** (Kreis): Summe der Eingänge mit Vorzeichen, ohne Zeichen +
- **Verzweigung** (Punkt): Signal unverändert in beide Richtungen
- **Block mit p**: eine Zustandsgröße (Gedächtnis); Anzahl solcher Blöcke = **Ordnung n**
- **Vorgehen**: eine Gleichung pro Block, eine pro Summierstelle, dann einsetzen

## Aufgabe
Strecke: y → $\frac{1}{1 + pT_{2}}$ → $x_{2}$; $x_{2}$ − z → $\frac{1}{pT_{1}}$ → $x_{1}$ = x.
1. Gleichungen für $x_{2}$ und $x_{1}$?
2. Ordnung der Strecke?

<details><summary>Lösung</summary>

1. $x_{2} = \frac{y}{1 + pT_{2}}$, im Zeitbereich $y = x_{2} + T_{2}·\dot{x}_{2}$
2. $x_{1} = \frac{x_{2} − z}{pT_{1}}$, im Zeitbereich $x_{2} − z = T_{1}·\dot{x}_{1}$
3. Zwei Blöcke mit p → **n = 2**, Zustandsgrößen $x_{1}$, $x_{2}$
</details>

## Check
? Ein BSB enthält zwei $PT_{1}$-Glieder, ein I-Glied und zwei P-Glieder. Ordnung n?
= 3 ±0
> Nur Blöcke mit p zählen: 2 + 1 = 3.

? Welche Zeitbereichsgleichung gehört zu $a = \frac{e}{1 + pT}$?
- [ ] $a = e + T·\dot{e}$
- [x] $e = a + T·\dot{a}$
- [ ] $T·\dot{a} = e$
> Mit Nenner multiplizieren: $a(1 + pT) = e$, und p entspricht d/dt.

## Klausur
Grundlage jeder Aufgabe. Direkt gefragt: Differenzialgleichungen aus dem BSB, z. B. **H24 A1 F1.4**, **H26 A1 F1.1**.
