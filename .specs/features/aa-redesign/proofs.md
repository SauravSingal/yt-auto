# aa-redesign proofs

**HEAD**: 843bc9a
**Tree**: clean
**Shell**: /bin/sh
**Result**: 17 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / AaRedesignTest > REDESIGN-01 the page ends above the floating bar PASSED` | pass |
| C2 | `run unit / AaRedesignTest > REDESIGN-02 the old host keeps the whole surface PASSED` | pass |
| C3 | `run unit / AaRedesignTest > REDESIGN-03 the media card and the bar both limit the page PASSED` | pass |
| C4 | `run unit / AaRedesignTest > REDESIGN-04 a playing video leaves the strips unpinned PASSED` | pass |
| C5 | `run unit / AaRedesignTest > REDESIGN-05 a tap after the host hid the strips brings them back PASSED` | pass |
| C6 | `walk - DHU 800x480 with the redesign, feed page: wait for the strips to hide, then tap a video card. The strip` | pass (Walked) |
| C7 | `run unit / AaRedesignTest > REDESIGN-07 a tap with the strips shown acts on the page PASSED` | pass |
| C8 | `run unit / AaRedesignTest > REDESIGN-08 the old host acts on every tap PASSED` | pass |
| C9 | `run unit / AaRedesignTest > REDESIGN-09 a stopped video keeps the strips pinned PASSED` | pass |
| C10 | `run unit / AaRedesignTest > REDESIGN-10 every car list icon uses the host's default color PASSED` | pass |
| C11 | `run unit / AaRedesignTest > REDESIGN-11 the vertical bar starts the page at the visible area's left edge PASSE` | pass |
| C12 | `run unit / AaRedesignTest > REDESIGN-12 the HD media card ends the page and the strips do not move it PASSED` | pass |
| C13 | `run unit / AaRedesignTest > REDESIGN-13 strips the host never hid count as shown PASSED` | pass |
| C14 | `walk - DHU m7-720p with the redesign, video playing with the card at the right: wait for the strips to hide, t` | pass (Walked) |
| C15 | `walk - DHU m7-720p with the redesign, YT Auto full screen: tap a card and the video opens. Screenshot: the pag` | pass (Walked) |
| C16 | `walk - DHU m8-1080p with the redesign: page out of the bar and the card, and the strips come back on a tap. Ol` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run unit` - exit 0

```

WheelHoldTest > WH-02 a quick previous tap goes back once PASSED

WheelHoldTest > WH-03 holding next seeks forward every 500 ms PASSED

WheelHoldTest > WH-09 a down-only unit skips on every down PASSED

WheelHoldTest > WH-07 a hold with no sign of life stops after 3 s PASSED

WheelHoldTest > WH-04 holding previous seeks back every 500 ms PASSED

WheelHoldTest > WH-05 releasing after a hold stops without skipping PASSED

BUILD SUCCESSFUL in 2s
24 actionable tasks: 1 executed, 23 up-to-date
```
