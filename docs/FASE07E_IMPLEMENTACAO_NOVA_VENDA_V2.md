# Fase 07E — Nova Venda com clientes e produtos

**Data:** 14/12/2026
**Branch/worktree:** `feature/v2.0-integracao` / `.worktrees/v2.0-integracao`
**Base observada no início:** `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`
**Estado:** implementação local em revisão; ainda sem build/teste executado nesta sessão. Não aprovada para distribuição.

## Correção de compilação Kotlin (14/12/2026)

O proprietário relatou três erros `convertResultToString overrides nothing` em `MainActivity.kt`. A causa no código era declarar esse override dentro de subclasses anônimas de `ArrayAdapter`; a API o define em `android.widget.Filter`. Foi criado `SuggestionArrayAdapter`, que substitui `getFilter()` por um Filter tipado, implementa `convertResultToString` nesse Filter e filtra por nome usando `ProductCatalogRules.matches`. Os objetos originais continuam no adaptador; as views da lista também mantêm a instância por `tag`, e o clique lê dela o ID real do cliente/produto. Sugestões continuam parciais, sem distinção de caixa/acentos; produtos arquivados são removidos antes de montar o adaptador. Fonte da API: [Android `Filter`](https://developer.android.com/reference/android/widget/Filter) e [Android `ArrayAdapter`](https://developer.android.com/reference/android/widget/ArrayAdapter).

Tentativa de `:app:compileDebugKotlin --offline` com JBR 21 e `GRADLE_USER_HOME=<GRADLE_USER_HOME>` não alcançou o compilador: o Wrapper recebeu `AccessDeniedException` ao abrir `gradle-8.11.1-bin.zip.lck`. Portanto a correção está no código, mas não há confirmação de compilação nesta sessão.

## Ajuste de homologação — menu Clientes (14/12/2026)

O botão principal **Clientes** volta a abrir o relatório/histórico por cliente. A lista financeira é derivada das vendas: cada venda com `id_cliente` é agrupada pelo ID e usa o nome/celular atual do cadastro para identificação; vendas antigas sem ID permanecem agrupadas pelo nome histórico, sem alterar seus snapshots financeiros. Cadastro sem vendas não cria linha financeira fictícia. O botão **Cadastro de Clientes**, acima da pesquisa do relatório, leva à tela separada de gerenciamento, que lista todos os cadastros, permite pesquisa, criação e edição de nome/celular e retorna ao relatório pela ação Voltar. A atualização de cadastro mantém o mesmo ID via `salvarCliente(..., idCliente)`; não houve mudança de schema nem de persistência financeira.

Testes instrumentados foram atualizados para verificar cliente sem vendas apenas no cadastro e retorno ao relatório. Navegação, busca em ambas telas, edição via diálogo e associação ponta a ponta no formulário Nova Venda ainda dependem de execução da suíte AndroidTest. O código existente mantém a seleção pelo `id_cliente`; o teste de Filter já verifica preservação do objeto/ID da sugestão. Gradle permanece sem execução nesta sessão devido ao bloqueio do Wrapper/cache descrito acima.

## Incidente de abertura de Nova Venda — investigação (14/12/2026)

O proprietário relata que o APK 07E fecha ao tocar em Nova Venda no Galaxy S22. **Causa não confirmada:** não foi fornecido stack trace e não há conexão ADB disponível nesta sessão. `adb devices -l` falha antes da listagem ao tentar criar `\\.android` com `Permission denied`; definir `ANDROID_USER_HOME` temporário não removeu o bloqueio. A inspeção estática rastreou o clique do menu por `abrirNovaVendaOuDesbloqueio()` até `abrirDialogVenda(null)`, incluindo consultas de limite, inicialização dos campos, consultas de clientes/produtos e `SuggestionArrayAdapter`; não foi encontrada evidência suficiente para atribuir o crash a uma exceção ou alterar código de produção.

Foram adicionados testes Android instrumentados isolados com `BackupTestContext` para abrir e cancelar a tela com banco vazio e com cliente, produtos com/sem foto e uma venda histórica, além de abrir após upgrade sintético do schema 5 para 6. Os testes verificam que abrir/cancelar não insere vendas nem encerra a Activity. O teste existente do filtro preserva objetos/IDs das sugestões. Nenhum banco operacional é aberto ou apagado por estes cenários. Os testes e a compilação ainda não foram executados: o Wrapper/cache Gradle já falhou antes do compilador por `AccessDeniedException` no lock da distribuição. Para confirmar a causa, coletar `adb logcat` filtrado no momento da reprodução em aparelho autorizado e executar a nova suíte em Windows com cache Gradle acessível.

### Correção confirmada pelo stack trace do Galaxy S22

O proprietário forneceu o stack trace do crash, que aponta `EmptyList.clear` → `ArrayAdapter.clear` → `SuggestionArrayAdapter.publishResults`. A causa confirmada foi passar lista somente de leitura ao `ArrayAdapter` e depois limpá-la ao publicar os resultados. A correção restringe as entradas do adaptador a `MutableList<T>` e o construtor do adaptador-base recebe `items.toMutableList()`, cópia mutável possuída pelo `ArrayAdapter`; a fonte do filtro permanece snapshot independente. Os pontos de criação usam listas mutáveis. `publishResults()` verifica a thread principal e continua atualizando com `clear/addAll`, sem capturar/ignorar a exceção. Os itens seguem tipados (`ClienteCadastro`/`ProdutoCadastro`), preservando IDs.

O AndroidTest foi ampliado para filtrar lista não vazia, esvaziá-la, repopulá-la com o mesmo ID, filtrar adaptador inicialmente vazio e comprovar que mutar a lista de entrada não altera a fonte do adaptador. Os cenários de abertura/cancelamento e migração 5→6 também foram acrescentados na seção anterior. **Build, AndroidTests e instalação no Galaxy S22 ainda pendentes**; a correção não está validada em dispositivo. O bloqueio Gradle documentado anteriormente impediu executar a suíte nesta sessão.

Validação desta correção: JBR `21.0.10` foi detectado. `:app:compileDebugKotlin --offline` não iniciou com o Gradle padrão porque tentou criar lock sob `<GRADLE_USER_HOME>`; repetido com `GRADLE_USER_HOME=<GRADLE_USER_HOME>`, o Wrapper falhou com `AccessDeniedException` em `gradle-8.11.1-bin.zip.lck`, antes do compilador. `git diff --check` não reportou erros de whitespace (apenas avisos de normalização LF/CRLF). Nenhum teste foi executado e nenhum APK foi gerado.

## Comportamento implementado

- O campo de cliente consulta os cadastros SQLite enquanto digita, com busca parcial que ignora caixa e acentos. Selecionar sugestão mantém `id_cliente`; alterar o texto invalida a seleção. Texto livre continua permitido e a regra existente reutiliza nomes normalizados.
- A pesquisa de produtos retorna somente catálogo ativo. A sugestão mostra nome/preço e miniatura disponível. Selecionar começa quantidade 1; selecionar novamente o mesmo ID incrementa a linha. Controles `+`, `−` e `Remover` alteram linhas individualmente; quantidade nunca pode cair abaixo de 1.
- Preço, quantidade, subtotal e desconto são inteiros em centavos. O desconto é um valor fixo, limitado ao subtotal; total final não fica negativo. Sem produtos, o campo de total manual continua disponível.
- Cada item salva ID de catálogo opcional, nome/preço históricos, quantidade, subtotal, ordem e cópia da foto. Edição posterior do catálogo não muda esse retrato. Fotos próprias da venda continuam no fluxo independente.
- Detalhes do card exibem linhas e fotos históricas. Edição do card de parcela deixa os itens como somente leitura e bloqueia mudanças de valor/parcelamento para não dividir ou reescrever uma compra lógica através de um editor que atua sobre uma parcela.
- Venda lógica, itens, parcelas e fotos próprias são gravados em uma transação. O contador FREE existente continua contando `COUNT(DISTINCT COALESCE(id_venda_pai,id_venda))`, portanto uma compra parcelada ou com vários itens conta uma vez.

## Schema, migração e backup

Schema local e schema de backup avançam de 5 para 6; `FORMAT_VERSION` permanece 2. Foram adicionadas `VENDAS_LOGICAS` (base, desconto e total) e `VENDA_ITENS` (snapshot dos itens). A migração 5→6 só cria tabelas/índices; upgrades 3→6 são sequenciais. Vendas anteriores não recebem itens sintéticos, nem têm IDs, parcelas, pagamentos ou fotos regravados. Não há foreign key nova sobre tabelas legadas; o validador de backup verifica referências e aritmética em uma cópia isolada.

Os backups schema 3/4/5 migram a cópia recebida até schema 6 antes da restauração. Backup novo inclui BLOB de foto histórica de item; licença/entitlement continua fora do arquivo. A validação estrutural exige inteiros, quantidades positivas, subtotal exato e soma dos subtotais igual à base da venda.

## Arquivos modificados nesta implementação

- `app/src/main/java/com/example/controlevendas/Models.kt`
- `app/src/main/java/com/example/controlevendas/DomainRules.kt`
- `app/src/main/java/com/example/controlevendas/LocalDatabase.kt`
- `app/src/main/java/com/example/controlevendas/MainActivity.kt`
- `app/src/main/java/com/example/controlevendas/BackupManager.kt`
- `app/src/main/java/com/example/controlevendas/BackupValidator.kt`
- `app/src/test/java/com/example/controlevendas/ProductCatalogRulesTest.kt`
- `app/src/test/java/com/example/controlevendas/BackupFormatTest.kt`
- `app/src/androidTest/java/com/example/controlevendas/BackupInstrumentedTests.kt`
- `app/src/androidTest/java/com/example/controlevendas/FinalUiInstrumentedTests.kt`
- Documentação de estado, decisões, histórico e validação listada no fechamento desta tarefa.

Os itens da listagem, PDF/CSV, pagamentos e relatórios existentes continuam organizados por parcela. Não foi alterada a estrutura dos CSVs. Vendas antigas permanecem descrição livre sem itens. Produtos sem referência continuam possíveis por descrição livre da venda; o formulário ainda não cria uma linha de item livre separada.

## Testes preparados e validação

- Teste unitário para quantidades inteiras positivas, centavos exatos, desconto total/parcial, subtotal e overflow.
- Teste instrumentado do Filter confirma busca parcial ignorando caixa/acentos, texto convertido e identidade/ID dos objetos de cliente e produto.
- Teste instrumentado para cliente selecionado por ID sem duplicação, consolidação de produto repetido, quantidade/subtotal, foto e preço históricos, recusa de quantidade fracionária no schema, rejeição de produto arquivado, pagamento parcial, persistência após reabrir, backup/restauração e contagem FREE de venda parcelada.
- Fixtures cobrem upgrade de banco schema 3/4 e restauração de backup legado schema 3/4/5; atualizadas para destino schema 6. Essas fixtures ainda não foram executadas.
- Cobertura ainda necessária: executar os AndroidTests do formulário e controles de quantidade, persistência/recuperação de cópia completa e identificada da V1.0.14, executar as duas variantes unitárias, compilação AndroidTest, lint e `assembleDebug`.

Nesta sessão, `:app:testDebugUnitTest --offline` não iniciou por falta de `JAVA_HOME`. Com JBR do Android Studio e `GRADLE_USER_HOME=<GRADLE_USER_HOME>`, o Wrapper falhou ao abrir `gradle-8.11.1-bin.zip.lck` com acesso negado. Nenhuma permissão/cache foi alterada. Não foi produzido APK novo; qualquer artefato já presente em `dist/` é anterior e não serve como evidência 07E.

## Homologação e pendências

Após build válido, verificar no Galaxy S22 com dados sintéticos: sugestão parcial de cliente, associação por ID, digitação livre, produto ativo/arquivado, fotos, quantidade/remover, desconto, manual sem produto, parcelas/pagamentos e navegação em fonte ampliada. Comparar package/certificado do APK antes de instalar; preservar os dados locais e a assinatura Debug da prévia instalada.

Antes de declarar a fase aprovada, executar a matriz `scripts/validar-fase07d.ps1` em Windows autorizado com JDK 21 e cache acessível, revisar todos os seis alvos, XMLs de testes, APK e assinatura, além da migração a partir de cópia V1.0.14. Nenhum commit, push, merge, tag ou publicação ocorreu nesta tarefa.

## Ajustes de interface e cálculos da Nova Venda (14/12/2026)

O relato de homologação informa que só o botão `−` aparecia. A inspeção confirmou que os botões usados herdavam layout de largura `MATCH_PARENT` dentro de uma linha horizontal, empurrando quantidade, `+` e remoção para fora da área visível. Os controles agora recebem larguras explícitas, alvos de 48 dp e incluem quantidade e ação acessível de remover (lixeira). O `−` fica desativado em 1; `+` incrementa; itens repetidos continuam consolidados pelo ID.

Os campos da Nova Venda receberam espaçamento vertical compacto sem alterar helpers globais. Os adaptadores tipados permanecem estáveis durante digitação, atualizando a fonte sem recriar o adapter. O fluxo preserva a foto histórica copiada do produto e a venda manual sem catálogo; ao adicionar item, guarda o valor manual anterior e o restaura se todos os itens forem removidos. Desconto negativo/inválido ou maior que o bruto gera erro explícito e impede salvar. Parcelas aceitam apenas inteiro positivo; `LocalDatabase.novaVenda` e `atualizarVenda` também rejeitam zero/negativo em vez de ajustar silenciosamente. Sem mudança de schema, regra de centavos, dados, menu Clientes, Billing ou limite FREE.

Foram acrescentados um caso unitário com o exemplo (R$ 99,00 × 1/2/3), total multi-item e limites de desconto; um AndroidTest que mede os controles em 280/320/360 dp, confere alvos/acessibilidade, botão desativado em quantidade 1 e callbacks; e um teste de banco para venda manual sem catálogo e rejeição de parcelas zero/negativas. São testes preparados, **não executados**. `:app:testDebugUnitTest`, `:app:testReleaseUnitTest`, `:app:compileDebugAndroidTestKotlin`, `:app:lintDebug`, `:app:lintRelease` e `:app:assembleDebug` permanecem pendentes: o Wrapper não passou pelo preflight de escrita no cache Gradle, negado antes do Gradle iniciar. Nenhum APK atualizado foi produzido ou instalado; S22 pendente.

Nesta revisão, `validar-fase07d.ps1 -ValidateOnly` passou no PowerShell 7.6.11; reconheceu JBR/Java 21.0.10 e os casos sintéticos do parser/versão, filtros do APK, captura de stdout/stderr, ExitCode e prioridades de cache. A matriz foi tentada com `JAVA_HOME` no JBR e `GRADLE_USER_HOME=<GRADLE_USER_HOME>`; o preflight parou antes do Gradle porque não conseguiu criar o arquivo temporário de verificação de escrita no cache (`Access denied`). Nenhuma ACL/cache foi alterada. `git diff --check` terminou sem erros, com avisos de normalização LF/CRLF nos documentos.

## Fase 07E — ajustes de homologação: desconto percentual e cadastro de clientes (14/12/2026)

Implementação local: Nova Venda mantém R$ como modo padrão e oferece `%`; o cálculo usa `BigDecimal` exato e `HALF_UP` para centavos. Alterar modo converte o desconto efetivo com precisão crescente de 2 a 20 casas percentuais para preservar os centavos. A persistência continua em `desconto_centavos`; o schema e a leitura dos descontos históricos não mudam. Lixeira passou a usar a cor primária azul. Cadastro de Clientes agora apresenta nome e telefone em bloco compacto, Editar à direita com largura limitada, e pesquisa com campo expansível e botão Buscar compacto. O fluxo Menu → Clientes → Relatório por Cliente → Cadastro de Clientes foi preservado.

Cobertura adicionada para percentuais 0/10/100, valor monetário, arredondamento de meio centavo, faixa/entradas inválidas, alternância com preservação, persistência somente em centavos, contraste/tint da lixeira e estrutura de cartões/pesquisa. Testes, lint e build ainda precisam ser executados nesta worktree. O proprietário relata que a compilação anterior e a instalação no Galaxy S22 passaram; esse relato não valida estas alterações posteriores. Nenhum schema, dados comerciais, Billing, limite FREE ou APK anterior foi alterado.

### Revalidação nesta worktree (14/12/2026)

Confirmados `git rev-parse --show-toplevel` = `C:/Users/rgcar/git/vendas-simples-android/.worktrees/v2.0-integracao`, branch `feature/v2.0-integracao`, HEAD `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`; as alterações locais anteriores foram preservadas. A leitura estática confirma cálculo percentual sobre subtotais de produtos, R$ como padrão, conversão entre modos, persistência monetária em centavos, lixeira azul com alvo 48 dp, campo Buscar expansível, cartão com telefone opcional e botão Editar compacto. Nenhuma alteração de schema ou interpretação histórica foi feita nesta tarefa.

`scripts/validar-fase07d.ps1 -ValidateOnly` passou em PowerShell 7.6.11 e PowerShell 5.1.19041.6456 (neste último, bypass limitado ao processo, sem mudar política persistente); ambos aceitaram o JBR real Java 21.0.10 e passaram parser/helpers e fixtures. A tentativa dos seis alvos (`:app:testDebugUnitTest`, `:app:testReleaseUnitTest`, `:app:compileDebugAndroidTestKotlin`, `:app:lintDebug`, `:app:lintRelease`, `:app:assembleDebug`) terminou antes de iniciar o Gradle: `AccessDeniedException` ao abrir `<GRADLE_USER_HOME>\wrapper\dists\gradle-8.11.1-bin\bpt9gzteqjrbo1mjrsomdt32c\gradle-8.11.1-bin.zip.lck`. Nenhum alvo, lint, APK ou teste Android foi executado nesta revalidação; não houve instalação. Execução Gradle e homologação Galaxy S22 continuam pendentes.

## Correção do teste de conversão de desconto (15/12/2026)

O XML local `app/build/test-results/testDebugUnitTest/TEST-com.example.controlevendas.ProductCatalogRulesTest.xml` confirma a falha da linha 75 como `ComparisonFailure`: esperado `10,10`, recebido `10,1`. O cálculo monetário não divergiu: `R$ 10,00` sobre bruto de `R$ 99,00` é convertido em `10,10%`, e esse percentual continua arredondando para os mesmos 1.000 centavos. A causa foi somente de apresentação: `stripTrailingZeros()` removeu o zero final que o teste e a exibição do campo esperavam.

Corrigida `SaleDiscountRules.convertValue` para exibir pelo menos duas casas decimais percentuais, conservando casas adicionais quando necessárias para preservar o desconto em centavos. `BigDecimal`, `HALF_UP` e persistência existente em centavos permanecem iguais. Testes incluem os resultados finais de R$ 89,10 e R$ 89,00, arredondamento abaixo/no/acima de meio centavo e desconto sobre subtotais de vários produtos. Nenhum schema, migração, backup ou regra histórica foi alterado.

Validação da correção: a invocação pelo Wrapper falhou antes de inicializar Gradle, com `AccessDeniedException` no `gradle-8.11.1-bin.zip.lck`. A distribuição Gradle 8.11.1 executada diretamente com cache local isolado iniciou, mas não resolveu o plugin Android 8.9.1 em modo offline; com o cache `<GRADLE_USER_HOME>`, falhou ao inicializar `native-platform.dll`. Portanto, os testes alterados ainda NÃO foram executados. O XML de 62 testes/uma falha é evidência da rodada anterior, não desta correção.
## Homologação 07D/07E — atualização de 15/12/2026

O proprietário confirmou instalação por atualização no Galaxy S22, sem desinstalar a prévia, e aprovação manual dos seguintes 13 cenários. A lista é RELATO DE HOMOLOGAÇÃO MANUAL DO PROPRIETÁRIO. Não houve declaração de AndroidTest executado no aparelho.

1. Cadastro e seleção de clientes.
2. Cadastro e seleção de produtos.
3. Múltiplos produtos na Nova Venda.
4. Controles de quantidade e remoção de itens.
5. Subtotais e cálculos da venda.
6. Desconto monetário em R$.
7. Desconto percentual.
8. Alternância entre R$ e %.
9. Ícone da lixeira azul.
10. Cadastro de Clientes com botão Editar compacto.
11. Telefone opcional abaixo do nome.
12. Pesquisa e edição de clientes.
13. Navegação pelo relatório financeiro por cliente.

A matriz foi conferida nos logs dist/debug/fase07d-logs-20261215-102108: testDebugUnitTest passou 64/64; testReleaseUnitTest passou 64/64; ambos com zero falhas, erros ou ignorados nos XMLs. compileDebugAndroidTestKotlin, lintDebug, lintRelease e assembleDebug registram BUILD SUCCESSFUL. A compilação instrumentada não representa execução dos testes em runtime.

Artefato local: dist/debug/VendasSimples_V2_Fase07D_Debug.apk; package com.vendassimples.app.v2preview; versionCode 14; versionName 1.0.14; 7.406.507 bytes; SHA-256 F86963F86D15489FC7C84827BFB9668B39BE5F8023350C368DF2ACCFA076E32C; certificado Debug v2 SHA-256 a02778cc746bdeb375dc9ab85f5157ea506b2ee1764b65296e5771e57942fde4. Hash, tamanho, badging e assinatura conferem com o APK/logs locais. O build parte de HEAD-base 83915109ccfc8d3d5a8b280dfa67ff8bd5302352 com alterações locais; não corresponde a um commit limpo nem altera a versão oficial.

### Pendências para o fechamento de compatibilidade

- Executar AndroidTests em runtime em emulador/dispositivo controlado; registrar aparelho/API e resultados separadamente da compilação.
- Validar migração com cópia protegida/fixture identificada de V1.0.14 e schema correspondente, conferindo clientes, vendas, parcelas, pagamentos, fotos, IDs, totais e configurações antes/depois.
- Testar restauração dos formatos/schema antigos em cópias controladas, incluindo fotos e preservação do arquivo de origem, sem incluir dados comerciais reais no repositório.
- Depois da migração/restauração, conferir relatórios, CSV/PDF, fotos e pagamentos; validar limite FREE por venda lógica e dependências separadas de Billing oficial conforme documentação de release.
- Não declarar V2.0 pronta para produção até fechar esses itens e o gate de release aplicável.

### Atualização do gate — 15/12/2026

A auditoria de compatibilidade e resultados desta tentativa estão em [Gate V1.0.14 → V2.0](GATE_COMPATIBILIDADE_V1.0.14_V2.md). Foi ampliado um fixture instrumentado schema 3→6; o novo caso não foi executado porque a configuração Gradle offline não encontrou AGP 8.9.1. ADB falhou antes de listar dispositivos, e runtime continua pendente. O gate segue NO-GO para produção.
