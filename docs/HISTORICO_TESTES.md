# Histórico de testes e qualidade

## Fase 07E — crash do autocomplete Nova Venda (14/12/2026)

Stack trace do Galaxy S22 fornecido pelo proprietário confirmou `UnsupportedOperationException` por `EmptyList.clear` em `ArrayAdapter.clear` durante `SuggestionArrayAdapter.publishResults`. Correção local usa `MutableList` e cópia mutável de propriedade do adaptador; testes instrumentados foram ampliados para filtro vazio, filtragem/repopulação, IDs e abertura/cancelamento em DB sintético e após migração schema 5→6. Testes/build ainda não executados; sem APK novo ou homologação após correção. Ver [relatório Fase 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md).

Tentativa de `:app:compileDebugKotlin --offline` com JBR 21.0.10 falhou antes do compilador: sem `GRADLE_USER_HOME`, sem permissão para criar lock sob `<GRADLE_USER_HOME>`; com `<GRADLE_USER_HOME>`, `AccessDeniedException` no `gradle-8.11.1-bin.zip.lck`. Nenhuma suíte executada.

## V2 — Fase 07A, dashboard simplificado (08/12/2026)

Execução Windows 08/12 comprovada por logs/XMLs: 55/55 testes Debug e 55/55 Release aprovados, 0 falhas/erros/ignorados, inclusive métricas financeiras, quatro testes CSV e status `VENCIDO` nas duas variantes. Compilação AndroidTest passou (runtime pendente); lint 0 erros/68 avisos Debug e 0/70 Release; `assembleDebug` aprovado, 32 tarefas executadas. APK `.v2preview` validado, 7.347.411 bytes, SHA-256 `B508019A1FA84D609F888E46F5B8D90DE4F9272D66A78B52A6ECB886D5168F53`, assinatura Debug v2. O script inicialmente falhou após a matriz por estar em UTF-8 sem BOM; correção BOM/verificador passou casos sintáticos e funcionais em PowerShell 5.1/7. AndroidTest runtime e Galaxy S22 pendentes. Ver [relatório Fase 07A](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md).

O proprietário relatou que a tentativa Windows inicial de 08/12 falhou em `:app:compileDebugKotlin`, antes dos testes; o log comprova três referências não resolvidas no expansor (`text`, `contentDescription`, `isSelected`). Causa: propriedades de Button usadas na lambda comum `() -> Unit` sem receiver. Callback corrigido com referência explícita; execução Windows posterior comprovou compilação/matriz aprovadas. Ver resultado Fase07A acima.

Este documento registra resultados documentados no momento de cada fase. Não transforma teste antigo em aprovação do código atual, nem compilação AndroidTest em execução instrumentada.

| Marco | Cobertura/resultado documentado | Limite |
|---|---|---|
| 29/09 — `4e08155` | Primeira suíte `MoneyRulesTest`; a documentação a associa a validação pré-Billing. | A contagem exata de teste executado nesta primeira ocorrência não está reunida neste arquivo. |
| 02/10 — `d8e6fcf` | `BackupFormatTest` adicionado para formato/compatibilidade. | Não prova recuperação física em todos dispositivos. |
| V10 beta — `99f41e7` | O relatório registra 8 testes unitários (6 `MoneyRulesTest`, 2 `BackupFormatTest`), `testDebugUnitTest assembleDebug bundleRelease` aprovados, e 8 checks de navegação/filtros mais 13 checks de UI em AVD Android 15/API 35 em rodadas documentadas. | A pesquisa com teclado teve digitação incompleta; gravação financeira e regressão completa não foram validadas. Rodada final com fonte a 200% encontrou ANR/árvore nula e não foi aprovada; os checks anteriores não aprovam o APK final. Ver [ATUALIZACAO_ALPHA_UI_BILLING](ATUALIZACAO_ALPHA_UI_BILLING.md). |
| V11 — `eae7711`–`8aa3488` | Testes de identidade, compatibilidade, backup/restore, CSV, gráfico percentual e instrumentação de UI. O histórico de release registra progressão de 16→27→35 testes por variante e casos nativos; no tag RC: 35 por variante, 44 execuções nativas de layout, 10 checks de UI e 12 testes de backup conforme mensagem da tag/documentação. | Resultados e número variam por etapa/escopo; consultar [RELEASE_V11](RELEASE_V11.md). Não comprova Play/produção. |
| V11 em aparelho — Fase 6B.1 | Relatório registra 13/13 verificações manuais aprovadas pelo usuário em Samsung Galaxy S22+ / Android 16. | Evidência relatada pelo usuário, não executada/observada diretamente pelo Codex; é somente V11 e não aprova V12. |
| Fase 2–4 | Suíte de backup endurecida, testes de transferência/validação; política, lint e instrumentação local. Fase 4 registra `BUILD SUCCESSFUL`, zero erros de lint e 66 avisos por variante no código V11. | Relatórios registram erros transitórios e execuções separadas. Não homogenizar contagens de diferentes commits. |
| Fase 6B | 43/43 unit tests debug e release, build debug e compilação AndroidTest; 0 erros lint/66 avisos por variante. | ADB/device indisponível naquele ambiente; AndroidTest não foi executado em runtime. |
| Fase 7H — V12 integrada | 43/43 debug e 43/43 release; `lintDebug`/`lintRelease` 0 erros e 67 avisos por variante; `compileDebugAndroidTestKotlin`, `assembleDebug` e diff-check passaram. | AndroidTest compilado, não executado. Sem teste físico, API 24 ou Play Billing real. Consulte [relatório 7H](FASE7H_INTEGRACAO_REGRESSAO_V12.md). |
| Fase 7I — AAB V12 | `bundletool validate`, leitura de manifesto, `jarsigner`, certificados, hash e inspeção direcionada de conteúdo passaram conforme registro. | AAB não comprova upload ou aceitação pela Console. A varredura de conteúdo é heurística. Consulte [relatório 7I](FASE7I_AAB_V12.md). |

