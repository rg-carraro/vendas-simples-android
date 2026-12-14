# Checkpoint V2 antes de Produtos

**Escopo:** consolidar o estado documentado das Fases 01 a 07B antes da arquitetura 07C. **Não é release, não é autorização de publicação na Play e não inicia a Fase 07D.**

## Estado e procedência

- Worktree: `.worktrees/v2.0-integracao`; branch `feature/v2.0-integracao`.
- HEAD-base antes do checkpoint: `8def2030eb51bd7e9f6210440058a04c9e3befcc`.
- `origin/master` foi consultada por `git ls-remote` em 12/12/2026: `abd45d7cbbd17a2fccc257acbc858c839495b912`. Na consulta de 14/12/2026 pelo GitHub, a branch V2 e a tag planejada ainda não existiam.
- Checkpoint criado localmente e publicado em 14/12/2026. SHA completo: `d3bb2243d808fce136ae1a1a3f9fc95cad05b111`.
- Branch `origin/feature/v2.0-integracao` confirmada no GitHub apontando para o checkpoint; push normal concluído, sem force.
- Tag anotada `v2.0-checkpoint-pre-produtos`, objeto SHA `2853ea70dcdc807b91349c69d9ab29ceebe8fce0`, destino `d3bb2243d808fce136ae1a1a3f9fc95cad05b111`; push da tag confirmado pelo GitHub.

## Funcionalidades consolidadas

Branch V2 Preview isolada (`com.vendassimples.app.v2preview`, debug), ordem do menu, espaçamento de fotos, retorno de Clientes, projeção financeira por venda/vencimento/pagamento, exportação CSV de previsão e dashboard financeiro simplificado com detalhamento. Os metadados Release continuam `com.vendassimples.app`, `versionCode 14`, `versionName 1.0.14`. Nenhuma alteração de schema SQLite, Billing ou versão Release faz parte destas fases.

## Evidências

- Fase 01: 46/46 testes unitários Debug e Release; AndroidTest compilado, lint sem erros e assemble conforme relatório.
- Fases 02–05: verificações e limites por fase em seus relatórios; runtime AndroidTest não executado nas etapas que dizem respeito a ele.
- Fase 06: execução completa mais recente relatada em 06F: 53/53 testes Debug e Release, compile AndroidTest, lint (0 erros) e assemble; relatório distingue a execução anterior e limitações do APK.
- Fase 07A: logs/XMLs Windows de 08/12 comprovam 55/55 testes Debug e Release, compile AndroidTest, lint com 0 erros (68 avisos Debug/70 Release), assemble e APK Debug validado. Hash/tamanho em [registro de artefatos](ARTIFACT_REGISTRY_V2.md).
- Homologação manual: 07A 8/8 e 07B 19/19 no Galaxy S22 são **relatos explícitos do proprietário**, sem logs/capturas individuais. Reconciliação entre os 19 cenários e o roteiro inicial de 18 itens em [relatório 07A/07B](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md).
- AndroidTest compilado não significa execução runtime. A execução instrumentada runtime não foi realizada.

## Escopo dos arquivos candidatos

Staging seletivo: código V2 conhecido e coberto pelos relatórios (Gradle apenas configuração Debug, manifesto Debug, MainActivity, Models, LocalDatabase sem DDL, classes de projeção/exportação); testes unitários/instrumentados relacionados; scripts `validar-fase06f.ps1` e `validar-fase07a.ps1`; relatórios/documentos das Fases 02–07B, registros históricos, checklist reconciliado, este checkpoint e registro de artefatos. A lista final deve ser conferida em `git diff --cached` antes do commit.

Excluir do staging: `dist/` integral (APKs, build-info e logs), `.gradle-task/`, `.gradle-user/`, `.gradle/`, `app/build/`, bancos, credenciais, chaves, dados reais e qualquer arquivo temporário. Os APKs locais são ignorados pelo Git.

## Homologações e pendências

O relato 19/19 é referente a 19 cenários declarados pelo proprietário, não a todos os itens do roteiro original. Edição/exclusão de venda, backup/restauração destrutivos, limite FREE 30/31 não têm correspondência direta e não são considerados aprovados pela declaração. Permanecem pendentes: AndroidTest runtime; regressão destrutiva em ambiente isolado; migração/upgrade de instalação V1.0.14 no pacote oficial; Billing real Google Play; distribuição/release; avaliação final de release.

## Riscos e rollback

O checkpoint preserva o código Git, mas rollback Git **não reverte banco SQLite, backups ou dados do usuário**. Antes de qualquer release/migração futura, testar migração e restauração com dados sintéticos e validar compatibilidade. Se o commit ainda não tiver sido publicado, criar uma worktree na revisão estável e corrigir em commit novo; após publicação, preferir commit corretivo ou `git revert`. Não usar reset destrutivo ou force push. Atualizações Play precisam de versionCode superior ao já publicado, após confirmação da Console.

## Política de versionamento e artefatos

Para fases futuras: planejar, implementar, testar, homologar quando necessário, documentar, registrar artefatos, revisar diff, commitar, publicar branch autorizada e registrar SHA/rollback. Criar tag anotada apenas para marco efetivamente validado. APKs/AABs ficam fora do Git; o inventário versionado registra proveniência e hashes, sem hospedar binários. Fase documental recebe commit próprio e não ganha tag de versão funcional.
