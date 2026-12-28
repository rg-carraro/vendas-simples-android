# Plano de validação

Status atualizado em 07/10/2026: há aplicativo Android neste repositório. O usuário informou 19 cenários aprovados no Alpha. A validação da alteração atual está no [relatório de UI/UX e Billing](ATUALIZACAO_ALPHA_UI_BILLING.md); não reaproveitar marcações da origem nem tratar testes anteriores como aprovação desta atualização.

O build Android já foi executado com sucesso em 29/09/2026 usando o JDK bundled do Android Studio. Isso valida compilação, não os fluxos funcionais; os achados estão em [AUDITORIA_PRE_BILLING.md](AUDITORIA_PRE_BILLING.md).

## Documentação nesta fase

Verificar links locais, consistência entre escopo e backlog, frontmatter das skills e ausência de código/dados importados. Revisar mudanças apenas no destino e conferir estado da origem em leitura sem locks opcionais.

## Cenários futuros

### V2.0 — Dashboard financeiro Fase 07A

| Cenário | Resultado esperado |
|---|---|
| Venda à vista e venda parcelada | “Vendido no mês” soma valores de parcelas uma vez pela `data_venda`; pagamentos não são tratados como venda. |
| Parcela parcialmente paga, quitada ou saldo negativo inconsistente | “A receber no mês” usa `data_vencimento`, desconta pagamentos e limita cada saldo a zero; parcela quitada não deixa pendência. |
| Mês sem venda com vencimentos; mês com venda sem vencimentos | Vendas e recebíveis aparecem em suas competências distintas, sem misturar `data_venda` e `data_vencimento`. |
| Total global e múltiplas parcelas do mesmo pai | Soma cada saldo de parcela uma vez em centavos, em todos os meses. |
| Virada do ano, competência vazia e reinício | Indicadores corretos com `R$ 0,00` quando vazios; competência escolhida permanece após reinício. |
| Detalhamento e pagamentos recebidos | Seção expansível preserva gráficos/relatórios/PDF/CSVs e lista pagamentos pela data registrada. |

Cobertura automatizada adicionada para Fase 07A; execução da matriz, runtime instrumentado e homologação no S22 devem ser registrados separadamente no relatório da fase.

| ID | Cenário | Resultado esperado |
| --- | --- | --- |
| V-01 | Instalação limpa e modo avião | Primeiro uso vazio; venda salva e recuperada após reinício |
| V-02 | Venda de R$ 100,00, pagamentos de R$ 30,00 e R$ 20,00 | Pago R$ 50,00; saldo R$ 50,00 em card, cliente e relatório |
| V-03 | R$ 100,00 em três parcelas | Soma R$ 100,00; centavo residual conforme decisão Q-03 |
| V-04 | Vencimento no dia 31, fevereiro e virada de ano | Datas conforme calendário escolhido, sem mudança silenciosa de regra |
| V-05 | Correção de pagamento e edição/exclusão de parcela paga | Efeitos e confirmação conforme Q-04; sem órfãos ou totais duplicados |
| V-06 | Zero, negativo, valor acima do saldo e entrada inválida | Comportamento explícito conforme Q-03; nenhum crash ou persistência parcial |
| V-07 | Venda sem foto, várias fotos, câmera cancelada e permissão negada | Venda sem foto funciona; imagens válidas persistem em todas as parcelas |
| V-08 | Busca combinada com filtros; histórico do cliente | Lista consistente; totais da compra não dependem de subconjunto incompleto |
| V-09 | Venda em janeiro paga em fevereiro | Indicador recebido obedece Q-05; período está claro no painel/PDF |
| V-10 | Trocar mês após relatório por período; mês vazio | Painel, detalhamento e PDF usam o mês correto, inclusive totais zerados |
| V-11 | PDF com várias fotos e CSV com acentos/separadores | Conteúdo íntegro, totais conferidos; documentos legíveis e CSV interpretável |
| V-12 | Cobrar parcela parcial, quitada e compra com vínculo incompleto | Texto sem total estimado; quitada não gera cobrança indevida; envio sob controle do usuário |
| V-13 | Criar backup após gravar venda/pagamento/foto | Cópia consistente; inspeção isolada comprova registros, relações e BLOBs |
| V-14 | AleJoias original e Vendas Simples no mesmo aparelho | Apps/dados independentes; original preservado |
| V-15 | APK comercial anterior instalado | Atualização ou coexistência corresponde à decisão Q-02 e assinatura |
| V-16 | Tela estreita, fonte ampliada, teclado e rotação | Sem campos/ações inacessíveis ou sobreposição do cabeçalho |
| V-17 | Alertas com app aberto/fechado e permissão negada | Resultado registrado por ambiente; sem prometer comportamento não comprovado |
| V-18 | Venda 07/12/2026 de R$ 900,00 em 3 parcelas; mês futuro, pagamento parcial/quitado e múltiplos clientes | Conferir datas de vencimento retornadas do banco; parcela de R$ 300,00 com R$ 100,00 pago deixa R$ 200,00; sem duplicidade, saldo negativo projetado, erro em mês vazio ou confusão entre data de venda, vencimento e pagamento |
| V-19 | Exportação CSV de projeção em março/abril 2027, competência vazia e virada de ano; parcial/quitada, caracteres especiais, repetição | Uma linha por parcela de `data_vencimento`; aviso de retrato, 10 colunas, centavos e total valor/saldo iguais à `FinancialProjection`; validar UTF-8/BOM, `;`, decimal pt-BR, arquivo SAF e leitura no Excel |

