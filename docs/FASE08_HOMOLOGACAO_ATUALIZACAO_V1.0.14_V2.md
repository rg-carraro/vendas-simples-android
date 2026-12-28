# Fase 08 — Homologação de atualização V1.0.14 → V2.0

**Etapa:** B — preparação de testes, fixtures, scripts e documentação
**Data:** 15/12/2026
**Worktree / branch / HEAD:** `.worktrees/v2.0-integracao` / `feature/v2.0-integracao` / `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`
**Status:** preparação da Etapa B concluída; compilação bloqueada pelo cache/lock; nenhum AndroidTest runtime ou instalação executado. **V2.0 permanece NO-GO para produção.**

Na Etapa A, o trabalho foi documental e de inspeção. Na Etapa B, foi alterado somente AndroidTest sintético e foram criados scripts/documentação; nenhum código em `app/src/main`, schema, Billing, assinatura ou versão foi alterado. Não instalei APK nem acessei dados reais. As alterações locais existentes foram preservadas.

## A. Inventário de compatibilidade

### Identidade, versão e assinatura

O `app/build.gradle` atual declara `applicationId com.vendassimples.app`, `versionCode 14`, `versionName 1.0.14` e runner AndroidTest próprio. O build type `debug` acrescenta `.v2preview`; não há flavors configurados. Portanto:

| Artefato | Package esperado/observado | Versão observada | Assinatura / utilidade para upgrade oficial |
| --- | --- | --- | --- |
| Aplicativo oficial V1.0.14 | `com.vendassimples.app` (fonte-base) | 14 / 1.0.14 | APK original e certificado distribuído pela Play não encontrados nesta worktree. Autenticidade não comprovada. |
| APKs Debug em `dist/debug` e `app/build/outputs` | `com.vendassimples.app.v2preview` (verificado com `aapt`) | 14 / 1.0.14 nos artefatos registrados | São previews assinadas com certificado Debug. Não podem atualizar o package oficial. Os certificados Debug variam entre artefatos/históricos. |
| APK AndroidTest | `com.vendassimples.app.v2preview.test` | Variante de teste | Instrumenta somente o target Debug preview; não é pacote de atualização. |
| Release candidata V2 | Esperado `com.vendassimples.app` | O código atual ainda declara 14 / 1.0.14 | Nenhum APK/AAB Release V2 está registrado. O certificado efetivo da configuração Release não foi verificado nesta etapa. |

O inventário local de APKs contém previews Debug; nenhum artefato V1.0.14 oficial foi localizado. A evidência de APK mais recente registrada em [ARTIFACT_REGISTRY_V2.md](ARTIFACT_REGISTRY_V2.md) é `VendasSimples_V2_Fase07D_Debug.apk`, hash SHA-256 `F86963F86D15489FC7C84827BFB9668B39BE5F8023350C368DF2ACCFA076E32C`, package `.v2preview`, versionCode 14 e certificado Debug `a02778cc…`. Esse artefato não representa a V1.0.14 instalada pela Play.

O Gradle configura Release a partir de `VENDAS_KEYSTORE_PROPERTIES` ou `keystore.properties` local. O conteúdo/segredos não foram lidos. Não há evidência local de que o certificado Release configurado seja o certificado de assinatura do app distribuído pela Play. Se Play App Signing estiver ativo, uma chave de upload não equivale ao certificado que assina os APKs entregues aos usuários.

**Bloqueio para upgrade autêntico:** o APK Debug tem package diferente e certificado diferente. Além disso, o código V2 atual ainda tem versionCode 14; para uma atualização distribuível sobre a V1.0.14, a candidata precisa ter versionCode maior que 14. Não alterei a versão nesta Etapa A. Não usar `adb install -d`, desinstalação ou limpeza para contornar package, certificado ou versão.

**Obtenção segura dos artefatos:** solicitar ao proprietário um APK/APK set original da V1.0.14 extraído do artefato de produção/Play App Bundle Explorer ou de arquivo de release com procedência verificável. Validar package/version com `aapt`, assinatura com `apksigner verify --print-certs`, SHA-256 do arquivo e comparar o fingerprint do certificado com o certificado de assinatura do app exibido na Play Console. Não reconstruir V1.0.14 a partir do source atual. Para V2, usar somente artefato com package, versionCode e certificado aptos à atualização. Se Play App Signing estiver ativo e a assinatura local não coincidir, a rota para obter um APK entregue com certificado Play poderá exigir distribuição interna pelo Play; isso é uma ação externa e não está autorizada nesta Etapa A.

