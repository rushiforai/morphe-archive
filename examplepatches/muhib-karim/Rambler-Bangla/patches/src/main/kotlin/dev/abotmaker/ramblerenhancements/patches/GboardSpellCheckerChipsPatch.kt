/*
 * Rambler Bangla - Inline Spell Checker Chips patch for Gboard.
 *
 * Ported and adapted from PixelBoard (Akshay Kadam, @Akshayykadam)
 * Repository: https://github.com/Akshayykadam/PixelBoard
 * Licensed under the GNU General Public License v3.0 (GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val TEXT_SERVICES_MANAGER_TYPE = "Landroid/view/textservice/TextServicesManager;"
private const val SPELL_CHECKER_TOGGLE_METHOD = "isSpellCheckerChipsEnabled"

internal val gboardSpellCheckerChipsBytecodePatch = bytecodePatch(
    description = "Enforce modern inline spell checker suggestion chips and add-to-dictionary UI across Android 12+ devices.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch)

    execute {
        val spellCheckerType = findSpellCheckerUtilityClassType()
            ?: throw PatchException(
                "FAIL-CLOSED: Could not locate Gboard spell checker utility class " +
                    "owning ($CONTEXT_TYPE$TEXT_SERVICES_MANAGER_TYPE)Z",
            )
        val spellCheckerClass = mutableClassDefBy(spellCheckerType)

        // Method 1: System spell checker compatibility check (Llnz;->cV in Gboard 18.5.4)
        // Signature: (Landroid/content/Context;Landroid/view/textservice/TextServicesManager;)Z
        val compatMethod = spellCheckerClass.methods.singleOrNull { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.map { it.toString() } ==
                listOf(CONTEXT_TYPE, TEXT_SERVICES_MANAGER_TYPE) &&
                method.returnType == "Z"
        } ?: throw PatchException(
            "FAIL-CLOSED: Could not uniquely resolve ($CONTEXT_TYPE$TEXT_SERVICES_MANAGER_TYPE)Z " +
                "in $spellCheckerType",
        )
        installSpellCheckerCompatHook(compatMethod)

        // Method 2: Inline chips enablement check (Llnz;->cZ delegating to Llnz;->da in 18.5.4)
        val contextStaticMethods = spellCheckerClass.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.map { it.toString() } == listOf(CONTEXT_TYPE) &&
                method.returnType == "Z"
        }

        val inlineMatches = mutableListOf<Pair<MutableMethod, MethodReference>>()
        for (method in contextStaticMethods) {
            val instructions = method.implementation?.instructions ?: continue
            val delegateRef = instructions.firstNotNullOfOrNull { instruction ->
                if (instruction.opcode != Opcode.INVOKE_STATIC &&
                    instruction.opcode != Opcode.INVOKE_STATIC_RANGE
                ) {
                    return@firstNotNullOfOrNull null
                }
                val methodRef = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@firstNotNullOfOrNull null
                if (methodRef.definingClass == spellCheckerClass.type &&
                    methodRef.name != method.name &&
                    methodRef.parameterTypes.map { it.toString() } == listOf(CONTEXT_TYPE) &&
                    methodRef.returnType == "Z"
                ) {
                    methodRef
                } else {
                    null
                }
            }
            if (delegateRef != null) {
                inlineMatches += method to delegateRef
            }
        }

        val (inlineMethod, delegateMethodRef) = inlineMatches.singleOrNull()
            ?: throw PatchException(
                "FAIL-CLOSED: Expected exactly 1 inline spell checker gate method in " +
                    "$spellCheckerType, found ${inlineMatches.size}",
            )
        installSpellCheckerInlineHook(inlineMethod, delegateMethodRef)
    }
}

@Suppress("unused")
val gboardSpellCheckerChipsPatch = bytecodePatch(
    name = "Inline Spell Checker Chips",
    description = "Enables Gboard's modern inline spell checker suggestion chips and " +
        "add-to-dictionary UI across all Android 12+ devices with a live Settings toggle " +
        "(ported from PixelBoard, GPL-3.0). Verified on Gboard 18.5.4 (current GboardWu " +
        "target); newer versions are best-effort and unverified.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        gboardSpellCheckerChipsResourcePatch,
        gboardSpellCheckerChipsBytecodePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.SPELL_CHECKER_CHIPS)
    }
}

internal fun installSpellCheckerCompatHook(method: MutableMethod): Boolean {
    val impl = method.implementation
        ?: throw PatchException("FAIL-CLOSED: ${method.definingClass}->${method.name} has no body")
    val instructions = impl.instructions.toList()
    val firstInsn = instructions.firstOrNull()
        ?: throw PatchException("FAIL-CLOSED: ${method.definingClass}->${method.name} is empty")
    if (method.hasSpellCheckerChipsHook()) return false

    val localCount = method.localRegisterCount()
    if (localCount < 2) {
        throw PatchException(
            "FAIL-CLOSED: Insufficient local register headroom ($localCount < 2) in " +
                "${method.definingClass}->${method.name} (registerCount=${impl.registerCount})",
        )
    }

    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $FLAG_RUNTIME_TYPE->$SPELL_CHECKER_TOGGLE_METHOD()Z
            move-result v0
            if-eqz v0, :rambler_spell_chips_stock
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1f
            if-lt v0, v1, :rambler_spell_chips_stock
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
        ExternalLabel("rambler_spell_chips_stock", firstInsn),
    )
    return true
}

internal fun installSpellCheckerInlineHook(
    method: MutableMethod,
    delegateMethodRef: MethodReference,
): Boolean {
    val impl = method.implementation
        ?: throw PatchException("FAIL-CLOSED: ${method.definingClass}->${method.name} has no body")
    val instructions = impl.instructions.toList()
    val firstInsn = instructions.firstOrNull()
        ?: throw PatchException("FAIL-CLOSED: ${method.definingClass}->${method.name} is empty")
    if (method.hasSpellCheckerChipsHook()) return false

    // Verify at least 1 free local register (v0) and use /range for p0 so any p0 index is valid.
    val localCount = method.localRegisterCount()
    if (localCount < 1) {
        throw PatchException(
            "FAIL-CLOSED: Insufficient local register headroom ($localCount < 1) in " +
                "${method.definingClass}->${method.name} (registerCount=${impl.registerCount})",
        )
    }

    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $FLAG_RUNTIME_TYPE->$SPELL_CHECKER_TOGGLE_METHOD()Z
            move-result v0
            if-eqz v0, :rambler_spell_chips_inline_stock
            invoke-static/range {p0 .. p0}, ${delegateMethodRef.definingClass}->${delegateMethodRef.name}($CONTEXT_TYPE)Z
            move-result v0
            return v0
        """.trimIndent(),
        ExternalLabel("rambler_spell_chips_inline_stock", firstInsn),
    )
    return true
}

private fun BytecodePatchContext.findSpellCheckerUtilityClassType(): String? {
    val matches = mutableListOf<String>()
    classDefForEach { cls ->
        val hasTarget = cls.methods.any { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.map { it.toString() } ==
                listOf(CONTEXT_TYPE, TEXT_SERVICES_MANAGER_TYPE) &&
                method.returnType == "Z"
        }
        if (hasTarget) {
            matches += cls.type
        }
    }
    return matches.singleOrNull()
}

private fun MutableMethod.hasSpellCheckerChipsHook(): Boolean =
    implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == FLAG_RUNTIME_TYPE && ref.name == SPELL_CHECKER_TOGGLE_METHOD
    } == true

private fun MutableMethod.localRegisterCount(): Int {
    val impl = implementation ?: return 0
    val receiverWords = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { type ->
        val desc = type.toString()
        if (desc == "J" || desc == "D") 2 else 1
    }
    return impl.registerCount - (receiverWords + paramWords)
}
