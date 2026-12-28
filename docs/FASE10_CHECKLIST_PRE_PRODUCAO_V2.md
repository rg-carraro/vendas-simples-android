# Fase 10 — Checklist pré-produção V2.0

- **Atualizado em:** 28/12/2026
- **Candidata em avaliação:** `com.vendassimples.app`, versionCode 15, versionName 2.0.0; AAB local SHA-256 `F427C32B9FB11232CF2ED32F0DBF3926FFA9966384E790BBD88B9C8017B7ED1A`.
- **Regra de evidência:** resultados da Fase 08 são locais e históricos; Fases 09/10 incluem relato manual do proprietário em um dispositivo real sem modelo/API/logs informados. `APROVADO` cobre somente o escopo explicitado; não representa validação independente ou geral.
- **Estado geral:** **NO-GO para produção**.

## A. Integridade e migração

| Item | Evidência atual | Status | Risco | Ação necessária |
|---|---|---|---|---|
| Atualização V1.0.14→V2.0.0 sobre instalação existente | Proprietário relata atualização pela Play sem desinstalação, abertura e funcionamento em um telefone Android real. | APROVADO | Alto | Registrar modelo/API e evidência disponível sem alterar o relato; executar matriz adicional em ambiente descartável antes de generalizar. |
| Preservação de clientes e vendas | Proprietário relata dados anteriores, clientes e vendas preservados e conferidos. | APROVADO | Alto | Manter como evidência manual de um dispositivo; comparar snapshot sintético em runtime independente. |
| Valores, parcelas, pagamentos e saldos | Proprietário relata conferência manual positiva; não forneceu dataset, contagens ou valores. | APROVADO | Alto | Exercitar cenários sintéticos pagos, parciais e abertos; conferir centavos, IDs e totais. |
| Fotos e históricos | Proprietário relata funcionamento e preservação. | APROVADO | Alto | Conferir vínculos/bytes em fixture e visualização pós-update em mais de uma API quando disponível. |
| Backup e restauração | Proprietário relata criação de backup e restauração de backup antigo no dispositivo testado; origem exata desconhecida. | APROVADO (escopo manual relatado) | Alto | Completar em fixture descartável: backup legado identificado, arquivo inválido, integridade/conteúdo e preservação da licença independente do backup. |
| Testes de migração/regressão em runtime | Fase 08F compilou AndroidTest, sem runtime. Os 53/53 são históricos com proveniência incompleta, não ligados ao AAB 15. | BLOQUEANTE | Crítico | Executar AndroidTest allowlisted em AVD descartável e guardar API, serial/AVD, comando, XML/log e hashes; complementar com snapshots sintéticos schema 3→6. |

## B. Funcionalidades

