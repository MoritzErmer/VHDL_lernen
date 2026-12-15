# B04 · Bypass-Integrierer und Rückführung hinter der Störung

5 min · zurück: [B03](B03_stoergroessenaufschaltung.md) · weiter: [B05](B05_stoergroessenbeobachter.md)

## Ziel
Zwei weitere Wege gegen bleibende Regelabweichung kennen und begründen, wann sie funktionieren.

## Erklärung
**Bypass-Integrierer** (überlagerte I-Regelschleife): Die Regeldifferenz `w − x` wird über `1/(pT_By)` integriert und zusätzlich auf die Summierstelle vor K gegeben. Solange `w ≠ x`, läuft der Integrierer weiter – also ist im stationären Zustand **x = w**, egal welche Störung oder Parameterabweichung.
- Vorteil: robust, braucht keine Nachbildung von z.
- Nachteil: Ordnung steigt um 1; T_By beeinflusst das Einschwingen nur in engem Spielraum; Gefahr von **Wind-up** bei Begrenzung ([C01](C01_begrenzung_windup.md)).

**Rückführung hinter der Störgröße**: Statt der Zustandsgröße m wird `m' = m − z` zurückgeführt (gemessen hinter dem Eingriff). Dann wird in Fgz aus `Cₘ + aₘ/K` nur noch `aₘ/K`:
```
Fgz,res(p) = −( aₘ(p)/K ) · Fg(p)
```
Die bleibende Abweichung verschwindet genau dann, wenn **aₘ(0) = 0**, also wenn **Block 1 integrierendes Verhalten** hat (`1/(pT)`).
Praktisch realisierbar nur, wenn `m − z` **messbar** ist (z. B. Kondensatorstrom statt Drosselstrom beim LC-Filter).

## Aufgabe
1. Block 1 ist `1/(pT₃)`. Hilft die Rückführung von `x₃' = x₃ − z`?
2. Block 1 ist `1/(1 + pT₂)`. Hilft die Rückführung von `x₂ − z`?

<details><summary>Lösung</summary>

1. Ja: `aₘ = pT₃`, `aₘ(0) = 0` → `Fgz,res(0) = 0`, keine bleibende Abweichung.
2. Nein: `aₘ(0) = 1` → `Fgz,res(0) = −K_w/K ≠ 0`. Die Abweichung wird nur kleiner (K₂ fällt weg).
</details>

## Klausur
**H25 A2 F2.7** („Lässt sich durch die Rückführung von x₃' = x₃ − z … vermeiden? Praktisch realisierbar?“), **H24 A2 F2.12**, Bypass-I-Regler **F23 A1 F1.10/1.11**, **H24 A2 F2.11**.
