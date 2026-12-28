# Preparação de AndroidTest isolado e integridade referencial — V2.0

**Data:** 15/12/2026
**Worktree / branch / HEAD:** `.worktrees/v2.0-integracao` / `feature/v2.0-integracao` / `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`
**Estado do gate:** **NO-GO**. Esta auditoria é documental; nenhum AndroidTest, ADB, emulador ou dispositivo foi executado/iniciado nesta tarefa.

## 1. Isolamento e efeitos dos AndroidTests

O `app/build.gradle` declara `applicationId com.vendassimples.app`, sufixo Debug `.v2preview` e runner `com.example.controlevendas.BackupInstrumentationRunner`. Assim, os IDs efetivos desta configuração são:

| Componente | Application ID |
| --- | --- |
| Release (não usar neste roteiro) | `com.vendassimples.app` |
| Debug alvo | `com.vendassimples.app.v2preview` |
| APK instrumentado | `com.vendassimples.app.v2preview.test` |

O runner recebe `BackupTestContext` para `BackupInstrumentedTests`: DB, arquivos/cache e nomes de preferências são direcionados a espaço de teste. `prepare()` exige que o package do contexto termine em `.test` e remove os dados desses nomes/caminhos de teste. A pasta base, contudo, é o cache do contexto alvo; não equivale a um usuário Android ou pacote separado. Segurança operacional depende de um AVD descartável e vazio.

O runner também tem a rota `-e phase=final-ui`, que inicia `FinalUiInstrumentedTests`. Essa classe pode abrir `MainActivity` com o contexto alvo e alterar preferências do app alvo; a restauração é feita no encerramento normal e não é garantida se o processo falhar. Métodos com banco sintético substituem a referência da Activity, mas isso não torna toda a suíte segura para dados reais. **Não executar `final-ui`, `connectedAndroidTest` sem filtro, nem qualquer teste no Galaxy S22 ou no pacote oficial.** O roteiro abaixo filtra métodos existentes de `BackupInstrumentedTests`; interrompa se runner/classe mudarem.

Os métodos em `BackupInstrumentedTests` criam vendas, clientes, produtos, pagamentos, arquivos e backups sintéticos no `BackupTestContext`; os testes de persistência/reinício também fecham e reabrem o banco sintético. `testV14Schema3MigrationPreservesRepresentativeFinancialDataset` cria um arquivo de banco schema 3 sintético e abre uma cópia de trabalho migrável no namespace de teste. Os métodos podem remover esses artefatos de teste durante `prepare()`; não devem apontar para dados de negócio.

### Fixture sintética de schema 3

O teste monta `CLIENTES`, `VENDAS`, `PAGAMENTOS`, `FOTOS_VENDA`, `SYNC_DIRTY` e `SYNC_DELETIONS`, os índices observados no HEAD-base V1.0.14, e define `user_version=3`. Popula clientes (inclusive um sem venda), compras parceladas, estados pago/parcial/pendente, pagamentos, fotos e mais de cem linhas para exercitar IDs/contagens. Após migrar, verifica schema 6, integridade SQLite, IDs/contagens/associações, agregados vendido/recebido/pendente, fotos, ausência de histórico fictício/itens fabricados e bytes da cópia-fonte inalterados.

É uma fixture representativa criada do zero, não um banco real. Asserções não são um snapshot linha a linha de todos os campos/datas/parcelas. O teste existe localmente, mas não foi executado; portanto schema 3→6 permanece **não validado em runtime**.

## 2. Integridade referencial no schema 6

As tabelas acrescentadas gradualmente são `PRODUTOS` (schema 4), `FOTOS_PRODUTO` (schema 5), `VENDAS_LOGICAS` e `VENDA_ITENS` (schema 6). Relações observadas:

