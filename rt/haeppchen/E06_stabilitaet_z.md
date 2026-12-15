# E06 · Stabilität im z-Bereich und zurück nach p

5 min · zurück: [E05](E05_formale_entwurfsmethode.md) · weiter: [E07](E07_synchronisierte_ausgabe.md)

## Ziel
Pole in z beurteilen und in kontinuierliche Pole p umrechnen.

## Erklärung
| Pole von Fg(z) | Verhalten |
|---|---|
| alle `|z| < 1` | stabil |
| einer `|z| = 1`, keiner > 1 | labil (grenzstabil) |
| einer `|z| > 1` | instabil |

Lage und Einschwingen: reell positiv `0 < z < 1` → exponentiell; komplex → abklingende Schwingung; reell negativ → Vorzeichenwechsel von Schritt zu Schritt; z = 0 → nach endlich vielen Schritten fertig.

**Zurück nach p** (`z = e^(pT_A)`):
```
z = r·e^(jφ),   r = √(a² + b²),   φ = arctan(b/a)
Re{p} = ln(r)/T_A,     Im{p} = φ/T_A
```
Endwert im z-Bereich: **z = 1** einsetzen (entspricht p = 0).

## Aufgabe
Ohne Gegenmaßnahme ergibt die Rechentotzeit ([E07](E07_synchronisierte_ausgabe.md)) `Fg(z) = K·k_y1/(z² − k₁₁z + K·K₁·k_y1)` mit `k₁₁ = 0,905`, `K·K₁·k_y1 = 0,536`, T_A = 1 ms.
1. Pole? Stabil?
2. Zugehörige Pole in p?

<details><summary>Lösung</summary>

1. `z = 0,452 ± j·√(0,536 − 0,452²) = 0,45 ± j0,58`, `|z| = 0,73 < 1` → stabil, gedämpfte Schwingung.
2. `φ = arctan(0,58/0,45) = 0,91`:
```
Re{p} = ln(0,73)/1 ms = −315 s⁻¹
Im{p} = ±0,91/1 ms = ±910 s⁻¹
```
</details>

## Klausur
**H25 A1 F1.8/1.9** (Pole runden, Stabilität, „Umformen einer komplexen Zahl … erleichtert die Transformation“), **F24 A1 F1.8**.
