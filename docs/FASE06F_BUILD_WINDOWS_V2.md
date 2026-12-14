# Fase 06F — build na sessão Windows do proprietário

**Data:** 07/12/2026
**Worktree/branch observada:** `.worktrees/v2.0-integracao` / `feature/v2.0-integracao`
**HEAD:** `8def2030eb51bd7e9f6210440058a04c9e3befcc`

## Resultado desta sessão

A tentativa foi interrompida na verificação, sem iniciar build. `whoami` retornou `desktop-oj478es\codexsandboxoffline`; esta sessão não é a sessão normal Windows de `rgcar`. A ACL de `C:\Users\rgcar\.gradle` concede ao grupo CodexSandboxUsers leitura/execução, enquanto a conta `rgcar` tem controle total. O JBR e o Wrapper 8.11.1 existem, mas o processo desta sessão não pode escrever no lock do Wrapper. Conforme instrução, não repeti as tentativas de build nesse sandbox.

Branch e HEAD conferem. O status já continha alterações locais da V2.0; elas foram preservadas. Não houve alteração funcional, alteração de ACL, remoção de lock/cache, encerramento de processo, download, teste, build ou APK.

## Execução manual preparada

O script [validar-fase06f.ps1](../scripts/validar-fase06f.ps1) foi criado para execução manual no PowerShell normal do usuário `rgcar`. Ele:

1. Recusa rodar fora da conta `rgcar`, em branch diferente ou HEAD diferente.
2. Define `JAVA_HOME` para o JBR e `GRADLE_USER_HOME` para o cache padrão.
3. Executa `help --offline`, os seis alvos da matriz e força nova execução das tarefas, sem downloads.
4. Soma testes dos XMLs JUnit e confirma os quatro casos de CSV/status, incluindo `overdueStatusMatchesTheExistingInstallmentState` (`VENCIDO`) nas variantes Debug e Release.
5. Só após a matriz aprovada copia para um nome de APK novo, sem sobrescrever destino existente; valida pacote, rótulo, versão, assinatura APK v2, tamanho e SHA-256. Não instala o APK.
6. Grava logs e um manifesto de build em um diretório novo sob `dist/debug`.

O script passou pela análise sintática do parser PowerShell nesta sessão; **não foi executado** por exigir a sessão do proprietário. O usuário deve abrir PowerShell como `rgcar`, navegar até a worktree indicada e executar:

```powershell
Set-Location 'C:\Users\rgcar\git\vendas-simples-android\.worktrees\v2.0-integracao'
.\scripts\validar-fase06f.ps1
```

O script não muda arquivos de projeto ou versões. Se o Wrapper ou alguma dependência continuar indisponível no modo offline, ele para na primeira falha; nenhum APK Fase 06F será criado.

## Testes, CSV e APK

Na sessão Codex atual, todos os alvos e cenários são **NÃO EXECUTADOS**. O teste `VENCIDO`, as verificações CSV e os valores calculados pela `FinancialProjection` dependem da execução manual. O APK `dist/debug/VendasSimples_V2_Fase06F_Debug.apk` ainda não existe e não foi gerado. Não reutilizar XMLs ou APKs das fases anteriores como evidência desta fase.

## Conferência posterior dos artefatos manuais — 08/12/2026

Na primeira busca não foram encontrados logs `fase06f-logs-*`, manifesto `.build-info.txt` ou APK nomeado para a fase. Durante a correção posterior do script apareceu `dist/debug/fase06f-logs-20261208-003357/help.log`: comprova `:help --offline` com `BUILD SUCCESSFUL` e uma tarefa executada. O proprietário informou que o script então parou com ParserError no rótulo, antes dos alvos restantes. Não há logs de testes/lint/build ou APK. Assim, somente `help` está comprovado nesta tentativa; os seis alvos da matriz, CSV e APK Fase06F continuam **NÃO EXECUTADOS/NÃO COMPROVADOS**.

Os arquivos XML encontrados em `app/build/test-results` têm timestamp de 07/12/2026 19:18 (Debug) e 19:18 (Release, últimos segundos); totalizam 52 casos por variante, zero falhas/erros/ignorados. O XML `FinancialProjectionCsvExporterTest` contém somente os três casos de exportação e **não contém** `overdueStatusMatchesTheExistingInstallmentState`; esses XMLs são anteriores e não provam execução do teste VENCIDO nesta fase.

Os relatórios lint têm timestamp de 07/12/2026 19:10:43 e registram 0 erros/66 avisos Debug e 0/68 Release; não são relatórios desta execução. `app/build/outputs/apk/debug/app-debug.apk` e `dist/debug/VendasSimples_V2_Fase06_Debug.apk` têm ambos 7.495.029 bytes, timestamp 07/12/2026 19:15:56 e SHA-256 `2386F1B491987D34F75FE04383937E212EE7B6A38FBF31FAE4C4628E7CB287F3`. São o mesmo APK anterior, não o APK Fase06F. O arquivo `dist/debug/VendasSimples_V2_Fase06F_Debug.apk` e seu manifesto não existem.

