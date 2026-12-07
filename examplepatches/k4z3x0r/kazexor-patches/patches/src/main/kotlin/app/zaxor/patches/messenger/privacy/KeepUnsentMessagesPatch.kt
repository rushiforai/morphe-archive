// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/KeepUnsentMessagesPatch.kt
// Kotlin / Morphe Patcher 2.7 / Block message revocation intents & record unsent IDs

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val keepUnsentMessagesPatch = bytecodePatch(
    name = "Keep unsent messages",
    description = "Intercepts ACTION_REVOKE_MESSAGE intents to prevent message removal and flags recalled message IDs in the Messenger X0R Message Log. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.KEEP_UNSENT_MESSAGES)

        val targets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (method in cls.methods) {
                if (method.implementation == null || AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V") {
                    continue
                }
                val params = method.parameterTypes.map { it.toString() }
                if (params.size == 4 &&
                    params[0] == "Landroid/content/Intent;" &&
                    params[2] == "Ljava/lang/String;" &&
                    params[3] == "Ljava/util/Map;" &&
                    method.stringConstants().any { "ACTION_REVOKE_MESSAGE" in it }
                ) {
                    targets.add(cls.type to method.hookId())
                }
            }
        }

        if (targets.isEmpty()) {
            throw PatchException("Messenger keepUnsentMessages: Could not find ACTION_REVOKE_MESSAGE handler")
        }

        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() < 2) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $RUNTIME_CLASS->shouldKeepUnsent()Z
                    move-result v0
                    if-eqz v0, :stock_revoke
                    move-object/from16 v1, p1
                    if-eqz v1, :skip_record_unsent
                    const-string v0, "messenger_message_id"
                    invoke-virtual {v1, v0}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    invoke-static {v0}, $RUNTIME_CLASS->recordUnsentMessageId(Ljava/lang/String;)V
                    :skip_record_unsent
                    return-void
                """.trimIndent(),
                ExternalLabel("stock_revoke", m.getInstruction(0)),
            )
        }
    }
}
