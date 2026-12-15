# Regression Sweep Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: none - a walk, then one task per regression found
**Status**: Done
**Approved**: 2026-12-15 - user: "teste tudo, procure regressoes e depois corrija. use tlc, nao me pergunte nada pois eu vou dormir"
**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: none - strong defaults applied; style from `AaRedesignTest.kt`.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Car screens on the DHU | walk | Each criterion on the four screens, the result recorded in Handoff | - | - |
| Rules a fix touches (`ScreenRules.kt`, `webViewBounds`) | unit | The regression's case asserted | `app/src/test/java/dev/begati/youtubeauto/*Test.kt` | `./gradlew testDebugUnitTest --rerun` |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Fix tasks with unit tests | `./gradlew testDebugUnitTest --rerun` |
| Build | Walk tasks and the end | `./gradlew testDebugUnitTest --rerun assembleDebug` |

---

## Execution Plan

### Phase 1: Walk the four screens

```
T1 → T2 → T3 → T4
```

### Phase 2: Fixes

```
T1 → T5 → T6
T5 → T7 → T8 → T9
```

Fix tasks (T5 onward) are appended here as regressions turn up.

---

## Task Breakdown

### T1: Walk the redesign at 800x480 ✅

**What**: Run criteria 1-12 on AVD yt_android15 with the DHU at 800x480 and record each result.
**Where**: `.specs/features/regression-sweep/tasks.md` (Handoff)
**Depends on**: None
**Reuses**: The headless DHU and the DevTools helper (memory dhu-testing, aa-redesign-cielo)
**Requirement**: SWEEP-01, SWEEP-02, SWEEP-03, SWEEP-04, SWEEP-05, SWEEP-06, SWEEP-07, SWEEP-08, SWEEP-09, SWEEP-10, SWEEP-11, SWEEP-12

**Done when**:

- [x] Each criterion recorded as pass or as a regression with what it shows
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build

---

### T2: Walk the redesign at 1280x720 ✅

**What**: The same on AVD yt_android15 with the DHU at m7-720p, full screen and split.
**Where**: `.specs/features/regression-sweep/tasks.md` (Handoff)
**Depends on**: T1
**Reuses**: T1's steps
**Requirement**: SWEEP-01, SWEEP-02, SWEEP-03, SWEEP-04, SWEEP-05, SWEEP-06, SWEEP-07, SWEEP-08, SWEEP-09, SWEEP-10, SWEEP-11, SWEEP-12

**Done when**:

- [x] Each criterion recorded
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build

---

### T3: Walk the old design at 800x480 ✅

**What**: The same on AVD youtube_auto_test (AA without the redesign) with the DHU at 800x480.
**Where**: `.specs/features/regression-sweep/tasks.md` (Handoff)
**Depends on**: T2
**Reuses**: T1's steps
**Requirement**: SWEEP-01, SWEEP-02, SWEEP-03, SWEEP-04, SWEEP-05, SWEEP-06, SWEEP-07, SWEEP-08, SWEEP-09, SWEEP-10, SWEEP-11, SWEEP-12

**Done when**:

- [x] Each criterion recorded
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build

---

### T4: Walk the old design at 1280x720 ✅

**What**: The same on AVD youtube_auto_test with the DHU at m7-720p.
**Where**: `.specs/features/regression-sweep/tasks.md` (Handoff)
**Depends on**: T3
**Reuses**: T1's steps
**Requirement**: SWEEP-01, SWEEP-02, SWEEP-03, SWEEP-04, SWEEP-05, SWEEP-06, SWEEP-07, SWEEP-08, SWEEP-09, SWEEP-10, SWEEP-11, SWEEP-12

**Done when**:

- [x] Each criterion recorded
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build

---

### T5: Title over the video in the redesign's 800x480 split ✅

**What**: Regression found in T1. In the redesign's 800x480 split with the media card the host draws no strips, but the page shows YouTube's title and progress bar for good. Before aa-redesign they hid there. The area equals the stable one ([8,20,476,372]), which aa-redesign's `stripsHidden` reads as strips up. Add `stripsShownOnRedesign(area, stable, widest, h)`:
- False when the area claims the strips' band (`stripsHidden`).
- When the area equals the stable one, true only if the stable area leaves a band for the strips at the top: more than h/20 below the widest area's top (800x480 full screen: 84 against 8; split: 20 against 8).
- Otherwise true (the strips column the host keeps on wide screens).

`fitToArea` tells the page that value on the redesign. The tap rule stays on `stripsHidden`.
**Where**: `app/src/main/java/dev/begati/youtubeauto/ScreenRules.kt`, `YoutubeScreen.kt` (fitToArea), test `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt`
**Depends on**: T1
**Reuses**: `stripsHidden`, `stripsOn`
**Requirement**: SWEEP-04

