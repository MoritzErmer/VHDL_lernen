# Altklausuren Rechnerarchitektur

Eigene Kurzfassung (sinngemäß). Hinweis: Grammatik-/Parser-Teile älterer Klausuren sind nicht mehr im aktuellen Skript.

## F26
### A1 · Branchless Programming und SIMD
- Parameter-Register, Registerwerte je Iteration tracen
- Sprungarten bestimmen, BPB-Zustandsfolge eines bge
- Predication: Sprünge in einem Abschnitt durch bedingte Befehle ersetzen
- SIMD-Befehlssatzerweiterung: Umsetzung in der 5-Stufen-Pipeline, Registerwerte
- Unterprogramm count mit SIMD-Befehlen selbst schreiben
→ C03, B04, F02, F03, C04, I05, I09
### A2 · Fibonacci, Cache und Store-Buffer
- Programmgröße, Straftakte der Sprünge bei Fehlvorhersage
- Tag/Index/Offset-Bits, warum Loads nie einen Miss erzeugen
- Datenabhängigkeitsgraph über zwei Iterationen
- Fehlspekulation: was löschen, Altersvergleich von Befehlen
- Store-Buffer: Forwarding an Loads, falsche Werte bei WAR/WAW über Speicher
→ E03, G02, G03, I01, I07, I08

## F25
### A1 · Daten-Cache und Value Prediction
- Programmgröße, Zeiger-Register, Takte pro Iteration
- Cache: Nutzkapazität, Schreibstrategie
- Folge der Datenzugriffe, Cache-Inhalt nach Iterationen, Hit/Miss
- In-order oder out-of-order? Nutzen von Renaming und Spekulation
- Value Prediction Cache: wo lesen, welche Werte vorhersagbar, Tabelle fortsetzen
→ B02, E04, G03, G05, G08, I06, I07, I10
### A2 · Dynamisches Scheduling mit Reorder Buffer
- Abbruchbedingung der inneren Schleife
- Read-after-Load-Wartetakte, Latenz durch Umsortieren verbergen
- Dynamischer Schedule, Einfluss von Einschränkungen
- Dekodierte Befehle je Takt, ROB mit begrenzten Einträgen fortsetzen
→ B03, E02, E05, I06, I07

## F24
### A1 · Verschlüsselung: Cache und Store-Buffer
- Parameter-Register, Schleifendurchläufe, Verhalten bei kleinem L
- Befehls- und Daten-Cache: Zeilen, Tag/Index/Offset, belegte Zeilen
- RAW/WAR/WAW in out-of-order-Prozessoren, Unterschied Register vs. Speicher
- Store-Buffer-Einträge, optimaler dynamischer Schedule
- Verletzte Abhängigkeiten über Speicher, Code mit weniger Speicherzugriffen
→ C03, G02, G08, I01, I06, I08, K05
### A2 · Statisches Scheduling und Renaming
- Programmgröße, Schleifenart, Registerwert als Ausdruck
- Takte pro Iteration, Pflichtmechanismus einer ISA für statisches Scheduling
- Datenabhängigkeitsgraph, statisches Register Renaming
- Sprung durch bedingte Befehle ersetzen (und warum nicht überall)
- Dynamisches Register Renaming über zwei Iterationen
→ B05, E04, I01, I02, I04, I05, I06

## F23
### A1 · Sprungvorhersage
- Register initialisieren, Takte pro Iteration
- Welche Sprünge statisch gut vorhersagbar?
- 1-Bit- und 2-Bit-BPB-Inhalt je Iteration
- Korrelierende Sprünge, Correlating Branch Predictor
→ E04, F01, F02, F03, F04, K02
### A2 · Pseudo-LRU: Scheduling und Predication
- Programmgröße, keine Registersicherung, Ersatz für sll
- Control Flow Graph, Takte pro Iteration
- Datenabhängigkeitsgraph inkl. Antiabhängigkeiten
- Dynamisches Register Renaming über zwei Iterationen
- Bedingte Befehle, neuer CFG, Problem auf ISA-Ebene
→ C02, E07, E04, I01, I06, I05

