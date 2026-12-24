# Tap Hidden Strips verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 1bf9a05
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `AaRedesignTest` `TAP-01 a tap on a list page with the strips hidden reaches the page` | yes - `tapActs` true off a video at 0 and 60 000 ms, `hidden` taken from real DHU areas; the call site (`tap(x, y)` after the rule) is covered by the C2 walk |
| C2 | walk - `walk/c2-home-strips-hidden.png`, `walk/c2-one-tap-opens.png` | partly - the tapped card (SLEEPOVERS CAT MEME) opened with the strips up, but opening a /watch page asks for a template by itself, so the pictures do not isolate the tap's own request (AC 2) |
| C3 | `AaRedesignTest` `TAP-03 a first tap on a video with the strips hidden only brings them back` | yes - false at 60 000 and at the exact 10 000 ms bound; the request for a template and the early return are in `onClick`, seen only in the Walked line |
| C4 | `AaRedesignTest` `TAP-04 the next tap on a video acts even if the car resends no area` | partly - true at 0 and 9 999 ms, but the elapsed time is handed in; that every spent tap is recorded is not tested, and one is not (finding 1) |
| C5 | `AaRedesignTest` `TAP-05 a tap with the strips shown acts on any page` | partly - asserts that the tap acts; "SHALL NOT ask for a new template" is not asserted (it holds by reading: `invalidate()` is inside `if (stripsHidden(...))`) |
| C6 | `AaRedesignTest` `TAP-06 collapsed buttons spend at most one tap in 10 s` | yes - added with the fix by the author, not judged by the Verifier: false at 10 000 ms, true at 9 999 ms, with the areas hidden and shown |

Probed at HEAD (throwaway test, deleted; all passed): off a video at 0, 10 000 and `Long.MAX_VALUE` ms acts; on a video 1 ms acts, 10 001 ms and one day do not; a first tap at uptime 0 is spent, as `tapSpentAt` starts at `-STRIPS_MS`; an unknown area (null) acts; a full-HD area with a hidden band and no bottom bar arms the collapse and reads as hidden at the same time (finding 1). By reading: `doUpdateVisitedHistory` expands on leaving a video, so the collapse does not swallow a list tap; drags and double taps do not go through the rule.

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| On a car that never resends its area and has no bottom bar, a playing video still swallows two taps in a row, against AC 4 and the goal of at most one per 10 s "em qualquer carro" | `YoutubeScreen.kt:1020` `if (expand()) return` spends a tap on bringing the buttons back without setting `tapSpentAt`. `collapses` arms when the area never moved and the bar is not at the bottom, and `stripsHidden` can be true on those same areas (probe: area `[12,12,1908,1068]`, stable `[12,132,1782,1068]`). Tap 1 is spent by `expand()`, tap 2 by `tapActs`, only tap 3 acts. Also, the collapse returns after 8 s (`COLLAPSE_AFTER_MS`), inside the 10 s window, so a tap 8 to 10 s after a spent one is swallowed again by `expand()`. Found by reading and a rule-level probe, not reproduced on a device | route both through one rule: record `tapSpentAt` when `expand()` takes a tap, and let a tap within `STRIPS_MS` of a spent one expand and still act; add a check for it | 494d55a - C6 |
| (minor) AC 2 and the "SHALL NOT ask for a new template" half of AC 5 have no proof that would fail without them | C2: Home to /watch flips `playToggleShown` and `stripStale`, so `doUpdateVisitedHistory` calls `invalidate()` anyway; removing the `invalidate()` in `onClick` would leave C2 green. C5 asserts only `tapActs` | walk one tap on an empty spot of Home with the strips hidden: they come back and the page stays; for AC 5 name the code guard or a walk in the check | 494d55a - Walked line, logs of both taps |
