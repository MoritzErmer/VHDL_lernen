package de.vhdllernen.app.logic

/**
 * A small TeX-like formula language for the lessons (written as $...$ inline and $$...$$ as a block):
 * x_1, x_{ab}, x^2, e^{-t/T}, \frac{a}{b}, \sqrt{x}, \text{...}, Greek letters and a few symbols.
 * Unlike TeX, spaces are kept, so formulas may contain short words. Display formulas may have several
 * lines (separated by \\) whose cells (separated by &) are aligned in columns.
 */
sealed interface MathItem {
    data class Run(val text: String) : MathItem
    data class Sub(val items: List<MathItem>) : MathItem
    data class Sup(val items: List<MathItem>) : MathItem
    data class Frac(val num: List<MathItem>, val den: List<MathItem>) : MathItem
    data class Sqrt(val items: List<MathItem>) : MathItem
}

object MathParser {
    private val symbols = mapOf(
        "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ", "epsilon" to "ε", "varepsilon" to "ε",
        "zeta" to "ζ", "eta" to "η", "theta" to "θ", "vartheta" to "ϑ", "lambda" to "λ", "mu" to "μ", "nu" to "ν",
        "xi" to "ξ", "pi" to "π", "rho" to "ρ", "sigma" to "σ", "tau" to "τ", "phi" to "φ", "varphi" to "φ",
        "chi" to "χ", "psi" to "ψ", "omega" to "ω", "Gamma" to "Γ", "Delta" to "Δ", "Theta" to "Θ",
        "Lambda" to "Λ", "Pi" to "Π", "Sigma" to "Σ", "Phi" to "Φ", "Psi" to "Ψ", "Omega" to "Ω",
        "cdot" to "·", "times" to "×", "to" to "→", "rightarrow" to "→", "Rightarrow" to "⇒", "leftarrow" to "←",
        "infty" to "∞", "le" to "≤", "leq" to "≤", "ge" to "≥", "geq" to "≥", "ne" to "≠", "neq" to "≠",
        "approx" to "≈", "pm" to "±", "mp" to "∓", "int" to "∫", "sum" to "Σ", "partial" to "∂",
        "lim" to "lim", "ln" to "ln", "arctan" to "arctan", "Re" to "Re", "Im" to "Im",
        "ldots" to "…", "dots" to "…", "cdots" to "⋯", "quad" to "  ", "qquad" to "    ",
        "lbrace" to "{", "rbrace" to "}", "vert" to "|", "lvert" to "|", "rvert" to "|", "mid" to "|", "triangleq" to "≙", "hat" to "", "left" to "", "right" to "",
    )

    fun parse(src: String): List<MathItem> = Reader(src).items()

    /** Display formula: lines of cells of items. */
    fun lines(src: String): List<List<List<MathItem>>> =
        split(src.trim(), "\\\\").map { line -> split(line, "&").map { parse(it.trim()) } }
            .filter { line -> line.any { it.isNotEmpty() } }

    /** Plain text of a formula (for search and screen readers). */
    fun plain(items: List<MathItem>): String = items.joinToString("") { item ->
        when (item) {
            is MathItem.Run -> item.text
            is MathItem.Sub -> plain(item.items)
            is MathItem.Sup -> "^" + plain(item.items)
            is MathItem.Frac -> "(" + plain(item.num) + ")/(" + plain(item.den) + ")"
            is MathItem.Sqrt -> "√(" + plain(item.items) + ")"
        }
    }

    /** Splits at a separator outside of braces. */
    private fun split(s: String, sep: String): List<String> {
        val out = ArrayList<String>()
        var depth = 0
        var start = 0
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c == '\\' && s.startsWith(sep, i) && depth == 0 -> { out += s.substring(start, i); i += sep.length; start = i; continue }
                c == '\\' -> { i += 2; continue }
                c == '{' -> depth++
                c == '}' -> depth = maxOf(0, depth - 1)
                s.startsWith(sep, i) && depth == 0 -> { out += s.substring(start, i); i += sep.length; start = i; continue }
            }
            i++
        }
        out += s.substring(start)
        return out
    }

    private class Reader(val s: String) {
        var i = 0

        fun items(): List<MathItem> {
            val out = ArrayList<MathItem>()
            val buf = StringBuilder()
            fun flush() { if (buf.isNotEmpty()) { out += MathItem.Run(buf.toString()); buf.clear() } }
            while (i < s.length) {
                val c = s[i]
                when (c) {
                    '}' -> break
                    '{' -> { i++; flush(); out += items(); if (i < s.length) i++ }
                    '_', '^' -> {
                        i++; flush()
                        val arg = argument()
                        out += if (c == '_') MathItem.Sub(arg) else MathItem.Sup(arg)
                    }
                    '\\' -> { flush(); out += command() }
                    else -> { buf.append(c); i++ }
                }
            }
            flush()
            return out
        }

        /** One argument: {group}, \command or a single character. */
        fun argument(): List<MathItem> {
            if (i >= s.length) return emptyList()
            return when (s[i]) {
                '{' -> { i++; val g = items(); if (i < s.length) i++; g }
                '\\' -> command()
                else -> { val ch = s[i]; i++; listOf(MathItem.Run(ch.toString())) }
            }
        }

        fun command(): List<MathItem> {
            i++ // backslash
            if (i >= s.length) return emptyList()
            if (!s[i].isLetter()) {
                val ch = s[i]; i++
                return listOf(MathItem.Run(if (ch == ',' || ch == ';') " " else ch.toString()))
            }
            val start = i
            while (i < s.length && s[i].isLetter()) i++
            val name = s.substring(start, i)
            if (i < s.length && s[i] == ' ') i++ // a space only ends the command name
            return when (name) {
                "frac", "dfrac", "tfrac" -> { val num = argument(); listOf(MathItem.Frac(num, argument())) }
                "sqrt" -> listOf(MathItem.Sqrt(argument()))
                "overset", "stackrel" -> { val top = argument(); argument() + MathItem.Sup(top) }
                "text", "mathrm", "mathit", "mathbf", "operatorname" -> argument()
                "dot" -> argument() + MathItem.Run("̇")
                "bar", "overline" -> argument() + MathItem.Run("̅")
                else -> symbols[name]?.let { if (it.isEmpty()) emptyList() else listOf(MathItem.Run(it)) }
                    ?: listOf(MathItem.Run(name))
            }
        }
    }
}
