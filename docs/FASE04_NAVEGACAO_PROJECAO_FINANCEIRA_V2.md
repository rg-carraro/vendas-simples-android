# Fase 04 V2 — navegação e projeção financeira

**Data:** 07/12/2026
**Branch:** `feature/v2.0-integracao`
**Base observada:** `8def2030eb51bd7e9f6210440058a04c9e3befcc` (worktree já continha alterações locais das Fases 02, 03 e do ajuste visual de 04).
**Escopo solicitado pelo proprietário:** correção do retorno de Clientes e relatório mensal com meses futuros, diferenciando data da venda, vencimentos e datas de pagamento. Nenhuma alteração de schema, versionamento Release, Billing, backup ou dados reais.

## Implementação

- A tela Clientes agora usa `configurarRetorno { abrirMenuPrincipal() }`. O histórico de cliente continua retornando a Clientes; seta superior e botão Voltar Android usam o callback compartilhado.
- Os seletores Financeiro e Relatório Mensal combinam meses de `data_venda`, meses de `data_vencimento`, o mês corrente e os 24 meses seguintes. Um vencimento futuro além desse intervalo também é incluído. Meses vazios são selecionáveis.
- A projeção mensal filtra cada linha de parcela por seu `data_vencimento`. **Parcelas com vencimento no mês** soma o valor contratado de cada parcela uma vez. **A receber no mês** soma `max(valor da parcela - pagamentos aplicáveis, 0)` para as parcelas que vencem no mês. Os valores são centavos `Long`; não há agrupamento que conte a mesma linha duas vezes.
- `LocalDatabase.getRelatorio()` agora carrega os pagamentos individualmente com valor e `data_pagamento`, mantendo os totais já existentes. **Pagamentos registrados no mês** usa a data real de cada pagamento, sem inferir o mês pela venda. O indicador histórico de valor pago nas vendas selecionadas foi renomeado para explicitar que é um acumulado dessas vendas.
- Os detalhamentos de vencimento abrem as parcelas correspondentes; o detalhe de a receber oculta parcelas sem saldo. A seleção do mês é sincronizada entre Financeiro e Relatório Mensal e salva em preferência local para reabertura após reiniciar o app; nenhum schema é alterado.
- O gráfico diferencia vendas/pagamentos acumulados da coorte de vendas, saldo atual dessa coorte, parcelas com vencimento no mês e saldo pendente desses vencimentos. O PDF mensal conserva os valores da coorte de vendas com rótulo explícito e adiciona a seção por vencimento, valores pagos por data real e detalha as parcelas vencendo no mês.
- Alterações de venda/pagamento/exclusão refletem após o recarregamento do relatório já utilizado pelo app. O schema continua SQLite 3.

## Fórmulas

Para o mês `M`:

```text
Vendas realizadas(M) = Σ valor_total das parcelas cuja data_venda começa por M
Parcelas com vencimento(M) = Σ valor_total das parcelas cuja data_vencimento começa por M
A receber(M) = Σ max(valor_total - Σ pagamentos aplicáveis da parcela, 0)
Pagamentos registrados(M) = Σ valor_pago dos pagamentos cuja data_pagamento começa por M
```

O modelo atual armazena uma venda por parcela; o cálculo considera as datas realmente gravadas, não meses teóricos. A nova lista de pagamentos vem do banco e evita depender de `MAX(data_pagamento)`, que não representa o histórico completo. Não se alterou o cálculo histórico de `saldo` fora da projeção.

## Cenários automatizados acrescentados

- Unitários de meses históricos, mês corrente, 24 meses seguintes, vencimento além da janela, mês vazio, dezembro/janeiro, parcelas com vencimentos distintos, quitação, pagamento parcial, pagamento em datas diferentes e soma sem duplicidade.
- Instrumentados (compilados): menu → Clientes → Voltar → menu; Clientes → Histórico → Voltar → Clientes → Voltar → menu; indicadores para mês futuro; restauração da seleção após reiniciar a Activity; gravação sintética 07/12/2026, R$ 900,00 em 3 parcelas, usando as datas de vencimento retornadas do banco; dois clientes, pagamento parcial de R$ 100,00 sobre parcela de R$ 300,00, quitação e proteção contra duplicidade.
- Os vencimentos esperados a partir da regra atualmente observada `somarDias(data_venda, i * 30)` são 06/01/2027, 05/02/2027 e 07/03/2027. Esta sequência é inferida da função; o teste instrumentado valida as datas efetivamente retornadas pelo banco quando executado.

## Validação desta execução

`PASSOU`: `:app:testDebugUnitTest` (49/49), `:app:testReleaseUnitTest` (49/49), `:app:compileDebugAndroidTestKotlin`, `:app:lintDebug` (0 erros/65 avisos), `:app:lintRelease` (0 erros/67 avisos) e `:app:assembleDebug`. Os testes instrumentados não foram executados em runtime. `adb devices -l` não listou dispositivo; o APK não foi instalado. `git diff --check` passou; Git avisou que manteria/converteria LF para CRLF em históricos pré-existentes.

APK Debug: [VendasSimples_V2_Fase04_Debug.apk](../dist/debug/VendasSimples_V2_Fase04_Debug.apk), em `C:\Users\rgcar\git\vendas-simples-android\.worktrees\v2.0-integracao\dist\debug\VendasSimples_V2_Fase04_Debug.apk`; 7.491.397 bytes; SHA-256 `C5C9886095EBFB85D3EC4E9FAA499E94CECD1563D6F55F520F44A18BAB333385`. Package `com.vendassimples.app.v2preview`; label `Vendas Simples — Prévia V2`; `versionCode` 14 / `versionName` 1.0.14; certificado Android Debug SHA-256 `413dc97b411355b68d9a6bab11c2bfda5a5a4f77c2ac82cd20b1cc3fae2f4563`. Assinatura conferida via `apksigner`; o destino não existia antes da cópia nesta fase, portanto nenhum APK anterior foi sobrescrito.

## Limites e pendências

- Nenhuma homologação manual, runtime de instrumentação, tema claro/escuro em dispositivo, reinício real de processo ou Billing real foi executado nesta sessão. O teste de retomada após reiniciar a Activity foi compilado como AndroidTest, sem execução.
- Pagamentos com valor excedente ainda seguem regras preexistentes nos indicadores históricos; a projeção limita saldo exibido/agregado a zero para não mostrar saldo pendente negativo.
- Não houve edição/exclusão financeira executada em runtime; o recálculo depende do fluxo existente atualizar `vendasCache` após a operação.
- Aguardar homologação do proprietário antes de planejar Release V2.0. Sem commit, push, merge, AAB ou publicação.
