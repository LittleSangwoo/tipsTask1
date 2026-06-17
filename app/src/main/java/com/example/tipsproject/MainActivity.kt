package com.example.tipsproject


import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.round

class MainActivity : AppCompatActivity() {

    // Объявление полей (аналог полей класса в C#)
    private lateinit var etBillAmount: EditText
    private lateinit var etTipPercent: EditText
    private lateinit var etPeopleCount: EditText
    private lateinit var rgRounding: RadioGroup
    private lateinit var btnCalculate: Button
    private lateinit var tvError: TextView
    private lateinit var llResults: LinearLayout
    private lateinit var tvResultTip: TextView
    private lateinit var tvResultTotal: TextView
    private lateinit var tvResultPerPerson: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

// Инициализация UI элементов (аналог Binding, но через Find)
        etBillAmount = findViewById(R.id.etBillAmount)
        etTipPercent = findViewById(R.id.etTipPercent)
        etPeopleCount = findViewById(R.id.etPeopleCount)
        rgRounding = findViewById(R.id.rgRounding)
        btnCalculate = findViewById(R.id.btnCalculate)
        tvError = findViewById(R.id.tvError)
        llResults = findViewById(R.id.llResults)
        tvResultTip = findViewById(R.id.tvResultTip)
        tvResultTotal = findViewById(R.id.tvResultTotal)
        tvResultPerPerson = findViewById(R.id.tvResultPerPerson)

// Подписка на событие клика
        btnCalculate.setOnClickListener { calculate() }
    }

    private fun calculate() {
// Скрываем ошибки и результаты перед новым расчетом
        tvError.visibility = View.GONE
        llResults.visibility = View.GONE

// 1. Валидация суммы счета
        val billStr = etBillAmount.text.toString().trim()
        if (billStr.isEmpty()) {
            showError("Пожалуйста, введите сумму счета.")
            return
        }
        val billAmount = billStr.toDoubleOrNull()
        if (billAmount == null || billAmount < 0) {
            showError("Сумма счета должна быть положительным числом.")
            return
        }

// 2. Валидация процента чаевых (с дефолтным значением)
        val tipStr = etTipPercent.text.toString().trim()
        val tipPercent = if (tipStr.isEmpty()) 15 else tipStr.toIntOrNull()

        if (tipPercent == null || tipPercent !in 5..30) {
            showError("Процент чаевых должен быть целым числом от 5 до 30.")
            return
        }

// 3. Валидация количества человек (с дефолтным значением)
        val peopleStr = etPeopleCount.text.toString().trim()
        val peopleCount = if (peopleStr.isEmpty()) 1 else peopleStr.toIntOrNull()

        if (peopleCount == null || peopleCount !in 1..20) {
            showError("Количество человек должно быть целым числом от 1 до 20.")
            return
        }

// 4. Расчет чаевых (базовый)
        val rawTipAmount = billAmount * (tipPercent / 100.0)

// 5. Применение округления
        val finalTipAmount = when (rgRounding.checkedRadioButtonId) {
            R.id.rbRoundUp -> ceil(rawTipAmount)
            R.id.rbRoundDown -> floor(rawTipAmount)
            R.id.rbRoundNearest -> round(rawTipAmount)
            else -> rawTipAmount
        }

// 6. Расчет итоговых сумм
        val totalAmount = billAmount + finalTipAmount
        val perPersonAmount = totalAmount / peopleCount

// 7. Вывод результатов с форматированием (%.2f гарантирует 2 знака после запятой)
        tvResultTip.text = String.format(Locale.getDefault(), "Сумма чаевых: %.2f", finalTipAmount)
        tvResultTotal.text = String.format(Locale.getDefault(), "Общая сумма: %.2f", totalAmount)
        tvResultPerPerson.text = String.format(Locale.getDefault(), "На каждого человека: %.2f", perPersonAmount)

        llResults.visibility = View.VISIBLE
    }

    private fun showError(message: String) {
        tvError.text = message
        tvError.visibility = View.VISIBLE
    }
}