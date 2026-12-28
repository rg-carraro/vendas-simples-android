# Decisões e questões abertas

## V2.0 — foto opcional no catálogo (14/12/2026)

Fotos de produtos são opcionais e ficam como BLOB comprimido na tabela SQLite `FOTOS_PRODUTO`, ligada ao ID do produto. A decisão evita persistir URI que dependa de permissão externa e permite que o backup SQLite existente inclua a foto. A tabela é separada de `FOTOS_VENDA`; mudanças de catálogo não alteram fotos de vendas. Schema 5 valida/restaura schema 3 e 4 por migração na cópia temporária. Evidência: implementação incremental e testes instrumentados adicionados na Fase 07D; resultado de execução ainda pendente.

Registro inicial: 29/09/2026. “Proposto” não significa aprovado nem implementado.

## V2.0 — escopo Produtos e homologação 07B (12/12/2026)

- **Requisito do proprietário:** catálogo local sem estoque, venda com múltiplos itens (catálogo ou manual), quantidade, subtotais, ajuste manual do total, cadastro rápido de cliente e preservação do snapshot financeiro. Uma venda com vários itens conta uma vez no limite FREE. Registro e proposta técnica em [arquitetura 07C](FASE07C_ARQUITETURA_PRODUTOS_V2.md); não houve implementação ou migração.
- **Relato do proprietário:** homologação manual 07B 19/19 no Galaxy S22, primeiro 17 aprovados + 2 pendentes e depois 2 aprovados. Classificar como relato, sem logs/capturas individuais. Roteiro anterior tem 18 itens; itens sem correspondência direta seguem não comprovados por esse conjunto. Ver reconciliação na [Fase 07A/07B](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md).
- **Proposta, não decisão aprovada:** snapshot imutável por item, arquivamento de produto referenciado, dinheiro em centavos, migração versionada e atualização coordenada de backup/validador. Cabeçalho lógico/FKs, sinal do ajuste, edição após pagamento, exclusão e CSV compatível continuam pendentes de decisão antes da 07D.

## Confirmado pelo pedido atual

| ID | Decisão |
| --- | --- |
| D-01 | Trabalhar em `vendas-simples-android` |
| D-02 | Criar produto independente chamado Vendas Simples |
| D-03 | Usar `alejoiasvendasapp`, branch comercial, como referência |
| D-04 | Criar documentação, AGENTS.md, skills e estruturar MVP antes de desenvolver |
| D-05 | Não alterar o repositório original AleJoias |
| D-06 | Produto offline-first e independente, sem marca, credenciais, endpoints, banco real ou Google Planilhas do AleJoias |
| D-07 | Modelo comercial FREE + Licença Completa (`FULL_ACCESS`); FREE permite até 30 vendas; clientes não têm limite |
| D-08 | Ao atingir 30 vendas, preservar leitura, histórico, saldo, relatórios e pagamentos existentes; a 31ª venda solicita desbloqueio |
| D-09 | Licença Completa (`FULL_ACCESS`) é compra única sem assinatura ou mensalidade, com preço exibido exclusivamente do Google Play (revisão de 07/10/2026) |
| D-10 | A compra da Licença Completa deve ser restaurável pelo Google Play; Billing isolado da UI por abstração de domínio |
| D-11 | MVP pode usar contador gratuito local, documentando que reinstalação poderá reiniciar o trial sem backend |
| D-12 | Não criar conta/backend apenas para antifraude no MVP |
| D-13 | Valores monetários novos usam centavos em `Long` ou tipo decimal seguro; nunca `Float`/`Double` |
| D-14 | Mudanças de schema exigem migração testada; falha de licença nunca apaga dados |

## Propostas derivadas da referência

| ID | Proposta | Motivo |
| --- | --- | --- |
| P-01 | Operação individual local, sem conta ou backend | É o modelo existente na comercial |
| P-02 | Preservar vendas, parcelas, pagamentos, fotos e saídas | Reaproveitar fluxos já presentes, sujeitos a validação |
| P-03 | Identidade azul/cinza e navegação da comercial | Continuidade da referência sem vínculo com joalheria |
| P-04 | Derivação seletiva com SQLiteOpenHelper inicialmente | Evitar reescrita simultânea de persistência e produto |

## Questões abertas

