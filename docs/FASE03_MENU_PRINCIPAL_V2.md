# Fase 03 — reordenação do menu principal V2

**Data:** 04/12/2026
**Branch/worktree:** `feature/v2.0-integracao` / `.worktrees/v2.0-integracao`
**HEAD de referência:** `8def2030eb51bd7e9f6210440058a04c9e3befcc`
**Escopo:** alterar apenas a ordem dos quatro cards do menu, cobrir ordem/destinos em AndroidTest e gerar APK Debug atualizado. Não foi instalado.

## Ordem

| Linha | Antes | Depois |
|---|---|---|
| 1 | Vendas · Nova Venda | Nova Venda · Vendas |
| 2 | Financeiro · Clientes | Clientes · Financeiro |

Foram preservados textos (título/subtítulo), callbacks já existentes, dimensões, espaçamento, estilos e demais telas.

## Arquivos modificados

- `app/src/main/java/com/example/controlevendas/MainActivity.kt`: permutada a sequência dos cards nas duas linhas de `abrirMenuPrincipal()`.
- `app/src/androidTest/java/com/example/controlevendas/FinalUiInstrumentedTests.kt`: novo teste `testMainMenuCardOrderAndDestinations`, que verifica ordem, abre/cancela o diálogo Nova Venda e confirma destinos Vendas, Clientes e Financeiro. O estado `FULL_ACCESS` é aplicado apenas em memória no teste para não depender do gate; não há compra nem gravação de venda.
- `docs/FASE03_MENU_PRINCIPAL_V2.md`: este registro.
- `docs/TESTING_HISTORY.md`, `docs/PROJECT_STATUS.md`, `docs/CHANGELOG_PROJECT.md` e `docs/NEXT_STEPS.md`: continuidade e evidências.

As alterações de configuração Debug `.v2preview`, label e guarda `BackupTestContext` já estavam na worktree desde a Fase 02 e foram preservadas. Release mantém `com.vendassimples.app`, `versionCode 14` e `versionName 1.0.14`.

## Validação

Executados com JDK embutido do Android Studio e cache Gradle local:

| Comando | Resultado |
|---|---|
| `:app:testDebugUnitTest` | **PASSOU**, 46/46, sem falhas |
| `:app:testReleaseUnitTest` | **PASSOU**, 46/46, sem falhas |
| `:app:compileDebugAndroidTestKotlin` | **PASSOU**, inclui o novo teste de menu |
| `:app:lintDebug` | **PASSOU**, 0 erros, 65 avisos |
| `:app:lintRelease` | **PASSOU**, 0 erros, 67 avisos |
| `:app:assembleDebug` | **PASSOU** |

Gradle finalizou com `BUILD SUCCESSFUL` (84 tarefas: 5 executadas, 79 atualizadas). A compilação Kotlin reportou avisos deprecatados de `Locale` e `SOFT_INPUT_ADJUST_RESIZE`; lint mantém os avisos listados nos relatórios em `app/build/reports/`. Não foram alteradas dependências para remover avisos.

AndroidTest **não foi executado em runtime**. Assim, o teste novo compila, mas sua asserção de ordem/destinos ainda precisa rodar no runner/dispositivo. Não declarar homologação funcional concluída.

## APK

- **Caminho:** `C:\Users\rgcar\git\vendas-simples-android\.worktrees\v2.0-integracao\dist\debug\VendasSimples_V2_MenuReordenado_Debug.apk`
- **Tamanho:** 7.483.612 bytes
- **SHA-256:** `1E7FBF2C0BAEEAA51487FADB5CAD8F246F5F953A42D6F050DB47DB27770E7724`
- **Application ID:** `com.vendassimples.app.v2preview`
- **Rótulo:** `Vendas Simples — Prévia V2`
- **Metadados:** versionCode 14 / versionName 1.0.14 (Debug)
- **Assinatura:** Debug v2 válida; certificado SHA-256 `413dc97b411355b68d9a6bab11c2bfda5a5a4f77c2ac82cd20b1cc3fae2f4563`.

O APK anterior `VendasSimples_V2_Preview_Debug.apk` foi preservado. O hash do arquivo novo copiado coincide com o APK final em `app/build/outputs/apk/debug/app-debug.apk`.

## Homologação pendente

`adb devices -l` foi consultado após o build e não listou dispositivo. Não foi possível confirmar o Galaxy S22 nem o estado de instalação de `.v2preview`; nenhum app foi instalado, aberto, atualizado ou removido. A V1.0.14 oficial não foi tocada. Aguardam-se conexão do S22, execução do novo AndroidTest em runtime e conferência manual do menu/destinos no checklist da [Fase 02](FASE02_APK_PREVIEW_V2.md). Nenhum commit, push, merge, AAB ou publicação foi feito.