| Relação lógica | Proteção atual observada |
| --- | --- |
| `FOTOS_PRODUTO.id_produto` → `PRODUTOS.id_produto` | Salvamento/edição transacional; sem FK nativa. |
| `VENDA_ITENS.id_produto` → `PRODUTOS.id_produto` (nullable para descrição livre) | Venda verifica produto ativo e grava snapshot; sem FK nativa. |
| `VENDA_ITENS.id_venda_pai` → `VENDAS_LOGICAS.id_venda_pai` | Cabeçalho e itens gravados em transação; exclusão remove filhos; sem FK nativa. |
| `VENDAS_LOGICAS.id_venda_pai` → grupo em `VENDAS.id_venda_pai` | Criação junta cabeçalho/parcelas em transação; coluna da tabela legada não é chave única adequada para FK 1:N. |
| `VENDAS.id_cliente` → `CLIENTES.id_cliente` | Resolução por ID/nome na venda; relacionamento legado também sem FK. |
| `PAGAMENTOS.id_venda` → `VENDAS.id_venda`; `FOTOS_VENDA.id_venda_pai` → parcelas/grupo | Exclusão de venda remove pagamentos/fotos na transação; sem FK nativa. |

`PRAGMA integrity_check` detecta corrupção estrutural SQLite, não referências órfãs. `BackupValidator` executa consultas explícitas para relações de vendas lógicas, itens, produtos/fotos, clientes, pagamentos e fotos ao importar/restaurar. Isso protege a fronteira de backup, mas não substitui enforcement geral para toda gravação. Um caller com ID inexistente pode potencialmente inserir pagamento órfão; as rotas normais e a validação de importação reduzem, mas não eliminam, esse risco.

**Recomendação de menor risco agora:** manter schema 6 sem alteração tardia; executar e registrar verificações de invariantes nas rotas e nos backups. FK nativa requer projeto separado de schema 7: revisar unicidade do pai lógico, reconstrução de tabelas antigas, `PRAGMA foreign_keys`, migração de bancos 3–6, restauração e rollback. Não adicionar constraints nesta tarefa.

## 3. Cobertura e lacunas pós-migração

| Área | Evidência automatizada encontrada | Lacuna para o gate |
| --- | --- | --- |
| Clientes/vendas/IDs históricos | Fixture schema 3 preparada com cliente sem vendas e vínculos; testes de clientes e vendas sintéticas | Execução runtime pendente; não cobre cada campo por comparação integral. |
| Parcelas/pagamentos parciais | Fixture e testes de restore verificam múltiplas parcelas, pagamentos e totais | Expandir comparação de datas/IDs/valores de cada parcela e executar em AVD. |
| Fotos/referências | Fotos de venda/produto e BLOBs históricos cobertos por testes de persistência/backup | Schema guarda BLOBs; não foram identificadas URIs/arquivos externos nessas tabelas. Validar bytes após migração/restauração ampla. |
| Relatório financeiro | Agregados consultados por `getRelatorio()` no teste sintético | Não há comparação end-to-end antes/depois da tela/relatório com fixture migrada. |
| CSV | Testes unitários de `SalesCsvExporter` e `FinancialProjectionCsvExporter` | Não exportam a mesma base migrada para comparar linhas/totais antes/depois. |
| PDF | Implementação existente; AndroidTest verifica identidade/renderização de modelo sintético | Não valida PDF gerado a partir do relatório após migração. |
| FREE 30 vendas | Teste unitário de limite 30/31 e AndroidTest de venda com vários itens como uma venda | Falta exercitar a fixture migrada e confirmar gate integrado na venda seguinte. |
| Backup/restauração | Casos para schemas 3/4/5, fotos, rejeições/rollback e cópia de entrada | Restore schema 3 com dataset amplo da fixture representativa ainda não está coberto/rodado como caso combinado. |

Billing 9.1.0 e `full_access` têm verificações locais simuladas/estáticas; compra real, restauração Play e Console não são comprovadas por estes AndroidTests.

## 4. SDK e AVD neste ambiente

