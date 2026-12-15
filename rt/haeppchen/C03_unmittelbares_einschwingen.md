# C03 · Unmittelbares Einschwingen und Stellreserve

5 min · zurück: [C02](C02_zweipunktregler.md) · weiter: [D01](D01_op_grundschaltungen.md)

## Ziel
Prüfen, ob ein Zweipunktregelsystem „unmittelbar einschwingt“, und die nötige Stellreserve berechnen.

## Erklärung
**Unmittelbar einschwingend** = der Sollwert wird schnellstmöglich erreicht (Stellglied bleibt in einer Stellung, bis x = w, dann Gleiten). Bedingungen:
```
n − m = 1     und     bₘ₊₁/aₙ₊₁ > 0     und     ausreichende Stellreserve
```
(die höchsten Koeffizienten von Zähler und Nenner haben dasselbe Vorzeichen).

**Stellreserve**: Damit x den Wert w überhaupt halten kann, muss es eine konstante Stellgröße geben, die x = w ergibt – und sie muss zwischen y₂ und y₁ liegen. Endwertsatz:
```
x_stat = Fs(0)·y_stell   →   y_stell = w / Fs(0)
```
Anwendung: Ein unmittelbar einschwingender **unterlagerter** Zweipunktregler (z. B. für den Kondensatorstrom i_C) ist praktisch sofort eingeschwungen. Für den überlagerten Regler ist er dann einfach ein Block „x_innen = w_innen“, das vereinfacht den Entwurf stark.

Grenzen: Ohne Hysterese würde unendlich schnell geschaltet. Real: Hysterese/Verzögerung → Schwankungsbreite um w (mit Bypass-Integrierer im Mittel null), **variable Schaltfrequenz** (schwer zu filtern, hörbar).

## Aufgabe
`Fs3(p) = (1 + pT₂) / (1 + Vₓ + p(T₂ + VₓT₃) + p²T₂T₃)`, Vₓ = 0,5. Sollwert w₃ = 3.
1. Unmittelbar einschwingend?
2. Welche Stellgröße braucht man mindestens?

<details><summary>Lösung</summary>

1. n − m = 2 − 1 = 1 und `b₂/a₃ = T₂/(T₂T₃) = 1/T₃ > 0` → ja (bei genügend Stellreserve).
2. `Fs3(0) = 1/(1 + Vₓ)` → `y_stell = 3·(1 + 0,5) = 4,5`. Das Stellglied muss also mindestens 4,5 liefern können.
</details>

## Klausur
**H24 A2 F2.3/2.4** (Stellreserve = 4,5), **F26 A2 F2.3**, **H26 A2 F2.2/2.3**, **F24 A2 F2.3/2.4**, asymmetrische Hysterese **H24 A2 F2.6**, unterlagerter ZP-Regler **F22 A2 F2.3**.
