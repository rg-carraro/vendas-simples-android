# Pendências atuais

## Release V14 (19/10/2026)

O AAB V14 local foi gerado, assinado e validado; não houve upload ou aprovação da Play. O proprietário relatou homologação manual das mudanças funcionais; AndroidTest runtime, API24 e atualização V13→V14 in-place continuam pendentes. Antes do upload, revisar o bundle e a PR, verificar o estado atual da Console, completar os testes disponíveis em ambiente controlado e confirmar política/Data Safety aplicáveis. A divergência de transcrição do SHA-1 do certificado está registrada em `FASE14_FUNCIONAL_PDF_PRIVACIDADE.md`; SHA-256 coincide com o valor da chave de upload conhecido.

## V15 — Light/Dark Mode

A implementação visual da Fase 16 está integrada à `master` pela PR [#7](https://github.com/rg-carraro/vendas-simples-android/pull/7), sem mudança de versão e sem publicação. O proprietário informa que a V14 permanece em teste fechado; o estado da Play Console não foi verificado nesta tarefa. **Preparar a V15 (`15 / 1.0.15`) está pendente de autorização específica.** Antes disso, confirmar o escopo da versão, revisar pendências atuais de release e executar a homologação de distribuição apropriada; não inferir publicação ou aprovação da V14.

Estado documental consolidado em 19/10/2026. Itens da Google Play Console e de dispositivo são separados dos fatos de Git/build. “Relatado pelo proprietário” não equivale a verificação independente.

| Item | Estado atual | Fonte / confiança | Próxima verificação |
|---|---|---|---|
| V14 — acesso à política | Implementado: atalho removido do menu; entrada continua em Sobre, com texto offline/link HTTPS. Código integrado na `master`; o proprietário relata V14 em teste fechado. Console não consultada. O relatório da Fase 14 registra que AndroidTest runtime não foi executado naquela etapa. | Código/decisão D-15; estado Git atual e [Fase 14 funcional](FASE14_FUNCIONAL_PDF_PRIVACIDADE.md); distribuição relatada pelo proprietário. | Se preparar release posterior, repetir os cenários necessários no candidato e conferir estado atual na Console; não converter relato em confirmação independente. |
| V14 — identidade nos PDFs | Implementado no gerador compartilhado: ícone, nome personalizado/fallback e identificação sutil apenas na primeira página. As três ações (card, financeiro, cliente) usam o mesmo gerador. Código integrado na `master`; o proprietário relata V14 em teste fechado. O relatório da Fase 14 registra que teste Android de renderização foi compilado, mas não executado em runtime naquela etapa. | Código/decisão D-16; estado Git atual e [Fase 14 funcional](FASE14_FUNCIONAL_PDF_PRIVACIDADE.md); distribuição relatada pelo proprietário. | Se preparar release posterior, executar o teste PDF no candidato e validar nome/fallback, fotos, totais, multipágina e ausência de repetição do ícone; testar API24 conforme escopo. |
| V13 na faixa fechada Alpha | O proprietário informou que version 13 / 1.0.13, envio 6, estava “Em análise”, com aproximadamente oito dias restantes no período. **RELATADO PELO PROPRIETÁRIO**; não verificado nesta fase. | Mensagem do proprietário de 19/10/2026. | Reabrir a Console e registrar status e data atuais; distinguir revisão do envio, elegibilidade do track e rollout aos testadores. |
| Revisão e disponibilização da V13 | Revisão reportada como em análise; aprovação e disponibilidade no track não comprovadas. | Mesmo relato; sem acesso direto à Console. | Aguardar resultado; confirmar se envio aprovado e se ação separada de rollout/disponibilização é necessária. |
| Teste fechado e requisito de produção | O proprietário reportou cerca de oito dias restantes. Elegibilidade depende da conta e do painel da Console. A ajuda oficial consultada indica que contas pessoais criadas após 13/11/2023 precisam de pelo menos 12 testadores opt-in continuamente por 14 dias antes de solicitar acesso à produção; Console determina situação concreta. | [Ajuda oficial do Play Console](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en). | Confirmar tipo/data de criação da conta e painel da própria Console; completar o período indicado e responder solicitação de acesso se aplicável. A aprovação não é automática e o Google pode pedir testes adicionais. |
| Atualização direta V12→V13 pela Play | **PENDENTE.** Backup V12 restaurado em V13 Debug, segundo relato anterior, não testa atualização in-place pela Play. | Fase 13 e relato do proprietário. | Após V13 estar disponível aos testadores, atualizar instalação Alpha V12 sem desinstalar/limpar dados; comparar dados, licença, fotos e relatórios. Usar cópia/dispositivo controlado; preservar o S22+ com dados reais até existir procedimento seguro. |
| Instrumentados em runtime | **PENDENTE.** Testes instrumentados foram compilados; execução runtime não demonstrada. | Relatório da Fase 13. | Executar em emulador/dispositivo dedicado e registrar versão Android/API e resultados. |
| Compatibilidade API 24 | **PENDENTE.** minSdk 24 configurado; teste real/emulador API 24 não comprovado. | Gradle e relatório Fase 13. | Executar smoke/regressão em API 24, especialmente inicialização, navegação, backup, compartilhamento e permissões. |
| Compra e restauração de licença reais | **PENDENTE.** Não foi comprovada transação de Billing em ambiente de teste Play nesta etapa. | Relatórios de release/homologação. | Usar conta/licença de teste e produto Play existente; testar sucesso, pendente, cancelado, indisponível e restaurar entitlement sem restaurar backup nem apagar dados. |
| Política offline vs arquivo do site no repositório | O texto principal de `site/privacy/index.html` e `app/src/main/assets/privacy_policy.html` foi extraído e comparado; conteúdo textual coincide nesta branch e ambos dizem atualização de 15/10/2026. Estruturas HTML diferem por cabeçalho/navegação. | Comparação local executada na Fase 14. | Continuar verificando em cada mudança de política. |
| Página pública da política | A URL oficial não pôde ser aberta pela ferramenta de navegação nesta execução; disponibilidade e conteúdo live atuais **NÃO COMPROVADOS**. Histórico anterior registrou divergência em 15/10 e fases posteriores registraram política revisada local, mas não substituem checagem live atual. | Erro ao abrir URL pública nesta execução; relatório `WEB_GITHUB_PAGES.md`. | Acessar a URL em navegador comum; confirmar HTTPS/200, conteúdo/datas e equivalência textual à revisão local; documentar data e resultado. |
| Data Safety | Conclusão condicional da Fase 9F para a arquitetura V12 descrita e orientação do suporte; não é aprovação formal. Confirmar ficha vigente na Console e reavaliar se SDKs/fluxos V13 diferirem. | [Fase 9F](FASE9F_ENCERRAMENTO_DATA_SAFETY_ALPHA.md) e [conhecimento Play](CONHECIMENTO_GOOGLE_PLAY_DATA_SAFETY.md). | Antes de nova submissão relevante, conferir declaração salva, SDKs/manifest do artefato e mudanças de transmissão/finalidade. |

## V2.0 — compatibilidade V1.0.14 → V2.0 (15/12/2026)

**NO-GO para produção.** Auditoria estática verificou schema V1.0.14 3 e migração local 3→6; fixture instrumentada representativa foi acrescentada, sem execução. A matriz desta tentativa não configurou por falta de AGP 8.9.1 no cache isolado; ADB falhou antes de enumerar e runtime não ocorreu. Pendem AndroidTest em AVD descartável, migração e restore legados com fixture, comparação de relatórios/exportações, análise das relações sem FK nativa, atualização oficial in-place em ambiente controlado e validação Billing Play separada. Ver `GATE_COMPATIBILIDADE_V1.0.14_V2.md`.

## Ordem prática

1. Verificar na Console o resultado da revisão Alpha e a disponibilidade real aos testadores.
2. Enquanto aguarda, completar os testes em runtime/API24 em ambiente controlado, sem tocar em dados reais do S22+.
3. Após disponibilização, realizar a atualização direta da V12 pela Play e validar dados/licença; interromper se aparecer incompatibilidade.
4. Fazer o teste Billing em ambiente Play de teste, sem compra real.
5. Confirmar política pública e ficha Data Safety antes de qualquer etapa de distribuição seguinte.
6. Consultar a Console para elegibilidade de produção, requisitos da conta e pedidos de revisão; não inferir acesso à produção apenas pelo prazo de Alpha.

Este documento não afirma que o aplicativo foi aprovado, está em produção ou que a V13 foi liberada publicamente.

### V2.0 — AndroidTest isolado e integridade (15/12/2026)

Pendente: instalar command-line tools no SDK local, criar AVD descartável e executar métodos filtrados de `BackupInstrumentedTests`; analisar runtime dos testes de migração/restauração schema 3–6 e comparar saídas pós-migração. O SDK já tem `emulator.exe` e API 35, porém sem AVD/`avdmanager`. Não executar `final-ui` no Galaxy S22 nem mirar package oficial. Relações schema 6 sem FK nativa seguem em análise; decisão de menor risco é preservar schema 6 e planejar schema 7 separadamente, se aprovado. Detalhes e comandos em [relatório de isolamento](ANDROIDTEST_ISOLAMENTO_INTEGRIDADE_V2.md). Manter NO-GO.

### V2.0 — atualização dos artefatos V14 (28/12/2026)

Os três artefatos fornecidos pelo proprietário foram encontrados e inspecionados em leitura. SHA-256 do `14.apk` e do `14.aab` coincide com as referências. O APK completo valida v2/v3 e usa certificado `89:43…`; os APKs não apresentam linhagem válida. Android 15 tem caminho técnico para atualização pelo mesmo signer ou linhagem/capability válida, mas nenhuma candidata V2 foi homologada. Continuam pendentes: confirmar fingerprints e maior code na Console, identificar candidata `com.vendassimples.app` com code >14, AVD descartável, atualização in-place e regressão de dados/saídas/backup/Billing. Produção segue **NO-GO**. Evidência detalhada em `FASE08D_AUDITORIA_APKS_ASSINATURAS.md`.

### V2.0 — candidata AAB Fase 08F (28/12/2026)

AAB Release local `15 / 2.0.0` gerado; package Release oficial, Debug continua `.v2preview`, chave local confere com upload certificate. Testes unitários 64/64 Debug e Release, AndroidTest compile e lint (0 erros) passaram; nenhum teste runtime. Artefato e hash em `FASE08F_CANDIDATA_V2_HOMOLOGACAO.md`. Upload **NO-GO nesta etapa**: versionCode livre e track interno ainda não confirmados diretamente, e o pedido não autoriza upload. Após essa confirmação/autorização, obter APKs assinados pela Play para homologar update em AVD descartável. Produção continua NO-GO.

## V2.0 — Fase 09 e pré-produção — 28/12/2026

**Relato do proprietário:** teste interno Play aceitou o AAB 15; uma instalação V1.0.14 foi atualizada sem desinstalação num telefone real, e foram conferidos dados, clientes, vendas, valores, parcelas, pagamentos, saldos, fotos e históricos. Modelo/API, logs/capturas e estado direto da Console não estão disponíveis nesta evidência. Nenhum teste automatizado foi executado na Fase 09.

**Bloqueadores para produção:** confirmação direta de track/production e Play App Signing; validação do APK efetivamente entregue; runtime instrumentado e regressão/migração/backup; Billing 9.1.0, FREE 30/31 e restauração/acknowledge; política/Data Safety; permissões e aviso de desofuscação; critérios de rollout e acompanhamento. A matriz completa está em [Fase 10](FASE10_CHECKLIST_PRE_PRODUCAO_V2.md). Decisão: **NO-GO**.
