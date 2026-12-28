---
name: vendas-simples-migracao-v2
description: Planejar, implementar ou revisar migrações SQLite e integridade de dados no Vendas Simples V2.
---

# Migração e integridade de dados V2

Use esta skill ao alterar schema, migração, restauração que migra banco, ou ao homologar preservação de dados V1→V2. Consulte os relatórios Fase 07D/07E, `docs/FASE08_HOMOLOGACAO_ATUALIZACAO_V1.0.14_V2.md`, `docs/GATE_COMPATIBILIDADE_V1.0.14_V2.md`, `docs/REGRAS_FINANCEIRAS.md` e `docs/VALIDACAO.md`.

## Invariantes

- Não altere schema sem migração versionada, transação/rollback analisados e testes sintéticos para a cadeia suportada.
- Preserve IDs e relações de clientes, vendas, parcelas, pagamentos, fotos e novos produtos/itens. Não gere vendas, itens ou metadados históricos inexistentes.
- Preserve valores e datas legados exatamente; valores monetários novos usam centavos inteiros (`Long`/`INTEGER`), sem `Float`/`Double`.
- Fotos devem manter bytes, tipo, identidade e relação com a venda/produto correspondente.
- A migração 3→4→5→6 documentada adiciona celular/produtos, fotos de produto e entidades de venda lógica/itens. Confirme o código atual antes de depender desta descrição; não trate-a como aprovação da atualização instalada.
- Backup compatível migra cópia temporária, valida antes da troca e nunca transporta/restaura licença. Preserve o arquivo de origem e a base atual em falha.

## Verificações

1. Inspecione versões, DDL, ordem de callbacks, transações e formatos de backup no código atual.
2. Construa fixtures sintéticas representativas: clientes com/sem vendas; vendas pagas, parciais e abertas; parcelas/pagamentos; valores de borda; fotos; produtos/itens V2.
3. Capture snapshots determinísticos antes/depois. Compare schema, `integrity_check`, contagens, IDs, datas, centavos, referências e bytes de imagem; verificar invariantes em código quando não existirem foreign keys.
4. Teste sucesso, repetição/abertura, arquivo inválido, falha intermediária e rollback em cópias descartáveis. Confirme que dados não surgem nem desaparecem.
5. Execute unitários, AndroidTest compile/runtime conforme ambiente e documente cada resultado separadamente. Compilação instrumentada não é runtime; fixture migrada não é atualização in-place.
6. Para homologação instalada, use somente AVD descartável e APKs com package/assinatura/versionamento compatíveis. Preserve baseline sintética e atualize sem uninstall ou limpeza; consulte `vendas-simples-homologacao-play`.

## Limites

Não use bancos, fotos ou dados reais em fixtures/Git. Não substitua testes por inspeção estática, relato antigo ou hash de artefato sem vínculo. Não declare migração validada em produção apenas porque testes sintéticos passaram. Registre falhas e limitações em `docs/HISTORICO_TESTES.md`, relatório da fase e `docs/PENDENCIAS_ATUAIS.md` sem apagar evidência anterior.
