# Fase 08D — Auditoria de APKs, assinaturas e atualização real

**Data:** 15/12/2026
**Worktree de desenvolvimento:** `.worktrees/v2.0-integracao`
**Branch / HEAD:** `feature/v2.0-integracao` / `83915109ccfc8d3d5a8b280dfa67ff8bd5302352`
**Escopo:** auditoria estática e documentação. Sem build, assinatura, instalação, ADB, Play Console ou alteração funcional.
**Gate:** **NO-GO para produção e para atualização in-place** até obter evidências dos bloqueios indicados.

## Conclusões

1. **APK original verificável da V1.0.14: não encontrado.** Há um APK Debug local V14 com o `applicationId` oficial, mas seu certificado é Android Debug e ele não representa o APK entregue pela Play.
2. **AAB histórico V14: encontrado em outra worktree documentada.** Ele é um bundle Release local `com.vendassimples.app`, `14 / 1.0.14`, assinado com o certificado público da chave de upload. A documentação da V14 registra que esse AAB não foi enviado à Play. AAB não é um APK instalável nem prova qual certificado assinou o artefato entregue aos usuários.
3. **Certificado da versão distribuída: não confirmado.** O certificado de assinatura do app e o estado de Play App Signing só podem ser confirmados na Play Console ou em um APK gerado pela Play. A Console não foi consultada. O fingerprint do AAB local identifica a assinatura/upload local registrada, não prova a chave que assinou o APK publicado.
4. **Candidata V2 compatível: possível em princípio, ainda não demonstrada.** O build Release conserva o package oficial, mas a configuração atual ainda tem `versionCode 14`; os APKs V2 existentes são Debug `.v2preview`, também code 14, e usam certificados Debug. Nenhuma candidata V2 Release APK/AAB foi encontrada.

## Fontes e método

Confirmei worktree, branch e HEAD antes de inspecionar. Pesquisei arquivos `.apk`, `.aab` e `.apks` na worktree, nos outputs Android do projeto e nos locais da worktree V14 nomeados em `docs/FASE14_FUNCIONAL_PDF_PRIVACIDADE.md`. Para APKs, usei `aapt dump badging`, `apksigner verify --print-certs` e SHA-256 em leitura. Para o AAB V14, conferi o arquivo, tamanho/hash e certificado público com `keytool -printcert -jarfile`; os metadados e a validação do bundletool são também registrados no relatório de geração V14. Não abri `keystore.properties`, keystores ou senhas.

A árvore local contém `dist/debug/fase08-suite-completa.txt`. O arquivo registra `OK (53 tests)` e código de resultado zero para `testV14Schema3MigrationPreservesRepresentativeFinancialDataset`. O log não identifica de forma autocontida o hash do target APK, o HEAD, o serial/nome do AVD ou o nível de API. O resultado 53/53 e a execução no emulador Android 15 foram informados pelo proprietário; o arquivo local corrobora o resultado e que aquele método esteve entre os aprovados, mas não prova atualização instalada V1→V2 nem associa o teste à versão atual do código.

## Inventário de artefatos

### Artefatos V14 encontrados

| Caminho e nome | Tipo / origem | Bytes | SHA-256 do arquivo | Package / versão | Certificado observado | Confiabilidade e limites |
|---|---|---:|---|---|---|---|
| `.worktrees/v14-pdf-identidade-privacidade/app/build/outputs/apk/debug/app-debug.apk` | APK Debug local da worktree funcional V14 | 7.323.463 | `8F958CF2FCBF256E9CAD375AF6D7BC2FA71D206B2A7E43605E4DE38532FD6022` | `com.vendassimples.app`, 14 / 1.0.14 | Android Debug SHA-256 `413dc97b411355b68d9a6bab11c2bfda5a5a4f77c2ac82cd20b1cc3fae2f4563`; apksigner válido | Hash/package/versão/certificado medidos. É Debug, não APK Release nem cópia da Play. Não usar como origem da atualização oficial. |
| `.worktrees/v14-pdf-identidade-privacidade/app/build/outputs/bundle/release/app-release.aab` | Android App Bundle Release local produzido na worktree V14 | 5.364.816 | `158DA7AF0CA10F1E8355E5AE4CC6CC99BDDEE733B6090C6144E7AB7CD274B8FC` | `com.vendassimples.app`, 14 / 1.0.14 | Certificado SHA-256 `CD:90:9D:AE:E8:16:B2:7F:4E:32:13:52:73:62:25:80:BE:F0:73:F1:8A:8D:EB:56:04:F5:24:90:9C:63:C6:9E`, identificado nos documentos V14 como certificado da chave de upload local | Arquivo/hash/certificado presentes e correspondem ao histórico V14. O relatório registra bundletool/jarsigner aprovados e afirma **sem upload à Console**. Não prova assinatura de APK entregue pela Play. |

