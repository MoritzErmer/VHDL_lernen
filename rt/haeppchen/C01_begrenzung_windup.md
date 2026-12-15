# C01 · Begrenzung, Wind-up, Anti-Wind-up

5 min · zurück: [B06](B06_parameterschwankung.md) · weiter: [C02](C02_zweipunktregler.md)

## Ziel
Erklären, wann ein Regelsystem den linearen Bereich verlässt, und was beim Integrierer dann schiefgeht.

## Erklärung
Reale Stellglieder haben eine **begrenzte Stellreserve** (max. Spannung, Druck, Drehzahl). Überschreitet das RRG diese Grenze, ist das System **nicht mehr linear**: Übertragungsfunktionen gelten nicht mehr, nur noch Simulation.

Wichtige nichtlineare Blöcke: **Begrenzer**, **Multiplizierer**, **Dividierer**, **Zweipunktglied** (Relais), Hystereseglied.

**Wind-up-Effekt** (bei I-Anteil: PI-Regler, Bypass-Integrierer):
1. Großer Sollwertsprung → y will größer sein als die Grenze → Stellglied in Begrenzung.
2. Die Regeldifferenz bleibt lange groß, der **Integrierer integriert weiter auf** („wickelt sich auf“).
3. Wenn x den Sollwert erreicht, ist der Integrierer viel zu groß → **Überschwingen**, das er erst wieder „abwickeln“ muss.

**Anti-Wind-up**: Den Integrierer anhalten bzw. zurückführen, solange das Stellglied in Begrenzung ist (z. B. Differenz $y_{soll} − y_{begrenzt}$ auf den Integrierer zurückkoppeln).

Prüfen, ob linear bleibt: $y_{max}$ ([A09](A09_maximale_stellgroesse.md)) mit der Stellreserve vergleichen.

## Aufgabe
Ein Zustandsregler mit Bypass-Integrierer hat K = 10, das Stellglied begrenzt auf ±5. Der Sollwert springt von 0 auf 1.
1. Ist das System linear?
2. Was beobachtest du an x und am Bypass-Integrierer?

<details><summary>Lösung</summary>

1. Nein: $y(0^{+}) = K = 10 > 5$ → Begrenzung.
2. x steigt langsamer als geplant (nur y = 5 wirkt). Der Bypass-Integrierer integriert in dieser Zeit $w − x > 0$ weiter auf. Wenn das Stellglied die Begrenzung verlässt, ist sein Wert zu groß → x schwingt über, bis der Integrierer wieder abgebaut ist. Abhilfe: Anti-Wind-up.
</details>

## Klausur
**H24 A2 F2.11** (Bypass-I-Regelschleife mit Begrenzung), **H22 A2 F2.10** (Einfluss des Begrenzungsglieds), **H22 A2 F2.11/2.12** (zeitliche Verläufe).
