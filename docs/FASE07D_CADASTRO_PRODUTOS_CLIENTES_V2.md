# Fase 07D — cadastro de produtos e clientes

**Data:** 14/12/2026
**Branch/worktree:** `feature/v2.0-integracao` / `.worktrees/v2.0-integracao`
**Base:** `83915109ccfc8d3d5a8b280dfa67ff8bd5302352` (`v2.0-checkpoint-pre-produtos`)
**Estado:** implementação local iniciada; migração e testes registrados abaixo, validação automatizada pendente.

## Objetivo e decisões

Implementar catálogo local pesquisável com criação, edição e arquivamento, menu Produtos e cadastro explícito de clientes com celular/WhatsApp opcional. A tela de clientes inclui registros sem vendas e edição posterior do celular. Não há itens em Nova Venda, estoque, Billing novo, transmissão de contatos ou alteração de regras FREE/FULL_ACCESS.

**Decisão fornecida pelo proprietário nesta sessão:** preço unitário precisa ser maior que zero. Persistir em centavos (`INTEGER`/`Long`), sem `Float`/`Double`. Nome vazio após trim é inválido; busca deve ignorar caixa e acentos, sem impor unicidade de nomes. Arquivar muda `ativo` para 0, sem exclusão física. O celular é opcional; armazenar dígitos normalizados sem prefixar país e sem impor código/validação de uma região. Entrada não vazia que não contenha dígitos é inválida. O fluxo WhatsApp existente abre `wa.me/?text=...` sem direcionar número; permanece inalterado nesta fase.

## SQL exato proposto para migração 3 → 4

O callback `SQLiteOpenHelper.onUpgrade` executa os comandos abaixo na transação gerenciada pelo framework, sem recriar tabelas nem atualizar IDs/valores/vínculos existentes:

```sql
ALTER TABLE CLIENTES ADD COLUMN celular TEXT;

CREATE TABLE PRODUTOS (
    id_produto TEXT PRIMARY KEY,
    nome TEXT NOT NULL CHECK (length(trim(nome)) > 0),
    valor_unitario_centavos INTEGER NOT NULL CHECK (valor_unitario_centavos > 0),
    ativo INTEGER NOT NULL DEFAULT 1 CHECK (ativo IN (0, 1))
);

CREATE INDEX idx_produtos_ativo_nome
    ON PRODUTOS(ativo, nome COLLATE NOCASE);
```

SQLiteOpenHelper atualiza `PRAGMA user_version` para 4 somente ao concluir o upgrade. A criação nova em versão 4 usa as mesmas definições finais de tabela/índice, com `celular TEXT` em `CLIENTES`. Não há DDL sobre `VENDAS`, `PAGAMENTOS` ou `FOTOS_VENDA`.

## Estratégia e verificações

Migração in-place apenas na abertura normal do app, sob a transação de upgrade SQLite. Um erro em DDL aborta e reverte a transação; não usar fallback que apague/recrie a base. Antes/depois em fixture sintética: `integrity_check=ok`, `user_version`, tabelas/índices esperados, contagens e snapshots byte a byte de IDs/valores/linhas de VENDAS, PAGAMENTOS e FOTOS_VENDA, relações cliente-venda, pagamentos-parcela e foto-venda-pai. Confirmar cliente legado com `celular=NULL`; produtos começam vazios.

Backup schema 3/formato 1 ou 2 é validado contra sua assinatura v3 estrita e seus registros antes de qualquer migração. Restauração migra somente o arquivo temporário recebido, em transação, atualiza `user_version` e `schema_version` para 4 e valida novamente schema/linhas/integridade; a troca do banco atual só ocorre depois. A origem selecionada não é escrita. Falha remove temporários e preserva base atual, backup-fonte e estado FULL_ACCESS. Metadados continuam formato 2; não se muda `format_version` nem o layout antigo. Novos backups declaram formato 2/schema 4 e incluem `PRODUTOS` e `CLIENTES.celular`. Backups v1 sem `business_name` continuam sem essa coluna e preservam o nome local conforme comportamento atual.

Impacto: builds v4 não abrem diretamente com binário antigo v3 (downgrade destrutivo não é permitido). Compatibilidade visada é atualização in-place v3→v4 e restauração, no app v4, de backups schema 3. Sem migração reversa.

