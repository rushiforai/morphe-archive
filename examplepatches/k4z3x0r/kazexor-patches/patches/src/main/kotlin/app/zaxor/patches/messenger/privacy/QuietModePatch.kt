// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/QuietModePatch.kt
// Kotlin / Morphe Patcher 2.7 / Timed & nightly Quiet Mode for messages + incoming calls

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.SYSTEM_CALLS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureQuietCallHooksInstalled
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val MSG_POSTER_PARAMS = listOf(
    "Landroid/app/Notification;",
    FB_USER_SESSION,
    "Lcom/facebook/messaging/notify/type/MessagingNotification;",
    "Ljava/lang/String;",
    "I",
)

@Suppress("unused")
val quietModePatch = bytecodePatch(
    name = "Quiet mode",
    description = "Silences incoming message and call notifications during a timed break or nightly schedule while letting Special Contacts break through. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.QUIET_MODE)
        if (!ensureQuietCallHooksInstalled()) {
            throw PatchException("Messenger quietMode: failed to install shared incoming-call silencing hooks")
        }

        val targets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (m.returnType != "Z" || m.parameterTypes.map { it.toString() } != MSG_POSTER_PARAMS) continue
                val postsNotif = impl.instructions.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.returnType == "V" &&
                        ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I", "Landroid/app/Notification;")
                }
                if (postsNotif) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }
        if (targets.isEmpty()) {
            throw PatchException("Messenger quietMode: Could not locate messaging notification poster")
        }
        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val notifParamIdx = if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
            val notifReg = m.parameterRegister(notifParamIdx)
            m.addInstructions(
                0,
                """
                    invoke-static/range {v$notifReg .. v$notifReg}, $SYSTEM_CALLS_CLASS->filterMessageNotificationForQuietMode(Landroid/app/Notification;)Landroid/app/Notification;
                    move-result-object v$notifReg
                """.trimIndent(),
            )
        }
    }
}
