# Fase 05 — consolidação e regressão pré-release V2.0

**Data:** 07/12/2026
**Branch:** `feature/v2.0-integracao`
**HEAD observado:** `8def2030eb51bd7e9f6210440058a04c9e3befcc`
**Estado inicial:** alterações locais acumuladas das Fases 02, 03 e 04; índice Git vazio. Nenhuma alteração foi descartada, commitada ou publicada nesta fase.

## Escopo e evidências

O pedido foi auditar e consolidar a V2.0 pré-release, registrar a homologação manual relatada pelo proprietário, executar a matriz automatizada, preparar a matriz de atualização V1.0.14 → V2.0.0 e identificar pendências. A produção não foi alterada. A branch continua com Debug isolado `com.vendassimples.app.v2preview`; Release permanece `com.vendassimples.app`, versionCode 14 e versionName 1.0.14.

### Homologação manual informada pelo proprietário

**RELATADO PELO PROPRIETÁRIO — Galaxy S22, aprovado:**

- Clientes → Voltar → Menu Principal.
- Histórico do cliente → Clientes.
- Seleção de meses futuros no Financeiro.
- Projeção de março/2027: **R$ 158,34**.
- Projeção de abril/2027: **R$ 125,00**.

O relato não veio acompanhado de versão instalada, versão Android, base sintética/evidência visual ou passo a passo dos valores. Os números não foram recalculados independentemente nesta execução. Esta aprovação cobre somente os itens relatados; não atesta a aplicação inteira nem testes instrumentados em runtime.

## Inspeção financeira e de dados

**CONFIRMADO por inspeção do código nesta worktree:**

- O SQLite continua na versão 3; não há alteração de schema nesta série de mudanças. As linhas de venda/parcela mantêm IDs e vínculos existentes.
- `data_venda` continua definindo a coorte de vendas realizadas; `data_vencimento` define o mês da parcela; cada registro de pagamento continua associado à parcela e sua `data_pagamento` é usada para o mês de recebimento.
- O carregamento do relatório passou a reter os pagamentos individuais para agregação mensal pela data real, em vez de inferir o mês a partir da venda ou do maior pagamento. O total histórico pago e o cálculo de saldo da parcela permanecem os campos existentes.
- A projeção seleciona cada parcela uma vez pelo vencimento. O total contratado soma a parcela uma vez; “a receber no mês” soma o saldo da parcela limitado a zero. Pagamento parcial reduz o saldo; quitação leva o saldo projetado a zero. A alteração do relatório não reescreve pagamentos históricos.
- A seleção mensal inclui mês corrente, 24 meses seguintes, meses de venda/vencimento já registrados e meses vazios; a preferência de seleção é local e não altera o schema.
- Gráfico e PDF distinguem valores da coorte por data de venda, parcelas vencendo e pagamentos por data de pagamento. O detalhe mensal por vencimento usa a lista projetada.

### Ponto pendente de semântica de exportação

O CSV acessado em “Exportar CSV Deste Mês” permanece baseado em vendas cuja `data_venda` pertence ao mês selecionado. Assim, um mês futuro com vencimentos, mas sem novas vendas naquela competência, pode ter projeção no Financeiro e exportação CSV vazia. O exportador contém datas de venda e vencimento, mas não transforma o arquivo em extrato de vencimentos nem inclui agrupamento por `data_pagamento`. O relatório PDF mensal contém os detalhamentos adicionados pela Fase 04.

Isto é uma diferença de população/semântica, não evidência de duplicação ou alteração de pagamento. A lacuna de exportar projeção foi tratada na **Fase 06** com a ação separada “Exportar previsão CSV”, filtrada por vencimento. O CSV histórico continua na coorte por data de venda; pagamentos por data real seguem métrica separada. Ver [relatório Fase 06](FASE06_EXPORTACAO_PROJECAO_CSV_V2.md). Nenhuma lógica histórica do CSV ou pagamento foi alterada.

O relatório legado por período também seleciona vendas pela data de venda e soma o acumulado pago dessas vendas. O rótulo/contexto pode ser interpretado como total recebido no período; deve permanecer claramente identificado como acumulado da coorte ou ser ajustado em tarefa própria após decisão. Não se deve converter silenciosamente para pagamentos por data sem conferir compatibilidade histórica.

## Resultado dos testes desta execução

