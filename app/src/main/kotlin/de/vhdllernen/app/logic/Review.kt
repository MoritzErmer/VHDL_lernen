package de.vhdllernen.app.logic

import de.vhdllernen.app.data.Card
import de.vhdllernen.app.data.CardProgress
import de.vhdllernen.app.data.Course
import de.vhdllernen.app.data.Lesson
import de.vhdllernen.app.data.Progress
import de.vhdllernen.app.data.Rating
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Spaced repetition (Leitner boxes): what sits comes back after 1, 3, 7, 16 and 35 days, what is unsure the next
 * day, and what has to be done again is due at once.
 */
object Review {
    const val DAY = 24 * 60 * 60 * 1000L
    private val intervals = intArrayOf(0, 1, 3, 7, 16, 35)
    var zone: ZoneId = ZoneId.systemDefault()

    fun day(t: Long): String = Instant.ofEpochMilli(t).atZone(zone).toLocalDate().toString()
    fun date(t: Long): LocalDate = Instant.ofEpochMilli(t).atZone(zone).toLocalDate()

    /** Interval in days for a box (1..5). */
    fun interval(box: Int): Int = intervals[box.coerceIn(0, intervals.lastIndex)]

    fun rate(p: Progress, r: Rating, now: Long): Progress = when (r) {
        Rating.U -> p.copy(rating = Rating.U, due = 0)
        Rating.ONE -> {
            // Confirming "sits" again on the same day does not climb more than one box.
            val sameDay = p.rating == Rating.ONE && p.due > 0 && day(p.updated) == day(now)
            val box = if (sameDay) p.box.coerceAtLeast(1) else (p.box + 1).coerceIn(1, intervals.lastIndex)
            p.copy(rating = r, box = box, due = startOfDay(now) + interval(box) * DAY, reviews = p.reviews + 1)
        }
        Rating.X -> p.copy(rating = r, box = 1, due = startOfDay(now) + DAY, reviews = p.reviews + 1)
        Rating.ZERO -> p.copy(rating = r, box = 0, due = now, reviews = p.reviews + 1)
    }

    fun card(c: CardProgress, known: Boolean, now: Long): CardProgress =
        if (known) {
            val box = (c.box + 1).coerceIn(1, intervals.lastIndex)
            c.copy(box = box, due = startOfDay(now) + interval(box) * DAY, right = c.right + 1, last = now, lastKnown = true)
        } else c.copy(box = 0, due = now, wrong = c.wrong + 1, last = now, lastKnown = false)

    private fun startOfDay(t: Long): Long = date(t).atStartOfDay(zone).toInstant().toEpochMilli()

    /** When a rated lesson is due again. Ratings from app versions without scheduling get a due date from the rating. */
    fun dueAt(p: Progress): Long = when {
        p.rating == Rating.U -> Long.MAX_VALUE
        p.due > 0 -> p.due
        p.rating == Rating.ONE -> p.updated + 3 * DAY
        p.rating == Rating.X -> p.updated + DAY
        else -> p.updated
    }

    fun isDue(p: Progress?, now: Long): Boolean = p != null && dueAt(p) <= now

    /** Lessons to repeat now, most urgent first: "again" before "unsure" before "sits", older before newer. */
    fun dueLessons(course: Course, progress: Map<String, Progress>, now: Long): List<Lesson> =
        course.lessons.filter { isDue(progress[course.key(it.id)], now) }
            .sortedWith(compareBy<Lesson> { progress.getValue(course.key(it.id)).rating.ordinal * -1 }
                .thenBy { dueAt(progress.getValue(course.key(it.id))) })

    /** The next lesson to start: the first one not yet worked on, else the most urgent due one. */
    fun nextLesson(course: Course, progress: Map<String, Progress>, now: Long): Lesson? =
        course.lessons.firstOrNull { progress[course.key(it.id)]?.worked != true }
            ?: dueLessons(course, progress, now).firstOrNull()

    fun cardDue(c: CardProgress?, now: Long): Boolean = c == null || !c.seen || c.due <= now

    /**
     * A training round of flash cards: cards answered wrong last time first, then due ones, then new ones in
     * course order. Cards that are not due yet only come when [includeAll] is set.
     */
    fun deck(cards: List<Card>, progress: (Card) -> CardProgress?, now: Long, size: Int = 15, includeAll: Boolean = false): List<Card> {
        val wrong = cards.filter { progress(it)?.let { p -> p.seen && !p.lastKnown } == true }
        val due = cards.filter { c -> progress(c)?.let { it.seen && it.lastKnown && it.due <= now } == true }
            .sortedBy { progress(it)!!.due }
        val fresh = cards.filter { progress(it)?.seen != true }
        val rest = if (includeAll) cards.filter { c -> progress(c)?.let { it.seen && it.lastKnown && it.due > now } == true }
            .sortedBy { progress(it)!!.due } else emptyList()
        return (wrong + due + fresh + rest).distinctBy { it.id }.take(size)
    }

    /** Learning days in a row up to today (or up to yesterday, if nothing was done today yet). */
    fun streak(days: Map<String, Int>, now: Long): Int {
        var d = date(now)
        if ((days[d.toString()] ?: 0) == 0) d = d.minusDays(1)
        var n = 0
        while ((days[d.toString()] ?: 0) > 0) { n++; d = d.minusDays(1) }
        return n
    }
}
