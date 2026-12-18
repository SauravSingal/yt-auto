# Phone Download Design

Shaped with impeccable (`shape`, Operate mode, platform android) on 2026-12-18. Visual authority: the incumbent
phone world (no DESIGN.md): framework views on `Theme.DeviceDefault`, always dark, the accent of the system theme on
category headers and switches, Roboto, rows of `android.preference` and the Downloads rows (thumbnail 128x72 dp, title
16 sp in 2 lines, "39 MB · Pronto", borderless text buttons). This is an extension of that world, not a redesign: no
AppCompat, no Material Components library, no new colours or type.

## Brief

1. **Job and audience.** At home or parked, on Wi-Fi, the user fills the car's offline list before a trip. Operate:
   find a video, queue it, check it is coming. Success is the row in Downloads, not the search.
2. **Selected direction.** The Downloads screen becomes "find and keep": a fixed search field on top (user: "Campo
   fixo no topo (Recommended)"); while it holds a query, results take the list's place; clearing it brings the list
   back. A link skips the search. One screen, no new activity, no new navigation.
3. **Focal moment.** The tap on "Baixar": the button turns into the video's live state in the same spot ("Na fila",
   "Baixando 40%", "Pronto"), so the user sees the queue react without leaving the results and can queue several.
4. **Anti-goals.** No YouTube clone (no feed, no recommendations, no player on the phone). No search-as-you-type
   (network and quota per keystroke). No dialogs or toasts for routine feedback.

## Architecture Overview

```
DownloadsActivity
 ├─ SearchView (inline, not iconified)  ── submit ──> sharedVideoId(text)?
 │                                           ├─ id    -> enqueue + startDownloads (same path as DownloadShareActivity)
 │                                           └─ null  -> searchVideos(query) on a worker thread (NewPipe)
 ├─ header TextView   ("Espaço usado: …" | "Buscando…" | error | "Nenhum vídeo encontrado")
 └─ ListView          rows: Download (list mode) | SearchResult (results mode)

DownloadService.online()/chunk loop ── wifiOnly(prefs) && !onWifi() ──> wait for Wi-Fi (same wait as for internet)
SettingsActivity  PHONE_GROUPS += group_downloads -> ["wifiOnly"]   (not in CAR_SETTINGS)
```

## Code Reuse Analysis

### Existing Components to Leverage

| Component | Location | Use |
| --------- | -------- | --- |
| `sharedVideoId` | PhoneActivities/Feed | Link detection, same rule as Share (PD-02) |
| `enqueue`, `startDownloads`, `updateDownloads` | Downloads.kt, DownloadService.kt | Queueing from a result or a link (PD-02, PD-06) |
| `statusLabel`, `dl_queued`/`dl_running`/`dl_done` | Downloads.kt, strings | The state that replaces "Baixar" (PD-06, PD-07) |
| `dl_already` | strings | Duplicate link (PD-03) |
| Row builder + thumbnail cache | DownloadsActivity.row | Result rows share the 128x72 thumbnail, text column and borderless button |
| `NewPipe` downloader (`HttpDownloader`) | Extract.kt | Search through `ServiceList.YouTube.getSearchExtractor(query, [VIDEOS], "")` |
| `online()` / `waitForInternet()` | DownloadService.kt | The Wi-Fi wait reuses the same blocking wait with a different predicate |
| `Flag`, `FLAGS`, `PHONE_GROUPS`, `SETTING_ICONS` | Settings.kt | The switch, its group and icon |
| `ic_search`, `ic_download` | res/drawable | Field icon (SearchView's own), group icon |

### Integration Points

| System | Integration Method |
| ------ | ------------------ |
| DownloadService | Before each chunk and before starting a queued item: `downloadAllowed(wifiOnly, transport)` |
| Settings | A pref listener in the service wakes the wait when the switch turns off (PD-17) |

## Components

### Search field (DownloadsActivity)
- **Widget**: framework `android.widget.SearchView`, `isIconifiedByDefault = false`, query hint "Buscar ou colar link",
  `imeOptions = actionSearch`, full width above the header, 16 dp side margins. It brings the native clear (x) button,
  the IME search key and paste, with no custom code.
- **Submit only** (`onQueryTextSubmit`): link → queue, clear the field, back to the list with the new row on top; text →
  search. The keyboard hides on submit.
- **Clear** (`onQueryTextChange("")`): back to the list (PD-10). System Back with results shown clears the field first;
  a second Back leaves the screen.

### Header line (existing `total` TextView)
- List mode: "Espaço usado: N MB" (unchanged).
- Results mode: "Buscando…" with a small indeterminate `ProgressBar` while the request runs; then hidden on success;
  "Não foi possível buscar. Tente de novo." on failure (PD-08); "Nenhum vídeo encontrado" on an empty page (PD-09).

### Result row
- Same geometry as a download row: thumbnail 128x72 dp (loaded off the main thread, cached by id), title 16 sp max 2
  lines, second line "Canal · 4:12", then one borderless text button "Baixar" (user: "Texto \"Baixar\" (Recommended)").
- Already in Downloads (PD-07) or just tapped (PD-06): the button's place shows the state text from `statusLabel`, in
  the secondary text colour; the 1 s refresh that the list already runs updates it.
- Touch target: the button keeps the framework borderless button's 48 dp height.

### Downloads group (SettingsActivity)
- `PreferenceCategory` "Downloads" after "No carro", before the tip (user: "Depois de No carro (Recommended)").
- `SwitchPreference` "Baixar só no Wi-Fi", summary "Os downloads esperam uma rede Wi-Fi", default off, icon
  `ic_download`.

### Wi-Fi rule (pure, tested)
- `downloadAllowed(wifiOnly: Boolean, wifi: Boolean) = !wifiOnly || wifi`, where `wifi` = default network has
  `TRANSPORT_WIFI` or `TRANSPORT_ETHERNET` and `NET_CAPABILITY_VALIDATED`.
- Waiting shows the notification "Aguardando Wi-Fi" and the row status "Aguardando Wi-Fi" (the row says why it is not
  moving; added as PD-19).

## Data Models

```kotlin
internal data class SearchResult(val id: String, val title: String, val channel: String, val seconds: Long, val thumb: String?)
// From StreamInfoItem: id from url, name, uploaderName, duration, thumbnails' best <= 320 px; LIVE_STREAM / duration < 0 dropped (PD-05).
```

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| No network / NewPipe throws on search | Header shows the error, field keeps the text | Press search again |
| Captcha (`ReCaptchaException`) | Same message | Same |
| Thumbnail fails | Row without image, keeps its size | None |
| Wi-Fi only, on mobile data | Queue waits, notification + row say "Aguardando Wi-Fi" | Starts by itself on Wi-Fi |

## Risks & Concerns

- NewPipe search is one more YouTube-facing call that can break with YouTube changes; the same library already carries
  the downloads, so a break shows in both and is fixed by a library bump.
- A 10 MB chunk finishes on mobile data after Wi-Fi drops (logged default in the spec).

## Tech Decisions

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Field widget | Framework `SearchView` inline | Clear button, IME search and hint for free; matches the framework-only world |
| Results surface | Same ListView, swapped adapter content | No new activity, Back stays simple, rows share code |
| Search trigger | Submit only | Network per keystroke is waste and risks YouTube throttling |
| Wi-Fi test | Transport of the default network | The spec asks for Wi-Fi, not "unmetered" |
