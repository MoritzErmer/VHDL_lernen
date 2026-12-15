# I03 · Tri-Color-Marking, Read und Write Barrier

10 min · zurück: [I02](I02_mark_sweep.md) · weiter: [I04](I04_reference_counting.md)

## Ziel
Objekte während der Mark-Phase weiß, grau oder schwarz färben und erklären, wie Barriers die Invariante schützen, wenn das Programm parallel weiterläuft.

## Erklärung
Läuft der Mutator (das Anwendungsprogramm) *während* der Mark-Phase weiter (inkrementeller oder nebenläufiger GC), beschreibt man den Zustand mit drei Farben:

| Farbe | Bedeutung | in Mark & Sweep |
|---|---|---|
| **weiß** | noch nicht erreicht (am Ende: Müll) | nicht markiert |
| **grau** | erreicht, Zeiger noch nicht bearbeitet | markiert, liegt auf dem Mark-Stack |
| **schwarz** | erreicht, alle Zeiger bearbeitet | markiert, vom Stack genommen |

**Invariante:** Kein schwarzes Objekt zeigt auf ein weißes. Sonst würde der GC das weiße nie mehr besuchen und es fälschlich freigeben.

Gegenmaßnahmen:
- **Read Barrier:** Liest der Mutator eine Referenz auf ein weißes Objekt, wird es grau gefärbt, *bevor* er sie sieht. Dann kann er nie einen Zeiger auf ein weißes Objekt in ein schwarzes schreiben.
- **Write Barrier:** Schreibt der Mutator einen Zeiger auf ein weißes Objekt W in ein schwarzes Objekt S, wird
  - **W grau** (konservativ: hilft dem GC, aber W kann in diesem Zyklus nicht mehr sterben), oder
  - **S grau** (weniger konservativ: GC muss S nochmal besuchen, aber W kann noch im selben Zyklus freigegeben werden).

Eine Verletzung ist nur dann schlimm, wenn der GC W auch über keinen anderen grauen Pfad mehr erreicht (Idee der Snapshot-at-the-beginning-Barrier nach Yuasa).

## Aufgabe
Graph aus I02 (Wurzel → A, D; A → B, C; B → E; C → A; D → C; F ↔ G; H) nach Schritt 3 der Mark-Phase (Mark-Stack: A).
1. Welche Objekte sind schwarz, grau, weiß?
2. Der Mutator schreibt jetzt einen Zeiger auf E in C und löscht danach den Zeiger B → E. Was passiert ohne Barrier?
3. Was tun eine Write Barrier (beide Varianten) und eine Read Barrier hier?

<details><summary>Lösung</summary>

1. Schwarz: **D, C**. Grau: **A**. Weiß: **B, E, F, G, H**.
2. C ist schwarz und zeigt nun auf das weiße E (Invariante verletzt). Nach dem Löschen von B → E erreicht der GC E nicht mehr: E würde freigegeben, obwohl es erreichbar ist.
3. Write Barrier beim Schreiben in C: entweder **E grau** (E überlebt sicher diesen Zyklus) oder **C grau** (C wird nochmal bearbeitet, E bleibt weiß, bis C es erreicht). Read Barrier: Schon beim Lesen der Referenz auf E (aus B) wird **E grau**.
</details>

## Klausur
**F22 A2 F5–F7** (welche Objekte schwarz/grau/weiß, Read Barrier, Write Barrier mit zwei Varianten und Vor- und Nachteilen, ob der GC trotz Verletzung korrekt abschließen kann).

## Kurzfragen
<details><summary>Was bedeutet grau beim Tri-Color-Marking?</summary>

Das Objekt ist erreicht, seine Zeiger wurden aber noch nicht bearbeitet (liegt auf dem Mark-Stack).
</details>

<details><summary>Welche Invariante muss beim Tri-Color-Marking gelten?</summary>

Kein schwarzes Objekt darf auf ein weißes Objekt zeigen.
</details>

<details><summary>Wie hilft eine Read Barrier? (F22 A2 F6a)</summary>

Liest der Mutator eine Referenz auf ein weißes Objekt, färbt sie es grau, bevor der Mutator die Referenz sieht.
</details>

<details><summary>Welche zwei Varianten der Write Barrier gibt es, Vor- und Nachteile? (F22 A2 F6b)</summary>

Ziel grau färben (konservativ, hilft dem GC, Objekt kann in diesem Zyklus nicht sterben) oder Quelle grau färben (GC muss Quelle erneut besuchen, Objekt kann im selben Zyklus noch freigegeben werden).
</details>

<details><summary>Kann der GC trotz Verletzung der Invariante korrekt abschließen? (F22 A2 F7)</summary>

Ja, wenn das weiße Objekt noch über einen anderen Pfad von einem grauen Objekt aus erreichbar ist. Problematisch erst, wenn der Mutator diesen Pfad zerstört.
</details>
