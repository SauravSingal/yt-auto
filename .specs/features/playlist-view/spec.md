# Playlist View Specification

**Approved**: 2026-12-16 - user: "aprovado, pode seguir"

## Problem Statement

Issue #23 (SauravSingal, 2026-12-16): com uma playlist tocando no carro, não há como ver os vídeos dela. O painel da
playlist do m.youtube.com fica escondido de propósito (`PageScripts.kt`, `ytm-playlist-engagement-panel`), porque foi
feito para celular e cobriria o vídeo. Hoje, para trocar de item, o motorista precisa sair do vídeo e procurar a
playlist de novo pelo "Ir para" ou pelo navegador de mídia, e um mix não aparece em nenhum dos dois.

## Goals

- [ ] Com um vídeo tocando dentro de uma lista (playlist, mix, Assistir mais tarde, Curtidos), o motorista vê os vídeos dela pelas configurações do carro e escolhe outro com um toque.
- [ ] Nada muda no carro quando o vídeo não está numa lista.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Miniaturas nas linhas | User: "Título e canal (Recomendado)"; cada miniatura teria que ser baixada antes de aparecer |
| Botão próprio na barra lateral | User: "o 23 pode botar nas configuracoes hein"; feito depois pela spec playlist-button (issue #26) |
| Editar a playlist (reordenar, remover, salvar) | Não pedido; exige conta e ações do YouTube |
| Vídeo flutuante enquanto navega (#24) | Fechada como não planejada: distrai ao dirigir |
| Mostrar o painel do próprio YouTube | Feito para celular, cobre o vídeo na tela do carro |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Onde fica a entrada | Uma linha nas configurações do carro | Pedido do usuário | y - user: "o 23 pode botar nas configuracoes hein" |
| Que listas contam | Toda lista que a página do vídeo traz: playlists, mixes automáticos (RD...), Assistir mais tarde, Curtidos | A página do vídeo já tem os itens, também para mix e playlist privada (medido no DHU em 2026-12-16: mix `RDkJQP7kiw5Fk`, 25 itens com título, canal e o atual marcado) | y - user: "Sim, inclui mixes (Recomendado)" |
| O que cada linha mostra | Título e canal; o vídeo atual com "Tocando agora" | Lista leve, abre na hora | y - user: "Título e canal (Recomendado)" |
| Depois de escolher um vídeo | Fecha a lista e as configurações e abre o vídeo na mesma playlist | Volta direto para o que importa | y - user: "Volta para o vídeo (Recomendado)" |
| Posição da linha nas configurações | Logo depois de "Baixar este vídeo"; "Ir para" é a primeira linha | "Ir para" é a linha mais usada; as linhas do vídeo aberto vêm logo abaixo | y - user: "o ir para faz mais sentido ser o primeiro da lista" |
| Nome da linha e título da lista | Linha "Vídeos da playlist"; a lista tem o título da playlist (o "Mix - ..." de um mix), ou "Vídeos da playlist" quando a página não traz o título | O título diz qual lista é | n - default do agente |
| Lista maior que o limite do carro | O host corta o fim da lista; quando a lista passa do limite, ela começa no vídeo atual | O motorista abre a lista para escolher o que vem; o atual nunca fica de fora | n - default do agente |
| Tocar no vídeo que já está tocando | Só fecha as listas; o vídeo continua de onde estava | Recarregar recomeçaria o vídeo | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Ver e escolher um vídeo da playlist ⭐ MVP

**User Story**: Como motorista com uma playlist ou mix tocando no carro, quero ver os vídeos dela e escolher outro, sem sair do vídeo para procurar a playlist.

**Why P1**: É a issue #23.

**Acceptance Criteria**:

1. WHILE the car's page is a video inside a list (its URL carries `list=`) the app SHALL show the row "Vídeos da playlist" in the car's settings, right after "Baixar este vídeo", below "Ir para".
2. WHILE the car's page is not a video inside a list the app SHALL NOT show the row "Vídeos da playlist".
3. WHEN the driver taps "Vídeos da playlist" THEN the app SHALL show a list with the list's videos in the list's order, each row with the video's title and its channel.
4. WHEN the driver taps "Vídeos da playlist" THEN the app SHALL title that list with the playlist's title as the page gives it (a mix: "Mix - ..."), or "Vídeos da playlist" when the page gives none.
5. The app SHALL mark the video playing now with the text "Tocando agora" on its row, also after the list moved on by itself to a later item.
6. WHEN the driver taps a video other than the one playing THEN the app SHALL open that video in the same list (`watch?v=<video>&list=<list>`) and close the list and the settings, back on the video screen.
7. WHEN the driver taps the video playing now THEN the app SHALL close the list and the settings without reloading the video.
8. WHERE the list is a mix (`list=RD...`), Watch later (`WL`) or Liked (`LL`) the app SHALL show its videos as for any playlist.

**Independent Test**: no DHU, abrir um mix (`watch?v=kJQP7kiw5Fk&list=RDkJQP7kiw5Fk`), Configurações > Vídeos da playlist: 25 vídeos com título e canal, o primeiro com "Tocando agora"; tocar no terceiro abre o terceiro e volta para o vídeo; fora de uma lista a linha some.

---

## Edge Cases

- IF the page gives no videos for the list (not loaded yet, or YouTube changed the page) THEN the app SHALL show a single row "Não foi possível carregar a playlist" with the hint "Tente de novo em alguns segundos" instead of an empty list.
- WHEN the list has more videos than the car's list limit THEN the app SHALL start the list at the video playing now. Replaced by PLB-06 (spec playlist-button, 2026-12-18): the list starts at the video playing now also when it fits the limit.
- WHEN the settings opened on a list and the video moved on before the driver taps the row THEN the app SHALL read the list and the video playing at that tap, not at the settings' opening.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| PLV-01 | P1 (AC 1) | T1 | Verified |
| PLV-02 | P1 (AC 2) | T1 | Verified |
| PLV-03 | P1 (AC 3) | T1 | Verified |
| PLV-04 | P1 (AC 4) | T1 | Verified |
| PLV-05 | P1 (AC 5) | T1 | Verified |
| PLV-06 | P1 (AC 6) | T1 | Verified |
| PLV-07 | P1 (AC 7) | T1 | Verified |
| PLV-08 | P1 (AC 8) | T1 | Verified |
| PLV-09 | Edge: page gives no videos | T1 | Verified |
| PLV-10 | Edge: list over the car's limit | T1 | Verified |
| PLV-11 | Edge: list read at the tap | T4 | Verified |

**Coverage:** 11 total, 11 mapped to tasks, 0 unmapped

---

## Sources

- Issue #23 - o pedido: "There should be a way to see the list of videos inside a playlist. Maybe a button that will take us to the list view while a playlist is running."
- User, 2026-12-16 - a entrada fica nas configurações do carro.
- Medição no DHU, 2026-12-16 - `ytInitialData` da página de vídeo do m.youtube.com traz `playlistPanelVideoRenderer` com `videoId`, `title`, `shortBylineText` e `selected` (mix de 25 itens).

---

## Success Criteria

- [ ] No DHU, com um mix tocando, o motorista chega a outro vídeo do mix em 3 toques (Configurações, Vídeos da playlist, o vídeo).
- [ ] Fora de uma lista, as configurações do carro ficam como antes.
