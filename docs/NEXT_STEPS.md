## V2.0 — Fase 10 / gates finais (28/12/2026)

**Fases 09/10:** proprietário relata atualização V1.0.14→V2.0.0, retenção de `full_access`, novas vendas, backup e restauração de backup antigo em um dispositivo. Evidência manual limitada; ver [Fase 09](FASE09_HOMOLOGACAO_REAL_V2.md). AAB SHA-256 rechecado e ZIP lido sem CRC; inspeção heurística não encontrou padrões-alvo de segredo. Runtime instrumentado não executado: não havia AVD/JDK acessível e `adb` falhou por permissão ao criar `\\.android`.

**Próximos gates:**

1. Em ambiente Windows autorizado com JDK e AVD descartável, executar AndroidTest de migração/regressão e a regra FREE 30/31; salvar logs/XML e identidade do AVD.
2. Na Play Console, confirmar Play App Signing e fingerprints, code 15 no teste interno, V1.0.14 em produção, países, Data Safety, política e aviso de desofuscação; testar Billing em conta de licença de teste (compra, cancelamento, pendência, reconhecimento e restore pós-reinstalação).
3. Revisar merged manifest/AAB e completar scanner de segurança; revisar Android Vitals e materiais da loja.
4. Após todos os gates, decidir explicitamente GO/NO-GO e responsável; se GO, usar plano gradual 10%→25%→50%→100% em [Fase 10](FASE10_CHECKLIST_PRE_PRODUCAO_V2.md). Consultar produção no percurso Play Console → Vendas Simples → Test and release → Production.

O checklist detalhado está em [Fase 10 — pré-produção](FASE10_CHECKLIST_PRE_PRODUCAO_V2.md). **NO-GO para produção** até fechar bloqueadores com evidência datada. Não gerar novo AAB sem necessidade e não promover a versão por inferência.

## V2.0 — Fases 07D/07E (status atualizado em 15/12/2026)

- [x] Matriz dos seis alvos Gradle: logs locais confirmam sucesso, com unitários 64/64 em Debug e Release.
- [x] APK Debug atual conferido em package, versão, assinatura, tamanho e SHA-256; detalhes em ARTIFACT_REGISTRY_V2.md.
- [x] Homologação manual 07D/07E no Galaxy S22 relatada pelo proprietário, inclusive atualização sem desinstalação e 13 fluxos aprovados.
- [ ] Executar AndroidTests em runtime; compilação AndroidTest concluída não equivale à sua execução.
- [ ] Validar migração/restauração compatível com V1.0.14, incluindo dados, fotos, pagamentos, backups, relatórios e exportações.
- [ ] Manter a assinatura Debug `.v2preview` estável e conferir package/certificado antes de qualquer atualização futura.
- [ ] Não fazer commit, push, merge, tag ou publicação sem instrução/autorização específica posterior.

### Revalidação do gate de compatibilidade — 15/12/2026

1. Rodar a matriz dos seis alvos no diff atual com Gradle 8.11.1 e AGP 8.9.1 acessíveis, incluindo o novo teste sintético schema 3→6.
2. Executar a suíte AndroidTest em AVD descartável. Não usar o Galaxy S22 com dados existentes: o runner UI abre o target app e altera preferências temporariamente.
3. Validar backup legado e comparar relatórios/exportações com fixture sintética V1.0.14; conferir IDs, parcelas, pagamentos, fotos e origem inalterada.
4. Resolver/documentar o risco de relações do schema 6 sem constraints SQLite `FOREIGN KEY`.
5. Manter NO-GO até evidência dos itens acima; Billing/Play real e atualização oficial in-place são validações separadas.

Registro desta tentativa: [Gate V1.0.14 → V2.0](GATE_COMPATIBILIDADE_V1.0.14_V2.md).

## Fase 07E — pendências registradas em 14/12/2026 (históricas; status reavaliado abaixo)

- [ ] Para crash de Nova Venda, causa foi confirmada por stack trace fornecido: `EmptyList.clear` no `SuggestionArrayAdapter`. Executar os AndroidTests novos em Windows com cache Gradle acessível, produzir APK atualizado e repetir a homologação no Galaxy S22 antes de declarar corrigido.
- [ ] Validar o menu Clientes: relatório somente com vendas, Cadastro de Clientes com todos os registros, pesquisas, edição sem mudar histórico, associação por ID na Nova Venda e retorno pela seta/Voltar Android.

