# Regelungstechnik II – in 5-Minuten-Häppchen

Für die Klausur **Regelungstechnik II** (Uni Stuttgart, ILEA, Prof. Roth-Stielow).
Bezeichnungen wie im Skript: Laplace-Variable `p`, Regel-Rechen-Gerät (RRG), Führungs-FG `Fg(p) = x/w`,
Sollverhalten `K_w/(1 + pT + q₂p²T² + …)`. Die Häppchen sind eigene Texte; Skript, Übungen und
Altklausuren liegen im privaten Repo RT2_Lernen.

Klausur-Kürzel: **H25 A2 F2.3** = Herbst 2025, Aufgabe 2, Frage 2.3. Jede Klausur hat zwei Aufgaben:
Aufgabe 1 ist fast immer **zeitdiskret** (Block E), Aufgabe 2 **Störgrößen / Zweipunkt / OP** (Blöcke B–D).
Block A ist die Basis für beide.

## Block A – Grundlagen: Blockschaltbild, Übertragungsfunktion, Zustandsregelung
| | Häppchen | Inhalt |
|---|---|---|
| A01 | [Die Sprache des Regelkreises](haeppchen/A01_regelkreis_sprache.md) | Die Bezeichnungen aus Skript und Klausur sicher lesen: w, x, y, z, RRG, ÜS, p, Index … |
| A02 | [Blockschaltbild lesen](haeppchen/A02_blockschaltbild_lesen.md) | Die Bausteine eines regelungstechnischen Blockschaltbilds (BSB) erkennen und als … |
| A03 | [Übertragungsfunktion aus dem Blockschaltbild](haeppchen/A03_uef_aus_bsb.md) | Reihen-, Parallel- und Kreisschaltung zusammenfassen und Fs(p) = x/y einer Strecke … |
| A04 | [Differenzialgleichung ↔ Blockschaltbild](haeppchen/A04_dgl_und_bsb.md) | Aus einer Übertragungsfunktion oder einem BSB die DGL im Zeitbereich angeben – und … |
| A05 | [Zustandsregelung entwerfen](haeppchen/A05_zustandsregelung_entwerfen.md) | Für eine gegebene Strecke das BSB einer Zustandsregelung zeichnen – mit richtigen … |
| A06 | [Führungsübertragungsfunktion Fg(p) aufstellen](haeppchen/A06_fuehrungs_uef.md) | Fg(p) = x/w eines Zustandsregelsystems in der Normalform `K_w / (1 + …)` angeben. |
| A07 | [Koeffizientenvergleich und Sollverhalten](haeppchen/A07_koeffizientenvergleich.md) | Die Einstellparameter K, K₁, K₂ aus dem gewünschten Einschwingverhalten berechnen. |
| A08 | [Endwertsatz: wohin läuft x?](haeppchen/A08_endwertsatz.md) | Den eingeschwungenen Wert von x nach einem Sprung von w oder z ausrechnen. |
| A09 | [Maximale Stellgröße beim Führungssprung](haeppchen/A09_maximale_stellgroesse.md) | y_max eines Zustandsregelsystems nach einem Sprung von w angeben – ohne Rechnung im … |
| A10 | [Stabilität und Pole](haeppchen/A10_stabilitaet.md) | Aus dem Nenner einer Übertragungsfunktion entscheiden, ob das System stabil ist und … |
| A11 | [Blockschaltbild umformen](haeppchen/A11_umformregeln.md) | Summierstellen verschieben, um eine Störgröße an den Eingang zu bringen. |

