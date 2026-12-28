# Vendas Simples

**V2.0 — Fase 08F (candidata local, 28/12/2026):** relatório registra AAB `com.vendassimples.app`, versionCode 15 / versionName 2.0.0, 64/64 testes unitários em Debug e Release e lint sem erros. AndroidTest compilou, mas não foi executado em runtime. AAB assinado com upload key não prova assinatura dos APKs Play; Console, atualização in-place, Billing real e publicação seguem pendentes. Evidências são da worktree V2 e não estão associadas a commit por inferência. Consulte [relatório Fase 08F](docs/FASE08F_CANDIDATA_V2_HOMOLOGACAO.md) e [registro de artefatos](docs/ARTIFACT_REGISTRY_V2.md).

Produto Android independente para controle local de vendas, parcelas e recebimentos.

**Registro histórico da base (07/12/2026):** `origin/master` é a base V14 (`versionCode 14`, `versionName 1.0.14`), com Light/Dark Mode da Fase 16 e Interface Clean da Fase 17B integrados. O proprietário informa que V14 foi aprovada e está publicada em produção; a Play Console não foi consultada nesta tarefa. A branch isolada `feature/v2.0-integracao` tem correção de retorno de Clientes e projeção financeira por vencimento (Fase 04), homologação S22 limitada relatada pelo proprietário (Fase 05) e exportação CSV separada por vencimento (Fase 06). Os seis alvos Gradle da Fase 06 passaram; AndroidTest runtime, seletor SAF/Excel real, upgrade oficial e Billing Play permanecem pendentes. Naquele registro, a orientação era não preparar Release até completar as validações; a candidata local posterior está documentada na Fase 08F. Consulte [relatório Fase 06](docs/FASE06_EXPORTACAO_PROJECAO_CSV_V2.md), [relatório Fase 05](docs/FASE05_REGRESSAO_PRE_RELEASE_V2.md), [relatório da Fase 04](docs/FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md), [auditoria e matriz V2](docs/AUDITORIA_PREPARACAO_V2_2026-12-04.md), [histórico de versões](docs/HISTORICO_VERSOES.md), [Fase 16](docs/FASE16_LIGHT_DARK_MODE.md) e [Fase 17D — master consolidada](docs/FASE17D_MASTER_CONSOLIDADA.md).

**Fase 07A — estado local:** dashboard reorganizado; os logs Windows comprovam os seis alvos, 55/55 testes Debug/Release e lint sem erros. APK Debug `.v2preview` verificado e copiado, SHA-256 `B508019A1FA84D609F888E46F5B8D90DE4F9272D66A78B52A6ECB886D5168F53`. Homologação manual 07A 8/8 e 07B 19/19 no Galaxy S22 é relato do proprietário. AndroidTest runtime permanece pendente. Veja [relatório Fase 07A/07B](docs/FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md).

**V2.0 — Fase 07B/07C:** o proprietário relata 19/19 cenários manuais aprovados no Galaxy S22; a correspondência com o roteiro inicial de 18 itens e os limites de evidência estão no [relatório Fase 07A/07B](docs/FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md). A arquitetura de produtos e vendas com múltiplos itens está documentada como proposta, sem implementação ou mudança de schema: [Fase 07C](docs/FASE07C_ARQUITETURA_PRODUTOS_V2.md). Consulte também [checkpoint](docs/CHECKPOINT_V2_PRE_PRODUTOS.md) e [registro de artefatos](docs/ARTIFACT_REGISTRY_V2.md).

**Checkpoint público:** commit `d3bb2243d808fce136ae1a1a3f9fc95cad05b111` em `feature/v2.0-integracao`, tag anotada `v2.0-checkpoint-pre-produtos` apontando ao mesmo commit. O APK de homologação continua somente no armazenamento local; seu inventário registra origem e hash sem atribuí-lo a esse commit.

**V13 — marco integrado:** a tela Sobre e o contato iniciado pelo usuário foram integrados à master pela PR #4. Build debug, 46 testes unitários, compilação instrumentada e lint (0 erros/67 avisos) estão registrados no [relatório da Fase 13](docs/FASE13_SOBRE_APLICATIVO.md). O AAB local release foi gerado e validado no ciclo seguinte, com hash registrado no [histórico de versões](docs/HISTORICO_VERSOES.md). Testes instrumentados em runtime, atualização direta pela Play, API 24 e Billing real seguem pendentes. O proprietário informou estado Alpha “Em análise”; consulte [Pendências atuais](docs/PENDENCIAS_ATUAIS.md) para a classificação da evidência.

