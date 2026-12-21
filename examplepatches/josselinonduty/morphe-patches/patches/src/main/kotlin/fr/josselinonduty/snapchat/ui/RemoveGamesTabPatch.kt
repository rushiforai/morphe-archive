package fr.josselinonduty.snapchat.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import fr.josselinonduty.snapchat.core.FEATURES
import fr.josselinonduty.snapchat.core.featureFlagPatch
import fr.josselinonduty.snapchat.snapBytecodePatch

// There is no Games tab of its own: the center Camera tab takes a Games label and button from the
// LENSES slot of a plugin map. The slot's other reads are left alone, as the tab's view cannot be
// built without them.

private const val SNAP_BUTTON = "Lcom/snap/component/button/SnapButtonView;"

// Anchor: the enum of plugin slots, by its constant names.
object PluginSlotFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("MAPS", "DISCOVER", "SPOTLIGHT", "LENSES", "SNAPFEED_HINT"),
)

val removeGamesTabPatch = snapBytecodePatch(
    name = "Remove Games tab",
    description = "Removes the Games tab from the tab bar.",
) {
    dependsOn(featureFlagPatch("games_tab"))

    execute {
        val optional = keepCameraLabel(lensesSlot())
        removeGamesButton(optional)
    }
}

private fun BytecodePatchContext.lensesSlot(): FieldReference {
    val code = PluginSlotFingerprint.method.instructionList
    return code.drop(code.indexOfFirst { it.string == "LENSES" })
        .first { it.opcode == Opcode.SPUT_OBJECT }
        .reference()!!
}

/**
 * Hides the plugin from the Camera tab's label supplier, which then keeps the app's default label.
 *
 * @return the type of the optional values that the plugin hands out.
 */
private fun BytecodePatchContext.keepCameraLabel(lenses: FieldReference): String {
    // Anchor: the supplier that reads the slot and the app's default label.
    val method = Fingerprint(
        name = "invoke",
        returnType = "Ljava/lang/Object;",
        parameters = listOf(),
        custom = { candidate: Method, _ ->
            val code = candidate.instructionList
            code.any { it.reads(lenses) } &&
                code.any { it.calls("Landroid/content/Context;", "getString") } &&
                code.any { it.calls("Ljava/util/Map;", "get") }
        },
    ).method

    val code = method.instructionList
    val slot = code.first { it.reads(lenses) }.register

    // The label is the slot lookup that directly follows loading the default string.
    val (getString, lookup) = code.indices
        .filter { code[it].calls("Ljava/util/Map;", "get") }
        .filter { (code[it] as FiveRegisterInstruction).registerD == slot }
        .firstNotNullOfOrNull { lookup ->
            (lookup - 1 downTo maxOf(0, lookup - 4))
                .firstOrNull { code[it].calls("Landroid/content/Context;", "getString") }
                ?.let { it to lookup }
        } ?: error("Camera label lookup not found")
    // Without a plugin the app falls back to "", not to the default label.
    val blank = (lookup until code.size).firstOrNull { code[it].string == "" }
        ?: error("Empty label fallback not found")
    val optional = code.drop(lookup)
        .filter { it.opcode == Opcode.INVOKE_INTERFACE }
        .mapNotNull { it.reference<MethodReference>() }
        .first { it.parameterTypes.isEmpty() }
        .returnType

    // Edit from the end so that the earlier indices stay valid.
    method.replaceEmptyString(blank, "$FEATURES->gamesFallbackLabel()Ljava/lang/String;")
    method.hidePlugin(resultIndex = lookup + 1)
    // The default label's register may be reused before the fallback, so it is saved right away.
    val label = code[getString + 1].register
    method.addInstructions(
        getString + 2,
        "invoke-static/range { v$label .. v$label }, $FEATURES->setCameraLabel(Ljava/lang/String;)V",
    )
    return optional
}

private fun MutableMethod.replaceEmptyString(index: Int, supplier: String) {
    val register = instructionList[index].register
    removeInstruction(index)
    addInstructions(
        index,
        """
            invoke-static {}, $supplier
            move-result-object v$register
        """,
    )
}

private fun MutableMethod.hidePlugin(resultIndex: Int) {
    val plugin = instructionList[resultIndex].register
    addInstructions(
        resultIndex + 1,
        """
            invoke-static/range { v$plugin .. v$plugin }, $FEATURES->gamesPlugin(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$plugin
        """,
    )
}

/** Makes the plugin's optional icon look absent to the observer that turns it into a button. */
private fun BytecodePatchContext.removeGamesButton(optional: String) {
    val method = Fingerprint(
        name = "accept",
        returnType = "V",
        parameters = listOf("Ljava/lang/Object;"),
        custom = { candidate: Method, _ -> candidate.instructionList.presenceCheck(optional) != null },
    ).method

    val result = method.instructionList.presenceCheck(optional)!! + 1
    val present = method.instructionList[result].register
    method.addInstructions(
        result + 1,
        """
            invoke-static/range { v$present .. v$present }, $FEATURES->keepGamesButton(Z)Z
            move-result v$present
        """,
    )
}

/** Index of the "is present" call that guards the creation of a button from an [optional]. */
private fun List<Instruction>.presenceCheck(optional: String): Int? {
    val created = indexOfFirst {
        it.opcode == Opcode.NEW_INSTANCE && it.reference<TypeReference>()?.type == SNAP_BUTTON
    }
    if (created < 0) return null
    return (created - 1 downTo 0).firstOrNull { index ->
        val method = this[index].reference<MethodReference>() ?: return@firstOrNull false
        method.definingClass == optional && method.returnType == "Z" && method.parameterTypes.isEmpty()
    }
}

private val Method.instructionList: List<Instruction>
    get() = implementation?.instructions?.toList().orEmpty()

private val Instruction.register get() = (this as OneRegisterInstruction).registerA

private inline fun <reified T> Instruction.reference() = (this as? ReferenceInstruction)?.reference as? T

private val Instruction.string get() = reference<StringReference>()?.string

private fun Instruction.calls(definingClass: String, name: String) =
    reference<MethodReference>()?.let { it.definingClass == definingClass && it.name == name } == true

private fun Instruction.reads(field: FieldReference) =
    opcode == Opcode.SGET_OBJECT && reference<FieldReference>() == field
