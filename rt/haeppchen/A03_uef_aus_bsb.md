# A03 · Übertragungsfunktion aus dem Blockschaltbild

6 min · zurück: [A02](A02_blockschaltbild_lesen.md) · weiter: [A04](A04_dgl_und_bsb.md)

## Ziel
Reihen-, Parallel- und Kreisschaltung zusammenfassen und Fs(p) = x/y einer Strecke aufstellen.

## Erklärung
| Schaltung | Ergebnis |
|---|---|
| Reihe | `F = F₁ · F₂` |
| Parallel (Summe) | `F = F₁ ± F₂` |
| Kreis (Gegenkopplung) | `F = F₁ / (1 + F₁·F₂)` |

![Kreisschaltung mit Rückführung](../../diagrams/RT_A03_kreis.svg)

Herleitung des Kreises (immer so rechnen, nicht auswendig):
```
v = F₁·e,  e = u − F₂·v
v = F₁·(u − F₂·v)  →  v·(1 + F₁F₂) = F₁·u
```
Bei Mitkopplung (`+` statt `−`) steht im Nenner `1 − F₁F₂`.

**Klausur-Rezept „von hinten aufrollen“**: Starte bei x und drücke jede Zustandsgröße durch x aus, bis du bei y bist:
```
x₁ = x₂/(1 + pT₁)        →  x₂ = (1 + pT₁)·x₁
x₂ = y/(1 + pT₂)         →  y  = (1 + pT₂)(1 + pT₁)·x₁
Fs(p)|OR = x₁/y = 1 / (1 + p(T₁ + T₂) + p²T₁T₂)
```
Am Ende **ausmultiplizieren und nach Potenzen von p sortieren** – genau diese Form braucht der Koeffizientenvergleich.

## Aufgabe
Strecke: `y → 1/(1 + pT₂) → x₂ → 1/(pT₁) → x₁ = x`. Zusätzlich wird x₁ mit dem Faktor V auf eine Summierstelle vor dem ersten Block zurückgeführt (Gegenkopplung, Minus).
Bestimme `Fs(p)|OR = x₁/y` sortiert nach Potenzen von p.

<details><summary>Lösung</summary>

```
x₂ = p·T₁·x₁
(y − V·x₁) = (1 + pT₂)·x₂ = (1 + pT₂)·pT₁·x₁
y = (V + pT₁ + p²T₁T₂)·x₁

Fs(p)|OR = 1 / (V + pT₁ + p²T₁T₂)
```
Die innere Rückführung macht aus dem I-Glied ein Verhalten mit endlichem Endwert `1/V`.
</details>

## Klausur
„Geben Sie Fs(p) = x/y in Abhängigkeit der Streckenparameter an“: **H25 A2 F2.1**, **H24 A1 F1.1**, **F24 A1 F1.1**, **H26 A2 F2.1**, **F26 A2 F2.1**.
