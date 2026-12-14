$ErrorActionPreference = 'Stop'

$repo = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Set-Location -LiteralPath $repo

$identity = (& whoami).Trim()
if ($identity -notmatch '\\rgcar$' -or $identity -match 'CodexSandbox') {
    throw "Execute este script no PowerShell normal do proprietário rgcar. Identidade atual: $identity"
}

$branch = (& git branch --show-current).Trim()
$head = (& git rev-parse HEAD).Trim()
if ($branch -ne 'feature/v2.0-integracao') { throw "Branch incorreta: $branch" }
if ($head -ne '8def2030eb51bd7e9f6210440058a04c9e3befcc') { throw "HEAD mudou: $head. Revise a base antes de executar." }

$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
if (-not (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) { throw "JBR não encontrado em $env:JAVA_HOME" }
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'C:\Users\rgcar\.gradle'
if (-not (Test-Path $env:GRADLE_USER_HOME)) { throw "GRADLE_USER_HOME não encontrado: $env:GRADLE_USER_HOME" }

$destination = Join-Path $repo 'dist\debug\VendasSimples_V2_Fase06F_Debug.apk'
$buildInfoPath = "$destination.build-info.txt"
if (Test-Path $destination) { throw "Destino já existe; não será sobrescrito: $destination" }
if (Test-Path $buildInfoPath) { throw "Manifesto já existe; não será sobrescrito: $buildInfoPath" }

$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$logDir = Join-Path $repo "dist\debug\fase06f-logs-$stamp"
New-Item -ItemType Directory -Path $logDir -Force | Out-Null

function Invoke-GradleTask {
    param(
        [Parameter(Mandatory = $true)][string]$Task,
        [switch]$Rerun
    )

    $safeName = $Task.TrimStart(':').Replace(':', '-')
    $arguments = @('--offline', '--console=plain')
    if ($Rerun) { $arguments += '--rerun-tasks' }
    $arguments += $Task
    Write-Host "`n=== .\gradlew.bat $($arguments -join ' ') ==="

    $wrapperPath = Join-Path $repo 'gradlew.bat'
    $commandLine = '""{0}" {1}"' -f $wrapperPath, ($arguments -join ' ')
    $startInfo = New-Object System.Diagnostics.ProcessStartInfo
    $startInfo.FileName = $env:ComSpec
    if (-not $startInfo.FileName) { $startInfo.FileName = Join-Path $env:SystemRoot 'System32\cmd.exe' }
    $startInfo.Arguments = "/d /s /c $commandLine"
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
        if (-not $process.Start()) { throw "Não foi possível iniciar o Wrapper para $Task." }
        $stdoutTask = $process.StandardOutput.ReadToEndAsync()
        $stderrTask = $process.StandardError.ReadToEndAsync()
        $process.WaitForExit()
        $stdout = $stdoutTask.GetAwaiter().GetResult()
        $stderr = $stderrTask.GetAwaiter().GetResult()
        $exitCode = $process.ExitCode
    }
    finally {
        $process.Dispose()
    }

    $stdoutPath = Join-Path $logDir "$safeName.stdout.log"
    $stderrPath = Join-Path $logDir "$safeName.stderr.log"
    $combinedPath = Join-Path $logDir "$safeName.log"
    $utf8Bom = [System.Text.UTF8Encoding]::new($true)
    [System.IO.File]::WriteAllText($stdoutPath, $stdout, $utf8Bom)
    [System.IO.File]::WriteAllText($stderrPath, $stderr, $utf8Bom)
    $combined = "[stdout]`r`n$stdout`r`n[stderr]`r`n$stderr"
    [System.IO.File]::WriteAllText($combinedPath, $combined, $utf8Bom)

    if ($stdout.Length -gt 0) { [Console]::Out.Write($stdout) }
    if ($stderr.Length -gt 0) { [Console]::Error.Write($stderr) }
    if ($exitCode -ne 0) {
        $details = if ($stderr.Length -gt 0) { $stderr } else { $stdout }
        throw "Gradle falhou em $Task (exit code $exitCode). Saída do processo:`r`n$details`r`nLogs: $combinedPath"
    }
}

