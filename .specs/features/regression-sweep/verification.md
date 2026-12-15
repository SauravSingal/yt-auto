# Regression Sweep verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at ed2a989
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | walk - screenshot and `innerWidth`x`innerHeight` per screen | yes - the walk is the matrix's layer for car screens; recorded as Walked in `proofs.md`. Not walked again (no emulator access for this round) |
| C2 | walk - `location.href` before and after each tap, per screen | yes - walk, Walked in `proofs.md`; the old host's 720p tap rule is also held by C15 |
| C3 | walk - `scrollY` before and after a swipe, per screen | yes - walk, Walked in `proofs.md` |
| C4 | walk - `yta-strips` over time and after a tap, per screen | yes - walk, Walked in `proofs.md`; the title rule under it is held by C13 on the cases it names (see finding 1 for one it misses) |
| C5 | walk - strip pause/play, `paused` and `yta-strips` after 15 s, per screen | yes - walk, Walked in `proofs.md`; the 720p paused title is held by C13 |
| C6 | walk - double tap right/left, `currentTime` +-10 s, per screen | yes - walk, Walked in `proofs.md` |
| C7 | walk - tap at ~75% of the bar, `currentTime`, per screen | yes - walk, Walked in `proofs.md` |
| C8 | walk - back, home, previous, next, `location.href` / `currentTime`, per screen | yes - walk, Walked in `proofs.md` |
| C9 | walk - settings screenshot, aspect `object-fit`, Go to > Subscriptions, per screen | yes - walk, Walked in `proofs.md` |
| C10 | walk - search from the strip, `/results?search_query=`, per screen | yes - walk, Walked in `proofs.md` |
| C11 | walk - card screenshot, its pause and 10 s forward, per screen with a card | yes - walk, Walked in `proofs.md` |
| C12 | walk - `duration-3`, autoplay off, countdown, tap home, per screen | yes - walk, Walked in `proofs.md` |
| C13 | `AaRedesignTest.kt` `SWEEP-04 the title follows the strips the redesign draws` | yes - exact booleans for the 800x480 split (false), the 720p paused full screen area = stable = widest (true), plus full screens and splits at 480/720/1080; dropping `area == widest` or the `h / 20` band fails it. Only splits reached from full screen are covered (finding 1) |
| C14 | `AaRedesignTest.kt` `SWEEP-01 back to full screen the stale split area is confirmed` | yes - the pre-fix rule (`!redesign`) fails the first assert, an always-confirm rule fails the second; the `before` captured in `onVisibleAreaChanged` is glue, walked in T6 |
| C15 | `AaRedesignTest.kt` `SWEEP-02 the old host's wide strips column is not the redesign` | yes - the pre-fix rule reads [100,16,1174,684] at 1190 wide as the redesign and fails the first assert; the 1080p redesign split exercises the `w - r > w / 4` branch; REDESIGN-04 keeps the 720p and 800x480 answers |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| The T5 regression is back when the surface starts in the redesign's 800x480 split: the title and bar show for good again | Throwaway test at ed2a989: `split = [8,20,476,372]`, `widest = widerArea(null, split)`: `redesign(800,480,split)` is true and `stripsShownOnRedesign(split, split, split, 480)` returns true, because `area == widest` (added in T7 for the 720p paused full screen) matches. `widest` is reset on teardown, and REDESIGN-04 names this start ("also when the first area is the split with the media card"). C13 only tests the split with a full-screen `widest` ([8,8,792,384]) | Keep `area == widest` from holding when the area leaves no band for the strips (for example require the wide-screen case, or require a full-height area), and add the split-first case to SWEEP-04's test; walk: open the app in the 800x480 split, play, `yta-strips` false | 09ae231 (T9: the clause also needs the area to reach the bottom within h/10; SWEEP-04's test adds the split-first case; walked on the emulator: split-first 800x480 `yta-strips` false at 9 s and 19 s, 720p paused full screen still true) |
