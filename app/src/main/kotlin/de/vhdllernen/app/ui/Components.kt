package de.vhdllernen.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.vhdllernen.app.data.Node
import de.vhdllernen.app.data.Rating
import de.vhdllernen.app.logic.Inline
import de.vhdllernen.app.logic.InlineParser
import de.vhdllernen.app.logic.Highlighter
import de.vhdllernen.app.logic.MathParser
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.layout.Layout
import android.graphics.BlurMaskFilter
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke

val Corner = RoundedCornerShape(12.dp)

/** Material 3 shapes: cards are rounder than small elements, buttons and chips are pills. */
val CardShape = RoundedCornerShape(20.dp)
val Pill = RoundedCornerShape(percent = 50)

/**
 * A soft drop shadow drawn with a blur filter (also in software rendering, so screenshots show it).
 * [dy] moves it down, a negative value lifts it above (for bars at the bottom). [tint] colours the shadow, so a
 * coloured card casts a coloured glow, like a lit glass pane in front of the page.
 */
fun Modifier.softShadow(blur: Dp, dy: Dp, alpha: Float, corner: Dp, tint: Color = ShadowInk, inset: Dp = 0.dp) = drawBehind {
    drawIntoCanvas { c ->
        val a = (alpha * 255).toInt().coerceIn(0, 255)
        val paint = Paint().asFrameworkPaint().apply {
            isAntiAlias = true
            color = android.graphics.Color.argb(a, (tint.red * 255).toInt(), (tint.green * 255).toInt(), (tint.blue * 255).toInt())
            if (blur.toPx() > 0f) maskFilter = BlurMaskFilter(blur.toPx(), BlurMaskFilter.Blur.NORMAL)
        }
        val r = corner.toPx()
        val i = inset.toPx()
        c.nativeCanvas.drawRoundRect(i, dy.toPx(), size.width - i, size.height + dy.toPx(), r, r, paint)
    }
}

private val ShadowInk = Color(0xFF0C101C)

/**
 * Light falling from above onto a raised pane: a bright rim along the top edge that fades out towards the sides
 * and bottom. Makes a card read as a physical layer instead of a flat box.
 */
fun Modifier.rimLight(corner: Dp, alpha: Float) = drawWithContent {
    drawContent()
    if (alpha <= 0f) return@drawWithContent
    val w = 1.dp.toPx()
    drawRoundRect(
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = alpha), 0.35f to Color.White.copy(alpha = alpha * 0.25f), 1f to Color.Transparent,
            endY = minOf(size.height, 64.dp.toPx()),
        ),
        topLeft = Offset(w / 2, w / 2), size = Size(size.width - w, size.height - w),
        cornerRadius = CornerRadius(corner.toPx()), style = Stroke(w),
    )
}

/**
 * Visual depth of the design, from back to front:
 * 1 = card resting on the page, 2 = raised card (the thing being worked on), see [focusLayer] for the front-most,
 * coloured layer. Each step forward casts a longer, softer shadow, so the levels can be told apart at a glance.
 */
fun Modifier.layer(level: Int = 1, corner: Dp = 20.dp): Modifier = composed {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(corner)
    val k = if (p.dark) 2.4f else 1f
    val shadow = if (level >= 2) this.softShadow(4.dp, 3.dp, 0.12f * k, corner).softShadow(30.dp, 18.dp, 0.20f * k, corner, inset = 6.dp)
    else this.softShadow(1.5.dp, 1.dp, 0.09f * k, corner).softShadow(12.dp, 6.dp, 0.07f * k, corner, inset = 4.dp)
    shadow.clip(shape).background(if (level >= 2) p.raised else p.surface)
        .rimLight(corner, if (p.dark) (if (level >= 2) 0.16f else 0.08f) else 0f)
}

/**
 * The front-most layer: a coloured pane floating in front of everything else, for what matters for learning right
 * now (goal of the lesson, the current solution step, what to repeat today). Tinted in [tone], with a coloured
 * glow below it and light on its top edge. Use sparingly, one or two per screen.
 */