## Block B – Störgrößen
| | Häppchen | Inhalt |
|---|---|---|
| B01 | [Störung im Innern: Störübertragungsfunktion](haeppchen/B01_stoerung_im_innern.md) | Fgz(p) = x/z aufstellen, wenn z mitten in der Strecke angreift, und die bleibende … |
| B02 | [Die allgemeine Form: aₘ, aₓ, r, Cₘ, Cₓ](haeppchen/B02_allgemeine_form.md) | Ein Regelsystem in die „aus der Vorlesung bekannte allgemeine Form“ bringen und Fgz … |
| B03 | [Störgrößenaufschaltung: Maßnahme 1 und 2](haeppchen/B03_stoergroessenaufschaltung.md) | Eine Aufschaltung der (nachgebildeten) Störgröße entwerfen, die die bleibende oder die … |
| B04 | [Bypass-Integrierer und Rückführung hinter der Störung](haeppchen/B04_bypass_und_rueckfuehrung.md) | Zwei weitere Wege gegen bleibende Regelabweichung kennen und begründen, wann sie … |
| B05 | [Störgrößenbeobachter](haeppchen/B05_stoergroessenbeobachter.md) | Einen Störgrößenbeobachter in allgemeiner Form zeichnen und T_I, g₁, g₂ … per … |
| B06 | [Parameterschwankungen als Störgröße](haeppchen/B06_parameterschwankung.md) | Einen falsch angenommenen Streckenparameter als zusätzliche Störgröße darstellen. |

## Block C – Nichtlinearitäten und Zweipunktregler
| | Häppchen | Inhalt |
|---|---|---|
| C01 | [Begrenzung, Wind-up, Anti-Wind-up](haeppchen/C01_begrenzung_windup.md) | Erklären, wann ein Regelsystem den linearen Bereich verlässt, und was beim Integrierer … |
| C02 | [Zweipunktregler: Stabilität](haeppchen/C02_zweipunktregler.md) | Mit den Kriterien aus der Vorlesung entscheiden, ob ein Zweipunktregelsystem stabil ist. |
| C03 | [Unmittelbares Einschwingen und Stellreserve](haeppchen/C03_unmittelbares_einschwingen.md) | Prüfen, ob ein Zweipunktregelsystem „unmittelbar einschwingt“, und die nötige … |

## Block D – Regel-Rechen-Gerät mit Operationsverstärkern
| | Häppchen | Inhalt |
|---|---|---|
| D01 | [OP-Grundschaltungen und ihr Blockschaltbild](haeppchen/D01_op_grundschaltungen.md) | Für jedes BSB-Element die passende Operationsverstärkerschaltung wählen – mit Vorzeichen. |
| D02 | [Strecke mit OPs nachbilden](haeppchen/D02_strecke_mit_ops.md) | Ein ganzes BSB in eine OP-Schaltung übersetzen, die x vorzeichenrichtig ausgibt. |

## Block E – Zeitdiskrete Regelsysteme
| | Häppchen | Inhalt |
|---|---|---|
| E01 | [Abtastung, S&H und quasi-kontinuierlicher Entwurf](haeppchen/E01_abtastung.md) | Wissen, was ein digitales RRG anders macht, und wann man es einfach wie ein analoges … |
| E02 | [Differenzengleichung und Koeffizienten k_y, k_μν](haeppchen/E02_koeffizienten.md) | Für eine Strecke die Differenzengleichungen aufstellen und die Koeffizienten aus … |
| E03 | [Zeitdiskrete Strecke 2. Ordnung](haeppchen/E03_strecke_zweiter_ordnung.md) | Für eine Strecke 2. Ordnung alle sechs Koeffizienten, das BSB mit z⁻¹ und Fs(z) angeben. |
| E04 | [Zeitdiskrete Zustandsregelung 1. Ordnung](haeppchen/E04_zd_regelung_erster_ordnung.md) | Fg(z) aufstellen, K und K₁ für ein vorgegebenes Einschwingen berechnen und die Tabelle … |
| E05 | [Formale Entwurfsmethode](haeppchen/E05_formale_entwurfsmethode.md) | Ein zeitdiskretes Zustandsregelsystem höherer Ordnung über die zentrale Zustandsgröße … |
| E06 | [Stabilität im z-Bereich und zurück nach p](haeppchen/E06_stabilitaet_z.md) | Pole in z beurteilen und in kontinuierliche Pole p umrechnen. |
| E07 | [Synchronisierte Stellgrößenausgabe (Rechentotzeit)](haeppchen/E07_synchronisierte_ausgabe.md) | Die Rechentotzeit als zusätzlichen Verzögerer berücksichtigen und wieder frei … |
