# Fase 06 — exportação CSV da projeção financeira V2

**Data:** 07/12/2026
**Branch:** `feature/v2.0-integracao`
**HEAD base:** `8def2030eb51bd7e9f6210440058a04c9e3befcc`
**Pacote Debug:** `com.vendassimples.app.v2preview`, versionCode 14 / versionName 1.0.14. Release oficial, schema e Billing não foram alterados.

## Requisito e implementação

Foi adicionada ao Financeiro a ação **Exportar previsão CSV**, próxima às ações de relatório e PDF. Ela usa o mês atualmente selecionado no Financeiro e solicita destino por `ActivityResultContracts.CreateDocument("text/csv")`. Salva um retrato local no SAF; não compartilha automaticamente nem transmite os dados.

O novo `FinancialProjectionCsvExporter` recebe a lista atual e o mês, reutiliza `FinancialProjection.due`, rejeita competência inválida e exporta somente linhas de parcela cuja `data_vencimento` está no mês selecionado. Cada parcela sai uma única vez; o identificador contém ID da venda pai e ID da parcela. Nenhum agrupamento de linhas reduz a granularidade e não há leitura/escrita direta no banco.

### Formato

- CSV com delimitador `;`, CRLF e UTF-8 com BOM no fluxo do seletor de destino (padrão pt-BR/Excel).
- Valores em centavos `Long` na origem e apresentados com duas casas decimais e vírgula decimal.
- Colunas de parcela: Cliente; Descrição da venda; Identificador da venda/parcela; Número da parcela; Data da compra; Data de vencimento; Valor da parcela; Total pago na parcela; Saldo a receber; Status da parcela.
- Status alinhado ao estado de parcela existente: `QUITADO`, `VENCIDO`, `PAGO PARCIALMENTE` ou `EM ABERTO`. Saldo exportado é `max(saldo, 0)` conforme a projeção.
- Antes do cabeçalho há um registro informativo: “Retrato dos dados no momento da exportação; vencimentos previstos não garantem recebimento.” Mês sem vencimentos produz o aviso e cabeçalho, sem registros de parcela.
- Aspas são duplicadas e campos com delimitador, vírgula, aspas ou quebras de linha são escapados. Unicode e acentos são preservados.

O CSV existente `SalesCsvExporter`, inclusive exportação geral e “Exportar CSV Deste Mês” por `data_venda`, permaneceu intacto. PDF financeiro, relatórios por cliente/período, navegação/menu, fotos, backup/restauração e Billing não foram modificados. Sem alteração de pagamentos históricos, `data_venda`, `data_vencimento`, IDs, relações ou SQLite 3.

## Testes sintéticos e conferência de valores

Adicionado `FinancialProjectionCsvExporterTest` com parser CSV sintético e três testes por variante:

1. Março/2027: parcelas de dois clientes, parcela parcial e quitada, caracteres `;`, vírgula/aspas e parcela de uma venda excluída por vencimento em abril. O arquivo decodificado contém exatamente duas linhas de parcela. Valor contratado exportado: **R$ 175,00**; total pago: **R$ 100,00**; saldo exportado: **R$ 75,00**. As somas de valor e saldo em centavos são comparadas diretamente com `FinancialProjection.installmentAmount` e `FinancialProjection.outstanding` para `2027-03`.
2. Abril/2027 contém somente a segunda parcela; mês vazio e competência inválida geram aviso/cabeçalho sem linha de parcela. Dezembro/2026 → janeiro/2027 valida virada de ano, e duas exportações seguidas retornam bytes idênticos.
3. BOM `EF BB BF`, UTF-8, Unicode (incluindo ideogramas/emoji), escaping, datas brasileiras e valores pt-BR são conferidos. Também há caso de status vencido comparado ao estado já usado pela parcela. O artefato de teste foi aberto por parser CSV independente Python: aviso, cabeçalho de 10 colunas, dados, caracteres e valor/pago/saldo de **R$ 0,01 / R$ 0,00 / R$ 0,01** conferiram.

