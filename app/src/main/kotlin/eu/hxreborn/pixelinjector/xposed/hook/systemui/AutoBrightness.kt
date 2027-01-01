/*
 * Button design adapted from LineageOS BrightnessSlider.kt and icon paths from
 * ic_qs_brightness_auto_on.xml and ic_qs_brightness_auto_off.xml.
 * Copyright (C) 2022 Paranoid Android, Copyright (C) The LineageOS Project
 * Licensed under the Apache License, Version 2.0
 */

package eu.hxreborn.pixelinjector.xposed.hook.systemui

import android.content.ContentResolver
import android.content.Context
import android.content.res.Resources
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.core.graphics.PathParser
import eu.hxreborn.pixelinjector.Target
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.util.member
import eu.hxreborn.pixelinjector.util.optionalMethod
import eu.hxreborn.pixelinjector.util.orNullIfMissing
import eu.hxreborn.pixelinjector.util.reason
import eu.hxreborn.pixelinjector.util.requiredField
import eu.hxreborn.pixelinjector.util.requiredMethod
import eu.hxreborn.pixelinjector.util.requiredMethods
import eu.hxreborn.pixelinjector.util.resolving
import eu.hxreborn.pixelinjector.util.signature
import eu.hxreborn.pixelinjector.xposed.Logger
import eu.hxreborn.pixelinjector.xposed.Switch
import eu.hxreborn.pixelinjector.xposed.Tweak
import eu.hxreborn.pixelinjector.xposed.hook.RecomposeTrigger
import io.github.libxposed.api.XposedModule
import java.lang.ref.WeakReference
import java.lang.reflect.Constructor
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.lang.reflect.Proxy

private const val TWEAK = "AutoBrightness"
private const val SLIDER_KT = "com.android.systemui.brightness.ui.compose.BrightnessSliderKt"
private const val XIAOMI_SLIDER = "com.android.systemui.settings.brightness.MiuiBrightnessSlider"
private const val SLIDER_VIEW_MODEL =
    "com.android.systemui.brightness.ui.viewmodel.BrightnessSliderViewModel"
private const val SLIDER_LAMBDA = "$SLIDER_KT\$\$ExternalSyntheticLambda"
private const val MAX_SLIDER_LAMBDA_INDEX = 40
private const val FORCE_RECOMPOSE_FLAG = 0b1
private const val COMPOSER = "androidx.compose.runtime.Composer"
private const val COMPOSITION_LOCAL = "androidx.compose.runtime.CompositionLocal"
private const val COMPOSE_MODIFIER = "androidx.compose.ui.Modifier"
private const val SHAPE = "androidx.compose.ui.graphics.Shape"
private const val ALIGNMENT = "androidx.compose.ui.Alignment"
private const val ALIGNMENT_COMPANION = "androidx.compose.ui.Alignment\$Companion"
private const val COMPANION_INSTANCE = "\$\$INSTANCE"
private const val BOX_SCOPE = "androidx.compose.foundation.layout.BoxScopeInstance"
private const val PADDING_KT = "androidx.compose.foundation.layout.PaddingKt"
private const val SIZE_KT = "androidx.compose.foundation.layout.SizeKt"
private const val CLIP_KT = "androidx.compose.ui.draw.ClipKt"
private const val BACKGROUND_KT = "androidx.compose.foundation.BackgroundKt"
private const val CLICKABLE_KT = "androidx.compose.foundation.ClickableKt"
private const val ROUNDED_CORNER_SHAPE_KT = "androidx.compose.foundation.shape.RoundedCornerShapeKt"
private const val COLOR_ANIMATION_KT = "androidx.compose.animation.SingleValueAnimationKt"
private const val ANIMATE_AS_STATE_KT = "androidx.compose.animation.core.AnimateAsStateKt"
private const val ICON_KT = "androidx.compose.material3.IconKt"
private const val MATERIAL_THEME = "androidx.compose.material3.MaterialTheme"
private const val COLOR_SCHEME = "androidx.compose.material3.ColorScheme"
private const val ANDROID_COLOR_SCHEME_KT = "com.android.compose.theme.AndroidColorSchemeKt"
private const val ANDROID_COLOR_SCHEME = "com.android.compose.theme.AndroidColorScheme"
private const val COMPOSITION_LOCALS_ANDROID =
    "androidx.compose.ui.platform.AndroidCompositionLocals_androidKt"