## Plano de validação

Testes unitários puros para preço positivo, conversão pt-BR em centavos, nome e busca sem distinção de acento/caixa, celular opcional/internacional e rejeição de entrada não numérica. Testes Android instrumentados apenas em `BackupTestContext` sintético para CRUD/busca/arquivamento, clientes sem venda, edição de celular, migração 3→4, backup/restore antigo e novo, relações financeiras/fotos e preservação de base em arquivo inválido/falha. Regressão estrutural para contador FREE 30/31, FULL_ACCESS não importado do backup, Nova Venda, financeiro, CSV/PDF e WhatsApp sem mudança. A compilação de AndroidTest não será descrita como execução em dispositivo.

Matriz pedida: `testDebugUnitTest`, `testReleaseUnitTest`, `compileDebugAndroidTestKotlin`, `lintDebug`, `lintRelease`, `assembleDebug`. Runtime manual S22 e backup/restore pela UI devem ser registrados separadamente, com evidência fornecida. APK só é registrado após matriz integral aprovada e verificação de package, label, assinatura, tamanho e SHA-256; não instalar automaticamente nem adicionar APK ao Git.

## Rollback e limites

Rollback antes da troca: descartar cópia temporária. Rollback de restauração durante troca: usar journal/backup transacional existente. Falha no upgrade automático usa a transação SQLite; não remover banco do usuário nem tentar downgrade. Restaurar v3 exige o fluxo de backup e a garantia de compatibilidade acima. Mudanças no schema ficam limitadas ao catálogo e celular; nenhuma associação com vendas é criada nesta fase. Fase 07E define snapshots de itens e não deve presumir essa relação.

## Evidências desta etapa

- Base, branch e status observados em 14/12/2026; conexão HTTPS com GitHub foi negada, portanto as refs remotas atuais não foram conferidas nesta sessão.
- Implementação local acrescenta tela Produtos, CRUD/archive, busca sem distinção de caixa/acentos, preço positivo, cadastro/edição de clientes/celular, schema 4 e migração de backup schema 3 na cópia temporária. Nova Venda, Billing, exportações e versionamento Android não foram intencionalmente alterados.

## Complemento incremental — foto de produto e ações do catálogo (14/12/2026)

Esta melhoria pontual mantém o catálogo na Fase 07D; não implementa sugestões/itens de Nova Venda da Fase 07E.

### Foto opcional e armazenamento

Cadastro e edição agora oferecem **Galeria**, **Abrir câmera** e **Remover foto**. O fluxo reaproveita a compressão/orientação JPEG já utilizada pela Nova Venda, com launchers separados para que a seleção do catálogo não seja anexada ao rascunho de venda. Ao cancelar após alterar campos ou foto, há confirmação de descarte. A listagem mostra miniatura acessível/ampliável quando existe foto; produto sem foto mantém o cartão sem imagem.

Por decisão desta implementação, a foto comprimida é armazenada como BLOB em `FOTOS_PRODUTO`, uma linha por `id_produto`, dentro do SQLite privado. Isso evita guardar URI que dependa de permissão externa, não cria arquivos permanentes adicionais e inclui as imagens naturalmente na cópia SQLite de backup. Atualização do produto e substituição/remoção da foto são transacionais. `FOTOS_VENDA` não é alterada por essas operações.

O schema passa de 4 para **5**. Bancos 3 existentes percorrem a migração 3→4 já documentada e depois recebem a nova tabela 4→5; banco 4 recebe apenas 4→5. Nenhuma coluna/tabela financeira ou foto de venda é recriada. O validador de backup mantém schemas 3 e 4 com assinaturas próprias, aceita schema 5 e valida referência/BLOB de foto de produto. Restauração migra as cópias schema 3/4 para 5 antes da substituição, mantendo o arquivo de origem intacto. Novos backups continuam formato 2 e passam a declarar schema 5.

### Ações Editar/Arquivar

Editar e Arquivar/Reativar passam a compartilhar uma linha com pesos equivalentes, áreas mínimas de toque e texto que pode quebrar em até duas linhas. A linha empilha somente em telas estreitas ou com escala de fonte ampliada para evitar corte; os callbacks existentes são mantidos.

### Cobertura e limite de validação

