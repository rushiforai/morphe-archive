/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val REACTION_PICKER_VIEW = "Lcom/zing/zalo/ui/widget/reaction/ReactionPickerView;"

private object ReactionControlsBaseInitFingerprint : Fingerprint(
    definingClass = REACTION_PICKER_VIEW,
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Z", "Ljava/lang/String;", "L", "Ljava/lang/String;"),
    returnType = "V",
)

private object ReactionControlsMeasureFingerprint : Fingerprint(
    definingClass = REACTION_PICKER_VIEW,
    name = "onMeasure",
    parameters = listOf("I", "I"),
    returnType = "V",
)

private object ReactionControlsLayoutFingerprint : Fingerprint(
    definingClass = REACTION_PICKER_VIEW,
    name = "onLayout",
    parameters = listOf("Z", "I", "I", "I", "I"),
    returnType = "V",
)

private object ReactionControlsQuickHeartFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;",
    name = "I",
    parameters = listOf("Lv9h;", "Lh04;"),
    returnType = "Z",
)

@Suppress("unused")
val reactionControlsPatch = patch(
    name = "Reaction controls",
    description = "Opt-in toggles in Zaxor Settings to either hide the chat reaction bar & suppress accidental heart gestures, or add a custom arbitrary Unicode emoji reaction picker button.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.REACTION_CONTROLS)

        check(ReactionControlsBaseInitFingerprint.matchAll(1..1).size == 1)
        check(ReactionControlsMeasureFingerprint.matchAll(1..1).size == 1)
        check(ReactionControlsLayoutFingerprint.matchAll(1..1).size == 1)
        check(ReactionControlsQuickHeartFingerprint.matchAll(1..1).size == 1)

        val baseInit = ReactionControlsBaseInitFingerprint.method
        val onMeasure = ReactionControlsMeasureFingerprint.method
        val onLayout = ReactionControlsLayoutFingerprint.method
        val quickHeart = ReactionControlsQuickHeartFingerprint.method

        // Structurally resolve listener send method (t4(Lm9l;, String)V) and reaction model class (m9l).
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
        val pickerCls = classDefBy(REACTION_PICKER_VIEW)
        val voidListenerMethods = listenerCls.methods
            .filter { it.parameterTypes.isEmpty() && it.returnType == "V" }
            .map { it.name }
            .toSet()
        // Resolve the dismiss method invoked on listenerType from ReactionPickerView (c2()V in 26.12.01).
        val dismissMethod = pickerCls.methods.flatMap { m ->
            (m.implementation?.instructions ?: emptyList()).mapNotNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                if (ref != null && ref.definingClass == listenerType && ref.parameterTypes.isEmpty()
                    && ref.returnType == "V" && ref.name in voidListenerMethods) ref.name else null
            }
        }.distinct().let { hits ->
            hits.singleOrNull() ?: voidListenerMethods.minOrNull()
        }
        check(!dismissMethod.isNullOrEmpty()) { "Could not resolve dismiss method on $listenerType" }
        bakeStringStub(REACTION_CONTROLS, "bakedReactionModelClass", modelBinaryName)
        bakeStringStub(REACTION_CONTROLS, "bakedListenerSendMethod", sendMethod.name)
        bakeStringStub(REACTION_CONTROLS, "bakedListenerDismissMethod", dismissMethod)

        fun hookVoidExits(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, helperName: String) {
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

        // onLayout reuses p0 (v4) before return-void, so wrap it with a verifier-safe trampoline.
        val pickerMutableCls = mutableClassDefBy(REACTION_PICKER_VIEW)
        val layoutImpl = checkNotNull(onLayout.implementation)
        val layoutParams = onLayout.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) }
        val layoutCopyName = "${onLayout.name}\$zaxorOrig"
        val layoutCopy = ImmutableMethod(
            onLayout.definingClass,
            layoutCopyName,
            layoutParams,
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            onLayout.annotations,
            onLayout.hiddenApiRestrictions,
            MutableMethodImplementation(layoutImpl),
        ).toMutable()
        val layoutParamWords = 1 + onLayout.parameterTypes.size
        val layoutParamDesc = onLayout.parameterTypes.joinToString("")
        val onLayoutWrapper = ImmutableMethod(
            onLayout.definingClass,
            onLayout.name,
            layoutParams,
            "V",
            onLayout.accessFlags,
            onLayout.annotations,
            onLayout.hiddenApiRestrictions,
            MutableMethodImplementation(layoutParamWords),
        ).toMutable()
        onLayoutWrapper.addInstructions(
            0,
            """
                invoke-direct/range {p0 .. p${layoutParamWords - 1}}, ${onLayout.definingClass}->$layoutCopyName($layoutParamDesc)V
                invoke-static/range {p0 .. p0}, $REACTION_CONTROLS->afterLayout(Landroid/view/View;)V
                return-void
            """.trimIndent(),
        )
        pickerMutableCls.methods.remove(onLayout)
        pickerMutableCls.methods.add(layoutCopy)
        pickerMutableCls.methods.add(onLayoutWrapper)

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

        registerHooks(PatchId.REACTION_CONTROLS, baseInit, onMeasure, onLayoutWrapper, quickHeart)
        attachZaxorSettings("attachReactionControls")
    }
}
