# Correspondência histórica de versões

## Critério

“V0”, “V10” e outros nomes informais, `versionCode`/`versionName`, tags Git e releases da Google Play são identificadores distintos. Só se relacionam quando uma fonte os associa explicitamente. O clone local não comprova, por si só, que uma tag foi enviada ao GitHub ou que um artefato foi publicado.

## Linha do tempo com lacunas explícitas

| Marco | Metadados Android comprovados | Período/commit ou tag | Estado e evidência |
|---|---|---|---|
| **V0 — Origem do Vendas Simples** (rótulo documental) | No primeiro commit Android, `versionCode 2`, `versionName 1.0-comercial`, min 23, compile/target 35. Isso não constitui versão oficial “V0”. | 29/09/2026; concepção/documentação `9c265085`; primeira base Android `5c8c4f2`. | **CONFIRMADO** por Git e Gradle. Não há tag V0; não criar retroativamente. |
| **V1** | Nenhum `versionCode`/`versionName` identificado como V1. | Sem commit/tag de V1 identificado. | **NÃO COMPROVADO**; não inferir do primeiro snapshot Android. |
| **V2** | Nenhuma correspondência versionada identificada. | Sem commit/tag de V2 identificado. | **NÃO COMPROVADO**. |
| **V3** | Nenhuma correspondência versionada identificada. | Sem commit/tag de V3 identificado. | **NÃO COMPROVADO**. |
| **V4** | Nenhuma correspondência versionada identificada. | Sem commit/tag de V4 identificado. | **NÃO COMPROVADO**. |
| **V5** | Nenhuma correspondência versionada identificada. | Sem commit/tag de V5 identificado. | **NÃO COMPROVADO**. |
| **V6** | Nenhuma correspondência versionada identificada. | Sem commit/tag de V6 identificado. | **NÃO COMPROVADO**. |
| **V7** | Nenhuma correspondência versionada identificada. | Sem commit/tag de V7 identificado. | **NÃO COMPROVADO**. |
| Marco `v1.0.0-base` | Na árvore marcada, `2 / 1.0-comercial`, min 23, compile/target 35. | Tag local anotada `v1.0.0-base` → `801ada1`. | **CONFIRMADO**. O nome da tag não é a versão Android contida nesse commit. |
| Preparação “build 8” | `8 / 1.0.0`, min 24, compile/target 36. | 02/10/2026, `69aef58` (“preparar release 1.0.0 build 8”). | **CONFIRMADO** na configuração do commit. Build/publicação na Play não comprovados por esse dado. Não há prova de que seja um marco informal chamado V8. |
| **V8** | Foi encontrado `versionCode 8` / `versionName 1.0.0` no commit `69aef58`, mas nenhum documento associa esse build ao rótulo informal V8. | Preparação de release em 02/10/2026. | **METADADO CONFIRMADO; equivalência V8 NÃO COMPROVADA**. Sem evidência de status Play. |
| **V9** | Não foi localizado `versionCode 9`, `versionName` de V9 ou release correspondente nas refs/commits acessíveis. | Sem commit/tag de V9 identificado. | **NÃO COMPROVADO**; lacuna permanece. |
| **V10 beta da Store** | `10 / 1.0.0`, min 24, compile/target 36. | 10/10/2026; commit `99f41e7`; tag anotada local `v10-beta-store`. | **CONFIRMADO** por tag/commit e metadados; a descrição do marco foi fornecida pelo usuário. Faixa e status remotos da Play não foram verificados nesta reconstrução. |
| **V11** | `11 / 1.0.11`, `com.vendassimples.app`, min 24, compile/target 36. | 11–12/10/2026; tag `v1.0.11-rc.1` → `8aa3488`. | **CONFIRMADO** por configuração, tag e [RELEASE_V11](RELEASE_V11.md). Tag identifica RC; não comprova release final da Play. O tag message registra AAB local, testes e pendências. |
| **V12** | `12 / 1.0.12`, applicationId igual, min 24, compile/target 36. | 16/10/2026; configuração em `eb717b7`; integração `6434485` (branch `integration/v12-master-validation`). | **CONFIRMADO** por Gradle/merge e [Fases 7H–7J](INDEX.md#documentos-de-produto-e-implementação). AAB local assinado e validado na Fase 7I. Upload Alpha, homologação física V12 e produção **não comprovados**. Não há tag V12 identificada. |
| **V13** | `13 / 1.0.13`, applicationId `com.vendassimples.app`, min 24, compile/target 36. | 19/10/2026; feature `09f49af` e merge da V13 na master `5593215` (PR #4; Git/GitHub). | **CONFIRMADO** no Gradle e no merge. AAB release local: 5.364.930 bytes, SHA-256 `33D0906198E439304887A59AB683AF723636DEEE6ACAF51025BD073C42ED6642`; certificado SHA-256 `CD:90:9D:AE:E8:16:B2:7F:4E:32:13:52:73:62:25:80:BE:F0:73:F1:8A:8D:EB:56:04:F5:24:90:9C:63:C6:9E` conforme evidência de build anterior. Em 19/10/2026, o proprietário relatou Play Console: teste fechado Alpha, envio 6, “Em análise”, aproximadamente oito dias restantes. Esse estado da Console é **RELATADO PELO PROPRIETÁRIO**, não verificado independentemente; não afirma aprovação, disponibilidade aos testadores ou publicação pública. Atualização direta via Play e outras pendências estão em [Pendências atuais](PENDENCIAS_ATUAIS.md). |

## Tags e refs observadas

Tags acessíveis no clone: `v1.0.0-base`, `v10-beta-store`, `v1.0.11-rc.1`. Refs observadas incluem `fix/v12-seguranca-conformidade`, `integration/v12-master-validation`, `release/v11-personalizacao`, `master`, `origin/master` e branches de documentação da política. Os estados e commits exatos da coleta estão no [relatório da Fase 8A](FASE8A_HISTORICO_INTEGRAL_V0_V12.md). Não houve consulta remota para verificar se todas as tags/branches locais estão publicadas.

## Mudanças de toolchain que não são versões comerciais

O histórico inclui compile/target API 36/minSdk 24 (29/09), AGP 8.9.1/Gradle 8.11.1 (Fase 4) e KGP 2.2.20 (Fase 7B.1). Essas alterações não são incrementos de produto. Ver [evolução da arquitetura](EVOLUCAO_ARQUITETURA.md) e relatórios técnicos referenciados no [índice](INDEX.md).

## Histórico de `versionCode` observado no Gradle

Esta sequência é comprovada por commits e **não** deve ser renomeada como sequência informal V1–V12:

| `versionCode` / `versionName` | Commit/data | Conteúdo observável na alteração |
|---|---|---|
| `2 / 1.0-comercial` | `5c8c4f2`, 29/09 | Primeira árvore Android. |
| `3 / 1.0.0` | `b018719`, 30/09 | `minSdk` passa 23→24, metadata 1.0.0; target já API 36. |
| `4 / 1.0.0` | `b99ae53`, 01/10 | Corrige ordem de inicialização do banco antes da tela. |
| `5 / 1.0.0` | `896c0f5`, 01/10 | Inclui Billing Library 9.1.0 e preparação inicial. |
| `6 / 1.0.0` | `a18a4d0`, 01/10 | Integra fluxo de licença completa via Billing. |
| `7 / 1.0.0` | `c2e97c2`, 02/10 | Ajuste para evitar reconstrução da interface pelo Billing. |
| `8 / 1.0.0` | `69aef58`, 02/10 | Prepara build 8; esse commit só altera o `versionCode`. |
| `9` | Não localizado nas refs/commits examinados. | O salto 8→10 é observado; motivo do salto não documentado. |
| `10 / 1.0.0` | `99f41e7`, 10/10 | Build 10 e refinamento de UI/Billing descrito abaixo e em `ATUALIZACAO_ALPHA_UI_BILLING.md`. |
| `11 / 1.0.11` | `eae7711`, 11/10 | Identidade personalizada do negócio e preparação V11. |
| `12 / 1.0.12` | `eb717b7`, 16/10 | Atualiza metadados V12; integração final no merge `6434485`. |
| `13 / 1.0.13` | `09f49af`, 19/10 | Tela Sobre e contato; PR #4 integrada no merge `5593215`. AAB local e estado Alpha relatado documentados acima. |

## Dossiês por rótulo V0–V13

Os campos são agrupados para legibilidade. “Não documentado” quer dizer que as fontes locais examinadas não sustentam atribuição; não quer dizer que o trabalho não tenha ocorrido.

### V0 — Origem do Vendas Simples

- **Identidade/data/ref:** nome documental; 29/09/2026; concepção `9c265085`, primeira árvore Android `5c8c4f2`; sem tag V0.
- **Metadata:** snapshot inicial code 2 / `1.0-comercial`, applicationId `com.vendassimples.app`, min23, compile/target35. Não há “versionName V0”.
- **Produto no primeiro snapshot:** clientes, vendas com parcelas, pagamentos, fotos, resumos/listas, PDF, CSV e ações WhatsApp aparecem na Activity/SQLite inicial. Há menu local de dados/backup, mas ainda não prova gate FULL_ACCESS.
- **Arquitetura/dados:** Activity programática, modelos Kotlin e `SQLiteOpenHelper`, schema 2; tabelas de clientes/vendas/pagamentos/fotos e tabelas legadas de marcação. Dinheiro ainda estava no formato pré-migração a centavos.
- **Monetização/segurança/testes:** decisões FREE/centavos e primeira suíte aparecem em commits seguintes; Billing Play não estava integrado no commit inicial. FileProvider está na base; resultado de teste/build/distribuição específico de V0 não localizado.
- **Problemas/decisões/lição:** não há relatório inicial de bugs nem homologação. O primeiro commit é linha de base acessível, não certificação de qualidade nem prova de origem anterior dos recursos.

### V1

Rótulo V1, código Android correspondente, data/período, commits de release, tag, funcionalidades adicionadas/modificadas, bugs, arquitetura/schema, monetização/segurança, testes/build/AAB, status Play, problemas, decisões e lições: **NÃO DOCUMENTADOS como marco V1** nas fontes locais examinadas. Há commits de desenvolvimento de 29/09, mas não foram associados a esse rótulo.

### V2

Rótulo V2, metadata, data/ref/tag, funcionalidades, correções, arquitetura/schema, monetização/segurança, resultados de teste/build/AAB/Play, problemas, decisões e lições: **NÃO DOCUMENTADOS como marco V2**. Não equiparar code2 inicial a V2.

### V3

Rótulo V3 e release própria: **NÃO DOCUMENTADOS**. Há `versionCode 3 / 1.0.0` em `b018719` como parte da configuração técnica de 30/09, mas nenhuma fonte local o chama V3 ou comprova distribuição.

### V4

Rótulo V4 e release própria: **NÃO DOCUMENTADOS**. Há `versionCode 4 / 1.0.0` em `b99ae53`, associado à correção da ordem de abertura do banco/UI. Teste, artefato e Play não atribuídos especificamente a V4.

### V5

Rótulo V5 e release própria: **NÃO DOCUMENTADOS**. Há `versionCode 5 / 1.0.0` em `896c0f5`, que adiciona Billing 9.1.0 e prepara sua integração. Não há evidência de Play release sob o rótulo V5.

### V6

Rótulo V6 e release própria: **NÃO DOCUMENTADOS**. Há `versionCode 6 / 1.0.0` em `a18a4d0`, com integração de fluxo de Licença Completa. Estado de compra real/Play não comprovado por esse commit.

### V7

Rótulo V7 e release própria: **NÃO DOCUMENTADOS**. Há `versionCode 7 / 1.0.0` em `c2e97c2`, com correção de reconstrução de UI no callback Billing. Teste/build/Play específico não atribuído ao rótulo V7.

### V8

O rótulo informal V8 não foi confirmado. `versionCode 8 / 1.0.0` foi preparado em `69aef58` (02/10), e esse commit só atualiza o code. A árvore ancestral já contém a integração Billing e backup de `d8e6fcf`; isso não prova qual bundle foi distribuído. Tag `v1.0.0-base` é anterior e aponta a code2/`1.0-comercial`, não ao build8. Testes/AAB/Play específicos do build8 não confirmados.

### V9

Rótulo V9, `versionCode 9`, `versionName`, commits, tag, funcionalidade, correções, schema, monetização/segurança, testes/build/AAB/Play, problemas, decisões e lições: **NÃO COMPROVADOS**. O Gradle observado salta de code8 para code10 em `99f41e7`; motivo não registrado.

### V10 — beta da Store

- **Identidade/ref:** usuário denominou “V10 beta da Store”; commit/tag local `99f41e7`/`v10-beta-store`, 10/10; metadata `10 / 1.0.0`, min24, target36. Console não consultada.
- **Funcionalidades/mudanças:** refinamento de detalhes/listas, cabeçalho e navegação Voltar pela mesma ação, filtros responsivos, remoção de botões Voltar redundantes, diálogos roláveis e exibição de pagamento somente quando há saldo. Nova Venda/descartar, ícones e acessibilidade preservados. Billing passou a impedir compra quando produto/preço/conexão não estão disponíveis; ProductDetails e preço do Play mantidos.
- **Arquitetura/dados/comercial:** Activity/SQLite preservados; o relatório afirma sem mudança de schema, migração, cálculos, limite FREE30 ou modelo FULL_ACCESS. Billing 9.1.0, `full_access` e `full-access` permanecem.
- **Problemas/qualidade:** causa confirmada para navegação inconsistente era `onBackPressed` manter destinos diferentes; o dispatcher passou a compartilhar a ação configurada. Dialogs tinham espaço excessivo/sem limite e ação de pagamento sem saldo apesar de o formulário rejeitar o valor; o layout e a condição visual foram corrigidos sem mudar cálculo. Foram registrados 8 testes unitários aprovados; build/testDebugUnitTest/assembleDebug/bundleRelease passaram. AVD Android15/API35 teve checks de UI, mas tentativas em fonte 200% tiveram ANR de System UI/árvore nula; homologação final ficou pendente.
- **Artefato/Play/pendências:** o relatório de 07/10 registra AAB local de 5.307.635 bytes, hash `0ac43af0fab778976430752e5a08e4192ea2552a619dec1b93b631bcb25c31b5`, code10/name1.0.0. Isso é evidência local/documentada, não prova de upload/aprovação. Upgrade Play, Billing real, API24 e telas ampliadas permaneceram no checklist.

Fontes: [MARCO_V10_BETA_STORE](MARCO_V10_BETA_STORE.md), [ATUALIZACAO_ALPHA_UI_BILLING](ATUALIZACAO_ALPHA_UI_BILLING.md), commit `99f41e7`. Não atribuir a V10 as verificações adicionadas em sessões posteriores.

### V11 — personalização

- **Identidade/ref:** code11/name1.0.11, `com.vendassimples.app`; commit/tag `8aa3488`/`v1.0.11-rc.1`, 11–12/10.
- **Funcionalidades:** personalização FREE, nome em tela inicial/PDF/WhatsApp; exibição de datas pt-BR com armazenamento ISO; fotos/cartões; CSV brasileiro escapado com moeda exata; Financeiro/relatório por cliente compactos; barras com valores/percentuais; cards de venda compactos sem alterar prioridade/status.
- **Arquitetura/schema/comercial:** nome em SharedPreferences; schema financeiro 3 mantido. Backup metadata formato2 inclui nome e lê formato1; licença não é exportada. FREE30, compra única `full_access` Billing9.1.0 e FULL_ACCESS preservados.
- **Testes/artefato:** release doc e tag registram até 35 testes unitários por variante e regressões automatizadas; AAB local SHA-256 `D751F51DC69AC2DA2784D841374288E4456BD666E2A5237C2E91C1EE9D47AABA`. O tag message lista 44 execuções nativas de layout, 10 checks de UI e 12 de backup. O usuário relatou ainda 13/13 cenários físicos V11 em S22+/Android16; atribuição e limites em Fase6B.1.
- **Play/pendências:** V11 havia sido instalada pela Play conforme evidência relatada; tag permanece RC. API24, lint inicial com erros e Billing real foram pendências anteriores, tratadas/reavaliadas em fases seguintes; não transpor status para V12.

Fonte principal: [RELEASE_V11](RELEASE_V11.md) e [HISTORICO_TESTES](HISTORICO_TESTES.md).

### V12 — segurança e compatibilidade

- **Identidade/ref:** code12/name1.0.12, `com.vendassimples.app`, min24/compile36/target36; metadados `eb717b7`; merge `6434485` na branch isolada.
- **Mudanças:** endurecimento/validação de SQLite backup/restore e transferência; política de privacidade local/offline e controle de notificações; correções API/lint; AGP8.9.1, Gradle8.11.1, KGP2.2.20; documentação consolidada. Schema financeiro e regras comerciais permanecem.
- **Testes/build/AAB:** 43/43 debug e release, lint 0 erros/67 avisos por variante; AndroidTest compilado, sem runtime. AAB local 5.361.969 bytes, SHA-256 `4CF6052542FA842EC0796D16006A2912BC825039366C20AE7EB504A608CFA75D`, assinado e validado em Fase7I.
- **Play/segurança/problemas:** sem upload/produção comprovados; Data Safety/Billing SDK, política pública, update físico V11→V12, API24 e Billing real pendentes. Ver Fases 6C e 7H–7J.

### V13 — Sobre e contato

- **Identidade/ref:** `versionCode 13` / `versionName 1.0.13`, applicationId `com.vendassimples.app`, min24/compile36/target36; PR #4 integrada à master no merge `5593215`.
- **Mudanças:** item “Sobre o aplicativo” no menu; ícone oficial, nome/subtítulo, versão dinâmica, descrição, desenvolvedor `RGCarraro`, contato único por `ACTION_SENDTO` e acesso à política existente. O corpo do e-mail não inclui dados comerciais; o usuário revisa e envia.
- **Testes:** 46 testes unitários aprovados, `compileDebugAndroidTestKotlin`, `assembleDebug` e `lintDebug` aprovados; 0 erros/67 avisos de lint. O proprietário relatou verificação visual e de fluxos no S22+ e restauração de backup V12→V13 Debug; Codex não repetiu esses testes. Instrumentados não foram executados em runtime; atualização direta da Play não foi comprovada.
- **Distribuição:** AAB local release identificado pelo hash acima. Em 19/10/2026 o proprietário relatou upload Alpha 6 “Em análise”; não há comprovação independente de estado final, aprovação ou disponibilidade. A V13 não deve ser descrita como produção/publicação pública. O relatório da Fase 13 é um retrato da etapa anterior e seu estado de artefato/distribuição foi superado por esta atualização.

### V14 — identidade dos PDFs e acesso à política (release local preparado)

- **Identidade/ref:** branch local `feature/v14-pdf-identidade-privacidade`, baseada no master `88c9bb1f9b5455a4b03230932d4b2de488ab780a`; metadados alterados nesta branch para `versionCode 14` / `versionName 1.0.14`. Não integrada nem enviada à Play.
- **Mudanças:** remove atalho duplicado de política no menu, mantendo a ação dentro de Sobre, leitura local e link HTTPS. Três ações de PDF convergem para `gerarPdfGenerico`; este desenha o ícone oficial, nome configurado/fallback e texto sutil na primeira página, sem cabeçalho repetido em páginas seguintes.
- **Testes/build:** 46 testes unitários debug e 46 release passaram; `compileDebugAndroidTestKotlin`, `lintDebug`, `lintRelease` e `bundleRelease` passaram. Lint: 0 erros, 67 avisos por variante (ver relatório da Fase 14). Runtime AndroidTest e teste API24 não executados por indisponibilidade de ADB/AVD no sandbox.
- **Artefato/distribuição:** AAB local assinado, validado e identificado em [relatório da Fase 14](FASE14_FUNCIONAL_PDF_PRIVACIDADE.md), sem upload à Play. O certificado SHA-256 coincide com o fingerprint da chave de upload conhecido. AAB V13 não foi modificado. Atualização V13→V14 pela Play permanece pendente.

### Fase 16 — suporte a Light Mode e Dark Mode (integrada; sem nova versão)

- **Base:** branch `feature/fase16-light-dark-mode`, base `dfb87e6ddb294834bde8f6ae044b4a1d58ed7525`, código V14 (`14 / 1.0.14`). O proprietário relata distribuição V14 em teste fechado; Console não consultada.
- **Mudanças:** paletas semânticas `values`/`values-night`, diálogos DayNight, cores de botões/estados/controles, correção do resíduo `.corrupt` e testes instrumentados. SQLite schema, formato de backup, Billing e metadados da V14 preservados.
- **Validação:** 46 testes unitários por variante; 38/38 backup; UI 76/76 nas quatro combinações tema/fonte; compilação AndroidTest; lint 0 erros (63 avisos debug/65 release); assembleDebug passou. O proprietário relata que todos os cenários manuais que executou no S22 passaram; essa aprovação é relatada, sem detalhamento caso a caso. APK isolado `.fase16` mantido localmente, não versionado.
- **Integração:** PR [#7](https://github.com/rg-carraro/vendas-simples-android/pull/7), integrada à `master` em 23/10/2026 no merge `a742c9139950c6098b4a4960c181e97a45b48fb7` (pais: `dfb87e6ddb294834bde8f6ae044b4a1d58ed7525` e `7db6fb3784bb8544cfbfa5f840d53fb40b558eb4`). Commits da feature: `d00acef` (UI/temas), `a813542` (limpeza temporária de backup) e `7db6fb3` (documentação/homologação).
- **Estado de distribuição:** sem AAB, upload ou publicação. Versionamento permanece 14 / 1.0.14; V15 ainda não preparada para distribuição.
- **Fase 16G — APK Debug unificado:** build local no merge `a742c9139950c6098b4a4960c181e97a45b48fb7`, package paralelo `com.vendassimples.app.fase16`, label “Vendas Simples — Build Unificada”, code14/name1.0.14. SHA-256 e testes no [relatório 16G](FASE16G_BUILD_UNIFICADA.md). APK de desenvolvimento, não é AAB nem artefato de publicação.

### Fase 17B — Interface Clean (26/10/2026; sem nova versão)

- **Código:** commit `21e5f824914339944efd6110ad91a0082178aad7`, integrado à master por fast-forward direto de `a742c9139950c6098b4a4960c181e97a45b48fb7`; não houve PR. A criação de PR pelo conector foi recusada com HTTP 403 e `gh` não estava instalado.
- **Mudanças:** botões Galeria/Câmera lado a lado, texto adaptável e sem ícones decorativos solicitados nos controles de foto e filtros. Callbacks, critérios dos filtros, navegação e fluxo comercial preservados.
- **Validação:** unitários Debug/Release 46/46; AndroidTest compilado; lint sem erros; assembleDebug. No Galaxy S22 SM-S906E/Android16: backup sintético 38/38, persistência 1/1 e UI 20/20. O proprietário informa aprovação visual em claro/escuro. Câmera/galeria reais e Billing oficial não exercitados.
- **Versão/distribuição:** `versionCode 14` / `versionName 1.0.14`, sem AAB ou publicação. APK Debug consolidado e seu hash constam no [relatório Fase 17D](FASE17D_MASTER_CONSOLIDADA.md); a assinatura é de debug.

### Fase 04 V2 — espaçamento dos controles de foto (04/12/2026; sem nova versão)

Na branch local `feature/v2.0-integracao`, a seção de fotos do diálogo Nova Venda recebeu margem superior de 12 dp antes dos botões Galeria/Câmera. O diálogo de edição não contém essa seção. Os metadados permaneceram `14 / 1.0.14`; APK isolado Debug `.v2preview`, sem instalação/publicação. Resultados, hash e limitações estão em [relatório Fase 04](FASE04_ESPACAMENTO_FOTOS_NOVA_VENDA.md).

### Fase 04 V2 — navegação e projeção financeira (07/12/2026; sem nova versão)

Na mesma branch, Clientes volta ao Menu Principal e o Histórico volta a Clientes. Os seletores financeiros incluem 24 meses futuros e vencimentos posteriores já gravados; a seleção persiste localmente. Indicadores, gráfico e PDF separam venda por `data_venda`, parcela por `data_vencimento` e pagamento por `data_pagamento`. Sem alteração de schema, Billing ou Release 14/1.0.14. Testes unitários/build/lint passaram e APK Debug `.v2preview` foi validado; instrumentação runtime, instalação e homologação permanecem pendentes por ausência de dispositivo conectado. Hash e detalhes em [relatório Fase 04](FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md).

### Fase 06 V2 — exportação CSV da projeção financeira (07/12/2026; sem nova versão)

Adicionada ação no Financeiro para exportar retrato das parcelas vencendo no mês selecionado, com valor, pagamentos acumulados por parcela, saldo mínimo zero e status. Usa UTF-8/BOM, `;`, CRLF, local SAF e aviso de que vencimento não garante recebimento. CSV por data de venda, relatórios PDF, banco, Billing e metadados 14/1.0.14 preservados. Seis alvos Gradle passaram; APK Debug `.v2preview` validado. ADB vazio; seletor SAF, Excel real e modos claro/escuro ainda precisam homologação. Ver [relatório Fase 06](FASE06_EXPORTACAO_PROJECAO_CSV_V2.md).

### Fase 07A V2 — dashboard financeiro simplificado (08/12/2026; sem nova versão)

Tentativa Windows inicial parou em `:app:compileDebugKotlin` antes dos testes; callback foi corrigido com referência explícita ao Button. Execução posterior passou os seis alvos, 55/55 testes por variante e lint sem erros. Falso negativo do rótulo no PowerShell foi causado por script UTF-8 sem BOM; correção passou testes de verificador em PS5.1/7. APK Debug `.v2preview` verificado, sem mudança de versionCode/versionName; runtime Galaxy S22 e demais homologações seguem pendentes. Ver [relatório Fase 07A](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md).

### V2.0 — candidata local Fase 08F (28/12/2026; sem publicação)

Autorizada e gerada candidata Release AAB `com.vendassimples.app`, versionCode 15, versionName 2.0.0. SHA-256 `F427C32B9FB11232CF2ED32F0DBF3926FFA9966384E790BBD88B9C8017B7ED1A`, 5.421.910 bytes; upload cert conferido. Testes unitários 64/64 por variante e lint sem erros; AndroidTest compilado, sem runtime. AAB local de homologação não foi enviado à Play e não prova atualização de APKs assinados pela Play. Estado do code 15/track não confirmado. Ver [Fase 08F](FASE08F_CANDIDATA_V2_HOMOLOGACAO.md).
## V2.0 — Homologação local das fases 07D/07E (15/12/2026; sem nova versão)

Os logs locais 20261215-102108 registram BUILD SUCCESSFUL nos seis alvos: unitários Debug/Release 64/64 cada, compilação AndroidTest, lint Debug/Release e assembleDebug. APK Debug .v2preview: 7.406.507 bytes, SHA-256 F86963F86D15489FC7C84827BFB9668B39BE5F8023350C368DF2ACCFA076E32C, certificado Debug v2 a02778cc746bdeb375dc9ab85f5157ea506b2ee1764b65296e5771e57942fde4. O proprietário relata atualização sem desinstalação e homologação manual aprovada no Galaxy S22. AndroidTest runtime, upgrade/restore formal V1.0.14 e gate de release não estão cobertos. Nenhuma nova versão oficial foi criada, integrada à master ou publicada.

### V2.0 — versionCode 15 / 2.0.0, teste interno (28/12/2026)

O proprietário relata que o AAB candidato SHA-256 `F427C32B9FB11232CF2ED32F0DBF3926FFA9966384E790BBD88B9C8017B7ED1A` foi aceito pela Play e disponibilizado em teste interno, e que realizou atualização sobre V1.0.14 instalada em um dispositivo real. Nenhuma promoção à produção foi relatada; faixa e estado atual não foram verificados diretamente. Esta entrada registra o relato da Fase 09, não associa o build a commit e não declara publicação geral. Veja [Fase 09](FASE09_HOMOLOGACAO_REAL_V2.md) e o [checklist pré-produção](FASE10_CHECKLIST_PRE_PRODUCAO_V2.md).

Complemento Fase 10, também relatado pelo proprietário: `full_access` permaneceu ativo após update, novas vendas foram feitas sem nova compra, backup foi criado e backup antigo foi restaurado no mesmo dispositivo; origem exata não informada. AAB teve hash/ZIP rechecados localmente. Nenhum teste Play Console/Billing ou runtime instrumentado novo foi executado; decisão segue NO-GO.
