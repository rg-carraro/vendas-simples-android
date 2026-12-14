# Fase 07C — arquitetura de produtos e vendas com múltiplos itens

**Tipo:** análise e proposta técnica. **Data de revisão:** 14/12/2026. **Estado:** documentação; nenhuma função, tabela, versão, Billing ou backup foi alterado nesta fase.

## 1. Objetivo e escopo

Preparar decisão e implementação futura de um catálogo local de produtos e de vendas com um ou mais itens, preservando o histórico financeiro, relações existentes, offline-first e limites comerciais vigentes. Não implementar a Fase 07D nem alterar o schema SQLite atual (3).

## 2. Requisitos recebidos

- Produtos com nome e valor unitário, incluindo cadastrar, listar, pesquisar, editar e excluir com segurança; sem estoque.
- Nova venda aceita produto cadastrado ou descrição/valor manuais, com opção de salvar produto manual no catálogo, múltiplas linhas, quantidade, remoção, subtotais, total e ajuste manual do valor final.
- Cadastro rápido reutiliza clientes existentes; nome obrigatório e celular/WhatsApp opcional.
- Uma venda composta por vários produtos conta como uma venda para FREE; limite vigente permanece 30 vendas e clientes ilimitados.
- Vendas antigas preservam nome/preço/valor históricos; parcelas, pagamentos parciais, quitações, fotos, WhatsApp, PDF/CSV e dados antigos continuam acessíveis.

Estoque, transmissão, conta, sincronização e assinatura não fazem parte do escopo. Licença Completa (`FULL_ACCESS`) continua compra única com preço obtido do Google Play; esta proposta não muda Billing.

## 3. Estrutura atual auditada

Inspeção estática de `LocalDatabase.kt`, `Models.kt`, `MainActivity.kt`, `SalesCsvExporter.kt`, `FinancialProjection.kt`, `FinancialProjectionCsvExporter.kt`, `BackupManager.kt`, `BackupValidator.kt`, Billing e relatórios locais:

- SQLite usa `DB_VERSION = 3`; `CLIENTES` guarda `id_cliente` e `nome`. Não há campo de celular no schema observado.
- `VENDAS` representa parcelas como linhas. Cada linha tem `id_venda` e `id_cliente`; descrição, datas, `valor_total` legado e `valor_total_centavos`, número de parcela, quantidade de parcelas e `id_venda_pai`. O cadastro gera um `id_venda_pai` para agrupar as parcelas. Valores novos da projeção são centavos (`Long`).
- `PAGAMENTOS` liga pagamento à linha da parcela por `id_venda`, com data e valor legado/centavos. A agregação do relatório soma pagamentos por parcela.
- `FOTOS_VENDA` associa blobs a `id_venda_pai`. A exclusão atual limpa fotos quando não há mais linhas daquele pai; ao introduzir exclusão/retenção de catálogo é preciso preservar esse vínculo.
- O código inspecionado não declara constraints `FOREIGN KEY` nas tabelas atuais; relações são mantidas pela lógica da aplicação. Não assumir integridade referencial imposta pelo SQLite nesta base.
- FREE conta `COUNT(DISTINCT COALESCE(id_venda_pai, id_venda))`, portanto uma venda parcelada atual conta como uma venda lógica. Criação de venda nova é gateada pelo entitlement/limite existente.
- UI e relatórios consomem descrição e valor por parcela. O CSV tradicional exporta uma linha por parcela; PDF/WhatsApp compõem textos com descrição, total e parcelas. A exportação da previsão CSV é separada e baseada em vencimento.
- Backup atual copia o SQLite, registra formato 2/schema 3, valida estrutura e integridade e usa transação de substituição/recuperação. FULL_ACCESS é exigido. Compatibilidade dos formatos antigos é implementada no validador; o formato e versão de schema são campos distintos.

## 4. Arquitetura proposta

Adicionar catálogo como fonte de preço corrente e tabela de itens como retrato imutável da venda. A venda financeira existente continua responsável por total, parcelas, vencimentos e pagamentos. Catálogo é uma conveniência de preenchimento; nunca é a fonte para recalcular vendas históricas.

### Fluxo de Produtos

