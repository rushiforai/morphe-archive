/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val ADS_ANALYTICS_DISPATCHER = "Lcom/reddit/ads/impl/analytics/b;"
internal const val ADS_PIXEL_TRACKER = "Lcom/reddit/ads/impl/analytics/pixel/b;"
internal const val INCOGNITO_ANALYTICS = "Lcom/reddit/incognito/analytics/a;"

internal data class DisableTelemetryTargets(
    val adAnalyticsDispatch: Method,
    val adPixelCheck: Method,
    val incognitoAnalyticsInit: Method,
)

internal fun resolveDisableTelemetryTargets(classes: Collection<ClassDef>): DisableTelemetryTargets {
    val byType = classes.associateBy { it.type }

    val adDispatcherCls = byType[ADS_ANALYTICS_DISPATCHER]
        ?: throw PatchException("Missing ad analytics dispatcher: $ADS_ANALYTICS_DISPATCHER")
    val adAnalyticsDispatch = adDispatcherCls.methods.singleOrNull {
        it.name == "a" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/util/Map;") &&
            it.returnType == "V"
    } ?: throw PatchException("Expected unique ad analytics dispatch method in $ADS_ANALYTICS_DISPATCHER")

    val adPixelCls = byType[ADS_PIXEL_TRACKER]
        ?: throw PatchException("Missing ad pixel tracker: $ADS_PIXEL_TRACKER")
    val adPixelCheck = adPixelCls.methods.singleOrNull {
        it.name == "e" &&
            it.parameterTypes.size == 2 &&
            it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            it.returnType == "Z"
    } ?: throw PatchException("Expected unique ad pixel eligibility method in $ADS_PIXEL_TRACKER")

    val incognitoAnalyticsCls = byType[INCOGNITO_ANALYTICS]
        ?: throw PatchException("Missing incognito analytics class: $INCOGNITO_ANALYTICS")
    val incognitoAnalyticsInit = incognitoAnalyticsCls.methods.singleOrNull {
        it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Expected unique incognito analytics method in $INCOGNITO_ANALYTICS")

    return DisableTelemetryTargets(adAnalyticsDispatch, adPixelCheck, incognitoAnalyticsInit)
}

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable ad telemetry",
    description = "Stops ad analytics events and ad tracking pixels, and turns off Incognito analytics. Off by default " +
        "because MorpheApp/morphe-patches has its own version.",
    default = false,
) {
    category("Privacy and ads")
    compatibleWith(AppCompatibility.Reddit)

    execute {
        val adDispatcher = mutableClassDefBy(ADS_ANALYTICS_DISPATCHER)
        val dispatchMethod = adDispatcher.methods.firstOrNull {
            it.name == "a" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/util/Map;") &&
                it.returnType == "V"
        } ?: throw PatchException("Could not find ad analytics dispatch method in $ADS_ANALYTICS_DISPATCHER")
        dispatchMethod.addInstructions(0, "return-void")

        val adPixel = mutableClassDefBy(ADS_PIXEL_TRACKER)
        val pixelMethod = adPixel.methods.firstOrNull {
            it.name == "e" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                it.returnType == "Z"
        } ?: throw PatchException("Could not find ad pixel eligibility method in $ADS_PIXEL_TRACKER")
        pixelMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        val incognitoAnalytics = mutableClassDefBy(INCOGNITO_ANALYTICS)
        val incMethod = incognitoAnalytics.methods.firstOrNull {
            it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Could not find incognito analytics method in $INCOGNITO_ANALYTICS")
        incMethod.addInstructions(0, "return-void")
    }
}
