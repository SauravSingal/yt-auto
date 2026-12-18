# Phone Download Button Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: inline - no new pattern: the menu icon copies the gear's, the page button rides `PHONE_JS`'s injection and the `remote` bridge, the rules reuse `enqueue` and `videoIdFromUrl`
**Status**: Approved
**Approved**: 2026-12-18 - user: "sim"
**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md` (prove on the emulator); style from `app/src/test/java/dev/begati/youtubeauto/*Test.kt` (JUnit 4 on pure `internal` functions, Portuguese strings read from `values-pt`, every language checked). The repo has no JavaScript test runner: page scripts are proven by the walk, as in the earlier specs.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Pure rules (`PhoneSearch.kt`: which videos show ✓, what a tap does) | unit | 1:1 to the ACs they decide | `app/src/test/java/dev/begati/youtubeauto/PhoneDownloadButtonTest.kt` | `./gradlew testDebugUnitTest --rerun` |
| Strings | unit | The new key in every language; the Portuguese words of the spec | `app/src/test/java/dev/begati/youtubeauto/PhoneDownloadButtonTest.kt` | `./gradlew testDebugUnitTest --rerun` |
| Android glue (`LoginActivity` menu and bridge) and the page script (`PageScripts.kt`) | walk | Each AC they serve, on the emulator, recorded in Handoff | - | - |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Tasks with unit tests | `./gradlew testDebugUnitTest --rerun` |
| Build | Glue tasks | `./gradlew testDebugUnitTest --rerun assembleDebug` |

---

## Execution Plan

### Phase 1: Rules and words

```
T1
```

### Phase 2: Phone app

```
T1 → T2 → T3
```

---

## Task Breakdown

### T1: Card rules and the new label ✅

**What**: `downloadedIds(list)`: ids of downloads that are queued, running or done (a failed one is left out). `cardTap(url, list, now)`: the video id from the card's link (`videoIdFromUrl`); `Submit.Queue` with the list after `enqueue`, `Submit.Already` when it is there, `Submit.Nothing` when the link has no video. String `dl_added` "Adicionado aos Baixados" in all 11 values folders.
**Where**: `app/src/main/java/dev/begati/youtubeauto/PhoneSearch.kt`, `app/src/main/res/values*/strings.xml`, `app/src/test/java/dev/begati/youtubeauto/PhoneDownloadButtonTest.kt`
**Depends on**: None
**Reuses**: `enqueue`, `videoIdFromUrl`, `Submit`
**Requirement**: PDB-02, PDB-03, PDB-04, PDB-07, PDB-09

**Done when**:

- [ ] Tests PDB-02, PDB-03, PDB-04, PDB-07, PDB-09 pass
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun`

**Tests**: unit
**Gate**: quick

---

### T2: Downloads icon in the action bar ✅

**What**: In `onCreateOptionsMenu`, a "Baixados" item with `ic_download`, tinted like the gear, `SHOW_AS_ACTION_ALWAYS`, added before the gear so it sits at its start side; the overflow item goes away.
**Where**: `app/src/main/java/dev/begati/youtubeauto/LoginActivity.kt`
**Depends on**: T1
**Reuses**: the gear's tint, `DOWNLOADS` item id, `onOptionsItemSelected`
**Requirement**: PDB-10, PDB-11, PDB-12

**Done when**:

- [ ] Walk: the bar shows the download icon left of the gear and no ⋮; a tap opens Baixados; a long press shows "Baixados"
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: walk (Android glue, per the matrix)
**Gate**: build

---

### T3: Download button on every video card ✅

**What**: Bridge methods on `remote`: `downloaded()` (the ids of `downloadedIds`, comma-joined) and `download(url)` (runs `cardTap`; queues through `updateDownloads` + `startDownloads`; toasts `dl_added` or `dl_already`; returns whether the video is now in Downloads). A page script, run with `PHONE_JS`, that every second finds the cards (`yt-lockup-view-model`, `ytm-media-item`, `ytm-compact-video-renderer`) with a `/watch?v=` link and no live or upcoming badge, puts one button before the card's ⋮ (`.ytLockupMetadataViewModelMenuButton`, `.media-item-menu`, `.YtmCompactMediaItemMenu`), 48 px square, the download or ✓ icon in the ⋮'s color, labelled for TalkBack, and sets each button from `downloaded()`. A tap stops the event so the card's link does not run, calls `download(url)` and turns the icon into ✓.
**Where**: `app/src/main/java/dev/begati/youtubeauto/PageScripts.kt`, `app/src/main/java/dev/begati/youtubeauto/LoginActivity.kt`
**Depends on**: T2
**Reuses**: the `remote` bridge, `PHONE_JS`'s injection in `onLoaded`, `ic_download`'s path
**Requirement**: PDB-01, PDB-02, PDB-03, PDB-04, PDB-05, PDB-06, PDB-07, PDB-08

**Done when**:

- [ ] Walk on the emulator per the P1 Independent Test, on Home, search, a channel and a playlist; a live card; delete a video in Baixados and come back
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: walk (Android glue, per the matrix)
**Gate**: build

---

## Checks

