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
import de.vhdllernen.app.data.LessonLayout
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import de.vhdllernen.app.logic.Discuss
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.foundation.layout.ColumnScope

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

    val reset = { answer = TextFieldValue(lesson.starter, TextRange(lesson.starter.length)) }
    val paper = course.math && lesson.mode != AnswerMode.CODE

    val learn: @Composable () -> Unit = {
        LessonHero(course, lesson, prog, openLesson, withTitle = state.settings.lessonLayout == LessonLayout.PAGE)
        if (lesson.erklaerung.isNotEmpty()) Column(
            Modifier.fillMaxWidth().layer(1).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader(Icons.AutoMirrored.Outlined.MenuBook, "Kern")
            // The core statement (first paragraph) floats in front of the rest, so it is what the eye lands on first.
            val lead = lesson.erklaerung.first() as? Node.Paragraph
            val rest = if (lead != null && lesson.erklaerung.size > 1) lesson.erklaerung.drop(1) else lesson.erklaerung
            if (rest !== lesson.erklaerung && lead != null) Box(
                Modifier.fillMaxWidth().padding(bottom = 6.dp).focusLayer(corner = 16.dp).padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(inlineText(lead.text, p, course.math, openLesson), style = Type.body.copy(fontSize = 17.sp, lineHeight = 25.sp), color = p.ink)
            }
            Nodes(rest, openLesson, lang = course.lang, math = course.math)
        }
    }
    val practice: @Composable () -> Unit = {
        // Once the solution is open the task folds to one line, so task and solution need less scrolling.
        var taskOpen by rememberSaveable(key, prog.revealed) { mutableStateOf(!prog.revealed) }
        Column(
            Modifier.fillMaxWidth().layer(1)
                .clickable { taskOpen = !taskOpen }.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader(Icons.Outlined.EditNote, if (paper) "Papieraufgabe" else "Aufgabe", Modifier.weight(1f))
                if (paper) Chip("Klausurstil", p.container, p.muted)
                Icon(if (taskOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, if (taskOpen) "Einklappen" else "Aufklappen",
                    tint = p.muted, modifier = Modifier.padding(start = 6.dp).size(22.dp))
            }
            if (taskOpen) Nodes(lesson.aufgabe, openLesson, lang = course.lang, math = course.math)
            else Text(
                inlineText(lesson.aufgabeMd.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty(), p, course.math) {},
                style = Type.small, color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        AnswerArea(state, course, lesson, key, prog, answer) { answer = it }
        DiscussButton(course, lesson, answer.text)
    }
    val checks: @Composable () -> Unit = { ChecksSection(course, lesson, openLesson) }
    val finish: @Composable () -> Unit = {
        RatingArea(state, lesson, key, prog, reset)
        if (lesson.klausur.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().layer(1).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.School, null, tint = p.muted, modifier = Modifier.size(20.dp))
                    Text("Klausur", style = Type.section, color = p.ink, modifier = Modifier.padding(start = 8.dp))
                }
                Nodes(lesson.klausur, openLesson, lang = course.lang, math = course.math)
            }
        }
        if (lesson.cards.isNotEmpty()) LessonCards(state, course, lesson)
        PrevNext(course, lesson) { openLesson(it) }
    }

    val next = course.next(lesson.id)
    Column(Modifier.fillMaxSize().imePadding()) {
        if (state.settings.lessonLayout == LessonLayout.PAGE) {
            TopBar("${lesson.id} · ${course.blockName(lesson.block)}", onBack = { state.back() })
            PageColumn(rememberScrollState()) { learn(); practice(); if (lesson.checks.isNotEmpty()) checks(); finish() }
        } else {
            LessonTopBar(course, lesson) { state.back() }
            val focus = state.settings.lessonLayout == LessonLayout.FOCUS
            val pages = buildList {
                add(LessonPage("Lernen", Icons.AutoMirrored.Outlined.MenuBook, learn))
                add(LessonPage("Üben", Icons.Outlined.EditNote, practice))
                if (focus) {
                    if (lesson.checks.isNotEmpty()) add(LessonPage("Prüfen", Icons.Outlined.TaskAlt, checks, lesson.checks.size))
                    add(LessonPage("Abschluss", Icons.Outlined.Insights, finish))
                } else {
                    add(LessonPage("Prüfen", Icons.Outlined.TaskAlt, @Composable { if (lesson.checks.isNotEmpty()) checks(); finish() },
                        lesson.checks.size))
                }
            }
            androidx.compose.runtime.key(key) { LessonPager(pages, focus, next?.let { n -> "Weiter: ${n.id}" to { openLesson(n.id) } }) }
        }
    }
}

