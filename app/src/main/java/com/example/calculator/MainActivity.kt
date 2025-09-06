package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private lateinit var tvPreviousExpression: TextView

    private lateinit var btnZero: AppCompatButton
    private lateinit var btnOne: AppCompatButton
    private lateinit var btnTwo: AppCompatButton
    private lateinit var btnThree: AppCompatButton
    private lateinit var btnFour: AppCompatButton
    private lateinit var btnFive: AppCompatButton
    private lateinit var btnSix: AppCompatButton
    private lateinit var btnSeven: AppCompatButton
    private lateinit var btnEight: AppCompatButton
    private lateinit var btnNine: AppCompatButton
    private lateinit var btnDot: AppCompatButton

    private lateinit var btnPlus: Button
    private lateinit var btnMinus: Button
    private lateinit var btnMultiplication: Button
    private lateinit var btnDivision: Button
    private lateinit var btnModulus: Button
    private lateinit var btnEqual: Button

    private lateinit var tvClear: AppCompatButton
    private lateinit var ibBack: ImageButton
    private lateinit var btnChangeSign: AppCompatButton

    private var currentInput = ""
    private var expression = mutableListOf<String>()
    private var result = "0"
    private var previousExpression = ""

    enum class Operator(val operatorStr: String) {
        PLUS("+"),
        MINUS("-"),
        MULTIPLY("x"),
        DIVIDE("/"),
        MODULUS("%")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupClickListeners()
        updateDisplay()
    }

    private fun initializeViews() {
        tvResult = findViewById(R.id.tvResult)
        tvPreviousExpression = findViewById(R.id.tvPreviousExpression)

        btnZero = findViewById(R.id.btnZero)
        btnOne = findViewById(R.id.btnOne)
        btnTwo = findViewById(R.id.btnTwo)
        btnThree = findViewById(R.id.btnThree)
        btnFour = findViewById(R.id.btnFour)
        btnFive = findViewById(R.id.btnFive)
        btnSix = findViewById(R.id.btnSix)
        btnSeven = findViewById(R.id.btnSeven)
        btnEight = findViewById(R.id.btnEight)
        btnNine = findViewById(R.id.btnNine)
        btnDot = findViewById(R.id.btnDot)

        btnPlus = findViewById(R.id.btnPlus)
        btnMinus = findViewById(R.id.btnMinus)
        btnMultiplication = findViewById(R.id.btnMultiplication)
        btnDivision = findViewById(R.id.btnDivision)
        btnModulus = findViewById(R.id.btnModulus)
        btnEqual = findViewById(R.id.btnEqual)

        tvClear = findViewById(R.id.tvClear)
        ibBack = findViewById(R.id.ibBack)
        btnChangeSign = findViewById(R.id.btn_changeSign)
    }

    private fun setupClickListeners() {
        val numberButtons = listOf(
            btnZero to "0", btnOne to "1", btnTwo to "2", btnThree to "3",
            btnFour to "4", btnFive to "5", btnSix to "6", btnSeven to "7",
            btnEight to "8", btnNine to "9"
        )

        numberButtons.forEach { (button, digit) ->
            button.setOnClickListener { addNumber(digit) }
        }

        btnDot.setOnClickListener { addNumber(".") }

        btnPlus.setOnClickListener { setOperator("+") }
        btnMinus.setOnClickListener { setOperator("-") }
        btnMultiplication.setOnClickListener { setOperator("x") }
        btnDivision.setOnClickListener { setOperator("/") }
        btnModulus.setOnClickListener { setOperator("%") }

        btnEqual.setOnClickListener { calculate() }

        tvClear.setOnClickListener { clear() }
        ibBack.setOnClickListener { backspace() }
        btnChangeSign.setOnClickListener { toggleSign() }
    }

    private fun addNumber(number: String) {
        if (number == "." && currentInput.contains(".")) return

        currentInput += number
        updateDisplay()
    }

    private fun setOperator(op: String) {
        if (currentInput.isEmpty() && expression.isEmpty()) return

        if (currentInput.isNotEmpty())
            expression.add(currentInput)
        currentInput = ""

        if (expression.isNotEmpty() && isOperator(expression.last()))
            expression[expression.lastIndex] = op
        else expression.add(op)

        updateDisplay()
    }

    private fun calculate() {
        if (currentInput.isNotEmpty()) expression.add(currentInput)

        if (expression.isEmpty()) return

        try {
            val calculationResult = evaluateExpression(expression.toList())
            result = calculationResult.toString()
            previousExpression = "${expression.joinToString(" ")} ="

            currentInput = result
            expression.clear()
        } catch (e: Exception) {
            result = "Error"
            clear()
        }

        updateDisplay()
    }

    private fun toggleSign() {
        if (currentInput.isEmpty() || currentInput == "0") return

        currentInput =
            if (currentInput.startsWith("-")) currentInput.drop(1) else "-$currentInput"

        updateDisplay()
    }

    private fun clear() {
        currentInput = ""
        expression.clear()
        result = "0"
        previousExpression = ""
        updateDisplay()
    }

    private fun backspace() {
        if (currentInput.isNotEmpty()) {
            currentInput = currentInput.dropLast(1)
            updateDisplay()
        }
    }

    private fun updateDisplay() {
        result = when {
            currentInput.isNotEmpty() -> buildDisplayString() + currentInput
            expression.isNotEmpty() -> buildDisplayString()
            else -> "0"
        }

        tvResult.text = result
        tvPreviousExpression.text = previousExpression
    }

    private fun buildDisplayString() =
        if (expression.isNotEmpty()) expression.joinToString(" ") + " " else ""

    private fun isOperator(token: String) = token in listOf("+", "-", "x", "/", "%")

    private fun evaluateExpression(tokens: List<String>): Double {
        if (tokens.isEmpty()) return 0.0

        val numbers = tokens.filterIndexed { index, _ -> index % 2 == 0 }.map { it.toDouble() }
            .toMutableList()
        val operators = tokens.filterIndexed { index, _ -> index % 2 == 1 }.toMutableList()

        processHighPriorityOperations(numbers, operators)
        return processLowPriorityOperations(numbers, operators)
    }

    private fun processHighPriorityOperations(
        numbers: MutableList<Double>,
        operators: MutableList<String>
    ) {
        var opIndex = 0
        while (opIndex < operators.size) {
            when (operators[opIndex]) {
                Operator.MULTIPLY.operatorStr -> {
                    performOperation(numbers, operators, opIndex) { firstNumber, secondNumber ->
                        firstNumber * secondNumber
                    }
                }

                Operator.DIVIDE.operatorStr -> {
                    performOperation(numbers, operators, opIndex) { firstNumber, secondNumber ->
                        if (secondNumber == 0.0) throw ArithmeticException("Division by zero")
                        firstNumber / secondNumber
                    }
                }

                Operator.MODULUS.operatorStr -> {
                    performOperation(numbers, operators, opIndex) { firstNumber, secondNumber ->
                        if (secondNumber == 0.0) throw ArithmeticException("Division by zero")
                        firstNumber % secondNumber
                    }
                }

                else -> opIndex++
            }
        }
    }

    private fun processLowPriorityOperations(
        numbers: MutableList<Double>,
        operators: MutableList<String>
    ): Double {
        var result = numbers[0]
        for (index in operators.indices) {
            when (operators[index]) {
                Operator.PLUS.operatorStr -> result += numbers[index + 1]
                Operator.MINUS.operatorStr -> result -= numbers[index + 1]
            }
        }
        return result
    }

    private fun performOperation(
        numbers: MutableList<Double>,
        operators: MutableList<String>,
        opIndex: Int,
        operation: (Double, Double) -> Double
    ) {
        val result = operation(numbers[opIndex], numbers[opIndex + 1])
        numbers[opIndex] = result
        numbers.removeAt(opIndex + 1)
        operators.removeAt(opIndex)
    }
}