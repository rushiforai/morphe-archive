package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import cv.nguoiquanli.nqlpatches.patches.shared.uniqueMatch

private const val SC_ROOT = "Lcom/soundcloud/android/"
private const val HELPER = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/SmoothWaveformHelper;"
private const val SLIDE_HELPER = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/SmoothSlideHelper;"

@Suppress("unused")
val smoothWaveformPatch = bytecodePatch(
    name = "Smooth Waveform",
    description = "Fixes 2 FPS waveform stuttering (60 FPS ProgressAnimator + 100ms polling), stops landscape waveform jumping between 0:00 and playhead during sheet expand/collapse, and promotes the sliding player to a GPU layer with layout/status-bar deduplication.",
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

        // 3. BaseExoPlayer$exoPlayerEventListener$1 + ExoPlayerProgressHandler runnable: 500ms -> 100ms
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

        // 4. Safe expand/collapse optimizations + fix landscape waveform 0:00 <-> playhead jumps
        optimizePlayerSlideAnimation()
        hookWaveformViewControllerDefer()
        optimizeLargeScreenSliderMerged()
    }
}

private fun BytecodePatchContext.optimizePlayerSlideAnimation() {
    val callbackBase = "Lcom/google/android/material/bottomsheet/BottomSheetBehavior\$BottomSheetCallback;"
    val slidingCtrlCls = "${SC_ROOT}playback/ui/SlidingPlayerController;"

    val callbackClassType = mutableClassDefByOrNull(slidingCtrlCls)?.methods?.firstNotNullOfOrNull { m ->
        m.implementation?.instructions?.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                val t = ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type
                if (t != null && mutableClassDefByOrNull(t)?.superclass == callbackBase) t else null
            } else null
        }
    } ?: mutableClassDefByOrNull("${SC_ROOT}playback/ui/SlidingPlayerController\$1;")?.type

    if (callbackClassType != null) {
        val cbMut = mutableClassDefBy(callbackClassType)

        cbMut.methods.firstOrNull {
            it.implementation != null &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/view/View;")
        }?.addInstruction(
            0,
            "invoke-static/range { p1 .. p2 }, $SLIDE_HELPER->onSheetStateChanged(ILandroid/view/View;)V",
        )

        cbMut.methods.firstOrNull {
            it.implementation != null &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "F")
        }?.let { onSlide ->
            val statusBarHook = ImmutableMethodReference(
                SLIDE_HELPER,
                "setStatusBarColorIfChanged",
                listOf("Landroid/view/Window;", "I"),
                "V",
            )
            val insns = onSlide.instructions.toList()

            for (i in insns.size - 5 downTo 0) {
                val i0 = insns[i]
                val i1 = insns[i + 1]
                val i2 = insns[i + 2]
                val i3 = insns[i + 3]
                val i4 = insns[i + 4]

                val m0 = i0.methodRefOrNull()
                val f3 = (i3 as? ReferenceInstruction)?.reference as? FieldReference
                val m4 = i4.methodRefOrNull()

                if (i0.opcode == Opcode.INVOKE_VIRTUAL &&
                    m0?.definingClass == "Landroid/view/View;" && m0.name == "getLayoutParams" &&
                    i1.opcode == Opcode.MOVE_RESULT_OBJECT &&
                    i2.opcode == Opcode.CONST_4 && (i2 as? NarrowLiteralInstruction)?.narrowLiteral == -1 &&
                    i3.opcode == Opcode.IPUT &&
                    f3?.definingClass == "Landroid/view/ViewGroup\$LayoutParams;" && f3.name == "width" &&
                    i4.opcode == Opcode.INVOKE_VIRTUAL &&
                    m4?.definingClass == "Landroid/view/View;" && m4.name == "setLayoutParams" &&
                    i0 is FiveRegisterInstruction && i1 is OneRegisterInstruction &&
                    i2 is OneRegisterInstruction && i3 is TwoRegisterInstruction &&
                    i4 is FiveRegisterInstruction
                ) {
                    val viewReg = i0.registerC
                    val widthReg = i2.registerA
                    if (viewReg <= 15 && widthReg <= 15 &&
                        i4.registerC == viewReg && i4.registerD == i1.registerA &&
                        i3.registerA == widthReg && i3.registerB == i1.registerA
                    ) {
                        onSlide.replaceInstruction(i + 4, "nop")
                        onSlide.replaceInstruction(
                            i + 3,
                            "invoke-static { v$viewReg, v$widthReg }, $SLIDE_HELPER->setWidthIfChanged(Landroid/view/View;I)V",
                        )
                        onSlide.replaceInstruction(i + 1, "nop")
                        onSlide.replaceInstruction(i, "nop")
                    }
                }
            }

            val updatedInsns = onSlide.instructions.toList()
            for (i in updatedInsns.lastIndex downTo 0) {
                val insn = updatedInsns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = insn.methodRefOrNull() ?: continue
                if (ref.definingClass != "Landroid/view/Window;" || ref.name != "setStatusBarColor") continue
                val replacement = when (insn) {
                    is FiveRegisterInstruction -> BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        insn.registerCount,
                        insn.registerC,
                        insn.registerD,
                        insn.registerE,
                        insn.registerF,
                        insn.registerG,
                        statusBarHook,
                    )
                    is RegisterRangeInstruction -> BuilderInstruction3rc(
                        Opcode.INVOKE_STATIC_RANGE,
                        insn.startRegister,
                        insn.registerCount,
                        statusBarHook,
                    )
                    else -> null
                }
                if (replacement != null) onSlide.replaceInstruction(i, replacement)
            }
        }
    }

    // Deduplicate TrackPagePresenterInsetsKt calls executed inside TrackPagePresenter.slide(View, float).
    val presenterCls = "${SC_ROOT}playback/ui/TrackPagePresenter;"
    val insetsCls = "${SC_ROOT}playback/ui/TrackPagePresenterInsetsKt;"
    val presenterMut = mutableClassDefByOrNull(presenterCls) ?: return
    val slideMethod = presenterMut.methods.singleOrNull { m ->
        m.implementation != null &&
            AccessFlags.PUBLIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "F")
    } ?: return

    val insetMethodNames = slideMethod.instructions
        .mapNotNull { it.methodRefOrNull() }
        .filter {
            it.definingClass == insetsCls &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/view/View;")
        }
        .map { it.name }
        .distinct()
        .take(2)

    if (insetMethodNames.isNotEmpty()) {
        val insetsMut = mutableClassDefByOrNull(insetsCls) ?: return
        insetMethodNames.forEachIndexed { slot, mName ->
            val target = insetsMut.methods.firstOrNull {
                it.name == mName &&
                    AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/view/View;") &&
                    it.implementation != null
            } ?: return@forEachIndexed

            val impl = target.implementation ?: return@forEachIndexed
            val locals = impl.registerCount - 2
            if (locals >= 1 && impl.registerCount <= 16) {
                val helperName = if (slot == 0) "shouldSkipInset0" else "shouldSkipInset1"
                val first = target.getInstruction(0)
                target.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p1, p0 }, $SLIDE_HELPER->$helperName(Landroid/view/View;I)Z
                        move-result v0
                        if-eqz v0, :proceed_inset_$slot
                        return-void
                    """.trimIndent(),
                    ExternalLabel("proceed_inset_$slot", first),
                )
            }
        }

        val retIndices = slideMethod.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .sortedDescending()
        for (idx in retIndices) {
            slideMethod.replaceInstruction(idx, "invoke-static {}, $SLIDE_HELPER->endSlideFrame()V")
            slideMethod.addInstruction(idx + 1, "return-void")
        }
        slideMethod.addInstruction(0, "invoke-static {}, $SLIDE_HELPER->beginSlideFrame()V")
    }
}

private fun BytecodePatchContext.optimizeLargeScreenSliderMerged() {
    val sliderCls = "${SC_ROOT}playback/ui/MiniPlayerLargeScreenSlider;"
    val mainActCls = "${SC_ROOT}ui/main/MainActivity;"
    val wrapperCls = "${SC_ROOT}playback/ui/LockableBottomSheetBehavior\$LockableBottomSheetBehaviorWrapper;"
    val linkedSetCls = "Ljava/util/LinkedHashSet;"

    val sliderMut = mutableClassDefByOrNull(sliderCls) ?: return

    // c(MainActivity, int marginStart): defer into d() during DRAGGING/SETTLING -> 1 layout pass per frame
    sliderMut.methods.firstOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf(mainActCls, "I") &&
            it.implementation != null
    }?.let { m ->
        val impl = m.implementation ?: return@let
        if (impl.registerCount - 2 >= 1 && impl.registerCount <= 16) {
            val first = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $SLIDE_HELPER->handleSliderMargin(Landroid/app/Activity;I)Z
                    move-result v0
                    if-eqz v0, :orig_slider_c
                    return-void
                """.trimIndent(),
                ExternalLabel("orig_slider_c", first),
            )
        }
    }

    // e(MainActivity)LinkedHashSet: during DRAGGING/SETTLING return reused [player_root] set (0 findViewById)
    sliderMut.methods.firstOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.returnType == linkedSetCls &&
            it.parameterTypes.map(CharSequence::toString) == listOf(mainActCls) &&
            it.implementation != null
    }?.let { m ->
        val impl = m.implementation ?: return@let
        if (impl.registerCount - 1 >= 1 && impl.registerCount <= 16) {
            val first = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $SLIDE_HELPER->getSliderRootSetIfSliding(Landroid/app/Activity;)$linkedSetCls
                    move-result-object v0
                    if-eqz v0, :orig_slider_e
                    return-object v0
                """.trimIndent(),
                ExternalLabel("orig_slider_e", first),
            )
        }
    }

    // d(LinkedHashSet, Wrapper, int width): keep children MATCH_PARENT (-1) & merge marginStart+width on player_root
    sliderMut.methods.firstOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf(linkedSetCls, wrapperCls, "I") &&
            it.implementation != null
    }?.let { m ->
        val iterIdx = m.instructions.indexOfFirst { insn ->
            val mr = insn.methodRefOrNull()
            mr?.definingClass == "Ljava/lang/Iterable;" && mr.name == "iterator"
        }
        val impl = m.implementation ?: return@let
        if (iterIdx > 0 && impl.registerCount - 3 >= 1 && impl.registerCount <= 16) {
            val iterInsn = m.getInstruction(iterIdx)
            m.addInstructionsWithLabels(
                iterIdx,
                """
                    invoke-static { p0, p2 }, $SLIDE_HELPER->applySliderWidthsMerged(${linkedSetCls}I)Z
                    move-result v0
                    if-eqz v0, :orig_slider_d
                    return-void
                """.trimIndent(),
                ExternalLabel("orig_slider_d", iterInsn),
            )
        }
    }
}

private fun BytecodePatchContext.hookWaveformViewControllerDefer() {
    val wfCtrlCls = "${SC_ROOT}player/progress/waveform/WaveformViewController;"
    val wfViewCls = "${SC_ROOT}player/progress/waveform/WaveformView;"
    val stateCls = "${SC_ROOT}playback/ui/ViewPlaybackState;"

    val wfCtrlMut = mutableClassDefByOrNull(wfCtrlCls) ?: return
    val wfViewField = wfCtrlMut.fields.firstOrNull { it.type == wfViewCls } ?: return

    val widthChangedMethod = wfCtrlMut.methods.firstOrNull {
        it.implementation != null &&
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("I") &&
            it.instructions.any { insn ->
                val mr = insn.methodRefOrNull()
                mr?.definingClass == wfViewCls && mr.name == "setWaveformWidths"
            }
    } ?: return

    val setStateMethod = wfCtrlMut.methods.firstOrNull {
        it.implementation != null &&
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf(stateCls)
    } ?: return

    val helperMut = mutableClassDefBy(SLIDE_HELPER)

    helperMut.replaceSlideStub(
        name = "getControllerWaveformView",
        params = listOf("Ljava/lang/Object;"),
        ret = "Landroid/view/View;",
        registerCount = 3,
        smali = """
            instance-of v0, p0, $wfCtrlCls
            if-eqz v0, :ret_null
            check-cast p0, $wfCtrlCls
            iget-object v0, p0, $wfCtrlCls->${wfViewField.name}:$wfViewCls
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    helperMut.replaceSlideStub(
        name = "applyControllerWidth",
        params = listOf("Ljava/lang/Object;", "I"),
        ret = "V",
        registerCount = 4,
        smali = """
            instance-of v0, p0, $wfCtrlCls
            if-eqz v0, :done
            check-cast p0, $wfCtrlCls
            invoke-virtual { p0, p1 }, $wfCtrlCls->${widthChangedMethod.name}(I)V
            :done
            return-void
        """.trimIndent(),
    )

    helperMut.replaceSlideStub(
        name = "applyControllerState",
        params = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
        ret = "V",
        registerCount = 4,
        smali = """
            instance-of v0, p0, $wfCtrlCls
            if-eqz v0, :done
            instance-of v0, p1, $stateCls
            if-eqz v0, :done
            check-cast p0, $wfCtrlCls
            check-cast p1, $stateCls
            invoke-virtual { p0, p1 }, $wfCtrlCls->${setStateMethod.name}($stateCls)V
            :done
            return-void
        """.trimIndent(),
    )

    // Record last ViewPlaybackState (zero-local call).
    setStateMethod.addInstruction(
        0,
        "invoke-static/range { p0 .. p1 }, $SLIDE_HELPER->recordWaveformState(Ljava/lang/Object;Ljava/lang/Object;)V",
    )

    // Insert onWaveformWidthApplied(this) before every return-void FIRST (so early defer skip does not fire it).
    val retIndices = widthChangedMethod.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .sortedDescending()
    for (idx in retIndices) {
        widthChangedMethod.replaceInstruction(
            idx,
            "invoke-static/range { p0 .. p0 }, $SLIDE_HELPER->onWaveformWidthApplied(Ljava/lang/Object;)V",
        )
        widthChangedMethod.addInstruction(idx + 1, "return-void")
    }

    val impl = widthChangedMethod.implementation ?: return
    if (impl.registerCount - 2 >= 1 && impl.registerCount <= 16) {
        val first = widthChangedMethod.getInstruction(0)
        widthChangedMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $SLIDE_HELPER->shouldDeferWaveformWidth(Ljava/lang/Object;I)Z
                move-result v0
                if-eqz v0, :proceed_wf_width
                return-void
            """.trimIndent(),
            ExternalLabel("proceed_wf_width", first),
        )
    }
}

private fun MutableClass.replaceSlideStub(
    name: String,
    params: List<String>,
    ret: String,
    registerCount: Int,
    smali: String,
) {
    methods.firstOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == params && it.returnType == ret
    }?.let { methods.remove(it) }

    val built = ImmutableMethod(
        type,
        name,
        params.map { ImmutableMethodParameter(it, null, null) },
        ret,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    built.addInstructionsWithLabels(0, smali)
    methods.add(built)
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