| ID | Decisão necessária | Quando resolver |
| --- | --- | --- |
| Q-01 | Público inicial e concordância com o escopo proposto | Antes de priorizar implementação |
| Q-02 | Manter applicationId comercial e compatibilidade com instalações anteriores ou criar outro | Antes do primeiro APK |
| Q-03 | Arredondamento, calendário de parcelas e pagamentos excedentes | Antes de implementar/alterar regras financeiras |
| Q-04 | Escopo de edição/exclusão e conservação do histórico | Antes de implementar esses fluxos |
| Q-05 | “Recebido no mês” por venda ou pagamento; necessidade de fluxo de caixa | Antes de validar relatórios |
| Q-06 | Incluir restauração no MVP ou em incremento posterior | Antes de ampliar distribuição |
| Q-07 | Alertas apenas com app ativo ou também em segundo plano | Antes de prometer notificações |
| Q-08 | Política de backup Android, privacidade e recuperação | Antes de distribuição |
| Q-09 | Canal, suporte, direitos de recursos reaproveitados e configuração final do Google Play | Antes de lançamento; sem autorização de gastos/publicação |
| Q-10 | Conteúdo adicional da conversa vinculada | Quando disponibilizado; reconciliar sem inventar decisões |

Atualize este registro quando houver decisão do usuário ou constatação técnica. Registre data, origem da decisão e documentos afetados. Não transforme uma hipótese em requisito apenas por repetição no backlog.

## Revisão de 07/10/2026

Solicitação do usuário: implementar melhorias de navegação, Nova Venda e preço dinâmico no aplicativo existente. A fase de desenvolvimento está autorizada. O preço anterior deixa de ser requisito; o teste comercial pretendido será configurado manualmente no Play Console. Preservar `full_access`, opção `full-access`, FREE 30 e direitos já adquiridos. Não autoriza commit, push ou publicação.

## Revisão de 10/10/2026 — V10 beta da Store

O usuário identifica esta versão como V10 do teste beta da Store e autoriza
revisar documentação/skills e publicar todas as alterações pendentes no GitHub
com a label `v10-beta-store`. Nesta revisão não alterar código. A autorização
não inclui upload ou mudança no Play Console. O histórico Alpha é preservado;
a identificação beta vem do usuário, sem verificação do Console.
Ver [marco V10](MARCO_V10_BETA_STORE.md).

## Revisão de 11/10/2026 — versão 11

Pedido anexado pelo usuário autoriza implementar personalização, padronização da apresentação de datas, ajuste de fotos, testes, commits locais e geração de AAB release assinado. Versão requerida: 11 / 1.0.11, applicationId `com.vendassimples.app`. Não autoriza push, merge ou upload no Play Console.

Nome do negócio é preferência local independente do SQLite, sem migração; configuração inicial opcional oferecida uma vez, edição em Configurações, fallback genérico. O nome é aplicado em mensagens e nos PDFs existentes. Datas persistidas permanecem ISO; conversão ocorre nas fronteiras de apresentação e entrada. Limite de 120 caracteres protege o layout; PDF quebra o nome por largura real. Remover foto recebe 16 dp de margem acima. Regras financeiras, Billing 9.1.0, FREE 30 e FULL_ACCESS preservados. Ver [relatório](RELEASE_V11.md).

## Complemento da V11 — backup do nome do negócio

Solicitação do usuário: incluir/restaurar o nome no backup completo FULL_ACCESS existente, mantendo personalização gratuita, versão 11 / 1.0.11 e compatibilidade com backups antigos. Confirmado formato 2 dos metadados do mesmo SQLite, leitura do formato 1, schema financeiro 3 preservado. Nome ausente/vazio/nulo no backup não substitui nome atual. Restauração valida a cópia exata e coordena banco/preferência por journal privado de recuperação; nenhum dado da licença Google Play é exportado ou restaurado. Sem push ou publicação. Resultados e limites em [RELEASE_V11.md](RELEASE_V11.md).

## Revisão de 15/10/2026 — URL oficial da política

O usuário confirmou na Play Console a URL https://rg-carraro.github.io/vendas-simples-android/privacy/ e determinou seu uso na Fase 2, mantendo consulta gratuita ao texto local inclusive offline. A implementação já utiliza esse endereço. Consulta HTTPS respondeu 200, mas o texto público de 02/10/2026 difere da revisão local de 15/10/2026 preparada após a auditoria. A confirmação não autoriza commit, push ou publicação; atualizar a página pública permanece pendente. Evidências e diferenças no [relatório da Fase 2](FASE2_SEGURANCA_CONFORMIDADE.md).

## Decisão de 19/10/2026 — contato público na V13

Pedido V13 do proprietário confirma a grafia pública `RGCarraro` e autoriza usar `rgcarraro@gmail.com` como canal de contato do desenvolvedor. A tela Sobre tem uma única ação de contato por e-mail, abre rascunho editável com nome/versão e não envia automaticamente anexos ou dados comerciais. O acesso à política local/offline e ao endereço HTTPS existente foi reutilizado. A implementação V13 foi integrada à master pela PR #4, merge `5593215`. Em 19/10/2026 o proprietário relatou envio 6 na faixa fechada Alpha “Em análise”, com cerca de oito dias restantes; registro é RELATADO PELO PROPRIETÁRIO, não aprovação nem publicação. Ver [histórico V0–V13](HISTORICO_COMPLETO_V0_V13.md) e [pendências](PENDENCIAS_ATUAIS.md).

