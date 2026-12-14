## Fase 07B — checklist prático Galaxy S22

**Data de preparação:** 08/12/2026. **Versão-alvo:** APK Debug V2 Preview; confirmar package `com.vendassimples.app.v2preview`. Use exclusivamente clientes, vendas, fotos e arquivos sintéticos. Não usar nem limpar dados de `com.vendassimples.app` ou AleJoias.

O estado **NÃO EXECUTADO** abaixo era o estado inicial do roteiro, registrado antes do retorno do proprietário. Em 12/12/2026, o proprietário informou a conclusão de 19 cenários manuais no Galaxy S22 (17 aprovados inicialmente e os dois restantes aprovados depois). Esse conjunto informado não é idêntico aos 18 itens deste roteiro; veja a tabela de correspondência em [relatório Fase 07A/07B](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md). Não converter cenários sem correspondência em aprovados.

| # | Cenário | Checagem prática / resultado esperado | Estado inicial | Dependência/observação |
|---:|---|---|---|---|
| 1 | Cadastro e edição de clientes | Criar cliente sintético, editar campos e confirmar persistência e histórico vinculado. | APROVADO — relato do proprietário, cenários 1–2 | Preview; dados sintéticos. |
| 2 | Nova venda à vista | Criar venda quitada e conferir valor, cliente, data e saldos. | APROVADO — relato do proprietário, cenário 3 | Preview; dados sintéticos. |
| 3 | Nova venda parcelada | Criar parcelas cuja soma corresponda ao total; conferir vencimentos e saldo. | APROVADO — relato do proprietário, cenário 4 | Preview; dados sintéticos. |
| 4 | Pagamento parcial | Registrar valor menor que saldo; pago aumenta e saldo cai pelo mesmo valor. | APROVADO — relato do proprietário, cenários 6–7 | Conferir cards/detalhamento. |
| 5 | Quitação de parcela | Pagar saldo restante; parcela fica quitada e não gera saldo em aberto. | APROVADO — relato do proprietário, cenário 8 | Conferir antes/depois. |
| 6 | Edição de venda | Alterar dados/valor em fixture sintética; validar parcelas, pagamentos e agregados sem duplicidade. | NÃO EXECUTADO neste roteiro | Sem correspondência direta entre os 19 cenários informados e edição de venda. |
| 7 | Exclusão de venda | Excluir fixture sintética e verificar confirmação, relações e totais; sem órfãos. | NÃO EXECUTADO neste roteiro | Sem correspondência direta; somente ambiente isolado descartável. |
| 8 | Histórico do cliente | Abrir cliente com vendas sintéticas e reconciliar itens, pagamentos e saldo. | APROVADO — relato do proprietário, cenário 5 | Preview. |
| 9 | Fotos: galeria e câmera | Anexar foto sintética por galeria e câmera; reabrir venda e verificar vínculo. | APROVADO — relato do proprietário, cenários 16–18 | Relato inclui inclusão pela galeria/câmera, visualização e persistência após reabrir. |
| 10 | Exportação CSV tradicional | Exportar período e conferir cabeçalho, linhas, acentos e valores frente ao fluxo tradicional. | APROVADO — relato do proprietário, cenário 11 | SAF e arquivo sintético. |
| 11 | Exportação CSV da previsão | Exportar competência e conferir parcelas por vencimento, saldos/status e aviso de retrato. | APROVADO — relato do proprietário, cenário 12 | Relato inclui abertura no Excel; detalhes técnicos não foram anexados. |
| 12 | Abrir CSV no Excel | Abrir ambos os CSVs; verificar separador, acentos, colunas e centavos. | PARCIALMENTE CORRESPONDENTE — cenário 12 | Proprietário relata abrir a previsão CSV no Excel; abertura do CSV tradicional no Excel não foi afirmada separadamente. |
| 13 | Exportação PDF e SAF | Gerar PDF, escolher destino SAF, abrir arquivo e conferir conteúdo/totais. | APROVADO — relato do proprietário, cenário 13 | Resultado conforme o escopo informado; sem evidência técnica anexada. |
| 14 | Backup e restauração | Criar backup sintético, restaurar em instalação/base descartável e comparar vendas, parcelas, pagamentos e fotos. | NÃO EXECUTADO neste roteiro | Sem correspondência direta; ambiente isolado obrigatório. |
| 15 | Persistência após reiniciar | Fechar/reabrir app ou reiniciar aparelho; conferir cadastros, vendas, pagamentos e competência. | APROVADO — relato do proprietário, cenário 15 | Relato também cita fotos. |
| 16 | Limite FREE de 30 vendas | Em fixture sintética FREE isolada, criar 30 e confirmar leitura/histórico/pagamentos disponíveis. | NÃO EXECUTADO neste roteiro | Sem correspondência direta nos 19 cenários informados. |
| 17 | Bloqueio da 31ª venda | Tentar 31ª no mesmo estado; criação bloqueada e dados existentes permanecem acessíveis/intactos. | NÃO EXECUTADO neste roteiro | Sem correspondência direta nos 19 cenários informados. |
| 18 | Compartilhamento WhatsApp | Iniciar compartilhamento de cobrança/resumo e conferir texto; parar antes de enviar. | APROVADO — relato do proprietário, cenário 14 | O relato confirma compartilhamento; não afirma se o envio foi interrompido antes de enviar. |

