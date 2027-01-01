package eu.hxreborn.pixelinjector.ui.editor

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.prefs.ChipFont
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.prefs.mediumTypeface
import eu.hxreborn.pixelinjector.ui.component.ResetToDefaultButton
import eu.hxreborn.pixelinjector.ui.component.SheetHeader
import eu.hxreborn.pixelinjector.ui.dashboard.screenTimeLimitLabel
import eu.hxreborn.pixelinjector.ui.theme.AppText
import eu.hxreborn.pixelinjector.util.ScreenTimePlan
import eu.hxreborn.pixelinjector.util.ScreenTimeReading
import eu.hxreborn.pixelinjector.util.durationText
import eu.hxreborn.pixelinjector.util.evenPaceMillis
import eu.hxreborn.pixelinjector.util.screenTimeLabel
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

private val SheetPadding = 16.dp
private val SectionGap = 16.dp
private const val SHEET_HEIGHT = 0.8f
private const val LIMIT_SLIDER_STEPS = Prefs.SCREEN_TIME_LIMIT_MAX / Prefs.SCREEN_TIME_LIMIT_STEP - 1
private const val DAY_START_SLIDER_STEPS = Prefs.SCREEN_TIME_DAY_START_MAX / Prefs.SCREEN_TIME_DAY_START_STEP - 1
private const val NO_VALUE = "\u2013"
private val RowEndPadding = 8.dp

@Composable
fun ScreenTimeChipSheet(
    reading: ScreenTimeReading?,
    side: String,
    limitMinutes: Int,
    dayStartMinutes: Int,
    font: ChipFont,
    textColor: Int,
    chipColor: Int,
    opacity: Int,
    textSize: Int,
    padding: Int,
    margin: Int,
    onSideChange: (String) -> Unit,
    onLimitChange: (Int) -> Unit,
    onDayStartChange: (Int) -> Unit,
    onFontChange: (ChipFont) -> Unit,
    onTextColorChange: (Int) -> Unit,
    onChipColorChange: (Int) -> Unit,
    onOpacityChange: (Int) -> Unit,
    onTextSizeChange: (Int) -> Unit,
    onPaddingChange: (Int) -> Unit,
    onMarginChange: (Int) -> Unit,
    isDefault: Boolean,
    onResetToDefault: () -> Unit,
) {
    var limitDraft by remember(limitMinutes) {
        mutableFloatStateOf(limitMinutes.coerceIn(0, Prefs.SCREEN_TIME_LIMIT_MAX).toFloat())
    }
    var dayStartDraft by remember(dayStartMinutes) {
        mutableFloatStateOf(dayStartMinutes.coerceIn(0, Prefs.SCREEN_TIME_DAY_START_MAX).toFloat())
    }
    var opacityDraft by remember(opacity) {
        mutableFloatStateOf(opacity.coerceIn(Prefs.CHIP_OPACITY_MIN, Prefs.CHIP_OPACITY_MAX).toFloat())
    }
    var textSizeDraft by remember(textSize) { mutableFloatStateOf(textSize.coerceIn(Prefs.SCREEN_TIME_TEXT_SIZE_RANGE).toFloat()) }
    var paddingDraft by remember(padding) { mutableFloatStateOf(padding.coerceIn(Prefs.SCREEN_TIME_PADDING_RANGE).toFloat()) }
    var marginDraft by remember(margin) { mutableFloatStateOf(margin.coerceIn(Prefs.SCREEN_TIME_MARGIN_RANGE).toFloat()) }
    var textColorDraft by remember(textColor) { mutableIntStateOf(textColor) }
    var chipColorDraft by remember(chipColor) { mutableIntStateOf(chipColor) }
    val limitDraftMinutes = limitDraft.roundToInt()
    val dayStartDraftMinutes = dayStartDraft.roundToInt()
    val plan =
        ScreenTimePlan(
            limitDraftMinutes.minutes.inWholeMilliseconds,
            dayStartDraftMinutes.minutes.inWholeMilliseconds,
        )
    Column(
        Modifier.fillMaxHeight(SHEET_HEIGHT).padding(SheetPadding),
        verticalArrangement = Arrangement.spacedBy(SectionGap),
    ) {
        SheetHeader(
            title = stringResource(R.string.tweak_screen_time_chip),
            action = { ResetToDefaultButton(enabled = !isDefault, onClick = onResetToDefault) },
        )
        ChipPreviewBars { statusBarTint ->
            PreviewChip(
                reading = reading,
                plan = plan,
                textColor = customColor(textColorDraft) ?: statusBarTint,
                pillColor = customColor(chipColorDraft) ?: statusBarTint,
                opacity = opacityDraft.roundToInt(),
                font = font,
                textSize = textSizeDraft.roundToInt(),
                padding = paddingDraft.roundToInt(),
                margin = marginDraft.roundToInt(),
            )
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(SectionGap),
        ) {
            ChipSliderTile(
                title = stringResource(R.string.screen_time_chip_limit),
                valueText = screenTimeLimitLabel(limitDraftMinutes, LocalResources.current),
                value = limitDraft,
                valueRange = 0f..Prefs.SCREEN_TIME_LIMIT_MAX.toFloat(),
                steps = LIMIT_SLIDER_STEPS,
                onValueChange = { limitDraft = it },
                onValueChangeFinished = { onLimitChange(limitDraft.roundToInt()) },
            ) {
                PaceBreakdown(reading, plan)
            }
            ChipSliderTile(
                title = stringResource(R.string.screen_time_chip_day_start),
                valueText = clockTimeText(dayStartDraftMinutes),
                value = dayStartDraft,
                valueRange = 0f..Prefs.SCREEN_TIME_DAY_START_MAX.toFloat(),
                steps = DAY_START_SLIDER_STEPS,
                onValueChange = { dayStartDraft = it },
                onValueChangeFinished = { onDayStartChange(dayStartDraft.roundToInt()) },
            )
            ChipSideTile(side, onSideChange)
            ChipSliderTile(
                title = stringResource(R.string.screen_time_chip_text_size),
                valueText = stringResource(R.string.screen_time_chip_text_size_value, textSizeDraft.roundToInt()),
                value = textSizeDraft,
                valueRange = Prefs.SCREEN_TIME_TEXT_SIZE_RANGE.toFloatRange(),
                onValueChange = { textSizeDraft = it },
                onValueChangeFinished = { onTextSizeChange(textSizeDraft.roundToInt()) },
            )
            ChipSliderTile(
                title = stringResource(R.string.screen_time_chip_padding),
                valueText = stringResource(R.string.now_playing_chip_width_value, paddingDraft.roundToInt()),
                value = paddingDraft,
                valueRange = Prefs.SCREEN_TIME_PADDING_RANGE.toFloatRange(),
                onValueChange = { paddingDraft = it },
                onValueChangeFinished = { onPaddingChange(paddingDraft.roundToInt()) },
            )
            ChipSliderTile(
                title = stringResource(R.string.screen_time_chip_margin),
                valueText = stringResource(R.string.now_playing_chip_width_value, marginDraft.roundToInt()),
                value = marginDraft,
                valueRange = Prefs.SCREEN_TIME_MARGIN_RANGE.toFloatRange(),
                onValueChange = { marginDraft = it },
                onValueChangeFinished = { onMarginChange(marginDraft.roundToInt()) },
            )
            ChipFontTile(stringResource(R.string.screen_time_chip_font), font, onFontChange)
            ChipColorTile(
                title = stringResource(R.string.now_playing_chip_text_color),
                color = textColorDraft,
                onDraftChange = { textColorDraft = it },
                onColorChange = onTextColorChange,
            )
            ChipColorTile(
                title = stringResource(R.string.now_playing_chip_color),
                color = chipColorDraft,
                onDraftChange = { chipColorDraft = it },
                onColorChange = onChipColorChange,
            )
            ChipSliderTile(
                title = stringResource(R.string.now_playing_chip_opacity),
                valueText = stringResource(R.string.now_playing_chip_opacity_value, opacityDraft.roundToInt()),
                value = opacityDraft,
                valueRange = Prefs.CHIP_OPACITY_MIN.toFloat()..Prefs.CHIP_OPACITY_MAX.toFloat(),
                onValueChange = { opacityDraft = it },
                onValueChangeFinished = { onOpacityChange(opacityDraft.roundToInt()) },
            )
        }
    }
}

