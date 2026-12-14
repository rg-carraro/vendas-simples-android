# Fase 02 — APK de prévia V2 para homologação

**Data:** 04/12/2026
**Branch/worktree:** `feature/v2.0-integracao` / `.worktrees/v2.0-integracao`
**Commit de referência:** `8def2030eb51bd7e9f6210440058a04c9e3befcc`
**Escopo:** preparar APK Debug isolado para Galaxy S22; nenhum Release, banco comercial ou Billing foi alterado.

## Base conferida

- A worktree iniciou limpa no commit informado; demais worktrees foram inventariadas e preservadas.
- A master consolidada local está em `a32311b`; o código Android dessa base já contém as Fases 16 e 17B. O commit `21e5f82` da Fase 17B é ancestral do HEAD de master e da branch V2. A comparação de `app/` entre o commit da Fase 17B e o HEAD V2 não mostrou diferenças funcionais.
- A configuração Release conserva `applicationId com.vendassimples.app`, `versionCode 14` e `versionName 1.0.14`.
- Antes da alteração, Debug usava `.fase16`, e `BackupTestContext` permitia somente o pacote oficial ou `.fase16`. Sem ajuste, os AndroidTests baseados nesse contexto recusariam o novo application ID.

## Isolamento aplicado

- `app/build.gradle`: apenas `applicationIdSuffix` de Debug mudou de `.fase16` para `.v2preview`.
- `app/src/debug/AndroidManifest.xml`: rótulo Debug mudou para `Vendas Simples — Prévia V2`.
- `BackupTestContext.kt`: a guarda de segurança agora aceita explicitamente o namespace oficial, `.fase16` histórico e `.v2preview`; os dados de teste continuam usando diretórios/preferences sintéticos próprios.
- Release não recebeu alterações. Não houve mudança de `versionCode`/`versionName`, dependências, banco, regras financeiras ou Billing.

## Verificações

Com JDK embutido no Android Studio e cache Gradle local:

| Comando | Resultado |
|---|---|
| `:app:testDebugUnitTest` | **PASSOU**, 46/46 (tarefa atualizada pela execução da baseline) |
| `:app:compileDebugAndroidTestKotlin` | **PASSOU** |
| `:app:assembleDebug` | **PASSOU** |

O manifesto do APK foi lido com `aapt`: pacote `com.vendassimples.app.v2preview`, code 14/name `1.0.14`, label `Vendas Simples — Prévia V2`. `apksigner verify` passou, assinatura Debug v2 válida; SHA-256 do certificado: `413dc97b411355b68d9a6bab11c2bfda5a5a4f77c2ac82cd20b1cc3fae2f4563`.

- **APK:** `C:\Users\rgcar\git\vendas-simples-android\.worktrees\v2.0-integracao\dist\debug\VendasSimples_V2_Preview_Debug.apk`
- **Tamanho:** 7.331.751 bytes
- **SHA-256:** `064C6B1AAD59EF798BFA3FC81EABFD42B310B61175120262895314FEFD14A2D4`

## ADB e instalação

Consulta `adb devices -l` executada. Nenhum dispositivo apareceu; portanto conexão/modelo do Galaxy S22 e presença prévia de `com.vendassimples.app.v2preview` não puderam ser confirmadas. Não houve instalação, atualização, desinstalação ou limpeza. O pacote oficial `com.vendassimples.app` não foi consultado nem tocado pelo ADB.

Após conectar o S22, conferir `adb devices -l` e verificar primeiro a existência do pacote:

```powershell
adb -s <SERIAL_DO_S22> shell pm list packages com.vendassimples.app.v2preview
```

Se o comando não listar pacote, a instalação inicial segura é:

```powershell
adb -s <SERIAL_DO_S22> install "C:\Users\rgcar\git\vendas-simples-android\.worktrees\v2.0-integracao\dist\debug\VendasSimples_V2_Preview_Debug.apk"
```

O comando não usa `-r`: se já houver uma prévia, a instalação será recusada em vez de substituí-la. Nesse caso, inspecionar/relatar seu estado e aguardar autorização explícita antes de qualquer atualização. Não usar `pm clear`, uninstall ou substituir o pacote oficial.

## Checklist manual para o proprietário

Usar somente dados sintéticos. Marcar cada item como passou/falhou/não executado e anotar observações.

- [ ] 1. Abrir a Prévia V2 e confirmar inicialização sem crash.
- [ ] 2. Com tema do Android em escuro/automático, conferir telas, diálogos, menus e barras (Dark Mode).
- [ ] 3. Mudar o tema do Android para claro/automático e conferir os mesmos elementos (Light Mode).
- [ ] 4. Criar e editar cliente sintético.
- [ ] 5. Criar e editar venda sintética.
- [ ] 6. Conferir parcelamento e pagamentos parciais.
- [ ] 7. Conferir saldo restante e valores a receber após cada pagamento.
- [ ] 8. Abrir histórico do cliente e histórico/detalhe de vendas.
- [ ] 9. Testar navegação entre telas, seta e botão Voltar Android, inclusive cancelar diálogos.
- [ ] 10. Testar filtros Data e A receber da Interface Clean.
- [ ] 11. Adicionar/remover fotos sintéticas, conferindo primeira, última e única imagem.
- [ ] 12. Testar câmera e galeria com imagens sintéticas; conferir permissões e cancelamento.
- [ ] 13. Gerar relatórios PDF e CSV; conferir conteúdo e totais sintéticos.
- [ ] 14. Abrir compartilhamento para WhatsApp; revisar a tela de destino sem enviar conteúdo real.
- [ ] 15. Definir/editar nome sintético do negócio e conferir apresentação.
- [ ] 16. Fechar e reabrir a Prévia; confirmar persistência local dos dados sintéticos.
- [ ] 17. Se validar backup/restauração, usar somente arquivo/base sintéticos e conferir preservação de registros e imagens.

O Billing real **não fica homologado** por este APK Debug paralelo, pois o sufixo de application ID difere do pacote oficial configurado na Play. Compra, reconhecimento e restauração devem ser validados posteriormente pelo canal apropriado da Google Play, com pacote e conta de teste correspondentes.

## Estado final e limites

APK pronto; instalação pendente de conexão e autorização do proprietário. AndroidTest foi compilado, mas não executado em runtime. Não foram executados câmera/galeria, SAF, compartilhamento real, Billing real ou verificação visual pelo Codex. Nenhum commit, push, merge, AAB ou publicação foi feito nesta fase.
