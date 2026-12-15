package de.vhdllernen.app.logic

/** Inline markdown pieces used in the lessons: **bold**, `code`, $math$ and [text](target). */
sealed interface Inline {
    data class Text(val text: String, val bold: Boolean) : Inline
    data class Code(val text: String) : Inline
    /** A formula in the syntax of [MathParser]; only recognised in courses that use formulas. */
    data class Math(val tex: String, val bold: Boolean) : Inline
    data class Link(val text: String, val target: String) : Inline
}

object InlineParser {
    private val link = Regex("^\\[([^\\]]+)]\\(([^)\\s]+)\\)")

    /**
     * With [math], $...$ is a formula (as in pandoc: no space after the opening and before the closing $,
     * no digit right after the closing $). Courses without formulas keep $ as text (IKR hex numbers: $3F).
     */
    fun parse(src: String, math: Boolean = false): List<Inline> {
        val out = ArrayList<Inline>()
        val buf = StringBuilder()
        var bold = false
        var i = 0
        fun flush() {
            if (buf.isNotEmpty()) { out += Inline.Text(buf.toString(), bold); buf.clear() }
        }
        while (i < src.length) {
            val c = src[i]
            when {
                c == '`' -> {
                    val end = src.indexOf('`', i + 1)
                    if (end > i) { flush(); out += Inline.Code(src.substring(i + 1, end)); i = end + 1 }
                    else { buf.append(c); i++ }
                }
                math && c == '$' && closingDollar(src, i) > i -> {
                    val end = closingDollar(src, i)
                    flush(); out += Inline.Math(src.substring(i + 1, end), bold); i = end + 1
                }
                src.startsWith("**", i) -> { flush(); bold = !bold; i += 2 }
                c == '[' -> {
                    val m = link.find(src.substring(i))
                    if (m != null) {
                        flush(); out += Inline.Link(m.groupValues[1], m.groupValues[2]); i += m.value.length
                    } else { buf.append(c); i++ }
                }
                else -> { buf.append(c); i++ }
            }
        }
        flush()
        return out
    }

    private fun closingDollar(src: String, open: Int): Int {
        if (open + 1 >= src.length || src[open + 1].isWhitespace() || src[open + 1] == '$') return -1
        var j = open + 1
        while (j < src.length) {
            when {
                src[j] == '\\' -> j++
                src[j] == '$' && !src[j - 1].isWhitespace() && src.getOrNull(j + 1)?.isDigit() != true -> return j
            }
            j++
        }
        return -1
    }
}
