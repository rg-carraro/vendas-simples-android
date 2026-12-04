# Histórico de alterações do projeto

Resumo cronológico rastreável. Os documentos de fase e commits são a fonte detalhada; estados externos são identificados como relato quando não houve consulta direta.

| Data/período | Marco | Evidência e classificação |
|---|---|---|
| 29/09–16/10/2026 | Base e V12 | Histórico Git e relatórios V0–V12. V12 é anterior; não representa a versão atual da master. Consulte `FASE7F_COMMITS_V12.md` e relatórios 7G–7J. |
| 19/10/2026 | V13 | Tela Sobre/contato integrada pela PR #4, merge `5593215`. Consulte `FASE13_SOBRE_APLICATIVO.md`. |
| 19–23/10/2026 | V14 | Metadados `14 / 1.0.14`; branch integrada à master pelo merge `dfb87e6` (PR #6). Relatórios Fase 14 documentam PDFs e acesso à política. |
| Após V14 até `a32311b` | Fases 16–17 | Commits locais da master incluem tema claro/escuro, acessibilidade e limpeza de interface. Verifique `git log` e relatórios da fase para limites dos testes. Metadados Android permanecem V14. |
| 06/11/2026 | Termos e continuidade | Nesta worktree local: minuta de Termos, links do site, estilos para tema/responsividade e registros permanentes preparados. Sem alteração Android/Gradle, commit, push ou deploy. |
| 06/11/2026 | Identificação do responsável nos Termos | Por confirmação expressa do proprietário, a página de Termos identifica Rodrigo Geraldi Carraro como desenvolvedor independente pessoa física e `vendassimples.app@gmail.com` como contato oficial. A Política de Privacidade mantém o mesmo contato, sem campo nominal. Avisos editoriais resolvidos foram retirados; publicação continua aguardando autorização. Nenhuma informação de empresa, CNPJ ou endereço foi adicionada. |
| 06/11/2026 | Correção do nome completo | O proprietário confirmou a grafia formal Rodrigo Geraldi Carraro. A identificação foi alinhada na página de Termos e nos registros permanentes; a Política de Privacidade mantém o e-mail oficial sem campo de identificação nominal. Identificadores técnicos e referências históricas foram preservados. |
| 06/11/2026 | Campo de identificação do fornecedor | Proprietário confirmou pessoa física, ausência de CNPJ e autorizou a divulgação do CPF. A página de Termos recebeu campo editorial; o número não foi inserido porque não constava no conteúdo recebido nesta sessão. O valor não foi armazenado em documentos de histórico. |

| 06/11/2026 | Fechamento da identificação do fornecedor | Após confirmação expressa, os dados identificadores fornecidos pelo proprietário foram inseridos somente na seção do fornecedor dos Termos; CPF e endereço não foram copiados para o histórico. Validações locais finais foram executadas. A avaliação jurídica da apresentação do endereço e a autorização de publicação continuam pendentes. | Solicitação do proprietário de 06/11/2026 e auditoria local |

## Preparação V2.0 — 04/12/2026

Após `git fetch origin`, a ref `origin/master` confirmou o commit `abd45d7cbbd17a2fccc257acbc858c839495b912`. A branch isolada `feature/v2.0-integracao` foi criada nesse ponto. As fases 16 e 17B já eram ancestrais da master e não foram reaplicadas. A auditoria documental e matriz de regressão estão em [AUDITORIA_PREPARACAO_V2_2026-12-04.md](AUDITORIA_PREPARACAO_V2_2026-12-04.md). O proprietário informou aprovação/publicação da V14 em produção; Console não consultada. Nenhum código, versão, build, commit, push ou publicação foi alterado nesta preparação.

Na Fase 01, commit de referência `9316fde`, Gradle passou os 46 testes unitários em Debug e Release, compilou AndroidTest, passou lint (0 erros; 65/67 avisos) e `assembleDebug`. A inspeção de cobertura e cenários não executados foi registrada em [FASE01_BASELINE_QUALIDADE_V2.md](FASE01_BASELINE_QUALIDADE_V2.md). Nenhum arquivo-fonte/configuração Android foi alterado; não houve AAB, runtime em dispositivo, commit ou push.

## Declarações do proprietário — 06/11/2026

O proprietário informou V14 em testes fechados, estabilidade sem pendências técnicas conhecidas, migração histórica concluída e homologada, uso comercial com dados reais, formulário de avaliação, feedback inicial positivo e correção anterior do botão Voltar. Não foram inspecionadas métricas ou telas da Play Console nesta sessão. O relato não significa aprovação de produção.
