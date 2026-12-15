package de.vhdllernen.app

import de.vhdllernen.app.data.ContentFormatException
import de.vhdllernen.app.data.ContentParser
import de.vhdllernen.app.data.Node
import de.vhdllernen.app.data.CardProgress
import de.vhdllernen.app.data.Progress
import de.vhdllernen.app.logic.Review
import de.vhdllernen.app.logic.Search
import de.vhdllernen.app.data.Rating
import de.vhdllernen.app.logic.Compare
import de.vhdllernen.app.logic.EditHistory
import de.vhdllernen.app.logic.Snapshot
import de.vhdllernen.app.logic.Export
import de.vhdllernen.app.logic.ExportOptions
import de.vhdllernen.app.logic.ExportScope
import de.vhdllernen.app.logic.IkrLexer
import de.vhdllernen.app.logic.Inline
import de.vhdllernen.app.logic.InlineParser
import de.vhdllernen.app.logic.MathItem
import de.vhdllernen.app.logic.MathParser
import de.vhdllernen.app.ui.tableWidths
import de.vhdllernen.app.ui.firstSteps
import de.vhdllernen.app.ui.headingSteps
import de.vhdllernen.app.ui.solutionSteps
import de.vhdllernen.app.logic.Checks
import de.vhdllernen.app.logic.Discuss
import de.vhdllernen.app.data.Check
import de.vhdllernen.app.logic.TokenKind
import de.vhdllernen.app.logic.VhdlLexer
import de.vhdllernen.app.ui.autoIndent
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LogicTest {
    private val content by lazy { ContentParser.parse(File(System.getProperty("contentFile")!!).readText()) }

    private fun kinds(src: String, lexer: (String) -> List<de.vhdllernen.app.logic.Token>) =
        lexer(src).map { src.substring(it.start, it.end) to it.kind }

    @Test
    fun vhdlLexerSeparatesCharLiteralsFromAttributes() {
        val t = kinds("if clk'event and clk = '1' then -- Flanke", VhdlLexer::tokenize)
        assertTrue("if" to TokenKind.KEYWORD in t)
        assertTrue("event" to TokenKind.ATTRIBUTE in t)
        assertTrue("'1'" to TokenKind.STRING in t)
        assertTrue("-- Flanke" to TokenKind.COMMENT in t)
        assertFalse(t.any { it.first == "clk" }) // plain identifiers stay uncoloured
    }

    @Test
    fun vhdlLexerHandlesQualifiedExpressionsAndBitStrings() {
        val t = kinds("y <= unsigned'('0' & a) + x\"F0\";", VhdlLexer::tokenize)
        assertTrue("unsigned" to TokenKind.TYPE in t)
        assertTrue("'0'" to TokenKind.STRING in t)
        assertTrue("x\"F0\"" to TokenKind.STRING in t)
        assertTrue("<=" to TokenKind.OPERATOR in t)
    }

    @Test
    fun ikrLexerRecognisesLabelsMnemonicsRegistersAndConstants() {
        val t = kinds("loop: addi r1 := r1,#-1   ; Zähler\n      beq  r2,ret\n.reg r1 = \$100", IkrLexer::tokenize)
        assertTrue("loop" to TokenKind.FUNCTION in t)
        assertTrue("addi" to TokenKind.KEYWORD in t)
        assertTrue("r1" to TokenKind.TYPE in t)
        assertTrue("#-1" to TokenKind.NUMBER in t)
        assertTrue("; Zähler" to TokenKind.COMMENT in t)
        assertTrue("beq" to TokenKind.KEYWORD in t)
        assertFalse(t.any { it.first == "ret" }) // label reference
        assertTrue(".reg" to TokenKind.LITERAL in t)
        assertTrue("\$100" to TokenKind.NUMBER in t)
    }

    @Test
    fun compareIgnoresLineBreaksCaseCommentsAndStatementOrder() {
        val solution = "s <= a xor b;\nc <= a and b;"
        val answer = "C <=\n  A AND B;   -- Uebertrag\ns <= a\n xor b ;"
        val r = Compare.run(answer, solution)
        assertEquals(r.solutionTotal, r.solutionFound)
        assertEquals(0, r.answerWrong)
    }

    @Test
    fun compareMarksExactlyTheWrongTokens() {
        // the learner's answer from the A02 screenshot: wrong package number, wrong bound, missing semicolons
        val solution = "library ieee; use ieee.std_logic_1164.all;\n\nentity priorityencoder_4_bit is\n  port(\n" +
            "    e : in  std_logic_vector(3 downto 0);\n    v : out std_logic;\n    a : out std_logic_vector(1 downto 0)\n" +
            "    );\nend entity priorityencoder_4_bit;"
        val answer = "library ieee; use\nieee.std_logic_1146.all;\n\nentity priorityencoder_4_bit is\n  port(\n" +
            "    e:in std_logic_vector(3 downto 1)\n    v: out std_logic\n    a: out std_logic_vector(1 downto 0)\n" +
            "    );\n    end entity priorityencoder_4_bit;"
        val r = Compare.run(answer, solution)
        val wrong = r.answer.filter { !it.ok }.map { answer.substring(it.start, it.end) }
        val missing = r.solution.filter { !it.ok }.map { solution.substring(it.start, it.end) }
        assertEquals(listOf("std_logic_1146", "1"), wrong)
        assertEquals(listOf("std_logic_1164", "0", ";", ";"), missing)
    }

    @Test
    fun correctedCopyInsertsMissingAndMarksWrongTokens() {
        val solution = "e : in std_logic_vector(3 downto 0);\nv : out std_logic;"
        val answer = "e:in std_logic_vector(3 downto 1)\nv: out std_logic"
        val r = Compare.run(answer, solution)
        val c = Compare.corrected(answer, r)
        val wrong = c.wrong.map { c.text.substring(it) }
        val inserted = c.inserted.map { c.text.substring(it) }
        assertEquals(listOf("1"), wrong)
        assertEquals(listOf("0", ";", ";"), inserted)
        assertEquals("e:in std_logic_vector(3 downto 0 1);\nv: out std_logic;", c.text)
    }

    @Test
    fun compareUsesLinesAndSemicolonCommentsForAssembler() {
        val r = Compare.run("add r3 := r0,r0 ; null", "add  r3 := r0,r0      ; Summe = 0", "ikr")
        assertEquals(r.solutionTotal, r.solutionFound)
    }

    @Test
    fun autoIndentKeepsAndIncreasesIndentation() {
        val old = TextFieldValue("  if a = '1' then", TextRange(17))
        val new = TextFieldValue("  if a = '1' then\n", TextRange(18))
        val r = autoIndent(old, new)
        assertEquals("  if a = '1' then\n    ", r.text)
        assertEquals(TextRange(22), r.selection)
    }

    @Test
    fun inlineMathOnlyWhenTheCourseUsesFormulas() {
        val text = "Mit \$K_{w}\$ = 1 und Adresse \$3F bis \$40"
        assertTrue(InlineParser.parse(text).none { it is Inline.Math })
        val parts = InlineParser.parse(text, math = true)
        assertEquals(listOf(Inline.Math("K_{w}", bold = false)), parts.filterIsInstance<Inline.Math>())
        // "\$3F bis \$" is no formula: space before the closing dollar
        assertTrue(parts.filterIsInstance<Inline.Text>().joinToString("") { it.text }.contains("\$3F bis \$40"))
    }

    @Test
    fun mathParserBuildsScriptsAndFractions() {
        val items = MathParser.parse("\\frac{K·k_{y1}}{z − k_{11}} + e^{−t/T} \\cdot \\alpha")
        val frac = items[0] as MathItem.Frac
        assertEquals("K·k", (frac.num[0] as MathItem.Run).text)
        assertEquals(MathItem.Sub(listOf(MathItem.Run("y1"))), frac.num[1])
        assertTrue(items.any { it is MathItem.Sup })
        assertTrue(MathParser.plain(items).endsWith("·α"))
        val lines = MathParser.lines("a & = b \\\\ c & = \\frac{1}{2}")
        assertEquals(2, lines.size)
        assertEquals(2, lines[1].size)
        assertTrue(lines[1][1].any { it is MathItem.Frac })
        assertEquals("|z|", MathParser.plain(MathParser.parse("\\vert z\\vert")))
    }

    @Test
    fun tableColumnsWrapToFitTheScreen() {
        // fits: natural widths, last column takes the rest
        assertEquals(listOf(50, 150), tableWidths(intArrayOf(50, 100), intArrayOf(20, 40), 200).toList())
        // too wide: longest words kept, rest shared by how much each column can wrap
        val w = tableWidths(intArrayOf(60, 400), intArrayOf(40, 80), 300)
        assertEquals(300, w.sum())
        assertTrue(w[0] >= 40 && w[1] >= 80)
        // even the longest words do not fit: minimum widths, the table scrolls
        assertEquals(listOf(200, 200), tableWidths(intArrayOf(300, 300), intArrayOf(200, 200), 300).toList())
    }

    @Test
    fun rtLessonsUseFormulasWithBalancedBraces() {
        val rt = content.course("rt")!!
        assertTrue(rt.math)
        val blocks = rt.lessons.flatMap { it.erklaerung + it.loesung }.filterIsInstance<Node.Math>()
        assertTrue(blocks.size > 20)
        blocks.forEach { b ->
            val plain = b.tex.replace(Regex("\\\\[{}]"), "")
            assertEquals(b.tex, plain.count { it == '{' }, plain.count { it == '}' })
            assertTrue(b.tex, MathParser.lines(b.tex).isNotEmpty())
        }
    }

    @Test
    fun inlineParserFindsBoldCodeAndLinks() {
        val parts = InlineParser.parse("**Wichtig:** `q <= d;` siehe [D01](#D01)")
        assertEquals(Inline.Text("Wichtig:", bold = true), parts[0])
        assertTrue(Inline.Code("q <= d;") in parts)
        assertTrue(Inline.Link("D01", "#D01") in parts)
    }

    @Test
    fun bundledContentHasBothCoursesWithSolutions() {
        val vhdl = content.course("vhdl")!!
        assertTrue(vhdl.lessons.size >= 70)
        assertTrue(content.course("ra")?.lessons?.isNotEmpty() == true)
        content.courses.forEach { c ->
            c.lessons.forEach { l ->
                assertTrue("${c.id}/${l.id} ohne Lösung", l.loesung.isNotEmpty())
                assertTrue("${c.id}/${l.id} ohne Aufgabe", l.aufgabe.isNotEmpty())
                assertTrue("${c.id}/${l.id} Block fehlt", c.blocks.any { it.id == l.block })
            }
        }
        assertEquals("C08", vhdl.next("C07")?.id)
    }

    @Test
    fun diagramsAreParsedWithPrimitives() {
        val f02 = content.course("vhdl")!!.lesson("F02")!!
        val d = f02.erklaerung.filterIsInstance<de.vhdllernen.app.data.Node.Diagram>().single()
        assertEquals("F02_moore", d.id)
        assertTrue(d.width > 100f && d.height > 50f)
        val labels = d.prims.filterIsInstance<de.vhdllernen.app.data.Prim.Label>().map { it.text }
        assertTrue("s101" in labels)
        assertTrue(d.prims.any { it is de.vhdllernen.app.data.Prim.Bezier })
        val all = content.courses.flatMap { c -> c.lessons }.flatMap { l -> l.erklaerung + l.aufgabe + l.loesung }
        assertTrue(all.count { it is de.vhdllernen.app.data.Node.Diagram } >= 25)
    }

    @Test(expected = ContentFormatException::class)
    fun parserRejectsUnknownSchema() {
        ContentParser.parse("""{"schema": 99, "courses": []}""")
    }

    @Test
    fun parserIgnoresNonGithubAppLinks() {
        val json = File(System.getProperty("contentFile")!!).readText()
            .replaceFirst("{", """{"app": {"versionCode": 9, "versionName": "x", "url": "https://evil.example/app.apk"},""")
        assertEquals(null, ContentParser.parse(json).app)
    }

    @Test
    fun exportContainsAnswerQuestionAndRating() {
        val course = content.course("vhdl")!!
        val progress = mapOf(
            course.key("A03") to Progress(answer = "d(1) <= q(0);", rating = Rating.X, question = "Warum Slices?"),
            course.key("A01") to Progress(rating = Rating.ONE),
        )
        val all = Export.build(course, progress, ExportOptions(), "27.11.2026")
        assertTrue(all.contains("## A03 · "))
        assertTrue(all.contains("```vhdl\nd(1) <= q(0);\n```"))
        assertTrue(all.contains("Warum Slices?"))
        assertTrue(all.contains("Selbsteinschätzung: X (unsicher)"))
        val review = Export.build(course, progress, ExportOptions(scope = ExportScope.REVIEW), "27.11.2026")
        assertFalse(review.contains("## A01 · "))
        assertTrue(review.contains("## A03 · "))
    }

    @Test
    fun undoGroupsTypingAndRestoresDeletes() {
        val h = EditHistory(Snapshot("", 0))
        var t = ""
        for (c in "signal a;") { t += c; h.record(t, t.length) }
        // "signal", " ", "a;" are three steps
        assertEquals("signal ", h.undo()!!.text)
        assertEquals("signal", h.undo()!!.text)
        assertEquals("", h.undo()!!.text)
        assertFalse(h.canUndo)
        assertEquals("signal", h.redo()!!.text)
        // deleting is its own step and can be undone
        h.record("sig", 3)
        assertFalse(h.canRedo)
        assertEquals("signal", h.undo()!!.text)
        // moving the cursor alone is no step
        h.record("signal", 2)
        assertEquals("", h.undo()!!.text)
    }

    private val t0 = java.time.LocalDate.of(2026, 12, 15).atTime(10, 0).atZone(java.time.ZoneId.of("Europe/Berlin")).toInstant().toEpochMilli()

    @Test
    fun reviewSchedulesLessonsInGrowingSteps() {
        Review.zone = java.time.ZoneId.of("Europe/Berlin")
        val day = Review.DAY
        var p = Review.rate(Progress(updated = t0), Rating.ONE, t0)
        assertEquals(1, p.box)
        assertFalse(Review.isDue(p, t0 + day / 2))
        assertTrue(Review.isDue(p, t0 + day))
        p = Review.rate(p.copy(updated = t0 + day), Rating.ONE, t0 + day)
        assertEquals(2, p.box)
        assertFalse(Review.isDue(p, t0 + 3 * day))
        assertTrue(Review.isDue(p, t0 + 4 * day))
        // confirming again before it is due does not climb further
        assertEquals(2, Review.rate(p, Rating.ONE, t0 + day).box)
        // unsure: tomorrow, again: now
        assertTrue(Review.isDue(Review.rate(p, Rating.X, t0), t0 + day))
        assertTrue(Review.isDue(Review.rate(p, Rating.ZERO, t0), t0))
        assertFalse(Review.isDue(Review.rate(p, Rating.U, t0), t0 + 100 * day))
        // ratings from older versions without a due date
        assertTrue(Review.isDue(Progress(rating = Rating.ZERO, updated = t0), t0))
        assertFalse(Review.isDue(Progress(rating = Rating.ONE, updated = t0), t0 + day))
    }

    @Test
    fun nextLessonPrefersUnworkedThenDue() {
        val course = content.course("vhdl")!!
        val first = course.lessons[0]
        val second = course.lessons[1]
        val progress = mapOf(course.key(first.id) to Progress(revealed = true, updated = t0))
        assertEquals(second.id, Review.nextLesson(course, progress, t0)!!.id)
        val all = course.lessons.associate { course.key(it.id) to Progress(rating = Rating.ONE, due = t0 + Review.DAY, updated = t0) } +
            (course.key(second.id) to Progress(rating = Rating.ZERO, due = t0, updated = t0))
        assertEquals(second.id, Review.nextLesson(course, all, t0)!!.id)
        assertEquals(listOf(second.id), Review.dueLessons(course, all, t0).map { it.id })
    }

    @Test
    fun cardDeckPutsWrongAndDueCardsFirst() {
        val cards = content.courses.flatMap { it.cards }.take(6)
        assertEquals(6, cards.size)
        val known = Review.card(CardProgress(), true, t0)
        val missed = Review.card(CardProgress(), false, t0)
        val progress = mapOf(cards[0].id to known, cards[3].id to missed)
        val deck = Review.deck(cards, { progress[it.id] }, t0 + Review.DAY / 2, size = 10)
        assertEquals(cards[3].id, deck.first().id)
        assertFalse(deck.any { it.id == cards[0].id }) // not due yet
        assertTrue(Review.deck(cards, { progress[it.id] }, t0 + Review.DAY / 2, includeAll = true).any { it.id == cards[0].id })
        assertTrue(Review.deck(cards, { progress[it.id] }, t0 + 2 * Review.DAY).any { it.id == cards[0].id })
    }

    @Test
    fun streakCountsDaysInARow() {
        Review.zone = java.time.ZoneId.of("Europe/Berlin")
        val days = mapOf("2026-12-13" to 2, "2026-12-14" to 1, "2026-12-15" to 4, "2026-12-11" to 3)
        assertEquals(3, Review.streak(days, t0))
        assertEquals(2, Review.streak(days - "2026-12-15", t0)) // nothing today yet: streak up to yesterday
        assertEquals(0, Review.streak(mapOf("2026-12-10" to 1), t0))
    }

    @Test
    fun contentHasCardsAndExamGroups() {
        content.courses.forEach { c ->
            c.cards.forEach { card ->
                assertTrue(card.id, card.q.isNotBlank() && card.a.isNotEmpty())
                assertTrue(card.id, c.lesson(card.lesson) != null)
            }
            c.exams.forEach { (code, lessons) -> assertTrue(code, Regex("^[FH]\\d\\d$").matches(code) && lessons.isNotEmpty()) }
        }
        val vhdl = content.course("vhdl")!!
        assertTrue(vhdl.exams.any { it.first == "F24" })
        val codes = vhdl.exams.map { it.first }
        assertTrue(codes.indexOf("F24") < codes.indexOf("F20"))
        assertTrue(content.courses.sumOf { it.cards.size } > 100)
    }

    @Test
    fun cardsAreParsedAndValidated() {
        val json = """{"schema":1,"version":"t","courses":[{"id":"vhdl","name":"V","exam":"E","lang":"vhdl","blocks":[{"id":"A","name":"a"}],
            "items":[{"id":"A01","block":"A","title":"T","min":5,"aufgabe":[],"loesung":[],
            "cards":[{"id":"A01.0a1b2c","q":"Was ist **U**?","a":[{"t":"p","s":"uninitialisiert"}],"src":"F24 A1 F1"},
                     {"id":"B01.0a1b2c","q":"falsches Häppchen","a":[]},{"id":"A01.zzz","q":"kaputt","a":[]}],
            "exams":["F24","X99"]}]}]}"""
        val l = ContentParser.parse(json).course("vhdl")!!.lessons.single()
        assertEquals(listOf("A01.0a1b2c"), l.cards.map { it.id })
        assertEquals("F24 A1 F1", l.cards.single().src)
        assertEquals(listOf("F24"), l.exams)
    }

    @Test
    fun searchFindsTitlesAndText() {
        val vhdl = content.course("vhdl")!!
        val hits = Search.run(vhdl, "latch")
        assertTrue(hits.isNotEmpty())
        assertEquals("C06", hits.first().lesson.id)
        assertTrue(Search.run(vhdl, "x").isEmpty())
        assertTrue(Search.snippet("Ein langer Text über Flipflops und Latches im Prozess", "latch").contains("Latches"))
    }

    @Test
    fun numbersAreReadAsTypedOnAPhone() {
        assertEquals(0.08, Checks.number("0,08")!!, 1e-12)
        assertEquals(-1.5, Checks.number("−1,5")!!, 1e-12)
        assertEquals(0.002, Checks.number("2·10^-3")!!, 1e-12)
        assertEquals(0.001, Checks.number("10^-3")!!, 1e-12)
        assertEquals(0.002, Checks.number("2e-3")!!, 1e-12)
        assertEquals(0.125, Checks.number("1/8")!!, 1e-12)
        assertEquals(0.5, Checks.number("0,5 s")!!, 1e-12)
        assertEquals(null, Checks.number("abc"))
        val c = Check("q", value = 16.0, tol = 0.16)
        assertEquals(true, Checks.numberRight(c, "16,1"))
        assertEquals(false, Checks.numberRight(c, "15"))
        assertEquals(null, Checks.numberRight(c, ""))
        assertEquals("0,08", Checks.format(0.08))
        assertEquals("2·10^−5", Checks.format(2e-5))
    }

    @Test
    fun solutionsAreRevealedStepByStep() {
        val nodes = listOf(Node.Paragraph("a"), Node.ListBlock(listOf("1", "2", "3"), ordered = true), Node.Math("x"))
        assertEquals(5, solutionSteps(nodes))
        val two = firstSteps(nodes, 2)
        assertEquals(2, two.size)
        assertEquals(listOf("1"), (two[1] as Node.ListBlock).items)
        assertEquals(nodes, firstSteps(nodes, 5))
        val titled = listOf(Node.Paragraph("Vorab"), Node.Heading("Ansatz"), Node.Math("x"), Node.Heading("Ergebnis"), Node.Paragraph("y"))
        val steps = headingSteps(titled)!!
        assertEquals(listOf("", "Ansatz", "Ergebnis"), steps.map { it.first })
        assertEquals(3, solutionSteps(titled))
        assertEquals(null, headingSteps(nodes))
    }

    @Test
    fun rtLessonsHaveQuickChecks() {
        val rt = content.course("rt")!!
        val checks = rt.lessons.flatMap { it.checks }
        assertTrue(checks.size >= 4)
        checks.forEach { c -> assertTrue(c.q, c.numeric || (c.options.size >= 2 && c.correct.isNotEmpty())) }
    }

    @Test
    fun discussPromptCarriesTaskSolutionAndAnswer() {
        val rt = content.course("rt")!!
        val l = rt.lesson("A07")!!
        val t = Discuss.prompt(rt, l, "N = 10")
        assertTrue(t.contains("A07"))
        assertTrue(t.contains("## Aufgabe"))
        assertTrue(t.contains("## Musterlösung"))
        assertTrue(t.contains("N = 10"))
        assertFalse(Discuss.prompt(rt, l, "").contains("Mein bisheriger Stand"))
    }

    @Test
    fun everyCourseListsItsOldExams() {
        mapOf("vhdl" to 8, "ra" to 10, "rt" to 10).forEach { (id, n) ->
            val c = content.course(id)!!
            assertEquals(id, n, c.catalog.size)
            c.catalog.forEach { e -> assertTrue(e.code, e.tasks.isNotEmpty()) }
        }
        val rt = content.course("rt")!!
        assertEquals("H26", rt.catalog.first().code)
        val e = rt.catalog.first()
        val t = e.tasks.first()
        assertTrue(t.lessons.all { rt.lesson(it) != null })
        val prompt = Discuss.examPrompt(rt, e, t)
        assertTrue(prompt.contains("H26"))
        assertTrue(prompt.contains(t.title))
        val mock = Discuss.mockExamPrompt(rt, e)
        e.tasks.forEach { assertTrue(mock.contains(it.title)) }
    }
}
