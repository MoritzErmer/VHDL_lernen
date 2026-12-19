package de.vhdllernen.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.vhdllernen.app.AppState
import de.vhdllernen.app.Screen
import de.vhdllernen.app.data.Card
import de.vhdllernen.app.data.Course
import de.vhdllernen.app.data.Progress
import de.vhdllernen.app.data.Rating
import de.vhdllernen.app.logic.Review
import de.vhdllernen.app.logic.Search

/** "F24" -> "Frühjahr 2024". */
fun examName(code: String): String =
    (if (code.startsWith("H")) "Herbst 20" else "Frühjahr 20") + code.drop(1)

/** Opens the Claude app (or the share sheet) with a prepared text. */
fun shareToClaude(context: android.content.Context, text: String) {
    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(android.content.Intent.EXTRA_TEXT, text)
    }
    try {
        context.startActivity(android.content.Intent(send).setPackage("com.anthropic.claude"))
    } catch (e: android.content.ActivityNotFoundException) {
        context.startActivity(android.content.Intent.createChooser(send, "Mit Claude üben"))
    }
}

/**
 * All old exams of a subject with every task (own words), its status (sitzt / unsicher / nochmal), the lessons that
 * train it and a way to practise it with Claude. Shown as the "Altklausuren" tab of a subject.
 */
