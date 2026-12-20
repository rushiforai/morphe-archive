package app.v1b3harshal.patches.imou.privacy

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.v1b3harshal.patches.imou.shared.Constants.COMPATIBILITY_IMOU
import app.v1b3harshal.patches.imou.shared.mutableImouMethod
import app.v1b3harshal.patches.imou.shared.replaceImouBody
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Disables app-owned trackers without touching Firebase/FCM or Google login:
 * SensorsData SDK, SensorsDataContentProvider startup, Facebook SDK auto-init
 * and AppEventsLogger activation.
 */
@Suppress("unused")
val imouDisableTrackersPatch = bytecodePatch(
    name = "Disable trackers",
    description = "No-ops SensorsData analytics and Facebook SDK auto-init/AppEvents "
        + "in Imou Life 10.10.0 while preserving FCM and Google account login.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMOU)

    execute {
        // SensorsData SDK disabled flag and startup.
        mutableImouMethod(
            "Lcom/sensorsdata/analytics/android/sdk/AbstractSensorsDataAPI;",
            "isSDKDisabled",
            "",
            "Z",
        ).replaceImouBody(
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        mutableImouMethod(
            "Lcom/sensorsdata/analytics/android/sdk/SensorsDataAPI;",
            "startWithConfigOptions",
            "Landroid/content/Context;Lcom/sensorsdata/analytics/android/sdk/SAConfigOptions;",
            "V",
        ).replaceImouBody("return-void")

        // Content provider startup returns without constructing SAProviderHelper.
        mutableImouMethod(
            "Lcom/sensorsdata/analytics/android/sdk/data/SensorsDataContentProvider;",
            "onCreate",
            "",
            "Z",
        ).replaceImouBody(
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // Facebook init provider does not call FacebookSdk.sdkInitialize.
        mutableImouMethod(
            "Lcom/facebook/internal/FacebookInitProvider;",
            "onCreate",
            "",
            "Z",
        ).replaceImouBody(
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // fl/k.m(Context) activates the Facebook app events logger after init.
        val fk = mutableImouMethod(
            "Lfl/k;",
            "m",
            "Landroid/content/Context;",
            "V",
        )
        val activateApp = "Lcom/facebook/appevents/AppEventsLogger;->activateApp(Landroid/app/Application;)V"
        val index = fk.implementation!!.instructions.indexOfFirst { insn ->
            insn is ReferenceInstruction && insn.reference.toString() == activateApp
        }
        check(index >= 0) { "Imou Facebook activateApp call not found" }
        fk.replaceInstruction(index, "nop")
    }
}
