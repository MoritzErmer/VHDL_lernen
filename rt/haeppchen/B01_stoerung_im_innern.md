# B01 · Störung im Innern: Störübertragungsfunktion

6 min · zurück: [A11](A11_umformregeln.md) · weiter: [B02](B02_allgemeine_form.md)

## Ziel
Fgz(p) = x/z aufstellen, wenn z mitten in der Strecke angreift, und die bleibende Regelabweichung angeben.

## Erklärung
In RT I griff die Störung am Eingang der Strecke an. In RT II greift sie **im Innern** an (Laststrom im LC-Filter, Lastmoment hinter der Ankerkreis-Dynamik). Rechenweg wie bei Fg, nur mit w = 0:

![Zustandsregelung mit Störung zwischen den Blöcken (unten: Aufschaltung, siehe B03)](../../diagrams/RT_B03_aufschaltung.svg)

$$
w & = 0:  y = −K(K_{1}x_{1} + K_{2}x_{2}) \\
x_{2} & = (1 + pT_{1})·x_{1} + z  (Block 2 rückwärts) \\
y & = (1 + pT_{2})·x_{2}
$$
Einsetzen und sortieren ergibt
$$Fgz(p) = \frac{x}{z} = −( K_{2} + \frac{1 + pT_{2}}{K} ) · Fg(p)$$
Lesart: **Störung = an den Eingang verschobenes Signal mal Fg** ([A11](A11_umformregeln.md)).

Bleibende Regelabweichung (Störsprung, [A08](A08_endwertsatz.md)):
$$Δx(∞) = Fgz(0)·z = −(K_{2} + \frac{1}{K})·K_{w}·z$$
Sie verschwindet bei einer reinen Zustandsregelung **nicht** – auch nicht für große K, solange $K_{2}$ ≠ 0.

## Aufgabe
Strecke $y → 1/(pT_{3}) → x_{3}$, dann z abziehen, dann $1/(1 + pT_{1}) → x_{1} = x$. Regelgesetz $y = K(w − K_{1}x_{1} − K_{3}x_{3})$.
1. Gib Fgz(p) als Vielfaches von Fg(p) an (Verschiebe-Trick).
2. Gibt es eine bleibende Regelabweichung?

<details><summary>Lösung</summary>

1. z an den Eingang schieben: über die $x_{3}$-Verzweigung ($+z·K_{3}$ in der Rückführung), über $1/(pT_{3})$ ($z·pT_{3}$), über K ($z·pT_{3}/K$):
$$Fgz(p) = −( K_{3} + \frac{pT_{3}}{K} ) · Fg(p)$$
2. $Fgz(0) = −K_{3}·K_{w} ≠ 0$ → ja, $Δx = −K_{3}·K_{w}·z$. Der Anteil über den Integrierer verschwindet, der über $K_{3}$ nicht. Abhilfe z. B. Rückführung von $x_{3}' = x_{3} − z$ ([B04](B04_bypass_und_rueckfuehrung.md)).
</details>

## Klausur
**H25 A2 F2.6** (Fgz in der Form $Z(p)/(1 + pT + q_{2}p^{2}T^{2} + q_{3}p^{3}T^{3})$ und bleibende Abweichung $= K_{3}·z$), **H24 A2 F2.10**, **F22 A2 F2.9**, **H22 A2 F2.2**, **F23 A1 F1.8**, **H26 A2 F2.9**.
