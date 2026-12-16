package de.vhdllernen.app

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import de.vhdllernen.app.data.Progress
import de.vhdllernen.app.data.Rating
import de.vhdllernen.app.data.ThemeMode
import de.vhdllernen.app.data.LessonLayout
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Renders the main screens to PNG files in docs/screenshots (Robolectric native graphics, no emulator).
 * Only runs with `-Pscreenshots`: ./gradlew :app:testDebugUnitTest -Pscreenshots
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h1600dp-xhdpi")
class ScreenshotTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun screens() {
        assumeTrue(System.getProperty("screenshots") == "true")
        val dir = File(System.getProperty("screenshotDir") ?: "build/screenshots").apply { mkdirs() }
        val state = AppState(compose.activity.application)
        state.progress.reset()
        // Example progress so the screens show their working state.
        val ratings = listOf(Rating.ONE, Rating.ONE, Rating.ONE, Rating.X, Rating.ONE, Rating.ZERO, Rating.ONE, Rating.ONE, Rating.X)
        state.content.course("vhdl")!!.lessons.take(ratings.size).forEachIndexed { i, l ->
            state.progress.rate("vhdl:${l.id}", ratings[i])
        }
        // Worked on but not rated yet, and a few answered flash cards.
        state.content.course("vhdl")!!.lessons.drop(ratings.size).take(3).forEach { l ->
            state.progress.update("vhdl:${l.id}") { it.copy(revealed = true) }
        }
        state.content.course("vhdl")!!.cards.take(4).forEachIndexed { i, c -> state.progress.answerCard("vhdl:${c.id}", i != 1) }
        state.progress.update("ra:A01") { it.copy(rating = Rating.ONE) }
        state.progress.update("vhdl:A03") {
            Progress(
                answer = "architecture behav of single_step is\nbegin\n  d(4 downto 3) <= q(3 downto 2);\n" +
                    "  d(2) <= q(4) xor s xor q(1);\n  d(0) <= q(4) and s;\nend architecture behav;",
                rating = Rating.X, question = "Darf ich d(1) auch in einen Prozess schreiben?", revealed = true,
            )
        }
        state.progress.update("vhdl:A05") {
            Progress(answer = "1. 11111101\n2. 1111101000, 10 Bit", revealed = true)
        }
        compose.setContent { VhdlApp(state) }

        fun show(theme: ThemeMode, vararg screens: Screen, layout: LessonLayout = LessonLayout.TABS) {
            compose.runOnUiThread {
                state.changeSettings { it.copy(theme = theme, openBlocks = setOf("vhdl:A"), lessonLayout = layout) }
                state.stack.clear()
                state.stack.addAll(screens)
            }
            compose.waitForIdle()
        }

        fun capture(name: String) {
            compose.waitForIdle()
            val content = compose.activity.window.decorView.findViewById<android.view.ViewGroup>(android.R.id.content)
            val bitmap = Bitmap.createBitmap(content.width, content.height, Bitmap.Config.ARGB_8888)
            content.draw(android.graphics.Canvas(bitmap))
            File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }

        fun shot(name: String, theme: ThemeMode, vararg screens: Screen) {
            show(theme, *screens)
            capture(name)
        }