### AndroidTests instrumentados — avaliação segura

`compileDebugAndroidTestKotlin` da Fase 07A passou, mas runtime está **NÃO EXECUTADO**. Para avaliar: usar emulador ou aparelho/usuário Android isolado com o APK `.v2preview`, dados sintéticos e runner explicitamente selecionado. Antes, confirmar package instalado e destino de teste; não executar comandos de limpeza, desinstalação ou reset. Pular testes que limpem banco, assumam instalação vazia ou substituam dados enquanto o runner não estiver em ambiente descartável. Registrar separadamente compilação e runtime.

### Dependência Google Play

Compra/restauração real de `FULL_ACCESS`, preço do `ProductDetails`, estados de Billing e validação de compra oficial exigem pacote assinado/distribuído em faixa apropriada da Google Play e conta tester/produto configurados. O package `.v2preview` não comprova Billing oficial. Manter esses testes **NÃO EXECUTADO** até ambiente autorizado; não tocar no Billing nesta fase.

**Reconciliação:** os 19 cenários do proprietário foram relatados como aprovados, sem falhas ou pendências naquele roteiro manual. Os itens 6, 7, 14, 16 e 17 do roteiro de 18 itens não têm correspondência direta e permanecem não executados; o item 12 tem correspondência parcial. Isso não contradiz o resultado 19/19, pois os dois conjuntos de cenários são distintos. AndroidTest runtime, backup/restauração destrutivos, limite FREE 30/31, upgrade oficial e Billing real continuam pendentes.

# Próximas ações

## V2.0 — após arquitetura 07C

1. Revisar e decidir os oito pontos pendentes em [arquitetura 07C](FASE07C_ARQUITETURA_PRODUTOS_V2.md), especialmente cabeçalho lógico/FKs, ajuste financeiro, edição pós-pagamento e compatibilidade CSV.
2. Aprovar critérios de aceite e modelo SQLite alvo antes de implementar 07D. Preparar migração e validação sintética de backup/restore sem tocar em dados reais.
3. Implementar apenas após decisões; executar unitários, testes de banco, compile AndroidTest, cenário runtime isolado e regressão de exportações/limite FREE conforme a matriz documentada.
4. Não preparar Release até validar upgrade do pacote oficial e Billing real em canal adequado. O relato manual 07B não cobre AndroidTest runtime, backup/restore destrutivo, FREE 30/31, upgrade nem Billing.

## Checkpoint e política Git V2

Checkpoint concluído em 14/12/2026: commit `d3bb2243d808fce136ae1a1a3f9fc95cad05b111` publicado em `origin/feature/v2.0-integracao`; tag anotada `v2.0-checkpoint-pre-produtos` (objeto `2853ea70dcdc807b91349c69d9ab29ceebe8fce0`) aponta para esse commit e foi confirmada no GitHub. A arquitetura 07C está no commit documental separado `641602f469599ede79fafe27a01f6c4f3e04fa23`, sem tag funcional. APK/AAB permanecem fora do Git; consultar [inventário](ARTIFACT_REGISTRY_V2.md) para hashes e proveniência.

## V2.0 — Fase 07A

1. Homologar o APK Fase 07A no Galaxy S22 em Light/Dark e fonte ampliada; validar cards, seletor persistido, pagamentos e detalhamento. A compilação instrumentada não comprova runtime.
2. Completar homologações SAF/Excel, upgrade V1.0.14 → V2.0.0 e Billing oficial antes de avaliar Release. Matriz e APK Debug Fase 07A já foram validados; ver relatório da fase.

