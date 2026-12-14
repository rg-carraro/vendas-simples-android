# Fase 07A — simplificação do dashboard financeiro V2

**Data:** 08/12/2026
**Branch/worktree:** `feature/v2.0-integracao` / `.worktrees/v2.0-integracao`
**HEAD-base:** `8def2030eb51bd7e9f6210440058a04c9e3befcc`
**Estado:** matriz Gradle aprovada; APK Debug verificado e copiado; homologação em aparelho pendente.

## Correção de compilação Kotlin — 08/12/2026

Execução do proprietário em `dist/debug/fase07a-logs-20261208-175729` chegou à compilação Debug e falhou em `MainActivity.kt` nas referências `text`, `contentDescription` e `isSelected` do expansor. O log registra os três `Unresolved reference`; nenhum teste foi iniciado.

Causa confirmada no código: `botaoRelatorio(rotulo, acao)` aceita `acao: () -> Unit`, lambda sem receiver `Button`. O corpo anterior escrevia aquelas propriedades como se o `Button` fosse receiver implícito. A correção separa a criação do botão e registra `setOnClickListener`; o callback atualiza explicitamente `expansor.text`, `expansor.contentDescription` e `expansor.isSelected`, mantendo rótulos e estado de expandir/recolher.

O proprietário executou nova validação após corrigir o callback. Os logs posteriores confirmam compilação e matriz; a etapa seguinte falhou apenas no verificador do rótulo. Esse falso negativo foi corrigido abaixo, sem repetir alvos já aprovados. `scripts/validar-fase07a.ps1` foi preservado e corrigido.

## Organização e regras

A tela Financeiro começa com título, seletor de competência e três cards clicáveis: **Vendido no mês**, **A receber no mês** e **Total a receber de clientes**. Valores ausentes são exibidos como `R$ 0,00`. **Detalhamento financeiro** começa recolhido e mantém indicadores existentes, gráficos, projeções, pagamentos registrados, relatórios mensal/por período, PDF, CSV tradicional e previsão CSV.

- **Vendido no mês:** soma em centavos do valor de cada linha de parcela cuja `data_venda` pertence à competência. Cada linha persistida representa um card/parcela e contém o valor da própria parcela; o total integral da venda pai não é repetido.
- **A receber no mês:** soma saldos das parcelas com `data_vencimento` na competência, após pagamentos parciais/quitados, limitando cada saldo negativo a zero.
- **Total a receber de clientes:** soma saldos positivos de todas as parcelas, sem filtro de competência.

O detalhamento lista pagamentos por `data_pagamento`, além do total recebido na competência. A seleção do mês continua persistida em preferência local. Nenhuma mudança de schema SQLite, dados, Billing, versionCode ou versionName foi feita nesta fase.

## Cobertura adicionada

Testes unitários sintéticos cobrem venda à vista quitada, parcelas da mesma venda pai sem duplicidade, pagamento parcial, parcela quitada, mês sem venda com vencimento, mês com venda sem vencimento, saldo global, centavos, saldo negativo limitado a zero e virada dezembro/janeiro. Testes de interface cobrem cards/zeros, pagamentos, detalhamento recolhido/expandido, meses e persistência da competência após reiniciar Activity.

Os logs/XMLs da execução Windows de 08/12/2026 comprovam 55/55 testes unitários Debug e 55/55 Release aprovados, sem falhas, erros ou ignorados. Casos novos de métricas financeiras, quatro testes CSV e `overdueStatusMatchesTheExistingInstallmentState` (`VENCIDO`) estão presentes e aprovados nas duas variantes. Os seis alvos Gradle tiveram `BUILD SUCCESSFUL`; `compileDebugAndroidTestKotlin` comprova compilação, não runtime instrumentado. Lint: 0 erros/68 avisos Debug e 0 erros/70 avisos Release. Evidências e APK estão abaixo.

## Execução no Windows e APK

### Correção do verificador de rótulo — 08/12/2026

O arquivo bruto de `aapt` no log `fase07a-logs-20261208-180946` mostra o rótulo correto em `application-label`, `application-label-pt` e `application-label-pt-BR`. A causa não era o APK: `validar-fase07a.ps1` estava salvo em UTF-8 **sem BOM**. Windows PowerShell 5.1 decodificava o literal `Vendas Simples — Prévia V2` do script pela página ANSI e a comparação exata rejeitava o texto UTF-8 correto vindo do `aapt`.

