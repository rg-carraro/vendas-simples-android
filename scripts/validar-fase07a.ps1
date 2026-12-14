$ErrorActionPreference = 'Stop'

$repo = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Set-Location -LiteralPath $repo

$identity = (& whoami).Trim()
if ($identity -notmatch '\\rgcar$' -or $identity -match 'CodexSandbox') {
    throw "Execute este script no PowerShell Windows normal do proprietário rgcar. Identidade atual: $identity"
}

$branch = (& git branch --show-current).Trim()
$head = (& git rev-parse HEAD).Trim()
if ($branch -ne 'feature/v2.0-integracao') { throw "Branch incorreta: $branch" }
if ($head -ne '8def2030eb51bd7e9f6210440058a04c9e3befcc') { throw "HEAD mudou: $head. Revise a base antes de executar." }

$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
if (-not (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) { throw "JBR não encontrado: $env:JAVA_HOME" }
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'C:\Users\rgcar\.gradle'
if (-not (Test-Path $env:GRADLE_USER_HOME)) { throw "Cache Gradle não encontrado: $env:GRADLE_USER_HOME" }

$destination = Join-Path $repo 'dist\debug\VendasSimples_V2_Fase07A_Debug.apk'
$buildInfoPath = "$destination.build-info.txt"
if (Test-Path $destination) { throw "Destino já existe; nenhum arquivo será sobrescrito: $destination" }
if (Test-Path $buildInfoPath) { throw "Manifesto já existe; nenhum arquivo será sobrescrito: $buildInfoPath" }

$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$logDir = Join-Path $repo "dist\debug\fase07a-logs-$stamp"
New-Item -ItemType Directory -Path $logDir | Out-Null
$utf8Bom = [System.Text.UTF8Encoding]::new($true)
$sourceStatus = (& git status --short --branch | Out-String).TrimEnd()
$sourceDiff = (& git diff --name-only | Out-String).TrimEnd()

function Invoke-CapturedProcess {
    param(
        [Parameter(Mandatory = $true)][string]$FileName,
        [Parameter(Mandatory = $true)][string]$Arguments,
        [Parameter(Mandatory = $true)][string]$LogName
    )

    $startInfo = New-Object System.Diagnostics.ProcessStartInfo
    $startInfo.FileName = $FileName
    $startInfo.Arguments = $Arguments
    $startInfo.WorkingDirectory = $repo
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true
    $startInfo.StandardOutputEncoding = [System.Text.Encoding]::UTF8
    $startInfo.StandardErrorEncoding = [System.Text.Encoding]::UTF8
    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $startInfo
    try {
        if (-not $process.Start()) { throw "Não foi possível iniciar $FileName." }
        $stdoutTask = $process.StandardOutput.ReadToEndAsync()
        $stderrTask = $process.StandardError.ReadToEndAsync()
        $process.WaitForExit()
        $stdout = $stdoutTask.GetAwaiter().GetResult()
        $stderr = $stderrTask.GetAwaiter().GetResult()
        $exitCode = $process.ExitCode
    }
    finally { $process.Dispose() }

    [System.IO.File]::WriteAllText((Join-Path $logDir "$LogName.stdout.log"), $stdout, $utf8Bom)
    [System.IO.File]::WriteAllText((Join-Path $logDir "$LogName.stderr.log"), $stderr, $utf8Bom)
    [System.IO.File]::WriteAllText((Join-Path $logDir "$LogName.log"), "[stdout]`r`n$stdout`r`n[stderr]`r`n$stderr", $utf8Bom)
    if ($stderr.Length -gt 0) { Write-Warning "$LogName emitiu stderr; conteúdo preservado no diretório de logs." }
    if ($exitCode -ne 0) {
        $details = if ($stderr.Length -gt 0) { $stderr } else { $stdout }
        throw "$LogName falhou (exit code $exitCode):`r`n$details`r`nLogs: $logDir"
    }
    [pscustomobject]@{ StdOut = $stdout; StdErr = $stderr; ExitCode = $exitCode }
}

function Invoke-GradleTarget {
    param([Parameter(Mandatory = $true)][string]$Task)
    $safeName = $Task.TrimStart(':').Replace(':', '-')
    $wrapper = Join-Path $repo 'gradlew.bat'
    $gradleArgs = "--offline --console=plain --rerun-tasks $Task"
    $commandLine = '""{0}" {1}"' -f $wrapper, $gradleArgs
    $cmd = $env:ComSpec
    if (-not $cmd) { $cmd = Join-Path $env:SystemRoot 'System32\cmd.exe' }
    Write-Host "`n=== .\gradlew.bat $gradleArgs ==="
    $null = Invoke-CapturedProcess -FileName $cmd -Arguments "/d /s /c $commandLine" -LogName $safeName
}

@(':app:testDebugUnitTest', ':app:testReleaseUnitTest', ':app:compileDebugAndroidTestKotlin', ':app:lintDebug', ':app:lintRelease', ':app:assembleDebug') |
    ForEach-Object { Invoke-GradleTarget -Task $_ }

function Read-TestSummary {
    param([Parameter(Mandatory = $true)][string]$Variant)
    $directory = Join-Path $repo "app\build\test-results\$Variant"
    $files = @(Get-ChildItem -LiteralPath $directory -Filter 'TEST-*.xml' -File)
    if ($files.Count -eq 0) { throw "XML JUnit ausente: $directory" }
    $cases = [System.Collections.Generic.List[System.Xml.XmlElement]]::new()
    foreach ($file in $files) {
        [xml]$xml = Get-Content -LiteralPath $file.FullName -Raw
        foreach ($case in $xml.SelectNodes('//testcase')) { $cases.Add($case) }
    }
    $failures = @($cases | Where-Object { $_.SelectSingleNode('./failure') }).Count
    $errors = @($cases | Where-Object { $_.SelectSingleNode('./error') }).Count
    $skipped = @($cases | Where-Object { $_.SelectSingleNode('./skipped') }).Count
    [pscustomobject]@{ Variant = $Variant; Tests = $cases.Count; Failures = $failures; Errors = $errors; Skipped = $skipped; Cases = $cases }
}

$debug = Read-TestSummary -Variant 'testDebugUnitTest'
$release = Read-TestSummary -Variant 'testReleaseUnitTest'
foreach ($summary in @($debug, $release)) {
    if ($summary.Tests -eq 0 -or $summary.Failures -or $summary.Errors -or $summary.Skipped) {
        throw "$($summary.Variant) não aprovado: testes=$($summary.Tests), falhas=$($summary.Failures), erros=$($summary.Errors), ignorados=$($summary.Skipped). Logs: $logDir"
    }
    foreach ($testName in @(
        'dashboardMetricsSeparateSaleDueAndGlobalBalancesWithoutDuplicatingInstallments',
        'dashboardMetricsAreZeroWhenThereAreNoSalesOrDueInstallments',
        'paymentsAreGroupedByTheirActualPaymentMonthOnce'
    )) {
        $found = @($summary.Cases | Where-Object Name -EQ $testName)
        if ($found.Count -ne 1) { throw "Teste financeiro ausente ou duplicado em $($summary.Variant): $testName" }
    }
}

$androidTestCompileLog = Join-Path $logDir 'app-compileDebugAndroidTestKotlin.log'
if (-not (Select-String -LiteralPath $androidTestCompileLog -Pattern '^BUILD SUCCESSFUL' -Quiet)) {
    throw 'O log de compileDebugAndroidTestKotlin não confirma BUILD SUCCESSFUL.'
}

foreach ($variant in @('debug', 'release')) {
    $lintXml = Join-Path $repo "app\build\reports\lint-results-$variant.xml"
    if (-not (Test-Path $lintXml)) { throw "Relatório lint ausente: $lintXml" }
    [xml]$lint = Get-Content -LiteralPath $lintXml -Raw
    $issues = @($lint.SelectNodes('//issue'))
    $errors = @($issues | Where-Object severity -EQ 'Error').Count
    if ($errors -gt 0) { throw "lint$variant reporta $errors erros." }
    Set-Variable -Name "lint$variant" -Value ([pscustomobject]@{
        Errors = $errors
        Warnings = @($issues | Where-Object severity -EQ 'Warning').Count
        Issues = $issues.Count
    })
}

$apkSource = Join-Path $repo 'app\build\outputs\apk\debug\app-debug.apk'
if (-not (Test-Path $apkSource)) { throw "APK Debug da montagem ausente: $apkSource" }
$outputMetadata = Get-Content (Join-Path $repo 'app\build\outputs\apk\debug\output-metadata.json') -Raw | ConvertFrom-Json
if ($outputMetadata.applicationId -cne 'com.vendassimples.app.v2preview' -or
    $outputMetadata.elements[0].versionCode -ne 14 -or $outputMetadata.elements[0].versionName -cne '1.0.14') {
    throw 'output-metadata.json diverge do package/versão esperados.'
}

$sdk = $env:ANDROID_SDK_ROOT
if (-not $sdk) { $sdk = $env:ANDROID_HOME }
if (-not $sdk) {
    $localProperties = Join-Path $repo 'local.properties'
    if (Test-Path $localProperties) {
        $line = Get-Content $localProperties | Where-Object { $_ -match '^sdk\.dir=' } | Select-Object -First 1
        if ($line) { $sdk = ($line -replace '^sdk\.dir=', '').Replace('\\', '\') }
    }
}
if (-not $sdk) { throw 'ANDROID_SDK_ROOT, ANDROID_HOME ou sdk.dir não identificados.' }
$buildTools = Get-ChildItem (Join-Path $sdk 'build-tools') -Directory | Sort-Object { try { [version]$_.Name } catch { [version]'0.0' } } -Descending
$aapt = $buildTools | ForEach-Object { Join-Path $_.FullName 'aapt.exe' } | Where-Object { Test-Path $_ } | Select-Object -First 1
$apksigner = $buildTools | ForEach-Object { Join-Path $_.FullName 'apksigner.bat' } | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $aapt -or -not $apksigner) { throw "aapt/apksigner não encontrados em $sdk\build-tools" }

function Assert-ApkBadging {
    param([Parameter(Mandatory = $true)][string]$Badging)

    $package = [regex]::Match($Badging, "(?m)^package: name='([^']+)' versionCode='([^']+)' versionName='([^']*)'")
    if (-not $package.Success -or
        $package.Groups[1].Value -cne 'com.vendassimples.app.v2preview' -or
        $package.Groups[2].Value -cne '14' -or
        $package.Groups[3].Value -cne '1.0.14') {
        throw "Metadados inesperados no APK: $(($Badging -split '\r?\n' | Select-Object -First 2) -join ' | ')"
    }

    $expectedLabel = 'Vendas Simples — Prévia V2'
    $labelFields = [regex]::Matches($Badging, "(?m)^application-label(?:-[A-Za-z0-9-]+)?:'([^'\r\n]*)'\s*$")
    foreach ($field in $labelFields) {
        if ($field.Groups[1].Value -ceq $expectedLabel) {
            return [pscustomobject]@{
                Package = $package.Groups[1].Value
                VersionCode = $package.Groups[2].Value
                VersionName = $package.Groups[3].Value
                LabelField = $field.Value.Substring(0, $field.Value.IndexOf(':'))
                Label = $field.Groups[1].Value
            }
        }
    }
    throw "Rótulo Debug inesperado no APK; nenhum campo application-label genérico ou localizado contém o valor exato '$expectedLabel'."
}

$aaptResult = Invoke-CapturedProcess -FileName $aapt -Arguments ('dump badging "{0}"' -f $apkSource) -LogName 'apk-badging'
$badging = $aaptResult.StdOut
[System.IO.File]::WriteAllText((Join-Path $logDir 'apk-badging.txt'), $badging, $utf8Bom)
[System.IO.File]::WriteAllText((Join-Path $logDir 'aapt-stderr.log'), $aaptResult.StdErr, $utf8Bom)
$apkMetadata = Assert-ApkBadging -Badging $badging

$apksignerCmd = $env:ComSpec
if (-not $apksignerCmd) { $apksignerCmd = Join-Path $env:SystemRoot 'System32\cmd.exe' }
$signArgs = '""{0}" verify --verbose --print-certs "{1}""' -f $apksigner, $apkSource
$signature = (Invoke-CapturedProcess -FileName $apksignerCmd -Arguments "/d /s /c $signArgs" -LogName 'apksigner-verify').StdOut
if ($signature -notmatch 'Verified using v2 scheme \(APK Signature Scheme v2\): true' -or
    $signature -notmatch 'CN=Android Debug') { throw "Assinatura Debug v2 não confirmada:`r`n$signature" }

New-Item -ItemType Directory -Path (Split-Path $destination) -Force | Out-Null
Copy-Item -LiteralPath $apkSource -Destination $destination
$sourceHash = (Get-FileHash -LiteralPath $apkSource -Algorithm SHA256).Hash
$hash = (Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash
if ($hash -cne $sourceHash) { throw 'Hash do APK copiado diverge do APK montado.' }
$size = (Get-Item -LiteralPath $destination).Length
$certificateSummary = ($signature -split '\r?\n' | Where-Object { $_ -match 'certificate SHA-256 digest' } | Select-Object -First 1)

$report = @(
    'Fase 07A — dashboard financeiro simplificado'
    "Data/hora: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')"
    "Usuário: $identity"
    "Branch: $branch"
    "HEAD-base: $head"
    "JAVA_HOME: $env:JAVA_HOME"
    "GRADLE_USER_HOME: $env:GRADLE_USER_HOME"
    "Debug tests: $($debug.Tests); falhas=$($debug.Failures); erros=$($debug.Errors); ignorados=$($debug.Skipped)"
    "Release tests: $($release.Tests); falhas=$($release.Failures); erros=$($release.Errors); ignorados=$($release.Skipped)"
    "lintDebug: erros=$($lintdebug.Errors); avisos=$($lintdebug.Warnings)"
    "lintRelease: erros=$($lintrelease.Errors); avisos=$($lintrelease.Warnings)"
    'compileDebugAndroidTestKotlin: BUILD SUCCESSFUL (compilação; runtime AndroidTest não executado por este script)'
    'assembleDebug: BUILD SUCCESSFUL'
    "Package/version: $($apkMetadata.Package) / $($apkMetadata.VersionCode) / $($apkMetadata.VersionName)"
    "Rótulo: $($apkMetadata.Label) ($($apkMetadata.LabelField))"
    "APK: $destination"
    "Tamanho: $size bytes"
    "SHA-256: $hash"
    "Assinatura: APK v2 Debug; $certificateSummary"
    'Arquivos versionados modificados antes do build:'
    $sourceDiff
    'Status Git antes do build:'
    $sourceStatus
    "Logs: $logDir"
)
[System.IO.File]::WriteAllLines($buildInfoPath, $report, $utf8Bom)
$report | Write-Host
Write-Host "`nFASE 07A VALIDADA: $destination"