Este teste verifica a codificação e os bytes exportados, não a abertura no aplicativo Excel real nem a navegação SAF em Android. Câmera/galeria e demais cenários de dispositivo não fazem parte desta mudança.

## Validação automatizada

- Última execução completa anterior à inclusão do caso sintético `VENCIDO`: `:app:testDebugUnitTest` e `:app:testReleaseUnitTest` passaram 52/52; `:app:compileDebugAndroidTestKotlin`, lint (0 erros/66 avisos Debug e 0/68 Release) e `:app:assembleDebug` passaram.
- Reexecução após a inclusão de `VENCIDO`: **NÃO CONCLUÍDA**. O wrapper não encontrou `JAVA_HOME`; ao usar JBR e cache isolado, falhou por rede bloqueada ao baixar dependências. O Gradle instalado localmente também falhou ao carregar `native-platform.dll`. Portanto os seis alvos ainda precisam ser reexecutados após essa última mudança de teste.
- Parser CSV independente: PASSOU para fixture gerada pelo Kotlin.
- `adb devices -l`: consulta executada; lista vazia, AndroidTest runtime NÃO EXECUTADO.

Foi adicionado `testFinancialDashboardOffersProjectionCsv` à suíte instrumentada; ele verifica presença do botão na tela. A compilação passou, mas o teste não foi executado no aparelho por ausência de dispositivo ADB.

Na execução completa anterior, o build fechou `BUILD SUCCESSFUL`. Não houve instalação ou operação de dados em aparelho. Não foram adicionadas supressões de lint. `git diff --check` e links Markdown locais foram conferidos no fechamento; reexecução final dos alvos pendente devido à indisponibilidade de dependências nativas/externas descrita acima.

Os XMLs lint desta execução confirmam 66/68 avisos, zero erros. As categorias correspondem às já listadas na Fase 05; a soma da contagem categórica (40/11/5/3/2 e cinco diagnósticos unitários por variante, mais dois ícones monocromáticos em Release) revela que os resumos iniciais da Fase 05 estavam subcontados em um aviso por variante. Esta correção não atribui um aviso novo à exportação sem baseline comparável.

## APK Debug

- Arquivo: `dist/debug/VendasSimples_V2_Fase06_Debug.apk`.
- Tamanho: **7.495.029 bytes**.
- SHA-256: `2386F1B491987D34F75FE04383937E212EE7B6A38FBF31FAE4C4628E7CB287F3`.
- Package/label confirmados com `aapt`: `com.vendassimples.app.v2preview`, “Vendas Simples — Prévia V2”; code14/name1.0.14.
- `apksigner verify`: válido, assinatura APK v2; certificado Debug SHA-256 `413dc97b411355b68d9a6bab11c2bfda5a5a4f77c2ac82cd20b1cc3fae2f4563`.
- Este APK corresponde à última montagem bem-sucedida antes da inclusão do caso novo de estado `VENCIDO`; a recompilação posterior foi bloqueada. Package, assinatura e hash foram verificados, mas o APK não comprova o teste novo nem foi atualizado com ele.
- Destino Fase06 não existia antes desta tarefa. Um artefato Fase06 intermediário criado nesta mesma tarefa foi substituído após adicionar o aviso de retrato; APKs históricos com outros nomes foram preservados. Nenhum APK foi instalado.

## Pendências e riscos

- Homologar botão, seletor SAF, abertura no Excel pt-BR e telas estreitas/fontes ampliadas em aparelho autorizado e em Light/Dark Mode. ADB não listou dispositivo nesta sessão.
- A nova ação somente exporta dados locais e mantém o CSV histórico; números são retrato atual e não previsão garantida de recebimento.
- ID numérico legado permanece no modelo atual; nenhum tipo de ID, schema, versionamento, Billing, backup ou assinatura Release foi alterado.
- Não houve commit, push, merge, AAB, alteração de versionCode/versionName ou publicação. A aprovação/homologação posterior cabe ao proprietário.
