package com.group1.classcue.reminder

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

/**
 * Helps reminders arrive while ClassCue is closed.
 *
 * Android's battery optimization (and extra "app freezing" on brands like Oppo, Xiaomi, Vivo)
 * can hold back reminders until the app is opened again. Apps cannot turn this off by
 * themselves; they can only ask the user, which is what these helpers are for.
 */
object BackgroundHelper {

    /** Brands known to freeze apps that are swiped away from Recents. */
    private val STRICT_BRANDS = setOf(
        "oppo", "realme", "oneplus", "xiaomi", "redmi", "poco", "vivo", "iqoo",
        "huawei", "honor", "infinix", "tecno", "itel", "meizu",
    )

    /** True if ClassCue is allowed to run in the background (battery optimization is off). */
    fun isAllowed(context: Context): Boolean =
        context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)

    /** True on phones that also need the brand's own "Allow background activity / Auto launch" switch. */
    fun isStrictBrand(): Boolean =
        Build.MANUFACTURER.lowercase() in STRICT_BRANDS || Build.BRAND.lowercase() in STRICT_BRANDS

    /** Opens Android's "Let app always run in background?" popup. */
    fun requestIntent(context: Context) =
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}"))

    /** Opens ClassCue's App info page (where the brand's battery switches are). */
    fun appInfoIntent(context: Context) =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
}
