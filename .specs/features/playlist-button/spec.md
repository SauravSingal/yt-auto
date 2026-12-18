# Playlist Button Specification

**Approved**: 2026-12-18 - user: "aprovado, pode seguir"

## Problem Statement

Issue #26 (SauravSingal, PR #27): com uma playlist ou mix tocando, a lista de vídeos só abre por Configurações >
"Vídeos da playlist", dois toques a mais com o carro andando. Issue #29 (PR #28): a lista abre sempre no primeiro
vídeo quando cabe no limite do carro, e numa playlist longa o motorista rola de novo até onde estava a cada troca de
vídeo. O Android Auto não deixa o app rolar uma lista até um item.

## Goals

- [ ] Com um vídeo numa lista tocando, a lista de vídeos abre com um toque na faixa lateral.
- [ ] A lista de vídeos abre sempre no vídeo que está tocando.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Opção para esconder o botão | O PR lia uma opção `playlistButton` que não existe; o botão só aparece num vídeo em lista |
| Girar a lista (anteriores no fim), como no PR #28 | User: "No vídeo atual (Recommended)"; a lista segue a ordem da playlist |
| Rolar a lista até o vídeo atual | O Android Auto não oferece isso a uma lista de navegação |
| Botão fora da página de vídeo | Não há lista fora de um vídeo |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Linha "Vídeos da playlist" nas configurações | Continua, ao lado do botão novo | Quem já usa não perde o caminho | y - user: "Mantém as duas (Recommended)" |
| Posição do botão na faixa | anterior, próximo, playlist, configurações | Anterior e próximo ficam onde o motorista já está acostumado | y - user: "Antes de configurações (Recommended)" |
| Onde a lista começa | No vídeo que está tocando, na ordem da playlist; os anteriores ficam de fora (o botão anterior continua) | Pedido da #29 sem mudar a ordem da lista | y - user: "No vídeo atual (Recommended)" |
| Crédito | Commits com `Co-authored-by: SRV <sauravextra@gmail.com>` e "Based on PR #27/#28 by SauravSingal" | Como no patch do dgois100 (#21) | y - user: "Sim (Recommended)" |
| Ícone do botão | `ic_video_library`, o mesmo da linha nas configurações e do "Ir para" | Já existe no app; o PR usava o mesmo | n - default do agente |
| Limite da faixa | No máximo 4 botões (anterior, próximo, playlist, configurações) | Limite do `NavigationTemplate` para a faixa do mapa | n - default do agente, documentação do Car App Library |
| Vídeo atual que não está na lista | A lista começa no primeiro vídeo | Como hoje (PLV-10) | n - default do agente |
| Faixa recolhida (host que nunca esconde os botões, spec aa-redesign) | Sem mudança: recolhida mostra só o pause | O botão volta com o conjunto | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Botão da playlist na faixa lateral ⭐ MVP

**User Story**: Como motorista com uma playlist ou mix tocando, quero abrir a lista de vídeos com um toque na faixa lateral.

**Why P1**: É a issue #26.

**Acceptance Criteria**:

1. WHILE the car's page is a video inside a list (its URL carries `list=`) the app SHALL show the side strip as previous, next (when there is a next video), playlist, settings.
2. WHILE the car's page is a video not inside a list the app SHALL show the side strip as previous, next (when there is a next video), settings, with no playlist button.
3. WHEN the driver taps the playlist button THEN the app SHALL open the same list the settings row "Vídeos da playlist" opens (spec playlist-view, PLV-03 to PLV-07).
4. WHEN the car's page goes from a video outside a list to a video inside a list, or back, THEN the app SHALL rebuild the side strip so the playlist button shows or goes.
5. WHILE the car's page is a video inside a list the app SHALL keep the row "Vídeos da playlist" in the car's settings (PLV-01 unchanged).

**Independent Test**: no DHU, abrir um mix (`watch?v=kJQP7kiw5Fk&list=RDkJQP7kiw5Fk`): a faixa mostra anterior, próximo, playlist, configurações; tocar em playlist abre a lista com "Tocando agora"; num vídeo fora de lista o botão some.

---

### P1: Lista abre no vídeo atual ⭐ MVP

**User Story**: Como motorista numa playlist longa, quero que a lista abra no vídeo que está tocando, para não rolar de novo a cada troca.

**Why P1**: É a issue #29.

**Acceptance Criteria**:

6. WHEN the playlist list opens THEN the app SHALL start it at the video playing now and follow the list's order from there, at most the car's list limit of rows, whether or not the whole list fits that limit (replaces PLV-10).
7. IF the video playing now is not in the list, or is unknown, THEN the app SHALL start the list at its first video.

**Independent Test**: no DHU, num mix tocando o 5º vídeo, abrir a lista: o primeiro item é o 5º, com "Tocando agora", e os seguintes na ordem do mix.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| PLB-01 | P1 botão (AC 1) | Execute | Verified |
| PLB-02 | P1 botão (AC 2) | Execute | Verified |
| PLB-03 | P1 botão (AC 3) | Execute | Verified |
| PLB-04 | P1 botão (AC 4) | Execute | Verified |
| PLB-05 | P1 botão (AC 5) | Execute | Verified |
| PLB-06 | P1 lista (AC 6) | Execute | Verified |
| PLB-07 | P1 lista (AC 7) | Execute | Verified |

**Coverage:** 7 total, 7 mapped to checks, 0 unmapped

---

## Sources

- Issue #26 / PR #27 (SauravSingal) - "Can we have onscreen playlist button rather than going into settings each time."
- Issue #29 / PR #28 (SauravSingal) - "Can we retain the position else we will be scrolling again to the bottom each time."
- Spec playlist-view - a lista, a linha nas configurações e PLV-10, que esta spec substitui.

---

## Success Criteria

- [ ] No DHU, com um mix tocando, o motorista chega a outro vídeo do mix em 2 toques (playlist, o vídeo).
- [ ] A lista aberta no meio de um mix mostra o vídeo atual no topo.

---

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

**C1** - A video in a list gets previous, next, playlist, settings; without a next, previous, playlist, settings (PLB-01, AC 1)
Proof: run unit | PLB-01 a video in a list gets the playlist button before settings PASSED

**C2** - A video outside a list and a page that is not a video get no playlist button (PLB-02, AC 2)
Proof: run unit | PLB-02 no playlist button outside a list PASSED

**C3** - The playlist button opens the playlist list with "Tocando agora" on the video playing (PLB-03, AC 3)
Proof: walk - DHU: mix open, tap the playlist button in the side strip; the list opens titled "Mix - ..." with "Tocando agora" on the playing video

**C4** - The strip is rebuilt when the page enters or leaves a list on a video (PLB-04, AC 4)
Proof: run unit | PLB-04 entering or leaving a list rebuilds the side strip PASSED

**C5** - The settings row "Vídeos da playlist" still shows on a video in a list (PLB-05, AC 5)
Proof: run unit | PLV-01 a video inside a list shows the playlist row PASSED

**C6** - The list starts at the playing video in the list's order, also when the list fits the limit, and is cut at the limit (PLB-06, AC 6)
Proof: run unit | PLB-06 the list starts at the playing video even when it fits PASSED

**C7** - Unknown or absent playing video: the list starts at its first video (PLB-07, AC 7)
Proof: run unit | PLB-07 an unknown playing video starts the list at the top PASSED

---

## Handoff

**Settled mid-build:** none
**Dispatched:** Verifier at HEAD df27819 (diff ade38e4..df27819), returned FAIL with 3 findings, all closed in 1bc392f; no screens sub-agent (no capture)
**Walked:** 2026-12-18, orchestrator, AVD `youtube_auto_test` + DHU 800x480, debug build at a22b406 (`scripts/car-emulator.sh --install`), signed in. The car WebView was driven over CDP (debug build; Share drops `list=`). Despacito outside a list, then `watch?v=kJQP7kiw5Fk&list=RDkJQP7kiw5Fk` (same video, now in a mix): the side strip became previous, next, playlist, settings (`walk/c1-strip-in-mix.png`; PLB-01, and PLB-04 entering a list). Next moved to `watch?v=xGiBiHocSZM&list=RDkJQP7kiw5Fk&index=2`; the playlist button opened "Mix de Luis Fonsi - Despacito ft. Daddy Yankee" with "Redfoo - New Thang", "Tocando agora", at the top, the mix's next videos below (`walk/c3-c6-list-at-playing.png`; PLB-03, PLB-06 on a 25-video mix inside the limit). Back, then `watch?v=kJQP7kiw5Fk` without a list: previous, next, settings, no playlist button (`walk/c2-c4-strip-out-of-list.png`; PLB-02, PLB-04 leaving a list).
