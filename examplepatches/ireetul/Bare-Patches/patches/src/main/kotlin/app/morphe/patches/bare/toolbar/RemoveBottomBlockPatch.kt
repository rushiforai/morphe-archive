package app.morphe.patches.bare.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val TOOLBAR_PHONE =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarPhone;"
private const val TOOLBAR_CONTROL_CONTAINER =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarControlContainer;"
private const val COMPOSITOR_VIEW_HOLDER =
    "Lorg/chromium/chrome/browser/compositor/CompositorViewHolder;"
private const val TAB_WEB_CONTENTS_DELEGATE =
    "Lorg/chromium/chrome/browser/tab/TabWebContentsDelegateAndroidImpl;"
private const val TAB_INTERFACE =
    "Lorg/chromium/chrome/browser/tab/Tab;"
private const val PROPERTY_MODEL =
    "Lorg/chromium/ui/modelutil/PropertyModel;"

private val browserControlsVisibilityFingerprint = fingerprint {
    returns("I")
    parameters()
    custom { method, _ ->
        val insns = method.implementation?.instructions ?: return@custom false
        val readsContainer = insns.any { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as ReferenceInstruction).reference as FieldReference).type == TOOLBAR_CONTROL_CONTAINER
        }
        val callsGetVisibility = insns.any { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == "Landroid/view/View;" &&
                        ref.name == "getVisibility" &&
                        ref.parameterTypes.isEmpty()
                }
        }
        readsContainer && callsGetVisibility
    }
}

private val topToolbarMediatorUpdateVisibilityFingerprint = fingerprint {
    returns("V")
    parameters()
    custom { method, _ ->
        val insns = method.implementation?.instructions ?: return@custom false
        var callsIsNativePage = false
        var callsIsTwa = false
        for (insn in insns) {
            if (insn.opcode == Opcode.INVOKE_INTERFACE) {
                val ref = (insn as ReferenceInstruction).reference as MethodReference
                if (ref.definingClass == TAB_INTERFACE) {
                    if (ref.name == "isNativePage") callsIsNativePage = true
                    if (ref.name == "isTrustedWebActivity") callsIsTwa = true
                }
            }
        }
        callsIsNativePage && callsIsTwa
    }
}

private val bottomChinSceneLayerFingerprint = fingerprint {
    parameters(
        "Landroid/graphics/RectF;",
        "Lorg/chromium/ui/resources/ResourceManager;",
    )
    custom { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == "LJ/N;" && ref.name == "VFIIIIJOZ"
                }
        } == true
    }
}

private val secondaryBottomChinSceneLayerFingerprint = fingerprint {
    returns("V")
    parameters(PROPERTY_MODEL)
    custom { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == "LJ/N;" && ref.name == "VIIIIIIIIIJOO"
                }
        } == true
    }
}