1. Executar `scripts/validar-fase07d.ps1` em Windows com JDK/cache Gradle acessíveis; a tentativa desta sessão foi bloqueada por acesso negado a `gradle-8.11.1-bin.zip.lck`.
2. Corrigir qualquer falha de build/teste e executar matriz completa Debug/Release, AndroidTest compile, lint e APK Debug novo; conferir manifesto, SHA-256 e assinatura antes de instalar.
3. Completar teste UI de autocomplete/quantidade; executar fixtures de backup schema 3/4/5 e validar migração a partir de cópia sintética identificada como V1.0.14/schema3.
4. Homologar no Galaxy S22 com fixture sintética: busca/ID, seleção livre, quantidade, desconto, fotos históricas, parcelas e pagamentos. Preservar app/dados instalados.
5. Revisar impactos de exportação e edição de compra parcelada; os itens são somente leitura no editor de parcela e estrutura dos CSVs permanece inalterada.
6. Manter assinatura Debug `.v2preview` estável; comparar package/certificado com instalação alvo antes de atualizar. Nenhum commit, push ou tag foi feito.
## Fase 07B — checklist prático Galaxy S22

**Data de preparação:** 08/12/2026. **Versão-alvo:** APK Debug V2 Preview; confirmar package `com.vendassimples.app.v2preview`. Use exclusivamente clientes, vendas, fotos e arquivos sintéticos. Não usar nem limpar dados de `com.vendassimples.app` ou AleJoias.

O estado **NÃO EXECUTADO** abaixo era o estado inicial do roteiro, registrado antes do retorno do proprietário. Em 12/12/2026, o proprietário informou a conclusão de 19 cenários manuais no Galaxy S22 (17 aprovados inicialmente e os dois restantes aprovados depois). Esse conjunto informado não é idêntico aos 18 itens deste roteiro; veja a tabela de correspondência em [relatório Fase 07A/07B](FASE07A_DASHBOARD_FINANCEIRO_SIMPLIFICADO_V2.md). Não converter cenários sem correspondência em aprovados.

