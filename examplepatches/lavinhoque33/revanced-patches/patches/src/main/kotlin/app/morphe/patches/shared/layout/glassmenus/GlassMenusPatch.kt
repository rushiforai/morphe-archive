/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5107
 *
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-25.
 * Written by lavinhoque33, 2026-11-24.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.patches.shared.layout.glassmenus

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patches.shared.drawable.addDrawableDrawnColorHook
import app.morphe.patches.shared.litho.relayout.COMPONENT_HOST_CLASS
import app.morphe.patches.shared.mapping.ResourceType.LAYOUT
import app.morphe.patches.shared.mapping.resourceLiteral
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.cloneMutable
import app.morphe.util.getReference
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val GLASS_MENUS_EXTENSION = "Lapp/morphe/extension/shared/patches/glassmenus/GlassMenusPatch;"
internal const val GLASS_MENUS_NAME = "Glass menus"
internal const val GLASS_MENUS_DESCRIPTION = "Adds an optional frosted glass effect to menus on Android 12 and newer " +
    "when the device supports window blur."

private const val DIALOG = "Landroid/app/Dialog;"
private const val LITHO_BACKGROUND_HOOK =
    "$GLASS_MENUS_EXTENSION->onLithoBackgroundColor(Landroid/graphics/drawable/Drawable;I)V"

private object MaterialBottomSheetFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(resourceLiteral(LAYOUT, "design_bottom_sheet_dialog")),
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Lcom/google/android/material/bottomsheet/BottomSheetBehavior;" }
    },
)

private object BottomSheetAttachedFingerprint : Fingerprint(
    name = "onAttachedToWindow",
    returnType = "V",
    parameters = emptyList(),
)

private object BottomSheetStartFingerprint : Fingerprint(
    name = "onStart",
    returnType = "V",
    parameters = emptyList(),
)

private object DialogFragmentShowFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, smali = "$DIALOG->show()V"),
        methodCall(smali = "$DIALOG->getWindow()Landroid/view/Window;", location = MatchAfterWithin(5)),
        methodCall(
            smali = "Landroid/view/Window;->getDecorView()Landroid/view/View;",
            location = MatchAfterWithin(5),
        ),
    ),
)

internal fun BytecodePatchContext.hasGlassMenusVersion(
    compatibility: Compatibility,
    forcedVersion: String? = null,
): Boolean {
    val version = packageMetadata.versionName
    if (packageMetadata.packageName == compatibility.packageName &&
        (version == forcedVersion || compatibility.targets.orEmpty().any { it.version == version })
    ) return true

    printWarn("Glass menus: ${compatibility.name} $version is not supported; menus are unchanged.")
    return false
}

private fun unavailableHook(surface: String): Boolean {
    printWarn("Glass menus: $surface hook is unavailable; menus are unchanged.")
    return false
}

/**
 * ComponentHost stores mounted drawables outside View.background. Reuse its own read-only iteration,
 * replacing both state-changing calls in a private copy of the code. No hook runs when other hosts draw.
 */
