# E02 · Differenzengleichung und Koeffizienten $k_{y}$, $k_μν$

7 min · zurück: [E01](E01_abtastung.md) · weiter: [E03](E03_strecke_zweiter_ordnung.md)

## Ziel
Für eine Strecke die Differenzengleichungen aufstellen und die Koeffizienten aus Sprung- und Anfangswertantworten berechnen.

## Erklärung
Das zeitdiskrete Modell = S&H + Strecke + Abtaster. Es trifft die echten Werte **exakt** zu den Abtastzeitpunkten:
$$
x_{1}(k) & = k_{y1}·y(k−1) + k_{11}·x_{1}(k−1) + k_{21}·x_{2}(k−1) + … \\
x_{2}(k) & = k_{y2}·y(k−1) + k_{12}·x_{1}(k−1) + k_{22}·x_{2}(k−1) + …
$$
Index: **$k_μν$** = Wirkung von $x_μ$ (alt) auf $x_ν$ (neu).

Bestimmung:
- **$k_{y}ν$** = $x_ν(T_{A})$ bei **Sprung y = 1**, alle Anfangswerte 0.
- **$k_μν$** = $x_ν(T_{A})$ bei **y = 0** und **$x_μ(0)$ = 1**, alle anderen 0.

Die zwei Standardfälle (auf den Spickzettel!):
| Block | $k_{y}$ | k (sich selbst) |
|---|---|---|
| $PT_{1}$: $x = V·y/(1 + pT)$ | $V·(1 − e^{−T_{A}/T})$ | $e^{−T_{A}/T}$ |
| I: $x = y/(pT)$ | $T_{A}/T$ | $1$ |

Achtung bei $x/y = 1/(K_{x} + pT_{1})$: das ist $PT_{1}$ mit $V = 1/K_{x}$ und $T = T_{1}/K_{x}$.

z-Transformation: $x_{1}(z) = z^{−1}·(k_{y1}·y(z) + k_{11}·x_{1}(z))$ →
$$Fs(z) = \frac{x_{1}}{y} = \frac{k_{y1}}{z − k_{11}}$$

## Aufgabe
$x/y = 1/(K_{x} + pT_{1})$ mit $K_{x}$ = 0,5, $T_{1}$ = 5 ms, $T_{A}$ = 1 ms. Bestimme $k_{y1}$ und $k_{11}$ (2 Nachkommastellen) und Fs(z).

<details><summary>Lösung</summary>

$PT_{1}$ mit V = 2, T = $T_{1}$/$K_{x}$ = 10 ms:
$$
k_{11} & = e^{−\frac{1}{10}} = 0,90 \\
k_{y1} & = 2·(1 − 0,905) = 0,19 \\
Fs(z) & = \frac{0,19}{z − 0,90}
$$
</details>

## Check
? $PT_{1}$ mit V = 1, T = 1 ms, $T_{A}$ = 0,25 ms. Wie groß ist $k_{y}$?
= 0,221 ±2 %
> $k_{y} = V(1 − e^{−T_{A}/T}) = 1 − e^{−0,25}$

? Gleicher Block. Wie groß ist k (Wirkung auf sich selbst)?
= 0,779 ±1 %
> $k = e^{−0,25}$

? I-Glied $x = y/(pT)$ mit T = 2 ms, $T_{A}$ = 0,5 ms. Wie groß ist $k_{y}$?
= 0,25 ±1 %
> $k_{y} = T_{A}/T$, k = 1

## Klausur
In **jeder** Aufgabe 1: **H25 A1 F1.3**, **H24 A1 F1.5**, **F25 A1 F1.4/1.5**, **F24 A1 F1.2/1.3**, **F23 A1 F1.2/1.3**, **H26 A1 F1.2/1.3**, **F26 A1 F1.2/1.3** (fehlende Koeffizienten), **F22 A1 F1.2/1.3**.
