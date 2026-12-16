# Playlist View Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: inline (below); no design.md - one data source, one screen, the patterns of `DownloadsScreen` and `SettingsScreen`.
**Status**: Approved
**Approved**: 2026-12-16 - user: "aprovado, pode seguir"
**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

### Design notes

- Source: `document.querySelector('ytm-playlist-engagement-panel').data`, YouTube's live `playlistPanelRenderer` (measured on the DHU, 2026-12-16): `playlistId`, `title`, `contents[].playlistPanelVideoRenderer` with `videoId`, `title`, `shortBylineText`, `selected`. It follows the list as it moves on (mix: item 2 selected after item 1 ended, 26 items). `ytInitialData` does not: it keeps the first page's data after YouTube moves on in place.
- `JS_PLAYLIST` (PageScripts.kt) returns that object as a JSON string, or null; `parsePlaylistPanel` (Playlist.kt) turns it into title, list id and videos. All rules sit in Playlist.kt as pure functions; the screen and the wiring only call them.
- The row reads the page at the tap (PLV-11): `SettingsScreen` gets an `onPlaylist` callback that evaluates `JS_PLAYLIST` in the car's WebView and pushes `PlaylistScreen` with the answer.
- The car's list limit comes from `ConstraintManager.getContentLimit(CONTENT_LIMIT_TYPE_LIST)`.
- A pick goes through `YoutubeScreen.goTo` (loads the page and pops to the video screen); the video playing now only pops.

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md` (prove on the car emulator); style from `app/src/test/java/dev/begati/youtubeauto/*Test.kt` (JUnit 4 on pure `internal` functions, test names carrying the requirement ID).

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Pure rules (`Playlist.kt`) | unit | 1:1 to the ACs they decide; each listed edge case | `app/src/test/java/dev/begati/youtubeauto/PlaylistTest.kt` | `./gradlew testDebugUnitTest --rerun` |
| Page script (`JS_PLAYLIST`), car screen, settings row, wiring | walk | Each AC it serves on the DHU, recorded in Handoff | - | - |
| Strings | none | build gate only | `app/src/main/res/values*/strings.xml` | `./gradlew assembleDebug` |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Tasks with unit tests | `./gradlew testDebugUnitTest --rerun` |
| Build | Glue, strings, and the end of the phase | `./gradlew testDebugUnitTest --rerun assembleDebug` |

---

## Execution Plan

### Phase 1: Playlist view

```
T1 → T2 → T3 → T4
```

---

## Task Breakdown

### T1: Playlist rules

**What**: Pure functions in a new `Playlist.kt`: `playlistRowShown(url)`, `parsePlaylistPanel(json)` (title, list id, videos with title, channel and the selected one), `playlistTitle(panel, fallback)`, `playlistWindow(videos, current, limit)`, and `playlistPick(videoId, playingId, listId)` (the watch URL, or null to only close).
**Where**: `app/src/main/java/dev/begati/youtubeauto/Playlist.kt` (new), with `app/src/test/java/dev/begati/youtubeauto/PlaylistTest.kt`
**Depends on**: None
**Reuses**: `videoIdFromUrl`, `PLAYLIST_ID` (Feed.kt), `watchUrl`'s URL shape
**Requirement**: PLV-01, PLV-02, PLV-03, PLV-04, PLV-05, PLV-06, PLV-07, PLV-08, PLV-09, PLV-10

**Done when**:

- [x] One test per check C1-C10 in `PlaylistTest.kt`, named with its requirement ID
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`
- [x] Test count: all earlier tests plus the new ones pass (no silent deletions)

**Tests**: unit
**Gate**: quick

---

### T2: Strings

**What**: `playlist_videos` ("Vídeos da playlist"), `playlist_playing` ("Tocando agora"), `playlist_error` ("Não foi possível carregar a playlist") and `playlist_error_hint` ("Tente de novo em alguns segundos"), in English, Portuguese and the 9 other languages the app ships.
**Where**: `app/src/main/res/values*/strings.xml`
**Depends on**: T1
**Reuses**: existing string files

**Done when**:

- [x] The four strings exist in every `values*/strings.xml` that has `go_to`
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build

---

### T3: Playlist screen and settings row

**What**: `PlaylistScreen` (a `ListTemplate` of the window of videos, title and channel per row, "Tocando agora" on the playing one, the error row when the page gave none) and the "Vídeos da playlist" row in `SettingsScreen`, right after "Baixar este vídeo", shown by `playlistRowShown`.
**Where**: `app/src/main/java/dev/begati/youtubeauto/CarScreens.kt`
**Depends on**: T2
**Reuses**: `DownloadsScreen` (list and empty row), `SettingsScreen` rows

**Done when**:

- [x] The screen calls only the T1 rules for what it shows
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build

---

### T4: Page script and wiring

**What**: `JS_PLAYLIST` in PageScripts.kt and the `onPlaylist` hook in `YoutubeScreen`: at the row's tap it reads the page, takes the car's list limit, and pushes `PlaylistScreen`; a pick goes through `goTo` or only pops.
**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeScreen.kt` (and the `JS_PLAYLIST` constant in `PageScripts.kt`)
**Depends on**: T3
**Reuses**: `goTo`, `SettingsScreen` callbacks, `ConstraintManager`

**Done when**:

- [x] Walk on the DHU recorded in Handoff for C11-C14
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build

**Commit**: `feat(car): playlist videos in the car's settings`

