package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.aqua.patches.shared.PATCHES_VERSION
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

private object UpdateCheckLauncherOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/ZaloLauncherActivity;",
    name = "onStart",
    returnType = "V",
    parameters = emptyList(),
)

@Suppress("unused")
val checkPatchUpdatesPatch = patch(
    name = "Notify on patch updates",
    description = "Check GitHub for newer Aqua patch releases and notify you in-app when an update " +
        "is available, with a manual check option in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch, browserQueriesPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Bake the current Aqua patches bundle version into PatchUpdateChecker.
        val checkerClass = mutableClassDefBy(PATCH_UPDATE_CHECKER)
        checkerClass.methods.single { it.name == "currentVersion" }.replaceInstructions(
            0,
            """
                const-string v0, "$PATCHES_VERSION"
                return-object v0
            """.trimIndent(),
        )

        // 2. Trigger throttled background update check after super.onStart() in ZaloLauncherActivity.
        check(UpdateCheckLauncherOnStartFingerprint.matchAll(1..1).size == 1)
        val onStart = UpdateCheckLauncherOnStartFingerprint.method
        val superIdx = onStart.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        check(superIdx >= 0) { "Could not locate super.onStart() in ZaloLauncherActivity.onStart" }
        onStart.addInstructions(
            superIdx + 1,
            "invoke-static {p0}, $PATCH_UPDATE_CHECKER->checkOnActivityStart(Landroid/app/Activity;)V",
        )

        attachAquaSettings("attachPatchUpdates")
    }
}
