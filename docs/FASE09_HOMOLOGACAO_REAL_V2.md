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

**Classificação:** `RELATADO PELO PROPRIETÁRIO — homologação manual em um dispositivo real`. O relato cobre o procedimento e os itens acima nesse dispositivo. Não prova compatibilidade de todos os modelos/APIs, execução de AndroidTest runtime, restauração de backup, compras Billing, nem prontidão geral para produção. Não foram fornecidos modelo, versão Android, logs, capturas, hash do APK gerado pela Play ou evidência direta do estado dos tracks.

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

## Decisão

A atualização manual relatada é evidência positiva do cenário realizado no dispositivo do proprietário. A evidência disponível não sustenta liberação geral. **NO-GO para produção** até concluir ou verificar os gates bloqueantes do [checklist pré-produção Fase 10](FASE10_CHECKLIST_PRE_PRODUCAO_V2.md), em especial Billing, assinatura/distribuição, segurança/conformidade e regressões de dados/backup. Não houve promoção, publicação em produção nem geração de novo AAB nesta fase.