| # | Cenário | Checagem prática / resultado esperado | Estado inicial | Dependência/observação |
|---:|---|---|---|---|
| 1 | Cadastro e edição de clientes | Criar cliente sintético, editar campos e confirmar persistência e histórico vinculado. | APROVADO — relato do proprietário, cenários 1–2 | Preview; dados sintéticos. |
| 2 | Nova venda à vista | Criar venda quitada e conferir valor, cliente, data e saldos. | APROVADO — relato do proprietário, cenário 3 | Preview; dados sintéticos. |
| 3 | Nova venda parcelada | Criar parcelas cuja soma corresponda ao total; conferir vencimentos e saldo. | APROVADO — relato do proprietário, cenário 4 | Preview; dados sintéticos. |
| 4 | Pagamento parcial | Registrar valor menor que saldo; pago aumenta e saldo cai pelo mesmo valor. | APROVADO — relato do proprietário, cenários 6–7 | Conferir cards/detalhamento. |
| 5 | Quitação de parcela | Pagar saldo restante; parcela fica quitada e não gera saldo em aberto. | APROVADO — relato do proprietário, cenário 8 | Conferir antes/depois. |
| 6 | Edição de venda | Alterar dados/valor em fixture sintética; validar parcelas, pagamentos e agregados sem duplicidade. | NÃO EXECUTADO neste roteiro | Sem correspondência direta entre os 19 cenários informados e edição de venda. |
| 7 | Exclusão de venda | Excluir fixture sintética e verificar confirmação, relações e totais; sem órfãos. | NÃO EXECUTADO neste roteiro | Sem correspondência direta; somente ambiente isolado descartável. |
| 8 | Histórico do cliente | Abrir cliente com vendas sintéticas e reconciliar itens, pagamentos e saldo. | APROVADO — relato do proprietário, cenário 5 | Preview. |
| 9 | Fotos: galeria e câmera | Anexar foto sintética por galeria e câmera; reabrir venda e verificar vínculo. | APROVADO — relato do proprietário, cenários 16–18 | Relato inclui inclusão pela galeria/câmera, visualização e persistência após reabrir. |
| 10 | Exportação CSV tradicional | Exportar período e conferir cabeçalho, linhas, acentos e valores frente ao fluxo tradicional. | APROVADO — relato do proprietário, cenário 11 | SAF e arquivo sintético. |
| 11 | Exportação CSV da previsão | Exportar competência e conferir parcelas por vencimento, saldos/status e aviso de retrato. | APROVADO — relato do proprietário, cenário 12 | Relato inclui abertura no Excel; detalhes técnicos não foram anexados. |
| 12 | Abrir CSV no Excel | Abrir ambos os CSVs; verificar separador, acentos, colunas e centavos. | PARCIALMENTE CORRESPONDENTE — cenário 12 | Proprietário relata abrir a previsão CSV no Excel; abertura do CSV tradicional no Excel não foi afirmada separadamente. |
| 13 | Exportação PDF e SAF | Gerar PDF, escolher destino SAF, abrir arquivo e conferir conteúdo/totais. | APROVADO — relato do proprietário, cenário 13 | Resultado conforme o escopo informado; sem evidência técnica anexada. |
| 14 | Backup e restauração | Criar backup sintético, restaurar em instalação/base descartável e comparar vendas, parcelas, pagamentos e fotos. | NÃO EXECUTADO neste roteiro | Sem correspondência direta; ambiente isolado obrigatório. |
| 15 | Persistência após reiniciar | Fechar/reabrir app ou reiniciar aparelho; conferir cadastros, vendas, pagamentos e competência. | APROVADO — relato do proprietário, cenário 15 | Relato também cita fotos. |
| 16 | Limite FREE de 30 vendas | Em fixture sintética FREE isolada, criar 30 e confirmar leitura/histórico/pagamentos disponíveis. | NÃO EXECUTADO neste roteiro | Sem correspondência direta nos 19 cenários informados. |
| 17 | Bloqueio da 31ª venda | Tentar 31ª no mesmo estado; criação bloqueada e dados existentes permanecem acessíveis/intactos. | NÃO EXECUTADO neste roteiro | Sem correspondência direta nos 19 cenários informados. |
| 18 | Compartilhamento WhatsApp | Iniciar compartilhamento de cobrança/resumo e conferir texto; parar antes de enviar. | APROVADO — relato do proprietário, cenário 14 | O relato confirma compartilhamento; não afirma se o envio foi interrompido antes de enviar. |

### AndroidTests instrumentados — avaliação segura

`compileDebugAndroidTestKotlin` da Fase 07A passou, mas runtime está **NÃO EXECUTADO**. Para avaliar: usar emulador ou aparelho/usuário Android isolado com o APK `.v2preview`, dados sintéticos e runner explicitamente selecionado. Antes, confirmar package instalado e destino de teste; não executar comandos de limpeza, desinstalação ou reset. Pular testes que limpem banco, assumam instalação vazia ou substituam dados enquanto o runner não estiver em ambiente descartável. Registrar separadamente compilação e runtime.

### Dependência Google Play

Compra/restauração real de `FULL_ACCESS`, preço do `ProductDetails`, estados de Billing e validação de compra oficial exigem pacote assinado/distribuído em faixa apropriada da Google Play e conta tester/produto configurados. O package `.v2preview` não comprova Billing oficial. Manter esses testes **NÃO EXECUTADO** até ambiente autorizado; não tocar no Billing nesta fase.

**Reconciliação:** os 19 cenários do proprietário foram relatados como aprovados, sem falhas ou pendências naquele roteiro manual. Os itens 6, 7, 14, 16 e 17 do roteiro de 18 itens não têm correspondência direta e permanecem não executados; o item 12 tem correspondência parcial. Isso não contradiz o resultado 19/19, pois os dois conjuntos de cenários são distintos. AndroidTest runtime, backup/restauração destrutivos, limite FREE 30/31, upgrade oficial e Billing real continuam pendentes.

# Próximas ações

## Fase 08 — Etapa F, 28/12/2026

Candidata AAB local `15 / 2.0.0` gerada e validada. Antes do upload de teste interno:

1. Confirmar diretamente na Play Console que versionCode 15 está livre, qual é o maior code e os dados/estado da faixa interna; registrar data e evidência.
2. Obter autorização operacional explícita antes de qualquer upload. O AAB atual usa a upload key; não instala diretamente como APK Play.
3. Depois de upload autorizado para teste interno, obter os APK(s) gerados/assinados pela Play e só então planejar AVD descartável para update V14→V2 sem desinstalação/limpeza.
4. Executar migração, dados sintéticos, fotos, pagamentos, relatórios/exportações, backup/restauração e Billing conforme gates específicos. Manter produção **NO-GO** até homologação integral.

## Fase 08 — Etapa E, 28/12/2026

Os artefatos V14 foram encontrados; hashes de `14.apk`/`14.aab` conferem, APK completo passou integridade e validação estática de assinatura.

1. Confirmar na Play Console, com evidência datada, Play App Signing, fingerprints de app-signing e upload, e maior versionCode. O APK disponível usa `89:43…`; não tem linhagem válida.
2. Identificar/preparar em etapa autorizada candidata para `com.vendassimples.app`, code maior que 14 e assinatura idêntica ou linhagem com `INSTALLED_DATA`. Não usar o APK arquivado como baseline nem preview `.v2preview`.
3. Depois de autorização específica, usar AVD descartável, baseline sintético, atualização sem uninstall/clear e comparação de dados/schema/fotos/pagamentos/saídas/backup. Billing/Play é gate separado.
4. Manter **NO-GO** até cada gate ter evidência aprovada. Esta etapa não executou instalação ou atualização.

## V2.0 — Fase 07D, foto do catálogo

1. Executar a matriz 07D no Windows com o cache Gradle acessível; confirmar unitários Debug/Release, compile AndroidTest, lint Debug/Release e assembleDebug.
2. Validar APK Debug, assinatura/package/hash conforme script 07D, sem instalar automaticamente.
3. Homologar no Galaxy S22 Galeria/câmera, adicionar/substituir/remover, persistência após reinício, miniatura, botões Editar/Arquivar, migração e backup/restore com dados sintéticos.
4. Não iniciar sugestões na Nova Venda (Fase 07E) antes de fechar as decisões restantes da arquitetura 07C.

## V2.0 — após arquitetura 07C

1. Revisar e decidir os oito pontos pendentes em [arquitetura 07C](FASE07C_ARQUITETURA_PRODUTOS_V2.md), especialmente cabeçalho lógico/FKs, ajuste financeiro, edição pós-pagamento e compatibilidade CSV.
2. Aprovar critérios de aceite e modelo SQLite alvo antes de implementar 07D. Preparar migração e validação sintética de backup/restore sem tocar em dados reais.
3. Implementar apenas após decisões; executar unitários, testes de banco, compile AndroidTest, cenário runtime isolado e regressão de exportações/limite FREE conforme a matriz documentada.
4. Não preparar Release até validar upgrade do pacote oficial e Billing real em canal adequado. O relato manual 07B não cobre AndroidTest runtime, backup/restore destrutivo, FREE 30/31, upgrade nem Billing.

## Checkpoint e política Git V2

Checkpoint concluído em 14/12/2026: commit `d3bb2243d808fce136ae1a1a3f9fc95cad05b111` publicado em `origin/feature/v2.0-integracao`; tag anotada `v2.0-checkpoint-pre-produtos` (objeto `2853ea70dcdc807b91349c69d9ab29ceebe8fce0`) aponta para esse commit e foi confirmada no GitHub. A arquitetura 07C está no commit documental separado `641602f469599ede79fafe27a01f6c4f3e04fa23`, sem tag funcional. APK/AAB permanecem fora do Git; consultar [inventário](ARTIFACT_REGISTRY_V2.md) para hashes e proveniência.

## V2.0 — Fase 07A

1. Homologar o APK Fase 07A no Galaxy S22 em Light/Dark e fonte ampliada; validar cards, seletor persistido, pagamentos e detalhamento. A compilação instrumentada não comprova runtime.
2. Completar homologações SAF/Excel, upgrade V1.0.14 → V2.0.0 e Billing oficial antes de avaliar Release. Matriz e APK Debug Fase 07A já foram validados; ver relatório da fase.

