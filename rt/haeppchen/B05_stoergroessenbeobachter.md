# B05 · Störgrößenbeobachter

7 min · zurück: [B04](B04_bypass_und_rueckfuehrung.md) · weiter: [B06](B06_parameterschwankung.md)

## Ziel
Einen Störgrößenbeobachter in allgemeiner Form zeichnen und $T_{I}$, $g_{1}$, $g_{2}$ … per Koeffizientenvergleich bestimmen.

## Erklärung
Zwei Wege, z nachzubilden: **Methode 1** die Entstehung von z nachrechnen (schnell, aber nur bei genauer Kenntnis), **Methode 2** z aus seiner **Wirkung** auf die Strecke schätzen: der Beobachter.

Voraussetzung: z greift **am Eingang** der beobachteten Teilstrecke an. Diese hat $x/e = 1/a(p)$ mit $a(p) = a_{1} + a_{2}p + … + a_{n+1}p^{n}$.

![Störgrößenbeobachter für eine Teilstrecke 1. Ordnung](../../diagrams/RT_B05_beobachter.svg)

Aufbau (allgemeine Form):
- Modell der Teilstrecke aus n Integrierern $1/(pT_{m})$ mit Rückführungen $a_{1}, a_{2}/T_{m}, …, a_{n}/T_{m}^{n−1}$ – mit **$T_{m} = ^{n}√a_{n+1}$**.
- Fehler $x_{B} − x$ geht über $g_{1}, g_{2}/T_{m}, …, g_{n}/T_{m}^{n−1}$ vor die Integrierer (Minus).
- Und über den **Beobachterintegrierer $1/(pT_{I})$** an die Stelle, wo z angreift. Sein Ausgang ist **$z_{B}$**.

Ergebnis (gilt immer, egal wie a(p) aussieht):
$$\frac{z_{B}}{z} = \frac{1}{1 + pT_{I}·( a(p) + g(p) )}   mit   g(p) = g_{1} + g_{2}p + … + g_{n}p^{n−1}$$
Gleichsetzen mit $1/(1 + pT_{B} + q_{2}B p^{2}T_{B}^{2} + …)$. Der Beobachter ist ein Rechenmodell, also darf **$T_{B}$ kleiner** als die Streckenzeitkonstanten sein.

## Aufgabe
Teilstrecke $x/e = 1/(1 + pT_{1})$, $T_{1}$ = 10 ms. Gefordert: $z_{B}/z = 1/(1 + pT_{B} + 0,5·p^{2}T_{B}^{2})$ mit $T_{B}$ = 1 ms.
1. $T_{m}$ = ?
2. Bestimme $T_{I}$ und $g_{1}$.

<details><summary>Lösung</summary>

### $T_{m}$ ablesen
- $a(p) = 1 + pT_{1}$, n = 1 → $T_{m} = a_{2} = T_{1} = 10$ ms

### Beobachter-ÜF aufstellen
$$\frac{z_{B}}{z} = \frac{1}{1 + pT_{I}(1 + g_{1}) + p^{2}T_{I}T_{1}}$$

### $p^{2}$: $T_{I}$
$$T_{I}T_{1} = 0,5·T_{B}^{2}  →  T_{I} = \frac{0,5·1 ms^{2}}{10 ms} = 0,05 ms$$

### $p^{1}$: $g_{1}$
$$T_{I}(1 + g_{1}) = T_{B}  →  g_{1} = \frac{T_{B}}{T_{I}} − 1 = 19$$

### Probe
- $p^{0}$: 1 → $z_{B} = z$ stationär ✓
</details>

## Klausur
**H25 A2 F2.8/2.9** (Beobachter zeichnen, $T_{m}$ angeben, $z_{B}$/z berechnen), **F24 A2 F2.8/2.9**, **F26 A2 F2.8/2.9/2.10**, **F22 A2 F2.11**, **H22 A2 F2.9**, zeitdiskret **H23 A1 F1.11**.
