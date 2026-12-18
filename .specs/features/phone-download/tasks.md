# Phone Download Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: `.specs/features/phone-download/design.md`
**Status**: Approved
**Approved**: 2026-12-18 - user: "aprovado, pode seguir"
**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md` (prove on the car emulator); style from `app/src/test/java/dev/begati/youtubeauto/*Test.kt` (JUnit 4 on pure `internal` functions, Portuguese strings read from `values-pt`, `I18nTest` for every language).

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Pure rules (`Settings.kt` lists, `Downloads.kt` labels and network rule, `PhoneSearch.kt`) | unit | 1:1 to the spec ACs they decide; each listed edge case | `app/src/test/java/dev/begati/youtubeauto/*Test.kt` | `./gradlew testDebugUnitTest --rerun` |
| Strings | unit | Every new key in every language; the Portuguese words of the spec | `app/src/test/java/dev/begati/youtubeauto/PhoneDownloadTest.kt` | `./gradlew testDebugUnitTest --rerun` |
| Android glue (`DownloadService`, `DownloadsActivity`) | walk | Each AC it serves, on the emulator, recorded in Handoff | - | - |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Tasks with unit tests | `./gradlew testDebugUnitTest --rerun` |
| Build | Glue tasks, and the end of each phase | `./gradlew testDebugUnitTest --rerun assembleDebug` |

---

## Execution Plan

### Phase 1: Rules and words

```
T1 → T2 → T3 → T4
```

### Phase 2: Wi-Fi only

```
T4 → T5
```

### Phase 3: Search on the phone

```
T5 → T6 → T7
```

---

## Task Breakdown

### T1: Labels in every language ✅

**What**: The new strings: group "Downloads", "Baixar só no Wi-Fi" and its summary, "Aguardando Wi-Fi", "Buscar ou colar link", "Baixar", "Buscando…", "Não foi possível buscar. Tente de novo.", "Nenhum vídeo encontrado", in the 11 languages.
**Where**: `app/src/main/res/values*/strings.xml`
**Depends on**: None
**Reuses**: `I18nTest` (same keys in every language)
**Requirement**: PD-18

**Done when**:

- [ ] Every key exists in every `values*` folder; `values-pt` carries the spec's words
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun`

**Tests**: unit
**Gate**: quick

---

### T2: Wi-Fi only setting ✅

**What**: `Flag("wifiOnly", default = false)` in `FLAGS`, a `group_downloads` entry after `group_car` in `PHONE_GROUPS`, its icon in `SETTING_ICONS`; not in `CAR_SETTINGS`.
**Where**: `app/src/main/java/dev/begati/youtubeauto/Settings.kt`
**Depends on**: T1
**Reuses**: `Flag`, `PHONE_GROUPS`, `SETTING_ICONS`
**Requirement**: PD-11, PD-12

**Done when**:

- [ ] Tests PD-11 and PD-12 pass
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun`

**Tests**: unit
**Gate**: quick

---

### T3: Network rule and waiting label ✅

**What**: `downloadAllowed(wifiOnly, onWifi)` and `statusLabel` showing "Aguardando Wi-Fi" for a queued or running download that waits for Wi-Fi.
**Where**: `app/src/main/java/dev/begati/youtubeauto/Downloads.kt`
**Depends on**: T2
**Reuses**: `statusLabel`
**Requirement**: PD-13, PD-14, PD-19

**Done when**:

- [ ] Tests PD-13, PD-14 and PD-19 pass
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun`

**Tests**: unit
**Gate**: quick

---

### T4: Search and submit rules ✅

**What**: `SearchResult`, `searchResults(items)` (from NewPipe's `StreamInfoItem`s, live and upcoming dropped), `submitAction(text, downloads)` (Queue / Already / Search), and `resultState(id, downloads)` ("Baixar" or the download's state).
**Where**: `app/src/main/java/dev/begati/youtubeauto/PhoneSearch.kt`
**Depends on**: T3
**Reuses**: `sharedVideoId`, `videoIdFromUrl`, `statusLabel`
**Requirement**: PD-02, PD-03, PD-04, PD-05, PD-06, PD-07

**Done when**:

- [ ] Tests PD-02 to PD-07 pass
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build

---

### T5: Download service waits for Wi-Fi ✅

**What**: Before each queued item and each chunk, `DownloadService` checks `downloadAllowed`; when not allowed it shows "Aguardando Wi-Fi", marks the item waiting, and blocks until a Wi-Fi network with internet is the default or the switch turns off, then resumes from the `.part` files.
**Where**: `app/src/main/java/dev/begati/youtubeauto/DownloadService.kt`
**Depends on**: T4
**Reuses**: `online()`, `waitForInternet()`, `Fetch.kt` chunks
**Requirement**: PD-14, PD-15, PD-16, PD-17