| Prioridade | Ação | Dependência | Critério de conclusão |
|---|---|---|---|
| V2-1 | Homologar “Exportar previsão CSV” no seletor de documentos e Excel pt-BR em aparelho. | Dispositivo autorizado conectado; teste sintético e leitura no Excel. | Aviso, dez colunas, caracteres, centavos e linhas de parcela conferidos; modo claro/escuro e tela estreita sem obstrução. |
| V2-2 | Executar regressão sintética em dispositivo autorizado para fluxos V2 e regressão de dados. | Dispositivo conectado e autorização para instalar/rodar runner; confirmar estado do pacote antes. | CRUD, parcelas/pagamentos, histórico, câmera/galeria, PDF/CSV, WhatsApp, backup/restore, preferências, temas, restart e navegação registrados com evidência. |
| V2-3 | Executar matriz de atualização V1.0.14 → V2.0.0 no pacote oficial. | Faixa Play apropriada, código futuro disponível, assinatura confirmada e autorização operacional. | Banco, IDs, fotos, pagamentos, preferências, FREE/FULL_ACCESS e falhas verificados sem perda. |
| V2-4 | Validar Billing real do pacote oficial em faixa Play. | Configuração/produto e conta tester na Google Play; autorização separada. | Compra única, estados pendentes/cancelados/recusados/indisponíveis e restauração comprovados no pacote oficial. |
| V2-5 | Reavaliar avisos lint com potencial impacto em backup, imagem e desenho. | Revisão pontual dos locais `DataExtractionRules`, `UsableSpace`, `ExifInterface`, `DrawAllocation`. | Risco classificado e decisão documentada, sem suppressões/refatoração ampla automática. |
| 1 | Concluir avaliação jurídica da apresentação da identificação do fornecedor e do endereço físico nos Termos, considerando o Decreto nº 7.962/2013. | Orientação jurídica. | Forma de apresentação revisada antes da publicação; nenhum endereço duplicado na documentação interna. |
| 2 | Considerar concluída a conferência do texto do fornecedor contra os dados fornecidos pelo proprietário; não alterar a Play Console. | Confirmações do proprietário nesta sessão. | Dados correspondentes na minuta, sem cópia do endereço para outros arquivos. |
| 3 | Fazer preview visual desktop/mobile e claro/escuro e revisar acessibilidade básica. | Navegador disponível. | Capturas/resultado registrados nesta worktree. |
| 4 | Revisar diff final na worktree isolada da V2 e preservar alterações preexistentes. | Checks finais das Fases 05/06 registrados; pendências de regressão listadas nos relatórios. | `git diff --check` limpo; arquivos tocados e limites da evidência registrados nos relatórios. |
| 5 | Integrar e publicar pelo GitHub Pages. | Autorização final explícita do usuário para commit/push/publicação e resolução das pendências legais. | Workflow publicado e rota HTTPS `/terms/` verificada. |
| 6 | Cadastrar a URL na seção correta da Play Console. | Página pública verificada e autorização/acesso do responsável. | URL salva e confirmação registrada. |
| 7 | Confirmar diretamente o estado atual da rodada de testes fechados. | Acesso à Play Console. | Evidência datada registrada, separada do relato anterior. |
| 8 | Homologar no dispositivo os fluxos de navegação e projeção financeira da Fase 04. | Galaxy S22/emulador autorizado conectado. | Retorno Menu/Clientes/Histórico, seleção futura, valores e atualização após pagamentos conferidos com dados sintéticos. |
| 9 | Confirmar diretamente na Play Console o versionCode disponível, track/estado da V14 e continuidade do certificado antes de preparar artefato atualizável. | Acesso/evidência do responsável e arquivo local de assinatura. | Código livre e certificado compatível documentados sem expor credenciais. |
| 10 | Após a homologação relatada parcialmente na Fase 05, consolidar feedback adicional do proprietário e definir os próximos requisitos da V2.0. | Homologação SAF/Excel e completar validações técnicas das Fases 05/06. | Escopo futuro priorizado; não preparar Release antes da conclusão das pendências documentadas. |
| 11 | Conectar o Galaxy S22, verificar pacote `.v2preview` e seguir instalação inicial segura; executar e devolver o checklist manual da Fase 02. | Conexão ADB e autorização explícita do proprietário para instalar. | Checklist preenchido; não substituir instalação existente sem apresentar estado e obter autorização. |
| 12 | Com dispositivo autorizado, conferir o estado de `.v2preview`, instalar conforme autorização vigente e executar AndroidTests Fases 03 e 04. | Dispositivo conectado; se a prévia já existir, autorização adicional antes de atualizar. | Navegação, projeção, reinício e demais cenários afetados aprovados em runtime, sem tocar no pacote oficial. |

