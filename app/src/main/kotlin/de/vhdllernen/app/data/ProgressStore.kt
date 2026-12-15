package de.vhdllernen.app.data

import android.content.Context
import de.vhdllernen.app.logic.Review
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Self assessment, shown as std_logic values: U = open, 1 = sits, X = unsure, 0 = again. */
enum class Rating(val symbol: String, val label: String) {
    U("U", "offen"),
    ONE("1", "sitzt"),
    X("X", "unsicher"),
    ZERO("0", "nochmal");

    companion object {
        fun of(symbol: String?) = entries.firstOrNull { it.symbol == symbol } ?: U
    }
}

data class Progress(
    val answer: String = "",
    val rating: Rating = Rating.U,
    val question: String = "",
    val revealed: Boolean = false,
    val updated: Long = 0,
    /** Spaced repetition: Leitner box 0..5 and the time the lesson is due again (epoch ms, 0 = not scheduled). */
    val box: Int = 0,
    val due: Long = 0,
    /** How often the lesson was rated, and when it was first worked on. */
    val reviews: Int = 0,
    val firstDone: Long = 0,
) {
    val touched: Boolean get() = answer.isNotBlank() || rating != Rating.U || question.isNotBlank()
    /** Worked on: something typed, the solution shown or a rating given. */
    val worked: Boolean get() = touched || revealed
}

/** Learning state of one flash card ("Kurzfrage"). */
data class CardProgress(
    val box: Int = 0,
    val due: Long = 0,
    val right: Int = 0,
    val wrong: Int = 0,
    val last: Long = 0,
    /** Answer of the last attempt: true = known. */
    val lastKnown: Boolean = false,
) {
    val seen: Boolean get() = right + wrong > 0
}

/**
 * The learner's answers, card results and learning days, stored as one JSON file in app storage (included in
 * Android backup).
 */
class ProgressStore(context: Context) {
    private val file = File(context.filesDir, "fortschritt.json")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pendingSave: Job? = null
    private val loaded = load()
    private val _state = MutableStateFlow(loaded.first)
    val state: StateFlow<Map<String, Progress>> = _state
    private val _cards = MutableStateFlow(loaded.second)
    val cards: StateFlow<Map<String, CardProgress>> = _cards
    /** Days with learning activity as "yyyy-MM-dd" plus the number of actions that day. */
    private val _days = MutableStateFlow(loaded.third)
    val days: StateFlow<Map<String, Int>> = _days

    /** Clock, replaceable in tests. */
    var now: () -> Long = System::currentTimeMillis

    fun get(id: String): Progress = _state.value[id] ?: Progress()

    fun update(id: String, change: (Progress) -> Progress) {
        val t = now()
        _state.update { all ->
            val old = all[id] ?: Progress()
            val new = change(old).copy(updated = t)
            all + (id to if (new.worked && new.firstDone == 0L) new.copy(firstDone = t) else new)
        }
        scheduleSave()
    }

    /** Sets (or, with [Rating.U], clears) the self assessment and schedules the next review. */
    fun rate(id: String, rating: Rating) {
        val t = now()
        update(id) { Review.rate(it, rating, t) }
        countActivity(t)
    }

    /** Records whether a flash card was known and schedules it again. */
    fun answerCard(cardId: String, known: Boolean) {
        val t = now()
        _cards.update { all -> all + (cardId to Review.card(all[cardId] ?: CardProgress(), known, t)) }
        countActivity(t)
        scheduleSave()
    }

    /** Marks that the solution was looked at or an answer typed today (counted once per lesson and day). */
    fun noteWork(id: String) {
        val t = now()
        val p = get(id)
        if (Review.day(p.updated) != Review.day(t) || !p.worked) countActivity(t)
    }

    private fun countActivity(t: Long) {
        val d = Review.day(t)
        _days.update { it + (d to (it[d] ?: 0) + 1) }
        scheduleSave()
    }

    /** Starts one lesson from scratch: answer, rating, question and the shown solution are dropped. */
    fun remove(id: String) {
        _state.update { it - id }
        val lesson = id.substringAfter(':')
        val course = id.substringBefore(':')
        _cards.update { all -> all.filterKeys { !(it.startsWith("$course:$lesson.")) } }
        scheduleSave(delayMs = 0)
    }

    /** Starts a whole course from scratch (keys look like "courseId:lessonId"). */
    fun resetCourse(courseId: String) {
        _state.update { all -> all.filterKeys { !it.startsWith("$courseId:") } }
        _cards.update { all -> all.filterKeys { !it.startsWith("$courseId:") } }
        scheduleSave(delayMs = 0)
    }

    fun reset() {
        _state.value = emptyMap()
        _cards.value = emptyMap()
        _days.value = emptyMap()
        scheduleSave(delayMs = 0)
    }

    private fun scheduleSave(delayMs: Long = 600) {
        pendingSave?.cancel()
        pendingSave = scope.launch {
            delay(delayMs)
            save(_state.value, _cards.value, _days.value)
        }
    }

    private fun save(all: Map<String, Progress>, cards: Map<String, CardProgress>, days: Map<String, Int>) {
        val root = JSONObject()
        all.forEach { (id, p) ->
            if (p.worked) root.put(id, JSONObject().apply {
                put("answer", p.answer)
                put("rating", p.rating.symbol)
                put("question", p.question)
                put("revealed", p.revealed)
                put("updated", p.updated)
                put("box", p.box)
                put("due", p.due)
                put("reviews", p.reviews)
                put("firstDone", p.firstDone)
            })
        }
        val c = JSONObject()
        cards.forEach { (id, p) ->
            c.put(id, JSONArray().put(p.box).put(p.due).put(p.right).put(p.wrong).put(p.last).put(if (p.lastKnown) 1 else 0))
        }
        val d = JSONObject()
        days.forEach { (day, n) -> d.put(day, n) }
        val tmp = File(file.parentFile, "fortschritt.json.tmp")
        tmp.writeText(JSONObject().put("v", 2).put("items", root).put("cards", c).put("days", d).toString())
        tmp.renameTo(file)
    }

    private fun load(): Triple<Map<String, Progress>, Map<String, CardProgress>, Map<String, Int>> = runCatching {
        val root = JSONObject(file.readText())
        val items = root.getJSONObject("items")
        val progress = items.keys().asSequence().associateWith { id ->
            val o = items.getJSONObject(id)
            Progress(
                answer = o.optString("answer"),
                rating = Rating.of(o.optString("rating")),
                question = o.optString("question"),
                revealed = o.optBoolean("revealed"),
                updated = o.optLong("updated"),
                box = o.optInt("box"),
                due = o.optLong("due"),
                reviews = o.optInt("reviews"),
                firstDone = o.optLong("firstDone", o.optLong("updated")),
            )
        }
        val cards = root.optJSONObject("cards")?.let { c ->
            c.keys().asSequence().associateWith { id ->
                val a = c.getJSONArray(id)
                CardProgress(a.optInt(0), a.optLong(1), a.optInt(2), a.optInt(3), a.optLong(4), a.optInt(5) == 1)
            }
        } ?: emptyMap()
        val days = root.optJSONObject("days")?.let { d -> d.keys().asSequence().associateWith { d.optInt(it) } } ?: emptyMap()
        Triple(progress, cards, days)
    }.getOrDefault(Triple(emptyMap(), emptyMap(), emptyMap()))
}
