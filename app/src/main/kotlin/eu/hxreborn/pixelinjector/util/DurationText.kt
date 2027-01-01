package eu.hxreborn.pixelinjector.util

import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import java.util.Locale

private const val MINUTES_PER_HOUR = 60L

fun durationText(
    minutes: Long,
    locale: Locale,
): String {
    val hours = minutes / MINUTES_PER_HOUR
    val rest = minutes % MINUTES_PER_HOUR
    val format = MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.NARROW)
    return when {
        hours == 0L -> {
            format.format(Measure(rest, MeasureUnit.MINUTE))
        }

        rest == 0L -> {
            format.format(Measure(hours, MeasureUnit.HOUR))
        }

        else -> {
            format.formatMeasures(
                Measure(hours, MeasureUnit.HOUR),
                Measure(rest, MeasureUnit.MINUTE),
            )
        }
    }
}
