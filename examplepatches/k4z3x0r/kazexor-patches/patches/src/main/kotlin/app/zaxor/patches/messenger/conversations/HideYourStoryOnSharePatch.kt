// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/HideYourStoryOnSharePatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.VOICE_STORY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val HOISTED_LOADER =
    "Lcom/facebook/messaging/sharing/broadcastflow/mutation/loader/plugins/sections/morewaystoshare/hoisted/BroadcastFlowHoistedMoreWaysToShareSectionsLoader;"
private const val UNHOISTED_ANCHOR =
    "messaging.sharing.broadcastflow.mutation.loader.sections.morewaystoshare.unhoisted.BroadcastFlowUnhoistedMoreWaysToShareSectionsLoader"

@Suppress("unused")
val hideYourStoryOnSharePatch = bytecodePatch(
    name = "Hide Your story when sharing",
    description = "Removes Messenger's Your Story target from Android's share sheet and the in-app Send-to list so you never post to Story by mistake. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_YOUR_STORY_ON_SHARE)
        var hooked = 0

        // 1) Resolve StoryRow class whose getId()String returns "ADD_TO_STORY_ID"
        var storyRowType: String? = null
        classDefForEach { cls ->
            if (storyRowType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val getId = cls.methods.firstOrNull {
                it.name == "getId" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" &&
                    it.implementation != null
            } ?: return@classDefForEach
            val insns = getId.implementation!!.instructions.toList()
            if (insns.size == 2 && "ADD_TO_STORY_ID" in getId.stringConstants()) {
                storyRowType = cls.type
            }
        }
        val rowType = storyRowType

        // 2) Hoisted loader
        if (rowType != null) {
            val hoistedCls = classDefByOrNull(HOISTED_LOADER)
            val hoistedM = hoistedCls?.methods?.firstOrNull { m ->
                m.parameterTypes.isEmpty() && m.returnType == "V" &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.NEW_INSTANCE &&
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type == rowType
                    } == true
            }
            if (hoistedM != null) {
                val m = mutableClassDefBy(hoistedCls).methods.first { it.hookId() == hoistedM.hookId() }
                val code = m.implementation!!.instructions.toList()
                val newIdx = code.indexOfFirst {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        ((it as ReferenceInstruction).reference as? TypeReference)?.type == rowType
                }
                val branchIdx = (newIdx - 1 downTo maxOf(0, newIdx - 6)).firstOrNull { code[it].opcode == Opcode.IF_EQZ }
                if (branchIdx != null) {
                    val bReg = (code[branchIdx] as OneRegisterInstruction).registerA
                    if (bReg < 16) {
                        m.addInstructions(
                            branchIdx,
                            """
                                invoke-static {v$bReg}, $VOICE_STORY_CLASS->shouldKeepShareStory(Z)Z
                                move-result v$bReg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }

            // 3) Unhoisted loader
            var unhoistedTarget: Pair<String, String>? = null
            classDefForEach { cls ->
                if (unhoistedTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    if (m.implementation == null) continue
                    if (UNHOISTED_ANCHOR !in m.stringConstants()) continue
                    if (m.implementation!!.instructions.any {
                            it.opcode == Opcode.NEW_INSTANCE &&
                                ((it as ReferenceInstruction).reference as? TypeReference)?.type == rowType
                        }
                    ) {
                        unhoistedTarget = cls.type to m.hookId()
                        break
                    }
                }
            }
            unhoistedTarget?.let { (clsType, methodId) ->
                val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
                val code = m.implementation!!.instructions.toList()
                val newIdx = code.indexOfFirst {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        ((it as ReferenceInstruction).reference as? TypeReference)?.type == rowType
                }
                val eqIdx = (newIdx - 1 downTo maxOf(0, newIdx - 40)).firstOrNull { idx ->
                    if (code[idx].opcode != Opcode.IF_EQ) return@firstOrNull false
                    val sReg = (code[idx] as TwoRegisterInstruction).registerA
                    val defIdx = (idx - 1 downTo maxOf(0, idx - 6)).firstOrNull { j ->
                        (code[j] as? OneRegisterInstruction)?.registerA == sReg
                    }
                    defIdx != null && code[defIdx].opcode == Opcode.IGET_OBJECT
                }
                if (eqIdx != null) {
                    val eq = code[eqIdx] as TwoRegisterInstruction
                    val stateReg = eq.registerA
                    val skipReg = eq.registerB
                    if (stateReg < 16 && skipReg < 16) {
                        m.addInstructions(
                            eqIdx,
                            """
                                invoke-static {v$stateReg, v$skipReg}, $VOICE_STORY_CLASS->filterStorySection(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                                move-result-object v$stateReg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                } else {
                    throw PatchException("Messenger hideYourStoryOnShare: Could not match unhoisted IF_EQ guard")
                }
            }
        }

        // 4) Share-sheet target component toggle ("com.facebook.messenger.intents.MediaEditShareIntentHandler")
        var shareToggle: Pair<String, String>? = null
        classDefForEach { cls ->
            if (shareToggle != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.name != "onActivityCreated" || m.implementation == null) continue
                if ("com.facebook.messenger.intents.MediaEditShareIntentHandler" in m.stringConstants()) {
                    shareToggle = cls.type to m.hookId()
                    break
                }
            }
        }
        shareToggle?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val strIdx = code.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                    "com.facebook.messenger.intents.MediaEditShareIntentHandler"
            }
            if (strIdx >= 0) {
                val callIdx = (strIdx + 1 until minOf(code.size, strIdx + 8)).firstOrNull { j ->
                    val ref = (code[j] as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
                    ref.parameterTypes.map { it.toString() } ==
                        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z")
                }
                if (callIdx != null) {
                    val enReg = code[callIdx].invokeRegisters().lastOrNull()
                    if (enReg != null) {
                        m.addInstructions(
                            callIdx,
                            """
                                invoke-static/range {v$enReg .. v$enReg}, $VOICE_STORY_CLASS->shouldEnableStoryShareTarget(Z)Z
                                move-result v$enReg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger hideYourStoryOnShare: Could not match any Your Story share surface")
        }
    }
}
