package app.nicoidextra.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.Opcode

private const val PLAYER = "Lcom/sauzask/nicoid/NicoidVideoActivity;"

@Suppress("unused")
val highRefreshRatePatch = bytecodePatch(
    // Morphe executes named patches in sorted order. Run after "nicoid Re" (strict upstream class audit).
    name = "nicoid Re - ColorOS comment smoothness",
    description = "Keeps a temporary 120 Hz ColorOS display vote while the video player is foregrounded and 120 FPS comments are selected.",
    default = false,
) {
    compatibleWith(Compatibility(
        name = "nicoid",
        packageName = "com.sauzask.nicoid",
        apkFileType = ApkFileType.APK,
        targets = listOf(AppTarget(version = "6.49")),
    ))
    extendWith("extensions/coloros-refresh.mpe")
    // Upstream nicoid Re replaces the activity methods during execute.
    finalize {
        val create = mutableClassDefBy(PLAYER).methods.singleOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("Video activity onCreate not found")
        val instructions = create.implementation?.instructions?.toList()
            ?: throw PatchException("Video activity has no code")
        val exits = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_VOID }
        if (exits.isEmpty()) throw PatchException("Video activity return not found")
        for (index in exits.asReversed()) {
            create.addInstructions(index,
                "invoke-static/range {p0 .. p0}, Lapp/nicoidextra/refresh/ColorOsRefresh;->attach(Landroid/app/Activity;)V")
        }
    }
}
