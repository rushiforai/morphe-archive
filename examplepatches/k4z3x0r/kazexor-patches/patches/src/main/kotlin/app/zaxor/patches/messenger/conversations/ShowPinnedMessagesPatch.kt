// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/ShowPinnedMessagesPatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.INBOX_CHAT_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.ensureMsysChatViewCreatedHooked
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PINNED_SHEET = "Lcom/facebook/messaging/pinnedmessages/bottomsheet/MsysPinnedMessagesListBottomSheet;"

@Suppress("unused")
val showPinnedMessagesPatch = bytecodePatch(
    name = "Show pinned messages bar",
    description = "Shows a clickable pinned-messages button inside MSYS and E2EE conversations that directly opens Messenger's native MsysPinnedMessagesListBottomSheet. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SHOW_PINNED_MESSAGES)
        if (!ensureMsysChatViewCreatedHooked()) {
            throw PatchException("Messenger showPinnedMessages: Could not hook MsysThreadViewFragment.onViewCreated")
        }
        if (classDefByOrNull(PINNED_SHEET) == null) {
            throw PatchException("Messenger showPinnedMessages: Missing $PINNED_SHEET anchor")
        }

        val sheetHierarchy = LinkedHashSet<String>()
        var curType: String? = PINNED_SHEET
        var hops = 0
        while (curType != null && curType != "Ljava/lang/Object;" && hops++ < 12) {
            sheetHierarchy.add(curType)
            curType = classDefByOrNull(curType)?.superclass
        }

        // Dynamically resolve DialogFragment.show(FragmentManager, String) method name from MsysPinnedMessagesListBottomSheet launch site
        var showMethodName: String? = null
        classDefForEach { cls ->
            if (showMethodName != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.NEW_INSTANCE) continue
                    val tRef = (ins as? ReferenceInstruction)?.reference as? TypeReference ?: continue
                    if (tRef.type != PINNED_SHEET) continue
                    val sheetReg = (ins as? OneRegisterInstruction)?.registerA ?: -1
                    val end = minOf(insns.size, i + 18)
                    for (j in (i + 1) until end) {
                        val call = insns[j]
                        if (call.opcode != Opcode.INVOKE_VIRTUAL && call.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                        val mRef = (call as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        val receiverMatch = (sheetReg >= 0 && call.invokeRegisters().firstOrNull() == sheetReg)
                        val hierarchyMatch = mRef.definingClass in sheetHierarchy
                        if ((receiverMatch || hierarchyMatch) &&
                            mRef.returnType == "V" &&
                            mRef.parameterTypes.size == 2 &&
                            mRef.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                            mRef.parameterTypes[0].toString().startsWith("L") &&
                            mRef.parameterTypes[0].toString() != "Ljava/lang/String;"
                        ) {
                            showMethodName = mRef.name
                            break
                        }
                    }
                    if (showMethodName != null) break
                }
                if (showMethodName != null) break
            }
        }
        val resolvedShow = showMethodName
            ?: throw PatchException("Messenger showPinnedMessages: Could not resolve MsysPinnedMessagesListBottomSheet.show(FragmentManager, String)")

        val onCreate = ensureMessengerLifecycleHooked()
        if (onCreate.localRegisterCount() < 1) {
            throw PatchException("Messenger showPinnedMessages: Application.onCreate needs >= 1 local register")
        }
        onCreate.addInstructions(
            0,
            """
                const-string v0, "$resolvedShow"
                invoke-static {v0}, $INBOX_CHAT_CLASS->setPinnedSheetShowMethod(Ljava/lang/String;)V
            """.trimIndent(),
        )
    }
}
