package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

object MathExpressionEvaluator {

    fun evaluate(rawExpression: String): Double? {
        val cleaned = preprocess(rawExpression)
        if (cleaned.isBlank()) return null
        return try {
            val parser = Parser(cleaned)
            val result = parser.parseExpression()
            parser.skipWhitespace()
            if (parser.isAtEnd() && result.isFinite()) result else null
        } catch (_: Exception) {
            null
        }
    }

    private fun preprocess(input: String): String {
        var s = input
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace(",", "")
            .replace("π", PI.toString())
            .replace(" ", "")

        // Auto-close unmatched opening parentheses for live preview
        val openCount = s.count { it == '(' }
        val closeCount = s.count { it == ')' }
        if (openCount > closeCount) {
            s += ")".repeat(openCount - closeCount)
        }

        // Insert implicit multiplication: 2(3) -> 2*(3), )( -> )*(, 2√9 -> 2*√9
        val out = StringBuilder()
        for (i in s.indices) {
            val c = s[i]
            if (i > 0) {
                val prev = s[i - 1]
                val prevEndsValue = prev.isDigit() || prev == ')' || prev == '%'
                val currStartsGroup = c == '(' || c == '√'
                if (prevEndsValue && currStartsGroup) {
                    out.append('*')
                } else if (prev == ')' && c.isDigit()) {
                    out.append('*')
                }
            }
            out.append(c)
        }
        return out.toString()
    }

    fun formatResult(value: Double, decimalPlaces: Int = 4, trimTrailingZeros: Boolean = true): String {
        if (!value.isFinite()) return "Error"
        val safeVal = if (abs(value) < 1e-12) 0.0 else value
        val absVal = abs(safeVal)

        if (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-7)) {
            return String.format(Locale.US, "%.${decimalPlaces.coerceIn(2, 6)}E", safeVal)
        }

        val pattern = buildString {
            append("#,##0")
            if (decimalPlaces > 0) {
                append(".")
                val ch = if (trimTrailingZeros) '#' else '0'
                repeat(decimalPlaces) { append(ch) }
            }
        }
        val df = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
        return df.format(safeVal)
    }

    fun formatPlain(value: Double, decimalPlaces: Int = 4): String {
        if (!value.isFinite()) return ""
        val safeVal = if (abs(value) < 1e-12) 0.0 else value
        val formatted = String.format(Locale.US, "%.${decimalPlaces}f", safeVal)
        return if (formatted.contains('.')) {
            formatted.trimEnd('0').trimEnd('.')
        } else {
            formatted
        }
    }

    private class Parser(private val src: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= src.length

        fun skipWhitespace() {
            while (!isAtEnd() && src[pos].isWhitespace()) pos++
        }

        private fun peek(): Char? = if (!isAtEnd()) src[pos] else null

        private fun consume(): Char = src[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (!isAtEnd()) {
                skipWhitespace()
                when (peek()) {
                    '+' -> {
                        consume()
                        left += parseTerm()
                    }
                    '-' -> {
                        consume()
                        left -= parseTerm()
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parsePower()
            while (!isAtEnd()) {
                skipWhitespace()
                when (peek()) {
                    '*' -> {
                        consume()
                        left *= parsePower()
                    }
                    '/' -> {
                        consume()
                        val right = parsePower()
                        if (abs(right) < 1e-15) throw ArithmeticException("Division by zero")
                        left /= right
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parsePower(): Double {
            var base = parseUnary()
            skipWhitespace()
            if (peek() == '^') {
                consume()
                val exp = parsePower()
                base = base.pow(exp)
            }
            return base
        }

        private fun parseUnary(): Double {
            skipWhitespace()
            return when (peek()) {
                '+' -> {
                    consume()
                    parseUnary()
                }
                '-' -> {
                    consume()
                    -parseUnary()
                }
                '√' -> {
                    consume()
                    val v = parseUnary()
                    if (v < 0.0) throw ArithmeticException("Negative sqrt")
                    sqrt(v)
                }
                else -> parsePostfix()
            }
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (peek() == '%') {
                consume()
                value /= 100.0
            }
            return value
        }

        private fun parsePrimary(): Double {
            skipWhitespace()
            if (peek() == '(') {
                consume()
                val inner = parseExpression()
                skipWhitespace()
                if (peek() == ')') consume()
                return inner
            }
            val start = pos
            while (!isAtEnd() && (src[pos].isDigit() || src[pos] == '.')) {
                pos++
            }
            if (start == pos) throw IllegalArgumentException("Unexpected char")
            return src.substring(start, pos).toDouble()
        }
    }
}
