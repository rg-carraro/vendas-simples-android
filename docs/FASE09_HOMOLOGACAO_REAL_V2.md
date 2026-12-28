# Fase 09 — Homologação real V2.0.0

- **Data do relato:** 28/12/2026
- **Versão:** `com.vendassimples.app`, versionCode 15, versionName 2.0.0
- **Artefato associado:** `VendasSimples_V2.0.0_VC15_HOMOLOGACAO.aab`
- **SHA-256:** `F427C32B9FB11232CF2ED32F0DBF3926FFA9966384E790BBD88B9C8017B7ED1A`
- **Commit de documentação anterior:** `72b0a4a253fb80183fe7b7ff2a177c63b2c6fc25`; este commit não é declarado como commit de build do AAB.

## Escopo e fontes

Este documento registra fatos fornecidos pelo proprietário no pedido da Fase 09. Não houve acesso independente à Play Console, ao telefone, aos logs, às capturas ou ao APK entregue pela Play nesta tarefa. A Fase 09 não executou testes automatizados, não gerou outro AAB e não alterou código funcional.

## Homologação manual relatada

O proprietário relata que, em 28/12/2026, um telefone Android real (modelo e versão Android não informados) tinha o Vendas Simples 1.0.14 / versionCode 14 instalado. O AAB 2.0.0 / versionCode 15 teria sido aceito pela Google Play, disponibilizado em teste interno e instalado pela Play Store como atualização sobre a instalação existente, sem desinstalação.

Após abrir o aplicativo, o proprietário relata que conferiu dados anteriores, clientes, vendas, valores, parcelas, pagamentos, saldos, fotos e históricos; informou que o app e as funcionalidades testadas funcionaram corretamente. A quantidade de registros e a lista detalhada dos fluxos não foram fornecidas.

### Evidências adicionais — Fase 10

O proprietário também relata que, após atualizar V1.0.14 para V2.0.0 pela Play no mesmo telefone:

| Cenário | Resultado relatado | Limite |
|---|---|---|
| Licença `full_access` já ativa na V1 permaneceu ativa na V2 | **APROVADO no dispositivo testado** | Continuidade de entitlement já existente. Não comprova compra nova nem restauração após reinstalação. |
| Novas vendas após atualização | **APROVADO no dispositivo testado** | Foram feitas sem solicitação de nova compra. Não comprova o fluxo de compra nem o gate FREE 30/31. |
| Criação de backup | **APROVADO no dispositivo testado** | O relato não inclui arquivo, hash ou inspeção independente do conteúdo. |
| Restauração de backup antigo | **APROVADO no dispositivo testado** | A versão de origem do backup não foi identificada; não generalizar para todas as versões/formats. Restaurar backup não restaura licença Play. |

**Classificação:** `RELATADO PELO PROPRIETÁRIO — homologação manual em um dispositivo real`. Os quatro cenários acima ficam aprovados somente no escopo relatado. Não provam compatibilidade em todos os modelos/APIs, execução de AndroidTest runtime, compra nova/restauração de compra, nem prontidão geral para produção. Não foram fornecidos modelo, versão Android, logs, capturas, hash do APK gerado pela Play, backup para inspeção ou evidência direta do estado dos tracks.

## Relação com a evidência da Fase 08

| Evidência | Resultado | Fonte/classificação e limite |
|---|---|---|
| Testes unitários Debug/Release | 64/64 em cada variante | Build local Fase 08F, confirmado nos relatórios e resultados registrados; não é execução da Fase 09. |
| AndroidTest | Compilação passou; runtime não foi executado na Fase 08F | Evidência local Fase 08F. A Fase 09 não relata execução automatizada. |
| AndroidTests históricos | 53/53 | Execução histórica relatada pelo proprietário e corroborada por arquivo local, com vínculo incompleto a SHA/HEAD/AVD. Não transportar como teste da Fase 09 nem como aprovação do AAB code 15. |
| Lint | 0 erros; 74 avisos Debug e 76 Release | Evidência local da Fase 08F. |
| AAB e metadados | `15 / 2.0.0`, package oficial, SHA-256 acima; bundletool e jarsigner passaram | Evidência local da Fase 08F. O artefato não foi alterado nesta fase. |
| Aceitação pela Play / aviso de desofuscação | Proprietário relata aceitação do AAB 15 e um aviso sem erro bloqueante exibido | `RELATADO PELO PROPRIETÁRIO`; Console e detalhe do aviso não foram inspecionados. |
| Certificado de upload | Fingerprint local foi conferido na Fase 08F; proprietário relata compatibilidade com o fingerprint registrado na Console | O fingerprint do AAB/local é evidência técnica da Fase 08F. A correspondência na Console permanece relato, sem captura/verificação direta nesta etapa. |
| Track interno, atualização e preservação de dados | Proprietário relata disponibilização interna, atualização V14→V2 sobre instalação existente e verificações manuais aprovadas | `RELATADO PELO PROPRIETÁRIO`; sem registro independente da faixa, APK Play, dispositivo ou dataset. |
| Produção | Proprietário informa que não houve promoção | `RELATADO PELO PROPRIETÁRIO`; estado atual da faixa de produção não foi consultado diretamente. |

## Verificações técnicas da Fase 10

Na worktree documental `docs/v2-skills-homologacao`, o AAB da worktree V2 foi lido sem escrita. Em 28/12/2026, SHA-256 calculado: `F427C32B9FB11232CF2ED32F0DBF3926FFA9966384E790BBD88B9C8017B7ED1A`; ZIP com 943 arquivos, todos lidos, sem erro CRC. Varredura heurística direcionada a cabeçalhos de chave privada, service account, chaves Google/AWS e campos de keystore encontrou zero ocorrências. Isso não substitui scanner abrangente nem verifica assinatura criptográfica.

Inspeção estática observou Billing `9.1.0`, produto `full_access`, consulta/reconhecimento de compras e limite configurado de 30. Isso confirma somente presença/configuração no código, não transação real nem comportamento Play. A revisão do manifesto-fonte encontrou `POST_NOTIFICATIONS` e FileProvider não exportado; o merged manifest/AAB não foi extraído nesta etapa. Não havia `java`, `jarsigner`, `keytool` ou `emulator` disponível no PATH; `adb devices` falhou ao criar `\\.android` por permissão negada. Portanto AndroidTest runtime, execução atual dos unitários FREE 30/31, assinatura criptográfica renovada, comparação do certificado público Play App Signing e inspeção completa do merged manifest não foram executados. Não houve acesso ao dispositivo real ou à Play Console.

## Decisão da Fase 10

Os novos resultados manuais são positivos e limitados ao aparelho relatado. Permanecem sem comprovação direta requisitos críticos de runtime/migração, FREE 30/31, compra/restauração Play, Play App Signing, Data Safety e estado atual dos tracks. **NO-GO para produção** até fechar os gates descritos na Fase 10. O AAB não foi alterado ou regenerado.

## Decisão

A atualização manual relatada é evidência positiva do cenário realizado no dispositivo do proprietário. A evidência disponível não sustenta liberação geral. **NO-GO para produção** até concluir ou verificar os gates bloqueantes do [checklist pré-produção Fase 10](FASE10_CHECKLIST_PRE_PRODUCAO_V2.md), em especial Billing, assinatura/distribuição, segurança/conformidade e regressões de dados/backup. Não houve promoção, publicação em produção nem geração de novo AAB nesta fase.