**Done when**:

- [x] Test: the 800x480 split reads as no strips; full screen shown and hidden, the 720p and 1080p splits and full screens keep their aa-redesign answers
- [x] Walk: 800x480 split playing: `yta-strips` false; full screen as before
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build

**Commit**: `fix(car): hide the title in the redesign's split, where no strips show`

### T6: The stale split area back to full screen on the redesign ✅

**What**: Regression found in T1 (DHU 800x480, redesign). Going back to full screen from the split through the launcher, the host sends the full area and repeats the split one 40 ms later: [8,84,716,384], then [8,20,476,372]. The page stays 476x372 under the strips until they hide (~10 s). Before aa-redesign the template-refresh confirmation fixed it; aa-redesign turned that off on the redesign. New rule `confirmCard(redesign, before, now, noCard)`: on the redesign, confirm only when the card just came; the old host confirms as before.
**Where**: `app/src/main/java/dev/begati/youtubeauto/ScreenRules.kt`, `YoutubeScreen.kt` (onVisibleAreaChanged), test `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt`
**Depends on**: T5
**Reuses**: The confirmation refresh and its 2 s window
**Requirement**: SWEEP-01

**Done when**:

- [x] Test `SWEEP-01 back to full screen the stale split area is confirmed`
- [x] Walk: split, launcher, back to the app: page 800x384 within ~1 s (720p split hiding: walked in T2)
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build

**Commit**: `fix(car): confirm the stale split area on the redesign too`

### T7: The title paused at 720p on the redesign ✅

**What**: Regression from T5, found in T2. Paused in the redesign's 720p full screen, the host pins the strips beside the area and sends area = stable = [180,8,1272,712]. T5's rule read that as no strips, so the title and the bar hid while the strips stayed. An area equal to the stable one also counts as strips up when it is the widest one.
**Where**: `app/src/main/java/dev/begati/youtubeauto/ScreenRules.kt` (`stripsShownOnRedesign`), test `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt`
**Depends on**: T5
**Reuses**: `stripsShownOnRedesign`
**Requirement**: SWEEP-05

**Done when**:

- [x] Test `SWEEP-04 the title follows the strips the redesign draws` covers the paused 720p full screen
- [x] Walk: 720p full screen, pause: `yta-strips` stays true; the 800x480 split still false
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build

**Commit**: `fix(car): keep the title while paused in the redesign's wide full screen`

### T8: The old host at 720p read as the redesign ✅

**What**: Regression found in T4. On the old host at 1280x720 the surface leaves out the host's rail (1190x700), and the app's strips column takes the area's left: widest [100,16,1174,684]. aa-redesign's rule (`l in w/20+1..w/4`) read that as the redesign's rail. So in the split, with the strips hidden, a tap only refreshed the template, and the page never got it. The build before aa-redesign (7011686) opened the video on that tap 3 times out of 3. A left inset now means the redesign when it passes w/9 (180 of 1280 in full screen), or passes w/20 with a media card on the right (96 of 1280 in the split).
**Where**: `app/src/main/java/dev/begati/youtubeauto/ScreenRules.kt` (`redesign`), test `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt`
**Depends on**: T7
**Reuses**: `redesign`, `tapShowsStrips`
**Requirement**: SWEEP-02

**Done when**:

- [x] Test `SWEEP-02 the old host's wide strips column is not the redesign`; REDESIGN-04 still passes
- [x] Walk: old host 720p split with the strips hidden, a tap on a result opens `/watch`; redesign 720p full screen and split as in T2
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build

**Commit**: `fix(car): tell the old host's wide strips column from the redesign`

### T9: The title over the redesign's 800x480 split when it comes first ✅

**What**: Verifier finding 1. T7's clause (an area equal to the stable and the widest one shows the strips) also matched the 800x480 split when it is the first area of a surface: [8,20,476,372]. The title then stayed over the video. The clause now also needs the area to reach the bottom within h/10, as the wide full screens do.
**Where**: `app/src/main/java/dev/begati/youtubeauto/ScreenRules.kt` (`stripsShownOnRedesign`), test `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt`
**Depends on**: T8
**Reuses**: `stripsShownOnRedesign`, `widerArea`
**Requirement**: SWEEP-04

**Done when**:

- [x] Test `SWEEP-04 the title follows the strips the redesign draws` covers the split as the first area
- [x] Walk: redesign 800x480, app opened in the split and playing: `yta-strips` false; 720p paused full screen still true
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build

**Commit**: `fix(car): hide the title in the redesign's split when it is the first area`

---

## Checks

