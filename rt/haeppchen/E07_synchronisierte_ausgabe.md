# E07 · Synchronisierte Stellgrößenausgabe (Rechentotzeit)

6 min · zurück: [E06](E06_stabilitaet_z.md)

## Ziel
Die Rechentotzeit als zusätzlichen Verzögerer berücksichtigen und wieder frei einstellbares Einschwingen erreichen.

## Erklärung
Der Rechner braucht Zeit. **Synchronisierte Ausgabe**: y wird erst zum **nächsten** Abtastzeitpunkt ausgegeben → zusätzliches `z⁻¹` hinter dem RRG. Die Ordnung steigt um 1.

Ohne Maßnahme: 2 Pole, aber nur K und K₁ → das Einschwingen ist **nicht mehr frei einstellbar** (oft Schwingen, [E06](E06_stabilitaet_z.md)).

**Maßnahme**: Die ausgegebene Stellgröße y (der Ausgang des Verzögerers) wird **als weitere Zustandsgröße** mit K₂ zurückgeführt. Sie liegt im Rechner schon diskret vor → **keine zusätzliche Abtasteinheit** nötig. Parameterbilanz wieder ausgeglichen.
```
y_c = K(w − K₁x − K₂y),   y = z⁻¹·y_c

                    K·k_y1
Fg(z) = ─────────────────────────────────────────
        z² + (K·K₂ − k₁₁)·z + K·K₁·k_y1 − K·K₂·k₁₁
```
Doppelpol z₁, K_w = 1:
```
K  = (1 − z₁)²/k_y1
K₂ = (k₁₁ − 2z₁)/K
K₁ = (z₁² + K·K₂·k₁₁)/(K·k_y1)
```

## Aufgabe
k_y1 = 0,19, k₁₁ = 0,905, z₁ = 0,368. Berechne K, K₂, K₁.

<details><summary>Lösung</summary>

```
K  = 0,632²/0,19 = 2,10
K₂ = (0,905 − 0,736)/2,10 = 0,08
K₁ = (0,135 + 2,10·0,08·0,905)/(2,10·0,19) = 0,72
```
</details>

## Klausur
**H25 A1 F1.8–1.11**, **H24 A1 F1.11/1.12**, **F24 A1 F1.11**, **F22 A1 F1.11/1.12** („Problem durch Rechentotzeit“, „Maßnahme“).