### Banco e migrações

O HEAD-base `83915109` corresponde à base V1.0.14 inspecionada e declara schema SQLite 3. A worktree local V2 declara schema 6. As migrations observadas em `LocalDatabase.onUpgrade()` são sequenciais:

| Migração | Mudanças observadas |
| --- | --- |
| 3 → 4 | Adiciona `CLIENTES.celular`; cria `PRODUTOS` e índice. |
| 4 → 5 | Cria `FOTOS_PRODUTO`. |
| 5 → 6 | Cria `VENDAS_LOGICAS`, `VENDA_ITENS` e índices. |

O caminho 3→6 não contém backfill de itens para vendas antigas. As tabelas antigas `CLIENTES`, `VENDAS`, `PAGAMENTOS` e `FOTOS_VENDA` permanecem no código; os valores financeiros estão em centavos inteiros, com colunas REAL legadas também presentes. O schema 3 não contém campo separado de desconto nem de status da venda: o status é derivado do calendário/pagamentos; totais legados devem ser comparados sem inventar metadados históricos de desconto.

Não foram encontradas declarações `FOREIGN KEY` nem configuração `PRAGMA foreign_keys`/`setForeignKeyConstraintsEnabled` nos arquivos de banco inspecionados. O schema 6 guarda relacionamentos lógicos entre itens, vendas, produtos, fotos, pagamentos e clientes; a aplicação usa transações e o validador de backup verifica referências. A integridade referencial deve ser verificada como invariantes, sem alterar schema nesta fase.

### Backups, relatórios, Billing e limite FREE

- O formato externo atual de backup é 2; os backups podem declarar schemas 3–6. O código de restauração migra uma cópia recebida 3→4→5→6 e valida novamente antes da substituição. Formatos de metadados 1 e 2 são aceitos pelo validador nas combinações suportadas.
- Backup inclui o banco SQLite e, portanto, BLOBs internos de `FOTOS_VENDA`; licença/entitlement não é incluído no arquivo. Backup/restauração exige `FULL_ACCESS` na implementação atual.
- Há exportadores CSV de vendas e de projeção financeira. PDF é implementado na interface. Os testes existentes usam modelos sintéticos; não há evidência de comparação dessas saídas antes/depois de uma atualização de APK.
- `app/build.gradle` declara Google Play Billing 9.1.0. Não se fará compra real nem se inferirá restauração de `full_access` a partir de teste offline. Compatibilidade de licença Play deve permanecer validação separada.
- O gate FREE conta vendas lógicas; várias parcelas/itens não devem aumentar a contagem. Testes unitários de limite existem, mas ainda falta comparar o estado integrado pré/pós-upgrade com uma base sintética controlada.

## B. Evidência já disponível e limites

O arquivo local `dist/debug/androidtest-suite-completa-v2.txt` termina em `OK (53 tests)`. Ele é evidência de uma execução instrumentada reportada pelo proprietário no emulador Android 15, conforme o pedido desta fase. O arquivo registra o resultado, mas não associa de forma autocontida a execução ao SHA do APK, ao HEAD testado e à identidade/configuração do AVD. A suíte exercita backups/migrações sintéticos; não prova atualização de pacote instalado V1.0.14 para V2.

O teste `testV14Schema3MigrationPreservesRepresentativeFinancialDataset` consta nessa evidência como aprovado. Isso valida o cenário instrumentado de migração da fixture que o teste cria; não é uma instalação in-place do APK oficial.

Os APKs inspecionados nesta worktree foram identificados como Debug Preview `.v2preview`. O inventário do SDK encontrou `adb.exe`, `emulator.exe`, `avdmanager` e imagem API 35; `emulator -list-avds` retornou vazio. Uma inspeção ADB anterior falhou antes de enumerar dispositivos ao tentar criar `\.android` com acesso negado. Não foi confirmado nesta Etapa A que `emulator-5554` corresponda a um AVD descartável. Nenhum comando de instalação foi executado.

## C. Matriz inicial da Fase 08