**C1** - The start page sits inside the area the host leaves on the four screens (SWEEP-01, AC 1)
Proof: walk - screenshot per screen; DevTools `innerWidth`x`innerHeight` against the host's area

**C2** - A feed tap opens the video, or on the redesign with the strips hidden brings them first (SWEEP-02, AC 2)
Proof: walk - DevTools `location.href` before and after each tap, per screen

**C3** - A drag on the feed scrolls it (SWEEP-03, AC 3)
Proof: walk - `adb shell input -d <car display> swipe`; DevTools `scrollY` before and after, per screen

**C4** - Strips, title and bar hide and come back together, or stay where the host keeps the strips (SWEEP-04, AC 4)
Proof: walk - DevTools `yta-strips` over time and after a tap, with `currentTime` still running, per screen

**C5** - Pause and play from the strip work, and the strips stay while paused (SWEEP-05, AC 5)
Proof: walk - tap the strip's pause: `video.paused` true; 15 s later `yta-strips` true; play: `paused` false; per screen

**C6** - A double tap skips 10 s (SWEEP-06, AC 6)
Proof: walk - two quick DHU taps on the right half: `currentTime` +10 s; left half: -10 s; per screen

**C7** - A tap on the visible progress bar seeks there (SWEEP-07, AC 7)
Proof: walk - strips up, tap at ~75% of the bar: `currentTime` near 75% of the duration; per screen

**C8** - Back, home, previous and next work (SWEEP-08, AC 8)
Proof: walk - each strip button, DevTools `location.href` / `currentTime` after each; per screen

**C9** - Settings list with visible icons; aspect applies; Go to opens a page (SWEEP-09, AC 9)
Proof: walk - screenshot of the settings list; aspect pick: the video's `object-fit` changes; Go to > Subscriptions: `location.href` /feed/subscriptions; per screen

**C10** - Search from the strip shows the results (SWEEP-10, AC 10)
Proof: walk - search key, type a query on the DHU keyboard (or `adb shell input text`), `location.href` /results?search_query=; per screen

**C11** - The media card shows the video and controls it (SWEEP-11, AC 11)
Proof: walk - screenshot of the card; its pause sets `paused` true; its 10 s forward moves `currentTime` +10 s; per screen with a card

**C12** - The video-end countdown shows and a tap goes home (SWEEP-12, AC 12)
Proof: walk - seek to `duration-3` with autoplay off; countdown screenshot; tap: `location.href` the start page; per screen

**C13** - The title follows the strips the redesign draws: none in the 800x480 split; up while paused in the wide full screen (SWEEP-04, SWEEP-05; T5, T7)
Proof: run unit | AaRedesignTest > SWEEP-04 the title follows the strips the redesign draws PASSED

**C14** - Back to full screen from the split, the stale split area is confirmed on the redesign (SWEEP-01; T6)
Proof: run unit | AaRedesignTest > SWEEP-01 back to full screen the stale split area is confirmed PASSED

**C15** - The old host's wide strips column is not the redesign, so a tap with hidden strips reaches the page (SWEEP-02; T8)
Proof: run unit | AaRedesignTest > SWEEP-02 the old host's wide strips column is not the redesign PASSED

---

## Handoff

**Settled mid-build:** user: "depois que terminar todos os testes e implementações, feche emulador android e dhu aberto"
**Dispatched:** Verifier, round 1, at ed2a989 (2026-12-15)
**Walked:** (2026-12-15; state read by DevTools: `location`, `yta-strips`, viewport, `scrollY`, `video.currentTime/paused`; drags with `adb shell input -d <car display> swipe`. The test prefs set autoplay off and aspect Fit; restore them at the end.)
- T1, redesign 800x480 (AVD yt_android15, headless DHU), at a5670a3 / c7b027e:
  - C1: the split opens at 476x372 (a1) and full screen at 800x384.
  - C2: with the strips hidden, the first tap brings them and the second opens `/watch`.
  - C3: a drag in the split makes the host go full; in full screen a drag scrolls `scrollY` 0 to 183, and back to 2 with the strips hidden.
  - C4: the strips hide at about 13 s; a tap brings them back with the video playing (t 24.9).
  - C5: the strip's pause sets paused and the strips stay 15 s later (a6); play resumes.
  - C6: a double tap on the right +10 s (35.6 to 47.5 with 2 s elapsed); on the left with the strips hidden -10 s.
  - C7: a tap at 75% of the bar (585,362) goes to 1484.9 of 1979.
  - C8: previous restarts (t 1.8), next opens another video, back returns to the first, home opens `/`.
  - C9: the settings icons are visible (a7); Go to > Subscriptions gives `/feed/subscriptions`; aspect Fit turns `object-fit` from cover to contain.
  - C10: search from the strip, typing "cat" on the car keyboard, gives `/results?search_query=cat`.
  - C11: the card in the split shows the video; its pause and play toggle `paused`, and its next opens another video.
  - C12: with autoplay off, at the end the countdown "Going back to Home" shows (b17), and a tap gives `/`.
  - Regression 1 (fixed in T5): in the split, YouTube's title and bar stayed over the video with no strips.
  - Regression 2 (fixed in T6): back to full from the split through the launcher, the page stayed 476x372 for about 10 s. Walked again: 800x384 in 1.5 s.