Menu Produtos oferece lista pesquisável, cadastro e edição de nome/preço unitário em centavos. Exclusão lógica/arquivamento é a opção preferida para produto já referenciado; venda antiga continua exibindo o retrato do item. A política para remover definitivamente produto nunca usado fica pendente de critério de aceite e validação de backup.

### Fluxo Nova Venda

1. Selecionar cliente existente, ou abrir cadastro rápido que grava pela mesma camada/repositório de clientes; validar nome obrigatório e telefone opcional normalizado sem exigir formato além do que for decidido.
2. Adicionar item do catálogo ou item manual. Para item manual, nome e valor unitário devem ser válidos; perguntar se deve ser salvo no catálogo é opcional.
3. Informar quantidade inteira positiva, visualizar subtotal e remover linha antes de salvar.
4. Somar subtotais em centavos; apresentar total calculado e permitir ajuste explícito do total final. Não ocultar a diferença: representar como ajuste/desconto/acréscimo no snapshot e em relatórios.
5. No salvamento, validar todos os campos, limite FREE e valores; persistir venda lógica, itens-snapshot, parcelas e dados associados numa transação única. Quantidade de itens não incrementa o contador de vendas.
6. Após sucesso, renderizar detalhes por item nas telas, compartilhamento e exportações. Cancelamento não grava venda nem produto parcialmente.

## 5. Modelo relacional proposto

Modelo ilustrativo, sujeito a revisão de nomes/tipos e plano de migração antes da implementação:

```text
CLIENTES
  id_cliente PK (preservado)
  nome NOT NULL (preservado)
  celular TEXT NULL (novo; decisão de normalização pendente)

PRODUTOS
  id_produto TEXT PK
  nome TEXT NOT NULL
  valor_unitario_centavos INTEGER NOT NULL
  ativo INTEGER NOT NULL DEFAULT 1
  criado_em / atualizado_em (opcional; confirmar necessidade)

VENDAS (existente, representa parcelas)
  id_venda PK; id_cliente; datas; valor_total_centavos;
  parcela_atual; parcelas; id_venda_pai

VENDAS_LOGICAS (nova; cabeçalho mínimo para o agregado)
  id_venda_pai PK (identidade lógica já usada no app)
  ajuste_centavos INTEGER NOT NULL DEFAULT 0

VENDA_ITENS (nova, snapshot por venda lógica)
  id_item TEXT PK
  id_venda_pai TEXT NOT NULL (identificador do agregado lógico existente)
  id_produto TEXT NULL (referência opcional; não usar para ler preço/nome histórico)
  nome_historico TEXT NOT NULL
  quantidade INTEGER NOT NULL CHECK(quantidade > 0)
  valor_unitario_centavos INTEGER NOT NULL
  subtotal_centavos INTEGER NOT NULL
  ordem INTEGER NOT NULL

VENDA_AJUSTES (nova, ou campos versionados no cabeçalho lógico)
  não necessária se ajuste_centavos ficar em VENDAS_LOGICAS
```

`id_venda_pai` atual agrupa linhas de parcela mas não é declarado como chave de uma tabela pai. A proposta adiciona `VENDAS_LOGICAS` com a identidade desse agregado e associa `VENDAS.id_venda_pai` e `VENDA_ITENS.id_venda_pai` a esse cabeçalho. Isso exige migrar todos os grupos antigos (venda avulsa usa fallback `id_venda`) antes de ativar FK. É alternativa de arquitetura a manter relações sem FK; deve ser decidida e testada antes da implementação. Não declarar FK que a estrutura atual não pode satisfazer.

FK de `VENDA_ITENS.id_produto` deve permitir nulo e usar `ON DELETE SET NULL` ou restringir remoção física; nunca apagar snapshots. `PRODUTOS` não referencia vendas retroativamente. Índices devem cobrir busca normalizada de produto, id lógico da venda, cliente e referências usadas na leitura. Política de cascade deve ser especificada em cada tabela e validada com fotos/pagamentos.

## 6. Regras financeiras

