package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

// Locket 2.2.0 parses android_camera_video_recording durations in ok5.D0 and
// rejects anything outside 500..10000 ms, falling back to the compiled
// defaults (standard 2500 ms, gold 10000 ms, also baked into the u56
// no-argument constructor). Raising the accepted bound and the gold
// defaults lets the Remote Config overlay values supplied by the Record
// video patch (30 s standard / 60 s gold) actually take effect.
private val videoDurationParserFingerprint = Fingerprint(
    definingClass = "Lok5;",
    name = "D0",
    parameters = listOf("Lmq4;", "Ljava/lang/String;", "J"),
    returnType = "J"
)

private val goldAccessBuilderFingerprint = Fingerprint(
    definingClass = "Lok5;",
    name = "V",
    parameters = listOf("Lmq4;", "Lm66;"),
    returnType = "Lu56;"
)

private fun replaceWideConstant(
    method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    from: Long,
    to: Long,
    label: String
): Int {
    val instructions = method.instructions
    var replaced = 0
    instructions.forEachIndexed { index, instruction ->
        val literal = when (instruction) {
            is WideLiteralInstruction -> instruction.wideLiteral
            is NarrowLiteralInstruction -> instruction.narrowLiteral.toLong()
            else -> null
        }
        val register = (instruction as? OneRegisterInstruction)?.registerA
        if (literal == from && register != null) {
            method.replaceInstruction(
                index,
                BuilderInstruction51l(Opcode.CONST_WIDE, register, to)
            )
            replaced++
        }
    }
    if (replaced == 0) {
        throw PatchException("Could not locate expected constant $from in $label.")
    }
    return replaced
}

/**
 * Raises the 2.2.0 video-duration acceptance bound and gold defaults from
 * 10 seconds to 60 seconds so longer Remote Config durations are honored.
 * The standard default stays at 2.5 seconds. Fails closed if any expected
 * constant is missing or duplicated unexpectedly.
 */
@Suppress("unused")
val locketLongerVideoRecordingPatch = bytecodePatch(
    name = "Longer video recording",
    description = "Allows the configured video lengths (30 seconds standard, 60 seconds with Gold) on Locket 2.2.0 instead of capping recordings at 10 seconds.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)

    execute {
        val parserMethod = videoDurationParserFingerprint.matchSingle().method
        val boundCount = replaceWideConstant(
            parserMethod,
            from = 10001L,
            to = 60001L,
            label = "the video duration validator"
        )
        if (boundCount != 1) {
            throw PatchException("Expected 1 duration bound in the video duration validator, found $boundCount.")
        }

        val builderMethod = goldAccessBuilderFingerprint.matchSingle().method
        val goldDefaultCount = replaceWideConstant(
            builderMethod,
            from = 10000L,
            to = 60000L,
            label = "the gold video duration default"
        )
        if (goldDefaultCount != 1) {
            throw PatchException("Expected 1 gold duration default in the GoldAccess builder, found $goldDefaultCount.")
        }

        val goldModelClass = mutableClassDefBy("Lu56;")
        val constructor = goldModelClass.methods.firstOrNull { method ->
            method.name == "<init>" && method.parameterTypes.isEmpty()
        } ?: throw PatchException("Could not locate the no-argument GoldAccess constructor.")
        val ctorCount = replaceWideConstant(
            constructor,
            from = 10000L,
            to = 60000L,
            label = "the GoldAccess constructor gold default"
        )
        if (ctorCount != 1) {
            throw PatchException("Expected 1 gold duration default in the GoldAccess constructor, found $ctorCount.")
        }
    }
}
