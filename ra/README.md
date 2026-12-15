# Rechnerarchitektur: Klausurtraining, Übungen und Werkstatt

Zusätzliche Häppchen für das Fach **Rechnerarchitektur und Rechnerorganisation**, ergänzend zum Repo
[Rechnerarchtektur_Lernen](https://github.com/MoritzErmer/Rechnerarchtektur_Lernen). Die App zeigt sie im selben Fach
nach den dortigen Blöcken. Alle Programme sind für den IKR RISC II geschrieben und mit dem Simulator aus jenem Repo
geprüft: `node ra/am_rechner/alle_testen.js`.

Die Blöcke D bis I bereiten gezielt auf die Klausur vor: Jede Einheit nennt unter „Klausur“, in welchen Altklausuren (z. B. F24 = Frühjahr 2024) das Thema vorkam, und endet mit Kurzfragen, die die App als Karteikarten abfragt. Aufgaben und Fragen aus Übungen und Altklausuren sind sinngemäß und mit Quellenangabe nacherzählt, die Übungsblätter und Prüfungen selbst liegen nicht im Repo.

## Block D – Pipeline-Takte wie in der Klausur
Fünf Stufen, Forwarding, Read after Load, Takte pro Iteration, best/worst case, Control Flow Graph. Jede Einheit endet mit Kurzfragen aus den Altklausuren.

| | Häppchen | Dauer |
|---|---|---|
| D01 | [Die 5-Stufen-Pipeline](haeppchen/D01_pipeline_stufen.md) | 5 min |
| D02 | [Forwarding: woher kommt der Operand?](haeppchen/D02_forwarding.md) | 7 min |
| D03 | [Read after Load und Umsortieren](haeppchen/D03_read_after_load.md) | 7 min |
| D04 | [Takte pro Iteration: das Rezept ⭐](haeppchen/D04_takte_iteration.md) | 8 min |
| D05 | [Best case, worst case und Gesamtzeit](haeppchen/D05_best_worst_case.md) | 8 min |
| D06 | [Control Flow Graph und Basic Blocks](haeppchen/D06_cfg.md) | 6 min |

## Block E – Sprungvorhersage
1-Bit- und 2-Bit-Predictor, Branch Target Cache, korrelierende Vorhersage, Return-Adress-Stapel. Jede Einheit endet mit Kurzfragen aus den Altklausuren.

| | Häppchen | Dauer |
|---|---|---|
| E01 | [Branch Prediction Buffer mit 1 Bit](haeppchen/E01_bpb_1bit.md) | 7 min |
| E02 | [Der 2-Bit-Predictor ⭐](haeppchen/E02_bpb_2bit.md) | 8 min |
| E03 | [Welche Sprünge sind gut vorhersagbar?](haeppchen/E03_vorhersagbar.md) | 5 min |
| E04 | [Branch Target Cache und Dimensionierung](haeppchen/E04_btc.md) | 7 min |
| E05 | [Correlating Branch Predictor](haeppchen/E05_correlating.md) | 7 min |
| E06 | [Return Address Stack](haeppchen/E06_return_stack.md) | 4 min |

## Block F – Caches
Lokalität, Tag/Index/Offset, Schreibstrategien, Cache-Inhalt von Hand, LRU/PLRU, Befehls-Cache. Jede Einheit endet mit Kurzfragen aus den Altklausuren.

| | Häppchen | Dauer |
|---|---|---|
| F01 | [Warum Caches funktionieren: Lokalität](haeppchen/F01_lokalitaet.md) | 5 min |
| F02 | [Adresse zerlegen: Tag, Index, Offset ⭐](haeppchen/F02_tag_index_offset.md) | 8 min |
| F03 | [Schreiben: Write Through, Copy Back, Write Allocate](haeppchen/F03_schreibstrategien.md) | 8 min |
| F04 | [Cache-Inhalt von Hand verfolgen ⭐](haeppchen/F04_cache_von_hand.md) | 15 min |
| F05 | [Satzassoziativ, LRU und Pseudo-LRU](haeppchen/F05_assoziativitaet.md) | 10 min |
| F06 | [Befehls-Cache: Zeilen eines Unterprogramms und Trefferquote](haeppchen/F06_befehls_cache.md) | 10 min |

## Block G – Statisches Scheduling
Abhängigkeitsgraph, statischer Schedule, Register Renaming, Loop Unrolling, bedingte Befehle. Jede Einheit endet mit Kurzfragen aus den Altklausuren.

| | Häppchen | Dauer |
|---|---|---|
| G01 | [RAW, WAR, WAW: der Abhängigkeitsgraph ⭐](haeppchen/G01_abhaengigkeiten.md) | 10 min |
| G02 | [Statischer Schedule von Hand](haeppchen/G02_statischer_schedule.md) | 10 min |
| G03 | [Statisches Register Renaming und Loop Unrolling ⭐](haeppchen/G03_renaming_statisch.md) | 12 min |
| G04 | [Bedingte Befehle und if-Conversion](haeppchen/G04_bedingte_befehle.md) | 10 min |

## Block H – Dynamisches Scheduling
Tomasulo, dynamischer Schedule, Reorder-Buffer, Store-/Load-Buffer, Value Prediction, Trace Cache. Jede Einheit endet mit Kurzfragen aus den Altklausuren.

| | Häppchen | Dauer |
|---|---|---|
| H01 | [Dynamisches Register Renaming nach Tomasulo ⭐](haeppchen/H01_tomasulo.md) | 12 min |
| H02 | [Dynamischer Schedule und eingeschwungener Zustand](haeppchen/H02_dynamischer_schedule.md) | 12 min |
| H03 | [Reorder-Buffer und Spekulation](haeppchen/H03_rob_spekulation.md) | 8 min |
| H04 | [Store-Buffer, Load-Buffer und Speicherabhängigkeiten](haeppchen/H04_store_load_buffer.md) | 10 min |
| H05 | [Value Prediction und Trace Cache](haeppchen/H05_value_prediction_trace.md) | 8 min |

## Block I – Laufzeitsysteme: JVM und Garbage Collection
Stapelmaschine JVM, Mark & Sweep, Tri-Color-Marking mit Barriers, Reference Counting. Jede Einheit endet mit Kurzfragen aus den Altklausuren.

| | Häppchen | Dauer |
|---|---|---|
| I01 | [Die JVM als Stapelmaschine](haeppchen/I01_jvm.md) | 8 min |
| I02 | [Garbage Collection: Mark & Sweep ⭐](haeppchen/I02_mark_sweep.md) | 12 min |
| I03 | [Tri-Color-Marking, Read und Write Barrier](haeppchen/I03_tricolor.md) | 10 min |
| I04 | [Reference Counting, Copying und Generationen](haeppchen/I04_reference_counting.md) | 10 min |

## Block U – Übungen nachgebaut
Übung 0 (Stapel, Konventionen, streq), Praktische Übung 0 (Game of Life), Übung 1 (Pipeline, LRU),
Praktische Übung 1 (2048), alles auf dem IKR RISC II.

| | Häppchen | Dauer |
|---|---|---|
| U01 | [Warum Unterprogramme einen Stapel brauchen](haeppchen/U01_stapel_warum.md) | 5 min |
| U02 | [Wer sichert die Register?](haeppchen/U02_caller_callee.md) | 5 min |
| U03 | [streq: zwei Strings vergleichen](haeppchen/U03_streq.md) | 10 min |
| U04 | [Unterprogramm ruft Unterprogramm](haeppchen/U04_stapel_risc.md) | 12 min |
| U05 | [Game of Life: eine Zelle](haeppchen/U05_gol_zelle.md) | 12 min |
| U06 | [Game of Life: ganze Runden](haeppchen/U06_gol_runde.md) | 15 min |
| U07 | [Datenabhängigkeiten im FIR-Filter](haeppchen/U07_pipeline_abh.md) | 10 min |
| U08 | [Superpipeline: schneller getaktet, mehr Wartezeit](haeppchen/U08_superpipeline.md) | 12 min |
| U09 | [LRU-Liste von Hand](haeppchen/U09_lru_hand.md) | 6 min |
| U10 | [LRU in Assembler](haeppchen/U10_lru_asm.md) | 15 min |
| U11 | [init und test_lru](haeppchen/U11_lru_test.md) | 12 min |
| U12 | [2048: Spielfeld zeichnen](haeppchen/U12_2048_draw.md) | 12 min |
| U13 | [2048: Zufall ohne Sprünge](haeppchen/U13_2048_lfsr.md) | 10 min |
| U14 | [2048: Steine aufrücken](haeppchen/U14_2048_compact.md) | 12 min |
| U15 | [2048: Vereinigen und ganzer Zug](haeppchen/U15_2048_zug.md) | 18 min |
| U16 | [2048: neuen Stein setzen](haeppchen/U16_2048_spawn.md) | 15 min |

## Block W – Werkstatt: komplett selbst programmieren
Nur Schnittstelle und Beschreibung, das Programm schreibst du ganz selbst.

| | Häppchen | Dauer |
|---|---|---|
| W01 | [Werkstatt: Programme komplett selbst schreiben](haeppchen/W01_werkstatt_start.md) | 5 min |
| W02 | [Maximum eines Arrays](haeppchen/W02_maximum.md) | 8 min |
| W03 | [Länge eines Strings](haeppchen/W03_strlen.md) | 6 min |
| W04 | [Zeichen in einem String zählen](haeppchen/W04_zaehle.md) | 7 min |
| W05 | [Array umdrehen](haeppchen/W05_umdrehen.md) | 10 min |
| W06 | [Multiplizieren ohne Multiplizierbefehl](haeppchen/W06_mulu.md) | 10 min |
| W07 | [Division mit Rest](haeppchen/W07_divu.md) | 14 min |
| W08 | [Bits zählen und Parität](haeppchen/W08_popcount.md) | 7 min |
| W09 | [Bubble Sort](haeppchen/W09_bubblesort.md) | 15 min |
| W10 | [Binäre Suche](haeppchen/W10_binsuche.md) | 12 min |
| W11 | [Rekursion: Fibonacci](haeppchen/W11_fib_rekursiv.md) | 15 min |
| W12 | [kgV aus drei Unterprogrammen](haeppchen/W12_kgv.md) | 18 min |
| W13 | [64-Bit-Addition](haeppchen/W13_add64.md) | 6 min |
| W14 | [Text in Zahl umwandeln](haeppchen/W14_atoi.md) | 12 min |
| W15 | [Sieb des Eratosthenes](haeppchen/W15_sieb.md) | 15 min |
| W16 | [Matrixmultiplikation](haeppchen/W16_matmul.md) | 25 min |