| Item | Evidência atual | Status | Risco | Ação necessária |
|---|---|---|---|---|
| Cadastro, edição e pesquisa de clientes | Sem roteiro detalhado da Fase 09. | PENDENTE | Médio | Cobrir cadastro com/sem celular, busca, edição e vínculo por ID em dados sintéticos. |
| Cadastro, edição e arquivamento de produtos | Sem evidência específica da Fase 09. | PENDENTE | Médio | Conferir persistência, preço em centavos, busca e arquivamento. |
| Vendas com múltiplos itens | Sem evidência específica da Fase 09. | PENDENTE | Alto | Testar soma, snapshots de itens e fotos sem duplicar venda lógica/contagem FREE. |
| Novas vendas com licença já ativa após atualização | Proprietário relata novas vendas sem solicitação de nova compra no dispositivo em que `full_access` continuou ativo. | APROVADO (escopo manual relatado) | Alto | Não extrapolar para FREE 30/31 nem para compra nova; executar os gates separados abaixo. |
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
| FREE até 30 vendas | Regra estática e teste unitário presente; nenhum teste foi executado nesta Fase 10. | BLOQUEANTE | Crítico | Executar teste unitário específico e fluxo em faixa Play: permitir a 30ª venda e bloquear a tentativa da 31ª sem entitlement. |
| Bloqueio da 31ª venda sem compra | Sem evidência específica de runtime Play na Fase 09. | BLOQUEANTE | Crítico | Testar gate no pacote oficial de teste, preservando venda/dados após falha. |
| Compra `full_access` | Não relatada como testada na Fase 09. | BLOQUEANTE | Crítico | Validar transação em conta/licença de teste Play; nunca classificar compra real como aprovada sem evidência específica. |
| Continuidade de licença `full_access` já ativa na atualização | Proprietário relata licença ativa na V1 e mantida na V2 no mesmo dispositivo. | APROVADO (continuidade no update relatado) | Crítico | Limita-se ao update relatado; não comprova nova compra nem restore pós-reinstalação. |
| Reconhecimento de compra existente pelo Play após reconexão/reinstalação | Sem evidência específica do fluxo Play após reinstalação. | BLOQUEANTE | Crítico | Validar em conta de teste e dispositivo descartável; registrar resposta Play e entitlement. |
| Restauração de compras | Não testada. O restore de backup relatado é distinto de restaurar entitlement do Google Play. | BLOQUEANTE | Crítico | Validar ação de restaurar compras em ambiente Play de teste, inclusive após reinstalação em dispositivo descartável. |
| Acknowledge de compras | Não relatado. | BLOQUEANTE | Alto | Conferir estados e reconhecimento no fluxo Billing de teste. |
| Falhas, pendências e cancelamentos | Não relatados como testados. | BLOQUEANTE | Alto | Exercitar cancelada, pendente, recusada, indisponível e retry sem perda de dados. |
| Compatibilidade Billing 9.1.0 | Dependência observada na configuração local Fase 08F; comportamento real Play não validado. | BLOQUEANTE | Alto | Validar com app oficial distribuído por faixa de teste e registrar os resultados por estado. |

## D. Segurança e conformidade

| Item | Evidência atual | Status | Risco | Ação necessária |
|---|---|---|---|---|
| Certificado de upload | Fingerprint do AAB/local foi verificado na Fase 08F; compatibilidade com Console é relato do proprietário. | APROVADO | Alto | Obter/verificar fingerprint público na Console e registrar fonte/data quando disponível. |
| Certificado que assina APKs Play | Não verificado diretamente. O AAB de upload não comprova o certificado app-signing. | BLOQUEANTE | Crítico | Confirmar Play App Signing e fingerprint de app signing; obter APK entregue pela Play para comparação. |
| Application ID, versionCode, SDK | Bundletool da Fase 08F confirmou `com.vendassimples.app`, code 15, minSdk 24 e targetSdk 36. | APROVADO | Médio | Reconfirmar metadados no APK/artefato efetivamente entregue pela Play. |
| Permissões Android | Manifesto-fonte inspecionado na Fase 10: `POST_NOTIFICATIONS`; FileProvider não exportado. Merged manifest não extraído. | PENDENTE | Alto | Conferir merged manifest/AAB e justificar permissões efetivas frente aos fluxos e Data Safety. |
| Política de privacidade | Nenhuma verificação live específica da Fase 09 fornecida. | BLOQUEANTE | Alto | Confirmar URL pública, conteúdo atual e correspondência com comportamento do app. |
| Data Safety na Play Console | Não verificada diretamente nesta fase. | BLOQUEANTE | Crítico | Conferir declaração salva e SDK/fluxos do artefato; registrar fonte e data, sem inferir aprovação. |
| Ausência de credenciais no artefato | Varredura heurística do AAB leu 943/943 arquivos e não encontrou os padrões direcionados a chaves privadas, service account, chaves Google/AWS e campos de keystore. | PENDENTE | Alto | Fazer scanner abrangente/revisão independente; resultado heurístico não prova ausência absoluta de segredos. |
| Aviso de desofuscação | Proprietário relata um aviso e nenhum erro bloqueante exibido; Console não consultada. | PENDENTE | Médio | Identificar texto/artefato exato e confirmar se mapping/R8 se aplica; manter distinção entre aviso e erro. |
| Falhas e ANRs | Métricas Play Vitals não foram fornecidas. | PENDENTE | Alto | Consultar por versão/track após haver dados e definir limites de interrupção. |

