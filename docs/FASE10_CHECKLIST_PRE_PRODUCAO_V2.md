# Fase 10 — Checklist pré-produção V2.0

- **Atualizado em:** 28/12/2026
- **Candidata em avaliação:** `com.vendassimples.app`, versionCode 15, versionName 2.0.0; AAB local SHA-256 `F427C32B9FB11232CF2ED32F0DBF3926FFA9966384E790BBD88B9C8017B7ED1A`.
- **Regra de evidência:** resultados da Fase 08 são locais e históricos; homologação Fase 09 é relato do proprietário em um dispositivo real sem modelo/API/logs informados. `APROVADO` nesta matriz cobre somente o escopo explicitado na evidência; não representa validação independente ou geral.
- **Estado geral:** **NO-GO para produção**.

## A. Integridade e migração

| Item | Evidência atual | Status | Risco | Ação necessária |
|---|---|---|---|---|
| Atualização V1.0.14→V2.0.0 sobre instalação existente | Proprietário relata atualização pela Play sem desinstalação, abertura e funcionamento em um telefone Android real. | APROVADO | Alto | Registrar modelo/API e evidência disponível sem alterar o relato; executar matriz adicional em ambiente descartável antes de generalizar. |
| Preservação de clientes e vendas | Proprietário relata dados anteriores, clientes e vendas preservados e conferidos. | APROVADO | Alto | Manter como evidência manual de um dispositivo; comparar snapshot sintético em runtime independente. |
| Valores, parcelas, pagamentos e saldos | Proprietário relata conferência manual positiva; não forneceu dataset, contagens ou valores. | APROVADO | Alto | Exercitar cenários sintéticos pagos, parciais e abertos; conferir centavos, IDs e totais. |
| Fotos e históricos | Proprietário relata funcionamento e preservação. | APROVADO | Alto | Conferir vínculos/bytes em fixture e visualização pós-update em mais de uma API quando disponível. |
| Backup e restauração | Não relatados na Fase 09. | PENDENTE | Alto | Validar criação/restauração em cópia descartável, backup legado, arquivo inválido e preservação da licença. |
| Testes de migração/regressão em runtime | Fase 08F compilou AndroidTest, sem runtime. Os 53/53 são históricos com proveniência incompleta, não ligados ao AAB 15. | BLOQUEANTE | Crítico | Executar AndroidTest allowlisted em AVD descartável e guardar API, serial/AVD, comando, XML/log e hashes; complementar com snapshots sintéticos schema 3→6. |

## B. Funcionalidades

| Item | Evidência atual | Status | Risco | Ação necessária |
|---|---|---|---|---|
| Cadastro, edição e pesquisa de clientes | Sem roteiro detalhado da Fase 09. | PENDENTE | Médio | Cobrir cadastro com/sem celular, busca, edição e vínculo por ID em dados sintéticos. |
| Cadastro, edição e arquivamento de produtos | Sem evidência específica da Fase 09. | PENDENTE | Médio | Conferir persistência, preço em centavos, busca e arquivamento. |
| Vendas com múltiplos itens | Sem evidência específica da Fase 09. | PENDENTE | Alto | Testar soma, snapshots de itens e fotos sem duplicar venda lógica/contagem FREE. |
| Descontos | Sem evidência específica da Fase 09. | PENDENTE | Alto | Cobrir fixo/percentual, limites, arredondamento e vendas históricas. |
| Parcelamentos | Proprietário relata parcelas conferidas, sem informar casos. | APROVADO | Alto | Complementar com limites de parcelas, vencimentos e soma exata em centavos. |
| Pagamentos parciais | Proprietário relata pagamentos e saldos conferidos, sem detalhar casos parciais. | PENDENTE | Alto | Executar pagamento parcial, quitação e retomada, conferindo saldo e histórico. |
| Relatórios financeiros | Não especificados no relato. | PENDENTE | Alto | Comparar populações e totais por período antes/depois da migração. |
| Exportações CSV/PDF | Não especificadas no relato. | PENDENTE | Médio | Validar conteúdo, valores, datas, fotos e abertura dos arquivos em fixture. |
| Compartilhamento pelo WhatsApp | Não especificado no relato. | PENDENTE | Médio | Validar composição do conteúdo e ação explícita de compartilhamento, sem enviar a terceiros durante teste. |
| Funcionamento offline | Não especificado no relato. | PENDENTE | Médio | Repetir fluxos locais sem rede; separar dependências de Billing/Play. |
| Personalização do negócio | Não especificada no relato. | PENDENTE | Médio | Conferir persistência, apresentação em PDFs/compartilhamento e compatibilidade de backup. |

## C. Monetização

