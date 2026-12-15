# E03 · Zeitdiskrete Strecke 2. Ordnung

7 min · zurück: [E02](E02_koeffizienten.md) · weiter: [E04](E04_zd_regelung_erster_ordnung.md)

## Ziel
Für eine Strecke 2. Ordnung alle sechs Koeffizienten, das BSB mit $z^{−1}$ und Fs(z) angeben.

## Erklärung
![Allgemeines BSB einer zeitdiskreten Strecke 2. Ordnung](../../diagrams/RT_E03_strecke_z.svg)

$$Fs(z)|_{OR} = \frac{x_{1}(z)}{y(z)} = \frac{k_{y1}·z + k_{21}·k_{y2} − k_{22}·k_{y1}}{z^{2} − (k_{11} + k_{22})·z + k_{11}k_{22} − k_{12}k_{21}}$$

$$\frac{x_{2}(z)}{x_{1}(z)} = \frac{k_{y2}·z + k_{12}·k_{y1} − k_{11}·k_{y2}}{k_{y1}·z + k_{21}·k_{y2} − k_{22}·k_{y1}}$$
Abkürzungen aus der Struktur, bevor du rechnest:
- Keine Rückwirkung von $x_{1}$ auf $x_{2}$ → **$k_{12}$ = 0**.
- $x_{1}$ ist Ausgang eines **Integrierers** → **$k_{11}$ = 1**.
- $PT_{1}$-Block → $k_{22}$, $k_{y2}$ aus der Tabelle ([E02](E02_koeffizienten.md)).
- $k_{21}$ und $k_{y1}$: $x_{1}$($T_{A}$) ausrechnen, d. h. **$x_{2}$(t) integrieren**.

Beispiel $y → 1/(1 + pT_{2}) → x_{2} → 1/(pT_{1}) → x_{1}$, $α = e^{−T_{A}/T_{2}}$:
$$
k_{22} & = α,  k_{y2} = 1 − α,  k_{12} = 0,  k_{11} = 1 \\
k_{21} & = \frac{1}{T_{1}}·∫_{0}^{T_{A}} e^{−t/T_{2}} dt = \frac{T_{2}}{T_{1}}(1 − α) \\
k_{y1} & = \frac{1}{T_{1}}·∫_{0}^{T_{A}} (1 − e^{−t/T_{2}}) dt = \frac{T_{A} − T_{2}(1 − α)}{T_{1}}
$$

## Aufgabe
$T_{1}$ = 2 ms, $T_{2}$ = 1 ms, $T_{A}$ = 0,5 ms. Berechne die Koeffizienten und Fs(z).

<details><summary>Lösung</summary>

$$
α & = e^{−0,5} = 0,607 \\
k_{22} & = 0,607  k_{y2} = 0,393  k_{12} = 0  k_{11} = 1 \\
k_{21} & = 0,5·0,393 = 0,197 \\
k_{y1} & = \frac{0,5 − 0,393}{2} = 0,053
$$

$$
Fs(z) & = \frac{0,053·z + 0,197·0,393 − 0,607·0,053}{z^{2} − 1,607·z + 0,607} \\
 & = \frac{0,053·z + 0,045}{z^{2} − 1,607·z + 0,607}
$$
Der Nenner hat die Wurzel z = 1 (Integrierer!): $(z − 1)(z − 0,607)$.
</details>

## Check
? $y → 1/(1 + pT_{2}) → x_{2} → 1/(pT_{1}) → x_{1}$ mit $T_{1}$ = 4 ms, $T_{2}$ = 1 ms, $T_{A}$ = 1 ms. Wie groß ist $k_{21}$?
= 0,158 ±2 %
> $k_{21} = (T_{2}/T_{1})(1 − α)$, $α = e^{−1} = 0,368$

? Gleiche Strecke. Wie groß ist $k_{y1}$?
= 0,092 ±3 %
> $k_{y1} = (T_{A} − T_{2}(1 − α))/T_{1} = (1 − 0,632)/4$

? Warum ist hier $k_{12}$ = 0?
- [x] $x_{1}$ wirkt nicht auf $x_{2}$ zurück
- [ ] $x_{1}$ ist Ausgang eines Integrierers
- [ ] wegen der Abtastung

## Klausur
**H24 A1 F1.5–1.7**, **F25 A1 F1.4–1.6**, **F24 A1 F1.3–1.5**, **F22 A1 F1.3/1.4**, **H26 A1 F1.3/1.5**.
