# D02 · Strecke mit OPs nachbilden

6 min · zurück: [D01](D01_op_grundschaltungen.md) · weiter: [E01](E01_abtastung.md)

## Ziel
Ein ganzes BSB in eine OP-Schaltung übersetzen, die x vorzeichenrichtig ausgibt.

## Erklärung
Rezept:
1. BSB in **Integrierer + Summierstellen + Faktoren** zerlegen ([A04](A04_dgl_und_bsb.md)). Jeder Integrierer mit seiner Summierstelle wird **ein** OP: Summier-Integrator (mehrere Eingangswiderstände, C in der Rückkopplung).
2. Ein $PT_{1}$ mit Rückführung auf sich selbst = Integrator + Widerstand parallel zu C.
3. Vorzeichen Stufe für Stufe notieren (−, +, −, …). Wo ein Signal mit dem falschen Vorzeichen gebraucht wird: das Vorzeichen der vorigen Stufe nutzen oder einen Inverter einsetzen.
4. Rückführungen (z. B. $V_{x}$·x) als **zusätzlichen Eingangswiderstand** am Summierknoten einer früheren Stufe; die Größe des Widerstands stellt den Faktor ein.

Beispiel $x_{3} = (y − V_{x}·x_{1})/(pT_{3})$, $x_{1} = x_{3}/(pT_{1})$:
- **OP1** Summier-Integrator, Eingänge y (über $R_{a}$) und −$x_{1}$ (über $R_{b}$), Kondensator $C_{1}$, mit $R_{a}C_{1} = T_{3}$ und $R_{b}C_{1} = T_{3}/V_{x}$:

$$u_{1} = −\left( \frac{y}{pR_{a}C_{1}} + \frac{−x_{1}}{pR_{b}C_{1}} \right) = −\frac{y − V_{x}x_{1}}{pT_{3}} = −x_{3}$$

- **OP2** Integrator, Eingang $u_{1} = −x_{3}$, $RC_{2} = T_{1}$:

$$u_{2} = −\frac{−x_{3}}{pT_{1}} = +x_{1}   \text{(Regelgröße, vorzeichenrichtig)}$$

- **OP3** Inverter (R = R): $u_{3} = −x_{1}$, zurück an den Eingang $R_{b}$ von OP1.
Kontrolle: Am Ende jede Stufe als Gleichung aufschreiben und mit dem BSB vergleichen.

## Aufgabe
Bilde $x = y/(1 + pT)$ mit genau **einem** OP nach. Welches Vorzeichen hat der Ausgang, und was tust du, wenn +x gefordert ist, aber kein weiterer OP erlaubt ist?

<details><summary>Lösung</summary>

Invertierendes $PT_{1}$: $R_{1}$ in, $R_{2}$ ∥ C, $R_{2} = R_{1}$, $R_{2}C = T$. Ausgang $−x$. Ohne weiteren OP: das Eingangssignal **−y** verwenden (falls verfügbar), denn $−(−y)/(1 + pT) = +x$. Sonst braucht man einen Inverter.
</details>

## Klausur
„Skizzieren Sie eine Operationsverstärkerschaltung, welche das Verhalten der … Regelstrecke signalelektronisch nachbildet und die Regelgröße vorzeichenrichtig ausgibt“: **H25 A2 F2.11**, **H26 A1 F1.10**, **F26 A1 F1.10**.
