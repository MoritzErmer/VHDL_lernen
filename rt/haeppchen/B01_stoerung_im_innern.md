# B01 · Störung im Innern: Störübertragungsfunktion

6 min · zurück: [A11](A11_umformregeln.md) · weiter: [B02](B02_allgemeine_form.md)

## Ziel
Fgz(p) = x/z aufstellen, wenn z mitten in der Strecke angreift, und die bleibende Regelabweichung angeben.

## Erklärung
In RT I griff die Störung am Eingang der Strecke an. In RT II greift sie **im Innern** an (Laststrom im LC-Filter, Lastmoment hinter der Ankerkreis-Dynamik). Rechenweg wie bei Fg, nur mit w = 0:

![Zustandsregelung mit Störung zwischen den Blöcken (unten: Aufschaltung, siehe B03)](../../diagrams/RT_B03_aufschaltung.svg)

```
w = 0:   y = −K(K₁x₁ + K₂x₂)
x₂ = (1 + pT₁)·x₁ + z           (Block 2 rückwärts)
y  = (1 + pT₂)·x₂
```
Einsetzen und sortieren ergibt
```
Fgz(p) = x/z = −( K₂ + (1 + pT₂)/K ) · Fg(p)
```
Lesart: **Störung = an den Eingang verschobenes Signal mal Fg** ([A11](A11_umformregeln.md)).

Bleibende Regelabweichung (Störsprung, [A08](A08_endwertsatz.md)):
```
Δx(∞) = Fgz(0)·z = −(K₂ + 1/K)·K_w·z
```
Sie verschwindet bei einer reinen Zustandsregelung **nicht** – auch nicht für große K, solange K₂ ≠ 0.

## Aufgabe
Strecke `y → 1/(pT₃) → x₃`, dann z abziehen, dann `1/(1 + pT₁) → x₁ = x`. Regelgesetz `y = K(w − K₁x₁ − K₃x₃)`.
1. Gib Fgz(p) als Vielfaches von Fg(p) an (Verschiebe-Trick).
2. Gibt es eine bleibende Regelabweichung?

<details><summary>Lösung</summary>

1. z an den Eingang schieben: über die x₃-Verzweigung (`+z·K₃` in der Rückführung), über `1/(pT₃)` (`z·pT₃`), über K (`z·pT₃/K`):
```
Fgz(p) = −( K₃ + pT₃/K ) · Fg(p)
```
2. `Fgz(0) = −K₃·K_w ≠ 0` → ja, `Δx = −K₃·K_w·z`. Der Anteil über den Integrierer verschwindet, der über K₃ nicht. Abhilfe z. B. Rückführung von `x₃' = x₃ − z` ([B04](B04_bypass_und_rueckfuehrung.md)).
</details>

## Klausur
**H25 A2 F2.6** (Fgz in der Form `Z(p)/(1 + pT + q₂p²T² + q₃p³T³)` und bleibende Abweichung `= K₃·z`), **H24 A2 F2.10**, **F22 A2 F2.9**, **H22 A2 F2.2**, **F23 A1 F1.8**, **H26 A2 F2.9**.
