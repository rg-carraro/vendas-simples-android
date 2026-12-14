# Histórico de testes e qualidade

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
