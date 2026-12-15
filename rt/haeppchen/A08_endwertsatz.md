# A08 · Endwertsatz: wohin läuft x?

5 min · zurück: [A07](A07_koeffizientenvergleich.md) · weiter: [A09](A09_maximale_stellgroesse.md)

## Ziel
Den eingeschwungenen Wert von x nach einem Sprung von w oder z ausrechnen.

## Erklärung
Endwertsatz der Laplace-Transformation:
$$x(t→∞) = \lim_{p→0} p·x(p)   \text{mit Sprung}   w(p) = \frac{w}{p}$$
Für einen Sprung kürzt sich das p, es bleibt: **einfach p = 0 einsetzen**.
$$x(∞) = Fg(0)·w + Fgz(0)·z  (Überlagerungssatz)$$
- $Fg(0) = K_{w}$: deshalb heißt $K_{w}$ „Führungsbeiwert im stationären Zustand“.
- $Fgz(0) ≠ 0$ bedeutet **bleibende Regelabweichung** durch die Störung.
- Voraussetzung: das System ist stabil ([A10](A10_stabilitaet.md)).

Achtung bei I-Gliedern in der Strecke: Bei p = 0 wird $1/(pT)$ unendlich. Immer **erst** Fg(p) vollständig aufstellen und kürzen, **dann** p = 0 setzen.

## Aufgabe
Aus [A07](A07_koeffizientenvergleich.md): K = 10, $K_{1}$ = 0,82, $K_{2}$ = 0,08. Zwischen $x_{2}$ und dem zweiten Block greift die Störung z (mit Minus) an. Die Störübertragungsfunktion ist
$$Fgz(p) = −( K_{2} + \frac{1 + pT_{2}}{K} ) · Fg(p)$$
Wie groß ist x(∞) für w = 1 und einen Störsprung z = 0,5?

<details><summary>Lösung</summary>

$$
Fg(0) & = K_{w} = 1 \\
Fgz(0) & = −(0,08 + \frac{1}{10})·1 = −0,18 \\
x(∞) & = 1·1 − 0,18·0,5 = 0,91
$$
Die Zustandsregelung ohne I-Anteil hat eine bleibende Regelabweichung von 0,09. Abhilfe: [B03](B03_stoergroessenaufschaltung.md), [B04](B04_bypass_und_rueckfuehrung.md).
</details>

## Klausur
„Bestimmen Sie die bleibende Regelabweichung“: **H25 A2 F2.6**, **H24 A2 F2.10**, **H22 A2 F2.3**, **F23 A1 F1.9**, **H26 A2 F2.5**, Stellreserve per Endwertsatz **H24 A2 F2.4**.
