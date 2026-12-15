# I01 · Die JVM als Stapelmaschine

8 min · zurück: [H05](H05_value_prediction_trace.md) · weiter: [I02](I02_mark_sweep.md)

## Ziel
Die Merkmale der Java Virtual Machine nennen und einen einfachen Ausdruck in Bytecode übersetzen.

## Erklärung
Die JVM ist ein **abstrakter Prozessor**: Spezifiziert ist die Schnittstelle, nicht die Implementierung (Interpreter, JIT-Compiler oder Hardware).

Merkmale aus dem Skript:
- **Nulladressmaschine:** Operationen arbeiten implizit auf den obersten Elementen des **Operandenstapels**. Darum sind die meisten Befehle nur **ein Byte** lang (Bytecode).
- Jede Methode hat einen Stack Frame mit **lokalen Variablen** (Index 0, 1, …) und Operandenstapel. Die maximale Tiefe (`max_stack`) steht im Class File.
- Konstanten liegen im **Constant Pool**, Befehle verweisen per Index darauf.
- **Objektbasiertes Speichermodell**, kein linearer Speicher; Befehle zum Erzeugen von Objekten, aber **keine zum Löschen** → Garbage Collection.
- Class Files werden dynamisch geladen und **verifiziert** (Bytecode Verifier), zur Laufzeit werden Arraygrenzen, Null-Zeiger und Typen geprüft.

Wichtige int-Befehle: `iconst_0…5`, `bipush #imm8`, `iload n`/`iload_0…3`, `istore n`, `iadd`, `isub`, `imul`, `iinc n,#c`, `if_icmplt`, `goto`, `ireturn`.

## Aufgabe
Lokale Variablen: a in 0, b in 1, c in 2, d in 3.
1. Übersetze `a = (b + c) * d;` in Bytecode.
2. Wie groß muss `max_stack` mindestens sein?
3. Warum ist Bytecode so kompakt?

<details><summary>Lösung</summary>

1.
```
iload_1
iload_2
iadd
iload_3
imul
istore_0
```
2. **2** (nach `iload_2` bzw. `iload_3` liegen zwei Werte oben).
3. Operanden sind implizit (oberste Stapelelemente), die meisten Befehle brauchen nur das Opcode-Byte.
</details>

## Klausur
Kapitel 4.2 (JVM) im aktuellen Skript. In den Klausuren ab F21 liegt der Schwerpunkt von Kapitel 4 auf Garbage Collection (**F22 A2**), Fragen zu Merkmalen der JVM sind als Kurzfragen möglich.

## Kurzfragen
<details><summary>Warum nennt man die JVM eine Nulladressmaschine?</summary>

Arithmetische Befehle haben keine Operandenadressen, sie beziehen sich implizit auf den Operandenstapel.
</details>

<details><summary>Warum braucht die JVM Garbage Collection?</summary>

Es gibt Befehle zum Erzeugen von Objekten und Arrays, aber keine zum Löschen.
</details>

<details><summary>Was steht im Constant Pool?</summary>

Konstanten (Zahlen, Strings), Klassennamen, Feld- und Methodenreferenzen. Befehle verweisen per Index darauf.
</details>

<details><summary>Welche Prüfungen macht die JVM zur Laufzeit?</summary>

Arraygrenzen, Dereferenzieren von Null-Zeigern, Typkompatibilität (wenn erst zur Laufzeit möglich).
</details>

<details><summary>Was bedeutet „abstrakter Prozessor“?</summary>

Die Spezifikation legt nur die Schnittstelle (Befehlssatz, Verhalten) fest, nicht wie sie implementiert wird.
</details>