## Evolução da cobertura

Testes foram ampliados de regras monetárias para formato de backup, transação de restauração, identidade, compatibilidade, CSV (parser estrito, valores, caracteres e colunas), percentuais, política e UI/backup instrumentados. O histórico Git aponta adições/modificações nos commits `4e08155`, `d8e6fcf`, `eae7711`, `bc70079`, `2b88ccd`, `8fed0b2`, `0a85fe0`, `8aa3488`, `b2e65a0` e `5467c40`.

## Gaps de homologação V12

- [ ] Executar instrumentação em aparelho/emulador; compilar não conta como executar.
- [ ] Validar runtime na API mínima 24 e Android 16/API 36.
- [ ] Atualizar V11→V12 pela Google Play Alpha com dados controlados.
- [ ] Executar teste real de Billing (aprovada, cancelada/recusada, pendente, reconhecimento, restauração) em conta de licença de teste.
- [ ] Confirmar política pública e declarações atuais da Console.
- [ ] Validar exportações/compartilhamento e backup/restauração em instalação descartável com dados sintéticos.

## V13 — estado posterior ao relatório da Fase 13

O relatório da Fase 13 registra 46 testes unitários aprovados, compilação de AndroidTest, build debug e lint sem erros/67 avisos. O proprietário relatou validação visual/fluxos no S22+ e restore V12→V13 Debug. O AAB local release foi validado depois com SHA-256 `33D0906198E439304887A59AB683AF723636DEEE6ACAF51025BD073C42ED6642`. Esses registros não comprovam runtime instrumentado, atualização direta pela Play, execução em API24 ou compra/restauração Play real. Status Alpha envio 6 “Em análise” em 19/10/2026 é relato do proprietário, não teste observado. Consulte [Pendências atuais](PENDENCIAS_ATUAIS.md).

## V14 — validação funcional local (19/10/2026)

Na branch `feature/v14-pdf-identidade-privacidade`, 46/46 testes unitários passaram em debug e 46/46 em release. `compileDebugAndroidTestKotlin`, `lintDebug`, `lintRelease` e `assembleDebug` passaram; lint reportou 0 erros e 67 avisos por variante. ADB não iniciou porque não pôde criar `\.android` no sandbox, e não havia AVD listado; AndroidTest runtime, inspeção visual do PDF, aparelho real e API24 não foram executados. Consulte [relatório funcional da Fase 14](FASE14_FUNCIONAL_PDF_PRIVACIDADE.md).

O proprietário posteriormente informou ter homologado manualmente as mudanças funcionais V14 e confirmado funcionamento correto. Esta evidência é **RELATADA PELO PROPRIETÁRIO**; não substitui o AndroidTest runtime nem foi observada pelo Codex.

No fechamento do release V14 (19/10/2026), `testDebugUnitTest`, `testReleaseUnitTest`, `compileDebugAndroidTestKotlin`, `lintDebug`, `lintRelease` e `bundleRelease` passaram juntos. Os testes unitários e a compilação AndroidTest estavam atualizados; lint teve 0 erros e 67 avisos por variante. Bundletool validou o AAB e seu manifesto, e `jarsigner -verify` confirmou a assinatura. AndroidTest runtime, API24, atualização via Play e Billing real continuam pendentes. Hash e metadados constam em [Fase 14](FASE14_FUNCIONAL_PDF_PRIVACIDADE.md).

