# Fase 07E — requisitos para sugestões e itens na Nova Venda

**Data:** 14/12/2026
**Branch/worktree:** `feature/v2.0-integracao` / `.worktrees/v2.0-integracao`
**Base observada:** `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`
**Estado do documento:** requisitos e critérios de aceite preservados. A implementação local começou depois da criação deste plano; situação atual consta em [relatório de implementação 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md).

## Objetivo

Integrar os cadastros offline de clientes e produtos ao formulário Nova Venda por sugestões enquanto o usuário digita. Selecionar cadastro existente deve manter seu ID; produto selecionado deve preencher preço atual e gerar um retrato imutável do item na venda. Preservar descrição livre e preparar várias linhas de item por venda lógica.

## Situação atual observada

- `NovaVendaRequest` recebe nome do cliente como texto, descrição livre, data, total em centavos e parcelas; não recebe ID de cliente nem itens.
- `MainActivity` apresenta campos livres de cliente, valor total, parcelas, data e descrição.
- `LocalDatabase.novaVenda` resolve/insere cliente por nome normalizado, cria uma linha por parcela com o mesmo `id_venda_pai` e associa fotos ao grupo. O contador FREE conta grupos lógicos, não parcelas.
- Schema atual da Fase 07D é 4. `CLIENTES` tem `celular`; `PRODUTOS` tem ID, nome, preço em centavos e `ativo`. Busca de catálogo existente pode incluir arquivados por padrão; sugestões de nova venda devem filtrar apenas `ativo=1`.
- VendaRelatorio, relatórios e exportações atuais são centrados na descrição e nas linhas de parcela. Venda antiga não deve ganhar itens artificiais nem ser recalculada a partir do catálogo.

## Requisitos funcionais

### Cliente

1. Consultar cadastros locais ao digitar e atualizar sugestões sem rede.
2. Pesquisar sem diferenciar maiúsculas/minúsculas; preservar a normalização atual de nomes e a opção de digitar um cliente sem selecionar sugestão.
3. Exibir correspondências identificáveis e associar a seleção ao `id_cliente` real.
4. Selecionar um cliente já cadastrado não deve criar outro registro. Ao editar o texto após uma seleção, invalidar a seleção anterior para não salvar um ID que não corresponda ao nome exibido.
5. Manter cadastro e fluxo atual de clientes; entradas livres continuam resolvidas pela regra existente de reutilização por nome, evitando novos duplicados.

### Produto e item de venda

1. Pesquisar localmente por nome enquanto digita e sugerir somente produtos ativos.
2. Mostrar nome e preço atual em centavos formatado para o usuário; selecionar por `id_produto` e preencher o preço da linha.
3. Revalidar o produto/estado ativo no salvamento. Se foi arquivado durante o formulário, não criar vínculo novo silenciosamente.
4. Ao salvar, copiar nome e preço unitário para campos históricos do item e guardar quantidade, subtotal e ordem. Leituras históricas usam esse snapshot; editar ou arquivar produto não modifica vendas anteriores.
5. Permitir item digitado livremente sem referência ao catálogo, além da descrição livre da venda, até decisão de produto que consolide os dois conceitos.
6. Permitir vários itens na mesma venda, adicionando/removendo linhas antes de salvar, com quantidade inteira positiva, subtotal e total calculados em centavos. Detectar overflow; não usar `Float`/`Double` para dinheiro.
7. A venda lógica, seus itens, parcelas e fotos devem ser gravados atomicamente. Cancelar o formulário não persiste rascunhos ou cadastros parciais.
8. Atualização de preço no catálogo nunca recalcula snapshot, parcelas, pagamentos, relatórios históricos ou saldo já persistidos.

## Compatibilidade e limites de produto

- Preservar venda com descrição livre e os fluxos existentes de venda, edição, parcelas, pagamentos, fotos, histórico, relatórios, CSV, PDF e compartilhamento.
- Linhas históricas sem itens continuam válidas e são apresentadas pelos dados que já possuem; não gerar itens fictícios na migração.
- Preservar IDs existentes e vínculo `id_venda_pai`; várias parcelas e vários itens continuam sendo uma venda lógica.
- FREE mantém limite de 30 vendas lógicas. O gate ocorre uma vez por salvar venda, independentemente da quantidade de itens. Clientes continuam sem limite conhecido.
- Billing 9.1.0, produto `full_access`, preço consultado no Google Play e `FULL_ACCESS` não mudam. Entitlement nunca é derivado de item, backup ou catálogo.
- Operação de clientes/produtos/vendas continua 100% offline.
- Sem estoque, sincronização, novas APIs, conta, SKU ou alteração de produção.

## Plano técnico para a implementação futura

