# A09 · Maximale Stellgröße beim Führungssprung

4 min · zurück: [A08](A08_endwertsatz.md) · weiter: [A10](A10_stabilitaet.md)

## Ziel
y_max eines Zustandsregelsystems nach einem Sprung von w angeben – ohne Rechnung im Zeitbereich.

## Erklärung
Direkt nach dem Sprung (t = 0⁺) haben alle Zustandsgrößen noch ihren alten Wert, denn Blöcke mit Zeitverhalten können nicht springen. Nur w springt. Also:
```
y(0⁺) = K·(w(0⁺) − K₁·x₁(0) − K₂·x₂(0) − …)
```
Aus dem eingeschwungenen Zustand mit x = 0 bei w: 0 → 1:
```
y_max = K·1 = K
```
(Gilt, solange danach alle Rückführungen y nur verkleinern – das ist bei gut gedämpften Systemen der Fall.)

Warum wichtig? Das Stellglied hat eine **begrenzte Stellreserve**. Ist y_max größer als die Grenze, geht das Stellglied in **Begrenzung**, das System ist nicht mehr linear ([C01](C01_begrenzung_windup.md)). Ein kleineres T (schneller) heißt größeres K, also größeres y_max.

## Aufgabe
1. K = 10 aus [A07](A07_koeffizientenvergleich.md). Wie groß ist y_max für w: 0 → 1?
2. Das System war bei w = 0,5 eingeschwungen (K_w = 1, also x₁ = 0,5 und x₂ = x₁ = 0,5, weil das zweite PT₁ die Verstärkung 1 hat). Jetzt springt w auf 1. Wie groß ist y direkt danach?

<details><summary>Lösung</summary>

1. `y_max = K = 10`
2. `y(0⁺) = 10·(1 − 0,82·0,5 − 0,08·0,5) = 10·(1 − 0,45) = 5,5`
</details>

## Klausur
**H25 A1 F1.2** („Berechnen Sie den Zahlenwert der sich maximal einstellenden Stellgröße y_max“), **H25 A1 F1.6/1.7** (zeitdiskret, siehe [E04](E04_zd_regelung_erster_ordnung.md)).