Foram adicionados casos instrumentados para banco sem foto, adicionar/substituir/remover, persistência após reabrir, backup/restauração e migração schema 4→5 (banco ativo e backup), além de UI com banco de teste isolado para a disposição e callbacks Editar/Arquivar. Os casos schema 3→5 e preservação de fotos de venda continuam cobertos pelos testes existentes atualizados. `scripts/validar-fase07d.ps1 -ValidateOnly` passou em Windows PowerShell 5.1.19041.6456 e 7.6.11; isso valida somente o preflight PowerShell, não o app. A matriz offline com `gradlew.bat` não iniciou: erro de acesso negado ao `.zip.lck` de Gradle 8.11.1. A chamada direta da distribuição extraída também não iniciou, por falha ao carregar `native-platform.dll`. Portanto, testes Android, matriz e APK Debug não foram executados/gerados. Homologação de Galeria/câmera, tela pequena, fonte ampliada, rotação/reinício e backup/restauração no Galaxy S22 permanece manual e pendente.
- Testes unitários `ProductCatalogRulesTest`, casos `BackupInstrumentedTests` e teste de presença de cliente sem venda foram adicionados. Ainda **NÃO EXECUTADOS**.
- `git diff --check` passou após correção de whitespace documental. Gradle 8.11.1 via distribuição local iniciou, mas as tentativas com cache isolado terminaram em bloqueio de lock/registro; tentativa via Wrapper com cache do usuário falhou ao abrir `gradle-8.11.1-bin.zip.lck` (Acesso negado), e tentativa anterior precisou baixar a distribuição, bloqueada pela política de rede. Nenhum alvo da matriz começou. Foi criado `scripts/validar-fase07d.ps1` para a sessão PowerShell Windows do proprietário.
- APK Fase07D não gerado ou registrado; sem tamanho/hash/assinatura nesta etapa. Nenhuma instalação, commit, push ou tag.
- Homologação manual S22 pendente. O APK anterior/relato 07B não cobre esta implementação.

## Correção do script PowerShell (14/12/2026)

O proprietário relatou `ParserError` no Windows PowerShell 5.1, incluindo `PrÃ©via` nas mensagens das linhas 87/94 do script anterior. Inspeção confirmou que `scripts/validar-fase07d.ps1` estava em UTF-8 sem BOM; o PowerShell 5.1 interpretou o texto Unicode usando a página de código local, corrompendo o rótulo e afetando a análise das strings. O padrão de `Assert-ApkBadging`, codificação UTF-8 explícita e captura de processos foi comparado com `validar-fase07a.ps1` e `validar-fase06f.ps1`.

O script foi salvo como UTF-8 com BOM e agora valida exatamente package `com.vendassimples.app.v2preview`, versão `14`/`1.0.14`, rótulo `Vendas Simples — Prévia V2` nos campos genérico, `-pt` ou `-pt-BR`, assinatura APK v2 com certificado Debug, tamanho e SHA-256. `aapt` tem stdout/stderr decodificados em UTF-8 e logs brutos separados. Os seis alvos Gradle, a checagem de XML JUnit/falhas/ignorados e a interpretação de lint por severidade Error foram preservados; warnings com exit code zero não falham a etapa.

Validação isolada `-ValidateOnly`: parser e testes funcionais passaram em Windows PowerShell `5.1.19041.6456` e PowerShell `7.6.11`, cobrindo package/versão/rótulo corretos e incorretos, campos de rótulo suportados, captura de stdout/stderr e propagação dos exit codes 0 e 7. Nenhum alvo Gradle foi executado nesta correção; a Fase 07D continua **NÃO APROVADA/PENDENTE DA MATRIZ**. Comando de matriz: `powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/validar-fase07d.ps1`.

## Correção do preflight de ambiente (14/12/2026)

O proprietário confirmou que `whoami`/`WindowsIdentity.Name` retorna `<COMPUTER>\<USER>`, embora o repositório fique sob `<USERPROFILE>`. A guarda de identidade pelo sufixo `rgcar` interrompia o script na linha 126, sem testar capacidade de build; isso não comprova sandbox nem falta de acesso. A condição foi removida.

