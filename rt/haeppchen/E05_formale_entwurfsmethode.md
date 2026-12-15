# E05 · Formale Entwurfsmethode

8 min · zurück: [E04](E04_zd_regelung_erster_ordnung.md) · weiter: [E06](E06_stabilitaet_z.md)

## Ziel
Ein zeitdiskretes Zustandsregelsystem höherer Ordnung über die zentrale Zustandsgröße $x_{C}$ auslegen.

## Erklärung
Fs(z) hat einen **Zähler** (anders als bei kontinuierlichen Strecken) – deshalb der formale Weg:

1. **Fs(z) normieren**: Zähler und Nenner durch $B = b_{1} + b_{2} + …$ teilen, sodass die Zählerkoeffizienten in Summe **1** ergeben:
   $Fs(z) = (b_{1} + b_{2}z + …)/(a_{1} + a_{2}z + … + a_{n+1}z^{n})$ mit $Σb = 1$.
2. **Zentrale Zustandsgröße**: $x_{C}/y = 1/(a_{1} + a_{2}z + … + a_{n+1}z^{n})$, dann ist $x_{1} = (b_{1} + b_{2}z + …)·x_{C}$.
3. Rückführung umschreiben: $K_{1}x_{1} + K_{2}x_{2} + … = C_{1}x_{C} + C_{2}z·x_{C} + … + C_{n}z^{n−1}x_{C}$, damit
$$\frac{x_{C}}{w} = \frac{1}{(C_{1} + a_{1}/K) + (C_{2} + a_{2}/K)·z + … + (a_{n+1}/K)·z^{n}}$$
4. **Koeffizientenvergleich** mit dem Sollnenner, z. B. Doppelpol: $(z − z_{1})^{2}/(1 − z_{1})^{2}$ ($K_{w}$ = 1, denn $x_{1}$/$x_{C}$ ist bei z = 1 gleich 1):
$$
\frac{a_{n+1}}{K} & = \frac{1}{(1 − z_{1})^{2}}  →  K \\
C_{2} + \frac{a_{2}}{K} & = −\frac{2z_{1}}{(1 − z_{1})^{2}}  →  C_{2} \\
C_{1} + \frac{a_{1}}{K} & = \frac{z_{1}^{2}}{(1 − z_{1})^{2}}  →  C_{1}
$$
5. **$K_{1}$, $K_{2}$ zurückrechnen**: $x_{1}$ und $x_{2}$ als Polynom in z mal $x_{C}$ ausdrücken und Koeffizienten von $z^{0}$, $z^{1}$ vergleichen.
6. Der Zähler von Fg(z) bleibt der Streckenzähler – K und $C_{i}$ ändern ihn nicht.

## Aufgabe
Strecke aus [E03](E03_strecke_zweiter_ordnung.md): $Fs(z) = (0,045 + 0,053z)/(0,607 − 1,607z + z^{2})$, außerdem $x_{2}/x_{C} = 0,393(z − 1)/B$. Doppelpol $z_{1} = e^{−T_{A}/T} = 0,607$.
Bestimme K, $C_{1}$, $C_{2}$, $K_{1}$, $K_{2}$.

<details><summary>Lösung</summary>

$$
B & = 0,0984:  b_{1} = 0,459, b_{2} = 0,541 \\
a_{1} & = 6,17, a_{2} = −16,33, a_{3} = 10,17  (alles durch B) \\
K & = a_{3}·(1 − z_{1})^{2} = 10,17·0,155 = 1,57 \\
C_{2} & = −\frac{2z_{1}}{(1 − z_{1})^{2}} − \frac{a_{2}}{K} = −7,86 + 10,40 = 2,54 \\
C_{1} & = \frac{z_{1}^{2}}{(1 − z_{1})^{2}} − \frac{a_{1}}{K}  =  2,38 − 3,92 = −1,54
$$

$$
K_{1}x_{1} + K_{2}x_{2} & = K_{1}(b_{1} + b_{2}z)x_{C} + K_{2}·(\frac{0,393}{B})(z − 1)x_{C} \\
z^{0} + z^{1}:  K_{1}(b_{1} + b_{2}) & = C_{1} + C_{2}  →  K_{1} = 1,00 \\
z^{1}:  K_{1}b_{2} + K_{2}·4,0 & = C_{2}  →  K_{2} = \frac{2,54 − 0,54}{4,0} = 0,50
$$
$K_{1}$ = 1 ist kein Zufall: Die Strecke integriert, also muss stationär $w = x_{1}$ gelten.
</details>

## Klausur
Seit 2022 fester Bestandteil: **H24 A1 F1.8–1.10** (Teil 1–3), **F25 A1 F1.7–1.9**, **F24 A1 F1.6**, **F22 A1 F1.6/1.7**, **H26 A1 F1.6/1.7** (BSB mit $x_{C}$).
