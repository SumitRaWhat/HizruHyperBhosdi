<div align="center">

# 🔓 HyperBhosdi

### Tired of "quota limit reached"?

**HyperBhosdi applies for your HyperOS bootloader unlock permission at the exact second the daily quota resets — 00:00 Beijing time (9:30 PM IST) — so you don't have to sit there tapping like a maniac.**

[![Version](https://img.shields.io/badge/version-1.6.1-ff6900)](https://github.com/SumitRaWhat/HizruHyperBhosdi/releases)
[![Telegram](https://img.shields.io/badge/Telegram-HizruModules-26A5E4?logo=telegram&logoColor=white)](https://t.me/HizruModules)
[![License](https://img.shields.io/badge/license-MIT-green)](LICENSE)

[Download](#-install) · [Features](#-features) · [How to use](#-how-to-use) · [Screenshots](#-screenshots)

</div>

---

## 📖 About

Xiaomi only opens a small daily quota for bootloader unlock permission, and it fills up within moments of resetting at midnight Beijing time. Applying by hand means being ready at exactly 9:30 PM IST and hoping your tap lands before everyone else's.

HyperBhosdi does that part for you. Sign in with your Xiaomi account, tap Start, and the app waits in the background, keeps its connection to Xiaomi warm, syncs its clock against Xiaomi's own servers, and fires the application the moment the quota opens.

And once permission is granted and the waiting period is over, you don't even need a computer — the app can unlock a phone connected to yours over an OTG cable, right from the phone in your hand.

> [!NOTE]
> HyperBhosdi is an independent app, not affiliated with Xiaomi. It sends the standard application for you; whether permission is granted, and how long you wait, is entirely Xiaomi's decision.

> [!WARNING]
> **"Quota limit reached" does not always mean you failed.**
>
> Sometimes Xiaomi replies "quota limit reached" even though permission was actually granted on your account. HyperBhosdi re-checks your real account status after every attempt to catch exactly this — but the only 100% sure way to verify is on the phone itself:
>
> **Settings → Additional settings → Developer options → Mi Unlock status → Add account and device**
>
> If the account binds successfully and the waiting period starts, your permission was granted — no matter what the quota message said. So after an attempt, always check there before assuming it didn't work.

---

## ✨ Features

### 🚀 Applying for permission
- **Automatic timing** — sends the application at the exact quota reset (00:00 Beijing / 9:30 PM IST), with connection warm-up and clock sync against Xiaomi servers so there's no DNS/TCP/TLS delay at the critical moment
- **True status check** — re-checks your real permission state after every attempt, so a "quota limit reached" reply doesn't hide a granted permission
- **Quota countdown** — live timer on the home screen and a home-screen widget, plus a reminder notification 10 minutes before the quota opens
- **Auto-retry next day** — quota already full? The app can schedule itself for tomorrow's reset
- **Eligibility checker** — account age, sign-in and permission state, checked before you apply
- **Waiting period countdown** — see exactly when your phone becomes eligible to unlock
- **Result notifications** — know the outcome the moment it lands, even with the screen off

### 👤 Profile & accounts
- **Mi account sign-in** right inside the profile — one sign-in covers the application and status check
- **Up to 3 saved accounts** — switch between them with a tap
- **Name & photo** — pulled from your Mi account where possible, or set manually from your gallery or Telegram username
- **Application history & stats** — every attempt, its result, total tries and days spent
- **Share result card** — permission granted? Generate a card and show it off

### 🧭 Help built in
- **Step-by-step guide** — how permission works, binding your account, waiting period rules, safe unlock steps
- **FAQ** — the quota false-alarm, account age, region, data wipe and other common questions
- **Backup checklist** — tick everything off before the unlock wipes your phone
- **Device info card** — model, HyperOS version and bootloader state at a glance

### 🎨 Look & feel
- **4 themes** — M3 Expressive (default), Mi Orange, Material You and AMOLED Black
- **Dynamic color** from your wallpaper, **light/dark mode**, and **font size** options
- Splash screen, haptic feedback, and a layout that adapts to large screens

### 🔧 Extras
- **Bootloader unlock over OTG** — unlock a connected phone without a computer
- **Update checker** — get told when a new version drops
- **One-tap log export** — something went wrong? Share the debug log in one tap
- **Telegram button** in the header, straight to the [HizruModules](https://t.me/HizruModules) channel
- Interface in English, Russian, Ukrainian and Chinese
- Optional HTTP proxy support for sign-in and application requests

---

## 📸 Screenshots

<div align="center">
  <img src="Screenshots/home.jpg" width="170" alt="Home — account status and unlock application">
  <img src="Screenshots/home-scroll.jpg" width="170" alt="Quota countdown and device info">
  <img src="Screenshots/profile.jpg" width="170" alt="Profile and saved accounts">
  <img src="Screenshots/profile-appearance.jpg" width="170" alt="Appearance themes and about">
</div>

---

## 📥 Install

1. Download the latest APK from [Releases](https://github.com/SumitRaWhat/HizruHyperBhosdi/releases).
2. Allow installation from the app you downloaded it with.
3. Install, open HyperBhosdi, and sign in with your Xiaomi account.

Your phone may warn that the app "could not be verified" — that's the built-in scanner reacting to an APK installed outside an app store. It's about where the app came from, not your data.

---

## 🛠 How to use

### Applying for permission

1. Sign in with your Xiaomi account (home screen or profile — same session).
2. Check the **Account Status** card and eligibility. Account must be 30+ days old, Community region set to Global.
3. Allow notifications, disable battery optimization, and on Xiaomi phones allow Autostart with battery use set to **No restrictions** — otherwise the system may kill the app while it waits.
4. Tap **Submit Application** / Start before 9:30 PM IST and leave the app alone. It waits in the background and sends the application at the reset.
5. Whatever the result says, verify in **Settings → Developer options → Mi Unlock status** (see the warning above).

### After permission is granted

1. On the phone you want to unlock, sign in with the **same** account and bind it: **Settings → Additional settings → Developer options → Mi Unlock status → Add account and device**.
2. Binding starts Xiaomi's mandatory waiting period. **Do not bind again, log out, or factory reset during the wait** — the countdown can restart.
3. Back up everything. Unlocking wipes the phone completely.
4. When the wait is over, unlock with the official Mi Unlock tool on a PC, or with HyperBhosdi's **Bootloader Unlock** mode: target phone in fastboot, connected over OTG, tap **Find device**, then **Unlock** and confirm the wipe.

---

## 📱 Compatibility

- Android 8.0 (API 26) or newer
- arm64-v8a, armeabi-v7a and x86_64 devices
- OTG unlock mode needs USB host support on the phone running the app

<details>
<summary>Running in Waydroid / on a Chromebook?</summary>

Waydroid doesn't expose USB devices to the container by default, so OTG unlock mode won't see a connected phone until USB host is declared inside Android and the USB nodes are bound into the LXC container, with udev rules allowing fastboot devices (Google 18d1, Xiaomi 2717, Qualcomm 05c6, MediaTek 0e8d). On ChromeOS (ARCVM), USB passthrough is handled by ChromeOS itself and hasn't been tested with this app.

</details>

---

## ⚠️ Important

- Use the app only with **your own** Xiaomi account.
- Keep the phone online while the app is waiting, and don't swipe it away from recents.
- Unlocking **erases everything** on the target phone. Back up first.
- **Never relock the bootloader while running a custom ROM** — that's a brick waiting to happen.
- In OTG unlock mode, don't unplug the cable mid-unlock.
- Permission, quota and waiting period are all controlled by Xiaomi. No app can skip them.

## 🔒 Privacy

- Your password and verification codes are used only during sign-in and are never saved.
- The session needed for applying stays on your device; account details go only to Xiaomi.
- If you configure a proxy, its address and credentials are stored locally — and that proxy can see connection metadata, so only use one you trust.

---

## 💬 Community

Questions, test builds and feedback: **[HizruModules on Telegram](https://t.me/HizruModules)**

## 📄 License

Released under the [MIT License](LICENSE).

## 🙏 Credits

HyperBhosdi is made and maintained by **Sumit Rawat** ([@SumitRaWhat](https://t.me/SumitRaWhat)).

Based on [MiUnlockApp](https://github.com/Matvel007/MiUnlockApp) by Matvel007 — the original project made the core unlock flow possible. See the in-app Special Thanks section for everyone who helped along the way.
