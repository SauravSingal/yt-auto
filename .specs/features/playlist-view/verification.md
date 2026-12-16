# Playlist View verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at c21930b
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `PlaylistTest` `PLV-01 a video inside a list shows the playlist row` | yes - three watch URLs (list after v, with index, list before v) assert `true` |
| C2 | `PlaylistTest` `PLV-02 a page outside a list hides the playlist row` | yes - plain video, `playlist?list=` (not a video), home, empty `list=` all assert `false` |
| C3 | `PlaylistTest` `PLV-03 the videos keep the list order with title and channel` | yes - full `assertEquals` on three videos in order with title and channel, plus titles in `runs` |
| C4 | `PlaylistTest` `PLV-04 the list is titled with the playlist title or the fallback` | yes - exact "Mix - ..." title, missing title and blank title give the fallback |
| C5 | `PlaylistTest` `PLV-05 the selected video is marked as playing` | yes for the rule as coded (playing = `selected`); item 2 selected moves the mark. See finding 1: no case where the playing video lacks `selected` |
| C6 | `PlaylistTest` `PLV-06 picking another video opens it in the same list` | yes - exact `watch?v=TyHvyGVs42U&list=RDkJQP7kiw5Fk` (one case) |
| C7 | `PlaylistTest` `PLV-07 picking the playing video only closes` | yes - `assertNull` when the id equals `playingId` (one case; `playingId` null not covered, see finding 1) |
| C8 | `PlaylistTest` `PLV-08 mixes watch later and liked parse like a playlist` | yes - RD, WL, LL and PL ids each assert list id and videos |
| C9 | `PlaylistTest` `PLV-09 a page without the list gives no videos` | yes - null, "null", empty, broken JSON, no contents, no playlistId all assert null |
| C10 | `PlaylistTest` `PLV-10 over the limit the list starts at the playing video` | yes - size == limit gives the whole list (boundary), over the limit starts at the playing index, no playing starts at 0 |
| C11 | walk - DHU Settings on the mix and on a plain video (Handoff C11) | yes - `SettingsScreen` adds the row only when `playlistRowShown(pageUrl)`, between the download row and "Go to"; `pageUrl` follows SPA moves via `doUpdateVisitedHistory` |
| C12 | walk - DHU list on the mix (Handoff C12) | yes - `PlaylistScreen` titles with `playlistTitle`, rows title + channel, "Playing now" on `panel.playing`, rows from `playlistWindow`; `JS_PLAYLIST` returns the live `ytm-playlist-engagement-panel` data |
| C13 | walk - DHU list after the mix moved on (Handoff C13) | yes - `openPlaylist` evaluates `JS_PLAYLIST` at the tap, not at Settings' opening, so the panel read is the current one |
| C14 | walk - DHU taps with the URL over CDP (Handoff C14) | yes - a URL goes through `goTo` (load + `popToRoot`), null only `popToRoot`; no reload on the playing row |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| The playing video is only the panel's `selected` item; when the panel marks none, "Tocando agora" is missing, the window starts at the list's top instead of the current video, and tapping the current video reloads it (PLV-05, PLV-07, PLV-10) while every test stays green | `Playlist.kt` `parsePlaylistPanel` sets `playing` only from `selected`; probe: a panel without `selected` gives `playing` null, and `playlistPick("aaaaaaaaaaa", null, "PL1")` returns `watch?v=aaaaaaaaaaa&list=PL1` (a reload). The app already knows the playing id from `videoIdFromUrl(pageUrl)`, but nothing uses it. No test or walk covers a panel without `selected` (e.g. a long Watch later whose loaded panel window does not mark the current item) | fall back to the page URL's `v=` when no item is `selected` (or always use it), and add a PLV-05/PLV-07 case with no `selected` | f15e0b7 - C5 (`PLV-05 the selected video is marked as playing` now asserts the page-video fallback, the only-close pick on it, and that the panel's mark wins) |

Probed at HEAD with a throwaway JUnit class (deleted): `list=` only in a fragment (`#list=` hidden; `#t=1&list=` shown, harmless), `playlist=` and `&amp;list=` hidden, 1-char and `%20` list ids hidden, invalid `v=` hidden, `shorts/<id>?list=` and `youtu.be/<id>?list=` shown (the panel is absent there, so the error row shows), title as a `runs` object parsed, title JSON null gives the fallback, invalid video ids skipped and an all-invalid panel gives null, two `selected` keep the last, limit 0 gives an empty window (no error row; the host's limit is never 0), limit 1 gives only the playing video, a playing id not in the list starts at 0, 5000 items with the playing one near the end give the tail.