$sourceStatus = (& git status --short --branch | Out-String).TrimEnd()
$sourceDiff = (& git diff --name-only | Out-String).TrimEnd()

Invoke-GradleTask -Task 'help'
Invoke-GradleTask -Task ':app:testDebugUnitTest' -Rerun
Invoke-GradleTask -Task ':app:testReleaseUnitTest' -Rerun
Invoke-GradleTask -Task ':app:compileDebugAndroidTestKotlin' -Rerun
Invoke-GradleTask -Task ':app:lintDebug' -Rerun
Invoke-GradleTask -Task ':app:lintRelease' -Rerun
Invoke-GradleTask -Task ':app:assembleDebug' -Rerun

function Read-TestSummary {
    param([Parameter(Mandatory = $true)][string]$Variant)
    $directory = Join-Path $repo "app\build\test-results\$Variant"
    $files = @(Get-ChildItem -LiteralPath $directory -Filter 'TEST-*.xml' -File)
    if ($files.Count -eq 0) { throw "XMLs JUnit ausentes: $directory" }
    $tests = 0; $failures = 0; $errors = 0; $skipped = 0
    $testCases = [System.Collections.Generic.List[System.Xml.XmlElement]]::new()
    foreach ($file in $files) {
        [xml]$xml = Get-Content -LiteralPath $file.FullName -Raw
        foreach ($case in $xml.SelectNodes('//testcase')) {
            $tests++
            if ($case.SelectSingleNode('./failure')) { $failures++ }
            if ($case.SelectSingleNode('./error')) { $errors++ }
            if ($case.SelectSingleNode('./skipped')) { $skipped++ }
            $testCases.Add($case)
        }
    }
    [pscustomobject]@{ Variant=$Variant; Tests=$tests; Failures=$failures; Errors=$errors; Skipped=$skipped; Cases=$testCases }
}

$debug = Read-TestSummary -Variant 'testDebugUnitTest'
$release = Read-TestSummary -Variant 'testReleaseUnitTest'
if ($debug.Failures -or $debug.Errors -or $debug.Skipped) { throw "Debug unit tests não estão todos aprovados: $($debug | Select-Object Tests,Failures,Errors,Skipped | ConvertTo-Json -Compress)" }
if ($release.Failures -or $release.Errors -or $release.Skipped) { throw "Release unit tests não estão todos aprovados: $($release | Select-Object Tests,Failures,Errors,Skipped | ConvertTo-Json -Compress)" }

$csvTestNames = @(
    'exportsOnlyDueMonthAndKeepsOneLinePerInstallment',
    'emptyMonthYearTurnAndRepeatedSnapshotRemainStable',
    'bomExcelPtBrAndUnicodeRoundTrip',
    'overdueStatusMatchesTheExistingInstallmentState'
)
foreach ($variant in @($debug, $release)) {
    foreach ($testName in $csvTestNames) {
        $matches = @($variant.Cases | Where-Object Name -EQ $testName)
        if ($matches.Count -ne 1) { throw "Teste $testName ausente ou duplicado em $($variant.Variant)." }
        if ($matches[0].SelectSingleNode('./failure') -or $matches[0].SelectSingleNode('./error') -or $matches[0].SelectSingleNode('./skipped')) {
            throw "Teste CSV/status não passou: $testName em $($variant.Variant)."
        }
    }
}

$apkSource = Join-Path $repo 'app\build\outputs\apk\debug\app-debug.apk'
if (-not (Test-Path $apkSource)) { throw "APK de build ausente: $apkSource" }
New-Item -ItemType Directory -Path (Split-Path $destination) -Force | Out-Null
Copy-Item -LiteralPath $apkSource -Destination $destination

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

