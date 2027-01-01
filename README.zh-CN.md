<h1 align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/banner_dark.png">
    <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/banner_light.png" alt="PixelInjector" width="545">
  </picture>
</h1>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.github.libxposed/api"><img src="https://img.shields.io/badge/libxposed_API-102-ff69b4?style=for-the-badge" alt="libxposed API 102"></a>
  <a href="https://github.com/hxreborn/PixelInjector/releases/latest"><img src="https://img.shields.io/github/v/release/hxreborn/PixelInjector?style=for-the-badge" alt="Release"></a>
  <a href="#安装"><img src="https://img.shields.io/badge/Android-14%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 14+"></a>
</p>

<p align="center">
  <a href="https://github.com/hxreborn/PixelInjector/blob/main/README.md">English</a> | <b>简体中文</b>
</p>

<p align="center">一个 Xposed 模块，集成多项常驻生效的 Pixel 修复</p>

<details>
<summary><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/photo_library.svg" width="20" alt=""> 截图</summary>

<table>
  <tr>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/dashboard.webp" width="240" alt="主界面"></td>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/systemui.webp" width="240" alt="系统界面功能"></td>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/settings.webp" width="240" alt="设置"></td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/report.webp" width="240" alt="报告问题"></td>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/log.webp" width="240" alt="模块日志"></td>
    <td><img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/screenshots/reload.webp" width="240" alt="热重载"></td>
  </tr>
</table>

</details>

## 安装

