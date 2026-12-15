# A04 · Differenzialgleichung ↔ Blockschaltbild

5 min · zurück: [A03](A03_uef_aus_bsb.md) · weiter: [A05](A05_zustandsregelung_entwerfen.md)

## Ziel
Aus einer Übertragungsfunktion oder einem BSB die DGL im Zeitbereich angeben – und umgekehrt.

## Erklärung
Übersetzung (Anfangswerte null): `p·x ↔ dx/dt`, `p²·x ↔ d²x/dt²`.

Vorgehen BSB → DGL:
1. Pro Block mit Zeitverhalten die Gleichung „Eingang = Nenner · Ausgang“ aufschreiben.
2. Jedes `p` durch `d/dt` ersetzen.

Beispiel: Block `x₂ = y/(1 + pT₂)` mit innerer Rückführung `Vₓ·x₂`:
```
Block:     y − Vₓ·x₂ = (1 + pT₂)·x₂
Laplace:   y = (1 + Vₓ)·x₂ + pT₂·x₂
Zeit:      y(t) = (1 + Vₓ)·x₂(t) + T₂·dx₂(t)/dt
```

Umgekehrt DGL → BSB: nach der **höchsten Ableitung** auflösen, dann ist das ein Integrierer:
```
T₁·dx/dt = y − Kₓ·x   →   x = (y − Kₓ·x)/(pT₁)
```
Also: Summierstelle (y minus Kₓ·x), dann Block `1/(pT₁)`, Ausgang x, Rückführung über Kₓ.

## Aufgabe
Eine Strecke hat `x/y = 1/(Kₓ + pT₁)` mit Kₓ = 0,5 und T₁ = 5 ms.
1. Gib die DGL an.
2. Zeichne das BSB als Integrierer mit Rückführung (in Worten).
3. Welche Zeitkonstante und welche Verstärkung hat das PT₁-Verhalten?

<details><summary>Lösung</summary>

1. `y(t) = Kₓ·x(t) + T₁·dx(t)/dt`
2. y → Summierstelle (+), davon `Kₓ·x` abziehen → Block `1/(pT₁)` → x; von x über Block Kₓ zurück zur Summierstelle (−).
3. `x/y = (1/Kₓ) / (1 + p·T₁/Kₓ)`: Verstärkung `1/Kₓ = 2`, Zeitkonstante `T₁/Kₓ = 10 ms`.
</details>

## Klausur
„Geben Sie eine Differenzialgleichung 1. Ordnung an …“: **H25 A1 F1.3**, **F22 A1 F1.1**, **F25 A1 F1.3**, **H26 A1 F1.1**. Diese DGL ist der Startpunkt für die zeitdiskreten Koeffizienten ([E02](E02_koeffizienten.md)).
