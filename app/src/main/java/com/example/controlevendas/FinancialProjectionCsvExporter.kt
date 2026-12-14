package com.example.controlevendas

import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Snapshot CSV das parcelas com vencimento no mês financeiro selecionado. */
object FinancialProjectionCsvExporter {
    const val snapshotNotice = "Retrato dos dados no momento da exportação; vencimentos previstos não garantem recebimento."
    val headers = listOf(
        "Cliente", "Descrição da venda", "Identificador da venda/parcela", "Número da parcela",
        "Data da compra", "Data de vencimento", "Valor da parcela", "Total pago na parcela",
        "Saldo a receber", "Status da parcela"
    )

    fun encode(
        sales: List<VendaRelatorio>,
        month: String,
        withBom: Boolean = false,
        todayIso: String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
    ): ByteArray {
        val installments = FinancialProjection.due(sales, month)
            .sortedWith(compareBy<VendaRelatorio> { it.id_venda_pai.orEmpty() }.thenBy { it.parcela_atual ?: 1 }.thenBy { it.id_venda })
        return buildString {
            if (withBom) append('\uFEFF')
            appendRecord(listOf("Aviso", snapshotNotice))
            appendRecord(headers)
            installments.forEach { sale ->
                appendRecord(listOf(
                    sale.nome_cliente.orEmpty(),
                    sale.descricao.orEmpty(),
                    installmentId(sale),
                    "${sale.parcela_atual ?: 1}/${sale.parcelas ?: 1}",
                    BrazilianDates.display(sale.data_venda.orEmpty()),
                    BrazilianDates.display(sale.data_vencimento.orEmpty()),
                    money(sale.valor_total),
                    money(sale.total_pago),
                    money(sale.saldo.coerceAtLeast(0L)),
                    status(sale, todayIso)
                ))
            }
        }.toByteArray(Charsets.UTF_8)
    }

    private fun installmentId(sale: VendaRelatorio): String =
        "${sale.id_venda_pai ?: sale.id_venda.toLong()} / ${sale.id_venda.toLong()}"

    private fun status(sale: VendaRelatorio, todayIso: String): String = when {
        sale.total_pago >= sale.valor_total -> "QUITADO"
        !sale.data_vencimento.isNullOrBlank() && sale.data_vencimento < todayIso -> "VENCIDO"
        sale.total_pago > 0L -> "PAGO PARCIALMENTE"
        else -> "EM ABERTO"
    }

    private fun money(cents: Long): String = BigDecimal.valueOf(cents, 2).toPlainString().replace('.', ',')

    private fun StringBuilder.appendRecord(fields: List<String>) {
        append(fields.joinToString(";") { field ->
            if (field.any { it == ';' || it == ',' || it == '"' || it == '\r' || it == '\n' }) {
                "\"${field.replace("\"", "\"\"")}\""
            } else field
        })
        append("\r\n")
    }
}