private val topToolbarViewBinderFingerprint = fingerprint {
    returns("V")
    parameters("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;")
    custom { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == "LJ/N;" && ref.name == "VFFFIIIIJOOZZZ"
                }
        } == true
    }
}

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
val removeBottomBlockPatch = bytecodePatch(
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
        // Resolve BrowserControlsManager class and its getAndroidControlsVisibility()I method.
        val browserControlsVisibilityMethod = browserControlsVisibilityFingerprint.method
        val browserControlsClass = browserControlsVisibilityMethod.definingClass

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
            throw PatchException("Outer toolbar ColorDrawable field not found in onFinishInflate.")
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

        // 2a. updateContentViewChildrenDimension (formerly O()V): zero bottomMargin float.
        val updateChildrenMethod = holderClass.methods.firstOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.CONST_STRING &&
                        ((insn as ReferenceInstruction).reference as StringReference).string ==
                        "CompositorViewHolder:updateContentViewChildrenDimension"
                } == true
        } ?: throw PatchException("updateContentViewChildrenDimension()V not found in $COMPOSITOR_VIEW_HOLDER.")

        val oInsns = updateChildrenMethod.implementation?.instructions
            ?: throw PatchException("${updateChildrenMethod.name} has no implementation.")

        val intToFloatIdx = oInsns.indexOfFirst { it.opcode == Opcode.INT_TO_FLOAT }
        if (intToFloatIdx < 0) {
            throw PatchException("int-to-float for bottomMargin not found in ${updateChildrenMethod.name}.")
        }
        val bottomMarginFloatReg = (oInsns[intToFloatIdx] as TwoRegisterInstruction).registerA
        updateChildrenMethod.replaceInstruction(intToFloatIdx, "const/16 v$bottomMarginFloatReg, 0x0")

        // 2b. updateControlsResizeView (formerly L()V): called by updateContentViewChildrenDimension.
        val resizeCallRef = oInsns.lastOrNull { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == COMPOSITOR_VIEW_HOLDER &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == "V"
                }
        }?.let { (it as ReferenceInstruction).reference as MethodReference }
            ?: throw PatchException("updateControlsResizeView()V call not found in ${updateChildrenMethod.name}.")

        val updateControlsResizeMethod = holderClass.methods.firstOrNull {
            it.name == resizeCallRef.name && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("${resizeCallRef.name}()V not found in $COMPOSITOR_VIEW_HOLDER.")

        val lInsns = updateControlsResizeMethod.implementation?.instructions
            ?: throw PatchException("${updateControlsResizeMethod.name} has no implementation.")

        val vIputIdx = lInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.IPUT_BOOLEAN &&
                ((insn as ReferenceInstruction).reference as FieldReference).definingClass == COMPOSITOR_VIEW_HOLDER
        }
        if (vIputIdx < 0) {
            throw PatchException("iput-boolean mControlsResizeView not found in ${updateControlsResizeMethod.name}.")
        }

        val branchIdx = (vIputIdx - 1 downTo 0).firstOrNull { idx ->
            lInsns[idx].opcode == Opcode.IF_GT
        } ?: throw PatchException("if-gt before mControlsResizeView write not found in ${updateControlsResizeMethod.name}.")

        val bottomMinHeightField = (branchIdx - 1 downTo maxOf(0, branchIdx - 4)).firstNotNullOfOrNull { idx ->
            val insn = lInsns[idx]
            if (insn.opcode == Opcode.IGET) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == browserControlsClass && ref.type == "I") ref else null
            } else {
                null
            }
        } ?: throw PatchException("bottomControlsMinHeight field read not found before if-gt.")

        val subIntIdx = (branchIdx - 1 downTo maxOf(0, branchIdx - 8)).firstOrNull { idx ->
            lInsns[idx].opcode == Opcode.SUB_INT_2ADDR || lInsns[idx].opcode == Opcode.SUB_INT
        } ?: throw PatchException("sub-int before bottomControlsMinHeight check not found.")

        val bottomHeightField = (subIntIdx - 1 downTo maxOf(0, subIntIdx - 8)).firstNotNullOfOrNull { idx ->
            val insn = lInsns[idx]
            if (insn.opcode == Opcode.IGET) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == browserControlsClass && ref.type == "I") ref else null
            } else {
                null
            }
        } ?: throw PatchException("bottomControlsHeight field read not found before sub-int.")

        updateControlsResizeMethod.replaceInstruction(branchIdx, "nop")

        // 2c. updateWebContentsSize (formerly W(Tab)V): called by updateControlsResizeView.
        val updateSizeCallRef = lInsns.firstOrNull { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == COMPOSITOR_VIEW_HOLDER &&
                        ref.parameterTypes == listOf(TAB_INTERFACE) &&
                        ref.returnType == "V"
                }
        }?.let { (it as ReferenceInstruction).reference as MethodReference }
            ?: throw PatchException("updateWebContentsSize(Tab)V call not found in ${updateControlsResizeMethod.name}.")

        val updateWebContentsSizeMethod = holderClass.methods.firstOrNull {
            it.name == updateSizeCallRef.name &&
                it.parameterTypes == listOf(TAB_INTERFACE) &&
                it.returnType == "V"
        } ?: throw PatchException("${updateSizeCallRef.name}(Tab)V not found in $COMPOSITOR_VIEW_HOLDER.")

        val wInsns = updateWebContentsSizeMethod.implementation?.instructions
            ?: throw PatchException("${updateWebContentsSizeMethod.name} has no implementation.")

        val bottomFieldGetIndices = wInsns.indices.filter { idx ->
            val insn = wInsns[idx]
            insn.opcode == Opcode.IGET &&
                ((insn as ReferenceInstruction).reference as FieldReference).let { ref ->
                    ref == bottomMinHeightField || ref == bottomHeightField
                }
        }
        if (bottomFieldGetIndices.size < 2) {
            throw PatchException("Expected bottom controls height reads in ${updateWebContentsSizeMethod.name}.")
        }
        for (idx in bottomFieldGetIndices.asReversed()) {
            val destReg = (wInsns[idx] as TwoRegisterInstruction).registerA
            updateWebContentsSizeMethod.replaceInstruction(idx, "const/16 v$destReg, 0x0")
        }

        // 3. TabWebContentsDelegateAndroidImpl: stop C++ LayerTreeHostImpl bottom clipping.
        val delegateClass = mutableClassDefBy(TAB_WEB_CONTENTS_DELEGATE)

        val getBottomHeight = delegateClass.methods.firstOrNull {
            it.name == "getBottomControlsHeight" && it.parameterTypes.isEmpty() && it.returnType == "I"
        } ?: throw PatchException("getBottomControlsHeight()I not found in $TAB_WEB_CONTENTS_DELEGATE.")
        forceReturnZero(getBottomHeight)

        delegateClass.methods.firstOrNull {
            it.name == "getBottomControlsMinHeight" && it.parameterTypes.isEmpty() && it.returnType == "I"
        }?.let(::forceReturnZero)

        // 4. TopToolbarOverlayMediator: hide C++ snapshot while live Android bar is visible.
        val updateVisibilityMethod = topToolbarMediatorUpdateVisibilityFingerprint.method
        val mediatorClass = updateVisibilityMethod.definingClass
        val mediatorInsns = updateVisibilityMethod.implementation?.instructions
            ?: throw PatchException("$mediatorClass.${updateVisibilityMethod.name} has no implementation.")

        val mediatorControlsField = mediatorInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == mediatorClass && ref.type == browserControlsClass) ref else null
            } else {
                null
            }
        } ?: throw PatchException("BrowserControlsManager field not found in $mediatorClass.")

        val mediatorModelField = mediatorInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == mediatorClass && ref.type == PROPERTY_MODEL) ref else null
            } else {
                null
            }
        } ?: throw PatchException("PropertyModel field not found in $mediatorClass.")

        val setBoolMethod = mediatorInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                val ref = (insn as ReferenceInstruction).reference as MethodReference
                if (ref.definingClass == PROPERTY_MODEL &&
                    ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[1] == "Z" &&
                    ref.returnType == "V"
                ) {
                    ref
                } else {
                    null
                }
            } else {
                null
            }
        } ?: throw PatchException("PropertyModel.set(WritableBooleanPropertyKey, Z)V not found in $mediatorClass.")

        val boolKeyType = setBoolMethod.parameterTypes[0].toString()
        val visibleKeyField = mediatorInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.SGET_OBJECT) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.type == boolKeyType) ref else null
            } else {
                null
            }
        } ?: throw PatchException("VISIBLE PropertyKey static field not found in $mediatorClass.")

        updateVisibilityMethod.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, ${mediatorControlsField.definingClass}->${mediatorControlsField.name}:${mediatorControlsField.type}
                if-eqz v0, :morphe_normal_h
                invoke-virtual { v0 }, $browserControlsClass->${browserControlsVisibilityMethod.name}()I
                move-result v0
                if-nez v0, :morphe_normal_h
                iget-object v0, p0, ${mediatorModelField.definingClass}->${mediatorModelField.name}:${mediatorModelField.type}
                if-eqz v0, :morphe_normal_h
                sget-object v1, ${visibleKeyField.definingClass}->${visibleKeyField.name}:${visibleKeyField.type}
                const/4 v2, 0x0
                invoke-virtual { v0, v1, v2 }, $PROPERTY_MODEL->${setBoolMethod.name}($boolKeyType Z)V
                return-void
                :morphe_normal_h
                nop
            """.trimIndent().replace("($boolKeyType Z)V", "(${boolKeyType}Z)V"),
        )

        // 5. Disable C++ bottom chin SceneLayers dynamically.
        val bottomChinShowing = bottomChinSceneLayerFingerprint.classDef.methods.firstOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("isSceneOverlayTreeShowing()Z not found in bottom chin SceneLayer.")
        forceReturnZero(bottomChinShowing)

        val secondaryChinClass = secondaryBottomChinSceneLayerFingerprint.classDef

        val secondarySetVisible = secondaryChinClass.methods.firstOrNull {
            it.parameterTypes == listOf("Z") && it.returnType == "V"
        } ?: throw PatchException("setIsVisible(Z)V not found in secondary bottom chin SceneLayer.")
        secondarySetVisible.addInstructions(0, "const/4 p1, 0x0")

        val secondaryIsShowing = secondaryChinClass.methods.firstOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("isSceneOverlayTreeShowing()Z not found in secondary bottom chin SceneLayer.")
        forceReturnZero(secondaryIsShowing)

        // 6. Zero C++ TopToolbarSceneLayer backdrop, URL color, and shadow.
        val targetMethod = topToolbarViewBinderFingerprint.method
        val insns = targetMethod.implementation?.instructions
            ?: throw PatchException("${targetMethod.definingClass}.${targetMethod.name} has no implementation.")

        val binderJniIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == "LJ/N;" && ref.name == "VFFFIIIIJOOZZZ"
                }
        }
        if (binderJniIdx < 0) {
            throw PatchException("LJ/N;->VFFFIIIIJOOZZZ not found in ${targetMethod.definingClass}.${targetMethod.name}.")
        }
        val startReg = (insns[binderJniIdx] as RegisterRangeInstruction).startRegister

        val toolbarBgReg = startReg + 4    // TOOLBAR_BACKGROUND_COLOR
        val urlBarColorReg = startReg + 6  // URL_BAR_COLOR
        val showShadowReg = startReg + 11  // SHOW_SHADOW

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
