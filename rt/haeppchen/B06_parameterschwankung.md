# B06 · Parameterschwankungen als Störgröße

5 min · zurück: [B05](B05_stoergroessenbeobachter.md) · weiter: [C01](C01_begrenzung_windup.md)

## Ziel
Einen falsch angenommenen Streckenparameter als zusätzliche Störgröße darstellen.

## Erklärung
Der Regler wird mit **angenommenen** Werten $V_{y#}$, $T_{2}#$ entworfen, die Strecke hat in Wahrheit $V_{y}$, $T_{2}$. Trick: Schreibe den echten Block als angenommenen Block **plus Fehlerterm** und fasse den Fehler als Störung auf.

Beispiel $PT_{1}$-Block $x_{2} = (y − V_{y}·x_{1})/(pT_{2})$ (aufgelöst: $pT_{2}·x_{2} = y − V_{y}·x_{1}$):
$$pT_{2}^{\#}·x_{2} = y − V_{y}^{\#}·x_{1} − [ z_{1} + z_{2} ]$$

$$
z_{1} & = (V_{y} − V_{y}^{\#})·x_{1} \\
z_{2} & = p(T_{2} − T_{2}^{\#})·x_{2}
$$
- $z_{1} = (V_{y} − V_{y#})·x_{1}$, $z_{2} = (T_{2} − T_{2}#)·dx_{2}/dt$, zusammen $z = z_{1} + z_{2}$.
- Das System mit den **angenommenen** Parametern ist exakt das entworfene. Alles Fremde steckt in z.
- Damit funktionieren die bekannten Werkzeuge: Fgz ([B01](B01_stoerung_im_innern.md)), Beobachter für z ([B05](B05_stoergroessenbeobachter.md)), Aufschaltung ([B03](B03_stoergroessenaufschaltung.md)).

Folge: Ein Beobachter + Aufschaltung kompensiert auch **Parameterfehler** – solange der Beobachter selbst mit den angenommenen Parametern rechnet.

## Aufgabe
Der Block $x = y/(K_{x} + pT_{1})$ wird mit $K_{x}#$ = 0,5 ausgelegt, tatsächlich ist $K_{x}$ = 0,6. Schreibe die Strecke als angenommene Strecke mit Störung z und gib z an. Wie wirkt z stationär, wenn x = 1?

<details><summary>Lösung</summary>

$$
pT_{1}·x & = y − K_{x}·x = y − K_{x}#·x − (K_{x} − K_{x}#)·x \\
z & = (K_{x} − K_{x}#)·x = 0,1·x
$$
Bei x = 1 wirkt eine konstante Störung z = 0,1 am Eingang des Blocks – ohne Gegenmaßnahme entsteht eine bleibende Abweichung.
</details>

## Klausur
**H25 A2 F2.4** („Zeichnen Sie … so um, dass die Parameterschwankungen von $V_{y}$ und $T_{2}$ als Störgrößen $z_{1}$ und $z_{2}$ … dargestellt werden“), **H23 A1 F1.10** (betriebspunktabhängiger Parameter), **F22 A2 F2.10** (modifizierte Störgröße z').
