package app.morphe.patches.growcastle

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val highFpsPatch = bytecodePatch(
    name = "Unlock 120 FPS",
    description = "Unlocks 120 FPS rendering (vSyncCount=0, targetFrameRate=120) without altering game simulation speed.",
) {
    compatibleWith("com.raongames.growcastle"("1.51.11"))
    dependsOn(growCastleExtractNativeLibsPatch, growCastleNativeLibPatch)
    extendWith("growcastle/classes.dex")

    execute {
        val activity = mutableClassDefBy("Lcom/unity3d/player/UnityPlayerActivity;")
        val onCreate = activity.methods.first { it.name == "onCreate" }
        val insertIdx = onCreate.implementation!!.instructions.size - 1
        onCreate.addInstructions(
            insertIdx,
            """
                const/16 v0, 0x19
                const/4 v1, 0x1
                invoke-static {v0, v1}, Lcom/modmenu/OverlayMenu;->nativeSetFlag(IZ)V
            """.trimIndent()
        )
    }
}
