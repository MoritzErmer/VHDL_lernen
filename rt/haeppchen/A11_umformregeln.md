# A11 · Blockschaltbild umformen

5 min · zurück: [A10](A10_stabilitaet.md) · weiter: [B01](B01_stoerung_im_innern.md)

## Ziel
Summierstellen verschieben, um eine Störgröße an den Eingang zu bringen.

## Erklärung
Drei Regeln aus der Übung:

**1. Summierstelle vorverlegen** (gegen die Signalrichtung über einen Block): das verschobene Signal durch den Block teilen.

![Summierstelle vor den Block verlegen](../../diagrams/RT_A11_vorverlegen.svg)

**2. Zwei Summierstellen zusammenfassen**: hintereinander liegende Summierstellen dürfen zu einer verschmolzen werden, Vorzeichen bleiben.

**3. Summierstelle über eine Verzweigung** (nach hinten): Das Signal, das abzweigt, enthielt vorher z nicht. Also muss man auf dem Abzweig **z wieder dazurechnen** (mit umgekehrtem Vorzeichen).

Merksatz: Das BSB muss nachher **dieselben Gleichungen** liefern. Im Zweifel beide Varianten als Gleichung aufschreiben und vergleichen.

## Aufgabe
In der Zustandsregelung aus [A05](A05_zustandsregelung_entwerfen.md) greift z (Minus) zwischen x₂ und `1/(1 + pT₁)` an. Verschiebe z schrittweise bis zur Summierstelle vor K. Welches Signal kommt dort an?

<details><summary>Lösung</summary>

1. **Über die Verzweigung von x₂ nach vorne** (Regel 3): z wird jetzt vor dem Abzweig abgezogen. Damit K₂ weiter das echte x₂ sieht, kommt in die K₂-Rückführung `+z` dazu.
2. **Über den Block `1/(1 + pT₂)`** (Regel 1): Hinter K wird `z·(1 + pT₂)` abgezogen. Die Korrektur in der K₂-Rückführung wird nach K₂ zu `+z·K₂`.
3. **Über K** und zusammenfassen (Regel 2): Der Störanteil `z(1 + pT₂)/K` und der Anteil `z·K₂` (der über die Minus-Rückführung wirkt) landen beide mit Minus an der Summierstelle vor K:
```
− z·( (1 + pT₂)/K + K₂ )
```
Genau diesen Ausdruck findest du in der Störübertragungsfunktion wieder: `Fgz = −((1 + pT₂)/K + K₂)·Fg` ([B01](B01_stoerung_im_innern.md)).
</details>

## Klausur
„Zeichnen Sie den Teil der Übertragungsstrecke so um, dass …“: **H25 A2 F2.4**. Grundlage für Störgrößenaufschaltung **H25 A2 F2.10**.
