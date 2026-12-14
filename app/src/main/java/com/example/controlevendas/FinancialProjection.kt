package com.example.controlevendas

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Regras isoladas para seleção de mês e projeção por data real de vencimento. */
object FinancialProjection {
    private val monthPattern = Regex("\\d{4}-(0[1-9]|1[0-2])")

    fun availableMonths(sales: List<VendaRelatorio>, currentMonth: String): List<String> {
        val currentDate = runCatching { SimpleDateFormat("yyyy-MM", Locale.ROOT).apply { isLenient = false }.parse(currentMonth) }.getOrNull() ?: return emptyList()
        val current = Calendar.getInstance().apply { time = currentDate }
        val months = sortedSetOf<String>(compareByDescending { it })
        sales.forEach { sale ->
            listOfNotNull(sale.data_venda, sale.data_vencimento).forEach { date ->
                if (date.length >= 7 && runCatching { SimpleDateFormat("yyyy-MM", Locale.ROOT).apply { isLenient = false }.parse(date.substring(0, 7)) }.isSuccess) {
                    months.add(date.substring(0, 7))
                }
            }
        }
        for (offset in 0..24) {
            val month = (current.clone() as Calendar).apply { add(Calendar.MONTH, offset) }
            months.add("%04d-%02d".format(Locale.ROOT, month.get(Calendar.YEAR), month.get(Calendar.MONTH) + 1))
        }
        return months.toList()
    }

    fun due(sales: List<VendaRelatorio>, month: String): List<VendaRelatorio> =
        if (!month.matches(monthPattern)) emptyList()
        else sales.filter { it.data_vencimento?.startsWith("$month-") == true }
            .map { it.copy(saldo = it.saldo.coerceAtLeast(0L)) }

    /** Cada linha do relatório é um card/parcela persistido; o valor é a parte desta parcela. */
    fun soldInMonth(sales: List<VendaRelatorio>, month: String): Long =
        if (!month.matches(monthPattern)) 0L
        else sales.filter { it.data_venda?.startsWith("$month-") == true }.sumOf { it.valor_total }

    fun installmentAmount(sales: List<VendaRelatorio>, month: String): Long =
        due(sales, month).sumOf { it.valor_total }

    fun outstanding(sales: List<VendaRelatorio>, month: String): Long =
        due(sales, month).sumOf { it.saldo.coerceAtLeast(0L) }

    /** Soma o saldo positivo de cada card/parcela em todas as competências. */
    fun totalOutstanding(sales: List<VendaRelatorio>): Long =
        sales.sumOf { it.saldo.coerceAtLeast(0L) }

    fun receivedByPaymentDate(sales: List<VendaRelatorio>, month: String): Long =
        sales.sumOf { sale -> sale.pagamentos.filter { it.data_pagamento?.startsWith(month) == true }.sumOf { it.valor_pago } }
}