fun Modifier.focusLayer(tone: Color? = null, corner: Dp = 20.dp): Modifier = composed {
    val p = LocalPalette.current
    val t = tone ?: p.accent
    val shape = RoundedCornerShape(corner)
    val base = if (p.dark) p.raised else Color.White
    val top = t.copy(alpha = if (p.dark) 0.30f else 0.13f).compositeOver(base)
    val bottom = t.copy(alpha = if (p.dark) 0.18f else 0.22f).compositeOver(base)
    this.softShadow(4.dp, 3.dp, if (p.dark) 0.35f else 0.12f, corner)
        .softShadow(34.dp, 22.dp, if (p.dark) 0.55f else 0.34f, corner, tint = t, inset = 10.dp)
        .clip(shape).background(Brush.verticalGradient(listOf(top, bottom)))
        .border(1.dp, t.copy(alpha = if (p.dark) 0.45f else 0.28f), shape)
        .rimLight(corner, if (p.dark) 0.22f else 0.9f)
}

/** A solid pane in [color] (e.g. the accent) with depth: a slight gradient, a glow in its own colour and a lit edge. */
fun Modifier.solidLayer(color: Color, corner: Dp = 20.dp): Modifier = composed {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(corner)
    this.softShadow(4.dp, 3.dp, if (p.dark) 0.4f else 0.16f, corner)
        .softShadow(34.dp, 22.dp, if (p.dark) 0.5f else 0.42f, corner, tint = color, inset = 10.dp)
        .clip(shape)
        .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f).compositeOver(color), Color.Black.copy(alpha = 0.14f).compositeOver(color))))
        .rimLight(corner, 0.35f)
}

/** The page behind all cards: slightly darker towards the bottom, so the cards seem to float above it. */
fun Modifier.pageBackdrop(p: Palette): Modifier = background(
    Brush.verticalGradient(
        if (p.dark) listOf(p.bg, Color.Black.copy(alpha = 0.35f).compositeOver(p.bg))
        else listOf(p.bg, Color.Black.copy(alpha = 0.05f).compositeOver(p.bg))
    )
)

/** Source code (VHDL or IKR assembler) as coloured text. */
fun highlight(code: String, p: Palette, lang: String = "vhdl"): AnnotatedString = buildAnnotatedString {
    append(code)
    Highlighter.tokenize(lang, code).forEach { t ->
        p.syntax[t.kind]?.let { addStyle(SpanStyle(color = it), t.start, t.end) }
    }
}

/** Inline markdown -> AnnotatedString. Links to "#C02" open lessons, https links the browser. */
fun inlineText(text: String, p: Palette, math: Boolean = false, onLesson: (String) -> Unit): AnnotatedString = buildAnnotatedString {
    val linkStyle = TextLinkStyles(SpanStyle(color = p.accent, textDecoration = TextDecoration.Underline))
    InlineParser.parse(text, math).forEach { part ->
        when (part) {
            is Inline.Text -> if (part.bold) withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(part.text) }
            else append(part.text)
            is Inline.Math -> if (part.bold) withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { appendMath(MathParser.parse(part.tex)) }
            else appendMath(MathParser.parse(part.tex))
            // Thin padding in the text font: in the monospace font a thin space is as wide as a letter.
            is Inline.Code -> withStyle(SpanStyle(background = p.sunken, color = p.ink)) {
                append("\u2009")
                withStyle(SpanStyle(fontFamily = Type.mono, fontSize = 14.5.sp)) { append(part.text) }
                append("\u2009")
            }
            is Inline.Link -> when {
                part.target.startsWith("#") && part.target.length > 1 ->
                    withLink(LinkAnnotation.Clickable(part.target, linkStyle) { onLesson(part.target.drop(1)) }) { append(part.text) }
                part.target.startsWith("https://") -> withLink(LinkAnnotation.Url(part.target, linkStyle)) { append(part.text) }
                else -> append(part.text)
            }
        }
    }
}

