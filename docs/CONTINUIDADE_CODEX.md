# Continuidade Codex — Vendas Simples

## Antes de iniciar uma tarefa

1. Confirmar repositório, branch, commit, versão, worktree ativo e `git status`; consultar `git worktree list` se houver mais de uma árvore.
2. Ler `AGENTS.md`, `README.md`, `docs/INDEX.md`, `docs/DECISOES.md`, documento afetado e skill aplicável.
3. Para função antiga, consultar [histórico integral V0–V12](HISTORICO_COMPLETO_V0_V12.md), [adendo V0–V13](HISTORICO_COMPLETO_V0_V13.md), [versões](HISTORICO_VERSOES.md), [decisões](DECISOES.md), [problemas e soluções](PROBLEMAS_E_SOLUCOES.md) e commits do arquivo (`git log --all --follow -- <path>`). Verificar implementação atual em vez de supor que registro histórico continua válido.
4. Separar solicitação explícita, decisão confirmada, fato do código, inferência e lacuna. Nunca preencher V1–V9, Console, commit remoto ou teste manual por suposição.
5. Preservar instalações/dados/artefatos existentes. Usar dados sintéticos para alterações financeiras, backup, fotos e Billing.

## Durante a mudança

- Evitar refatoração lateral. Proteger schema/IDs/cálculos e regras FREE/FULL_ACCESS. Migração exige teste de upgrade e rollback.
- Implementar teste de regressão proporcional à falha; teste de build não substitui cenário funcional.
- Registrar falhas intermediárias, causa confirmada versus hipótese e quais verificações foram de fato reexecutadas.
- Para Git, nunca reset/clean/descarte de arquivos do usuário. Stage explícito por arquivo/hunk; revisar diff staged e conteúdo não rastreado antes de commit.
- Skills locais são instruções do repositório e apontam para os documentos de referência; manter regras comerciais nos docs de produto e fluxo reutilizável nas skills.

## Ao concluir

Atualizar documentação do produto e relatório da fase; registrar commit/versão, arquivos, comandos, resultado, limites e próximo passo. Atualizar o catálogo de problemas se houver bug; atualizar a tabela de versões se houver novo marco. Fazer revisão de links, whitespace, segredos, caminhos pessoais e estado Git. Reportar teste não executado e status de upload/publicação. Não presumir autorização de push, PR, tag, Console ou release.

## Modelo para continuidade e manutenção

Copie este bloco para um relatório novo em `docs/FASE_<n>_<tema>.md` e, na conclusão, mantenha um resumo no [histórico de versões](HISTORICO_VERSOES.md). Não atribua número de versão antes da decisão/inspeção do projeto.

```markdown
# Versão <marco> — <objetivo>

Data/período; branch/worktree; commit base e final; versionCode/versionName/applicationId (ou “não definido”).

## Requisitos e decisões
- Requisito do usuário:
- Decisões confirmadas e documentos:
- Propostas/lacunas:

## Alterações
- Funcionalidade/arquitetura/schema:
- Arquivos e commits:
- Compatibilidade/risco:

## Validação
- Testes/builds e comandos:
- Aparelho/API e evidência manual (ou NÃO EXECUTADO):
- Resultados e falhas intermediárias:

## Artefato e distribuição
- Caminho local/hash/tamanho/assinatura/proveniência ou NÃO GERADO:
- Play Console/faixa/estado, somente com evidência:

## Segurança e dados
- Migração/backup/licença/privacidade:
- Pendências externas:

## Conclusão e continuidade
- Classificação:
- Riscos e próximo passo:
- Estado Git e autorizações não exercidas:
```

Registrar lições em [LICOES_APRENDIDAS](LICOES_APRENDIDAS.md), problemas em [PROBLEMAS_E_SOLUCOES](PROBLEMAS_E_SOLUCOES.md) e decisões duradouras em [DECISOES](DECISOES.md), sem duplicar a regra completa.

Consulte também [Pendências atuais](PENDENCIAS_ATUAIS.md) e [Manutenção pós-lançamento](MANUTENCAO_POS_LANCAMENTO.md). Registre commit/tag, versionCode/name, AAB/hash/certificado e estado Play separadamente; atualize lacunas sem tratar artefato local como release publicada. Identifique cada status externo como observado diretamente, relatado pelo proprietário ou não comprovado. Testes de uma versão não aprovam outra.

Ao reaproveitar técnica em outro aplicativo, siga [Base reutilizável](BASE_REUTILIZAVEL_NOVOS_APPS.md); identidade, dados, regras comerciais, Billing, privacidade, chaves e Data Safety exigem decisões e avaliação próprias.
## V2.0 — Fase 07D em andamento (14/12/2026)

