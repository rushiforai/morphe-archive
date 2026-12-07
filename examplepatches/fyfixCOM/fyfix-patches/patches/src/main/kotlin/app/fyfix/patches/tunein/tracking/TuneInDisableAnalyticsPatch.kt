package app.fyfix.patches.tunein.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

/**
 * Stops third-party measurement and crash-reporting SDKs from collecting.
 *
 * TuneIn bundles Comscore, Firebase Analytics (via Google Play services
 * measurement), Bugsnag and Amazon APS metrics on top of its own first-party
 * "clarity" telemetry. The first-party pipeline is obfuscated, so this patch
 * targets the public, non-obfuscated entry points of the third-party SDKs,
 * which are the ones that leave the device.
 *
 * Only `void` methods are stubbed (`return-void`), so no method can end up
 * with a mismatched return type. Every lookup is guarded.
 */
@Suppress("unused")
val tuneInDisableAnalyticsPatch = bytecodePatch(
    name = "TuneIn Disable Analytics & Crash Reporting",
    description = "Stops Comscore, Firebase Analytics and Amazon APS metrics from " +
        "collecting and uploading usage events, and blocks Bugsnag crash and " +
        "breadcrumb delivery, so telemetry stays on the device.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    execute {
        // Public SDK entry points that return void and can be stubbed with return-void.
        val voidEntrypoints = mapOf(
            // Comscore — the analytics SDK TuneIn initialises at startup.
            "Lcom/comscore/Analytics;" to setOf(
                "start",
                "notifyEnterForeground",
                "notifyExitForeground",
                "notifyViewEvent",
                "notifyHiddenEvent",
                "notifyUxActive",
                "notifyUxInactive",
                "flushOfflineCache",
                "clearOfflineCache"
            ),
            // Firebase Analytics sink (Google Play services measurement).
            "Lcom/google/android/gms/measurement/AppMeasurement;" to setOf("logEventInternal"),
            "Lcom/google/android/gms/measurement/api/AppMeasurementSdk;" to setOf("logEvent"),
            // Bugsnag — crash and breadcrumb delivery.
            "Lcom/bugsnag/android/NativeInterface;" to setOf(
                "notify",
                "leaveBreadcrumb",
                "setUser",
                "addMetadata",
                "clearMetadata",
                "deliverReport",
                "setAutoNotify",
                "setAutoDetectAnrs"
            ),
            // Amazon APS metrics.
            "Lcom/amazon/aps/shared/APSAnalytics;" to setOf("logEvent")
        )

        voidEntrypoints.forEach { (classDescriptor, methodNames) ->
            runCatching {
                mutableClassDefBy(classDescriptor).methods
                    .filter { method ->
                        // Never stub a non-void method: return-void would not verify.
                        method.name in methodNames && method.returnType == "V"
                    }
                    .forEach { method ->
                        method.addInstructions(0, "return-void")
                    }
            }
        }
    }
}