Após implementação, compilar com o wrapper do destino (`.\gradlew.bat assembleDebug`, se adotado) e executar cenários em aparelho/emulador. Registrar versão/commit, versão Android, dispositivo, dados sintéticos, resultado e falhas. Testar no mínimo a versão Android mínima adotada e uma versão recente pertinente ao piloto.

Backup: inspeção estrutural do arquivo não é teste de restauração pela UI. Quando existir recuperação, testar arquivo inválido, versão incompatível, interrupção e preservação da base anterior. Migrações exigem fixtures sintéticas das versões suportadas.

## Registro de execução

Cada execução deve informar data, responsável, commit, ambiente, IDs dos cenários, resultado (passou/falhou/não executado), evidências e limitações. Resultados de build e testes desta atualização estão no relatório vinculado acima. Homologação manual deve registrar dispositivo, Android e evidências.

## Versão 11 — 11/10/2026

Preparação solicitada de versionCode 11 / versionName 1.0.11. Consulte [relatório e checklist da versão 11](RELEASE_V11.md). Resultados da V10 não homologam esta versão. Upload na Play Console e validação manual permanecem separados da geração do bundle.

Complemento de backup do nome: 21 testes unitários por variante e 12 execuções instrumentadas no AVD Build10/API 35 aprovados, incluindo nova execução em outro processo. Resultados, limites e checklist de compatibilidade dos formatos 1/2 em [RELEASE_V11.md](RELEASE_V11.md). Homologação manual do SAF, celular, PDFs/WhatsApp e Billing permanece pendente.
# Complemento de validação — catálogo com foto (Fase 07D)

## Automatizado, pendente de execução

- Banco novo sem foto e banco legado schema 3/4 migrado até schema 5.
- Foto sintética adicionada, substituída, removida e persistida após reabrir SQLite.
- Backup/restauração schema 5 com foto e restauração de backup schema 4 sem foto.
- Integridade/referência `FOTOS_PRODUTO.id_produto`; preservar `FOTOS_VENDA`.
- UI com banco de teste isolado: controles Galeria/câmera/remoção, confirmação ao descartar, linha responsiva, pesos/áreas de toque e callbacks Editar/Arquivar.

## Homologação manual pendente — Galaxy S22

Com APK Debug cuja package/assinatura forem conferidos, validar Galeria e câmera, cancelar seletores, adicionar/substituir/remover, reiniciar e confirmar miniatura, catálogo sem foto, Editar/Arquivar/Reativar, tela estreita/fonte ampliada e backup/restauração sintéticos. Não desinstalar pacote prévio se assinatura divergir; não usar ou apagar dados comerciais. AndroidTest compilado não substitui execução em aparelho.

## Fase 07E — Nova Venda com clientes e produtos

