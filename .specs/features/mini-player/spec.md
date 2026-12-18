# mini-player

Minimize the video that is playing in the car, keep it playing, browse, and bring it back.

m.youtube.com has no miniplayer of its own: leaving the watch page ends the video (seen on a car: it stopped). So the
playing WebView is never navigated. Minimize shrinks it into a corner window and opens a second WebView, on the start page.

- **MP-01** On a watch page of YouTube the top strip's Home becomes **Minimize** (not on a download: nothing to minimize).
- **MP-02** While a video is minimized and the page is not a video's, the side strip adds **Restore** before Go to.
- **MP-03** On a video the side strip is unchanged.
- **MP-04** The minimized window is 16:9, 38% of the page's width, at the page's bottom end corner (`miniBounds`). A tap on it
  also restores.
- **MP-05** Playback commands (play/pause, seek, next, previous, speed, wheel, media card) go to the minimized WebView;
  its play state, time and title keep feeding the phone bar and the media card. Only it is heard while it exists.
- Picking a video in the browsing WebView (or sending one from the phone, or by voice) replaces the minimized one.
- Restore brings the minimized WebView back to the whole screen, still playing, and drops the browsing one (its back history
  is lost).
- Known limits: the car screen resizing rebuilds everything, which ends the minimized video; autoplay of the next video
  while minimized is YouTube's own (~10 s), not the car's early next; the end-of-video countdown is off while minimized.
