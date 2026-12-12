# Strips Stuck Specification

**Approved**: 2026-12-12 - user: "pode implementar, com tlc, garanta que nao haja regressao e comentar na issue depois que tiver tudo ok"

## Problem Statement

Issue #17 (três relatos com a 1.9: Tracker 2022 com MyLink, Fiat Fastback 2023, Galaxy Z Fold): o título, a barra de
progresso e o tempo do vídeo ficam na tela o vídeo inteiro. Os três seguem uma regra só (spec title-with-strips, AC 5):
botões do Android Auto na tela = área visível dentro da área estável. Ela foi medida só no DHU, onde a área sem botões
passa da estável. Num carro em que a área visível nunca passa da estável (o host não reenvia a área quando os botões
somem, ou a estável cobre a tela toda), a regra diz "botões na tela" o tempo todo. O relato do Fastback confirma o
caminho: abrir o card de mídia faz o host reenviar a área e tudo some.

## Goals

- [ ] Título, barra de progresso e tempo deixam de ficar fixos nos carros em que a área visível nunca passa da estável.
- [ ] No DHU (área sem botões além da estável) nada muda: aparecem e somem com os botões, ficam na pausa.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Controles que não aparecem ao tocar (relato do Z Fold na #17) | Outro sintoma, sem dados; pedido de foto/vídeo e modelo do carro na issue |
| Guardar a área máxima entre sessões | No DHU a primeira área já é a sem botões; sem dado de carro que mostre o contrário |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Como saber que os botões estão na tela | Área visível dentro da estável E menor (em área, px²) que a maior área visível já recebida nesta superfície | Os botões tiram espaço: só contam quando a área encolheu em relação à maior já vista | y - user: "pode implementar" (proposta da conversa de 2026-12-12) |
| Carro que nunca muda a área visível | Título, barra de progresso e tempo não aparecem (antes ficavam fixos) | O app não tem como saber quando os botões estão na tela; escondido é melhor que fixo | y - user: "pode implementar" (custo dito na proposta) |
| Teste antigo do "host com barras fixas" (`TitleWithStripsTest`, área = estável = tela toda dava botões na tela) | Sai de TWS-05; o mesmo caso vira STUCK-02, com a resposta invertida | Era exatamente o carro da #17 | y - segue a decisão do carro que nunca muda a área |
| Quando a maior área zera | Quando a superfície muda de tamanho ou a tela do app no carro fecha (`teardown`); a superfície que só some e volta do mesmo tamanho mantém | Outra tela tem outras áreas; a mesma tela, as mesmas | n - default do agente |
| Primeira área da superfície | É a referência inicial; se vier com os botões na tela, o título só aparece depois que eles somem uma vez | No DHU a primeira área veio sem botões ([12,12,788,388] antes da estável), medido em 2026-12-12 | n - default do agente, medido |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Título não fica fixo ⭐ MVP

**User Story**: Como motorista num carro que não avisa quando os botões somem, quero que título, barra de progresso e
tempo do vídeo não fiquem fixos sobre o vídeo.

**Why P1**: É a issue #17.

**Acceptance Criteria**:

1. WHEN a área visível está dentro da estável e é menor que a maior área visível desta superfície (e o encaixe da página é a superfície inteira) THEN the app SHALL considerar os botões na tela
2. WHEN a área visível é a maior desta superfície THEN the app SHALL considerar os botões fora, mesmo dentro da estável
3. WHEN a superfície muda de tamanho ou a tela do app no carro fecha THEN the app SHALL esquecer a maior área, e a primeira área seguinte vira a referência
4. WHILE o carro reporta as áreas como o DHU (sem botões além da estável) the app SHALL mostrar título, barra e tempo com os botões, esconder sem eles e manter na pausa, como hoje (spec title-with-strips, AC 1 a 4)

**Independent Test**: unit: o carro que reporta sempre a mesma área não mostra o título; DHU: toque, título com as barras, some com elas, fica na pausa.

---

## Edge Cases

- IF a área visível chega com o card de mídia ao lado THEN the app SHALL considerar os botões fora, como hoje (title-with-strips, AC 5)
- IF não há área visível ou estável THEN the app SHALL considerar os botões fora, como hoje

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| STUCK-01 | P1 (AC 1) | Execute | Done |
| STUCK-02 | P1 (AC 2) | Execute | Done |
| STUCK-03 | P1 (AC 3) | Execute | Done |
| STUCK-04 | P1 (AC 4) | Execute | Done |

**Coverage:** 4 total, 4 mapped to checks, 0 unmapped

## Sources

- Issue #17 e comentários (2026-12-08 a 2026-12-11)
- `.specs/features/title-with-strips/spec.md` - a regra que esta feature corrige; áreas do DHU no Walked
- `ScreenRules.stripsShown`, `YoutubeScreen.onVisibleAreaChanged`, `onStableAreaChanged`, `onSurfaceAvailable`

---

## Success Criteria

- [ ] Nenhum relato de título fixo na #17 depois da próxima versão.

---

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.TitleWithStripsTest`

Execution plan (tasks implicit): 1. `stripsShown` ganha a maior área; `YoutubeScreen` guarda a maior área e zera com a superfície; testes (`ScreenRules.kt`, `YoutubeScreen.kt`, `TitleWithStripsTest.kt`) - `fix(car): hide the title on cars that never resend the visible area`.

**C1** - Área dentro da estável e menor que a maior = botões na tela (STUCK-01, AC 1)
Proof: run unit | STUCK-01 an area inside the stable one and smaller than the widest means the strips are up PASSED

**C2** - Área que é a maior da superfície = botões fora, mesmo dentro da estável; o carro da #17 (área sempre igual) não mostra o título (STUCK-02, AC 2)
Proof: run unit | STUCK-02 the widest area means no strips even inside the stable one PASSED

**C3** - Sem maior área (superfície nova), a primeira área vira a referência e só uma área maior a troca (STUCK-03, AC 3)
Proof: run unit | STUCK-03 a new surface takes its first area as the widest and only a wider one replaces it PASSED

**C4** - Regras antigas continuam: além da estável, sem área, vista dividida = fora (STUCK-04, AC 4; edge cases)
Proof: run unit | TWS-05 an area past the stable one, no area or a split view mean no strips PASSED

**C5** - No DHU, toque no vídeo: barras e título juntos; somem juntos; na pausa ficam (STUCK-04, AC 4)
Proof: walk - DHU 800x400: toque no vídeo, screenshot com barras e título; ~12 s depois screenshot sem os dois; pausa pelo carro, screenshot 16 s depois igual ao build anterior; log das áreas

## Handoff

**Walked:** 2026-12-12, orchestrator, AVD youtube_auto_test + DHU 800x400, debug build of the fix with a log of the areas and `stripsShown` (removed before 362c651). Start: the app opened beside the media card, visible = stable [22,34,464,376]; 0.5 s later full screen, visible [12,12,788,388] (widest from then on), stable [12,88,712,388]: the first full-screen area is the one without strips, so the title is right from the start. Video "GTA 6 MOBILE é real" playing, no touch: `strips=false`, screenshot with no strips and no title. Tap at 14:02:22: visible [12,88,712,388], `strips=true`, screenshot with the strips, the title, the channel, the progress bar and the time; at 14:02:33 visible [12,12,788,388], `strips=false`, screenshot with neither. Pause (`cmd media_session dispatch pause` after a tap, state PAUSED): the host hid the strips 10 s later and the title went with them (`strips=false`, 14:04:21). The build before the fix (7f5f309) does the same on this DHU (screenshot 16 s after the pause: no strips, no title), so the strips not staying up on pause here is not this change; AC 4's pause part holds as "title with the strips".