        shot("1-faecher", ThemeMode.LIGHT, Screen.Courses)
        shot("2-vhdl-uebersicht", ThemeMode.LIGHT, Screen.Courses, Screen.Home("vhdl"))
        show(ThemeMode.LIGHT, Screen.Courses, Screen.Lesson("vhdl", "A03"))
        compose.onNodeWithText("Üben").performClick()
        capture("3-haeppchen-abgleich")
        // Typing after a comparison hides the result until "Erneut abgleichen" (no live grading).
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("-- neu\n")
        compose.onNodeWithText("Erneut abgleichen").performScrollTo()
        capture("25-abgleich-erst-auf-knopfdruck")
        shot("4-haeppchen-dunkel", ThemeMode.DARK, Screen.Courses, Screen.Lesson("vhdl", "C02"))
        shot("5-ra-haeppchen", ThemeMode.LIGHT, Screen.Courses, Screen.Lesson("ra", "B06"))
        shot("6-export", ThemeMode.DARK, Screen.Courses, Screen.Export("vhdl"))
        shot("7-einstellungen", ThemeMode.LIGHT, Screen.Courses, Screen.Info)
        shot("8-tabelle-dunkel", ThemeMode.DARK, Screen.Courses, Screen.Lesson("vhdl", "A05"))
        shot("9-senso-diagramm", ThemeMode.LIGHT, Screen.Courses, Screen.Lesson("vhdl", "S18"))
        shot("10-altklausuren", ThemeMode.LIGHT, Screen.Courses, Screen.Home("vhdl"), Screen.Exams("vhdl"))
        shot("11-kurzfragen", ThemeMode.LIGHT, Screen.Courses, Screen.Home("vhdl"), Screen.Quiz("vhdl"))
        shot("12-ra-uebersicht", ThemeMode.DARK, Screen.Courses, Screen.Home("ra"))
        shot("13-ra-kurzfragen", ThemeMode.LIGHT, Screen.Courses, Screen.Home("ra"), Screen.Quiz("ra"))
        shot("14-rt-tabelle", ThemeMode.LIGHT, Screen.Courses, Screen.Lesson("rt", "A01"))
        shot("15-rt-formeln", ThemeMode.LIGHT, Screen.Courses, Screen.Lesson("rt", "A07"))
        shot("16-rt-zeitdiskret-dunkel", ThemeMode.DARK, Screen.Courses, Screen.Lesson("rt", "E04"))
        shot("17-rt-kompakt", ThemeMode.LIGHT, Screen.Courses, Screen.Lesson("rt", "A02"))

        // Solution deck and quick checks, operated like a user would.
        compose.runOnUiThread { state.progress.update("rt:A07") { it.copy(revealed = true) } }
        show(ThemeMode.LIGHT, Screen.Courses, Screen.Lesson("rt", "A07"))
        compose.onNodeWithText("Üben").performClick()
        compose.onNodeWithText("Hatte ich auch").performScrollTo().performClick()
        compose.onNodeWithText("Hatte ich auch").performScrollTo().performClick()
        compose.onNodeWithText("Anders").performScrollTo().performClick()
        compose.onNodeWithText("Hatte ich auch").performScrollTo()
        capture("18-rt-schritte")
        compose.onAllNodesWithText("Prüfen")[0].performClick()
        compose.onNodeWithText("höchste Potenz", substring = true).performScrollTo().performClick()
        compose.onAllNodesWithText("Prüfen")[1].performScrollTo().performClick()
        compose.onNodeWithText("Nächste Aufgabe").performScrollTo().performClick()
        compose.onAllNodes(hasSetTextAction())[0].performScrollTo().performTextInput("15")
        compose.onAllNodesWithText("Prüfen")[1].performScrollTo().performClick()
        compose.onNodeWithText("Handy-Aufgaben").performScrollTo()
        capture("19-rt-pruefen")
        shot("20-rt-uebersicht", ThemeMode.LIGHT, Screen.Courses, Screen.Home("rt"))

        // The other lesson layouts (settings).
        show(ThemeMode.LIGHT, Screen.Courses, Screen.Lesson("rt", "A07"), layout = LessonLayout.FOCUS)
        compose.onNodeWithText("Weiter: Üben").performClick()
        capture("21-variante-fokus")
        show(ThemeMode.DARK, Screen.Courses, Screen.Lesson("rt", "A02"), layout = LessonLayout.PAGE)
        capture("22-variante-eine-seite-dunkel")
        // Old exams catalog per course.
        show(ThemeMode.LIGHT, Screen.Courses, Screen.Home("rt"))
        compose.onNodeWithText("Altklausuren (", substring = true).performClick()
        compose.onNodeWithText("Herbst 2026").performClick()
        capture("23-rt-altklausuren")
        show(ThemeMode.DARK, Screen.Courses, Screen.Home("ra"), Screen.Exams("ra"))
        capture("24-ra-altklausuren-dunkel")
        show(ThemeMode.LIGHT, Screen.Courses)
        state.progress.reset()
    }
}
