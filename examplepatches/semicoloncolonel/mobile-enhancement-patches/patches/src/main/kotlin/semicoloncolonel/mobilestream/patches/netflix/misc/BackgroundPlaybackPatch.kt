package semicoloncolonel.mobilestream.patches.netflix.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants

// Netflix pauses playback when the app leaves the foreground, unless the
// server sends allowBackgroundPlayback = true. The flag rides on a small
// config object, read in the player's lifecycle handler as "if the flag is
// off, stop playback". The object is found by its toString literal, the flag
// is the boolean field printed right after "allowBackgroundPlayback=", and its
// constructor stores that field from a parameter. Forcing that store to true
// makes every copy of the object report background playback as allowed, so a
// title keeps playing (audio with the screen off, video in a floating window)
// when you leave the app. Selecting the patch turns it on.
//
// Up to 9.94.0, toString builds its text with a StringBuilder, so the flag is
// the boolean read right after the literal. In 9.95.0, R8 outlines the
// builder: every field is read first, in print order, and then passed with the
// literals to one helper. allowBackgroundPlayback is the last value printed, so
// the flag is then the last boolean read before the literal. 9.95.0 also has a
// GraphQL Configuration class with the same literal and a nullable Boolean.
// That class has no boolean field, so it is skipped.
private const val MARKER = ", allowBackgroundPlayback="

/** The boolean field toString prints after [MARKER], in either toString shape. */
private fun flagFieldOf(toString: Method): FieldReference? {
    val instructions = toString.implementation?.instructions?.toList() ?: return null
    val markerIndex = instructions.indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as StringReference).string == MARKER
    }
    if (markerIndex < 0) return null
    fun booleanField(index: Int) = instructions[index].takeIf { it.opcode == Opcode.IGET_BOOLEAN }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }
    return (markerIndex until instructions.size).firstNotNullOfOrNull(::booleanField)
        ?: (markerIndex downTo 0).firstNotNullOfOrNull(::booleanField)
}

@Suppress("unused")
val backgroundPlaybackPatch = bytecodePatch(
    name = "Keep playing in the background (experimental)",
    description = "Keeps Netflix playing when you leave the app or turn off the screen. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // Every class whose toString prints the literal, with the flag it prints.
        val candidates = mutableListOf<FieldReference>()
        classDefForEach { classDef ->
            classDef.methods.firstOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
                ?.let(::flagFieldOf)
                ?.takeIf { it.definingClass == classDef.type }
                ?.let { candidates += it }
        }
        if (candidates.isEmpty()) throw PatchException("Netflix background-playback config not found")

        // Force the flag to true where a constructor stores it.
        fun storesFlag(field: FieldReference) = { instruction: Instruction ->
            instruction.opcode == Opcode.IPUT_BOOLEAN &&
                (instruction as ReferenceInstruction).reference == field
        }
        val (constructor, flagField) = candidates.firstNotNullOfOrNull { field ->
            mutableClassDefBy(field.definingClass).methods.firstOrNull { method ->
                method.name == "<init>" &&
                    method.implementation?.instructions?.any(storesFlag(field)) == true
            }?.let { it to field }
        } ?: throw PatchException("Netflix allowBackgroundPlayback constructor not found")

        val instructions = constructor.implementation!!.instructions.toList()
        val storeIndex = instructions.indexOfFirst(storesFlag(flagField))
        val valueRegister = (instructions[storeIndex] as TwoRegisterInstruction).registerA
        constructor.addInstruction(storeIndex, "const/4 v$valueRegister, 0x1")
    }
}
