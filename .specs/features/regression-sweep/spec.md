# Regression Sweep Specification

**Approved**: 2026-12-14 - user: "depois, faça mais uma verificação geral no app no novo DHU em resolução padrao e depois HD, e depois a mesma verificação no DHU atual (com design antigo), nas duas resoluções, teste tudo, procure regressoes e depois corrija. use tlc, nao me pergunte nada pois eu vou dormir"

## Problem Statement

The aa-redesign feature (issues #19/#20) changed the page bounds, the strips' pinning, the tap path and the title rule on the car screen. The user asked for a general check of the app on four screens, a search for regressions, and a fix for each one found. The four screens are the redesign DHU at the default resolution and at HD, and the old-design DHU at the same two. The user is asleep and asked not to be asked anything.

## Goals

- [ ] Every car-screen function in scope works on all four screens.
- [ ] Every regression found is fixed with a test and walked again.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Phone remote, share to the car, voice, media browser, audio-only while moving, update notice, reconnect resume | Phone-side or not touched by aa-redesign; each has its own spec and walk |
| Turn-by-turn card over the video | Needs a live Waze/Maps route; not touched by aa-redesign |
| Real car and real phone | The user tests those; the sweep runs on the DHU |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| The four screens | Redesign: AVD yt_android15 (emulator-5556) with the DHU at 800x480 and m7-720p. Old design: AVD youtube_auto_test (emulator-5554, AA 18.3 without the redesign) at 800x480 and m7-720p | "novo DHU em resolução padrao e depois HD ... DHU atual (com design antigo), nas duas resoluções" | y - user: "novo DHU em resolução padrao e depois HD, e depois a mesma verificação no DHU atual (com design antigo), nas duas resoluções" |
| What "tudo" covers | The car-screen functions listed in the criteria below: the screen layout, the strips, the taps and gestures, the settings and lists, the search, the media card and the video end | These are what aa-redesign could break; the rest is out of scope above | n - default do agente (user asked not to be asked) |
| What counts as a regression | A function that works on the old design but not on a screen, a function that worked before aa-redesign (master at 7011686) and not now, or a page drawn under the host's bar, card or strips beyond what the host floats over | Matches the aa-redesign spec's criteria | n - default do agente |
| Fixes | Each regression is fixed as its own task, with a unit test where the rule is testable and a walk again | tlc execution contract | y - user: "procure regressoes e depois corrija" |
| Approval stops | The spec and the tasks are approved by the user's request itself; no stop | User: "use tlc, nao me pergunte nada pois eu vou dormir" | y - user: "nao me pergunte nada" |

**Open questions:** none.

---

## User Stories

### P1: Everything works on the four screens ⭐ MVP

**User Story**: As a driver on any of the four screens, I want every car-screen function to work as before, so that the redesign fix costs nothing elsewhere.

**Why P1**: It is the request.

**Acceptance Criteria** (each on the four screens):

1. WHEN the app opens THEN the system SHALL show the start page inside the area the host leaves (no part under the host's bar or a media card).
2. WHEN the user taps a feed card while the strips show, or on a host that shows them on a tap THEN the system SHALL open the video at once; on the redesign with the strips hidden, the first tap SHALL only bring the strips back.
3. WHEN the user drags on the feed THEN the system SHALL scroll the page.
4. WHILE a video plays THEN the strips, title and progress bar SHALL hide together on the host's timer, and a tap SHALL bring them back together, except where the host keeps the strips up, where the title and bar stay.
5. WHEN the user presses the strip's pause and play THEN the system SHALL pause and resume the video, and the strips SHALL stay up while paused.
6. WHEN the user double taps the video's right or left half THEN the system SHALL skip 10 s forward or back.
7. WHEN the user taps YouTube's visible progress bar THEN the system SHALL seek there.
8. WHEN the user presses back, home, previous and next on the strips THEN the system SHALL go back, open the start page, restart or go to the previous video, and open the next video.
9. WHEN the user opens settings THEN the system SHALL list its rows with visible icons; a choice (aspect) SHALL apply; "Go to" SHALL open a page.
10. WHEN the user searches from the strip THEN the system SHALL show the results page for the query.
11. WHEN a video plays THEN the host's media card (where the host shows one) SHALL show it, and its play/pause and 10 s buttons SHALL control it.
12. WHEN a video ends and nothing plays next THEN the system SHALL show the 5 s countdown, and a tap SHALL go to the start page.

**Independent Test**: on each screen, run the criteria in order and record what each shows.

---

## Edge Cases

- WHEN the app switches between full screen and a split with a media card THEN the page SHALL follow the new area without covering the card.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| SWEEP-01 | P1 (AC 1) | Tasks | Pending |
| SWEEP-02 | P1 (AC 2) | Tasks | Pending |
| SWEEP-03 | P1 (AC 3) | Tasks | Pending |
| SWEEP-04 | P1 (AC 4) | Tasks | Pending |
| SWEEP-05 | P1 (AC 5) | Tasks | Pending |
| SWEEP-06 | P1 (AC 6) | Tasks | Pending |
| SWEEP-07 | P1 (AC 7) | Tasks | Pending |
| SWEEP-08 | P1 (AC 8) | Tasks | Pending |
| SWEEP-09 | P1 (AC 9) | Tasks | Pending |
| SWEEP-10 | P1 (AC 10) | Tasks | Pending |
| SWEEP-11 | P1 (AC 11) | Tasks | Pending |
| SWEEP-12 | P1 (AC 12) | Tasks | Pending |

**Coverage:** 12 total, 0 mapped to tasks, 12 unmapped ⚠️

---

## Sources

- Spec aa-redesign and its walk record
- README `## Features`
- Memory aa-redesign-cielo and dhu-testing (how to drive the DHU and the WebView)

---

## Success Criteria

- [ ] All 12 criteria walked on the four screens, each result recorded.
- [ ] Each regression has a fix commit, a test where testable, and a walk again.
