package eu.hxreborn.pixelinjector.xposed.hook.systemui

import android.app.KeyguardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import eu.hxreborn.pixelinjector.Target
import eu.hxreborn.pixelinjector.prefs.NowPlayingChipFont
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.util.member
import eu.hxreborn.pixelinjector.util.reason
import eu.hxreborn.pixelinjector.util.requiredMethod
import eu.hxreborn.pixelinjector.util.resolving
import eu.hxreborn.pixelinjector.util.signature
import eu.hxreborn.pixelinjector.xposed.Logger
import eu.hxreborn.pixelinjector.xposed.Switch
import eu.hxreborn.pixelinjector.xposed.Tweak
import eu.hxreborn.pixelinjector.xposed.Value
import io.github.libxposed.api.XposedModule
import java.lang.reflect.Method
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

private const val TWEAK = "NowPlayingChip"
private const val STATE_BAR = "bar"
private const val STATE_CHIP = "chip"
private const val STATE_TINT = "tint"
private const val ICON_INDEX = 0
private const val TITLE_INDEX = 1
private const val ICON_DP = 12
private const val PADDING_DP = 4
private const val GAP_DP = 3
private const val TITLE_SP = 11f
private const val ALPHA_OPAQUE = 0xFF
private const val ALPHA_SHIFT = 24
private const val COLOR_MASK = 0x00FFFFFF
private const val TEARDOWN_SECONDS = 3L
private const val MARQUEE_FOREVER = -1

private val main = Handler(Looper.getMainLooper())

@Volatile private var bar: ViewGroup? = null
private var chip: LinearLayout? = null

@Volatile private var sessions: ChipSessions? = null
private val closing = CopyOnWriteArrayList<ChipSessions>()
private var tint = Color.WHITE
private var hasTrack = false
private var keyguardShown = false
private var retired = false
private val enabled = Switch(Prefs.NOW_PLAYING_CHIP) { updateSessions() }
private val rightSide =
    Value(Prefs.NOW_PLAYING_CHIP_SIDE, onLoad = { postUi(::place) }) {
        it ==
            Prefs.DOWNLOAD_CHIP_RIGHT
    }
private val titleWidth =
    Value(Prefs.NOW_PLAYING_CHIP_WIDTH, onLoad = {
        postUi(::place)
    }) { it.coerceIn(Prefs.NOW_PLAYING_WIDTH_MIN, Prefs.NOW_PLAYING_WIDTH_MAX) }
private val titleScroll = Switch(Prefs.NOW_PLAYING_CHIP_SCROLL) { postUi(::place) }
private val titleFont =
    Value(
        Prefs.NOW_PLAYING_CHIP_FONT,
        onLoad = { postUi(::setTitleTypeface) },
        map = NowPlayingChipFont::fromPreference,
    )
private val textColor =
    Value(Prefs.NOW_PLAYING_CHIP_TEXT_COLOR, onLoad = { postUi(::applyTint) }) { it }
private val chipColor =
    Value(Prefs.NOW_PLAYING_CHIP_COLOR, onLoad = { postUi(::applyTint) }) { it }
private val chipOpacity =
    Value(Prefs.NOW_PLAYING_CHIP_OPACITY, onLoad = { postUi(::applyTint) }) {
        it.coerceIn(Prefs.NOW_PLAYING_OPACITY_MIN, Prefs.NOW_PLAYING_OPACITY_MAX)
    }

internal val nowPlayingChip =
    Tweak(
        key = TWEAK,
        targets = setOf(Target.SYSTEMUI),
        prefs =
            listOf(
                enabled,
                rightSide,
                titleWidth,
                titleScroll,
                titleFont,
                textColor,
                chipColor,
                chipOpacity,
            ),
        install = XposedModule::installNowPlayingChip,
        saveState = ::saveNowPlayingChipState,
        onReloadRejected = {
            main.post {
                retired = false
                updateSessions()
            }
        },
        restoreState = { state ->
            val saved = state as? Map<*, *>
            (saved?.get(STATE_BAR) as? ViewGroup)?.let { savedBar ->
                postUi {
                    if (!savedBar.isAttachedToWindow) return@postUi
                    tint = saved[STATE_TINT] as? Int ?: Color.WHITE
                    chip = saved[STATE_CHIP] as? LinearLayout
                    attach(savedBar)
                }
            }
        },
    )

private fun retireSessions() {
    retired = true
    sessions?.close()
    sessions = null
}

private fun saveNowPlayingChipState(): HashMap<String, Any?> {
    val retiredOnMain = CountDownLatch(1)
    main.post {
        isolateChipCallback(TWEAK, "retire") { retireSessions() }
        retiredOnMain.countDown()
    }
    val timedOut = !retiredOnMain.await(TEARDOWN_SECONDS, TimeUnit.SECONDS)
    if (timedOut) retireSessions()
    closing.forEach(ChipSessions::awaitStopped)
    check(!timedOut) { "NowPlayingChip teardown timed out" }
    return hashMapOf(
        STATE_BAR to bar,
        STATE_CHIP to chip,
        STATE_TINT to tint,
    )
}

