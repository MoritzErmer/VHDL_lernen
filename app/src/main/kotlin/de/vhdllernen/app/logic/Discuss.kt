package de.vhdllernen.app.logic

import de.vhdllernen.app.data.Course
import de.vhdllernen.app.data.Lesson

/** Text handed to the Claude app to talk through one task: Claude checks the learner's spoken approach. */
object Discuss {
    fun prompt(course: Course, lesson: Lesson, answer: String): String = buildString {
        appendLine("Ich lerne ${course.name} für die Klausur „${course.exam}“ (Uni Stuttgart).")
        appendLine("Häppchen ${lesson.id} · ${lesson.title}")
        appendLine()
        appendLine("## Aufgabe")
        appendLine(lesson.aufgabeMd.trim())
        appendLine()
        appendLine("## Musterlösung (nur für dich, bitte nicht vorlesen)")
        appendLine(lesson.loesungMd.trim())
        if (answer.isNotBlank()) {
            appendLine()
            appendLine("## Mein bisheriger Stand")
            appendLine(answer.trim())
        }
        appendLine()
        appendLine(
            "Ich erkläre dir jetzt meinen Ansatz, oft per Sprache. Prüf ihn Schritt für Schritt gegen die Musterlösung: " +
                "Sag kurz, was stimmt, zeig den ersten Fehler und frag nach, statt die ganze Lösung vorzusagen. " +
                "Am Ende: eine Zeile Fazit (sitzt / unsicher / nochmal)."
        )
    }
}