## Consolidação de produto e manutenção — 19/10/2026

O produto é simples, offline-first, sem login obrigatório, backend próprio ou sincronização automática. A manutenção prioriza dados, segurança, compatibilidade e estabilidade; feedback e novas funcionalidades são avaliados pontualmente, sem compromisso de lançamentos contínuos. O produto é Vendas Simples, desenvolvedor RGCarraro e contato `rgcarraro@gmail.com`, pelo canal “Falar com o desenvolvedor”. Não há nova decisão de distribuição ou mudança comercial nesta consolidação. O valor R$ 19,90 é informado como preço comercial atual pelo proprietário, mas o aplicativo obtém o preço apresentado de ProductDetails do Google Play; não codificar valor fixo.

Regras vigentes: FREE até 30 vendas, clientes ilimitados e exportação CSV gratuita; FULL_ACCESS por compra única no produto `full_access`, sem assinatura; restauração do entitlement Play é separada de restaurar backup. Direitos já adquiridos não podem ser apagados por erro de rede/licença. Decisões históricas anteriores permanecem registradas. Ver [MONETIZACAO](MONETIZACAO.md), [base reutilizável](BASE_REUTILIZAVEL_NOVOS_APPS.md) e [manutenção](MANUTENCAO_POS_LANCAMENTO.md).

## Decisões funcionais aprovadas para V14 — 19/10/2026

As duas decisões abaixo foram aprovadas pelo proprietário e estão **V14 FUNCIONAL — PLANEJADA, NÃO IMPLEMENTADA**. Este registro não altera a V13, seus artefatos ou sua distribuição Alpha.

| ID | Decisão aprovada | Escopo e preservação |
|---|---|---|
| D-15 | Remover o item “Política de Privacidade” do menu de três pontos e manter o acesso dentro de “Sobre o aplicativo”. | Preservar a leitura local/offline, o link oficial e todas as demais opções do menu. |
| D-16 | Aplicar padrão de identidade a todos os PDFs existentes. | Nome personalizado do negócio em destaque; ícone oficial Vendas Simples somente na primeira página de cada PDF; não repetir nas páginas seguintes. Preservar títulos, valores, fotografias, totais, paginação e o fallback atual quando não houver nome personalizado. Antes de implementar, inventariar todos os geradores de PDF e seus testes. |

O detalhamento e as dependências estão em [Roadmap](ROADMAP_PRODUTO.md), [Pendências atuais](PENDENCIAS_ATUAIS.md) e no [relatório complementar da Fase 14](FASE14_CONSOLIDACAO_CONHECIMENTO.md). A classificação na data de aprovação era planejada/não implementada; o estado posterior da branch funcional consta abaixo.

## Implementação V14 em validação — 19/10/2026

Na branch isolada `feature/v14-pdf-identidade-privacidade`, a implementação local removeu o atalho duplicado da política no menu e manteve o acesso em Sobre; os três pontos de exportação PDF identificados convergem para um gerador paginado, que recebeu ícone oficial, nome/fallback e identificação sutil apenas na primeira página. Os testes e builds desta branch estão em validação; não é integração na master nem distribuição. Ver [relatório funcional da Fase 14](FASE14_FUNCIONAL_PDF_PRIVACIDADE.md).

## Requisitos aprovados para V2 — Fase 04 (07/12/2026)

Pedido anexado do proprietário autoriza corrigir o retorno de Clientes para o Menu Principal, preservar Histórico → Clientes, oferecer os meses seguintes e calcular projeção por `data_vencimento`, distinguindo vendas (`data_venda`) e pagamentos (`data_pagamento`). Vendas realizadas, vencimentos, pagos acumulados e saldo pendente devem permanecer semanticamente distintos. Implementação local na `feature/v2.0-integracao`; schema SQLite 3, Billing, backup, IDs e versionamento Release preservados. Aguardando homologação do proprietário antes de preparar Release V2.0. Fórmulas e evidências em [relatório Fase 04](FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md).

## Registro da Fase 05 — 07/12/2026

O proprietário relatou homologação manual no Galaxy S22 para rotas Clientes/Histórico, seleção de meses futuros e projeções março/2027 R$ 158,34 e abril/2027 R$ 125,00. O registro é exclusivamente **RELATADO PELO PROPRIETÁRIO** e não cobre os demais fluxos nem instrumentação runtime. A auditoria constatou que a projeção mensal usa vencimentos/pagamentos reais, enquanto “Exportar CSV Deste Mês” permanece coorte por `data_venda`; não houve mudança do CSV. Fica **pendente decisão de escopo** sobre oferecer exportação mensal de vencimentos/pagamentos, sem reclassificar ou sobrescrever a decisão histórica do total pago acumulado. Até resolver CSV e executar runtime/upgrade/Billing oficial, a recomendação é NO-GO para preparar Release. Ver [Fase 05](FASE05_REGRESSAO_PRE_RELEASE_V2.md).

