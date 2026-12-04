# Auditoria de preparação da V2.0

**Data:** 04/12/2026
**Branch/worktree:** `feature/v2.0-integracao` / `.worktrees/v2.0-integracao`
**Base:** `origin/master` em `abd45d7cbbd17a2fccc257acbc858c839495b912`
**Escopo:** preparação e auditoria estática. Nenhum código funcional, versão, build ou distribuição foi alterado.

## Origem e estado do Git

- `git fetch origin` executado em 04/12/2026; `origin/master` permaneceu em `abd45d7cbbd17a2fccc257acbc858c839495b912`.
- `feature/fase16-light-dark-mode` (`7db6fb3`) e `feature/fase17b-interface-clean` (`21e5f82`) são ancestrais de `origin/master`; não foram mesclados nem reaplicados.
- A nova worktree foi criada com `git worktree add -b feature/v2.0-integracao .worktrees/v2.0-integracao origin/master`.
- As demais worktrees foram inventariadas antes e depois. Nenhuma foi editada, removida ou limpa. A worktree principal continua em `fix/v12-seguranca-conformidade`, HEAD `628b9f4`, com alterações locais preexistentes preservadas.
- Após a preparação, os únicos arquivos modificados nesta worktree V2 são documentos desta auditoria e continuidade. Não houve commit ou push.

## Estado da V14 na Google Play

**Informação fornecida pelo proprietário neste pedido:** a V14 (`1.0.14`) está publicada em produção na Google Play e aprovada para produção. A Play Console não foi consultada nesta auditoria. Portanto, aprovação, faixa, artefato e estado atual da publicação permanecem relato do proprietário, sem verificação independente.

## Base Android observada

Em `app/build.gradle`, a Release declara `applicationId com.vendassimples.app`, `minSdk 24`, `targetSdk 36`, `versionCode 14` e `versionName 1.0.14`. A configuração atual lê a assinatura Release de `VENDAS_KEYSTORE_PROPERTIES` ou `~/keystore.properties`; a chave e o certificado não foram inspecionados. A identidade do pacote é compatível com atualização em princípio, mas a continuidade do certificado precisa ser conferida pelo responsável antes de gerar um artefato atualizável.

Não alterei os metadados. `2.0.0` é o destino de versão solicitado para planejamento, não o estado deste branch. O `versionCode` futuro precisa ser maior que o maior já aceito pela Play Console; `15` é apenas o próximo número sugerido pelo histórico local e depende de conferência na Console.

## Recursos já presentes na master

### Light/Dark

O tema `Theme.MaterialComponents.DayNight.NoActionBar` seleciona recursos de `values` ou `values-night`. Existem paletas semânticas para fundo, superfície, textos, botões, contornos, diálogos e estados de venda; os controles da Activity resolvem cores por recursos. Diálogos Material seguem o overlay DayNight. A paleta dos PDFs permanece fixa para preservar a apresentação dos documentos.

Relatórios da Fase 16 registram 46 testes unitários por variante, 38 instrumentados de backup e 19 testes de UI executados em quatro combinações de tema/fonte (76 execuções). A inspeção visual documentada foi parcial e concentrada no Galaxy S22 Android 16; o relatório declara fluxos completos de formulários, SAF, Billing real, paisagem e outros dispositivos não executados pelo Codex naquela fase. Consulte [FASE16_LIGHT_DARK_MODE](FASE16_LIGHT_DARK_MODE.md) e [FASE16C_HOMOLOGACAO_FINAL](FASE16C_HOMOLOGACAO_FINAL.md).

### Interface Clean

Em `MainActivity.kt`, Galeria e Abrir câmera ficam lado a lado; remover foto mantém rótulo e descrição acessível; os filtros Data e A receber não usam os ícones retirados. O relatório Fase 17B/17C/17D registra 20/20 testes instrumentados no S22 para a matriz `final-ui`. Intents reais de câmera/galeria e o fluxo manual de gravar venda com/sem foto não foram executados na evidência referenciada. Consulte [FASE17B_INTERFACE_CLEAN](FASE17B_INTERFACE_CLEAN.md).

## Auditoria de compatibilidade

