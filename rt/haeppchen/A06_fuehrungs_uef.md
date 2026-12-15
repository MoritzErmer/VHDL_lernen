# A06 · Führungsübertragungsfunktion Fg(p) aufstellen

6 min · zurück: [A05](A05_zustandsregelung_entwerfen.md) · weiter: [A07](A07_koeffizientenvergleich.md)

## Ziel
Fg(p) = x/w eines Zustandsregelsystems in der Normalform $K_{w} / (1 + …)$ angeben.

## Erklärung
Schema (aus jeder Musterlösung):
1. Regelgesetz hinschreiben: $y = K·(w − K_{1}x_{1} − K_{2}x_{2})$.
2. **Alle** Zustandsgrößen und y durch x = $x_{1}$ ausdrücken (von hinten aufrollen, [A03](A03_uef_aus_bsb.md)).
3. Einsetzen, alles mit $x_{1}$ auf eine Seite, nach p sortieren.
4. Durch das Absolutglied teilen → Normalform.

Beispiel Strecke aus [A05](A05_zustandsregelung_entwerfen.md):
$$x_{2} = (1 + pT_{1})·x_{1},  y = (1 + pT_{2})(1 + pT_{1})·x_{1}$$

$$K·(w − K_{1}x_{1} − K_{2}(1 + pT_{1})x_{1}) = (1 + p(T_{1}+T_{2}) + p^{2}T_{1}T_{2})·x_{1}$$

$$K·w = (1 + KK_{1} + KK_{2} + p(T_{1} + T_{2} + KK_{2}T_{1}) + p^{2}T_{1}T_{2})·x_{1}$$
Normalform (N = 1 + $KK_{1}$ + $KK_{2}$):
$$Fg(p) = \frac{K/N}{1 + p·(T_{1}+T_{2}+KK_{2}T_{1})/N + p^{2}·T_{1}T_{2}/N}$$
Kontrolle: Jede Klammer muss dimensionsrichtig sein (p·Zeit ist dimensionslos).

## Aufgabe
Strecke $y → 1/(1 + pT_{2}) → x_{2} → 1/(pT_{1}) → x_{1} = x$, Regelgesetz $y = K(w − K_{1}x_{1} − K_{2}x_{2})$. Stelle Fg(p) in Normalform auf.

<details><summary>Lösung</summary>

$$
x_{2} & = pT_{1}·x_{1},   y = (1 + pT_{2})·pT_{1}·x_{1} \\
K·w & = (KK_{1} + p(T_{1} + KK_{2}T_{1}) + p^{2}T_{1}T_{2})·x_{1}
$$

$$Fg(p) = \frac{1/K_{1}}{1 + p·\frac{T_{1}(1 + KK_{2})}{KK_{1}} + p^{2}·\frac{T_{1}T_{2}}{KK_{1}}}$$
$K_{w}$ = 1/$K_{1}$: wegen des I-Glieds hängt der Endwert nur von $K_{1}$ ab.
</details>

## Klausur
**H25 A2 F2.3**, **H24 A1 F1.3**, **H24 A2 F2.9**, **F25 A2 F2.2**, **H26 A2 F2.4**, **F22 A2 F2.8**.