private class NowPlayingBindings(
    val inflate: Method,
    val tint: List<Method>,
    val keyguardState: Method?,
) {
    companion object {
        fun resolve(cl: ClassLoader): NowPlayingBindings =
            NowPlayingBindings(
                cl.loadClass(STATUS_BAR_VIEW).requiredMethod("onFinishInflate"),
                resolveStatusBarTint(cl).also { check(it.isNotEmpty()) { "Clock.onDarkChanged" } },
                resolving {
                    cl.loadClass(KEYGUARD_STATE).requiredMethod(
                        "notifyKeyguardState",
                        Boolean::class.javaPrimitiveType,
                        Boolean::class.javaPrimitiveType,
                    )
                }.getOrNull(),
            )
    }
}

private fun postUi(action: () -> Unit) {
    main.post { if (!retired) isolateChipCallback(TWEAK, "ui", action) }
}

private val LinearLayout.iconView: ImageView get() = getChildAt(ICON_INDEX) as ImageView

private val LinearLayout.titleView: TextView get() = getChildAt(TITLE_INDEX) as TextView

private fun attach(view: ViewGroup) {
    bar = view
    view.statusBarClockColor()?.let { tint = it }
    chip = chip?.takeIf { it.context === view.context }
        ?: view.findViewWithTag<LinearLayout>(TWEAK)
        ?: LinearLayout(view.context).apply {
            tag = TWEAK
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val padding = context.dp(PADDING_DP)
            setPadding(padding, padding, padding, padding)
            background = GradientDrawable().apply { cornerRadius = Float.MAX_VALUE }
            visibility = View.GONE
            addView(
                ImageView(context).apply {
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                },
                LinearLayout.LayoutParams(context.dp(ICON_DP), context.dp(ICON_DP)).apply {
                    marginEnd =
                        context.dp(GAP_DP)
                },
            )
            addView(
                TextView(context).apply {
                    setSingleLine()
                    textSize = TITLE_SP
                    includeFontPadding = false
                },
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )
        }
    keyguardShown =
        view.context.getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == true
    postUi(::setTitleTypeface)
    place()
    applyTint()
    updateSessions()
    Logger.info("attached tweak=$TWEAK")
}

private fun place() {
    val view = chip ?: return
    val statusBar = bar ?: return
    view.titleView.apply {
        maxWidth = context.dp(titleWidth.value)
        ellipsize =
            if (titleScroll.enabled) TextUtils.TruncateAt.MARQUEE else TextUtils.TruncateAt.END
        marqueeRepeatLimit = MARQUEE_FOREVER
        isSelected = titleScroll.enabled
    }
    placeStatusBarChip(statusBar, view, rightSide.value, ViewGroup.LayoutParams.WRAP_CONTENT, TWEAK)
}

private fun setTitleTypeface() {
    val title = chip?.titleView ?: return
    val defaultTypeface = title.tag as? Typeface ?: title.typeface ?: Typeface.DEFAULT
    title.tag = defaultTypeface
    title.typeface = titleFont.value.typeface(defaultTypeface)
}

private fun applyTint() {
    val view = chip ?: return
    val pillRgb = (customColor(chipColor.value) ?: tint) and COLOR_MASK
    val pillAlpha = chipOpacity.value * ALPHA_OPAQUE / Prefs.NOW_PLAYING_OPACITY_MAX
    (view.background as GradientDrawable).setColor((pillAlpha shl ALPHA_SHIFT) or pillRgb)
    view.titleView.setTextColor(customColor(textColor.value) ?: tint)
}

private fun customColor(stored: Int): Int? = stored.takeIf { it ushr ALPHA_SHIFT == ALPHA_OPAQUE }

private fun render() {
    chip?.visibility =
        if (enabled.enabled && hasTrack && !keyguardShown) {
            View.VISIBLE
        } else {
            View.GONE
        }
}

private fun updateSessions() {
    postUi {
        val context = bar?.context ?: return@postUi
        if (enabled.enabled) {
            val running = sessions
            if (running != null) {
                running.requestRefresh()
            } else {
                sessions = ChipSessions(context).also { it.start() }
            }
        } else {
            sessions?.close()
            sessions = null
            hasTrack = false
        }
        render()
    }
}