@Composable
private fun clockTimeText(minutes: Int): String {
    val pattern = if (DateFormat.is24HourFormat(LocalContext.current)) "Hm" else "hm"
    val locale = LocalConfiguration.current.locales[0]
    val formatter = DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, pattern), locale)
    return LocalTime.ofSecondOfDay(minutes.minutes.inWholeSeconds).format(formatter)
}

private fun IntRange.toFloatRange() = first.toFloat()..last.toFloat()

@Composable
private fun PaceBreakdown(
    reading: ScreenTimeReading?,
    plan: ScreenTimePlan,
) {
    val locale = LocalConfiguration.current.locales[0]
    Column(Modifier.padding(end = RowEndPadding)) {
        DurationRow(
            label = stringResource(R.string.screen_time_chip_used),
            value = reading?.let { durationText(it.usedMillis.milliseconds.inWholeMinutes, locale) },
        )
        DurationRow(
            label = stringResource(R.string.screen_time_chip_pace),
            value =
                reading
                    ?.takeIf { plan.limitMillis > 0 }
                    ?.let { durationText(evenPaceMillis(it, plan).milliseconds.inWholeMinutes, locale) },
        )
        Text(
            stringResource(R.string.screen_time_chip_limit_desc),
            style = AppText.tileSupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DurationRow(
    label: String,
    value: String?,
) {
    Row {
        Text(label, Modifier.weight(1f), style = AppText.tileSupporting)
        Text(value ?: NO_VALUE, style = AppText.tileSupporting, maxLines = 1)
    }
}

@Composable
private fun PreviewChip(
    reading: ScreenTimeReading?,
    plan: ScreenTimePlan,
    textColor: Color,
    pillColor: Color,
    opacity: Int,
    font: ChipFont,
    textSize: Int,
    padding: Int,
    margin: Int,
) {
    val locale = LocalConfiguration.current.locales[0]
    val label = reading?.let { screenTimeLabel(it, plan, textColor.toArgb(), locale) }
    Text(
        buildAnnotatedString {
            append(label?.duration ?: NO_VALUE)
            label?.arrow?.let { arrow ->
                append(' ')
                withStyle(SpanStyle(color = Color(arrow.color), fontWeight = FontWeight.Bold)) { append(arrow.text) }
            }
        },
        modifier =
            Modifier
                .padding(horizontal = margin.dp)
                .clip(CircleShape)
                .background(pillColor.copy(alpha = opacity / Prefs.CHIP_OPACITY_MAX.toFloat()))
                .padding(horizontal = padding.dp, vertical = Prefs.SCREEN_TIME_VERTICAL_PADDING.dp),
        color = textColor,
        fontSize = with(LocalDensity.current) { textSize.dp.toSp() },
        fontFamily = remember(font) { FontFamily(font.typeface(mediumTypeface())) },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
