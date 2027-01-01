package dev.mozkey.panta.patches.keys

import com.akshaykadam.pixelboard.patches.gboard.shared.hasStringConstants
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.Constants.PANTA_FULL_RELEASES
import com.akshaykadam.pixelboard.patches.shared.addInstruction
import com.akshaykadam.pixelboard.patches.shared.bytecodePatch
import com.akshaykadam.pixelboard.patches.shared.replaceInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.mozkey.panta.patches.extension.pantaExtensionCarrierPatch

private const val FOLDER = "kb_def"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val FOLDER_REF = "Ldev/mozkey/bridge/KeyDefs;->folder($CONTEXT_TYPE)$STRING_TYPE"

/** Gboard has the name in one more place, where it clears folders of its old versions. */
private fun Method.opensKeyDefs() = hasStringConstants(FOLDER) && !hasStringConstants("mozc.data")

/**
 * Gboard keeps the keys it has read from its XML files, and reads them anew only when its own version
 * changes. Without this, keys changed by a patch stay as they were after patching the same Gboard again.
 */
internal val pantaKeyDefCachePatch = bytecodePatch(
    description = "Read the keys anew after each install.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(pantaExtensionCarrierPatch)

    execute {
        val method = mutableClassDefByOrNull { it.methods.any(Method::opensKeyDefs) }
            ?.methods?.firstOrNull { it.opensKeyDefs() }
        if (method == null) {
            check(packageMetadata.versionName !in PANTA_FULL_RELEASES) { "Gboard's store of keys not found" }
            return@execute
        }
        val instructions = method.implementation!!.instructions
        val at = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == FOLDER
        }
        val name = (instructions[at] as OneRegisterInstruction).registerA
        // Next comes new Store(context, name, versions).
        val open = instructions[at + 1]
        val types = ((open as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes.orEmpty()
        check(types.map { it.toString() }.take(2) == listOf(CONTEXT_TYPE, STRING_TYPE)) {
            "Gboard's store of keys is opened in another way"
        }
        val context = (open as FiveRegisterInstruction).registerD
        method.replaceInstruction(at, "invoke-static/range {v$context .. v$context}, $FOLDER_REF")
        method.addInstruction(at + 1, "move-result-object v$name")
    }
}
