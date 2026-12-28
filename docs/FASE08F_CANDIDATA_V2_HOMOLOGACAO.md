# Fase 08F — Candidata V2.0 para homologação

**Data:** 28/12/2026
**Worktree:** `.worktrees/v2.0-integracao`
**Branch / HEAD-base:** `feature/v2.0-integracao` / `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`
**Escopo autorizado:** ajuste mínimo de versão, validações locais e geração de AAB. Sem upload, instalação, atualização ou publicação.

## Alteração aplicada

Em `app/build.gradle`, `defaultConfig` mudou de `versionCode 14` / `versionName 1.0.14` para `15` / `2.0.0`. `applicationId` permanece `com.vendassimples.app`; `minSdk 24`, `targetSdk 36`, schema SQLite, Billing, regras FREE/FULL_ACCESS e código funcional não foram alterados por esta etapa. A variante Debug continua com `applicationIdSuffix '.v2preview'`.

A configuração de assinatura Release já existente foi usada. O caminho padrão local configurado pelo Gradle foi encontrado; a chave privada e senhas não foram exibidas nem copiadas. O certificado público da configuração local foi consultado com `keytool` e coincide com o fingerprint de upload informado: `CD:90:9D:AE:E8:16:B2:7F:4E:32:13:52:73:62:25:80:BE:F0:73:F1:8A:8D:EB:56:04:F5:24:90:9C:63:C6:9E`.

## Build, testes e lint

Matriz executada com o Gradle Wrapper, modo offline e o ambiente Windows indicado no pedido:

```text
:app:testDebugUnitTest
:app:testReleaseUnitTest
:app:compileDebugAndroidTestKotlin
:app:lintDebug
:app:lintRelease
:app:assembleDebug
:app:bundleRelease
```

A primeira execução terminou `BUILD SUCCESSFUL` em 11m03s. Como testes/compilação instrumentada apareceram `UP-TO-DATE`, os alvos foram reexecutados com `--rerun-tasks`; terminou `BUILD SUCCESSFUL` em 7m44s, 53 tarefas executadas.

| Verificação | Resultado |
|---|---|
| Testes unitários Debug | **64/64**, 0 falhas, 0 erros, 0 ignorados |
| Testes unitários Release | **64/64**, 0 falhas, 0 erros, 0 ignorados |
| `compileDebugAndroidTestKotlin` | **PASSOU**; compilação, não execução runtime |
| `lintDebug` | **PASSOU**, 0 erros, 74 avisos |
| `lintRelease` | **PASSOU**, 0 erros, 76 avisos |
| `assembleDebug` | **PASSOU** |
| `bundleRelease` | **PASSOU** |

Avisos locais incluem `DataExtractionRules`, `ExifInterface`, `DrawAllocation`, `UsableSpace`, strings de UI e APIs depreciadas; nenhum erro de lint. `minifyEnabled` e `shrinkResources` não estão habilitados na configuração atual, portanto R8 não faz redução/otimização de release. O proprietário informou aviso de baixa otimização DEX na Play Console; não foi possível verificá-lo porque a Console não foi acessada. Nenhuma mudança ampla de R8/DEX foi feita nesta etapa.

Os 53 AndroidTests relatados na Fase 08 anterior **não foram executados novamente**. Nenhum teste instrumentado foi iniciado em AVD, nenhum APK foi instalado e não houve atualização in-place. Os unitários aprovados e a compilação do runner não comprovam migração instalada V1.0.14 → V2.0.

## AAB gerado e verificado

- Caminho de homologação: `dist/release/VendasSimples_V2.0.0_VC15_HOMOLOGACAO.aab`
- Tamanho: 5.421.910 bytes
- SHA-256: `F427C32B9FB11232CF2ED32F0DBF3926FFA9966384E790BBD88B9C8017B7ED1A`
- Data local observada: `2026-12-28 17:02:12`
- Manifesto extraído via bundletool: `com.vendassimples.app`, versionCode `15`, versionName `2.0.0`, minSdk `24`, targetSdk `36`.
- `bundletool validate`: exit code 0.
- `jarsigner -verify`: exit code 0; `jar verified`.
- Certificado da assinatura AAB: fingerprint de upload `CD:90:…:C6:9E`, igual à chave local configurada.
- ZIP: 943 entradas, todas lidas sem erro.
- APK Debug do build: `com.vendassimples.app.v2preview`, code 15/name 2.0.0; isolamento de package preservado.

Este AAB está assinado pela chave de **upload**. Não é APK instalável diretamente sobre o app da Play nem prova o certificado usado pela Play para assinar os APKs entregues. A cópia foi criada somente após confirmar que o destino não existia; hash da cópia coincide com o AAB de origem em `app/build/outputs/bundle/release/`.

## Revisão técnica e limites

A revisão estática confirmou a configuração de package/variantes, manifest merged, Billing 9.1.0, limite FREE 30, identificação de `full_access` e cadeia de migração/schema descrita nas Fases 07/08. A configuração não contém `minifyEnabled true` nem `shrinkResources true`. Não foi identificado nesta revisão de configuração um bloqueador que impedisse a geração local do bundle. Isso não constitui homologação funcional completa.

Pendências de distribuição e atualização:

1. A Play Console não foi consultada; não está confirmado se code 15 ainda está disponível, qual é o maior code usado, nem o estado/faixa atual.
2. Não houve upload. Esta tarefa não autoriza upload; decisão nesta etapa: **NO-GO para upload agora** até confirmação da disponibilidade do versionCode e autorização operacional explícita.
3. A V1.0.14 instalada foi observada com certificado `89:43…`; este AAB usa a chave de upload `CD:90…`. APKs gerados pela Play serão assinados conforme a configuração Play App Signing. O resultado efetivo de update precisa ser testado com artefato entregue pelo track interno, sem desinstalação.
4. AndroidTest runtime/AVD, atualização in-place, migração 3→6 na instalação, comparação de IDs/dados/fotos/pagamentos, relatórios/CSV/PDF, backup/restauração e Billing real continuam pendentes.
5. O aviso DEX atribuído à Play Console é relato do proprietário nesta solicitação, não evidência consultada diretamente.

**Decisão:** candidata local **gerada e validada para revisão de homologação**. **NO-GO para produção.** Upload para teste interno permanece não executado e bloqueado até confirmação na Console e autorização específica. Próximo passo seguro: o responsável confirma que code 15 está livre e os dados do track; depois autoriza separadamente o upload de teste, obtém APK(s) assinados pela Play e executa a atualização in-place em AVD descartável com dados sintéticos.

Não houve commit, push, merge, tag, publicação, upload, instalação, uso de ADB ou acesso ao Galaxy S22.

## Desdobramento posterior — Fase 09

Depois desta evidência local, o proprietário relatou aceitação do AAB em teste interno e atualização real V1.0.14→V2.0.0 em um dispositivo. Isso não altera retrospectivamente os resultados Fase 08F, não acrescenta AndroidTest runtime e não comprova estado da Console; consulte [Fase 09](FASE09_HOMOLOGACAO_REAL_V2.md).
