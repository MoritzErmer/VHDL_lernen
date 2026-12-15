# E03 · Zeitdiskrete Strecke 2. Ordnung

7 min · zurück: [E02](E02_koeffizienten.md) · weiter: [E04](E04_zd_regelung_erster_ordnung.md)

## Ziel
Für eine Strecke 2. Ordnung alle sechs Koeffizienten, das BSB mit z⁻¹ und Fs(z) angeben.

## Erklärung
![Allgemeines BSB einer zeitdiskreten Strecke 2. Ordnung](../../diagrams/RT_E03_strecke_z.svg)

```
            x₁(z)     k_y1·z + k₂₁·k_y2 − k₂₂·k_y1
Fs(z)|OR = ────── = ──────────────────────────────────────
            y(z)     z² − (k₁₁ + k₂₂)·z + k₁₁k₂₂ − k₁₂k₂₁

x₂(z)     k_y2·z + k₁₂·k_y1 − k₁₁·k_y2
───── = ──────────────────────────────
x₁(z)     k_y1·z + k₂₁·k_y2 − k₂₂·k_y1
```
Abkürzungen aus der Struktur, bevor du rechnest:
- Keine Rückwirkung von x₁ auf x₂ → **k₁₂ = 0**.
- x₁ ist Ausgang eines **Integrierers** → **k₁₁ = 1**.
- PT₁-Block → k₂₂, k_y2 aus der Tabelle ([E02](E02_koeffizienten.md)).
- k₂₁ und k_y1: x₁(T_A) ausrechnen, d. h. **x₂(t) integrieren**.

Beispiel `y → 1/(1 + pT₂) → x₂ → 1/(pT₁) → x₁`, `α = e^(−T_A/T₂)`:
```
k₂₂ = α,   k_y2 = 1 − α,   k₁₂ = 0,   k₁₁ = 1
k₂₁ = (1/T₁)·∫₀^T_A e^(−t/T₂) dt = (T₂/T₁)(1 − α)
k_y1 = (1/T₁)·∫₀^T_A (1 − e^(−t/T₂)) dt = (T_A − T₂(1 − α))/T₁
```

## Aufgabe
T₁ = 2 ms, T₂ = 1 ms, T_A = 0,5 ms. Berechne die Koeffizienten und Fs(z).

<details><summary>Lösung</summary>

```
α = e^(−0,5) = 0,607
k₂₂ = 0,607   k_y2 = 0,393   k₁₂ = 0   k₁₁ = 1
k₂₁ = 0,5·0,393 = 0,197
k_y1 = (0,5 − 0,393)/2 = 0,053

Fs(z) = (0,053·z + 0,197·0,393 − 0,607·0,053) / (z² − 1,607·z + 0,607)
      = (0,053·z + 0,045) / (z² − 1,607·z + 0,607)
```
Der Nenner hat die Wurzel z = 1 (Integrierer!): `(z − 1)(z − 0,607)`.
</details>

## Klausur
**H24 A1 F1.5–1.7**, **F25 A1 F1.4–1.6**, **F24 A1 F1.3–1.5**, **F22 A1 F1.3/1.4**, **H26 A1 F1.3/1.5**.
