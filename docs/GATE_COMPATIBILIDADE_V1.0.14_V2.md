# Gate de compatibilidade V1.0.14 → V2.0

**Data da auditoria:** 15/12/2026
**Worktree:** `.worktrees/v2.0-integracao`
**Branch / HEAD:** `feature/v2.0-integracao` / `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`
**Classificação:** auditoria parcial; **NO-GO para produção**.

## Escopo e preservação

O pedido foi auditar a migração V1.0.14 → V2.0, backup/restauração, dados financeiros, limite FREE/Billing e preparar validação pré-release sem alterar funcionalidades. O status inicial confirmou a worktree, branch e HEAD esperados. Alterações locais preexistentes foram preservadas. Não houve instalação, acesso a dados reais, commit, push, merge, tag ou publicação.

## Estrutura e migração observadas

O código versionado no HEAD-base `83915109` declara `LocalDatabase.DB_VERSION = 3`. A estrutura V1.0.14 contém `CLIENTES`, `VENDAS`, `PAGAMENTOS`, `FOTOS_VENDA`, `SYNC_DIRTY` e `SYNC_DELETIONS`; `VENDAS` mantém valores em centavos, parcelas e `id_venda_pai`. `app/build.gradle` declara `versionCode 14`, `versionName 1.0.14`, application ID Release `com.vendassimples.app` e sufixo Debug `.v2preview`.

O código local não commitado eleva o banco a schema 6, com passos incrementais:

| Origem → destino | Alteração observada |
| --- | --- |
| 3 → 4 | Adiciona `CLIENTES.celular` e cria `PRODUTOS`/índice. |
| 4 → 5 | Cria `FOTOS_PRODUTO`. |
| 5 → 6 | Cria `VENDAS_LOGICAS`, `VENDA_ITENS` e índices. |

Inspeção estática mostra que os passos não removem nem recriam as tabelas financeiras antigas. A migração 5→6 cria estruturas vazias: não converte vendas antigas em produtos/itens artificiais. `getRelatorio()` ainda lê parcelas de `VENDAS`, mapeando a lista de itens como vazia quando não há snapshot associado. Fotos históricas de venda seguem em `FOTOS_VENDA`; fotos novas de produto usam `FOTOS_PRODUTO`/snapshot do item.

O schema 6 não declara constraints SQLite `FOREIGN KEY` entre `VENDA_ITENS`, `VENDAS_LOGICAS`, `VENDAS` e catálogo. As relações são mantidas pela lógica de aplicação. O teste sintético verifica invariantes e IDs, mas a ausência de constraints nativas permanece risco para auditoria de integridade; antes do release, decidir se a validação transacional/aplicacional existente é suficiente ou se uma evolução de schema separada é necessária. Esta auditoria não altera o schema.

## Backup e restauração observados

O formato externo permanece 2; backups novos declaram schema 6. `BackupValidator` aceita schemas 3–6 e usa verificações específicas para estruturas conhecidas. `BackupManager` migra backup schema 3 para 4, depois 5 e 6 em arquivo temporário, valida novamente e só então entrega o banco à substituição transacional. Inspeção do fluxo confirma que o arquivo selecionado não é a cópia migrada; a restauração exige `FULL_ACCESS`, e entitlement não é armazenado no backup.

Existem casos AndroidTest locais para fixture schema 3, restore schema 3→6, schema 4/5→6, fotos, rejeição de arquivo inválido/incompatível, preservação da base em falha e transação de substituição. Esses casos estavam preparados no código, não executados nesta auditoria.

Foi acrescentado `testV14Schema3MigrationPreservesRepresentativeFinancialDataset` em `BackupInstrumentedTests.kt`, que cria somente em namespace de teste uma fixture schema 3 com clientes de nomes semelhantes, cliente sem vendas, três parcelas, compras pagas/parciais/pendentes, fotos de venda, IDs, valores e 100 registros adicionais. O teste compara contagens/IDs/associações, soma vendida/recebida/pendente, fotos, integridade SQLite, ausência de histórico fictício/itens fabricados e bytes da cópia fonte. Resultado de execução: **NÃO EXECUTADO** (Gradle não configurou o projeto offline por ausência do plugin AGP 8.9.1 no cache de trabalho).

## FREE, Billing, relatórios e exportações

Inspeção local de `ReleaseCompatibilityTest` verifica limite em 30 vendas lógicas, bloqueio da venda seguinte e IDs de produto/opção `full_access`/`full-access`; `app/build.gradle` declara Billing 9.1.0. A lógica de contagem usa distinct por `COALESCE(id_venda_pai, id_venda)`, portanto parcelas de uma compra representam uma venda lógica. Os testes unitários do gate e de estados simulados de licença aparecem na suíte local.

