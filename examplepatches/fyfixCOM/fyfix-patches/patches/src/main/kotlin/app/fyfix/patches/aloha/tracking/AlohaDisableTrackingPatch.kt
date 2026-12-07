package app.fyfix.patches.aloha.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.aloha.shared.Constants.COMPATIBILITY_ALOHA

/**
 * Neutralizes the third-party analytics and crash-reporting SDKs Aloha bundles.
 *
 * Aloha ships Adjust (attribution / event tracking) and Bugsnag (crash,
 * error, breadcrumb and session reporting). Both expose a public, stable API
 * surface that survives the app's R8 obfuscation, so stubbing those entry points
 * keeps the SDKs from collecting and uploading data.
 *
 * The app's own Amplitude layer is renamed to short `Lr8/...;` names by the
 * shrinker, so it has no stable seam to patch from here; it is out of scope.
 *
 * Only `void` methods are stubbed (`return-void`), so no patched method can end
 * up with a mismatched return type. Every lookup is guarded: SDKs that are not
 * bundled in a given build are simply skipped.
 */
@Suppress("unused")
val alohaDisableTrackingPatch = bytecodePatch(
    name = "Aloha Disable Tracking",
    description = "Stops Adjust from initializing and tracking events, and stops " +
        "Bugsnag from reporting crashes, errors, breadcrumbs and sessions. " +
        "SDKs not bundled in the app are skipped safely.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ALOHA)

    execute {
        // Public SDK entry points that return void and can be stubbed with return-void.
        val voidEntrypoints = mapOf(
            // Adjust: SDK start-up, event tracking and session lifecycle.
            // Deep-link handling (processDeeplink) is deliberately left alone.
            "Lcom/adjust/sdk/Adjust;" to setOf(
                "initSdk",
                "trackEvent",
                "trackAdRevenue",
                "trackPlayStoreSubscription",
                "trackThirdPartySharing",
                "trackMeasurementConsent",
                "onResume",
                "onPause",
                "enable",
                "disable",
                "switchToOfflineMode",
                "switchBackToOnlineMode",
                "gdprForgetMe",
                "setPushToken",
                "setReferrer",
                "addGlobalCallbackParameter",
                "addGlobalPartnerParameter",
                "removeGlobalCallbackParameter",
                "removeGlobalPartnerParameter",
                "removeGlobalCallbackParameters",
                "removeGlobalPartnerParameters",
                "setExternalDeviceIdInDelay",
                "setTestOptions"
            ),
            // Bugsnag: crash / error reporting, breadcrumbs and sessions.
            "Lcom/bugsnag/android/NativeInterface;" to setOf(
                "notify",
                "leaveBreadcrumb",
                "setUser",
                "deliverReport",
                "addMetadata",
                "clearMetadata",
                "setContext",
                "startSession",
                "registerSession",
                "pauseSession",
                "markLaunchCompleted"
            )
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
