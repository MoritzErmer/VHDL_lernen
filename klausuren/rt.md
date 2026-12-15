# Altklausuren Regelungstechnik II

Eigene Kurzfassung der Aufgaben (sinngemäß, keine Originaltexte). Originale: RT2_Lernen/material/06.

## H26
### A1 · Zeitdiskretes Regelsystem 3. Ordnung
- Drei DGLs 1. Ordnung der Strecke, daraus drei Differenzengleichungen
- Koeffizienten berechnen, BSB mit Zahlenwerten neu zeichnen
- Zentrale Zustandsgröße $x_{C}$, Einstellparameter für vorgegebene $F_{g}(z)$
- Sprungantwort zwischen den Abtastzeitpunkten beurteilen
- OP-Schaltung zur Nachbildung des Regelsystems ergänzen
→ A04, E02, E03, E05, E06, D02
### A2 · Störgrößen und Zweipunktregelung
- ÜF für das unterlagerte Zweipunkt-Regelsystem, Stabilität + unmittelbares Einschwingen
- Zeitverlauf $x_{2}(t)$ bis zum ersten Erreichen des Sollwerts
- Überlagerte Regelung, Führungs-ÜF, Sprungantwort mit Begrenzungseffekt
- Effekt benennen, Gegenmaßnahme; Aufschaltung $v$ aus Störgröße $z$
- Regelgröße $x(t)$ nach Stellgrenze berechnen
→ C02, C03, C01, A06, B03, B04

## F26
### A1 · Zeitdiskretes Regelsystem 2. Ordnung
- Entwurf nach Rückführung eines vollständigen Satzes von Zustandsgrößen
- Zwei Differenzengleichungen allgemein, fehlende Koeffizienten aus Verläufen
- $F_{S}(z)$ der Strecke, tatsächliche $F_{g}(z)$ abhängig von Einstellparametern
- Minimale Abtastzeit; quasi-kontinuierliche Auslegung, $q_{2}$ und $T$
- OP-Schaltungen: welche bildet die Strecke nicht nach?
→ E02, E03, E04, E05, E01, A07, D02
### A2 · Störgrößen, Zweipunkt- und Beobachterentwurf
- Teil-ÜFs der Strecke, Zweipunktregelsystem für $x_{3}$ entwerfen
- Prüfung auf unmittelbares Einschwingen, Ersatz durch P-Glied (Voraussetzung)
- Überlagerte Zustandsregelung, Führungs-ÜF
- Störgrößenbeobachter 1. Ordnung, $z_{B}(p)/z(p)$, Aufschaltung ergänzen
- Alternative zum Beobachter gegen bleibende Regelabweichung; $x_{2a}$ als Regelgröße?
→ C02, C03, A05, A06, B05, B03, B04

## H25
### A1 · Zeitdiskret arbeitendes Regelsystem
- Kontinuierlicher Entwurf, maximale Stellgröße $y_{max}$ beim Sprung
- DGL 1. Ordnung, Differenzengleichung, z-Transformation
- Zeitdiskreter Entwurf, Werte $x_{1}(k)$ als Tabelle und Verlauf
- Minimale Abtastzeit, Polstellen, frei einstellbares Einschwingverhalten
- Synchronisierte Stellgrößenausgabe: Führungs-ÜF
→ A05, A09, E02, E03, E04, E06, E07
### A2 · Störgrößen und Parameterschwankungen
- Teil-ÜFs, Störgrößen zusammenfassen, Regelsystem entwerfen
- Führungs- und Stör-ÜF
- BSB so umformen, dass Schwankungen von $V_{y}$, $T_{2}$ als Störgrößen erscheinen
- Funktionen $a_{m}(p)$, $a_{x}(p)$, $r(p)$, $C_{m}$, $C_{x}$ (Maßnahmen gegen Schwankungen)
- Störgrößenbeobachter entwerfen, Aufschaltung $v$, $z_{B}(p)/z(p)$
→ A06, B01, B02, B06, B05, B03, A11

## F25
### A1 · Zeitdiskretes Regelsystem mit zentraler Zustandsgröße
- BSB des Regelsystems zeichnen, maximale Abtastzeit für quasi-kontinuierlichen Entwurf
- Zwei DGLs, zwei Differenzengleichungen, Koeffizienten des Modells
- $F_{S}(z)$, Faktor $F$, zentrale Zustandsgröße $x_{C}$
- Einstellparameter $C_{1}$, $C_{2}$ aus $K_{1}$, $K_{2}$
- Abgetastete Werte $x_{1}(k)$ für $k = 0, 1, 2$
→ E01, A04, E02, E03, E05
### A2 · Störgrößen und Zweipunktregelung
- Führungs- und Stör-ÜF eines Zustandsregelsystems
- Geeignete Methode zur Nachbildung der Störgröße, Begründung
- Unterlagerter Zweipunktregler: Bedingung an $V_{1}$, überlagerte Regelung
- OP-Schaltung skizzieren; Ursachen für Begrenzung der Schaltfrequenz
- Kompensation der Vorwärtskopplung über nachgebildete Störgröße
→ A06, B01, B03, B05, C02, A05, D01

