package com.example.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

object MathEvaluator {

    sealed class EvalResult {
        data class Success(val value: Double, val formatted: String) : EvalResult()
        data class Error(val messageEs: String) : EvalResult()
    }

    fun evaluate(rawExpression: String, isDegree: Boolean = true): EvalResult {
        val cleaned = normalize(rawExpression)
        if (cleaned.isEmpty()) return EvalResult.Error("Vacío")

        val autoClosed = closeParentheses(cleaned)
        return try {
            val parser = Parser(autoClosed, isDegree)
            val value = parser.parseExpression()
            if (parser.pos < parser.input.length) {
                return EvalResult.Error("Sintaxis inválida")
            }
            if (value.isNaN()) return EvalResult.Error("Indefinido")
            if (value.isInfinite()) return EvalResult.Error("Infinito")
            val sanitized = if (abs(value) < 1e-13) 0.0 else value
            EvalResult.Success(sanitized, formatNumber(sanitized))
        } catch (e: ArithmeticException) {
            EvalResult.Error(e.message ?: "Error matemático")
        } catch (e: IllegalArgumentException) {
            EvalResult.Error(e.message ?: "Sintaxis inválida")
        } catch (e: Exception) {
            EvalResult.Error("Error")
        }
    }

    /** Returns formatted preview if expression can be cleanly evaluated, else null. */
    fun evaluatePreview(rawExpression: String, isDegree: Boolean = true): String? {
        val trimmed = rawExpression.trim()
        if (trimmed.isEmpty()) return null
        val last = trimmed.last()
        // Wait for operand if ending with an operator (except postfix ! or % or ))
        if (last in charArrayOf('+', '-', '×', '÷', '^', '*', '/', '(')) return null
        return when (val res = evaluate(trimmed, isDegree)) {
            is EvalResult.Success -> res.formatted
            is EvalResult.Error -> null
        }
    }

    private fun normalize(expr: String): String {
        val sb = StringBuilder()
        val s = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", "")
            .replace(" ", "")
        var i = 0
        while (i < s.length) {
            val c = s[i]
            // Insert implicit multiplication when appropriate
            if (i > 0) {
                val prev = s[i - 1]
                val prevIsVal = prev.isDigit() || prev == '.' || prev == ')' || prev == 'π' || prev == 'e' || prev == '!' || prev == '%'
                val currStartsVal = c == '(' || c == 'π' || c == '√' || c == '∛' || c.isLetter()
                // Avoid splitting scientific E notation like 1E5
                val isSciExponent = (prev == 'E' || prev == 'e') && (c.isDigit() || c == '+' || c == '-')
                if (prevIsVal && currStartsVal && !isSciExponent) {
                    val prevIsPartOfWord = prev.isLetter() && prev != 'π' && prev != 'e'
                    val prevStartsExp = prev == 'e' && s.startsWith("exp", i - 1)
                    val prevInWordEndingWithE = prev == 'e' && i >= 2 && s[i - 2].isLetter()
                    if (!prevIsPartOfWord && !prevStartsExp && !prevInWordEndingWithE) {
                        sb.append('*')
                    }
                }
            }
            sb.append(c)
            i++
        }
        return sb.toString()
    }

    private fun closeParentheses(expr: String): String {
        var open = 0
        for (c in expr) {
            if (c == '(') open++
            else if (c == ')') open--
        }
        return if (open > 0) expr + ")".repeat(open) else expr
    }