**Done when**:

- [ ] Walk on the emulator: wifi off with mobile data on, switch on, queue a video: it waits with the notification and the row "Aguardando Wi-Fi"; wifi on: it starts; wifi off mid-download: no further bytes; switch off: it continues on mobile data
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: walk (Android glue, per the matrix)
**Gate**: build

---

### T6: Search field and results on Downloads ✅

**What**: Inline `SearchView` on top of Downloads; submit runs `submitAction`; a search runs on a worker thread and swaps the list for result rows (thumbnail, title, "Canal · 4:12", "Baixar" or state); header shows "Buscando…", the error or "Nenhum vídeo encontrado"; clearing the field or Back with results brings the list back.
**Where**: `app/src/main/java/dev/begati/youtubeauto/DownloadsActivity.kt`
**Depends on**: T5
**Reuses**: `row()` geometry, the thumbnail cache, the 1 s refresh
**Requirement**: PD-01, PD-04, PD-06, PD-08, PD-09, PD-10

**Done when**:

- [ ] Walk on the emulator per the P1 Independent Test, plus airplane mode for the error and a nonsense query for no results
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: walk (Android glue, per the matrix)
**Gate**: build

---

### T7: Search through NewPipe ✅

**What**: `searchVideos(query)`: `ServiceList.YouTube.getSearchExtractor(query, listOf(VIDEOS), "")`, first page, mapped by `searchResults`.
**Where**: `app/src/main/java/dev/begati/youtubeauto/Extract.kt`
**Depends on**: T6
**Reuses**: `HttpDownloader`, the NewPipe init of the download path
**Requirement**: PD-04, PD-05

**Done when**:

- [ ] Walk: "despacito" on the emulator lists videos with title, channel and duration, no live
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: walk (network glue; the mapping is unit-tested in T4)
**Gate**: build

---

## Checks

**C1** - Downloads shows the field "Buscar ou colar link" above the list (PD-01, AC 1)
Proof: walk - emulator: phone > ⋮ > Baixados shows the field with that hint above "Espaço usado"

**C2** - A text with a YouTube video link is queued with no search (PD-02, AC 2)
Proof: run unit | PD-02 a video link is queued without a search PASSED

**C3** - A link to a video already in Downloads queues nothing and says "Esse vídeo já está nos Baixados" (PD-03, AC 3)
Proof: run unit | PD-03 a link already in Downloads is refused PASSED

**C4** - A search result carries id, title, channel, duration and thumbnail (PD-04, AC 4)
Proof: run unit | PD-04 a search result keeps title channel duration and thumbnail PASSED

**C5** - Live streams and upcoming premieres are dropped from the results (PD-05, AC 5)
Proof: run unit | PD-05 live and upcoming videos leave the results PASSED

**C6** - A result shows "Baixar" until queued, then the download's state (PD-06, AC 6)
Proof: run unit | PD-06 a queued result shows its state instead of Baixar PASSED

**C7** - A result already in Downloads shows "Na fila", "Baixando N%" or "Pronto" (PD-07, AC 7)
Proof: run unit | PD-07 a result already in Downloads shows its state PASSED

**C8** - A failed search shows "Não foi possível buscar. Tente de novo." and keeps the text (PD-08, AC 8)
Proof: walk - emulator in airplane mode: submit "despacito"; the header shows the message, the field still reads "despacito"

**C9** - An empty page shows "Nenhum vídeo encontrado" (PD-09, AC 9)
Proof: walk - emulator: submit a nonsense query with no results; the header shows "Nenhum vídeo encontrado"

**C10** - Clearing the field brings the downloads list back (PD-10, AC 10)
Proof: walk - emulator: results shown, tap the field's clear button; "Espaço usado" and the downloads are back

**C11** - The phone settings show "Baixar só no Wi-Fi", off by default, in "Downloads" after "No carro" (PD-11, AC 11)
Proof: run unit | PD-11 the Wi-Fi only switch is off in a Downloads group after the car group PASSED

**C12** - The car settings do not list "Baixar só no Wi-Fi" (PD-12, AC 12)
Proof: run unit | PD-12 the car settings leave out Wi-Fi only PASSED

**C13** - Switch off: any network with internet may download (PD-13, AC 13)
Proof: run unit | PD-13 with the switch off any network downloads PASSED

**C14** - Switch on, not on Wi-Fi: downloads are not allowed and wait (PD-14, AC 14)
Proof: walk - emulator: switch on, wifi off, data on, queue a video: the row and the notification read "Aguardando Wi-Fi" and the .part does not grow (`walk/c14-notification-waiting.png`, `walk/f8-waiting.png`)

**C15** - A waiting download starts by itself when Wi-Fi with internet comes (PD-15, AC 15)
Proof: walk - emulator: switch on, wifi off, data on, queue a video: notification "Aguardando Wi-Fi"; `svc wifi enable`: progress starts with no tap

