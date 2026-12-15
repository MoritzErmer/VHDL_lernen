# E06 · Stabilität im z-Bereich und zurück nach p

5 min · zurück: [E05](E05_formale_entwurfsmethode.md) · weiter: [E07](E07_synchronisierte_ausgabe.md)

## Ziel
Pole in z beurteilen und in kontinuierliche Pole p umrechnen.

## Erklärung
| Pole von Fg(z) | Verhalten |
|---|---|
| alle $\vert z\vert < 1$ | stabil |
| einer $\vert z\vert = 1$, keiner > 1 | labil (grenzstabil) |
| einer $\vert z\vert > 1$ | instabil |

Lage und Einschwingen: reell positiv $0 < z < 1$ → exponentiell; komplex → abklingende Schwingung; reell negativ → Vorzeichenwechsel von Schritt zu Schritt; z = 0 → nach endlich vielen Schritten fertig.

**Zurück nach p** ($z = e^{pT_{A}}$):
$$
z & = r·e^{jφ},  r = √(a^{2} + b^{2}),  φ = arctan(\frac{b}{a}) \\
Re\{p\} & = \frac{ln(r)}{T_{A}},  Im\{p\} = \frac{φ}{T_{A}}
$$
Endwert im z-Bereich: **z = 1** einsetzen (entspricht p = 0).

## Aufgabe
Ohne Gegenmaßnahme ergibt die Rechentotzeit ([E07](E07_synchronisierte_ausgabe.md)) $Fg(z) = K·k_{y1}/(z^{2} − k_{11}z + K·K_{1}·k_{y1})$ mit $k_{11} = 0,905$, $K·K_{1}·k_{y1} = 0,536$, $T_{A}$ = 1 ms.
1. Pole? Stabil?
2. Zugehörige Pole in p?

<details><summary>Lösung</summary>

1. $z = 0,452 ± j·√(0,536 − 0,452^{2}) = 0,45 ± j0,58$, $|z| = 0,73 < 1$ → stabil, gedämpfte Schwingung.
2. $φ = arctan(0,58/0,45) = 0,91$:
$$
Re\{p\} & = \frac{ln(0,73)}{1} ms = −315 s^{−1} \\
Im\{p\} & = ±\frac{0,91}{1} ms = ±910 s^{−1}
$$
</details>

## Check
? Pol bei z = 0,5 ± 0,5j. Betrag r?
= 0,707 ±1 %
> $r = √(0,25 + 0,25)$ < 1 → stabil

? Gleicher Pol, $T_{A}$ = 1 ms. Realteil von p in 1/s?
= -347 ±2 %
> $Re\{p\} = ln(r)/T_{A} = ln(0,707)/0,001$

? Pol bei z = −0,4. Wie sieht die Sprungantwort aus?
- [ ] exponentiell ohne Überschwingen
- [x] Vorzeichenwechsel von Schritt zu Schritt (abklingend)
- [ ] instabil

## Klausur
**H25 A1 F1.8/1.9** (Pole runden, Stabilität, „Umformen einer komplexen Zahl … erleichtert die Transformation“), **F24 A1 F1.8**.