private fun BytecodePatchContext.installSheetDrawableVisitor(): Boolean {
    val host = classDefByOrNull(COMPONENT_HOST_CLASS) ?: return false
    val jump = host.methods.singleOrNull {
        it.name == "jumpDrawablesToCurrentState" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: return false
    val body = jump.implementation ?: return false
    if (body.registerCount > 15 || body.tryBlocks.isNotEmpty()) return false

    val instructions = body.instructions.toList()
    val calls = instructions.indices.filter { instructions[it].getReference<MethodReference>() != null }
    if (calls.size != 4 || calls.first() != 0 || instructions.first().opcode != Opcode.INVOKE_SUPER) return false

    val methods = calls.map { instructions[it].getReference<MethodReference>()!! }
    if (methods.first().name != jump.name || methods[1].returnType != "I" ||
        methods[2].returnType != "Ljava/lang/Object;" ||
        methods.last().definingClass != "Landroid/graphics/drawable/Drawable;" ||
        methods.last().name != "jumpToCurrentState" || methods.last().parameterTypes.isNotEmpty()
    ) return false

    val draw = instructions[calls.last()] as? FiveRegisterInstruction ?: return false
    val consumer = "Ljava/util/function/Consumer;"
    // Append p1 after the old p0, leaving every existing register and branch in place.
    val visit = jump.cloneMutable(
        name = "rvxVisitSheetDrawables",
        parameters = listOf(ImmutableMethodParameter(consumer, null, null)),
        registerCount = body.registerCount + 1,
    )
    visit.replaceInstruction(
        calls.last(),
        "invoke-interface {p1, v${draw.registerC}}, $consumer->accept(Ljava/lang/Object;)V",
    )
    visit.replaceInstruction(0, "nop")

    val mutableHost = mutableClassDefBy(COMPONENT_HOST_CLASS)
    mutableHost.interfaces.add(GLASS_MENUS_EXTENSION.removeSuffix(";") + "\$SheetDrawableHost;")
    mutableHost.methods.add(visit)
    return true
}

// The feedback effect draws a separate background without setting a callback on it. Read the
// background directly; the ambient mode patch can already have replaced the Drawable.draw call.
private fun BytecodePatchContext.installSheetFeedbackGetter() {
    val type = "Lcom/google/android/libraries/youtube/rendering/ui/spec/motion/TouchFeedbackDrawable;"
    val feedback = classDefByOrNull(type) ?: return
    val drawable = "Landroid/graphics/drawable/Drawable;"
    val draw = feedback.methods.singleOrNull {
        it.name == "draw" && it.parameterTypes == listOf("Landroid/graphics/Canvas;") && it.returnType == "V"
    }
    val paint = draw?.implementation?.instructions
        ?.filter { it.opcode == Opcode.IGET_OBJECT }
        ?.mapNotNull { it.getReference<FieldReference>() }
        ?.filter { it.definingClass == type && it.type == drawable }
        ?.distinctBy { it.name }
        ?.singleOrNull()
    if (paint == null) {
        printWarn("Glass menus: cannot identify the sheet row background; keeping stock touch feedback.")
        return
    }

    val owner = mutableClassDefBy(type)
    owner.interfaces.add(GLASS_MENUS_EXTENSION.removeSuffix(";") + "\$SheetRowFeedback;")
    owner.addBridge("rvxRowBackground", emptyList(), drawable, 2, "iget-object v0, p0, $paint\nreturn-object v0")
}

internal fun BytecodePatchContext.installGlassMenus(): Boolean {
    val bottomSheetClass = MaterialBottomSheetFingerprint.matchAllOrNull()?.singleOrNull()?.classDef
        ?: return unavailableHook("Material bottom sheet")
    val bottomSheet = BottomSheetAttachedFingerprint.matchOrNull(bottomSheetClass)?.method
        ?: return unavailableHook("Material bottom sheet window")
    val bottomSheetStart = BottomSheetStartFingerprint.matchOrNull(bottomSheetClass)?.method
    val dialog = DialogFragmentShowFingerprint.matchAllOrNull()?.singleOrNull()
        ?: return unavailableHook("dialog fragment")
    val showIndex = dialog.instructionMatches.first().index
    val dialogRegister = dialog.method.getInstruction<FiveRegisterInstruction>(showIndex).registerC

    if (!addDrawableDrawnColorHook(LITHO_BACKGROUND_HOOK)) {
        return unavailableHook("Litho background")
    }

    if (packageMetadata.packageName == COMPATIBILITY_YOUTUBE.packageName) {
        if (installSheetDrawableVisitor()) {
            installSheetFeedbackGetter()
        } else {
            printWarn("Glass menus: mounted sheet drawable iteration unavailable; keeping the standard fill hooks.")
        }
    }

    if (bottomSheetStart == null) {
        printWarn("Glass menus: early Material bottom sheet hook is unavailable; keeping its stock dim.")
    } else {
        // Dialog has created its content but has not handed its window attributes to WindowManager.
        // Hook at entry: some versions reuse p0 before returning.
        bottomSheetStart.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $GLASS_MENUS_EXTENSION->onBottomSheetStarting($DIALOG)V",
        )
    }

    bottomSheet.addInstruction(
        0,
        "invoke-static/range {p0 .. p0}, $GLASS_MENUS_EXTENSION->onBottomSheetDialog($DIALOG)V",
    )
    dialog.method.addInstruction(
        showIndex + 1,
        "invoke-static/range {v$dialogRegister .. v$dialogRegister}, $GLASS_MENUS_EXTENSION->onDialogShown($DIALOG)V",
    )
    dialog.method.addInstructionsAtControlFlowLabel(
        showIndex,
        "invoke-static/range {v$dialogRegister .. v$dialogRegister}, " +
            "$GLASS_MENUS_EXTENSION->onDialogBeforeShow($DIALOG)V",
    )
    setExtensionIsPatchIncluded(GLASS_MENUS_EXTENSION)
    return true
}
