// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/ScreenshotPrivacyPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Screenshot & screen-recording privacy patch

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_PATCHES_SETTINGS_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardNullReturnEarly
import app.zaxor.patches.locket.shared.guardReturnFirstObjectArgEarly
import app.zaxor.patches.locket.shared.guardVoidEarly
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private const val MAIN_ACTIVITY_CLASS = "Lcom/locket/Locket/MainActivity;"
private const val SENTRY_SCREENSHOT_PROCESSOR_CLASS = "Lio/sentry/android/core/ScreenshotEventProcessor;"
private const val EXECUTOR_TYPE = "Ljava/util/concurrent/Executor;"
private const val SCREEN_CAPTURE_CALLBACK_TYPE = "Landroid/app/Activity\$ScreenCaptureCallback;"
private const val BITMAP_TYPE = "Landroid/graphics/Bitmap;"

/**
 * Attachment: `MainActivity.registerScreenCaptureCallback` (API 34+), `MainActivity.onResume`
 * (`FLAG_SECURE` cleared in `LocketPatchesEntry.install`), `ScreenshotEventProcessor` in DEX,
 * and `captureScreenshot` in HBC.
 * Mechanism: Intercepts Android 14+ screenshot listener registration, strips `FLAG_SECURE` window
 * flags live, and short-circuits Sentry UI bitmap capture without deadlocking latches.
 * Constraint: `Activity$ScreenCaptureCallback` is only resolved on API 34+ callers; live toggleable
 * via `Locket Patches` Settings.
 */
@Suppress("unused")
val screenshotPrivacyPatch = patch(
    name = "Screenshot & recording privacy",
    description = "Blocks Android 14+ screenshot detection callbacks, strips FLAG_SECURE restrictions, and disables Sentry UI screenshot capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SCREENSHOT_PRIVACY)

        // 1. Live DEX shield: block Activity.registerScreenCaptureCallback(Executor, ScreenCaptureCallback).
        val mainActivity = mutableClassDefBy(MAIN_ACTIVITY_CLASS)
        val existingCallbackMethod = mainActivity.methods.firstOrNull { method ->
            method.name == "registerScreenCaptureCallback" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == EXECUTOR_TYPE &&
                method.parameterTypes[1].toString() == SCREEN_CAPTURE_CALLBACK_TYPE
        }
        if (existingCallbackMethod != null) {
            existingCallbackMethod.guardVoidEarly(PatchFeatureId.SCREENSHOT_PRIVACY)
        } else {
            val overrideMethod = ImmutableMethod(
                MAIN_ACTIVITY_CLASS,
                "registerScreenCaptureCallback",
                listOf(
                    ImmutableMethodParameter(EXECUTOR_TYPE, null, null),
                    ImmutableMethodParameter(SCREEN_CAPTURE_CALLBACK_TYPE, null, null),
                ),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(4),
            ).toMutable()
            overrideMethod.addInstructions(
                0,
                """
                    const-string v0, "${PatchFeatureId.SCREENSHOT_PRIVACY}"
                    invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :cond_allow
                    return-void
                    :cond_allow
                    invoke-super {p0, p1, p2}, Landroid/app/Activity;->registerScreenCaptureCallback($EXECUTOR_TYPE$SCREEN_CAPTURE_CALLBACK_TYPE)V
                    return-void
                """.trimIndent(),
            )
            mainActivity.methods.add(overrideMethod)
        }

        // 2. Live DEX shield: block Sentry UI screenshot processor (`process(Event, Hint)` & Bitmap->byte[] helper).
        val sentryProcessor = mutableClassDefBy(SENTRY_SCREENSHOT_PROCESSOR_CLASS)
        var processHooked = 0
        for (method in sentryProcessor.methods) {
            if (method.implementation == null) continue
            val params = method.parameterTypes.map { it.toString() }
            when {
                params.size == 2 && method.returnType == params[0] -> {
                    method.guardReturnFirstObjectArgEarly(PatchFeatureId.SCREENSHOT_PRIVACY)
                    processHooked++
                }
                method.returnType == "[B" && params.contains(BITMAP_TYPE) -> {
                    method.guardNullReturnEarly(PatchFeatureId.SCREENSHOT_PRIVACY)
                }
            }
        }
        if (processHooked == 0) {
            throw PatchException(
                "Could not locate process(SentryEvent, Hint) method on $SENTRY_SCREENSHOT_PROCESSOR_CLASS.",
            )
        }

        // 3. Hermes fallback: runtime-guarded short-circuit for JS Sentry feedback captureScreenshot() -> null.
        queueBundleMutations(
            "Screenshot & recording privacy",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "captureScreenshot",
                configKey = "captureScreenshot",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
            ),
        )
    }
}