A migração histórica é declarada concluída e homologada pelo proprietário; não reabrir essa atividade sem solicitação ou evidência nova de defeito.

## Próxima validação da Fase 04 V2

Com dispositivo/emulador autorizado conectado, conferir (a) layout de Nova Venda, teclado, Galeria, câmera, Cancelar e Salvar ([espaçamento das fotos](FASE04_ESPACAMENTO_FOTOS_NOVA_VENDA.md)); (b) retorno Menu → Clientes → Menu e Menu → Clientes → Histórico → Clientes → Menu; (c) meses futuros, valores por vencimento, pagamento parcial/quitado e retomada da seleção após reiniciar. Usar dados sintéticos e confirmar o estado do pacote `.v2preview` antes da instalação. O ADB não listou dispositivo em 07/12/2026; não houve instalação. O proprietário relatou aprovação de parte desses fluxos e valores na Fase 05; ver [relatório](FASE05_REGRESSAO_PRE_RELEASE_V2.md). O restante segue pendente. Consulte também o [relatório de navegação e projeção](FASE04_NAVEGACAO_PROJECAO_FINANCEIRA_V2.md).

## Fase 07E — Nova Venda: revisão de interface e cálculo (14/12/2026)

1. Executar unitários Debug/Release, compilação AndroidTest, lint Debug/Release e `assembleDebug` pelo script Windows autorizado. A tentativa local foi bloqueada por `AccessDeniedException` em `gradle-8.11.1-bin.zip.lck`.
2. Conferir o AndroidTest `testQuantityControlsFitNarrowRowsAndKeepActionsAccessible`, a abertura/cancelamento da tela e o caso unitário dos subtotais R$ 99,00; corrigir qualquer falha antes de gerar artefato.
3. Após build atual, verificar assinatura/package e homologar no Galaxy S22: controles de quantidade, produtos repetidos/diferentes, desconto inválido, parcelas, venda livre manual e restauração do valor manual ao remover os itens.
4. Manter pendentes a validação da migração/restauração realista V1.0.14 e a aprovação final 07E. Não fazer commit/push/tag nem instalar sem autorização já prevista no pedido.

## Fase 07E — desconto percentual e UI de clientes (14/12/2026)

1. Executar testes unitários Debug/Release, compilação AndroidTest, lint Debug/Release e assembleDebug no código atual; o relato do proprietário de que a rodada anterior passou não substitui estes checks.
2. Validar arredondamento HALF_UP, conversão R$↔%, 0/100%, invalidez e valor persistido em centavos; conferir que o modo percentual não aparece nem muda descontos em vendas históricas.
3. Homologar no APK recém-gerado lixeira azul, quantidade/remover, Cadastro de Clientes com/sem celular, pesquisa e edição mantendo ID; confirmar rota de relatório financeiro.
4. Usar Galaxy S22 com atualização compatível e dados sintéticos, sem limpar/uninstalar ou sobrescrever dados. Sem commit/push/tag/publicação até nova instrução.

- Reexecutar `:app:testDebugUnitTest --tests com.example.controlevendas.ProductCatalogRulesTest` depois de restabelecer distribuição/cache Gradle utilizável: o Wrapper falha no `.zip.lck`; Gradle direto isolado não tem AGP offline; cache do usuário não inicializa `native-platform.dll`. A correção de formatação e novos testes de frações de centavo/múltiplos produtos aguardam execução.
## Próximo passo após a homologação 07D/07E (15/12/2026)

