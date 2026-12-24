package fr.josselinonduty.snapchat.hollowify

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import fr.josselinonduty.snapchat.META_PREFIX
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.addManifestMeta
import fr.josselinonduty.snapchat.snapTweaksCorePatch

private const val HOOKS = "Lfr/josselinonduty/snapchat/Hooks;"
private const val PROXY = "Lcom/snapchat/client/messaging/ConversationManager\$CppProxy;"
private const val STREAK_METADATA = "Lcom/snapchat/client/messaging/StreakMetadata;"
private const val SNAP_MODE_INFO = "Lcom/snapchat/client/messaging/SnapModeInfo;"
private const val CONVERSATION = "Lcom/snapchat/client/messaging/Conversation;"

// hollowify/PurrfectSnap port 1 - PreventForcedLogout: identical class name and contract in
// Snapchat 14.33.1.0 (com.snap.identity.service.ForcedLogoutBroadcastReceiver.onReceive reads
// intent.getBooleanExtra("forced", false)). Dropping the broadcast before it runs keeps the
// session alive when the server pushes a forced-logout signal.
object ForcedLogoutReceiverFingerprint : Fingerprint(
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    custom = { _, classDef -> classDef.type == "Lcom/snap/identity/service/ForcedLogoutBroadcastReceiver;" },
)

// hollowify/PurrfectSnap port 3 - UnsaveableMessages: hook the native send entry so the outgoing
// LocalMessageContent's mSavePolicy can be flipped to PROHIBITED (SavePolicy enum) in-process.
object SendMessageWithContentFingerprint : Fingerprint(
    name = "sendMessageWithContent",
    returnType = "V",
    parameters = listOf(
        "Lcom/snapchat/client/messaging/MessageDestinations;",
        "Lcom/snapchat/client/messaging/LocalMessageContent;",
        "Lcom/snapchat/client/messaging/SendMessageCallback;",
    ),
    custom = { _, classDef -> classDef.type == PROXY },
)

// hollowify/PurrfectSnap port 2 - BypassMessageActionRestrictions is implemented inside
// MessageVault.onMessageBuilt (the Message constructor hook from the Deleted messages patch):
// it forces mIsSaveable/mIsReactable on the MessageMetadata object while the message is built.
//
// hollowify/PurrfectSnap ports 4-7 are constructor-tail hooks on native record classes:
//  - HideStreakRestore: StreakMetadata.<init> -> null mExpiredStreak (Hooks.onStreakMetadataBuilt)
//  - DisableSnapModeRestrictions: SnapModeInfo.<init> -> null mSelfDestructSnapDurationMs
//  - RemoveGroupsLockedStatus: Conversation.<init> -> mLockedState = UNLOCKED
//  - UnlimitedSnapViewTime: inside MessageVault.onMessageBuilt (SNAP content proto edit)
private fun hookAllConstructors(type: String, hook: String) {
    val cls = mutableClassDefBy(type)
    cls.methods.filter { it.name == "<init>" }.forEach { method ->
        val last = method.implementation!!.instructions.count() - 1
        method.addInstructions(last, "invoke-static/range {p0 .. p0}, $HOOKS->$hook(Ljava/lang/Object;)V")
    }
}

val hollowifyPortsPatch = patch(
    name = "Hollowify ports",
    description = "Account risk: Direct ports from hollowify/PurrfectSnap: Prevent forced logout (drops forced " +
        "broadcasts in ForcedLogoutBroadcastReceiver.onReceive), Bypass message action restrictions " +
        "(forces mIsSaveable/mIsReactable on built MessageMetadata), Unsaveable outgoing messages " +
        "(flips mSavePolicy to PROHIBITED in ConversationManager.sendMessageWithContent), Hide streak " +
        "restore (clears mExpiredStreak in StreakMetadata.<init>), Disable snap mode restrictions " +
        "(nulls mSelfDestructSnapDurationMs in SnapModeInfo.<init>), Remove groups locked status " +
        "(sets Conversation.mLockedState to UNLOCKED) and Unlimited snap view time (SNAP content " +
        "mediaAttributes proto edit in MessageVault). Runtime switches: SnapTweaks -> Tools -> " +
        "Hollowify ports.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)

    execute {
        ForcedLogoutReceiverFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p2}, $HOOKS->filterForcedLogout(Landroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :snaptweaks_fl_continue
                return-void
                :snaptweaks_fl_continue
                nop
            """,
        )
        // Single insertion at index 0: two separate patches prepending to the same method make
        // the patcher emit a zero branch offset for a later if-eqz label (VerifyError on send).
        SendMessageWithContentFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p2}, $HOOKS->onSendMessageContent(Ljava/lang/Object;)V
                invoke-static {p2}, $HOOKS->blockOutgoingSend(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :snaptweaks_send_cont
                return-void
                :snaptweaks_send_cont
                nop
            """,
        )
        hookAllConstructors(STREAK_METADATA, "onStreakMetadataBuilt")
        hookAllConstructors(SNAP_MODE_INFO, "onSnapModeInfoBuilt")
        hookAllConstructors(CONVERSATION, "onConversationBuilt")
        addManifestMeta(META_PREFIX + "hollowify")
    }
}
