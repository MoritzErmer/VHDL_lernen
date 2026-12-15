package de.vhdllernen.app.logic

import de.vhdllernen.app.data.Course
import de.vhdllernen.app.data.Lesson
import de.vhdllernen.app.data.Node

data class SearchHit(val lesson: Lesson, val snippet: String, val score: Int)

/** Full-text search over titles, explanations, tasks and flash cards of one course. */
object Search {
    fun text(nodes: List<Node>): String = nodes.joinToString("\n") { n ->
        when (n) {
            is Node.Paragraph -> n.text
            is Node.Code -> n.code
            is Node.ListBlock -> n.items.joinToString("\n")
            is Node.Table -> n.rows.joinToString("\n") { it.joinToString(" ") }
            is Node.Diagram -> n.alt
            is Node.Heading -> n.text
            is Node.Math -> MathParser.plain(MathParser.parse(n.tex.replace("\\\\", " ").replace("&", " ")))
        }
    }

    private fun plain(s: String) = s.replace(Regex("[*`$]"), "").replace(Regex("\\[([^]]+)]\\([^)]*\\)"), "$1")

    fun run(course: Course, query: String, limit: Int = 60): List<SearchHit> {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.length >= 2 }
        if (words.isEmpty()) return emptyList()
        return course.lessons.mapNotNull { l ->
            val title = "${l.id} ${l.title}".lowercase()
            val parts = listOf(
                text(l.ziel) + "\n" + text(l.erklaerung),
                text(l.aufgabe),
                l.cards.joinToString("\n") { it.q },
                text(l.klausur),
            )
            val body = parts.joinToString("\n").lowercase()
            if (!words.all { it in title || it in body }) return@mapNotNull null
            val score = words.sumOf { w -> (if (w in title) 10 else 0) + Regex(Regex.escape(w)).findAll(body).count().coerceAtMost(5) }
            val first = words.first { it !in title || it in body }
            SearchHit(l, snippet(parts.joinToString("\n"), first), score)
        }.sortedByDescending { it.score }.take(limit)
    }

    /** About 90 characters of text around the first match, on one line. */
    fun snippet(body: String, word: String): String {
        val flat = plain(body).replace(Regex("\\s+"), " ")
        val i = flat.lowercase().indexOf(word)
        if (i < 0) return flat.take(90).trim()
        val start = (i - 35).coerceAtLeast(0)
        val end = (i + word.length + 55).coerceAtMost(flat.length)
        return (if (start > 0) "…" else "") + flat.substring(start, end).trim() + (if (end < flat.length) "…" else "")
    }
}