Este registro atualiza e supersede as pendências 07D/07E anteriores datadas de 14/12. A implementação e a matriz dos seis alvos estão concluídas na worktree local; o proprietário relata homologação manual dos fluxos listados em FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md. Isso não cria uma versão oficial nem autoriza release.

**Próxima atividade recomendada — fechamento de compatibilidade V1.0.14→V2.0 e gate pré-release.** Não há numeração posterior confirmada no roadmap; não atribuir um novo número de fase por inferência.

Escopo e critérios de aceite propostos com base nas pendências 07E já registradas:

1. Executar AndroidTests em runtime num ambiente controlado e registrar aparelho/API, relatório e falhas; compilação instrumentada não satisfaz este critério.
2. Atualizar uma cópia/fixture documentada da V1.0.14 até schema 6. Comparar contagens, IDs e totais de clientes, vendas, parcelas e pagamentos; confirmar fotos/configurações e leituras de histórico sem reescrita.
3. Restaurar cópias de backup legadas suportadas, verificar dados/fotos e metadados, e confirmar que o arquivo de origem permanece intacto e que a licença não é transportada pelo backup.
4. Conferir relatórios, CSV, PDF, pagamentos parciais e fotos depois da migração; validar que itens múltiplos permanecem uma venda lógica para o limite FREE.
5. Para eventual artefato seguinte, conferir previamente package e certificado Debug da instalação-alvo; não desinstalar nem limpar dados como método de atualização.
6. Fechar pendências de Billing/Play em fluxo separado e com pacote oficial/testes Play apropriados antes de qualquer decisão de produção.

### Preparação de AndroidTest e integridade (15/12/2026)

O SDK contém `adb`, `emulator.exe`, imagem API 35 e, na rechecagem da Fase 08, `avdmanager`/`sdkmanager`; não há AVD registrado. O ADB falhou anteriormente antes de enumerar dispositivos. Usar o [runbook de AndroidTest isolado](ANDROIDTEST_ISOLAMENTO_INTEGRIDADE_V2.md), filtrar somente métodos seguros de `BackupInstrumentedTests` e não usar `final-ui`, Galaxy S22 ou package oficial. Inspeção de schema 6 não identificou FK nativa; recomendação atual é preservar schema 6 e demonstrar invariantes em transações/validador, planejando schema 7 separadamente se necessário. NO-GO até execução e gates pós-migração.

### Fase 08 — Etapa B preparada; aguarda execução/gates (15/12/2026)

Etapa B autorizada e preparada: fixture schema 3→6 com comparação integral pré/pós e scripts de pré-checagem, testes isolados allowlisted e comparação de snapshots. Parser dos scripts passou no PowerShell 5.1/7 e comparator passou casos sintéticos. A compilação AndroidTest foi bloqueada antes de Gradle pelo lock em `<GRADLE_USER_HOME>`; nenhum AndroidTest runtime/instalação ocorreu. Para a atualização real, obter o APK/APK set original V1.0.14 com certificado comparável ao app signing da Play e candidata V2 para o mesmo package, versionCode >14 e certificado compatível. Os APKs locais atuais são previews `.v2preview` code14. Confirmar AVD descartável/serial. A obtenção de APK V2 assinado pela Play pode exigir distribuição interna, que precisa de autorização externa separada. Etapa C aguarda autorização própria; NO-GO.

Usar exclusivamente fixtures sintéticas ou cópias protegidas fora do repositório; nenhum banco comercial ou fotografia real deve ser incorporado ao Git. A homologação manual de 15/12 permanece atribuída ao proprietário. Não fazer commit/push/tag/publicação sem nova instrução.

### Fase 08 — Etapa D concluída; atualização real continua bloqueada (15/12/2026)

A auditoria local encontrou AAB V14 histórico não enviado à Play e APKs Debug, mas não encontrou APK original distribuído verificável nem Release candidata V2. Obter manualmente na Play Console o APK universal/device APK da V14, fingerprints públicos de app signing e upload, e versionCode máximo; confirmar se Play App Signing está ativo. Depois, criar AVD descartável e só então preparar, com autorização separada, distribuição interna e upgrade in-place. Seguir [relatório Fase 08D](FASE08D_AUDITORIA_APKS_ASSINATURAS.md). Manter NO-GO; não usar Debug ou AAB local como prova de atualização.
