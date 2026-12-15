package de.vhdllernen.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.vhdllernen.app.AppState
import de.vhdllernen.app.Screen
import de.vhdllernen.app.data.AnswerMode
import de.vhdllernen.app.data.Course
import de.vhdllernen.app.data.Lesson
import de.vhdllernen.app.data.Progress
import de.vhdllernen.app.data.Rating
import de.vhdllernen.app.logic.Compare
import de.vhdllernen.app.logic.Mark
import de.vhdllernen.app.logic.CompareResult
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import de.vhdllernen.app.data.Node

private enum class SolutionTab(val label: String) { COMPARE("Abgleich"), SOLUTION("Musterlösung") }

@Composable
fun LessonScreen(state: AppState, courseId: String, id: String, progress: Map<String, Progress>) {
    val course = state.content.course(courseId) ?: return
    val lesson = course.lesson(id) ?: return
    val key = course.key(id)
    val p = LocalPalette.current
    val prog = progress[key] ?: Progress()
    val openLesson: (String) -> Unit = { state.open(Screen.Lesson(courseId, it)) }
    val scroll = rememberScrollState()
    var answer by remember(key) {
        val initial = prog.answer.ifEmpty { lesson.starter }
        mutableStateOf(TextFieldValue(initial, TextRange(initial.length)))
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        TopBar("${lesson.id} · ${course.blockName(lesson.block)}", onBack = { state.back() })
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            LessonHero(course, lesson, prog, openLesson)
            if (lesson.erklaerung.isNotEmpty()) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(Icons.AutoMirrored.Outlined.MenuBook, "Kern")
                Nodes(lesson.erklaerung, openLesson, lang = course.lang, math = course.math)
            }
            Column(
                Modifier.fillMaxWidth().clip(CardShape).background(p.surface).border(1.dp, p.line, CardShape).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionHeader(Icons.Outlined.EditNote, "Aufgabe")
                Nodes(lesson.aufgabe, openLesson, lang = course.lang, math = course.math)
            }

            AnswerArea(state, course, lesson, key, prog, answer) { answer = it }

            if (lesson.checks.isNotEmpty()) ChecksSection(course, lesson, openLesson)

            RatingArea(state, lesson, key, prog) { answer = TextFieldValue(lesson.starter, TextRange(lesson.starter.length)) }

            if (lesson.klausur.isNotEmpty()) {
                Column(
                    Modifier.fillMaxWidth().background(p.tertiarySoft, CardShape).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.School, null, tint = p.onTertiarySoft, modifier = Modifier.size(20.dp))
                        Text("Klausur", style = Type.section, color = p.onTertiarySoft, modifier = Modifier.padding(start = 8.dp))
                    }
                    Nodes(lesson.klausur, openLesson, lang = course.lang, math = course.math)
                }
            }
            if (lesson.cards.isNotEmpty()) LessonCards(state, course, lesson)
            PrevNext(course, lesson) { openLesson(it) }
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

