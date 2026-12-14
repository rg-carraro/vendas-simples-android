# Estado do projeto

**Atualizado em:** 14/12/2026. **Base V2:** `feature/v2.0-integracao`, checkpoint `d3bb2243d808fce136ae1a1a3f9fc95cad05b111`, publicado em `origin/feature/v2.0-integracao`. Tag anotada `v2.0-checkpoint-pre-produtos` aponta para o mesmo commit (objeto tag `2853ea70dcdc807b91349c69d9ab29ceebe8fce0`). Consulte checkpoint, inventário e relatório da Fase 07C.

## V2.0 — Fase 07B reconciliada (12/12/2026)

O proprietário informa homologação manual de **19/19 cenários aprovados no Galaxy S22**, sem falhas relatadas. A primeira mensagem informou 17 aprovados e dois não executados; mensagem posterior informou que os dois restantes foram executados e aprovados. Sem logs/capturas individuais; classificação: **HOMOLOGAÇÃO MANUAL RELATADA PELO PROPRIETÁRIO — GALAXY S22**. A tabela de correspondência esclarece diferenças entre esses 19 cenários e o roteiro inicial de 18 itens: alguns itens do roteiro não foram cobertos e não são declarados aprovados. AndroidTest runtime e verificações destrutivas continuam pendentes. Detalhes em [relatório Fase 07A/07B](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md) e [checklist reconciliado](NEXT_STEPS.md#fase-07b--checklist-pratico-galaxy-s22).

## V2.0 — Fase 07C (14/12/2026)

Arquitetura de produtos, vendas com múltiplos itens, snapshot histórico e migração proposta em [FASE07C_ARQUITETURA_PRODUTOS_V2.md](FASE07C_ARQUITETURA_PRODUTOS_V2.md). Documento de análise; não altera código funcional, schema 3, Billing ou versão. Commit documental `641602f469599ede79fafe27a01f6c4f3e04fa23`. Checkpoint e artefatos: [CHECKPOINT_V2_PRE_PRODUTOS.md](CHECKPOINT_V2_PRE_PRODUTOS.md), [ARTIFACT_REGISTRY_V2.md](ARTIFACT_REGISTRY_V2.md). O checkpoint `d3bb2243d808fce136ae1a1a3f9fc95cad05b111` e a tag anotada `v2.0-checkpoint-pre-produtos` foram publicados e confirmados no GitHub. Decisões de modelo e implementação permanecem pendentes.

**Atualizado em:** 12/12/2026
**Base desta documentação:** `origin/master` `abd45d7`; implementação local Fase 04 na worktree `feature/v2.0-integracao`, HEAD `8def203` mais alterações preexistentes não commitadas. A validação e o APK desta etapa são locais; nenhum commit/integração foi feito.
**Aplicativo:** Vendas Simples — Controle de Vendas
**Application ID:** `com.vendassimples.app`

## V2.0 — Fase 07A (08/12/2026)

Implementação local na worktree `feature/v2.0-integracao`, sobre HEAD-base `8def2030eb51bd7e9f6210440058a04c9e3befcc`, simplifica o Financeiro com três indicadores e detalhamento expansível. Logs/XMLs Windows de 08/12 comprovam 55/55 testes Debug e Release, compilação AndroidTest, lint 0 erros (68 avisos Debug/70 Release) e `assembleDebug`. O falso negativo de rótulo foi corrigido com UTF-8 BOM e verificação exata. APK `.v2preview` validado: 7.347.411 bytes, SHA-256 `B508019A1FA84D609F888E46F5B8D90DE4F9272D66A78B52A6ECB886D5168F53`, assinatura Debug v2. Homologação manual 07A 8/8 e 07B 19/19 no Galaxy S22 é relato do proprietário; AndroidTest runtime permanece pendente. Ver [relatório Fase 07A/07B](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md).

## Versão e distribuição

- **CONFIRMADO no código desta base:** `versionCode 14`, `versionName 1.0.14` em `app/build.gradle`.
- **CONFIRMADO no histórico Git local:** V14 foi integrada à master pelo merge `dfb87e6`; commits posteriores das fases 16–17 estão incluídos até `a32311b`.
- **RELATADO PELO PROPRIETÁRIO em 06/11/2026:** V14 está em testes fechados da Google Play, está estável e sem pendências técnicas conhecidas. Esta sessão não consultou a Play Console. Não concluir que produção está aprovada.
- **RELATADO PELO PROPRIETÁRIO em 04/12/2026:** V14 (`1.0.14`) está publicada e aprovada para produção na Google Play. A Console não foi consultada nesta tarefa; o estado continua sem verificação independente.
- A ausência de tag V14 não invalida os metadados/merge confirmados; tag, artefato, envio, estado de revisão e disponibilidade são evidências diferentes.

## Produto, funcionalidades e decisões

O produto funciona offline e mantém os dados comerciais no armazenamento local. O proprietário relata que migração histórica foi concluída e homologada, e que o aplicativo passou a ser utilizado comercialmente com dados reais. Não modificar ou reabrir a migração sem solicitação.

Na implementação V14 inspecionada, FREE permite até 30 vendas, mantém clientes sem limite conhecido no gate e oferece exportação CSV. A interface preserva consulta de registros existentes após o limite. `FULL_ACCESS` é produto Google Play de compra única (`full_access`, tipo `one_time`, opção `full-access`), sem mensalidade; o preço exibido vem de `ProductDetails`. Backup e restauração completos são protegidos pelo entitlement `FULL_ACCESS`. Restaurar compra não restaura dados do dispositivo. Consulte `MONETIZACAO.md`, `SEGURANCA_PRIVACIDADE.md` e o código antes de atualizar declarações.

## Termos e site

A página `site/terms/index.html` identifica Rodrigo Geraldi Carraro como desenvolvedor independente pessoa física, sem CNPJ, e contém os dados de identificação fornecidos e confirmados pelo proprietário, além de `vendassimples.app@gmail.com` como e-mail de suporte. CPF e endereço estão somente nessa página; os documentos permanentes registram o status sem reproduzir esses valores. O proprietário confirmou que o e-mail de perfil do desenvolvedor permanece conforme a Play Console e é distinto do suporte do aplicativo; a Console não foi acessada diretamente. A Política de Privacidade pública mantém o e-mail de suporte. O código V14 da tela Sobre usa `RGCarraro` e `rgcarraro@gmail.com`; não foi alterado. O workflow Pages publica `site/`; o caminho esperado dos Termos é `/terms/`.

## Estado desta worktree documental

Worktree isolada baseada em `a32311b`, criada apenas para preparar integração local dos Termos e documentos. Sem commit, push ou publicação. Arquivos Android, Gradle, Billing e versão não foram editados.

## Linha de desenvolvimento V2.0

Em 04/12/2026 foi criada a worktree `.worktrees/v2.0-integracao`, branch `feature/v2.0-integracao`, a partir de `origin/master` `abd45d7cbbd17a2fccc257acbc858c839495b912`. `feature/fase16-light-dark-mode` e `feature/fase17b-interface-clean` já pertenciam à ancestralidade da master. A branch está em preparação documental; versão ainda 14 / 1.0.14. A auditoria está em [AUDITORIA_PREPARACAO_V2_2026-12-04.md](AUDITORIA_PREPARACAO_V2_2026-12-04.md). Nenhuma funcionalidade V2 foi implementada.

Em 04/12/2026 foi executada a baseline da Fase 01 no commit `9316fde`: 46/46 unit tests Debug e Release, compilação de AndroidTest, lint sem erros (65 avisos Debug/67 Release) e `assembleDebug` passaram. AndroidTest em runtime, aparelho/emulador e Billing real não foram executados. Detalhes e lacunas estão em [FASE01_BASELINE_QUALIDADE_V2.md](FASE01_BASELINE_QUALIDADE_V2.md). Código e metadados de versão permaneceram intactos.

Fase 02: build Debug isolada como `com.vendassimples.app.v2preview`, label “Vendas Simples — Prévia V2”; os três alvos pedidos passaram e APK/assinatura/hash/checklist estão em [FASE02_APK_PREVIEW_V2.md](FASE02_APK_PREVIEW_V2.md). ADB não listou dispositivos; instalação não ocorreu. Release permanece `com.vendassimples.app` 14/1.0.14.

Fase 03: ordem do menu atualizada e novo AndroidTest de ordem/destinos compilado. Os seis alvos de regressão passaram; APK Debug novo validado em [FASE03_MENU_PRINCIPAL_V2.md](FASE03_MENU_PRINCIPAL_V2.md). Naquela fase, ADB não listou dispositivo e nenhum APK foi instalado; homologação manual ainda não registrada então. O relato posterior da Fase 05 está limitado aos cenários nele enumerados.

## Fase 05 — consolidação e regressão pré-release V2 (07/12/2026)

Na branch `feature/v2.0-integracao`, HEAD `8def2030`; o diff acumulado das Fases 02–04 foi preservado e o índice estava vazio. O proprietário RELATOU aprovação manual no Galaxy S22 para Clientes → Voltar → Menu Principal, Histórico → Clientes, seleção de meses futuros e projeções março/2027 R$ 158,34 e abril/2027 R$ 125,00. Este relato cobre apenas esses itens; não comprova instrumentação Android nem aprovação integral.

Na execução Fase 05, os seis alvos pedidos (`testDebugUnitTest`, `testReleaseUnitTest`, `compileDebugAndroidTestKotlin`, `lintDebug`, `lintRelease`, `assembleDebug`) terminaram `BUILD SUCCESSFUL`; 49 unitários por variante constavam up-to-date. Os totais de lint foram corrigidos na revisão Fase 06 para 66/68 avisos, sem erros, conforme categorias e XML. ADB não listou dispositivo; nenhum APK foi instalado e AndroidTest runtime não executado. Inspeção confirmou SQLite 3, applicationId Release e metadados 14/1.0.14, Billing 9.1.0 e regras FREE/FULL_ACCESS sem mudança. Não houve AAB, commit, push, merge ou publicação. Relatório, matriz V1.0.14 → V2.0.0 e arquivos candidatos: [Fase 05](FASE05_REGRESSAO_PRE_RELEASE_V2.md).

**NO-GO para preparar Release V2.0:** runtime sintético/upgrading e Billing Play oficiais permanecem pendentes; confirmar semântica de exportação CSV frente à projeção mensal por vencimento.

## Fase 06 — exportação CSV da projeção (07/12/2026)

Foi implementada a ação “Exportar previsão CSV” no Financeiro, separada do CSV legado por data de venda. O novo CSV usa somente parcelas vencendo no mês selecionado, contém aviso de retrato, dados e saldos por parcela, UTF-8/BOM/`;` para Excel pt-BR e destino SAF. SQLite 3, pagamentos históricos e metadados 14/1.0.14 permaneceram intactos. Na execução completa anterior à inclusão do teste de status `VENCIDO`, seis alvos Gradle passaram, com 52/52 unitários por variante, lint 0 erros/66 avisos Debug e 0/68 Release, além da conferência Python da fixture. Reexecução final foi bloqueada por dependências Gradle indisponíveis; o APK Debug `.v2preview` SHA `2386F1B491987D34F75FE04383937E212EE7B6A38FBF31FAE4C4628E7CB287F3` corresponde à montagem anterior a esse último teste. ADB não listou aparelho, portanto SAF/Excel real, UI clara/escura e AndroidTest runtime seguem pendentes. Ver [relatório Fase 06](FASE06_EXPORTACAO_PROJECAO_CSV_V2.md). O NO-GO pré-release permanece por validação runtime, upgrade oficial e Billing Play pendentes.

## Fase 06B — recuperação e reteste final (07/12/2026)

Na worktree exigida `feature/v2.0-integracao`, HEAD `8def2030eb51bd7e9f6210440058a04c9e3befcc`, o Wrapper 8.11.1 e JBR do Android Studio foram localizados. Sem `JAVA_HOME`, o Wrapper tentou gravar em `C:\.gradle`; o cache padrão de usuário negou lock e processos Gradle ativos mantinham locks do cache. Ao iniciar a distribuição já existente diretamente, `native-platform.dll` não falhou, mas `--offline --rerun-tasks` parou antes dos alvos porque AGP 8.9.1 não está disponível no cache acessível. Nenhuma dependência foi baixada e nenhum cache foi limpo.

Os seis alvos são **NÃO EXECUTADOS nesta Fase 06B**. XMLs pré-existentes registram 52/52 por variante e incluem o caso `VENCIDO`, porém têm timestamp anterior; portanto não satisfazem o pedido de reexecução final. Nenhum APK novo foi gerado; o APK Fase 06 existente é anterior a esse caso. Relatório e recomendação: [Fase 06B](FASE06B_VALIDACAO_BUILD_V2.md). A retomada requer liberar os processos/cache e disponibilizar dependências por cache acessível ou autorização de download.

## Fase 06C — nova tentativa de recuperação (07/12/2026)

Inspeção corrigiu a conclusão sobre AGP: 8.9.1 existe no cache padrão `C:\Users\rgcar\.gradle`; a ausência observada na Fase 06B era no cache isolado. A tentativa segura `gradlew --stop` no home isolado tentou obter a distribuição e foi interrompida sem download. O Gradle 8.11.1 direto no cache padrão continuou falhando com `native-platform.dll`. Os PIDs Java 1772 e 1876 permanecem ativos; não foi possível inspecionar suas linhas de comando, e nenhum foi encerrado. Nenhuma matriz ou APK novo nesta etapa. Aguardar autorização para parar esses dois PIDs ou encerramento pelo proprietário; então tentar `help --offline`. Relatório: [Fase 06C](FASE06C_RECUPERACAO_GRADLE_V2.md).

## Fase 06D — verificação após fechamento normal (07/12/2026)

PID 1772 já não estava presente; PID 1876 continuava ativo no JBR, mas a consulta CIM de linha de comando retornou Acesso negado. Sem encerrar processos, tentei `gradlew.bat help --offline` com JBR e cache padrão; o Wrapper falhou ao abrir o lock da distribuição com Acesso negado, antes de iniciar Gradle. Matriz, teste `VENCIDO`, CSV e APK novo **NÃO EXECUTADOS/GERADOS**. Fechar normalmente a instância do PID 1876 e repetir; se persistir, o proprietário deve confirmar o processo ou liberar acesso ao cache. Ver [Fase 06D](FASE06D_RECUPERACAO_FINAL_GRADLE_V2.md).

## Fase 06E — diagnóstico de ACL e alternativa direta (07/12/2026)

PID 1772 não foi encontrado; PID 1876 permanece no JBR, sem linha de comando acessível por CIM. O `.zip.lck` existe e a ACL concede apenas leitura (`RX`) ao usuário CodexSandboxUsers; o usuário proprietário `rgcar` tem controle total. Não há prova de que o PID 1876 detenha o lock. O Wrapper falhou por acesso negado. Gradle 8.11.1 executado diretamente iniciou sem erro nativo, mas `help --offline` falhou ao resolver o marker AGP; o JAR AGP 8.9.1 está no cache, mas o marker/metadados necessários não foram resolvidos, inclusive após mapeamento local não versionado. Matriz, CSV e APK **NÃO EXECUTADOS/GERADOS**. Recomendado executar como usuário Windows proprietário após fechar normalmente Android Studio/Gradle. Ver [Fase 06E](FASE06E_RECUPERACAO_GRADLE_V2.md).

## Fase 06F — execução manual preparada (07/12/2026)

`whoami` confirmou que o Codex ainda executa como `desktop-oj478es\codexsandboxoffline`; a ACL do cache padrão é somente leitura neste contexto. Por isso, nenhum novo build foi tentado. Foi criado [script PowerShell para o usuário rgcar](../scripts/validar-fase06f.ps1), com verificações de branch/HEAD, Wrapper offline, matriz forçada, CSV/VENCIDO, APK e metadados. O script passou análise sintática, mas não foi executado. Testes, validação CSV e APK continuam **PENDENTES** até execução no PowerShell normal do proprietário. Relatório: [Fase 06F](FASE06F_BUILD_WINDOWS_V2.md).

Conferência em 08/12/2026 encontrou posteriormente `dist/debug/fase06f-logs-20261208-003357/help.log`, comprovando `:help --offline` com `BUILD SUCCESSFUL` (1 tarefa). O proprietário informou ParserError depois desse alvo; não há logs dos testes/lint/build nem manifesto ou APK Fase06F. XMLs antigos mostram 52/52 por variante, mas o caso VENCIDO está ausente; lint antigo tem 66/68 avisos. APK do build e APK Fase06 anteriores são idênticos (7.495.029 bytes; SHA-256 `2386F1B491987D34F75FE04383937E212EE7B6A38FBF31FAE4C4628E7CB287F3`). Nenhum resultado antigo foi atribuído à Fase06F. Ver relatório atualizado.

Em 08/12/2026, o script recebeu correção de compatibilidade: UTF-8 com BOM e expressões de resumo sem aspas duplas aninhadas. Parser PowerShell 7.6.10 e Windows PowerShell 5.1 passaram sem erros; o script não foi executado. Reexecutar manualmente no PowerShell do proprietário.

Em 08/12/2026, a captura Gradle foi refeita com `System.Diagnostics.Process` para evitar `NativeCommandError` causado por stderr sob `$ErrorActionPreference = 'Stop'`. stdout/stderr agora são drenados em paralelo, gravados separadamente e em log combinado; stderr é exibido, e falhas usam o exit code real com a saída correspondente. Harness de processos simulados passou em PowerShell 5.1 e 7, incluindo stderr+exit 0 e erro+exit 23. Nenhuma tarefa Gradle real foi executada nesta correção.

Atualização de 08/12/2026: o proprietário executou no Windows `help --offline` (sucesso) e `:app:testDebugUnitTest --rerun-tasks` (53 casos, 1 falha). XML datado `2026-12-08T14:20:37Z` comprova a falha do teste VENCIDO: esperado `VENCIDO`, obtido `PAGO PARCIALMENTE`. Causa: vencimento fixtureado em 15/12/2026 e referência em 07/12/2026; o teste marcava como vencida uma parcela ainda futura. Corrigida somente a data de referência da fixture para 20/12/2026. A correção e a matriz completa ainda não foram executadas; Fase 06F segue **PENDENTE/NÃO APROVADA**, sem APK atualizado. Comando de reexecução e evidências em [relatório Fase 06F](FASE06F_BUILD_WINDOWS_V2.md).

Atualização posterior em 08/12/2026: a execução manual depois da correção concluiu os seis alvos. Logs mostram sucesso em unitários Debug/Release, compilação AndroidTest, lint Debug/Release e `assembleDebug`; XMLs confirmam 53/53 em cada variante e aprovação de VENCIDO/CSV. Lint sem erros (66 avisos Debug, 68 Release); APK `.v2preview` verificado em `aapt` e `apksigner`, tamanho 7.343.275 bytes, SHA-256 `837D0282D396E20061D597332F400E678FC91F6A0E85050856E30612DB49E37E`. A mensagem sobre rótulo veio de falso negativo do script; output raw ausente impede identificar precisamente se foi decodificação ou variação de campo. O verificador foi endurecido com captura UTF-8 e aceitação estrita do valor exato em campo genérico/localizado, com testes PowerShell 5.1/7. APK validado sem instalação; AndroidTest runtime continua pendente. Evidências em [relatório Fase 06F](FASE06F_BUILD_WINDOWS_V2.md).

## Pendências

- Autorização explícita para commit, push e publicação; nenhuma foi dada nesta etapa.
- Revisão das informações do fornecedor exigidas para comércio eletrônico, incluindo a aplicabilidade de identificação cadastral e endereço físico. O CPF e o endereço físico oficial foram incluídos somente nos Termos, com autorização do proprietário. Permanece pendente a avaliação jurídica da forma de apresentação do endereço antes da publicação.
- Conferir diretamente na Play Console nome legal, perfil de pagamentos, e-mail de suporte e endereço exibido para a conta pessoal monetizada. A Console não foi acessada nesta tarefa.
- Validar por navegador os temas claro/escuro e layout desktop/mobile, quando ambiente estiver disponível.
- Após autorização separada, integrar, revisar diff, publicar via Pages e verificar a rota HTTPS. Até então, não afirmar que `/terms/` está publicada.
- Estado atual da produção V14 e demais dados da Play Console permanece sem verificação independente nesta sessão; o proprietário informou aprovação/publicação para produção em 04/12/2026.

Consulte [decisões](DECISIONS.md), [histórico](CHANGELOG_PROJECT.md), [testes](TESTING_HISTORY.md) e [próximas ações](NEXT_STEPS.md).

- **Possível melhoria futura, sem tarefa aberta:** avaliar a padronização dos contatos de suporte exibidos no aplicativo com os contatos públicos do site. Esta observação não autoriza nem inicia alteração Android.

## Continuação após Fase 05

1. Homologar “Exportar previsão CSV” com seletor SAF e Excel pt-BR, mantendo a distinção para o CSV legado por data da venda.
2. Com autorização específica e dispositivo disponível, validar em dados sintéticos as rotas AndroidTest e regressão de CRUD, pagamentos, fotos/câmera/galeria, relatórios CSV/PDF/WhatsApp, backup/restauração, preferências, temas e persistência.
3. Preparar e executar matriz de upgrade V1.0.14 → candidata V2.0.0 usando pacote oficial e faixa Play apropriada; conferir assinatura, código livre, banco, fotos, parcelas, preferências e entitlement.
4. Validar Billing real com compra única e estados de falha/restauração em faixa Play e pacote `com.vendassimples.app`; o pacote `.v2preview` não substitui esta evidência.
5. Reavaliar avisos `DataExtractionRules`, `UsableSpace`, `ExifInterface` e `DrawAllocation`; sem minificação R8 configurada atualmente.
6. Depois de resolver os bloqueios, revisar diff/status e solicitar instrução para a próxima ação de controle de versão. Nenhuma autorização de commit, merge ou publicação foi concedida nesta fase.

## Trabalho local V2 — 04/12/2026

Na branch `feature/v2.0-integracao`, Fase 04 ajustou em 12 dp a separação entre o rótulo de fotos e os botões no diálogo Nova Venda. A edição não contém essa seção. Unitários, compilação AndroidTest, lint e assembleDebug passaram; instrumentação runtime e inspeção em dispositivo aguardam conexão ADB. APK de validação `.v2preview` e detalhes: [relatório Fase 04](FASE04_ESPACAMENTO_FOTOS_NOVA_VENDA.md). `versionCode 14` / `versionName 1.0.14` preservados.

## Atualização V2 — Fase 04 navegação e projeção (07/12/2026)

Na mesma branch, o retorno de Clientes agora vai ao Menu Principal, e o retorno do Histórico continua indo a Clientes. Os relatórios mensal/Financeiro selecionam meses históricos, o corrente, os próximos 24 meses e meses adicionais com vencimento registrado. A projeção usa cada data de vencimento e saldo pendente; os pagamentos mensais usam as datas reais. O schema SQLite 3, Release 14/1.0.14, Billing e backup não foram alterados. Unitários 49/49 por variante, compilação AndroidTest, lint sem erros e assembleDebug passaram. ADB não listou dispositivos; instrumentação runtime não foi executada. O proprietário posteriormente relatou homologação manual dos cenários listados no [relatório Fase 05](FASE05_REGRESSAO_PRE_RELEASE_V2.md); os valores e passos não foram recalculados independentemente. APK e hash em [relatório da Fase 04](FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md). Ainda não preparar Release V2.0.