@Composable
fun Nodes(nodes: List<Node>, onLesson: (String) -> Unit, modifier: Modifier = Modifier, lang: String = "vhdl", math: Boolean = false) {
    val p = LocalPalette.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        nodes.forEach { node ->
            when (node) {
                is Node.Paragraph -> Text(inlineText(node.text, p, math, onLesson), style = Type.body, color = p.ink)
                is Node.Code -> CodeBlock(node.code, lang = if (node.lang == "vhdl" || node.lang == "ikr") node.lang else if (node.lang.isEmpty()) lang else "")
                is Node.ListBlock -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    node.items.forEachIndexed { i, item ->
                        Row {
                            Text(
                                if (node.ordered) "${i + 1}." else "–",
                                style = Type.body, color = p.muted, modifier = Modifier.width(26.dp),
                            )
                            Text(inlineText(item, p, math, onLesson), style = Type.body, color = p.ink, modifier = Modifier.weight(1f))
                        }
                    }
                }
                is Node.Table -> TableBlock(node.rows, math, onLesson)
                is Node.Diagram -> DiagramView(node)
                is Node.Math -> MathBlock(node.tex)
                is Node.Heading -> Text(inlineText(node.text, p, math, onLesson), style = Type.body.copy(fontWeight = FontWeight.SemiBold),
                    color = p.ink, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun CodeBlock(code: String, lang: String = "vhdl", modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    CodeBlock(if (lang.isNotEmpty()) highlight(code, p, lang) else AnnotatedString(code), modifier)
}

/** Already styled code: no wrapping, scrolls sideways. */
@Composable
fun CodeBlock(code: AnnotatedString, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val h = rememberScrollState()
    Box(
        modifier.fillMaxWidth().background(p.sunken, Corner)
            .scrollbars(h, null, p.line.copy(alpha = 0.5f), p.muted)
            .horizontalScroll(h).padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 14.dp)
    ) {
        Text(code, style = Type.code, color = p.ink, softWrap = false)
    }
}

/**
 * Table with aligned rows and columns. Cells wrap so the table fits the screen width; only when even the longest
 * words do not fit, it scrolls sideways (the scroll bar below shows that more columns follow).
 */
@Composable
private fun TableBlock(rows: List<List<String>>, math: Boolean, onLesson: (String) -> Unit) {
    if (rows.isEmpty()) return
    val p = LocalPalette.current
    val cols = rows.maxOf { it.size }
    val h = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val avail = constraints.maxWidth - 2 // border
        Box(
            Modifier.fillMaxWidth().clip(Corner).border(1.dp, p.line, Corner)
                .scrollbars(h, null, p.line.copy(alpha = 0.5f), p.muted)
                .horizontalScroll(h).padding(bottom = if (h.maxValue > 0) 8.dp else 0.dp)
        ) {
            Layout(content = {
                rows.forEachIndexed { r, row ->
                    for (c in 0 until cols) {
                        Box(Modifier.background(if (r == 0) p.container else p.surface).padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                inlineText(row.getOrElse(c) { "" }, p, math, onLesson),
                                style = Type.small.copy(fontWeight = if (r == 0) FontWeight.SemiBold else FontWeight.Normal),
                                color = p.ink,
                            )
                        }
                    }
                }
            }) { measurables, _ ->
                // Intrinsic sizes first (a child may only be measured once), then every cell with its final size.
                val maxW = measurables.map { it.maxIntrinsicWidth(Int.MAX_VALUE) }
                val minW = measurables.map { it.minIntrinsicWidth(Int.MAX_VALUE) }
                val natural = IntArray(cols) { c -> rows.indices.maxOf { r -> maxW[r * cols + c] } }
                val least = IntArray(cols) { c -> rows.indices.maxOf { r -> minW[r * cols + c] } }
                val widths = tableWidths(natural, least, avail)
                val heights = IntArray(rows.size) { r -> (0 until cols).maxOf { c -> measurables[r * cols + c].maxIntrinsicHeight(widths[c]) } }
                val placeables = measurables.mapIndexed { i, m ->
                    m.measure(androidx.compose.ui.unit.Constraints.fixed(widths[i % cols], heights[i / cols]))
                }
                layout(widths.sum(), heights.sum()) {
                    var y = 0
                    for (r in rows.indices) {
                        var x = 0
                        for (c in 0 until cols) {
                            placeables[r * cols + c].place(x, y)
                            x += widths[c]
                        }
                        y += heights[r]
                    }
                }
            }
        }
    }
}

/**
 * Column widths for a table: natural widths when they fit (the last column takes the rest), otherwise every column
 * keeps its longest word and the remaining space goes to the columns that can wrap most. Only if the longest words
 * alone are too wide, the table is wider than [avail] and scrolls.
 */
internal fun tableWidths(natural: IntArray, least: IntArray, avail: Int): IntArray {
    val cols = natural.size
    val total = natural.sum()
    if (total <= avail) return natural.copyOf().also { it[cols - 1] += avail - total }
    val minTotal = least.sum()
    if (minTotal >= avail) return least.copyOf()
    val slack = IntArray(cols) { natural[it] - least[it] }
    val slackTotal = slack.sum().coerceAtLeast(1)
    val extra = avail - minTotal
    val widths = IntArray(cols) { least[it] + (extra.toLong() * slack[it] / slackTotal).toInt() }
    widths[cols - 1] += avail - widths.sum()
    return widths
}

