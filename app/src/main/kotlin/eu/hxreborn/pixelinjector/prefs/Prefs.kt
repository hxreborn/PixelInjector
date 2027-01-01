package eu.hxreborn.pixelinjector.prefs

import eu.hxreborn.pixelinjector.ModuleConstants

private const val NAV_SPACE_FULL = 100
private const val HEADS_UP_SECONDS_DEFAULT = 5

object Prefs {
    const val GROUP: String = ModuleConstants.PREFS_GROUP

    val all: List<PrefSpec<*>>
        field = mutableListOf<PrefSpec<*>>()

    val perBrowser: List<PerPackage<*>>
        field = mutableListOf<PerPackage<*>>()

    private fun <P : PrefSpec<*>> P.register(): P = also { all += it }

    private fun <P : PrefSpec<*>> browser(
        key: String,
        make: (String) -> P,
    ): PerPackage<P> =
        PerPackage(key, ModuleConstants.FIREFOX_PACKAGES, make).also {
            perBrowser += it
            all += it.byPackage.values
        }

    val WARM_TILES = BoolPref("systemui.warmTiles", true).register()
    val AUTO_BRIGHTNESS = BoolPref("systemui.autoBrightness", false).register()
    val PILL_SHOT = BoolPref("systemui.pillShot", true).register()
    val PILL_SHOT_ONLY_SELECTED = BoolPref("systemui.pillShot.onlySelected", false).register()
    val PILL_SHOT_APPS = StringSetPref("systemui.pillShot.apps", emptySet()).register()
    val SCREENSHOT_SOUND = BoolPref("systemui.screenshotSound", false).register()
    val EMPTY_SHADE = BoolPref("systemui.emptyShade", false).register()
    val EMPTY_SHADE_TEXT = StringPref("systemui.emptyShade.text", "No notifications").register()
    val EMPTY_SHADE_ICON_PATH = StringPref("systemui.emptyShade.iconPath", "").register()
    val EXPAND_NOTIFICATIONS = BoolPref("systemui.expandNotifications", false).register()
    val ONGOING_NO_DISMISS = BoolPref("systemui.ongoingNoDismiss", false).register()
    val HIDE_DND_ICON = BoolPref("systemui.hideDndIcon", false).register()
    val TUNER_ICONS = BoolPref("systemui.tunerIcons", false).register()
    val CHARGING_DETAILS = BoolPref("systemui.chargingDetails", false).register()
    const val NOW_PLAYING_WIDTH_MIN = 40
    const val NOW_PLAYING_WIDTH_MAX = 160
    const val NOW_PLAYING_WIDTH_DEFAULT = 80
    const val CHIP_COLOR_FOLLOWS_STATUS_BAR = 0
    const val CHIP_OPACITY_MIN = 0
    const val CHIP_OPACITY_MAX = 100
    const val CHIP_OPACITY_DEFAULT = 20
    val NOW_PLAYING_CHIP = BoolPref("systemui.nowPlayingChip", false).register()
    val SCREEN_TIME_CHIP = BoolPref("systemui.screenTimeChip", false).register()
    const val SCREEN_TIME_LIMIT_MAX = 720
    const val SCREEN_TIME_LIMIT_STEP = 30
    val SCREEN_TIME_LIMIT = IntPref("systemui.screenTimeChip.budgetMinutes", 0).register()
    const val SCREEN_TIME_DAY_START_MAX = 720
    const val SCREEN_TIME_DAY_START_STEP = 30
    val SCREEN_TIME_DAY_START = IntPref("systemui.screenTimeChip.dayStartMinutes", 420).register()
    val SCREEN_TIME_CHIP_SIDE =
        StringPref(
            "systemui.screenTimeChip.side",
            CHIP_SIDE_RIGHT,
        ).register()
    val SCREEN_TIME_CHIP_FONT =
        StringPref(
            "systemui.screenTimeChip.font",
            ChipFont.DEFAULT.preferenceValue,
        ).register()
    val SCREEN_TIME_CHIP_TEXT_COLOR =
        IntPref(
            "systemui.screenTimeChip.textColor",
            CHIP_COLOR_FOLLOWS_STATUS_BAR,
        ).register()
    val SCREEN_TIME_CHIP_COLOR =
        IntPref(
            "systemui.screenTimeChip.chipColor",
            CHIP_COLOR_FOLLOWS_STATUS_BAR,
        ).register()
    val SCREEN_TIME_CHIP_OPACITY =
        IntPref("systemui.screenTimeChip.chipOpacity", CHIP_OPACITY_DEFAULT).register()
    const val SCREEN_TIME_VERTICAL_PADDING = 3
    val SCREEN_TIME_TEXT_SIZE_RANGE = 8..18
    val SCREEN_TIME_PADDING_RANGE = 0..16
    val SCREEN_TIME_MARGIN_RANGE = 0..24
    val SCREEN_TIME_CHIP_TEXT_SIZE = IntPref("systemui.screenTimeChip.textSize", 12).register()
    val SCREEN_TIME_CHIP_PADDING = IntPref("systemui.screenTimeChip.padding", 6).register()
    val SCREEN_TIME_CHIP_MARGIN = IntPref("systemui.screenTimeChip.margin", 3).register()
    val SCREEN_TIME_CHIP_LAYOUT =
        listOf(
            SCREEN_TIME_LIMIT,
            SCREEN_TIME_DAY_START,
            SCREEN_TIME_CHIP_SIDE,
            SCREEN_TIME_CHIP_FONT,
            SCREEN_TIME_CHIP_TEXT_COLOR,
            SCREEN_TIME_CHIP_COLOR,
            SCREEN_TIME_CHIP_OPACITY,
            SCREEN_TIME_CHIP_TEXT_SIZE,
            SCREEN_TIME_CHIP_PADDING,
            SCREEN_TIME_CHIP_MARGIN,
        )
    val NOW_PLAYING_CHIP_SIDE =
        StringPref(
            "systemui.nowPlayingChip.side",
            CHIP_SIDE_LEFT,
        ).register()
    val NOW_PLAYING_CHIP_WIDTH =
        IntPref(
            "systemui.nowPlayingChip.width",
            NOW_PLAYING_WIDTH_DEFAULT,
        ).register()
    val NOW_PLAYING_CHIP_SCROLL = BoolPref("systemui.nowPlayingChip.scroll", true).register()
    val NOW_PLAYING_CHIP_FONT =
        StringPref(
            "systemui.nowPlayingChip.font",
            ChipFont.DEFAULT.preferenceValue,
        ).register()
    val NOW_PLAYING_CHIP_TEXT_COLOR =
        IntPref(
            "systemui.nowPlayingChip.textColor",
            CHIP_COLOR_FOLLOWS_STATUS_BAR,
        ).register()
    val NOW_PLAYING_CHIP_COLOR =
        IntPref(
            "systemui.nowPlayingChip.chipColor",
            CHIP_COLOR_FOLLOWS_STATUS_BAR,
        ).register()
    val NOW_PLAYING_CHIP_OPACITY =
        IntPref(
            "systemui.nowPlayingChip.chipOpacity",
            CHIP_OPACITY_DEFAULT,
        ).register()
    val NOW_PLAYING_CHIP_LAYOUT =
        listOf(
            NOW_PLAYING_CHIP_SIDE,
            NOW_PLAYING_CHIP_WIDTH,
            NOW_PLAYING_CHIP_SCROLL,
            NOW_PLAYING_CHIP_FONT,
            NOW_PLAYING_CHIP_TEXT_COLOR,
            NOW_PLAYING_CHIP_COLOR,
            NOW_PLAYING_CHIP_OPACITY,
        )
    val DOWNLOAD_CHIP = BoolPref("systemui.downloadChip", false).register()
    const val CHIP_SIDE_LEFT = "left"
    const val CHIP_SIDE_RIGHT = "right"
    const val DOWNLOAD_CHIP_NOTIFICATION = "notification"
    const val DOWNLOAD_CHIP_APP = "app"
    val DOWNLOAD_CHIP_SIDE = StringPref("systemui.downloadChip.side", CHIP_SIDE_LEFT).register()
    val DOWNLOAD_CHIP_ICON =
        StringPref(
            "systemui.downloadChip.icon",
            DOWNLOAD_CHIP_NOTIFICATION,
        ).register()
    val DOWNLOAD_CHIP_HIDE_LOCKED = BoolPref("systemui.downloadChip.hideLocked", false).register()
    val DOWNLOAD_CHIP_HIDE_HEADS_UP =
        BoolPref(
            "systemui.downloadChip.hideHeadsUp",
            false,
        ).register()
    val DOWNLOAD_CHIP_HIDE_STATUS_ICON =
        BoolPref(
            "systemui.downloadChip.hideStatusIcon",
            false,
        ).register()
    val HEADS_UP_DURATION = BoolPref("systemui.headsUpDuration", false).register()
    const val HEADS_UP_SECONDS_MIN = 1
    const val HEADS_UP_SECONDS_MAX = 15
    val HEADS_UP_SECONDS =
        IntPref(
            "systemui.headsUpDuration.seconds",
            HEADS_UP_SECONDS_DEFAULT,
        ).register()
    val FINGERPRINT_ICON = BoolPref("systemui.fingerprintIcon", false).register()
    val FINGERPRINT_ICON_STYLE = StringPref("systemui.fingerprintIcon.style", "").register()
    val FINGERPRINT_HIDE_CIRCLE = BoolPref("systemui.fingerprintIcon.hideCircle", false).register()
    val FINGERPRINT_TINT = BoolPref("systemui.fingerprintIcon.tint", false).register()
    val HIDE_SHORTCUT_CIRCLES = BoolPref("systemui.hideShortcutCircles", false).register()
    val STATUS_BAR_DOUBLE_TAP = BoolPref("systemui.statusBarDoubleTap", false).register()
    val NEW_TASK = BoolPref("system.newTask", false).register()
    val NEW_TASK_RULES = StringPref("system.newTask.rules", "").register()
    val CLIPBOARD = BoolPref("system.clipboard", false).register()
    val CLIPBOARD_APPS = StringSetPref("system.clipboard.apps", emptySet()).register()
    val HIDE_VPN = BoolPref("system.hideVpn", false).register()
    val HIDE_VPN_APPS = StringSetPref("system.hideVpn.apps", emptySet()).register()
    val CRT_SCREEN_OFF = BoolPref("system.crtScreenOff", false).register()
    val DOUBLE_TAP_TO_SLEEP = BoolPref("launcher.doubleTapToSleep", false).register()
    val BIOMETRIC_BYPASS = BoolPref("systemui.biometricBypass", false).register()
    val BIOMETRIC_SOUND = StringPref("systemui.biometricBypass.sound", "").register()
    val HIDE_PILL = BoolPref("launcher.hidePill", false).register()
    val NAV_SPACE = IntPref("launcher.navSpace", NAV_SPACE_FULL).register()
    val TINT_PILL = BoolPref("launcher.tintPill", false).register()
    val HIDE_SEARCH_BAR = BoolPref("launcher.hideSearchBar", false).register()
    val HIDE_APP_SHORTCUTS = BoolPref("launcher.hideAppShortcuts", false).register()
    val HOME_MENU_ENTRY = BoolPref("launcher.homeMenuEntry", false).register()
    val GBOARD_BLACK = BoolPref("gboard.black", false).register()
    val DIALER_DECHIP = BoolPref("dialer.dechip", false).register()
    val FILES_SORT_BY_DATE = BoolPref("files.sortByDate", false).register()
    val KDE_CONNECT_QUIET = BoolPref("kdeconnect.quiet", false).register()
    val GH_FAST_PASS = BoolPref("github.fastPass", false).register()
    val FIREFOX_MATERIAL_YOU = browser("firefox.materialYou") { BoolPref(it, false) }
    val FIREFOX_LOADING_INDICATOR = browser("firefox.loadingIndicator") { BoolPref(it, false) }
    val FIREFOX_CLASSIC_MENU = browser("firefox.classicMenu") { BoolPref(it, false) }
    val FIREFOX_BETTERFOX = browser("firefox.betterfox") { BoolPref(it, false) }
    val FIREFOX_BETTERFOX_OFF_GROUPS =
        browser("firefox.betterfox.offGroups") { StringSetPref(it, emptySet()) }
    val FIREFOX_BETTERFOX_OVERRIDES = browser("firefox.betterfox.overrides") { StringPref(it, "") }
    val FIREFOX_BETTERFOX_RESET = browser("firefox.betterfox.reset") { StringPref(it, "") }
    val FIREFOX_BETTERFOX_LIST = StringPref("firefox.betterfox.list", "").register()
}
