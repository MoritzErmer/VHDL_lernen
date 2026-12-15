# C02 · Zweipunktregler: Stabilität

7 min · zurück: [C01](C01_begrenzung_windup.md) · weiter: [C03](C03_unmittelbares_einschwingen.md)

## Ziel
Mit den Kriterien aus der Vorlesung entscheiden, ob ein Zweipunktregelsystem stabil ist.

## Erklärung
![Struktur eines Zweipunktregelsystems](../../diagrams/RT_C02_zweipunkt.svg)

Nur x wird erfasst, das Stellglied kennt nur y₁ und y₂ (verlustarm in der Leistungselektronik). Stabilität nach Ljapunow: P-Regler mit **k → ∞** betrachten. Strecke:
```
Fs(p) = b(p)/a(p) = (b₁ + b₂p + … + bₘ₊₁pᵐ) / (a₁ + a₂p + … + aₙ₊₁pⁿ)
d₀ = bₘ₊₁/aₙ₊₁        d₁ = (bₘ − d₀·aₙ)/aₙ₊₁
```
**K.-o.-Kriterien**: `n − m ≥ 3` → nie stabil. Eine Nullstelle von b(p) mit Re > 0 → nie stabil.

| Kriterium | anwendbar wenn | stabil wenn |
|---|---|---|
| 1 | alle Nullstellen von b(p) mit Re < 0, oder b(p) = 1 | n−m = 1: `d₀ > 0`; n−m = 2: `d₀ > 0` und `d₁ < 0` |
| 2 | eine Nullstelle mit Re = 0 (rein imaginär) | Ortskurve Fs(jω): für ω > 0 untere, für ω < 0 obere Halbebene |
| 3 | eine Nullstelle genau bei p = 0 | es gibt ein q (−∞ < q < ∞), sodass `(1 + q·jω)·Fs(jω)` für alle ω keinen negativen Realteil hat |

Fast immer in der Klausur: **Kriterium 1**.

## Aufgabe
1. `Fs(p) = (1 + pT₂) / (1 + Vₓ + p(T₂ + VₓT₃) + p²T₂T₃)`. Stabil?
2. `Fs(p) = 1 / (1 + Vₓ + p(T₂ + VₓT₃) + p²T₂T₃)`. Stabil?

<details><summary>Lösung</summary>

1. Nullstelle `p = −1/T₂` (Re < 0) → Kriterium 1. m = 1, n = 2, n − m = 1:
   `d₀ = b₂/a₃ = T₂/(T₂T₃) = 1/T₃ > 0` → **stabil**.
2. b(p) = 1 → Kriterium 1, m = 0, n − m = 2. Es gibt kein b₀, also bₘ = 0:
```
d₀ = b₁/a₃ = 1/(T₂T₃) > 0
d₁ = (0 − d₀·a₂)/a₃ = −(T₂ + VₓT₃)/(T₂T₃)² < 0
```
   → **stabil** (beide Bedingungen erfüllt). Aber n − m = 2 → nicht unmittelbar einschwingend ([C03](C03_unmittelbares_einschwingen.md)).
</details>

## Klausur
**F24 A2 F2.3**, **H24 A2 F2.3** und **F2.5**, **F26 A2 F2.2/2.11**, **H26 A2 F2.2**, **F22 A2 F2.3**.
