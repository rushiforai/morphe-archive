package local.plexsubtitlefix

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val BUFFER_SIZE = 0x2000000 // 32 MiB. Plex 2026.24.1 uses 10 MiB.

private val COMPATIBILITY_PLEX = Compatibility(
    name = "Plex",
    packageName = "com.plexapp.android",
    appIconColor = 0xE5A00D,
    targets = listOf(
        AppTarget(version = "2026.24.1"),
        AppTarget(version = null, isExperimental = true),
    ),
)

@Suppress("unused")
val increaseSubtitleBufferPatch = patch(
    name = "Increase subtitle size limit",
    description = "Raises the subtitle buffer from 10 MiB to 32 MiB, so titles whose ASS " +
        "subtitles have large embedded fonts play instead of showing a playback error.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLEX)

    execute {
        val method = SharedOutputBufferConstructorFingerprint.method
        val index = SharedOutputBufferConstructorFingerprint.instructionMatches.first().index
        val register = method.getInstruction<FiveRegisterInstruction>(index).registerC

        // Do not lower the limit if a later Plex version already raised it.
        val currentSize = method.instructions.take(index).lastOrNull {
            it is NarrowLiteralInstruction && it is OneRegisterInstruction && it.registerA == register
        }?.let { (it as NarrowLiteralInstruction).narrowLiteral }

        if (currentSize == null || currentSize < BUFFER_SIZE) {
            method.addInstruction(index, "const v$register, $BUFFER_SIZE")
        }
    }
}