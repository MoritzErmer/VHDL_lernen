# Altklausuren Entwurf digitaler Systeme

Eigene Kurzfassung (sinngemäß, keine Originaltexte).

## F24
### A1 · CRC-Prüfsumme
- Entity und Architecture für ein XOR-Netzwerk (ein CRC-Schritt)
- Passendes Automatenmodell, getaktete CRC-Berechnung, Ausgang nach Taktflanken
- Generischer Mehrschritt-Baustein, warum mehrere Takte nötig
- Steuerwerk + Rechenwerk verbinden, kritischer Pfad
- CRC per ROM: Kapazität, Architecture
→ K01, K02, K06, F01, F06, G04, J02, E05
### A2 · Automat zur Zeichenkettenerkennung
- Zustandstabelle als 2D-Array lesen, Entity ergänzen
- Warum nicht synthetisierbar? Rolle von 'transaction
- Zustandsdiagramm zeichnen, Ausgangsfolge bestimmen
- Stack-Komponente mit asserts, Kellerautomat
→ F07, F09, E04, I06, P17, P18, I03

## F23
### A1 · Ersetzungsstrategie Pseudo-LRU
- Zustand nach Reset, Testbench-Entity und -Ablauf
- Testsequenz von Hand simulieren, zwei Architectures vergleichen
- Generische Array-Länge, strukturelle und rekursive Architectures
→ G03, G05, G06, D06, I01
### A2 · Musik-Synthesizer
- Automatentyp eines gegebenen Codes, Anzahl Flipflops
- Variablenwerte je Taktintervall
- Periodenwert für 50 MHz, Perioden-ROM
- Tastatur-Schnittstelle, Oszillator-Zuteilung für allgemeine M
→ P15, P16, F01, D04, D06, E05

## F22
### A1 · Dividierwerke
- Benötigte Packages, Prozedur divstep an Beispielen
- Als kombinatorisches Netzwerk darstellen, Entity div_comb
- Variablenwerte je Schleifeniteration, Lookup-Tables
- N-schrittiges und K-schrittiges Dividierwerk, Funktion clz
→ P13, P14, H02, H01, C08, M01
### A2 · Komplexe Zahlen
- Typen im Package, Package Header ergänzen
- Überladene Operatoren "*", "+", "–"
- Folgenberechnung: Abbruchbedingung, Flipflops, kritischer Pfad
- Komponente starten, Ausgabeprozess ergänzen
→ H04, H05, E06, D04, J02, F06

## F21
### A1 · FPGA Logic Element
- LUT für UND/XOR konfigurieren
- Architecture mit mehreren Prozessen, generische Konfigurations-Entity
- Interconnect-Multiplexer zählen, Logic Array Block modellieren
→ L08, G04, G05, E04, B02
### A2 · Grafikprozessor (Linien zeichnen)
- Generische Entity, Tester mit clk und res_n
- busy-Signal in Hardware, berechnete Koordinaten
- Bresenham: Division vermeiden, Genauigkeit
→ G03, I01, F06, J03, D06

## H20
### A1 · LRU-Einheit
- Variablenwert nach Reset, Testbench mit DUT
- Testerprozess schreiben
- Generische Entity, nicht synthetisierbare Schleife ersetzen
- LRU mit Matrix: Invarianten, ältestes Element
→ K07, K08, G03, I02, C07
### A2 · UPN-Rechner
- Multiplexer aus Strukturbeschreibung
- Rechenwerk als Verhaltensbeschreibung
- Stapel synthetisierbar modellieren
- Moore-Graph der Steuerung
→ G01, L04, M08, F02, F06

## F20
### A1 · Kombinatorischer Multiplizierer
- Testbench-Entity und -Architecture
- Simulationszeit eines wait, Delta-Zyklen
- Volladdierer, Signalwerte, Schaltplan aus Struktur
- Generische Implementierung für N
→ K04, K05, G03, C04, I02, I06, G05
### A2 · Tastatur-Controller
- 3-zu-8-Decoder, Decoder, Multiplexer als Komponente (generisch)
- Generischer Binärzähler
- Gedrückte Tasten erkennen, Zustand speichern
- Asynchrone Eingänge synchronisieren
→ P07, P08, P09, P10, D05, B02

## H19
### A1 · Prioritätsencoder
- Entity, Wahrheitstabelle mit '-'
- Architecture mit if, 8-Bit-Variante aus zwei 4-Bit-Encodern
- Rekursive synthetisierbare Architecture
→ K03, A04, C05, G01, G06
### A2 · Synchroner FIFO
- Funktionale vs. Timing-Simulation
- Entity, Verlauf über 13 Taktflanken
- Speicher als Array-Typ, Schreib-/Leseprozesse, Zeiger und full/empty
→ M07, J04, E04, D06, M08

## F19
### A1 · Asynchrone serielle Schnittstelle
- Testbench-Entity, Prozedur send_byte
- Konstanten aus Baudrate berechnen, Zeitverlauf
- Prüfsummen-Generator, Parität senden und prüfen
→ P11, P12, H02, I04, W08, E01
### A2 · Speicher- und Peripherieanbindung
- Prozeduren read/write im Prozessor
- ROM und RAM modellieren: Kapazität, Generics
- Adressdecoder (verteilt), Lese-Multiplexer
→ E05, M08, G04, G05, L08