A rotina `Assert-ApkBadging` e captura de saída UTF-8 foram alinhadas à implementação validada da Fase 06F. O script agora está em UTF-8 com BOM, grava stdout/stderr e `apk-badging.txt` bruto, aceita somente campos `application-label` genéricos/localizados com rótulo exato e mantém as checagens exatas de package e versão, além da assinatura. Parser e harness do verificador passaram no PowerShell 5.1 e PowerShell 7: rótulo correto genérico, `pt-BR`, Unicode, rótulo incorreto/mojibake e package incorreto. Não foi necessário repetir Gradle: a falha ocorreu depois dos seis alvos, e a validação do APK foi refeita diretamente.

Foi preparado `scripts/validar-fase07a.ps1`. No PowerShell do proprietário, na worktree/branch/HEAD acima, o script configura JBR e cache Gradle padrão em modo offline, força tarefas da matriz, verifica XMLs JUnit e casos novos, logs de compilação AndroidTest/lint/build, metadados e assinatura Debug, e só copia o APK após aprovação. O destino é exclusivo e não é sobrescrito.

```powershell
Set-Location 'C:\Users\rgcar\git\vendas-simples-android\.worktrees\v2.0-integracao'
.\scripts\validar-fase07a.ps1
```

O script encerrou após `assembleDebug` por falso negativo do rótulo. A saída bruta de `aapt` confirma o texto correto; corrigida a codificação, a verificação manual do mesmo APK de `app/build/outputs/apk/debug/app-debug.apk` passou, sem recompilação. Artefato copiado: `dist/debug/VendasSimples_V2_Fase07A_Debug.apk` (7.347.411 bytes), SHA-256 `B508019A1FA84D609F888E46F5B8D90DE4F9272D66A78B52A6ECB886D5168F53`. `aapt`: package `com.vendassimples.app.v2preview`, `versionCode 14`, `versionName 1.0.14`, campo `application-label: Vendas Simples — Prévia V2`. `apksigner verify`: assinatura APK v2 válida, certificado Debug SHA-256 `413dc97b411355b68d9a6bab11c2bfda5a5a4f77c2ac82cd20b1cc3fae2f4563`. Manifesto de rastreio: `dist/debug/VendasSimples_V2_Fase07A_Debug.apk.build-info.txt`.

Saída bruta de `aapt`: `dist/debug/fase07a-logs-20261208-180946/apk-badging.stdout.log`. O script corrigido também grava `apk-badging.txt` e `aapt-stderr.log` em execuções futuras. Nenhum APK anterior foi sobrescrito.

## Pendências

1. O proprietário relatou homologação manual 07A (8/8) e 07B (19/19) no Galaxy S22; teste instrumentado runtime continua pendente e não se infere cobertura além dos cenários listados.
2. Upgrade V1.0.14 → V2.0.0 e Billing oficial permanecem pendentes antes de avaliar Release. O uso de SAF/Excel foi relatado pelo proprietário, sem verificação por logs independentes.

Não é necessário repetir a matriz nem `assembleDebug` para corrigir a codificação: apenas o script mudou após os alvos aprovados, e o APK já produzido foi inspecionado e validado diretamente. O script protege o destino existente contra sobrescrita.

Sem commit, push, merge, instalação ou publicação.

## Homologação manual relatada pelo proprietário — 08/12/2026

**Registro:** HOMOLOGAÇÃO MANUAL RELATADA PELO PROPRIETÁRIO — GALAXY S22.

O proprietário informa 8/8 itens aprovados manualmente: (1) três cards financeiros visíveis; (2) valor vendido no mês correto; (3) valor a receber no mês correto; (4) saldo global estável ao trocar competência; (5) detalhamento expansível funcionando; (6) gráficos, pagamentos e CSV/PDF acessíveis; (7) temas claro e escuro funcionando; (8) textos sem cortes na tela.

Classificação: **RELATADO PELO PROPRIETÁRIO — APROVADO 8/8**. Não é execução instrumentada; não foram anexados logs, capturas ou gravação. AndroidTest runtime continua **NÃO EXECUTADO**. Este resultado cobre apenas os oito itens listados e não aprova os demais fluxos da Fase 07B.

## Fase 07B — roteiro de regressão funcional

