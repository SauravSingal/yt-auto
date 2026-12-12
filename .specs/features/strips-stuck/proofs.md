# strips-stuck proofs

**HEAD**: 18f82cc
**Tree**: clean
**Shell**: /bin/sh
**Result**: 7 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / STUCK-01 an area inside the stable one and smaller than the widest means the strips are up PASSED` | pass |
| C2 | `run unit / STUCK-02 the widest area means no strips even inside the stable one PASSED` | pass |
| C3 | `run unit / STUCK-03 a new surface takes its first area as the widest and only a wider one replaces it PASSED` | pass |
| C4 | `run unit / TWS-05 an area past the stable one, no area or a split view mean no strips PASSED` | pass |
| C6 | `run unit / STUCK-05 pinned strips count on a car whose areas never said strips, not on one whose areas work PA` | pass |
| C5 | `walk - DHU 800x400: toque no vídeo, screenshot com barras e título; ~12 s depois screenshot sem os dois; pausa` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run unit` - exit 0

```

TitleWithStripsTest > STUCK-03 a new surface takes its first area as the widest and only a wider one replaces it PASSED

TitleWithStripsTest > STUCK-01 an area inside the stable one and smaller than the widest means the strips are up PASSED

TitleWithStripsTest > TWS-05 a visible area inside the stable one means the car strips are up PASSED

TitleWithStripsTest > TWS-05 an area past the stable one, no area or a split view mean no strips PASSED

TitleWithStripsTest > STUCK-02 the widest area means no strips even inside the stable one PASSED

TitleWithStripsTest > STUCK-05 pinned strips count on a car whose areas never said strips, not on one whose areas work PASSED

BUILD SUCCESSFUL in 1s
24 actionable tasks: 1 executed, 23 up-to-date
```
