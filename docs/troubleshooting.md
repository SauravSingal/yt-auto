# YT Auto: troubleshooting

**English** · [Português (Brasil)](troubleshooting.pt-BR.md) · [Español](troubleshooting.es.md)

Back to the [README](../README.md).

- [YT Auto doesn't show up in the car, or the car shows only the player](#yt-auto-doesnt-show-up-in-the-car-or-the-car-shows-only-the-player)
  - [Why it happens](#why-it-happens)
  - [Start here](#start-here)
  - [Step 1. Check the car's app list](#step-1-check-the-cars-app-list)
  - [Step 2. Check the banner in the phone app](#step-2-check-the-banner-in-the-phone-app)
  - [Step 3. Reinstall with KingInstaller](#step-3-reinstall-with-kinginstaller)
  - [Step 4. Reinstall with KingInstaller's Shizuku method](#step-4-reinstall-with-kinginstallers-shizuku-method)
  - [Step 5. Turn on Unknown sources in Android Auto](#step-5-turn-on-unknown-sources-in-android-auto)
- [Other problems](#other-problems)
- [Advanced options: root or a computer](#advanced-options-root-or-a-computer)
- [Still stuck? Report the problem](#still-stuck-report-the-problem)

## YT Auto doesn't show up in the car, or the car shows only the player

Symptoms:

- YT Auto is not in the car's app list.
- Or the car shows only a media player: an audio screen with tabs like History and Subscriptions, no video. And the
  phone says **"Open YT Auto from the car's app list"**.

### Why it happens

Android Auto shows the full app (the video screen) only for apps it believes came from the Play Store. YT Auto is not
on the Play Store: it is installed from an `.apk` file (the app's installer file). So it must be installed with
**KingInstaller**, an app that makes the phone record the Play Store as where YT Auto came from.

If you opened the `.apk` directly, from the browser or a file manager, the phone records something else, and the car
shows only the player. **This also applies to every update:** each new version must be installed with KingInstaller.

### Start here

Everyone: do steps 1 and 2. They are quick and need no reinstall.

Then, depending on your phone:

| Phone | Go to |
|---|---|
| Xiaomi, Redmi, POCO | [Step 4 (Shizuku)](#step-4-reinstall-with-kinginstallers-shizuku-method) |
| Oppo, realme, OnePlus | [Step 3](#step-3-reinstall-with-kinginstaller), with the Oppo/Realme/OnePlus method |
| Rooted phone | [Advanced options](#advanced-options-root-or-a-computer) |
| Other brands (Samsung, Motorola, Pixel...) | [Step 3](#step-3-reinstall-with-kinginstaller); if it doesn't work, step 4 and then step 5 |

Stop as soon as it works. After each step, restart the phone and reconnect to the car.

### Step 1. Check the car's app list

1. In the car, open YT Auto from the **app list** (the grid icon), not from the media card or the media button.
2. Not in the list? On the phone, open Android Auto's settings (Settings > Connected devices > Android Auto, or search
   for "Android Auto") and tap **Customize launcher**. Scroll the whole list, including **Hidden apps**, and make sure
   **YT Auto** is ticked.

### Step 2. Check the banner in the phone app

<img src="help/app-banner.jpg" alt="YT Auto banner: YT Auto isn't registered as from the Play Store" width="360">

Open **YT Auto** on the phone. If a banner like the one above shows at the top, the phone did not record the Play
Store as where YT Auto came from:

- **"Reinstall with KingInstaller"**: you installed YT Auto another way. Go to step 3.
- **"YT Auto isn't registered as from the Play Store ... pick another method (Shizuku or Root)"**: you used
  KingInstaller, but its default method didn't work on this phone. Go to step 4.

No banner? The install is right. If the car still shows only the player, go to step 5.

### Step 3. Reinstall with KingInstaller

**Oppo, realme and OnePlus:** in item 4 below, turn on the **Oppo/Realme/OnePlus** method instead of leaving them all
off.

1. Download the latest YT Auto `.apk` file from the [YT Auto download page](https://github.com/begati/yt-auto/releases)
   and KingInstaller's from the [KingInstaller download page](https://github.com/fcaronte/KingInstaller/releases).
2. Install KingInstaller by opening its file normally. If the phone asks, allow "install unknown apps" for your browser
   or file manager.
3. Open KingInstaller, tap **Select APK to install** and pick the YT Auto file.
4. Leave the methods (Oppo/Realme/OnePlus, Root, Shizuku) **off**, tap **Install as king** and confirm.
5. Look at the red line at the top of KingInstaller. It worked when it reads **"Installed by: com.android.vending"**
   (`com.android.vending` is the Play Store). If it reads **"Installed by: com.google.android.packageinstaller"** or
   "may NOT be compatible with AA", this method doesn't work on your phone: go to step 4.

### Step 4. Reinstall with KingInstaller's Shizuku method

[Shizuku](https://shizuku.rikka.app/) is an app that gives KingInstaller the permissions it lacks, without root and
without a computer. This is the longest step, in four parts (4.1 to 4.4), but most of it is done only once. It needs a
Wi-Fi network (any network, internet is not required).

**Xiaomi, Redmi and POCO:** this is the step that works. A user confirmed it on a Xiaomi
([#15](https://github.com/begati/yt-auto/issues/15)), and KingInstaller's author on a POCO F6 with Android 16. Don't
skip the extra Xiaomi switches in 4.2.

#### 4.1 Install Shizuku

Download it from the [Play Store](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) and open
it. Allow its notifications: pairing happens through a notification.

If KingInstaller said **"Shizuku is not running"**, this is what was missing: the Shizuku app must be installed and
started (4.1 to 4.3) before you use the Shizuku method.

<img src="help/shizuku-off.jpg" alt="Shizuku is not running, with Pairing and Start buttons" width="300">

#### 4.2 Turn on Developer options

Developer options is a hidden menu in the phone's settings. To show it, tap the build number 7 times. Where it is
depends on the brand:

| Phone | Tap 7 times on | Then open |
|---|---|---|
| Xiaomi, Redmi, POCO | Settings > About phone > **OS version** (or MIUI version) | Settings > Additional settings > Developer options |
| Samsung | Settings > About phone > Software information > **Build number** | Settings > Developer options (at the bottom) |
| Pixel, Motorola, Nokia | Settings > About phone > **Build number** | Settings > System > Developer options |
| OnePlus, OPPO, realme | Settings > About device > Version > **Build number** | Settings > Additional settings (or System settings) > Developer options |

Names can change a bit between versions; the settings search finds "Build number" and "Developer options".

In Developer options, turn on **USB debugging**.

**Xiaomi, Redmi and POCO only:**

- Also turn on **Install via USB** and **USB debugging (Security settings)**, if present. They may ask you to sign in
  to a Mi account and to have a SIM card in the phone. Without them, the phone refuses installs made through Shizuku.
- In Settings > Apps > Shizuku > Battery saver, choose **No restrictions**, so the phone doesn't close Shizuku on its
  own.

#### 4.3 Pair and start Shizuku

<img src="help/shizuku-pairing.jpg" alt="Shizuku pairing steps, with a notification searching for the pairing service" width="300" align="right">

1. Connect the phone to a Wi-Fi network.
2. In Shizuku, under **Start via Wireless debugging**, tap **Pairing**. Shizuku shows the steps and a notification
   "Searching for pairing service".
3. On that Shizuku steps screen, tap the **Developer options** button. In the options, tap the **words** "Wireless
   debugging" (not only the switch next to them) to open its page, and turn it on.
4. Tap **Pair device with pairing code**. A six-digit code shows.
5. Without closing that dialog, pull down the notification shade, open Shizuku's notification, tap **Enter pairing
   code** and type the code. Shizuku says the pairing worked.
6. Go back to Shizuku and tap **Start**. After a few seconds it shows **"Shizuku is running"**.

Pairing is done only once. But when the phone restarts, Shizuku stops. To start it again: turn on Wi-Fi, turn on
Wireless debugging and tap **Start** in Shizuku. You only need it running when you install or update YT Auto.

<br clear="right">

<img src="help/shizuku-on.jpg" alt="Shizuku is running" width="300">

#### 4.4 Install YT Auto through Shizuku

<img src="help/king-ready.jpg" alt="KingInstaller with the YT Auto APK selected and the Shizuku method on" width="300" align="right">

1. **Uninstall YT Auto** (long press its icon > App info > Uninstall). This clears the record of the old install.
   Afterwards you'll need to sign in again and redo your settings.
2. Open KingInstaller and turn on **Shizuku** under Installation Method. Shizuku asks **"Allow KingInstaller to access
   Shizuku?"**: tap **Allow all the time**.
3. Tap **Select APK to install** and pick the YT Auto file.
4. Tap **Install as king** and confirm the install.
5. Check the red line at the top of KingInstaller: it should say **"Installed by: com.android.vending"** (the Play
   Store). Open YT Auto: the banner from step 2 should be gone.

Didn't work? For example: **Install as king** does nothing with Shizuku on (no install screen, or the red line doesn't
change), or the phone won't let Shizuku start. Then this method doesn't work on your phone. This happens on some
phones, such as Pixel and Samsung. If the phone is rooted, see [Advanced options](#advanced-options-root-or-a-computer);
otherwise, go to step 5.

<br clear="right">

### Step 5. Turn on Unknown sources in Android Auto

If no install method works on your phone, you can tell Android Auto itself to accept apps that didn't come from the
Play Store:

<img src="help/aa-menu.jpg" alt="Android Auto settings, menu with Developer settings" width="300" align="right">

1. Open Android Auto's settings on the phone (Settings > Connected devices > Android Auto, or search for "Android
   Auto"; on GrapheneOS: Settings > Apps > Android Auto).
2. Scroll to the bottom and tap **Version** about 10 times, until it asks **"Allow development settings?"**. Tap **OK**.
3. Tap **⋮** (the three dots, top right) > **Developer settings**.
4. Scroll down and turn on **Unknown sources**. Unlocking the developer settings alone is not enough.
5. Restart the phone and reconnect to the car.

<br clear="right">

<img src="help/aa-unknown.jpg" alt="Android Auto developer settings with Unknown sources" width="300">

## Other problems

**The phone says "Videos play only in the car".** That's normal: the phone is the remote control. The video plays on
the car screen.

<img src="help/open-car.jpg" alt="Phone message: Open YT Auto from the car's app list" width="360">

**Tapping a video on the phone shows "Open YT Auto from the car's app list. Not there? ..." at the bottom.** The
video is waiting for the car screen, and the car isn't showing YT Auto. With the phone connected to the car, open YT
Auto from the car's **app list** (the grid icon); the video starts there. If YT Auto isn't in the list, or the car
shows only the player, follow [Start here](#start-here). Unknown sources, which the message mentions, is step 5.

**"App not installed" or "package conflicts with an existing package".** The YT Auto on the phone came from somewhere
else (another version, or a copy modified by someone else). Uninstall it and install again with KingInstaller.

**YT Auto showed up in the car before and disappeared after an update.** The update was installed without
KingInstaller. Reinstall with KingInstaller (step 3 or 4). Every update must go the same way.

**No turn instruction over the video.** YT Auto needs notification access: in the phone app's settings, turn on
**On-screen navigation** and allow it. Google Maps shows the turn only when the route starts on the phone; a route
started on the car screen shows no turn. Waze works either way.

**I can't sign in on the car.** Sign-in works only on the phone (banner at the top of the phone app); the car uses the
same account.

**A YouTube feature stopped working.** YT Auto uses YouTube's mobile site, so a change on YouTube's side can break
something. Update to the [latest version](https://github.com/begati/yt-auto/releases/latest) (with KingInstaller). If
it's still broken, [report the problem](#still-stuck-report-the-problem).

## Advanced options: root or a computer

This part is only for **rooted** phones (full access to the phone's system, unlocked on purpose by its owner) or for
using a computer. If you don't know what root is, skip it: step 5 is your option.

- **Rooted phone:** in KingInstaller turn on **Root** and tap Install as king. It's the simplest method. On HyperOS and
  MIUI ROMs that don't ship Google's package installer, the root module
  [AA-Installer](https://github.com/Forsigh/AA-Installer) (Magisk, KernelSU or APatch) adds it, so installs get the
  record Android Auto checks. With LSPosed, KingInstaller's menu also points to **XLauncher**, a module that unlocks
  every app in Android Auto whatever its installer.
- **Computer:** don't use `adb install -i com.android.vending`. The Play Store shows as "Installed by", but the shell
  (`com.android.shell`) shows as "Requested by", and Android Auto 14 and newer rejects that.

## Still stuck? Report the problem

Problems are reported on GitHub, the site where YT Auto is published. You need a free GitHub account.
[Open an "issue"](https://github.com/begati/yt-auto/issues/new/choose) (a problem report) with:

- the YT Auto version, and the Android Auto version (Android Auto settings > Version, a number like 15.6.x);
- the phone model and Android version;
- how you installed YT Auto, and which of the steps above you tried, with what each one showed;
- the "Installed by" line in KingInstaller, and whether the banner from step 2 still shows;
- screenshots of the phone and a photo of the car screen.
