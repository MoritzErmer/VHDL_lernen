# B03 · Störgrößenaufschaltung: Maßnahme 1 und 2

5 min · zurück: [B02](B02_allgemeine_form.md) · weiter: [B04](B04_bypass_und_rueckfuehrung.md)

## Ziel
Eine Aufschaltung der (nachgebildeten) Störgröße entwerfen, die die bleibende oder die ganze Störwirkung beseitigt.

## Erklärung
Idee: Die Störung wirkt wie $−z·(C_{m}(p) + a_{m}(p)/K)$ am Eingang ([B02](B02_allgemeine_form.md)). Also schalte die **Nachbildung z\*** (oder $z_{B}$) mit **umgekehrtem Vorzeichen** genau dort auf.

| | Aufschaltung an der Summierstelle vor K | Wirkung |
|---|---|---|
| **Maßnahme 1** (stationär) | $+z*·(C_{m}(0) + a_{m}(0)/K)$ | keine **bleibende** Abweichung |
| **Maßnahme 2** (dynamisch) | $+z*·(C_{m}(p) + a_{m}(p)/K)$ | Störung **vollständig** eliminiert |

Beispiel (Bild in [B01](B01_stoerung_im_innern.md)): Maßnahme 1 $z*·(1/K + K_{2})$, Maßnahme 2 $z*·((1 + pT_{2})/K + K_{2})$.

Aufschaltung **am Ausgang des RRG** (hinter K, Signal v): alles mal K:
$$
v & = z*·( K·C_{m}(0) + a_{m}(0) )  stationär \\
v_{dyn} & = z*·( K·C_{m}(p) + a_{m}(p) )  dynamisch
$$

Warum wird Maßnahme 2 selten genutzt? Die Polynome enthalten **p**, also **Differenzierer**: Messrauschen wird verstärkt, und schnelle Ableitungen sind kaum realisierbar.

## Aufgabe
Aus [B02](B02_allgemeine_form.md): $C_{m} = K_{3}$, $a_{m} = pT_{3}$. Gib die Aufschaltung v am Ausgang des RRG an, die die bleibende Abweichung vermeidet, und $v_{dyn}$, die z vollständig eliminiert.

<details><summary>Lösung</summary>

$$
v & = z_{B}·( K·K_{3} + 0 ) = K·K_{3}·z_{B} \\
v_{dyn} & = z_{B}·( K·K_{3} + pT_{3} )
$$
$v_{dyn}$ braucht die Ableitung von $z_{B}$ – deshalb in der Praxis meist nur v.
</details>

## Klausur
**H25 A2 F2.10** (v und $v_{dyn}$, „Warum … selten angewendet?“), **F22 A2 F2.12**, **H26 A2 F2.9**, **H22 A2 F2.10** (Einfluss eines Begrenzers auf die Aufschaltung).