Não foi encontrado `app-release.apk` no output V14 documentado. Nenhum APK original V1.0.14 assinado com o certificado de distribuição da Play foi localizado na worktree pesquisada.

### APKs V2/preview locais

Todos os APKs de aplicativo abaixo foram lidos como `com.vendassimples.app.v2preview`, `versionCode 14`, `versionName 1.0.14`, build Debug. Os hashes são dos arquivos encontrados nesta worktree. O certificado Debug histórico é `413dc97b411355b68d9a6bab11c2bfda5a5a4f77c2ac82cd20b1cc3fae2f4563`; os APKs de Fase 07D/07E usam `a02778cc746bdeb375dc9ab85f5157ea506b2ee1764b65296e5771e57942fde4`. `apksigner` confirmou os artefatos 07D/07E e o APK homologado; o registro das fases 02–07A documenta o certificado `413d…`. Ambas são chaves Debug, nenhuma é certificado Release/Play.

| Caminho/arquivo em `dist/debug/` (exceto indicado) | Bytes | SHA-256 | Certificado Debug SHA-256 | Origem/confiabilidade |
|---|---:|---|---|---|
| `VendasSimples_V2_Preview_Debug.apk` | 7.331.751 | `064C6B1AAD59EF798BFA3FC81EABFD42B310B61175120262895314FEFD14A2D4` | `413dc97b…e2f4563` | Fase 02, local; registro de artefatos. |
| `VendasSimples_V2_MenuReordenado_Debug.apk` | 7.483.612 | `1E7FBF2C0BAEEAA51487FADB5CAD8F246F5F953A42D6F050DB47DB27770E7724` | `413dc97b…e2f4563` | Fase 03, local; registro de artefatos. |
| `VendasSimples_V2_EspacamentoFotos_Debug.apk` | 7.483.633 | `6DE4BFE591AD5365CB0F81B84EFFEE6E00440ABABEDD1DCCC47F1D603862D8C3` | `413dc97b…e2f4563` | Fase 04 visual, local; registro de artefatos. |
| `VendasSimples_V2_Fase04_Debug.apk` | 7.491.397 | `C5C9886095EBFB85D3EC4E9FAA499E94CECD1563D6F55F520F44A18BAB333385` | `413dc97b…e2f4563` | Fase 04, local; registro de artefatos. |
| `VendasSimples_V2_Fase06_Debug.apk` | 7.495.029 | `2386F1B491987D34F75FE04383937E212EE7B6A38FBF31FAE4C4628E7CB287F3` | `413dc97b…e2f4563` | Fase 06, local; registro de artefatos. |
| `VendasSimples_V2_Fase06F_Debug.apk` | 7.343.275 | `837D0282D396E20061D597332F400E678FC91F6A0E85050856E30612DB49E37E` | `413dc97b…e2f4563` | Fase 06F, local; registro de artefatos. |
| `VendasSimples_V2_Fase07A_Debug.apk` | 7.347.411 | `B508019A1FA84D609F888E46F5B8D90DE4F9272D66A78B52A6ECB886D5168F53` | `413dc97b…e2f4563` | Fase 07A, local; registro de artefatos. |
| `VendasSimples_V2_AntesCorrecao07E_20261214-225023.apk` | 7.398.815 | `A116B02BA96EE35048AC379FBA60FE3E881F5791F5FAB3F8AE45A20F2ED3D51C` | `a02778cc…42fde4` | Cópia local com nome de checkpoint; sem vínculo independente a commit limpo. |
| `VendasSimples_V2_AntesDescontoPercentual_20261215-000111.apk` | 7.400.043 | `4A477ED6833688869B37C7D45EE062C1B1B2687514A6D99E3CC0F52D6FF0D2AC` | `a02778cc…42fde4` | Cópia local com nome de checkpoint; sem vínculo independente a commit limpo. |
| `VendasSimples_V2_Fase07D_Anterior_Schema4.apk` | 7.359.423 | `DF9D8DE8A5F154417DA5D7770ED3B3F917A63A73BD51449EA32209C44173090C` | `a02778cc…42fde4` | Fase 07D anterior, local; artifact registry. |
| `VendasSimples_V2_Fase07D_Schema5.apk` | 7.365.819 | `97D9085AFE9E17EA8F99655207D015BBE285E4FB1CD8F2C57895C65E76CC63A2` | `a02778cc…42fde4` | Cópia local de checkpoint schema 5; sem vínculo independente a commit limpo. |
| `VendasSimples_V2_Fase07E_Anterior_20261214_2029.apk` | 7.395.739 | `5C916024D94510B0B6C62B36C27C39ACEF5A2AEE3A66D0CB3A06C5615D844DFA` | `a02778cc…42fde4` | Cópia local de checkpoint 07E; sem vínculo independente a commit limpo. |
| `VendasSimples_V2_Fase07D_Debug.apk`; `VendasSimples_V2_Homologado_20261215_140555.apk`; `app/build/outputs/apk/debug/app-debug.apk` | 7.406.507 cada | `F86963F86D15489FC7C84827BFB9668B39BE5F8023350C368DF2ACCFA076E32C` | `a02778cc…42fde4` | Mesmo conteúdo/hash em três caminhos. Build-info associa o APK Fase07D a `feature/v2.0-integracao`, HEAD base `83915109…`, árvore com alterações locais. Proprietário relata homologação manual; não é Release oficial. |