/** Header card: subject, time, exams, title and the learning goal. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonHero(course: Course, lesson: Lesson, prog: Progress, openLesson: (String) -> Unit) {
    val p = LocalPalette.current
    Column(
        Modifier.fillMaxWidth().clip(CardShape).background(p.accentSoft).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Chip(course.name, p.accent, p.onAccent)
            Chip("${lesson.minutes} min", p.surface, p.ink)
            lesson.exams.forEach { Chip(it, p.tertiarySoft, p.onTertiarySoft) }
        }
        Text(lesson.title, style = Type.title.copy(fontWeight = FontWeight.Medium), color = p.onAccentSoft)
        val now = remember(prog) { System.currentTimeMillis() }
        lessonStatus(prog, now)?.let { Text(it, style = Type.small, color = p.onAccentSoft.copy(alpha = 0.75f)) }
        if (lesson.ziel.isNotEmpty()) Row(
            Modifier.fillMaxWidth().clip(Corner).background(p.surface.copy(alpha = 0.7f)).padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(Icons.Outlined.Flag, "Ziel", tint = p.accent, modifier = Modifier.size(20.dp).padding(top = 2.dp))
            Nodes(lesson.ziel, openLesson, Modifier.padding(start = 10.dp), lang = course.lang, math = course.math)
        }
    }
}

@Composable
private fun SectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = p.accent, modifier = Modifier.size(20.dp))
        Text(text, style = Type.section, color = p.accent, modifier = Modifier.padding(start = 8.dp))
    }
}

/** The flash cards of a lesson: tap to see the answer, then say whether you knew it. */
@Composable
private fun LessonCards(state: AppState, course: Course, lesson: Lesson) {
    val p = LocalPalette.current
    val cards by state.progress.cards.collectAsState()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Kurzfragen · ${lesson.cards.size}", Modifier.weight(1f))
            Text(
                "Als Training", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.onSecondarySoft,
                modifier = Modifier.clip(Pill).background(p.secondarySoft)
                    .clickable { state.open(Screen.Quiz(course.id, "L:${lesson.id}")) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        Text("Erst antworten, dann aufdecken.", style = Type.small, color = p.muted)
        lesson.cards.forEach { c ->
            val key = course.key(c.id)
            val cp = cards[key]
            var open by rememberSaveable(key) { mutableStateOf(false) }
            Column(
                Modifier.fillMaxWidth().clip(CardShape).background(p.container).clickable { open = !open }.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(inlineText(c.q, p, course.math) {}, style = Type.body.copy(fontWeight = FontWeight.Medium), color = p.ink,
                        modifier = Modifier.weight(1f))
                    if (cp?.seen == true) Text(
                        if (cp.lastKnown) "gewusst" else "nochmal", style = Type.label,
                        color = if (cp.lastKnown) p.ok else p.bad, modifier = Modifier.padding(start = 8.dp),
                    )
                }
                if (c.src.isNotEmpty()) Chip(c.src, p.tertiarySoft, p.onTertiarySoft)
                if (open) {
                    Nodes(c.a, { state.open(Screen.Lesson(course.id, it)) }, lang = course.lang, math = course.math)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton("Nicht gewusst", { state.progress.answerCard(key, false); open = false }, Modifier.weight(1f))
                        PrimaryButton("Gewusst", { state.progress.answerCard(key, true); open = false }, Modifier.weight(1f))
                    }
                } else Text("Antwort zeigen", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.accent)
            }
        }
    }
}

@Composable
private fun Divider() = Box(Modifier.fillMaxWidth().height(1.dp).background(LocalPalette.current.line))

private enum class InputMode(val label: String) { PAPER("Auf Papier"), TYPE("Eintippen") }

/** Number of steps of a solution: every list item and every other block is one step. */
internal fun solutionSteps(nodes: List<Node>): Int = nodes.sumOf { if (it is Node.ListBlock) it.items.size else 1 }

/** The first [n] steps of a solution (a list is cut after its n-th item). */
internal fun firstSteps(nodes: List<Node>, n: Int): List<Node> {
    val out = ArrayList<Node>()
    var left = n
    for (node in nodes) {
        if (left <= 0) break
        if (node is Node.ListBlock && node.items.size > left) {
            out.add(node.copy(items = node.items.take(left)))
            left = 0
        } else {
            out.add(node)
            left -= if (node is Node.ListBlock) node.items.size else 1
        }
    }
    return out
}