**C16** - Wi-Fi lost mid-download: no further chunk until Wi-Fi is back, then it resumes from the saved bytes (PD-16, AC 16)
Proof: walk - emulator: during a download `svc wifi disable`; the .part sizes stop growing within one chunk; `svc wifi enable`: they grow again from the same size

**C17** - Turning the switch off while waiting starts the downloads on mobile data (PD-17, AC 17)
Proof: walk - emulator: waiting for Wi-Fi on mobile data, switch off in settings; the download starts

**C18** - Every new label exists in every language (PD-18, AC 18)
Proof: run unit | PD-18 the phone download labels exist in every language PASSED

**C19** - A download waiting for Wi-Fi reads "Aguardando Wi-Fi" in Downloads (PD-19, AC 19)
Proof: run unit | PD-19 a download waiting for Wi-Fi reads Aguardando Wi-Fi PASSED

---

## Handoff

**Settled mid-build:** T1 keeps the empty-list hint as it is: it is the car's Downloads hint (`DOWNLOADS_EMPTY`), and the phone screen now shows the search field instead. AC 3 uses the Share message already in the app, "Esse vídeo já está nos Baixados". T7 was committed before T6: the screen calls `searchVideos`, so T6 does not build without it. The walk found NewPipe throwing `NothingFoundException` for a page with no videos; T7 maps it to an empty page (PD-09).
**Dispatched:** Verifier at HEAD a61ad28 (diff 1b2b381..a61ad28), returned FAIL with 9 findings, all fixed in one commit; no screens sub-agent (no capture binds)
**Walked:** 2026-12-18, orchestrator, AVD `youtube_auto_test` (Wi-Fi "AndroidWifi" + cellular), debug build after T5 (`./gradlew installDebug`). Settings > Downloads > "Baixar só no Wi-Fi" turned on by a tap (`walk/c11-settings-wifi-only.png`). `svc wifi disable` (default network: cellular), Share > "Baixar no YT Auto" on `youtu.be/jNQXAC9IVRw`: the list held it QUEUED with waitingWifi, the notification read "Aguardando Wi-Fi" (`walk/c14-notification-waiting.png`); `svc wifi enable`: RUNNING within 6 s, DONE at 12 s, no tap (C15). `LXb3EKWsInQ` (Costa Rica 4K) at 5%: `svc wifi disable`; `video.part` stayed at 6,176,736 bytes for 18 s, row RUNNING waitingWifi; `svc wifi enable`: from 6,176,736 it grew to 44,220,080 in 16 s (resume from the saved bytes, C16). Wi-Fi off again: 44,916,400 held still; Downloads row read "45 MB · Aguardando Wi-Fi" (`walk/c19-row-waiting.png`); the switch turned off in Settings: the part grew to 94,223,120 and the audio part started on cellular within 8 s (C17). Downloads after T6/T7 (phone > ⋮ > Baixados; swipe the "Instalado pelo computador" heads-up away first): the field "Buscar ou colar link" above "Espaço usado" (`walk/c1-field.png`, C1); "despacito" + search key: "Buscando…" with the spinner (`walk/c4-searching.png`), then videos with thumbnail, title, "Luis Fonsi · 4:42" and "Baixar", no live (`walk/c4-results.png`); "Baixar" on the second turned into "Baixando 0%" in place (`walk/c6-queued.png`, C6); Back cleared the search and showed the list with that video "Pronto" on top (`walk/c10-back.png`); `https://youtu.be/jNQXAC9IVRw` (already there): toast "Esse vídeo já está nos Baixados" (`walk/c3-already.png`); "qzxqvwjk7dkkxqpz": "Nenhum vídeo encontrado" (`walk/c9-empty.png`, C9); airplane mode + "despacito": "Não foi possível buscar. Tente de novo.", the text kept (`walk/c8-failed.png`, C8); the clear (x) button: the list back (`walk/c10-cleared.png`, C10); `https://youtu.be/9bZkp7q19f0`: no search, the row on top "Baixando 0%", the field cleared (`walk/c2-link.png`, C2). Verifier fixes (round 2, same emulator): airplane mode + "despacito" fails, airplane off, search key again on the same text: results (`walk/f1-retry.png`); a failed search, then one Back: the list, still on Downloads (`walk/f7-back.png`); switch on, wifi off, `youtu.be/dQw4w9WgXcQ` and `www.youtube.com/watch?v=hY7m5jjJ9mM` typed without scheme: both queued, both rows "Aguardando Wi-Fi" (`walk/f8-waiting.png`); `svc wifi enable`: "Baixando 99%" and "Na fila", no stale label (`walk/f8-running.png`); both deleted and the switch set back off afterwards.
