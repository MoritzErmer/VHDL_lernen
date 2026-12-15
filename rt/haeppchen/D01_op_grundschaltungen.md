# D01 · OP-Grundschaltungen und ihr Blockschaltbild

6 min · zurück: [C03](C03_unmittelbares_einschwingen.md) · weiter: [D02](D02_strecke_mit_ops.md)

## Ziel
Für jedes BSB-Element die passende Operationsverstärkerschaltung wählen – mit Vorzeichen.

## Erklärung
Idealer OP, Gegenkopplung auf den **invertierenden** Eingang: Der Minus-Eingang ist virtuelle Masse, also **Minuszeichen** bei allen invertierenden Schaltungen.

| Schaltung | Beschaltung | BSB |
|---|---|---|
| invertierender Verstärker | R₁ in, R₂ Rückkopplung | `u_q = −(R₂/R₁)·u_e` |
| Summierer (invertierend) | R₁…Rₙ in, R_g Rückk. | `u_q = −Σ (R_g/Rᵢ)·u_eᵢ` |
| Integrator | R in, C Rückk. | `u_q = −u_e/(pRC)` |
| PI-Glied | R₁ in, R₂ + C in Reihe Rückk. | `u_q = −(R₂/R₁ + 1/(pR₁C))·u_e` |
| PT₁-Glied | R₁ in, R₂ ∥ C Rückk. | `u_q = −(R₂/R₁)/(1 + pR₂C)·u_e` |
| gewichteter Differenzverstärker | R₃/R₄ am −, R₁/R₂ am + | `u_q = R₂(R₃+R₄)/(R₃(R₁+R₂))·u_e1 − (R₄/R₃)·u_e2` |
| Hystereseglied (nicht invertierend) | R_e in an +, R_m Rückk. | Schwellen `u_e↓ = −(R_e/R_m)U₊`, `u_e↑ = (R_e/R_m)U₋` |

Vorzeichen-Strategie für ganze Schaltungen:
- Jede invertierende Stufe dreht das Vorzeichen. **Gerade** Anzahl → positiv.
- Ein Minus aus der Schaltung kann eine Minus-Summierstelle ersetzen: Summierer mit einem Eingang, der schon negativ ist.
- Zur Not am Ende ein **Inverter** (R₂ = R₁).

Bauteile: OPs TL081/TL082/TL084, LM358; Komparatoren LM311, LM339 (für Zweipunktregler).

## Aufgabe
Welche OP-Schaltung realisiert `x₂ = y/(1 + pT₂)` und welches Vorzeichen hat ihr Ausgang? Wie bekommst du +x₂?

<details><summary>Lösung</summary>

PT₁-Glied: Eingangswiderstand R₁, Rückkopplung R₂ parallel C mit `R₂/R₁ = 1` und `R₂C = T₂`. Der Ausgang ist `−x₂`. Für +x₂ eine invertierende Stufe mit R₂ = R₁ nachschalten – oder −x₂ direkt in eine folgende invertierende Stufe geben, die das Vorzeichen wieder umdreht.
</details>

## Klausur
In fast jeder Klausur: **H25 A2 F2.11**, **H24 A2 F2.7**, **F24 A2 F2.12**, **F23 A1 F1.13**, **F22 A2 F2.13**, **H22 A1 F1.10**, **F26 A1 F1.10**, **H26 A1 F1.10** („Bauteilwerte müssen nicht berechnet werden“).
