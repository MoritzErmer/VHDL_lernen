# E03 · Welche Sprünge sind gut vorhersagbar?

5 min · zurück: [E02](E02_bpb_2bit.md) · weiter: [E04](E04_btc.md)

## Ziel
Für jeden Sprung eines Programms begründen, ob ihn eine dynamische Vorhersage gut trifft.

## Erklärung
Die Begründungsfrage kommt in fast jeder Klausur. Die Antworten sind immer dieselben:

| Sprung | vorhersagbar? | Begründung |
|---|---|---|
| Schleifensprung (`bne r2,loop` am Ende) | gut | klare Vorzugsrichtung, verzweigt bis auf das Ende immer |
| Abbruchtest am Kopf (`beq r2,ret`) | gut | verzweigt fast nie, nur beim Schleifenende |
| `if` auf Daten (`bge r5,…`) | schlecht | **datenabhängig**, oft ohne Vorzugsrichtung |
| `if` auf Sonderfälle (Fehler, Null) | gut | Vorzugsrichtung „Sonderfall tritt nicht ein“ |
| `bra` | immer richtig | unbedingt, statisches Ziel |
| `jmp r31` | mit Return Address Stack gut | dynamisches Ziel, Rücksprung (E06) |

Folgen einer Fehlvorhersage werden mit tieferen Pipelines und superskalaren Prozessoren **dramatisch**: Alle „in-flight“-Befehle danach müssen verworfen werden.

Abhilfe für datenabhängige `if`s: **bedingte Befehle** bzw. Branchless Programming (G05, C04). Schleifensprünge kann man so **nicht** ersetzen.

## Aufgabe
```ikr
1  loop:  beq  r2,ende
2         ldd  r5 := (r1,0)
3         and0i r6 := r5,#1
4         bne  r6,odd
5         add  r3 := r3,r5
6         bra  next
7  odd:   add  r4 := r4,r5
8  next:  addi r1 := r1,#1
9         addi r2 := r2,#-1
10        bra  loop
```
Welche Sprünge lassen sich gut vorhersagen, welche nicht? Begründe.

<details><summary>Lösung</summary>

- Zeile 1 `beq`: **gut**, verzweigt nur beim Schleifenende (Vorzugsrichtung *not taken*).
- Zeile 4 `bne`: **schlecht**, hängt davon ab, ob das Element ungerade ist: datenabhängig, keine Vorzugsrichtung.
- Zeile 6 und 10 `bra`: **immer richtig** (unbedingt, statisches Ziel; mit BTC sogar ohne Straftakt).
</details>

## Klausur
**F23 A1 F4** (fast wörtlich), **F23 A2 F11**, **F24 A2 F14**, **F26 A1 F4b**, **H18 A1 F3**. Immer mit „datenabhängig“ bzw. „Vorzugsrichtung“ begründen.

## Kurzfragen
<details><summary>Warum lassen sich Sprünge in if-Anweisungen auf Daten oft schlecht vorhersagen?</summary>

Ihr Verhalten ist datenabhängig und hat oft keine Vorzugsrichtung, die Vergangenheit sagt wenig über die nächste Ausführung.
</details>

<details><summary>Warum profitiert ein Abbruchtest am Kopf einer Schleife kaum von einer Sprungvorhersage?</summary>

Er verzweigt ohnehin fast nie; die Pipeline holt ohne Vorhersage sowieso den Fall-Through. Nur beim Schleifenende gibt es Straftakte, und die sagt auch der Predictor falsch voraus.
</details>

<details><summary>Warum wirkt sich ein schlecht vorhersagbarer Sprung in einem superskalaren Out-of-Order-Prozessor besonders stark aus? (F23 A2 F11)</summary>

Bei jeder Fehlvorhersage müssen alle nachfolgenden „in-flight“-Befehle (in Ausführungseinheiten, Reservation Stations, Reorder-Buffer) gelöscht werden. Das kostet viele Takte.
</details>