**V14 — versão-base preservada:** `versionCode 14` / `versionName 1.0.14`; o proprietário informou em 04/12/2026 aprovação e publicação em produção. A Play Console não foi consultada, portanto isso permanece declaração do proprietário, não confirmação independente. Veja o [relatório funcional V14](docs/FASE14_FUNCIONAL_PDF_PRIVACIDADE.md) e o [relatório Fase 16](docs/FASE16_LIGHT_DARK_MODE.md).

A referência é a branch `comercial` de `alejoiasvendasapp`, fixada no commit `ce112c40c4f79368042555e451338b5f318077bd`. O repositório original é somente leitura e não será alterado.

## Documentação

- [Índice central e memória histórica V0–V13](docs/INDEX.md): navegação por versão, assunto, manutenção e continuidade Codex.

- [Visão e escopo do MVP](docs/MVP.md): público proposto, fluxos, limites e critérios de aceite.
- [Referência AleJoias](docs/REFERENCIA.md): evidências, procedência e limites da análise.
- [Formato e importação CSV](docs/EXPORTACAO_CSV.md): UTF-8 padrão/Excel, precisão financeira e limitações de leitores.
- [Arquitetura e dados](docs/ARQUITETURA.md): base técnica, dados e procedência.
- [Backlog](docs/BACKLOG.md): etapas, dependências e entregas verificáveis.
- [Validação](docs/VALIDACAO.md): cenários para futura homologação.
- [Decisões](docs/DECISOES.md): requisitos confirmados, propostas e questões abertas.
- [Produto](docs/PRODUTO.md): posicionamento, limites do FREE e escopo do produto.
- [Monetização](docs/MONETIZACAO.md): FREE, Licença Completa (`FULL_ACCESS`), Billing e restauração.
- [Segurança e privacidade](docs/SEGURANCA_PRIVACIDADE.md): dados locais, licença e limites do MVP.
- [Release Play Store](docs/RELEASE_PLAY_STORE.md): checklist de publicação e configuração comercial.
- [Roadmap do produto](docs/ROADMAP_PRODUTO.md): fases após a consolidação do MVP.
- [Regras financeiras](docs/REGRAS_FINANCEIRAS.md): dinheiro em centavos e invariantes de cálculo.
- [Auditoria pré-Billing](docs/AUDITORIA_PRE_BILLING.md): achados, riscos e limitações antes da loja.
- [AGENTS.md](AGENTS.md): instruções para trabalhar neste repositório.
- [Histórico V0–V13](docs/HISTORICO_COMPLETO_V0_V13.md): continuação da síntese original até a V13.
- [Pendências atuais](docs/PENDENCIAS_ATUAIS.md): evidências e próximos passos para Alpha, Play e homologação.
- [Manutenção pós-lançamento](docs/MANUTENCAO_POS_LANCAMENTO.md): triagem e regressão segura.
- [Base reutilizável](docs/BASE_REUTILIZAVEL_NOVOS_APPS.md): padrões e limites para outro aplicativo independente.

## Skills do projeto

As skills ficam em `.agents/skills/`, com instruções locais versionadas:

- [vendas-simples-interface](.agents/skills/vendas-simples-interface/SKILL.md): UI, navegação, filtros, cards e diálogos.
- [vendas-simples-backup](.agents/skills/vendas-simples-backup/SKILL.md): destino, cópia e restauração SQLite.

