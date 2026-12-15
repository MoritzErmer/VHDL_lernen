# K07 · Klausur H20: LRU-Einheit mit Liste

12 min · zurück: [K06](K06_crc_rom.md) · weiter: [K08](K08_lru_matrix.md)

## Ziel
Eine Verhaltensbeschreibung mit Variablen, Schleifen und `assert` von Hand simulieren und eine Schleife mit variabler Grenze synthetisierbar umschreiben.

## Erklärung
Eine **LRU-Einheit** merkt sich, welches von N Elementen am längsten nicht benutzt wurde (z. B. für Cache-Ersetzung). Idee: Eine Liste, vorne das zuletzt benutzte Element, hinten das LRU-Element. Bei jedem Zugriff auf x:
1. Position e von x in der Liste suchen (`search_loop`),
2. alle Elemente vor e um eins nach hinten schieben (`shift_loop`),
3. x vorne eintragen, hinten steht das neue LRU-Element.

So sieht das für K = 2 Bit (N = 4 Elemente) im Stil des Skripts aus:
```vhdl
architecture behav of lru_unit is
begin
  process(clk, res_n) is
    subtype index_type is natural range 0 to 3;
    type list_type is array(index_type) of index_type;
    variable list  : list_type;
    variable e     : index_type;
    variable found : boolean;
  begin
    if res_n = '0' then
      for i in index_type loop
        list(i) := i;
      end loop;
    elsif clk'event and clk = '1' then
      found := false;
      search_loop: for i in index_type loop
        if list(i) = to_integer(unsigned(x)) then
          assert not found;          -- x only once in the list
          found := true;
          e := i;
        end if;
      end loop search_loop;
      assert found;                  -- x must be in the list
      shift_loop: for i in e downto 1 loop
        list(i) := list(i - 1);
      end loop shift_loop;
      list(0) := to_integer(unsigned(x));
      lru <= std_logic_vector(to_unsigned(list(3), 2));
    end if;
  end process;
end architecture behav;
```
`list` und `e` sind **Variablen**: Sie ändern sich sofort, die Schleifen sehen die neuen Werte.

## Aufgabe
1. Welchen Inhalt hat `list` nach dem Reset?
2. Nach dem Reset liegt an x nacheinander (je eine Taktflanke) 2, 1, 3, 1, 0 an. Gib `list` und `lru` nach jeder Flanke an.
3. Warum ist `shift_loop` nicht synthetisierbar? Schreibe sie synthetisierbar.

<details><summary>Lösung</summary>

1. (0, 1, 2, 3), also lru = 3.
2.

| x | e | list nach der Flanke | lru |
|---|---|---|---|
| 2 | 2 | (2, 0, 1, 3) | 3 |
| 1 | 2 | (1, 2, 0, 3) | 3 |
| 3 | 3 | (3, 1, 2, 0) | 0 |
| 1 | 1 | (1, 3, 2, 0) | 0 |
| 0 | 3 | (0, 1, 3, 2) | 2 |

3. Die linke Grenze e ist variabel, die Anzahl der Iterationen also nicht konstant. Lösung: über alle Indizes laufen und innen abfragen:
```vhdl
shift_loop: for i in 3 downto 1 loop
  if i <= e then
    list(i) := list(i - 1);
  end if;
end loop shift_loop;
```
</details>

## Klausur
**H20 A1 F1–F7** (Wert nach Reset, Zweck der Schleifen und der Asserts, Entity und Testbench, Simulation von Hand über 14 Takte, generisch mit K, synthetisierbare Schleife). Sinngemäß nacherzählt mit kleinerem N.

## Kurzfragen
<details><summary>Wozu dient die Schleife `search_loop`? (H20 A1 F1b)</summary>

Sie sucht x in der Liste und liefert dessen Index e.
</details>

<details><summary>Wozu dient die Schleife `shift_loop`? (H20 A1 F1d)</summary>

Sie verschiebt alle Elemente mit Index kleiner als e um eine Position zu höheren Indizes.
</details>

<details><summary>Welcher Typ passt für den Generic K (Bitbreite von x)? (H20 A1 F6a)</summary>

`positive`. Daraus folgt `constant N : positive := 2 ** K;`
</details>

<details><summary>Wie schreibt man den lru-Ausgang generisch mit K? (H20 A1 F6b)</summary>

`lru <= std_logic_vector(to_unsigned(list(N - 1), K));`
</details>
