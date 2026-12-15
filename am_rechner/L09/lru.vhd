-- K07/K08 (Klausur H20, sinngemaess): LRU-Einheit fuer 4 Elemente, einmal mit Liste, einmal mit Matrix.
library ieee; use ieee.std_logic_1164.all; use ieee.numeric_std.all;

entity lru_unit is
  port(
    clk   : in  std_logic;
    res_n : in  std_logic;
    x     : in  std_logic_vector(1 downto 0);
    lru   : out std_logic_vector(1 downto 0)
  );
end entity lru_unit;

-- list: most recently used element in front, LRU element at the end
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
      lru <= std_logic_vector(to_unsigned(3, 2));
    elsif clk'event and clk = '1' then
      found := false;
      e := 0;
      search_loop: for i in index_type loop
        if list(i) = to_integer(unsigned(x)) then
          assert not found;
          found := true;
          e := i;
        end if;
      end loop search_loop;
      assert found;
      -- synthesizable form: constant bounds, condition inside
      shift_loop: for i in 3 downto 1 loop
        if i <= e then
          list(i) := list(i - 1);
        end if;
      end loop shift_loop;
      list(0) := to_integer(unsigned(x));
      lru <= std_logic_vector(to_unsigned(list(3), 2));
    end if;
  end process;
end architecture behav;

-- matrix: on access set row x, then clear column x; the LRU row contains only zeros
architecture behav_matrix of lru_unit is
  subtype index_type is natural range 0 to 3;
  type matrix_type is array(index_type, index_type) of boolean;
  signal matrix : matrix_type;
begin
  update: process(clk, res_n) is
    variable index : index_type;
  begin
    if res_n = '0' then
      for i in index_type loop
        for j in index_type loop
          matrix(i, j) <= j > i;
        end loop;
      end loop;
    elsif clk'event and clk = '1' then
      index := to_integer(unsigned(x));
      for j in index_type loop
        matrix(index, j) <= true;
      end loop;
      for i in index_type loop
        matrix(i, index) <= false;
      end loop;
    end if;
  end process update;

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
end architecture behav_matrix;