O preflight agora verifica worktree absoluta e branch, arquivos do Wrapper e sua versão 8.11.1, JDK compatível executável, cache Gradle definido pelo ambiente ou pelo perfil do processo e distribuição extraída com launcher íntegro. A distribuição executa `--version` offline usando `GRADLE_USER_HOME` temporário, preservando o cache existente. O script cria e testa arquivos temporários somente nos diretórios próprios de logs e build e os remove imediatamente. Falhas efetivas de acesso ou ausência de ferramentas interrompem o processo sem alterar ACLs ou exigir elevação.

Executar `-ValidateOnly` valida parser/helpers sem iniciar Gradle. Em ambos os PowerShells, passaram os testes do localizador de distribuição com fixture temporária e da rejeição de cache ausente, além dos testes anteriores de rótulo/package, gravação temporária, stdout/stderr e ExitCode. O preflight da distribuição real será executado apenas quando o modo completo for iniciado. A matriz de seis tarefas não foi executada nesta correção. Estado da Fase 07D: **PENDENTE DA MATRIZ AUTOMATIZADA**.

## Seleção do cache Gradle (14/12/2026)

O proprietário informou que a sessão Windows é `<COMPUTER>\<USER>`, enquanto as compilações anteriores usaram `<GRADLE_USER_HOME>`. O valor padrão calculado a partir de `USERPROFILE` (`<USERPROFILE>\.gradle`) não existe neste ambiente, portanto a seleção por perfil não atende a este caso.

A ordem implementada é: (A) usar `GRADLE_USER_HOME` explícito sem reatribuí-lo; se esse caminho falhar a validação, abortar sem escolher outro silenciosamente; (B) se a variável estiver ausente, testar `%USERPROFILE%\.gradle`; (C) somente se A estiver ausente e B não for utilizável, considerar o caminho explicitamente informado em `FASE07D_GRADLE_USER_HOME`. Não há busca automática em outros perfis. Para usar o cache informado pelo proprietário, configurar `GRADLE_USER_HOME=<GRADLE_USER_HOME>` na sessão antes de executar o script.

Cada candidato precisa existir, permitir enumeração/leitura da distribuição 8.11.1 e gravação efetiva; o teste de escrita cria e remove imediatamente um arquivo temporário exclusivo no diretório do cache, sem copiar ou apagar conteúdo de cache. A distribuição inicia `--version` offline usando um `GRADLE_USER_HOME` temporário. As seis tarefas também usam `--offline`, portanto dependências não presentes causam falha sem download automático. Caso não haja cache utilizável, a mensagem orienta a definir um cache próprio gravável e disponibilizar nele as dependências autorizadas.

O modo `-ValidateOnly` passou no Windows PowerShell 5.1.19041.6456 e PowerShell 7.6.11. As fixtures sintéticas cobriram prioridade A, prioridade B, fallback C explícito, rejeição de A inválido sem fallback, rejeição de fallback não configurado e preservação de variável já definida. Esses testes não examinam nem modificam o cache real e não executam Gradle. A seleção/acesso real e a matriz seguem **PENDENTES**.

## Padronização Java/Gradle no Windows (14/12/2026)

O preflight do script segue uma política reutilizável para o ambiente Windows. Primeiro consulta o `JAVA_HOME` existente e só o considera válido quando `bin\java.exe` executa e informa Java 17–23, compatível com Gradle 8.11.1/AGP 8.9.1. Se `JAVA_HOME` estiver ausente ou inválido, verifica `C:\Program Files\Android\Android Studio\jbr`; só nesse caso configura `JAVA_HOME` para o JBR selecionado. Não usa o nome da conta como regra nem substitui um `JAVA_HOME` válido.

Para Gradle, conserva `GRADLE_USER_HOME` explícito; se ausente, tenta o cache padrão do perfil, depois um caminho alternativo apenas se `FASE07D_GRADLE_USER_HOME` foi configurado. O cache selecionado deve conter distribuição 8.11.1, permitir leitura e gravação efetiva. `--version` roda offline com home temporário; tarefas usam `--offline` para evitar downloads. As funções de captura de processos e validação de badging/assinatura existentes são mantidas. A execução desta tarefa validou helpers e parsers, não selecionou nem verificou o cache/JDK reais do proprietário e não executou build; registrar a configuração efetivamente usada somente após o preflight normal.

## Correção do conflito com `$HOME` no PowerShell (14/12/2026)