SDK observado em `<ANDROID_SDK_ROOT>`. `adb.exe` e `emulator.exe` existem nesse SDK; a listagem de AVDs pelo executável retornou vazia. Imagem API 35 `system-images;android-35;google_apis_playstore_ps16k;x86_64` está presente. `cmdline-tools\latest\bin\avdmanager.bat` e `sdkmanager.bat` não foram encontrados. Há pasta histórica `%USERPROFILE%\.android\avd\Pixel_9.avd` sem configuração AVD completa; não reutilizar nem inicializar essa pasta.

**Rechecagem para a Fase 08 (15/12/2026):** `avdmanager.bat` e `sdkmanager.bat` agora existem nesses caminhos; a lista de AVD continua vazia. A observação anterior de ferramentas ausentes descreve a inspeção daquela etapa. Nenhum AVD foi criado nesta rechecagem.

Uma tentativa ADB anterior falhou criando `\.android` (`Permission denied`) antes de enumerar dispositivos. O roteiro abaixo define `ANDROID_USER_HOME` e `ANDROID_AVD_HOME` exclusivos para evitar depender desse caminho. Os comandos são preparados, não executados nesta tarefa.

### 4.1 Verificar SDK e ferramentas (PowerShell)

```powershell
$Sdk = '<ANDROID_SDK_ROOT>'
$Adb = Join-Path $Sdk 'platform-tools\adb.exe'
$Emulator = Join-Path $Sdk 'emulator\emulator.exe'
$AvdManager = Join-Path $Sdk 'cmdline-tools\latest\bin\avdmanager.bat'
$SdkManager = Join-Path $Sdk 'cmdline-tools\latest\bin\sdkmanager.bat'
$Image = Join-Path $Sdk 'system-images\android-35\google_apis_playstore_ps16k\x86_64'

[pscustomobject]@{
  Adb = Test-Path $Adb
  Emulator = Test-Path $Emulator
  AvdManager = Test-Path $AvdManager
  SdkManager = Test-Path $SdkManager
  Api35Image = Test-Path $Image
}
if (Test-Path $Emulator) { & $Emulator -list-avds }
```

Na rechecagem da Fase 08, as ferramentas de linha de comando estão presentes. A criação de AVD continua fora da preparação documental; não baixar pacotes implicitamente e não mexer no Galaxy S22.

### 4.2 Criar um AVD descartável (somente após autorização para etapa de execução)

Use um diretório novo e dedicado. O script falha se já existir qualquer parte do destino; não use `-force` e não escolha `Pixel_9`.

```powershell
$ErrorActionPreference = 'Stop'
$Sdk = '<ANDROID_SDK_ROOT>'
$AvdManager = Join-Path $Sdk 'cmdline-tools\latest\bin\avdmanager.bat'
$Emulator = Join-Path $Sdk 'emulator\emulator.exe'
$RunRoot = Join-Path $env:LOCALAPPDATA 'Android\VendasSimplesV2GateApi35-20261215'
$UserHome = Join-Path $RunRoot 'android-user-home'
$AvdHome = Join-Path $RunRoot 'avd'
$AvdName = 'VendasSimplesV2GateApi35'
$ImagePackage = 'system-images;android-35;google_apis_playstore_ps16k;x86_64'

if (-not (Test-Path $AvdManager)) { throw "Instale Android SDK Command-line Tools (latest): $AvdManager" }
if (-not (Test-Path (Join-Path $Sdk 'system-images\android-35\google_apis_playstore_ps16k\x86_64'))) { throw 'Imagem API 35 ausente; instalar explicitamente pelo SDK Manager antes de continuar.' }
if (Test-Path $RunRoot) { throw "Destino já existe; escolha um nome novo sem apagar dados: $RunRoot" }
New-Item -ItemType Directory -Path $RunRoot | Out-Null
New-Item -ItemType Directory -Path $UserHome | Out-Null
New-Item -ItemType Directory -Path $AvdHome | Out-Null
$env:ANDROID_USER_HOME = $UserHome
$env:ANDROID_AVD_HOME = $AvdHome
'no' | & $AvdManager create avd --name $AvdName --package $ImagePackage
if ($LASTEXITCODE -ne 0) { throw "avdmanager falhou: $LASTEXITCODE" }
& $Emulator -list-avds
```

