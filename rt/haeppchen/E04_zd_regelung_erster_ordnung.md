# E04 · Zeitdiskrete Zustandsregelung 1. Ordnung

7 min · zurück: [E03](E03_strecke_zweiter_ordnung.md) · weiter: [E05](E05_formale_entwurfsmethode.md)

## Ziel
Fg(z) aufstellen, K und $K_{1}$ für ein vorgegebenes Einschwingen berechnen und die Tabelle x(k), y(k) ausfüllen.

## Erklärung
![Zeitdiskretes Regelsystem 1. Ordnung](../../diagrams/RT_E04_zd_regelung.svg)

$$y = K(w − K_{1}x),   x = \frac{k_{y1}}{z − k_{11}} · y$$

$$Fg(z) = \frac{K·k_{y1}}{z − k_{11} + K·K_{1}·k_{y1}}$$
**Sollverhalten** aus dem kontinuierlichen Vorbild: Pol $p_{1} = −1/T$ ↦ **$z_{1} = e^{−T_{A}/T}$**. Mit $K_{w}$ = 1 (z = 1 einsetzen!):
$$Fg(z) \overset{!}{=} \frac{1 − z_{1}}{z − z_{1}}$$

$$
K·k_{y1} & = 1 − z_{1}  →  K = \frac{1 − z_{1}}{k_{y1}} \\
k_{11} − K·K_{1}·k_{y1} & = z_{1}  →  K_{1} = \frac{k_{11} − z_{1}}{1 − z_{1}}
$$
**Tabelle** (Sprung w = 1, Start in Ruhe): abwechselnd rechnen
$$
y(k) & = K·(w − K_{1}·x(k)) \\
x(k+1) & = k_{y1}·y(k) + k_{11}·x(k)
$$
Kontrolle: $x(k) = 1 − z_{1}^k$, und y läuft auf den stationären Wert $w/Fs(z=1)$.

$y_{max}$ = y(0) = K. Größeres $T_{A}$ bei gleichem $z_{1}$? Dann wird $k_{y1}$ größer → **K und $y_{max}$ kleiner** (aber erst einen längeren Schritt später wirksam).

## Aufgabe
Strecke aus [E02](E02_koeffizienten.md): $k_{y1}$ = 0,19, $k_{11}$ = 0,905, $T_{A}$ = 1 ms. Einschwingen wie kontinuierlich mit T = 1 ms.
1. $z_{1}$, K, $K_{1}$?
2. Fülle die Tabelle für k = 0 … 5.

<details><summary>Lösung</summary>

### Sollpol
$$z_{1} = e^{−T_{A}/T} = e^{−1} = 0,368$$

### K aus $K_{w}$ = 1
$$K = \frac{1 − z_{1}}{k_{y1}} = \frac{0,632}{0,19} = 3,32$$

### $K_{1}$ aus der Pollage
$$K_{1} = \frac{k_{11} − z_{1}}{1 − z_{1}} = \frac{0,905 − 0,368}{0,632} = 0,85$$

### Tabelle abwechselnd rechnen
- $y(k) = K(w − K_{1}x(k))$, dann $x(k+1) = k_{y1}y(k) + k_{11}x(k)$

| k | 0 | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|---|
| x(k) | 0 | 0,63 | 0,86 | 0,95 | 0,98 | 0,99 |
| y(k) | 3,32 | 1,54 | 0,88 | 0,64 | 0,55 | 0,52 |

### Kontrolle
- $x(k) = 1 − z_{1}^{k}$: 0,63; 0,86; 0,95 ✓
- y strebt gegen $K_{x}·x = 0,5$, $y_{max} = y(0) = K$
</details>

## Check
? Strecke $PT_{1}$: $k_{11}$ = 0,779, $k_{y1}$ = 0,442. Sollpol $z_{1}$ = 0,607 ($K_{w}$ = 1). Wie groß ist K?
= 0,889 ±2 %
> $K = (1 − z_{1})/k_{y1} = 0,393/0,442$

? Gleiche Werte. Wie groß ist $K_{1}$?
= 0,438 ±2 %
> $K_{1} = (k_{11} − z_{1})/(1 − z_{1}) = 0,172/0,393$

? Sollverhalten $PT_{1}$ mit T = 2 ms, $T_{A}$ = 1 ms. Welcher Sollpol $z_{1}$?
= 0,607 ±1 %
> $z_{1} = e^{−T_{A}/T} = e^{−0,5}$

## Klausur
**H25 A1 F1.4–1.7** (Fg,zd, Tabelle, Einfluss von $T_{A}$, $T_{A}$,min), **F23 A1 F1.6/1.7**, **H23 A1 F1.5/1.6**.
