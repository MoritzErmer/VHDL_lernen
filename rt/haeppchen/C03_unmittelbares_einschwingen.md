# C03 · Unmittelbares Einschwingen und Stellreserve

5 min · zurück: [C02](C02_zweipunktregler.md) · weiter: [D01](D01_op_grundschaltungen.md)

## Ziel
Prüfen, ob ein Zweipunktregelsystem „unmittelbar einschwingt“, und die nötige Stellreserve berechnen.

## Erklärung
**Unmittelbar einschwingend** = der Sollwert wird schnellstmöglich erreicht (Stellglied bleibt in einer Stellung, bis x = w, dann Gleiten). Bedingungen:
$$n − m = 1  und  \frac{b_{m+1}}{a_{n+1}} > 0  und  ausreichende Stellreserve$$
(die höchsten Koeffizienten von Zähler und Nenner haben dasselbe Vorzeichen).

**Stellreserve**: Damit x den Wert w überhaupt halten kann, muss es eine konstante Stellgröße geben, die x = w ergibt – und sie muss zwischen $y_{2}$ und $y_{1}$ liegen. Endwertsatz:
$$x_{stat} = Fs(0)·y_{stell}  →  y_{stell} = \frac{w}{Fs(0)}$$
Anwendung: Ein unmittelbar einschwingender **unterlagerter** Zweipunktregler (z. B. für den Kondensatorstrom $i_{C}$) ist praktisch sofort eingeschwungen. Für den überlagerten Regler ist er dann einfach ein Block „$x_{innen}$ = $w_{innen}$“, das vereinfacht den Entwurf stark.

Grenzen: Ohne Hysterese würde unendlich schnell geschaltet. Real: Hysterese/Verzögerung → Schwankungsbreite um w (mit Bypass-Integrierer im Mittel null), **variable Schaltfrequenz** (schwer zu filtern, hörbar).

## Aufgabe
$Fs3(p) = (1 + pT_{2}) / (1 + V_{x} + p(T_{2} + V_{x}T_{3}) + p^{2}T_{2}T_{3})$, $V_{x}$ = 0,5. Sollwert $w_{3}$ = 3.
1. Unmittelbar einschwingend?
2. Welche Stellgröße braucht man mindestens?

<details><summary>Lösung</summary>

1. n − m = 2 − 1 = 1 und $b_{2}/a_{3} = T_{2}/(T_{2}T_{3}) = 1/T_{3} > 0$ → ja (bei genügend Stellreserve).
2. $Fs3(0) = 1/(1 + V_{x})$ → $y_{stell} = 3·(1 + 0,5) = 4,5$. Das Stellglied muss also mindestens 4,5 liefern können.
</details>

## Check
? $Fs(0)$ = 0,25, Sollwert w = 2. Welche Stellgröße $y_{stell}$ braucht man mindestens?
= 8 ±1 %
> $y_{stell} = w/Fs(0) = 2/0,25$

? Unmittelbar einschwingend verlangt …
- [x] n − m = 1, gleiche Vorzeichen der höchsten Koeffizienten, genug Stellreserve
- [ ] n − m = 2 und $d_{1}$ < 0
- [ ] nur ausreichende Stellreserve
> Bei n − m = 2 höchstens stabil, nicht unmittelbar.

? Warum vereinfacht ein unmittelbar einschwingender unterlagerter Zweipunktregler den Entwurf?
- [x] Er wirkt für den äußeren Kreis wie „$x_{innen} = w_{innen}$“
- [ ] Er macht die Strecke 1. Ordnung schneller
- [ ] Er beseitigt alle Störgrößen

## Klausur
**H24 A2 F2.3/2.4** (Stellreserve = 4,5), **F26 A2 F2.3**, **H26 A2 F2.2/2.3**, **F24 A2 F2.3/2.4**, asymmetrische Hysterese **H24 A2 F2.6**, unterlagerter ZP-Regler **F22 A2 F2.3**.