| Verificação | Resultado | Limite |
|---|---|---|
| `:app:testDebugUnitTest` | PASSOU, Gradle `UP-TO-DATE` | Inclui a suíte presente; sem afirmar novo teste executado se não houve recompilação. |
| `:app:testReleaseUnitTest` | PASSOU, `UP-TO-DATE` | Idem. |
| `:app:compileDebugAndroidTestKotlin` | PASSOU, `UP-TO-DATE` | Apenas compilação; não é execução de instrumentação. |
| `:app:lintDebug` | PASSOU, 0 erros / 66 avisos | A contagem XML e a soma das categorias são 66. |
| `:app:lintRelease` | PASSOU, 0 erros / 68 avisos | Debug + dois `MonochromeLauncherIcon`. |
| `:app:assembleDebug` | PASSOU, `UP-TO-DATE` | Não foi feito novo APK nem sobrescrito artefato anterior nesta fase. |
| `adb devices -l` | PASSOU a consulta; nenhum dispositivo listado | Sem instalação, runner, limpeza ou operação em dados de aparelho. |
| `git diff --check` | PASSOU | Avisos Git de conversão LF/CRLF em documentação preexistente não indicaram erro de whitespace. |

O Gradle encerrou com `BUILD SUCCESSFUL` (84 ações: 4 executadas e 80 up-to-date). A contagem categórica e o XML de lint da Fase 06 confirmaram 66 avisos Debug e 68 Release; os resumos iniciais desta fase estavam subcontados em um por variante. Não foram encontrados erros.

### Regressão funcional sintética

Os testes Android instrumentados para algumas rotas e projeções estão presentes e compilam, mas nenhum foi executado em runtime nesta fase. O conjunto unitário cobre cálculos de projeção; isso não valida persistência/UI/integridade ponta a ponta. Sem dispositivo listado, os seguintes cenários ficam **NÃO EXECUTADOS nesta fase**: cadastro/edição/exclusão de clientes e vendas; parcelamento e datas reais; pagamentos parciais/quitados e recálculo após editar/excluir; histórico por cliente; fotos, câmera e galeria; PDF/CSV em leitor; WhatsApp; backup/restauração pela UI; personalização e preferências após reinício; light/dark em dispositivo; navegação, botão Voltar e projeção em runtime. Não usar dados reais.

Para próxima sessão com dispositivo, propor AndroidTest Fase 03/04 e checklist manual com base inteiramente sintética; antes de instalar, confirmar pacote/estado existente e obter autorização específica. Nenhum teste Android instrumentado foi executado nesta execução.

## Atualização V1.0.14 → V2.0.0

Matriz proposta, ainda não executada. O pacote oficial deverá permanecer `com.vendassimples.app`; versão candidata planejada pelo pedido é V2.0.0, com `versionCode` futuro estritamente superior a 14, a confirmar contra o Console. A prévia `.v2preview` não demonstra compatibilidade de Billing/upgrade do pacote oficial.

| Área | Preparação/critério de aprovação | Estado |
|---|---|---|
| Identidade/assinatura | Application ID oficial idêntico; comparar chave de upload/certificado com configuração da conta e confirmar assinatura Play App Signing; código maior que 14 | Pendente; sem Console/artefato oficial desta fase |
| Banco | Instalar V1.0.14 e atualizar por cima com dados sintéticos; IDs, clientes, vendas, parcelas, pagamentos e integridade referencial preservados; schema 3 abre sem migração destrutiva | Pendente em aparelho/faixa Play |
| Fotos | Verificar fotos vinculadas antes/depois e abertura/exportação; não apenas existência dos registros | Pendente |
| Preferências | Preservar nome do negócio/tema; confirmar preferência do mês financeiro e fallback quando ausente | Pendente |
| FULL_ACCESS | Verificar entitlement após upgrade e fluxo “restaurar compras”; não depender de banco/backup para licença | Pendente; teste Play real |
| FREE | Conferir contador/limite de 30 e tentativa de 31ª venda sem perda de conteúdo existente | Pendente em instalação e atualização isoladas |
| Vendas/pagamentos | Comparar totais, centavos, parcelas, pagamentos parciais e quitações antes/depois, incluindo datas históricas | Pendente |
| Billing | Testar compra única, aprovada, pendente, cancelada/recusada, restauração e Billing indisponível por faixa apropriada Play, package oficial e conta tester | Pendente; Debug paralelo não serve como evidência final |
| Reinstalação/restauração | Separar reinstalação, restore de backup e restore de entitlement; falhas não podem apagar dados | Pendente |

Não foi instalada/atualizada a V1 oficial nesta etapa. Atualização real e Billing Play devem ser realizados em faixa interna/fechada apropriada, com autorização operacional e dados sintéticos.

## Lint e DEX/R8

Os 66 avisos Debug e 68 Release não bloquearam as tarefas (zero erros). Categorias observadas: `SetTextI18n` (40), `UseKtx` (11), `IconLauncherShape` (5), `ViewConstructor` (3), `UnusedResources` (2), `DataExtractionRules` (1), `DrawAllocation` (1), `ExifInterface` (1), `ObsoleteSdkInt` (1), `UsableSpace` (1) em ambas as variantes; Release tem ainda dois avisos `MonochromeLauncherIcon`.