## E. Publicação

| Item | Evidência atual | Status | Risco | Ação necessária |
|---|---|---|---|---|
| Produção continua V1.0.14 | Proprietário relata que não houve promoção; faixa atual não consultada. | BLOQUEANTE | Crítico | Confirmar na Console a versão, rollout e estado atuais de produção antes de qualquer decisão. |
| V2.0.0 está somente em teste interno | Proprietário relata disponibilização interna e ausência de promoção; sem evidência direta da Console. | PENDENTE | Alto | Confirmar faixa, países/testadores e status na Console. |
| Países e disponibilidade | Não informados nem conferidos. | PENDENTE | Médio | Revisar seleção por faixa e região antes de produção. |
| Notas de lançamento | Rascunho pt-BR preparado abaixo. | PENDENTE | Médio | Revisar contra o build efetivamente entregue antes de enviar a release para revisão. |
| Capturas e descrição da loja | Não revisadas nesta etapa. | PENDENTE | Médio | Validar texto/capturas atuais e remover alegações não comprovadas. |
| Estratégia de rollout | Proposta documental: 10% → 25% → 50% → 100%, com revisão antes de cada avanço. | PREPARADO; depende de GO | Alto | Aplicar somente após fechamento dos gates críticos e decisão explícita do proprietário na Console. |
| Acompanhamento pós-publicação | Proposta documental: acompanhar Play Vitals, feedback e relatos de suporte em cada etapa. | PREPARADO; depende de GO | Alto | Designar responsável e registrar métricas/horários de cada revisão antes da publicação. |
| Critérios para interromper rollout | Critérios definidos abaixo como proposta do projeto. | PREPARADO; depende de GO | Alto | Aplicar parada imediata ao primeiro sinal crítico; manter NO-GO até decisão de publicação. |

## Ações pendentes na Play Console

- **Certificados:** abrir Play Console → Vendas Simples → **App integrity → Play App Signing**. Registrar os fingerprints públicos do certificado de app signing e do certificado de upload, além do estado da assinatura gerenciada. O certificado do AAB local é de upload e não substitui o certificado que assina os APKs entregues.
- **Dados e política:** abrir **Monitor and improve → Policy and programs → App content → Data safety** e conferir a declaração; em **App content → Privacy policy**, confirmar a URL pública e o estado salvo.
- **Track/versionCode:** abrir **Test and release → Latest releases and bundles** para confirmar code 15 em teste interno; abrir **Test and release → Production** e confirmar versão ativa, países e rollout antes de criar rascunho. Só então tentar **Create new release → Add from library** e escolher o bundle já enviado com code 15. Se não estiver selecionável, interromper e investigar; não gerar AAB novo automaticamente.
- **Aviso de desofuscação:** em **Monitor and improve → Android vitals → Crashes and ANRs**, revisar o aviso, símbolos/mapping e dados por versão. Não inferir que o aviso é não bloqueante apenas pelo relato anterior.
- **Billing de teste:** usar faixa de teste e conta de licença de teste, nunca transação real; registrar compra nova, cancelamento, pendência, reconhecimento, reconnect e restore pós-reinstalação separadamente da licença mantida após update.

## Plano gradual proposto

