package com.example.pz9

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Тёмные цвета калькулятора (как во встроенном калькуляторе смартфона)
val BgColor = Color(0xFF202124)
val DisplayColor = Color(0xFFE8EAED)
val NumColor = Color(0xFF3C4043)
val FuncColor = Color(0xFF5F6368)
val AccentColor = Color(0xFFF9AB00)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = BgColor,
                    surface = BgColor
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgColor
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf(0.0) }
    var operation by remember { mutableStateOf("") }
    var isNewNumber by remember { mutableStateOf(true) }

    fun inputNumber(number: String) {
        if (isNewNumber) {
            display = if (number == ".") "0." else number
            isNewNumber = false
        } else {
            if (number == "." && display.contains(".")) return
            // не даём ввести больше 12 цифр, чтобы число не выходило за экран
            if (display.length >= 12) return
            display = if (display == "0") number else display + number
        }
    }

    // формат результата: без лишних нулей
    fun formatResult(value: Double): String {
        return if (value % 1.0 == 0.0 && kotlin.math.abs(value) < 1e12) {
            value.toLong().toString()
        } else {
            val rounded = kotlin.math.round(value * 1e10) / 1e10
            rounded.toString()
        }
    }

    fun selectOperation(op: String) {
        // если операция нажата при уже введённом втором числе — считаем промежуточный результат
        if (operation.isNotEmpty() && !isNewNumber) {
            calculate()
        }
        firstNumber = display.toDoubleOrNull() ?: 0.0
        operation = op
        isNewNumber = true
    }

    fun calculate() {
        val secondNumber = display.toDoubleOrNull() ?: 0.0
        val result = when (operation) {
            "+" -> firstNumber + secondNumber
            "-" -> firstNumber - secondNumber
            "*" -> firstNumber * secondNumber
            "/" -> {
                if (secondNumber == 0.0) {
                    // проверка ошибок: деление на ноль
                    display = "Ошибка: деление на 0"
                    operation = ""
                    isNewNumber = true
                    return
                }
                firstNumber / secondNumber
            }
            else -> secondNumber
        }
        display = formatResult(result)
        operation = ""
        isNewNumber = true
    }

    // особая функция: расчёт процентов
    fun percent() {
        val number = display.toDoubleOrNull() ?: return
        display = formatResult(number / 100.0)
        isNewNumber = true
    }

    fun clear() {
        display = "0"
        firstNumber = 0.0
        operation = ""
        isNewNumber = true
    }

    fun backspace() {
        if (isNewNumber) return
        if (display == "Ошибка: деление на 0") {
            clear()
            return
        }
        display = if (display.length > 1) display.dropLast(1) else "0"
    }

    val rows = listOf(
        listOf("C", "⌫", "%", "/"),
        listOf("7", "8", "9", "*"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .padding(20.dp)
    ) {
        Text(
            text = display,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .wrapContentHeight(Alignment.CenterVertically),
            fontSize = 48.sp,
            fontWeight = FontWeight.Light,
            color = DisplayColor,
            textAlign = TextAlign.End,
            maxLines = 1
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { symbol ->
                    val bg = when (symbol) {
                        "/", "*", "-", "+", "=", "%" -> AccentColor
                        "C", "⌫" -> FuncColor
                        else -> NumColor
                    }
                    val fg = when (symbol) {
                        "/", "*", "-", "+", "=", "%" -> Color(0xFF202124)
                        else -> Color.White
                    }
                    CalcButton(
                        text = symbol,
                        modifier = Modifier.weight(1f),
                        bg = bg,
                        contentColor = fg,
                        onClick = {
                            when (symbol) {
                                "+", "-", "*", "/" -> selectOperation(symbol)
                                "=" -> calculate()
                                "%" -> percent()
                                "C" -> clear()
                                "⌫" -> backspace()
                                "." -> inputNumber(".")
                                else -> inputNumber(symbol)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalcButton(
    text: String,
    modifier: Modifier = Modifier,
    bg: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text = text, fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}
