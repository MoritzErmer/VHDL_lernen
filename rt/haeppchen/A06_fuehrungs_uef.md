# A06 · Führungsübertragungsfunktion Fg(p) aufstellen

6 min · zurück: [A05](A05_zustandsregelung_entwerfen.md) · weiter: [A07](A07_koeffizientenvergleich.md)

## Ziel
Fg(p) = x/w eines Zustandsregelsystems in der Normalform `K_w / (1 + …)` angeben.

## Erklärung
Schema (aus jeder Musterlösung):
1. Regelgesetz hinschreiben: `y = K·(w − K₁x₁ − K₂x₂)`.
2. **Alle** Zustandsgrößen und y durch x = x₁ ausdrücken (von hinten aufrollen, [A03](A03_uef_aus_bsb.md)).
3. Einsetzen, alles mit x₁ auf eine Seite, nach p sortieren.
4. Durch das Absolutglied teilen → Normalform.

Beispiel Strecke aus [A05](A05_zustandsregelung_entwerfen.md):
```
x₂ = (1 + pT₁)·x₁,   y = (1 + pT₂)(1 + pT₁)·x₁

K·(w − K₁x₁ − K₂(1 + pT₁)x₁) = (1 + p(T₁+T₂) + p²T₁T₂)·x₁

K·w = (1 + KK₁ + KK₂ + p(T₁ + T₂ + KK₂T₁) + p²T₁T₂)·x₁
```
Normalform (N = 1 + KK₁ + KK₂):
```
         K/N
Fg(p) = ─────────────────────────────────
        1 + p·(T₁+T₂+KK₂T₁)/N + p²·T₁T₂/N
```
Kontrolle: Jede Klammer muss dimensionsrichtig sein (p·Zeit ist dimensionslos).

## Aufgabe
Strecke `y → 1/(1 + pT₂) → x₂ → 1/(pT₁) → x₁ = x`, Regelgesetz `y = K(w − K₁x₁ − K₂x₂)`. Stelle Fg(p) in Normalform auf.

<details><summary>Lösung</summary>

```
x₂ = pT₁·x₁,   y = (1 + pT₂)·pT₁·x₁
K·w = (KK₁ + p(T₁ + KK₂T₁) + p²T₁T₂)·x₁

         1/K₁
Fg(p) = ─────────────────────────────────────
        1 + p·T₁(1 + KK₂)/(KK₁) + p²·T₁T₂/(KK₁)
```
K_w = 1/K₁: wegen des I-Glieds hängt der Endwert nur von K₁ ab.
</details>

## Klausur
**H25 A2 F2.3**, **H24 A1 F1.3**, **H24 A2 F2.9**, **F25 A2 F2.2**, **H26 A2 F2.4**, **F22 A2 F2.8**.
