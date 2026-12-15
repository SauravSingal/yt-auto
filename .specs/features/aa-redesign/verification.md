# AA Redesign verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 6afb9fd
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `AaRedesignTest.kt` `REDESIGN-01 the page ends above the floating bar` | yes - exact rect [0,0,800,384], idle and strips-up areas |
| C2 | `AaRedesignTest.kt` `REDESIGN-02 the old host keeps the whole surface` | yes - exact rect, plus an inset between the two thresholds; `redesign()` false on the old host is held by REDESIGN-04 |
| C3 | `AaRedesignTest.kt` `REDESIGN-03 the media card and the bar both limit the page` | yes - exact rect [0,0,468,372] |
| C4 | `AaRedesignTest.kt` `REDESIGN-04 a playing video leaves the strips unpinned` | yes - `stripsPinned` false while playing; `stripsPinned` takes no host input, so the redesign cannot pin |
| C5 | `AaRedesignTest.kt` `REDESIGN-05 a tap after the host hid the strips brings them back` | yes - `stripsHidden` and `tapShowsStrips` true on 800x480, 720p and 1080p splits; the `invalidate()` call is glue, walked (C6, C16) |
| C6 | walk - DHU 800x480, redesign, tap a card with the strips hidden | yes - walked on the final build: URL stays `/`, strips back, second tap opens `/watch` |
| C7 | `AaRedesignTest.kt` `REDESIGN-07 a tap with the strips shown acts on the page` | yes |
| C8 | `AaRedesignTest.kt` `REDESIGN-08 the old host acts on every tap` | yes - `tapShowsStrips(false, *)` false on both values |
| C9 | `AaRedesignTest.kt` `REDESIGN-09 a stopped video keeps the strips pinned` | yes |
| C10 | `AaRedesignTest.kt` `REDESIGN-10 every car list icon uses the host's default color` | yes - source scan fails on any `CarIcon.Builder` line without `.setTint(CarColor.DEFAULT)`; no other file builds a `CarIcon` |
| C11 | `AaRedesignTest.kt` `REDESIGN-11 the vertical bar starts the page at the visible area's left edge` | yes - x=180 and x=96, and x=0 on 800x480 |
| C12 | `AaRedesignTest.kt` `REDESIGN-12 the HD media card ends the page and the strips do not move it` | yes on the measured case; breaks when `idle` comes from another layout (finding 1) |
| C13 | `AaRedesignTest.kt` `REDESIGN-13 strips the host never hid count as shown` | yes - 720p and 1080p full screen read as shown; `stripsOn` true |
| C14 | walk - DHU m7-720p split, tap with the strips hidden | no - the 720p walk ran on the build before T5, which replaced `stripsHidden` (finding 2) |
| C15 | walk - DHU m7-720p full screen, tap a card opens the video | no - same: walked before T5; at HEAD only the 1080p full screen was walked (finding 2) |
| C16 | walk - DHU m8-1080p with the redesign, old host 800x400 | yes - both walked on the final build |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| The page goes behind the 720p media card when the split's first area arrives with the strips up | `ScreenRules.kt:54-55` - `pageArea` returns `idle` from any earlier layout. Throwaway probe at HEAD: `pageArea(true, [96,88,784,712], [96,88,784,712], idle=[180,8,1272,712])` gives page [180,0,1280,720], over the card at x>=860, instead of ending at the card. It lasts until the strips hide (~10 s). Same on 800x480 split to full screen: a stale split `idle` keeps the page at 476 wide | use `idle` only when it shares the area's left edge (`idle[0] == area[0]`), or clear `idle` in `onStableAreaChanged` when the stable rect changes; add the probe case to REDESIGN-12 | eddbdf2 - `pageArea` uses `idle` only when it holds the area; both probe cases are in REDESIGN-12 |
| C14 and C15 hold no walk at HEAD for 1280x720 | `tasks.md` `**Walked:**` - the DHU 1280x720 items say "build before the deviation"; T5 replaced the `stripsHidden` rule those taps depend on. HEAD was walked only at 800x480, 1080p and on the old host | rewalk C14 and C15 on m7-720p at HEAD and update the `**Walked:**` line | 1b19b12 - walked on m7-720p at eddbdf2 (code unchanged since) |

Probed beyond the checks, all at HEAD with a throwaway test (removed): `redesign()` true on the 1080p full screen and split; page [144,0,1290,1080] and [270,0,1920,1080] there; `redesign()` false at exactly h/10 bottom inset and exactly w/20 left inset, and on old-host 12 px margins at 1280x720; a right inset of exactly w/4 is not a card. All match the spec. The double tap goes through `onScale`, so the swallowed first tap leaves it acting as today. On the old host every changed call (`pageBounds`, `noCardBounds`, the confirm refresh) reduces to the old `webViewBounds(w, h, area)`.
