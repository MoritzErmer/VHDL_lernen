# K08 · Klausur H20: LRU mit Matrix

12 min · zurück: [K07](K07_lru_liste.md) · weiter: [P01](P01_projekt_rezept.md)

## Ziel
Den Matrix-Algorithmus für LRU verstehen, von Hand simulieren und die Auswertung synthetisierbar beschreiben.

## Erklärung
Statt einer Liste speichert man eine N × N-Matrix aus Bits (boolean). Bei einem Zugriff auf x:
1. **Zeile x** komplett auf 1 setzen,
2. danach **Spalte x** komplett auf 0 setzen.

Die Zeile des zuletzt benutzten Elements enthält dann am meisten Einsen, die des **LRU-Elements nur Nullen**.

Invarianten (gelten nach jedem Schritt): Für jedes k ∈ {0 … N−1} gibt es genau eine Zeile mit k Einsen und genau eine Spalte mit k Einsen, die Diagonale ist 0.

Reset passend zur Liste (0, 1, 2, 3): `matrix(i, j) <= j > i;` (obere Dreiecksmatrix ohne Diagonale).

Weil beide Schleifen im selben getakteten Prozess dem **Signal** `matrix` zuweisen, gewinnt beim Element (x, x) die spätere Zuweisung (Spalte löschen).

## Aufgabe
N = 4.
1. Gib die Matrix nach dem Reset an. Welches Element ist LRU?
2. Gib die Matrix nach den Zugriffen x = 2, dann 1, dann 3 an und jeweils das LRU-Element.
3. Schreibe einen kombinatorischen Prozess, der `lru` (2 Bit) aus `matrix` bestimmt.

<details><summary>Lösung</summary>

1. Zeilen 0 bis 3: 0111, 0011, 0001, 0000. LRU = **3**.
2.
- x = 2: 0101, 0001, 1101, 0000, LRU = 3
- x = 1: 0001, 1011, 1001, 0000, LRU = 3
- x = 3: 0000, 1010, 1000, 1110, LRU = **0**

(Gleiches Ergebnis wie die Liste in K07: (3, 1, 2, 0).)

3.
```vhdl
find_lru: process(matrix) is
  variable all_zero : boolean;
begin
  lru <= (others => '0');
  for i in 0 to 3 loop
    all_zero := true;
    for j in 0 to 3 loop
      if matrix(i, j) then
        all_zero := false;
      end if;
    end loop;
    if all_zero then
      lru <= std_logic_vector(to_unsigned(i, 2));
    end if;
  end loop;
end process find_lru;
```
Der Default am Anfang verhindert ein Latch. Beide Schleifen haben konstante Grenzen und sind synthetisierbar.
</details>

## Klausur
**H20 A1 F8/F9** (Invarianten der Matrix, woran man das LRU-Element erkennt, synthetisierbare Architecture mit Matrix). Sinngemäß nacherzählt.

## Kurzfragen
<details><summary>Welche Invarianten gelten für die LRU-Matrix? (H20 A1 F8a)</summary>

Für jedes k von 0 bis N−1 genau eine Zeile mit k Einsen und genau eine Spalte mit k Einsen. Die Diagonale enthält nur Nullen.
</details>

<details><summary>Woran erkennt man in der Matrix das LRU-Element? (H20 A1 F8b)</summary>

Seine Zeile enthält nur Nullen.
</details>

<details><summary>Wie deklariert man eine N × N-Matrix aus boolean?</summary>

`type matrix_type is array(index_type, index_type) of boolean;` Zugriff mit `matrix(i, j)`, Bereiche mit `matrix'range(1)` und `matrix'range(2)`.
</details>
