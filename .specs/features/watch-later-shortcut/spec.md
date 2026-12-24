# Atalho "Assistir mais tarde" no Ir para (issue #32)

**Approved**: 2026-12-24 - user: "Aprovo, pode implementar"

## Problem Statement

Para abrir a playlist "Assistir mais tarde" no carro, o motorista precisa ir em Ir para, Playlists, e rolar até achá-la. A issue #32 pede um atalho direto no menu.

## Goals

- [ ] Do menu Ir para à playlist "Assistir mais tarde" num toque.

## Out of Scope

| Feature | Reason |
| --- | --- |
| "Vídeos curtidos" no menu | Ninguém pediu |
| "Assistir mais tarde" como página inicial | A issue pede só o atalho |

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |
| Posição da linha | Entre Histórico e Playlists | Opção escolhida em 2026-12-24: "Antes de Playlists" | y |
| Sem login | Abre a página que o YouTube mostrar | Texto aprovado em 2026-12-24 | y |

**Open questions:** none.

## User Stories

### P1: Atalho no menu ⭐ MVP

**User Story**: Como motorista, quero abrir "Assistir mais tarde" direto do Ir para, sem procurar nas playlists.

**Why P1**: É o pedido inteiro.

**Acceptance Criteria**:

1. The car's "Ir para" menu SHALL list Baixados, Início, Inscrições, Histórico, Assistir mais tarde and Playlists, in this order.
2. The "Assistir mais tarde" row SHALL show a clock icon.
3. WHEN the user taps "Assistir mais tarde" THEN the system SHALL open `https://m.youtube.com/playlist?list=WL` and close the menu.

**Independent Test**: no DHU, Ir para > Assistir mais tarde abre a playlist da conta.

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| --- | --- | --- | --- |
| WLS-01 | P1 (AC 1) | Execute | Implemented |
| WLS-02 | P1 (AC 2) | Execute | Implemented |
| WLS-03 | P1 (AC 3) | Execute | Implemented |

**Coverage:** 3 total, 3 mapped, 0 unmapped

## Sources

- https://github.com/begati/yt-auto/issues/32 - o pedido

## Success Criteria

- [ ] Um toque em "Assistir mais tarde" abre a playlist no DHU.

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

**C1** - The menu lists the six rows in order (WLS-01, AC 1)
Proof: run unit | DL-12 the go to menu starts with Baixados PASSED

**C2** - The row carries the clock icon and the playlist's URL (WLS-02, AC 2)
Proof: run unit | NAV-03 home menu lists its pages with icons PASSED

**C3** - One tap on the row opens the playlist and closes the menu (WLS-03, AC 3)
Proof: walk - DHU 800x480: Go to, scroll, tap "Assistir mais tarde": the car shows the playlist page, not the menu

## Handoff

**Walked:** P1 - 2026-12-24, DHU 800x480 (AVD youtube_auto_test), YouTube signed out. Ir para showed Baixados, Início, Inscrições and Histórico; a drag showed Assistir mais tarde, with the clock, and Playlists (`walk/c3-menu.png`). One tap on the row closed the menu and the page's `location.href` was `https://m.youtube.com/playlist?list=WL` (`walk/c3-page-signed-out.png`). Signed out, YouTube answers "A playlist não existe." The account's own list was not seen: no emulator is signed in.