/** Section label in the accent colour, e.g. "Aufgabe". */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = Type.section, color = LocalPalette.current.muted, modifier = modifier)
}

/** A std_logic cell showing the self assessment (U, 1, X, 0); worked on but not rated yet shows a check mark. */
@Composable
fun RatingCell(r: Rating, size: Int = 18, modifier: Modifier = Modifier, worked: Boolean = false) {
    val p = LocalPalette.current
    val started = r == Rating.U && worked
    val c = if (started) p.accent else p.rating(r)
    Box(
        modifier.size(size.dp)
            .background(
                when {
                    started -> p.accentSoft
                    r == Rating.U -> p.surface
                    else -> c.copy(alpha = if (p.dark) 0.22f else 0.13f)
                },
                RoundedCornerShape(3.dp),
            )
            .border(1.dp, if (r == Rating.U && !started) p.line else c, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (started) Icon(Icons.Filled.Check, null, tint = c, modifier = Modifier.size((size * 0.72f).dp))
        else Text(
            r.symbol, color = c, textAlign = TextAlign.Center,
            style = Type.label.copy(fontSize = (size * 0.6f).sp, lineHeight = (size * 0.7f).sp),
        )
    }
}

/** Small rounded label, e.g. "F24" or "3 fällig". */
@Composable
fun Chip(text: String, background: Color, color: Color, modifier: Modifier = Modifier) {
    Text(
        text, style = Type.label, color = color, maxLines = 1,
        modifier = modifier.clip(Pill).background(background).padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** Selectable Material 3 filter chip. */
@Composable
fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier.heightIn(min = 36.dp).clip(Pill).background(if (selected) p.secondarySoft else Color.Transparent)
            .border(1.dp, if (selected) p.secondarySoft else p.outline, Pill).clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) Icon(Icons.Filled.Check, null, tint = p.onSecondarySoft, modifier = Modifier.size(16.dp).padding(end = 4.dp))
        Text(text, style = Type.small.copy(fontWeight = FontWeight.Medium), color = if (selected) p.onSecondarySoft else p.ink)
    }
}

/** Filled Material 3 button (pill). */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val p = LocalPalette.current
    Box(
        modifier.heightIn(min = 48.dp).clip(Pill).background(if (enabled) p.accent else p.line)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (enabled) p.onAccent else p.muted, style = Type.body.copy(fontWeight = FontWeight.SemiBold))
    }
}

/** Tonal Material 3 button (pill in the secondary container colour). */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Box(
        modifier.heightIn(min = 44.dp).clip(Pill).background(p.secondarySoft).clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = p.onSecondarySoft, style = Type.body.copy(fontWeight = FontWeight.Medium))
    }
}

/** Material 3 segmented button: outlined pill, the selected segment filled and marked with a check. */
@Composable
fun <T> Segmented(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Row(modifier.height(44.dp).clip(Pill).border(1.dp, p.outline, Pill)) {
        options.forEachIndexed { i, o ->
            val on = o == selected
            if (i > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(p.outline))
            Row(
                Modifier.weight(1f).fillMaxHeight().background(if (on) p.secondarySoft else Color.Transparent)
                    .clickable { onSelect(o) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (on) Icon(Icons.Filled.Check, null, tint = p.onSecondarySoft, modifier = Modifier.size(18.dp).padding(end = 4.dp))
                Text(label(o), style = Type.small.copy(fontWeight = FontWeight.Medium),
                    color = if (on) p.onSecondarySoft else p.ink, maxLines = 1)
            }
        }
    }
}


/** Simple top tabs (icon + label) with an accent underline under the selected one. */
@Composable
fun TabStrip(tabs: List<Pair<String, androidx.compose.ui.graphics.vector.ImageVector>>, current: Int, onSelect: (Int) -> Unit) {
    val p = LocalPalette.current
    Column(Modifier.fillMaxWidth().background(p.bg)) {
        Row(Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { i, (label, icon) ->
                val on = i == current
                Column(
                    Modifier.weight(1f).height(52.dp).clickable { onSelect(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, tint = if (on) p.accent else p.muted, modifier = Modifier.size(18.dp))
                        Text(label, style = Type.small.copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium),
                            color = if (on) p.accent else p.muted, modifier = Modifier.padding(start = 6.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.width(56.dp).height(3.dp).clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                        .background(if (on) p.accent else Color.Transparent))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
    }
}