private class LessonPage(val title: String, val icon: ImageVector, val content: @Composable () -> Unit, val badge: Int = 0)

/** Back arrow and the lesson title in two lines (number and block above), instead of a large header. */
@Composable
private fun LessonTopBar(course: Course, lesson: Lesson, onBack: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().background(p.bg).statusBarsPadding().height(64.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconAction(Icons.AutoMirrored.Filled.ArrowBack, "Zurück", onBack)
        Column(Modifier.weight(1f).padding(start = 4.dp, end = 12.dp)) {
            Text("${lesson.id} · ${course.blockName(lesson.block)}", style = Type.small, color = p.muted,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(lesson.title, style = Type.body.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold), color = p.ink,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * The lesson as pages to swipe through: tabs with a sliding indicator (or, in focus mode, a progress bar) on top,
 * the page's main way on at the bottom. All pages stay composed, so revealed steps and check results survive switching.
 */
@Composable
private fun ColumnScope.LessonPager(pages: List<LessonPage>, focus: Boolean, nextLesson: Pair<String, () -> Unit>?) {
    val p = LocalPalette.current
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val current = pager.currentPage
    val go: (Int) -> Unit = { i -> scope.launch { pager.animateScrollToPage(i) } }
    if (!focus) {
        LessonTabs(pages, current, pager.currentPageOffsetFraction, go)
    } else {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                pages.indices.forEach { i ->
                    Box(Modifier.weight(1f).height(6.dp).clip(Pill).background(if (i <= current) p.accent else p.line))
                }
            }
            Text("${current + 1}/${pages.size} · ${pages[current].title}", style = Type.small, color = p.muted)
        }
    }
    HorizontalPager(
        pager, Modifier.fillMaxWidth().weight(1f), beyondViewportPageCount = pages.size,
        verticalAlignment = Alignment.Top,
    ) { i -> PageColumn(rememberScrollState(), bottomGap = false) { pages[i].content() } }
    Row(
        Modifier.fillMaxWidth().softShadow(14.dp, (-4).dp, if (p.dark) 0.3f else 0.06f, 0.dp).background(p.surface)
            .padding(horizontal = 16.dp, vertical = 10.dp).navigationBarsPadding(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (focus && current > 0) SecondaryButton("Zurück", { go(current - 1) }, Modifier.weight(1f))
        when {
            current < pages.size - 1 -> SecondaryButton("Weiter: ${pages[current + 1].title}", { go(current + 1) }, Modifier.weight(2f))
            nextLesson != null -> SecondaryButton(nextLesson.first, nextLesson.second, Modifier.weight(2f))
        }
    }
}

/** Material 3 primary tabs: icon and label, a rounded indicator that follows the swipe. */
@Composable
private fun LessonTabs(pages: List<LessonPage>, current: Int, offset: Float, onSelect: (Int) -> Unit) {
    val p = LocalPalette.current
    BoxWithConstraints(Modifier.fillMaxWidth().background(p.bg)) {
        val tab = maxWidth / pages.size
        Row(Modifier.fillMaxWidth()) {
            pages.forEachIndexed { i, page ->
                val on = i == current
                Column(
                    Modifier.weight(1f).height(56.dp).clickable { onSelect(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(page.icon, null, tint = if (on) p.accent else p.muted, modifier = Modifier.size(20.dp))
                        if (page.badge > 0) Text(
                            "${page.badge}", style = Type.label.copy(fontSize = 10.sp), color = p.onAccent,
                            modifier = Modifier.padding(start = 3.dp).clip(Pill).background(p.accent).padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                    Text(page.title, style = Type.small.copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium),
                        color = if (on) p.accent else p.muted)
                }
            }
        }
        val x = tab * (current + offset) + tab / 2 - 24.dp
        Box(Modifier.align(Alignment.BottomStart).offset(x = x).width(48.dp).height(3.dp)
            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)).background(p.accent))
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(1.dp).background(p.line))
    }
}

@Composable
private fun PageColumn(scroll: androidx.compose.foundation.ScrollState, bottomGap: Boolean = true, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        content()
        if (bottomGap) Spacer(Modifier.navigationBarsPadding())
    }
}

/** Header card: subject, time, exams, title and the learning goal. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonHero(course: Course, lesson: Lesson, prog: Progress, openLesson: (String) -> Unit, withTitle: Boolean = true) {
    val p = LocalPalette.current
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Chip(course.name, p.container, p.ink)
            Chip("${lesson.minutes} min", p.container, p.muted)
            lesson.exams.forEach { Chip(it, p.container, p.muted) }
        }
        if (withTitle) Text(lesson.title, style = Type.title.copy(fontWeight = FontWeight.Medium), color = p.ink)
        val now = remember(prog) { System.currentTimeMillis() }
        lessonStatus(prog, now)?.let { Text(it, style = Type.small, color = p.muted) }
        if (lesson.ziel.isNotEmpty()) Row(
            Modifier.fillMaxWidth().layer(2, 16.dp).padding(14.dp),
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
        Icon(icon, null, tint = p.muted, modifier = Modifier.size(20.dp))
        Text(text, style = Type.section, color = p.ink, modifier = Modifier.padding(start = 8.dp))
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
                Modifier.fillMaxWidth().layer(1).clickable { open = !open }.padding(16.dp),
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

/**
 * A solution written with "### step title" headings as steps (title, content); null without headings.
 * Text before the first heading becomes an untitled first step.
 */
internal fun headingSteps(nodes: List<Node>): List<Pair<String, List<Node>>>? {
    if (nodes.none { it is Node.Heading }) return null
    val out = ArrayList<Pair<String, List<Node>>>()
    var title = ""
    var body = ArrayList<Node>()
    nodes.forEach { n ->
        if (n is Node.Heading) {
            if (body.isNotEmpty() || title.isNotEmpty()) out.add(title to body)
            title = n.text
            body = ArrayList()
        } else body.add(n)
    }
    out.add(title to body)
    return out
}

/** Number of steps of a solution: every heading section, or else every list item and every other block. */
internal fun solutionSteps(nodes: List<Node>): Int =
    headingSteps(nodes)?.size ?: nodes.sumOf { if (it is Node.ListBlock) it.items.size else 1 }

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
    // The answer as it was when "Abgleichen" was pressed. Feedback is computed from this snapshot only, so typing
    // afterwards never grades the answer live (no spoilers while thinking).
    var compared by rememberSaveable(key) { mutableStateOf(if (prog.revealed) prog.answer else "") }
    val stale = prog.revealed && answer.text.trimEnd() != compared.trimEnd()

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
                    compared = answer.text
                    state.progress.noteWork(key)
                    state.progress.update(key) { it.copy(revealed = true) }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (prog.revealed && stale && (code || mode == InputMode.TYPE)) {
        Column(
            Modifier.fillMaxWidth().layer(1).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Antwort geändert", style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = p.ink)
            Text("Abgleich ausgeblendet, bis du fertig bist.", style = Type.small, color = p.muted)
            PrimaryButton("Erneut abgleichen", { compared = answer.text; state.progress.noteWork(key) }, Modifier.fillMaxWidth())
        }
        return
    }
    if (prog.revealed) {
        val hide = { state.progress.update(key) { it.copy(revealed = false) } }
        val grouped = remember(lesson.loesung) { headingSteps(lesson.loesung) }
        Column(
            Modifier.fillMaxWidth().layer(1).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader(Icons.Outlined.Lightbulb,
                    if (stepwise && grouped == null) "Lösung · Schritt ${steps.coerceAtMost(total)}/$total" else "Lösung", Modifier.weight(1f))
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
                CompareView(compared, lesson.solutionCode, course.lang)
            } else {
                if (!code && compared.isNotBlank() && mode == InputMode.TYPE) {
                    Text("Deine Antwort", style = Type.section, color = p.muted)
                    Text(compared, style = Type.body, color = p.ink,
                        modifier = Modifier.fillMaxWidth().background(p.surface, Corner).padding(12.dp))
                    Text("Musterlösung", style = Type.section, color = p.muted)
                }
                if (grouped != null) {
                    StepDeck(course, key, grouped) { state.open(Screen.Lesson(course.id, it)) }
                } else {
                    val shown = if (stepwise) firstSteps(lesson.loesung, steps) else lesson.loesung
                    Nodes(shown, { state.open(Screen.Lesson(course.id, it)) }, lang = course.lang, math = course.math)
                }
                if (grouped == null && stepwise && steps < total) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton("Nächster Schritt", { steps++ }, Modifier.weight(1f))
                    SecondaryButton("Alles", { steps = total }, Modifier.weight(0.6f))
                }
            }
        }
    }
}

