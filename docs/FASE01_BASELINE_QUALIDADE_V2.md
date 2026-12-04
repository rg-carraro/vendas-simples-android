# Fase 01 — baseline de qualidade V2.0

**Data:** 04/12/2026
**Branch/worktree:** `feature/v2.0-integracao` / `.worktrees/v2.0-integracao`
**Commit de referência:** `9316fde317dd2c6fbcf3aa59cc2a43813c8eafaf`
**Escopo:** configuração Gradle, testes locais e inspeção estática da cobertura existente. Nenhum arquivo-fonte ou configuração do aplicativo foi alterado.

## Estado inicial

- Branch e HEAD conferidos: `feature/v2.0-integracao`, `9316fde317dd2c6fbcf3aa59cc2a43813c8eafaf`.
- Worktree V2 limpa antes da execução. As demais worktrees foram inventariadas e preservadas.
- `app/build.gradle` declara `applicationId com.vendassimples.app`, `minSdk 24`, `targetSdk 36`, `versionCode 14` e `versionName 1.0.14`.
- O primeiro wrapper não iniciou porque `JAVA_HOME`/`java` não estavam no ambiente. Foi encontrado o JBR do Android Studio; a execução final usou esse JDK e o cache existente em `C:\Users\rgcar\.gradle`, sem editar configurações versionadas.

## Comandos e resultados

Executados juntos para compartilhar configuração e compilação:

```text
:app:testDebugUnitTest                 PASSOU — 46 testes, 0 falhas
:app:testReleaseUnitTest               PASSOU — 46 testes, 0 falhas
:app:compileDebugAndroidTestKotlin     PASSOU
:app:lintDebug                         PASSOU — 0 erros, 65 avisos
:app:lintRelease                       PASSOU — 0 erros, 67 avisos
:app:assembleDebug                     PASSOU
```

Resultado do Gradle: `BUILD SUCCESSFUL`, 84 tarefas executadas. A compilação Kotlin reportou seis ocorrências de uso de APIs Java depreciadas, envolvendo construtor de `Locale` e `SOFT_INPUT_ADJUST_RESIZE`. Lint também registra avisos existentes, entre eles localização de textos, `allowBackup`/Data Extraction Rules, `ExifInterface`, alocações em desenho, verificações de SDK redundantes, recursos não usados e sugestões KTX. Os relatórios completos estão em `app/build/reports/lint-results-debug.html` e `app/build/reports/lint-results-release.html` na worktree. Nenhum aviso foi corrigido nesta baseline.

`assembleDebug` gerou artefato Debug local dentro de `app/build`. Não foi gerado AAB nem executado build Release de distribuição.

## Cobertura encontrada e limites

| Área | Evidência nos testes versionados | Limite observado nesta baseline |
|---|---|---|
| Light/Dark Mode | AndroidTest verifica tokens semânticos, contraste calculado e cores de diálogos em contextos claro/escuro. | Testes de runtime e inspeção visual não foram executados nesta tarefa; cobertura não demonstra todas as telas/componentes em dispositivos. |
| Interface Clean | AndroidTest cobre botões de foto, descrição acessível, filtros/ordenação e layout com fonte ampliada. | Sem runtime nesta tarefa; intents reais de câmera e galeria continuam sem validação. |
| Clientes e vendas | Há testes de resumo/apresentação de clientes e vendas, filtros e layout; unit tests cobrem limites FREE. | Não foi localizado teste unitário/runtime que exercite CRUD completo e persistência de clientes em matriz ampla. |
| Parcelas e pagamentos | Unit tests cobrem centavos, divisão residual, pagamentos parciais/correção/saldo; AndroidTest contém cenário sintético de persistência/refresh financeira. | AndroidTest não foi executado; combinações completas de datas, parcelas, edição e relatórios exigem ampliar a regressão. |
| Fotos | AndroidTest verifica inclusão/remoção com imagens sintéticas e backup valida vínculo/conteúdo. | Sem execução nesta rodada; não cobre intent real, permissões, cancelamentos, rotação e ciclo completo de salvar/reabrir com captura/galeria. |
| Backup e restauração | Unit tests cobrem transferência, formato e journal; AndroidTest contém cenários de formatos, dados financeiros, fotos, falhas e rollback. | AndroidTest compilou, mas não rodou em dispositivo/emulador conforme restrição. SAF real, interrupções físicas e provedores variados pendem. |
| Billing `FULL_ACCESS` | Unit tests cobrem gate de 30 vendas, entitlement adquirido e estados pendente/indisponível; UI testa estados de apresentação. | Nenhuma compra, reconhecimento ou restauração real de Play Billing foi executada; estado de rede/conta de teste e pacote oficial não validados. |
| PDF e CSV | AndroidTest inspeciona PDF sintético, identidade/paginação; unit tests de CSV cobrem centavos, Unicode, escaping e campos ausentes. | Testes de PDF são AndroidTest não executado aqui; não cobre todos os PDFs/exportação em dispositivo, impressão e compartilhamento externo. |
| Navegação entre telas | AndroidTest cobre retorno em Sobre, algumas ações de menu/relatório e callbacks; existem verificações de filtros e componentes. | Não há evidência de cobertura de todas as rotas origem/destino, Back em todos os diálogos, teclado, descarte de rascunho, process death e recriação durante formulários. |
| Migração SQLite | Unit tests cobrem conversão de regra legada para centavos; validação de backups verifica schema e integridade. | Não foi localizado teste end-to-end que crie uma base SQLite V14 antiga e execute `LocalDatabase.onUpgrade` preservando IDs/relações de clientes, vendas, pagamentos e fotos. |

Foram encontrados 46 testes unitários por variante; nos fontes existem 20 testes de UI e 39 testes de backup instrumentados, mas esses números de fonte **não** significam que tenham passado nesta execução. Só `compileDebugAndroidTestKotlin` foi executado; AndroidTest runtime, emulador/aparelho e Play Console não foram usados.

## Riscos e recomendações para a V2

1. Antes de mudanças de schema, adicionar fixture SQLite sintética da versão anterior e validar migração, restart, IDs/relacionamentos e rollback.
2. Manter uma suíte AndroidTest executável em emulador para UI, fotos sintéticas, pagamentos e backup; reservar aparelho/SAF real para validação manual autorizada.
3. Separar teste de entitlement local de teste end-to-end Play Billing em conta de teste e application ID oficial compatível; não interpretar o primeiro como compra/restauração real.
4. Definir matriz de navegação por pares de tela e estados (Back, cancelamento, teclado, rotação/recriação e rascunho) antes de mudanças extensas de interface.
5. Preservar a baseline de lint e tratar os avisos por impacto; não relaxar regras nem atualizar dependências apenas para silenciar avisos.
6. Ao receber escopo funcional V2, atualizar cenários afetados, executar regressão de dados e manter evidência sintética. As decisões de produto e a matriz V1.0.14→V2.0.0 permanecem na auditoria inicial.

## Não executado

- AndroidTest em runtime, aparelho real, emulador e inspeção visual.
- Compra/restauração real Google Play Billing e consulta à Play Console.
- SAF real, intents de câmera/galeria, compartilhamento externo e atualização de instalação V14.
- AAB, assinatura Release, R8/DEX e medição de artefato Release.

Aguardar as funcionalidades que o proprietário definirá. Esta baseline não aprova uma versão V2 para distribuição.
