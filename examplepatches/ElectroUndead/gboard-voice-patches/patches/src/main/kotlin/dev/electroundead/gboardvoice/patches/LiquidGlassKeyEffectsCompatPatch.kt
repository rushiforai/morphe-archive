package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val KEY_EFFECTS_RUNTIME_CLASS =
    "Ldev/jason/gboardpatches/extension/keyeffects/GboardKeyEffectsRuntime;"
private const val KEY_EFFECTS_SETTINGS_CLASS =
    "Ldev/jason/gboardpatches/extension/keyeffects/GboardKeyEffectsSettings;"
private const val LIQUID_GLASS_SETTINGS_CLASS =
    "Ldev/jason/gboardpatches/extension/liquidglass/GboardLiquidGlassSettings;"
private const val LIQUID_GLASS_KEY_DRAWABLE_CLASS =
    "Ldev/jason/gboardpatches/extension/liquidglass/GboardLiquidGlassKeyDrawable;"
private const val LIQUID_GLASS_IS_ENABLED =
    "Ldev/jason/gboardpatches/extension/liquidglass/GboardLiquidGlassSettings;->isEnabled(Landroid/content/Context;)Z"
private const val LIQUID_GLASS_WRITE_ENABLED_INTERNAL =
    "Ldev/jason/gboardpatches/extension/liquidglass/GboardLiquidGlassSettings;->writeEnabledInternal(Landroid/content/Context;Z)Z"
private const val KEY_EFFECTS_WRITE_MASTER_ENABLED =
    "Ldev/jason/gboardpatches/extension/keyeffects/GboardKeyEffectsSettings;->writeEffectsMasterEnabled(Landroid/content/Context;Z)Z"
private const val KEY_CAP_TRIGGER =
    "Ldev/jason/gboardpatches/extension/keyeffects/GboardKeyCapEffectDrawable;->trigger(IIII)V"
private const val DRAW_SHADER_API33 =
    "Ldev/jason/gboardpatches/extension/liquidglass/GboardLiquidGlassKeyDrawable;->drawShaderApi33(Landroid/graphics/Canvas;F)Z"

private const val BRIDGE_CLASS =
    "Ldev/electroundead/gboardvoice/LiquidGlassKeyEffectsBridge;"
private const val BRIDGE_CAPTURE =
    "$BRIDGE_CLASS->captureIfLiquidGlass(Landroid/view/View;)Z"
private const val BRIDGE_TRIGGER_PENDING =
    "$BRIDGE_CLASS->triggerPending(IIII)V"
private const val BRIDGE_DRAW_OVERLAY =
    "$BRIDGE_CLASS->drawOverlay(Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;)V"

/**
 * Enables Keys Cafe keyboard & keycap color effects alongside GboardSamsung Liquid Glass
 * without replacing GboardLiquidGlassKeyDrawable on SoftKeyView (so Goo/Lens/Jelly/Tilt-Light
 * keep working seamlessly). No-ops cleanly on stock Gboard without GboardSamsung patches.
 */
