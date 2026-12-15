# H01 · Dynamisches Register Renaming nach Tomasulo ⭐

12 min · zurück: [G04](G04_bedingte_befehle.md) · weiter: [H02](H02_dynamischer_schedule.md)

## Ziel
Eine dynamische Befehlsfolge mit den Namen x0, x1, … umbenennen und erklären, wie Reservation Stations und Common Data Bus zusammenspielen.

## Erklärung
Beim **dynamischen Scheduling** entscheidet die Hardware zur Laufzeit, welche Befehle ausgeführt werden („out of order“).

Bausteine nach **Tomasulo**:
- **Reservation Station (RS):** Hier wartet ein dekodierter Befehl, bis alle Quelloperanden gültig sind. Jede RS hat einen **Namen**.
- **Register Renaming:** Beim Dekodieren bekommt jeder Befehl einen Namen. In der Registertabelle steht danach „r4 wird von x7 geliefert“. Spätere Befehle lesen statt r4 den Namen x7.
- **Common Data Bus (CDB):** Fertige Ergebnisse werden mit ihrem Namen auf den CDB gelegt. Alle RS vergleichen die Namen und übernehmen passende Werte (das ersetzt die Forwarding-Multiplexer).

Folge: WAR und WAW verschwinden, nur RAW bleibt. Auch Sprünge und Stores bekommen einen Namen, weil der Name an eine Ressource (RS, Reorder-Buffer-Eintrag) gebunden ist.

Vorgehen in der Klausur: Befehle der Reihe nach durchgehen, jedem Ziel den nächsten freien Namen geben, Quellregister durch den *zuletzt* vergebenen Namen dieses Registers ersetzen (oder das Register lassen, wenn es in der Sequenz noch nicht geschrieben wurde).

## Aufgabe
Benenne zwei Iterationen der Schleife aus G01 um (Namen x0, x1, …, auch für Store und Sprung):
```ikr
1 loop: ldd  r4 := (r1,0)
2       lsl  r4 := r4
3       add  r4 := r4,r3
4       std  (r2,0) := r4
5       addi r1 := r1,#1
6       addi r2 := r2,#1
7       addi r6 := r6,#-1
8       bne  r6,loop
```

<details><summary>Lösung</summary>

```ikr
1a      ldd  x0 := (r1,0)
2a      lsl  x1 := x0
3a      add  x2 := x1,r3
4a (x3) std  (r2,0) := x2
5a      addi x4 := r1,#1
6a      addi x5 := r2,#1
7a      addi x6 := r6,#-1
8a (x7) bne  x6,loop
1b      ldd  x8 := (x4,0)
2b      lsl  x9 := x8
3b      add  x10 := x9,r3
4b (x11) std (x5,0) := x10
5b      addi x12 := x4,#1
6b      addi x13 := x5,#1
7b      addi x14 := x6,#-1
8b (x15) bne x14,loop
```
r3 wird nie geschrieben und bleibt deshalb ein Register.
</details>

## Klausur
**F22 A1 F7** (Renaming nach Tomasulo, auch Sprünge bekommen eine RS), **F23 A2 F10a**, **F20 A2 F7** (Namen auch für Befehle ohne Ziel), **F24 A2** (Namen für Sprungbefehle, warum?), **F24 A1 F7** (wie out-of-order RAW, WAR, WAW berücksichtigt), **H20 A2 F12/F13**.

## Kurzfragen
<details><summary>Wie berücksichtigt eine out-of-order-Implementierung RAW, WAR und WAW über Register? (F24 A1 F7)</summary>

RAW über Register Renaming und Reservation Stations: Befehle warten, bis ihre Operanden verfügbar sind. WAR und WAW sind Namensabhängigkeiten und existieren nach dynamischem Renaming nicht mehr.
</details>

<details><summary>Warum brauchen auch Sprungbefehle einen Namen?</summary>

Der Name ist mit einer Ressource verbunden (Reservation Station, Reorder-Buffer-Eintrag), die auch Befehle ohne Zielregister brauchen.
</details>

<details><summary>Was ersetzt bei Tomasulo die Forwarding-Multiplexer der 5-Stufen-Pipeline? (H20 A2 F12a)</summary>

Multiplexer in den Reservation Stations: Stimmt der Name eines Operanden mit einem Ergebnis auf dem CDB überein, wird der Name durch den Wert ersetzt.
</details>

<details><summary>Warum lässt sich Tomasulo nicht auf Speicherabhängigkeiten anwenden? (F26 A2 F9b)</summary>

Die Speicheradresse ist beim Dekodieren unbekannt (im Gegensatz zur Registernummer), also kann man sie dort nicht umbenennen.
</details>

<details><summary>Wozu verwendet man Register Renaming? (F25 A1 F14a)</summary>

Um Namensabhängigkeiten (WAR, WAW) aufzulösen.
</details>
