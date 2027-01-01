package eu.hxreborn.pixelinjector.prefs

private const val ALPHA_SHIFT = 24
private const val ALPHA_OPAQUE = 0xFF

fun customChipColor(stored: Int): Int? = stored.takeIf { it ushr ALPHA_SHIFT == ALPHA_OPAQUE }