O proprietário relatou `VariableNotWritable` em Windows PowerShell 5.1 na chamada `Get-JdkCandidate -Home ...`. Confirmado no script: o parâmetro `[string]$Home` colidia, sem distinção entre caixa, com a variável automática somente leitura `$HOME`. Renomeei o parâmetro para `JdkDirectory`, os argumentos correlatos para `ConfiguredJdkDirectory`/`JbrDirectory` e o campo do candidato para `Directory`; atualizei a seleção e as chamadas. Uma verificação dos tokens do parser agora rejeita regressões que declarem variáveis/parametros com os nomes automáticos `Home`, `Host`, `PID`, `Error`, `Input`, `Matches` ou `Args`.

O modo `-ValidateOnly` também chama `Get-JdkCandidate -JdkDirectory` com diretório inexistente e exige resultado incompatível com motivo explícito sem erro de atribuição; testa prioridade do JDK configurado, fallback JBR e seleção sem candidato, além das faixas Java já cobertas. Parser e testes passaram em Windows PowerShell `5.1.19041.6456` e PowerShell `7.6.11`. Nenhuma tarefa Gradle, Kotlin, SQLite ou Billing foi executada/alterada; cache real não foi acessado.

## Diagnóstico de detecção Java (14/12/2026)

O relato de rejeição do JBR não foi reproduzido no estado atual desta worktree. Verificação real em Windows PowerShell 5.1 e 7 confirmou que `C:\Program Files\Android\Android Studio\jbr\bin\java.exe` existe, executa com ExitCode 0 e emite `openjdk version "21.0.10"` em stderr (stdout vazio). O parser atual extrai major 21 e aceita o intervalo 17–23; a função `Get-JdkCandidate` e `Resolve-JavaHome` aceitam esse candidato nas duas shells. Portanto, não há evidência de caminho incorreto, Java inacessível, versão incompatível ou falha atual de parsing. A causa exata da execução anterior não pode ser determinada apenas pelo relato; pode corresponder a script/ambiente diferente.

Corrigi a perda de diagnóstico: `Get-JdkCandidate` agora captura stderr e stdout separadamente com `Invoke-CapturedProcess`, mantém ExitCode e registra ambos em logs; caminho inexistente, falha ao iniciar, ExitCode não zero e versão ausente/incompatível retornam motivos distintos. A detecção real do JBR agora integra `-ValidateOnly`: PS 5.1 e PS 7 aceitaram Java 21.0.10 com ExitCode 0, stdout vazio e a versão integral em stderr. Nenhuma matriz Gradle foi executada.

## Regressão de detecção Java 21 (14/12/2026)

O proprietário relatou novamente que uma execução Windows 5.1 rejeitou `JAVA_HOME` e JBR apesar de `java.exe` existir e `java -version` informar 21.0.10. No script inspecionado, o erro genérico citado não corresponde ao diagnóstico atual: `Resolve-JavaHome` inclui o motivo, ExitCode, stdout e stderr para cada candidato. Não reproduzi a rejeição nesta worktree: `Get-JdkCandidate` executou o JBR real, recebeu ExitCode 0 e a linha `openjdk version "21.0.10"` em stderr; `Resolve-JavaHome` selecionou-o em PS 5.1 e 7. A hipótese de execução de cópia/versão diferente é consistente com a divergência de mensagem, mas não pode ser confirmada sem o caminho/hash do arquivo efetivamente executado pelo proprietário.

Endureci o parser para aceitar somente linha canônica iniciada por `openjdk version` ou `java version`, mantendo a leitura combinada de stdout e stderr e exigindo ExitCode zero. `-ValidateOnly` cobre Java 17, 21.0.10 e 23 aceitos; Java 16/24, texto sem cabeçalho reconhecido e ExitCode 7 rejeitados. Também executa `Get-JdkCandidate` e `Resolve-JavaHome` contra o JBR real quando presente. Windows PowerShell 5.1.19041.6456 e PowerShell 7.6.11 passaram esses testes. Script permanece UTF-8 com BOM. Nenhum alvo Gradle foi executado; a Fase 07D continua pendente da matriz.

## Correção da expectativa do schema de backup (14/12/2026)