## Requisito implementado — Fase 06 (07/12/2026)

O proprietário solicitou exportação distinta “Exportar previsão CSV”, filtrada pelas parcelas com `data_vencimento` no mês financeiro selecionado, com valor/pago/saldo/status por parcela e indicação de retrato, preservando o CSV histórico. A implementação usa SAF e `FinancialProjection`; CSV anterior, schema 3, pagamentos, PDF, Billing e regras comerciais ficam preservados. Testes sintéticos comparam totais à projeção. Homologação em aparelho/Excel permanece pendente. Ver [relatório Fase 06](FASE06_EXPORTACAO_PROJECAO_CSV_V2.md).

## Requisito aprovado — Fase 07A (08/12/2026)

O pedido do proprietário define três indicadores iniciais do Financeiro: vendido por `data_venda` na competência; saldo a receber de parcelas por `data_vencimento` nessa competência, abatendo pagamentos; e saldo aberto global de todas as parcelas. Cálculos permanecem em centavos, cada parcela conta uma vez, saldo projetado negativo é limitado a zero e o seletor mantém competência persistida. Indicadores, gráficos, projeções, pagamentos recebidos, relatórios, PDF e CSVs existentes ficam na seção expansível “Detalhamento financeiro”. Schema, dados, Billing e Release não devem ser alterados. Implementação local pendente da matriz e homologação; evidência em [Fase 07A](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md).

## Ajuste de homologação — separar Histórico e Cadastro de Clientes (14/12/2026)

Decisão solicitada pelo proprietário: a entrada Clientes do menu abre novamente o relatório/histórico financeiro; o botão “Cadastro de Clientes” abre a listagem/CRUD de cadastros, inclusive os sem vendas. O relatório deve omitir clientes sem vendas, manter vendas antigas sem ID agrupadas pelo nome histórico, e manter clientes novos vinculados por ID. Edição preserva o ID, recusa nome que duplicaria outro cadastro e não altera vendas, parcelas, pagamentos ou valores históricos. Sem alteração de schema. Implementação local e testes pendentes de execução descritos em [relatório 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md).
## V2.0 — decisão Fase 07D (14/12/2026)

O proprietário decidiu nesta sessão que preço zero é inválido. O pedido 07D define catálogo sem estoque com arquivamento lógico e cadastro de cliente usando tabela/IDs existentes, celular opcional e normalização que não impõe região. A implementação local usa schema 4 e deixa múltiplos itens em Nova Venda para 07E. SQL e compatibilidade de backup estão no [relatório](FASE07D_CADASTRO_PRODUTOS_CLIENTES_V2.md); testes ainda não executados.

## V2.0 — implementação 07E (14/12/2026)

O pedido explícito para implementar Nova Venda define seleção de cliente por ID, somente produtos ativos nas sugestões, quantidade inteira positiva (inicial 1), seleção repetida como incremento, centavos inteiros, desconto fixo limitado ao subtotal, e snapshots imutáveis de nome/preço/foto. Implementação local adiciona `VENDAS_LOGICAS` e `VENDA_ITENS`, schema 6; migração 3/4/5→6 preserva tabelas antigas e não inventa itens. Compra em várias parcelas continua uma venda para o limite FREE. O editor de parcela preserva os itens como somente leitura. Resultado e validação pendente em [relatório 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md).

## Fase 07E — desconto em R$ ou percentual (14/12/2026)

O pedido de homologação mantém R$ como padrão e acrescenta percentual somente à Nova Venda com itens. O valor persistido continua sendo `desconto_centavos`; não se adiciona tipo percentual ao banco nem se reinterpretam vendas históricas. Percentual deve estar em 0–100 e o valor monetário em 0–bruto. A conversão entre modos recalcula o desconto efetivo; quando R$→% não cabe em duas casas percentuais, o texto ganha precisão progressivamente até 20 casas, usando HALF_UP em centavos, para preservar o mesmo valor sempre que possível. A conversão de %→R$ materializa o valor arredondado em centavos. Requisito e cobertura: [relatório 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md).

## Ajustes visuais de homologação 07E (14/12/2026)

A lixeira na Nova Venda usa a cor primária azul, sem alteração de ações/quantidade. Cadastro de Clientes organiza nome e celular do próprio banco, botão Editar compacto à direita e linha de pesquisa com botão Buscar de largura definida; relatório financeiro e navegação existentes permanecem.