| Cenário | Pré-condição / dados sintéticos | Resultado esperado | Resultado observado / evidência | Status |
| --- | --- | --- | --- | --- |
| Autenticidade da V1.0.14 | APK original obtido de origem oficial | Package `com.vendassimples.app`, code 14/name 1.0.14 e certificado igual ao certificado distribuído pela Play | Nenhum APK oficial localizado nesta worktree; fontes atuais só provam metadados do source | **PENDENTE / bloqueador** |
| Candidata V2 atualizável | Artefato V2 gerado para package oficial | Mesmo package/certificado da V1; versionCode >14 | Somente APKs `.v2preview`, versionCode 14, Debug; sem Release V2/AAB registrado | **PENDENTE / bloqueador** |
| AVD descartável | AVD dedicado, vazio, API registrada e serial confirmado | Serial `emulator-5554` identificado como o AVD de teste; sem app/dados comerciais | Nenhum AVD listado; serial não confirmado nesta etapa | **PENDENTE** |
| AndroidTest de backup/schema | Fixture sintética V1 schema 3 e runner Debug | Todas as asserções de migração/backup aprovadas | Arquivo de execução registra 53/53; não identifica hash/HEAD do target | **PASSOU com ressalva de proveniência** |
| Atualização in-place | V1 oficial instalada e candidata compatível | Atualiza sem uninstall/data clear; migration 3→6 ocorre no primeiro acesso | Não executado; artefatos compatíveis indisponíveis | **PENDENTE** |
| Clientes e vínculos | Clientes com/sem vendas e nomes semelhantes | IDs, nomes e vínculos preservados; sem vendas fictícias | Fixture unit/instrumental cobre parte do cenário, não no fluxo de update instalado | **PENDENTE** |
| Vendas/parcelas/pagamentos | Vendas simples/parceladas, pagas, parciais e abertas; centavos exatos | IDs, datas, linhas e agregados vendido/recebido/a receber idênticos | Fixture sintética 3→6 aprovada segundo saída 53/53; comparação completa antes/depois da instalação não executada | **PENDENTE** |
| Fotos | BLOBs sintéticos vinculados a vendas | Mesmos bytes e vínculos acessíveis após upgrade | Testes de backup existem; atualização de APK não executada | **PENDENTE** |
| Desconto/histórico de vendas antigas | Totais armazenados no schema legado | Valores finais permanecem iguais; não inventar desconto/item legado | Schema 3 não tem coluna de desconto; sem update real comparado | **PENDENTE** |
| Relatórios e exportações | Mesmo dataset pré/pós, CSV e PDF | Contagens e valores em centavos iguais; nenhuma duplicação/perda | Testes dos exportadores existem; comparação pós-upgrade ausente | **PENDENTE** |
| FREE 30 vendas | Base sintética com 29/30 vendas lógicas e parcelas/itens | Contagem não duplica; bloqueio/permitido conforme regra FREE | Testes unitários existentes; comparação em update instalado não executada | **PENDENTE** |
| FULL_ACCESS/Billing | Estado de entitlement obtido por conta/teste Play autorizado | Sem perda de estado local; Billing 9.1.0 permanece; compra Play não simulada | Configuração de Billing observada; estado licenciado real não verificado | **PENDENTE / gate separado** |
| Backup legado e rejeição | Cópias schema 3/4/5 e inválida, em clone descartável | Restore compatível migra; inválida rejeitada sem substituir base | Suíte instrumentada reporta 53/53, sem identidade completa do APK; teste in-place adicional não executado | **PASSOU no escopo unitário/instrumentado reportado; update pendente** |
| Recuperação de falha | Cópia sintética descartável e falha induzida somente nela | Sem perda da cópia original; rollback verificado | Casos de validação/restore existem; falha durante atualização de APK não demonstrada | **PENDENTE** |
| Integridade relacional schema 6 | Vendas, clientes, itens e fotos sintéticos | Nenhuma referência órfã; FKs atuais e validação explícitas documentadas | Sem FK nativa; rotas e validador identificados; auditoria de upgrade completo pendente | **PENDENTE** |

## D. Riscos e medidas

