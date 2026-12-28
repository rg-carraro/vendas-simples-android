---
name: vendas-simples-homologacao-play
description: Preparar e validar compatibilidade, assinatura e atualização do Vendas Simples por canais da Google Play.
---

# Homologação Google Play

Use ao preparar ou validar um candidato para teste interno, atualização instalada, assinatura, Billing ou gates de publicação. Leia `docs/RELEASE_PLAY_STORE.md`, `docs/FASE08D_AUDITORIA_APKS_ASSINATURAS.md`, `docs/FASE08F_CANDIDATA_V2_HOMOLOGACAO.md`, `docs/GATE_COMPATIBILIDADE_V1.0.14_V2.md` e a skill `vendas-simples-evidencias`.

## Identidade e artefatos

- Release oficial mantém applicationId `com.vendassimples.app`; Debug usa `.v2preview` e não serve como candidata de atualização oficial.
- Confirme `versionCode` disponível/maior que o distribuído, `versionName`, package, minSdk e metadados no artefato exato. A consulta local não prova disponibilidade na Console.
- Diferencie APK instalável, APK set e AAB de upload. Um AAB assinado com upload key não é o APK que a Play entrega e não comprova seu certificado de app signing.
- Registre separadamente: certificado de APK V14 observado, certificado atual de app signing na Play (se comprovado), certificado de upload e qualquer linhagem/capability de rotação. Fingerprints públicos podem ser registrados; nunca exponha keystore, senha ou chave privada.
- Upload key compatível com Console não implica que APKs distribuídos pela Play usem a mesma chave. Confirme Play App Signing e compare fingerprints públicos com fonte e data.

## Atualização in-place

1. Confirme origem/hash e package/version/assinatura dos APKs V1 e V2.
2. Use AVD descartável, sem contas/dados pessoais e com serial/API identificados. Não use Galaxy S22 ou package oficial instalado como ambiente descartável.
3. Instale baseline oficial compatível no AVD e use apenas dados sintéticos; capture estado antes.
4. Atualize por cima com artefato compatível, sem desinstalar, limpar dados, downgrade ou contornar assinatura. Para teste mais fiel com Play App Signing, use APKs gerados/entregues por faixa interna autorizada.
5. Compare banco, IDs, valores, parcelas, pagamentos, fotos, preferências, relatórios, exports, backups e entitlement; verifique falhas e rollback.
6. Valide Billing separadamente, em faixa/conta de teste, cobrindo compra única, pendência, cancelamento, indisponibilidade e restauração sem perda de dados.

## GO / NO-GO

GO é específico ao gate e requer evidência rastreável de código/artefato, assinatura, versionCode, execução e integridade dos dados. Mantenha NO-GO se Console/track/versionCode, app-signing certificate, runtime, update real ou Billing necessário não estiver comprovado. Testes sintéticos, build e lint não comprovam upgrade instalado.

Preparar ou validar não autoriza upload, rollout, publicação ou mudança de Console. Exija autorização explícita para cada ação externa; não abra PR nem publique por inferência. Registre o resultado com `vendas-simples-evidencias`.

## Relato manual de atualização

Registre a atualização em um dispositivo como evidência limitada ao procedimento e aos fluxos explicitamente informados. Não invente modelo/API, logs ou quantidade de registros; não generalize para todos os dispositivos. Um relato positivo não substitui Console/assinatura direta, regressão/backup, Billing, Data Safety ou os gates do checklist pré-produção.