- Usar `Long`/INTEGER em centavos em domínio, armazenamento novo e testes. Quantidade é inteira positiva; multiplicação e soma precisam detectar overflow (`Math.multiplyExact`/`Math.addExact`).
- `subtotal = quantidade × preço_unitário_snapshot`; guardar preço unitário e subtotal para inspeção do histórico. Não recalcular passado com `PRODUTOS.valor_unitario_centavos`.
- `total_calculado = soma(subtotais)`; `total_final = total_calculado + ajuste_centavos`. Definir semântica/sinal do ajuste e limites antes de implementar.
- O total final da venda é distribuído nas parcelas pela regra de centavos existente (quociente e residual na última parcela), não cada subtotal diretamente. Cada parcela e pagamento conserva IDs/relação atual.
- Saldo, status e agregações atuais permanecem por parcela; total de venda é agrupado pelo ID lógico e uma venda composta continua contando uma vez no FREE.
- Decisões pendentes: permitir preço/quantidade zero; valor final zero; ajuste maior que subtotal; venda abaixo do que já foi pago durante edição; arredondamento de preço decimal informado; alterar itens após pagamento; apagar venda com pagamento; normalização de celular.

## 7. Migração SQLite

Schema observado: 3. Não modificar nesta fase. A implementação futura deve propor versão alvo (provavelmente 4 ou superior somente após análise), `onUpgrade` transacional e migração determinística. Criar tabelas/índices e coluna de celular sem reescrever IDs antigos. Vendas antigas devem continuar sem itens associados e manter sua descrição/valores; não sintetizar linhas de catálogo sem fonte confiável.

Se a estratégia exigir cabeçalho lógico, migrar cada agregado existente com `id_venda_pai` e cada venda avulsa com seu `id_venda`; preservar IDs, relações, sequência, datas, centavos, pagamentos e fotos. Antes/depois, reconciliar contagens e somas; tratar legado com nulos, dados órfãos e IDs atípicos. `PRAGMA foreign_keys` e constraints devem ser avaliados; habilitar FK sem limpar/diagnosticar órfãos pode bloquear atualização.

Plano obrigatório antes de código release: cópia sintética em schema 3; migração limpa 3→alvo; backup antigo restaurado na versão nova; backup novo validado/restaurado; reinício após falha simulada/rollback de transação; integridade SQLite; fixtures com venda única/parcelada/paga parcialmente/quitada, foto, cliente e dados legados. Testar atualização real somente por procedimento autorizado e ambiente/track apropriado, sem downgrade destrutivo.

## 8. Backup e restauração

Atualizar de forma coordenada `BackupManager.SCHEMA_VERSION`, `BackupValidator`, assinatura permitida do schema, fixtures e relatórios de compatibilidade. Distinguir `FORMAT_VERSION` (metadados do arquivo) de versão do banco. Backup novo deve conter catálogo, itens-snapshot, ajustes e celular; dados históricos e FULL_ACCESS não se misturam. Backups anteriores sem tabelas novas continuam aceitos e as tabelas podem ser criadas/migradas conforme política aprovada.

Validar o SQLite antes de substituir; restaurar mantendo atomicidade/recuperação existente. Preservar entitlement no aparelho, não restaurar licença a partir do arquivo. Cobrir arquivo truncado, schema desconhecido, IDs duplicados, relações inexistentes, arquivo antigo e falha entre staging e troca. Nunca testar restore destrutivo sobre dados reais.

## 9. Impactos de PDF, CSV e WhatsApp

- PDF de card, cliente e resumo: exibir itens-snapshot, quantidades, preço, subtotal, ajuste e total com legibilidade; formatos antigos continuam mostrando descrição histórica.
- CSV tradicional atual tem uma linha por parcela. Definir compatibilidade antes de adicionar linhas de item: opções são arquivo adicional de itens, colunas agregadas ou novo formato/versionamento. Não duplicar valor total da venda por item nem quebrar consumidores.
- CSV de previsão permanece por parcela/vencimento, sem repetir uma venda por item. Pode incluir resumo dos itens numa coluna ou exportação separada, após limite do formato.
- WhatsApp recebe texto editável iniciado pelo usuário, com resumo de itens/total e parcela/saldo; não enviar automaticamente nem incluir telefone sem confirmação/consentimento do usuário.
- Testes com acentos, delimitadores, aspas, linhas, moeda brasileira, várias parcelas e item manual.