| Risco | Severidade | Evidência/impacto | Medida preventiva |
| --- | --- | --- | --- |
| Instalar preview achando que representa upgrade oficial | **Crítica** | Debug usa package `.v2preview` e não substitui `com.vendassimples.app` | Bloquear instalação até validar package, código, certificado e hash dos dois artefatos. |
| APK V1 original ausente | **Crítica** | Não há binário V1.0.14 oficial no inventário local | Obter artefato assinado da Play ou arquivo de release verificável; comparar fingerprint da Play Console. |
| Assinatura Release V2 não comprovada | **Crítica** | Configuração Release depende de arquivo local; certificado não registrado | Comparar apenas certificado público com o APK oficial; nunca pedir/exibir chave privada ou senha. Se App Signing diferir, obter artefato entregue pela Play em fluxo interno autorizado. |
| VersionCode V2 continua 14 | **Alta** | Não identifica uma atualização posterior para publicação; pode impedir fluxo de atualização esperado | Definir code >14 e nome adequado em etapa aprovada, antes de gerar artefato de atualização. |
| Serial `emulator-5554` não confirmado | **Alta** | Lista AVD local vazia; ADB previamente falhou antes da listagem | Criar AVD descartável e validar serial, nome, API e estado antes de instalar. Interromper se a identidade não bater. |
| Evidência 53/53 sem vínculo completo a artefato | **Média** | Texto de resultado não fixa SHA/HEAD/AVD | Na próxima execução registrar HEAD, hashes de APK alvo/teste, API, serial/AVD, comando, saída e XML/logcat. |
| Comparação integral indisponível em app oficial não debuggable | **Alta** | IDs/linhas SQLite podem não ser extraíveis por `run-as` em APK de produção | Planejar AVD descartável root-capable com fixture schema 3 sintética e captura offline do DB; se isso não for possível, declarar limite e não alegar comparação integral. |
| Relações sem FK nativa | **Média** | Integridade depende de transações e validações da aplicação/importação | Checar invariantes antes/depois, consultar `PRAGMA integrity_check` e validar referências; não mudar schema nesta fase. |
| Licença confundida com backup/dado offline | **Alta** | Backup exclui entitlement e teste offline não consulta Play | Não restaurar compra nem afirmar validação de `FULL_ACCESS`; manter Billing Play como gate separado. |

## E. Plano proposto para Etapas B/C (aguarda aprovação)

1. **Fechar pré-requisitos de artefato:** obter V1.0.14 original e evidência do certificado distribuído; obter uma candidata V2 que tenha package oficial, versionCode superior a 14 e assinatura compatível. Se não houver essa candidata, interromper o plano de atualização in-place e relatar o bloqueio; não trocar assinatura nem usar Debug Preview.
2. **Preparar ambiente descartável:** configurar AVD dedicado API 35 (ou API aprovada), verificar que `emulator-5554` é exatamente esse AVD, registrar `ro.build.version.sdk`, `ro.kernel.qemu`, nome do AVD e lista de packages. Não conectar Galaxy S22; não instalar até todos os checks de artefato passarem.
3. **Construir dataset sintético V1:** clientes semelhantes e sem venda; vendas com IDs conhecidos, datas, valores em centavos, parcelas pagas/parciais/abertas e BLOBs de foto. Usar schema 3 literal do HEAD-base, sem inserir colunas/recursos posteriores. Se AVD permitir leitura controlada da pasta privada, semear/capturar DB apenas no AVD; caso contrário, usar fluxo de UI/backup e limitar explicitamente o que pode ser comprovado.
4. **Capturar baseline:** fechar a aplicação de teste no AVD, checkpointar/capturar DB e arquivos sintéticos para diretório de evidências fora do repositório; produzir snapshot SQL determinístico de contagens, IDs, colunas, referências, datas e valores inteiros em centavos. Registrar também saídas de relatório/CSV/PDF quando exportáveis. Guardar SHA-256 dos arquivos e snapshots.
5. **Verificar V1 antes do update:** instalar o APK autêntico por sideload somente após assinatura/package/version verificados, sem desinstalação entre versões; abrir V1 e confirmar que o dataset sintético aparece. Não usar conta ou dados comerciais.
6. **Atualizar sem apagar dados:** aplicar somente a candidata compatível com atualização (`adb install -r` para APK universal compatível ou fluxo de APKs/splits assinado pela Play). Sem `uninstall`, `pm clear`, downgrade ou troca de assinatura. Abrir V2 uma vez e registrar sucesso/erro de migração.
7. **Comparar:** capturar o estado pós-upgrade da mesma forma. Exigir schema 6, `integrity_check=ok`, todas as tabelas legadas sem perda, igualdade exata de IDs/datas/vínculos/centavos/BLOBs, nenhuma venda/linha de item criada para venda antiga e nenhuma duplicação. Produtos/FotosProduto/VendasLógicas/VendaItens podem existir vazias para dados antigos.
8. **Validar comportamento:** revisar histórico por cliente, relatórios, CSV/PDF, fotos e pagamento parcial; rodar AndroidTests seguros de backup/validação no mesmo AVD; testar 29/30/31 vendas lógicas em cenário sintético. Rejeitar backup inválido em cópia/AVD separado e comprovar preservação da base original.
9. **Licença/Billing:** confirmar somente invariantes locais e que nenhum upgrade/migração apaga as preferências. Não realizar compra real e não afirmar que o entitlement foi restaurado pela Play. Planejar validação Play Billing separada com autorização própria.
10. **Relatório final:** anexar comandos, `HEAD`, metadados e hashes dos artefatos, modelo/API/serial do AVD, snapshots antes/depois, XMLs e resultados por cenário. Aprovar somente se cada gate tiver evidência rastreável; qualquer item não comprovado fica pendente e mantém NO-GO.

