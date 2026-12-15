# A07 · Koeffizientenvergleich und Sollverhalten

6 min · zurück: [A06](A06_fuehrungs_uef.md) · weiter: [A08](A08_endwertsatz.md)

## Ziel
Die Einstellparameter K, K₁, K₂ aus dem gewünschten Einschwingverhalten berechnen.

## Erklärung
Das gewünschte Verhalten wird als **Sollübertragungsfunktion** vorgegeben (n = Ordnung):
```
  x  !           1
  ─ = K_w · ──────────────────────────────
  w         1 + pT + p²q₂T² + … + pⁿqₙTⁿ
```
- **K_w**: Führungsbeiwert im eingeschwungenen Zustand (meist K_w = 1: „übereinstimmende Führungs- und Regelgröße“)
- **T**: Zeitmaßstab, **q₂ … qₙ**: Form (aus der Tabelle der Relationskoeffizienten)

| Verhalten | q₂ (n=2) | q₂, q₃ (n=3) |
|---|---|---|
| kritische Dämpfung (kein Überschwingen) | 0,25 | 0,3333 · 0,0370 |
| Bessel (kaum Überschwingen) | 0,3333 | 0,4000 · 0,0667 |
| Butterworth | 0,5 | 0,5 · 0,125 |
| SÜF (Standard-ÜF) | 0,5 | 0,5 · 0,125 |
| ITAE | 0,5 | 0,3786 · 0,1006 |

**Rezept** (Beispiel aus [A06](A06_fuehrungs_uef.md), N = 1 + KK₁ + KK₂):
1. Gleichsetzen, Koeffizient für Koeffizient:
```
p²:  q₂T²  = T₁T₂/N
p¹:  T     = (T₁ + T₂ + KK₂T₁)/N
p⁰:  K_w   = K/N
```
2. **Beim höchsten p anfangen**: daraus N, dann K = K_w·N, dann KK₂ aus T, dann KK₁ = N − 1 − KK₂.

## Aufgabe
T₁ = 10 ms, T₂ = 2 ms. Gefordert: K_w = 1, T = 2 ms, q₂ = 0,5. Berechne N, K, K₂, K₁.

<details><summary>Lösung</summary>

```
N   = T₁T₂/(q₂T²) = 20 ms² / (0,5·4 ms²) = 10
K   = K_w·N = 10
KK₂ = (T·N − T₁ − T₂)/T₁ = (20 − 12)/10 = 0,8   →  K₂ = 0,08
KK₁ = N − 1 − KK₂ = 10 − 1 − 0,8 = 8,2         →  K₁ = 0,82
```
Probe: K/N = 1 ✓.
</details>

## Klausur
In jeder Klausur mehrfach, z. B. **H25 A2 F2.3** (q₃ dazu, n = 3), **H24 A1 F1.3**, **H24 A2 F2.9**, **H26 A2 F2.4/2.8**, **F25 A2 F2.8**. Die Tabelle der Relationskoeffizienten gehört auf den Spickzettel.