internal val liquidGlassKeyEffectsCompatPatch = bytecodePatch(
    description = "Allow Keys Cafe effects to work together with Liquid Glass keycaps.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    dependsOn(voiceExtensionCarrierPatch)

    execute {
        val keyEffectsRuntime = mutableClassDefByOrNull(KEY_EFFECTS_RUNTIME_CLASS) ?: return@execute
        val liquidGlassDrawable = mutableClassDefByOrNull(LIQUID_GLASS_KEY_DRAWABLE_CLASS) ?: return@execute

        // 1. Patch GboardKeyEffectsRuntime.onTouchDown:
        //    a) Remove the hard !GboardLiquidGlassSettings.isEnabled(ims) kill-switch.
        //    b) Dispatch capDrawable.trigger(...) to LiquidGlassKeyEffectsBridge when capDrawable is null.
        val onTouchDown = keyEffectsRuntime.methods.firstOrNull { method ->
            method.name == "onTouchDown" && method.parameterTypes.size == 2
        } ?: error("GboardVoice: GboardKeyEffectsRuntime.onTouchDown not found")

        val touchInsns = onTouchDown.implementation?.instructions
            ?: error("GboardVoice: GboardKeyEffectsRuntime.onTouchDown has no implementation")

        val lgCheckIdx = touchInsns.indexOfFirst { it.isMethodReference(LIQUID_GLASS_IS_ENABLED) }
        if (lgCheckIdx >= 0 && lgCheckIdx + 1 < touchInsns.size && touchInsns[lgCheckIdx + 1].isOpcode("MOVE_RESULT")) {
            val destReg = (touchInsns[lgCheckIdx + 1] as OneRegisterInstruction).registerA
            onTouchDown.replaceInstruction(lgCheckIdx, "nop")
            onTouchDown.replaceInstruction(lgCheckIdx + 1, "const/4 v$destReg, 0x0")
        }

        val updatedTouchInsns = onTouchDown.implementation!!.instructions
        val triggerIdx = updatedTouchInsns.indexOfFirst { it.isMethodReference(KEY_CAP_TRIGGER) }
        if (triggerIdx >= 0 && updatedTouchInsns.none { it.isMethodReference(BRIDGE_TRIGGER_PENDING) }) {
            val triggerInsn = updatedTouchInsns[triggerIdx]
            val smali = when (triggerInsn) {
                is FiveRegisterInstruction -> {
                    val rCap = triggerInsn.registerC
                    val rMode = triggerInsn.registerD
                    val rC1 = triggerInsn.registerE
                    val rC2 = triggerInsn.registerF
                    val rInt = triggerInsn.registerG
                    """
                        if-eqz v$rCap, :lg_key_effect_overlay
                        invoke-virtual {v$rCap, v$rMode, v$rC1, v$rC2, v$rInt}, $KEY_CAP_TRIGGER
                        goto :lg_key_effect_done
                        :lg_key_effect_overlay
                        invoke-static {v$rMode, v$rC1, v$rC2, v$rInt}, $BRIDGE_TRIGGER_PENDING
                        :lg_key_effect_done
                        nop
                    """.trimIndent()
                }
                is RegisterRangeInstruction -> {
                    val start = triggerInsn.startRegister
                    val end = start + triggerInsn.registerCount - 1
                    """
                        if-eqz v$start, :lg_key_effect_overlay
                        invoke-virtual/range {v$start .. v$end}, $KEY_CAP_TRIGGER
                        goto :lg_key_effect_done
                        :lg_key_effect_overlay
                        invoke-static/range {v${start + 1} .. v$end}, $BRIDGE_TRIGGER_PENDING
                        :lg_key_effect_done
                        nop
                    """.trimIndent()
                }
                else -> error("GboardVoice: unexpected instruction for trigger(): ${triggerInsn.opcode}")
            }
            onTouchDown.removeInstruction(triggerIdx)
            onTouchDown.addInstructionsWithLabels(triggerIdx, smali)
        }

        // 2. Patch GboardKeyEffectsRuntime.ensureKeyCapDrawable(View, boolean):
        //    When target.getBackground() is GboardLiquidGlassKeyDrawable, capture target in bridge
        //    and return null instead of overwriting SoftKeyView's background.
        val ensureKeyCap = keyEffectsRuntime.methods.firstOrNull { method ->
            method.name == "ensureKeyCapDrawable" && method.parameterTypes.size == 2
        } ?: error("GboardVoice: GboardKeyEffectsRuntime.ensureKeyCapDrawable not found")

        val ensureInsns = ensureKeyCap.implementation?.instructions
            ?: error("GboardVoice: ensureKeyCapDrawable has no implementation")
        if (ensureInsns.none { it.isMethodReference(BRIDGE_CAPTURE) }) {
            ensureKeyCap.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. p0}, $BRIDGE_CAPTURE
                    move-result v0
                    if-eqz v0, :lg_normal_keycap
                    const/4 v0, 0x0
                    return-object v0
                    :lg_normal_keycap
                    nop
                """.trimIndent(),
            )
        }

        // 3. Patch GboardLiquidGlassKeyDrawable.draw(Canvas):
        //    Draw any active Keys Cafe keycap color overlay right after the glass keycap finishes
        //    rendering (both AGSL shader path and fallback paint path).
        val drawMethod = liquidGlassDrawable.methods.firstOrNull { method ->
            method.name == "draw" && method.parameterTypes == listOf("Landroid/graphics/Canvas;")
        } ?: error("GboardVoice: GboardLiquidGlassKeyDrawable.draw(Canvas) not found")

        val drawInsns = drawMethod.implementation?.instructions
            ?: error("GboardVoice: GboardLiquidGlassKeyDrawable.draw has no implementation")
        if (drawInsns.none { it.isMethodReference(BRIDGE_DRAW_OVERLAY) }) {
            val shaderIdx = drawInsns.indexOfFirst { it.isMethodReference(DRAW_SHADER_API33) }
            check(shaderIdx >= 0) { "GboardVoice: drawShaderApi33 call not found in GboardLiquidGlassKeyDrawable.draw" }
            val returnIndices = drawInsns.indices.filter { idx ->
                idx > shaderIdx && drawInsns[idx].isOpcode("RETURN_VOID")
            }
            check(returnIndices.isNotEmpty()) { "GboardVoice: no RETURN_VOID after drawShaderApi33" }
            returnIndices.asReversed().forEach { retIdx ->
                drawMethod.addInstructions(
                    retIdx,
                    "invoke-static/range {p0 .. p1}, $BRIDGE_DRAW_OVERLAY",
                )
            }
        }

        // 4. Patch GboardKeyEffectsSettings.writeEffectsMasterEnabled(Context, boolean):
        //    Do not force-disable Liquid Glass when the user turns on Keys Cafe effects in settings.
        mutableClassDefByOrNull(KEY_EFFECTS_SETTINGS_CLASS)?.methods?.firstOrNull { method ->
            method.name == "writeEffectsMasterEnabled" && method.parameterTypes.size == 2
        }?.let { method ->
            val insns = method.implementation?.instructions ?: return@let
            val disableLgIdx = insns.indexOfFirst { it.isMethodReference(LIQUID_GLASS_WRITE_ENABLED_INTERNAL) }
            if (disableLgIdx >= 0) {
                method.replaceInstruction(disableLgIdx, "nop")
            }
        }

        // 5. Patch GboardLiquidGlassSettings.writeEnabled(Context, boolean):
        //    Do not force-disable Keys Cafe effects when the user turns on Liquid Glass in settings.
        mutableClassDefByOrNull(LIQUID_GLASS_SETTINGS_CLASS)?.methods?.firstOrNull { method ->
            method.name == "writeEnabled" && method.parameterTypes.size == 2
        }?.let { method ->
            val insns = method.implementation?.instructions ?: return@let
            val disableEffectsIdx = insns.indexOfFirst { it.isMethodReference(KEY_EFFECTS_WRITE_MASTER_ENABLED) }
            if (disableEffectsIdx >= 0) {
                method.replaceInstruction(disableEffectsIdx, "nop")
            }
        }
    }
}