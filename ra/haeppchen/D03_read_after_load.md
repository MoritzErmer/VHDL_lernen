# D03 · Read after Load und Umsortieren

7 min · zurück: [D02](D02_forwarding.md) · weiter: [D04](D04_takte_iteration.md)

## Ziel
Read-after-Load-Bubbles finden und durch Umsortieren verbergen.

## Erklärung
Ein Load hat seinen Wert erst am Ende von ME. Braucht ihn der **direkt folgende** Befehl in EX, muss dieser einen Takt warten: **1 Bubble** (in den Musterlösungen „1 RAL“ oder „1 Stall“).

```ikr
ldd  r5 := (r1,0)
bge  r5,skip        ; braucht r5 sofort: 1 Bubble
```

Ausnahme **Store after Load**: Wird der geladene Wert nur gespeichert (`std (r2,0) := r5`), braucht `std` ihn erst in ME. Er wird dorthin geforwardet, kein Verlust.

**Umsortieren**: Schiebe einen unabhängigen Befehl zwischen Load und Verbraucher. Er darf dabei
- kein Register lesen, das zwischen alter und neuer Position geschrieben wird,
- kein Register schreiben, das dazwischen gelesen oder geschrieben wird,
- nicht über einen Sprung hinweg wandern, wenn das die Bedeutung ändert.

## Aufgabe
```ikr
1  count:  add  r3 := r0,r0
2  loop:   ldd  r5 := (r1,0)
3          bge  r5,skip
4          addi r3 := r3,#1
5  skip:   addi r1 := r1,#1
6          addi r2 := r2,#-1
7          bne  r2,loop
8          add  r1 := r3,r0
9          jmp  r31
```
1. Welcher Befehl muss einen Takt auf seinen Operanden warten?
2. Sortiere die Schleife so um, dass die Bubble verschwindet. Gib die neue Schleife an.

<details><summary>Lösung</summary>

1. **Zeile 3** (`bge` braucht `r5` direkt nach dem Load).
2. Zeile 6 (`addi r2`) hängt weder von `r5` noch vom `bge` ab und passt zwischen Load und Sprung. Zeile 5 ginge nicht ohne Weiteres: Sie ist Sprungziel `skip`, und `ldd` liest `r1`.

```ikr
count:  add  r3 := r0,r0
loop:   ldd  r5 := (r1,0)
        addi r2 := r2,#-1
        bge  r5,skip
        addi r3 := r3,#1
skip:   addi r1 := r1,#1
        bne  r2,loop
        add  r1 := r3,r0
        jmp  r31
```
Jetzt liest `bne` den Wert `r2` von weiter oben, und `bge` bekommt `r5` per Forwarding aus dem Register hinter ME. Pro Iteration ein Takt gespart: mit dem Array aus D04 54 statt 60 Takte.
</details>

## Klausur
**F21 A2 F2**, **F20 A1 F5c**: „Welcher Befehl muss einen Takt lang auf seinen Operanden warten?“ **F25 A2 F4/F6**: Welche Befehle warten wegen Read after Load, und wie kann man die Latenz durch Optimierung des Codes verbergen? Antwort: durch Umsortieren (statisches Scheduling).

## Kurzfragen
<details><summary>Wann entsteht eine Read-after-Load-Bubble?</summary>

Wenn der Befehl **direkt nach** einem Load das geladene Register in EX braucht. Der Wert ist erst nach ME verfügbar: 1 Takt Wartezeit.
</details>

<details><summary>Kostet ldd r5 := (r1,0) direkt gefolgt von std (r2,0) := r5 einen Takt?</summary>

Nein (Store after Load): `std` braucht den Wert erst in ME, er wird dorthin geforwardet.
</details>

<details><summary>Wie kann man eine Read-after-Load-Latenz durch Optimierung des Programmcodes verbergen? (F25 A2 F6)</summary>

Durch Umsortieren (statisches Scheduling): einen unabhängigen Befehl zwischen Load und Verbraucher schieben.
</details>

<details><summary>Was darf ein Befehl beim Umsortieren nicht überspringen?</summary>

Befehle, mit denen er über ein Register abhängig ist (RAW, WAR, WAW), und Sprünge, wenn sich dadurch ändert, wann er ausgeführt wird.
</details>
