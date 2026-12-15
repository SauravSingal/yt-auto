# regression-sweep proofs

**HEAD**: ed2a989
**Tree**: clean
**Shell**: /bin/sh
**Result**: 16 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `walk - screenshot per screen; DevTools innerWidthxinnerHeight against the host's area` | pass (Walked) |
| C2 | `walk - DevTools location.href before and after each tap, per screen` | pass (Walked) |
| C3 | `walk - adb shell input -d <car display> swipe; DevTools scrollY before and after, per screen` | pass (Walked) |
| C4 | `walk - DevTools yta-strips over time and after a tap, with currentTime still running, per screen` | pass (Walked) |
| C5 | `walk - tap the strip's pause: video.paused true; 15 s later yta-strips true; play: paused false; per screen` | pass (Walked) |
| C6 | `walk - two quick DHU taps on the right half: currentTime +10 s; left half: -10 s; per screen` | pass (Walked) |
| C7 | `walk - strips up, tap at ~75% of the bar: currentTime near 75% of the duration; per screen` | pass (Walked) |
| C8 | `walk - each strip button, DevTools location.href / currentTime after each; per screen` | pass (Walked) |
| C9 | `walk - screenshot of the settings list; aspect pick: the video's object-fit changes; Go to > Subscriptions: lo` | pass (Walked) |
| C10 | `walk - search key, type a query on the DHU keyboard (or adb shell input text), location.href /results?search_q` | pass (Walked) |
| C11 | `walk - screenshot of the card; its pause sets paused true; its 10 s forward moves currentTime +10 s; per scree` | pass (Walked) |
| C12 | `walk - seek to duration-3 with autoplay off; countdown screenshot; tap: location.href the start page; per scre` | pass (Walked) |
| C13 | `run unit / AaRedesignTest > SWEEP-04 the title follows the strips the redesign draws PASSED` | pass |
| C14 | `run unit / AaRedesignTest > SWEEP-01 back to full screen the stale split area is confirmed PASSED` | pass |
| C15 | `run unit / AaRedesignTest > SWEEP-02 the old host's wide strips column is not the redesign PASSED` | pass |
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

BUILD SUCCESSFUL in 1s
24 actionable tasks: 1 executed, 23 up-to-date
```