1. 从 [Releases](https://github.com/hxreborn/PixelInjector/releases/latest) 或 [Xposed 模块仓库](https://github.com/Xposed-Modules-Repo/eu.hxreborn.pixelinjector/releases) 下载 APK。
2. 在 Xposed 管理器中启用模块，并将需要调整的应用加入作用域。
3. 重启一次手机。

我在 Pixel 手机上测试。如果某项功能在其他 ROM 上失效，请参阅[报告问题](#报告问题)。

## 功能

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/phone_android.svg" width="20" alt=""> 系统界面

- **自动亮度按钮**：在快捷设置的亮度滑块旁添加自动亮度开关，与 LineageOS 相同。
- **Warm Tiles**：提高快捷设置中最多绑定 3 个功能块的限制。Hook 与以下模块相同：<img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/qs-boundless-tiles.png" width="16" alt=""> [qs-boundless-tiles](https://github.com/hxreborn/qs-boundless-tiles)。
- **PillShot**：在截图上标注应用名称。延续自 eXtreames/PillShot。
- **截图静音**：截图时不播放快门声。
- **空通知栏提示**：将没有通知时显示的奖杯图标和文字替换为自定义内容。仅限 Android 17。
- **始终展开通知**：通知默认以展开状态显示。
- **固定持续性通知**：防止媒体和 VPN 等持续性通知被滑动清除。
- **充电详情**：在锁屏充电文字中添加功率、电压、电流和温度。
- **正在播放状态条**：在状态栏中以状态条显示正在播放的曲目，长标题可滚动，字体和颜色可自定义。点按可打开播放器。
- **屏幕使用时间状态条**：在状态栏中显示今天的屏幕使用时间。设置每日上限后可查看比均匀进度高或低多少。点按可查看详情。
- **下载状态条**：在状态栏中以状态条显示下载进度。移植自 [Iconify](https://github.com/Mahmud0808/Iconify) 的 ongoing action chip。
- **指纹图标**：将锁屏指纹图标替换为第三方 ROM 的图标或自选图片。
- **隐藏快捷方式圆形背景**：锁屏快捷方式处于关闭状态时，移除其圆形背景。
- **浮动通知时长**：设置浮动通知的显示时间。
- **双击状态栏熄屏**：双击状态栏空白处让手机进入休眠。
- **Biometric Bypass**：人脸解锁后自动确认生物识别提示。Hook 与以下模块相同：<img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/biometric-bypass.png" width="16" alt=""> [biometric-bypass](https://github.com/hxreborn/biometric-bypass)。

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/android.svg" width="20" alt=""> 系统框架

- **强制 NEW_TASK**：启动符合规则的 Activity 时添加 NEW_TASK。
- **后台读取剪贴板**：允许所选应用在后台读取剪贴板。
- **隐藏 VPN**：向所选应用将 VPN 报告为普通网络。
- **熄屏动画**：将熄屏淡出效果替换为 CRT 动画。帧计算来自 [YRRPs Lineage CRT](https://github.com/YRRPs/android_frameworks_base/pull/5)。

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/home.svg" width="20" alt=""> 启动器

- **双击熄屏**：双击主屏幕空白处让手机进入休眠。支持 Pixel 启动器和 Launcher3。
- **隐藏手势条**：隐藏底部手势导航条，并缩小底部留白。
- **隐藏搜索栏**：隐藏底部应用栏处的搜索栏。支持 Pixel 启动器和 Launcher3。
- **隐藏应用快捷方式**：长按应用时仅显示系统操作。支持 Pixel 启动器和 Launcher3。
- **主屏幕菜单入口**：在主屏幕长按菜单中添加 PixelInjector。支持 Pixel 启动器和 Launcher3。

> [!WARNING]
> 「双击熄屏」需要为启动器授予 Root 权限。使用 KernelSU 或 APatch 时，请在其管理器中授权。

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/keyboard.svg" width="20" alt=""> Gboard

- **AMOLED 纯黑键盘**：将深色键盘改为纯黑。Hook 与以下模块相同：<img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/gboard-material-expressive-black.svg" width="16" alt=""> [gboard-material-expressive-black](https://github.com/hxreborn/gboard-material-expressive-black)。

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/call.svg" width="20" alt=""> 电话

- **移除反馈提示**：移除「帮助我们不断改进」提示及通话后的相关通知。Hook 与以下模块相同：<img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/gdialer-dechip.png" width="16" alt=""> [gdialer-dechip](https://github.com/hxreborn/gdialer-dechip)。

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/folder.svg" width="20" alt=""> 文件选择器

- **强制按最新排序**：在文件选择器中打开文件夹时按最新排序。Hook 与以下模块相同：<img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/remember-my-sort.png" width="16" alt=""> [remember-my-sort](https://github.com/hxreborn/remember-my-sort)。

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/devices.svg" width="20" alt=""> KDE Connect

- **KDE Connect Quiet**：阻止 KDE Connect 持续占用 Wi-Fi 组播锁。

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/github.svg" width="20" alt=""> GitHub

- **GH FastPass**：立即关闭 GitHub 应用中已批准的双重验证对话框。Hook 与以下模块相同：<img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/modules/gh-fast-pass.svg" width="16" alt=""> [gh-fast-pass](https://github.com/hxreborn/gh-fast-pass)。

### <img src="https://raw.githubusercontent.com/hxreborn/PixelInjector/main/assets/icons/public.svg" width="20" alt=""> Firefox

- **Material You 配色**：在 Iceraven 和 Firefox 中使用壁纸颜色。隐私浏览模式变为深红色。
- **Material 3 加载指示器**：下拉刷新时显示可变形的 Material 3 指示器。
- **菜单样式：经典弹出菜单**：以弹出菜单而非底部面板的形式打开三点菜单。
- **Betterfox**：为每个浏览器分别应用 [Betterfox](https://github.com/yokoffing/Betterfox) 首选项，每一项都可单独开关。

## 报告问题

在**设置**中打开**报告问题**。是否报告完全自愿。先查看应用将发送的内容，再点按**发送**确认。

如果系统界面或框架功能在厂商定制 ROM 上失效，应用有时会附上 SystemUI 或 `services.jar` 中的相关代码。留言、隐去敏感信息的模块日志、被 Hook 应用的版本以及 ROM 代码均经过端到端加密。加密回复可在**我的报告**中查看。

也可以[直接在 GitHub 上提交 issue](https://github.com/hxreborn/PixelInjector/issues/new/choose)。

<details>
<summary>报告隐私</summary>

- 应用会隐去模块日志中的联系方式、网络信息、设备 ID、存储路径和令牌。[隐去规则](https://github.com/hxreborn/PixelInjector/blob/main/app/src/main/kotlin/eu/hxreborn/pixelinjector/support/Redactor.kt)
- 报告服务可读取设备、系统版本、框架和功能信息，用于归类重复报告。
- 服务器不持有报告的解密密钥，并会在 90 天后删除报告和附件。

</details>

## 致谢

<details>
<summary>本项目使用或参考的项目</summary>

- [5ec1cff/MyInjector](https://github.com/5ec1cff/MyInjector)：模块结构、热重载流程和 NEW_TASK 规则语法。
- [tehcneko/clipboardwhitelist](https://github.com/tehcneko/clipboardwhitelist)：剪贴板 Hook 的思路。
- [Mahmud0808/PixelLauncherEnhanced](https://github.com/Mahmud0808/PixelLauncherEnhanced)：手势条和搜索栏 Hook。
- [Mahmud0808/Iconify](https://github.com/Mahmud0808/Iconify)：下载状态条所用的 ongoing action chip。
- [LuckyPray/DexKit](https://github.com/LuckyPray/DexKit)：dex 搜索库。
- [JingMatrix/Vector](https://github.com/JingMatrix/Vector)：模块日志界面设计。
- [Material Symbols](https://github.com/google/material-design-icons)：空通知栏图标（Apache 2.0）。
- [Material Components for Android](https://github.com/material-components/material-components-android)：加载指示器的形状和动效（Apache 2.0）。
- [BlazeFTL/FTL-Patches](https://github.com/BlazeFTL/FTL-Patches)：经典弹出菜单。
- AospExtended 的 UdfpsResources：指纹图标，取自 [Syberia](https://github.com/syberia-project/platform_vendor_syberia)、[DerpFest](https://github.com/DerpFest-AOSP/vendor_derp)、[AfterlifeOS](https://github.com/AfterlifeOS/packages_overlays_Themes)、[Infinity-X](https://github.com/ProjectInfinity-X/packages_overlays_Themes)、[AlphaDroid](https://github.com/AlphaDroid-Project/vendor_addons)、[crDroid](https://github.com/crdroidandroid/android_vendor_addons) 和 [AospExtended](https://github.com/AospExtended/platform_vendor_aosp)。

</details>

## 许可证

[![GPL-3.0-only](https://img.shields.io/badge/LICENSE-GPL--3.0--only-%23A42E2B?style=for-the-badge&logo=gnu&logoColor=white&logoPosition=right)](https://github.com/hxreborn/PixelInjector/blob/main/LICENSE)
