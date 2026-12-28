---
name: vendas-simples-evidencias
description: Registrar evidências verificáveis de builds, testes, artefatos, homologação e continuidade do Vendas Simples.
---

# Evidências e rastreabilidade

Use ao registrar builds, testes, APK/AAB, assinatura, homologação, falhas ou checkpoint entre sessões. Consulte `docs/HISTORICO_TESTES.md`, `docs/HISTORICO_VERSOES.md`, `docs/ARTIFACT_REGISTRY_V2.md`, `docs/CONTINUIDADE_CODEX.md` e `docs/PENDENCIAS_ATUAIS.md`.

## Proveniência mínima

- Registre data, branch/worktree, HEAD/commit quando conhecido, comandos, ambiente/API, variante, package, versionCode/versionName e origem dos arquivos.
- Para artefatos, registre caminho lógico, tamanho, SHA-256, assinatura/fingerprint público e ferramenta/resultado de validação. Não associe a commit se o build não foi comprovadamente feito daquele commit.
- Separe testes unitários, compile AndroidTest, AndroidTest runtime, testes manuais, inspeção estática, Console, upload, rollout e publicação.
- Guarde evidências reproduzíveis (XMLs, logs sanitizados, screenshots autorizadas) sem incluir segredos, dados pessoais, bancos ou fotos reais.
- Preserve falhas intermediárias e informe causa confirmada versus hipótese; não apague histórico válido ao atualizar status.

## Classificação

Rotule cada afirmação conforme a fonte: `CONFIRMADO` (artefato/log/Git observado), `RELATADO PELO PROPRIETÁRIO`, `INFERIDO`, `NÃO COMPROVADO` ou `PENDENTE`. Diga exatamente o que o teste cobre e o que não cobre. Não declare aprovação de teste não executado; compile não é runtime, restauração não é update in-place, e AAB local não prova entrega Play.

## Aprovação e continuidade

- Aprovação é por gate, versão e evidência. Resultado de build antigo não aprova o HEAD atual; relato manual não vira execução independente.
- Hash prova identidade dos bytes comparados, não origem, assinatura Play ou qualidade funcional.
- Para checkpoint, atualizar status, histórico temático, índice e próximo passo; distinguir estado local de publicado/remoto.
- Fazer inventário exato de arquivos e staging seletivo. Excluir APK/AAB, keystore, configs privadas, SQLite, dados/fotos reais e logs sensíveis. Revisar conteúdo, links e `git diff --check` antes de commit/push autorizado.
- Se faltarem logs, commit, identidade de AVD, estado de Console ou associação artefato/testes, registrar a lacuna em vez de preencher por inferência.