**C1** - Every video card on Home, search, a channel and a playlist shows the download button before its ⋮ (PDB-01, AC 1)
Proof: walk - emulator: phone app on Home, a search, `@MrBeast/videos`, a playlist: each video card has the download icon left of its ⋮

**C2** - A tap on a card's button queues the video, says "Adicionado aos Baixados" and shows ✓ (PDB-02, AC 2)
Proof: walk - emulator: tap the button on a Home card: toast "Adicionado aos Baixados", the icon is ✓, Baixados lists the video

**C3** - A video that is queued, downloading or done counts as in Downloads (PDB-03, AC 3)
Proof: run unit | PDB-03 queued running and done videos show the check PASSED

**C4** - A tap on a video already in Downloads queues nothing and says "Esse vídeo já está nos Baixados" (PDB-04, AC 4)
Proof: run unit | PDB-04 a video already in Downloads is not queued again PASSED

**C5** - A tap on the button neither opens the video nor sends it to the car (PDB-05, AC 5)
Proof: walk - emulator with the DHU on: tap a card's button; the phone stays on the same page and the car does not start the video

**C6** - Shorts and live or upcoming cards have no button (PDB-06, AC 6)
Proof: walk - emulator: a Shorts shelf on Home and a live card in a search for "ao vivo": no download button on them

**C7** - A failed download counts as not in Downloads, and a tap queues it again (PDB-07, AC 7)
Proof: run unit | PDB-07 a failed video shows the button and queues again PASSED

**C8** - A video deleted in Downloads shows the button again on its card (PDB-08, AC 8)
Proof: walk - emulator: delete a video in Baixados, Back to the phone app: its card shows the download icon again

**C9** - "Adicionado aos Baixados" exists in every language (PDB-09, AC 9)
Proof: run unit | PDB-09 the added label exists in every language PASSED

**C10** - The action bar shows the download icon, labelled "Baixados", left of the gear (PDB-10, AC 10)
Proof: walk - emulator: the phone app's bar shows the download icon then the gear; a long press on the icon shows "Baixados"

**C11** - Tapping the icon opens Downloads (PDB-11, AC 11)
Proof: walk - emulator: tap the download icon in the bar; Baixados opens

**C12** - The overflow menu no longer holds "Baixados" (PDB-12, AC 12)
Proof: walk - emulator: the bar has no ⋮ left (its only item moved to the icon)

---

## Handoff

**Settled mid-build:** T3 found that `Submit.Queue` handed the caller the last row's id: a failed video retried in place is not the last row, so Downloads' field and the card queued nothing on a retry. `Submit.Queue` now carries the id (PD-03 and PDB-07 tests assert it). The page enforces Trusted Types, so the icon is built with `createElementNS`. Ads (`ad-slot-renderer`) get no button: they are sponsored cards, not videos the user picked. A card shows the button only when its thumbnail badge reads a duration: Shorts have no badge, a live reads "AO VIVO" and a premiere "Em breve", and only the live badge has its own class. On Home the ⋮ is absolutely placed, so the button is placed the same way beside it and the title gets 48 px more end padding. After a tap the card keeps the WebView's grey hover until the next touch, as after any tap on the page.
**Dispatched:** Verifier at HEAD 37140e8 (diff a9e4883..37140e8); returned FAIL with 1 finding (title padding grew on each new button), fixed in one commit; no screens sub-agent (no capture binds)
**Walked:** 2026-12-18, orchestrator, AVD `youtube_auto_test` with the DHU running, debug build (`./gradlew installDebug`); the page read over CDP (`webview_devtools_remote`, the phone page). T2: the bar shows the download icon then the gear, no ⋮ (`walk/c10-bar.png`, C10, C12); a long press shows "Baixados" (`walk/c10-long-press.png`); a tap opens Baixados (`walk/c11-downloads.png`, C11). T3: Home cards show the icon left of the ⋮, the playlist card ("8 lições") and the Shorts shelf none (`walk/c1-home.png`); 30/30 cards on `@MrBeast/videos` (`walk/c1-channel.png`), 20/20 on a playlist (`walk/c1-playlist.png`), search cards with a duration (`walk/c1-search-c6-live.png`) (C1). A tap on a Home card: toast "Adicionado aos Baixados", the icon turns ✓, the row `ayXxwJJId_c` RUNNING in the store; the phone page stayed on `/` and the car page stayed on `/` (`walk/c2-added.png`, C2, C5); the playlist card tapped: still on `/playlist`, car on `/` (`walk/c5-tap.png`). A tap on the ✓: "Esse vídeo já está nos Baixados", nothing queued (`walk/c4-already.png`). Search "noticias ao vivo": the 6 live cards and the "Em breve" one have no button, the recorded ones do (`walk/c6-live.png`, C6). BELLAKEO queued from the playlist, deleted in Baixados (`walk/c8-downloads.png`), Back: its card shows the download icon again (`walk/c8-back.png`, C8). A retry of BELLAKEO came back FAILED ("recusado pelo YouTube"); its card showed the download icon (`walk/c7-failed.png`), a tap queued it again and it finished DONE (`walk/c7-retry.png`). Test downloads deleted afterwards. Verifier fix (round 2): on Home, a card's duration badge set to "AO VIVO" and back three times over CDP: the button left and came back each time, the title's end padding stayed 48px.
