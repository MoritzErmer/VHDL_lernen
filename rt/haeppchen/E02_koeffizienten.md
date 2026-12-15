# E02 · Differenzengleichung und Koeffizienten k_y, k_μν

7 min · zurück: [E01](E01_abtastung.md) · weiter: [E03](E03_strecke_zweiter_ordnung.md)

## Ziel
Für eine Strecke die Differenzengleichungen aufstellen und die Koeffizienten aus Sprung- und Anfangswertantworten berechnen.

## Erklärung
Das zeitdiskrete Modell = S&H + Strecke + Abtaster. Es trifft die echten Werte **exakt** zu den Abtastzeitpunkten:
```
x₁(k) = k_y1·y(k−1) + k₁₁·x₁(k−1) + k₂₁·x₂(k−1) + …
x₂(k) = k_y2·y(k−1) + k₁₂·x₁(k−1) + k₂₂·x₂(k−1) + …
```
Index: **k_μν** = Wirkung von x_μ (alt) auf x_ν (neu).

Bestimmung:
- **k_yν** = x_ν(T_A) bei **Sprung y = 1**, alle Anfangswerte 0.
- **k_μν** = x_ν(T_A) bei **y = 0** und **x_μ(0) = 1**, alle anderen 0.

Die zwei Standardfälle (auf den Spickzettel!):
| Block | k_y | k (sich selbst) |
|---|---|---|
| PT₁: `x = V·y/(1 + pT)` | `V·(1 − e^(−T_A/T))` | `e^(−T_A/T)` |
| I: `x = y/(pT)` | `T_A/T` | `1` |

Achtung bei `x/y = 1/(Kₓ + pT₁)`: das ist PT₁ mit `V = 1/Kₓ` und `T = T₁/Kₓ`.

z-Transformation: `x₁(z) = z⁻¹·(k_y1·y(z) + k₁₁·x₁(z))` →
```
Fs(z) = x₁/y = k_y1 / (z − k₁₁)
```

## Aufgabe
`x/y = 1/(Kₓ + pT₁)` mit Kₓ = 0,5, T₁ = 5 ms, T_A = 1 ms. Bestimme k_y1 und k₁₁ (2 Nachkommastellen) und Fs(z).

<details><summary>Lösung</summary>

PT₁ mit V = 2, T = T₁/Kₓ = 10 ms:
```
k₁₁ = e^(−1/10) = 0,90
k_y1 = 2·(1 − 0,905) = 0,19
Fs(z) = 0,19/(z − 0,90)
```
</details>

## Klausur
In **jeder** Aufgabe 1: **H25 A1 F1.3**, **H24 A1 F1.5**, **F25 A1 F1.4/1.5**, **F24 A1 F1.2/1.3**, **F23 A1 F1.2/1.3**, **H26 A1 F1.2/1.3**, **F26 A1 F1.2/1.3** (fehlende Koeffizienten), **F22 A1 F1.2/1.3**.
