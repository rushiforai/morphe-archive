package me.toidicakhia.patches.azota

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots",
    description = "Allows taking screenshots and recording the screen in Azota Student by disabling FLAG_SECURE and screen-capture detection callbacks.",
    default = false
) {
    compatibleWith(AzotaConstants.COMPATIBILITY)
    dependsOn(azotaPairIpBypassPatch, azotaSettingsInitPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Record that this patch is applied at build time so Patches Settings reflects live status.
        val appAttachMethod = PairIpApplicationAttachBaseContextFingerprint.match().method
        val appAttachReturnIdx = appAttachMethod.indexOfFirstInstructionOrThrow(Opcode.RETURN_VOID)
        appAttachMethod.addInstructions(
            appAttachReturnIdx,
            "invoke-static {}, Lme/toidicakhia/extension/azota/AzotaSettings;->markAllowScreenshotsPatchApplied()V"
        )

        val attachMethod = NoScreenshotOnAttachedToEngineFingerprint.match().method
        val pluginClass = mutableClassDefBy(attachMethod.definingClass)

        // Hook A: Track secureRequested state and delegate screenshotOff() to screenshotOn()
        // when Bypass FLAG_SECURE is active, restoring onSecureRequested(true) immediately after.
        val screenshotOffMethod = pluginClass.findNoScreenshotOffMethod()
        val screenshotOnMethod = pluginClass.findNoScreenshotOnMethod()
        injectScreenshotOffHook(screenshotOffMethod, pluginClass.type, screenshotOnMethod.name)
        screenshotOnMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-static {v0}, Lme/toidicakhia/extension/azota/AzotaScreenshotController;->onSecureRequested(Z)V
            """.trimIndent()
        )

        // Hook B: Suppress NoScreenshotPlugin's ActivityLifecycleCallbacks registration
        // without touching the R8-merged callback class shared with FirebaseMessaging.
        val registerCallbacksIdx = attachMethod.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL &&
                ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Landroid/app/Application;" &&
                        ref.name == "registerActivityLifecycleCallbacks" &&
                        ref.parameterTypes.map { it.toString() } ==
                        listOf("Landroid/app/Application\$ActivityLifecycleCallbacks;")
                } == true
        }
        attachMethod.replaceInstruction(registerCallbacksIdx, "nop")

        // Hook C: Gate Android 14+/15+ screen-capture and screen-recording callback registration
        // and register/clear the plugin weakly for live toggle updates.
        val registerCallbacksMethod = pluginClass.findNoScreenshotRegisterCallbacksMethod()
        val unregisterCallbacksMethod = pluginClass.findNoScreenshotUnregisterCallbacksMethod()
        injectRegisterCallbacksHook(registerCallbacksMethod)

        val onAttachedToActivityMethod = pluginClass.findNoScreenshotOnAttachedToActivityMethod()
        onAttachedToActivityMethod.addInstructions(
            0,
            """
                const-string v0, "${registerCallbacksMethod.name}"
                const-string v1, "${unregisterCallbacksMethod.name}"
                invoke-static {p0, v0, v1}, Lme/toidicakhia/extension/azota/AzotaScreenshotController;->registerPlugin(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V
            """.trimIndent()
        )

        val onDetachedFromActivityMethod = pluginClass.findNoScreenshotOnDetachedFromActivityMethod()
        onDetachedFromActivityMethod.addInstructions(
            0,
            "invoke-static {}, Lme/toidicakhia/extension/azota/AzotaScreenshotController;->clearPlugin()V"
        )
    }
}

internal fun injectScreenshotOffHook(
    method: MutableMethod,
    pluginType: String,
    screenshotOnName: String
) {
    method.addInstructions(
        0,
        """
            const/4 v0, 0x1
            invoke-static {v0}, Lme/toidicakhia/extension/azota/AzotaScreenshotController;->onSecureRequested(Z)V
            invoke-static {}, Lme/toidicakhia/extension/azota/AzotaSettings;->isBypassFlagSecureActive()Z
            move-result v0
            if-eqz v0, :azota_orig_screenshot_off
            invoke-virtual {p0}, $pluginType->$screenshotOnName()Z
            const/4 v0, 0x1
            invoke-static {v0}, Lme/toidicakhia/extension/azota/AzotaScreenshotController;->onSecureRequested(Z)V
            return v0
            :azota_orig_screenshot_off
            nop
        """.trimIndent()
    )
}

internal fun injectRegisterCallbacksHook(method: MutableMethod) {
    method.addInstructions(
        0,
        """
            invoke-static {}, Lme/toidicakhia/extension/azota/AzotaSettings;->isSuppressCaptureCallbacksActive()Z
            move-result v0
            if-eqz v0, :azota_orig_register_callbacks
            return-void
            :azota_orig_register_callbacks
            nop
        """.trimIndent()
    )
}