## F. Comandos de inspeção preparados (não executados nesta etapa)

```powershell
$Sdk = '<ANDROID_SDK_ROOT>'
$Aapt = Join-Path $Sdk 'build-tools\36.0.0\aapt.exe'
$Apksigner = Join-Path $Sdk 'build-tools\36.0.0\apksigner.bat'
$Adb = Join-Path $Sdk 'platform-tools\adb.exe'

# Validar V1 original antes de instalar; interromper se package/versão/certificado não conferirem.
$V1 = 'C:\CAMINHO\APROVADO\VendasSimples-V1.0.14.apk'
Get-FileHash -LiteralPath $V1 -Algorithm SHA256
& $Aapt dump badging $V1 | Select-Object -First 1
& $Apksigner verify --verbose --print-certs $V1

# Pré-condição AVD; comandos sempre endereçados ao serial fixado.
& $Adb -s emulator-5554 get-state
& $Adb -s emulator-5554 shell getprop ro.kernel.qemu
& $Adb -s emulator-5554 shell getprop ro.build.version.sdk
& $Adb -s emulator-5554 shell pm list packages
```

O caminho do artefato é placeholder e deve apontar para cópia verificada. Os comandos de instalação/atualização não foram executados nem são autorização para executá-los. Antes de qualquer teste futuro em AVD, o serial precisa identificar o emulador descartável; se ADB continuar falhando ao criar `\.android`, parar e corrigir somente a configuração do ambiente, sem alterar ACLs ou apps do aparelho.

## G. Etapa B — preparação autorizada (15/12/2026)

O proprietário autorizou preparar exclusivamente fixtures, testes, scripts e documentação. Continuam vedados nesta etapa: alteração de `app/src/main`, migrações/schema, Billing, assinatura/versão/pacote, instalação, execução instrumentada, acesso ao Galaxy S22 e publicação.

### Fixture e cobertura automatizada

O AndroidTest `testV14Schema3MigrationPreservesRepresentativeFinancialDataset` já constrói somente dados fictícios em contexto isolado do APK `.test`: clientes com nomes semelhantes e um cliente sem venda; vendas quitadas, parciais e abertas; três parcelas; pagamentos; BLOBs de foto; centavos; e 106 linhas de venda agrupadas em 103 vendas lógicas, exercitando o entorno/acima do limite FREE. A fixture marca `user_version=3` e os campos/schema legados antes de abrir a base pelo `LocalDatabase` atual.

Nesta etapa o teste foi reforçado com uma captura canônica, anterior à migração, das colunas schema 3 de `CLIENTES`, `VENDAS`, `PAGAMENTOS` e `FOTOS_VENDA`. Após migrar para schema 6, compara todas essas linhas integralmente, incluindo IDs, datas, valores, vínculos e bytes de fotos. As asserções já existentes verificam contagens, somas de venda/recebimento/saldo, IDs sem duplicação, cliente sem venda ausente do histórico, banco fonte preservado, integrity_check, catálogo vazio e ausência de itens/cabeçalhos lógicos artificiais. É fixture de migração em banco sintético, não prova de upgrade in-place de APK.

Cobertura existente reutilizada: casos AndroidTest de migração/restauração de schemas 3/4/5, preservação do backup de origem, fotos, rollback/rejeição, pagamentos, e teste unitário de limite 30/31. PDF/CSV têm testes dos respectivos exportadores, mas ainda não existe comparação automatizada das saídas geradas pela mesma base antes/depois de uma instalação atualizada. Essa lacuna permanece para Etapa C.

