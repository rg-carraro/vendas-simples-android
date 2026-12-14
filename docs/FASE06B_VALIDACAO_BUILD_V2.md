# Fase 06B — recuperação do Gradle e validação final

**Data:** 07/12/2026
**Branch:** `feature/v2.0-integracao`
**HEAD de referência:** `8def2030eb51bd7e9f6210440058a04c9e3befcc`
**Estado inicial:** alterações locais acumuladas das Fases 02–06 preservadas; não houve checkout, reset, limpeza, commit ou publicação.

## Diagnóstico e recuperação tentada

- O pedido apontava para a worktree correta, separada da worktree principal V12 suja. A branch exigida estava no HEAD informado; seu estado já continha modificações funcionais/documentais preexistentes.
- `gradle-wrapper.properties` fixa Gradle 8.11.1 com SHA-256 de distribuição. Nenhuma versão de Gradle, Kotlin, Android Gradle Plugin ou dependência foi alterada.
- O JDK embutido existe em `C:\Program Files\Android\Android Studio\jbr`. `JAVA_HOME` e `GRADLE_USER_HOME` não estavam definidos no processo inicial.
- A distribuição Gradle 8.11.1 existe em `C:\Users\rgcar\.gradle\wrapper\dists`. O cache também contém metadados de Gradle 8.11.1 e 9.0.0.
- A chamada inicial do wrapper resolveu `user.home` para `C:\` e falhou ao criar `C:\.gradle` (acesso/área não gravável). Ao apontar para o cache padrão do usuário, falhou ao criar o lock `.lck` por acesso negado.
- Havia processos Java/Gradle ativos (PIDs observados 1772 e 1876). Uma tentativa de copiar o cache respeitando os arquivos encontrou `fileContent.lock` e `fileHashes.lock` em uso; foi interrompida sem remover locks/cache.
- Com `JAVA_HOME` apontado ao JBR, `GRADLE_USER_HOME` isolado e distribuição 8.11.1 já em cache, Gradle iniciou sem reproduzir erro de `native-platform.dll`. Em modo `--offline`, a configuração parou porque o cache isolado não contém o plugin `com.android.application:8.9.1`.

**Causa comprovada do bloqueio final nesta tentativa:** configuração do ambiente (home/lock inacessível e cache em uso por processo concorrente), seguida por ausência do artefato AGP 8.9.1 no cache isolado criado para a tentativa. A inspeção posterior da Fase 06C confirmou AGP 8.9.1 no cache padrão `C:\Users\rgcar\.gradle`; portanto a ausência não era geral. A falha nativa anteriormente relatada não se reproduziu com a distribuição do Wrapper e JBR no cache isolado; no cache padrão, uma tentativa posterior de `--stop` via Gradle direto voltou a falhar com `native-platform.dll` (ver relatório Fase 06C). Baixar dependências ou alterar configuração versionada não foi feito.

## Matriz solicitada

Todos os alvos abaixo: **NÃO EXECUTADOS nesta Fase 06B**. A tentativa `--rerun-tasks` não chegou à configuração Android por falta do plugin no cache offline.

| Alvo | Resultado nesta fase | Evidência anterior em XML/build |
|---|---|---|
| `:app:testDebugUnitTest` | NÃO EXECUTADO | XML anterior registra 52/52, zero falhas |
| `:app:testReleaseUnitTest` | NÃO EXECUTADO | XML anterior registra 52/52, zero falhas |
| `:app:compileDebugAndroidTestKotlin` | NÃO EXECUTADO | Sem resultado novo nesta fase |
| `:app:lintDebug` | NÃO EXECUTADO | Baseline anterior: zero erros, 66 avisos |
| `:app:lintRelease` | NÃO EXECUTADO | Baseline anterior: zero erros, 68 avisos |
| `:app:assembleDebug` | NÃO EXECUTADO | Sem build novo nesta fase |

Os XMLs antigos incluem `FinancialProjectionCsvExporterTest.overdueStatusMatchesTheExistingInstallmentState`, concluído sem falha; seu timestamp é anterior à tentativa desta fase. Assim, o teste `VENCIDO` consta em evidência de execução anterior, mas **não foi reexecutado após a última alteração na Fase 06**, como o pedido exigia. Não declarar aprovação final.

## CSV

O XML de teste anterior e o código dos testes registram cenários para projeção por vencimento, pagamentos parciais, quitação, status vencido, múltiplos clientes, meses futuros, competência vazia/inválida, virada do ano, BOM UTF-8, `;`, escaping/Unicode e estrutura/valores em centavos. A fixture anterior comparou R$ 175,00 contratados, R$ 100,00 pagos e R$ 75,00 a receber com `FinancialProjection`. Isso é evidência da execução anterior, não validação reexecutada nesta fase.

## APK

**Não gerado nesta fase.** O artefato Fase 06 já existente (7.495.029 bytes, SHA-256 `2386F1B491987D34F75FE04383937E212EE7B6A38FBF31FAE4C4628E7CB287F3`) precede o teste `VENCIDO`; não deve ser apresentado como APK atualizado da Fase 06B. Nenhum arquivo anterior foi sobrescrito. Application ID configurado para Debug: `com.vendassimples.app.v2preview`; versão observada no código: `14 / 1.0.14`; nome e assinatura do APK não foram novamente inspecionados nesta fase.

## Próxima ação recomendada

Encerrar os Gradle concorrentes de forma coordenada pelo proprietário/IDE, habilitar acesso ao cache Gradle utilizado anteriormente ou permitir o download das dependências faltantes. Depois, executar os seis alvos com JBR e Wrapper em `--rerun-tasks`, registrar os XMLs/avisos novos, validar a fixture e somente então montar/copiar e verificar o APK `VendasSimples_V2_Fase06B_Debug.apk`. Não limpar caches existentes.

Nenhum código funcional, SQLite, Billing, configuração Release, dados reais ou artefato histórico foi alterado. Não houve instalação, AAB, commit, push, merge ou publicação.
