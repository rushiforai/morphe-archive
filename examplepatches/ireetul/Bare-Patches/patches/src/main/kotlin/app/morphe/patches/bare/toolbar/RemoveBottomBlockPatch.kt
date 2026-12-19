package app.morphe.patches.bare.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TOOLBAR_PHONE =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarPhone;"
private const val COMPOSITOR_VIEW_HOLDER =
    "Lorg/chromium/chrome/browser/compositor/CompositorViewHolder;"
private const val TAB_WEB_CONTENTS_DELEGATE =
    "Lorg/chromium/chrome/browser/tab/TabWebContentsDelegateAndroidImpl;"
private const val BROWSER_CONTROLS_MANAGER = "Lce2;"
private const val TOP_TOOLBAR_VIEW_BINDER = "Lzfh;"
private const val TOP_TOOLBAR_MEDIATOR = "Lhgh;"
private const val BOTTOM_CHIN_SCENE_LAYER = "Lpf5;"

private fun forceReturnZero(method: MutableMethod) {
    method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )
}

@Suppress("unused")
val removeBottomBlockPatch = patch(
    name = "Remove bottom address bar block",
    description = "Removes the solid bottom address bar backdrop and disables Java/C++ bottom viewport clipping so webpages render edge-to-edge.",
) {
    compatibleWith(
        Compatibility(
            name = "Bare Browser",
            packageName = "org.barebrowser",
        ),
    )

    execute {
        // 1. ToolbarPhone: remove opaque Java ColorDrawable (t0).
        val toolbarPhoneClass = mutableClassDefBy(TOOLBAR_PHONE)

        val onFinishInflate = toolbarPhoneClass.methods.firstOrNull {
            it.name == "onFinishInflate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("onFinishInflate()V not found in $TOOLBAR_PHONE.")

        val inflateInsns = onFinishInflate.implementation?.instructions
            ?: throw PatchException("$TOOLBAR_PHONE.onFinishInflate has no implementation.")

        val t0IputIdx = inflateInsns.indexOfFirst { insn ->
            if (insn.opcode != Opcode.IPUT_OBJECT) return@indexOfFirst false
            val ref = (insn as ReferenceInstruction).reference as FieldReference
            ref.definingClass == TOOLBAR_PHONE && ref.type == "Landroid/graphics/drawable/ColorDrawable;"
        }
        if (t0IputIdx < 0) {
            throw PatchException("Outer toolbar ColorDrawable field (t0) not found in onFinishInflate.")
        }
        val t0Field = (inflateInsns[t0IputIdx] as ReferenceInstruction).reference as FieldReference

        val setBgIdx = ((t0IputIdx + 1)..inflateInsns.lastIndex).firstOrNull { idx ->
            val insn = inflateInsns[idx]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
            val ref = (insn as ReferenceInstruction).reference as MethodReference
            if (ref.name != "setBackground" ||
                ref.parameterTypes != listOf("Landroid/graphics/drawable/Drawable;")
            ) {
                return@firstOrNull false
            }
            val start = maxOf(t0IputIdx, idx - 3)
            (start until idx).any { prevIdx ->
                val prev = inflateInsns[prevIdx]
                (prev.opcode == Opcode.IGET_OBJECT || prev.opcode == Opcode.IPUT_OBJECT) &&
                    (prev as ReferenceInstruction).reference == t0Field
            }
        } ?: throw PatchException("setBackground(t0) call not found in $TOOLBAR_PHONE.onFinishInflate.")

        onFinishInflate.replaceInstruction(setBgIdx, "nop")

        val dispatchDraw = toolbarPhoneClass.methods.firstOrNull {
            it.name == "dispatchDraw" &&
                it.parameterTypes == listOf("Landroid/graphics/Canvas;") &&
                it.returnType == "V"
        } ?: throw PatchException("dispatchDraw(Canvas)V not found in $TOOLBAR_PHONE.")

        val dispatchInsns = dispatchDraw.implementation?.instructions
            ?: throw PatchException("$TOOLBAR_PHONE.dispatchDraw has no implementation.")

        val firstT0GetIdx = dispatchInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as ReferenceInstruction).reference == t0Field
        }
        if (firstT0GetIdx < 0) {
            throw PatchException("iget-object on ${t0Field.definingClass}->${t0Field.name} not found in dispatchDraw.")
        }

        val guardIdx = (firstT0GetIdx - 1 downTo maxOf(0, firstT0GetIdx - 6)).firstOrNull { idx ->
            val op = dispatchInsns[idx].opcode
            op == Opcode.IF_NEZ || op == Opcode.IF_EQZ
        } ?: throw PatchException("Guard branch before t0 draw not found in dispatchDraw.")

        val guardInsn = dispatchInsns[guardIdx]
        val guardReg = (guardInsn as OneRegisterInstruction).registerA
        val forcedConst = if (guardInsn.opcode == Opcode.IF_NEZ) "0x1" else "0x0"

        dispatchDraw.addInstructions(guardIdx, "const/16 v$guardReg, $forcedConst")

        // 2. CompositorViewHolder: stop Java from shrinking WebContents height and bottom margins.
        val holderClass = mutableClassDefBy(COMPOSITOR_VIEW_HOLDER)

        // 2a. L()V: ignore bottom controls when setting V:Z (mControlsResizeView).
        val updateControlsResizeMethod = holderClass.methods.firstOrNull {
            it.name == "L" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("L()V not found in $COMPOSITOR_VIEW_HOLDER.")

        val lInsns = updateControlsResizeMethod.implementation?.instructions
            ?: throw PatchException("$COMPOSITOR_VIEW_HOLDER.L()V has no implementation.")

        val vIputIdx = lInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.IPUT_BOOLEAN &&
                ((insn as ReferenceInstruction).reference as FieldReference).let { ref ->
                    ref.definingClass == COMPOSITOR_VIEW_HOLDER && ref.name == "V" && ref.type == "Z"
                }
        }
        if (vIputIdx < 0) {
            throw PatchException("iput-boolean V:Z not found in $COMPOSITOR_VIEW_HOLDER.L()V.")
        }

        val bottomMinHeightGetIdx = (vIputIdx - 1 downTo 0).firstOrNull { idx ->
            val insn = lInsns[idx]
            insn.opcode == Opcode.IGET &&
                ((insn as ReferenceInstruction).reference as FieldReference).let { ref ->
                    ref.definingClass == BROWSER_CONTROLS_MANAGER && ref.name == "A" && ref.type == "I"
                }
        } ?: throw PatchException("iget Lce2;->A:I before V:Z write not found in L()V.")

        val branchIdx = bottomMinHeightGetIdx + 1
        if (branchIdx > lInsns.lastIndex || lInsns[branchIdx].opcode != Opcode.IF_GT) {
            throw PatchException("Expected if-gt after Lce2;->A:I in L()V, found ${lInsns.getOrNull(branchIdx)?.opcode}.")
        }
        updateControlsResizeMethod.replaceInstruction(branchIdx, "nop")

        // 2b. W(Tab)V: zero bottomControlsMinHeight (A) and bottomControlsHeight (z).
        val updateWebContentsSizeMethod = holderClass.methods.firstOrNull {
            it.name == "W" &&
                it.parameterTypes == listOf("Lorg/chromium/chrome/browser/tab/Tab;") &&
                it.returnType == "V"
        } ?: throw PatchException("W(Tab)V not found in $COMPOSITOR_VIEW_HOLDER.")

        val wInsns = updateWebContentsSizeMethod.implementation?.instructions
            ?: throw PatchException("$COMPOSITOR_VIEW_HOLDER.W(Tab)V has no implementation.")

        val bottomFieldGetIndices = wInsns.indices.filter { idx ->
            val insn = wInsns[idx]
            insn.opcode == Opcode.IGET &&
                ((insn as ReferenceInstruction).reference as FieldReference).let { ref ->
                    ref.definingClass == BROWSER_CONTROLS_MANAGER &&
                        (ref.name == "A" || ref.name == "z") &&
                        ref.type == "I"
                }
        }
        if (bottomFieldGetIndices.size < 2) {
            throw PatchException("Expected Lce2;->A:I and Lce2;->z:I reads in $COMPOSITOR_VIEW_HOLDER.W(Tab)V.")
        }
        for (idx in bottomFieldGetIndices.asReversed()) {
            val destReg = (wInsns[idx] as TwoRegisterInstruction).registerA
            updateWebContentsSizeMethod.replaceInstruction(idx, "const/16 v$destReg, 0x0")
        }

        // 2c. O()V: zero bottomMargin applied to fullscreen ContentView children.
        val updateChildrenMethod = holderClass.methods.firstOrNull {
            it.name == "O" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("O()V not found in $COMPOSITOR_VIEW_HOLDER.")

        val oInsns = updateChildrenMethod.implementation?.instructions
            ?: throw PatchException("$COMPOSITOR_VIEW_HOLDER.O()V has no implementation.")

        val fCallIdx = oInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == BROWSER_CONTROLS_MANAGER &&
                        ref.name == "f" &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == "I"
                }
        }
        if (fCallIdx < 0) {
            throw PatchException("Lce2;->f()I call not found in $COMPOSITOR_VIEW_HOLDER.O()V.")
        }

        val intToFloatIdx = ((fCallIdx + 1)..minOf(oInsns.lastIndex, fCallIdx + 8)).firstOrNull { idx ->
            oInsns[idx].opcode == Opcode.INT_TO_FLOAT
        } ?: throw PatchException("int-to-float after Lce2;->f()I not found in O()V.")

        val bottomMarginFloatReg = (oInsns[intToFloatIdx] as TwoRegisterInstruction).registerA
        updateChildrenMethod.replaceInstruction(intToFloatIdx, "const/16 v$bottomMarginFloatReg, 0x0")

        // 3. TabWebContentsDelegateAndroidImpl: stop C++ LayerTreeHostImpl bottom clipping.
        val delegateClass = mutableClassDefBy(TAB_WEB_CONTENTS_DELEGATE)

        val getBottomHeight = delegateClass.methods.firstOrNull {
            it.name == "getBottomControlsHeight" && it.parameterTypes.isEmpty() && it.returnType == "I"
        } ?: throw PatchException("getBottomControlsHeight()I not found in $TAB_WEB_CONTENTS_DELEGATE.")
        forceReturnZero(getBottomHeight)

        delegateClass.methods.firstOrNull {
            it.name == "getBottomControlsMinHeight" && it.parameterTypes.isEmpty() && it.returnType == "I"
        }?.let(::forceReturnZero)

        // 4. TopToolbarOverlayMediator (Lhgh;): hide C++ snapshot while live Android bar is visible.
        val mediatorClass = mutableClassDefBy(TOP_TOOLBAR_MEDIATOR)
        val updateVisibilityMethod = mediatorClass.methods.firstOrNull {
            it.name == "h" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("h()V not found in $TOP_TOOLBAR_MEDIATOR.")

        updateVisibilityMethod.addInstructions(
            0,
            """
                iget-object v0, p0, Lhgh;->y:Lce2;
                if-eqz v0, :morphe_normal_h
                invoke-virtual { v0 }, Lce2;->r()I
                move-result v0
                if-nez v0, :morphe_normal_h
                iget-object v0, p0, Lhgh;->B:Lorg/chromium/ui/modelutil/PropertyModel;
                sget-object v1, Ligh;->h:Lpjc;
                const/4 v2, 0x0
                invoke-virtual { v0, v1, v2 }, Lorg/chromium/ui/modelutil/PropertyModel;->o(Lpjc;Z)V
                return-void
                :morphe_normal_h
                nop
            """.trimIndent(),
        )

        // 5. Disable C++ EdgeToEdgeBottomChinSceneLayer (Lpf5;).
        val bottomChinShowing = mutableClassDefBy(BOTTOM_CHIN_SCENE_LAYER).methods.firstOrNull {
            it.name == "o1" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("o1()Z not found in $BOTTOM_CHIN_SCENE_LAYER.")
        forceReturnZero(bottomChinShowing)

        // 6. Zero C++ TopToolbarSceneLayer backdrop, URL color, and shadow.
        val binderClass = mutableClassDefBy(TOP_TOOLBAR_VIEW_BINDER)
        var binderMethod: MutableMethod? = null
        var binderJniIdx = -1
        for (method in binderClass.methods) {
            if (method.parameterTypes != listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;") ||
                method.returnType != "V"
            ) {
                continue
            }
            val insns = method.implementation?.instructions ?: continue
            val idx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "LJ/N;" && ref.name == "VFFFIIIIJOOZZZ"
                    }
            }
            if (idx >= 0) {
                binderMethod = method
                binderJniIdx = idx
                break
            }
        }
        val targetMethod = binderMethod
            ?: throw PatchException("LJ/N;->VFFFIIIIJOOZZZ caller not found in $TOP_TOOLBAR_VIEW_BINDER.")
        val insns = targetMethod.implementation?.instructions
            ?: throw PatchException("$TOP_TOOLBAR_VIEW_BINDER.${targetMethod.name} has no implementation.")
        val startReg = (insns[binderJniIdx] as RegisterRangeInstruction).startRegister

        val toolbarBgReg = startReg + 4    // Ligh.e (TOOLBAR_BACKGROUND_COLOR)
        val urlBarColorReg = startReg + 6  // Ligh.f (URL_BAR_COLOR)
        val showShadowReg = startReg + 11  // Ligh.d (SHOW_SHADOW)

        targetMethod.addInstructions(
            binderJniIdx,
            """
                const/16 v$toolbarBgReg, 0x0
                const/16 v$urlBarColorReg, 0x0
                const/16 v$showShadowReg, 0x0
            """.trimIndent(),
        )
    }
}