### 4.3 Iniciar AVD e executar apenas testes seguros selecionados

Este roteiro usa porta fixa para deixar o serial explícito. O `-wipe-data` atinge somente o AVD recém-criado acima. Antes dos testes, confirma que o package oficial não está instalado. Execute do diretório da worktree. `--offline` evita baixar dependências; se cache/AGP não estiverem disponíveis, pare e registre o bloqueio, sem retirar `--offline` automaticamente.

```powershell
$ErrorActionPreference = 'Stop'
$Repo = '<REPO_ROOT>'
$Sdk = '<ANDROID_SDK_ROOT>'
$Adb = Join-Path $Sdk 'platform-tools\adb.exe'
$Emulator = Join-Path $Sdk 'emulator\emulator.exe'
$RunRoot = Join-Path $env:LOCALAPPDATA 'Android\VendasSimplesV2GateApi35-20261215'
$env:ANDROID_USER_HOME = Join-Path $RunRoot 'android-user-home'
$env:ANDROID_AVD_HOME = Join-Path $RunRoot 'avd'
$env:ANDROID_SERIAL = 'emulator-5554'
$AvdName = 'VendasSimplesV2GateApi35'
$LogDir = Join-Path $Repo 'dist\debug\androidtest-v2gate-20261215'
New-Item -ItemType Directory -Path $LogDir -Force | Out-Null

Start-Process -FilePath $Emulator -ArgumentList @('-avd',$AvdName,'-port','5554','-no-snapshot','-wipe-data','-no-snapshot-save','-no-boot-anim') -WindowStyle Hidden
& $Adb -s $env:ANDROID_SERIAL wait-for-device
$Deadline = (Get-Date).AddMinutes(5)
do {
  Start-Sleep -Seconds 2
  $Boot = (& $Adb -s $env:ANDROID_SERIAL shell getprop sys.boot_completed 2>$null | Out-String).Trim()
} while ($Boot -ne '1' -and (Get-Date) -lt $Deadline)
if ($Boot -ne '1') { throw 'AVD não concluiu boot em 5 minutos.' }
$Packages = & $Adb -s $env:ANDROID_SERIAL shell pm list packages
if ($Packages -match 'package:com\.vendassimples\.app$') { throw 'Package oficial detectado no AVD; interrompendo.' }
& $Adb -s $env:ANDROID_SERIAL shell getprop ro.build.version.sdk | Set-Content (Join-Path $LogDir 'api-level.txt')
& $Adb -s $env:ANDROID_SERIAL shell pm list packages | Set-Content (Join-Path $LogDir 'packages-before.txt')

Set-Location $Repo
$Tests = @(
  'testV14Schema3MigrationPreservesRepresentativeFinancialDataset',
  'testRestoreSchema3BackupMigratesOnlyIncomingCopy',
  'testRestoreSchema4BackupMigratesToSchema6WithoutChangingProducts',
  'testRestoreSchema5BackupMigratesToSchema6AndKeepsCatalogPhoto',
  'testRestorePreservesInstallmentsPaymentsPhotosAndLicense'
)
$TestSource = Join-Path $Repo 'app\src\androidTest\java\com\example\controlevendas\BackupInstrumentedTests.kt'
foreach ($TestName in $Tests) {
  if (-not (Select-String -Path $TestSource -Pattern "fun $TestName\(" -Quiet)) { throw "Método não encontrado no fonte: $TestName" }
}
foreach ($TestName in $Tests) {
  $Log = Join-Path $LogDir "$TestName.log"
  .\gradlew.bat :app:connectedDebugAndroidTest --offline --no-daemon `
    -Pandroid.injected.device.serial=$env:ANDROID_SERIAL `
    "-Pandroid.testInstrumentationRunnerArguments.test=$TestName" 2>&1 |
    Tee-Object -FilePath $Log
  $GradleExit = $LASTEXITCODE
  if ($GradleExit -ne 0) { throw "AndroidTest falhou: $TestName (exit $GradleExit). Consulte $Log" }
}
```

