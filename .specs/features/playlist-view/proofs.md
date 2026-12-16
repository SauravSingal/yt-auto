# playlist-view proofs

**HEAD**: c21930b
**Tree**: clean
**Shell**: /bin/sh
**Result**: 15 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / PlaylistTest > PLV-01 a video inside a list shows the playlist row PASSED` | pass |
| C2 | `run unit / PlaylistTest > PLV-02 a page outside a list hides the playlist row PASSED` | pass |
| C3 | `run unit / PlaylistTest > PLV-03 the videos keep the list order with title and channel PASSED` | pass |
| C4 | `run unit / PlaylistTest > PLV-04 the list is titled with the playlist title or the fallback PASSED` | pass |
| C5 | `run unit / PlaylistTest > PLV-05 the selected video is marked as playing PASSED` | pass |
| C6 | `run unit / PlaylistTest > PLV-06 picking another video opens it in the same list PASSED` | pass |
| C7 | `run unit / PlaylistTest > PLV-07 picking the playing video only closes PASSED` | pass |
| C8 | `run unit / PlaylistTest > PLV-08 mixes watch later and liked parse like a playlist PASSED` | pass |
| C9 | `run unit / PlaylistTest > PLV-09 a page without the list gives no videos PASSED` | pass |
| C10 | `run unit / PlaylistTest > PLV-10 over the limit the list starts at the playing video PASSED` | pass |
| C11 | `walk - DHU settings screenshots on watch?v=kJQP7kiw5Fk&list=RDkJQP7kiw5Fk and on a plain video` | pass (Walked) |
| C12 | `walk - DHU screenshot of the list on the mix` | pass (Walked) |
| C13 | `walk - DHU screenshot of the list after the first item ended` | pass (Walked) |
| C14 | `walk - DHU screenshots and the page URL over CDP before and after each tap` | pass (Walked) |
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
