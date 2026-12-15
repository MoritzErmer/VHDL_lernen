# E04 · Zeitdiskrete Zustandsregelung 1. Ordnung

7 min · zurück: [E03](E03_strecke_zweiter_ordnung.md) · weiter: [E05](E05_formale_entwurfsmethode.md)

## Ziel
Fg(z) aufstellen, K und K₁ für ein vorgegebenes Einschwingen berechnen und die Tabelle x(k), y(k) ausfüllen.

## Erklärung
![Zeitdiskretes Regelsystem 1. Ordnung](../../diagrams/RT_E04_zd_regelung.svg)

```
y = K(w − K₁x),   x = k_y1/(z − k₁₁) · y

            K·k_y1
Fg(z) = ─────────────────────
         z − k₁₁ + K·K₁·k_y1
```
**Sollverhalten** aus dem kontinuierlichen Vorbild: Pol `p₁ = −1/T` ↦ **`z₁ = e^(−T_A/T)`**. Mit K_w = 1 (z = 1 einsetzen!):
```
           1 − z₁
Fg(z) =! ────────
           z − z₁

K·k_y1 = 1 − z₁              →  K  = (1 − z₁)/k_y1
k₁₁ − K·K₁·k_y1 = z₁          →  K₁ = (k₁₁ − z₁)/(1 − z₁)
```
**Tabelle** (Sprung w = 1, Start in Ruhe): abwechselnd rechnen
```
y(k)   = K·(w − K₁·x(k))
x(k+1) = k_y1·y(k) + k₁₁·x(k)
```
Kontrolle: `x(k) = 1 − z₁^k`, und y läuft auf den stationären Wert `w/Fs(z=1)`.

y_max = y(0) = K. Größeres T_A bei gleichem z₁? Dann wird k_y1 größer → **K und y_max kleiner** (aber erst einen längeren Schritt später wirksam).

## Aufgabe
Strecke aus [E02](E02_koeffizienten.md): k_y1 = 0,19, k₁₁ = 0,905, T_A = 1 ms. Einschwingen wie kontinuierlich mit T = 1 ms.
1. z₁, K, K₁?
2. Fülle die Tabelle für k = 0 … 5.

<details><summary>Lösung</summary>

1. `z₁ = e^(−1) = 0,37`, `K = 0,632/0,19 = 3,32`, `K₁ = (0,905 − 0,368)/0,632 = 0,85`
2.
| k | 0 | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|---|
| x(k) | 0 | 0,63 | 0,86 | 0,95 | 0,98 | 0,99 |
| y(k) | 3,32 | 1,54 | 0,88 | 0,64 | 0,55 | 0,52 |

y strebt gegen `Kₓ·x = 0,5`.
</details>

## Klausur
**H25 A1 F1.4–1.7** (Fg,zd, Tabelle, Einfluss von T_A, T_A,min), **F23 A1 F1.6/1.7**, **H23 A1 F1.5/1.6**.
