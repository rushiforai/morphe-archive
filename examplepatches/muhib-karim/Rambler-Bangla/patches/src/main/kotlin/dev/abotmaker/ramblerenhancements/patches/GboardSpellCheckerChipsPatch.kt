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
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TEXT_SERVICES_MANAGER_TYPE = "Landroid/view/textservice/TextServicesManager;"
private const val SPELL_CHECKER_TOGGLE_METHOD = "isSpellCheckerChipsEnabled"

internal val gboardSpellCheckerChipsBytecodePatch = bytecodePatch(
    description = "Enforce modern inline spell checker suggestion chips and add-to-dictionary UI across Android 12+ devices.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch)
    execute {
        val spellCheckerType = findSpellCheckerUtilityClassType()
            ?: failPatch("FAIL-CLOSED: Could not locate Gboard spell checker utility class owning ($TYPE_CONTEXT$TEXT_SERVICES_MANAGER_TYPE)Z")
        val spellCheckerClass = mutableClassDefBy(spellCheckerType)
        val compatMethod = spellCheckerClass.methods.singleOrNull { it.matchesSig(params = listOf(TYPE_CONTEXT, TEXT_SERVICES_MANAGER_TYPE), returnType = "Z", static = true) }
            ?: failPatch("FAIL-CLOSED: Could not uniquely resolve ($TYPE_CONTEXT$TEXT_SERVICES_MANAGER_TYPE)Z in $spellCheckerType")
        installSpellCheckerCompatHook(compatMethod)

        val inlineMatches = spellCheckerClass.methods.filter { it.matchesSig(params = listOf(TYPE_CONTEXT), returnType = "Z", static = true) }.mapNotNull { method ->
            method.insns.firstNotNullOfOrNull { if (it.isInvokeStatic()) it.methodRefIf(spellCheckerClass.type, params = listOf(TYPE_CONTEXT), returnType = "Z")?.takeIf { r -> r.name != method.name } else null }
                ?.let { method to it }
        }
        val (inlineMethod, delegateMethodRef) = inlineMatches.singleOrNull()
            ?: failPatch("FAIL-CLOSED: Expected exactly 1 inline spell checker gate method in $spellCheckerType, found ${inlineMatches.size}")
        installSpellCheckerInlineHook(inlineMethod, delegateMethodRef)
    }
}

@Suppress("unused")
val gboardSpellCheckerChipsPatch = ramblerFeaturePatch(
    name = "Inline Spell Checker Chips",
    description = "Enables Gboard's modern inline spell checker suggestion chips and add-to-dictionary UI across all Android 12+ devices with a live Settings toggle (ported from PixelBoard, GPL-3.0). Verified on Gboard 18.5.4 (current GboardWu target); newer versions are best-effort and unverified.",
    feature = RamblerFeature.SPELL_CHECKER_CHIPS, gboardSpellCheckerChipsResourcePatch, gboardSpellCheckerChipsBytecodePatch,
)

private fun MutableMethod.prepareSpellCheckerHook(minLocals: Int) = run {
    val impl = requireImpl("FAIL-CLOSED: $definingClass->$name")
    val firstInsn = impl.instructions.firstOrNull() ?: failPatch("FAIL-CLOSED: $definingClass->$name is empty")
    if (hasMethodCall(FLAG_RUNTIME_TYPE, SPELL_CHECKER_TOGGLE_METHOD)) return@run null
    val localCount = localRegisterCount()
    if (localCount < minLocals) failPatch("FAIL-CLOSED: Insufficient local register headroom ($localCount < $minLocals) in $definingClass->$name (registerCount=${impl.registerCount})")
    firstInsn
}

internal fun installSpellCheckerCompatHook(method: MutableMethod): Boolean {
    val firstInsn = method.prepareSpellCheckerHook(minLocals = 2) ?: return false
    method.addInstructionsWithLabels(
        0, "invoke-static {}, $FLAG_RUNTIME_TYPE->$SPELL_CHECKER_TOGGLE_METHOD()Z\nmove-result v0\nif-eqz v0, :rambler_spell_chips_stock\nsget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I\nconst/16 v1, 0x1f\nif-lt v0, v1, :rambler_spell_chips_stock\nconst/4 v0, 0x1\nreturn v0",
        ExternalLabel("rambler_spell_chips_stock", firstInsn),
    )
    return true
}

internal fun installSpellCheckerInlineHook(method: MutableMethod, delegateMethodRef: MethodReference): Boolean {
    val firstInsn = method.prepareSpellCheckerHook(minLocals = 1) ?: return false
    method.addInstructionsWithLabels(
        0, "invoke-static {}, $FLAG_RUNTIME_TYPE->$SPELL_CHECKER_TOGGLE_METHOD()Z\nmove-result v0\nif-eqz v0, :rambler_spell_chips_inline_stock\ninvoke-static/range {p0 .. p0}, ${delegateMethodRef.definingClass}->${delegateMethodRef.name}($TYPE_CONTEXT)Z\nmove-result v0\nreturn v0",
        ExternalLabel("rambler_spell_chips_inline_stock", firstInsn),
    )
    return true
}

private fun BytecodePatchContext.findSpellCheckerUtilityClassType(): String? =
    RamblerDynamicResolver.dexIndex(this).classesByParamType(TEXT_SERVICES_MANAGER_TYPE).filter { cls ->
        cls.methods.any { it.matchesSig(params = listOf(TYPE_CONTEXT, TEXT_SERVICES_MANAGER_TYPE), returnType = "Z", static = true) }
    }.map { it.type }.singleOrNull()