**Automatizado: NÃO EXECUTADO.** Tentativa unitária offline parou primeiro por `JAVA_HOME` ausente. Depois de apontar para o JBR 21 e cache padrão existente, Wrapper não abriu `gradle-8.11.1-bin.zip.lck` (Access denied). Nenhum cache/ACL foi alterado, nenhum APK foi produzido. Testes unitários/instrumentados estão preparados no código, mas não têm resultado até executar a matriz em ambiente Windows com acesso autorizado ao cache.

**Galaxy S22: PENDENTE.** Validar sugestões cliente/produto, quantidade 1 e incrementos, subtotal e desconto, remoção, foto de catálogo histórica, fluxo manual sem itens, pagamento parcial, reabertura e restauração sintética. Conferir package e certificado antes de instalar; preservar a prévia e os dados existentes. Roteiro e desenho do schema: [relatório 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md).

**Correção Kotlin:** `convertResultToString` foi movido para um `Filter` próprio no `SuggestionArrayAdapter`. A compilação Debug foi tentada de novo em 14/12/2026; não chegou ao compilador por `AccessDeniedException` em `gradle-8.11.1-bin.zip.lck`. Resultado da correção: **não confirmado por build**.

**Ajuste de homologação — menu Clientes (14/12/2026): PENDENTE.** Código separa o relatório financeiro da tela Cadastro de Clientes; o relatório só mostra clientes que têm vendas e conserva vendas legadas sem ID pelo nome histórico. Teste instrumentado foi atualizado para cadastro sem vendas e navegação de volta, mas não executado. Ainda validar busca nas duas telas, edição do nome/celular sem mudança dos valores históricos, seleção por ID na Nova Venda e back Android/seta. Sem build ou APK novo; o bloqueio do Gradle está descrito no [relatório 07E](FASE07E_IMPLEMENTACAO_NOVA_VENDA_V2.md).

**Crash ao abrir Nova Venda — investigação 14/12/2026: CAUSA NÃO CONFIRMADA.** O proprietário relata fechamento no Galaxy S22. ADB não iniciou para coletar logcat (`Cannot mkdir '\\.android': Permission denied`). AndroidTests sintéticos adicionados para abertura/cancelamento em banco vazio, banco com cliente/produtos (com e sem foto) e venda anterior, e após migração schema 5→6; todos verificam ausência de venda criada pelo simples acesso. Não executados porque o Wrapper não acessou o lock Gradle. Antes de nova homologação, executar esses testes/build no Windows autorizado e reproduzir com logcat; no Galaxy S22, conferir package/certificado e preservar dados atuais.

**Atualização com stack trace fornecido pelo proprietário — causa confirmada, validação pendente.** `EmptyList.clear` em `ArrayAdapter.clear` dentro de `SuggestionArrayAdapter.publishResults`. Adaptador agora recebe `MutableList`, passa uma cópia mutável própria ao `ArrayAdapter` e verifica thread principal ao publicar. Teste cobre filtro vazio, resultado→vazio→resultado e ID preservado; abertura e migração 5→6 também estão cobertas. Nenhum teste/build executado e nenhum APK novo instalado. Não considerar o crash resolvido no S22 até compilar, executar o runner `final-ui`, gerar/instalar o APK atual e repetir o cenário.

Tentativa de compilação: JBR 21.0.10 válido; Gradle sem cache explícito tentou criar lock em `<GRADLE_USER_HOME>` e falhou. Com cache existente `<GRADLE_USER_HOME>`, falhou com `AccessDeniedException` no `gradle-8.11.1-bin.zip.lck` antes de compilar. `git diff --check` sem erros; testes e APK permanecem pendentes.

**Ajuste de Nova Venda (14/12/2026): PENDENTE DE EXECUÇÃO.** Causa do controle incompleto confirmada no layout: os botões herdavam `MATCH_PARENT` dentro de linha horizontal. Controles agora têm dimensões explícitas, quantidade, `+`, diminuição desativada em 1 e ação acessível de remover; AndroidTest exercita 280/320/360 dp e callbacks. Teste unitário acrescenta valores Brinco Pérola (R$ 99,00) e limites de desconto. Campos foram compactados; adapters permanecem estáveis; desconto excessivo e parcelas inválidas bloqueiam salvamento, e valor manual é restaurado ao remover o último item. Sem alteração de schema/dados. Testes ainda não executados: Wrapper bloqueado por `AccessDeniedException` no `gradle-8.11.1-bin.zip.lck`; APK novo e homologação S22 pendentes.