private class ChipSessions(
    private val context: Context,
) {
    private val thread = HandlerThread("PixelInjector-NowPlayingChip").apply { start() }
    private val worker = Handler(thread.looper)
    private val manager = context.getSystemService(MediaSessionManager::class.java)
    private val controllers = linkedMapOf<MediaController, MediaController.Callback>()

    @Volatile private var closed = false
    private var lastLoggedPlayback: Pair<Boolean, String?>? = null
    private var iconPackage: String? = null
    private var iconDrawable: Drawable? = null
    private val listener =
        MediaSessionManager.OnActiveSessionsChangedListener { active ->
            isolateChipCallback(TWEAK, "sessions") { replace(active.orEmpty()) }
        }

    fun start() {
        worker.post {
            isolateChipCallback(TWEAK, "start") {
                if (closed) return@isolateChipCallback
                manager.addOnActiveSessionsChangedListener(listener, null, worker)
                replace(manager.getActiveSessions(null))
            }
        }
    }

    fun requestRefresh() {
        worker.post { refreshSafely() }
    }

    private fun replace(active: List<MediaController>) {
        if (closed) return
        unregisterAll()
        active.forEach { controller ->
            val callback =
                object : MediaController.Callback() {
                    override fun onMetadataChanged(metadata: MediaMetadata?) = refreshSafely()

                    override fun onPlaybackStateChanged(state: PlaybackState?) = refreshSafely()

                    override fun onSessionDestroyed() {
                        isolateChipCallback(TWEAK, "destroyed") {
                            controllers.remove(controller)?.let(controller::unregisterCallback)
                            refresh()
                        }
                    }
                }
            controllers[controller] = callback
            controller.registerCallback(callback, worker)
        }
        refresh()
    }

    private fun unregisterAll() {
        controllers.forEach { (controller, callback) -> controller.unregisterCallback(callback) }
        controllers.clear()
    }

    private fun refreshSafely() {
        isolateChipCallback(TWEAK, "media") { refresh() }
    }

    private fun refresh() {
        if (closed) return
        val selected =
            controllers.keys.firstOrNull {
                it.playbackState?.state ==
                    PlaybackState.STATE_PLAYING
            }
        val metadata = selected?.metadata
        val title =
            metadata?.getText(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)?.takeIf { it.isNotBlank() }
                ?: metadata?.getText(MediaMetadata.METADATA_KEY_TITLE)
        val packageName = selected?.packageName
        val icon = iconFor(packageName)
        postUi {
            if (closed) return@postUi
            hasTrack = !title.isNullOrBlank()
            chip?.let { view ->
                if (view.iconView.drawable !== icon) view.iconView.setImageDrawable(icon)
                if (!TextUtils.equals(view.titleView.text, title)) {
                    view.titleView.text = title
                    view.contentDescription = title
                }
            }
            render()
            val playback = hasTrack to packageName
            if (playback != lastLoggedPlayback) {
                Logger.info(
                    "updated tweak=$TWEAK playing=$hasTrack" + Logger.field("package", packageName),
                )
                lastLoggedPlayback = playback
            }
        }
    }

    private fun iconFor(packageName: String?): Drawable? {
        if (packageName != iconPackage) {
            iconPackage = packageName
            iconDrawable = packageName?.let(::appIcon)
        }
        return iconDrawable
    }

    private fun appIcon(packageName: String): Drawable? =
        try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (e: Exception) {
            null
        } catch (e: LinkageError) {
            null
        }

    @Synchronized
    fun close() {
        if (closed) return
        closed = true
        closing.removeAll { !it.thread.isAlive }
        closing.add(this)
        worker.post {
            isolateChipCallback(TWEAK, "close") {
                manager.removeOnActiveSessionsChangedListener(listener)
            }
            isolateChipCallback(TWEAK, "close") { unregisterAll() }
            thread.quitSafely()
        }
    }

    fun awaitStopped() {
        thread.join(TimeUnit.SECONDS.toMillis(TEARDOWN_SECONDS))
        check(!thread.isAlive) { "NowPlayingChip worker did not stop" }
    }
}

private fun XposedModule.installNowPlayingChip(cl: ClassLoader): Boolean {
    val bindings =
        resolving { NowPlayingBindings.resolve(cl) }.getOrElse {
            Logger.error(
                "target not found tweak=$TWEAK member=${it.member()} " +
                    "build=${Build.ID} reason=${it.reason()}",
            )
            return false
        }
    val tintMembers = bindings.tint.joinToString { it.signature() }
    val keyguardMember = bindings.keyguardState?.signature() ?: "no-keyguard"
    Logger.info(
        "resolved tweak=$TWEAK members=${bindings.inflate.signature()},$tintMembers,$keyguardMember",
    )
    hook(bindings.inflate).intercept { chain ->
        val result = chain.proceed()
        isolateChipCallback(TWEAK, "inflate") {
            val view = chain.thisObject as ViewGroup
            postUi { attach(view) }
        }
        result
    }
    installStatusBarTint(bindings.tint, TWEAK, host = { bar }) { color ->
        postUi {
            tint = color
            applyTint()
        }
    }
    bindings.keyguardState?.let { method ->
        hook(method).intercept { chain ->
            val result = chain.proceed()
            isolateChipCallback(TWEAK, "keyguard") {
                val shown = chain.getArg(0) as Boolean && !(chain.getArg(1) as Boolean)
                postUi {
                    keyguardShown = shown
                    render()
                }
            }
            result
        }
    }
    postUi {
        if (bar == null) findLiveStatusBar(bindings.inflate.declaringClass)?.let(::attach)
    }
    return true
}
