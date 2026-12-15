# B05 · Störgrößenbeobachter

7 min · zurück: [B04](B04_bypass_und_rueckfuehrung.md) · weiter: [B06](B06_parameterschwankung.md)

## Ziel
Einen Störgrößenbeobachter in allgemeiner Form zeichnen und T_I, g₁, g₂ … per Koeffizientenvergleich bestimmen.

## Erklärung
Zwei Wege, z nachzubilden: **Methode 1** die Entstehung von z nachrechnen (schnell, aber nur bei genauer Kenntnis), **Methode 2** z aus seiner **Wirkung** auf die Strecke schätzen: der Beobachter.

Voraussetzung: z greift **am Eingang** der beobachteten Teilstrecke an. Diese hat `x/e = 1/a(p)` mit `a(p) = a₁ + a₂p + … + aₙ₊₁pⁿ`.

![Störgrößenbeobachter für eine Teilstrecke 1. Ordnung](../../diagrams/RT_B05_beobachter.svg)

Aufbau (allgemeine Form):
- Modell der Teilstrecke aus n Integrierern `1/(pTₘ)` mit Rückführungen `a₁, a₂/Tₘ, …, aₙ/Tₘⁿ⁻¹` – mit **`Tₘ = ⁿ√aₙ₊₁`**.
- Fehler `x_B − x` geht über `g₁, g₂/Tₘ, …, gₙ/Tₘⁿ⁻¹` vor die Integrierer (Minus).
- Und über den **Beobachterintegrierer `1/(pT_I)`** an die Stelle, wo z angreift. Sein Ausgang ist **z_B**.

Ergebnis (gilt immer, egal wie a(p) aussieht):
```
z_B         1
───  =  ────────────────────────     g(p) = g₁ + g₂p + … + gₙpⁿ⁻¹
 z      1 + pT_I·( a(p) + g(p) )
```
Gleichsetzen mit `1/(1 + pT_B + q₂B p²T_B² + …)`. Der Beobachter ist ein Rechenmodell, also darf **T_B kleiner** als die Streckenzeitkonstanten sein.

## Aufgabe
Teilstrecke `x/e = 1/(1 + pT₁)`, T₁ = 10 ms. Gefordert: `z_B/z = 1/(1 + pT_B + 0,5·p²T_B²)` mit T_B = 1 ms.
1. Tₘ = ?
2. Bestimme T_I und g₁.

<details><summary>Lösung</summary>

1. `a(p) = 1 + pT₁`, n = 1, `a₁ = 1`, `a₂ = T₁` → `Tₘ = T₁ = 10 ms`.
2.
```
z_B/z = 1 / (1 + pT_I(1 + g₁) + p²T_I T₁)

p²:  T_I·T₁ = 0,5·T_B²     →  T_I = 0,5·1 ms²/10 ms = 0,05 ms
p¹:  T_I(1 + g₁) = T_B     →  g₁ = T_B/T_I − 1 = 20 − 1 = 19
```
</details>

## Klausur
**H25 A2 F2.8/2.9** (Beobachter zeichnen, Tₘ angeben, z_B/z berechnen), **F24 A2 F2.8/2.9**, **F26 A2 F2.8/2.9/2.10**, **F22 A2 F2.11**, **H22 A2 F2.9**, zeitdiskret **H23 A1 F1.11**.
