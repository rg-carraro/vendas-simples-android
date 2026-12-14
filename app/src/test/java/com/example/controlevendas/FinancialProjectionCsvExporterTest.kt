package com.example.controlevendas

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialProjectionCsvExporterTest {
    private fun cents(value: String): Long = value.replace(".", "").replace(",", ".").toBigDecimal().movePointRight(2).toLong()

    private fun installment(
        id: Double,
        parent: String,
        number: Int,
        monthDue: String,
        amount: Long,
        paid: Long = 0L,
        customer: String = "Cliente",
        description: String = "Venda"
    ) = VendaRelatorio(
        id_venda = id, nome_cliente = customer, descricao = description,
        data_venda = "2026-12-07", data_vencimento = "$monthDue-15",
        valor_total = amount, total_pago = paid, saldo = amount - paid,
        parcela_atual = number, parcelas = 3, id_venda_pai = parent
    )

    private fun rows(csv: String): List<List<String>> = csv.trimEnd().split("\r\n").map { line ->
        val parsed = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var index = 0
        while (index < line.length) {
            val char = line[index]
            when {
                char == '"' && quoted && line.getOrNull(index + 1) == '"' -> { field.append('"'); index++ }
                char == '"' -> quoted = !quoted
                char == ';' && !quoted -> { parsed += field.toString(); field.clear() }
                else -> field.append(char)
            }
            index++
        }
        parsed += field.toString()
        parsed
    }

    @Test fun exportsOnlyDueMonthAndKeepsOneLinePerInstallment() {
        val sales = listOf(
            installment(1.0, "VEN-A", 1, "2027-03", 10_000, 2_500, "João", "Anel; edição"),
            installment(2.0, "VEN-A", 2, "2027-04", 10_000),
            installment(3.0, "VEN-A", 3, "2027-05", 10_000),
            installment(4.0, "VEN-B", 1, "2027-03", 7_500, 7_500, "Lúcia", "Brinco \"pérola\"")
        )
        val march = rows(FinancialProjectionCsvExporter.encode(sales, "2027-03", todayIso = "2026-12-07").toString(Charsets.UTF_8))
        assertEquals(listOf("Aviso", FinancialProjectionCsvExporter.snapshotNotice), march[0].take(2))
        assertEquals(FinancialProjectionCsvExporter.headers, march[1])
        val installments = march.drop(2)
        assertEquals(2, installments.size)
        assertEquals("João", installments[0][0])
        assertEquals("Anel; edição", installments[0][1])
        assertEquals("VEN-A / 1", installments[0][2])
        assertEquals("1/3", installments[0][3])
        assertEquals("100,00", installments[0][6])
        assertEquals("25,00", installments[0][7])
        assertEquals("75,00", installments[0][8])
        assertEquals("PAGO PARCIALMENTE", installments[0][9])
        assertEquals("Brinco \"pérola\"", installments[1][1])
        assertEquals("QUITADO", installments[1][9])
        assertEquals(17_500L, installments.sumOf { cents(it[6]) })
        assertEquals(7_500L, installments.sumOf { cents(it[8]) })
        assertEquals(FinancialProjection.installmentAmount(sales, "2027-03"), installments.sumOf { cents(it[6]) })
        assertEquals(FinancialProjection.outstanding(sales, "2027-03"), installments.sumOf { cents(it[8]) })
        assertFalse(installments.any { it[2] == "VEN-A / 2" || it[2] == "VEN-A / 3" })
        val april = rows(FinancialProjectionCsvExporter.encode(sales, "2027-04", todayIso = "2026-12-07").toString(Charsets.UTF_8))
        assertEquals(FinancialProjectionCsvExporter.headers, april[1])
        assertEquals(1, april.size - 2)
        assertEquals("VEN-A / 2", april[2][2])
    }

    @Test fun emptyMonthYearTurnAndRepeatedSnapshotRemainStable() {
        val sales = listOf(
            installment(1.0, "VEN-X", 1, "2026-12", 3_333),
            installment(2.0, "VEN-X", 2, "2027-01", 3_333),
            installment(3.0, "VEN-X", 3, "2027-02", 3_334)
        )
        val january = FinancialProjectionCsvExporter.encode(sales, "2027-01", todayIso = "2026-12-07")
        assertEquals(3, rows(january.toString(Charsets.UTF_8)).size)
        assertEquals(2, rows(FinancialProjectionCsvExporter.encode(sales, "2027-03", todayIso = "2026-12-07").toString(Charsets.UTF_8)).size)
        assertEquals(2, rows(FinancialProjectionCsvExporter.encode(sales, "2027-13", todayIso = "2026-12-07").toString(Charsets.UTF_8)).size)
        val repeated = FinancialProjectionCsvExporter.encode(sales, "2027-01", todayIso = "2026-12-07")
        assertTrue(january.contentEquals(repeated))
        assertEquals(3_333L, cents(rows(january.toString(Charsets.UTF_8))[2][6]))
    }

    @Test fun bomExcelPtBrAndUnicodeRoundTrip() {
        val source = installment(1.0, "VEN-Á", 1, "2027-03", 1, customer = "João; 漢字 😀", description = "Descrição, \"especial\"")
        val standard = FinancialProjectionCsvExporter.encode(listOf(source), "2027-03", todayIso = "2026-12-07")
        val excel = FinancialProjectionCsvExporter.encode(listOf(source), "2027-03", withBom = true, todayIso = "2026-12-07")
        assertTrue(excel.take(3).toByteArray().contentEquals(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())))
        assertTrue(standard.contentEquals(excel.drop(3).toByteArray()))
        val parsed = rows(standard.toString(Charsets.UTF_8))
        assertEquals(FinancialProjectionCsvExporter.snapshotNotice, parsed[0][1])
        assertEquals("João; 漢字 😀", parsed[2][0])
        assertEquals("Descrição, \"especial\"", parsed[2][1])
        assertTrue(parsed[2][4].matches(Regex("\\d{2}/\\d{2}/\\d{4}")))
        File("build/test-artifacts/financial-projection-2027-03-excel.csv").apply {
            parentFile?.mkdirs()
            writeBytes(excel)
        }
    }

    @Test fun overdueStatusMatchesTheExistingInstallmentState() {
        val overdue = installment(8.0, "VEN-ATRASO", 1, "2026-12", 10_000, 2_500)
        val parsed = rows(FinancialProjectionCsvExporter.encode(
            listOf(overdue), "2026-12", todayIso = "2026-12-20"
        ).toString(Charsets.UTF_8))
        assertEquals("VENCIDO", parsed[2][9])
    }
}