private const val COLOR = "androidx.compose.ui.graphics.Color"
private const val DP = "androidx.compose.ui.unit.Dp"
private const val IMAGE_BITMAP = "androidx.compose.ui.graphics.AndroidImageBitmap"
private const val FUNCTION0 = "kotlin.jvm.functions.Function0"
private const val FUNCTION2 = "kotlin.jvm.functions.Function2"
private const val INT_RANGE = "kotlin.ranges.IntRange"
private const val NATIVE_BUTTON = "drawAutoBrightnessButton"
private const val SETTINGS_PACKAGE = "com.android.settings"
private const val SETTINGS_LABEL = "auto_brightness_title"
private const val AUTO_BRIGHTNESS_CONFIG = "config_automatic_brightness_available"
private const val BUTTON_DP = 45f
private const val BUTTON_GAP_DP = 10f
private const val ICON_DP = 24f
private const val ICON_VIEWPORT = 24f
private const val ON_CORNER_DP = 12f
private const val OFF_CORNER_DP = 22.5f
private const val ANIMATE_DEFAULTS_MASK = 0b110
private const val CLICKABLE_DEFAULTS_MASK = 0b11000
private const val BUTTON_GROUP_KEY = 0x41425254
private const val SUN_PATH =
    "M 20 8.69 L 20 4 L 15.31 4 L 12 0.69 L 8.69 4 L 4 4 L 4 8.69 L 0.69 12 L 4 15.31 L 4 20 L 8.69 20 L 12 23.31 L 15.31 20 L 20 20 L 20 15.31 L 23.31 12 L 20 8.69 Z M 18 14.48 L 18 18 L 14.48 18 L 12 20.48 L 9.52 18 L 6 18 L 6 14.48 L 3.52 12 L 6 9.52 L 6 6 L 9.52 6 L 12 3.52 L 14.48 6 L 18 6 L 18 9.52 L 20.48 12 L 18 14.48 Z"
private const val AUTO_PATH =
    "M 11 7 L 7.8 16 L 9.7 16 L 10.4 14 L 13.6 14 L 14.3 16 L 16.2 16 L 13 7 L 11 7 Z M 12 9 L 13.15 12.65 L 10.85 12.65 L 12 9 Z"
private const val MANUAL_PATH =
    "M 11.994 13.159 L 10.159 7.007 L 7.929 7.007 L 7.929 16 L 9.678 16 L 9.678 12.936 L 9.56 9.809 L 11.314 16 L 12.667 16 L 14.427 9.809 L 14.31 12.936 L 14.31 16 L 16.052 16 L 16.052 7.007 L 13.822 7.007 L 11.994 13.159 Z"

@Volatile private var current: SliderBindings? = null

private val hostPass = ThreadLocal<Boolean?>()

private inline fun <T> isolated(
    failure: String,
    default: T,
    action: () -> T,
): T =
    try {
        action()
    } catch (e: Exception) {
        Logger.warn("$failure failed tweak=$TWEAK reason=${e.reason()}", e)
        default
    } catch (e: LinkageError) {
        Logger.warn("$failure failed tweak=$TWEAK reason=${e.reason()}", e)
        default
    }

private val switch =
    Switch(Prefs.AUTO_BRIGHTNESS) {
        isolated("recompose", Unit) { current?.trigger?.bump() }
    }

internal val autoBrightness =
    Tweak(
        key = TWEAK,
        targets = setOf(Target.SYSTEMUI),
        prefs = listOf(switch),
        saveState = {
            current?.let { bindings ->
                bindings.releaseMode()
                bindings.trigger.state
            }
        },
        restoreState = { saved -> current?.trigger?.adopt(saved) },
        install = XposedModule::installAutoBrightness,
    )

private class BrightnessMode(
    private val resolver: ContentResolver,
    private val trigger: RecomposeTrigger,
) : ContentObserver(Handler(Looper.getMainLooper())) {
    @Volatile var auto = read()
        private set

    private fun read(): Boolean =
        Settings.System.getInt(
            resolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
        ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC

    override fun onChange(selfChange: Boolean) {
        isolated("observe", Unit) {
            auto = read()
            trigger.bump()
        }
    }

    fun toggle() {
        val next =
            if (auto) {
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            } else {
                Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
            }
        Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS_MODE, next)
        Logger.info(
            "applied tweak=$TWEAK auto=${next == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC}",
        )
    }

    fun register() {
        resolver.registerContentObserver(
            Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS_MODE),
            false,
            this,
        )
    }

    fun unregister() = resolver.unregisterContentObserver(this)
}