| Área | Evidência estática na base `abd45d7` | Compatibilidade e risco a preservar |
|---|---|---|
| Identidade de instalação | Release mantém `com.vendassimples.app`; Debug usa sufixo `.fase16`. | Atualização depende de `applicationId` e certificado Release compatíveis. O sufixo Debug não valida atualização da instalação Play nem a configuração real de Billing. Conferir certificado sem exportar segredo. |
| SQLite | `LocalDatabase` usa `vendas_simples.db`, schema `DB_VERSION=3`, `SQLiteOpenHelper`; ids e relações de clientes, vendas/parcelas, pagamentos e fotos permanecem. O upgrade interno `<3` converte os campos legados `REAL` para centavos. | Para a V2 sem alteração de schema, preservar schema 3 e IDs. Qualquer campo novo requer incremento e migração transacional testada com fixtures sintéticas da própria aplicação. O código não foi alterado e a migração histórica não foi reaberta. |
| Backup/restauração | Backup exige `FULL_ACCESS`, checkpoint WAL, cópia temporária, validação de estrutura/linhas e `integrity_check`; restauração usa journal de rollback para banco e nome do negócio. Formato de metadados atual 2; o validador aceita formatos 1 e 2 com schema 3. Licença não é incluída. | Preservar compatibilidade dos formatos e a separação entre licença e dados. A aceitação é restrita ao schema 3; novo schema exige migrador explícito e testes de backup antigo/novo, interrupção e recuperação. SAF depende do provedor e de teste em runtime. |
| Fotos | Fotos são BLOBs em `FOTOS_VENDA`, ligadas por `id_venda_pai`; exclusão de parcela conserva fotos enquanto restar venda do grupo. Backup valida BLOB e grupo. | Preservar associação da compra parcelada e todas as imagens no upgrade/backup. Testes existentes usam fixtures sintéticas; câmera/galeria reais, permissões e cancelamentos seguem como lacuna de runtime documentada. |
| Pagamentos | Valores correntes usam centavos em `Long`/INTEGER e relacionam cada pagamento a `id_venda` da parcela. Correção total substitui pagamentos daquela parcela em transação; a soma alimenta saldo e relatórios. | Manter semântica de pagamentos parciais, correção, quitação, excesso permitido e agregações. Nenhuma alteração financeira está autorizada nesta etapa. Cobrir persistência após restart e relatórios por período em regressão V2. |
| Billing | `PlayBillingGateway` usa Billing 9.1.0, produto `full_access`, opção `full-access`, compra única; consulta `ProductDetails`, restaura compras no início e reconhece compras concluídas. Estado está isolado por `BillingEntitlementRepository`. | Não mudar produto, opção, tipo de compra, entitlement nem dados por indisponibilidade. Testes unitários de estado não comprovam compra/restauração real. A validação Play exige pacote e conta de teste corretos; Debug `.fase16` não basta. |
| Navegação/UI | `configurarRetorno` conecta seta e Back do Android à ação de retorno; lista, dashboard, detalhamentos e histórico de cliente definem destinos. | Fase 17 cobre só parte das rotas por teste. Recriação de Activity/process death, rotas financeiras encadeadas, teclado e cancelamentos precisam de matriz manual/sintética; não assumir preservação de rascunho/filtros após recriação. |

## R8 e DEX

No `app/build.gradle`, `release` declara apenas a assinatura. Não há `minifyEnabled`, `shrinkResources`, `proguardFiles` ou arquivo de regras ProGuard/R8 versionado. Assim, **R8 não está configurado para encolhimento/otimização Release nesta base**. A compilação DEX continua parte do build Android, mas não há evidência de DEX/artefato atual nem medição de métodos/tamanho nesta auditoria.

