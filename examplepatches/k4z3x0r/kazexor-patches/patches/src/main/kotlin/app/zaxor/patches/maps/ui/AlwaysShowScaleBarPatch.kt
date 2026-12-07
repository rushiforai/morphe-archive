package app.zaxor.patches.maps.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SCALEBAR_VIEW = "Lcom/google/android/apps/gmm/base/views/scalebar/ScalebarView;"
private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"

/**
 * Keeps Google Maps' distance scale bar permanently visible instead of fading out after zooming.
 * Hooks ScalebarView.onAttachedToWindow() ("always" preference check) and ScalebarView's
 * fade-out Animator trigger method.
 */
@Suppress("unused")
val alwaysShowScaleBarPatch = bytecodePatch(
    name = "Always show map scale bar",
    description = "Keeps Maps' distance scale bar permanently visible instead of auto-fading after zoom gestures. " +
        "Live-toggleable in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        val scalebar = mutableClassDefBy(SCALEBAR_VIEW)

        // 1. Hook onAttachedToWindow() right before `iput-boolean vX, p0, ScalebarView;->n:Z`
        //    which stores `"always".equals(pref("show_scalebar", "fade"))`.
        val attach = scalebar.methods.singleOrNull {
            it.name == "onAttachedToWindow" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Always show scale bar: ScalebarView.onAttachedToWindow() not found")
        val attachCode = attach.implementation!!.instructions.toList()
        val alwaysStrIdx = attachCode.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as? StringReference)?.string == "always"
        }
        if (alwaysStrIdx < 0) {
            throw PatchException("Always show scale bar: 'always' constant not found in onAttachedToWindow")
        }
        val iputIdx = (alwaysStrIdx + 1 until minOf(attachCode.size, alwaysStrIdx + 8)).firstOrNull { idx ->
            attachCode[idx].opcode == Opcode.IPUT_BOOLEAN &&
                ((attachCode[idx] as ReferenceInstruction).reference as? FieldReference)?.definingClass == SCALEBAR_VIEW
        } ?: throw PatchException("Always show scale bar: always-show field store not found after 'always' check")
        val boolReg = (attachCode[iputIdx] as TwoRegisterInstruction).registerA
        attach.addInstructionsAtLabel(
            iputIdx,
            """
                invoke-static/range { v$boolReg .. v$boolReg }, $UI_TWEAKS->overrideScalebarAlways(Z)Z
                move-result v$boolReg
            """.trimIndent(),
        )

        // 2. Hook the fade-out Animator trigger method on ScalebarView (getAlpha()F + Animator.start()V).
        val fadeMethod = scalebar.methods.singleOrNull { m ->
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() || m.returnType != "V") return@singleOrNull false
            val ins = m.implementation?.instructions ?: return@singleOrNull false
            var hasGetAlpha = false
            var hasAnimStart = false
            for (i in ins) {
                val mr = (i as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (mr.name == "getAlpha" && mr.returnType == "F") hasGetAlpha = true
                if (mr.definingClass == "Landroid/animation/Animator;" && mr.name == "start") hasAnimStart = true
            }
            hasGetAlpha && hasAnimStart
        } ?: throw PatchException("Always show scale bar: ScalebarView fade-out method not found")

        val fadeImpl = fadeMethod.implementation!!
        val freeLocals = fadeImpl.registerCount - 1
        if (freeLocals < 1) {
            throw PatchException("Always show scale bar: fade method lacks a free local register")
        }
        fadeMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $UI_TWEAKS->shouldAlwaysShowScalebar()Z
                move-result v0
                if-eqz v0, :zaxor_stock_scalebar_fade
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_stock_scalebar_fade", fadeImpl.instructions.first()),
        )

        markZaxorPatched("alwaysScalebarPatched")
    }
}