private class ButtonIcons(
    val auto: Any,
    val manual: Any,
    val description: String?,
)

private class SliderBindings(
    val slider: Method,
    val modifierArg: Int,
    val composerArg: Int,
    val host: Method,
    val trigger: RecomposeTrigger,
    private val currentApplication: Method,
    private val modifierCompanion: Any,
    private val then: Method,
    private val padding: Method,
    private val align: Method,
    private val boxScope: Any,
    private val centerEnd: Any,
    private val size: Method,
    private val clip: Method,
    private val background: Method,
    private val clickable: Method,
    private val roundedCorner: Method,
    private val animateColor: Method,
    private val animateDp: Method,
    private val animatedValue: Method,
    private val icon: Method,
    private val newImageBitmap: Constructor<*>,
    private val colorScheme: Method,
    private val primary: Field,
    private val onPrimary: Field,
    private val onSurface: Field,
    private val localAndroidColorScheme: Any,
    private val surfaceEffect1: Field,
    private val localView: Any,
    private val colorValue: Field,
    private val dpValue: Field,
    private val consume: Method,
    private val startReplaceGroup: Method,
    private val endReplaceGroup: Method,
    private val function0: Class<*>,
    private val unit: Any,
) {
    @Volatile var failed = false
        private set

    @Volatile private var mode: BrightnessMode? = null

    @Volatile private var icons: ButtonIcons? = null

    @Volatile private var available: Boolean? = null

    @Volatile private var view: WeakReference<View>? = null

    private var onClick: Any? = null

    fun isRestart(args: List<Any?>): Boolean =
        (args[composerArg + 1] as Int) and FORCE_RECOMPOSE_FLAG != 0

    fun shouldShow(): Boolean =
        !failed && (available ?: autoBrightnessAvailable().also { available = it })

    fun withButtonSlot(modifier: Any?): Any? {
        if (modifier == null) return null
        val slot = padding.invoke(null, modifierCompanion, 0f, 0f, BUTTON_DP + BUTTON_GAP_DP, 0f)
        return then.invoke(slot, modifier)
    }

    fun releaseMode() {
        mode?.unregister()
        mode = null
    }

    private fun mode(context: Context): BrightnessMode =
        mode ?: BrightnessMode(context.contentResolver, trigger).also {
            it.register()
            mode = it
        }

    private fun icons(context: Context): ButtonIcons =
        icons ?: ButtonIcons(
            auto = newImageBitmap.newInstance(render(AUTO_PATH)),
            manual = newImageBitmap.newInstance(render(MANUAL_PATH)),
            description = settingsLabel(context),
        ).also { icons = it }

    private fun toggle() =
        isolated("toggle", Unit) {
            val mode = mode ?: return@isolated
            val haptic =
                if (mode.auto) {
                    HapticFeedbackConstants.TOGGLE_OFF
                } else {
                    HapticFeedbackConstants.TOGGLE_ON
                }
            view?.get()?.performHapticFeedback(haptic)
            mode.toggle()
        }

    fun emitButton(composer: Any?) {
        val context = currentApplication.invoke(null) as? Context ?: return
        val auto = mode(context).auto
        val icons = icons(context)
        val onClick = onClick ?: proxy(function0) { toggle() }.also { onClick = it }
        val scheme = colorScheme.invoke(null, composer)
        val androidScheme = consume.invoke(composer, localAndroidColorScheme)
        view = (consume.invoke(composer, localView) as? View)?.let(::WeakReference)
        val targetBackground =
            if (auto) primary.getLong(scheme) else surfaceEffect1.getLong(androidScheme)
        val targetTint = if (auto) onPrimary.getLong(scheme) else onSurface.getLong(scheme)
        startReplaceGroup.invoke(composer, BUTTON_GROUP_KEY)
        try {
            val corner = animated(animateDp, if (auto) ON_CORNER_DP else OFF_CORNER_DP, composer)
            val backgroundColor = animated(animateColor, targetBackground, composer)
            val tint =
                colorValue.getLong(
                    animatedValue.invoke(animated(animateColor, targetTint, composer)),
                )
            val shape = roundedCorner.invoke(null, dpValue.getFloat(animatedValue.invoke(corner)))
            var modifier = align.invoke(boxScope, modifierCompanion, centerEnd)
            modifier = size.invoke(null, modifier, BUTTON_DP)
            modifier = clip.invoke(null, modifier, shape)
            modifier =
                background.invoke(
                    null,
                    modifier,
                    colorValue.getLong(animatedValue.invoke(backgroundColor)),
                    shape,
                )
            modifier =
                clickable.invoke(
                    null,
                    modifier,
                    null,
                    null,
                    true,
                    null,
                    null,
                    onClick,
                    CLICKABLE_DEFAULTS_MASK,
                )
            modifier =
                padding.invoke(
                    null,
                    modifier,
                    ICON_INSET_DP,
                    ICON_INSET_DP,
                    ICON_INSET_DP,
                    ICON_INSET_DP,
                )
            val bitmap = if (auto) icons.auto else icons.manual
            icon.invoke(null, bitmap, icons.description, modifier, tint, composer, 0)
        } catch (e: Exception) {
            failed = true
            throw e
        } catch (e: LinkageError) {
            failed = true
            throw e
        } finally {
            endReplaceGroup.invoke(composer)
        }
    }

    private fun animated(
        animate: Method,
        target: Any,
        composer: Any?,
    ): Any =
        checkNotNull(animate.invoke(null, target, null, null, composer, 0, ANIMATE_DEFAULTS_MASK))

    private fun autoBrightnessAvailable(): Boolean {
        val resources = Resources.getSystem()
        val id = resources.getIdentifier(AUTO_BRIGHTNESS_CONFIG, "bool", "android")
        return id == 0 || resources.getBoolean(id)
    }

    private fun proxy(
        type: Class<*>,
        invoke: () -> Unit,
    ): Any =
        Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { proxy, method, args ->
            when (method.name) {
                "invoke" -> {
                    invoke()
                    unit
                }

                "equals" -> {
                    proxy === args?.firstOrNull()
                }

                "hashCode" -> {
                    System.identityHashCode(proxy)
                }

                else -> {
                    "$TWEAK${method.name}"
                }
            }
        }

    companion object {
        fun resolve(cl: ClassLoader): SliderBindings {
            val composer = cl.loadClass(COMPOSER)
            val modifier = cl.loadClass(COMPOSE_MODIFIER)
            val shape = cl.loadClass(SHAPE)
            val float = Float::class.javaPrimitiveType
            val sliderKt = cl.loadClass(SLIDER_KT)
            val viewModel = cl.loadClass(SLIDER_VIEW_MODEL)
            val intRange = cl.loadClass(INT_RANGE)
            val slider =
                sliderKt.declaredMethods
                    .singleOrNull {
                        val params = it.parameterTypes
                        intRange in params &&
                            composer in params &&
                            params.getOrNull(params.indexOf(composer) + 1) ==
                            Int::class.javaPrimitiveType &&
                            params.count { type -> type == modifier } == 1
                    }?.apply { isAccessible = true }
                    ?: throw NoSuchMethodException(
                        "BrightnessSliderKt.BrightnessSlider(IntRange,Modifier)",
                    )
            val alignmentCompanion = cl.loadClass(ALIGNMENT_COMPANION)
            val centerEndField = alignmentCompanion.requiredField("CenterEnd")
            val centerEnd =
                if (Modifier.isStatic(centerEndField.modifiers)) {
                    centerEndField.get(null)
                } else {
                    centerEndField.get(
                        alignmentCompanion.requiredField(COMPANION_INSTANCE).get(null),
                    )
                }
            val boxScope = cl.loadClass(BOX_SCOPE)
            val image = cl.loadClass(IMAGE_BITMAP)
            val icon =
                cl.loadClass(ICON_KT).requiredMethods("Icon-ww6aTOc").singleOrNull {
                    it.parameterTypes.firstOrNull() == image
                } ?: throw NoSuchMethodException("IconKt.Icon(AndroidImageBitmap)")
            val clickable =
                cl
                    .loadClass(
                        CLICKABLE_KT,
                    ).requiredMethods("clickable-O2vRcR0\$default")
                    .singleOrNull {
                        it.parameterCount == 8 && it.parameterTypes[0] == modifier
                    }
                    ?: throw NoSuchMethodException(
                        "ClickableKt.clickable(interactionSource,indication)",
                    )
            val colorScheme = cl.loadClass(COLOR_SCHEME)
            val androidColorScheme = cl.loadClass(ANDROID_COLOR_SCHEME)
            val compositionLocal = cl.loadClass(COMPOSITION_LOCAL)
            val animateColor =
                cl
                    .loadClass(
                        COLOR_ANIMATION_KT,
                    ).requiredMethods("animateColorAsState-euL9pac")
                    .single()
            return SliderBindings(
                slider = slider,
                modifierArg = slider.parameterTypes.indexOf(modifier),
                composerArg = slider.parameterTypes.indexOf(composer),
                host = contentLambda(cl, viewModel) ?: container(sliderKt, viewModel, composer),
                trigger = RecomposeTrigger.resolve(cl),
                currentApplication =
                    Class
                        .forName("android.app.ActivityThread", false, cl)
                        .getMethod("currentApplication"),
                modifierCompanion = modifier.requiredField("Companion").get(null),
                then = modifier.getMethod("then", modifier),
                padding =
                    cl
                        .loadClass(PADDING_KT)
                        .requiredMethod("padding-qDBjuR0", modifier, float, float, float, float),
                align = boxScope.requiredMethod("align", modifier, cl.loadClass(ALIGNMENT)),
                boxScope = boxScope.requiredField("INSTANCE").get(null),
                centerEnd = checkNotNull(centerEnd) { "Alignment.CenterEnd" },
                size = cl.loadClass(SIZE_KT).requiredMethod("size-3ABfNKs", modifier, float),
                clip = cl.loadClass(CLIP_KT).requiredMethod("clip", modifier, shape),
                background =
                    cl
                        .loadClass(BACKGROUND_KT)
                        .requiredMethod(
                            "background-bw27NRU",
                            modifier,
                            Long::class.javaPrimitiveType,
                            shape,
                        ),
                clickable = clickable,
                roundedCorner =
                    cl
                        .loadClass(
                            ROUNDED_CORNER_SHAPE_KT,
                        ).requiredMethod("RoundedCornerShape-0680j_4", float),
                animateColor = animateColor,
                animateDp =
                    cl
                        .loadClass(
                            ANIMATE_AS_STATE_KT,
                        ).requiredMethods("animateDpAsState-AjpBEmI")
                        .single(),
                animatedValue = animateColor.returnType.getMethod("getValue"),
                icon = icon,
                newImageBitmap = image.getConstructor(Bitmap::class.java),
                colorScheme =
                    cl
                        .loadClass(
                            MATERIAL_THEME,
                        ).requiredMethod("getColorScheme", composer),
                primary = colorScheme.requiredField("primary"),
                onPrimary = colorScheme.requiredField("onPrimary"),
                onSurface = colorScheme.requiredField("onSurface"),
                localAndroidColorScheme =
                    cl
                        .loadClass(
                            ANDROID_COLOR_SCHEME_KT,
                        ).requiredField("LocalAndroidColorScheme")
                        .get(null),
                surfaceEffect1 = androidColorScheme.requiredField("surfaceEffect1"),
                localView =
                    cl
                        .loadClass(
                            COMPOSITION_LOCALS_ANDROID,
                        ).requiredField("LocalView")
                        .get(null),
                colorValue = cl.loadClass(COLOR).requiredField("value"),
                dpValue = cl.loadClass(DP).requiredField("value"),
                consume = composer.requiredMethod("consume", compositionLocal),
                startReplaceGroup =
                    composer.requiredMethod("startReplaceGroup", Int::class.javaPrimitiveType),
                endReplaceGroup = composer.requiredMethod("endReplaceGroup"),
                function0 = cl.loadClass(FUNCTION0),
                unit = cl.loadClass("kotlin.Unit").requiredField("INSTANCE").get(null),
            )
        }

        private fun container(
            sliderKt: Class<*>,
            viewModel: Class<*>,
            composer: Class<*>,
        ): Method =
            sliderKt.declaredMethods
                .singleOrNull { viewModel in it.parameterTypes && composer in it.parameterTypes }
                ?.apply { isAccessible = true }
                ?: throw NoSuchMethodException(
                    "BrightnessSliderKt.BrightnessSliderContainer(ViewModel)",
                )

        private fun contentLambda(
            cl: ClassLoader,
            viewModel: Class<*>,
        ): Method? {
            val function2 = cl.loadClass(FUNCTION2)
            val lambda =
                (0..MAX_SLIDER_LAMBDA_INDEX)
                    .mapNotNull { index ->
                        orNullIfMissing { cl.loadClass("$SLIDER_LAMBDA$index") }
                    }.singleOrNull { type ->
                        val fields = type.declaredFields.map { it.type }
                        function2.isAssignableFrom(type) &&
                            viewModel in fields &&
                            Context::class.java in fields
                    } ?: return null
            return lambda.requiredMethod("invoke", Any::class.java, Any::class.java)
        }
    }
}