### Scripts preparados na worktree V2 (não incluídos nesta branch documental)

Os scripts abaixo foram descritos na worktree V2. Os arquivos executáveis não foram copiados para esta branch; os comandos de exemplo mais adiante são contexto histórico e não podem ser executados daqui sem obter os scripts e conferir sua origem.

- `scripts/fase08/Invoke-Fase08Preflight.ps1`: valida hashes, package, versionCode e certificado público dos APKs V1/V2; exige serial ADB explícito no formato emulator; verifica estado QEMU, AVD/API esperados e ausência dos packages oficial/prévia no AVD. Apenas consulta e grava evidência JSON/stdout/stderr; não instala, desinstala, limpa nem altera aplicativo. Falha fechada se qualquer identidade não corresponder.
- `scripts/fase08/Invoke-Fase08SafeAndroidTests.ps1`: lista fechada de testes de backup/migração, serial e nome do AVD obrigatórios, exige QEMU e bloqueia se o package oficial estiver instalado. Sem `-Execute`, só produz um plano read-only; com essa chave, executa um método permitido por vez via `connectedDebugAndroidTest`, que instala o target `.v2preview`/runner no AVD indicado, e registra stdout/stderr/identidade. Não contém `uninstall`, `pm clear`, `phase=final-ui` nem operação no Galaxy S22.
- `scripts/fase08/Compare-Fase08SyntheticSnapshots.ps1`: compara snapshots JSON schema 3 e 6, sem ordenar semanticamente por posição: normaliza registros como JSON e compara os conjuntos completos de clientes, vendas, pagamentos, fotos e IDs de catálogo. Exige collections V2 vazias no baseline schema 3 e no pós-migração para prevenir produtos/itens inventados em vendas antigas. Gera relatório com hashes das fontes e diferenças.

Contrato de cada snapshot: `schemaVersion`; arrays `clients`, `sales`, `payments`, `photos`, `productIds`, `logicalSaleIds`, `saleItemIds`; e `summary` com `salesCount`, `installmentCount`, `salesCents`, `receivedCents`, `openCents`, `freeLogicalSaleCount`. Os objetos de cliente devem conter `id`; vendas devem conter `id`, `clientId`, `parentId`, `saleDate`, `dueDate`, `installmentIndex`, `installmentCount`, `totalCents`, `receivedCents` e `balanceCents`; pagamentos devem conter `id`, `saleId`, `date` e `amountCents`; fotos devem conter `id`, `parentId` e `sha256`. Use exclusivamente IDs e valores sintéticos e datas legadas exatas. O comparador canonicaliza chaves/ordem de registros, exige igualdade integral de cada coleção e resumo, schema 3→6 e ausência de produtos/lógicas/itens fabricados no snapshot pós. Ele não coleta SQLite sozinho; as fontes devem ser exportadas por uma ferramenta/teste isolado e vinculadas às evidências de execução.

### Execução posterior

Não foi executado `Invoke-Fase08Preflight.ps1`: os artefatos V1/V2 exigidos seguem ausentes e não há AVD criado. O script não substitui a verificação humana da procedência do V1 nem a comparação do certificado com o fingerprint de assinatura distribuído pela Play.

Exemplo de pré-checagem depois que os arquivos forem fornecidos e validados, usando diretório de evidência novo/vazio:

```powershell
$Repo = '<REPO_ROOT>'
$Sdk = '<ANDROID_SDK_ROOT>'
$Evidence = Join-Path $env:LOCALAPPDATA 'Android\VendasSimplesV2Gate\preflight-01'
& (Join-Path $Repo 'scripts\fase08\Invoke-Fase08Preflight.ps1') `
  -Serial 'emulator-5554' -ExpectedAvdName 'VendasSimplesV2GateApi35' `
  -V1Apk 'C:\CAMINHO_VERIFICADO\VendasSimples-V1.0.14.apk' `
  -V2Apk 'C:\CAMINHO_VERIFICADO\VendasSimples-V2-Candidate.apk' `
  -ExpectedCertificateSha256 'FINGERPRINT_PUBLICO_SHA256_DE_64_HEX' `
  -EvidenceDirectory $Evidence -Repository $Repo -Sdk $Sdk
