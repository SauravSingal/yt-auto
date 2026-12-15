# Offline Download Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: `.specs/features/offline-download/design.md`
**Status**: Approved
**Approved**: 2026-12-15 - user: "sim"
**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md` (prove on the car emulator); style from `app/src/test/java/dev/begati/youtubeauto/*Test.kt` (JUnit 4 on pure `internal` functions).

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Pure rules (`Downloads.kt`, `Extract.kt` pickers, `Fetch.kt` ranges, `OfflinePage.kt`, share/menu rules) | unit | 1:1 to the spec ACs they decide; each listed edge case | `app/src/test/java/dev/begati/youtubeauto/*Test.kt` | `./gradlew testDebugUnitTest --rerun` |
| Android glue (service, muxer, activities, car screens, WebView hooks) | walk | Each AC it serves, on the emulator and the DHU, recorded in Handoff | - | - |
| Build config, license, README | none | build gate only | - | `./gradlew assembleDebug` |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Tasks with unit tests | `./gradlew testDebugUnitTest --rerun` |
| Build | Glue and config tasks, and the end of each phase | `./gradlew testDebugUnitTest --rerun assembleDebug` |

---

## Execution Plan

### Phase 1: Foundation

```
T1 → T2 → T3 → T4 → T5
```

### Phase 2: Downloading

```
T5 → T6 → T7 → T8 → T9 → T10
```

### Phase 3: Playing in the car

```
T10 → T11 → T12
```

### Phase 4: Getting to the downloads

```
T12 → T13 → T14 → T15 → T16
```

---

## Task Breakdown

### T1: License GPL-3.0 ✅

**What**: Replace the MIT text in `LICENSE` with the GPL-3.0 text.
**Where**: `LICENSE`
**Depends on**: None
**Reuses**: -
**Requirement**: DL-37

**Done when**:

- [x] `LICENSE` holds the GPL-3.0 text, copyright line kept
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build
**Commit**: `chore: license the project under GPL-3.0`

---

### T2: README names the license and NewPipeExtractor ✅

**What**: README section "Licença": GPL-3.0, downloads by NewPipeExtractor; a line on how to download.
**Where**: `README.md`
**Depends on**: T1
**Reuses**: -
**Requirement**: DL-38

**Done when**:

- [x] README says GPL-3.0 and cites NewPipeExtractor with its link
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build
**Commit**: `docs: README license and offline downloads`

---

### T3: NewPipeExtractor dependency ✅

**What**: JitPack repository, `com.github.teamnewpipe:NewPipeExtractor:v0.26.5`, `coreLibraryDesugaring` with `desugar_jdk_libs_nio`, `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_DATA_SYNC` in the manifest.
**Where**: `app/build.gradle.kts`
**Depends on**: T2
**Reuses**: -
**Requirement**: DL-04

**Done when**:

- [x] `./gradlew assembleDebug` builds with the library; the APK installs and opens on the emulator
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build
**Commit**: `build: add NewPipeExtractor with core library desugaring`

---

### T4: DownloadStore ✅

**What**: `Download`, `enqueue`, `next`, `ready`, `statusLabel`, `totalMb`, JSON load/save (temp file + rename).
**Where**: `app/src/main/java/dev/begati/youtubeauto/Downloads.kt`
**Depends on**: T3
**Reuses**: `org.json` (test classpath already has it); `isVideoId`
**Requirement**: DL-02, DL-05, DL-07, DL-11, DL-13, DL-15, DL-23, DL-26, DL-29, DL-32, DL-35

**Done when**:

- [x] Tests in `DownloadsTest.kt` named as in Checks C2, C5, C7, C11, C13, C23, C29, C32, C35 pass
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`

**Tests**: unit
**Gate**: quick
**Commit**: `feat(download): download list and its rules`

---

### T5: Stream picking and failure reasons ✅

**What**: `pickVideo`, `pickAudio`, `failureReason`, `HttpDownloader` for NewPipe.
**Where**: `app/src/main/java/dev/begati/youtubeauto/Extract.kt`
**Depends on**: T4
**Reuses**: -
**Requirement**: DL-04, DL-09

**Done when**:

- [x] Tests in `ExtractTest.kt` named as in Checks C4, C9 pass
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`

**Tests**: unit
**Gate**: quick
**Commit**: `feat(download): pick the 720p video and best audio streams`

---

### T6: Chunked, resumable fetch ✅

**What**: `nextRange(have, total, chunk)` and `fetch(url, file, onProgress)` in 10 MB `Range` chunks from the `.part` size.
**Where**: `app/src/main/java/dev/begati/youtubeauto/Fetch.kt`
**Depends on**: T5
**Reuses**: -
**Requirement**: DL-08, DL-10

**Done when**:

- [x] Tests in `FetchTest.kt` named as in Check C8 pass
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`

**Tests**: unit
**Gate**: quick
**Commit**: `feat(download): resumable chunked fetch`

---

### T7: Mux video and audio ✅

**What**: `mux(video, audio, out)` with `MediaExtractor` + `MediaMuxer`, written to `.mp4.part` and renamed.
**Where**: `app/src/main/java/dev/begati/youtubeauto/Mux.kt`
**Depends on**: T6
**Reuses**: -
**Requirement**: DL-04, DL-11

**Done when**:

- [x] On the emulator a muxed file plays with picture and sound (checked in T8's walk)
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build
**Commit**: `feat(download): mux video and audio into one mp4`

---

### T8: Download service ✅

**What**: Foreground `dataSync` service: one at a time, notification with title, percent and queue count, pause and resume on network, failures per video, cancel on delete, `RUNNING` back to `QUEUED` on start; manifest entry.
**Where**: `app/src/main/java/dev/begati/youtubeauto/DownloadService.kt`
**Depends on**: T7
**Reuses**: `DownloadStore`, `Extract`, `Fetch`, `Mux`
**Requirement**: DL-02, DL-03, DL-04, DL-08, DL-09, DL-10, DL-11, DL-31

**Done when**:

- [x] Walk: two videos queued download one after the other; notification shows title, % and "1 na fila"; airplane mode mid-download pauses, back online resumes from the same bytes; a live stream ends "Falhou"; `.mp4` is ≤ 720p with audio (`ffprobe`)
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build
**Commit**: `feat(download): foreground service that downloads the queue`

---

### T9: Share > "Baixar no YT Auto" ✅

**What**: `DownloadShareActivity` (label "Baixar no YT Auto", `SEND text/plain`), toast per `shareDownloadMessage(id, enqueued)`, starts the service.
**Where**: `app/src/main/java/dev/begati/youtubeauto/PhoneActivities.kt`
**Depends on**: T8
**Reuses**: `ShareActivity`, `sharedVideoId`
**Requirement**: DL-01, DL-06, DL-07

**Done when**:

- [x] Tests in `DownloadsTest.kt` named as in Checks C1, C6 pass
- [x] Walk: sharing a YouTube link shows "Baixando no YT Auto" and the notification starts
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build
**Commit**: `feat(download): share a YouTube link to download it`

---

### T10: Phone "Baixados" screen ✅

**What**: `DownloadsActivity`: total MB on top; rows with thumbnail, title, MB, state; "Apagar" and "Tentar de novo"; refresh while downloading; entry in `LoginActivity`'s menu.
**Where**: `app/src/main/java/dev/begati/youtubeauto/DownloadsActivity.kt`
**Depends on**: T9
**Reuses**: `statusLabel`, `totalMb`, `DownloadStore`
**Requirement**: DL-28, DL-29, DL-30, DL-31, DL-32, DL-35

**Done when**:

- [x] Walk: the screen opens from the menu; states change live; delete removes the file; retry requeues
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build
**Commit**: `feat(download): phone screen to see and delete downloads`

---

### T11: Local player page ✅

**What**: `assets/offline_player.html` (`#movie_player` + `<video>` + the player functions `PAGE_JS` calls, listed from `PageScripts.kt`) and `offlineResponse`/`parseRange` serving it and the file with `206`.
**Where**: `app/src/main/java/dev/begati/youtubeauto/OfflinePage.kt`
**Depends on**: T10
**Reuses**: `PAGE_JS` unchanged
**Requirement**: DL-14, DL-19, DL-21, DL-22

**Done when**:

- [x] Tests in `OfflinePageTest.kt` named as in Checks C14, C19, C22 pass
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`

**Tests**: unit
**Gate**: quick
**Commit**: `feat(download): local player page for downloaded videos`

---

### T12: Car WebView plays a download ✅

**What**: `shouldInterceptRequest` in the car's client answers with `offlineResponse`; media card meta and thumbnail from the store; a deleted playing video goes home.
**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeScreen.kt`
**Depends on**: T11
**Reuses**: `OfflineRetry`, `setMeta`, `goTo`
**Requirement**: DL-14, DL-19, DL-20, DL-21, DL-22, DL-36

**Done when**:

- [x] Walk (airplane mode): opening the offline URL plays; pause, ±10 s, drag on the bar to 80%, card and wheel keys work; the card shows the stored title and thumbnail; the end stops; deleting it from the phone goes home
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build
**Commit**: `feat(car): play downloaded videos in the car`

---

### T13: Car "Baixados" list ✅

**What**: `DownloadsScreen` (thumbnail, title, duration, tap plays, "Apagar" with confirmation, empty message) and the "Baixados" item in `HOME_MENU` after Playlists.
**Where**: `app/src/main/java/dev/begati/youtubeauto/CarScreens.kt`
**Depends on**: T12
**Reuses**: `HomeMenuScreen`, `ready()`
**Requirement**: DL-12, DL-13, DL-14, DL-18, DL-23, DL-33, DL-34

**Done when**:

- [x] Tests named as in Checks C12, C18 pass
- [x] Walk: Ir para > Baixados lists them; a tap plays; Apagar asks "Apagar <título>?" and removes it; empty list shows the hint
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build
**Commit**: `feat(car): baixados list in the go to menu`

---

### T14: Media list "Baixados" folder ✅

**What**: Folder "Baixados" in `MediaService`, items `dl:<id>` that play the download; `ThumbProvider` reads `downloads/<id>.jpg` first.
**Where**: `app/src/main/java/dev/begati/youtubeauto/MediaService.kt`
**Depends on**: T13
**Reuses**: `ready()`, `folder()`
**Requirement**: DL-15, DL-16, DL-18

**Done when**:

- [x] Tests named as in Checks C15, C16 pass
- [x] Walk: the media list shows Baixados with the same order; a pick plays it in the car
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build
**Commit**: `feat(media): baixados folder in the media list`

---

### T15: "Ver baixados" on the offline screen ✅

**What**: The car's offline screen shows "Ver baixados"; a tap on it opens `DownloadsScreen`.
**Where**: `app/src/main/java/dev/begati/youtubeauto/Offline.kt`
**Depends on**: T14
**Reuses**: `offlineView`
**Requirement**: DL-17

**Done when**:

- [x] Walk: airplane mode, the offline screen shows the button; a tap opens the list; three taps from the dashboard to a download playing
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: none
**Gate**: build
**Commit**: `feat(car): see downloads from the offline screen`

---

### T16: Car "Baixar este vídeo" ✅

**What**: Top row in the car settings while a video is open (`downloadRowShown(url)`), queues it and shows the car toast.
**Where**: `app/src/main/java/dev/begati/youtubeauto/Settings.kt`
**Depends on**: T15
**Reuses**: `videoIdFromUrl`, `enqueue`, `shareDownloadMessage`
**Requirement**: DL-24, DL-25, DL-26, DL-27

**Done when**:

- [x] Tests named as in Checks C24, C27 pass
- [x] Walk: on a video the row shows and queues it with "Baixando no YT Auto"; again shows "Esse vídeo já está nos Baixados"; on Home the row is absent
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun assembleDebug`

**Tests**: unit
**Gate**: build
**Commit**: `feat(car): download the open video from the car settings`

---

## Checks

**C1** - A shared YouTube link queues the video and the message is "Baixando no YT Auto" (DL-01, AC 1)
Proof: run unit | DownloadsTest > DL-01 a shared video link is queued with the downloading message PASSED

**C2** - The queue gives the oldest queued video next, one at a time (DL-02, AC 2)
Proof: run unit | DownloadsTest > DL-02 the queue downloads the oldest queued video first PASSED

**C3** - While downloading, the notification shows title, percent and how many are left (DL-03, AC 3)
Proof: walk - notification shade screenshot during a download with one more queued

**C4** - The video stream picked is the tallest mp4 at or under 720p, the audio the best m4a (DL-04, AC 4)
Proof: run unit | ExtractTest > DL-04 picks the tallest mp4 up to 720p and the best m4a audio PASSED

**C5** - A finished download is listed with title, channel, duration and thumbnail (DL-05, AC 5)
Proof: run unit | DownloadsTest > DL-05 a finished download keeps title channel duration PASSED

**C6** - A shared link that is not a YouTube video queues nothing, message "Link não é de um vídeo do YouTube" (DL-06, AC 6)
Proof: run unit | DownloadsTest > DL-06 a link without a video queues nothing PASSED

**C7** - A video already in the list is not queued again, message "Esse vídeo já está nos Baixados" (DL-07, AC 7)
Proof: run unit | DownloadsTest > DL-07 a video already in the list is not queued again PASSED

**C8** - The fetch resumes at the bytes already written, in 10 MB ranges (DL-08, AC 8)
Proof: run unit | FetchTest > DL-08 the next range starts at the bytes already written PASSED

**C9** - A live, private or removed video fails with its reason and the queue goes on (DL-09, AC 9)
Proof: run unit | ExtractTest > DL-09 a video that cannot be downloaded fails with its reason PASSED

**C10** - No space ends "Falhou: sem espaço", deletes the partial file and goes on (DL-10, AC 10)
Proof: walk - emulator data partition filled with `fallocate`; the entry reads "Falhou: sem espaço", no `.part` left, the next one starts

**C11** - A download not finished is never listed as ready (DL-11, AC 11)
Proof: run unit | DownloadsTest > DL-11 only finished downloads with a file are ready PASSED

**C12** - The "Ir para" menu has "Baixados" as its first item (DL-12, AC 12)
Proof: run unit | DownloadsTest > DL-12 the go to menu starts with Baixados PASSED

**C13** - The car list shows the downloads newest first (DL-13, AC 13)
Proof: run unit | DownloadsTest > DL-13 ready downloads are newest first PASSED

**C14** - Picking a download plays the local file with no network (DL-14, AC 14)
Proof: run unit | OfflinePageTest > DL-14 the offline watch page is served from the device PASSED

**C15** - The media list has the "Baixados" folder with the same videos in the same order (DL-15, AC 15)
Proof: run unit | DownloadsTest > DL-15 the media folder lists the ready downloads in order PASSED

**C16** - Picking from the media folder plays the download in the car (DL-16, AC 16)
Proof: run unit | DownloadsTest > DL-16 a media pick of a download opens its offline page PASSED

**C17** - The offline screen shows "Ver baixados", which opens the list (DL-17, AC 17)
Proof: walk - airplane mode on the DHU: screenshot with the button; a tap shows the Baixados list

**C18** - No downloads: "Nenhum vídeo baixado" with the hint (DL-18, AC 18)
Proof: run unit | DownloadsTest > DL-18 no downloads shows the empty message and hint PASSED

**C19** - A range request gets 206 with the right bytes, so seeking works (DL-19, AC 19)
Proof: run unit | OfflinePageTest > DL-19 a range request gets the asked bytes with 206 PASSED

**C20** - The media card shows the stored title, channel and thumbnail (DL-20, AC 20)
Proof: walk - airplane mode: screenshot of the card while a download plays

**C21** - At the end of a download the car stops on the last frame (DL-21, AC 21)
Proof: walk - seek to `duration-3`; after the end `location.href` is the same and `paused` is true

**C22** - The local page asks nothing from the network (DL-22, AC 22)
Proof: run unit | OfflinePageTest > DL-22 the player page has no outside resources PASSED

**C23** - Queued and failed videos are not in the car lists (DL-23, AC 23)
Proof: run unit | DownloadsTest > DL-23 queued and failed videos are not ready PASSED

**C24** - With a video open, the car settings show "Baixar este vídeo" first (DL-24, AC 24)
Proof: run unit | DownloadsTest > DL-24 the download row shows on a watch page PASSED

**C25** - "Baixar este vídeo" queues the open video with the car toast (DL-25, AC 25)
Proof: walk - DHU: the toast and the entry in the phone's Baixados

**C26** - Already downloaded from the car: "Esse vídeo já está nos Baixados" (DL-26, AC 26)
Proof: walk - DHU: the row a second time shows the toast and the list has one entry

**C27** - Off a video the row is absent (DL-27, AC 27)
Proof: run unit | DownloadsTest > DL-27 the download row is absent off a video PASSED

**C28** - The phone has a "Baixados" screen from the main menu (DL-28, AC 28)
Proof: walk - phone screenshot of the menu entry and the screen

**C29** - Phone rows show state labels "Na fila", "Baixando 42%", "Pronto", "Falhou: <motivo>" (DL-29, AC 29)
Proof: run unit | DownloadsTest > DL-29 each state has its label PASSED

**C30** - Deleting on the phone removes the file and the entry from every list (DL-30, AC 30)
Proof: walk - after Apagar: `ls` of the folder, the car list and the media folder without it

**C31** - Deleting the one downloading stops it, deletes the partial and starts the next (DL-31, AC 31)
Proof: walk - Apagar during a download: no `.part` left, the next one's notification

**C32** - "Tentar de novo" puts a failed video at the end of the queue (DL-32, AC 32)
Proof: run unit | DownloadsTest > DL-32 retry puts a failed video at the end of the queue PASSED

**C33** - Apagar in the car asks "Apagar <título>?" with "Apagar" and "Cancelar" (DL-33, AC 33)
Proof: walk - DHU screenshot of the confirmation

**C34** - Confirming in the car deletes and returns to the list without it (DL-34, AC 34)
Proof: walk - DHU screenshot of the list after confirming; `ls` without the file

**C35** - The phone screen shows the total used in MB (DL-35, AC 35)
Proof: run unit | DownloadsTest > DL-35 the total is the sum of ready files in MB PASSED

**C36** - Deleting the video playing in the car goes home (DL-36, AC 36)
Proof: walk - delete from the phone while it plays: `location.href` is the start page

**C37** - `LICENSE` is GPL-3.0 (DL-37, AC 37)
Proof: `grep -q "GNU GENERAL PUBLIC LICENSE" LICENSE && grep -q "Version 3" LICENSE`

**C38** - README says GPL-3.0 and cites NewPipeExtractor (DL-38, AC 38)
Proof: `grep -q "GPL-3.0" README.md && grep -q "NewPipeExtractor" README.md`

---

## Handoff

**Settled mid-build:** none
**Dispatched:** batch 1 (T1-T5) at 2e494cd (2026-12-15); batch 1 returned; batch 2 (T6-T12) at 446369b (2026-12-15); batch 2 returned; batch 3 (T13-T16) at 27fec56 (2026-12-15); batch 3 returned; Verifier round 1 at b265168 (2026-12-15); Verifier returned (8 findings); fix pass for findings 1,2,4-8 at b265168 (2026-12-15)
**Walked:**
- T7/T8 (emulator-5554, queue seeded in `files/downloads.json` via `run-as`, service started by opening the phone app): dQw4w9WgXcQ then jNQXAC9IVRw came down one after the other (DONE 29,939,520 and 746,914 bytes, title/author/duration stored, `<id>.jpg` saved). `ffprobe` of dQw4w9WgXcQ.mp4: h264 1280x720 213.04 s + aac 213.09 s; frame at 60 s decodes, audio mean -17 dB (T7: muxed file has picture and sound).
- C3: Big Buck Bunny (aqz-KE-bpKQ) with SkyNews live (rVqFNN8x-VU) queued after it: notification title "Big Buck Bunny 60fps 4K - Official Blender Foundation Short Film", text "17% · 1 na fila", progress 17 (`dumpsys notification`; shade screenshot /tmp/claude-1000/s/150663416112/scratchpad/c3-notification.png). The text then moved to the subtext so it shows collapsed.
- C8: airplane mode at 12:32:40 with `aqz-KE-bpKQ.video.part` at 30,000,000 bytes; it stayed 30,000,000 for 60 s, notification "Aguardando internet"; DHU (PID 140518) stayed connected. Airplane off at 12:33:42: the part grew 40,000,000, 50,000,000 ... 159,981,757 (resumed at the same byte), then DONE 170,481,706 bytes.
- C9: the live stream rVqFNN8x-VU ended FAILED "ao vivo" and the queue went on; an ended live (jfKfPfyJRdk, "This live stream recording is not available") ended FAILED "removido".
- C10: `fallocate -l 350M /data/local/tmp/fill.bin` left 59,372 KB free; kJQP7kiw5Fk (needs ~2x its 45 MB) ended FAILED "sem espaço" (`IOException: ENOSPC (free space)` from the free-space check), no `.part` left in the folder, and the next one (jNQXAC9IVRw) started and ended DONE 746,914 bytes. The ENOSPC raised mid-write (past the check) was not provoked.
- T9: Share sheet on "Uptown Funk https://youtu.be/OPf0YbXqDm0?si=x" lists "YT Auto / Baixar no YT Auto"; picking it ("Só uma vez") showed the toast "Baixando no YT Auto" (/tmp/claude-1000/s/150663416112/scratchpad/t9-toast.png) and the download notification started; OPf0YbXqDm0 ended DONE. Shared kffacxfA7G4 after JGwWNGJdvx8: notification "Justin Bieber - Baby ft. Ludacris" with subtext 25% ... 99%. JGwWNGJdvx8 ended "Falhou: recusado pelo YouTube": its stream URL answered HTTP 403 before and after new links (NewPipe 0.26.5 vs YouTube, design risk "403, PoToken").
- T10 / C28: phone app > overflow "Mais opções" > "Baixados" opens the screen (/tmp/claude-1000/s/150663416112/scratchpad/c28-screen.png): "Espaço usado: 62 MB" on top; rows newest first with thumbnail, title, "31 MB · Pronto", "0 MB · Falhou: recusado pelo YouTube" (with "Tentar de novo"), "0 MB · Falhou: ao vivo". Live: two shares showed "0 MB · Na fila" and "4 MB · Baixando 4%" updating each second (t10-live.png). "Tentar de novo" on JGwWNGJdvx8 put it RUNNING with a new addedAt (top of the list) and it ended DONE 28 MB.
- C30 (phone part): "Apagar" on kffacxfA7G4 (Pronto): `kffacxfA7G4.mp4` and `.jpg` gone from the folder, entry gone from `downloads.json` and from the screen. The car list and media folder come with T13/T14.
- C31: LXb3EKWsInQ downloading ("11 MB · Baixando 10%", airplane mode on at 10,485,680 bytes, 9bZkp7q19f0 "Na fila") > "Apagar": its `.video.part` deleted at once and the entry gone; when the network came back the service's reconnect hit the missing entry, removed the 0-byte part it reopened (~35 s, the read timeout plus the network wait) and 9bZkp7q19f0 started and ended DONE 38 MB.
- T12 (DHU, airplane mode on, `airplane_mode_on=1`, `navigator.onLine` false; the offline URL opened with `location.href=` over DevTools from the start page's error page): `https://m.youtube.com/watch?v=dQw4w9WgXcQ&yta_offline=1` played (readyState 4, `getPlayerState()` 1, duration 213.09; /tmp/claude-1000/s/150663416112/scratchpad/t12-play.png). The first try stalled at readyState 0: the WebView applies the request's Range itself by skipping the intercepted stream, so the range was skipped twice; fixed by serving the file up to the range's end (OfflinePage.kt `Served`/`Prefix`, OfflinePageTest DL-19 now skips like the WebView). Seeking works through the intercepted 206 answers: no plan B.
- C19 controls: strip pause/play 89.2 s paused (state 2) then playing; steering-wheel keys KEYCODE_MEDIA_PAUSE/PLAY 48.7 s paused, 50.2 s playing; media session (card) pause/play; card buttons on the dashboard pause 67.3 s, play 68.9 s; next on the card stays on the same URL. Double tap right half 90.6 to 100.6 s, left half back to 90.7 s. Drag (`input -d 5 swipe 200 200 500 200 1800`) 95.9 to 176 s (83%), still playing; tap on the progress bar at 80% (x 633) 40.6 to 170.6 s (t12-bar80.png).
- C20: dashboard card shows "Rick Astley - Never Gonna Give You Up ...", "Rick Astley" and the stored thumbnail (mqdefault "RICK ASTLEY / NEVER GONNA GIVE YOU UP") with no network (c20-card.png); `dumpsys media_session` metadata size 4.
- C21: `currentTime=duration-3` and play; 18 s later `location.href` unchanged, `paused` true, `ended` true, state 0, screen at 3:33 / 3:33 with the play button, no countdown (c21-end.png).
- C22: only `watch?..&yta_offline=1` and `yta_file/<id>` requests while playing; the WebView's `favicon.ico` request (seen at 3.6 s, failing) is now answered 404 on the device.
- C36: jNQXAC9IVRw playing offline (2.8 s); "Apagar" on the phone's Baixados at 12:50:00; within 2 s the car left the page for the start page (offline: "Sem conexão" overlay, c36-home.png), `jNQXAC9IVRw.mp4` gone.
- T13 / C33 / C34 (DHU, Car API 7 host): settings (or the browse strip) > "Ir para" lists Início, Inscrições, Histórico, Playlists and, one scroll down at 800x480, "Baixados" with a download icon (t13-goto2.png). It opens the list newest first: "Me at the zoo 0:19" over "Rick Astley - Never Gonna Give You Up ... 3:33", each with its stored thumbnail and an "Apagar" row action (trash icon + text; the host refuses a row action without an icon) (t13-list.png). Tapping Rick Astley's row opened `watch?v=dQw4w9WgXcQ&yta_offline=1` and it played (0:05 / 3:33, t13-play2.png). Apagar on "Me at the zoo" showed "Apagar Me at the zoo?" with "Apagar" and "Cancelar" (t13-ask.png); Cancelar went back to the list with both (t13-cancel.png); Apagar went back to the list with Rick Astley only (t13-deleted.png), and `jNQXAC9IVRw.mp4`/`.jpg` were gone from the folder. C18: with the .mp4 moved away the list shows the row "Nenhum vídeo baixado" / "No celular: Compartilhar > Baixar no YT Auto" (t13-empty.png); setNoItemsMessage was tried first and the host cut it to one line ("Nenhum vídeo baixado..."), so the empty list is a non-clickable row. Screenshots in /tmp/claude-1000/s/150663416112/scratchpad/.
- T14 / C15 / C16: the DHU does not open YT Auto's media browser (see the DHU notes), so the media list was read by a MediaBrowser client like Android Auto's: a throwaway APK `dev.walk.browse` (/tmp/claude-1000/s/150663416112/scratchpad/mb/, `am start -n dev.walk.browse/.Main --es folder <id> [--es play <mediaId>]`, logs tag WALK). Root: Histórico, Inscrições, Assistir mais tarde, Vídeos curtidos, Playlists, Baixados (browsable). "downloads": `dl:jNQXAC9IVRw | Me at the zoo | jawed | content://dev.begati.youtubeauto.thumbs/jNQXAC9IVRw` then `dl:dQw4w9WgXcQ | Rick Astley - Never Gonna Give You Up ... | Rick Astley`, both playable: the car list's order (newest first). Airplane mode with the cache thumbnail removed: `content read` of the thumbs URI gave the same md5 as `downloads/jNQXAC9IVRw.jpg` (7a5c63f0...). Pick `dl:dQw4w9WgXcQ` (playFromMediaId through the session) in airplane mode: the car opened `https://m.youtube.com/watch?v=dQw4w9WgXcQ&yta_offline=1` and played (currentTime 20.3, paused false, navigator.onLine false; t14-play.png). C18 media part: with both .mp4 moved away the folder holds one non-playable row "Nenhum vídeo baixado | No celular: Compartilhar > Baixar no YT Auto".
- T15 / C17 (airplane mode, `navigator.onLine` false): Início on the car fails and the "Sem conexão" screen shows "Ver baixados" as an outlined button under the hint (t15-off.png). Taps from the AA dashboard to a download playing: (1) YT Auto in the bar opens the car screen on "Sem conexão" (t15-tap1.png), (2) a tap on "Ver baixados" opens the Baixados list (t15-tap2.png), (3) Rick Astley's row plays `watch?v=dQw4w9WgXcQ&yta_offline=1` (7.1 s, playing; t15-playing.png): 3 taps. Ir para path from a browse page: (1) YT Auto, (2) Ir para in the browse strip, a drag to scroll (Baixados is the 5th row; 4 rows fit at 800x480), (3) Baixados, (4) Me at the zoo played (`watch?v=jNQXAC9IVRw&yta_offline=1`, 6.0 s): 4 taps and a scroll, over the goal of 3; from a video page Ir para is inside Configurações, one tap more. Media list path: not walkable on the DHU (it shows no YT Auto media entry); on a car with the media list it is YT Auto's media app (1), Baixados (2), a video (3), the folder and pick proven in T14's walk.
- T16 / C25 / C26 / C27 (DHU): on Início (`location.href` https://m.youtube.com/) Configurações starts with "Ir para", no download row (t16-home.png). On `https://m.youtube.com/watch?v=9bZkp7q19f0` (opened over DevTools) Configurações starts with "Baixar este vídeo" above "Ir para" (t16-video.png). Tapping it showed the car toast "Baixando no YT Auto" (t16-toast1.png) and the entry went RUNNING at once (progress 89 four seconds later); the second tap showed "Esse vídeo já está nos Baixados" (t16-toast2.png); the store held one 9bZkp7q19f0 entry, DONE 38,013,982 bytes, and the phone's Baixados listed "PSY - GANGNAM STYLE ... 38 MB · Pronto" once (c30-phone.png).
- C30 (car part): before, the car list and the media folder had PSY, Me at the zoo, Rick Astley in that order (c30-before.png, `dl:9bZkp7q19f0` first in the folder). Phone Baixados > Apagar on PSY: `9bZkp7q19f0.mp4`/`.jpg` gone from the folder; reopening Ir para > Baixados lists Me at the zoo and Rick Astley only (c30-after.png) and the media folder holds `dl:jNQXAC9IVRw`, `dl:dQw4w9WgXcQ`. A car list already open during the phone delete keeps the row until it is reopened (c30-stale.png).
- Fix pass: F4 (ec4a5d7): Share > "Baixar no YT Auto" on the FAILED live rVqFNN8x-VU put it back RUNNING with a new addedAt (1797351293182), then FAILED "ao vivo" again; before, the entry stayed FAILED and nothing queued.
- Fix pass: F1 (3b5e6d7): phone Baixados open with kffacxfA7G4 the only download; a device-side loop tapped its "Apagar" the moment `kffacxfA7G4.mp4.part` appeared (tap at 762,546 bytes of the ~31 MB mux, parts 27,707,521 + 3,546,706 bytes still there). Two seconds later every `kffacxfA7G4.*` file and the entry were gone, no YTAuto warning or FATAL in logcat, the app process kept its PID (17630), and a new share of the same video ran and ended DONE 31,286,304 bytes.
- Fix pass: F2 (d1074ad): not provoked with the network VALIDATED. Tried: `adb emu network delay 60000` (no effect, ping 12 ms), a global HTTP proxy `127.0.0.1:9` (the WebView obeyed it, the download's HttpURLConnection did not: OPf0YbXqDm0 and 9bZkp7q19f0 came down while VALIDATED), no `su`/`adb root` (release-keys, ro.debuggable 0), no `cmd connectivity` package firewall on API 34. Private DNS set to `nx.invalid` at 10,000,000 bytes of fJ9rUzIMcZQ: the download stayed RUNNING at 10,000,000 bytes for 60 s with the notification "Aguardando internet" (AndroidWifi lost VALIDATED, so this was the no-internet wait); Private DNS back to default: it resumed and ended DONE. The VALIDATED case rests on `FetchTest` "DL-08 a network error waits and a refusal fails". Proxy and Private DNS settings restored (deleted).
- Fix pass: F7 (ffa7395): on the car WebView over DevTools, `fetch("/yta_file/dQw4w9WgXcQ")` with `bytes=0-9` gave 206 `bytes 0-9/29939520`; `bytes=99999999-`, `bytes=500-100` and `bytes=-0` end as "Failed to fetch": Chromium applies the Range to the intercepted stream itself, so the page sees a network error whatever the status; the 416 holds at the `offlineResponse` layer (`OfflinePageTest` "DL-19 a range outside the file gets 416").
- Fix pass: F6 (314e8f1, 7797257): `OPf0YbXqDm0.mp4` and `fJ9rUzIMcZQ.mp4` (DONE) removed with `rm`; opening the phone Baixados dropped both entries from `downloads.json` and the screen, "Espaço usado: 62 MB" = 31 + 1 + 30 of the three left (/tmp/claude-1000/s/150663416112/scratchpad/f6-after.png). With 7797257, the same for `kffacxfA7G4.mp4`: entry and `kffacxfA7G4.jpg` gone.
- Fix pass: F5 (48a6c66): airplane mode, "Sem conexão" > "Ver baixados" opened the car list PSY, Justin Bieber, Me at the zoo (/tmp/claude-1000/s/150663416112/scratchpad/f5-list-before.png); "Apagar" on PSY on the phone: within 2 s the open car list showed Justin Bieber, Me at the zoo, Rick Astley (/tmp/claude-1000/s/150663416112/scratchpad/f5-list-after.png), no reopen. Network back, over DevTools `location.href = watch?v=9bZkp7q19f0&yta_offline=1` (deleted) three times: each landed on `https://m.youtube.com/` (the start page), never on YouTube's watch page; `watch?v=dQw4w9WgXcQ&yta_offline=1` (ready) still opened its offline page. A first try that answered 404 and called goHome from the request thread raced the error page (chrome-error stuck), so the stale page now answers a `location.replace` to the start page.
- Fix pass: F8 (28db900): sharing 9bZkp7q19f0, a device-side loop ran `fallocate` over all the free space the moment `9bZkp7q19f0.mp4.part` appeared (222,190 bytes written, `df` 0 free). The muxer threw `IllegalStateException: writeSampleData returned an error`, logged as `IOException: ENOSPC (mux)`; the entry ended FAILED "sem espaço" on the phone (/tmp/claude-1000/s/150663416112/scratchpad/f8-phone.png), no `.part` left. Fill file removed; the leftover entries deleted, the list back to dQw4w9WgXcQ, rVqFNN8x-VU, jNQXAC9IVRw. Airplane mode off.
- Finding 3 (user: "sim, põe Baixados primeiro no Ir para"): "Ir para" lists Baixados first, then Início, Inscrições, Histórico (/tmp/claude-1000/s/150663416112/scratchpad/h2.png). From the AA dashboard after a force-stop: (1) YT Auto in the bar opens Início with the strips shown (h1.png), (2) Ir para in the browse strip (h2.png), (3) Baixados, no scroll (h3.png), (4) Me at the zoo plays `watch?v=jNQXAC9IVRw&yta_offline=1` (6.8 s, playing; h4.png): 4 taps, no scroll. The Goal of 3 is still one tap over on this path.
