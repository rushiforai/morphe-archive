package dev.jason.gboardpatches.patches.gboard.features.bottomrow

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId

/**
 * Shrinks the keyboard row that holds the space bar.
 *
 * Gboard hands every keyboard body its final height through one `SoftKeyboardView` setter, which
 * writes `LayoutParams.height` and applies it. The setter is found by that shape rather than by its
 * (obfuscated) name, and the bundled extension then walks from the space bar up to its row and
 * scales the row's fixed part and weight, returning a correspondingly shorter body height. Rows
 * above keep their size, so the keyboard takes less of the screen.
 *
 * Ported from Noams-Morphe-Patches (MIT) `BottomRow.height`. The percentage is this patch's
 * option: that project reads it from its own settings screen, which this repo does not carry.
 */
internal val gboardSpaceBarRowHeightPatch = bytecodePatch(
    description = "Height of the keyboard row that holds the space bar.",
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(gboardPatchesExtensionCarrierPatch)

    val bottomRow by stringOption(
        key = "spaceBarRowHeight",
        title = "Space bar row height (%)",
        default = "90",
        description = "Share of Gboard's own space bar row height, 1-99, or \"stock\" to leave the " +
            "row as it is. The keyboard body shrinks by what the row gives up.",
    ) { value ->
        val text = value?.trim()?.lowercase()
        text == "stock" || text?.toIntOrNull()?.let { it in 1..99 } == true
    }

    execute {
        val text = bottomRow?.trim()?.lowercase() ?: "stock"
        if (text == "stock") return@execute
        val percent = text.toIntOrNull()
            ?: throw PatchException(
                "FAIL-CLOSED: unusable space bar row height '$bottomRow': use \"stock\" or 1-99",
            )
        if (percent !in 1..99) {
            throw PatchException(
                "FAIL-CLOSED: unusable space bar row height '$bottomRow': use \"stock\" or 1-99",
            )
        }

        val setter = resolveHeightSetter()
        if (setter.implementation?.registerCount ?: 0 <= 2) {
            throw PatchException("FAIL-CLOSED: ${setter.definingClass}->${setter.name} has no scratch register")
        }
        setter.addInstructions(
            0,
            "const/16 v0, 0x${percent.toString(16)}\n" +
                RuntimeCallEmitter.invoke(RuntimeCallId.BOTTOM_ROW_RUNTIME_HEIGHT, "p0, p1, v0") +
                "\nmove-result p1",
        )
    }
}

/**
 * Gboard's body-height setter: an instance `(I)V` that writes `LayoutParams.height` and applies
 * the parameters to the view.
 */
private fun BytecodePatchContext.resolveHeightSetter(): MutableMethod {
    val matches = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        if (classDef.type != SOFT_KEYBOARD_VIEW) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.returnType.toString() != "V") return@forEach
            if (method.accessFlags and AccessFlags.PRIVATE.value == 0) return@forEach
            if (method.parameterTypes.map { it.toString() } != listOf("I")) return@forEach
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            val writesHeight = instructions.any { instruction ->
                instruction.opcode == Opcode.IPUT &&
                    (instruction as? ReferenceInstruction)?.reference.let { reference ->
                        reference is FieldReference &&
                            reference.definingClass == LAYOUT_PARAMS &&
                            reference.name == "height" &&
                            reference.type == "I"
                    }
            }
            val applies = instructions.any { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    (instruction as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference &&
                            reference.definingClass == SOFT_KEYBOARD_VIEW &&
                            reference.name == "setLayoutParams"
                    }
            }
            if (writesHeight && applies) matches += classDef.type to method.name
        }
    }
    val (owner, name) = matches.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: expected exactly one $SOFT_KEYBOARD_VIEW height setter, " +
                "found ${matches.size}",
        )
    return mutableClass(owner).methods.single { method ->
        method.name == name &&
            method.returnType.toString() == "V" &&
            method.parameterTypes.map { it.toString() } == listOf("I")
    }
}

private const val SOFT_KEYBOARD_VIEW = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
private const val LAYOUT_PARAMS = "Landroid/view/ViewGroup\$LayoutParams;"

