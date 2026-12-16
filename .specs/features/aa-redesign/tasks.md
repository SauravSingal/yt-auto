# AA Redesign Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: none - inline (below)
**Status**: Done
**Approved**: 2026-12-14 - user: "sim" (also approves a separate commit of the #18 audio track before T1)
**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

### Inline design

- `ScreenRules.kt`
  - `redesign(w, h, widest)` replaces `floatingBar`. The widest area ends more than h/10 and at most h/3 above the bottom (bar at the bottom), or starts more than w/20 and at most w/4 from the left (vertical bar).
  - `stripsPinned` goes back to `onWatch && !playing` (Car API 4); the redesign no longer pins.
  - New pure rules:
    - `insideStable(area, stable)`: the host is showing the strips.
    - `stripsHidden(area, stable)`: the visible area starts above the stable one (it claims the strips' band). Stateless; see the T5 deviation.
    - `tapShowsStrips(redesign, hidden)`: true only when both are true.
    - `pageArea(redesign, area, stable, idle)`: on the redesign, while the strips show, the page keeps the last area without them, so the strips float over it.
    - `stripsOn(redesign, hidden, byArea)`: on the redesign, the title follows `!hidden`; on the old host it follows `byArea` (unchanged).
- `webViewBounds(w, h, area, redesign = false)`: on the redesign, the left edge follows any inset over w/20 and a right inset over w/4 is a card. The old host keeps its thresholds (w/3 on the sides, h/3 on top, h/10 at the bottom).
- `YoutubeScreen.kt`
  - `onVisibleAreaChanged` tracks `hidden` and the idle area.
  - `onClick` on the redesign with the strips hidden: clear `hidden`, `invalidate()`, return; it does not act on the page.
  - `fitToArea` lays the page out from `pageArea` and tells the page `stripsOn`.

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: none - strong defaults applied; style from `app/src/test/java/dev/begati/youtubeauto/VideoFillTest.kt` and `VoiceLintTest.kt` (source scan).

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Rules (`ScreenRules.kt`, `webViewBounds` in `YoutubeCarAppService.kt`) | unit | 1:1 to the spec ACs with the DHU's measured rects; every listed edge case | `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt` | `./gradlew testDebugUnitTest --rerun` |
| Car lists (`CarScreens.kt`) | unit (source scan) | Every `CarIcon.Builder` tinted with `CarColor.DEFAULT` | same file | `./gradlew testDebugUnitTest --rerun` |
| Screen glue (`YoutubeScreen.kt` callbacks) | walk | Each runtime AC walked on the DHU 800x480, 1280x720 and 1920x1080 with the redesign, and 800x400 without it | - | - |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | After tasks with unit tests | `./gradlew testDebugUnitTest --rerun` |
| Build | After the screen glue task and at the end | `./gradlew testDebugUnitTest --rerun assembleDebug` |

---

## Execution Plan

### Phase 1: Rules and screen

```
T1 → T2 → T3 → T4 → T5
```

---

## Task Breakdown

### T1: Car list icons in the host's default color ✅

**What**: Every `CarIcon.Builder(...)` in the car's lists gets `.setTint(CarColor.DEFAULT)`. A source-scan test checks that none is left without it.
**Where**: `app/src/main/java/dev/begati/youtubeauto/CarScreens.kt`, test `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt`
**Depends on**: None
**Reuses**: The source-scan pattern of `VoiceLintTest.kt`
**Requirement**: REDESIGN-10

**Done when**:

- [x] `REDESIGN-10` test passes and fails if one `.setTint(CarColor.DEFAULT)` is removed
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`
- [x] Test count: all existing tests plus 1 new pass (215)

**Tests**: unit
**Gate**: quick

**Commit**: `fix(car): tint the list icons with the host's default color`

---

### T2: Detect the redesign, stop pinning the strips there ✅

**What**:
- `redesign(w, h, widest)` replaces `floatingBar` and covers both the bottom bar and the vertical bar.
- `stripsPinned` drops its `floatingBar` parameter, so on the redesign the strips are pinned only for a stopped video.
- The two call sites in `YoutubeScreen.kt` follow. The pin-on-redesign `invalidate()` in `onVisibleAreaChanged` goes.
- The pin test FILL-07 in `VideoFillTest.kt` is replaced by the redesign tests (the spec dropped that behaviour).

**Where**: `app/src/main/java/dev/begati/youtubeauto/ScreenRules.kt`, test `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt`
**Depends on**: T1
**Reuses**: `widest` / `widerArea`
**Requirement**: REDESIGN-04, REDESIGN-09

**Done when**:

- [x] Tests:
  - `redesign` is true for widest [8,8,788,384] on 800x480, for [180,8,1272,712] and [96,8,860,712] on 1280x720, and for the first area being the split [8,20,468,372].
  - `redesign` is false for [12,12,788,388] on 800x400, for an old-host card [12,12,788,200], and for null.
  - `stripsPinned` is false while playing and true while stopped.
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`
- [x] Test count: all existing tests minus the dropped pin test plus 2 new pass (217; the pin test was never committed, so nothing was dropped)

**Tests**: unit
**Gate**: quick

**Commit**: `fix(car): let the strips hide on android auto's redesign`

---

### T3: Page bounds on the redesign ✅

**What**: `webViewBounds(w, h, area, redesign = false)`. On the redesign:
- The left edge follows any inset over w/20.
- A right inset over w/4 is a card, and the page stops at it.
- The bottom rule stays h/10.

The old host keeps its thresholds. The callers in `YoutubeScreen.kt` and `ScreenRules.kt` pass `redesign`.

**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeCarAppService.kt`, test `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt`
**Depends on**: T2
**Reuses**: `webViewBounds`
**Requirement**: REDESIGN-01, REDESIGN-02, REDESIGN-03, REDESIGN-11, REDESIGN-12

**Done when**:

- [x] Tests:
  - 800x480 [8,8,788,384] gives [0,0,800,384].
  - 800x400 [12,12,788,388] gives [0,0,800,400].
  - 800x480 split [8,20,468,372] gives [0,0,468,372].
  - 1280x720: full [180,8,1272,712] gives [180,0,1280,720], and split [96,8,860,712] gives [96,0,860,720].
  - The old host's FILL-05 rects are unchanged.
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`
- [x] Test count: all existing tests plus 4 new pass (221)

**Tests**: unit
**Gate**: quick

**Commit**: `fix(car): keep the page out of the redesign's vertical bar and media card`

---

### T4: Strips-hidden rules ✅

**What**: Pure rules in `ScreenRules.kt`: `insideStable`, `stripsHidden`, `tapShowsStrips`, `pageArea`, `stripsOn`, as in the inline design.
**Where**: `app/src/main/java/dev/begati/youtubeauto/ScreenRules.kt`, test `app/src/test/java/dev/begati/youtubeauto/AaRedesignTest.kt`
**Depends on**: T3
**Reuses**: The rect lists of `stripsShown`
**Requirement**: REDESIGN-05, REDESIGN-06, REDESIGN-07, REDESIGN-08, REDESIGN-12, REDESIGN-13, REDESIGN-14

**Done when**:

- [x] Tests:
  - After [8,84,712,384] (stable), the area [8,8,788,384] makes `hidden` true, and `tapShowsStrips(true, true)` is true.
  - With strips shown, or on the old host, `tapShowsStrips` is false.
  - 1280x720 full screen [180,8,1272,712] with stable [180,8,1188,712] never sets `hidden`, and `stripsOn(true, false, false)` is true.
  - On the 1280x720 split, strips shown [96,88,784,712] keep the page area [96,8,860,712].
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`
- [x] Test count: all existing tests plus 5 new pass (226)

**Tests**: unit
**Gate**: quick

**Commit**: `feat(car): rules for strips the redesign hid`

---

### T5: Wire the rules into the car screen ✅

**What**: In `YoutubeScreen.kt`:
- `onVisibleAreaChanged` keeps `hidden` and the idle area.
- `onClick`, when `tapShowsStrips`: clears `hidden`, calls `invalidate()` and returns before acting.
- `fitToArea` uses `pageArea` and `stripsOn`.
- `teardown` resets the new state.

**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeScreen.kt`
**Depends on**: T4
**Reuses**: The `invalidate()` measured in the spec; `touched()` and the fling/countdown checks stay ahead of the new check
**Requirement**: REDESIGN-05, REDESIGN-06, REDESIGN-13, REDESIGN-14

**Done when**:

- [x] Walk C5, C6, C13, C14, C15 and C16 on the DHU (see Checks), recorded in Handoff
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Deviation** (found in the walk): the stateful `stripsHidden` of T4 failed on the DHU 1920x1080. Full screen to split through the dashboard button: the host opens the split with the strips already hidden, so `hidden` never turned true. The title stayed up and a tap never brought the strips back. The measured areas give a stateless signal that holds in every layout walked: the visible area's top is above the stable area's top only while the strips are hidden. T5 replaces `stripsHidden(hidden, prev, area, stable)` and T4's `stripsHiddenOnStable` with `stripsHidden(area, stable)`. REDESIGN-05/07/13 keep their outcomes, with the new call and the 1080p rects added.

**Tests**: none (screen glue); the rule change above updates `AaRedesignTest.kt`
**Gate**: build

**Commit**: `fix(car): a tap brings the redesign's hidden strips back`

---

## Checks

**C1** - On 800x480 with the redesign, the page is [0,0,800,384] (REDESIGN-01, AC 1)
Proof: run unit | AaRedesignTest > REDESIGN-01 the page ends above the floating bar PASSED

**C2** - On the old host 800x400, the page is [0,0,800,400] (REDESIGN-02, AC 2)
Proof: run unit | AaRedesignTest > REDESIGN-02 the old host keeps the whole surface PASSED

**C3** - On the 800x480 split, the page is [0,0,468,372] (REDESIGN-03, AC 3)
Proof: run unit | AaRedesignTest > REDESIGN-03 the media card and the bar both limit the page PASSED

**C4** - While playing on the redesign, the strips are not pinned (REDESIGN-04, AC 4)
Proof: run unit | AaRedesignTest > REDESIGN-04 a playing video leaves the strips unpinned PASSED

**C5** - A tap after the host hid the strips on the redesign brings them back (REDESIGN-05, AC 5)
Proof: run unit | AaRedesignTest > REDESIGN-05 a tap after the host hid the strips brings them back PASSED

**C6** - That tap does not act on the page (REDESIGN-06, AC 6)
Proof: walk - DHU 800x480 with the redesign, feed page: wait for the strips to hide, then tap a video card. The strips, title and bar come back and the URL stays the same (DevTools `location.href`). A second tap opens the video.

**C7** - A tap with the strips shown acts on the page (REDESIGN-07, AC 7)
Proof: run unit | AaRedesignTest > REDESIGN-07 a tap with the strips shown acts on the page PASSED

**C8** - On the old look a tap with the strips hidden brings them back (REDESIGN-08, AC 8)
Proof: run unit | AaRedesignTest > REDESIGN-08 a tap brings hidden strips back on the old look too PASSED

**C9** - A stopped video keeps the strips pinned (REDESIGN-09, AC 9)
Proof: run unit | AaRedesignTest > REDESIGN-09 a stopped video keeps the strips pinned PASSED

**C10** - Every car list icon has the host's default tint (REDESIGN-10, AC 10)
Proof: run unit | AaRedesignTest > REDESIGN-10 every car list icon uses the host's default color PASSED

**C11** - On 1280x720 the page starts at x=180 full screen and x=96 split (REDESIGN-11, AC 11)
Proof: run unit | AaRedesignTest > REDESIGN-11 the vertical bar starts the page at the visible area's left edge PASSED

**C12** - On the 1280x720 split the page is [96,0,860,720], also while the strips show (REDESIGN-12, AC 12)
Proof: run unit | AaRedesignTest > REDESIGN-12 the HD media card ends the page and the strips do not move it PASSED

**C13** - In 1280x720 full screen, strips the host never hid count as shown: taps act and the title shows (REDESIGN-13, AC 13)
Proof: run unit | AaRedesignTest > REDESIGN-13 strips the host never hid count as shown PASSED

**C14** - On the 1280x720 split, a tap after the strips hid only brings them back (REDESIGN-14, AC 14)
Proof: walk - DHU m7-720p with the redesign, video playing with the card at the right: wait for the strips to hide, then tap the video. The strips, title and bar come back and the video keeps playing at the same time. Screenshot: the video sits between the bar and the card.

**C15** - In 1280x720 full screen, a tap on a feed card opens the video at once, and the title shows on a video (REDESIGN-13, AC 13)
Proof: walk - DHU m7-720p with the redesign, YT Auto full screen: tap a card and the video opens. Screenshot: the page starts after the strips column and the title is visible.

**C16** - Same layout on 1920x1080, and the old host 800x400 unchanged (Success Criteria)
Proof: walk - DHU m8-1080p with the redesign: page out of the bar and the card, and the strips come back on a tap. Old-host AVD (emulator-5554) 800x400: page 800x400, and a tap with the strips hidden shows them and acts as before.

---

## Handoff

**Settled mid-build:** user approved the whole run and the issue replies: "aprovo toda sequencia, vou dormir agora, depois só responde no github que foi corrigido e que sai na próxima versao"
**Dispatched:** Verifier at 6afb9fd - returned (FAIL, 2 findings)
**Walked:** (2026-12-14, AVD yt_android15 with the redesign forced, state read by DevTools: `location`, `yta-strips`, `video.currentTime`)
- DHU 1280x720 (build before the deviation, same layout rules):
  - Split with the media card: page [96..860] between the bar and the card (screenshot w1).
  - Feed with the strips hidden, tap on a card: URL stays `/`, `yta-strips` true, strips back over the page, which does not move (w2). A second tap opens the video.
  - Playing: the strips hide (`yta-strips` false, t=14.3). A tap brings strips, title and bar back with the video still playing (t=17.0, not paused; w3/w4), and they hide again (t=31.1).
  - Full screen: page from x=180 after the strips column. Title and bar stay with the strips the host keeps (w7). Back to the feed, one tap on a card opens the video at once (`/watch?v=m-joYXQT-qs`; w8).
- DHU 800x480 (final build, headless): page ends above the floating bar (z3).
  - C6: with the strips hidden, a tap on a card keeps `/` and brings the strips (z4). The second tap opens `/watch`.
  - Playing: strips false at t=22.5, a tap brings them back with the title and bar at t=24.1 with the video playing (z5), and they hide again at t=38.3.
- DHU 1920x1080 (m8-1080p, final build):
  - Split reached from full screen through the dashboard: page [144..1290], `yta-strips` false. A tap on a card keeps `/` and brings the strips (m1080b). The second tap opens `/watch`.
  - Full screen: page from x=270; `yta-strips` true for 21 s with the strips the host keeps. Back, then one tap on a card opens `/watch` at once.
- DHU 1280x720 again at eddbdf2 (Verifier finding 2), headless m7-720p:
  - C15: full screen, page from x=180. One tap on a card opens `/watch` at once (`yta-strips` true, t=2.5), and the title stays at t=18.7.
  - C14: dashboard button to the split with the card at the right, video between bar and card. Strips hidden (`yta-strips` false, t=35.8). A tap on the video brings the strips, title and bar (t=37.4, playing; screenshot r4). They hide again at t=51.5.
- Old host (AVD youtube_auto_test, AA 18.3 without the redesign, emulator-5554), DHU 800x480: page 800x400, `yta-strips` false. One tap on a card opens `/watch` at once, and the host shows the strips (`yta-strips` true).

---

## Phase Execution Map

```
Phase 1:  T1 → T2 → T3 → T4 → T5 → T6 → T7
```

---

## T6: Title times out on a car that resends no area (issue #21)

- What: on the redesign with the bottom bar, `stripsKept` keeps the title only for `STRIPS_MS` (10 s) after a template, a tap or an area that brings the strips back, or while pinned.
- Where: `ScreenRules.kt` (`stripsKept`, `bottomBar`, `STRIPS_MS`), `YoutubeScreen.kt` (`stripsShown`, `fitToArea`).
- Gate: `./gradlew testDebugUnitTest` (REDESIGN-15).
- Proof (yt_android15, Cielo, DHU 800x480):
  - Simulated Fastback (temporary build that drops hidden areas): before the fix the title stayed after the strips hid; with it the title hides ~10 s after the video opens and comes back for ~10 s on each tap.
  - Real DHU areas (final build): title hides with the strips while playing; paused, title and strips stay for 30 s.

---

## T7: Collapsed controls on a host that never hides the strips (issue #21)

- What: dgois100's patch (single pause after 8 s untouched while playing, a tap expands), limited by `collapses` to hosts whose visible area never moved on this surface and whose bar is not at the bottom. There the title follows the whole set (`stripsOnSilent`).
- Where: `ScreenRules.kt` (`collapses`, `stripsOnSilent`, `COLLAPSE_AFTER_MS`), `YoutubeScreen.kt` (`collapse`, `armCollapse`, `expand`, `areaMoved`).
- Gate: `./gradlew testDebugUnitTest` (REDESIGN-16).
- Proof:
  - yt_android15, Cielo, DHU 1280x720 full screen (host keeps the strips): collapses to a single pause ~8 s after the video opens and the title hides. A tap brings the set and the title back, and it collapses again. Paused: full set and title stay.
  - yt_android15, Cielo, DHU 800x480: no collapse, the strips and title hide together.
  - youtube_auto_test (old look), DHU 800x480: no collapse, the strips and title hide together. A first try that reset the signal on every template left the title up after the strips hid there; the final signal is per surface.