- **Revisar por possível impacto:** `DataExtractionRules` (regras de backup/extração e privacidade), `UsableSpace` (cálculo de espaço em backup), `ExifInterface` (orientação de foto/compatibilidade), `DrawAllocation` (alocação em desenho).
- **Conhecidos/não bloqueantes imediatos:** `SetTextI18n` (strings hardcoded e localização), `UseKtx` (sugestões idiomáticas), `IconLauncherShape` e `MonochromeLauncherIcon` (acabamento/ícones), `ViewConstructor` (views programáticas), `UnusedResources` (limpeza após confirmar uso), `ObsoleteSdkInt` (checagem redundante para minSdk atual).
- Não foram aplicadas supressões, minificação ou refatorações nesta fase. A classificação não substitui inspeção individual de cada local antes de release.

Inspeção de `app/build.gradle`: não há `minifyEnabled`, `shrinkResources`, `multiDexEnabled` nem regra/proguard file associado; portanto minificação R8 não está configurada. `assembleDebug` usa pipeline D8/DEX; não foi gerado build Release nesta fase, nem mapping R8. Não alterar essa configuração automaticamente. Quatro APKs históricos ignorados por `*.apk` foram encontrados em `dist/debug`; todos foram preservados, nenhum foi criado ou sobrescrito nesta fase. Nenhum keystore, arquivo de propriedades de assinatura ou AAB foi identificado como arquivo rastreado; não foram encontrados arquivos candidatos desse tipo no diretório `dist`.

## Diff acumulado e conjunto candidato à consolidação

O conjunto inicial em `feature/v2.0-integracao` inclui as mudanças das Fases 02–04, além de documentação cumulativa já modificada antes desta execução. O índice estava vazio. Artefatos APK ignorados não entram no commit. Nesta fase foram alterados somente documentação de continuidade e este relatório; nenhum código, metadado Android, artefato ou dado de dispositivo foi alterado.

**Arquivos candidatos ao commit de consolidação (28):**

```text
README.md
app/build.gradle
app/src/androidTest/java/com/example/controlevendas/BackupInstrumentedTests.kt
app/src/androidTest/java/com/example/controlevendas/BackupTestContext.kt
app/src/androidTest/java/com/example/controlevendas/FinalUiInstrumentedTests.kt
app/src/debug/AndroidManifest.xml
app/src/main/java/com/example/controlevendas/FinancialProjection.kt
app/src/main/java/com/example/controlevendas/FinancialReportPreferences.kt
app/src/main/java/com/example/controlevendas/LocalDatabase.kt
app/src/main/java/com/example/controlevendas/MainActivity.kt
app/src/main/java/com/example/controlevendas/Models.kt
app/src/test/java/com/example/controlevendas/FinancialProjectionTest.kt
docs/CHANGELOG_PROJECT.md
docs/DECISOES.md
docs/FASE02_APK_PREVIEW_V2.md
docs/FASE03_MENU_PRINCIPAL_V2.md
docs/FASE04_ESPACAMENTO_FOTOS_NOVA_VENDA.md
docs/FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md
docs/FASE05_REGRESSAO_PRE_RELEASE_V2.md
docs/HISTORICO_TESTES.md
docs/HISTORICO_VERSOES.md
docs/INDEX.md
docs/MANUTENCAO_POS_LANCAMENTO.md
docs/NEXT_STEPS.md
docs/PROJECT_STATUS.md
docs/REGRAS_FINANCEIRAS.md
docs/TESTING_HISTORY.md
docs/VALIDACAO.md
```

Lista conferida contra o status inicial; antes do commit futuro, repetir `git status`, revisar diff completo e fazer staging seletivo. Esta entrega não cria commit nem autoriza integração.

## Decisão de prontidão

**NO-GO para preparar/publicar Release V2.0 agora.** Prosseguir apenas com a consolidação local e regressão planejada. Motivos: falta runtime sintético desta worktree; matriz de upgrade oficial e assinatura não executada; Billing real não testado em faixa Play com pacote oficial; exportação CSV ainda tem escopo por data de venda e precisa de decisão explícita diante da nova projeção por vencimento. A homologação manual relatada é positiva e específica, mas não elimina essas pendências.

**Atualização posterior:** a lacuna de oferecer CSV da projeção foi atendida pela Fase 06 com ação separada por vencimento, preservando o CSV histórico. O NO-GO continua por runtime/SAF e atualização oficial, assinatura e Billing ainda pendentes. Consulte [Fase 06](FASE06_EXPORTACAO_PROJECAO_CSV_V2.md).

Não houve alteração de master, push, merge, commit, versionamento, geração AAB, publicação, instalação ou operação em dispositivo. FREE 30, FULL_ACCESS compra única, ausência de assinatura, Billing 9.1.0, IDs/relações SQLite, compatibilidade pretendida V1 e schema 3 permanecem preservados por inspeção.