private const val ICON_INSET_DP = (BUTTON_DP - ICON_DP) / 2

private fun render(glyphPath: String): Bitmap {
    val size = Math.round(ICON_DP * Resources.getSystem().displayMetrics.density)
    val scale = Matrix().apply { setScale(size / ICON_VIEWPORT, size / ICON_VIEWPORT) }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    for (data in listOf(SUN_PATH, glyphPath)) {
        val path = PathParser.createPathFromPathData(data)
        path.fillType = Path.FillType.EVEN_ODD
        path.transform(scale)
        canvas.drawPath(path, paint)
    }
    return bitmap
}

private fun settingsLabel(context: Context): String? =
    try {
        val resources = context.packageManager.getResourcesForApplication(SETTINGS_PACKAGE)
        val id = resources.getIdentifier(SETTINGS_LABEL, "string", SETTINGS_PACKAGE)
        if (id == 0) null else resources.getString(id)
    } catch (e: Exception) {
        null
    }

private fun XposedModule.installAutoBrightness(cl: ClassLoader): Boolean {
    if (orNullIfMissing { cl.loadClass(COMPOSER) } == null) {
        Logger.info(
            "install skipped tweak=$TWEAK member=Composer build=${Build.ID} reason=no-compose",
        )
        return false
    }
    if (orNullIfMissing { cl.loadClass(SLIDER_KT) } == null) {
        Logger.info(
            "install skipped tweak=$TWEAK member=BrightnessSliderKt build=${Build.ID} reason=view-slider",
        )
        return false
    }
    if (orNullIfMissing { cl.loadClass(XIAOMI_SLIDER) } != null) {
        Logger.info(
            "install skipped tweak=$TWEAK member=MiuiBrightnessSlider build=${Build.ID} reason=view-slider",
        )
        return false
    }
    if (orNullIfMissing { cl.loadClass(SLIDER_KT).optionalMethod(NATIVE_BUTTON) } != null) {
        Logger.info(
            "install skipped tweak=$TWEAK member=$NATIVE_BUTTON build=${Build.ID} reason=native-button",
        )
        return false
    }
    val bindings =
        resolving { SliderBindings.resolve(cl) }.getOrElse {
            Logger.error(
                "target not found tweak=$TWEAK member=${it.member()} build=${Build.ID} reason=${it.reason()}",
            )
            return false
        }
    Logger.info(
        "resolved tweak=$TWEAK members=${bindings.host.signature()},${bindings.slider.signature()}",
    )
    current = bindings
    hook(bindings.slider).intercept { chain ->
        val withButton = hostPass.get() ?: return@intercept chain.proceed()
        if (bindings.isRestart(chain.args)) return@intercept chain.proceed()
        isolated("read", Unit) { bindings.trigger.read() }
        if (!withButton) return@intercept chain.proceed()
        val args = chain.args.toTypedArray<Any?>()
        val slotted =
            isolated("slot", null) { bindings.withButtonSlot(args[bindings.modifierArg]) }
                ?: return@intercept chain.proceed()
        args[bindings.modifierArg] = slotted
        val result = chain.proceed(args)
        isolated("emit", Unit) { bindings.emitButton(args[bindings.composerArg]) }
        result
    }
    hook(bindings.host).intercept { chain ->
        val outer = hostPass.get()
        hostPass.set(switch.enabled && isolated("available", false) { bindings.shouldShow() })
        try {
            chain.proceed()
        } finally {
            hostPass.set(outer)
        }
    }
    return true
}