**Nova Venda e Cadastro de Clientes — ajustes 07E (14/12/2026): PENDENTE DE TESTES.** O desconto mantém R$ como padrão e suporta percentual 0–100, arredondamento HALF_UP para centavos e conversão entre modos sem gravar tipo novo. Persistência é somente monetária; nenhuma interpretação histórica muda. Lixeira azul, cartões compactos com telefone real do cadastro e busca expansível com botão Buscar. Testes de regra/UI adicionados, ainda sem execução. O proprietário relata que a compilação anterior passou e APK foi instalado no S22, mas isso antecede ou não comprova este diff. Executar seis alvos Gradle e homologar este pacote após novo APK.

### Correção do teste de conversão de desconto — 15/12/2026

Causa observada no XML: expected `10,10`, actual `10,1`; era diferença de apresentação causada por `stripTrailingZeros`, não pelo cálculo em centavos. Formatador mantém duas casas mínimas e precisão adicional. Testes acrescentados para exemplos R$ 99,00→R$ 89,10/R$ 89,00, arredondamento HALF_UP de frações de centavo e subtotal de vários produtos. A execução foi tentada por três caminhos e permanece pendente: Wrapper sem acesso ao `.zip.lck`, distribuição direta com cache local sem plugin AGP offline, distribuição direta com cache do usuário sem `native-platform.dll`. Nenhuma alteração de schema, migrações ou backup.

## Atualização da validação Fases 07D/07E — 15/12/2026

Logs locais 20261215-102108 confirmam os seis alvos Gradle concluídos: testDebugUnitTest 64/64 e testReleaseUnitTest 64/64, zero falhas/erros/ignorados; compileDebugAndroidTestKotlin, lintDebug, lintRelease e assembleDebug BUILD SUCCESSFUL. O APK gerado foi verificado como package com.vendassimples.app.v2preview, versionCode 14, versionName 1.0.14, 7.406.507 bytes, SHA-256 F86963F86D15489FC7C84827BFB9668B39BE5F8023350C368DF2ACCFA076E32C, certificado Debug v2 a02778cc746bdeb375dc9ab85f5157ea506b2ee1764b65296e5771e57942fde4.

O proprietário relata que atualizou o APK sem desinstalação e aprovou manualmente 13 fluxos no Galaxy S22. Isso não executa AndroidTest em runtime. Permanecem pendentes testes instrumentados em runtime, migração/restauração formal a partir da V1.0.14 e regressão após a migração de fotos, pagamentos, relatórios e exportações. A V2.0 não está aprovada para produção.

## Gate de compatibilidade com V1.0.14 — 15/12/2026

Schema 3 da V1.0.14 e migrações locais até schema 6 foram auditados estaticamente. O teste sintético representativo schema 3→6 foi acrescentado, mas não executado. A matriz atual não iniciou: Wrapper bloqueado ao obter Gradle 8.11.1 offline; Gradle direto iniciou, mas AGP 8.9.1 não existe no cache isolado. ADB falhou ao criar `\\.android`; não há runtime nem APK novo nesta auditoria. Ver [relatório detalhado](GATE_COMPATIBILIDADE_V1.0.14_V2.md). Manter **NO-GO para produção** até runtime isolado, migração/restauração, saídas e atualização oficial controlada serem comprovados.

### Preparação do runtime instrumentado — 15/12/2026

Nenhum emulador ou AndroidTest foi iniciado. O SDK local contém `adb.exe`, `emulator.exe` e imagem API 35; não há AVD registrado nem `avdmanager`/`sdkmanager`. A criação exige instalar Android SDK Command-line Tools explicitamente; usar somente o AVD descartável e métodos filtrados de `BackupInstrumentedTests` do [runbook](ANDROIDTEST_ISOLAMENTO_INTEGRIDADE_V2.md). A suíte `final-ui` altera estado do app alvo durante a execução e deve ficar fora do dispositivo com dados reais. Runtime pendente; gate **NO-GO**.
