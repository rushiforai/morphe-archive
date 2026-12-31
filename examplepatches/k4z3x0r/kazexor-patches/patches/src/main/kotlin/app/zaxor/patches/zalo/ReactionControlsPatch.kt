/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ZALO_REACTION_PICKER_CONTAINER_VIEW =
    "Lcom/zing/zalo/ui/widget/reaction/ReactionPickerContainerView;"

private object ReactionControlsMeasureFingerprint : Fingerprint(
    definingClass = ZALO_REACTION_PICKER_VIEW,
    name = "onMeasure",
    parameters = listOf("I", "I"),
    returnType = "V",
)

private object ReactionControlsLayoutFingerprint : Fingerprint(
    definingClass = ZALO_REACTION_PICKER_VIEW,
    name = "onLayout",
    parameters = listOf("Z", "I", "I", "I", "I"),
    returnType = "V",
)

internal val reactionControlsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.REACTION_CONTROLS)

        check(ZaloReactionAndComposerAnchor.ReactionPickerInitFingerprint.matchAll(1..1).size == 1)
        check(ReactionControlsMeasureFingerprint.matchAll(1..1).size == 1)
        check(ReactionControlsLayoutFingerprint.matchAll(1..1).size == 1)

        val baseInit = ZaloReactionAndComposerAnchor.ReactionPickerInitFingerprint.method
        val onMeasure = ReactionControlsMeasureFingerprint.method
        val onLayout = ReactionControlsLayoutFingerprint.method
        val quickHeart = ZaloReactionAndComposerAnchor.resolveChatRowQuickHeartMethod()

        // Structurally resolve listener send method and reaction model class (zero hardcoded R8 names).
        val listenerType = baseInit.parameterTypes[3].toString()
        val listenerCls = classDefBy(listenerType)
        val sendMethod = listenerCls.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                m.parameterTypes[0].toString().startsWith("L")
        }
        val modelDescriptor = sendMethod.parameterTypes[0].toString()
        val modelBinaryName = modelDescriptor.removePrefix("L").removeSuffix(";").replace('/', '.')
        val modelCls = classDefBy(modelDescriptor)
        val factoryMethod = modelCls.methods.singleOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == modelDescriptor &&
                m.parameterTypes.size == 4 &&
                m.parameterTypes[0].toString() == "I" &&
                m.parameterTypes[1].toString() == "I" &&
                m.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                m.parameterTypes[3].toString() == "J"
        }
        val pickerCls = classDefBy(ZALO_REACTION_PICKER_VIEW)
        val pickerSourceField = pickerCls.instanceFields
            .singleOrNull { it.type == "Ljava/lang/String;" }?.name
            ?: (baseInit.implementation?.instructions ?: emptyList()).mapNotNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                if (ref != null && ref.definingClass == ZALO_REACTION_PICKER_VIEW &&
                    ref.type == "Ljava/lang/String;"
                ) ref.name else null
            }.distinct().singleOrNull()
            ?: ""

        // Structurally disambiguate dismiss ()V (c2) from remove-all ()V (h2) on the listener interface:
        // In ReactionPickerView, dismiss ()V is invoked directly before the (Ljava/lang/String;)V expand
        // method (i4) AND called more often than remove-all. Never rely on alphabetical order.
        val voidListenerMethods = listenerCls.methods
            .filter { it.parameterTypes.isEmpty() && it.returnType == "V" }
            .map { it.name }
            .toSet()
        val expandListenerMethods = listenerCls.methods
            .filter { it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Ljava/lang/String;" && it.returnType == "V" }
            .map { it.name }
            .toSet()
        val callCounts = LinkedHashMap<String, Int>()
        var dismissBeforeExpand: String? = null
        var expandMethodResolved: String? = null
        for (m in pickerCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (idx in insns.indices) {
                val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != listenerType) continue
                if (ref.parameterTypes.isEmpty() && ref.returnType == "V" && ref.name in voidListenerMethods) {
                    callCounts[ref.name] = (callCounts[ref.name] ?: 0) + 1
                }
                if (ref.name in expandListenerMethods && idx > 0) {
                    if (expandMethodResolved == null) expandMethodResolved = ref.name
                    for (back in 1..minOf(4, idx)) {
                        val prevRef = (insns[idx - back] as? ReferenceInstruction)?.reference as? MethodReference
                        if (prevRef != null && prevRef.definingClass == listenerType &&
                            prevRef.parameterTypes.isEmpty() && prevRef.returnType == "V" &&
                            prevRef.name in voidListenerMethods
                        ) {
                            dismissBeforeExpand = prevRef.name
                            expandMethodResolved = ref.name
                            break
                        }
                    }
                }
            }
        }
        val dismissMethod = dismissBeforeExpand
            ?: callCounts.entries.maxByOrNull { it.value }?.key
            ?: voidListenerMethods.singleOrNull()
        val expandMethod = expandMethodResolved ?: expandListenerMethods.singleOrNull().orEmpty()
        check(!dismissMethod.isNullOrEmpty()) { "Could not resolve dismiss method on $listenerType" }
        bakeStringStub(REACTION_CONTROLS, "bakedReactionModelClass", modelBinaryName)
        bakeStringStub(REACTION_CONTROLS, "bakedReactionFactoryMethod", factoryMethod?.name ?: "")
        bakeStringStub(REACTION_CONTROLS, "bakedPickerSourceField", pickerSourceField)
        bakeStringStub(REACTION_CONTROLS, "bakedListenerSendMethod", sendMethod.name)
        bakeStringStub(REACTION_CONTROLS, "bakedListenerDismissMethod", dismissMethod)

        // Hook ReactionPickerContainerView's hit-test method so tapping the "+ Emoji bất kỳ" button
        // below the reaction bubble is NOT treated as an outside tap that immediately dismisses the picker.
        val containerCls = mutableClassDefBy(ZALO_REACTION_PICKER_CONTAINER_VIEW)
        val containerHitTest = containerCls.methods.single { m ->
            m.returnType == "Z" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroid/view/MotionEvent;" &&
                m.name != "dispatchHoverEvent" &&
                m.name != "onInterceptTouchEvent" &&
                (m.implementation?.instructions ?: emptyList()).any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == "Landroid/graphics/Rect;" && ref.name == "contains"
                } &&
                (m.implementation?.instructions ?: emptyList()).any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == ZALO_REACTION_PICKER_CONTAINER_VIEW && ref.name == "onClick"
                }
        }
        val containerFirst = checkNotNull(containerHitTest.implementation).instructions.first()
        containerHitTest.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $REACTION_CONTROLS->isTouchOnCustomEmojiButton(Landroid/view/ViewGroup;Landroid/view/MotionEvent;)Z
                move-result v0
                if-eqz v0, :zaxor_allow_reaction_container_hit_test
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_reaction_container_hit_test", containerFirst),
        )

        fun hookVoidExits(method: MutableMethod, helperName: String) {
            val hooked = app.zaxor.patches.shared.insertSafeReturnVoidHook(
                method,
                "invoke-static/range {p0 .. p0}, $REACTION_CONTROLS->$helperName(Landroid/view/View;)V",
                "Zalo/ReactionControls/$helperName",
                0,
            )
            check(hooked > 0)
        }

        // baseInit & onMeasure never overwrite p0; ReactionPickerInContextMenuView delegates through
        // super.<init> (baseInit) and dispatches on runtime class name inside onReactionPickerCreated.
        hookVoidExits(baseInit, "onReactionPickerCreated")
        hookVoidExits(onMeasure, "afterMeasure")

        // onLayout reuses p0 before return-void, so wrap via shared verifier-safe trampoline.
        val pickerMutableCls = mutableClassDefBy(ZALO_REACTION_PICKER_VIEW)
        val onLayoutWrapper = ZaloPolicyKernel.wrapVoidMethodWithPostHook(
            cls = pickerMutableCls,
            orig = onLayout,
            postHookSmali = "invoke-static/range {p0 .. p0}, $REACTION_CONTROLS->afterLayout(Landroid/view/View;)V",
        )

        val qhFirst = checkNotNull(quickHeart.implementation).instructions.first()
        quickHeart.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $REACTION_CONTROLS->isReactionBarHidden()Z
                move-result v0
                if-eqz v0, :zaxor_allow_quick_heart_ctrl
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_quick_heart_ctrl", qhFirst),
        )

        // Structurally resolve Zalo's native expanded-reaction feature gate invoked inside
        // ReactionPickerView.<init> right before storing the boolean expand-button flag
        // (invoke-virtual ()Z -> move-result -> iput-boolean on ReactionPickerView; zero hardcoded R8 names).
        val baseInsns = checkNotNull(baseInit.implementation).instructions.toList()
        var expandGateMethod: MutableMethod? = null
        for (idx in 0 until baseInsns.size - 2) {
            val ins = baseInsns[idx]
            if (ins.opcode != Opcode.INVOKE_VIRTUAL) continue
            val mRef = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (mRef.returnType != "Z" || mRef.parameterTypes.isNotEmpty()) continue
            if (mRef.definingClass.startsWith("Landroid/") || mRef.definingClass.startsWith("Ljava/")) continue
            val next1 = baseInsns[idx + 1]
            val next2 = baseInsns[idx + 2]
            if (next1.opcode == Opcode.MOVE_RESULT && next2.opcode == Opcode.IPUT_BOOLEAN) {
                val fRef = (next2 as? ReferenceInstruction)?.reference as? FieldReference
                if (fRef != null && fRef.definingClass == ZALO_REACTION_PICKER_VIEW && fRef.type == "Z") {
                    val gateCls = mutableClassDefBy(mRef.definingClass)
                    expandGateMethod = gateCls.methods.singleOrNull { m ->
                        m.name == mRef.name && m.returnType == "Z" && m.parameterTypes.isEmpty()
                    }
                    if (expandGateMethod != null) break
                }
            }
        }
        val registeredHooks = mutableListOf(baseInit, onMeasure, onLayoutWrapper, quickHeart, containerHitTest)
        if (expandGateMethod != null) {
            val gateImpl = checkNotNull(expandGateMethod.implementation)
            check(gateImpl.registerCount >= 2 && ZaloPolicyKernel.isV0UnusedBeforeFirstWrite(expandGateMethod)) {
                "Expand-reaction gate ${expandGateMethod.definingClass}->${expandGateMethod.name} cannot safely use v0"
            }
            val gateFirst = gateImpl.instructions.first()
            expandGateMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $REACTION_CONTROLS->isNativeExpandReactionUnlocked()Z
                    move-result v0
                    if-eqz v0, :zaxor_keep_native_expand_gate
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_keep_native_expand_gate", gateFirst),
            )
            registeredHooks.add(expandGateMethod)
        }

        // #399: intercept before the listener dismisses the very view that owns our dialog.
        // Leave both native calls intact when the extension declines the tap.
        val touch = pickerMutableCls.methods.single {
            it.name == "onTouchEvent" && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
        }
        val body = checkNotNull(touch.implementation)
        val code = body.instructions.toList()
        fun receiver(index: Int): Int? = when (val ins = code[index]) {
            is FiveRegisterInstruction -> ins.registerC
            is RegisterRangeInstruction -> ins.startRegister
            else -> null
        }
        val dismissIndex = (1 until code.lastIndex).single { i ->
            val close = (code[i] as? ReferenceInstruction)?.reference as? MethodReference ?: return@single false
            val open = (code[i + 1] as? ReferenceInstruction)?.reference as? MethodReference ?: return@single false
            close.definingClass == listenerType && close.name == dismissMethod && close.parameterTypes.isEmpty() &&
                close.returnType == "V" && open.definingClass == listenerType && open.name == expandMethod &&
                open.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && open.returnType == "V" &&
                receiver(i) != null && receiver(i) == receiver(i + 1) && code[i - 1].opcode == Opcode.IF_NEZ
        }
        // The preceding if-nez guarantees zero on fallthrough. A false result restores that exact value.
        val result = (code[dismissIndex - 1] as OneRegisterInstruction).registerA
        val read = code[dismissIndex - 2]
        check(read.opcode == Opcode.IGET_BOOLEAN)
        val flag = read as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
        val owner = flag.registerB
        check(flag.registerA == result && owner == body.registerCount - 2)
        check(((read as ReferenceInstruction).reference as FieldReference).definingClass == ZALO_REACTION_PICKER_VIEW)
        val listener = checkNotNull(receiver(dismissIndex))
        check(owner in 0..15 && listener in 0..15 && result != owner && result != listener)
        touch.addInstructionsWithLabels(
            dismissIndex,
            """
                invoke-static {v$owner, v$listener}, $REACTION_CONTROLS->tryOpenNativeEmoji(Landroid/view/ViewGroup;Ljava/lang/Object;)Z
                move-result v$result
                if-eqz v$result, :zaxor_native_reaction_pair
                return v$result
            """.trimIndent(),
            ExternalLabel("zaxor_native_reaction_pair", code[dismissIndex]),
        )
        registeredHooks.add(touch)

        // Structural hook for media viewer quick-reaction list: replace first entry with custom default emoji.
        val viewerReactionsFp = Fingerprint(
            returnType = "Ljava/util/List;",
            parameters = emptyList(),
            filters = listOf(methodCall(definingClass = modelDescriptor, name = "a")),
        )
        viewerReactionsFp.matchAll(0..1).forEach { match ->
            val viewerMethod = match.method
            val returns = viewerMethod.implementation?.instructions?.toList()?.withIndex()
                ?.filter { it.value.opcode == Opcode.RETURN_OBJECT }
                ?.reversed() ?: emptyList()
            for ((retIdx, retInsn) in returns) {
                val listReg = (retInsn as OneRegisterInstruction).registerA
                viewerMethod.addInstructions(
                    retIdx,
                    """
                        invoke-static/range {v$listReg .. v$listReg}, $REACTION_CONTROLS->filterViewerReactions(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$listReg
                    """.trimIndent(),
                )
            }
            if (returns.isNotEmpty() && viewerMethod !in registeredHooks) {
                registeredHooks.add(viewerMethod)
            }
        }

        registerHooks(PatchId.REACTION_CONTROLS, *registeredHooks.toTypedArray())
        attachZaxorSettings("attachReactionControls")
    }
}
