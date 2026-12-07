// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/EnableChatHeadsAndSplitScreenPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.VOICE_STORY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val BUBBLES_ACTIVITY_CLASS =
    "Lcom/facebook/messaging/msys/thread/bubbles/activity/StaxThreadViewBubblesActivity;"

@Suppress("unused")
val enableChatHeadsAndSplitScreenPatch = patch(
    name = "Enable chat heads & split screen",
    description = "Unlocks Chat Heads and Android 11+ Native Bubbles (with Bubble keyboard inset fix) and enables full Android multi-window split-screen support in AndroidManifest. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.ENABLE_CHAT_HEADS_SPLIT)

        // 1) Manifest: ensure <application android:resizeableActivity="true">
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:resizeableActivity", "true")
        }

        // 2) Bytecode: hook ()Z eligibility gate (Build$VERSION.SDK_INT + !ActivityManager.isLowRamDevice())
        val chatHeadGates = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.isNotEmpty() || m.returnType != "Z" || m.implementation == null) continue
                val insns = m.implementation!!.instructions.toList()
                val checksSdkInt = insns.any { ins ->
                    ins.opcode == Opcode.SGET &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                            it.definingClass == "Landroid/os/Build\$VERSION;" && it.name == "SDK_INT"
                        } == true
                }
                val lowRamIdx = insns.indexOfFirst { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroid/app/ActivityManager;" && it.name == "isLowRamDevice"
                    } == true
                }
                if (checksSdkInt && lowRamIdx >= 0 && m.localRegisterCount() >= 1) {
                    val move = insns.getOrNull(lowRamIdx + 1)
                    val branch = insns.getOrNull(lowRamIdx + 2)
                    val invertedLowRamCheck = move?.opcode == Opcode.MOVE_RESULT &&
                        branch?.opcode == Opcode.IF_NEZ &&
                        (move as OneRegisterInstruction).registerA == (branch as OneRegisterInstruction).registerA
                    if (invertedLowRamCheck) {
                        chatHeadGates.add(cls.type to m.hookId())
                    }
                }
            }
        }
        chatHeadGates.singleOrNull()?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $RUNTIME_CLASS->shouldEnableChatHeads()Z
                    move-result v0
                    if-eqz v0, :stock_chat_heads
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("stock_chat_heads", m.getInstruction(0)),
            )
        }

        // 3) Structural Android Native Bubbles mode gate via StaxThreadViewBubblesActivity.onPostResume (0 hardcoded MC-IDs)
        val bubblesAct = classDefByOrNull(BUBBLES_ACTIVITY_CLASS)
        val onPostResume = bubblesAct?.methods?.firstOrNull {
            it.name == "onPostResume" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        val modeGateRef = onPostResume?.implementation?.instructions?.mapNotNull { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
            if (ref.returnType == "Z" && ref.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION)) {
                ref
            } else null
        }?.distinct()?.singleOrNull()

        if (modeGateRef != null) {
            val gateCls = classDefByOrNull(modeGateRef.definingClass)
            val gateMethod = gateCls?.methods?.firstOrNull {
                it.name == modeGateRef.name &&
                    it.returnType == "Z" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(FB_USER_SESSION) &&
                    it.implementation != null
            }
            if (gateMethod != null && gateMethod.localRegisterCount() >= 1) {
                val mutableGate = mutableClassDefBy(gateCls).methods.first { it.hookId() == gateMethod.hookId() }
                val code = mutableGate.implementation!!.instructions.toList()
                // Hook return after MobileConfigUnsafeContext.(J)Z call to force true when Android Bubbles mode is active
                val mcIdx = code.indexOfLast { ins ->
                    ins.opcode == Opcode.INVOKE_INTERFACE &&
                        ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;" &&
                                ref.returnType == "Z"
                        } == true
                }
                if (mcIdx >= 0 && code.getOrNull(mcIdx + 1)?.opcode == Opcode.MOVE_RESULT) {
                    val resReg = (code[mcIdx + 1] as OneRegisterInstruction).registerA
                    mutableGate.addInstructions(
                        mcIdx + 2,
                        """
                            invoke-static/range {v$resReg .. v$resReg}, $VOICE_STORY_CLASS->overrideNativeBubbleRollout(Z)Z
                            move-result v$resReg
                        """.trimIndent(),
                    )
                }
                // Entry guard: force false when user explicitly selected Chat Heads mode
                mutableGate.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $VOICE_STORY_CLASS->shouldForceChatHeadsOnly()Z
                        move-result v0
                        if-eqz v0, :stock_bubble_mode
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("stock_bubble_mode", mutableGate.getInstruction(0)),
                )
            }
        }

        // 4) Bubble Keyboard Fix (SoftInputDetectorNoDi — adjusts display height via API 30+ WindowInsets)
        var softInputTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (softInputTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasMarker = cls.methods.any { "SoftInputDetectorNoDi" in it.stringConstants() }
            if (!hasMarker) return@classDefForEach
            val m = cls.methods.firstOrNull { cand ->
                AccessFlags.STATIC.isSet(cand.accessFlags) &&
                    cand.returnType == "V" &&
                    cand.parameterTypes.map { it.toString() } ==
                    listOf("Landroid/view/View;", cls.type, "I", "Z") &&
                    cand.implementation != null
            }
            if (m != null) softInputTarget = cls.type to m.hookId()
        }
        softInputTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val dispIdx = code.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                    "Landroid/view/View;->getWindowVisibleDisplayFrame(Landroid/graphics/Rect;)V"
            }
            if (dispIdx >= 0) {
                val dispRegs = code[dispIdx].invokeRegisters()
                val viewReg = dispRegs.getOrNull(0)
                val rectReg = dispRegs.getOrNull(1)
                val rectTopIdx = (dispIdx + 1 until code.size).firstOrNull { i ->
                    code[i].opcode == Opcode.IGET &&
                        ((code[i] as ReferenceInstruction).reference as? FieldReference)?.toString() ==
                        "Landroid/graphics/Rect;->top:I" &&
                        code.getOrNull(i + 1)?.opcode == Opcode.ADD_INT_2ADDR
                }
                if (viewReg != null && rectReg != null && rectTopIdx != null && viewReg < 16 && rectReg < 16) {
                    val topReg = (code[rectTopIdx] as TwoRegisterInstruction).registerA
                    val addIns = code[rectTopIdx + 1] as TwoRegisterInstruction
                    val hReg = if (addIns.registerA == topReg) addIns.registerB else addIns.registerA
                    if (hReg < 16) {
                        m.addInstructions(
                            rectTopIdx,
                            """
                                invoke-static {v$hReg, v$viewReg, v$rectReg}, $VOICE_STORY_CLASS->adjustBubbleScreenHeight(ILandroid/view/View;Landroid/graphics/Rect;)I
                                move-result v$hReg
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }
}
