package io.github.mariuszprzeczek.calculator

import kotlin.math.pow
import kotlin.math.sqrt

fun calculate(text: String): Double = Evaluator(tokenize(text)).evaluate()

class Evaluator(private val tokens: List<Token>) {
    private var pos = 0

    private fun expression(): Double {
        var value = term()
        while (pos < tokens.size) {
            val t = tokens[pos]
            if (t !is Token.Operator || t.symbol !in "+-") break
            pos++
            val right = term()
            value = if (t.symbol == '+') value + right else value - right
        }
        return value
    }

    private fun term(): Double {
        var value = power()
        while (pos < tokens.size) {
            val t = tokens[pos]
            if (t !is Token.Operator || t.symbol !in "×÷") break
            pos++
            val right = power()
            value = if (t.symbol == '×') value * right else value / right
        }
        return value
    }

    private fun factor(): Double {
        val t = tokens.getOrNull(pos++) ?: error("Unexpected end")
        return when (t) {
            is Token.Number -> t.value
            Token.Operator('-') -> -(power())
            Token.Operator('√') -> sqrt(power())
            Token.OpenBracket -> {
                val inside = expression()
                if (tokens.getOrNull(pos++) != Token.CloseBracket) error("Missing )")
                inside
            }

            else -> error("Unexpected $t")
        }
    }

    private fun power(): Double {
        val base = factor()
        val t = tokens.getOrNull(pos)
        if (t != Token.Operator('^')) return base
        pos++
        val exponent = power()
        return base.pow(exponent)
    }

    fun evaluate(): Double {
        val result = expression()
        return if (pos < tokens.size) error("Unexpected ${tokens[pos]}")
        else result
    }
}