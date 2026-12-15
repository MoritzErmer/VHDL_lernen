# D02 · Strecke mit OPs nachbilden

6 min · zurück: [D01](D01_op_grundschaltungen.md) · weiter: [E01](E01_abtastung.md)

## Ziel
Ein ganzes BSB in eine OP-Schaltung übersetzen, die x vorzeichenrichtig ausgibt.

## Erklärung
Rezept:
1. BSB in **Integrierer + Summierstellen + Faktoren** zerlegen ([A04](A04_dgl_und_bsb.md)). Jeder Integrierer mit seiner Summierstelle wird **ein** OP: Summier-Integrator (mehrere Eingangswiderstände, C in der Rückkopplung).
2. Ein PT₁ mit Rückführung auf sich selbst = Integrator + Widerstand parallel zu C.
3. Vorzeichen Stufe für Stufe notieren (−, +, −, …). Wo ein Signal mit dem falschen Vorzeichen gebraucht wird: das Vorzeichen der vorigen Stufe nutzen oder einen Inverter einsetzen.
4. Rückführungen (z. B. Vₓ·x) als **zusätzlichen Eingangswiderstand** am Summierknoten einer früheren Stufe; die Größe des Widerstands stellt den Faktor ein.

Beispiel `x₃ = (y − Vₓ·x₁)/(pT₃)`, `x₁ = x₃/(pT₁)`:
```
OP1  Summier-Integrator, Eingänge y (R_a) und −x₁ (R_b), C₁:
     u₁ = −( y/(pR_aC₁) + (−x₁)/(pR_bC₁) ) = −(y − Vₓx₁)/(pT₃) = −x₃
     mit R_aC₁ = T₃ und R_bC₁ = T₃/Vₓ
OP2  Integrator, Eingang u₁ = −x₃, RC₂ = T₁:
     u₂ = −(−x₃)/(pT₁) = +x₁      ← Regelgröße, vorzeichenrichtig
OP3  Inverter (R = R):  u₃ = −x₁  → zurück an den Eingang R_b von OP1
```
Kontrolle: Am Ende jede Stufe als Gleichung aufschreiben und mit dem BSB vergleichen.

## Aufgabe
Bilde `x = y/(1 + pT)` mit genau **einem** OP nach. Welches Vorzeichen hat der Ausgang, und was tust du, wenn +x gefordert ist, aber kein weiterer OP erlaubt ist?

<details><summary>Lösung</summary>

Invertierendes PT₁: R₁ in, R₂ ∥ C, `R₂ = R₁`, `R₂C = T`. Ausgang `−x`. Ohne weiteren OP: das Eingangssignal **−y** verwenden (falls verfügbar), denn `−(−y)/(1 + pT) = +x`. Sonst braucht man einen Inverter.
</details>

## Klausur
„Skizzieren Sie eine Operationsverstärkerschaltung, welche das Verhalten der … Regelstrecke signalelektronisch nachbildet und die Regelgröße vorzeichenrichtig ausgibt“: **H25 A2 F2.11**, **H26 A1 F1.10**, **F26 A1 F1.10**.
