package com.example.calculatorapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.calculatorapp.databinding.ActivityMainBinding
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var operand1: BigDecimal? = null
    private var pendingOp: Char? = null
    private var entering: String = "0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateDisplay()

        with(binding) {
            btn0.setOnClickListener { appendDigit('0') }
            btn1.setOnClickListener { appendDigit('1') }
            btn2.setOnClickListener { appendDigit('2') }
            btn3.setOnClickListener { appendDigit('3') }
            btn4.setOnClickListener { appendDigit('4') }
            btn5.setOnClickListener { appendDigit('5') }
            btn6.setOnClickListener { appendDigit('6') }
            btn7.setOnClickListener { appendDigit('7') }
            btn8.setOnClickListener { appendDigit('8') }
            btn9.setOnClickListener { appendDigit('9') }

            btnAdd.setOnClickListener { selectOp('+') }
            btnSub.setOnClickListener { selectOp('-') }
            btnMul.setOnClickListener { selectOp('*') }
            btnDiv.setOnClickListener { selectOp('/') }
            btnEqual.setOnClickListener { performEquals() }

            btnC.setOnClickListener { clearAll() }
            btnCE.setOnClickListener { clearEntry() }
            btnBS.setOnClickListener { backspace() }
            btnNeg.setOnClickListener { toggleSign() }
        }
    }

    private fun appendDigit(ch: Char) {
        if (entering == "0") entering = ""
        if (entering == "-0") entering = "-"
        entering += ch
        updateDisplay()
    }

    private fun selectOp(op: Char) {
        val current = entering.toBigDecimalSafe()
        if (operand1 == null) {
            operand1 = current
        } else if (pendingOp != null) {
            operand1 = calculate(operand1!!, current, pendingOp!!)
        }
        pendingOp = op
        entering = "0"
        updateDisplay()
    }

    private fun performEquals() {
        val op = pendingOp ?: return updateDisplay()
        val left = operand1 ?: BigDecimal.ZERO
        val right = entering.toBigDecimalSafe()
        val result = calculate(left, right, op)
        operand1 = result
        pendingOp = null
        entering = "0"
        updateDisplay(result)
    }

    private fun calculate(a: BigDecimal, b: BigDecimal, op: Char): BigDecimal =
        try {
            when (op) {
                '+' -> a + b
                '-' -> a - b
                '*' -> a * b
                '/' -> if (b.compareTo(BigDecimal.ZERO) == 0)
                    showError("Error").let { BigDecimal.ZERO }
                else a.divide(b, 8, RoundingMode.HALF_UP).stripTrailingZeros()
                else -> a
            }
        } catch (_: Exception) { showError("Error"); BigDecimal.ZERO }

    private fun clearAll() { operand1 = null; pendingOp = null; entering = "0"; updateDisplay() }
    private fun clearEntry() { entering = "0"; updateDisplay() }
    private fun backspace() {
        entering = when {
            entering.length <= 1 -> "0"
            entering == "-0" -> "0"
            else -> entering.dropLast(1)
        }
        if (entering == "-" || entering.isEmpty()) entering = "0"
        updateDisplay()
    }
    private fun toggleSign() {
        entering = if (entering.startsWith("-")) entering.removePrefix("-")
        else if (entering == "0") "-0" else "-$entering"
        updateDisplay()
    }

    private fun updateDisplay(value: BigDecimal? = null) {
        binding.tvResult.text = (value?.toPlainString() ?: entering)
    }
    private fun showError(msg: String) { binding.tvResult.text = msg }

    private fun String.toBigDecimalSafe(): BigDecimal =
        try { if (this == "-0") BigDecimal.ZERO.negate() else BigDecimal(this) }
        catch (_: Exception) { BigDecimal.ZERO }
}