@Composable
private fun AnswerArea(
    state: AppState, course: Course, lesson: Lesson, key: String, prog: Progress,
    answer: TextFieldValue, setAnswer: (TextFieldValue) -> Unit,
) {
    val p = LocalPalette.current
    val code = lesson.mode == AnswerMode.CODE
    var tab by rememberSaveable(key) { mutableStateOf(SolutionTab.COMPARE) }
    var mode by rememberSaveable(key) {
        mutableStateOf(if (!code && course.math && prog.answer.isEmpty()) InputMode.PAPER else InputMode.TYPE)
    }
    val total = solutionSteps(lesson.loesung)
    val stepwise = !code && total > 2
    var steps by rememberSaveable(key) { mutableIntStateOf(1) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionHeader(Icons.Outlined.Edit, if (code) "Deine Lösung" else "Deine Antwort", Modifier.weight(1f))
        }
        if (!code) Segmented(InputMode.entries, mode, { it.label }, { mode = it }, Modifier.fillMaxWidth())
        if (code || mode == InputMode.TYPE) {
            AnswerEditor(
                value = answer,
                onChange = { v ->
                    setAnswer(v)
                    if (v.text != prog.answer) {
                        state.progress.noteWork(key)
                        state.progress.update(key) { it.copy(answer = v.text) }
                    }
                },
                code = code,
                lang = course.lang,
                placeholder = if (code) "Code hier eintippen …" else "Stichworte, Ansatz, Ergebnis …",
                historyKey = key,
            )
        } else {
            Text(
                if (stepwise) "Auf Papier rechnen, dann Schritt für Schritt vergleichen." else "Auf Papier lösen, dann vergleichen.",
                style = Type.small, color = p.muted,
                modifier = Modifier.fillMaxWidth().clip(Corner).background(p.container).padding(12.dp),
            )
        }
        if (!prog.revealed) {
            PrimaryButton(
                when {
                    stepwise -> "Erster Lösungsschritt"
                    answer.text.isBlank() -> "Lösung zeigen"
                    else -> "Mit Lösung abgleichen"
                },
                onClick = {
                    steps = 1
                    state.progress.noteWork(key)
                    state.progress.update(key) { it.copy(revealed = true) }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (prog.revealed) {
        val hide = { state.progress.update(key) { it.copy(revealed = false) } }
        Column(
            Modifier.fillMaxWidth().clip(CardShape).background(p.container).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader(Icons.Outlined.Lightbulb, if (stepwise) "Lösung · Schritt ${steps.coerceAtMost(total)}/$total" else "Lösung",
                    Modifier.weight(1f))
                Text(
                    "Ausblenden", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.onSecondarySoft,
                    modifier = Modifier.clip(Pill).background(p.secondarySoft).clickable { hide() }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
            if (code && lesson.solutionCode.isNotBlank()) {
                Segmented(SolutionTab.entries, tab, { it.label }, { tab = it }, Modifier.fillMaxWidth())
            }
            if (code && lesson.solutionCode.isNotBlank() && tab == SolutionTab.COMPARE) {
                CompareView(answer.text, lesson.solutionCode, course.lang)
            } else {
                if (!code && answer.text.isNotBlank() && mode == InputMode.TYPE) {
                    Text("Deine Antwort", style = Type.section, color = p.muted)
                    Text(answer.text, style = Type.body, color = p.ink,
                        modifier = Modifier.fillMaxWidth().background(p.surface, Corner).padding(12.dp))
                    Text("Musterlösung", style = Type.section, color = p.muted)
                }
                val shown = if (stepwise) firstSteps(lesson.loesung, steps) else lesson.loesung
                Nodes(shown, { state.open(Screen.Lesson(course.id, it)) }, lang = course.lang, math = course.math)
                if (stepwise && steps < total) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton("Nächster Schritt", { steps++ }, Modifier.weight(1f))
                    SecondaryButton("Alles", { steps = total }, Modifier.weight(0.6f))
                }
            }
        }
    }
}

@Composable
private fun RatingArea(state: AppState, lesson: Lesson, key: String, prog: Progress, onRestart: () -> Unit) {
    val p = LocalPalette.current
    var question by remember(key) { mutableStateOf(TextFieldValue(prog.question)) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(Icons.Outlined.Insights, "Wie lief's?")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(Rating.ONE, Rating.X, Rating.ZERO).forEach { r ->
                val on = prog.rating == r
                val c = p.rating(r)
                Row(
                    Modifier.weight(1f).clip(Pill)
                        .background(c.copy(alpha = if (on) (if (p.dark) 0.34f else 0.22f) else (if (p.dark) 0.12f else 0.08f)))
                        .then(if (on) Modifier.border(2.dp, c, Pill) else Modifier)
                        .clickable { state.progress.rate(key, if (on) Rating.U else r) }
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    RatingCell(r, size = 18)
                    Text(r.label, style = Type.small.copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal),
                        color = if (on) c else p.ink, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        var ask by rememberSaveable(key) { mutableStateOf(prog.question.isNotEmpty()) }
        if (!ask) {
            Text(
                "Frage an Claude notieren", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.accent,
                modifier = Modifier.clip(Pill).clickable { ask = true }.padding(vertical = 6.dp),
            )
        } else {
            Text("Frage an Claude (kommt in den Export)", style = Type.section, color = p.muted, modifier = Modifier.padding(top = 6.dp))
            AnswerEditor(
                value = question,
                onChange = { v ->
                    question = v
                    state.progress.update(key) { it.copy(question = v.text) }
                },
                code = false,
                placeholder = "Was ist unklar?",
                title = "Frage an Claude",
                historyKey = key + "#frage",
            )
        }
        if (prog.touched || prog.revealed) {
            var confirm by remember(key) { mutableStateOf(false) }
            if (!confirm) {
                Text(
                    "Häppchen neu starten", style = Type.small, color = p.muted,
                    modifier = Modifier.clickable { confirm = true }.padding(vertical = 6.dp),
                )
            } else {
                Text("Antwort, Frage und Bewertung löschen?", style = Type.small, color = p.ink)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton("Abbrechen", { confirm = false }, Modifier.weight(1f))
                    SecondaryButton("Neu starten", {
                        state.progress.remove(key)
                        question = TextFieldValue("")
                        onRestart()
                        confirm = false
                    }, Modifier.weight(1f))
                }
            }
        }
    }
}

/** The corrected copy of the answer: wrong tokens struck through (red), missing ones inserted (green). */
private fun corrected(answer: String, r: CompareResult, p: Palette, lang: String): AnnotatedString {
    val c = Compare.corrected(answer, r)
    val alpha = if (p.dark) 0.30f else 0.18f
    return buildAnnotatedString {
        append(highlight(c.text, p, lang))
        c.wrong.forEach {
            addStyle(SpanStyle(color = p.bad, background = p.bad.copy(alpha = alpha), textDecoration = TextDecoration.LineThrough),
                it.first, it.last + 1)
        }
        c.inserted.forEach {
            addStyle(SpanStyle(color = p.ok, background = p.ok.copy(alpha = alpha), fontWeight = FontWeight.Bold), it.first, it.last + 1)
        }
    }
}

@Composable
private fun CompareView(answer: String, solution: String, lang: String) {
    val p = LocalPalette.current
    if (answer.isBlank()) {
        Text("Noch nichts eingetippt – Musterlösung:", style = Type.small, color = p.muted)
        CodeBlock(solution, lang)
        return
    }
    val trimmed = answer.trimEnd()
    val r = remember(trimmed, solution) { Compare.run(trimmed, solution, lang) }
    val missing = r.solution.count { !it.ok }
    val wrong = r.answerWrong
    val view = remember(trimmed, r, p) { corrected(trimmed, r, p, lang) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            if (missing == 0 && wrong == 0) "Alles getroffen."
            else "${r.percent} % der Musterlösung getroffen",
            style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = if (missing == 0 && wrong == 0) p.ok else p.ink,
        )
        if (missing > 0 || wrong > 0) {
            SectionLabel("Deine Lösung, korrigiert")
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (wrong > 0) Legend(p.bad, "durchgestrichen: bei dir falsch oder zu viel ($wrong)", strike = true)
                if (missing > 0) Legend(p.ok, "grün eingefügt: fehlt bei dir ($missing)")
            }
            CodeBlock(view)
        }
        Text(
            "Vergleich wortweise: Umbrüche, Leerzeichen, Groß-/Kleinschreibung, Kommentare und Reihenfolge " +
                "ganzer Anweisungen egal. Andere Namen können richtig sein.",
            style = Type.small, color = p.muted,
        )
    }
}

@Composable
private fun Legend(color: Color, text: String, strike: Boolean = false) {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "abc", style = Type.code.copy(textDecoration = if (strike) TextDecoration.LineThrough else TextDecoration.None,
                fontWeight = if (strike) FontWeight.Normal else FontWeight.Bold),
            color = color,
            modifier = Modifier.background(color.copy(alpha = if (p.dark) 0.30f else 0.18f), Corner).padding(horizontal = 4.dp),
        )
        Text(text, style = Type.small, color = p.ink)
    }
}

@Composable
private fun PrevNext(course: Course, lesson: Lesson, open: (String) -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(course.previous(lesson.id) to "Zurück", course.next(lesson.id) to "Weiter").forEach { (l, label) ->
            Column(
                Modifier.weight(1f).clip(CardShape).background(if (label == "Weiter" && l != null) p.accentSoft else p.container)
                    .then(if (l != null) Modifier.clickable { open(l.id) } else Modifier).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(label, style = Type.section, color = p.accent)
                Text(l?.let { "${it.id} · ${it.title}" } ?: "–", style = Type.small, color = if (l != null) p.ink else p.muted,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