## Fase 16 — Light Mode e Dark Mode (23/10/2026)

Na worktree isolada `feature/fase16-light-dark-mode`, baseada no código V14 `dfb87e6`, `:app:testDebugUnitTest` e `:app:testReleaseUnitTest` passaram com 46 testes por variante. Na Fase 16C, instrumentação executada no Galaxy S22 SM-S906E / Android 16/API 36 passou 38/38 testes de backup e 19 testes de UI em cada uma das quatro combinações claro/escuro e fonte 1,0/1,3 (76/76 execuções). A causa do `.db.corrupt` foi corrigida no cleanup do arquivo temporário; backup format/schema não mudaram. `compileDebugAndroidTestKotlin`, lint debug/release (0 erros, 63 avisos debug e 65 release) e `assembleDebug` passaram. APK paralelo code14/name1.0.14, pacote `.fase16`, entregue em `dist/debug`; o runner `.fase16.test` foi removido após os testes. O proprietário informa que concluiu os testes manuais no S22 e que todos os cenários executados passaram (aprovação relatada, sem inventário individual). A integração Git foi concluída na PR [#7](https://github.com/rg-carraro/vendas-simples-android/pull/7), merge `a742c9139950c6098b4a4960c181e97a45b48fb7`. Veja [relatório Fase 16](FASE16_LIGHT_DARK_MODE.md) e [homologação final 16C](FASE16C_HOMOLOGACAO_FINAL.md).

## Fase 16G — build Debug unificada (23/10/2026)

No worktree limpo no commit integrado `a742c9139950c6098b4a4960c181e97a45b48fb7`, `:app:testDebugUnitTest` e `:app:testReleaseUnitTest` passaram com 46/46 cada; `:app:compileDebugAndroidTestKotlin`, `:app:lintDebug`, `:app:lintRelease` e `:app:assembleDebug` passaram. Lint: 0 erros, 63 avisos Debug e 65 Release. `:app:connectedDebugAndroidTest` passou 38/38 testes de backup no Galaxy S22 SM-S906E / Android 16/API 36, com fixtures sintéticas. O APK foi verificado e instalado em paralelo à V14. A UI visual não foi re-homologada nesta build; a Fase 16C registra 76/76 testes automatizados de interface no mesmo código-base. Artefato, hash, package e comandos constam em [relatório 16G](FASE16G_BUILD_UNIFICADA.md).

Use os registros `PASSOU`, `FALHOU`, `NÃO EXECUTADO` com commit/versão, ambiente, aparelho/API e evidência. A lista de regressão reutilizável está em [VALIDACAO](VALIDACAO.md) e [regressao-release skill](../.agents/skills/regressao-release/SKILL.md).

## Fase 17B — Interface Clean (26/10/2026)

Na branch `feature/fase17b-interface-clean`, commit `21e5f824914339944efd6110ad91a0082178aad7`, baseada no merge Fase16 `a742c913`, passaram 46/46 testes unitários Debug e Release, compilação AndroidTest, lint Debug/Release sem erros e `assembleDebug`. No Galaxy S22 SM-S906E / Android 16, o runner direto passou 20/20 testes `final-ui`; a suíte instrumentada de backup passou 38/38, e persistência após restart passou 1/1. O proprietário informa aprovação visual em claro e escuro. Câmera/galeria reais e Billing oficial não foram testados. Consulte o [relatório da Fase 17B](FASE17B_INTERFACE_CLEAN.md).

## Fase 17D — build consolidada da master (26/10/2026)

No commit de código `21e5f824914339944efd6110ad91a0082178aad7`, passaram novamente 46/46 testes unitários Debug e Release, `compileDebugAndroidTestKotlin`, `assembleDebug` e lint Debug/Release (0 erros). No S22, com o runner correspondente ao mesmo commit instalado por `adb install -r`, passaram 38/38 testes de backup sintético, 1/1 teste de persistência e 20/20 testes `final-ui`. A integração não alterou a V14 oficial nem os metadados 14/1.0.14. A build paralela não valida compras Billing reais; intents reais de câmera/galeria não foram executados. O APK local e os limites estão no [relatório Fase 17D](FASE17D_MASTER_CONSOLIDADA.md).

## V2 — Fase 04, espaçamento de fotos (04/12/2026)

Na branch `feature/v2.0-integracao`: 46/46 unitários Debug e Release, compilação AndroidTest, lint Debug (0 erros/65 avisos), lint Release (0 erros/67 avisos) e `assembleDebug` passaram. AndroidTest runtime e validação manual não executados: `adb devices -l` não listou dispositivos. APK `.v2preview`, metadados, assinatura e SHA-256 estão em [FASE04_ESPACAMENTO_FOTOS_NOVA_VENDA.md](FASE04_ESPACAMENTO_FOTOS_NOVA_VENDA.md).

## V2 — Fase 05, consolidação e regressão pré-release (07/12/2026)

Na branch `feature/v2.0-integracao`, HEAD `8def2030eb51bd7e9f6210440058a04c9e3befcc`: os seis alvos `testDebugUnitTest`, `testReleaseUnitTest`, `compileDebugAndroidTestKotlin`, `lintDebug`, `lintRelease` e `assembleDebug` terminaram `BUILD SUCCESSFUL`; unitários 49/49 por variante estavam up-to-date, lint 0 erros/65 avisos Debug e 0 erros/67 Release. ADB não listou dispositivos. Instrumentação runtime, CRUD, fotos/câmera/galeria, exportação, WhatsApp, backup/restauração, reinício e atualização oficial **NÃO EXECUTADOS** nesta fase. O proprietário RELATOU aprovação no Galaxy S22 para rotas de Clientes/Histórico, meses futuros e projeções março/abril 2027 nos valores registrados no relatório Fase 05. Não representa aprovação integral nem AndroidTest runtime. `git diff --check` passou. Ver [relatório](FASE05_REGRESSAO_PRE_RELEASE_V2.md).

## V2 — Fase 04, navegação e projeção financeira (07/12/2026)

Execução final na branch `feature/v2.0-integracao`: Debug 49/49 e Release 49/49 testes unitários; `compileDebugAndroidTestKotlin`, lint Debug (0 erros/65 avisos), lint Release (0 erros/67 avisos) e `assembleDebug` passaram. AndroidTest runtime **NÃO EXECUTADO**; `adb devices -l` não listou hardware/emulador. Testes acrescentados cobrem retorno Menu/Clientes/Histórico, indicadores futuros e cenário sintético 07/12/2026 de R$ 900,00 em 3 parcelas, consultando vencimentos retornados da base SQLite de teste, pagamentos parcial/quitado, múltiplos clientes e ausência de duplicidade. O runner no dispositivo continua pendente. Detalhes do APK e riscos em [FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md](FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md).

## V2 — Fase 06, exportação CSV da projeção (07/12/2026)

Na branch `feature/v2.0-integracao`, HEAD de base `8def2030`, passaram os seis alvos Gradle; unitários 52/52 Debug e Release, AndroidTest compilado, lint 0 erros/65 avisos Debug e 0/67 Release, assembleDebug. Testes sintéticos março/abril 2027, parcial/quitada, vazios, virada de ano, repetição, Unicode, escaping/BOM e totais comparados com `FinancialProjection` em centavos passaram. Parser CSV Python validou uma fixture gerada pelo Kotlin. ADB sem dispositivo; runtime, seletor SAF, Excel real e tema em aparelho **NÃO EXECUTADOS**. APK e detalhes em [Fase 06](FASE06_EXPORTACAO_PROJECAO_CSV_V2.md).

### Fase 06F — execução Windows e correção da fixture `VENCIDO` (08/12/2026)

O proprietário informou `help --offline` aprovado e executou `:app:testDebugUnitTest --rerun-tasks`; os 12 XMLs Debug somam 53 testes, 1 falha, 0 erros e 0 ignorados. Na classe de exportação, 3/4 casos passaram. O XML (`2026-12-08T14:20:37Z`) registra esperado `VENCIDO`, encontrado `PAGO PARCIALMENTE` em `overdueStatusMatchesTheExistingInstallmentState`. Causa: fixture com vencimento 15/12/2026 e referência de hoje 07/12/2026. A referência foi ajustada para 20/12/2026, sem alterar o exportador/regra ou valores. Correção ainda sem reexecução; restante da matriz e APK permanecem pendentes. Ver [relatório Fase 06F](FASE06F_BUILD_WINDOWS_V2.md).

Na reexecução Windows posterior em 08/12, os logs comprovam os seis alvos: 53/53 testes Debug e 53/53 Release, VENCIDO/CSV aprovados, AndroidTest compilado, lint 0 erros (66/68 avisos) e assembleDebug com 32 tarefas executadas. O APK final `.v2preview` foi verificado com `aapt`/`apksigner`: 7.343.275 bytes, SHA-256 `837D0282D396E20061D597332F400E678FC91F6A0E85050856E30612DB49E37E`, assinatura Debug v2. A falha pós-build foi falso negativo do verificador do rótulo, corrigido para captura UTF-8 e comparação exata em campos localizados; a causa de baixo nível não foi possível determinar sem o badging bruto da execução falha. AndroidTest runtime não foi executado. Evidência e limites em [relatório Fase 06F](FASE06F_BUILD_WINDOWS_V2.md).
## 12/12/2026 — Reconciliação da homologação manual V2.0 Fase 07B

O proprietário declarou 19/19 cenários manuais aprovados no Galaxy S22, zero falhas relatadas. A primeira mensagem informou 17 aprovados e dois não executados; a segunda informou a aprovação dos dois restantes. Sem logs/capturas individuais; classificação **HOMOLOGAÇÃO MANUAL RELATADA PELO PROPRIETÁRIO — GALAXY S22**. A correspondência com o roteiro anterior de 18 itens está documentada em [FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md). Não inferir aprovação de itens sem correspondência direta. AndroidTest runtime e cenários destrutivos não foram cobertos por essa declaração.
## V2.0 — Fase 07D em validação (14/12/2026)

Implementação local sobre `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`: Produtos e Clientes, schema 4 e cópia de restauração schema 3→4. Testes funcionais da implementação **NÃO EXECUTADOS**. Gradle não chegou a compilar: Wrapper tentou rede bloqueada; tentativa com distribuição local/cache do usuário encontrou lock/acesso negado. Correção do parser/validador APK passou em Windows PowerShell 5.1.19041.6456 e PowerShell 7.6.11 pelo modo `-ValidateOnly` (package/versão/rótulo, stdout/stderr e exit codes). Proprietário confirmou que a conta `Usuario` foi bloqueada indevidamente por uma regra fixa `rgcar`; ela foi substituída por verificações de worktree/branch, Wrapper/JDK/cache/distribuição e gravação de logs/build. O localizador da distribuição e a rejeição de cache ausente passaram com fixture temporária. Testes de validação não executaram Gradle e não aprovam a matriz. APK, hash, commit, push e homologação manual pendentes. Remotos não consultados por bloqueio HTTPS. Ver [relatório](FASE07D_CADASTRO_PRODUTOS_CLIENTES_V2.md).

Atualização do preflight do cache: o proprietário informou que a conta atual usa `.\<USERPROFILE>`, mas o cache de compilações anteriores está em `<GRADLE_USER_HOME>`. A seleção foi alterada para respeitar `GRADLE_USER_HOME` explícito, testar o cache padrão corrente quando a variável está ausente e aceitar outro local somente por configuração explícita (`FASE07D_GRADLE_USER_HOME`). Modo `-ValidateOnly` passou em PS 5.1 e 7 com fixtures das três prioridades e preservação da variável. Cache real e Gradle não foram executados nesta correção. Detalhes no [relatório 07D](FASE07D_CADASTRO_PRODUTOS_CLIENTES_V2.md).

Padronização Java/Gradle: `JAVA_HOME` existente só é mantido quando `java.exe` executa com versão 17–23; se ausente/inválido, procura o JBR Android Studio e só então atualiza a variável. `-ValidateOnly` acrescentou casos sintéticos para versões 8, 17, 21/exit code inválido e 24, sem iniciar build. Resultado final dos parsers/helpers desta revisão registrado após a execução PS 5.1/7; Gradle e cache real não foram acessados.

Regressão PowerShell `$HOME`: corrigido o parâmetro `Get-JdkCandidate -Home`, que colidia com a variável automática somente leitura; renomeado para `-JdkDirectory` e argumentos relacionados. PS 5.1.19041.6456 e PS 7.6.11 passaram parser, varredura de tokens reservados e chamada comportamental com JDK inexistente, além dos helpers Java/cache/APK/processo. Nenhuma matriz Gradle executada. Ver [relatório 07D](FASE07D_CADASTRO_PRODUTOS_CLIENTES_V2.md).

Diagnóstico JDK: no ambiente desta sessão, o JBR em `C:\Program Files\Android\Android Studio\jbr` foi executado em PS 5.1 e 7; ambos retornaram ExitCode 0 e `openjdk version "21.0.10"` em stderr. `Get-JdkCandidate` e o parser reconheceram Java 21, compatível. O relato de rejeição não foi reproduzido no código/worktree atuais. Atualizado `Get-JdkCandidate` para manter ExitCode, stdout/stderr e motivo de falha em vez de descartar exceção/diagnóstico; `-ValidateOnly` validou captura real do JBR. Matriz Gradle não executada.

Regressão reportada de detecção Java 21: a mensagem de erro informada pelo proprietário difere do diagnóstico detalhado presente no script atual; a execução real do JBR permaneceu aprovada em PS 5.1/7, sem reprodução da rejeição. Arquivo/cópia executada pelo proprietário não foi verificada, portanto execução de versão diferente é hipótese, não causa confirmada. Parser agora exige cabeçalho canônico `java/openjdk version`; `-ValidateOnly` aprovou Java 17, 21.0.10 e 23 e rejeitou Java 16, 24, saída inválida e ExitCode 7. Matriz Gradle não executada.

Regressão de backup: XML Debug registra `BackupFormatTest.formatIsVersionedAndDoesNotContainEntitlement` com expected schema `3`, actual `4` (58 testes, uma falha). Implementação mantém formato externo 2 e metadados `VENDAS_SIMPLES_BACKUP_METADATA`; apenas schema SQLite passou a 4. Atualizado teste unitário e reforçados testes Android instrumentados para formato/schema, ausência de entitlement no arquivo, migração/restauração de fixture schema 3 com preservação de cliente/venda/pagamento/foto e arquivo de origem, além de rejeição e preservação em falha. Código alterado; nenhum teste foi reexecutado nem Gradle iniciado nesta correção. Ver relatório 07D.

Instalação de prévia 07D: o proprietário relata homologação manual no Galaxy S22 que exigiu remover a prévia anterior e resultou em instalação sem os dados anteriores. Não foi executada instalação por esta sessão. APKs locais 07A/07D têm o mesmo package `.v2preview`, mas certificados Debug `413dc97b…` e `a02778cc…`; incompatibilidade de assinatura é a causa técnica provável, condicionada à identidade do APK anterior efetivamente instalado. Hash instalado não foi fornecido. Conferência das próximas instalações deve preservar o certificado do APK já instalado; não houve limpeza de dados nesta tarefa.

Fase 07E — cobertura de busca, IDs, quantidades, descontos, snapshots de produto/foto, pagamento parcial, arquivamento, persistência e backup schema 3–5→6 foi preparada/atualizada. **Não executada:** primeiro sem `JAVA_HOME`; depois Wrapper recebeu `AccessDeniedException` ao abrir `.gradle/wrapper/dists/gradle-8.11.1-bin/...zip.lck`. Sem build ou APK novo. Ver [relatório 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md).
# Fase 07D — melhoria incremental do catálogo (14/12/2026)

Cobertura instrumentada adicionada para foto opcional, persistência/reabertura, troca/remoção, backup/restauração, migração ativa/backup de schema 3/4 para 5 e disposição/callbacks dos botões. **Resultado: não executado**. `-ValidateOnly` do script passou em PowerShell 5.1/7, sem compilar o aplicativo. O Wrapper não acessou o lock da distribuição no cache Gradle; chamada direta da distribuição falhou ao carregar `native-platform.dll`. APK Debug não gerado nesta sessão. Homologação Galaxy S22 permanece pendente.

## Homologação Fase 07E — desconto percentual e clientes (14/12/2026)

Novos unit tests cobrem descontos em R$/%, 0%, 100%, percentuais e valores inválidos, arredondamento HALF_UP, alternância com preservação dos centavos e escala percentual variável. AndroidTests cobrem persistência em centavos, R$ 89,10/R$ 89,00 no formulário, cor/tamanho/ação da lixeira e cartões com/sem telefone e botão Buscar compacto. Matriz Gradle tentada com JBR 21 e cache explícito, mas não iniciou: `AccessDeniedException` no lock `gradle-8.11.1-bin.zip.lck`. Os seis alvos, lint, build e APK atual estão **NÃO EXECUTADOS**. O proprietário relata sucesso da compilação/instalação anterior; não é validação deste diff. Sem alteração de schema, dados ou instalação nesta execução.

Revalidação na worktree `feature/v2.0-integracao`, HEAD `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`: `scripts/validar-fase07d.ps1 -ValidateOnly` PASSOU em PowerShell 7.6.11 e PowerShell 5.1.19041.6456 (bypass restrito ao processo PS 5.1), incluindo Java 21.0.10 real. A tentativa conjunta da matriz Gradle NÃO EXECUTOU tarefas: Wrapper terminou com `AccessDeniedException` no lock `gradle-8.11.1-bin.zip.lck` sob `<GRADLE_USER_HOME>`. Sem resultados unitários/instrumentados, lint, assemble ou APK novo. Nenhum cache/ACL, instalação ou dado comercial foi modificado.

## Desconto — falha de formatação na alternância R$→% (15/12/2026)

XML da rodada Windows confirma expected `10,10`, actual `10,1`, na conversão de desconto fixo de R$ 10,00 sobre R$ 99,00. A operação decimal preservava o desconto de 1.000 centavos; `stripTrailingZeros()` retirava apenas o zero de apresentação. Corrigido o formatter para manter duas casas mínimas e precisão extra quando necessária. Foram adicionados testes separados para R$ 89,10/R$ 89,00, frações de centavo com HALF_UP e múltiplos subtotais. Execução da nova suíte pendente: Wrapper bloqueado pelo lock; Gradle direto isolado sem plugin AGP offline e Gradle direto com cache do usuário sem `native-platform.dll`. Ver relatório 07E.
## Consolidação da homologação 07D/07E (15/12/2026)

**Automatizado confirmado em logs locais:** matriz com seis alvos concluída; Debug 64/64 e Release 64/64 testes unitários, sem falhas/erros/ignorados nos XMLs; compilação de AndroidTest, lint Debug/Release e assembleDebug passaram. Logs: dist/debug/fase07d-logs-20261215-102108.

**Artefato conferido:** VendasSimples_V2_Fase07D_Debug.apk; com.vendassimples.app.v2preview; 14 / 1.0.14; 7.406.507 bytes; SHA-256 F86963F86D15489FC7C84827BFB9668B39BE5F8023350C368DF2ACCFA076E32C; certificado Debug v2 SHA-256 a02778cc746bdeb375dc9ab85f5157ea506b2ee1764b65296e5771e57942fde4. O artefato foi gerado de worktree com alterações locais sobre o HEAD-base 83915109ccfc8d3d5a8b280dfa67ff8bd5302352.

**Homologação manual:** o proprietário relata atualização sem desinstalação no Galaxy S22 e aprovação dos 13 fluxos descritos em FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md. Não classificar como teste instrumentado runtime. Não houve validação formal de migração de banco V1.0.14 nem de backups legados com dados comerciais.

**Próxima atividade recomendada, sem criar número de fase:** fechamento de compatibilidade V1.0.14→V2.0 e gate de pré-release. Critérios: AndroidTests executados em runtime; upgrade e restauração de cópias/fixtures controladas sem perda de IDs, clientes, vendas, parcelas, pagamentos, fotos, configurações ou totais; relatórios/CSV/PDF conferidos após a migração; assinatura/package conferidos antes de qualquer atualização; nenhum teste depende de dados reais no repositório. A aprovação de release continua separada.

### Gate de compatibilidade V1.0.14 → V2.0 — 15/12/2026

Confirmado estaticamente: o HEAD-base declara schema 3; o código local migra 3→4 (celular/catálogo), 4→5 (foto de produto) e 5→6 (tabelas de venda lógica/itens), sem backfill de itens antigos. O teste legado schema 3→6 foi ampliado com fixture sintética de 4 clientes, 106 registros de venda/parcela, pagamentos integrais/parciais, fotos e 100 registros adicionais; compara IDs, totais, saldos, integridade e origem. Teste novo **NÃO EXECUTADO**. Wrapper `--offline` não obteve Gradle 8.11.1; execução direta da distribuição iniciou, mas falhou na configuração por AGP 8.9.1 ausente do cache isolado; nenhum alvo rodou. ADB falhou antes de enumerar (`Cannot mkdir '\\.android': Permission denied`) e `emulator` não estava disponível. AndroidTest runtime não executado. Ver `GATE_COMPATIBILIDADE_V1.0.14_V2.md`.

### Preparação AndroidTest isolado e integridade referencial — 15/12/2026

Inspeção documental confirmou target Debug `.v2preview`, APK instrumentado `.v2preview.test`, namespace de teste para DB/arquivos/preferências em `BackupTestContext` e efeitos no alvo da rota `final-ui`. Fixture schema 3 sintética é representativa, mas não faz snapshot integral de cada campo e ainda não foi executada. SDK tem `adb`, `emulator.exe` e imagem API 35; lista de AVD vazia e `avdmanager`/`sdkmanager` ausentes. Nenhum teste ou emulador foi iniciado. Relações do schema 6 não usam FK nativa; o validador de backup checa referências e transações cobrem fluxos normais, com risco residual em callers diretos. Recomendação: manter schema 6, fechar invariantes com testes e planejar schema 7 separadamente se FK for decidida. Ver [relatório e runbook](ANDROIDTEST_ISOLAMENTO_INTEGRIDADE_V2.md). Gate permanece NO-GO.

### Fase 08 — inventário de upgrade — 15/12/2026

O proprietário relata 53/53 AndroidTests no emulador Android 15; o arquivo local `dist/debug/androidtest-suite-completa-v2.txt` termina com `OK (53 tests)`. O log não identifica por si só SHA/HEAD/AVD nem constitui teste de atualização instalada. Etapa A verificou os APKs desta worktree como Debug Preview `.v2preview`; nenhum APK original V1.0.14 ou Release V2 foi encontrado. Nenhuma instalação ou teste ocorreu nesta tarefa. Ver matriz/riscos no [relatório da Fase 08](FASE08_HOMOLOGACAO_ATUALIZACAO_V1.0.14_V2.md).
# 15/12/2026 — Fase 08, Etapa B (preparação)

O teste instrumentado `testV14Schema3MigrationPreservesRepresentativeFinancialDataset` foi reforçado para comparar, antes/depois, as linhas legadas de clientes, vendas, pagamentos e fotos por colunas schema 3, preservando IDs, datas, centavos, relações e bytes. Fixture somente sintética; nenhuma execução instrumentada nesta etapa. Scripts passaram parsers PS 5.1/7; comparador passou casos sintéticos de igualdade e divergência financeira. Compilação AndroidTest tentada, bloqueada antes de Gradle pelo lock da distribuição em `<GRADLE_USER_HOME>`; cache/ACL não alterados. Atualização in-place continua bloqueada por artefatos V1/V2 ausentes. Não reclassificar o resultado anterior 53/53 como teste desta alteração.

### Fase 08D — auditoria de APKs e assinatura — 15/12/2026

Nenhum teste/build foi executado nesta etapa documental. A auditoria do inventário achou o AAB Release V14 histórico e APK Debug V14 em outra worktree, além dos APKs Debug `.v2preview`; isso não altera o resultado de que não há APK original verificável da Play nem candidata Release V2. O log de 53 testes continua com proveniência incompleta para associá-lo a hash, HEAD e AVD; o resultado foi relatado pelo proprietário e corroborado pelo arquivo, não reexecutado na Etapa D. Ver [relatório Fase 08D](FASE08D_AUDITORIA_APKS_ASSINATURAS.md).

### Fase 08F — candidata V2.0 — 28/12/2026

Gradle Wrapper offline: build Debug e AAB Release concluídos; execução forçada dos testes: 64/64 unitários Debug e 64/64 Release, zero falhas/erros/ignorados; compilação AndroidTest passou, sem runtime; lint 0 erros, 74 avisos Debug/76 Release. Bundletool confirmou package `com.vendassimples.app`, versionCode 15/name 2.0.0 e validate exit 0. `jarsigner` passou e certificado local confere com upload cert. AAB 5.421.910 bytes, SHA-256 `F427C32B9FB11232CF2ED32F0DBF3926FFA9966384E790BBD88B9C8017B7ED1A`. Nenhum upload/instalação/atualização/ADB/Console. O AAB local não comprova upgrade in-place nem assinatura do APK que a Play entregará. Ver [relatório Fase 08F](FASE08F_CANDIDATA_V2_HOMOLOGACAO.md).

### Fase 09 — homologação manual relatada — 28/12/2026

Nenhuma suíte automatizada foi executada nesta fase. O proprietário relata que a V1.0.14 instalada foi atualizada pela Play para V2.0.0/15 em um telefone Android real (modelo/API não informados), sem desinstalar; após abrir o app, relata preservação e conferência de clientes, vendas, valores, parcelas, pagamentos, saldos, fotos e históricos, além do funcionamento das funcionalidades que testou. O escopo exato dos testes não foi enumerado. Isso é evidência manual relatada, não AndroidTest runtime nem aprovação geral. Os 64/64 unitários por variante, lint (0 erros, 74/76 avisos), compilação AndroidTest e AAB validado pertencem à Fase 08F; os 53/53 instrumentados são resultado histórico com proveniência incompleta. Consulte [Fase 09](FASE09_HOMOLOGACAO_REAL_V2.md).

### Fase 10 — evidências finais e gates de produção — 28/12/2026

O proprietário relata no mesmo dispositivo retenção de `full_access` existente da V1, novas vendas sem solicitar nova compra, criação de backup e restauração de backup antigo (versão de origem desconhecida). Esses quatro cenários são aprovados somente como relato manual; restore de backup não é restauração de compra. Em inspeção read-only do AAB: SHA-256 coincidiu com o registrado, ZIP leu 943/943 arquivos sem CRC e varredura heurística de padrões direcionados não encontrou credenciais. Inspeção estática encontrou Billing 9.1.0, `full_access`, regra 30 e `POST_NOTIFICATIONS`; isso não comprova runtime. AndroidTest/30-31 não executados: JDK/ADB/AVD indisponíveis neste ambiente (ADB negou criação de `\\.android`). `jarsigner`/`keytool`, Play App Signing, Console e merged manifest não verificados nesta etapa. Decisão continua **NO-GO**; plano de rollout foi preparado como proposta, sem publicação. Consulte [Fase 10](FASE10_CHECKLIST_PRE_PRODUCAO_V2.md).
