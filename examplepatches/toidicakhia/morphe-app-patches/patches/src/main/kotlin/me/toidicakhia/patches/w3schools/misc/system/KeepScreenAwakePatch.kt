// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/system/KeepScreenAwakePatch.kt
package me.toidicakhia.patches.w3schools.misc.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_SYSTEM
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS

internal fun applyKeepScreenAwake(target: MutableMethod) {
    val impl = target.implementation
        ?: throw PatchException("BridgeActivity.onResume()V has no implementation.")
    val localRegisters = impl.registerCount - 1
    if (localRegisters < 2) {
        throw PatchException(
            "BridgeActivity.onResume()V needs >= 2 local registers for FLAG_KEEP_SCREEN_ON (found $localRegisters).",
        )
    }

    target.addInstructions(
        0,
        """
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            if-eqz v0, :akira_keep_awake_done
            const/16 v1, 0x80
            invoke-virtual {v0, v1}, Landroid/view/Window;->addFlags(I)V
            :akira_keep_awake_done
        """.trimIndent(),
    )
}

@Suppress("unused")
val keepScreenAwakePatch = bytecodePatch(
    name = "Keep screen awake",
    description = "Adds WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON in BridgeActivity.onResume so the screen stays awake while reading lessons and code examples. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_SYSTEM)

    dependsOn(pairipLicenseBypassPatch)

    execute {
        val target = BridgeActivityOnResumeFingerprint.methodOrNull
            ?: throw PatchException("Could not find BridgeActivity.onResume()V.")
        applyKeepScreenAwake(target)
    }
}
