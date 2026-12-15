package de.vhdllernen.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.vhdllernen.app.data.Check
import de.vhdllernen.app.data.Course
import de.vhdllernen.app.data.Lesson
import de.vhdllernen.app.logic.Checks

/** True when the whole text is one $...$ formula, so it can be drawn with stacked fractions. */
private fun pureFormula(s: String): String? {
    val t = s.trim()
    return if (t.length > 2 && t.startsWith("$") && t.endsWith("$") && t.count { it == '$' } == 2) t.substring(1, t.length - 1) else null
}

/** Quick self-tests of a lesson: type a number or tap an answer, no formulas to type. */
@Composable
fun ChecksSection(course: Course, lesson: Lesson, onLesson: (String) -> Unit) {
    val p = LocalPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel((if (course.math) "Handy-Aufgaben" else "Kurz prüfen") + " · ${lesson.checks.size}")
        lesson.checks.forEachIndexed { i, c ->
            CheckCard(course, "${course.key(lesson.id)}#c$i", i + 1, c, onLesson)
        }
        Text("Nur Ergebnis eintippen oder Antwort antippen.", style = Type.small, color = p.muted)
    }
}

@Composable
private fun CheckCard(course: Course, key: String, number: Int, c: Check, onLesson: (String) -> Unit) {
    val p = LocalPalette.current
    var input by rememberSaveable(key) { mutableStateOf("") }
    var selected by rememberSaveable(key) { mutableStateOf(listOf<Int>()) }
    var result by rememberSaveable(key) { mutableStateOf<Boolean?>(null) }
    var shown by rememberSaveable(key) { mutableStateOf(false) }
    var hint by rememberSaveable(key) { mutableStateOf("") }
    val border = when (result) { true -> p.ok; false -> p.bad; null -> p.line }
    Column(
        Modifier.fillMaxWidth().clip(CardShape).background(p.surface).border(1.dp, border, CardShape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.size(26.dp).background(p.accentSoft, Pill), contentAlignment = Alignment.Center) {
                Text("$number", style = Type.label, color = p.onAccentSoft)
            }
            Text(inlineText(c.q, p, course.math, onLesson), style = Type.body.copy(fontWeight = FontWeight.Medium), color = p.ink,
                modifier = Modifier.weight(1f).padding(start = 10.dp))
        }
        if (c.numeric) {
            val check = {
                val r = Checks.numberRight(c, input)
                hint = if (r == null) "Keine Zahl erkannt (Beispiele: 0,08 · −1,5 · 2·10^-3 · 1/8)" else ""
                if (r != null) result = r
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = input,
                    onValueChange = { input = it.take(40); result = null; hint = "" },
                    singleLine = true,
                    textStyle = Type.body.copy(color = p.ink, fontFamily = Type.mono),
                    cursorBrush = SolidColor(p.accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { check() }),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).clip(Corner).background(p.container)
                        .border(1.dp, p.line, Corner).padding(horizontal = 12.dp, vertical = 12.dp),
                    decorationBox = { inner ->
                        Box { if (input.isEmpty()) Text("Ergebnis", style = Type.body, color = p.muted); inner() }
                    },
                )
                if (c.unit.isNotEmpty()) Text(inlineText(c.unit, p, course.math) {}, style = Type.body, color = p.muted,
                    modifier = Modifier.padding(start = 8.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("−" to "-", "·10^" to "·10^", "/" to "/").forEach { (label, s) ->
                    Text(label, style = Type.code, color = p.onSecondarySoft,
                        modifier = Modifier.clip(Pill).background(p.secondarySoft).clickable { input += s; result = null }
                            .padding(horizontal = 14.dp, vertical = 8.dp))
                }
                Box(Modifier.weight(1f))
                PrimaryButton("Prüfen", check, enabled = input.isNotBlank())
            }
            if (hint.isNotEmpty()) Text(hint, style = Type.small, color = p.bad)
        } else {
            val multi = c.correct.size > 1
            if (multi) Text("Alle zutreffenden wählen", style = Type.small, color = p.muted)
            c.options.forEachIndexed { i, o ->
                val on = i in selected
                val right = i in c.correct
                val tone = when {
                    (result != null || shown) && right -> p.ok
                    result != null && on -> p.bad
                    on -> p.accent
                    else -> p.line
                }
                Row(
                    Modifier.fillMaxWidth().clip(Corner).background(if (on) tone.copy(alpha = 0.12f) else p.container)
                        .border(if (on || (result != null || shown) && right) 2.dp else 1.dp, tone, Corner)
                        .clickable {
                            selected = if (multi) (if (on) selected - i else selected + i) else listOf(i)
                            result = null
                        }.heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(20.dp).clip(if (multi) Corner else Pill).border(2.dp, if (on) tone else p.outline, if (multi) Corner else Pill)
                            .background(if (on) tone else p.container),
                        contentAlignment = Alignment.Center,
                    ) { if (on) Icon(Icons.Filled.Check, null, tint = p.surface, modifier = Modifier.size(14.dp)) }
                    val f = pureFormula(o)
                    if (f != null) MathInline(f, Modifier.weight(1f).padding(start = 12.dp))
                    else Text(inlineText(o, p, course.math, onLesson), style = Type.body, color = p.ink,
                        modifier = Modifier.weight(1f).padding(start = 12.dp))
                }
            }
            Row {
                Box(Modifier.weight(1f))
                PrimaryButton("Prüfen", { result = Checks.choiceRight(c, selected.toSet()) }, enabled = selected.isNotEmpty())
            }
        }
        val r = result
        if (r != null) Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(if (r) Icons.Filled.Check else Icons.Filled.Close, null, tint = if (r) p.ok else p.bad, modifier = Modifier.size(20.dp))
            Text(
                if (r) "Richtig" else "Noch nicht – nochmal rechnen oder auflösen",
                style = Type.body.copy(fontWeight = FontWeight.SemiBold), color = if (r) p.ok else p.bad,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
        if (r == true || shown) {
            if (c.numeric) Text(
                inlineText("Ergebnis: " + Checks.format(c.value!!) + (if (c.unit.isNotEmpty()) " " + c.unit else ""), p, course.math) {},
                style = Type.body.copy(fontWeight = FontWeight.Medium), color = p.ink,
            )
            if (c.why.isNotEmpty()) Nodes(c.why, onLesson, lang = course.lang, math = course.math)
        } else {
            Text("Auflösen", style = Type.small.copy(fontWeight = FontWeight.SemiBold), color = p.accent,
                modifier = Modifier.clip(Pill).clickable { shown = true }.padding(vertical = 6.dp))
        }
    }
}