O XML `app/build/test-results/testDebugUnitTest/TEST-com.example.controlevendas.BackupFormatTest.xml` registra 58 testes, uma falha: `BackupFormatTest.formatIsVersionedAndDoesNotContainEntitlement`, expected `3`, actual `4`, em `BackupFormatTest.kt:9`. A causa é a expectativa unitária antiga: `LocalDatabase.DB_VERSION` e `BackupManager.SCHEMA_VERSION` são 4 nesta implementação; `BackupManager.FORMAT_VERSION` permanece 2 e a tabela `VENDAS_SIMPLES_BACKUP_METADATA` não mudou. Como o contêiner externo/formato de metadados continua versão 2, não alterei `FORMAT_VERSION` nem o formato do arquivo.

Atualizei a expectativa unitária para schema 4 e tornei explícitos formato 2 e nome da tabela. Reforcei os testes Android instrumentados existentes para conferir schema/formato no backup criado, ausência de tabela/colunas de entitlement nos metadados, restauração do backup schema 3 para banco/schema 4, preservação de cliente/celular nulo, venda, pagamento e foto, metadados atualizados na cópia restaurada e bytes/metadados schema 3 da origem intactos. A cobertura instrumentada existente também inclui rejeição de arquivos SQLite inválidos/schema incompatível e preservação dos dados atuais após rejeição. Essas verificações estão no código de teste, mas não foram executadas nesta correção; Gradle não foi iniciado. A garantia de entitlement continua: backup/restauração exigem `FULL_ACCESS`, mas o estado de compra não é gravado no arquivo nem restaurado a partir dele.

## Instalação da prévia e assinatura Debug (14/12/2026)

O proprietário relata que, na homologação manual 07D do Galaxy S22, precisou desinstalar a prévia V2 anterior; a nova instalação começou sem os dados anteriores. Nenhuma operação de instalação/desinstalação foi executada por esta sessão.

Comparação estática dos artefatos locais: APK 07A e APK 07D declaram o mesmo `applicationId` `com.vendassimples.app.v2preview` e versão `14 / 1.0.14`. O `applicationIdSuffix '.v2preview'` está no tipo `debug`; Release conserva `com.vendassimples.app`. O certificado SHA-256 do APK 07A é `413dc97b411355b68d9a6bab11c2bfda5a5a4f77c2ac82cd20b1cc3fae2f4563`; no APK 07D é `a02778cc746bdeb375dc9ab85f5157ea506b2ee1764b65296e5771e57942fde4`. O certificado do `<DEBUG_KEYSTORE_LOCAL>` acessível nesta sessão corresponde a 07A (`413d…`), não a 07D. O APK 07D foi assinado com outra chave Debug. A inspeção do perfil `.\<USERPROFILE>\.android` retornou acesso negado; nenhuma tentativa de contornar a permissão foi feita.

**Diagnóstico:** para a atualização entre os artefatos 07A e 07D, o package é compatível, mas a assinatura não. O Android rejeita uma atualização quando o certificado do pacote instalado diverge do APK novo; desinstalar permite instalar a outra assinatura, mas remove os dados locais. Assim, a troca do certificado é a causa técnica provável da exigência relatada, condicionada a prévia instalada ser a 07A/artefato com certificado `413d…`. O evento do aparelho e o hash exato do APK instalado não foram fornecidos, portanto essa vinculação física permanece relato/inferência. Uma versão ainda mais antiga que a Fase 02 usava o sufixo histórico `.fase16`; se esse pacote fosse o instalado, o application ID diferente também impediria atualização. Isso não se aplica à comparação verificada dos APKs 07A/07D, ambos `.v2preview`.

No `app/build.gradle` atual, Debug não declara `signingConfig` próprio; o fluxo usa assinatura Debug padrão do Android Gradle Plugin. Release usa uma configuração separada carregada de arquivo local/`VENDAS_KEYSTORE_PROPERTIES`; não foi lida nem alterada. Variação do perfil/`user.home` usado para construir pode selecionar outra chave Debug; essa origem é provável, não foi comprovada porque não foi possível inspecionar o perfil `Usuario`. `GRADLE_USER_HOME` configura o cache Gradle e, por si só, não fixa a identidade do assinante.

