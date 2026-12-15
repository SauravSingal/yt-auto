# Download notices

**Status**: Approved
**Approved**: 2026-12-15 - user: "avisar tb quando nao tiver espaço pra baixar o video"

## Problem Statement

A download that ends says nothing: the phone's progress notification just goes away, the car shows nothing after "Baixando no YT Auto", and a failure (no space on the emulator, 2026-12-15) was only visible inside the phone's Baixados list. The progress notification was also folded into a group with another YT Auto notification, so its bar did not show.

## Goals

- [ ] Every finished or failed download leaves a notice on the phone and the car, naming the video.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| One summary notice for several videos ("3 vídeos baixados") | One notice per video is enough for now |
| Opening the car's Baixados from the car notice | Needs the car session to take an intent; the phone notice opens it |

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| What to notice | Done, failed, and failed for lack of space, each with the video's title | User asked for done/failed notices, then "avisar tb quando nao tiver espaço pra baixar o video" | y - user: "avisar tb quando nao tiver espaço pra baixar o video" |
| Car | The same notification with `CarAppExtender`, which Android Auto shows on the car screen | No new car code; the Car App Library's way to reach the car | y - user: "avisar tb quando nao tiver espaço pra baixar o video" |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

## User Stories

### P1: Saber quando um download acaba ⭐ MVP

**User Story**: Como motorista, quero ser avisado no celular e no carro quando um vídeo termina de baixar ou falha, e por quê, para não descobrir só na hora de assistir.

**Why P1**: Hoje o fim e a falha não dizem nada; a falta de espaço passou despercebida.

**Acceptance Criteria**:

1. WHEN a download finishes THEN the phone SHALL post a notification titled "Vídeo baixado" with the video's title, and tapping it SHALL open Baixados.
2. WHEN a download fails for lack of space THEN the phone SHALL post a notification titled "Sem espaço para baixar" with the video's title.
3. WHEN a download fails for another reason THEN the phone SHALL post a notification titled "Não deu para baixar: <motivo>" with the video's title.
4. The notices of AC 1-3 SHALL also show on the Android Auto screen.
5. WHILE a video downloads the phone SHALL show its progress notification with its bar among the regular notifications, not minimized among the silent ones nor folded into a group with other YT Auto notifications, and without a sound.
6. WHEN a video starts downloading again THEN the phone SHALL remove the notice its earlier try left.

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| NOTICE-01 | AC 1 | Execute | Pending |
| NOTICE-02 | AC 2 | Execute | Pending |
| NOTICE-03 | AC 3 | Execute | Pending |
| NOTICE-04 | AC 4 | Execute | Pending |
| NOTICE-05 | AC 5 | Execute | Pending |
| NOTICE-06 | AC 6 | Execute | Pending |

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

**C1** - A finished download's notice reads "Vídeo baixado" (NOTICE-01, AC 1)
Proof: run unit | DownloadNoticesTest > NOTICE-01 a finished download says Video baixado PASSED

**C2** - A download with no space reads "Sem espaço para baixar" (NOTICE-02, AC 2)
Proof: run unit | DownloadNoticesTest > NOTICE-02 a download with no space says Sem espaco para baixar PASSED

**C3** - Another failure reads "Não deu para baixar: <motivo>" (NOTICE-03, AC 3)
Proof: run unit | DownloadNoticesTest > NOTICE-03 another failure says Nao deu para baixar with its reason PASSED

**C4** - The notices show on the Android Auto screen (NOTICE-04, AC 4)
Proof: walk - DHU notification badge and list after a download ends

**C5** - The progress notification shows its bar among the regular notifications (NOTICE-05, AC 5)
Proof: walk - notification shade screenshot during a download

**C6** - Starting a video again removes its earlier notice (NOTICE-06, AC 6)
Proof: walk - share a video that failed for space after freeing space; its "Sem espaço" notice goes when it starts

## Walked

- C1, C2 (phone): sharing inXfRa671Dw (Our Blue Planet, 5410 s) with 373 MB free posted "Sem espaço para baixar" / its title (/tmp/claude-1000/s/150663416112/scratchpad/n-phone.png); tapping it opened Baixados with the row "Falhou: sem espaço" (/tmp/claude-1000/s/150663416112/scratchpad/n-open.png). Re-sharing jNQXAC9IVRw, kJQP7kiw5Fk, JGwWNGJdvx8, OPf0YbXqDm0 posted one "Vídeo baixado" per video with its title (/tmp/claude-1000/s/150663416112/scratchpad/n-prog2.png).
- C4 (DHU, AA 18.3, old look): the "Sem espaço" notice put a "1" badge by the clock; tapping it listed "Sem espaço para baixar / Our Blue Planet | ..." with the download icon (/tmp/claude-1000/s/150663416112/scratchpad/n-car3.png, /tmp/claude-1000/s/150663416112/scratchpad/n-car4.png); a done notice raised it to 2 (/tmp/claude-1000/s/150663416112/scratchpad/n-car6.png). No heads-up was caught on screen.
- C5: before the fix the progress notification sat minimized at the bottom of the shade, an icon with no text (/tmp/claude-1000/s/150663416112/scratchpad/n-prog4.png). Channel download_progress (default importance, no sound): during OPf0YbXqDm0 the bar shows in the regular section (/tmp/claude-1000/s/150663416112/scratchpad/n-prog5.png); with updates spaced 500 ms its title reads the video's ("Adele - Hello (Official Music Video)", /tmp/claude-1000/s/150663416112/scratchpad/n-prog6.png).
- C6 (after the fix): aqz-KE-bpKQ (Big Buck Bunny) failed for space with 319 MB free and its "Sem espaço para baixar" notice was posted (`dumpsys notification`: tag aqz-KE-bpKQ, that title). Test files removed (393 MB free), the video shared again: at RUNNING 3% no notification with tag aqz-KE-bpKQ remained. Before the fix the old notice stayed up while it ran (/tmp/claude-1000/s/150663416112/scratchpad/n-prog4.png).
