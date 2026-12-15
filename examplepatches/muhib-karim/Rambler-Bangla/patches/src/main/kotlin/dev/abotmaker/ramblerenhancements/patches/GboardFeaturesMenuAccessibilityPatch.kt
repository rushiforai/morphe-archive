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

private const val ACCESSIBILITY_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/GboardFeaturesMenuAccessibilityRuntime;"
private const val ON_INFLATE_HOOK_DESCRIPTOR =
    "$ACCESSIBILITY_RUNTIME_TYPE->onAccessPointsPanelInflated(Landroid/view/View;)V"
private const val ON_VISIBILITY_HOOK_DESCRIPTOR =
    "$ACCESSIBILITY_RUNTIME_TYPE->onAccessPointsPanelVisibilityChanged(Landroid/view/View;I)V"

private val ACCESS_POINTS_PANEL_CLASSES = listOf(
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
        val inflateMatched = ACCESS_POINTS_PANEL_CLASSES.count { classType ->
            val method = findPanelMethodOrNull(classType, "onFinishInflate", emptyList()) ?: return@count false
            installAccessPointsInflateHook(method) || method.hasMethodDescriptor(ON_INFLATE_HOOK_DESCRIPTOR)
        }
        val visibilityMatched = ACCESS_POINTS_PANEL_CLASSES.count { classType ->
            val method = findPanelMethodOrNull(classType, "onVisibilityChanged", listOf(TYPE_VIEW, "I"))
                ?: return@count false
            installAccessPointsVisibilityHook(method) || method.hasMethodDescriptor(ON_VISIBILITY_HOOK_DESCRIPTOR)
        }
        if (inflateMatched == 0 || visibilityMatched == 0) {
            throw PatchException(
                "FAIL-CLOSED: Expected AccessPointsPanel* inflate and visibility hooks " +
                    "(matched inflate=$inflateMatched, visibility=$visibilityMatched)",
            )
        }
    }
}

@Suppress("unused")
val gboardFeaturesMenuAccessibilityPatch = ramblerFeaturePatch(
    name = "TalkBack Features Menu Fix",
    description = "Fixes TalkBack accessibility focus and window-state announcements when " +
        "opening Gboard's 4-square features menu (AccessPointsPanel) by setting a pane title " +
        "and moving accessibility focus to the first actionable tool button (ported from " +
        "PixelBoard, GPL-3.0). Verified on Gboard 18.5.4 (current GboardWu target); newer " +
        "versions are best-effort and unverified.",
    feature = RamblerFeature.ACCESSIBILITY_MENU_FIX,
    gboardFeaturesMenuAccessibilityResourcePatch,
    gboardFeaturesMenuAccessibilityBytecodePatch,
)

internal fun installAccessPointsInflateHook(method: MutableMethod): Boolean {
    val impl = method.implementation ?: return false
    val instructions = impl.instructions.toList()
    if (method.hasMethodDescriptor(ON_INFLATE_HOOK_DESCRIPTOR) || method.isStatic) return false

    val returnIndices = method.returnVoidIndices()
    val p0Reg = impl.registerCount - 1
    if (returnIndices.isEmpty() || p0Reg < 0) return false
    if ((0 until returnIndices.last()).any { instructions[it].writesRegister(p0Reg) }) return false

    for (returnIdx in returnIndices.asReversed()) {
        method.addInstructions(returnIdx, "invoke-static/range {p0 .. p0}, $ON_INFLATE_HOOK_DESCRIPTOR")
    }
    return true
}

internal fun installAccessPointsVisibilityHook(method: MutableMethod): Boolean {
    val impl = method.implementation ?: return false
    val instructions = impl.instructions.toList()
    if (method.hasMethodDescriptor(ON_VISIBILITY_HOOK_DESCRIPTOR) || method.isStatic) return false

    val returnIndices = method.returnVoidIndices()
    val localCount = impl.registerCount - 3
    if (returnIndices.isEmpty() || localCount < 0) return false
    val p0Reg = localCount
    val p2Reg = localCount + 2

    val clobberedBeforeReturn = (0 until returnIndices.last()).any { idx ->
        instructions[idx].writesRegister(p0Reg) || instructions[idx].writesRegister(p2Reg)
    }
    if (!clobberedBeforeReturn) {
        val snippet = buildVisibilityCallSnippet(p0Reg, p2Reg, localCount) ?: return false
        for (returnIdx in returnIndices.asReversed()) method.addInstructions(returnIdx, snippet)
        return true
    }

    val superIdx = instructions.indexOfFirst {
        it.isInvokeSuper() && it.methodRefOrNull?.name == "onVisibilityChanged"
    }
    if (superIdx < 0 || p0Reg > 15 || p2Reg > 15) return false
    if ((0..superIdx).any { instructions[it].writesRegister(p0Reg) || instructions[it].writesRegister(p2Reg) }) {
        return false
    }
    method.addInstructions(superIdx + 1, "invoke-static {p0, p2}, $ON_VISIBILITY_HOOK_DESCRIPTOR")
    return true
}

private fun buildVisibilityCallSnippet(p0Reg: Int, p2Reg: Int, localCount: Int): String? = when {
    p0Reg <= 15 && p2Reg <= 15 -> "invoke-static {p0, p2}, $ON_VISIBILITY_HOOK_DESCRIPTOR"
    localCount >= 2 -> """
        move-object/from16 v0, p0
        move/from16 v1, p2
        invoke-static {v0, v1}, $ON_VISIBILITY_HOOK_DESCRIPTOR
    """.trimIndent()
    else -> null
}

private fun BytecodePatchContext.findPanelMethodOrNull(
    classType: String,
    methodName: String,
    parameterTypes: List<String>,
): MutableMethod? =
    mutableClassDefByOrNull(classType)?.methods?.firstOrNull {
        it.matchesSig(methodName, parameterTypes, "V")
    }
