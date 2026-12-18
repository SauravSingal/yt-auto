# playlist-button proofs

**HEAD**: df27819
**Tree**: clean
**Shell**: /bin/sh
**Result**: 8 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / PLB-01 a video in a list gets the playlist button before settings PASSED` | pass |
| C2 | `run unit / PLB-02 no playlist button outside a list PASSED` | pass |
| C3 | `walk - DHU: mix open, tap the playlist button in the side strip; the list opens titled "Mix - ..." with "Tocan` | pass (Walked) |
| C4 | `run unit / PLB-04 entering or leaving a list rebuilds the side strip PASSED` | pass |
| C5 | `run unit / PLV-01 a video inside a list shows the playlist row PASSED` | pass |
| C6 | `run unit / PLB-06 the list starts at the playing video even when it fits PASSED` | pass |
| C7 | `run unit / PLB-07 an unknown playing video starts the list at the top PASSED` | pass |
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