1. Resolver as decisões de modelo pendentes da Fase 07C antes de editar schema: entidade/cabeçalho da venda lógica e integridade de itens; uso de `id_venda_pai` atual; semântica do total calculado versus ajuste; regras de editar/excluir depois de pagamentos; formato dos relatórios/CSV e política de exclusão de produto referenciado.
2. Desenhar `VENDA_ITENS` associado de forma estável à venda lógica, com `id_produto` opcional, `nome_historico`, `quantidade`, `valor_unitario_centavos`, `subtotal_centavos` e `ordem`. O ID do catálogo serve apenas para referência; não deve ser a origem do texto/preço histórico. Aprovar se `VENDAS_LOGICAS` é necessário para chave e relações fortes, pois o schema atual não possui entidade pai explícita.
3. Definir migração a partir do schema atual 4 para a próxima versão SQLite aprovada. Fazer upgrade transacional, sem regravar IDs/valores antigos nem criar item sintético para venda legada. Preservar relações com parcelas, pagamentos e fotos e conferir contagens/somas antes/depois.
4. Atualizar em conjunto `LocalDatabase`, modelos/repositórios, `BackupManager`, `BackupValidator`, testes e relatórios. Testar backup schema 3 legado, schema 4 atual e schema alvo; distinguir versão de schema de `FORMAT_VERSION` e não incrementar o formato externo sem mudança incompatível que o justifique.
5. Implementar sugestões de clientes/produtos no formulário, com estado explícito de seleção por ID. Manter o caminho de texto livre e não reaproveitar preço do catálogo para reescrever uma venda já existente.
6. Salvar cabeçalho/itens/parcelas/fotos numa transação. Ajustar apresentação para exibir snapshots quando houver itens e usar descrição antiga quando não houver.
7. Revisar impactos nos cards, histórico de cliente, tela Financeiro, PDF, CSV tradicional, CSV da previsão e WhatsApp. Não repetir valor total por linha de item em exportação por parcela; qualquer novo layout CSV exige decisão de compatibilidade antes da implementação.
8. Validar com banco e arquivos inteiramente sintéticos; executar unitários Debug/Release, AndroidTest compilado e runtime isolado, lint, assemble e matriz de backup. Homologar busca, seleção, reinício e regressões em tela/dispositivo autorizados. Compilação instrumentada não equivale a runtime.

## Plano de testes e critérios de aceite

| Área | Caso | Aceite observável |
|---|---|---|
| Busca cliente | Digitar prefixo/parte do nome e variar caixa | Sugestões locais correspondem sem depender de rede; texto sem resultado segue editável. |
| ID cliente | Selecionar cadastro, salvar e consultar venda | `id_cliente` persistido é o selecionado; não surge cliente duplicado. Editar o texto invalida ID selecionado. |
| Busca produto | Busca parcial/case-insensitive, produto ativo e arquivado | Ativo aparece; arquivado não é sugerido nem selecionável para item novo. |
| ID e preço | Selecionar produto | ID de referência correto; preço da linha preenchido em centavos e formatado sem perda de centavos. |
| Snapshot | Criar venda e depois editar/arquivar produto | Item salvo mantém nome/preço/subtotal originais e não é recalculado. |
| Quantidade e vários itens | Incluir/remover linhas, quantidade inválida e overflow | Subtotais/totais exatos em centavos; inválido/overflow não persiste venda parcial. |
| Texto livre | Criar venda sem produto selecionado, com descrição manual | Fluxo sem catálogo permanece disponível e compatível com dados anteriores. |
| Parcelas/pagamentos/fotos | Salvar venda com itens parcelada, receber parcial, reiniciar | Uma venda lógica; IDs, rateio, pagamentos, fotos e snapshots permanecem relacionados. |
| Persistência | Fechar/reabrir app e abrir histórico | Cliente selecionado, itens-snapshot, total e parcelas persistem. |
| Migração | Fixture schema 4 com venda avulsa/parcelada e schema 3 de backup | Upgrade ao alvo preserva IDs, clientes, valores, pagamentos, fotos; venda antiga continua sem itens e legível. |
| Backup inválido/novo | Arquivo truncado, schema desconhecido, round-trip de backup novo | Rejeição não substitui base; backup válido restaura catálogo e snapshots sem alterar entitlement. |
| Relatórios | Financeiro, histórico, PDF/CSV e WhatsApp | Totais seguem por venda/parcela sem duplicação por item; legado usa descrição existente. |
| FREE/Billing | 30ª/31ª venda lógica e estado FULL_ACCESS sintético | Uma venda de muitos itens conta uma vez; limite e Billing permanecem inalterados. |
| Offline/UI | Busca sem conectividade, teclado, fonte ampliada, tema, cancelamento | Sugestões funcionam offline, sem sobreposição ou persistência parcial. |

## Dependências e decisões registradas para implementação

As políticas técnicas decididas para o primeiro incremento local estão no relatório 07E: cabeçalho por venda lógica associado a `id_venda_pai`, itens imutáveis por snapshot, desconto em valor fixo de centavos, parcelas existentes preservadas e migração sem itens artificiais. Permanecem pendentes a execução da matriz automatizada, o teste de atualização com cópia confirmada da V1.0.14 e a homologação no Galaxy S22.

## Estado

Documento de requisitos criado em 14/12/2026 a pedido do proprietário. O pedido posterior autorizou a implementação local 07E, sem distribuição. Consulte o relatório para arquivos e validação.

## Atualização de estado — 15/12/2026

A matriz Gradle e a homologação manual reportada posteriormente estão registradas no relatório [implementação 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md) e nos históricos. Os seis alvos passaram nos logs locais e o proprietário relata 13 fluxos manuais aprovados no Galaxy S22. AndroidTest runtime e validação formal de migração/restauração V1.0.14 continuam pendentes; este documento permanece como requisitos e critérios de aceite, não como afirmação de conclusão para produção.
