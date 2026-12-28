package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val KEYBOARD_VIEW_HOLDER_CLASS =
    "Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;"
private const val SOFT_KEY_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;"
private const val SOFT_KEY_DEF_CLASS =
    "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;"

internal val voiceSpacebarHookPatch = bytecodePatch(
    description = "Hook SoftKeyView and KeyboardViewHolder for the standalone GigaAM spacebar options.",
) {
    compatibleWith(VoiceConstants.STOCK)
    dependsOn(voiceExtensionCarrierPatch)

    finalize {
        val holderClass = mutableClassDefByOrNull(KEYBOARD_VIEW_HOLDER_CLASS)
            ?: error("GigaAM: KeyboardViewHolder not found")
        val holderDispatchTouch = holderClass.methods.firstOrNull {
            it.name == "dispatchTouchEvent" &&
                it.parameterTypes == listOf("Landroid/view/MotionEvent;") &&
                it.returnType == "Z"
        }
        if (holderDispatchTouch != null) {
            holderDispatchTouch.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0, p1}, ${VoiceConstants.ON_SPACEBAR_HOLDER_TOUCH}
                    move-result v0
                    if-eqz v0, :gigaam_stock_holder_touch
                    const/4 v0, 0x1
                    return v0
                    :gigaam_stock_holder_touch
                    nop
                """.trimIndent(),
            )
        } else {
            val superType = holderClass.superclass ?: "Landroid/widget/FrameLayout;"
            val syntheticDispatch = ImmutableMethod(
                holderClass.type,
                "dispatchTouchEvent",
                listOf(ImmutableMethodParameter("Landroid/view/MotionEvent;", null, "ev")),
                "Z",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p0, p1}, ${VoiceConstants.ON_SPACEBAR_HOLDER_TOUCH}
                        move-result v0
                        if-eqz v0, :gigaam_super_dispatch
                        const/4 v0, 0x1
                        return v0
                        :gigaam_super_dispatch
                        invoke-super {p0, p1}, $superType->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
                        move-result v0
                        return v0
                    """.trimIndent(),
                )
            }
            holderClass.methods.add(syntheticDispatch)
        }

        val softKeyView = mutableClassDefByOrNull(SOFT_KEY_VIEW_CLASS)
            ?: error("GigaAM: SoftKeyView not found")
        val softKeyBind = softKeyView.methods.firstOrNull {
            it.parameterTypes == listOf(SOFT_KEY_DEF_CLASS, "J") &&
                it.returnType == "Z" &&
                it.implementation != null
        } ?: error("GigaAM: SoftKeyView bind(SoftKeyDef, long)Z not found")

        val bindInstructions = softKeyBind.implementation!!.instructions
        val returns = softKeyBind.returnInstructionIndices().filter {
            bindInstructions[it].isOpcode("RETURN")
        }
        check(returns.isNotEmpty()) { "GigaAM: no RETURN in ${softKeyBind.definingClass}->${softKeyBind.name}" }
        val afterCall = "invoke-static {p0}, ${VoiceConstants.AFTER_SOFT_KEY_BIND}"
        returns.asReversed().forEach { returnIndex ->
            softKeyBind.addInstructions(returnIndex, afterCall)
        }

        wireVoiceImeDispatchBridge()
    }
}

private fun BytecodePatchContext.wireVoiceImeDispatchBridge() {
    val spacebarRuntime = mutableClassDefByOrNull(VoiceConstants.SPACEBAR_RUNTIME_CLASS) ?: return
    val bridge = spacebarRuntime.methods.firstOrNull {
        it.name == "dispatchVoiceImeViaGboard" &&
            it.parameterTypes == listOf("Landroid/inputmethodservice/InputMethodService;") &&
            it.returnType == "Z"
    } ?: return

    val imsClass = mutableClassDefByOrNull { classDef ->
        classDef.superclass == "Landroid/inputmethodservice/InputMethodService;" &&
            classDef.methods.any { it.name == "onStartInputView" } &&
            classDef.methods.any { it.name == "onWindowHidden" }
    } ?: return

    for (imsMethod in imsClass.methods) {
        if (imsMethod.parameterTypes.size != 1 || imsMethod.returnType != "Z") continue
        val insnCount = imsMethod.implementation?.instructions?.count() ?: 0
        if (insnCount < 200) continue

        val eventType = imsMethod.parameterTypes.single().toString()
        if (!eventType.startsWith("L") || eventType.startsWith("Landroid/") || eventType.startsWith("Ljava/")) {
            continue
        }
        val eventClass = mutableClassDefByOrNull(eventType) ?: continue
        val eventFactory = eventClass.methods.firstOrNull { m ->
            (m.accessFlags and 0x8) != 0 && // ACC_STATIC
                m.returnType == eventType &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString().let { p ->
                    p.startsWith("L") && !p.startsWith("Landroid/") && !p.startsWith("Ljava/") && p != eventType
                }
        } ?: continue

        val actionEntryType = eventFactory.parameterTypes.single().toString()
        val actionEntryClass = mutableClassDefByOrNull(actionEntryType) ?: continue
        val actionEntryInit = actionEntryClass.methods.firstOrNull { m ->
            m.name == "<init>" &&
                m.parameterTypes.size == 4 &&
                m.parameterTypes[0] == "I" &&
                m.parameterTypes[1].toString().startsWith("L") &&
                m.parameterTypes[2] == "Ljava/lang/Object;" &&
                m.parameterTypes[3] == "I"
        } ?: continue

        val intentionType = actionEntryInit.parameterTypes[1].toString()
        val replacement = ImmutableMethod(
            spacebarRuntime.type,
            bridge.name,
            bridge.parameters,
            bridge.returnType,
            bridge.accessFlags,
            bridge.annotations,
            bridge.hiddenApiRestrictions,
            MutableMethodImplementation(5),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    check-cast p0, ${imsClass.type}
                    new-instance v0, $actionEntryType
                    const/16 v1, -0x273a
                    const/4 v2, 0x0
                    const/4 v3, 0x0
                    invoke-direct {v0, v1, v2, v2, v3}, $actionEntryType-><init>(I${intentionType}Ljava/lang/Object;I)V
                    invoke-static {v0}, ${eventClass.type}->${eventFactory.name}($actionEntryType)$eventType
                    move-result-object v0
                    invoke-virtual {p0, v0}, ${imsClass.type}->${imsMethod.name}($eventType)Z
                    move-result v0
                    return v0
                """.trimIndent(),
            )
        }
        spacebarRuntime.methods.remove(bridge)
        spacebarRuntime.methods.add(replacement)
        return
    }
}