## F22
### A1 · Scheduling (Ganzzahl-Wurzel)
- Schleifenart, Programmablauf für einen Beispielwert
- Datenabhängigkeitsgraph
- Statischer Schedule
- Register Renaming nach Tomasulo über zwei Iterationen
→ B05, C03, I01, I02, I06
### A2 · Garbage Collection
- Begriffe (tote/unerreichbare Objekte), benötigte Infos
- Mark-Phase von Hand, Tri-Color-Zustände
- Read/Write Barrier
- Referenzzähler bestimmen, Löschen, Code für Zähleranpassung
→ J02, J03, J04, J05, K07

## F21
### A1 · Pipelining und statisches Scheduling
- Programmgröße, Forwarding in der 5-Stufen-Pipeline
- Parallele Befehlsgruppen (VLIW-artig)
- Bedingte Befehle: Nutzen im Beispiel
→ D05, E01, I02, I09, I05
### A2 · Branch Prediction und dynamisches Scheduling
- Parameter, Wartetakte, Mindest-N für Sprungvorhersage
- Datenabhängigkeitsgraph, Ausführungsreihenfolge
- Anzahl Load/Store-Einheiten
- Branch Target Cache: Anordnung, Ausgangssignale je Takt
- Trace Cache: Identifikation eines Traces
→ E02, F03, F05, I01, I06, I10

## H20
### A1 · Least Recently Used
- Unterprogramm init für die Liste schreiben
- Zweck der Schleife, Invariante der Liste
- Listenzustand nach Zugriffen
- Takte pro Iteration, Control Flow Graph, statischer Schedule
- Code für statisches Scheduling umschreiben, Sinn eines ROB
→ U09, U10, U11, E04, E07, I02, I07
### A2 · Ausdrücke, Grammatik und Syntaxbaum
- Infix → Postfix, gültige Sätze, Rechtsableitung
- Linksrekursion beseitigen, Linksableitung
- Parse-Baum in Syntaxbaum überführen, Codegenerierung per Visitor
- (Thema nicht mehr im aktuellen Skript)
→ J01

## F20
### A1 · Pipeline, Forwarding, Superskalar
- Warum ohne Sichern veränderte Register, Array-Inhalt danach
- Forwarding, Takte pro Iteration
- Register Renaming
- Superskalare Ausführung mit Common Data Bus: completed/committed je Takt
→ C02, E01, E04, I06, I07
### A2 · Grammatik und Compiler-Frontend
- Gültige Sätze, Produktionen in EBNF
- Code aus dem Frontend von Hand ausführen
- Codeerzeugung für if (Pseudo-Code)
- (Thema nicht mehr im aktuellen Skript)
→ J01

## F19
### A1 · Suchen in einer Liste
- Parameter-Register, Größe eines keys
- Takte pro Iteration, Datenabhängigkeitsgraph
- Load-Latenzen durch statisches Scheduling verbergen
- Register Renaming über drei Iterationen, Commit je Takt
→ K01, E04, E02, I01, I02, I06, I07
### A2 · Fließkommaliterale (reguläre Ausdrücke)
- Gültige Literale, Ausdruck ohne +, NEA und Zustandsfolge
- Grenzen regulärer Ausdrücke, Produktionsregeln
- (Thema nicht mehr im aktuellen Skript)

## H18
### A1 · Quadratwurzel
- Programmgröße, Ablauftabelle
- Datenabhängigkeitsgraph (auch vollständig)
- Register Renaming
→ A03, C03, I01, I06
### A2 · Ausdrücke mit Arrays und Feldern (Grammatik)
- Syntaxdiagramme, gültige Ausdrücke, FIRST-Mengen
- Code erzeugen, Recursive-Descent-Parser
- (Thema nicht mehr im aktuellen Skript)
