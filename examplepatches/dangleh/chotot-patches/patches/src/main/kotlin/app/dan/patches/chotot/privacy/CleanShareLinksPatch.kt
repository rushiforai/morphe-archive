package app.dan.patches.chotot.privacy

import app.dan.patches.chotot.settings.EXTENSION_PACKAGE
import app.dan.patches.chotot.settings.settingsPatch
import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val SHARE_LINKS = "$EXTENSION_PACKAGE/ShareLinks;"
private const val INTENT = "Landroid/content/Intent;"
private const val CLIP_DATA = "Landroid/content/ClipData;"

/** A framework call to redirect, and the static extension method that replaces it. */
private class Redirect(
    val opcode: Opcode,
    val definingClass: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
) {
    // Instance calls become static calls that take the receiver as the first argument.
    val replacement = ImmutableMethodReference(
        SHARE_LINKS,
        name,
        if (opcode == Opcode.INVOKE_VIRTUAL) listOf(definingClass) + parameters else parameters,
        returnType,
    )

    fun matches(ref: MethodReference) =
        ref.definingClass == definingClass && ref.name == name &&
            ref.returnType == returnType && ref.parameterTypes.map { it.toString() } == parameters
}

private val redirects = listOf(
    Redirect(Opcode.INVOKE_VIRTUAL, INTENT, "putExtra", listOf("Ljava/lang/String;", "Ljava/lang/String;"), INTENT),
    Redirect(Opcode.INVOKE_VIRTUAL, INTENT, "putExtra", listOf("Ljava/lang/String;", "Ljava/lang/CharSequence;"), INTENT),
    Redirect(Opcode.INVOKE_STATIC, CLIP_DATA, "newPlainText", listOf("Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;"), CLIP_DATA),
)

private fun rangeOf(opcode: Opcode) = when (opcode) {
    Opcode.INVOKE_VIRTUAL -> Opcode.INVOKE_VIRTUAL_RANGE
    Opcode.INVOKE_STATIC -> Opcode.INVOKE_STATIC_RANGE
    else -> error("unsupported $opcode")
}

// Facebook share dialog: ShareLinkContent.Builder.setContentUrl(Uri).
private object FacebookSetContentUrlFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/share/model/ShareContent\$Builder;",
    name = "setContentUrl",
    parameters = listOf("Landroid/net/Uri;"),
)

/** App code only: Chợ Tốt packages and R8's top-level (no package) classes. */
private fun isAppClass(type: String) =
    type.startsWith("Lcom/chotot/") || type.startsWith("Lcom/carousell/") || type.indexOf('/') < 0

@Suppress("unused")
val cleanShareLinksPatch = bytecodePatch(
    name = "Clean share links",
    description = "Removes tracking parameters (utm_*, fbclid, ...) from links the app shares " +
        "or copies. Ad links become https://www.chotot.com/<id>.htm. Switchable in 'Cài đặt patch'.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(settingsPatch)

    execute {
        var rewritten = 0

        // Find call sites on the immutable classes first, then mutate only the classes that need it.
        val targets = mutableListOf<String>()
        classDefForEach { classDef ->
            if (!isAppClass(classDef.type)) return@classDefForEach
            val hit = classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && redirects.any { r ->
                        (insn.opcode == r.opcode || insn.opcode == rangeOf(r.opcode)) && r.matches(ref)
                    }
                } == true
            }
            if (hit) targets += classDef.type
        }

        targets.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val implementation = method.implementation ?: return@forEach
                implementation.instructions.toList().forEachIndexed { index, insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                    val redirect = redirects.firstOrNull { r ->
                        (insn.opcode == r.opcode || insn.opcode == rangeOf(r.opcode)) && r.matches(ref)
                    } ?: return@forEachIndexed

                    // Same registers, same order: only the opcode and target change.
                    val replacement = when (insn) {
                        is Instruction35c -> BuilderInstruction35c(
                            Opcode.INVOKE_STATIC, insn.registerCount,
                            insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG,
                            redirect.replacement,
                        )
                        is Instruction3rc -> BuilderInstruction3rc(
                            Opcode.INVOKE_STATIC_RANGE, insn.startRegister, insn.registerCount,
                            redirect.replacement,
                        )
                        else -> return@forEachIndexed
                    }
                    method.replaceInstruction(index, replacement)
                    rewritten++
                }
            }
        }

        if (rewritten == 0) throw IllegalStateException("No share call sites found")

        FacebookSetContentUrlFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $SHARE_LINKS->cleanUri(Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object p1
            """,
        )
    }
}