Isso não comprova transação, restauração de compra nem configuração de produto na Play. Nenhuma compra foi feita e a Play Console não foi consultada. Relatórios e exportadores foram identificados na base, mas a comparação de suas saídas antes/depois da migração não foi executada; valores agregados em memória da fixture fazem parte de teste preparado, não de resultado observado.

## Execução de validação nesta auditoria

| Verificação | Resultado |
| --- | --- |
| Confirmar worktree/branch/HEAD/status | **PASSOU**; alterações locais foram preservadas. |
| ADB `devices -l` | **NÃO EXECUTADO**: ADB encerrou com `Cannot mkdir '\\.android': Permission denied`, antes de listar dispositivos. |
| Descoberta de emulador (auditoria inicial) | **INCOMPLETA**: `emulator` não estava no `PATH`; inspeção posterior encontrou `emulator.exe` em `<ANDROID_SDK_ROOT>\emulator`, sem AVD registrado. |
| Wrapper com `--offline` e home Gradle da worktree | **BLOQUEADO antes dos alvos**; wrapper tentou obter Gradle 8.11.1 e a rede foi negada. |
| Gradle 8.11.1 direto, JBR 21.0.10, home Gradle da worktree, `--offline` | A distribuição iniciou; a configuração do build falhou porque AGP `com.android.application:8.9.1` não está no cache isolado. Nenhum alvo de teste/build/lint foi executado. |
| AndroidTest runtime | **NÃO EXECUTADO**. |
| `git diff --check` | **PASSOU**; sem erros de whitespace. Git avisou que alguns documentos serão normalizados de LF para CRLF na próxima escrita Windows. |

Há logs locais anteriores em `dist/debug/fase07d-logs-20261215-102108` que registram os seis alvos bem-sucedidos, 64/64 testes unitários por variante e APK Debug conferido. Esses logs são evidência daquela execução/estado do código; não incluem o novo teste instrumentado acrescentado nesta auditoria e não substituem a validação deste diff completo. O relato do proprietário sobre a instalação e 13 fluxos manuais no Galaxy S22 permanece classificado como homologação manual relatada; não equivale a AndroidTest runtime nem a migração formal da V1.0.14.

## Isolamento e plano para AndroidTest runtime

O runner `BackupInstrumentedTests` usa `BackupTestContext` em caminhos próprios de banco, arquivo, cache e preferências com namespace `.test`. Entretanto, o runner também chama `FinalUiInstrumentedTests.prepare()`, que abre a `MainActivity` pelo `targetContext` e redefine/restaura preferências do app alvo. Alguns métodos substituem o banco da activity por contexto sintético; isso não demonstra isolamento integral de toda a suíte. Portanto, não executar a suíte inteira no Galaxy S22 com dados existentes.

Na inspeção inicial, `emulator` não estava no `PATH`, e o ADB falhou antes de enumerar dispositivos. Inspeção posterior do SDK encontrou o executável por caminho completo, imagem API 35 instalada, mas lista de AVD vazia e `avdmanager`/`sdkmanager` ausentes. A preparação de AVD automatizada depende da instalação explícita de Android SDK Command-line Tools (latest). O próximo runtime deve usar AVD descartável dedicado, sem conta/arquivos/dados comerciais. Não executar `final-ui` ou suite completa em aparelho real; nunca mirar `com.vendassimples.app` oficial. Ver [plano de isolamento e roteiro PowerShell](ANDROIDTEST_ISOLAMENTO_INTEGRIDADE_V2.md). Nenhum teste/runtime foi iniciado nesta revisão; NO-GO permanece.

## Critérios objetivos de GO/NO-GO

**GO somente depois de:**

1. Executar matriz dos seis alvos no diff atual e registrar XMLs/resultados; executar AndroidTest em AVD isolado.
2. Passar o fixture representativo V1.0.14/schema 3 e restore de backups legados/schemas suportados, com dados financeiros, IDs, parcelas, pagamentos, fotos e origem intactos.
3. Comparar relatórios e exportações CSV/PDF antes/depois usando a mesma fixture sintética; validar leitura, totais e ausência de duplicação.
4. Verificar FREE 30/31 e contagem de venda com múltiplos itens em teste automatizado; manter Billing/Play real como gate separado, sem inferi-lo de testes simulados.
5. Planejar atualização in-place apenas no package oficial e com assinatura/versionCode apropriados em ambiente controlado, usando cópia protegida de fixture V1.0.14; não usar o Galaxy S22 com dados reais como laboratório.
6. Resolver/documentar a estratégia para ausência de foreign keys nativas no schema 6.

Até completar estes itens, classificação permanece **NO-GO para produção**. APK `.v2preview` atualizado não prova upgrade in-place de `com.vendassimples.app`; não gerar/instalar APK oficial nesta tarefa.
