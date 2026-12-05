package io.github.mariuszprzeczek.calculator

import android.util.Log.d
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.util.Locale
import kotlin.math.abs

class CalculatorViewModel : ViewModel() {
    var uiState by mutableStateOf(CalculatorUiState())
        private set

    fun onDigit(d: Int) {
        if (uiState.justEvaluated) {
            setExpression(d.toString())
            return
        }
        val last = uiState.expression.lastOrNull()
        if (last != null && last in ")π") return
        val current = uiState.expression.takeLastWhile { it.isDigit() || it == '.' }
        if (current.filter { it.isDigit() }.length >= 15) return
        val base = if (current == "0") uiState.expression.dropLast(1) else uiState.expression
        setExpression(base + d)
    }

    fun onDecimal() {
        val last = uiState.expression.lastOrNull()
        if (uiState.justEvaluated || last == null) {
            setExpression("0.")
            return
        }
        if (last in "+-×÷(√^") {
            setExpression(uiState.expression + "0.")
            return
        }
        val current = uiState.expression.takeLastWhile { it.isDigit() || it == '.' }
        if (last in ")π" || current.any { it == '.' }) return
        setExpression(uiState.expression + ".")
    }

    fun onOperator(op: Char) {
        val last = uiState.expression.lastOrNull()
            ?: if (op == '-') {
                setExpression(op.toString())
                return
            } else return
        if (uiState.expression == "Error") return
        if (last in "(^√") {
            if (op == '-') {
                setExpression(uiState.expression + op)
                return
            } else return
        }
        val base = when {
            op == '-' && last == '-' -> return
            op in "+×÷^" && endsWithSign(uiState.expression) -> return
            op == '-' && last in "×÷" -> uiState.expression
            last.isDigit() || last in ".)π" -> uiState.expression
            else -> uiState.expression.dropLast(1)
        }
        setExpression(base + op)
    }

    fun onOpenBracket() {
        if (uiState.justEvaluated) {
            setExpression("(")
            return
        }
        val last = uiState.expression.lastOrNull()
        if (last != null && last !in "+-×÷(√^") return
        setExpression(uiState.expression + "(")
    }

    fun onCloseBracket() {
        val last = uiState.expression.lastOrNull() ?: return
        if (last != ')' && last !in '0'..'9' && last != 'π') return
        val openBrackets = uiState.expression.count { it == '(' }
        val closedBrackets = uiState.expression.count { it == ')' }
        if (openBrackets - closedBrackets < 1) return
        setExpression(uiState.expression + ")")
    }

    fun onEquals() {
        val result = try {
            calculate(uiState.expression)
        } catch (e: IllegalStateException) {
            return
        }
        uiState = CalculatorUiState(
            expression = format(result),
            scientific = uiState.scientific,
            justEvaluated = true
        )
    }

    private fun format(result: Double): String = when {
        result.isInfinite() -> "Error"
        result.isNaN() -> "Error"
        abs(result) >= 1e15 -> "Error"
        else -> {
            val output = String.format(Locale.US, "%.10f", result).trimEnd('0').trimEnd('.')
            if (output == "-0") "0"
            else output
        }
    }

    fun onClear() {
        uiState = CalculatorUiState(scientific = uiState.scientific)
    }

    fun onToggleMode() {
        uiState = uiState.copy(scientific = !uiState.scientific)
    }

    fun onBackspace() {
        if (uiState.justEvaluated) return
        setExpression(uiState.expression.dropLast(1))
    }

    fun onSqrt() {
        if (uiState.justEvaluated) {
            setExpression("√")
            return
        }
        val last = uiState.expression.lastOrNull()
        if (last != null && (last  in ".)π" || last.isDigit())) return
        val base = if (uiState.expression == "0") uiState.expression.dropLast(1) else uiState.expression
        setExpression("$base√")
    }

    fun onPi() {
        if (uiState.justEvaluated) {
            setExpression("π")
            return
        }
        val last = uiState.expression.lastOrNull()
        if (last != null && (last  in ".)π" || last.isDigit())) return
        val base = if (uiState.expression == "0") uiState.expression.dropLast(1) else uiState.expression
        setExpression(base + "π")
    }

    private fun preview(text: String): String {
        try {
            if (text.none { it in "+-×÷√^" }) return ""
            if (text.first() == '-' && text.count { it in "+-×÷√" } == 1) return ""
            var result = text.trimEnd('+', '-', '×', '÷', '(', '√', '^')
            val openBrackets = result.count { it == '(' }
            val closedBrackets = result.count { it == ')' }
            result += ")".repeat(openBrackets - closedBrackets)
            result = format(calculate(result))
            return result
        } catch (e: IllegalStateException) {
            return ""
        }
    }

    private fun setExpression(text: String) {
        uiState = CalculatorUiState(
            expression = text,
            result = preview(text),
            scientific = uiState.scientific
        )
    }

    private fun endsWithSign(text: String): Boolean {
        if (text.lastOrNull() != '-') return false
        val before = text.dropLast(1).lastOrNull()
        return before == null || before in "(×÷^√"
    }
}