    fun formatNumber(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
        val clean = if (abs(value) < 1e-13) 0.0 else value
        val absVal = abs(clean)

        if (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-8)) {
            val sci = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))
            return sci.format(clean).replace("E", "×10^")
        }

        return try {
            val bd = BigDecimal(clean, MathContext(12, RoundingMode.HALF_UP))
                .stripTrailingZeros()
            val plain = bd.toPlainString()
            val parts = plain.split('.')
            val intPart = parts[0]
            val negative = intPart.startsWith("-")
            val digits = if (negative) intPart.substring(1) else intPart
            val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
            val sign = if (negative && (digits != "0" || parts.size > 1)) "-" else ""
            if (parts.size > 1) "$sign$grouped.${parts[1]}" else "$sign$grouped"
        } catch (_: Exception) {
            val df = DecimalFormat("#,##0.##########", DecimalFormatSymbols(Locale.US))
            df.format(clean)
        }
    }

    fun formatPlainCurrency(value: Double, decimals: Int = 2): String {
        if (value.isNaN() || value.isInfinite()) return "0.00"
        val pattern = if (decimals <= 0) "#,##0" else "#,##0.${"0".repeat(decimals)}"
        return DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).format(value)
    }

    private fun factorial(n: Double): Double {
        if (n < 0 || n != kotlin.math.floor(n)) throw ArithmeticException("Factorial inválido")
        if (n > 170) throw ArithmeticException("Desbordamiento")
        var result = 1.0
        var i = 2
        while (i <= n.toInt()) {
            result *= i
            i++
        }
        return result
    }

    private class Parser(val input: String, val isDegree: Boolean) {
        var pos = 0

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun eat(expected: Char): Boolean {
            if (peek() == expected) {
                pos++
                return true
            }
            return false
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    eat('+') -> x + parseTerm()
                    eat('-') -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (true) {
                x = when {
                    eat('*') -> x * parsePower()
                    eat('/') -> {
                        val denom = parsePower()
                        if (abs(denom) == 0.0) throw ArithmeticException("División entre 0")
                        x / denom
                    }
                    else -> return x
                }
            }
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            return if (eat('^')) {
                val exponent = parsePower() // right-associative
                base.pow(exponent)
            } else {
                base
            }
        }

        private fun parseUnary(): Double {
            if (eat('+')) return parseUnary()
            if (eat('-')) return -parseUnary()
            if (eat('√')) {
                val v = parseUnary()
                if (v < 0) throw ArithmeticException("Raíz negativa")
                return sqrt(v)
            }
            if (eat('∛')) {
                return cbrt(parseUnary())
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var x = parsePrimary()
            while (true) {
                x = when {
                    eat('!') -> factorial(x)
                    eat('%') -> x / 100.0
                    else -> return x
                }
            }
        }

        private fun parsePrimary(): Double {
            val c = peek() ?: throw IllegalArgumentException("Expresión incompleta")
            return when {
                c == '(' -> {
                    pos++
                    val v = parseExpression()
                    eat(')')
                    v
                }
                c == 'π' -> {
                    pos++
                    Math.PI
                }
                c.isDigit() || c == '.' -> parseNumber()
                c.isLetter() -> parseIdentifierOrFunction()
                else -> throw IllegalArgumentException("Símbolo inesperado")
            }
        }

        private fun parseNumber(): Double {
            val start = pos
            while (peek()?.let { it.isDigit() || it == '.' } == true) pos++
            // Handle scientific notation E+ / E-
            if (peek() == 'E') {
                val saved = pos
                pos++
                if (peek() == '+' || peek() == '-') pos++
                if (peek()?.isDigit() == true) {
                    while (peek()?.isDigit() == true) pos++
                } else {
                    pos = saved
                }
            }
            return input.substring(start, pos).toDoubleOrNull()
                ?: throw IllegalArgumentException("Número inválido")
        }

        private fun parseIdentifierOrFunction(): Double {
            val start = pos
            while (peek()?.isLetter() == true) pos++
            val name = input.substring(start, pos).lowercase(Locale.ROOT)
            if (name == "e") return Math.E
            if (name == "pi") return Math.PI

            val arg = if (eat('(')) {
                val inner = parseExpression()
                eat(')')
                inner
            } else {
                parseUnary()
            }

            val toRad = { deg: Double -> if (isDegree) Math.toRadians(deg) else deg }
            val fromRad = { rad: Double -> if (isDegree) Math.toDegrees(rad) else rad }

            return when (name) {
                "sin" -> sin(toRad(arg))
                "cos" -> cos(toRad(arg))
                "tan" -> {
                    val r = toRad(arg)
                    if (abs(cos(r)) < 1e-14) throw ArithmeticException("Indefinido")
                    tan(r)
                }
                "asin", "arcsin" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Dominio [-1, 1]")
                    fromRad(asin(arg))
                }
                "acos", "arccos" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Dominio [-1, 1]")
                    fromRad(acos(arg))
                }
                "atan", "arctan" -> fromRad(atan(arg))
                "sinh" -> sinh(arg)
                "cosh" -> cosh(arg)
                "tanh" -> tanh(arg)
                "ln" -> {
                    if (arg <= 0) throw ArithmeticException("Logaritmo inválido")
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0) throw ArithmeticException("Logaritmo inválido")
                    log10(arg)
                }
                "exp" -> exp(arg)
                "sqrt" -> {
                    if (arg < 0) throw ArithmeticException("Raíz negativa")
                    sqrt(arg)
                }
                "cbrt" -> cbrt(arg)
                "abs" -> abs(arg)
                else -> throw IllegalArgumentException("Función desconocida: $name")
            }
        }
    }
}