Implementação local sobre `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`: Produtos e Clientes, schema 4, BackupValidator e testes sintéticos. Preço unitário positivo definido pelo proprietário. Matriz não executada: wrapper/cache Gradle falhou em acesso/locks antes de compilar; `scripts/validar-fase07d.ps1` prepara execução Windows. Sem APK novo, commit, push ou homologação manual. Consultar o relatório 07D para retomar.

## Retomada atual — Fase 07E (14/12/2026)

Estado de trabalho está na `feature/v2.0-integracao`, base HEAD `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`, com alterações locais 07D anteriores preservadas e incremento 07E ainda não compilado. Nova Venda foi conectada aos cadastros; itens/fotos/preços são snapshots no schema 6, e o migrador de backup aceita schemas 3–5. Leia [relatório 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md), execute a matriz em PowerShell do proprietário com cache autorizado e corrija quaisquer falhas antes de gerar/distribuir APK. Não use APK preexistente como evidência; nenhuma alteração foi commitada/publicada.
## Retomada após homologação 07D/07E — 15/12/2026

Worktree .worktrees/v2.0-integracao, branch feature/v2.0-integracao, HEAD-base 83915109ccfc8d3d5a8b280dfa67ff8bd5302352; alterações locais preservadas, sem commit. Matriz de seis alvos consta como aprovada nos logs em dist/debug/fase07d-logs-20261215-102108; unitários 64/64 por variante. APK, checksum, package, version e certificado estão registrados em ARTIFACT_REGISTRY_V2.md. Proprietário relata instalação por atualização e 13 verificações manuais aprovadas no S22.

Próxima atividade: fechamento de compatibilidade e gate de pré-release sem numeração nova. Executar AndroidTests em runtime; conferir migração de cópia/fixture V1.0.14 e restauração de backup legado; comparar IDs/dados/totais/fotos/configurações; revisar saídas e limites FREE; manter Billing/Play como validação separada. AndroidTest compilado e homologação manual relatada não cobrem esses itens. Não preparar release nem alterar Git remoto por esta consolidação.

### Atualização do gate — 15/12/2026

HEAD-base schema 3 e cadeia local até schema 6 foram inspecionados. Fixture instrumentada sintética ampliada para clientes similares/sem vendas, parcelas, pagamentos, fotos e 100 registros adicionais; pendente de execução. Gradle direto 8.11.1 iniciou, mas build não configurou por ausência de AGP 8.9.1 em cache offline; Wrapper também foi bloqueado por rede. ADB não iniciou listagem e nenhum emulador está disponível. Não executar runner completo no S22 com dados existentes: parte da suíte abre `MainActivity` no `targetContext`. A auditoria e critérios NO-GO estão em [Gate de compatibilidade](GATE_COMPATIBILIDADE_V1.0.14_V2.md).

**Complemento de preparação (15/12/2026):** o `emulator.exe` e imagem API 35 existem no SDK, mas `-list-avds` retorna vazio e `avdmanager`/`sdkmanager` estão ausentes; ADB anterior falhou criando `\.android`. Nenhum runtime foi iniciado. O runner `BackupInstrumentedTests` usa namespace de teste `.test`; `final-ui` altera preferências/contexto alvo e não é indicado para dados reais. Consultar [AndroidTest isolado e integridade referencial](ANDROIDTEST_ISOLAMENTO_INTEGRIDADE_V2.md) para comandos, cobertura e análise FK. Manter NO-GO.

## Retomada após auditoria Fase 08D — 15/12/2026

A worktree `.worktrees/v2.0-integracao`, branch `feature/v2.0-integracao`, HEAD `83915109ccfc8d3d5a8b280dfa67ff8bd5302352` foi preservada. A auditoria está em [FASE08D_AUDITORIA_APKS_ASSINATURAS.md](FASE08D_AUDITORIA_APKS_ASSINATURAS.md). Não há APK original da V1.0.14 distribuída comprovado, nem Release V2. O AAB histórico V14 é local e documentado como não enviado; a assinatura observada é a upload key. Próxima ação depende de o proprietário obter APK(s) V14 e fingerprints públicos na Play Console. Sem build, instalação, ADB ou acesso à Console nesta etapa; gate de atualização e produção NO-GO.

## Retomada após Fase 09 — 28/12/2026

O proprietário relata aceitação do AAB V2.0.0/15 em teste interno e atualização manual in-place V1.0.14→V2.0.0 em um dispositivo real não identificado, com dados/funcionalidades listados no relatório preservados e funcionando. Não foram informados modelo/API, logs, capturas, contagens nem hash do APK gerado pela Play. Não houve execução automatizada nesta fase; 64/64 unitários por variante e compile AndroidTest são da Fase 08F; AndroidTest runtime segue pendente. Próxima atividade é fechar, com evidência, os gates bloqueantes do [checklist Fase 10](FASE10_CHECKLIST_PRE_PRODUCAO_V2.md); manter **NO-GO para produção**.
