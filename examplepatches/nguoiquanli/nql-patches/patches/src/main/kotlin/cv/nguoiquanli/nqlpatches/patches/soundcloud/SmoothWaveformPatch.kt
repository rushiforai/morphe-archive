package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import cv.nguoiquanli.nqlpatches.patches.shared.uniqueMatch
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

private const val SC_ROOT = "Lcom/soundcloud/android/"
private const val HELPER = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/SmoothWaveformHelper;"

@Suppress("unused")
val smoothWaveformPatch = bytecodePatch(
    name = "Smooth Waveform",
    description = "Fixes 2 FPS waveform stuttering during playback by keeping 60 FPS ProgressAnimator active across power-saving/animation scales and increasing ExoPlayer progress polling from 500ms to 100ms.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(PLAYBACK)
    dependsOn(soundCloudExtension)

    execute {
        // 1. ProgressController.e(ViewPlaybackState): bypass PowerSave / 0.5x animation kill-switch
        val progressCtrlCls = "${SC_ROOT}player/progress/ProgressController;"
        val ctrlDef = mutableClassDefBy(progressCtrlCls)
        val viewField = ctrlDef.fields.singleOrNull { it.type == "Landroid/view/View;" }
            ?: throw PatchException("View field not found in ProgressController")

        val handleStateMethod = Fingerprint(
            definingClass = progressCtrlCls,
            returnType = "V",
            parameters = listOf("${SC_ROOT}playback/ui/ViewPlaybackState;"),
        ).uniqueMatch().method

        val boolValueIdx = handleStateMethod.instructions.indexOfFirst { insn ->
            val ref = insn.methodRefOrNull()
            ref?.definingClass == "Ljava/lang/Boolean;" && ref.name == "booleanValue"
        }
        if (boolValueIdx < 0) {
            throw PatchException("Boolean.booleanValue() check not found in ProgressController")
        }
        val driftConstIdx = handleStateMethod.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.CONST_HIGH16 &&
                (insn as? NarrowLiteralInstruction)?.narrowLiteral == 0x3f800000
        }
        if (driftConstIdx >= 0) {
            val regDrift = (handleStateMethod.instructions.elementAt(driftConstIdx) as OneRegisterInstruction).registerA
            handleStateMethod.replaceInstruction(driftConstIdx, "const/high16 v$regDrift, 0x41c00000")
        }
        val boolInsn = handleStateMethod.instructions.elementAt(boolValueIdx) as FiveRegisterInstruction
        val reg = boolInsn.registerC
        handleStateMethod.replaceInstruction(boolValueIdx, "move-object/from16 v$reg, p0")
        handleStateMethod.addInstructions(
            boolValueIdx + 1,
            """
                iget-object v$reg, v$reg, $progressCtrlCls->${viewField.name}:Landroid/view/View;
                invoke-static { v$reg }, $HELPER->shouldUseSmoothAnimator(Landroid/view/View;)Z
            """.trimIndent(),
        )

        // 2. ProgressController.f(long, long, long): compensate animator duration scale & clamp elapsed time
        val startAnimMethod = Fingerprint(
            definingClass = progressCtrlCls,
            returnType = "V",
            parameters = listOf("J", "J", "J"),
        ).uniqueMatch().method

        val setPlayTimeIdx = startAnimMethod.instructions.indexOfFirst { insn ->
            val ref = insn.methodRefOrNull()
            ref?.definingClass == "Landroid/animation/ValueAnimator;" && ref.name == "setCurrentPlayTime"
        }
        if (setPlayTimeIdx < 0) {
            throw PatchException("setCurrentPlayTime not found in ProgressController")
        }
        val setPlayTimeInsn = startAnimMethod.instructions.elementAt(setPlayTimeIdx) as FiveRegisterInstruction
        val animReg = setPlayTimeInsn.registerC
        startAnimMethod.addInstruction(
            setPlayTimeIdx + 1,
            "invoke-static { v$animReg }, $HELPER->compensateAnimatorScale(Landroid/animation/ObjectAnimator;)V",
        )

        // 3. BaseExoPlayer$exoPlayerEventListener$1 + ExoPlayerProgressHandler runnable: 500ms (2 FPS) -> 100ms (10 FPS)
        val listenerCls = "${SC_ROOT}exoplayer/BaseExoPlayer\$exoPlayerEventListener\$1;"
        val stateChangedMethod = Fingerprint(
            definingClass = listenerCls,
            name = "onPlayerStateChanged",
            returnType = "V",
            parameters = listOf("Z", "I"),
        ).uniqueMatch().method

        val runnableClass = replaceProgressDelay500To100(stateChangedMethod)
        if (runnableClass != null) {
            val runMethod = Fingerprint(
                definingClass = runnableClass,
                name = "run",
                returnType = "V",
                parameters = emptyList(),
            ).uniqueMatch().method
            replaceProgressDelay500To100(runMethod)
        }
    }
}

private fun replaceProgressDelay500To100(method: MutableMethod): String? {
    val insns = method.instructions.toList()
    val postDelayedIdx = insns.indexOfFirst { insn ->
        val ref = insn.methodRefOrNull()
        ref?.definingClass == "Landroid/os/Handler;" &&
            ref.name == "postDelayed" &&
            ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Runnable;", "J")
    }
    if (postDelayedIdx < 0) return null

    var replaced = false
    for (i in postDelayedIdx - 1 downTo maxOf(0, postDelayedIdx - 6)) {
        val cand = insns[i]
        if (cand is WideLiteralInstruction && cand.wideLiteral == 500L) {
            val reg = (cand as OneRegisterInstruction).registerA
            method.replaceInstruction(i, "const-wide/16 v$reg, 0x64")
            replaced = true
            break
        }
    }
    if (!replaced) return null

    // Find NEW_INSTANCE of the ExoPlayerProgressHandler$start$runnable$1 right above postDelayed
    for (i in postDelayedIdx - 1 downTo maxOf(0, postDelayedIdx - 10)) {
        val cand = insns[i]
        if (cand.opcode == Opcode.NEW_INSTANCE) {
            val type = (cand as? ReferenceInstruction)?.reference as? TypeReference
            if (type != null && type.type.contains("ExoPlayerProgressHandler")) {
                return type.type
            }
        }
    }
    return null
}

private fun Instruction.methodRefOrNull(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference
