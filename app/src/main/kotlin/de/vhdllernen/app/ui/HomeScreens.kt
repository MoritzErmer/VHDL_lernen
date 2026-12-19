package de.vhdllernen.app.ui

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.vhdllernen.app.AppState
import de.vhdllernen.app.Screen
import de.vhdllernen.app.UpdateStatus
import de.vhdllernen.app.data.ContentRepository
import de.vhdllernen.app.data.Course
import de.vhdllernen.app.data.Lesson
import de.vhdllernen.app.data.Progress
import de.vhdllernen.app.data.Rating
import de.vhdllernen.app.data.AppSettings
import de.vhdllernen.app.logic.Review
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Event
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Tune
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun TopBar(title: String, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit = {}) {
    val p = LocalPalette.current
    Column(Modifier.background(p.bg).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) IconAction(Icons.AutoMirrored.Filled.ArrowBack, "Zurück", onBack)
            else Spacer(Modifier.width(12.dp))
            Text(
                title, style = Type.topBar, color = p.ink,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            actions()
        }
    }
}

@Composable
fun IconAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(48.dp).clip(Pill).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = LocalPalette.current.muted)
    }
}

/** Shows the result of a content check and a hint when a newer APK exists. */
@Composable
fun UpdateBanner(state: AppState) {
    val p = LocalPalette.current
    val uri = LocalUriHandler.current
    val status = state.update
    if (status is UpdateStatus.Done || status is UpdateStatus.Error) {
        val error = status is UpdateStatus.Error
        Row(
            Modifier.fillMaxWidth().background(if (error) p.bad.copy(alpha = 0.14f) else p.secondarySoft, CardShape)
                .clickable { state.dismissUpdateMessage() }.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (status is UpdateStatus.Done) status.message else (status as UpdateStatus.Error).message,
                style = Type.small, color = if (error) p.bad else p.onSecondarySoft, modifier = Modifier.weight(1f),
            )
            Text("OK", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.accent)
        }
    }
    if (state.appUpdateAvailable) {
        Row(
            Modifier.fillMaxWidth().layer(1)
                .clickable { uri.openUri(state.content.app?.url ?: ContentRepository.RELEASES_URL) }.padding(14.dp),
        ) {
            Text(
                "Neue App-Version ${state.content.app?.versionName ?: ""} verfügbar · auf GitHub laden",
                style = Type.small.copy(fontWeight = FontWeight.Medium), color = p.ink,
            )
        }
    }
}

/** Progress of a course as a bit vector of std_logic cells. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressVector(course: Course, progress: Map<String, Progress>, cell: Int = 12) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        course.lessons.forEach { l ->
            val pr = progress[course.key(l.id)]
            RatingCell(pr?.rating ?: Rating.U, size = cell, worked = pr?.worked == true)
        }
    }
}

/** Days until the exam of a course and a suggested pace, or null if no date is set. */
fun examCountdown(settings: AppSettings, course: Course, progress: Map<String, Progress>, today: LocalDate): String? {
    val day = settings.examDates[course.id] ?: return null
    val days = ChronoUnit.DAYS.between(today, LocalDate.ofEpochDay(day))
    val open = course.lessons.count { progress[course.key(it.id)]?.worked != true }
    return when {
        days < 0 -> null
        days == 0L -> "Heute ist die Klausur. Viel Erfolg!"
        else -> {
            val pace = if (open == 0) "alles bearbeitet, jetzt wiederholen"
            else "etwa ${(open + days - 1) / days} neue Häppchen pro Tag"
            "Klausur in $days ${if (days == 1L) "Tag" else "Tagen"} · $pace"
        }
    }
}

@Composable
fun CoursesScreen(state: AppState, progress: Map<String, Progress>) {
    val p = LocalPalette.current
    val days by state.progress.days.collectAsState()
    val now = remember { System.currentTimeMillis() }
    val streak = Review.streak(days, now)
    val today = days[Review.day(now)] ?: 0
    Column(Modifier.fillMaxSize()) {
        TopBar("Lern-Häppchen", onBack = null) {
            IconAction(Icons.Outlined.Settings, "Einstellungen") { state.open(Screen.Info) }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text("5-Minuten-Häppchen · Kurzfragen · Altklausuren", style = Type.body, color = p.muted)
            }
            if (streak > 0 || today > 0) item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.LocalFireDepartment, null, tint = p.accent, modifier = Modifier.size(22.dp))
                    Text(
                        (if (streak > 0) "$streak ${if (streak == 1) "Lerntag" else "Lerntage"} in Folge" else "Heute gestartet") +
                            (if (today > 0) " · heute $today ${if (today == 1) "Schritt" else "Schritte"}" else " · heute noch nichts"),
                        style = Type.small.copy(fontWeight = FontWeight.Medium), color = p.ink,
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }
            }
            item { UpdateBanner(state) }
            items(state.content.courses, key = { it.id }) { course ->
                CourseTheme(course.id) { CourseCard(state, course, progress, now) }
            }
        }
    }
}

