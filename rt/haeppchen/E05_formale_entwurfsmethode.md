# E05 · Formale Entwurfsmethode

8 min · zurück: [E04](E04_zd_regelung_erster_ordnung.md) · weiter: [E06](E06_stabilitaet_z.md)

## Ziel
Ein zeitdiskretes Zustandsregelsystem höherer Ordnung über die zentrale Zustandsgröße x_C auslegen.

## Erklärung
Fs(z) hat einen **Zähler** (anders als bei kontinuierlichen Strecken) – deshalb der formale Weg:

1. **Fs(z) normieren**: Zähler und Nenner durch `B = b₁ + b₂ + … ` teilen, sodass die Zählerkoeffizienten in Summe **1** ergeben:
   `Fs(z) = (b₁ + b₂z + …)/(a₁ + a₂z + … + aₙ₊₁zⁿ)` mit `Σb = 1`.
2. **Zentrale Zustandsgröße**: `x_C/y = 1/(a₁ + a₂z + … + aₙ₊₁zⁿ)`, dann ist `x₁ = (b₁ + b₂z + …)·x_C`.
3. Rückführung umschreiben: `K₁x₁ + K₂x₂ + … = C₁x_C + C₂z·x_C + … + Cₙzⁿ⁻¹x_C`, damit
```
 x_C                       1
 ─── = ───────────────────────────────────────────────────
  w    (C₁ + a₁/K) + (C₂ + a₂/K)·z + … + (aₙ₊₁/K)·zⁿ
```
4. **Koeffizientenvergleich** mit dem Sollnenner, z. B. Doppelpol: `(z − z₁)²/(1 − z₁)²` (K_w = 1, denn x₁/x_C ist bei z = 1 gleich 1):
```
aₙ₊₁/K = 1/(1 − z₁)²  →  K
C₂ + a₂/K = −2z₁/(1 − z₁)²   →  C₂
C₁ + a₁/K = z₁²/(1 − z₁)²    →  C₁
```
5. **K₁, K₂ zurückrechnen**: x₁ und x₂ als Polynom in z mal x_C ausdrücken und Koeffizienten von z⁰, z¹ vergleichen.
6. Der Zähler von Fg(z) bleibt der Streckenzähler – K und Cᵢ ändern ihn nicht.

## Aufgabe
Strecke aus [E03](E03_strecke_zweiter_ordnung.md): `Fs(z) = (0,045 + 0,053z)/(0,607 − 1,607z + z²)`, außerdem `x₂/x_C = 0,393(z − 1)/B`. Doppelpol `z₁ = e^(−T_A/T) = 0,607`.
Bestimme K, C₁, C₂, K₁, K₂.

<details><summary>Lösung</summary>

```
B = 0,0984:  b₁ = 0,459, b₂ = 0,541
a₁ = 6,17, a₂ = −16,33, a₃ = 10,17     (alles durch B)
K  = a₃·(1 − z₁)² = 10,17·0,155 = 1,57
C₂ = −2z₁/(1 − z₁)² − a₂/K = −7,86 + 10,40 = 2,54
C₁ = z₁²/(1 − z₁)² − a₁/K  =  2,38 − 3,92 = −1,54

K₁x₁ + K₂x₂ = K₁(b₁ + b₂z)x_C + K₂·(0,393/B)(z − 1)x_C
z⁰ + z¹:  K₁(b₁ + b₂) = C₁ + C₂   →  K₁ = 1,00
z¹:       K₁b₂ + K₂·4,0 = C₂      →  K₂ = (2,54 − 0,54)/4,0 = 0,50
```
K₁ = 1 ist kein Zufall: Die Strecke integriert, also muss stationär `w = x₁` gelten.
</details>

## Klausur
Seit 2022 fester Bestandteil: **H24 A1 F1.8–1.10** (Teil 1–3), **F25 A1 F1.7–1.9**, **F24 A1 F1.6**, **F22 A1 F1.6/1.7**, **H26 A1 F1.6/1.7** (BSB mit x_C).