O projeto requer configuração local de assinatura em `app/build.gradle` mesmo para tarefas de teste; preserve `VENDAS_KEYSTORE_PROPERTIES`/`keystore.properties` conforme ambiente do proprietário. Não imprimir nem registrar credenciais.

Os métodos acima são de `BackupInstrumentedTests`; o runner aplica o filtro exato de método antes de invocá-los. Não use `phase=final-ui`. Após esses casos passarem, ampliar para métodos de backup/migração específicos de interesse, um filtro por execução. Não executar `connectedReleaseAndroidTest`.

### 4.4 Relatórios e evidências

```powershell
$Repo = '<REPO_ROOT>'
$Sdk = '<ANDROID_SDK_ROOT>'
$Adb = Join-Path $Sdk 'platform-tools\adb.exe'
$Serial = 'emulator-5554'
$RunRoot = Join-Path $env:LOCALAPPDATA 'Android\VendasSimplesV2GateApi35-20261215'
$env:ANDROID_USER_HOME = Join-Path $RunRoot 'android-user-home'
$env:ANDROID_AVD_HOME = Join-Path $RunRoot 'avd'
$Results = Join-Path $Repo 'app\build\outputs\androidTest-results\connected\debug'
$Reports = Join-Path $Repo 'app\build\reports\androidTests\connected\debug'
Get-ChildItem $Results -Recurse -Filter '*.xml' -ErrorAction SilentlyContinue | Select-Object FullName,LastWriteTime
Get-ChildItem $Reports -Recurse -ErrorAction SilentlyContinue | Select-Object FullName,LastWriteTime
$XmlFiles = Get-ChildItem $Results -Recurse -Filter '*.xml' -ErrorAction SilentlyContinue
if (-not $XmlFiles) { throw "Nenhum XML AndroidTest encontrado em $Results" }
$XmlFiles | Select-String -Pattern 'failures="[1-9]|errors="[1-9]|<failure|<error' -ErrorAction SilentlyContinue
```

Preserve XML/HTML, logs por teste, serial/API, packages antes/depois e commit/HEAD testado. Uma execução aprovada exige exit code zero, cada XML sem failures/errors/skips inesperados, métodos previstos presentes e evidência de que o target foi `.v2preview`. Em falha, guardar logcat e relatório; não repetir em dados reais. Parar somente o emulador dedicado com `adb -s emulator-5554 emu kill`. Não remover o diretório de evidências automaticamente.

## 5. Critérios de aprovação do gate

1. Ferramentas e imagem verificadas; AVD dedicado sem dados do proprietário e package oficial ausente.
2. AndroidTests runtime selecionados aprovados em Debug; confirmar XMLs, IDs de pacote e ausência de erro/crash.
3. Migrar fixture schema 3 representativa e restaurar backup schema 3 sem alteração da origem; conferir IDs, clientes sem venda, vendas, parcelas, pagamentos, fotos e totais antes/depois.
4. Cobrir migrations/restores suportados de schemas 4/5, backup novo schema 6, rollback de arquivo inválido e persistência dos BLOBs.
5. Validar projeção/relatório e CSV/PDF com a mesma base sintética migrada; comprovar igualdade de totais e ausência de duplicação.
6. Verificar FREE 30/31 e venda com vários itens como uma venda lógica, incluindo o gate integrado na criação seguinte.
7. Resolver a estratégia de integridade referencial. Qualquer schema 7 exige plano/migração/testes próprios; até lá, invariantes de aplicação e validação de backup precisam de cobertura demonstrada.
8. Atualizar documentação com evidências da execução atual. Build anterior, AndroidTest compilado, teste manual relatado e AVD preparado não satisfazem runtime nem liberam produção.

Até todos os gates relevantes serem concluídos, a classificação continua **NO-GO para produção**.
