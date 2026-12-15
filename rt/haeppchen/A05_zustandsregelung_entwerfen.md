# A05 · Zustandsregelung entwerfen

6 min · zurück: [A04](A04_dgl_und_bsb.md) · weiter: [A06](A06_fuehrungs_uef.md)

## Ziel
Für eine gegebene Strecke das BSB einer Zustandsregelung zeichnen – mit richtigen Namen und Vorzeichen.

## Erklärung
„Rückführung eines vollständigen, zeitlich konstant gewichteten Satzes von Zustandsgrößen“ heißt:

![Zustandsregelung für eine Strecke aus zwei $PT_{1}$-Gliedern](../../diagrams/RT_A05_zustandsregelung.svg)

Regeln fürs Zeichnen:
1. **Jede** Zustandsgröße (Ausgang jedes Blocks mit Zeitverhalten) bekommt eine Verzweigung und einen Faktor $K_{1}$, $K_{2}$, … (Index wie die Zustandsgröße).
2. Alle Rückführungen gehen **mit Minus** auf die Summierstelle(n) vor K. w kommt mit Plus.
3. Hinter der Summierstelle steht **K**, sein Ausgang ist **y**.
4. RRG gestrichelt umrahmen, Namen aus der Aufgabe verwenden (w, K, $K_{1}$ …).

Damit gilt das **Regelgesetz**:
$$y = K·(w − K_{1}·x_{1} − K_{2}·x_{2} − … − K_{n}·x_{n})$$
Anzahl Einstellparameter = n + 1 (K und $K_{1}$…$K_{n}$) = Anzahl Eigenschaftsparameter ($K_{w}$, T, $q_{2}$…$q_{n}$). Deshalb ist das Einschwingverhalten **frei einstellbar** („ausgeglichene Parameterbilanz“).

Nicht messbare Zustandsgrößen? Dann braucht man einen Beobachter ([B05](B05_stoergroessenbeobachter.md)) oder darf die Größe nicht verwenden – das steht in der Aufgabe.

## Aufgabe
Strecke dritter Ordnung: $y → 1/(1 + pT_{3}) → x_{3} → 1/(pT_{2}) → x_{2} → 1/(pT_{1}) → x_{1} = x$.
1. Wie viele Einstellparameter brauchst du, wie heißen sie?
2. Schreibe das Regelgesetz.
3. Wie viele Eigenschaftsparameter sind damit frei wählbar?

<details><summary>Lösung</summary>

1. Vier: K, $K_{1}$, $K_{2}$, $K_{3}$.
2. $y = K·(w − K_{1}·x_{1} − K_{2}·x_{2} − K_{3}·x_{3})$
3. Vier: $K_{w}$, T, $q_{2}$, $q_{3}$ – also Endwert, Zeitmaßstab und Form des Einschwingens.
</details>

## Klausur
BSB auf dem Lösungsblatt zeichnen: **H25 A2 F2.2**, **H25 A1 F1.1**, **H24 A1 F1.2**, **H23 A1 F1.1**, **F25 A2 F2.1**, **F22 A2 F2.4**.