| Prioridade | Ação | Dependência | Critério de conclusão |
|---|---|---|---|
| V2-1 | Homologar “Exportar previsão CSV” no seletor de documentos e Excel pt-BR em aparelho. | Dispositivo autorizado conectado; teste sintético e leitura no Excel. | Aviso, dez colunas, caracteres, centavos e linhas de parcela conferidos; modo claro/escuro e tela estreita sem obstrução. |
| V2-2 | Executar regressão sintética em dispositivo autorizado para fluxos V2 e regressão de dados. | Dispositivo conectado e autorização para instalar/rodar runner; confirmar estado do pacote antes. | CRUD, parcelas/pagamentos, histórico, câmera/galeria, PDF/CSV, WhatsApp, backup/restore, preferências, temas, restart e navegação registrados com evidência. |
| V2-3 | Executar matriz de atualização V1.0.14 → V2.0.0 no pacote oficial. | Faixa Play apropriada, código futuro disponível, assinatura confirmada e autorização operacional. | Banco, IDs, fotos, pagamentos, preferências, FREE/FULL_ACCESS e falhas verificados sem perda. |
| V2-4 | Validar Billing real do pacote oficial em faixa Play. | Configuração/produto e conta tester na Google Play; autorização separada. | Compra única, estados pendentes/cancelados/recusados/indisponíveis e restauração comprovados no pacote oficial. |
| V2-5 | Reavaliar avisos lint com potencial impacto em backup, imagem e desenho. | Revisão pontual dos locais `DataExtractionRules`, `UsableSpace`, `ExifInterface`, `DrawAllocation`. | Risco classificado e decisão documentada, sem suppressões/refatoração ampla automática. |
| 1 | Concluir avaliação jurídica da apresentação da identificação do fornecedor e do endereço físico nos Termos, considerando o Decreto nº 7.962/2013. | Orientação jurídica. | Forma de apresentação revisada antes da publicação; nenhum endereço duplicado na documentação interna. |
| 2 | Considerar concluída a conferência do texto do fornecedor contra os dados fornecidos pelo proprietário; não alterar a Play Console. | Confirmações do proprietário nesta sessão. | Dados correspondentes na minuta, sem cópia do endereço para outros arquivos. |
| 3 | Fazer preview visual desktop/mobile e claro/escuro e revisar acessibilidade básica. | Navegador disponível. | Capturas/resultado registrados nesta worktree. |
| 4 | Revisar diff final na worktree isolada da V2 e preservar alterações preexistentes. | Checks finais das Fases 05/06 registrados; pendências de regressão listadas nos relatórios. | `git diff --check` limpo; arquivos tocados e limites da evidência registrados nos relatórios. |
| 5 | Integrar e publicar pelo GitHub Pages. | Autorização final explícita do usuário para commit/push/publicação e resolução das pendências legais. | Workflow publicado e rota HTTPS `/terms/` verificada. |
| 6 | Cadastrar a URL na seção correta da Play Console. | Página pública verificada e autorização/acesso do responsável. | URL salva e confirmação registrada. |
| 7 | Confirmar diretamente o estado atual da rodada de testes fechados. | Acesso à Play Console. | Evidência datada registrada, separada do relato anterior. |
| 8 | Homologar no dispositivo os fluxos de navegação e projeção financeira da Fase 04. | Galaxy S22/emulador autorizado conectado. | Retorno Menu/Clientes/Histórico, seleção futura, valores e atualização após pagamentos conferidos com dados sintéticos. |
| 9 | Confirmar diretamente na Play Console o versionCode disponível, track/estado da V14 e continuidade do certificado antes de preparar artefato atualizável. | Acesso/evidência do responsável e arquivo local de assinatura. | Código livre e certificado compatível documentados sem expor credenciais. |
| 10 | Após a homologação relatada parcialmente na Fase 05, consolidar feedback adicional do proprietário e definir os próximos requisitos da V2.0. | Homologação SAF/Excel e completar validações técnicas das Fases 05/06. | Escopo futuro priorizado; não preparar Release antes da conclusão das pendências documentadas. |
| 11 | Conectar o Galaxy S22, verificar pacote `.v2preview` e seguir instalação inicial segura; executar e devolver o checklist manual da Fase 02. | Conexão ADB e autorização explícita do proprietário para instalar. | Checklist preenchido; não substituir instalação existente sem apresentar estado e obter autorização. |
| 12 | Com dispositivo autorizado, conferir o estado de `.v2preview`, instalar conforme autorização vigente e executar AndroidTests Fases 03 e 04. | Dispositivo conectado; se a prévia já existir, autorização adicional antes de atualizar. | Navegação, projeção, reinício e demais cenários afetados aprovados em runtime, sem tocar no pacote oficial. |

A migração histórica é declarada concluída e homologada pelo proprietário; não reabrir essa atividade sem solicitação ou evidência nova de defeito.

## Próxima validação da Fase 04 V2

Com dispositivo/emulador autorizado conectado, conferir (a) layout de Nova Venda, teclado, Galeria, câmera, Cancelar e Salvar ([espaçamento das fotos](FASE04_ESPACAMENTO_FOTOS_NOVA_VENDA.md)); (b) retorno Menu → Clientes → Menu e Menu → Clientes → Histórico → Clientes → Menu; (c) meses futuros, valores por vencimento, pagamento parcial/quitado e retomada da seleção após reiniciar. Usar dados sintéticos e confirmar o estado do pacote `.v2preview` antes da instalação. O ADB não listou dispositivo em 07/12/2026; não houve instalação. O proprietário relatou aprovação de parte desses fluxos e valores na Fase 05; ver [relatório](FASE05_REGRESSAO_PRE_RELEASE_V2.md). O restante segue pendente. Consulte também o [relatório de navegação e projeção](FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md).