- T2, redesign 1280x720 (`scripts/dhu/m7-720p.ini`), at 5a46b12:
  - C1: full screen gives a 1100x720 page right of the strips column (c1); the split gives 764x720 left of the card (c6).
  - C2: a feed tap opens `/watch`. The strips stay up in full screen, as the host keeps them there.
  - C3: a drag on display 134 scrolls `scrollY` 0 to 362.
  - C4: in the split the strips hide at about 13 s and a tap brings them back.
  - C5: paused in full screen the strips and the title stay 12 s later (c8, after T7).
  - C6: double taps at +10 s and -10 s.
  - C7: a tap at 75% of the bar gives 396.8 of 529.
  - C8: previous, next, back and home each work.
  - C9: settings show their icons, Audio track included (c10). Aspect Stretch gives `object-fit: fill`; Go to > History gives `/feed/history`.
  - C10: search "ef" gives `/results?search_query=ef`.
  - C11: the card's pause, play and previous each work.
  - C12: the countdown shows in the split (c16) and a tap gives `/`.
  - Regression 3 (fixed in T7): T5 hid the title while paused in the 720p full screen.
- T3, old design 800x480 (AVD youtube_auto_test, AA without the redesign flag), at 5a46b12:
  - C1: the split gives 464x400 (d10) and full screen 800x400.
  - C2: a feed tap opens `/watch` at once, with no extra tap (d3).
  - C3: a drag scrolls `scrollY` 0 to 178.
  - C4: the strips and the title hide together at about 14 s. A tap that brings them back works only sometimes: once in four tries. Not a regression: the build before aa-redesign (7011686) gave the same, two of three tries without strips. The click reaches the app, and the old host draws no strips.
  - C5: the strip's pause holds the strips 14 s later; play resumes.
  - C6: double taps at +10 s and -10 s.
  - C7: a tap at 75% of the bar gives 848.5 of 1182.
  - C8: previous, next, back and home each work.
  - C9: settings show light icons on the dark theme (d8). Go to > Subscriptions works; aspect Fit turns `object-fit` cover to contain.
  - C10: a recent search "lofi" gives `/results?search_query=lofi`.
  - C11: the card's pause, play and next each work. Back to the app: 800x400 at once.
  - C12: the countdown shows (d11) and a tap gives `/`.
- T4, old design 1280x720, at 5a46b12, then fbeb9f0 after T8:
  - C1: the split gives 758x700 left of the card (e5); the launcher split puts the page right at 398x700 (e6). At 5a46b12 full screen gave 1090x700 right of the strips column. After T8 it gives 1190x700 under it, as the build before aa-redesign did (e18, e21).
  - C2: in the split with the strips hidden, a tap on a result did nothing at 5a46b12. The build before aa-redesign opened it 3 times out of 3. Regression 4, fixed in T8; walked again, 3 out of 3.
  - C3: a drag on display 22 scrolls `scrollY` 0 to 353.
  - C4: the strips column stays in full screen, as before aa-redesign. In the split, a tap brings the strips.
  - C5: the strip's pause holds the strips 12 s later; play resumes.
  - C6: double taps at +10 s and -10 s.
  - C7: a tap at 75% of the bar gives 694.4 of 924.
  - C8: previous, next, back and home each work.
  - C9: settings show their icons (e9). Go to > History gives `/feed/history`.
  - C10: a recent search "cnn" gives `/results?search_query=cnn` (e11).
  - C11: the card's pause, play and next each work (e20).
  - C12: the countdown shows (e21) and a tap gives `/`.
  - Seen once and not reproduced: after restarting the AA server the page stayed `about:blank` until the home strip (reconnect, out of scope).
- Redesign 1280x720 after T8, at fbeb9f0:
  - Starting in the split (f1), the page sits between the rail and the card.
  - Full screen gives 1100x720. In the split the strips hide; a tap brings them back without acting on the page (t 18.4 to 20.5, still on `/watch`).
  - Paused in full screen, the strips stay.

---

## Phase Execution Map

```
Phase 1:  T1 → T2 → T3 → T4
```
