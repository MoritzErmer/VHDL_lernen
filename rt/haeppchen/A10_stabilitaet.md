# A10 · Stabilität und Pole

4 min · zurück: [A09](A09_maximale_stellgroesse.md) · weiter: [A11](A11_umformregeln.md)

## Ziel
Aus dem Nenner einer Übertragungsfunktion entscheiden, ob das System stabil ist und wie es einschwingt.

## Erklärung
Pole = Nullstellen des Nennerpolynoms.
```
Re{p₁, p₂, …, pₙ} < 0   →   stabil
```
| Pole | Einschwingen |
|---|---|
| alle reell, negativ | ohne Schwingung (kriechend bis aperiodisch) |
| konjugiert komplex, Re < 0 | gedämpfte Schwingung, Überschwingen |
| ein Pol bei 0 (Re = 0) | grenzstabil („labil“), z. B. reines I-Glied |
| ein Re > 0 | instabil |

Schnelltest 2. Ordnung `1 + a·p + b·p²`: stabil genau dann, wenn **a > 0 und b > 0**. Bei 3. Ordnung `1 + a p + b p² + c p³` zusätzlich **a·b > c** (Hurwitz).

Bei einer Zustandsregelung mit Sollverhalten aus der Tabelle ist Stabilität automatisch gegeben, alle q > 0. Spannend wird es bei Fehlern: falsch angenommene Streckenparameter, Totzeit, zeitdiskret ([E06](E06_stabilitaet_z.md)).

## Aufgabe
1. `Fg = 1/(1 + p·4 ms + p²·8 ms²)`: stabil? Schwingt es?
2. Für welche K ist `1/(1 + p(T₁ − K·T₂) + p²T₁T₂)` stabil?

<details><summary>Lösung</summary>

1. a, b > 0 → stabil. Diskriminante: `a² − 4b = 16 − 32 < 0` → komplexe Pole → gedämpfte Schwingung. (q₂ = b/a² = 0,5 > 0,25 → überschwingt.)
2. Stabil für `T₁ − K·T₂ > 0`, also `K < T₁/T₂`.
</details>

## Klausur
**F24 A1 F1.8** (Stabilität des quasikontinuierlichen Systems), Merkregel q₂ > 0,25 → Überschwingen; zeitdiskret **H25 A1 F1.8**.
