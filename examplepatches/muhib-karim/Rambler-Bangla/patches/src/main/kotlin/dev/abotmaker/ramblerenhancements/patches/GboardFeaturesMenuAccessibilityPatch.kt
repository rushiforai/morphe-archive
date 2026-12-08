/*
 * Rambler Bangla - TalkBack Features Menu Accessibility Fix patch for Gboard.
 *
 * Ported and adapted from PixelBoard (Akshay Kadam, @Akshayykadam)
 * Repository: https://github.com/Akshayykadam/PixelBoard
 * Licensed under the GNU General Public License v3.0 (GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ACCESSIBILITY_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/GboardFeaturesMenuAccessibilityRuntime;"
private const val ON_INFLATE_HOOK_METHOD = "onAccessPointsPanelInflated"
private const val ON_INFLATE_HOOK_DESCRIPTOR =
    "$ACCESSIBILITY_RUNTIME_TYPE->$ON_INFLATE_HOOK_METHOD(Landroid/view/View;)V"
private const val ON_VISIBILITY_HOOK_METHOD = "onAccessPointsPanelVisibilityChanged"
private const val ON_VISIBILITY_HOOK_DESCRIPTOR =
    "$ACCESSIBILITY_RUNTIME_TYPE->$ON_VISIBILITY_HOOK_METHOD(Landroid/view/View;I)V"

private val ACCESS_POINTS_PANEL_INFLATE_CLASSES = listOf(
    "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;",
    "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanel;",
    "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelViewPage;",
)

private val ACCESS_POINTS_PANEL_VISIBILITY_CLASSES = listOf(
    "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;",
    "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanel;",
    "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelViewPage;",
)

internal val gboardFeaturesMenuAccessibilityBytecodePatch = bytecodePatch(
    description = "Fix TalkBack accessibility pane title, window-state event, and initial focus when opening Gboard's features menu.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch)

    execute {
        var inflateTargetsMatched = 0
        for (classType in ACCESS_POINTS_PANEL_INFLATE_CLASSES) {
            val method = findPanelMethodOrNull(
                classType = classType,
                methodName = "onFinishInflate",
                parameterTypes = emptyList(),
                returnType = "V",
            ) ?: continue
            if (installAccessPointsInflateHook(method) || method.hasHook(ON_INFLATE_HOOK_DESCRIPTOR)) {
                inflateTargetsMatched++
            }
        }

        var visibilityTargetsMatched = 0
        for (classType in ACCESS_POINTS_PANEL_VISIBILITY_CLASSES) {
            val method = findPanelMethodOrNull(
                classType = classType,
                methodName = "onVisibilityChanged",
                parameterTypes = listOf("Landroid/view/View;", "I"),
                returnType = "V",
            ) ?: continue
            if (installAccessPointsVisibilityHook(method) || method.hasHook(ON_VISIBILITY_HOOK_DESCRIPTOR)) {
                visibilityTargetsMatched++
            }
        }

        if (inflateTargetsMatched == 0 || visibilityTargetsMatched == 0) {
            throw PatchException(
                "FAIL-CLOSED: Expected AccessPointsPanel* inflate and visibility hooks " +
                    "(matched inflate=$inflateTargetsMatched, visibility=$visibilityTargetsMatched)",
            )
        }
    }
}

@Suppress("unused")
val gboardFeaturesMenuAccessibilityPatch = bytecodePatch(
    name = "TalkBack Features Menu Fix",
    description = "Fixes TalkBack accessibility focus and window-state announcements when " +
        "opening Gboard's 4-square features menu (AccessPointsPanel) by setting a pane title " +
        "and moving accessibility focus to the first actionable tool button (ported from " +
        "PixelBoard, GPL-3.0). Verified on Gboard 18.5.4 (current GboardWu target); newer " +
        "versions are best-effort and unverified.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        gboardFeaturesMenuAccessibilityResourcePatch,
        gboardFeaturesMenuAccessibilityBytecodePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(
            RamblerFeature.ACCESSIBILITY_MENU_FIX,
        )
    }
}

internal fun installAccessPointsInflateHook(method: MutableMethod): Boolean {
    val impl = method.implementation ?: return false
    val instructions = impl.instructions.toList()
    if (method.hasHook(ON_INFLATE_HOOK_DESCRIPTOR)) return false
    if (AccessFlags.STATIC.isSet(method.accessFlags)) return false

    val returnIndices = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_VOID }
    if (returnIndices.isEmpty()) return false

    // Instance method onFinishInflate()V has 1 parameter register: p0 = this (View).
    val p0Reg = impl.registerCount - 1
    if (p0Reg < 0) return false
    val lastReturn = returnIndices.last()
    val p0Clobbered = (0 until lastReturn).any { idx -> instructions[idx].writesRegister(p0Reg) }
    if (p0Clobbered) return false

    // /range invoke is valid for any register index (0..65535) and needs zero scratch registers.
    for (returnIdx in returnIndices.asReversed()) {
        method.addInstructions(
            returnIdx,
            "invoke-static/range {p0 .. p0}, $ON_INFLATE_HOOK_DESCRIPTOR",
        )
    }
    return true
}

internal fun installAccessPointsVisibilityHook(method: MutableMethod): Boolean {
    val impl = method.implementation ?: return false
    val instructions = impl.instructions.toList()
    if (method.hasHook(ON_VISIBILITY_HOOK_DESCRIPTOR)) return false
    if (AccessFlags.STATIC.isSet(method.accessFlags)) return false

    val returnIndices = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_VOID }
    if (returnIndices.isEmpty()) return false

    // Instance method onVisibilityChanged(Landroid/view/View;I)V has 3 parameter registers:
    //   p0 = this (AccessPointsPanel* View)
    //   p1 = changedView (Landroid/view/View;) -- NOTE: R8 reuses p1 for isShown()Z on 18.5.4!
    //   p2 = visibility (I)
    val localCount = impl.registerCount - 3
    if (localCount < 0) return false
    val p0Reg = localCount
    val p2Reg = localCount + 2

    val lastReturn = returnIndices.last()
    val p0OrP2ClobberedBeforeReturn = (0 until lastReturn).any { idx ->
        val insn = instructions[idx]
        insn.writesRegister(p0Reg) || insn.writesRegister(p2Reg)
    }

    if (!p0OrP2ClobberedBeforeReturn) {
        val snippet = buildVisibilityCallSnippet(p0Reg, p2Reg, localCount) ?: return false
        for (returnIdx in returnIndices.asReversed()) {
            method.addInstructions(returnIdx, snippet)
        }
        return true
    }

    // Fallback if a future R8 build reuses p0/p2 later in the method: invoke right after invoke-super.
    val superIdx = instructions.indexOfFirst { insn ->
        (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onVisibilityChanged"
    }
    if (superIdx < 0) return false
    val clobberedBeforeSuper = (0..superIdx).any { idx ->
        val insn = instructions[idx]
        insn.writesRegister(p0Reg) || insn.writesRegister(p2Reg)
    }
    if (clobberedBeforeSuper || p0Reg > 15 || p2Reg > 15) return false

    method.addInstructions(
        superIdx + 1,
        "invoke-static {p0, p2}, $ON_VISIBILITY_HOOK_DESCRIPTOR",
    )
    return true
}

private fun buildVisibilityCallSnippet(p0Reg: Int, p2Reg: Int, localCount: Int): String? {
    if (p0Reg <= 15 && p2Reg <= 15) {
        return "invoke-static {p0, p2}, $ON_VISIBILITY_HOOK_DESCRIPTOR"
    }
    // Right before return-void, local registers v0 and v1 are dead and safe to copy p0/p2 into.
    if (localCount >= 2) {
        return """
            move-object/from16 v0, p0
            move/from16 v1, p2
            invoke-static {v0, v1}, $ON_VISIBILITY_HOOK_DESCRIPTOR
        """.trimIndent()
    }
    return null
}

private fun BytecodePatchContext.findPanelMethodOrNull(
    classType: String,
    methodName: String,
    parameterTypes: List<String>,
    returnType: String,
): MutableMethod? {
    val mutableClass = mutableClassDefByOrNull(classType) ?: return null
    return mutableClass.methods.firstOrNull { method ->
        method.name == methodName &&
            method.returnType == returnType &&
            method.parameterTypes.map { it.toString() } == parameterTypes
    }
}

private fun MutableMethod.hasHook(descriptor: String): Boolean =
    implementation?.instructions?.any { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == descriptor
    } == true

private fun Instruction.writesRegister(reg: Int): Boolean {
    if (this !is OneRegisterInstruction) return false
    if (opcode.setsRegister() && registerA == reg) return true
    if (opcode.setsWideRegister() && registerA == reg - 1) return true
    return false
}
