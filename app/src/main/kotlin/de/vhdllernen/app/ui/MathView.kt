package de.vhdllernen.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import de.vhdllernen.app.logic.MathItem
import de.vhdllernen.app.logic.MathParser

private val SubStyle = SpanStyle(fontSize = 0.72.em, baselineShift = BaselineShift(-0.22f))
private val SupStyle = SpanStyle(fontSize = 0.72.em, baselineShift = BaselineShift(0.45f))

/** Appends a formula to running text: real sub- and superscripts, fractions as a/b. */
fun AnnotatedString.Builder.appendMath(items: List<MathItem>) {
    items.forEach { item ->
        when (item) {
            is MathItem.Run -> append(item.text)
            is MathItem.Sub -> withStyle(SubStyle) { appendMath(item.items) }
            is MathItem.Sup -> withStyle(SupStyle) { appendMath(item.items) }
            is MathItem.Frac -> {
                appendGrouped(item.num); append("/"); appendGrouped(item.den)
            }
            is MathItem.Sqrt -> { append("√"); appendGrouped(item.items) }
        }
    }
}

/** A single symbol (x, 10, T₁) needs no brackets in a/b, anything longer does. */
private fun AnnotatedString.Builder.appendGrouped(items: List<MathItem>) {
    val plain = MathParser.plain(items)
    val simple = plain.none { it == ' ' || it in "+−-·/=<>±" } && items.none { it is MathItem.Frac }
    if (simple) appendMath(items) else { append("("); appendMath(items); append(")") }
}

/** One cell of a display formula: text runs next to stacked fractions, centred on the fraction bar. */
@Composable
private fun MathRow(items: List<MathItem>, style: TextStyle, level: Int = 0) {
    val p = LocalPalette.current
    // Group consecutive non-fraction items into one text, so sub- and superscripts stay attached.
    val parts = remember(items) {
        val out = ArrayList<Any>()
        val run = ArrayList<MathItem>()
        items.forEach { if (it is MathItem.Frac) { if (run.isNotEmpty()) { out.add(run.toList()); run.clear() }; out.add(it) } else run += it }
        if (run.isNotEmpty()) out.add(run.toList())
        out
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        parts.forEach { part ->
            if (part is MathItem.Frac) {
                val small = if (level == 0) style.copy(fontSize = style.fontSize * 0.92f, lineHeight = style.lineHeight * 0.92f) else style
                Column(
                    Modifier.width(IntrinsicSize.Max).padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MathRow(part.num, small, level + 1)
                    Box(Modifier.fillMaxWidth().padding(vertical = 1.dp).height(1.dp).background(p.ink))
                    MathRow(part.den, small, level + 1)
                }
            } else {
                @Suppress("UNCHECKED_CAST")
                val text = buildAnnotatedString { appendMath(part as List<MathItem>) }
                Text(text, style = style, color = p.ink, softWrap = false)
            }
        }
    }
}

/**
 * A display formula ($$...$$): centred when it is a single expression, lines with several cells (&) are aligned
 * in columns. Wider than the screen it scrolls sideways.
 */
@Composable
fun MathBlock(tex: String, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val lines = remember(tex) { MathParser.lines(tex) }
    if (lines.isEmpty()) return
    val cols = lines.maxOf { it.size }
    val style = Type.body
    val description = remember(tex) { lines.joinToString("; ") { l -> l.joinToString(" ") { MathParser.plain(it) } } }
    val h = rememberScrollState()
    BoxWithConstraints(modifier.fillMaxWidth().semantics { contentDescription = description }) {
        val avail = maxWidth
        Box(
            Modifier.fillMaxWidth().background(p.sunken.copy(alpha = 0.55f), Corner)
                .scrollbars(h, null, p.line.copy(alpha = 0.5f), p.muted)
                .horizontalScroll(h).padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val centred = cols == 1
            Box(Modifier.widthIn(min = avail - 28.dp), contentAlignment = if (centred) Alignment.Center else Alignment.CenterStart) {
                if (centred) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        lines.forEach { MathRow(it[0], style) }
                    }
                } else {
                    MathGrid(lines, cols, style)
                }
            }
        }
    }
}

@Composable
private fun MathGrid(lines: List<List<List<MathItem>>>, cols: Int, style: TextStyle) {
    val gap = 8.dp
    val rowGap = 6.dp
    Layout(content = {
        lines.forEach { line ->
            for (c in 0 until cols) {
                Box { line.getOrNull(c)?.let { MathRow(it, style) } }
            }
        }
    }) { measurables, _ ->
        val loose = Constraints()
        val placeables = measurables.map { it.measure(loose) }
        val widths = IntArray(cols) { c -> lines.indices.maxOf { r -> placeables[r * cols + c].width } }
        val heights = IntArray(lines.size) { r -> (0 until cols).maxOf { c -> placeables[r * cols + c].height } }
        val gapPx = gap.roundToPx()
        val rowGapPx = rowGap.roundToPx()
        val width = widths.sum() + gapPx * (cols - 1)
        val height = heights.sum() + rowGapPx * (lines.size - 1).coerceAtLeast(0)
        layout(width, height) {
            var y = 0
            for (r in lines.indices) {
                var x = 0
                for (c in 0 until cols) {
                    val pl = placeables[r * cols + c]
                    pl.place(x, y + (heights[r] - pl.height) / 2)
                    x += widths[c] + gapPx
                }
                y += heights[r] + rowGapPx
            }
        }
    }
}

/** A formula inside running layout (e.g. a choice option): fractions stacked, no background, scrolls if too wide. */
@Composable
fun MathInline(tex: String, modifier: Modifier = Modifier, style: TextStyle = Type.body) {
    val items = remember(tex) { MathParser.parse(tex) }
    val h = rememberScrollState()
    Box(modifier.horizontalScroll(h)) { MathRow(items, style) }
}
