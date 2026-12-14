# Fase 06C — recuperação do Gradle e build final

**Data:** 07/12/2026
**Worktree/branch:** `.worktrees/v2.0-integracao` / `feature/v2.0-integracao`
**HEAD:** `8def2030eb51bd7e9f6210440058a04c9e3befcc`
**Estado inicial:** alterações existentes das Fases 02–06 preservadas; nenhum reset, checkout, commit ou publicação.

## Inspeção e evidências

- Confirmados branch e HEAD solicitados. A worktree está modificada por alterações preexistentes da V2.0; a listagem completa está no status Git local.
- Wrapper fixa Gradle 8.11.1 e SHA-256; JBR existe em `C:\Program Files\Android\Android Studio\jbr`. `JAVA_HOME` estava vazio no processo inicial.
- Cache padrão existente: `C:\Users\rgcar\.gradle`; contém distribuição Wrapper 8.11.1, além de diretórios de cache Gradle 8.11.1/9.0.0. O AGP 8.9.1 está presente em `caches/modules-2/files-2.1/com.android.tools.build/gradle/8.9.1` (correção da inferência de ausência feita no relatório 06B).
- Também foram encontrados artefatos/caches de bibliotecas AndroidX, Billing, Google Material, JUnit e Kotlin. A inspeção de diretórios não prova que toda a árvore transitiva/de metadados esteja íntegra e pronta para build offline.
- O cache isolado incompleto usado na tentativa 06B não estava mais presente no início desta etapa. A única distribuição padrão inspecionada fica em `C:\Users\rgcar\.gradle`.

## Tentativa de recuperação

1. Foi tentado `gradlew.bat --stop` com `GRADLE_USER_HOME` isolado na worktree. Como ali não havia distribuição Wrapper, o wrapper tentou baixar Gradle 8.11.1; foi interrompido imediatamente. A rede negou conexão; nenhum download terminou.
2. Foi tentado `--stop` chamando diretamente o Gradle 8.11.1 já instalado no cache padrão, com JBR e `GRADLE_USER_HOME` padrão. Falhou antes de executar a tarefa: `Could not initialize native services; Failed to load native library 'native-platform.dll'`.
3. Permanecem dois processos `java.exe` no mesmo usuário e sessão, PIDs **1772** (iniciado 19:03:07) e **1876** (19:39:22), ambos usando o JBR do Android Studio. Na Fase 06B, locks de cache Gradle (`fileContent.lock`, `fileHashes.lock`) foram observados em uso. A consulta de linha de comando/identidade via CIM foi negada, então não foi possível atribuir cada PID a uma instância Gradle específica.
4. Nenhum processo foi encerrado. É necessária autorização explícita antes de finalizar esses PIDs, conforme pedido. O `--stop` seguro não funcionou nas duas configurações tentadas.

## Resultado e bloqueio

Esta etapa foi interrompida antes de `gradlew.bat help --offline` ou de qualquer alvo da matriz. O cache padrão contém AGP 8.9.1, então a conclusão da Fase 06B de que AGP estava ausente era válida somente para o cache isolado; a causa atual de bloqueio é que não foi possível liberar o cache padrão com segurança enquanto o comando Gradle direto falha na inicialização nativa. Não se tentou alterar permissões, remover locks, apagar cache, alterar versões nem baixar dependências.

| Verificação | Resultado na Fase 06C |
|---|---|
| `gradlew.bat help --offline` | NÃO EXECUTADO; `--stop` não foi concluído e dependia de configuração aprovada |
| Unit tests Debug/Release | NÃO EXECUTADOS |
| `compileDebugAndroidTestKotlin` | NÃO EXECUTADO |
| `lintDebug` / `lintRelease` | NÃO EXECUTADOS |
| `assembleDebug` | NÃO EXECUTADO |
| Teste `overdueStatusMatchesTheExistingInstallmentState` (`VENCIDO`) | NÃO REEXECUTADO nesta etapa |
| Validação CSV atualizada | NÃO EXECUTADA nesta etapa |
| APK Fase 06C | NÃO GERADO |

## Próxima ação

Solicita-se autorização para encerrar somente os PIDs **1772** e **1876**, após confirmação de que podem ser parados (ambos são `java.exe` no JBR, mas a linha de comando não pôde ser consultada). Alternativamente, o proprietário pode fechar as instâncias Android Studio/Gradle correspondentes. Depois que os locks forem liberados, repetir Wrapper com JBR e cache padrão, primeiro `help --offline`; se ainda houver falha nativa, identificar a configuração do home/cache sem apagar arquivos. Se faltar dependência e a execução exigir rede, solicitar autorização específica antes de baixar.

Após os seis alvos passarem com execução não-UP-TO-DATE e o teste `VENCIDO` comprovado, validar fixture/CSV e somente então gerar `dist/debug/VendasSimples_V2_Fase06C_Debug.apk`, verificando hash, tamanho, assinatura, pacote e versão. Nenhum APK anterior foi alterado nesta etapa.
