# Offline Download verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at b265168
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `DownloadsTest` `DL-01 a shared video link is queued with the downloading message` | yes - exact list and pt message; youtu.be and shorts links covered |
| C2 | `DownloadsTest` `DL-02 the queue downloads the oldest queued video first` | yes - out-of-order addedAt, RUNNING skipped, null when empty |
| C3 | walk - notification with title, "17% · 1 na fila" (`dumpsys notification`) | yes |
| C4 | `ExtractTest` `DL-04 picks the tallest mp4 up to 720p and the best m4a audio` | yes - 1080p, VP9, AV1 and dub decoys each excluded |
| C5 | `DownloadsTest` `DL-05 a finished download keeps title channel duration` | yes - JSON round trip of the stored fields; thumbnail only by the T7/T8 walk |
| C6 | `DownloadsTest` `DL-06 a link without a video queues nothing` | yes |
| C7 | `DownloadsTest` `DL-07 a video already in the list is not queued again` | yes for AC 7 - but it also fixes the refusal for FAILED, which AC 7 does not name (see findings) |
| C8 | `FetchTest` `DL-08 the next range starts at the bytes already written` | yes for the range rule; the pause/resume walk only covers airplane mode (see findings) |
| C9 | `ExtractTest` `DL-09 a video that cannot be downloaded fails with its reason` | yes |
| C10 | walk - `fallocate`, "Falhou: sem espaço", no `.part`, next started | yes for the up-front free-space check only; ENOSPC mid-write and during mux not provoked |
| C11 | `DownloadsTest` `DL-11 only finished downloads with a file are ready` | yes - fails if RUNNING or a missing file were ready |
| C12 | `DownloadsTest` `DL-12 the go to menu ends with Baixados after Playlists` | yes |
| C13 | `DownloadsTest` `DL-13 ready downloads are newest first` | yes |
| C14 | `OfflinePageTest` `DL-14 the offline watch page is served from the device` | yes - plus T12 walk in airplane mode |
| C15 | `DownloadsTest` `DL-15 the media folder lists the ready downloads in order` | yes |
| C16 | `DownloadsTest` `DL-16 a media pick of a download opens its offline page` | yes |
| C17 | walk - "Ver baixados" on "Sem conexão", tap opens the list | yes |
| C18 | `DownloadsTest` `DL-18 no downloads shows the empty message and hint` | yes - strings; rows shown by the T13/T14 walks |
| C19 | `OfflinePageTest` `DL-19 a range request gets the asked bytes with 206` | yes for ranges (a-, -n, a-b, clipped end); the other controls of AC 19 only by the T12 walk |
| C20 | walk - card title, channel, stored thumbnail offline | yes |
| C21 | walk - `duration-3`, href unchanged, paused/ended | yes |
| C22 | `OfflinePageTest` `DL-22 the player page has no outside resources` | yes for the page; runtime requests by the T12 walk |
| C23 | `DownloadsTest` `DL-23 queued and failed videos are not ready` | yes |
| C24 | `DownloadsTest` `DL-24 the download row shows on a watch page` | yes |
| C25 | walk - DHU toast and phone entry | yes |
| C26 | walk - second tap toast, one entry | yes |
| C27 | `DownloadsTest` `DL-27 the download row is absent off a video` | yes |
| C28 | walk - overflow menu > Baixados | yes |
| C29 | `DownloadsTest` `DL-29 each state has its label` | yes |
| C30 | walk - `ls`, car list, media folder after Apagar | no - the walk itself shows an open car list keeps the deleted row (c30-stale.png) |
| C31 | walk - Apagar during a download | yes for a delete mid-fetch; a delete during mux crashes (see findings) |
| C32 | `DownloadsTest` `DL-32 retry puts a failed video at the end of the queue` | yes |
| C33 | walk - DHU confirmation "Apagar <título>?" | yes |
| C34 | walk - list after confirming, `ls` | yes |
| C35 | `DownloadsTest` `DL-35 the total is the sum of ready files in MB` | yes - FAILED bytes excluded; a DONE entry with its file gone still counts (see findings) |
| C36 | walk - delete while playing goes to the start page | yes |
| C37 | `grep -q "GNU GENERAL PUBLIC LICENSE" LICENSE && grep -q "Version 3" LICENSE` | yes - full 676-line GPL-3.0 text |
| C38 | `grep -q "GPL-3.0" README.md && grep -q "NewPipeExtractor" README.md` | yes - README.md:161 says YT Auto is GPL-3.0 and links NewPipeExtractor |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| Major - deleting a video during its mux (phone shows "Baixando 99%") crashes the app process, car screen included (AC 30, 31, 34) | `DownloadService.kt:129-142`: `deleteDownload` removes the entry and `<id>.mp4.part`; `mux` then fails `renameTo` with IOException; the `catch (e: Exception)` block calls `set(id)`, which throws `Cancelled` because the entry is gone; an exception thrown inside a catch block is not caught by the sibling `catch (Cancelled)`, so it leaves `runOne`/`work()` on the `downloads` thread uncaught. Same path for any failure that lands after a delete | in the failure branch, do the FAILED update without throwing when the entry is gone (or catch `Cancelled` around it); walk: Apagar during mux | 3b5e6d7 - failure branch ends quietly when the entry is gone, the worker loop catches anything; walk (Handoff Fix pass F1) |
| Major - a network drop where Android keeps the network VALIDATED (tunnel on mobile data, car hotspot losing LTE) fails the video instead of pausing (AC 8; the problem statement's case) | `DownloadService.online()`: when `hasInternet()` is still true, 3 IOExceptions (UnknownHost is immediate; timeouts 15/30 s) with 2 s sleeps end the download; `failureReason(IOException)` then reads "Falhou: recusado pelo YouTube". C8's walk only used airplane mode, where the network disappears at once | treat IOExceptions during fetch as a pause (wait for a fresh validation or back off) rather than counting 3 strikes; walk with Wi-Fi up and no upstream | d1074ad - network IOExceptions wait (20 s or for internet) for as long as the entry exists; `FetchTest` `DL-08 a network error waits and a refusal fails` |
| Major - Goal "≤ 3 taps by any of the three paths" is not met | Handoff T15 walk: Ir para path is 4 taps plus a scroll (Baixados is the 5th row, 4 fit at 800x480), one more from a video page; the media-list path was never walked on an AA media UI | put Baixados where it is reachable in ≤ 3 taps (e.g. first rows / browse strip), or have the user amend the Goal; walk the media-list path on a host that shows it | 01dc8e7, 5fa64d6 - Baixados first in Ir para (4 taps, no scroll; walk Handoff Finding 3); Goal amended to 4 taps through Ir para, user: "sim, ajusta a meta" |
| Minor - sharing (or "Baixar este vídeo" in the car) for a video that FAILED says "Esse vídeo já está nos Baixados" and queues nothing, contradicting AC 1 / AC 25; AC 7 / AC 26 only refuse a downloaded or queued video | throwaway probe at HEAD: `shareDownload([Download(id, FAILED)], "https://youtu.be/dQw4w9WgXcQ", 5)` -> states `[FAILED]`, msg "Esse vídeo já está nos Baixados"; C7's test asserts refusal for every State including FAILED; the car has no "Tentar de novo" | let `enqueue` requeue a FAILED entry (as `retry` does) and assert it in C7's test | ec4a5d7 - `enqueue` requeues FAILED; C7 `DownloadsTest` `DL-07 a video already in the list is not queued again` |
| Minor - AC 30: a car "Baixados" list open during a phone delete keeps the deleted row; tapping it sends `watch?v=<id>&yta_offline=1` to the network (offlineResponse returns null) | Handoff C30 walk: "A car list already open during the phone delete keeps the row until it is reopened (c30-stale.png)" | invalidate `DownloadsScreen` on store change (or on resume / a short poll), and drop the request for an id no longer ready | 48a6c66 - open car list redraws on store change, a deleted id's page goes to the start page; `OfflinePageTest` `DL-14 ...` + walk (Handoff Fix pass F5) |
| Minor - Edge case "file of a Pronto video vanished": the phone list still shows it as "Pronto" and the total counts its MB | `DownloadsActivity.refresh()` lists every entry; `totalMb` sums DONE bytes without checking the file; probe: `totalMb([Download("a", bytes=50_000_000, DONE)])` with no file -> 50 | filter or relabel DONE entries whose `.mp4` is missing on the phone and in `totalMb` | 314e8f1, 7797257 - the phone drops DONE entries without .mp4 (with their thumbnail); C35 `DownloadsTest` `DL-35 the total is the sum of ready files in MB` |
| Low - an unsatisfiable or reversed Range gets 200 with the whole file instead of 416 | probe on a 1000-byte file: `bytes=2000-` -> 200 Content-Length 1000; `bytes=500-100` -> 200; `bytes=-0` -> 200. `bytes=500-`, `bytes=-100`, `bytes=0-0`, `bytes=999-` are right (206) | return 416 with `Content-Range: bytes */size` when the header parses but the range is empty | ffa7395 - 416 with `Content-Range: bytes */size`; `OfflinePageTest` `DL-19 a range outside the file gets 416` |
| Low - C10 proves only the up-front free-space check: a disk filling during mux (MediaMuxer throws IllegalStateException without "ENOSPC") reads "Falhou: recusado pelo YouTube", and the precheck is skipped when `contentLength` is 0 | `DownloadService.kt:100` and `:137`; Handoff C10: "The ENOSPC raised mid-write (past the check) was not provoked" | check usable space again before mux and map a muxer failure with low space to "sem espaço" | 28db900 - free space rechecked before the mux, size-unknown precheck runs, a mux failure with < 16 MB free is "sem espaço"; `FetchTest` `DL-10 a mux that fails on a full disk is out of space` + walk (Handoff Fix pass F8) |
