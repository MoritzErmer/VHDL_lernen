# A03 · Übertragungsfunktion aus dem Blockschaltbild

6 min · zurück: [A02](A02_blockschaltbild_lesen.md) · weiter: [A04](A04_dgl_und_bsb.md)

## Ziel
Reihen-, Parallel- und Kreisschaltung zusammenfassen und Fs(p) = x/y einer Strecke aufstellen.

## Erklärung
| Schaltung | Ergebnis |
|---|---|
| Reihe | $F = F_{1} · F_{2}$ |
| Parallel (Summe) | $F = F_{1} ± F_{2}$ |
| Kreis (Gegenkopplung) | $F = F_{1} / (1 + F_{1}·F_{2})$ |

![Kreisschaltung mit Rückführung](../../diagrams/RT_A03_kreis.svg)

Herleitung des Kreises (immer so rechnen, nicht auswendig):
$$
v & = F_{1}·e,  e = u − F_{2}·v \\
v & = F_{1}·(u − F_{2}·v)  →  v·(1 + F_{1}F_{2}) = F_{1}·u
$$
Bei Mitkopplung ($+$ statt $−$) steht im Nenner $1 − F_{1}F_{2}$.

**Klausur-Rezept „von hinten aufrollen“**: Starte bei x und drücke jede Zustandsgröße durch x aus, bis du bei y bist:
$$
x_{1} & = \frac{x_{2}}{1 + pT_{1}}  →  x_{2} = (1 + pT_{1})·x_{1} \\
x_{2} & = \frac{y}{1 + pT_{2}}  →  y  = (1 + pT_{2})(1 + pT_{1})·x_{1} \\
Fs(p)|OR & = \frac{x_{1}}{y} = \frac{1}{1 + p(T_{1} + T_{2}) + p^{2}T_{1}T_{2}}
$$
Am Ende **ausmultiplizieren und nach Potenzen von p sortieren** – genau diese Form braucht der Koeffizientenvergleich.

## Aufgabe
Strecke: $y → 1/(1 + pT_{2}) → x_{2} → 1/(pT_{1}) → x_{1} = x$. Zusätzlich wird $x_{1}$ mit dem Faktor V auf eine Summierstelle vor dem ersten Block zurückgeführt (Gegenkopplung, Minus).
Bestimme $Fs(p)|OR = x_{1}/y$ sortiert nach Potenzen von p.

<details><summary>Lösung</summary>

$$
x_{2} & = p·T_{1}·x_{1} \\
(y − V·x_{1}) & = (1 + pT_{2})·x_{2} = (1 + pT_{2})·pT_{1}·x_{1} \\
y & = (V + pT_{1} + p^{2}T_{1}T_{2})·x_{1}
$$

$$Fs(p)|OR = \frac{1}{V + pT_{1} + p^{2}T_{1}T_{2}}$$
Die innere Rückführung macht aus dem I-Glied ein Verhalten mit endlichem Endwert $1/V$.
</details>

## Klausur
„Geben Sie Fs(p) = x/y in Abhängigkeit der Streckenparameter an“: **H25 A2 F2.1**, **H24 A1 F1.1**, **F24 A1 F1.1**, **H26 A2 F2.1**, **F26 A2 F2.1**.