**Estratégia para próximas prévias:** manter o application ID `.v2preview` e assinar Fase 07E com a mesma chave privada cujo certificado é `a027…` (APK 07D relatado como instalado agora), usando o mesmo perfil/ambiente que a produziu ou futura configuração Debug explícita apontando para armazenamento externo ao Git e acessível à conta de build. Verificar certificado SHA-256 e package antes de distribuir cada APK. Não usar o certificado antigo `413d…` para atualizar uma instalação 07D assinada `a027…`; não usar chave Release em Debug, não colocar keystore/senhas no repositório e nunca tentar trocar assinatura apagando dados. Se a chave `a027…` não estiver disponível, parar a instalação e resolver backup/recuperação com o proprietário antes de qualquer reinstalação. Esta sessão não alterou nem manipulou chaves.

## Requisitos da Fase 07E

O proprietário definiu sugestões dinâmicas de clientes e produtos na Nova Venda. Clientes serão pesquisáveis por texto sem distinção de caixa e a seleção deve persistir o `id_cliente`, sem duplicar cadastro. Produtos sugeridos serão somente ativos; selecionar pelo `id_produto` exibe nome e preço cadastrado. Venda nova deve guardar snapshot imutável de nome/preço para não reescrever histórico após edição do catálogo. Descrição livre permanece. A venda deve preparar vários itens, preservando vendas, parcelas, pagamentos, fotos, relatórios, limite FREE de 30 vendas lógicas, Billing 9.1.0/`full_access` e operação offline.

Os critérios e plano de testes estão em [requisitos Fase 07E](FASE07E_REQUISITOS_NOVA_VENDA_V2.md). Esta tarefa não implementou 07E. Cabeçalho de venda lógica/relacionamentos, regras de ajuste financeiro, edição com pagamentos, compatibilidade dos CSVs e schema/backup alvo continuam dependentes das decisões pendentes da arquitetura 07C.
## Homologação posterior — fases 07D e 07E (15/12/2026)

Atualização de status com fonte explicitada: em 15/12/2026, o proprietário confirmou que instalou no Galaxy S22, por atualização e sem desinstalar a prévia anterior, o APK de homologação descrito no relatório 07E, e que os cenários manuais da lista desse relatório passaram. A avaliação de interface e fluxos é RELATADA PELO PROPRIETÁRIO; não equivale a AndroidTest runtime nem a teste formal de migração de banco V1.0.14.

A execução técnica está sustentada pelos logs locais em dist/debug/fase07d-logs-20261215-102108: testDebugUnitTest BUILD SUCCESSFUL, 64 testes, 0 falhas/erros/ignorados; testReleaseUnitTest BUILD SUCCESSFUL, 64 testes, 0 falhas/erros/ignorados; compileDebugAndroidTestKotlin, lintDebug, lintRelease e assembleDebug também BUILD SUCCESSFUL. AndroidTest foi compilado, não executado em runtime.

O APK local dist/debug/VendasSimples_V2_Fase07D_Debug.apk foi conferido: package com.vendassimples.app.v2preview, versionCode 14, versionName 1.0.14, tamanho 7.406.507 bytes, SHA-256 F86963F86D15489FC7C84827BFB9668B39BE5F8023350C368DF2ACCFA076E32C e certificado Debug v2 SHA-256 a02778cc746bdeb375dc9ab85f5157ea506b2ee1764b65296e5771e57942fde4. Build-info associa o artefato ao HEAD-base 83915109ccfc8d3d5a8b280dfa67ff8bd5302352 e à branch feature/v2.0-integracao; o build foi feito com alterações locais, não se deve tratá-lo como binário de um commit limpo. O build-info foi gerado antes da instalação subsequente relatada pelo proprietário.

Essa evidência posterior substitui, para esta execução, o status anterior de matriz e homologação pendentes; não encerra as pendências de migração/backup listadas abaixo nem aprova produção.

### Gate de compatibilidade V1.0.14 → V2.0 — 15/12/2026

Schema 3 e migrações locais até 6 foram auditados estaticamente. Um teste sintético de migração com dados representativos foi adicionado ao conjunto instrumentado, mas não executado. A matriz desta auditoria parou antes dos alvos (AGP 8.9.1 ausente no cache Gradle isolado); AndroidTest runtime não ocorreu. Ver [relatório do gate](GATE_COMPATIBILIDADE_V1.0.14_V2.md). Mantém-se NO-GO para produção.