Este plano é uma proposta operacional do projeto, não uma aprovação para publicar nem uma regra imposta pelo Google. A atualização V1.0.14→V2.0.0 é uma atualização de app existente; a Play permite staged rollout para atualizações e ajuste manual do percentual. O console não aumenta o percentual sozinho. Para iniciar, entrar em **Play Console → Vendas Simples → Test and release → Production → Releases → Create new release**. Se o code 15/AAB já enviado estiver disponível na biblioteca, escolher **Add from library**, confirmar `com.vendassimples.app` / `15` / `2.0.0` e o SHA/identidade registrados; não fazer upload de outro bundle. Se code 15 não puder ser selecionado ou a Console exigir versão corrigida, parar e reavaliar, sem criar pacote por inferência. Referências: [preparar e lançar release](https://support.google.com/googleplay/android-developer/answer/9859348?hl=en) e [rollout gradual](https://support.google.com/googleplay/android-developer/answer/6346149?hl=en).

| Etapa | Critério para avançar |
|---|---|
| 10% inicial | Só após GO, revisão aprovada e V1.0.14 confirmada como produção. Observar por pelo menos 24 horas; conferir métricas e relatos. |
| 25% | Mais 24 horas sem bloqueador; sem perda/corrupção de dados, falha de migração ou regressão de entitlement; crash-free users ≥99,5% quando houver amostra útil; ANRs sem piora relevante ante a linha de base. |
| 50% | Mais 24–48 horas com mesmos gates, volume de dados suficiente para interpretar taxas e nenhuma tendência crescente de crash/ANR/Billing. |
| 100% | Após pelo menos 48 horas na etapa de 50%, métricas estáveis, suporte revisado e nenhuma falha crítica aberta. |

Os intervalos e limiar de 99,5% são guardrails propostos pelo projeto, não política Google. Com amostra insuficiente, prolongar a etapa; não avançar automaticamente.

**Interromper imediatamente** a expansão em caso de perda/corrupção de dados ou falha de migração reproduzível; entitlement FULL_ACCESS perdido ou compra cobrada sem desbloqueio; bloqueio indevido de venda em conta licenciada; crash-free users abaixo de 99,5% ou queda material frente à V1; ANR em alta consistente; ou relatos independentes do mesmo defeito crítico. Na Console: **Production → Releases → Manage rollout → Halt rollout**. Parar impede novas entregas da versão, mas não reverte a versão de quem já atualizou; preparar correção em versionCode superior somente após diagnóstico e autorização. A ajuda da Play confirma que rollout parado deixa de alcançar novos usuários e que usuários já atualizados continuam nessa versão.

**Monitoramento e suporte:** revisar Android Vitals (crashes e ANRs) por versão/track, comentários/reviews, falhas de Billing e tickets recebidos; registrar horário, versão, API/modelo quando fornecidos, frequência e impacto. Orientar o usuário a não desinstalar nem limpar dados antes de triagem de migração. Não solicitar banco, foto ou informação financeira real por canal público. Comunicar status e workaround apenas após confirmar a causa; preparar resposta de suporte em português e canal/responsável antes da etapa 10%.

### Notas de lançamento (pt-BR)

```text
Vendas Simples 2.0.0

• Organize clientes e produtos para agilizar o registro de vendas.
• Registre vendas com vários itens, quantidades e descontos.
• Acompanhe parcelas, pagamentos e relatórios financeiros.
• Melhorias de estabilidade e compatibilidade na atualização do aplicativo.
```

As notas resumem mudanças da V2 descritas nos documentos de implementação. A revisão final deve confirmar que os itens correspondem ao conteúdo efetivamente entregue pela Play.

## Gate geral

**NO-GO para produção.** Há relatos manuais positivos de continuidade de licença e vendas, criação/restauração de backup e atualização em um dispositivo. Porém, AndroidTest runtime e migração sintética, execução atual do gate FREE 30/31, teste de compra/restauração Play, certificado Play App Signing, Data Safety e estado real dos tracks seguem sem comprovação. O rollout está preparado como proposta, ainda sem aplicação. Não criar outro AAB se o code 15 puder ser promovido da biblioteca e não houver correção necessária.

Alterar os estados desta matriz somente com evidência datada e identificada. Não publicar, promover ou enviar novo AAB como consequência automática deste checklist.
