# A04 · Differenzialgleichung ↔ Blockschaltbild

5 min · zurück: [A03](A03_uef_aus_bsb.md) · weiter: [A05](A05_zustandsregelung_entwerfen.md)

## Ziel
Aus einer Übertragungsfunktion oder einem BSB die DGL im Zeitbereich angeben – und umgekehrt.

## Erklärung
Übersetzung (Anfangswerte null): $p·x ↔ dx/dt$, $p^{2}·x ↔ d^{2}x/dt^{2}$.

Vorgehen BSB → DGL:
1. Pro Block mit Zeitverhalten die Gleichung „Eingang = Nenner · Ausgang“ aufschreiben.
2. Jedes $p$ durch $d/dt$ ersetzen.

Beispiel: Block $x_{2} = y/(1 + pT_{2})$ mit innerer Rückführung $V_{x}·x_{2}$:
$$
Block:  y − V_{x}·x_{2} & = (1 + pT_{2})·x_{2} \\
Laplace:  y & = (1 + V_{x})·x_{2} + pT_{2}·x_{2} \\
Zeit:  y(t) & = (1 + V_{x})·x_{2}(t) + T_{2}·\frac{dx_{2}(t)}{dt}
$$

Umgekehrt DGL → BSB: nach der **höchsten Ableitung** auflösen, dann ist das ein Integrierer:
$$T_{1}·\frac{dx}{dt} = y − K_{x}·x  →  x = \frac{y − K_{x}·x}{pT_{1}}$$
Also: Summierstelle (y minus $K_{x}$·x), dann Block $1/(pT_{1})$, Ausgang x, Rückführung über $K_{x}$.

## Aufgabe
Eine Strecke hat $x/y = 1/(K_{x} + pT_{1})$ mit $K_{x}$ = 0,5 und $T_{1}$ = 5 ms.
1. Gib die DGL an.
2. Zeichne das BSB als Integrierer mit Rückführung (in Worten).
3. Welche Zeitkonstante und welche Verstärkung hat das $PT_{1}$-Verhalten?

<details><summary>Lösung</summary>

1. $y(t) = K_{x}·x(t) + T_{1}·dx(t)/dt$
2. y → Summierstelle (+), davon $K_{x}·x$ abziehen → Block $1/(pT_{1})$ → x; von x über Block $K_{x}$ zurück zur Summierstelle (−).
3. $x/y = (1/K_{x}) / (1 + p·T_{1}/K_{x})$: Verstärkung $1/K_{x} = 2$, Zeitkonstante $T_{1}/K_{x} = 10 ms$.
</details>

## Klausur
„Geben Sie eine Differenzialgleichung 1. Ordnung an …“: **H25 A1 F1.3**, **F22 A1 F1.1**, **F25 A1 F1.3**, **H26 A1 F1.1**. Diese DGL ist der Startpunkt für die zeitdiskreten Koeffizienten ([E02](E02_koeffizienten.md)).
