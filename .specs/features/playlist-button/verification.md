# Playlist Button verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at df27819
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `PlaylistButtonTest` `PLB-01 a video in a list gets the playlist button before settings` | yes - exact lists with and without next; order (playlist before settings) is asserted |
| C2 | `PlaylistButtonTest` `PLB-02 no playlist button outside a list` | partly - asserts `mapStrip` with `inList = false` handed in; the URL-to-`inList` rule (`playlistRowShown`) is proven by `PLV-02`, not by this test, and `mapStrip(onWatch = false, inList = true)` is never tried |
| C3 | walk - `walk/c3-c6-list-at-playing.png` | yes - list titled "Mix de Luis Fonsi - ..." with "Tocando agora" on the first row, opened from the strip button (`walk/c1-strip-in-mix.png` shows 4 buttons) |
| C4 | `PlaylistButtonTest` `PLB-04 entering or leaving a list rebuilds the side strip` | yes - both directions plus off-video and the no-change cases; the call site (`doUpdateVisitedHistory`) is covered by the walk |
| C5 | `PlaylistTest` `PLV-01 a video inside a list shows the playlist row` | yes - `SettingsScreen` still gates the row on `playlistRowShown(pageUrl)` (CarScreens.kt:42), unchanged |
| C6 | `PlaylistButtonTest` `PLB-06 the list starts at the playing video even when it fits` | yes - fits (limit 50), cut at limit 3, last item, first item |
| C7 | `PlaylistButtonTest` `PLB-07 an unknown playing video starts the list at the top` | yes - null, absent id, and absent id cut at the limit |

Probed at HEAD (throwaway test, deleted): `list=WL`, `list=LL`, `list=RD...&index=7&pp=...`, `/shorts/<id>?list=PL...` show the button; `list=a`, `list=PL%20x`, `&playlist=PL...`, `#list=...`, `/playlist?list=...` do not; an `index=` change inside the same mix does not rebuild the strip (correct). Strip size never exceeds 4 (previous, next, playlist, settings); the collapsed path in `onGetTemplate` records `stripList` and `expand()` rebuilds the full strip.

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| A list with the same video twice opens at its first copy, not at the one playing, now that PLB-06 applies at every size | `Playlist.kt:44` `indexOfFirst { it.id == playing }`; probe `playlistWindow([A,B,C,A,B], playing = A, 50)` gives `[A,B,C,A,B]` while the second A plays; both A rows get "Tocando agora" (CarScreens.kt:111). Before, a list within the limit showed whole anyway | carry the panel's selected index (not only its id) from `parsePlaylistPanel` and window from it; add a PLB-06 case with a duplicate | 1bc392f |
| C2's test does not hold the URL rule it names | `PlaylistButtonTest.kt:21` passes `inList = false` directly; a wrong `stripList` derivation in YoutubeScreen.kt:566/605 would leave it green | assert `mapStrip(true, true, playlistRowShown(video))` and the non-video URL, or name `PLV-02` in C2's proof | 1bc392f |
| Comment for Go to now sits above the playlist action | `YoutubeScreen.kt:480` "Go to (Início, ...) while browsing" precedes `"playlist" ->` instead of `"goto" ->` | move the line above `"goto"` | 1bc392f |
