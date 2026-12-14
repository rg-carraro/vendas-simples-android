package com.example.controlevendas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialProjectionTest {
    private fun sale(id: Double, date: String, due: String, amount: Long, paid: Long = 0L, payments: List<PagamentoRelatorio> = emptyList()) =
        VendaRelatorio(id, nome_cliente = "Cliente $id", data_venda = date, data_vencimento = due,
            valor_total = amount, total_pago = paid, saldo = amount - paid, pagamentos = payments)

    @Test fun monthsContainHistoryCurrentNext24AndLongRecordedDueDates() {
        val months = FinancialProjection.availableMonths(
            listOf(sale(1.0, "2026-12-07", "2030-04-25", 30000), sale(2.0, "2020-05-12", "2020-06-11", 2000)), "2026-12"
        )
        assertTrue("2020-05" in months)
        assertTrue("2026-12" in months)
        assertTrue("2028-12" in months)
        assertTrue("2030-04" in months)
        assertEquals(months.size, months.distinct().size)
    }

    @Test fun dueMonthProjectionUsesInstallmentDateAndCentBalances() {
        val rows = listOf(
            sale(1.0, "2026-12-07", "2027-01-06", 30000, 10000),
            sale(2.0, "2026-12-07", "2027-02-05", 30000, 30000),
            sale(3.0, "2026-12-07", "2027-03-07", 30000)
        )
        assertEquals(30000L, FinancialProjection.installmentAmount(rows, "2027-01"))
        assertEquals(20000L, FinancialProjection.outstanding(rows, "2027-01"))
        assertEquals(0L, FinancialProjection.outstanding(rows, "2027-02"))
        assertEquals(0L, FinancialProjection.installmentAmount(rows, "2027-04"))
        assertEquals(listOf(1.0), FinancialProjection.due(rows, "2027-01").map { it.id_venda })
    }

    @Test fun paymentsAreGroupedByTheirActualPaymentMonthOnce() {
        val rows = listOf(
            sale(1.0, "2026-12-07", "2027-01-06", 30000, 10000,
                listOf(PagamentoRelatorio("2026-12-20", 4000), PagamentoRelatorio("2027-01-02", 6000))),
            sale(2.0, "2026-12-07", "2027-01-06", 30000, 10000,
                listOf(PagamentoRelatorio("2027-01-03", 10000)))
        )
        assertEquals(4000L, FinancialProjection.receivedByPaymentDate(rows, "2026-12"))
        assertEquals(16000L, FinancialProjection.receivedByPaymentDate(rows, "2027-01"))
    }

    @Test fun dashboardMetricsSeparateSaleDueAndGlobalBalancesWithoutDuplicatingInstallments() {
        val rows = listOf(
            // Venda à vista quitada: conta no mês de venda e não deixa saldo.
            sale(1.0, "2026-12-02", "2026-12-02", 10_000, 10_000),
            // Duas parcelas da venda de dezembro: uma parcial em janeiro e uma quitada em fevereiro.
            sale(2.0, "2026-12-05", "2027-01-05", 10_000, 3_000).copy(id_venda_pai = "VEN-PARCELADA"),
            sale(3.0, "2026-12-05", "2027-02-05", 10_000, 10_000).copy(id_venda_pai = "VEN-PARCELADA"),
            // Venda de fevereiro com vencimento em março e pagamento parcial.
            sale(4.0, "2027-02-01", "2027-03-01", 5_000, 2_500),
            // Saldo inconsistente negativo é limitado a zero no total global e na projeção.
            sale(5.0, "2026-12-06", "2027-01-06", 2_000, 3_000),
            // Competência com venda, mas sem parcela vencendo no mesmo mês.
            sale(6.0, "2027-04-01", "2027-05-01", 10_000)
        )

        assertEquals(32_000L, FinancialProjection.soldInMonth(rows, "2026-12"))
        assertEquals(0L, FinancialProjection.soldInMonth(rows, "2027-01"))
        assertEquals(5_000L, FinancialProjection.soldInMonth(rows, "2027-02"))
        assertEquals(10_000L, FinancialProjection.soldInMonth(rows, "2027-04"))
        assertEquals(0L, FinancialProjection.soldInMonth(rows, "2027-13"))

        // Janeiro/2027 tem vencimentos vindos de vendas anteriores, sem venda na competência.
        assertEquals(7_000L, FinancialProjection.outstanding(rows, "2027-01"))
        assertEquals(12_000L, FinancialProjection.installmentAmount(rows, "2027-01"))
        assertEquals(0L, FinancialProjection.outstanding(rows, "2027-02"))
        assertEquals(2_500L, FinancialProjection.outstanding(rows, "2027-03"))
        // Fevereiro tem venda sem vencimento no mesmo mês.
        assertEquals(0L, FinancialProjection.outstanding(rows, "2027-02"))
        assertEquals(0L, FinancialProjection.outstanding(rows, "2027-04"))
        // Soma cada linha/parcelamento uma vez; pagamentos parciais e quitações já estão no saldo.
        assertEquals(19_500L, FinancialProjection.totalOutstanding(rows))
        assertEquals(2, FinancialProjection.due(rows, "2027-01").size)
        assertEquals(listOf(2.0, 5.0), FinancialProjection.due(rows, "2027-01").map { it.id_venda })
    }

    @Test fun dashboardMetricsAreZeroWhenThereAreNoSalesOrDueInstallments() {
        assertEquals(0L, FinancialProjection.soldInMonth(emptyList(), "2027-01"))
        assertEquals(0L, FinancialProjection.outstanding(emptyList(), "2027-01"))
        assertEquals(0L, FinancialProjection.totalOutstanding(emptyList()))
    }
}
