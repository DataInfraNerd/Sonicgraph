package com.sonicgraph.features.composer.domain

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.pow

/**
 * A pure Kotlin math parser using recursive descent.
 * Supports: +, -, *, /, ^, sin, cos, tan, PI, and variable 't'.
 */
class EquationParser {

    private interface Expr {
        fun eval(t: Double): Double
    }

    fun parseAndGenerate(equation: String, durationSeconds: Float, sampleRate: Int = 44100): FloatArray {
        val expr = try {
            parse(equation)
        } catch (e: Exception) {
            // Fallback to silence on error
            Constant(0.0)
        }

        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = FloatArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            buffer[i] = expr.eval(t).toFloat().coerceIn(-1f, 1f)
        }
        return buffer
    }

    private fun parse(equation: String): Expr {
        val tokens = tokenize(equation)
        val parser = Parser(tokens)
        return parser.parseExpression()
    }

    private fun tokenize(text: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c.isWhitespace() -> i++
                c == '(' || c == ')' || c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    tokens.add(c.toString())
                    i++
                }
                c.isLetter() -> {
                    val start = i
                    while (i < text.length && text[i].isLetter()) i++
                    tokens.add(text.substring(start, i))
                }
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < text.length && (text[i].isDigit() || text[i] == '.')) i++
                    tokens.add(text.substring(start, i))
                }
                else -> i++ // Skip unknown
            }
        }
        return tokens
    }

    // --- AST Nodes ---
    private data class Constant(val value: Double) : Expr {
        override fun eval(t: Double) = value
    }

    private object VariableT : Expr {
        override fun eval(t: Double) = t
    }

    private data class BinaryOp(val left: Expr, val right: Expr, val op: Char) : Expr {
        override fun eval(t: Double): Double {
            val l = left.eval(t)
            val r = right.eval(t)
            return when (op) {
                '+' -> l + r
                '-' -> l - r
                '*' -> l * r
                '/' -> if (r == 0.0) 0.0 else l / r
                '^' -> l.pow(r)
                else -> 0.0
            }
        }
    }

    private data class FunctionCall(val name: String, val arg: Expr) : Expr {
        override fun eval(t: Double): Double {
            val v = arg.eval(t)
            return when (name) {
                "sin" -> sin(v)
                "cos" -> cos(v)
                "tan" -> kotlin.math.tan(v)
                "abs" -> kotlin.math.abs(v)
                else -> v
            }
        }
    }

    // --- Recursive Descent Parser ---
    private class Parser(private val tokens: List<String>) {
        private var pos = 0

        fun parseExpression(): Expr {
            var left = parseTerm()
            while (match("+", "-")) {
                val op = tokens[pos - 1][0]
                val right = parseTerm()
                left = BinaryOp(left, right, op)
            }
            return left
        }

        private fun parseTerm(): Expr {
            var left = parseFactor()
            while (match("*", "/")) {
                val op = tokens[pos - 1][0]
                val right = parseFactor()
                left = BinaryOp(left, right, op)
            }
            return left
        }

        private fun parseFactor(): Expr {
            if (match("(")) {
                val expr = parseExpression()
                consume(")")
                return expr
            }
            
            val token = peek()
            if (token != null) {
                if (token.toDoubleOrNull() != null) {
                    pos++
                    return Constant(token.toDouble())
                }
                if (token == "t") {
                    pos++
                    return VariableT
                }
                if (token == "PI") {
                    pos++
                    return Constant(PI)
                }
                if (token == "sin" || token == "cos" || token == "tan" || token == "abs") {
                    pos++
                    consume("(")
                    val arg = parseExpression()
                    consume(")")
                    return FunctionCall(token, arg)
                }
                // Handle unary minus
                if (token == "-") {
                    pos++
                    return BinaryOp(Constant(0.0), parseFactor(), '-')
                }
            }
            
            // Fallback or error
            pos++ 
            return Constant(0.0)
        }

        private fun match(vararg types: String): Boolean {
            val token = peek()
            if (token != null && token in types) {
                pos++
                return true
            }
            return false
        }

        private fun consume(type: String) {
            if (peek() == type) pos++
        }

        private fun peek(): String? = if (pos < tokens.size) tokens[pos] else null
    }
}
