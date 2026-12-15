# A05 · Zustandsregelung entwerfen

6 min · zurück: [A04](A04_dgl_und_bsb.md) · weiter: [A06](A06_fuehrungs_uef.md)

## Ziel
Für eine gegebene Strecke das BSB einer Zustandsregelung zeichnen – mit richtigen Namen und Vorzeichen.

## Erklärung
„Rückführung eines vollständigen, zeitlich konstant gewichteten Satzes von Zustandsgrößen“ heißt:

![Zustandsregelung für eine Strecke aus zwei PT₁-Gliedern](../../diagrams/RT_A05_zustandsregelung.svg)

Regeln fürs Zeichnen:
1. **Jede** Zustandsgröße (Ausgang jedes Blocks mit Zeitverhalten) bekommt eine Verzweigung und einen Faktor K₁, K₂, … (Index wie die Zustandsgröße).
2. Alle Rückführungen gehen **mit Minus** auf die Summierstelle(n) vor K. w kommt mit Plus.
3. Hinter der Summierstelle steht **K**, sein Ausgang ist **y**.
4. RRG gestrichelt umrahmen, Namen aus der Aufgabe verwenden (w, K, K₁ …).

Damit gilt das **Regelgesetz**:
```
y = K·(w − K₁·x₁ − K₂·x₂ − … − Kₙ·xₙ)
```
Anzahl Einstellparameter = n + 1 (K und K₁…Kₙ) = Anzahl Eigenschaftsparameter (K_w, T, q₂…qₙ). Deshalb ist das Einschwingverhalten **frei einstellbar** („ausgeglichene Parameterbilanz“).

Nicht messbare Zustandsgrößen? Dann braucht man einen Beobachter ([B05](B05_stoergroessenbeobachter.md)) oder darf die Größe nicht verwenden – das steht in der Aufgabe.

## Aufgabe
Strecke dritter Ordnung: `y → 1/(1 + pT₃) → x₃ → 1/(pT₂) → x₂ → 1/(pT₁) → x₁ = x`.
1. Wie viele Einstellparameter brauchst du, wie heißen sie?
2. Schreibe das Regelgesetz.
3. Wie viele Eigenschaftsparameter sind damit frei wählbar?

<details><summary>Lösung</summary>

1. Vier: K, K₁, K₂, K₃.
2. `y = K·(w − K₁·x₁ − K₂·x₂ − K₃·x₃)`
3. Vier: K_w, T, q₂, q₃ – also Endwert, Zeitmaßstab und Form des Einschwingens.
</details>

## Klausur
BSB auf dem Lösungsblatt zeichnen: **H25 A2 F2.2**, **H25 A1 F1.1**, **H24 A1 F1.2**, **H23 A1 F1.1**, **F25 A2 F2.1**, **F22 A2 F2.4**.
