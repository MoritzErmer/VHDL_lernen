# A09 · Maximale Stellgröße beim Führungssprung

4 min · zurück: [A08](A08_endwertsatz.md) · weiter: [A10](A10_stabilitaet.md)

## Ziel
$y_{max}$ eines Zustandsregelsystems nach einem Sprung von w angeben – ohne Rechnung im Zeitbereich.

## Erklärung
Direkt nach dem Sprung (t = $0^{+}$) haben alle Zustandsgrößen noch ihren alten Wert, denn Blöcke mit Zeitverhalten können nicht springen. Nur w springt. Also:
$$y(0^{+}) = K·(w(0^{+}) − K_{1}·x_{1}(0) − K_{2}·x_{2}(0) − …)$$
Aus dem eingeschwungenen Zustand mit x = 0 bei w: 0 → 1:
$$y_{max} = K·1 = K$$
(Gilt, solange danach alle Rückführungen y nur verkleinern – das ist bei gut gedämpften Systemen der Fall.)

Warum wichtig? Das Stellglied hat eine **begrenzte Stellreserve**. Ist $y_{max}$ größer als die Grenze, geht das Stellglied in **Begrenzung**, das System ist nicht mehr linear ([C01](C01_begrenzung_windup.md)). Ein kleineres T (schneller) heißt größeres K, also größeres $y_{max}$.

## Aufgabe
1. K = 10 aus [A07](A07_koeffizientenvergleich.md). Wie groß ist $y_{max}$ für w: 0 → 1?
2. Das System war bei w = 0,5 eingeschwungen ($K_{w}$ = 1, also $x_{1}$ = 0,5 und $x_{2}$ = $x_{1}$ = 0,5, weil das zweite $PT_{1}$ die Verstärkung 1 hat). Jetzt springt w auf 1. Wie groß ist y direkt danach?

<details><summary>Lösung</summary>

1. $y_{max} = K = 10$
2. $y(0^{+}) = 10·(1 − 0,82·0,5 − 0,08·0,5) = 10·(1 − 0,45) = 5,5$
</details>

## Check
? Zustandsregelung mit K = 25, Start in Ruhe, Sprung w: 0 → 0,4. Wie groß ist $y_{max}$?
= 10 ±1 %
> $y(0^{+}) = K·w = 25·0,4$, Zustandsgrößen springen nicht.

? K = 10, $K_{1}$ = 0,82, $K_{2}$ = 0,08, eingeschwungen bei w = 0,2 ($x_{1}$ = $x_{2}$ = 0,2). Sprung auf w = 1. y direkt danach?
= 8,2 ±1 %
> $10·(1 − 0,82·0,2 − 0,08·0,2) = 10·0,82$

? Kleineres T (schnelleres Sollverhalten) bewirkt …
- [x] größeres K und größeres $y_{max}$
- [ ] kleineres $y_{max}$
- [ ] keine Änderung von $y_{max}$
> Schneller heißt mehr Stellaufwand, Gefahr der Begrenzung.

## Klausur
**H25 A1 F1.2** („Berechnen Sie den Zahlenwert der sich maximal einstellenden Stellgröße $y_{max}$“), **H25 A1 F1.6/1.7** (zeitdiskret, siehe [E04](E04_zd_regelung_erster_ordnung.md)).