## H24
### A1 · Zeitdiskret arbeitendes Regelsystem
- Teil-ÜFs, quasi-kontinuierliche Zustandsregelung mit SÜF, Voraussetzung prüfen
- Führungs-ÜF abhängig von Einstellparametern
- Differenzengleichungen allgemein, z-Transformation, BSB im Bildbereich
- Zentrale Zustandsgröße $x_{C}$, zeitdiskrete ÜFs
- Synchronisierte Stellgrößenausgabe: wozu, Folgen für Auslegung
→ E01, A05, A07, A06, E02, E03, E05, E07
### A2 · Behandlung von Störgrößen
- Zweipunktregelsystem für $x_{3}$: Stabilität, Stellreserve, $x_{2a}$ als Alternative
- Nachteil asymmetrisches Hystereseglied, Abhilfe
- OP-Schaltung für das Regelsystem
- Überlagerte Regelung, Bypass-I-Regelschleife, Führungs- und Stör-ÜF
- Wann hilft Rückführung hinter dem Störangriffspunkt?
→ C02, C03, D01, A05, B04, B01, A06

## F24
### A1 · Zeitdiskret arbeitendes Regelsystem
- Teil-ÜFs, zwei DGLs, Koeffizienten der Differenzengleichungen
- BSB des zeitdiskreten Regelsystems
- Kontinuierliche Auslegung: Name, Stabilitätsgrenze, Polstellen
- Formale Entwurfsmethode: $K$, $K_{1}$, $K_{2}$
- Sprungantwort zwischen Abtastzeitpunkten; nicht berücksichtigte Rechentotzeit
→ A04, E02, E03, E01, E05, E06
### A2 · Behandlung von Störgrößen
- Zweipunktregelsystem für $x_{3}$, Prüfung auf Stabilität/unmittelbares Einschwingen
- Warum unterlagerte Zweipunktregelung sinnvoll?
- Führungs- und Stör-ÜF, bleibende Regelabweichung?
- Störgrößenbeobachter, $z_{B}(p)/z(p)$, neue Stör-ÜF mit Aufschaltung
- Zwei weitere Maßnahmen gegen bleibende Regelabweichung
→ C02, C03, A06, B01, A08, B05, B03, B04

## H23
### A1 · Zeitdiskretes Regelsystem, Parameterschwankung
- BSB des Regelsystems, Führungs-ÜF
- Voraussetzung für quasi-kontinuierlichen Entwurf, DGL, Differenzengleichungen
- Zeitdiskrete Führungs-ÜF aus dem BSB
- Variation von $K_{R}$: Kompensation nötig?
- Maßnahme bewerten (Bypass-I, Beobachter)
→ A02, E01, E02, E03, B06, B04, B05
### A2 · Parameterempfindlichkeit verringern
- ÜF $x_{3}/y$, Zweipunktregelsystem entwerfen, Stabilität
- Begrenzung der Schaltfrequenz in der Praxis
- Regelsystem bei schwankenden $V_{2}$, $V_{3}$: Führungs-ÜF, tatsächliche ÜF
- Simulationsergebnisse beurteilen, Stellglied modifizieren
- Eingeschränkter Stellbereich; OP-Schaltung für die Strecke
→ C02, C03, B06, A06, C01, D02

## F23
### A1 · Zeitdiskret arbeitendes Regelsystem
- Zeitkontinuierliche ÜFs, Differenzengleichungen, Koeffizienten
- BSB des zeitdiskreten Regelsystems
- Einstellparameter für vorgegebene $F_{g}(z)$, Name des Einschwingverhaltens
- Stör-ÜF, zeitdiskrete ÜFs mit Zahlenwerten
- Bypass-I-Regler ergänzen, Alternative zur Störunterdrückung, OP-Nachbildung
→ E02, E03, E05, B01, B04, B03, D02
### A2 · Zweipunktregelsystem
- Zweipunktregelsystem entwerfen, offene Regelschleife
- Stabilität und unmittelbares Einschwingen prüfen
- Verlauf $x(t)$ bis zum Erreichen des Sollwerts, Sättigungszeitpunkt
- Reales Zweipunktglied (Hysterese), Umschaltpunkte vs. Schaltfrequenz
- Verlauf im eingeschwungenen Zustand skizzieren
→ C02, C03, A09

## H22
### A1 · Zeitdiskret arbeitendes Regelsystem
- Mindest-Abtastzeit, Teil-ÜFs
- Quasi-kontinuierliche Einstellparameter
- Drei DGLs, Entkopplung von $x_{3}$
- Einstellparameter für $F_{g}(z) = 1/z$, Führungs-ÜF
- Sprungantwort zwischen Abtastzeitpunkten; OP-Nachbildung
→ E01, A05, A04, E03, E05, D02
### A2 · Behandlung von Störgrößen
- Stör-ÜF abhängig von $T$
- Bypass-I-Regelschleife, Führungs-ÜF
- Sprungantwort bei Begrenzung, Windup-Effekt
- Störgrößenbeobachter, Wertebereich der Aufschaltung $z_{B}$
- Verlauf $x(t)$ zeichnen
→ B01, B04, C01, B05, B03, A06

## F22
### A1 · Zeitdiskret arbeitendes Regelsystem
- Zwei DGLs, zwei Differenzengleichungen, Koeffizienten
- $F_{S}(z)$, BSB des Regelsystems
- Einstellparameter mit bekannten $K$, Führungs-ÜF
- Stabilität der Strecke (stabil/labil/instabil)
- Rechentotzeit nicht vernachlässigbar: Problem und Maßnahme
→ A04, E02, E03, E05, E06, E07
### A2 · Behandlung von Störgrößen
- ÜF der Strecke, Wahl der Regelgröße für den Zweipunktregler
- Unterlagertes Zweipunkt-Regelsystem, Verlauf beim Störgrößensprung
- Überlagerte Regelung, Führungs- und Stör-ÜF
- Modifizierte Störgröße $z'$, Störgrößenbeobachter, Aufschaltung
→ C02, C03, A05, A06, B01, B05, B03
