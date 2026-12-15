# E01 · Abtastung, S&H und quasi-kontinuierlicher Entwurf

5 min · zurück: [D02](D02_strecke_mit_ops.md) · weiter: [E02](E02_koeffizienten.md)

## Ziel
Wissen, was ein digitales RRG anders macht, und wann man es einfach wie ein analoges auslegen darf.

## Erklärung
Ein digitales RRG (µC, FPGA) arbeitet **zeitdiskret**: alle $T_{A}$ (Abtastzeit) wird x abgetastet (**Abtasteinheit A**), y berechnet und über ein **Sample & Hold (S&H)** als Treppenfunktion ausgegeben. Die Wertdiskretisierung (AD-Wandler) wird vernachlässigt.

| | analog | digital |
|---|---|---|
| Realisierung | OP-Schaltungen | µC, FPGA |
| Einstellparameter | Hardware (R, C) | Software |
| Arbeitsweise | wert- und zeitkontinuierlich | wert- und zeitdiskret |

**Quasi-kontinuierlicher Entwurf**: Die Einstellparameter wie im analogen Fall berechnen und einfach übernehmen. Zulässig nur, wenn
$$T_{A} < \frac{T_{min}}{10}  (T_{min} = kleinste Zeitkonstante des Regelsystems)$$
Bei thermischen und mechanischen Strecken meist kein Problem, bei unterlagerten **Stromregelungen** oft schon.

**z-Transformation**: $z = e^{pT_{A}}$. Eine Multiplikation mit $z^{−1}$ heißt **ein Abtastschritt Verzögerung**. Endwert: p = 0 ↔ **z = 1**.

## Aufgabe
Das kontinuierliche Regelsystem hat T = 1 ms, die Strecke hat $T_{1}$ = 0,36 ms und $T_{2}$ = 1,5 ms. Ist ein quasi-kontinuierlicher Entwurf mit $T_{A}$ = 250 µs zulässig? Wie groß darf $T_{A}$ höchstens sein?

<details><summary>Lösung</summary>

Kleinste Zeitkonstante: 0,36 ms → $T_{A} < 36 µs$. Mit 250 µs ist die Voraussetzung **nicht** erfüllt; man muss zeitdiskret entwerfen ([E04](E04_zd_regelung_erster_ordnung.md), [E05](E05_formale_entwurfsmethode.md)).
</details>

## Check
? Kleinste Zeitkonstante im Regelsystem $T_{min}$ = 2 ms. Bis zu welcher Abtastzeit ist der quasi-kontinuierliche Entwurf zulässig?
= 0,2 ms ±1 %
> Faustregel $T_{A} < T_{min}/10$

? Was bedeutet $z^{−1}$ im Blockschaltbild?
- [x] Verzögerung um einen Abtastschritt
- [ ] Integration über $T_{A}$
- [ ] Abtastung mit Halteglied

## Klausur
**H24 A1 F1.3** („Die Voraussetzung ist hier nicht erfüllt …“), **F26 A1 F1.8**, **H22 A1 F1.2/1.3** (maximale Abtastzeit), **F22 A1 F1.9**, **H23 A1 F1.3**, **F24 A1 F1.7**, **F25 A1 F1.2**.