/**
 * Solution steps as a deck: one step at a time, a segmented bar on top (green: had it, red: different), and the
 * self-check below the step moves on to the next one. "Alle" shows every step as a list instead.
 */
@Composable
private fun StepDeck(course: Course, key: String, steps: List<Pair<String, List<Node>>>, onLesson: (String) -> Unit) {
    val p = LocalPalette.current
    val n = steps.size
    var cur by rememberSaveable(key) { mutableIntStateOf(0) }
    var seen by rememberSaveable(key) { mutableIntStateOf(1) }
    var all by rememberSaveable(key) { mutableStateOf(false) }
    // One character per step: y = had it, n = different, - = not marked yet.
    var marks by rememberSaveable(key) { mutableStateOf("-".repeat(n)) }
    fun mark(i: Int) = marks.getOrElse(i) { '-' }
    fun answer(c: Char) {
        val m = marks.padEnd(n, '-').toCharArray()
        m[cur] = c
        marks = String(m)
        if (cur < n - 1) { cur++; seen = maxOf(seen, cur + 1) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (0 until n).forEach { i ->
                val c = when {
                    mark(i) == 'y' -> p.ok
                    mark(i) == 'n' -> p.bad
                    i == cur && !all -> p.accent
                    i < seen -> p.accent.copy(alpha = 0.4f)
                    else -> p.line
                }
                Box(Modifier.weight(1f).height(8.dp).clip(Pill).background(c)
                    .clickable(enabled = i < seen) { cur = i; all = false })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (all) "Alle $n Schritte" else "Schritt ${cur + 1} von $n", style = Type.small, color = p.muted, modifier = Modifier.weight(1f))
            Text(
                if (all) "Einzeln" else "Alle", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.accent,
                modifier = Modifier.clip(Pill).clickable { all = !all; if (all) seen = n }.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        if (all) steps.forEachIndexed { i, st -> StepCard(course, i, st, mark(i), onLesson) }
        else {
            StepCard(course, cur, steps[cur], mark(cur), onLesson, front = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (cur > 0) Box(
                    Modifier.size(48.dp).clip(Pill).background(p.secondarySoft).clickable { cur-- },
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Vorheriger Schritt", tint = p.onSecondarySoft) }
                SelfCheckButton("Anders", p.bad, mark(cur) == 'n', Modifier.weight(1f)) { answer('n') }
                SelfCheckButton("Hatte ich auch", p.ok, mark(cur) == 'y', Modifier.weight(1.4f)) { answer('y') }
            }
        }
        val marked = (0 until n).count { mark(it) != '-' }
        if (marked == n || (all && marked > 0)) {
            val right = (0 until n).count { mark(it) == 'y' }
            Text(
                "Selbstkontrolle: $right von $n Schritten selbst gehabt",
                style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = if (right == n) p.ok else p.ink,
                modifier = Modifier.fillMaxWidth().clip(Corner).background((if (right == n) p.ok else p.accent).copy(alpha = 0.1f)).padding(12.dp),
            )
        }
    }
}

@Composable
private fun StepCard(course: Course, i: Int, step: Pair<String, List<Node>>, mark: Char, onLesson: (String) -> Unit,
                     front: Boolean = false) {
    val p = LocalPalette.current
    val tone = when (mark) { 'y' -> p.ok; 'n' -> p.bad; else -> p.accent }
    Column(
        Modifier.fillMaxWidth().padding(vertical = if (front) 4.dp else 0.dp)
            .then(if (front) Modifier.focusLayer(tone, 16.dp) else Modifier.layer(2, 16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(28.dp).background(tone, Pill), contentAlignment = Alignment.Center) {
                Text("${i + 1}", style = Type.label, color = p.surface)
            }
            Text(inlineText(step.first.ifEmpty { "Vorbemerkung" }, p, course.math, onLesson),
                style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = p.ink,
                modifier = Modifier.weight(1f).padding(start = 10.dp))
        }
        Nodes(step.second, onLesson, lang = course.lang, math = course.math)
    }
}

@Composable
private fun SelfCheckButton(text: String, tone: Color, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier.height(48.dp).clip(Pill).background(tone.copy(alpha = if (on) 0.28f else if (p.dark) 0.16f else 0.11f))
            .then(if (on) Modifier.border(2.dp, tone, Pill) else Modifier).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = tone) }
}

/**
 * Opens the Claude app (or the share sheet) with task, model solution and the own answer, so the approach can be
 * explained by voice and checked step by step.
 */
@Composable
private fun DiscussButton(course: Course, lesson: Lesson, answer: String) {
    val p = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    Row(
        Modifier.fillMaxWidth().layer(1).clickable {
            val text = Discuss.prompt(course, lesson, answer)
            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, text)
            }
            try {
                context.startActivity(android.content.Intent(send).setPackage("com.anthropic.claude"))
            } catch (e: android.content.ActivityNotFoundException) {
                context.startActivity(android.content.Intent.createChooser(send, "Mit Claude besprechen"))
            }
        }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(Pill).background(p.container), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.RecordVoiceOver, null, tint = p.ink, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text("Mit Claude besprechen", style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = p.ink)
            Text("Ansatz einsprechen, Feedback Schritt für Schritt", style = Type.small, color = p.muted)
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = p.muted, modifier = Modifier.size(20.dp))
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
                Modifier.weight(1f).layer(1)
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
