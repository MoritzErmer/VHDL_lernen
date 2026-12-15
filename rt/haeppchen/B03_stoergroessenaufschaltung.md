# B03 · Störgrößenaufschaltung: Maßnahme 1 und 2

5 min · zurück: [B02](B02_allgemeine_form.md) · weiter: [B04](B04_bypass_und_rueckfuehrung.md)

## Ziel
Eine Aufschaltung der (nachgebildeten) Störgröße entwerfen, die die bleibende oder die ganze Störwirkung beseitigt.

## Erklärung
Idee: Die Störung wirkt wie `−z·(Cₘ(p) + aₘ(p)/K)` am Eingang ([B02](B02_allgemeine_form.md)). Also schalte die **Nachbildung z\*** (oder z_B) mit **umgekehrtem Vorzeichen** genau dort auf.

| | Aufschaltung an der Summierstelle vor K | Wirkung |
|---|---|---|
| **Maßnahme 1** (stationär) | `+z*·(Cₘ(0) + aₘ(0)/K)` | keine **bleibende** Abweichung |
| **Maßnahme 2** (dynamisch) | `+z*·(Cₘ(p) + aₘ(p)/K)` | Störung **vollständig** eliminiert |

Beispiel (Bild in [B01](B01_stoerung_im_innern.md)): Maßnahme 1 `z*·(1/K + K₂)`, Maßnahme 2 `z*·((1 + pT₂)/K + K₂)`.

Aufschaltung **am Ausgang des RRG** (hinter K, Signal v): alles mal K:
```
v = z*·( K·Cₘ(0) + aₘ(0) )       stationär
v_dyn = z*·( K·Cₘ(p) + aₘ(p) )    dynamisch
```

Warum wird Maßnahme 2 selten genutzt? Die Polynome enthalten **p**, also **Differenzierer**: Messrauschen wird verstärkt, und schnelle Ableitungen sind kaum realisierbar.

## Aufgabe
Aus [B02](B02_allgemeine_form.md): `Cₘ = K₃`, `aₘ = pT₃`. Gib die Aufschaltung v am Ausgang des RRG an, die die bleibende Abweichung vermeidet, und v_dyn, die z vollständig eliminiert.

<details><summary>Lösung</summary>

```
v     = z_B·( K·K₃ + 0 ) = K·K₃·z_B
v_dyn = z_B·( K·K₃ + pT₃ )
```
v_dyn braucht die Ableitung von z_B – deshalb in der Praxis meist nur v.
</details>

## Klausur
**H25 A2 F2.10** (v und v_dyn, „Warum … selten angewendet?“), **F22 A2 F2.12**, **H26 A2 F2.9**, **H22 A2 F2.10** (Einfluss eines Begrenzers auf die Aufschaltung).