```

Exemplo do comparador, somente após gerar os dois snapshots independentes:

```powershell
& (Join-Path $Repo 'scripts\fase08\Compare-Fase08SyntheticSnapshots.ps1') `
  -BeforeJson (Join-Path $Evidence 'schema3-before.json') `
  -AfterJson (Join-Path $Evidence 'schema6-after.json') `
  -ReportPath (Join-Path $Evidence 'comparison.json')
```

Para compilar apenas o código AndroidTest, sem instalar nem executar instrumentação:

```powershell
Set-Location '<REPO_ROOT>'
.\gradlew.bat :app:compileDebugAndroidTestKotlin --offline --no-daemon
```

Para preparar a allowlist sem executar, informe uma pasta nova/vazia e omita `-Execute`. A execução futura fica explicitamente separada e instala somente o target Debug `.v2preview`/APK de teste pelo Gradle no AVD identificado:

```powershell
$EvidenceTests = Join-Path $env:LOCALAPPDATA 'Android\VendasSimplesV2Gate\androidtest-01'
& (Join-Path $Repo 'scripts\fase08\Invoke-Fase08SafeAndroidTests.ps1') `
  -Serial 'emulator-5554' -ExpectedAvdName 'VendasSimplesV2GateApi35' `
  -TestMethod @('testV14Schema3MigrationPreservesRepresentativeFinancialDataset','testRestoreSchema3BackupMigratesOnlyIncomingCopy') `
  -EvidenceDirectory $EvidenceTests -Repository $Repo -Sdk $Sdk