# Use a UTF-8 decoder for aapt's native output instead of PowerShell's OEM code page.
$aaptInfo = New-Object System.Diagnostics.ProcessStartInfo
$aaptInfo.FileName = $aapt
$aaptInfo.Arguments = 'dump badging "{0}"' -f $destination
$aaptInfo.WorkingDirectory = $repo
$aaptInfo.UseShellExecute = $false
$aaptInfo.CreateNoWindow = $true
$aaptInfo.RedirectStandardOutput = $true
$aaptInfo.RedirectStandardError = $true
$aaptInfo.StandardOutputEncoding = [System.Text.Encoding]::UTF8
$aaptInfo.StandardErrorEncoding = [System.Text.Encoding]::UTF8
$aaptProcess = New-Object System.Diagnostics.Process
$aaptProcess.StartInfo = $aaptInfo
try {
    if (-not $aaptProcess.Start()) { throw 'Não foi possível iniciar aapt dump badging.' }
    $aaptStdoutTask = $aaptProcess.StandardOutput.ReadToEndAsync()
    $aaptStderrTask = $aaptProcess.StandardError.ReadToEndAsync()
    $aaptProcess.WaitForExit()
    $badging = $aaptStdoutTask.GetAwaiter().GetResult()
    $aaptStderr = $aaptStderrTask.GetAwaiter().GetResult()
    $aaptExitCode = $aaptProcess.ExitCode
}
finally {
    $aaptProcess.Dispose()
}
$utf8Bom = [System.Text.UTF8Encoding]::new($true)
[System.IO.File]::WriteAllText((Join-Path $logDir 'apk-badging.txt'), $badging, $utf8Bom)
[System.IO.File]::WriteAllText((Join-Path $logDir 'aapt-stderr.log'), $aaptStderr, $utf8Bom)
if ($aaptExitCode -ne 0) { throw "aapt falhou (exit code $aaptExitCode): $aaptStderr`r`n$badging" }
if ($aaptStderr.Length -gt 0) { Write-Warning "aapt emitiu stderr (exit code zero); conteúdo preservado em $(Join-Path $logDir 'aapt-stderr.log')." }
$apkMetadata = Assert-ApkBadging -Badging $badging

$signature = (& $apksigner verify --verbose --print-certs $destination 2>&1 | Out-String)
if ($LASTEXITCODE -ne 0) { throw "apksigner verify falhou: $signature" }
if ($signature -notmatch 'Verified using v2 scheme \(APK Signature Scheme v2\): true') { throw 'Assinatura APK v2 não confirmada.' }

$sha = (Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash
$size = (Get-Item -LiteralPath $destination).Length
$report = @(
    'Fase 06F — build Windows do proprietário'
    "Data/hora: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')"
    "Usuário: $identity"
    "Branch: $branch"
    "HEAD: $head"
    "JAVA_HOME: $env:JAVA_HOME"
    "GRADLE_USER_HOME: $env:GRADLE_USER_HOME"
    "Debug tests: $($debug.Tests); falhas=$($debug.Failures); erros=$($debug.Errors); ignorados=$($debug.Skipped)"
    "Release tests: $($release.Tests); falhas=$($release.Failures); erros=$($release.Errors); ignorados=$($release.Skipped)"
    'CSV/VENCIDO: exportsOnlyDueMonthAndKeepsOneLinePerInstallment; emptyMonthYearTurnAndRepeatedSnapshotRemainStable; bomExcelPtBrAndUnicodeRoundTrip; overdueStatusMatchesTheExistingInstallmentState — executados e aprovados nas duas variantes.'
    "APK: $destination"
    "Tamanho: $size bytes"
    "SHA-256: $sha"
    "Badging: $($apkMetadata.Package) / $($apkMetadata.VersionCode) / $($apkMetadata.VersionName) / $($apkMetadata.LabelField): $($apkMetadata.Label)"
    "Badging bruto UTF-8: $(Join-Path $logDir 'apk-badging.txt')"
    "Assinatura Debug: $($signature.Trim() -replace '\r?\n', '; ')"
    'Arquivos versionados modificados na origem do build:'
    $sourceDiff
    'Estado Git completo na origem do build:'
    $sourceStatus
    "Logs: $logDir"
)
$report | Set-Content -LiteralPath $buildInfoPath -Encoding utf8
$report | Write-Host
Write-Host "`nBUILD/APK CHECKS PASSED: $destination"
