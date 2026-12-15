package de.vhdllernen.app.logic

import de.vhdllernen.app.data.Course
import de.vhdllernen.app.data.Lesson
import de.vhdllernen.app.data.ExamTask
import de.vhdllernen.app.data.OldExam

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

    /** Practise one task of an old exam with Claude: Claude poses it exam-style and checks the spoken solution. */
    fun examPrompt(course: Course, exam: OldExam, task: ExamTask): String = buildString {
        appendLine("Ich bereite mich auf die Klausur „${course.exam}“ (Uni Stuttgart) vor.")
        appendLine("Altklausur ${exam.name} (${exam.code}), Aufgabe ${task.id.drop(1)}: ${task.title}")
        appendLine()
        appendLine("Worum es geht (meine Zusammenfassung):")
        appendLine(Search.text(task.body).trim())
        val lessons = task.lessons.mapNotNull { course.lesson(it) }
        if (lessons.isNotEmpty()) {
            appendLine()
            appendLine("Passende Häppchen in meiner Lern-App: " + lessons.joinToString(", ") { "${it.id} ${it.title}" })
        }
        appendLine()
        appendLine(
            "Falls du die Originalklausur in deinen Projektdateien hast, nimm genau diese Aufgabe. Sonst stell mir eine " +
                "gleichwertige Aufgabe im selben Stil mit konkreten Zahlenwerten. Stell die Teilfragen einzeln. " +
                "Ich antworte oft per Sprache mit meinem Lösungsweg: Prüf ihn, zeig den ersten Fehler, frag nach, " +
                "statt vorzusagen. Am Ende: Punkte-Schätzung und eine Zeile Fazit (sitzt / unsicher / nochmal)."
        )
    }

    /** A whole old exam as a timed mock exam, task by task. */
    fun mockExamPrompt(course: Course, exam: OldExam): String = buildString {
        appendLine("Probeklausur „${course.exam}“: Altklausur ${exam.name} (${exam.code}).")
        appendLine()
        exam.tasks.forEach { t ->
            appendLine("Aufgabe ${t.id.drop(1)}: ${t.title}")
            appendLine(Search.text(t.body).trim())
            appendLine()
        }
        appendLine(
            "Falls du die Originalklausur in deinen Projektdateien hast, nimm genau diese. Sonst stell gleichwertige " +
                "Aufgaben im selben Stil mit Zahlenwerten. Ablauf wie in der Prüfung: eine Teilfrage nach der anderen, " +
                "ich löse auf Papier und sage oder tippe mein Ergebnis. Prüf jede Antwort kurz, verrate die Lösung erst " +
                "nach meinem Versuch. Am Ende: Punkte-Schätzung je Aufgabe, die drei größten Lücken und welche Themen ich " +
                "als Nächstes üben soll."
        )
    }
}
