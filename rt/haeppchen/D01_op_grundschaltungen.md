# D01 · OP-Grundschaltungen und ihr Blockschaltbild

6 min · zurück: [C03](C03_unmittelbares_einschwingen.md) · weiter: [D02](D02_strecke_mit_ops.md)

## Ziel
Für jedes BSB-Element die passende Operationsverstärkerschaltung wählen – mit Vorzeichen.

## Erklärung
Idealer OP, Gegenkopplung auf den **invertierenden** Eingang: Der Minus-Eingang ist virtuelle Masse, also **Minuszeichen** bei allen invertierenden Schaltungen.

| Schaltung | Beschaltung | BSB |
|---|---|---|
| invertierender Verstärker | $R_{1}$ in, $R_{2}$ Rückkopplung | $u_{q} = −(R_{2}/R_{1})·u_{e}$ |
| Summierer (invertierend) | $R_{1}$…$R_{n}$ in, $R_{g}$ Rückk. | $u_{q} = −Σ (R_{g}/R_{i})·u_{e}_{i}$ |
| Integrator | R in, C Rückk. | $u_{q} = −u_{e}/(pRC)$ |
| PI-Glied | $R_{1}$ in, $R_{2}$ + C in Reihe Rückk. | $u_{q} = −(R_{2}/R_{1} + 1/(pR_{1}C))·u_{e}$ |
| $PT_{1}$-Glied | $R_{1}$ in, $R_{2}$ ∥ C Rückk. | $u_{q} = −(R_{2}/R_{1})/(1 + pR_{2}C)·u_{e}$ |
| gewichteter Differenzverstärker | $R_{3}$/$R_{4}$ am −, $R_{1}$/$R_{2}$ am + | $u_{q} = R_{2}(R_{3}+R_{4})/(R_{3}(R_{1}+R_{2}))·u_{e1} − (R_{4}/R_{3})·u_{e2}$ |
| Hystereseglied (nicht invertierend) | $R_{e}$ in an +, $R_{m}$ Rückk. | Schwellen $u_{e}↓ = −(R_{e}/R_{m})U_{+}$, $u_{e}↑ = (R_{e}/R_{m})U_{−}$ |

Vorzeichen-Strategie für ganze Schaltungen:
- Jede invertierende Stufe dreht das Vorzeichen. **Gerade** Anzahl → positiv.
- Ein Minus aus der Schaltung kann eine Minus-Summierstelle ersetzen: Summierer mit einem Eingang, der schon negativ ist.
- Zur Not am Ende ein **Inverter** ($R_{2}$ = $R_{1}$).

Bauteile: OPs TL081/TL082/TL084, LM358; Komparatoren LM311, LM339 (für Zweipunktregler).

## Aufgabe
Welche OP-Schaltung realisiert $x_{2} = y/(1 + pT_{2})$ und welches Vorzeichen hat ihr Ausgang? Wie bekommst du +$x_{2}$?

<details><summary>Lösung</summary>

$PT_{1}$-Glied: Eingangswiderstand $R_{1}$, Rückkopplung $R_{2}$ parallel C mit $R_{2}/R_{1} = 1$ und $R_{2}C = T_{2}$. Der Ausgang ist $−x_{2}$. Für +$x_{2}$ eine invertierende Stufe mit $R_{2}$ = $R_{1}$ nachschalten – oder −$x_{2}$ direkt in eine folgende invertierende Stufe geben, die das Vorzeichen wieder umdreht.
</details>

## Klausur
In fast jeder Klausur: **H25 A2 F2.11**, **H24 A2 F2.7**, **F24 A2 F2.12**, **F23 A1 F1.13**, **F22 A2 F2.13**, **H22 A1 F1.10**, **F26 A1 F1.10**, **H26 A1 F1.10** („Bauteilwerte müssen nicht berechnet werden“).
