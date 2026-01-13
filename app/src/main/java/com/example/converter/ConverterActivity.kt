package com.example.converter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ConverterActivity : AppCompatActivity() {

    private lateinit var titleView: TextView
    private lateinit var spinner1: Spinner
    private lateinit var spinner2: Spinner
    private lateinit var swapBtn: Button
    private lateinit var inputVal: EditText
    private lateinit var resultView: TextView
    private lateinit var backBtn: Button

    private lateinit var btn0: Button
    private lateinit var btn1: Button
    private lateinit var btn2: Button
    private lateinit var btn3: Button
    private lateinit var btn4: Button
    private lateinit var btn5: Button
    private lateinit var btn6: Button
    private lateinit var btn7: Button
    private lateinit var btn8: Button
    private lateinit var btn9: Button
    private lateinit var btnDot: Button
    private lateinit var btnDel: Button
    private lateinit var btnClr: Button

    private lateinit var catId: String
    private lateinit var catName: String
    private lateinit var unitList: List<Unit>

    private var converting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_converter)

        catId = intent.getStringExtra("category_id") ?: ""
        catName = intent.getStringExtra("category_name") ?: ""

        titleView = findViewById(R.id.categoryTitle)
        spinner1 = findViewById(R.id.fromUnitSpinner)
        spinner2 = findViewById(R.id.toUnitSpinner)
        swapBtn = findViewById(R.id.swapButton)
        inputVal = findViewById(R.id.inputValue)
        resultView = findViewById(R.id.resultText)
        backBtn = findViewById(R.id.backButton)

        btn0 = findViewById(R.id.button0)
        btn1 = findViewById(R.id.button1)
        btn2 = findViewById(R.id.button2)
        btn3 = findViewById(R.id.button3)
        btn4 = findViewById(R.id.button4)
        btn5 = findViewById(R.id.button5)
        btn6 = findViewById(R.id.button6)
        btn7 = findViewById(R.id.button7)
        btn8 = findViewById(R.id.button8)
        btn9 = findViewById(R.id.button9)
        btnDot = findViewById(R.id.buttonComma)
        btnDel = findViewById(R.id.buttonBackspace)
        btnClr = findViewById(R.id.buttonClear)

        titleView.text = catName

        backBtn.setOnClickListener {
            onBackPressed()
        }

        if (catId.isEmpty()) {
            resultView.text = "Error: Category not specified"
        } else {
            unitList = UnitManager.getUnitsForCategory(catId)
            setupSpinners()
        }

        swapBtn.setOnClickListener {
            swapUnits()
        }

        if (catId.isEmpty() || unitList.isEmpty()) {
        } else {
            setupKeyboard()

            inputVal.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    if (!converting) {
                        if (s.toString().isNotEmpty()) {
                            performConversion()
                        } else {
                            resultView.text = "0"
                        }
                    }
                }
            })
        }
    }

    private fun setupKeyboard() {
        if (unitList.isEmpty()) {
            return
        }

        val digitBtns = mapOf(
            btn0 to "0",
            btn1 to "1",
            btn2 to "2",
            btn3 to "3",
            btn4 to "4",
            btn5 to "5",
            btn6 to "6",
            btn7 to "7",
            btn8 to "8",
            btn9 to "9"
        )

        digitBtns.forEach { (btn, digit) ->
            btn.setOnClickListener {
                appendToInput(digit)
            }
        }

        btnDot.setOnClickListener {
            appendToInput(".")
        }

        btnDel.setOnClickListener {
            val currentText = inputVal.text.toString()
            if (currentText.isNotEmpty()) {
                inputVal.setText(currentText.dropLast(1))
                inputVal.setSelection(inputVal.text.length)
            }
        }

        btnClr.setOnClickListener {
            inputVal.setText("")
            resultView.text = "0"
        }
    }

    private fun appendToInput(text: String) {
        val currentInput = inputVal.text.toString()
        val cursorPos = inputVal.selectionStart
        val newInput = if (cursorPos >= 0) {
            currentInput.substring(0, cursorPos) + text + currentInput.substring(cursorPos)
        } else {
            currentInput + text
        }

        if (isValidInput(newInput)) {
            inputVal.setText(newInput)
            inputVal.setSelection(if (cursorPos >= 0) cursorPos + 1 else newInput.length)
        }
    }

    private fun isValidInput(input: String): Boolean {
        if (input.isEmpty()) return true

        val dotCount = input.count { it == '.' || it == ',' }
        if (dotCount > 1) return false

        val validRegex = Regex("^[0-9.,]+$")
        if (!validRegex.matches(input)) return false

        if (input.endsWith(".") || input.endsWith(",")) {
            return false
        }

        if (input.startsWith(".") || input.startsWith(",")) {
            if (input.length > 1 && input[1].isDigit()) {
                return true
            }
            return false
        }

        if (input.contains(".,") || input.contains(",.")) {
            return false
        }

        return true
    }

    private fun setupSpinners() {
        if (unitList.isEmpty()) {
            resultView.text = "Error: No units found for category"
            return
        }

        val unitNames = unitList.map { it.name }.toTypedArray()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, unitNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinner1.adapter = adapter
        spinner2.adapter = adapter

        spinner1.setSelection(0)
        spinner2.setSelection(if (unitList.size > 1) 1 else 0)
    }

    private fun performConversion() {
        if (unitList.isEmpty()) {
            resultView.text = "Error: No units found"
            return
        }

        if (inputVal.text == null) {
            resultView.text = "Error: Cannot get input data"
            return
        }

        converting = true
        try {
            val inputText = inputVal.text.toString().trim()
            if (inputText.isEmpty()) {
                resultView.text = "0"
                return
            }

            val normalizedInput = inputText.replace(',', '.')
            val inputValueNum = normalizedInput.toDoubleOrNull()

            if (inputValueNum == null) {
                resultView.text = "Error: invalid number"
                return
            }

            if (inputValueNum.isInfinite() || inputValueNum.isNaN()) {
                resultView.text = "Error: invalid value"
                return
            }

            val fromUnitIndex = spinner1.selectedItemPosition
            val toUnitIndex = spinner2.selectedItemPosition

            if (fromUnitIndex < 0 || toUnitIndex < 0) {
                resultView.text = "Select units"
                return
            }

            if (fromUnitIndex >= unitList.size || toUnitIndex >= unitList.size) {
                resultView.text = "Invalid units"
                return
            }

            if (fromUnitIndex == toUnitIndex) {
                resultView.text = inputText
                return
            }

            val fromUnit = unitList[fromUnitIndex]
            val toUnit = unitList[toUnitIndex]

            val result = UnitManager.convertValue(inputValueNum, fromUnit, toUnit, catId)

            if (result.isInfinite() || result.isNaN()) {
                resultView.text = "Error: result out of range"
                return
            }

            val formattedResult = if (result % 1 == 0.0) {
                String.format("%.0f", result)
            } else {
                String.format("%.6f", result).trimEnd('0').trimEnd('.')
            }

            val displayResult = if (formattedResult.length > 15) {
                String.format("%.6g", result)
            } else {
                formattedResult
            }

            resultView.text = displayResult

        } catch (e: NumberFormatException) {
            resultView.text = "Error: invalid number"
        } catch (e: Exception) {
            resultView.text = "Error: ${e.message}"
        } finally {
            converting = false
        }
    }

    private fun swapUnits() {
        if (unitList.isEmpty()) {
            resultView.text = "Error: No units found for category"
            return
        }

        val fromUnitPos = spinner1.selectedItemPosition
        val toUnitPos = spinner2.selectedItemPosition

        if (fromUnitPos < 0 || toUnitPos < 0 || fromUnitPos >= unitList.size || toUnitPos >= unitList.size) {
            resultView.text = "Error: Invalid units"
            return
        }

        spinner1.setSelection(toUnitPos)
        spinner2.setSelection(fromUnitPos)

        performConversion()
    }
}