---

## Checks

**C1** - A video page whose URL carries `list=` shows the playlist row (PLV-01, AC 1)
Proof: run unit | PlaylistTest > PLV-01 a video inside a list shows the playlist row PASSED

**C2** - A video without `list=`, and any page that is not a video, hides the row (PLV-02, AC 2)
Proof: run unit | PlaylistTest > PLV-02 a page outside a list hides the playlist row PASSED

**C3** - The panel's videos come out in the list's order with title and channel (PLV-03, AC 3)
Proof: run unit | PlaylistTest > PLV-03 the videos keep the list order with title and channel PASSED

**C4** - The list's title is the panel's title ("Mix - ..."), or the fallback when it has none (PLV-04, AC 4)
Proof: run unit | PlaylistTest > PLV-04 the list is titled with the playlist title or the fallback PASSED

**C5** - The selected video is the one marked as playing, and a later selection moves the mark (PLV-05, AC 5)
Proof: run unit | PlaylistTest > PLV-05 the selected video is marked as playing PASSED

**C6** - Picking another video gives `watch?v=<video>&list=<list>` (PLV-06, AC 6)
Proof: run unit | PlaylistTest > PLV-06 picking another video opens it in the same list PASSED

**C7** - Picking the video playing now gives no URL: the screens only close (PLV-07, AC 7)
Proof: run unit | PlaylistTest > PLV-07 picking the playing video only closes PASSED

**C8** - A mix (`RD...`), `WL` and `LL` parse like any playlist (PLV-08, AC 8)
Proof: run unit | PlaylistTest > PLV-08 mixes watch later and liked parse like a playlist PASSED

**C9** - No panel, an empty one or a broken answer gives no videos, for the error row (PLV-09, edge)
Proof: run unit | PlaylistTest > PLV-09 a page without the list gives no videos PASSED

**C10** - Over the car's limit the window starts at the playing video; within it, the whole list (PLV-10, edge)
Proof: run unit | PlaylistTest > PLV-10 over the limit the list starts at the playing video PASSED

**C11** - On the DHU, Configurações shows "Vídeos da playlist" after "Baixar este vídeo" on a mix, and not on a video outside a list (PLV-01, PLV-02)
Proof: walk - DHU settings screenshots on `watch?v=kJQP7kiw5Fk&list=RDkJQP7kiw5Fk` and on a plain video

**C12** - On the DHU the row opens "Mix - ..." with the mix's videos, title and channel, the playing one with "Tocando agora" (PLV-03, PLV-04, PLV-05, PLV-08)
Proof: walk - DHU screenshot of the list on the mix

**C13** - On the DHU, after the mix moved on by itself to item 2, the row marks item 2 (PLV-05, PLV-11)
Proof: walk - DHU screenshot of the list after the first item ended

**C14** - On the DHU a tap on the third video opens it in the mix on the video screen; a tap on the playing one only closes, the video keeps its time (PLV-06, PLV-07)
Proof: walk - DHU screenshots and the page URL over CDP before and after each tap

---

## Handoff

The feature's live state, written as it happens - a compaction gives no warning.

**Settled mid-build:** none
**Dispatched:** Verifier (fresh general-purpose sub-agent) at c21930b, returned (1 finding, closed in f15e0b7); no screens sub-agent (no criterion cites a capture)
**Walked:** 2026-12-16, AVD yt_android15 (Android Auto 18.3 redesign, English), DHU 800x480, build at T4. Reach: open `https://m.youtube.com/watch?v=kJQP7kiw5Fk&list=RDkJQP7kiw5Fk` in the car's WebView (CDP `location.href`, or YouTube's own mix link), tap the video to bring the strips, tap the gear (bottom right), then "Playlist videos".
  - C11: on the mix, Settings shows "Download this video", "Playlist videos", "Go to" in that order. On `watch?v=kJQP7kiw5Fk` (no list) Settings shows "Download this video", "Go to": no playlist row.
  - C12: the row opens "Mix - Luis Fonsi - Despacito ft. Daddy Yankee"; rows "Luis Fonsi - Despacito ft. Daddy Yankee / Luis Fonsi / Playing now", "Enrique Iglesias - Bailando ... / Enrique Iglesias", "Luis Fonsi, Demi Lovato - Échame La Culpa", then more of the mix.
  - C14: a tap on the playing row closes list and settings, same URL, the video went on from 0:36 to 0:40 (no reload). A tap on "Bailando" opens `watch?v=NUsoVlDFqZg&list=RDkJQP7kiw5Fk` on the video screen, playing in the mix.
  - C13: Bailando seeked to its end; YouTube moved on to `watch?v=TyHvyGVs42U&list=RDkJQP7kiw5Fk&index=3`. The list then shows Despacito unmarked and "Luis Fonsi, Demi Lovato - Échame La Culpa / Luis Fonsi / Playing now" (scrolled with `adb shell input -d 12 swipe`).
  - Note: on the redesign the strips hide by themselves after ~10 s; a tap then only brings them back, so the gear needs a second tap.

---

## Phase Execution Map

```
Phase 1:  T1 ------→ T2 ------→ T3 ------→ T4
```
