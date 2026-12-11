package app.morphe.patches.growcastle

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val spoofSignaturePatch = bytecodePatch(
    name = "Spoof signature",
    description = "Spoofs PackageManager.getPackageInfo signatures to the original raongames Play Store certificate (SHA-1: 88e6c6d2542b2ef707f5856031905e7e40a4c474).",
) {
    compatibleWith("com.raongames.growcastle"("1.51.11"))
    dependsOn(growCastleExtractNativeLibsPatch, growCastleNativeLibPatch)
    extendWith("growcastle/classes.dex")

    execute {
        val activity = mutableClassDefBy("Lcom/unity3d/player/UnityPlayerActivity;")
        val onCreate = activity.methods.first { it.name == "onCreate" }
        onCreate.addInstruction(
            1,
            "invoke-static {p0}, Lcom/modmenu/SigSpoof;->install(Landroid/content/Context;)V"
        )
    }
}
