package com.example.controlevendas

import android.content.Context

/** Mantém apenas a preferência de mês do relatório, sem gravar no schema comercial. */
class FinancialReportPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("financial_report", Context.MODE_PRIVATE)

    fun selectedMonth(): String? = preferences.getString(KEY_SELECTED_MONTH, null)
        ?.takeIf { it.matches(Regex("\\d{4}-(0[1-9]|1[0-2])")) }

    fun selectMonth(month: String) {
        require(month.matches(Regex("\\d{4}-(0[1-9]|1[0-2])")))
        preferences.edit().putString(KEY_SELECTED_MONTH, month).apply()
    }

    private companion object { const val KEY_SELECTED_MONTH = "selected_month" }
}
