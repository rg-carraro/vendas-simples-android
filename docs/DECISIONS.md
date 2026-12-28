# Registro de decisões e declarações

Registro resumido para continuidade. Regras detalhadas permanecem em [`DECISOES.md`](DECISOES.md), [`MONETIZACAO.md`](MONETIZACAO.md) e relatórios referenciados.

| Data | Decisão ou declaração | Estado/impacto | Fonte |
|---|---|---|---|
| 29/09/2026 | Produto independente Vendas Simples, offline-first; AleJoias somente referência de leitura. | Vigente; não importar identidade, credenciais ou dados reais. | `DECISOES.md`, `REFERENCIA.md` |
| 07/10/2026 | FREE até 30 vendas, clientes ilimitados; `FULL_ACCESS` como compra única, sem assinatura, preço consultado no Google Play. | Vigente; falha de licença não pode apagar dados. | `DECISOES.md`, `MONETIZACAO.md` |
| 11–15/10/2026 | Personalização local; backup FULL_ACCESS; política de privacidade pública e offline. | Implementação registrada nos relatórios V11/Fase 2; comportamento deve ser conferido na base escolhida. | `RELEASE_V11.md`, `SEGURANCA_PRIVACIDADE.md` |
| 19/10/2026 | V13 integrada na master pela PR #4, merge `5593215`. Proprietário relatou envio Alpha “Em análise”. | Merge confirmado; estado Play é relato histórico, não aprovação comprovada. | `FASE13_SOBRE_APLICATIVO.md`, `HISTORICO_VERSOES.md` |
| 19/10/2026 | Decisões funcionais da V14: acesso à política via Sobre e identidade nos PDFs. | Merge V14 confirmado em `dfb87e6`; detalhes/validação no dossiê Fase 14. | `FASE14_FUNCIONAL_PDF_PRIVACIDADE.md`, `FASE14_CONSOLIDACAO_CONHECIMENTO.md` |
| 06/11/2026 | Proprietário declara V14 `14 / 1.0.14` em testes fechados; migração histórica concluída/homologada e uso comercial. | Relato do proprietário; Play Console não consultada. Preservar a migração e não inferir acesso à produção. | Solicitação do proprietário de 06/11/2026 |
| 06/11/2026 | Preparar Termos como minuta, sem modificar Android nem publicar. O e-mail `vendassimples.app@gmail.com` foi inicialmente marcado para confirmação. | O status de confirmação foi atualizado pela solicitação posterior do proprietário nesta mesma data. | Solicitação do proprietário de 06/11/2026 |
| 06/11/2026 | Proprietário confirmou Rodrigo Geraldi Carraro, desenvolvedor independente pessoa física, sem CNPJ, e `vendassimples.app@gmail.com` como contato público oficial. | Confirmado pelo proprietário; identificar o responsável nos Termos e manter o contato consistente na Política de Privacidade. Não registrar CPF em históricos nem criar dados empresariais. Endereço físico depende de avaliação legal e confirmação, sem presumir endereço residencial. O endereço histórico `rgcarraro@gmail.com` não substitui o contato oficial. | Instrução anexada pelo proprietário em 06/11/2026 e correção neste turno |
| 06/11/2026 | Proprietário autorizou a divulgação pública do CPF, mantendo o número fora dos históricos. | Campo de CPF preparado na minuta; o valor exato não constou no conteúdo recebido nesta sessão. Não publicar até preencher e verificar o campo e avaliar as exigências de endereço físico. | Solicitação do proprietário de 06/11/2026 |

| 06/11/2026 | Fechamento dos dados do fornecedor | O proprietário confirmou os dados oficiais e autorizou a inclusão do endereço e do CPF nos Termos. Foram inseridos somente na página pública pretendida; não replicar os valores em documentação. A revisão jurídica do endereço segue pendente; sem commit, push ou publicação. | Solicitação do proprietário de 06/11/2026 e auditoria local |

| 04/12/2026 | Proprietário informa que V14 (`1.0.14`) está aprovada e publicada em produção na Google Play. | Declaração do proprietário; Play Console não consultada. Registrar como relato e não como verificação independente. | Pedido de preparação segura V2.0, 04/12/2026; [auditoria V2](AUDITORIA_PREPARACAO_V2_2026-12-04.md) |

Registre novas decisões com data conhecida, fonte, escopo, consequência e link ao documento detalhado. Preserve o histórico anterior ao substituir uma decisão.
## V2.0 — decisão Fase 07D (14/12/2026)

O proprietário decidiu nesta sessão que preço zero é inválido. O pedido 07D define catálogo sem estoque com arquivamento lógico e cadastro de cliente usando tabela/IDs existentes, celular opcional e normalização que não impõe região. A implementação local usa schema 4 e deixa múltiplos itens em Nova Venda para 07E. SQL e compatibilidade de backup estão no [relatório](FASE07D_CADASTRO_PRODUTOS_CLIENTES_V2.md); testes ainda não executados.

## V2.0 — decisão de implementação Fase 07E (14/12/2026)

Fonte: pedido explícito do proprietário para implementar a Fase 07E e complemento de quantidade. Schema/backup alvo 6 acrescenta cabeçalho `VENDAS_LOGICAS` ligado ao agrupador existente `id_venda_pai` e linhas `VENDA_ITENS` com referência de produto opcional e snapshot de nome, preço, quantidade, subtotal e foto. Migrações 3/4/5→6 somente criam tabelas/índices; registros legados não recebem itens artificiais. Desconto inicial é um valor fixo em centavos, limitado à soma dos itens. Seleção repetida do mesmo produto aumenta quantidade. A criação persiste venda lógica, itens, parcelas e fotos em transação; FREE segue contando grupos existentes. O editor atual de card edita uma parcela individual, portanto itens de uma compra ficam visíveis e somente leitura nesse fluxo; total/parcelamento protegidos. Sem mudança no formato externo 2, Billing, entitlement, assinatura ou publicação. Justificativa e limites no [relatório 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md). Matriz e testes ainda não executados.

## Homologação 07E — modos de desconto e cadastro (14/12/2026)

Regra aprovada pelo pedido do proprietário: R$ é padrão; percentual 0–100; percentual sobre o bruto com `BigDecimal` e `HALF_UP`; conversão procura manter o desconto efetivo, sem armazenar o tipo percentual. Somente `desconto_centavos` segue persistido. Tipos e registros históricos não mudam. Lixeira azul e novo arranjo de cartões/pesquisa mantêm ações/IDs/navegação.
