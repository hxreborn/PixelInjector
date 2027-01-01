<h1 align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/banner_dark.png">
    <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/banner_light.png" alt="PixelInjector" width="545">
  </picture>
</h1>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.github.libxposed/api"><img src="https://img.shields.io/badge/libxposed_API-102-ff69b4?style=for-the-badge" alt="libxposed API 102"></a>
  <a href="https://github.com/hxreborn/PixelInjector/releases/latest"><img src="https://img.shields.io/github/v/release/hxreborn/PixelInjector?style=for-the-badge" alt="Release"></a>
  <a href="#install"><img src="https://img.shields.io/badge/Android-14%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 14+"></a>
</p>

<p align="center">
  <b>English</b> | <a href="https://github.com/hxreborn/PixelInjector/blob/main/README.zh-CN.md">简体中文</a>
</p>

<p align="center">Always-on Pixel fixes in one Xposed module</p>

<details>
<summary><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/photo_library.svg" width="20" alt=""> Screenshots</summary>

<table>
  <tr>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/dashboard.webp" width="240" alt="Dashboard"></td>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/systemui.webp" width="240" alt="System UI tweaks"></td>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/settings.webp" width="240" alt="Settings"></td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/report.webp" width="240" alt="Report a bug"></td>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/log.webp" width="240" alt="Module log"></td>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/reload.webp" width="240" alt="Hot reload"></td>
  </tr>
</table>

</details>

## Install

