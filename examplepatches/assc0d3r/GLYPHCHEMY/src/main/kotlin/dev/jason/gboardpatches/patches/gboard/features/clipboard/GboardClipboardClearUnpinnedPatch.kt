package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release

// Ported from vortexnode/GboardSamsung's Clipboard header work. The stock 18.8.1 clipboard
// keyboard owns its RecyclerView as a plain field, so the button is re-synced whenever the
// keyboard builds its views and whenever the panel refreshes; the shared runtime decides where
// the trash sits and deletes only items whose item_type is unpinned.
private const val CLIPBOARD_KEYBOARD =
    "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;"

private val REFRESH_TARGETS = listOf(
    "at" to emptyList<String>(),
    "l" to listOf("Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;"),
)

val gboardClipboardClearUnpinnedPatch = bytecodePatch(
    name = "Clear Unpinned Clipboard Button",
    description = "Adds a trash button to the clipboard header that deletes every unpinned " +
        "clipboard item in one tap and keeps pinned items. Off by default.",
    // The header button deletes clipboard items, so it is opt-in: the description has always said
    // so, and the patch now matches it.
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        val keyboard = mutableClassDefBy(CLIPBOARD_KEYBOARD)
        keyboard.instanceFields.firstOrNull { it.type.endsWith("RecyclerView;") }
            ?: throw PatchException("$CLIPBOARD_KEYBOARD no longer owns a RecyclerView field")

        var hooked = 0
        for ((name, parameters) in REFRESH_TARGETS) {
            val method = keyboard.methods.singleOrNull { candidate ->
                candidate.name == name &&
                    candidate.parameterTypes.map { it.toString() } == parameters &&
                    candidate.returnType == "V"
            } ?: continue
            val instructions = method.implementation?.instructions ?: continue
            val alreadyHooked = instructions.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.name == "syncFromKeyboard"
            }
            if (alreadyHooked) continue
            val last = instructions.count() - 1
            if (last < 0) continue
            // p0 sits above v15 in these register-heavy methods, so the wide form is required.
            val call = RuntimeAbiCatalog.abi(RuntimeCallId.CLIPBOARD_CLEAR_ALL_RUNTIME_SYNC).reference
            method.addInstructions(last, "invoke-static/range {p0 .. p0}, $call")
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("$CLIPBOARD_KEYBOARD has no refresh method to place the button in")
        }
    }
}
