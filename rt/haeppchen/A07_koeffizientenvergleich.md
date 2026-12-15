# A07 · Koeffizientenvergleich und Sollverhalten

6 min · zurück: [A06](A06_fuehrungs_uef.md) · weiter: [A08](A08_endwertsatz.md)

## Ziel
Berechnung von K, $K_{1}$, $K_{2}$ aus dem gewünschten Einschwingverhalten.

## Erklärung
**Sollübertragungsfunktion** (n = Ordnung):
$$\frac{x}{w} \overset{!}{=} K_{w} · \frac{1}{1 + pT + p^{2}q_{2}T^{2} + … + p^{n}q_{n}T^{n}}$$
- **$K_{w}$**: Führungsbeiwert, meist 1 (übereinstimmende Führungs- und Regelgröße)
- **T**: Zeitmaßstab
- **$q_{2}$ … $q_{n}$**: Form, aus der Tabelle der Relationskoeffizienten

| Verhalten | $q_{2}$ (n=2) | $q_{2}$, $q_{3}$ (n=3) |
|---|---|---|
| kritische Dämpfung | 0,25 | 0,3333 · 0,0370 |
| Bessel | 0,3333 | 0,4000 · 0,0667 |
| Butterworth / SÜF | 0,5 | 0,5 · 0,125 |
| ITAE | 0,5 | 0,3786 · 0,1006 |

**Rezept** (Beispiel [A06](A06_fuehrungs_uef.md), N = 1 + $KK_{1}$ + $KK_{2}$):
1. Koeffizientenvergleich pro Potenz von p:
$$
p^{2}:  q_{2}T^{2} & = \frac{T_{1}T_{2}}{N} \\
p^{1}:  T & = \frac{T_{1} + T_{2} + KK_{2}T_{1}}{N} \\
p^{0}:  K_{w} & = \frac{K}{N}
$$
2. Start beim höchsten p: erst N, dann K = $K_{w}$·N, dann $KK_{2}$, zuletzt $KK_{1}$ = N − 1 − $KK_{2}$.

## Aufgabe
$T_{1}$ = 10 ms, $T_{2}$ = 2 ms. Gefordert: $K_{w}$ = 1, T = 2 ms, $q_{2}$ = 0,5. Gesucht: N, K, $K_{2}$, $K_{1}$.

<details><summary>Lösung</summary>

$$N = \frac{T_{1}T_{2}}{q_{2}T^{2}} = \frac{20 ms^{2}}{0,5·4 ms^{2}} = 10$$

$$K = K_{w}·N = 10$$

$$KK_{2} = \frac{T·N − T_{1} − T_{2}}{T_{1}} = \frac{20 − 12}{10} = 0,8  →  K_{2} = 0,08$$

$$KK_{1} = N − 1 − KK_{2} = 8,2  →  K_{1} = 0,82$$

Probe: K/N = 1 ✓
</details>

## Check
? Welcher Koeffizient liefert im Rezept als Erstes N?
- [ ] der von $p^{0}$
- [ ] der von $p^{1}$
- [x] der von $p^{2}$ (höchste Potenz)
> Höchste Potenz: nur N unbekannt, alle Streckenwerte bekannt.

? $T_{1}$ = 20 ms, $T_{2}$ = 5 ms, T = 5 ms, $q_{2}$ = 0,25. Wie groß ist N?
= 16 ±1 %
> $N = T_{1}T_{2}/(q_{2}T^{2}) = 100/(0,25·25) = 16$

? Gleiche Werte, $K_{w}$ = 1. Wie groß ist $K_{2}$ (mit K = N)?
= 0,172 ±2 %
> $KK_{2} = (T·N − T_{1} − T_{2})/T_{1} = (80 − 25)/20 = 2,75$, also $K_{2} = 2,75/16 ≈ 0,172$

## Klausur
In jeder Klausur mehrfach, z. B. **H25 A2 F2.3** ($q_{3}$ dazu, n = 3), **H24 A1 F1.3**, **H24 A2 F2.9**, **H26 A2 F2.4/2.8**, **F25 A2 F2.8**. Relationskoeffizienten: auf den Spickzettel.