O `minSdk 24` é superior ao API 21, então ART oferece suporte nativo a multidex; não há `multiDexEnabled` nem dependência AndroidX multidex configurados. Isso não substitui conferir o número de referências de métodos do artefato final. A documentação oficial do Android descreve R8 habilitado na configuração Release de shrinking e suporte multidex nativo a partir do API 21 ([R8](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization), [multidex](https://developer.android.com/build/multidex)).

**Plano:** não ativar R8 nesta preparação. Se a V2 vier a habilitá-lo, fazer incremento separado: estabelecer baseline sem R8; ativar minificação/otimização e redução de recursos com regras mínimas; guardar `mapping.txt` junto ao artefato; comparar tamanho e contagem DEX; repetir testes de inicialização, Billing, SQLite, SAF, PDFs/CSV, fotos, navegação e testes instrumentados. O primeiro artefato otimizado exige validação própria antes de qualquer faixa Play.

## Testes existentes e lacunas

Os relatórios da Fase 17D registram 46/46 testes unitários por variante, compilação de AndroidTest, lint sem erros (com avisos documentados), 38/38 testes de backup em aparelho e 20/20 `final-ui` em aparelho. A Fase 16C documenta também 76 execuções de UI nas quatro combinações de tema/fonte. Esses resultados são históricos da mesma linha de código Android, não execução desta auditoria nem homologação da futura V2.

No código há testes de regras financeiras, limite FREE/FULL_ACCESS, identidade, CSV, preferências/journal de restauração, formato/transferência de backup, UI, fotos sintéticas, contraste e alguns destinos de navegação. Lacunas relevantes para esta atualização:

- Não há evidência aqui de instalação/upgrade do pacote Release assinado V14 para candidato V2 usando o fluxo Play.
- `MoneyRulesTest` cobre a conversão/cálculo, mas não foi localizado teste de runtime que construa uma base SQLite antiga e execute todo `LocalDatabase.onUpgrade` com IDs, pagamentos e fotos preservados.
- Não foram executados neste pedido AndroidTest, build, lint, AAB, teste Play Billing, SAF, câmera/galeria ou inspeção visual.
- A cobertura de navegação não demonstra todos os pares de origem/destino nem a recriação da Activity com rascunho aberto.
- Não há baseline R8, contagem de métodos, comparação de tamanho DEX ou teste de Release minificada.

## Matriz proposta de regressão V1.0.14 → V2.0.0

Executar em dados exclusivamente sintéticos e em instalação isolada com assinatura compatível. Não usar nem substituir a instalação/dados comerciais do proprietário.

| ID | Cenário | Aceite |
|---|---|---|
| V2-01 | Identidade do artefato | `applicationId` e certificado de upload compatíveis; `versionCode` acima do valor confirmado na Console; `versionName` 2.0.0; manifesto, target/min SDK e permissões revisados. |
| V2-02 | Atualização sobre V14 de teste | Atualizar sem desinstalar; manter clientes, vendas, parcelas, pagamentos, fotos, preferências, nome do negócio e direito `FULL_ACCESS`. Reabrir telas e conferir totais. |
| V2-03 | Abertura e migração SQLite | Confirmar schema 3 sem mudança quando aplicável. Se escopo futuro alterar schema: fixture sintética V14, migração/restart/interrupção, integridade, IDs/relacionamentos e rollback. |
| V2-04 | Pagamentos/valores | Venda de centavos, 3 parcelas com residual, pagamento parcial/múltiplo, quitação, correção e valor excedente permitido; conferir banco, saldo, card, histórico e relatório. |
| V2-05 | Relatórios/períodos | Recebimento em mês diferente da venda, troca de mês e mês vazio; conferir dashboard, detalhamento, resumo cliente, PDF e CSV com mesma população e totais. |
| V2-06 | Fotos | Sem foto, múltiplas fotos, seleção/câmera concluída, cancelada e permissão negada; remover primeira/última/única; preservar vínculo da venda pai após fechar/reabrir. |
| V2-07 | Backup | Criar pelo SAF e conferir BLOBs, parcelas, pagamentos e nome; cancelar destino/seleção; restaurar formato 1 e 2; arquivo corrompido/schema incompatível, pouco espaço, interrupção e rollback. Confirmar licença não vem do arquivo. |
| V2-08 | Licença e Billing | FREE até 30 vendas, bloquear criação 31 sem ocultar dados; FULL_ACCESS, produto/preço ausente, Billing offline, pendente, cancelada, recusada, já adquirida, reconhecimento e restauração Play. |
| V2-09 | Light/Dark e Interface Clean | Tema automático claro/escuro em telas, diálogos, menus e barras; filtros, botões de foto e estados; texto padrão/150–200%, largura estreita, paisagem, teclado e TalkBack/alvos. |
| V2-10 | Navegação | Menu→vendas→detalhe; dashboard→métrica→origem; resumo cliente→histórico→venda; seta e Back Android; cancelar diálogo/formulário e confirmar descarte. Verificar estados após retorno. |
| V2-11 | Exportação/compartilhamento | PDF com identidade/fotos e múltiplas páginas; CSV pt-BR, Unicode, delimitadores e decimais; compartilhar/cancelar sem expor dados indevidos ou alterar banco. |
| V2-12 | Release/otimização | Unit, AndroidTest runtime, lint, build/AAB; validar assinatura, hash, manifesto e `mapping.txt` se R8 for habilitado; repetir smoke tests no pacote final. |

Os cenários V2-01/V2-02 e V2-08 precisam de evidência em conta/faixa de teste da Google Play antes de considerar a atualização compatível com distribuição. O estado da Console continua não verificado nesta tarefa.

## Execução e próximos passos

- Auditoria: **concluída por leitura estática** na base `abd45d7`.
- Testes/build/lint/AAB/Play Console/aparelho: **NÃO EXECUTADOS** nesta tarefa.
- A V14 em produção: **RELATADA PELO PROPRIETÁRIO**, não conferida diretamente na Console.
- Aguardar as solicitações de melhorias do proprietário. Depois, refinar o escopo, classificar mudanças que afetam schema/Billing/fluxos e só então implementar na branch isolada.
- Não alterar versão, gerar release de produção, fazer merge, commit, push ou publicar durante esta preparação.