- [vendas-simples-planejar](.agents/skills/vendas-simples-planejar/SKILL.md): evoluir escopo, backlog e decisões.
- [vendas-simples-referencia](.agents/skills/vendas-simples-referencia/SKILL.md): consultar a origem e preparar reaproveitamento rastreável.
- [vendas-simples-validar](.agents/skills/vendas-simples-validar/SKILL.md): validar regras financeiras e independência do produto.
- [vendas-simples-monetizacao](.agents/skills/vendas-simples-monetizacao/SKILL.md): trabalhar com FREE, FULL_ACCESS e Google Play Billing.
- [vendas-simples-seguranca](.agents/skills/vendas-simples-seguranca/SKILL.md): revisar privacidade, licença, dados locais e migrações.
- [vendas-simples-release](.agents/skills/vendas-simples-release/SKILL.md): preparar release e checklist da Play Store.
- [vendas-simples-migracao-v2](.agents/skills/vendas-simples-migracao-v2/SKILL.md): migrar SQLite e comprovar integridade e preservação de dados.
- [vendas-simples-homologacao-play](.agents/skills/vendas-simples-homologacao-play/SKILL.md): validar assinatura, versão, atualização e gates Play.
- [vendas-simples-evidencias](.agents/skills/vendas-simples-evidencias/SKILL.md): rastrear builds, testes, artefatos e homologação.

## Próxima etapa

A candidata AAB local da Fase 08F (`15 / 2.0.0`) foi gerada e validada para homologação, sem upload. Confirmar na Play Console a disponibilidade do versionCode 15, o track e os fingerprints públicos de app signing/upload. Após autorização operacional separada, obter APK(s) gerados pela Play e validar atualização in-place num AVD descartável com dados sintéticos; validar Billing real em gate próprio. Produção segue **NO-GO**. Consulte [próximos passos V2](docs/NEXT_STEPS.md), [Fase 08F](docs/FASE08F_CANDIDATA_V2_HOMOLOGACAO.md) e [pendências atuais](docs/PENDENCIAS_ATUAIS.md).

## Marco V10 beta da Store

Identificação solicitada pelo usuário: `v10-beta-store`, versionCode 10 e
versionName 1.0.0. Consulte [registro do marco](docs/MARCO_V10_BETA_STORE.md).

## Versão 11 — personalização

Nome do negócio configurável offline, oferecido uma vez no primeiro acesso à nova funcionalidade e editável em Personalizar negócio no menu de três pontos. Cabeçalho mantém a marca Vendas Simples, o nome em linha secundária e a frase Seu controle de vendas. Nome na cobrança/agradecimento e resumo compartilhado, além dos três PDFs existentes. Datas completas apresentadas em `dd/MM/yyyy`, com persistência ISO preservada. Miniatura e Remover foto ficam lado a lado com 16 dp, empilhados quando largura/fonte exigem.

Consulte [relatório da versão 11](docs/RELEASE_V11.md) para artefato, verificações e homologação pendente. O marco V10 permanece como histórico.

O backup completo FULL_ACCESS inclui o nome no mesmo arquivo SQLite. Backups anteriores continuam restauráveis e preservam o nome do aparelho quando não contêm essa informação. Personalização permanece disponível no FREE.

# Skills locais do projeto

As skills em `.agents/skills/` ensinam procedimentos deste repositório. Uma adaptação para outro aplicativo precisa ser revisada conforme [Base reutilizável](docs/BASE_REUTILIZAVEL_NOVOS_APPS.md), removendo identidade e regras específicas.

Este pacote registra decisões e evidências relatadas em conversa, não uma auditoria do código atual. Não substitui AGENTS.md, relatórios de release nem homologação real.

## Fase 2 — segurança e conformidade

Correções em desenvolvimento na branch fix/v12-seguranca-conformidade, sem modificar o artefato Alpha V11. Consulte [relatório técnico e homologação](docs/FASE2_SEGURANCA_CONFORMIDADE.md) e [investigação de Segurança dos dados/Billing](docs/SEGURANCA_DADOS_PLAY.md). Não representa nova publicação nem incremento de versão.

Revisão posterior: [Fase 3 — revisão final e plano de homologação/V12](docs/FASE3_REVISAO_HOMOLOGACAO.md), com análise de lint, política pública, rastreabilidade e critérios para a futura candidata. Não autoriza publicação.

Correções técnicas posteriores: [Fase 4 — lint, compatibilidade e regressão](docs/FASE4_CORRECOES_TECNICAS.md). Versão de trabalho preservada em 11/1.0.11, sem nova publicação.

## V12 — integração e validação

A V12 permanece como histórico de integração e preparação; seus relatórios documentam o AAB local daquele marco, sem comprovar release pública. O marco corrente é V13, integrado pela PR #4. Consulte o [histórico V0–V13](docs/HISTORICO_COMPLETO_V0_V13.md) e a [linha do tempo detalhada](docs/HISTORICO_VERSOES.md).
