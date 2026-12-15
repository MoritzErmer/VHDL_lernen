# B02 · Die allgemeine Form: aₘ, aₓ, r, Cₘ, Cₓ

6 min · zurück: [B01](B01_stoerung_im_innern.md) · weiter: [B03](B03_stoergroessenaufschaltung.md)

## Ziel
Ein Regelsystem in die „aus der Vorlesung bekannte allgemeine Form“ bringen und Fgz direkt hinschreiben.

## Erklärung
Die Strecke wird an der Stelle des Störeingriffs geteilt:

![Aufteilung der Strecke gemäß Vorlesung](../../diagrams/RT_B02_allgemein.svg)

| Funktion | Bedeutung |
|---|---|
| $1/a_{m}(p) = m/e_{m}$ | Block 1: vom Eingang bis zur letzten Zustandsgröße **m vor** dem Störeingriff |
| $1/a_{x}(p) = x/e_{x}$ | Block 2: von **hinter** dem Störeingriff bis x |
| $r(p) = r/x$ | Rückkopplung innerhalb der Strecke von x auf den Eingang (oft 0 oder konstant) |
| $C_{m}(p)$ | alle Rückführungen des RRG, die an **m und seinen Ableitungen** hängen |
| $C_{x}(p)$ | alle Rückführungen des RRG, die an **x und seinen Ableitungen** hängen |

Damit gilt direkt:
$$Fgz(p) = \frac{x}{z} = −( C_{m}(p) + \frac{a_{m}(p)}{K} ) · Fg(p)$$
Vorgehen: Alle Zustandsgrößen durch m bzw. x ausdrücken. Was im RRG als $K_{2}x_{2}$ steht, wird zu einem Polynom in p mal m oder x.

## Aufgabe
H25-Strecke (vereinfacht): $y − V_{x}·x_{1} → 1/(pT_{3}) → x_{3}$ (= m), dann $− z$, dann $1/(V_{x}·V_{y} + p^{2}T_{1}T_{2}) → x_{1} = x$ mit Zwischengröße $x_{2} = pT_{1}·x_{1}$. Regelgesetz $y = K(w − K_{1}x_{1} − K_{2}x_{2} − K_{3}x_{3})$.
Bestimme $a_{m}$, $a_{x}$, r, $C_{m}$, $C_{x}$ und Fgz(p).

<details><summary>Lösung</summary>

$$
a_{m}(p) & = pT_{3}  (Block 1: \frac{1}{pT_{3}}) \\
a_{x}(p) & = V_{x}V_{y} + p^{2}T_{1}T_{2}  (Block 2) \\
r(p) & = V_{x}  (innere Rückkopplung von x) \\
C_{m}(p) & = K_{3}  (nur K_{3} hängt an m = x_{3}) \\
C_{x}(p) & = K_{1} + pT_{1}K_{2}  (K_{1}x_{1} + K_{2}·pT_{1}x_{1})
$$

$$Fgz(p) = −( K_{3} + \frac{pT_{3}}{K} ) · Fg(p)$$
Bleibend: $Fgz(0) = −K_{3}·K_{w}$.
</details>

## Klausur
**H25 A2 F2.5** („Bestimmen Sie die Funktionen $a_{m}$(p), $a_{x}$(p) und r(p) sowie $C_{m}$(p) und $C_{x}$(p)“), dann **F2.6** mit genau der Formel oben.
