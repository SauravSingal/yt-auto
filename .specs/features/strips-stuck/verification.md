# Strips Stuck verification

**Verdict**: PASS (after fix 18f82cc)
**Proofs**: `proofs.md` at 18f82cc
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `TitleWithStripsTest` `STUCK-01 an area inside the stable one and smaller than the widest means the strips are up` | yes - the DHU strips area against idle, and a smaller area inside a whole-screen stable one; either fails if the claim is false |
| C2 | `TitleWithStripsTest` `STUCK-02 the widest area means no strips even inside the stable one` | yes - without the `span < widest` condition the first three asserts fail (the old rule says true); null widest covered |
| C3 | `TitleWithStripsTest` `STUCK-03 a new surface takes its first area as the widest and only a wider one replaces it` | partly - the pure `widerArea` is pinned; the reset itself (`widest = null` in `teardown`, kept on a same-size reattach) is right by reading but no test or walk would fail without it |
| C4 | `TitleWithStripsTest` `TWS-05 an area past the stable one, no area or a split view mean no strips` | yes - each negative fails on its own old condition; `idle` as widest masks nothing |
| C5 | walk - Handoff rounds 1 and 2: tap shows strips and title, ~10 s later both hide, pause keeps both while the host keeps the strips | yes for show/hide; the pause part was seen in round 2 (orchestrator row), when the DHU held the pinned strips |
| C6 | `TitleWithStripsTest` `STUCK-05 pinned strips count on a car whose areas never said strips, not on one whose areas work` | yes (at 18f82cc, orchestrator row for the fix) - the #17 pause gives true; the DHU pause, a media card and playing give false |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| A #17 car loses the title on pause, though the app pins the strips there: the areas never change, so `stripsShown` stays false (regression of video-title / title-with-strips AC 3 on the cars this targets) | `stripsPinned` sets `FLAG_IS_PERSISTENT`; `fitToArea` ignored it at 362c651 | `stripsUp`: pinned strips count while the areas never said strips up on this surface and the page fills the screen; `fitToArea` runs when the pin changes; test C6 | 18f82cc |
| An area sent before the surface was forgotten: `widest` was updated before the `displaySize` check, and the following `teardown` cleared it while `area` stayed | `onVisibleAreaChanged` at 362c651 | `widest` is updated only once the size is known | 18f82cc |
| The first area can be the strips-up one (a screen opened on a paused video), losing the title for the first strips cycle | Verifier reasoning; on the DHU the first full-screen area is the idle one (Walked) | covered by the pinned fallback while paused (C6); while playing, the next hide sets the widest | 18f82cc |
