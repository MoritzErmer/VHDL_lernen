# E02 · Der 2-Bit-Predictor ⭐

8 min · zurück: [E01](E01_bpb_1bit.md) · weiter: [E03](E03_vorhersagbar.md)

## Ziel
Die Zustände eines 2-Bit-Predictors von Iteration zu Iteration angeben.

## Erklärung
Idee: Die Vorhersage erst nach **zwei** Fehlern in Folge umdrehen. Jeder BPB-Eintrag ist ein kleiner Automat mit 2 Bit:

| Zustand | Vorhersage | verzweigt → | verzweigt nicht → |
|---|---|---|---|
| **00** | not taken (stabil) | 01 | 00 |
| **01** | not taken (Übergang) | **11** | 00 |
| **10** | taken (Übergang) | 11 | **00** |
| **11** | taken (stabil) | 11 | 10 |

Achtung, das ist **kein** Sättigungszähler: Aus 01 geht es bei *taken* direkt nach 11, aus 10 bei *not taken* direkt nach 00. So steht es im Skript (2 stabile Zustände 00 und 11, 2 Übergangszustände).

Typische Trefferrate mit 4096 Einträgen: über 90 %. Mehr als 2 Bit bringen nichts.

## Aufgabe
Wie in E01: Array A = {4, −2, −7, 5, 0, −1}, BPB gelöscht (00).
1. Gib den Zustand der Einträge von `bge` und `bne` **nach** jeder Iteration an.
2. Wie viele Fehlvorhersagen gibt es jetzt?
3. Warum ist es hier nicht besser als mit 1 Bit?

<details><summary>Lösung</summary>

1.

| nach Iteration | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|---|
| bge (T N N T T N) | 01 | 00 | 00 | 01 | 11 | 10 |
| bne (T T T T T N) | 01 | 11 | 11 | 11 | 11 | 10 |

2. `bge`: Vorhersagen N, N, N, N, N, T bei Verhalten T, N, N, T, T, N: falsch in 1, 4, 5, 6 = **4**. `bne`: Vorhersagen N, N, T, T, T, T bei T, T, T, T, T, N: falsch in 1, 2, 6 = **3**. Zusammen **7** (1 Bit: 6).
3. Das Array ist kurz: Der 2-Bit-Predictor braucht zwei Takenläufe zum „Lernen“. Sein Vorteil zeigt sich erst, wenn die Schleife **wieder** betreten wird: Dann steht `bne` auf 10, sagt sofort *taken* voraus und liegt richtig (1 Bit: nach dem Verlassen 0, also falsch). Und `bge` ist **datenabhängig** ohne klare Vorzugsrichtung, da hilft keine Hysterese.
</details>

## Klausur
**F23 A1 F7/F8** (Vorteil 2 Bit gegenüber 1 Bit, Tabelle 3 Zeilen × 10 Iterationen), **F20 A1 F3d/F4** (wie oft richtig vorhergesagt, Beispiel-Arrays mit maximal vielen bzw. wenigen Fehlvorhersagen), **H16** in den alten Prüfungsaufgaben.

## Kurzfragen
<details><summary>Welchen Vorteil hat ein 2-Bit-Predictor gegenüber einem 1-Bit-Predictor? (F23 A1 F7)</summary>

Eine einmalige Abweichung vom Regelfall ändert die Vorhersage nicht. Pro Abweichung gibt es nur eine Fehlvorhersage statt zwei.
</details>

<details><summary>Ein Eintrag steht auf 01. Der Sprung verzweigt. Neuer Zustand?</summary>

**11** (nicht 10): Aus dem Übergangszustand 01 geht es bei *taken* direkt in den stabilen Zustand 11.
</details>

<details><summary>Ein Eintrag steht auf 10. Der Sprung verzweigt nicht. Neuer Zustand?</summary>

**00**: Aus dem Übergangszustand 10 geht es bei *not taken* direkt in den stabilen Zustand 00.
</details>

<details><summary>Welche Zustände sagen „taken“ voraus?</summary>

11 und 10 (das obere Bit).
</details>

<details><summary>Lohnt sich ein 3- oder 4-Bit-Predictor?</summary>

Nein, laut Skript keine Vorteile gegenüber 2 Bit.
</details>
