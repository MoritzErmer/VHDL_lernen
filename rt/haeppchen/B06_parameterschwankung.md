# B06 · Parameterschwankungen als Störgröße

5 min · zurück: [B05](B05_stoergroessenbeobachter.md) · weiter: [C01](C01_begrenzung_windup.md)

## Ziel
Einen falsch angenommenen Streckenparameter als zusätzliche Störgröße darstellen.

## Erklärung
Der Regler wird mit **angenommenen** Werten V_y#, T₂# entworfen, die Strecke hat in Wahrheit V_y, T₂. Trick: Schreibe den echten Block als angenommenen Block **plus Fehlerterm** und fasse den Fehler als Störung auf.

Beispiel PT₁-Block `x₂ = (y − V_y·x₁)/(pT₂)` (aufgelöst: `pT₂·x₂ = y − V_y·x₁`):
```
pT₂#·x₂ = y − V_y#·x₁ − [ (V_y − V_y#)·x₁ + p(T₂ − T₂#)·x₂ ]
                         └────── z₁ ──────┘ └───── z₂ ─────┘
```
- `z₁ = (V_y − V_y#)·x₁`, `z₂ = (T₂ − T₂#)·dx₂/dt`, zusammen `z = z₁ + z₂`.
- Das System mit den **angenommenen** Parametern ist exakt das entworfene. Alles Fremde steckt in z.
- Damit funktionieren die bekannten Werkzeuge: Fgz ([B01](B01_stoerung_im_innern.md)), Beobachter für z ([B05](B05_stoergroessenbeobachter.md)), Aufschaltung ([B03](B03_stoergroessenaufschaltung.md)).

Folge: Ein Beobachter + Aufschaltung kompensiert auch **Parameterfehler** – solange der Beobachter selbst mit den angenommenen Parametern rechnet.

## Aufgabe
Der Block `x = y/(Kₓ + pT₁)` wird mit Kₓ# = 0,5 ausgelegt, tatsächlich ist Kₓ = 0,6. Schreibe die Strecke als angenommene Strecke mit Störung z und gib z an. Wie wirkt z stationär, wenn x = 1?

<details><summary>Lösung</summary>

```
pT₁·x = y − Kₓ·x = y − Kₓ#·x − (Kₓ − Kₓ#)·x
z = (Kₓ − Kₓ#)·x = 0,1·x
```
Bei x = 1 wirkt eine konstante Störung z = 0,1 am Eingang des Blocks – ohne Gegenmaßnahme entsteht eine bleibende Abweichung.
</details>

## Klausur
**H25 A2 F2.4** („Zeichnen Sie … so um, dass die Parameterschwankungen von V_y und T₂ als Störgrößen z₁ und z₂ … dargestellt werden“), **H23 A1 F1.10** (betriebspunktabhängiger Parameter), **F22 A2 F2.10** (modifizierte Störgröße z').