Foi localizado um log de daemon Gradle sob `.gradle-task`, mas ele não registra os alvos Fase06F nem a execução do script; não é evidência suficiente para atualizar o resultado da matriz.

## Correção de compatibilidade do script — 08/12/2026

O proprietário informou que Windows PowerShell interpretou incorretamente os caracteres do rótulo e apresentou erros de parsing nas expressões de manifesto. Inspeção confirmou que o script estava em UTF-8 sem BOM. O arquivo agora está em UTF-8 com BOM, compatível com leitura de acentos/em dash no Windows PowerShell 5.1. Foram substituídas as strings regex aninhadas com aspas duplas por regex entre aspas simples nas expressões de split/replace do resumo; isso elimina a ambiguidade sintática que também causava erros derivados nas linhas seguintes. A comparação exata do package/label, a verificação da assinatura e as demais validações permanecem iguais.

Análise sintática somente (sem execução do script/build): PowerShell 7.6.10 **PASSOU, zero erros**; Windows PowerShell 5.1 **PASSOU, zero erros**. Foram inspecionadas explicitamente as linhas 126, 148, 149, 150 e 152 após a edição. A matriz e o APK continuam pendentes da execução manual pelo proprietário.

## Correção da captura stdout/stderr — 08/12/2026

O relato posterior do proprietário identificou `NativeCommandError` na invocação nativa com `2>&1` sob `$ErrorActionPreference = 'Stop'`. A função agora inicia `cmd.exe` via `System.Diagnostics.Process`, redireciona stdout e stderr separadamente e lê os dois fluxos de forma assíncrona para evitar bloqueio. Grava arquivos `.stdout.log`, `.stderr.log` e o log combinado por alvo; ambos os fluxos são exibidos, inclusive stderr quando o exit code é zero. O status é decidido pelo `Process.ExitCode`; em código diferente de zero, a função lança exceção com o exit code, stderr (ou stdout quando stderr está vazio) e caminho do log combinado. `cmd.exe` preserva o código de saída do `.bat` (comprovado com wrapper simulado retornando 23).

Harness temporário, sem Gradle: **PASSOU** em Windows PowerShell 5.1 e PowerShell 7. Cobriu stdout/stderr capturados, stderr não vazio com exit code 0 sem `NativeCommandError`, logs separados/combinado e exit code 23 propagado com mensagem real. O harness ficou em `%TEMP%` e foi removido após a verificação. Os parsers 5.1/7 também continuam sem erros. A matriz real e APK seguem pendentes.

## Investigação da falha `VENCIDO` — 08/12/2026

O proprietário informou execução real no Windows: `help --offline` passou com Gradle 8.11.1; `:app:testDebugUnitTest --rerun-tasks` concluiu 53 testes e falhou em um. A soma dos 12 XMLs Debug disponíveis confirma 53 testes, 1 falha, 0 erros e 0 ignorados. O XML `app/build/test-results/testDebugUnitTest/TEST-com.example.controlevendas.FinancialProjectionCsvExporterTest.xml`, timestamp `2026-12-08T14:20:37Z`, confirma 4 casos na classe, 1 falha e 3 aprovados. Os três aprovados cobrem exportação por competência/valores, mês vazio e virada/repetição, e BOM/UTF-8/Unicode/escaping. O caso `overdueStatusMatchesTheExistingInstallmentState` esperava `VENCIDO`, mas recebeu `PAGO PARCIALMENTE`; stack trace aponta `FinancialProjectionCsvExporterTest.kt:117`.

Causa comprovada na fixture: o helper forma o vencimento usando dia 15. O caso selecionava competência `2026-12`, portanto o vencimento era `2026-12-15`, mas passava `todayIso = 2026-12-07`, uma data anterior. Pela ordem do código, saldo não quitado e vencimento futuro resultam corretamente em `PAGO PARCIALMENTE`. A tela também prioriza quitação, depois vencimento, depois pagamento parcial; o exportador aplica a mesma precedência e compara strings ISO `yyyy-MM-dd`, sem conversão de fuso. Os centavos não participam da classificação além da comparação de quitação.

Correção mínima no teste: preservar competência e vencimento, avançando a data fixa do caso para `2026-12-20`. Com vencimento em 15/12 e saldo em aberto, a expectativa `VENCIDO` torna-se coerente e determinística. O exportador, regras financeiras, fixtures dos demais casos e script de validação permanecem inalterados. A correção ainda **não foi reexecutada** nesta sessão: `whoami` é `desktop-oj478es\codexsandboxoffline` e o cache padrão pertence ao ambiente Windows do proprietário. Portanto, o teste corrigido, a matriz completa, APK e aprovação da Fase 06F continuam pendentes. Reexecutar no PowerShell normal do proprietário:

```powershell
Set-Location 'C:\Users\rgcar\git\vendas-simples-android\.worktrees\v2.0-integracao'
.\scripts\validar-fase06f.ps1
```

O XML acima comprova a execução anterior e sua falha; não prova a execução da fixture corrigida. Não há aprovação da matriz nem APK novo nesta etapa.

## Reexecução Windows e conferência do APK — 08/12/2026

O proprietário informou que a execução posterior chegou a `:app:assembleDebug` e recebeu `BUILD SUCCESSFUL` (32 tarefas executadas), mas o script encerrou com “Rótulo Debug inesperado no APK.” A pasta de logs `dist/debug/fase06f-logs-20261208-113846` contém logs de sucesso para os seis alvos; `help` também passou. XMLs JUnit com timestamps Debug `2026-12-08T14:40:40` e Release `2026-12-08T14:42:26` somam **53/53 aprovados em cada variante**, zero falhas/erros/ignorados. `overdueStatusMatchesTheExistingInstallmentState` passou em ambas as variantes; os quatro testes CSV/status passaram em ambas. `compileDebugAndroidTestKotlin` passou; isso comprova compilação, não execução instrumentada. Lint passou sem erros, com 66 avisos Debug e 68 Release. Os logs Gradle incluem avisos de APIs Java depreciadas.

O APK já copiado pelo script para `dist/debug/VendasSimples_V2_Fase06F_Debug.apk` é idêntico ao `app/build/outputs/apk/debug/app-debug.apk` produzido nessa execução (SHA-256 igual). `aapt` do Build Tools 37.0.0 leu `application-label:'Vendas Simples — Prévia V2'`, `application-label-pt:'Vendas Simples — Prévia V2'` e `application-label-pt-BR:'Vendas Simples — Prévia V2'`. O package é `com.vendassimples.app.v2preview`, versionCode 14 e versionName `1.0.14`. `apksigner verify` passou: assinatura APK v2, certificado `C=US, O=Android, CN=Android Debug`, fingerprint SHA-256 `413dc97b411355b68d9a6bab11c2bfda5a5a4f77c2ac82cd20b1cc3fae2f4563`. Tamanho: 7.343.275 bytes; SHA-256: `837D0282D396E20061D597332F400E678FC91F6A0E85050856E30612DB49E37E`. Nenhuma instalação ocorreu. A saída bruta de badging e de assinatura foi preservada em [evidências da conferência](../dist/debug/fase06f-apk-review-20261208/).

O APK e o rótulo estão corretos; a falha foi um falso negativo do verificador. A versão anterior capturava saída nativa diretamente no pipeline PowerShell e exigia somente a linha genérica `application-label`. A execução que falhou não salvou a saída bruta de `aapt`, portanto não é possível provar retrospectivamente se naquele processo houve decodificação de caracteres ou variação no campo retornado. Na conferência atual, a saída contém tanto o campo genérico quanto os localizados e o teste da comparação antiga também passa em PowerShell 5.1; assim, não atribuímos a falha original a uma causa de codificação específica sem evidência.

Correção aplicada exclusivamente em `scripts/validar-fase06f.ps1`: captura `.NET Process` com decodificação UTF-8 explícita para stdout/stderr, gravação do badging bruto nos logs e comparação ordinal/case-sensitive do rótulo exato em qualquer campo `application-label` ou localizado. Package, versionCode e versionName continuam exigindo valores exatos. Casos de verificação genérico correto, localizado `pt-BR`, Unicode exato, rótulo incorreto e package incorreto passaram em PowerShell 5.1 e PowerShell 7; a validação do APK real também passou nos dois. A assinatura continua sendo verificada por `apksigner`, separadamente.

A matriz e o APK foram conferidos usando os logs, XMLs e artefato da execução Windows; não foi necessário recompilar ou repetir os seis alvos. O script completo ainda não terminou com seu resumo/manifesto padrão, pois a execução original parou antes deles; sua validação específica foi exercitada em ambos os PowerShells e os metadados do APK real foram aprovados. Os logs originais não registram o diff completo da worktree usado no build; a base observada é o HEAD `8def2030eb51bd7e9f6210440058a04c9e3befcc`, com alterações locais preexistentes. Não sobrescrever ou reconstruir o APK já validado.

## Próximas pendências de homologação

Após script bem-sucedido, registrar quantidades/avisos e verificar o APK gerado. Em aparelho autorizado, homologar a ação SAF, leitura em Excel pt-BR, tema/tela e fluxos instrumentados. Permanecem pendentes a matriz de atualização oficial V1.0.14 → V2.0.0 e Billing real no pacote comercial; build Debug `.v2preview` não os comprova.
