// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/HoldStoryAtEndPatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val STORY_FINISHED = "story_playback_finished"
private const val MONTAGE_VIEWER = "Lcom/facebook/messaging/montage/viewer/MontageViewerFragment;"

private data class StoryHookSite(val clsType: String, val methodId: String, val index: Int, val scratchReg: Int)

@Suppress("unused")
val holdStoryAtEndPatch = bytecodePatch(
    name = "Hold stories at the end",
    description = "Prevents stories from automatically advancing after the timer or video finishes so you can read at your own pace. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HOLD_STORY_AT_END)

        val sites = mutableListOf<StoryHookSite>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.PUBLIC.isSet(m.accessFlags) || AccessFlags.STATIC.isSet(m.accessFlags) ||
                    m.parameterTypes.isNotEmpty() || m.returnType != "V" || m.implementation == null
                ) continue
                if (STORY_FINISHED !in m.stringConstants()) continue
                val code = m.implementation!!.instructions.toList()
                val pageReg = m.implementation!!.registerCount - 1
                val targets = m.jumpTargets()
                val calls = code.indices.filter { i ->
                    val call = code[i] as? FiveRegisterInstruction ?: return@filter false
                    val ref = (call as ReferenceInstruction).reference as? MethodReference ?: return@filter false
                    (call.opcode == Opcode.INVOKE_VIRTUAL || call.opcode == Opcode.INVOKE_INTERFACE) &&
                        call.registerCount == 2 && call.registerD == pageReg &&
                        ref.parameterTypes.size == 1 && ref.returnType == "V" &&
                        code.getOrNull(i + 1)?.opcode == Opcode.RETURN_VOID &&
                        code.getOrNull(i - 1)?.let {
                            it.opcode == Opcode.IF_EQZ && (it as OneRegisterInstruction).registerA == call.registerC
                        } == true &&
                        i !in targets
                }
                val at = calls.singleOrNull() ?: continue
                val call = code[at] as FiveRegisterInstruction
                val ref = (call as ReferenceInstruction).reference as MethodReference
                val cbCls = classDefByOrNull(ref.definingClass) ?: continue
                val cbMethod = cbCls.methods.singleOrNull {
                    it.name == ref.name &&
                        it.parameterTypes.map { p -> p.toString() } == ref.parameterTypes.map { p -> p.toString() } &&
                        it.returnType == ref.returnType
                } ?: continue
                val advancesViewer = cbMethod.implementation?.instructions?.any { ins ->
                    val target = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ins.opcode == Opcode.INVOKE_STATIC && target != null &&
                        target.definingClass == MONTAGE_VIEWER &&
                        target.returnType == "V" &&
                        target.parameterTypes.map { it.toString() } == listOf(MONTAGE_VIEWER, "Ljava/lang/Integer;")
                } == true
                val scratch = (0 until pageReg).firstOrNull { it != call.registerC && it <= 15 } ?: continue
                if (advancesViewer) {
                    sites.add(StoryHookSite(cls.type, m.hookId(), at, scratch))
                }
            }
        }

        val target = sites.singleOrNull()
            ?: throw PatchException("Messenger holdStoryAtEnd: Expected 1 story_playback_finished hand-off, found ${sites.size}")

        val m = mutableClassDefBy(target.clsType).methods.first { it.hookId() == target.methodId }
        m.addInstructionsWithLabels(
            target.index,
            """
                invoke-static {}, $RUNTIME_CLASS->shouldHoldStoryAtEnd()Z
                move-result v${target.scratchReg}
                if-eqz v${target.scratchReg}, :story_advance_stock
                return-void
            """.trimIndent(),
            ExternalLabel("story_advance_stock", m.getInstruction(target.index)),
        )
    }
}
