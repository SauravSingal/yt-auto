# Watch Later Shortcut verification

**Verdict**: PASS
**Proofs**: `proofs.md` at e2a57c6
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `DownloadsTest` `DL-12 the go to menu starts with Baixados` | yes - the whole list of six Portuguese titles, in order, on `GO_TO_MENU`, which `HomeMenuScreen` renders in order with no filter |
| C2 | `UiPolishTest` `NAV-03 home menu lists its pages with icons` | yes - URL, title id and `ic_schedule` asserted together, in order; that the drawable is a clock is seen in `walk/c3-menu.png` |
| C3 | walk - `walk/c3-menu.png`, `walk/c3-page-signed-out.png`, Walked line | yes - the pictures show the row, then the page with the menu closed; the exact URL rests on the `location.href` in the Walked line, and the picture's "A playlist não existe." fits it. Walked signed out only; the account's own list was not seen, as the Walked line says |

## Findings

None - probed at HEAD with a throwaway test (deleted, all passed): one WL row, at index 4, six distinct URLs and icons; the WL page is not taken for a video (`playlistRowShown`, `downloadRowShown` false); all 11 `strings.xml` have a non-blank `watch_later` different from `playlists`. By reading: both ways into the menu (side strip, settings row) pass a callback that loads the URL and closes the menu; `HOME_PAGE` is a separate list, so the start page options did not change (out of scope); both READMEs match the order; the ui-polish C11 proof follows the renamed test.
