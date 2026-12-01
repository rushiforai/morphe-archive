package dev.jason.gboardpatches.patches.gboard.features.spellchecker

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.shared.Constants

// Ported from smartworldarafath/Gboard_Pro's Spell Checker Chips patch. Two gates hide the
// inline suggestion chips: a build-version check on the platform spell checker, and a wrapper
// that re-asks the same question. Both are forced open; nothing device-specific is assumed.
private const val CONTEXT = "Landroid/content/Context;"
private const val TEXT_SERVICES = "Landroid/view/textservice/TextServicesManager;"

private val SUPPORT_SIGNATURE = listOf(CONTEXT, TEXT_SERVICES)

val gboardSpellCheckerChipsPatch = bytecodePatch(
    name = "Spell Checker Chips",
    description = "Keeps the inline spell-checker suggestion chips and the add-to-dictionary " +
        "row enabled, including on builds where Gboard hides them behind a platform check.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        val spellCheckerType = classDefByOrNull { classDef ->
            classDef.methods.any { method ->
                method.parameterTypes == SUPPORT_SIGNATURE && method.returnType == "Z"
            }
        } ?: throw PatchException("No spell checker utility class exposes a support check")

        val utility = mutableClassDefBy(spellCheckerType)
        val supportCheck = utility.methods.first { method ->
            method.parameterTypes == SUPPORT_SIGNATURE && method.returnType == "Z"
        }
        val supportBody = supportCheck.implementation
            ?: throw PatchException("Spell checker support check has no body")
        val supportFirst = supportBody.instructions.first()
        if (supportBody.registerCount < 2) {
            throw PatchException("Spell checker support check has no scratch registers")
        }
        val supportPatched = supportBody.instructions.take(3).any { it.opcode.name.startsWith("IF_") }
        if (!supportPatched) {
            supportCheck.addInstructionsWithLabels(
                0,
                """
                    sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                    const/16 v1, 0x1f
                    if-lt v0, v1, :jasondev_spell_supported
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("jasondev_spell_supported", supportFirst),
            )
        }

        val contextChecks = utility.methods.filter { method ->
            method.parameterTypes == listOf(CONTEXT) && method.returnType == "Z"
        }
        var chipsCheck: com.android.tools.smali.dexlib2.iface.reference.MethodReference? = null
        var chipsMethod = contextChecks.firstOrNull { method ->
            val body = method.implementation ?: return@firstOrNull false
            chipsCheck = body.instructions.mapNotNull { instruction ->
                (instruction as? ReferenceInstruction)?.reference as? MethodReference
            }.firstOrNull { reference ->
                reference.definingClass == utility.type &&
                    reference.parameterTypes == listOf(CONTEXT) &&
                    reference.returnType == "Z"
            }
            chipsCheck != null
        } ?: throw PatchException("No spell checker chips gate calls back into its own class")

        val target = chipsCheck ?: throw PatchException("Chips gate target was lost")
        val chipsBody = chipsMethod.implementation ?: throw PatchException("Chips gate has no body")
        if (chipsBody.registerCount < 1) throw PatchException("Chips gate has no scratch register")
        val alreadyForwarded = chipsBody.instructions.take(3).lastOrNull()?.opcode?.name?.startsWith("RETURN") == true
        if (!alreadyForwarded) {
            chipsMethod.addInstructions(
                0,
                """
                    invoke-static {p0}, ${target.definingClass}->${target.name}($CONTEXT)Z
                    move-result v0
                    return v0
                """.trimIndent(),
            )
        }
    }
}