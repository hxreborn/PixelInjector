package eu.hxreborn.pixelinjector.util

import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo

fun PackageManager.resolveHomeActivity(): ResolveInfo? =
    resolveActivity(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
        PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
    )
