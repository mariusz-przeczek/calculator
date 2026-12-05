package io.github.mariuszprzeczek.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.mariuszprzeczek.calculator.ui.theme.CalculatorTheme

@Composable
fun CalculatorDisplay(
    state: CalculatorUiState,
    onDigit: (Int) -> Unit,
    onOperator: (Char) -> Unit,
    onEquals: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onOpenBracket: () -> Unit,
    onCloseBracket: () -> Unit,
    onDecimal: () -> Unit,
    onToggleMode: () -> Unit,
    onSqrt: () -> Unit,
    onPi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                fontSize = if (state.display.length > 9) 36.sp else 64.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
                text = state.display,
                maxLines = 1
            )
            TextButton(onClick = onBackspace) {
                Text("⌫", fontSize = 28.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                fontSize = if (state.display.length > 9) 24.sp else 36.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                text = state.result,
                maxLines = 1
            )
        }
        if (state.scientific) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcButton("π", onPi, color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.weight(1f))
                CalcButton("√", onSqrt, color = MaterialTheme.colorScheme.tertiary)
                CalcButton("^", { onOperator('^') }, color = MaterialTheme.colorScheme.tertiary)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("C", onClear, color = MaterialTheme.colorScheme.secondary)
            CalcButton("(", onOpenBracket, color = MaterialTheme.colorScheme.secondary)
            CalcButton(")", onCloseBracket, color = MaterialTheme.colorScheme.secondary)
            CalcButton("÷", { onOperator('÷') }, color = MaterialTheme.colorScheme.tertiary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("7", { onDigit(7) })
            CalcButton("8", { onDigit(8) })
            CalcButton("9", { onDigit(9) })
            CalcButton("×", { onOperator('×') }, color = MaterialTheme.colorScheme.tertiary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("4", { onDigit(4) })
            CalcButton("5", { onDigit(5) })
            CalcButton("6", { onDigit(6) })
            CalcButton("-", { onOperator('-') }, color = MaterialTheme.colorScheme.tertiary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("1", { onDigit(1) })
            CalcButton("2", { onDigit(2) })
            CalcButton("3", { onDigit(3) })
            CalcButton("+", { onOperator('+') }, color = MaterialTheme.colorScheme.tertiary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton(".", onDecimal, color = MaterialTheme.colorScheme.secondary)
            CalcButton("0", { onDigit(0) })
            CalcButton(
                "SCI",
                onToggleMode,
                if (state.scientific) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
            )
            CalcButton("=", onEquals, color = MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier, viewModel: CalculatorViewModel = viewModel()) {
    CalculatorDisplay(
        state = viewModel.uiState,
        onDigit = viewModel::onDigit,
        onOperator = viewModel::onOperator,
        onEquals = viewModel::onEquals,
        onClear = viewModel::onClear,
        onBackspace = viewModel::onBackspace,
        onOpenBracket = viewModel::onOpenBracket,
        onCloseBracket = viewModel::onCloseBracket,
        onDecimal = viewModel::onDecimal,
        onToggleMode = viewModel::onToggleMode,
        onSqrt = viewModel::onSqrt,
        onPi = viewModel::onPi,
        modifier = modifier
    )
}

@Composable
fun RowScope.CalcButton(
    label: String, onClick: () -> Unit, color: Color = MaterialTheme.colorScheme.primary
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) { Text(label, fontSize = 22.sp) }
}

@Preview(showBackground = true)
@Composable
fun CalculatorScreenPreview() {
    CalculatorTheme {
        CalculatorDisplay(
            state = CalculatorUiState(
                expression = "1234567890+1",
                result = "1234567891",
                scientific = true
            ),
            onDigit = {},
            onOperator = {},
            onEquals = {},
            onBackspace = {},
            onClear = {},
            onOpenBracket = {},
            onDecimal = {},
            onToggleMode = {},
            onSqrt = {},
            onPi = {},
            onCloseBracket = {})
    }
}