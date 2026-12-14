# Fase 06E — diagnóstico e tentativa segura do Gradle

**Data:** 07/12/2026
**Worktree/branch:** `.worktrees/v2.0-integracao` / `feature/v2.0-integracao`
**HEAD:** `8def2030eb51bd7e9f6210440058a04c9e3befcc`

## Estado preservado

A branch e o HEAD conferem. A worktree já estava modificada pelas Fases 02–06; as alterações foram preservadas. Nenhum processo foi encerrado, nenhum lock/cache foi apagado ou alterado, nenhuma ACL foi modificada, e nenhum APK anterior foi sobrescrito.

## Processo e lock

- PID **1772**: não encontrado.
- PID **1876**: permanece como `java.exe`, processo do JBR, sessão 2. `Get-CimInstance Win32_Process` para consultar `CommandLine` retornou **Acesso negado**; a finalidade continua sem confirmação. Não foi encerrado.
- Lock exato: `C:\Users\rgcar\.gradle\wrapper\dists\gradle-8.11.1-bin\bpt9gzteqjrbo1mjrsomdt32c\gradle-8.11.1-bin.zip.lck`.
- `icacls` mostra para `DESKTOP-OJ478ES\CodexSandboxUsers` somente `(RX)` herdado no lock e diretório; `DESKTOP-OJ478ES\rgcar`, `SYSTEM` e Administradores têm `(F)`. Isso comprova que o contexto de execução deste agente não tem escrita no arquivo/diretório. Não comprova que o PID 1876 detenha o lock.
- O lock existe com tamanho zero. O diretório contém `gradle-8.11.1`, `gradle-8.11.1-bin.zip.lck` e `gradle-8.11.1-bin.zip.ok`.
- A distribuição 8.11.1 instalada localmente foi chamada diretamente, sem Wrapper; o processo Gradle inicia sob o JBR sem reproduzir `native-platform.dll`.

## Tentativas sem destruição

1. `gradlew.bat help --offline`, com `JAVA_HOME` do JBR e `GRADLE_USER_HOME=C:\Users\rgcar\.gradle`: falhou antes do Gradle, ao abrir o `.zip.lck` com `AccessDeniedException`.
2. Execução direta de Gradle 8.11.1, com `GRADLE_USER_HOME` gravável na worktree e `GRADLE_RO_DEP_CACHE=C:\Users\rgcar\.gradle\caches`: Gradle iniciou; `help --offline` falhou ao resolver o marker `com.android.application:com.android.application.gradle.plugin:8.9.1`.
3. O cache contém o JAR `com.android.tools.build:gradle:8.9.1` e Kotlin Gradle Plugin 2.2.20, mas não o diretório do marker AGP. Foi tentada resolução local via init script temporário em `.gradle-task/fase06e-plugin-resolution.init.gradle`, mapeando o ID Android ao módulo AGP 8.9.1 sem mudar versões nem arquivos versionados. Mesmo assim, Gradle não resolveu o módulo no modo offline. O init script permanece no diretório de trabalho local; não alterou o projeto versionado.

## Matriz e APK

Como não foi possível configurar o projeto, os seguintes itens ficam **NÃO EXECUTADOS** nesta fase: `testDebugUnitTest --rerun-tasks`, `testReleaseUnitTest --rerun-tasks`, `compileDebugAndroidTestKotlin`, `lintDebug`, `lintRelease`, `assembleDebug`, reexecução do caso `VENCIDO`, comparação renovada dos totais CSV com `FinancialProjection` e geração do APK `dist/debug/VendasSimples_V2_Fase06E_Debug.apk`. Sem aprovação final. Os resultados 52/52 em XML e a fixture da Fase 06 continuam sendo evidência histórica anterior, não desta etapa.

## Bloqueio e próxima ação

O Wrapper não pode criar/abrir o lock sob as permissões do sandbox; não há autorização para alterar ACL. A execução direta contorna o Wrapper, mas o cache offline acessível não fornece os metadados/marker de plugin que permitam resolver AGP 8.9.1. Não usar cache diferente ou versão diferente, nem baixar dependências sem autorização.

Para continuar sem alterar permissões: executar pelo usuário Windows proprietário (`rgcar`) após fechar normalmente Android Studio/Gradle correspondente, usando JBR e o cache padrão; começar com `gradlew.bat help --offline`. Se faltar artefato, apresentar lista e pedir autorização antes de rede. Depois da matriz aprovada, validar CSV, gerar/verificar APK Debug e homologar SAF/Excel e fluxos em dispositivo autorizado; AndroidTest runtime, SAF/Excel real, upgrade oficial e Billing Play continuam pendentes.
