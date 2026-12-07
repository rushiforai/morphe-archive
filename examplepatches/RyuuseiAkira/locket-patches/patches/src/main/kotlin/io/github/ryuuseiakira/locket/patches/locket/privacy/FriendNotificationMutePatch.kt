// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/FriendNotificationMutePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Per-friend notification mute patch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_FRIEND_MUTE_STORE_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private const val NOTIFICATION_HANDLER_CLASS = "Lcom/locket/Locket/NotificationHandler;"
private const val MAP_TYPE = "Ljava/util/Map;"
private const val STRING_TYPE = "Ljava/lang/String;"

/**
 * Attachment:
 * - DEX (LIVE): `Lcom/locket/Locket/NotificationHandler;->onMessageReceived(RemoteMessage)V`
 *   (`classes2.dex`, priority-0 `MESSAGING_EVENT` service), dynamically resolving `getData()`,
 *   `getNotification()`, and `Notification.getTitle()` without hardcoded R8 member names.
 * - HBC: `FriendsProvider` sync (`fn#43104`) + `CommandChannel` (`fn#36102`) so the native friend
 *   directory stays synced alongside `SharedPreferences("DATA")`.
 * Mechanism: Evaluates `LocketFriendMuteStore.shouldSuppressRemoteMessage(Context, Map, String)` at
 * index `0` using only scratch locals `v0, v1` and disjoint `:cond_fcm_friend_*` labels (order-
 * independent coexistence with `StreakNudgeSilencerPatch`), suppressing moments, Group Chats,
 * reactions, and Rollcalls from muted friends while optionally allowing 1-on-1 DMs through.
 * Constraint: Requires `>= 2` local registers in `NotificationHandler.onMessageReceived` (`7` in
 * stock `1.247.1` / `1.247.3`); toggle and `allowDirectMessages` option take effect live.
 */
@Suppress("unused")
val friendNotificationMutePatch = patch(
    name = "Per-friend notification mute",
    description = "Silences push notifications (moments, Group Chats, reactions, and Rollcalls) from chosen friends live while optionally still delivering their 1-on-1 direct messages. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val allowDirectMessages by booleanOption(
        key = "allowDirectMessages",
        default = false,
        title = "Allow 1-on-1 direct messages",
        description = "Still deliver 1-on-1 DM notifications from muted friends while silencing their moments, Group Chats, and Rollcalls.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        val resolvedAllowDms = allowDirectMessages ?: false

        markFeatureAppliedInMainApplication(PatchFeatureId.FRIEND_NOTIF_MUTE)
        applyPatchDefaultInMainApplication(PatchOptionId.FRIEND_MUTE_ALLOW_DMS, resolvedAllowDms.toString())

        queueBundleMutations(
            "Per-friend notification mute",
            HermesMutation.CommandChannel,
            HermesMutation.FriendDirectorySync,
        )

        val notificationHandler = mutableClassDefBy(NOTIFICATION_HANDLER_CLASS)
        val onMessageReceived = notificationHandler.methods.firstOrNull { method ->
            method.name == "onMessageReceived" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.implementation != null
        } ?: throw PatchException("Could not locate onMessageReceived(RemoteMessage)V on $NOTIFICATION_HANDLER_CLASS.")

        if (onMessageReceived.localRegisterCount() < 2) {
            throw PatchException("$NOTIFICATION_HANDLER_CLASS->onMessageReceived needs >= 2 local registers.")
        }

        val remoteMessageType = onMessageReceived.parameterTypes[0].toString()
        val getDataRef = onMessageReceived.instructions.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (ref != null &&
                    ref.definingClass == remoteMessageType &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == MAP_TYPE
                ) {
                    ref
                } else {
                    null
                }
            } else {
                null
            }
        } ?: throw PatchException("Could not locate getData()Map on $remoteMessageType from $NOTIFICATION_HANDLER_CLASS.")

        val remoteMessageClass = runCatching { mutableClassDefBy(remoteMessageType) }.getOrNull()
        val innerPrefix = remoteMessageType.removeSuffix(";") + "$"
        val notifGetters = remoteMessageClass?.methods?.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.isEmpty() &&
                method.returnType.startsWith(innerPrefix) &&
                method.returnType.endsWith(";")
        }.orEmpty()
        val getNotifMethod = notifGetters.singleOrNull()

        val getTitleRef = if (getNotifMethod != null) {
            val notifReturnType = getNotifMethod.returnType
            val highPriorityHelper = notificationHandler.methods.firstOrNull { method ->
                method.implementation != null &&
                    method.instructions.any { insn ->
                        val str = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                        str == "High Priority" || str == "high-priority"
                    }
            }
            highPriorityHelper?.instructions?.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.definingClass == notifReturnType &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == STRING_TYPE
                    ) {
                        ref
                    } else {
                        null
                    }
                } else {
                    null
                }
            }
        } else {
            null
        }

        val suppressCallSmali = if (onMessageReceived.localRegisterCount() >= 3) {
            """
                move-object/from16 v2, p0
                invoke-static {v2, v0, v1}, $LOCKET_FRIEND_MUTE_STORE_CLASS->shouldSuppressRemoteMessage(Landroid/content/Context;${MAP_TYPE}${STRING_TYPE})Z
            """.trimIndent()
        } else {
            "invoke-static {p0, v0, v1}, $LOCKET_FRIEND_MUTE_STORE_CLASS->shouldSuppressRemoteMessage(Landroid/content/Context;${MAP_TYPE}${STRING_TYPE})Z"
        }

        if (getNotifMethod != null && getTitleRef != null) {
            onMessageReceived.addInstructions(
                0,
                """
                    invoke-virtual/range {p1 .. p1}, ${getDataRef.definingClass}->${getDataRef.name}()$MAP_TYPE
                    move-result-object v0
                    invoke-virtual/range {p1 .. p1}, $remoteMessageType->${getNotifMethod.name}()${getNotifMethod.returnType}
                    move-result-object v1
                    if-nez v1, :cond_fcm_friend_has_notif
                    const/4 v1, 0x0
                    goto :cond_fcm_friend_check
                    :cond_fcm_friend_has_notif
                    invoke-virtual {v1}, ${getTitleRef.definingClass}->${getTitleRef.name}()$STRING_TYPE
                    move-result-object v1
                    :cond_fcm_friend_check
                    $suppressCallSmali
                    move-result v0
                    if-eqz v0, :cond_fcm_friend_stock
                    return-void
                    :cond_fcm_friend_stock
                """.trimIndent(),
            )
        } else {
            onMessageReceived.addInstructions(
                0,
                """
                    invoke-virtual/range {p1 .. p1}, ${getDataRef.definingClass}->${getDataRef.name}()$MAP_TYPE
                    move-result-object v0
                    const/4 v1, 0x0
                    $suppressCallSmali
                    move-result v0
                    if-eqz v0, :cond_fcm_friend_stock
                    return-void
                    :cond_fcm_friend_stock
                """.trimIndent(),
            )
        }
    }
}