| Item | Evidência atual | Status | Risco | Ação necessária |
|---|---|---|---|---|
| FREE até 30 vendas | Unitários locais passaram na Fase 08F, mas esta tabela não tem evidência específica por cenário/artefato Play. | BLOQUEANTE | Crítico | Confirmar 30ª venda e não permitir 31ª sem entitlement em teste sintético e faixa Play. |
| Bloqueio da 31ª venda sem compra | Sem evidência específica de runtime Play na Fase 09. | BLOQUEANTE | Crítico | Testar gate no pacote oficial de teste, preservando venda/dados após falha. |
| Compra `full_access` | Não relatada como testada na Fase 09. | BLOQUEANTE | Crítico | Validar transação em conta/licença de teste Play; nunca classificar compra real como aprovada sem evidência específica. |
| Reconhecimento de compra existente | Não relatado. | BLOQUEANTE | Crítico | Confirmar entitlement em retorno/reinstalação conforme fluxo suportado. |
| Restauração de compras | Não relatada. Backup não equivale a restore de compra. | BLOQUEANTE | Crítico | Validar ação de restaurar compras em ambiente Play de teste. |
| Acknowledge de compras | Não relatado. | BLOQUEANTE | Alto | Conferir estados e reconhecimento no fluxo Billing de teste. |
| Falhas, pendências e cancelamentos | Não relatados como testados. | BLOQUEANTE | Alto | Exercitar cancelada, pendente, recusada, indisponível e retry sem perda de dados. |
| Compatibilidade Billing 9.1.0 | Dependência observada na configuração local Fase 08F; comportamento real Play não validado. | BLOQUEANTE | Alto | Validar com app oficial distribuído por faixa de teste e registrar os resultados por estado. |

## D. Segurança e conformidade

| Item | Evidência atual | Status | Risco | Ação necessária |
|---|---|---|---|---|
| Certificado de upload | Fingerprint do AAB/local foi verificado na Fase 08F; compatibilidade com Console é relato do proprietário. | APROVADO | Alto | Obter/verificar fingerprint público na Console e registrar fonte/data quando disponível. |
| Certificado que assina APKs Play | Não verificado diretamente. O AAB de upload não comprova o certificado app-signing. | BLOQUEANTE | Crítico | Confirmar Play App Signing e fingerprint de app signing; obter APK entregue pela Play para comparação. |
| Application ID, versionCode, SDK | Bundletool da Fase 08F confirmou `com.vendassimples.app`, code 15, minSdk 24 e targetSdk 36. | APROVADO | Médio | Reconfirmar metadados no APK/artefato efetivamente entregue pela Play. |
| Permissões Android | Manifesto foi inspecionado na Fase 08F, mas checklist de permissões efetivas para release não está registrado aqui. | PENDENTE | Alto | Revisar merged manifest e justificar cada permissão frente aos fluxos e Data Safety. |
| Política de privacidade | Nenhuma verificação live específica da Fase 09 fornecida. | BLOQUEANTE | Alto | Confirmar URL pública, conteúdo atual e correspondência com comportamento do app. |
| Data Safety na Play Console | Não verificada diretamente nesta fase. | BLOQUEANTE | Crítico | Conferir declaração salva e SDK/fluxos do artefato; registrar fonte e data, sem inferir aprovação. |
| Ausência de credenciais no artefato | Nenhuma varredura do AAB/APKs registrada nesta etapa. | PENDENTE | Alto | Fazer inspeção estática controlada de conteúdo sem exibir/copiar segredos; registrar somente resultado e ferramenta. |
| Aviso de desofuscação | Proprietário relata um aviso e nenhum erro bloqueante exibido; Console não consultada. | PENDENTE | Médio | Identificar texto/artefato exato e confirmar se mapping/R8 se aplica; manter distinção entre aviso e erro. |
| Falhas e ANRs | Métricas Play Vitals não foram fornecidas. | PENDENTE | Alto | Consultar por versão/track após haver dados e definir limites de interrupção. |

## E. Publicação

| Item | Evidência atual | Status | Risco | Ação necessária |
|---|---|---|---|---|
| Produção continua V1.0.14 | Proprietário relata que não houve promoção; faixa atual não consultada. | BLOQUEANTE | Crítico | Confirmar na Console a versão, rollout e estado atuais de produção antes de qualquer decisão. |
| V2.0.0 está somente em teste interno | Proprietário relata disponibilização interna e ausência de promoção; sem evidência direta da Console. | PENDENTE | Alto | Confirmar faixa, países/testadores e status na Console. |
| Países e disponibilidade | Não informados nem conferidos. | PENDENTE | Médio | Revisar seleção por faixa e região antes de produção. |
| Notas de lançamento | Não fornecidas nesta etapa. | PENDENTE | Médio | Preparar e revisar notas coerentes com mudanças reais. |
| Capturas e descrição da loja | Não revisadas nesta etapa. | PENDENTE | Médio | Validar texto/capturas atuais e remover alegações não comprovadas. |
| Estratégia de rollout | Não definida. | PENDENTE | Alto | Definir percentual, critérios de progressão e responsável por monitoramento. |
| Acompanhamento pós-publicação | Não definido. | PENDENTE | Alto | Definir janela, fontes (Vitals, feedback) e responsáveis. |
| Critérios para interromper rollout | Não definidos. | BLOQUEANTE | Alto | Fixar limites observáveis para crash/ANR, falha de migração, Billing e suporte antes de liberar. |

## Gate geral

**NO-GO para produção.** Há relato positivo de atualização e preservação manual num dispositivo, mas Billing real, assinatura de distribuição, Data Safety/Console, backup/restauração, runtime automatizado e controles de rollout permanecem pendentes ou sem comprovação direta. Um cenário manual bem-sucedido não aprova universalmente a versão nem substitui os gates críticos.

Alterar os estados desta matriz somente com evidência datada e identificada. Não publicar, promover ou enviar novo AAB como consequência automática deste checklist.