# Só em uma execução futura autorizada no AVD descartável, acrescentar -Execute.
```

### Resultado e bloqueios

Os três scripts passaram análise sintática no Windows PowerShell 5.1 e PowerShell 7. O comparador passou casos comportamentais sintéticos de igualdade e rejeição de diferença financeira. A compilação AndroidTest foi tentada com JBR 21 e `--offline`, mas o Wrapper parou antes de iniciar Gradle por não conseguir criar `<GRADLE_USER_HOME>\wrapper\dists\gradle-8.11.1-bin\...zip.lck`; não alterei ACL/cache nem tentei baixar dependências. Portanto compilação **NÃO EXECUTADA/confirmada**. Não houve execução instrumentada nesta etapa. O SDK anteriormente inspecionado tinha ferramentas Android e imagem API 35, porém a lista local de AVDs estava vazia; não criamos AVD nesta etapa. Permanecem bloqueadores: APK original V1 com origem/certificado comprovados; candidata V2 official package com `versionCode >14` e certificado correspondente; snapshots exportáveis reproduzíveis; AVD descartável identificado; execução runtime e comparação de relatório/exportações.

**Decisão de gate:** fixtures e ferramentas preparadas não aprovam migração nem upgrade in-place. A V2.0 continua **NO-GO para produção**. Etapa C aguarda autorização própria e resolução dos artefatos/ambiente.

## Pré-condições ainda necessárias para a execução de homologação

A Etapa A identificou dois bloqueadores para atualização real: falta o APK original V1.0.14 com assinatura comprovável, e falta uma candidata V2 com package oficial, versionCode >14 e assinatura compatível. A Etapa B está autorizada, mas não inclui obter artefatos por meio de distribuição externa. Se Play App Signing exigir upload para um canal interno para obter APK V2 assinado pelo Google, essa ação externa deverá ser autorizada separadamente.

Até que esses pré-requisitos e os critérios de execução sejam aprovados e cumpridos, a Fase 08 não está aprovada e a V2.0 segue **NO-GO para produção**.

## Complemento da Etapa E — inspeção dos artefatos oficiais (28/12/2026)

Os três arquivos do pedido foram encontrados no diretório informado pelo proprietário. Esta atualização preserva o registro de 15/12 acima. Inspeção somente leitura: sem build, ADB, instalação, assinatura, Console, publicação ou acesso ao Galaxy S22.

| Artefato | Resultado observado |
|---|---|
| `14.apk` | 6.104.883 bytes; SHA-256 `10478205815c18044ef8d1dc5f78e51113c3a84d43d0497120f8dc1068457ac7` (referência coincide); package `com.vendassimples.app`, code 14/name 1.0.14, minSdk 24, targetSdk 36; 931 entradas ZIP sem erro; assinatura v2/v3 e Source Stamp válidas; signer `89:43:9A:37:AC:AF:4D:95:4A:F6:33:A2:4B:3C:6C:4C:A7:4B:F8:9D:F2:11:43:36:88:6C:97:B5:88:9D:F7:6B`. |
| `14.aab` | 5.364.816 bytes; SHA-256 `158da7af0ca10f1e8355e5ae4cc6cc99bddee733b6090c6144e7ab7cd274b8fc` (referência coincide); `jarsigner` `jar verified`, exit 0; certificado upload `CD:90:9D:AE:E8:16:B2:7F:4E:32:13:52:73:62:25:80:BE:F0:73:F1:8A:8D:EB:56:04:F5:24:90:9C:63:C6:9E`. Package/versão vêm do registro histórico associado ao hash; bundletool não estava disponível nesta sessão. |
| `14-archived.apk` | 464.769 bytes; SHA-256 `32325646BF0E0540BDF162F367EFCD542DAAC3F5FA3D5823B1CA97C8CDDBD832` (sem referência); package/código/nome iguais; 22 entradas ZIP; v2/v3 e Source Stamp válidas; signer igual ao APK completo. Recursos `com_android_vending_archive_*` e tamanho indicam representação de arquivamento, não payload integral (inferência estrutural). |

`apksigner lineage` retornou que os dois APKs não contêm linhagem válida. Não há evidência de rotação `89:43…` → `DB:D1…`; os atributos `0xbf940529`/`0x9f06b79c` são metadados v3.2, não rotação. `14.apk` passou verificação estática API 24 (v2) e API 35 (v3). Android 15 pode aceitar update com mesmo signer ou candidata com proof-of-rotation/capability `INSTALLED_DATA`; candidato e update real ainda não existem. Android 12L e anteriores têm limitações v3/v3.1 que devem ser cobertas pela configuração de assinatura escolhida. Referências: [AOSP v3](https://source.android.com/docs/security/features/apksigning/v3), [AOSP v3.1](https://source.android.com/docs/security/features/apksigning/v3-1), [apksigner](https://developer.android.com/tools/apksigner).

**Resultado:** os três arquivos foram encontrados; `14.apk` está íntegro e hashes de APK/AAB conferem com as referências. O signer do APK completo é `89:43…`. Rotação não foi evidenciada. Atualização Android 15 é tecnicamente possível sob compatibilidade de signer/linhagem, mas não homologada. Falta candidata V2 de package oficial com code >14, certificado Play confirmado e execução em AVD descartável; migração, dados, backup, saídas e Billing continuam pendentes. A V2.0 continua **NO-GO**.

## Etapa F — candidata local V2.0 gerada (28/12/2026)

Foi alterado somente `versionCode 14 → 15` e `versionName 1.0.14 → 2.0.0` em `app/build.gradle`; package Release oficial e sufixo `.v2preview` Debug preservados. Gradle Wrapper offline terminou os alvos pedidos com `BUILD SUCCESSFUL`; testes foram forçados com `--rerun-tasks`: 64/64 unitários Debug e Release, compilação AndroidTest aprovada, lint 0 erros (74 avisos Debug, 76 Release), assembleDebug e bundleRelease aprovados.

O AAB `dist/release/VendasSimples_V2.0.0_VC15_HOMOLOGACAO.aab` mede 5.421.910 bytes, SHA-256 `F427C32B9FB11232CF2ED32F0DBF3926FFA9966384E790BBD88B9C8017B7ED1A`; bundletool confirma `com.vendassimples.app`, code 15/name 2.0.0, validate exit 0, ZIP 943 entradas sem erro. `jarsigner` passou e o fingerprint público da chave configurada é o upload cert `CD:90…:C6:9E`. A Debug gerada continua package `.v2preview`.

Nenhum AndroidTest runtime, AVD, upload, instalação ou atualização foi executado. A Console não confirmou se code 15 está livre; o aviso de otimização DEX permanece relato do proprietário. Decisão: candidata local validada; **NO-GO para upload nesta etapa** até confirmar code/track e receber autorização operacional. Produção segue **NO-GO**. Detalhes em [relatório Fase 08F](FASE08F_CANDIDATA_V2_HOMOLOGACAO.md).

## Atualização posterior — Fase 09

O proprietário relata atualização manual V1.0.14→V2.0.0 via Play Store sobre instalação existente, em um telefone Android real não identificado. A Fase 08 permanece histórico técnico e não continha esse runtime. Detalhes, classificação e limites do novo relato estão em [Fase 09](FASE09_HOMOLOGACAO_REAL_V2.md); produção continua NO-GO.
