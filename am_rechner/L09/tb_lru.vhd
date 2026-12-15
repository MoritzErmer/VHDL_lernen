-- prueft K07/K08: Liste und Matrix liefern fuer dieselbe Zugriffsfolge dasselbe LRU-Element
library ieee; use ieee.std_logic_1164.all; use ieee.numeric_std.all;

entity tb_lru is
end entity tb_lru;

architecture test of tb_lru is
  constant T : time := 20 ns;
  signal clk, res_n : std_logic := '0';
  signal x : std_logic_vector(1 downto 0) := "00";
  signal lru_list, lru_matrix : std_logic_vector(1 downto 0);
  type int_array is array(natural range <>) of natural;
  constant ACCESSES : int_array := (2, 1, 3, 1, 0, 0, 2);
  constant EXPECTED : int_array := (3, 3, 0, 0, 2, 2, 3);
begin
  clk <= not clk after T / 2;
  dut_list:   entity work.lru_unit(behav)        port map(clk => clk, res_n => res_n, x => x, lru => lru_list);
  dut_matrix: entity work.lru_unit(behav_matrix) port map(clk => clk, res_n => res_n, x => x, lru => lru_matrix);

  stimulus: process is
  begin
    wait for T / 4;
    assert to_integer(unsigned(lru_list)) = 3 and to_integer(unsigned(lru_matrix)) = 3
      report "LRU nach Reset falsch" severity error;
    res_n <= '1';
    for k in ACCESSES'range loop
      wait until clk = '0';
      x <= std_logic_vector(to_unsigned(ACCESSES(k), 2));
      wait until clk = '1';
      wait for T / 4;
      assert to_integer(unsigned(lru_list)) = EXPECTED(k)
        report "Liste: falsches LRU nach Zugriff " & integer'image(k) severity error;
      assert lru_matrix = lru_list
        report "Matrix weicht von Liste ab nach Zugriff " & integer'image(k) severity error;
    end loop;
    report "tb_lru fertig";
    std.env.stop;
  end process stimulus;
end architecture test;
