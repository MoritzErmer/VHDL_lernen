# A01 · Die Sprache des Regelkreises

5 min · weiter: [A02](A02_blockschaltbild_lesen.md)

## Ziel
Die Bezeichnungen aus Skript und Klausur sicher lesen: w, x, y, z, RRG, ÜS, p, Index p/n, Eigenschafts- und Einstellparameter.

## Erklärung
Eine **Regelung** misst die Regelgröße fortlaufend, vergleicht sie mit der Führungsgröße und greift so ein, dass beide übereinstimmen. Anders als eine Steuerung hat sie immer eine **Rückführung**, deshalb muss man die **Stabilität** prüfen.

| Zeichen | Name | Beispiel |
|---|---|---|
| w | Führungsgröße (Sollwert) | gewünschte Drehzahl |
| x | Regelgröße (Istwert) | Drehzahl, Kondensatorspannung |
| y | Stellgröße (Ausgang des RRG) | Ankerspannung |
| z | Störgröße | Lastmoment, Laststrom |
| x₁, x₂, … | Zustandsgrößen der Strecke | Strom, Spannung, Lage |
| RRG | Regel-Rechen-Gerät (der Regler) | OP-Schaltung, µC |
| ÜS | Übertragungsstrecke (die Regelstrecke) | Maschine, LC-Filter |

Weitere Konventionen der Vorlesung:
- **p** ist die Laplace-Variable (statt s). `d/dt → p` gilt, wenn alle Anfangswerte null sind.
- Index **p** = physikalische Größe (`i_p` in A), Index **n** = Bezugsgröße (`i_n`). Normierte Größen heißen wieder schlicht `i`.
- **Einstellparameter**: was du im RRG wählst (K, K₁, K₂, …, T_By).
- **Eigenschaftsparameter**: was das Einschwingverhalten beschreibt (K_w, T, q₂, q₃, …).
- **Fg(p) = x/w**: Führungsübertragungsfunktion („Führungs-FG“), **Fgz(p) = x/z**: Störübertragungsfunktion.
- **Fs(p)|OR = x/y**: Übertragungsfunktion der Strecke **o**hne **R**egler.

## Aufgabe
In einer Klausur steht: „Entwerfen Sie ein Regelsystem nach dem Prinzip der Rückführung eines vollständigen, zeitlich konstant gewichteten Satzes von Zustandsgrößen.“
1. Was ist damit gemeint?
2. Was davon sind Einstellparameter, was Eigenschaftsparameter: K, T, q₂, K₁, K_w, K₂?

<details><summary>Lösung</summary>

1. Eine **Zustandsregelung**: **jede** Zustandsgröße der Strecke (x₁, x₂, …) wird mit einem konstanten Faktor (K₁, K₂, …) gewichtet ans RRG zurückgeführt, dazu der Vorwärtsfaktor K. Siehe [A05](A05_zustandsregelung_entwerfen.md).
2. Einstellparameter: K, K₁, K₂. Eigenschaftsparameter: K_w, T, q₂.
</details>

## Klausur
Jede Klausur (F22 bis H26) beginnt Aufgabenteile mit genau diesem Satz, z. B. **H25 A1 F1.1**, **H25 A2 F2.2**.
