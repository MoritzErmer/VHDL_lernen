package de.vhdllernen.app.logic

import de.vhdllernen.app.data.Check
import kotlin.math.abs

/** Evaluates the answers of quick self-tests (number and choice questions). */
object Checks {
    private val TIMES_TEN = Regex("[·*x×]10\\^")
    private val LEADING_TEN = Regex("^([-+]?)10\\^")
    private val NUMBER = Regex("^[-+]?(\\d+\\.?\\d*|\\.\\d+)(e[-+]?\\d+)?$")

    /**
     * Reads a number as typed on a phone: decimal comma or point, Unicode minus, 2·10^-3, 10^-3, 2e-3, 1/12.5.
     * A unit after the number is ignored ("0,5 s"). Returns null if it is no number.
     */
    fun number(input: String): Double? {
        var s = input.trim().replace('−', '-').replace('–', '-').replace(',', '.')
            .replace(" ", "").replace(" ", "").replace("{", "").replace("}", "").lowercase()
        s = s.trimEnd { !it.isDigit() && it != '.' }
        if (s.isEmpty()) return null
        s = LEADING_TEN.replace(s) { it.groupValues[1] + "1e" }.replace(TIMES_TEN, "e")
        val slash = s.indexOf('/')
        if (slash > 0) {
            val a = number(s.substring(0, slash)) ?: return null
            val b = number(s.substring(slash + 1)) ?: return null
            return if (b == 0.0) null else a / b
        }
        return if (NUMBER.matches(s)) s.toDoubleOrNull() else null
    }

    /** null: not a number; otherwise whether it lies within the tolerance. */
    fun numberRight(c: Check, input: String): Boolean? {
        val v = c.value ?: return null
        val x = number(input) ?: return null
        return abs(x - v) <= c.tol + abs(v) * 1e-9
    }

    fun choiceRight(c: Check, selected: Set<Int>): Boolean = selected == c.correct

    /** The expected number for display, with decimal comma: 0,08 s (±0,004). */
    fun format(v: Double): String {
        fun trim(s: String) = if ('.' in s) s.trimEnd('0').trimEnd('.') else s
        val plain = if (abs(v) >= 1e-3 && abs(v) < 1e6 || v == 0.0) trim("%.6f".format(java.util.Locale.ROOT, v))
        else {
            val (m, e) = "%.3e".format(java.util.Locale.ROOT, v).split('e')
            trim(m) + "·10^" + e.toInt()
        }
        return plain.replace('.', ',').replace('-', '−')
    }
}