O checklist prático original para execução em dados sintéticos está em [Próximas ações](NEXT_STEPS.md#fase-07b--checklist-pratico-galaxy-s22). O estado **NÃO EXECUTADO** era o estado inicial do plano, antes da homologação informada posteriormente.

### Reconciliação da homologação manual — 07B

**Identificação:** HOMOLOGAÇÃO MANUAL RELATADA PELO PROPRIETÁRIO — GALAXY S22. Em 12/12/2026, o proprietário declarou que informou os resultados em duas mensagens sucessivas: 17 cenários aprovados e dois não executados na primeira; depois, os dois restantes também foram executados e aprovados. Resultado consolidado declarado: **19/19 aprovados, zero falhas relatadas, zero pendências no conjunto manual 07B**. Não foram fornecidos logs técnicos, capturas ou relatório instrumentado individual. Este registro é relato do proprietário, não validação independente.

Os 19 cenários informados e sua relação com o roteiro original de 18 itens são:

| Cenário informado pelo proprietário | Resultado relatado | Item(ns) do roteiro original de 18 itens | Correspondência/limite |
|---|---|---|---|
| 1. Cadastrar cliente fictício | APROVADO | 1 | Direta |
| 2. Editar dados do cliente | APROVADO | 1 | Direta |
| 3. Criar venda à vista | APROVADO | 2 | Direta |
| 4. Criar venda parcelada | APROVADO | 3 | Direta |
| 5. Conferir histórico do cliente | APROVADO | 8 | Direta |
| 6. Registrar pagamento parcial | APROVADO | 4 | Direta |
| 7. Conferir redução do saldo a receber | APROVADO | 4 | Complementa o mesmo fluxo; não é um item separado no roteiro |
| 8. Quitar parcela e confirmar saldo zero | APROVADO | 5 | Direta |
| 9. Conferir vendido no mês e total a receber | APROVADO | — | Sem correspondência explícita no roteiro de 18 itens |
| 10. Trocar competência e conferir vencimentos | APROVADO | 11 | Parcial: roteiro verifica exportação por competência; não descreve essa conferência de dashboard |
| 11. Exportar CSV tradicional | APROVADO | 10 | Direta |
| 12. Exportar previsão CSV e abrir no Excel | APROVADO | 11 e 12 | Direta para previsão e abertura desse CSV; não afirma abertura do CSV tradicional no Excel |
| 13. Exportar PDF e abrir pelo seletor de arquivos | APROVADO | 13 | Direta |
| 14. Compartilhar venda fictícia pelo WhatsApp | APROVADO | 18 | Direta; envio ou interrupção antes do envio não foi especificado |
| 15. Fechar a prévia e reabrir, conferindo persistência de clientes, vendas, pagamentos, fotos e competência | APROVADO | 15 e parte de 9 | Parcial; cenário combina persistência e fotos, não especifica verificação do vínculo de foto com venda |
| 16. Adicionar foto pela galeria | APROVADO | 9 | Direta |
| 17. Adicionar foto pela câmera | APROVADO | 9 | Direta |
| 18. Conferir visualização das fotos | APROVADO | 9 | Direta |
| 19. Conferir temas claro e escuro | APROVADO | — | Sem correspondência explícita no roteiro de 18 itens |

**Itens originais sem correspondência direta e que não devem ser inferidos como executados:** edição de venda (6), exclusão de venda (7), backup/restauração (14), limite FREE de 30 vendas (16) e bloqueio da 31ª venda (17). O item original 12 cobre Excel para ambos os CSVs; o relato menciona apenas abrir a previsão CSV. Esses limites não alteram o resultado declarado 19/19, que se refere ao conjunto diferente de cenários informado pelo proprietário.

Automação: 55/55 testes unitários Debug e 55/55 Release, compilação de AndroidTest, lint sem erros e APK validado conforme evidências da seção anterior. **AndroidTest em runtime permanece NÃO EXECUTADO.** Também permanecem pendentes os testes destrutivos de backup/restauração, upgrade V1.0.14 → V2.0.0 e Billing oficial/Play.

### Avaliação dos AndroidTests Preview

A variante Debug usa exclusivamente `com.vendassimples.app.v2preview`; confirmar o applicationId no artefato antes de considerar qualquer execução. `compileDebugAndroidTestKotlin` aprovado comprova somente compilação do runner. A execução runtime pode ser avaliada em emulador/dispositivo isolado com dados sintéticos e sem limpar dados existentes. Não executar automaticamente testes destrutivos. Se um teste exigir limpeza/reinstalação ou substituir estado, deixá-lo **NÃO EXECUTADO** até haver ambiente isolado descartável. Testes de Billing oficial exigem Google Play, produto/faixa e conta tester; não são homologáveis pelo pacote Preview.
