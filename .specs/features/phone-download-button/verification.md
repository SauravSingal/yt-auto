# Phone Download Button verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 37140e8
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | walk: `walk/c1-home.png`, `c1-channel.png`, `c1-playlist.png`, `c1-search-c6-live.png` | yes - re-probed over CDP at HEAD: 20/20 search, 30/30 `@MrBeast/videos`, 20/20 playlist cards carry `.yta-dl` before the ⋮ |
| C2 | walk: `walk/c2-added.png` | yes |
| C3 | `PhoneDownloadButtonTest` `PDB-03 queued running and done videos show the check` | yes - exact set over all four states, FAILED left out, empty list |
| C4 | `PhoneDownloadButtonTest` `PDB-04 a video already in Downloads is not queued again` | yes - `Submit.Already` for QUEUED, RUNNING and DONE, and the Portuguese `dl_already` text; the toast wiring is glue, walked in `walk/c4-already.png` |
| C5 | walk: `walk/c2-added.png`, `walk/c5-tap.png` | yes - the walk tapped Home and playlist only; re-probed on search and channel with a real touch over CDP (bridge stubbed): `download` called, no `cast`, URL unchanged; no button sits inside an `a[href]` on any of the four pages |
| C6 | walk: `walk/c6-live.png`, `walk/c1-home.png` | yes - duration regex checked on "AO VIVO", "Em breve", "8 lições", "ESTAÇÃO" (false) and "0:59", "12:10", "1:02:03" (true) |
| C7 | `PhoneDownloadButtonTest` `PDB-07 a failed video shows the button and queues again` | yes - asserts the id is the failed row, not the last row, and the retried row is QUEUED with the new time |
| C8 | walk: `walk/c8-downloads.png`, `walk/c8-back.png` | yes |
| C9 | `PhoneDownloadButtonTest` `PDB-09 the added label exists in every language` | yes - exact Portuguese text, non-empty in every `values*` with strings.xml (11); translations read as real ones |
| C10 | walk: `walk/c10-bar.png`, `walk/c10-long-press.png` | yes - item added before the gear with the same order 0, so it sits at the start side (mirrored in RTL by the bar) |
| C11 | walk: `walk/c11-downloads.png` | yes |
| C12 | walk: `walk/c10-bar.png` | yes - no other menu item is left |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| On Home and playlists (absolute ⋮) the title's end padding grows by 48 px every time a card's button is created again, so the title gets squeezed further each time | `PageScripts.kt:293` adds 48 px to the title's current computed padding on every creation, and `PageScripts.kt:294` removes the button without taking the padding back. CDP probe on Home at 37140e8: the card's duration badge set to "AO VIVO" and back (as when a premiere goes live, or YouTube reuses the card for a non-timed item and then a video) three times: title `paddingRight` 48 -> 96 -> 144 -> 192 px. The same happens whenever YouTube re-renders the metadata and drops the foreign button (removing the buttons gave 96 px) | add the padding once per title (for example, mark the title with a data attribute and set a fixed `padding-right: <original>+48px`, or take it back when the button is removed) | b7db326 - the title is marked and widened once; walk round 2 (badge to "AO VIVO" and back x3: padding stays 48px) |
