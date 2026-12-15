# B02 · Die allgemeine Form: aₘ, aₓ, r, Cₘ, Cₓ

6 min · zurück: [B01](B01_stoerung_im_innern.md) · weiter: [B03](B03_stoergroessenaufschaltung.md)

## Ziel
Ein Regelsystem in die „aus der Vorlesung bekannte allgemeine Form“ bringen und Fgz direkt hinschreiben.

## Erklärung
Die Strecke wird an der Stelle des Störeingriffs geteilt:

![Aufteilung der Strecke gemäß Vorlesung](../../diagrams/RT_B02_allgemein.svg)

| Funktion | Bedeutung |
|---|---|
| `1/aₘ(p) = m/eₘ` | Block 1: vom Eingang bis zur letzten Zustandsgröße **m vor** dem Störeingriff |
| `1/aₓ(p) = x/eₓ` | Block 2: von **hinter** dem Störeingriff bis x |
| `r(p) = r/x` | Rückkopplung innerhalb der Strecke von x auf den Eingang (oft 0 oder konstant) |
| `Cₘ(p)` | alle Rückführungen des RRG, die an **m und seinen Ableitungen** hängen |
| `Cₓ(p)` | alle Rückführungen des RRG, die an **x und seinen Ableitungen** hängen |

Damit gilt direkt:
```
Fgz(p) = x/z = −( Cₘ(p) + aₘ(p)/K ) · Fg(p)
```
Vorgehen: Alle Zustandsgrößen durch m bzw. x ausdrücken. Was im RRG als `K₂x₂` steht, wird zu einem Polynom in p mal m oder x.

## Aufgabe
H25-Strecke (vereinfacht): `y − Vₓ·x₁ → 1/(pT₃) → x₃` (= m), dann `− z`, dann `1/(Vₓ·V_y + p²T₁T₂) → x₁ = x` mit Zwischengröße `x₂ = pT₁·x₁`. Regelgesetz `y = K(w − K₁x₁ − K₂x₂ − K₃x₃)`.
Bestimme aₘ, aₓ, r, Cₘ, Cₓ und Fgz(p).

<details><summary>Lösung</summary>

```
aₘ(p) = pT₃               (Block 1: 1/(pT₃))
aₓ(p) = VₓV_y + p²T₁T₂     (Block 2)
r(p)  = Vₓ                 (innere Rückkopplung von x)
Cₘ(p) = K₃                 (nur K₃ hängt an m = x₃)
Cₓ(p) = K₁ + pT₁K₂         (K₁x₁ + K₂·pT₁x₁)

Fgz(p) = −( K₃ + pT₃/K ) · Fg(p)
```
Bleibend: `Fgz(0) = −K₃·K_w`.
</details>

## Klausur
**H25 A2 F2.5** („Bestimmen Sie die Funktionen aₘ(p), aₓ(p) und r(p) sowie Cₘ(p) und Cₓ(p)“), dann **F2.6** mit genau der Formel oben.