1. Get the APK from [Releases](https://github.com/hxreborn/PixelInjector/releases/latest) or the [Xposed Modules Repo](https://github.com/Xposed-Modules-Repo/eu.hxreborn.pixelinjector/releases).
2. Enable it in your Xposed manager and scope the apps you want tweaked.
3. Reboot once.

I test on Pixel phones. If a tweak fails on another ROM, please refer to [Report a bug](#report-a-bug).

## Tweaks

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/phone_android.svg" width="20" alt=""> System UI

- **Auto brightness button**: adds an auto brightness toggle beside the Quick Settings brightness slider, as on LineageOS.
- **Warm Tiles**: raises the limit of 3 bound tiles in Quick Settings. Same hook as <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/qs-boundless-tiles.png" width="16" alt=""> [qs-boundless-tiles](https://github.com/hxreborn/qs-boundless-tiles).
- **PillShot**: draws the app name on screenshots. Revived from eXtreames/PillShot.
- **Mute screenshot sound**: skips the screenshot shutter sound.
- **Empty shade message**: replaces the empty shade's trophy and text with your own. Android 17 only.
- **Always expand notifications**: opens notifications expanded.
- **Pin ongoing notifications**: stops swiping away ongoing notifications like media and VPN.
- **Charging details**: adds watts, volts, amps and temperature to the lock screen charging text.
- **Now playing chip**: shows the playing track in a status bar chip that scrolls long titles, with your own font and colors. Tap it to open the player.
- **Screen time chip**: shows today's screen time in the status bar. Set a daily limit to see how far above or below an even pace you are. Tap it for details.
- **Download chip**: shows download progress in a status bar chip. Ported from [Iconify](https://github.com/Mahmud0808/Iconify)'s ongoing action chip.
- **Fingerprint icon**: replaces the lock screen fingerprint icon with a custom ROM icon or your own image.
- **Hide shortcut circles**: removes the circle behind the lock screen shortcuts while they're off.
- **Heads-up duration**: sets how long heads-up notifications show.
- **Double tap status bar to sleep**: double tap empty status bar space to sleep.
- **Biometric Bypass**: confirms the biometric prompt after a face unlock. Same hook as <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/biometric-bypass.png" width="16" alt=""> [biometric-bypass](https://github.com/hxreborn/biometric-bypass).

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/android.svg" width="20" alt=""> System Framework

- **Force NEW_TASK**: adds NEW_TASK to activity starts that match your rules.
- **Clipboard in background**: allows selected apps to read the clipboard in the background.
- **Hide VPN**: reports the VPN as a regular network to selected apps.
- **Screen off animation**: replaces the screen-off fade with a CRT animation. Frame math from the [YRRPs Lineage CRT](https://github.com/YRRPs/android_frameworks_base/pull/5).

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/home.svg" width="20" alt=""> Launcher

- **Double tap to sleep**: double tap empty home screen space to sleep. Pixel Launcher and Launcher3.
- **Hide gesture pill**: hides the navigation handle and shrinks the bottom inset.
- **Hide search bar**: hides the hotseat search bar. Pixel Launcher and Launcher3.
- **Hide app shortcuts**: a long press on an app shows only the system actions. Pixel Launcher and Launcher3.
- **Home menu entry**: adds PixelInjector to the home screen long press menu. Pixel Launcher and Launcher3.

> [!WARNING]
> Double tap to sleep needs root for your launcher. On KernelSU and APatch, grant it in the manager.

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/keyboard.svg" width="20" alt=""> Gboard

- **AMOLED black keyboard**: makes the dark keyboard pure black. Same hook as <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/gboard-material-expressive-black.svg" width="16" alt=""> [gboard-material-expressive-black](https://github.com/hxreborn/gboard-material-expressive-black).

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/call.svg" width="20" alt=""> Phone

- **Remove feedback chip**: removes the Help us improve chip and its after-call notification. Same hook as <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/gdialer-dechip.png" width="16" alt=""> [gdialer-dechip](https://github.com/hxreborn/gdialer-dechip).

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/folder.svg" width="20" alt=""> File picker

- **Force sort by newest first**: opens folders newest first in the file picker. Same hook as <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/remember-my-sort.png" width="16" alt=""> [remember-my-sort](https://github.com/hxreborn/remember-my-sort).

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/devices.svg" width="20" alt=""> KDE Connect

- **KDE Connect Quiet**: stops KDE Connect from holding the Wi-Fi multicast lock.

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/github.svg" width="20" alt=""> GitHub

- **GH FastPass**: closes the GitHub app's approved 2FA dialog right away. Same hook as <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/gh-fast-pass.svg" width="16" alt=""> [gh-fast-pass](https://github.com/hxreborn/gh-fast-pass).

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/public.svg" width="20" alt=""> Firefox

- **Material You colors**: uses your wallpaper colors in Iceraven and Firefox. Private browsing turns dark red.
- **Material 3 loading indicator**: shows pull to refresh as the shape morphing Material 3 indicator.
- **Menu style: Classic popup**: opens the three-dot menu as a popup instead of the bottom sheet.
- **Betterfox**: applies [Betterfox](https://github.com/yokoffing/Betterfox) prefs per browser, each one switchable.

## Report a bug

Open **Report a bug** in **Settings**. Reporting is opt-in. Review what the app will send, then tap **Send** to confirm.

For some System UI or framework failures on proprietary ROMs, the app includes the relevant code from SystemUI or `services.jar`. Your message, the redacted module log, hooked app versions and any ROM code are end-to-end encrypted. Read encrypted replies in **Your reports**.

You can always [open an issue directly on GitHub](https://github.com/hxreborn/PixelInjector/issues/new/choose).

<details>
<summary>Report privacy</summary>

- The app redacts contact info, network details, device IDs, storage paths and tokens from the module log. [Redaction rules](https://github.com/hxreborn/PixelInjector/blob/main/app/src/main/kotlin/eu/hxreborn/pixelinjector/support/Redactor.kt)
- The report service can read device, build, framework and tweak details to group duplicate reports.
- The server holds no report decryption key. It deletes reports and attachments after 90 days.

</details>

## Credits

<details>
<summary>Projects this builds on</summary>

- [5ec1cff/MyInjector](https://github.com/5ec1cff/MyInjector) for the module structure, the hot reload flow and the NEW_TASK rule grammar.
- [tehcneko/clipboardwhitelist](https://github.com/tehcneko/clipboardwhitelist) for the clipboard hook idea.
- [Mahmud0808/PixelLauncherEnhanced](https://github.com/Mahmud0808/PixelLauncherEnhanced) for the gesture pill and search bar hooks.
- [Mahmud0808/Iconify](https://github.com/Mahmud0808/Iconify) for the ongoing action chip behind the download chip.
- [LuckyPray/DexKit](https://github.com/LuckyPray/DexKit) for the dex search library.
- [JingMatrix/Vector](https://github.com/JingMatrix/Vector) for the module log screen design.
- [Material Symbols](https://github.com/google/material-design-icons) for the empty shade icons (Apache 2.0).
- [Material Components for Android](https://github.com/material-components/material-components-android) for the loading indicator shapes and motion (Apache 2.0).
- [BlazeFTL/FTL-Patches](https://github.com/BlazeFTL/FTL-Patches) for the classic popup menu.
- AospExtended's UdfpsResources for the fingerprint icons, taken from [Syberia](https://github.com/syberia-project/platform_vendor_syberia), [DerpFest](https://github.com/DerpFest-AOSP/vendor_derp), [AfterlifeOS](https://github.com/AfterlifeOS/packages_overlays_Themes), [Infinity-X](https://github.com/ProjectInfinity-X/packages_overlays_Themes), [AlphaDroid](https://github.com/AlphaDroid-Project/vendor_addons), [crDroid](https://github.com/crdroidandroid/android_vendor_addons) and [AospExtended](https://github.com/AospExtended/platform_vendor_aosp).

</details>

## License

[![GPL-3.0-only](https://img.shields.io/badge/LICENSE-GPL--3.0--only-%23A42E2B?style=for-the-badge&logo=gnu&logoColor=white&logoPosition=right)](https://github.com/hxreborn/PixelInjector/blob/main/LICENSE)
