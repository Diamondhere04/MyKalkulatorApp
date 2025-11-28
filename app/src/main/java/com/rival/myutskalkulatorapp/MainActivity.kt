package com.rival.myutskalkulatorapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var display: TextView
    private lateinit var history: TextView

    private var expression = ""   // seluruh ekspresi: 2+3×5÷2
    private var lastResult = ""    // hasil terakhir

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val root: View = findViewById(R.id.gridButton)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val sb = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sb.left, sb.top, sb.right, sb.bottom)
            insets
        }

        display = findViewById(R.id.tvDisplay)
        history = findViewById(R.id.tvHistory)

        display.text = "0"

        // ANGKA 0–9
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        for (id in numberButtons) {
            findViewById<Button>(id).setOnClickListener {
                val num = (it as Button).text.toString()
                expression += num
                updateDisplay()
            }
        }

        // 00
        findViewById<Button>(R.id.btn00).setOnClickListener {
            if (expression.isNotEmpty()) {
                expression += "00"
                updateDisplay()
            }
        }

        // COMMA
        findViewById<Button>(R.id.btnComma).setOnClickListener {
            if (expression.isEmpty() || !lastToken().contains(",")) {
                expression += if (lastToken().isEmpty()) "0," else ","
                updateDisplay()
            }
        }

        // OPERATOR
        findViewById<Button>(R.id.btnPlus).setOnClickListener { addOp("+") }
        findViewById<Button>(R.id.btnMinus).setOnClickListener { addOp("-") }
        findViewById<Button>(R.id.btnMul).setOnClickListener { addOp("×") }
        findViewById<Button>(R.id.btnDiv).setOnClickListener { addOp("÷") }

        // PERCENT
        findViewById<Button>(R.id.btnPercent).setOnClickListener {
            applyPercent()
        }

        // AC
        findViewById<Button>(R.id.btnAC).setOnClickListener {
            expression = ""
            lastResult = ""
            display.text = "0"
            history.text = ""
        }

        // DEL
        findViewById<Button>(R.id.btnDel).setOnClickListener {
            if (expression.isNotEmpty()) {
                expression = expression.dropLast(1)
                updateDisplay()
            }
        }

        // EQUAL
        findViewById<Button>(R.id.btnEqual).setOnClickListener {
            calculateFinal()
        }
    }

    // ==========================================
    // Tambah operator dgn validasi
    // ==========================================
    private fun addOp(op: String) {
        if (expression.isEmpty()) return
        val last = expression.last()

        if (last in listOf('+', '-', '×', '÷')) {
            expression = expression.dropLast(1) + op
        } else {
            expression += op
        }
        updateDisplay()
    }

    // ==========================================
    // Ambil token terakhir
    // ==========================================
    private fun lastToken(): String {
        val ops = listOf("+", "-", "×", "÷")
        var temp = ""
        for (ch in expression.reversed()) {
            if (ops.contains(ch.toString())) break
            temp = ch + temp
        }
        return temp
    }

    // ==========================================
    // Percent
    // ==========================================
    private fun applyPercent() {
        val tok = lastToken()
        if (tok.isEmpty()) return

        val num = tok.replace(",", ".").toDouble()
        val res = num / 100.0

        expression = expression.dropLast(tok.length) + formatNumber(res)
        updateDisplay()
    }

    // ==========================================
    // Update display & live history
    // ==========================================
    private fun updateDisplay() {
        val show = expression.replace(".", ",")
        display.text = if (show.isEmpty()) "0" else show

        val live = evaluate(expression, forHistory = true)
        if (live != null) {
            history.text = "= ${formatNumber(live)}"
        }
    }

    // ==========================================
    // Tekan "="
    // ==========================================
    private fun calculateFinal() {
        val result = evaluate(expression)
        if (result == null) {
            display.text = "Error"
            return
        }

        val formatted = formatNumber(result)
        history.text = "$expression = $formatted"

        display.text = formatted
        expression = formatted.replace(",", ".")
        lastResult = expression
    }

    // ==========================================
    // Evaluasi ekspresi lengkap
    // ==========================================
    private fun evaluate(expr: String, forHistory: Boolean = false): Double? {
        if (expr.isEmpty()) return null

        try {
            // Pisahkan angka & operator
            val numbers = mutableListOf<Double>()
            val ops = mutableListOf<Char>()

            var temp = ""
            for (c in expr) {
                if (c in listOf('+', '-', '×', '÷')) {
                    numbers.add(temp.replace(",", ".").toDouble())
                    ops.add(c)
                    temp = ""
                } else {
                    temp += c
                }
            }
            numbers.add(temp.replace(",", ".").toDouble())

            // PRIORITAS: × dan ÷ terlebih dahulu
            var i = 0
            while (i < ops.size) {
                if (ops[i] == '×' || ops[i] == '÷') {
                    val a = numbers[i]
                    val b = numbers[i + 1]
                    val r = if (ops[i] == '×') a * b else a / b
                    numbers[i] = r
                    numbers.removeAt(i + 1)
                    ops.removeAt(i)
                } else {
                    i++
                }
            }

            // Lanjut + dan -
            var result = numbers[0]
            for (j in ops.indices) {
                result = if (ops[j] == '+') {
                    result + numbers[j + 1]
                } else {
                    result - numbers[j + 1]
                }
            }

            return result
        } catch (e: Exception) {
            return null
        }
    }

    // ==========================================
    // Format angka
    // ==========================================
    private fun formatNumber(v: Double): String {
        return if (v % 1.0 == 0.0) {
            v.toLong().toString()
        } else {
            v.toString().replace(".", ",")
        }
    }
}
