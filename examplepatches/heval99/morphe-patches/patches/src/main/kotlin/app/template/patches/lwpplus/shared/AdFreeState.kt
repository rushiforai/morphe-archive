package app.template.patches.lwpplus.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_LWPPLUS
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The static field each constant of the enum whose <clinit> is [this] is stored in: the first
 * sput-object to a field of the enum's own type after the constant's name string. Never pinned to
 * R8 field names.
 */
internal fun MutableMethod.enumConstantFields(): Map<String, FieldReference> {
    val insns = implementation?.instructions?.toList()
        ?: throw PatchException("$definingClass-><clinit> has no implementation")
    val fields = mutableMapOf<String, FieldReference>()
    insns.forEachIndexed { index, insn ->
        val name = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ?: return@forEachIndexed
        val field = (index + 1 until insns.size).firstNotNullOfOrNull { next ->
            val reference = (insns[next] as? ReferenceInstruction)?.reference as? FieldReference
            reference?.takeIf {
                insns[next].opcode == Opcode.SPUT_OBJECT && it.definingClass == definingClass && it.type == definingClass
            }
        } ?: throw PatchException("$definingClass-><clinit>: no constant field stored after \"$name\"")
        fields[name] = field
    }
    return fields
}

/**
 * Points the static fields of the constants [aliases] (enum constant names) at the [target]
 * constant's instance, at the end of the enum's <clinit>. The constants themselves, values(),
 * valueOf() and every ordinal stay as they are; only code that loads one of those fields gets the
 * target instance instead.
 */
internal fun MutableMethod.aliasEnumConstants(target: String, aliases: List<String>) {
    val fields = enumConstantFields()
    val targetField = fields[target] ?: throw PatchException("$definingClass-><clinit> has no \"$target\" constant")
    val aliasFields = aliases.map { fields[it] ?: throw PatchException("$definingClass-><clinit> has no \"$it\" constant") }

    val insns = implementation!!.instructions.toList()
    val returnAt = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnAt != insns.lastIndex) throw PatchException("$definingClass-><clinit> does not end with its only return-void")
    requireNoBranchTargetAt(returnAt, "the enum constant alias")
    // Every register is dead at the final return-void, so v0 is free (the <clinit> uses several).
    addInstructionsChecked(
        returnAt,
        buildString {
            appendLine("sget-object v0, ${targetField.definingClass}->${targetField.name}:${targetField.type}")
            aliasFields.forEach { appendLine("sput-object v0, ${it.definingClass}->${it.name}:${it.type}") }
        },
    )
}

/**
 * The ad-free state both "Disable ads" and "Enable Premium" need (each works on its own; Morphe runs
 * this once when both are selected).
 *
 * The app keeps its ad state (Loading / Donated / NotDonated) in one LiveData. It starts as Loading
 * (read once, by the LiveData's holder <clinit>), and the merged-lambda decision code writes either
 * NotDonated (no purchase: it then also starts the ad SDKs) or Donated (purchase found, but only when
 * the app's own signing-certificate check passes, which it never does on a patched build). Field
 * cross references (3.83): the Loading field is read only by that <clinit>, the NotDonated field only
 * by the writer. Aliasing both fields to the Donated instance therefore makes every value the
 * LiveData ever holds Donated, whatever the purchase state or the certificate check says. Donated is
 * what the app's own display decision maps to "don't show ads", and the full-screen ad and consent
 * path skips on it. The certificate check itself is not touched (it also gates extra crash data).
 */
internal val adFreeStatePatch = bytecodePatch(
    description = "Keeps LWP+ in its ad-free state.",
) {
    compatibleWith(COMPATIBILITY_LWPPLUS)

    execute {
        AdStateEnumFingerprint.method.aliasEnumConstants(
            target = AD_STATE_DONATED,
            aliases = listOf(AD_STATE_LOADING, AD_STATE_NOT_DONATED),
        )
    }
}