APK instrumentado encontrado: `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`, 256.652 bytes, SHA-256 `A47B02546F7D7BCEC015063E432889DC5B93D81A063E1667F85C5BE56CF953FD`, package `com.vendassimples.app.v2preview.test`, assinatura Debug SHA-256 `a02778cc…42fde4`. É runner/teste e não pode atualizar a aplicação.

**Nenhum APK Release candidato ou AAB V2** foi encontrado nos diretórios de artefatos do projeto. Os APKs V2 têm `versionCode 14`, package `.v2preview` e assinaturas Debug; não atualizam `com.vendassimples.app` publicado.

## Auditoria de assinatura e estado da Play

`app/build.gradle` conserva `applicationId com.vendassimples.app`, versão `14 / 1.0.14`, sufixo `.v2preview` somente no tipo `debug`, e Release ligada a `signingConfigs.release`. O caminho de propriedades é `VENDAS_KEYSTORE_PROPERTIES` ou, se não definido, `~/keystore.properties`. Nesta sessão a variável de ambiente não estava definida e o arquivo home `keystore.properties` existe. Não li seu conteúdo, não consultei o keystore apontado, não acessei senha/alias ou chave.

O AAB V14 local tem fingerprint de certificado que os registros V14 identificam como **upload certificate**. Na arquitetura Play App Signing, o certificado upload serve à verificação do envio e a Play pode assinar os APKs distribuídos com uma chave app-signing separada. Os documentos oficiais descrevem essa separação e dizem que a página de assinatura exibe ambos os certificados ([Android Developers — Sign your app](https://developer.android.com/studio/publish/app-signing.html)). Como a Console não foi consultada e o APK entregue pela Play não foi obtido, ficam **NÃO COMPROVADOS**: Play App Signing habilitado para este app, fingerprint do app-signing certificate entregue, estado da faixa V14 e se há versionCode posterior. O relato do proprietário sobre V1.0.14 em produção permanece relato, não verificação independente.

| Requisito de atualização | Estado observado | Classificação |
|---|---|---|
| Package idêntico | V1 local e Release source V2: `com.vendassimples.app`; Debug V2: `.v2preview` | **Confirmado no source/artefatos locais**; não basta para atualização. |
| Certificado compatível | Certificado distribuído pela Play desconhecido; V14 AAB local assinado pelo certificado de upload; previews têm certificados Debug | **Bloqueante** até obter certificado app-signing da Play e conferir a V2 candidata. |
| versionCode maior que instalado | Source V2 atual e APKs existentes: 14; V1 reportada: 14 | **Bloqueante**. `15` é o mínimo aritmético local, sujeito à checagem do maior código já usado na Console. |
| AVD descartável | Etapa A encontrou lista vazia de AVDs; esta auditoria não iniciou ADB/emulator | **Pendente**; registrar nome, serial, API e estado limpo do AVD antes de uso. |
| Migração SQLite 3→6 | Testes sintéticos/log local, incluindo 53/53 reportados | **Evidência limitada**; não prova instalação/upgrade de APK nem snapshot ligado ao binário. |
| Dados privados, fotos e preferências | Não houve atualização real V1→V2 | **Pendente**. |
| Billing/licença `full_access` | Billing 9.1.0 e regra aparecem no source; compra/restauração Play não foram testadas aqui | **Pendente**, fluxo separado; não inferir licença pelo backup ou migração. |

Android mantém uma instalação por package e exige assinatura compatível para aceitar atualização. Se Play App Signing estiver ativo, instalar um APK V2 assinado apenas com a upload key local sobre um APK V1 assinado pela app-signing key pode falhar; usar um APK V2 gerado/entregue pela Play para o track interno é o caminho de homologação mais fiel. Esse procedimento depende de autorização separada para distribuição interna.

## Como obter as evidências externas manualmente

Sem fornecer credenciais ao agente, o proprietário deve:

1. Na Play Console, abrir **Test and release → Latest releases and bundles → All app versions**, filtrar `versionCode 14`, selecionar a versão e abrir **Downloads**.
2. Baixar o **Signed, universal APK** ou os APKs específicos do AVD. Registrar o download original sem renomear/substituir, data, versionCode e página/versão de origem. O Console documenta o APK universal assinado com a app-signing key da Play e os APKs de dispositivo gerados do bundle ([Play Console Help — Inspect app versions](https://support.google.com/googleplay/android-developer/answer/9844279?hl=en)). Um AAB local é entrada do Play, não o APK otimizado entregue ao dispositivo.
3. Em **Release → Setup → App signing**, copiar os fingerprints SHA-256 dos certificados **app signing** e **upload** (públicos). Não exportar nem enviar chave privada, senha ou arquivo keystore.
4. Entregar ao processo local somente o APK/APK set baixado, hash SHA-256 calculado e os fingerprints públicos. Comparar APK com `aapt dump badging` e `apksigner verify --print-certs`; confirmar que o certificado do APK distribuído corresponde ao app-signing fingerprint. Conferir AAB local separadamente contra upload fingerprint.
5. Antes de qualquer candidata, confirmar na Console que o `versionCode` escolhido não foi usado. Candidata precisa manter `com.vendassimples.app`, ter código maior que o maior distribuído e seguir assinatura compatível. Não usar `.v2preview` como substituto de Release.

Esses passos não foram executados nesta etapa. Não houve acesso à Console, download, upload ou publicação.

## Plano técnico para futura candidata V2

- Preservar o app publicado e seu package. Continuar usando `.v2preview` para iteração Debug; a candidata de atualização real deve ser uma Release com `com.vendassimples.app` e versionCode ainda não usado, no mínimo 15 se a Console confirmar que 14 é o mais alto.
- Não alterar a configuração Gradle nesta auditoria. Confirmar o app-signing certificate primeiro. Se a Play separa upload e app signing, assinar o AAB local com a upload key apenas para envio autorizado a **internal testing**; instalar a versão gerada pela Play no AVD. Se a app usa chave própria sem Play App Signing, só uma candidata assinada exatamente com a chave/certificado original pode atualizar.
- Manter candidata, evidência e distribuição interna separadas do release público; não criar workflow de upload automático. Exigir aprovação explícita para qualquer upload à Play. Artefato Debug não é evidência de Release.
- Fixar source/HEAD, preservar funcionalidades V2 homologadas, repetir a matriz e testes, identificar package/code/cert/hash, e gerar o APK/APK set pela Play antes de instalar no AVD. Não mexer em Billing, FREE30, schema ou assinatura como parte desta auditoria.

## Roteiro futuro de atualização in-place

1. Criar AVD descartável sem contas/dados do proprietário; fixar serial e confirmar `ro.kernel.qemu=1`, nome/API, packages instalados e ausência do package oficial antes do seed.
2. Validar origem/hash do APK V1 obtido pela Play; conferir package, version 14, `versionName 1.0.14` e app-signing certificate. Se disponível como split/APK set, usar o conjunto correspondente à configuração do AVD.
3. Instalar V1 somente nesse AVD e criar fixture sintética usando isolamento. Salvar baseline reproduzível de clientes, IDs, vendas, parcelas, pagamentos, centavos, fotos e preferências. Não importar banco ou fotos reais.
4. Abrir V1, conferir dataset, exportações/relatório e salvar os hashes dos snapshots/artefatos.
5. Validar a candidata V2 (package igual, versionCode novo, certificado correto e origem Play/internal track). Capturar a versão antes do update.
6. Atualizar com instalação por cima (`adb install -r` apenas quando APK/signer forem compatíveis) ou atualização via Play internal test. Nunca desinstalar, limpar dados, usar downgrade, `pm clear` ou tocar no Galaxy S22.
7. Abrir V2 e registrar o resultado da migração; comparar schema 6, `integrity_check`, IDs, relações, datas, valores, fotos e preferências com o baseline. Exigir ausência de duplicações e itens/produtos inventados para vendas legadas.
8. Conferir relatório financeiro, CSV/PDF e pagamentos; executar testes de backup/restore em cópia sintética separada; salvar XML, logs, hashes, metadados e identidade do AVD.
9. Emitir PASS/FAIL por gate e manter NO-GO se qualquer evidência faltar. Não publicar nem alterar release público como parte do teste.

Este roteiro é planejamento; nenhuma dessas ações foi executada na Etapa D.

## Pendências e próxima ação segura

- **Do proprietário:** baixar do Play o APK universal/APK set da V1.0.14 e fornecer seu SHA-256; conferir/capturar publicamente os fingerprints app-signing e upload da Console; confirmar estado e versão máxima publicada; decidir se autoriza uma futura distribuição V2 em track interno. Nenhuma chave privada ou senha é necessária para esta auditoria.
- **Ambiente:** criar um AVD dedicado e vazio em tarefa de execução autorizada; a etapa D não criou nem iniciou AVD.
- **Implementação candidata:** planejar `versionCode` após verificação da Console e preparar Release V2 somente com autorização específica. Não alterar agora `applicationId`, versões, schema, Billing ou signing.
- **Validação:** Etapa B tentou compilar AndroidTest, mas Wrapper não iniciou Gradle pelo lock em `<GRADLE_USER_HOME>`; runtime dos 53 testes foi relatado pelo proprietário/log, sem vínculo autocontido a APK/HEAD/AVD. Upgrade real, migração instalada, relatórios pós-update e Billing permanecem pendentes.

**Conclusão:** localmente existe um AAB V14 Release assinado pelo certificado de upload e há APKs Debug V14; nenhum é o APK original verificável da V1.0.14 distribuída. Não sabemos o certificado app-signing da versão entregue. Uma candidata V2 compatível é tecnicamente possível, mas não está pronta nem demonstrada. Gate permanece **NO-GO**.

## Complemento — artefatos V14 fornecidos pelo proprietário (28/12/2026)

Este complemento atualiza a conclusão acima: os três arquivos previstos foram encontrados no caminho fornecido pelo proprietário. A inspeção foi somente leitura; nenhum arquivo foi movido ou alterado. O fato de terem sido baixados da Play Console é declaração do proprietário; a Console não foi acessada.

| Arquivo | Resultado |
|---|---|
| `14.apk`, 6.104.883 bytes | SHA-256 `10478205815c18044ef8d1dc5f78e51113c3a84d43d0497120f8dc1068457ac7`, igual à referência. Package `com.vendassimples.app`, 14 / 1.0.14, minSdk 24, targetSdk 36. ZIP 931 entradas legíveis. `apksigner` valida v2/v3 e Source Stamp. Signer `89:43:9A:37:AC:AF:4D:95:4A:F6:33:A2:4B:3C:6C:4C:A7:4B:F8:9D:F2:11:43:36:88:6C:97:B5:88:9D:F7:6B`. |
| `14.aab`, 5.364.816 bytes | SHA-256 `158da7af0ca10f1e8355e5ae4cc6cc99bddee733b6090c6144e7ab7cd274b8fc`, igual à referência. `jarsigner` reporta `jar verified`, exit 0; certificado `CD:90:9D:AE:E8:16:B2:7F:4E:32:13:52:73:62:25:80:BE:F0:73:F1:8A:8D:EB:56:04:F5:24:90:9C:63:C6:9E` (upload). Metadados package/versão associados ao hash no registro histórico; bundletool indisponível para nova extração. |
| `14-archived.apk`, 464.769 bytes | SHA-256 `32325646BF0E0540BDF162F367EFCD542DAAC3F5FA3D5823B1CA97C8CDDBD832`, sem referência. Package/code/name iguais; ZIP 22 entradas legíveis; v2/v3/Source Stamp válidos, signer igual a `14.apk`. O tamanho e recursos de arquivamento sugerem que não é payload integral (inferência estrutural). |

### Rotação e Android 15

`apksigner lineage --in` não encontrou linhagem válida nos APKs. Logo, não há prova embutida de rotação `89:43…` para o certificado clássico atual informado `DB:D1…`. Os atributos desconhecidos `0xbf940529` e `0x9f06b79c` são faixa/stripping protection do v3.2 em AOSP, não linhagem. O AAB usa certificado de upload, distinto do signer observado no APK.

`14.apk` passou verificação estática para API 24 (v2) e API 35 (v3). Android 15 pode aceitar atualização com mesmo certificado ou com candidata que contenha linhagem válida e capability `INSTALLED_DATA` para o certificado instalado. Isso é possibilidade técnica, não homologação. Android 12L e anteriores precisam de configuração compatível v3/v3.1. Referências: [AOSP v3](https://source.android.com/docs/security/features/apksigning/v3), [AOSP v3.1](https://source.android.com/docs/security/features/apksigning/v3-1), [Android Developers apksigner](https://developer.android.com/tools/apksigner).

**Matriz atualizada:** três arquivos encontrados; hash do APK/AAB bate; APK íntegro; signer APK `89:43…`; rotação não evidenciada; update Android 15 possível sob signer igual ou linhagem/capability válida, mas não testado. Falta candidata V2 package oficial com code >14 e signer compatível, confirmação da Console, AVD descartável e execução de migração/dados/saídas/backup/Billing. Produção permanece **NO-GO**.

## Etapa F — artefato candidato (28/12/2026)

A configuração Release foi atualizada para `15 / 2.0.0`, package `com.vendassimples.app`, usando a chave local cujo certificado de upload `CD:90…` foi conferido. AAB local validado por bundletool/jarsigner; detalhes, hash, lint/testes e limites estão em [relatório Fase 08F](FASE08F_CANDIDATA_V2_HOMOLOGACAO.md). A Console não foi acessada e o AAB não foi enviado; a assinatura Play App Signing/rotação só poderá ser validada no APK entregue pela Play. Upload interno e produção continuam pendentes.
