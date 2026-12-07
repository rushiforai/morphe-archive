// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/ConfirmBeforeStrangersPatch.kt
package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_KEY_TYPE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val confirmBeforeStrangersPatch = bytecodePatch(
    name = "Ask before messaging strangers",
    description = "Holds the first Send tap in a 1-on-1 chat with someone you aren't friends with; tap Send again within 5 seconds to confirm. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CONFIRM_BEFORE_STRANGERS)

        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" ||
                    m.parameterTypes.size != 1 || m.implementation == null
                ) continue
                val first = m.implementation!!.instructions.firstOrNull() ?: continue
                if ((first.opcode == Opcode.CONST_STRING || first.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((first as ReferenceInstruction).reference as? StringReference)?.string == "ComposeFragment.onSendClicked"
                ) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger confirmBeforeStrangers: Missing ComposeFragment.onSendClicked")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val selfType = m.parameterTypes[0].toString()

        // Find the field on ComposeFragment whose class holds ThreadKey + User + MessagesCollection
        val paramsField = code.mapNotNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
            if (ref.definingClass != selfType) return@mapNotNull null
            val fCls = classDefByOrNull(ref.type) ?: return@mapNotNull null
            val fTypes = fCls.fields.map { it.type }.toSet()
            if (THREAD_KEY_TYPE in fTypes &&
                "Lcom/facebook/user/model/User;" in fTypes &&
                "Lcom/facebook/messaging/model/messages/MessagesCollection;" in fTypes
            ) ref else null
        }.distinct().singleOrNull()
            ?: throw PatchException("Messenger confirmBeforeStrangers: Could not locate thread/user params field")

        if (m.localRegisterCount() < 1) {
            throw PatchException("Messenger confirmBeforeStrangers: Insufficient local registers")
        }
        val p0Reg = m.parameterRegister(0)
        m.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, v$p0Reg
                iget-object v0, v0, $paramsField
                invoke-static {v0}, $PRIVACY_SAFETY_CLASS->holdStrangerSend(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :stock_send_stranger
                return-void
            """.trimIndent(),
            ExternalLabel("stock_send_stranger", m.getInstruction(0)),
        )
    }
}
