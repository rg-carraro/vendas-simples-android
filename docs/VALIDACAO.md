# Plano de validação

Status atualizado em 07/10/2026: há aplicativo Android neste repositório. O usuário informou 19 cenários aprovados no Alpha. A validação da alteração atual está no [relatório de UI/UX e Billing](ATUALIZACAO_ALPHA_UI_BILLING.md); não reaproveitar marcações da origem nem tratar testes anteriores como aprovação desta atualização.

O build Android já foi executado com sucesso em 29/09/2026 usando o JDK bundled do Android Studio. Isso valida compilação, não os fluxos funcionais; os achados estão em [AUDITORIA_PRE_BILLING.md](AUDITORIA_PRE_BILLING.md).

## Documentação nesta fase

Verificar links locais, consistência entre escopo e backlog, frontmatter das skills e ausência de código/dados importados. Revisar mudanças apenas no destino e conferir estado da origem em leitura sem locks opcionais.

## Cenários futuros

### V2.0 — Dashboard financeiro Fase 07A

| Cenário | Resultado esperado |
|---|---|
| Venda à vista e venda parcelada | “Vendido no mês” soma valores de parcelas uma vez pela `data_venda`; pagamentos não são tratados como venda. |
| Parcela parcialmente paga, quitada ou saldo negativo inconsistente | “A receber no mês” usa `data_vencimento`, desconta pagamentos e limita cada saldo a zero; parcela quitada não deixa pendência. |
| Mês sem venda com vencimentos; mês com venda sem vencimentos | Vendas e recebíveis aparecem em suas competências distintas, sem misturar `data_venda` e `data_vencimento`. |
| Total global e múltiplas parcelas do mesmo pai | Soma cada saldo de parcela uma vez em centavos, em todos os meses. |
| Virada do ano, competência vazia e reinício | Indicadores corretos com `R$ 0,00` quando vazios; competência escolhida permanece após reinício. |
| Detalhamento e pagamentos recebidos | Seção expansível preserva gráficos/relatórios/PDF/CSVs e lista pagamentos pela data registrada. |

Cobertura automatizada adicionada para Fase 07A; execução da matriz, runtime instrumentado e homologação no S22 devem ser registrados separadamente no relatório da fase.

| ID | Cenário | Resultado esperado |
| --- | --- | --- |
| V-01 | Instalação limpa e modo avião | Primeiro uso vazio; venda salva e recuperada após reinício |
| V-02 | Venda de R$ 100,00, pagamentos de R$ 30,00 e R$ 20,00 | Pago R$ 50,00; saldo R$ 50,00 em card, cliente e relatório |
| V-03 | R$ 100,00 em três parcelas | Soma R$ 100,00; centavo residual conforme decisão Q-03 |
| V-04 | Vencimento no dia 31, fevereiro e virada de ano | Datas conforme calendário escolhido, sem mudança silenciosa de regra |
| V-05 | Correção de pagamento e edição/exclusão de parcela paga | Efeitos e confirmação conforme Q-04; sem órfãos ou totais duplicados |
| V-06 | Zero, negativo, valor acima do saldo e entrada inválida | Comportamento explícito conforme Q-03; nenhum crash ou persistência parcial |
| V-07 | Venda sem foto, várias fotos, câmera cancelada e permissão negada | Venda sem foto funciona; imagens válidas persistem em todas as parcelas |
| V-08 | Busca combinada com filtros; histórico do cliente | Lista consistente; totais da compra não dependem de subconjunto incompleto |
| V-09 | Venda em janeiro paga em fevereiro | Indicador recebido obedece Q-05; período está claro no painel/PDF |
| V-10 | Trocar mês após relatório por período; mês vazio | Painel, detalhamento e PDF usam o mês correto, inclusive totais zerados |
| V-11 | PDF com várias fotos e CSV com acentos/separadores | Conteúdo íntegro, totais conferidos; documentos legíveis e CSV interpretável |
| V-12 | Cobrar parcela parcial, quitada e compra com vínculo incompleto | Texto sem total estimado; quitada não gera cobrança indevida; envio sob controle do usuário |
| V-13 | Criar backup após gravar venda/pagamento/foto | Cópia consistente; inspeção isolada comprova registros, relações e BLOBs |
| V-14 | AleJoias original e Vendas Simples no mesmo aparelho | Apps/dados independentes; original preservado |
| V-15 | APK comercial anterior instalado | Atualização ou coexistência corresponde à decisão Q-02 e assinatura |
| V-16 | Tela estreita, fonte ampliada, teclado e rotação | Sem campos/ações inacessíveis ou sobreposição do cabeçalho |
| V-17 | Alertas com app aberto/fechado e permissão negada | Resultado registrado por ambiente; sem prometer comportamento não comprovado |
| V-18 | Venda 07/12/2026 de R$ 900,00 em 3 parcelas; mês futuro, pagamento parcial/quitado e múltiplos clientes | Conferir datas de vencimento retornadas do banco; parcela de R$ 300,00 com R$ 100,00 pago deixa R$ 200,00; sem duplicidade, saldo negativo projetado, erro em mês vazio ou confusão entre data de venda, vencimento e pagamento |
| V-19 | Exportação CSV de projeção em março/abril 2027, competência vazia e virada de ano; parcial/quitada, caracteres especiais, repetição | Uma linha por parcela de `data_vencimento`; aviso de retrato, 10 colunas, centavos e total valor/saldo iguais à `FinancialProjection`; validar UTF-8/BOM, `;`, decimal pt-BR, arquivo SAF e leitura no Excel |

Após implementação, compilar com o wrapper do destino (`.\gradlew.bat assembleDebug`, se adotado) e executar cenários em aparelho/emulador. Registrar versão/commit, versão Android, dispositivo, dados sintéticos, resultado e falhas. Testar no mínimo a versão Android mínima adotada e uma versão recente pertinente ao piloto.

Backup: inspeção estrutural do arquivo não é teste de restauração pela UI. Quando existir recuperação, testar arquivo inválido, versão incompatível, interrupção e preservação da base anterior. Migrações exigem fixtures sintéticas das versões suportadas.

## Registro de execução

Cada execução deve informar data, responsável, commit, ambiente, IDs dos cenários, resultado (passou/falhou/não executado), evidências e limitações. Resultados de build e testes desta atualização estão no relatório vinculado acima. Homologação manual deve registrar dispositivo, Android e evidências.

## Versão 11 — 11/10/2026

Preparação solicitada de versionCode 11 / versionName 1.0.11. Consulte [relatório e checklist da versão 11](RELEASE_V11.md). Resultados da V10 não homologam esta versão. Upload na Play Console e validação manual permanecem separados da geração do bundle.

Complemento de backup do nome: 21 testes unitários por variante e 12 execuções instrumentadas no AVD Build10/API 35 aprovados, incluindo nova execução em outro processo. Resultados, limites e checklist de compatibilidade dos formatos 1/2 em [RELEASE_V11.md](RELEASE_V11.md). Homologação manual do SAF, celular, PDFs/WhatsApp e Billing permanece pendente.