@OptIn(ExperimentalLayoutApi::class)
fun androidx.compose.foundation.lazy.LazyListScope.examCatalog(
    state: AppState, course: Course, progress: Map<String, Progress>, open: String, setOpen: (String) -> Unit,
) {
    val tasks = course.catalog.flatMap { it.tasks }
    item(key = "kat-head") {
        val p = LocalPalette.current
        val sits = tasks.count { progress[course.key(it.key)]?.rating == Rating.ONE }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${course.catalog.size} Klausuren · ${tasks.size} Aufgaben · $sits sitzen", style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = p.ink)
            Text("Aufgabe aufklappen, auf Papier lösen oder mit Claude üben, dann einstufen.", style = Type.small, color = p.muted)
        }
    }
    course.catalog.forEach { exam ->
        val isOpen = open == exam.code
        item(key = "kat-${exam.code}") {
            val p = LocalPalette.current
            val done = exam.tasks.count { progress[course.key(it.key)]?.rating == Rating.ONE }
            Column(
                Modifier.fillMaxWidth().layer(1).clickable { setOpen(if (isOpen) "" else exam.code) }.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.background(p.container, Pill).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(exam.code, style = Type.label.copy(fontWeight = FontWeight.Bold), color = p.ink)
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(exam.name, style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = p.ink)
                        Text(exam.tasks.joinToString(" · ") { it.title }, style = Type.small, color = p.muted, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                    Text("$done/${exam.tasks.size}", style = Type.label, color = p.muted, modifier = Modifier.padding(horizontal = 8.dp))
                    Icon(if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = p.muted)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    exam.tasks.forEach { t ->
                        val r = progress[course.key(t.key)]?.rating ?: Rating.U
                        Box(Modifier.weight(1f).height(6.dp).clip(Pill).background(if (r == Rating.U) p.container else p.rating(r)))
                    }
                }
            }
        }
        if (isOpen) {
            items(exam.tasks, key = { "kat-${exam.code}-${it.id}" }) { t -> ExamTaskCard(state, course, exam, t, progress) }
            item(key = "kat-${exam.code}-probe") {
                val context = androidx.compose.ui.platform.LocalContext.current
                SecondaryButton("Ganze Klausur als Probeklausur mit Claude", {
                    shareToClaude(context, de.vhdllernen.app.logic.Discuss.mockExamPrompt(course, exam))
                }, Modifier.fillMaxWidth().padding(start = 12.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamTaskCard(state: AppState, course: Course, exam: de.vhdllernen.app.data.OldExam, t: de.vhdllernen.app.data.ExamTask,
                         progress: Map<String, Progress>) {
    val p = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val key = course.key(t.key)
    val rating = progress[key]?.rating ?: Rating.U
    Column(
        Modifier.fillMaxWidth().padding(start = 12.dp).layer(2, 16.dp).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RatingCell(rating, size = 20)
            Text("${t.id.drop(1)}. ${t.title}", style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = p.ink,
                modifier = Modifier.weight(1f).padding(start = 10.dp))
        }
        Nodes(t.body, { state.open(Screen.Lesson(course.id, it)) }, lang = course.lang, math = course.math)
        if (t.lessons.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            t.lessons.forEach { id ->
                val l = course.lesson(id) ?: return@forEach
                val lr = progress[course.key(id)]?.rating ?: Rating.U
                Row(
                    Modifier.clip(Pill).background(p.container).clickable { state.open(Screen.Lesson(course.id, id)) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RatingCell(lr, size = 14, worked = progress[course.key(id)]?.worked == true)
                    val short = if (l.title.length > 20) l.title.take(19).trimEnd() + "…" else l.title
                    Text("${l.id} $short", style = Type.small, color = p.ink, maxLines = 1, modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            PrimaryButton("Mit Claude üben", {
                state.progress.noteWork(key)
                shareToClaude(context, de.vhdllernen.app.logic.Discuss.examPrompt(course, exam, t))
            }, Modifier.weight(1f))
            listOf(Rating.ONE, Rating.X, Rating.ZERO).forEach { r ->
                val on = rating == r
                Box(
                    Modifier.size(44.dp).clip(Pill).background(p.rating(r).copy(alpha = if (on) 0.3f else 0.1f))
                        .clickable { state.progress.rate(key, if (on) Rating.U else r) },
                    contentAlignment = Alignment.Center,
                ) { RatingCell(r, size = 18) }
            }
        }
    }
}

/** Lessons grouped by the exam they come from: practise one old exam at a time. */
@Composable
fun ExamsScreen(state: AppState, courseId: String, progress: Map<String, Progress>) {
    val course = state.content.course(courseId) ?: return
    val p = LocalPalette.current
    if (course.catalog.isNotEmpty()) {
        var open by rememberSaveable(courseId) { mutableStateOf("") }
        Column(Modifier.fillMaxSize()) {
            TopBar("Altklausuren · ${course.name}", onBack = { state.back() })
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { examCatalog(state, course, progress, open) { open = it } }
        }
        return
    }
    val cards by state.progress.cards.collectAsState()
    val now = remember(progress) { System.currentTimeMillis() }
    var open by rememberSaveable(courseId) { mutableStateOf(course.exams.firstOrNull()?.first ?: "") }
    Column(Modifier.fillMaxSize()) {
        TopBar("Altklausuren · ${course.name}", onBack = { state.back() })
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    "Jede Klausur mit den Häppchen und Kurzfragen, die ihre Aufgaben üben. So arbeitest du eine " +
                        "Altklausur Stück für Stück durch und siehst, was noch fehlt.",
                    style = Type.body, color = p.muted,
                )
            }
            if (course.exams.isEmpty()) item { Text("Noch keine Klausurbezüge.", style = Type.small, color = p.muted) }
            course.exams.forEach { (code, lessons) ->
                val examCards = lessons.flatMap { it.cards }.filter { it.src.startsWith(code) }
                val worked = lessons.count { progress[course.key(it.id)]?.worked == true }
                val sits = lessons.count { progress[course.key(it.id)]?.rating == Rating.ONE }
                val known = examCards.count { cards[course.key(it.id)]?.lastKnown == true }
                val isOpen = open == code
                item(key = "e$code") {
                    Column(
                        Modifier.fillMaxWidth().layer(1)
                            .clickable { open = if (isOpen) "" else code }.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.background(p.accent, Pill).padding(horizontal = 10.dp, vertical = 4.dp)) {
                                Text(code, style = Type.label.copy(fontWeight = FontWeight.Bold), color = p.onAccent)
                            }
                            Text(examName(code), style = Type.body.copy(fontWeight = FontWeight.Medium), color = p.ink,
                                modifier = Modifier.weight(1f).padding(start = 12.dp))
                            Icon(if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = p.muted)
                        }
                        Text(
                            "${lessons.size} Häppchen · $worked bearbeitet · $sits sitzen" +
                                (if (examCards.isNotEmpty()) " · Kurzfragen $known/${examCards.size}" else ""),
                            style = Type.small, color = p.muted,
                        )
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(Pill).background(p.container)) {
                            if (lessons.isNotEmpty() && worked > 0) Box(
                                Modifier.fillMaxWidth(worked.toFloat() / lessons.size).height(6.dp).clip(Pill).background(p.accent)
                            )
                        }
                    }
                }
                if (isOpen) {
                    if (examCards.isNotEmpty()) item(key = "q$code") {
                        PrimaryButton("${examCards.size} Kurzfragen aus $code trainieren", {
                            state.open(Screen.Quiz(course.id, "E:$code"))
                        }, Modifier.fillMaxWidth())
                    }
                    items(lessons, key = { "l$code" + it.id }) { l ->
                        LessonRow(l, progress[course.key(l.id)], now) { state.open(Screen.Lesson(course.id, l.id)) }
                    }
                }
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

/** The cards of a training scope, see [Screen.Quiz]. */
fun scopeCards(course: Course, scope: String): List<Card> = when {
    scope.startsWith("B:") -> course.lessons.filter { it.block == scope.drop(2) }.flatMap { it.cards }
    scope.startsWith("E:") -> course.cards.filter { it.src.startsWith(scope.drop(2)) }
    scope.startsWith("L:") -> course.lesson(scope.drop(2))?.cards ?: emptyList()
    else -> course.cards
}

fun scopeName(course: Course, scope: String): String = when {
    scope.startsWith("B:") -> "Block ${scope.drop(2)} · ${course.blockName(scope.drop(2))}"
    scope.startsWith("E:") -> examName(scope.drop(2))
    scope.startsWith("L:") -> "Häppchen ${scope.drop(2)}"
    else -> "alle Blöcke"
}

/**
 * Flash card training: question first, answer on tap, then known / not known. Unknown cards come back at the end
 * of the round; the round ends with a short summary.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(state: AppState, courseId: String, scope: String) {
    val course = state.content.course(courseId) ?: return
    val p = LocalPalette.current
    val cards by state.progress.cards.collectAsState()
    var round by rememberSaveable(courseId, scope) { mutableIntStateOf(0) }
    var includeAll by rememberSaveable(courseId, scope) { mutableStateOf(scope.isNotEmpty()) }
    val all = remember(course, scope) { scopeCards(course, scope) }
    val deck = remember(round, includeAll) {
        val now = System.currentTimeMillis()
        mutableStateListOf<Card>().apply {
            addAll(Review.deck(all, { cards[course.key(it.id)] }, now, size = if (scope.startsWith("L:")) 50 else 15, includeAll = includeAll))
        }
    }
    var index by rememberSaveable(round, includeAll) { mutableIntStateOf(0) }
    var revealed by rememberSaveable(round, includeAll, index) { mutableStateOf(false) }
    var right by rememberSaveable(round, includeAll) { mutableIntStateOf(0) }
    var wrong by rememberSaveable(round, includeAll) { mutableIntStateOf(0) }
    val retried = remember(round, includeAll) { mutableSetOf<String>() }
    val scroll = rememberScrollState()
    LaunchedEffect(index) { scroll.scrollTo(0) }

    Column(Modifier.fillMaxSize()) {
        TopBar("Kurzfragen · ${course.name}", onBack = { state.back() })
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(scopeName(course, scope), style = Type.small, color = p.muted)
            if (scope.isEmpty() && course.blocks.any { b -> course.lessons.any { it.block == b.id && it.cards.isNotEmpty() } }) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    course.blocks.filter { b -> course.lessons.any { it.block == b.id && it.cards.isNotEmpty() } }.forEach { b ->
                        FilterChip(b.id, false) { state.open(Screen.Quiz(course.id, "B:${b.id}")) }
                    }
                }
            }
            when {
                all.isEmpty() -> Text("Hier gibt es noch keine Kurzfragen.", style = Type.body, color = p.muted)
                index >= deck.size -> {
                    val total = right + wrong
                    Column(
                        Modifier.fillMaxWidth().layer(1).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(if (total == 0) "Nichts fällig" else "Runde geschafft", style = Type.title, color = p.ink)
                        Text(
                            if (total == 0) "Alle Kurzfragen hier sitzen gerade. Sie kommen wieder, wenn sie fällig sind."
                            else "$right gewusst, $wrong nicht gewusst. Was du nicht wusstest, kommt in der nächsten Runde zuerst.",
                            style = Type.body, color = p.muted,
                        )
                    }
                    PrimaryButton("Neue Runde", { round++ }, Modifier.fillMaxWidth())
                    if (!includeAll) SecondaryButton("Auch nicht fällige Fragen üben", { includeAll = true; round++ }, Modifier.fillMaxWidth())
                    SecondaryButton("Fertig", { state.back() }, Modifier.fillMaxWidth())
                }
                else -> {
                    val c = deck[index]
                    val lesson = course.lesson(c.lesson)
                    val cp = cards[course.key(c.id)]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1} / ${deck.size}", style = Type.label, color = p.muted, modifier = Modifier.weight(1f))
                        Text("$right ✓  $wrong ✗", style = Type.label, color = p.muted)
                    }
                    Box(Modifier.fillMaxWidth().height(4.dp).clip(Pill).background(p.container)) {
                        Box(Modifier.fillMaxWidth(index.toFloat() / deck.size).height(4.dp).clip(Pill).background(p.accent))
                    }
                    // The question card floats in front of the rest of the deck (the cards still to come peek out below).
                    val left = deck.size - index - 1
                    Box(Modifier.fillMaxWidth().padding(bottom = if (left >= 2) 16.dp else if (left == 1) 8.dp else 0.dp)) {
                        if (left >= 2) Box(Modifier.matchParentSize().offset(y = 16.dp).padding(horizontal = 24.dp).layer(1))
                        if (left >= 1) Box(Modifier.matchParentSize().offset(y = 8.dp).padding(horizontal = 12.dp).layer(1))
                        Column(
                            Modifier.fillMaxWidth().focusLayer().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Chip("${c.lesson} · ${lesson?.title ?: ""}".take(48), p.accentSoft, p.onAccentSoft)
                                if (c.src.isNotEmpty()) Chip(c.src, p.tertiarySoft, p.onTertiarySoft)
                                if (cp?.seen == true && !cp.lastKnown) Chip("letztes Mal falsch", p.bad.copy(alpha = 0.14f), p.bad)
                            }
                            Text(inlineText(c.q, p, course.math) {}, style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = p.ink)
                        }
                    }
                    if (!revealed) {
                        Text("Antworte erst im Kopf oder auf Papier.", style = Type.small, color = p.muted)
                        PrimaryButton("Antwort zeigen", { revealed = true }, Modifier.fillMaxWidth())
                    } else {
                        Column(
                            Modifier.fillMaxWidth().layer(1).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SectionLabel("Antwort")
                            Nodes(c.a, { state.open(Screen.Lesson(course.id, it)) }, lang = course.lang, math = course.math)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SecondaryButton("Nicht gewusst", {
                                state.progress.answerCard(course.key(c.id), false)
                                wrong++
                                if (retried.add(c.id)) deck.add(c)
                                index++
                            }, Modifier.weight(1f))
                            PrimaryButton("Gewusst", {
                                state.progress.answerCard(course.key(c.id), true)
                                right++
                                index++
                            }, Modifier.weight(1f))
                        }
                        if (lesson != null) Text(
                            "Zum Häppchen ${lesson.id}", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.accent,
                            modifier = Modifier.clip(Pill).clickable { state.open(Screen.Lesson(course.id, lesson.id)) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

/** Full-text search over the lessons and cards of a course. */
@Composable
fun SearchScreen(state: AppState, courseId: String, progress: Map<String, Progress>) {
    val course = state.content.course(courseId) ?: return
    val p = LocalPalette.current
    var query by rememberSaveable(courseId) { mutableStateOf("") }
    val hits = remember(query, course) { Search.run(course, query) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    Column(Modifier.fillMaxSize().imePadding()) {
        TopBar("Suchen · ${course.name}", onBack = { state.back() })
        Row(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(Pill).background(p.container)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Search, null, tint = p.muted)
            Box(Modifier.weight(1f).padding(start = 10.dp)) {
                if (query.isEmpty()) Text("z. B. Latch, Forwarding, generate …", style = Type.body, color = p.muted)
                BasicTextField(
                    query, { query = it }, singleLine = true,
                    textStyle = Type.body.copy(color = p.ink), cursorBrush = SolidColor(p.accent),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                )
            }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (query.trim().length >= 2 && hits.isEmpty()) item {
                Text("Nichts gefunden.", style = Type.body, color = p.muted, modifier = Modifier.padding(8.dp))
            }
            items(hits, key = { it.lesson.id }) { h ->
                val pr = progress[course.key(h.lesson.id)]
                Row(
                    Modifier.fillMaxWidth().clip(Corner).clickable { state.open(Screen.Lesson(course.id, h.lesson.id)) }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    RatingCell(pr?.rating ?: Rating.U, size = 20, worked = pr?.worked == true)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("${h.lesson.id} · ${h.lesson.title}", style = Type.body.copy(fontWeight = FontWeight.Medium),
                            color = p.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(h.snippet, style = Type.small, color = p.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}
