# E07 · Synchronisierte Stellgrößenausgabe (Rechentotzeit)

6 min · zurück: [E06](E06_stabilitaet_z.md)

## Ziel
Die Rechentotzeit als zusätzlichen Verzögerer berücksichtigen und wieder frei einstellbares Einschwingen erreichen.

## Erklärung
Der Rechner braucht Zeit. **Synchronisierte Ausgabe**: y wird erst zum **nächsten** Abtastzeitpunkt ausgegeben → zusätzliches $z^{−1}$ hinter dem RRG. Die Ordnung steigt um 1.

Ohne Maßnahme: 2 Pole, aber nur K und $K_{1}$ → das Einschwingen ist **nicht mehr frei einstellbar** (oft Schwingen, [E06](E06_stabilitaet_z.md)).

**Maßnahme**: Die ausgegebene Stellgröße y (der Ausgang des Verzögerers) wird **als weitere Zustandsgröße** mit $K_{2}$ zurückgeführt. Sie liegt im Rechner schon diskret vor → **keine zusätzliche Abtasteinheit** nötig. Parameterbilanz wieder ausgeglichen.
$$y_{c} = K(w − K_{1}x − K_{2}y),   y = z^{−1}·y_{c}$$

$$Fg(z) = \frac{K·k_{y1}}{z^{2} + (K·K_{2} − k_{11})·z + K·K_{1}·k_{y1} − K·K_{2}·k_{11}}$$
Doppelpol $z_{1}$, $K_{w}$ = 1:
$$
K & = \frac{(1 − z_{1})^{2}}{k_{y1}} \\
K_{2} & = \frac{k_{11} − 2z_{1}}{K} \\
K_{1} & = \frac{z_{1}^{2} + K·K_{2}·k_{11}}{K·k_{y1}}
$$

## Aufgabe
$k_{y1}$ = 0,19, $k_{11}$ = 0,905, $z_{1}$ = 0,368. Berechne K, $K_{2}$, $K_{1}$.

<details><summary>Lösung</summary>

$$
K & = \frac{0,632^{2}}{0,19} = 2,10 \\
K_{2} & = \frac{0,905 − 0,736}{2,10} = 0,08 \\
K_{1} & = \frac{0,135 + 2,10·0,08·0,905}{2,10·0,19} = 0,72
$$
</details>

## Check
? Was ändert die synchronisierte Stellgrößenausgabe?
- [x] zusätzliches $z^{−1}$ hinter dem RRG, Ordnung +1
- [ ] die Abtastzeit halbiert sich
- [ ] nichts, nur die Rechenzeit
> Maßnahme: y als weitere Zustandsgröße mit $K_{2}$ zurückführen.

? $k_{11}$ = 0,779, $k_{y1}$ = 0,442, Doppelpol $z_{1}$ = 0,607. Wie groß ist K?
= 0,35 ±2 %
> $K = (1 − z_{1})^{2}/k_{y1} = 0,155/0,442$

? Gleiche Werte. Wie groß ist $K_{2}$?
= -1,24 ±2 %
> $K_{2} = (k_{11} − 2z_{1})/K = (0,779 − 1,213)/0,35$

## Klausur
**H25 A1 F1.8–1.11**, **H24 A1 F1.11/1.12**, **F24 A1 F1.11**, **F22 A1 F1.11/1.12** („Problem durch Rechentotzeit“, „Maßnahme“).
