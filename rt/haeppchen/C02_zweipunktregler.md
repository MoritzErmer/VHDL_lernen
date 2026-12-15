# C02 · Zweipunktregler: Stabilität

7 min · zurück: [C01](C01_begrenzung_windup.md) · weiter: [C03](C03_unmittelbares_einschwingen.md)

## Ziel
Mit den Kriterien aus der Vorlesung entscheiden, ob ein Zweipunktregelsystem stabil ist.

## Erklärung
![Struktur eines Zweipunktregelsystems](../../diagrams/RT_C02_zweipunkt.svg)

Nur x wird erfasst, das Stellglied kennt nur $y_{1}$ und $y_{2}$ (verlustarm in der Leistungselektronik). Stabilität nach Ljapunow: P-Regler mit **k → ∞** betrachten. Strecke:
$$
Fs(p) & = \frac{b(p)}{a(p)} = \frac{b_{1} + b_{2}p + … + b_{m+1}p^{m}}{a_{1} + a_{2}p + … + a_{n+1}p^{n}} \\
d_{0} & = \frac{b_{m+1}}{a_{n+1}}  d_{1} = \frac{b_{m} − d_{0}·a_{n}}{a_{n+1}}
$$
**K.-o.-Kriterien**: $n − m ≥ 3$ → nie stabil. Eine Nullstelle von b(p) mit Re > 0 → nie stabil.

| Kriterium | anwendbar wenn | stabil wenn |
|---|---|---|
| 1 | alle Nullstellen von b(p) mit Re < 0, oder b(p) = 1 | n−m = 1: $d_{0} > 0$; n−m = 2: $d_{0} > 0$ und $d_{1} < 0$ |
| 2 | eine Nullstelle mit Re = 0 (rein imaginär) | Ortskurve Fs(jω): für ω > 0 untere, für ω < 0 obere Halbebene |
| 3 | eine Nullstelle genau bei p = 0 | es gibt ein q (−∞ < q < ∞), sodass $(1 + q·jω)·Fs(jω)$ für alle ω keinen negativen Realteil hat |

Fast immer in der Klausur: **Kriterium 1**.

## Aufgabe
1. $Fs(p) = (1 + pT_{2}) / (1 + V_{x} + p(T_{2} + V_{x}T_{3}) + p^{2}T_{2}T_{3})$. Stabil?
2. $Fs(p) = 1 / (1 + V_{x} + p(T_{2} + V_{x}T_{3}) + p^{2}T_{2}T_{3})$. Stabil?

<details><summary>Lösung</summary>

1. Nullstelle $p = −1/T_{2}$ (Re < 0) → Kriterium 1. m = 1, n = 2, n − m = 1:
   $d_{0} = b_{2}/a_{3} = T_{2}/(T_{2}T_{3}) = 1/T_{3} > 0$ → **stabil**.
2. b(p) = 1 → Kriterium 1, m = 0, n − m = 2. Es gibt kein $b_{0}$, also $b_{m}$ = 0:
$$
d_{0} & = \frac{b_{1}}{a_{3}} = \frac{1}{T_{2}T_{3}} > 0 \\
d_{1} & = \frac{0 − d_{0}·a_{2}}{a_{3}} = −\frac{T_{2} + V_{x}T_{3}}{(T_{2}T_{3})^{2}} < 0
$$
   → **stabil** (beide Bedingungen erfüllt). Aber n − m = 2 → nicht unmittelbar einschwingend ([C03](C03_unmittelbares_einschwingen.md)).
</details>

## Check
? Strecke mit n − m = 3. Zweipunktregelung stabil?
- [ ] ja, wenn $d_{0}$ > 0
- [x] nie stabil
- [ ] nur mit Hysterese
> K.-o.-Kriterium: Polüberschuss ≥ 3.

? $Fs(p) = 2/(1 + 3p + 2p^{2})$. Wie groß ist $d_{1}$?
= -1,5 ±1 %
> $d_{0} = b_{1}/a_{3} = 2/2 = 1$, $d_{1} = (0 − 1·3)/2 = −1,5$ → stabil ($d_{0} > 0$, $d_{1} < 0$)

? Welches Kriterium nimmst du, wenn alle Nullstellen von b(p) negativen Realteil haben?
- [x] Kriterium 1 ($d_{0}$, $d_{1}$)
- [ ] Kriterium 2 (Ortskurve)
- [ ] Kriterium 3 (q-Kriterium)

## Klausur
**F24 A2 F2.3**, **H24 A2 F2.3** und **F2.5**, **F26 A2 F2.2/2.11**, **H26 A2 F2.2**, **F22 A2 F2.3**.
