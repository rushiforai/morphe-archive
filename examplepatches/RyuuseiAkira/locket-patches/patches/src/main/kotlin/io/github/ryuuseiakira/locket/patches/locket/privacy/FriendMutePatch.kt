// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/FriendMutePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated Friend muting (feed & notifications) patch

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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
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
import io.github.ryuuseiakira.locket.patches.shared.resolveFcmOnMessageReceived

private const val MAP_TYPE = "Ljava/util/Map;"
private const val STRING_TYPE = "Ljava/lang/String;"

/**
 * Consolidated per-friend feed and notification muting patch.
 *
 * Attachment:
 * - HBC (`isVisibleInHistory` `fn#43659`, `resolveCatchUpStack` -> `isEligible` `fn#38919`,
 *   `FriendsProvider` sync `fn#43104`, and `MainNavigator` `CommandChannel` `fn#36102` inside
 *   `assets/index.android.bundle`, HBC v96).
 * - DEX (LIVE): `Lcom/locket/Locket/NotificationHandler;->onMessageReceived(RemoteMessage)V`
 *   (`classes2.dex`, priority-0 `MESSAGING_EVENT` service), dynamically resolving `getData()`,
 *   `getNotification()`, and `Notification.getTitle()` without hardcoded R8 member names.
 * - Extension (`LocketFriendMuteStore` + `LocketFriendMuteDialog`): persists per-friend feed and
 *   notification mute flags in `files/locket_patches_friend_mutes.json`, publishes the startup UID
 *   array on `RNFBConfigModule["friendsMinusHidden"]`, and pushes live updates over
 *   `CommandChannel` (`"friends"`).
 * Mechanism:
 * 1. Local friend feed mute: Filters moments whose `moment.user` is in `globalThis.hiddenFriendUids`
 *    (never filtering `authUserId`) out of History and Catch Up while leaving recipient pickers and
 *    raw `HistoryProvider` storage untouched.
 * 2. Per-friend notification mute: Evaluates `LocketFriendMuteStore.shouldSuppressRemoteMessage(Context, Map, String)`
 *    at index `0` using only scratch locals `v0, v1` and disjoint `:cond_fcm_friend_*` labels
 *    (order-independent coexistence with `StreakNudgeSilencerPatch`), suppressing moments, Group
 *    Chats, reactions, and Rollcalls from muted friends while optionally allowing 1-on-1 DMs through.
 * Constraint: Queues `HermesMutation.FriendDirectorySync` once alongside `LocalFriendMute`; feed
 * mute master toggle reads startup `RNFBConfigModule["toggleFriendHidden"]` (`Restart`), while
 * notification mute and `allowDirectMessages` take effect live.
 */
@Suppress("unused")
val friendMutePatch = patch(
    name = "Friend muting (feed & notifications)",
    description = "Hides chosen friends' moments from your History feed and Catch Up deck locally without unadding or notifying them, and silences push notifications (moments, Group Chats, reactions, and Rollcalls) from muted friends live while optionally delivering their 1-on-1 DMs. [Toggle in Settings: Restart for feed / Live for notifications]",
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
    )

    execute {
        val resolvedAllowDms = allowDirectMessages ?: false

        markFeatureAppliedInMainApplication(PatchFeatureId.LOCAL_FRIEND_MUTE)
        markFeatureAppliedInMainApplication(PatchFeatureId.FRIEND_NOTIF_MUTE)
        applyPatchDefaultInMainApplication(PatchOptionId.FRIEND_MUTE_ALLOW_DMS, resolvedAllowDms.toString())

        queueBundleMutations(
            "Friend muting (feed & notifications)",
            HermesMutation.FriendDirectorySync,
            HermesMutation.LocalFriendMute(
                configKey = "toggleFriendHidden",
                mutedUidsValueKey = "friendsMinusHidden",
            ),
        )

        val (onMessageReceived, remoteMessageType, getDataRef, getNotifMethod) =
            resolveFcmOnMessageReceived(minLocalRegisters = 2)

        val getTitleMethod = if (getNotifMethod != null) {
            val notifReturnType = getNotifMethod.returnType
            val notifClass = mutableClassDefBy(notifReturnType)
            val titleInitMethods = notifClass.methods.filter { method ->
                method.name == "<init>" &&
                    method.implementation != null &&
                    method.instructions.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "gcm.n.title"
                    }
            }
            if (titleInitMethods.size != 1) {
                throw PatchException(
                    "Expected 1 <init> referencing 'gcm.n.title' on $notifReturnType, found ${titleInitMethods.size}.",
                )
            }
            val initInsns = titleInitMethods.single().instructions
            val titleKeyIdx = initInsns.indexOfFirst { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "gcm.n.title"
            }
            var titleFieldName: String? = null
            for (i in (titleKeyIdx + 1) until initInsns.size) {
                val insn = initInsns[i]
                if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
                    break
                }
                if (insn.opcode == Opcode.IPUT_OBJECT) {
                    val fieldRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (fieldRef != null &&
                        fieldRef.definingClass == notifReturnType &&
                        fieldRef.type == STRING_TYPE
                    ) {
                        titleFieldName = fieldRef.name
                        break
                    }
                }
            }
            val resolvedTitleField = titleFieldName ?: throw PatchException(
                "Could not locate String title field stored after 'gcm.n.title' in $notifReturnType.<init>.",
            )
            val titleGetters = notifClass.methods.filter { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.name != "toString" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == STRING_TYPE &&
                    method.implementation != null &&
                    method.instructions.any { insn ->
                        insn.opcode == Opcode.IGET_OBJECT &&
                            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let { ref ->
                                ref.definingClass == notifReturnType &&
                                    ref.name == resolvedTitleField &&
                                    ref.type == STRING_TYPE
                            } == true
                    }
            }
            if (titleGetters.size != 1) {
                throw PatchException(
                    "Expected 1 ()String getter reading $notifReturnType->$resolvedTitleField, found ${titleGetters.size} (${titleGetters.map { it.name }}).",
                )
            }
            titleGetters.single()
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

        if (getNotifMethod != null && getTitleMethod != null) {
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
                    invoke-virtual {v1}, ${getTitleMethod.definingClass}->${getTitleMethod.name}()$STRING_TYPE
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
