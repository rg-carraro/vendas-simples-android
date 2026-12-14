# Regras financeiras

Valores monetários novos devem ser armazenados e calculados em centavos usando `Long` ou tipo decimal seguro. `Float` e `Double` não são permitidos para dinheiro novo.

- total da venda não é negativo;
- soma das parcelas corresponde ao total, com residual de centavo definido;
- saldo é total da parcela menos pagamentos aplicáveis;
- cards, relatórios, PDF e CSV usam a mesma regra;
- falhas de licença não alteram valores financeiros.

## Períodos dos relatórios V2 — Fase 04 (07/12/2026)

Não tratar `data_venda`, `data_vencimento` e `data_pagamento` como equivalentes:

- Vendas realizadas no mês usam `data_venda`.
- Parcelas com vencimento no mês somam uma vez o valor de cada registro cuja `data_vencimento` cai no mês.
- A receber no mês soma, por parcela vencendo no período, `max(valor da parcela - pagamentos aplicáveis, 0)`.
- Pagamentos registrados no mês agrupam cada pagamento por sua própria `data_pagamento`.
- Valor pago acumulado da coorte de vendas não deve ser apresentado como recebimento do mês.

Os valores continuam em centavos. Para fórmulas, decisão de exibição e limites de validação, consulte [Fase 04 V2](FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md). A implementação não modifica o schema SQLite 3.

### Escopo de CSV mensal

“Exportar CSV Deste Mês” seleciona pela `data_venda` e mantém essa compatibilidade. “Exportar previsão CSV”, adicionado na Fase 06, seleciona exclusivamente as parcelas pelo `data_vencimento` do mês financeiro selecionado e registra o retrato por parcela, com total pago e saldo mínimo zero. Pagamentos por `data_pagamento` continuam sendo uma métrica distinta. Nenhuma das exportações altera os pagamentos históricos. Consulte [Exportação CSV](EXPORTACAO_CSV.md) e o [relatório Fase 06](FASE06_EXPORTACAO_PROJECAO_CSV_V2.md).

Antes do código, definir pagamento acima do saldo, valor zero/negativo, correção, fim do mês e exclusão/edição de parcela paga. Testar R$ 0,01, R$ 49,90, R$ 100,00 em três parcelas, múltiplos pagamentos, arredondamento, fim de mês e migrações sem perda de pagamentos, fotos ou IDs.
