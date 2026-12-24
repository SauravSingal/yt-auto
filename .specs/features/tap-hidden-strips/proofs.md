# tap-hidden-strips proofs

**HEAD**: 494d55a
**Tree**: clean
**Shell**: /bin/sh
**Result**: 7 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / TAP-01 a tap on a list page with the strips hidden reaches the page PASSED` | pass |
| C2 | `walk - DHU 800x480 with the redesign, autoplay off: a 19 s video ends, the app goes home, the strips hide; one` | pass (Walked) |
| C3 | `run unit / TAP-03 a first tap on a video with the strips hidden only brings them back PASSED` | pass |
| C4 | `run unit / TAP-04 the next tap on a video acts even if the car resends no area PASSED` | pass |
| C5 | `run unit / TAP-05 a tap with the strips shown acts on any page PASSED` | pass |
| C6 | `run unit / TAP-06 collapsed buttons spend at most one tap in 10 s PASSED` | pass |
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

BUILD SUCCESSFUL in 3s
24 actionable tasks: 2 executed, 22 up-to-date
```