## 10. FREE e Billing

FREE continua permitindo até 30 vendas lógicas e clientes ilimitados. O gate deve executar uma vez por tentativa de salvar a venda inteira; adicionar N itens não altera a contagem. FULL_ACCESS continua produto único `full_access`/`full-access`, preço do ProductDetails e sem assinatura. A Fase 07C não modifica biblioteca, fluxo, SKU, preço ou entitlement. Falha/indisponibilidade de Billing nunca apaga venda, itens, catálogo ou dados. Testar venda número 30/31 em base sintética isolada e entitlement local; Billing real é teste separado em canal Google Play adequado.

## 11. Testes futuros necessários

- Unitários: subtotal, quantidade inválida, limites/overflow, ajuste, rateio de centavos, snapshot e preço alterado depois da venda.
- Banco: CRUD catálogo, busca, arquivamento/exclusão segura, transação de venda com múltiplos itens, venda manual, relação com parcelas/pagamentos/fotos e migração schema 3.
- Backup: formato antigo/novo, validação, round-trip e falhas de substituição; fixture sintética apenas.
- UI: adicionar/remover itens, cadastro rápido reutilizado, teclado, rotação/recriação, acessibilidade, tema e telas estreitas.
- Regressão: relatórios, CSV/PDF, WhatsApp, edição, pagamentos parciais/quitação, FREE 30/31, fotos e venda antiga sem snapshot.
- Execução runtime em ambiente isolado; compilar AndroidTest não basta. Homologação do seletor/Excel e upgrade Play devem ter evidência separada.

## 12. Riscos e mitigação

| Risco | Mitigação proposta |
|---|---|
| Atualizar preço muda venda antiga | Snapshot imutável e testes após editar/arquivar produto |
| Duplicar contagem FREE por item/parcela | Gate e contador por ID lógico de venda |
| Perder IDs/pagamentos/fotos | Migração transacional com reconciliação pré/pós e fixtures |
| Backup antigo rejeitado ou restauração parcial | Compatibilidade explícita de formatos/schema e testes de round-trip/falha |
| Ajuste manual torna itens incompatíveis com total | Persistir ajuste explícito e mostrar no UI/PDF/CSV |
| FKs quebram legado | Inventariar órfãos e planejar cabeçalho/FKs antes de habilitar constraints |
| CSV/PDF duplicam totais | Definir granularidade parcela versus item e preservar compatibilidade |
| Excluir produto apaga histórico | Arquivar e manter snapshot; política de hard delete pendente |

## 13. Rollback

Rollback de código por worktree em commit/tag estável, commit corretivo ou `git revert` depois de publicação. Git não reverte migração, backup nem dados locais. Antes de release com schema novo, validar restauração e estratégia de compatibilidade; não prometer downgrade de banco. Atualização corretiva da Play exige versionCode superior ao efetivamente publicado, confirmado na Console. Sem reset/force push e sem exclusão de dados.

## 14. Dependências

Decisão sobre entidade/cabeçalho lógico e FKs; interface e acessibilidade; regras de dinheiro/ajuste; migração SQLite; atualização do backup/validador; atualização dos relatórios PDF/CSV/WhatsApp; teste de FREE/Billing; dados sintéticos e dispositivos/contas de teste autorizados. Implementação funcional só após aprovar decisões.

## 15. Decisões pendentes

1. Nome/tipo do celular: texto livre ou normalizado E.164; máscara e validação mínima.
2. Identidade e tabela de cabeçalho de venda lógica, necessária para FKs fortes de itens.
3. Sinal, limites, rótulo e apresentação de ajuste/desconto/acréscimo.
4. Regras para editar/excluir venda com pagamentos e preservar snapshots.
5. Exclusão física versus arquivamento de produto; se há confirmação especial quando referenciado.
6. Política de itens legados sem snapshot e apresentação em exportações.
7. Formato CSV compatível com consumidores atuais versus exportação de itens separada.
8. Versão SQLite alvo e política de migração/backup aprovada antes da implementação.

Não há decisão de estoque, cloud, assinatura, nova SKU, alteração de preço ou migração em produção nesta documentação.
