package dev.senatorhaa.patches.clock.wear

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.senatorhaa.patches.shared.Constants.COMPATIBILITY_CLOCK_WATCH
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger

private const val PIXEL_WATCH_2023_FEATURE = "com.google.android.feature.PIXEL_WATCH_2023_EXPERIENCE"

private val PIXEL_WATCH_FEATURES = listOf(
    "com.google.android.feature.PIXEL_WATCH_EXPERIENCE",
    "com.google.android.feature.PIXEL_EXPERIENCE_WATCH",
)

/** Every Wear OS watch has this feature, and the app requires it to install. */
private const val WATCH_FEATURE = "android.hardware.type.watch"

/** Whether the instruction at [index] calls PackageManager.hasSystemFeature(). */
private fun Method.callsHasSystemFeatureAt(index: Int): Boolean {
    val reference = implementation?.instructions?.elementAtOrNull(index)
        ?.getReference<MethodReference>() ?: return false
    return reference.definingClass == "Landroid/content/pm/PackageManager;" &&
        reference.name == "hasSystemFeature"
}

@Suppress("unused")
val allowNonPixelWatchesPatch = patch(
    name = "Allow non-Pixel watches",
    description = "Lets the app install and start on Wear OS watches that are not a Pixel Watch, " +
        "and turns on alarm sync with the phone there.",
) {
    compatibleWith(COMPATIBILITY_CLOCK_WATCH)

    execute {
        // The manifest requires a Pixel Watch feature, so the APK does not install on other watches.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val feature = manifest.elements("uses-feature")
                .firstOrNull { it.attribute("android:name") == PIXEL_WATCH_2023_FEATURE }
                ?: throw PatchException("No uses-feature element for $PIXEL_WATCH_2023_FEATURE")
            feature.setAttribute("android:required", "false")
        }

        // The app asks PackageManager.hasSystemFeature() for a Pixel Watch feature in two places:
        // - The Application class throws "Cannot start the DeskClock app on an unsupported device" without it.
        // - The capability setup reports the watch as not a Pixel, logs "Skip capability setup for
        //   non-pixel devices" and never advertises alarm_sync, so the phone does not list the watch.
        // Asking for a feature every watch has makes both checks pass. Only strings passed straight to
        // hasSystemFeature() change, in case the app uses these names for anything else.
        val replaced = ConcurrentHashMap.newKeySet<String>()
        val count = replaceStrings(PIXEL_WATCH_FEATURES.map { string(it) }) { method, index, feature ->
            if (method.callsHasSystemFeatureAt(index + 1)) WATCH_FEATURE.also { replaced += feature } else null
        }
        val missing = PIXEL_WATCH_FEATURES - replaced
        if (missing.isNotEmpty()) throw PatchException("No hasSystemFeature() check found for $missing")

        Logger.getLogger("AllowNonPixelWatchesPatch").info("Replaced $count Pixel Watch feature checks")
    }
}