private fun courseIcon(id: String): ImageVector = when (id) {
    "ra" -> Icons.Outlined.Memory
    "rt" -> Icons.Outlined.Tune
    else -> Icons.Outlined.Code
}

/** Progress of a course as one bar: sitzt, unsicher, nochmal, bearbeitet, offen. */
@Composable
fun ProgressBar(course: Course, progress: Map<String, Progress>, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val n = course.lessons.size.coerceAtLeast(1)
    val prs = course.lessons.map { progress[course.key(it.id)] }
    val parts = listOf(
        p.ok to prs.count { it?.rating == Rating.ONE },
        p.warn to prs.count { it?.rating == Rating.X },
        p.bad to prs.count { it?.rating == Rating.ZERO },
        p.accent to prs.count { it != null && it.worked && it.rating == Rating.U },
    )
    Row(modifier.fillMaxWidth().height(8.dp).clip(Pill).background(p.container)) {
        parts.forEach { (c, k) -> if (k > 0) Box(Modifier.weight(k.toFloat() / n).height(8.dp).background(c)) }
        val rest = n - parts.sumOf { it.second }
        if (rest > 0) Spacer(Modifier.weight(rest.toFloat() / n))
    }
}

@Composable
private fun CourseCard(state: AppState, course: Course, progress: Map<String, Progress>, now: Long) {
    val p = LocalPalette.current
    val worked = course.lessons.count { progress[course.key(it.id)]?.worked == true }
    val due = Review.dueLessons(course, progress, now).size
    val next = Review.nextLesson(course, progress, now)
    val countdown = examCountdown(state.settings, course, progress, Review.date(now))
    Column(
        Modifier.fillMaxWidth().layer(1)
            .clickable { state.open(Screen.Home(course.id)) }.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(p.container), contentAlignment = Alignment.Center) {
                Icon(courseIcon(course.id), null, tint = p.ink, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(course.name, style = Type.topBar.copy(fontWeight = FontWeight.Medium), color = p.ink,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(course.exam, style = Type.small, color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ProgressBar(course, progress)
            Row {
                Text("$worked von ${course.lessons.size} bearbeitet", style = Type.small, color = p.ink, modifier = Modifier.weight(1f))
                if (due > 0) Text("$due fällig", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.ink)
            }
        }
        if (countdown != null) Text(countdown, style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.ink)
        if (next != null) {
            Row(
                Modifier.fillMaxWidth().clip(Pill).background(p.accent)
                    .clickable { state.open(Screen.Home(course.id)); state.open(Screen.Lesson(course.id, next.id)) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.PlayArrow, null, tint = p.onAccent, modifier = Modifier.size(18.dp))
                Text(
                    "${next.id} · ${next.title}", style = Type.small.copy(fontWeight = FontWeight.SemiBold),
                    color = p.onAccent, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

/** Which lessons the list shows. */
enum class LessonFilter(val label: String) {
    ALL("Alle"), OPEN("Offen"), WORKED("Bearbeitet"), WEAK("Unsicher/Nochmal"), DUE("Fällig");

    fun matches(pr: Progress?, now: Long): Boolean = when (this) {
        ALL -> true
        OPEN -> pr?.worked != true
        WORKED -> pr?.worked == true
        WEAK -> pr?.rating == Rating.X || pr?.rating == Rating.ZERO
        DUE -> Review.isDue(pr, now)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(state: AppState, courseId: String, progress: Map<String, Progress>) {
    val course = state.content.course(courseId) ?: return
    val p = LocalPalette.current
    val cards by state.progress.cards.collectAsState()
    val now = remember(progress) { System.currentTimeMillis() }
    fun pr(l: Lesson) = progress[course.key(l.id)]
    val next = Review.nextLesson(course, progress, now)
    val due = Review.dueLessons(course, progress, now)
    val allCards = course.cards
    val cardsDue = allCards.count { c -> cards[course.key(c.id)]?.let { it.due <= now || !it.lastKnown } == true }
    val cardsNew = allCards.count { cards[course.key(it.id)]?.seen != true }
    val countdown = examCountdown(state.settings, course, progress, Review.date(now))
    var filter by androidx.compose.runtime.saveable.rememberSaveable(courseId) { androidx.compose.runtime.mutableStateOf(LessonFilter.ALL) }
    Column(Modifier.fillMaxSize()) {
        TopBar(course.name, onBack = { state.back() }) {
            IconAction(Icons.Outlined.Search, "Suchen") { state.open(Screen.Search(course.id)) }
            IconAction(Icons.Outlined.IosShare, "Export für den Chat") { state.open(Screen.Export(course.id)) }
            IconAction(Icons.Outlined.Settings, "Einstellungen") { state.open(Screen.Info) }
        }
        var tab by androidx.compose.runtime.saveable.rememberSaveable(courseId) { androidx.compose.runtime.mutableIntStateOf(0) }
        var openExam by androidx.compose.runtime.saveable.rememberSaveable(courseId) { androidx.compose.runtime.mutableStateOf("") }
        if (course.catalog.isNotEmpty()) TabStrip(
            listOf("Häppchen" to Icons.Outlined.School, "Altklausuren (${course.catalog.size})" to Icons.Outlined.Event), tab,
        ) { tab = it }
        if (tab == 1 && course.catalog.isNotEmpty()) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { examCatalog(state, course, progress, openExam) { openExam = it } }
            return@Column
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { UpdateBanner(state) }
            if (countdown != null) item {
                Row(
                    Modifier.fillMaxWidth().layer(1).clickable { state.open(Screen.Info) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Event, null, tint = p.muted, modifier = Modifier.size(20.dp))
                    Text(countdown, style = Type.small.copy(fontWeight = FontWeight.Medium), color = p.ink,
                        modifier = Modifier.padding(start = 10.dp))
                }
            }
            if (next != null) item {
                val worked = pr(next)?.worked == true
                // The single accent surface of the screen: what to do next.
                Column(
                    Modifier.fillMaxWidth().solidLayer(p.accent)
                        .clickable { state.open(Screen.Lesson(course.id, next.id)) }.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        if (!worked) "Weiter mit" else "Wiederholen",
                        style = Type.section, color = p.onAccent.copy(alpha = 0.8f),
                    )
                    Text("${next.id} · ${next.title}", style = Type.body.copy(fontWeight = FontWeight.SemiBold, fontSize = 18.sp), color = p.onAccent)
                    Text("${next.minutes} min · ${course.blockName(next.block)}", style = Type.small, color = p.onAccent.copy(alpha = 0.8f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(
                        Icons.Outlined.Style, "Kurzfragen",
                        when {
                            allCards.isEmpty() -> "noch keine"
                            cardsDue > 0 -> "$cardsDue fällig"
                            cardsNew > 0 -> "$cardsNew neu"
                            else -> "alle gelernt"
                        },
                        Modifier.weight(1f),
                    ) { state.open(Screen.Quiz(course.id)) }
                    ActionTile(Icons.Outlined.School, "Altklausuren",
                        "${maxOf(course.catalog.size, course.exams.size)} Klausuren", Modifier.weight(1f)) {
                        if (course.catalog.isNotEmpty()) tab = 1 else state.open(Screen.Exams(course.id))
                    }
                }
            }
            item { Summary(course, progress) }
            if (due.isNotEmpty()) item(key = "due") {
                // What to repeat today floats in front of the list, tinted in the "unsure" colour.
                Column(Modifier.fillMaxWidth().padding(top = 6.dp).focusLayer(p.warn).padding(vertical = 8.dp)) {
                    Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Event, null, tint = p.warn, modifier = Modifier.size(18.dp))
                        Text("Heute wiederholen · ${due.size}", style = Type.section, color = p.ink, modifier = Modifier.padding(start = 8.dp))
                    }
                    due.take(5).forEach { l -> LessonRow(l, pr(l), now, Modifier.padding(horizontal = 8.dp)) { state.open(Screen.Lesson(course.id, l.id)) } }
                    if (due.size > 5) Text(
                        "alle ${due.size} fälligen zeigen", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.accent,
                        modifier = Modifier.padding(start = 8.dp).clip(Pill).clickable { filter = LessonFilter.DUE }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
            item { SectionLabel("Alle Häppchen", Modifier.padding(top = 8.dp)) }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LessonFilter.entries.toList()) { f -> FilterChip(f.label, filter == f) { filter = f } }
                }
            }
            course.blocks.forEach { block ->
                val key = "${course.id}:${block.id}"
                val lessons = course.lessons.filter { it.block == block.id }
                val shown = lessons.filter { filter.matches(pr(it), now) }
                if (shown.isEmpty()) return@forEach
                val open = filter != LessonFilter.ALL || key in state.settings.openBlocks
                // An open block is one card: its header with its lessons below, so it is clear what belongs together.
                item(key = "b$key") {
                    Column(Modifier.fillMaxWidth().layer(1)) {
                        BlockHeader(block.id, block.name, lessons.count { pr(it)?.worked == true }, lessons.size, open) {
                            if (filter == LessonFilter.ALL)
                                state.changeSettings { s -> s.copy(openBlocks = if (open) s.openBlocks - key else s.openBlocks + key) }
                        }
                        if (open) {
                            Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(p.line))
                            Column(Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                                shown.forEach { l -> LessonRow(l, pr(l), now) { state.open(Screen.Lesson(course.id, l.id)) } }
                            }
                        }
                    }
                }
            }
            if (filter != LessonFilter.ALL && course.lessons.none { filter.matches(pr(it), now) }) item {
                Text("Keine Häppchen in dieser Auswahl.", style = Type.small, color = p.muted, modifier = Modifier.padding(8.dp))
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun ActionTile(icon: ImageVector, title: String, sub: String, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Row(
        modifier.layer(1).clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = p.ink, modifier = Modifier.size(24.dp))
        Column(Modifier.padding(start = 10.dp)) {
            Text(title, style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = p.onSecondarySoft, maxLines = 1)
            Text(sub, style = Type.small, color = p.onSecondarySoft.copy(alpha = 0.8f), maxLines = 1)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Summary(course: Course, progress: Map<String, Progress>) {
    val p = LocalPalette.current
    val counts = Rating.entries.associateWith { r -> course.lessons.count { (progress[course.key(it.id)]?.rating ?: Rating.U) == r } }
    val started = course.lessons.count { progress[course.key(it.id)]?.let { it.worked && it.rating == Rating.U } == true }
    Column(
        Modifier.fillMaxWidth().layer(1).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProgressVector(course, progress)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(Rating.ONE, Rating.X, Rating.ZERO).forEach { r ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    RatingCell(r, size = 16)
                    Text("${counts[r]} ${r.label}", style = Type.small, color = p.ink)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                RatingCell(Rating.U, size = 16, worked = true)
                Text("$started bearbeitet", style = Type.small, color = p.ink)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                RatingCell(Rating.U, size = 16)
                Text("${counts.getValue(Rating.U) - started} offen", style = Type.small, color = p.ink)
            }
        }
    }
}

@Composable
private fun BlockHeader(id: String, name: String, done: Int, total: Int, open: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).background(p.container, Pill), contentAlignment = Alignment.Center) {
            Text(id, style = Type.label.copy(fontWeight = FontWeight.Bold, fontSize = Type.body.fontSize), color = p.ink)
        }
        Text(name, style = Type.body.copy(fontWeight = FontWeight.Medium), color = p.ink, modifier = Modifier.weight(1f).padding(start = 12.dp))
        Text("$done/$total", style = Type.label, color = p.muted, modifier = Modifier.padding(end = 6.dp))
        Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = p.muted)
    }
}

/** "heute", "gestern", "vor 3 Tagen" or a date. */
fun ago(t: Long, now: Long): String {
    val d = ChronoUnit.DAYS.between(Review.date(t), Review.date(now))
    return when {
        d <= 0L -> "heute"
        d == 1L -> "gestern"
        d < 14 -> "vor $d Tagen"
        else -> Review.date(t).let { "%02d.%02d.".format(it.dayOfMonth, it.monthValue) }
    }
}

/** Status line under a lesson title: when it was worked on and when it comes back. */
fun lessonStatus(pr: Progress?, now: Long): String? {
    if (pr == null || !pr.worked) return null
    val parts = mutableListOf("bearbeitet ${ago(pr.updated, now)}")
    when {
        pr.rating == Rating.U -> parts += "noch nicht bewertet"
        Review.isDue(pr, now) -> parts += "wiederholen fällig"
        else -> {
            val d = ChronoUnit.DAYS.between(Review.date(now), Review.date(Review.dueAt(pr)))
            parts += if (d <= 1) "wiederholen morgen" else "wiederholen in $d Tagen"
        }
    }
    return parts.joinToString(" · ")
}

@Composable
fun LessonRow(l: Lesson, pr: Progress?, now: Long, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    val status = lessonStatus(pr, now)
    Row(
        modifier.fillMaxWidth().clip(Corner).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RatingCell(pr?.rating ?: Rating.U, size = 20, worked = pr?.worked == true)
        Text(l.id, style = Type.label, color = p.muted, modifier = Modifier.padding(start = 12.dp).width(34.dp))
        Column(Modifier.weight(1f)) {
            Text(l.title, style = Type.body, color = p.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (status != null) Text(status, style = Type.small, color = if (Review.isDue(pr, now)) p.ink else p.muted, maxLines = 1)
            else if (l.cards.isNotEmpty() || l.exams.isNotEmpty()) Text(
                listOfNotNull(
                    l.cards.size.takeIf { it > 0 }?.let { "$it Kurzfragen" },
                    l.exams.takeIf { it.isNotEmpty() }?.joinToString(", ", prefix = "Klausur "),
                ).joinToString(" · "),
                style = Type.small, color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Text("${l.minutes}′", style = Type.label, color = p.muted, modifier = Modifier.padding(start = 8.dp))
    }
}
