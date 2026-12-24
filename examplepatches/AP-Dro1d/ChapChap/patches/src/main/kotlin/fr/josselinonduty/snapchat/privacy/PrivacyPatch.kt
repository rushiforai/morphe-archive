package fr.josselinonduty.snapchat.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import fr.josselinonduty.snapchat.META_PREFIX
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.addManifestMeta
import fr.josselinonduty.snapchat.snapTweaksCorePatch

private const val HOOKS = "Lfr/josselinonduty/snapchat/Hooks;"
private const val PROXY = "Lcom/snapchat/client/messaging/ConversationManager\$CppProxy;"
private const val UUID = "Lcom/snapchat/client/messaging/UUID;"
private const val CALLBACK = "Lcom/snapchat/client/messaging/Callback;"

private fun proxyFingerprint(
    methodName: String,
    parameters: List<String>,
    returnType: String,
) = Fingerprint(
    name = methodName,
    returnType = returnType,
    parameters = parameters,
    custom = { _, classDef -> classDef.type == PROXY },
)

// Legacy typing API: all Java typing events funnel into ConversationManager.CppProxy.
object SendTypingFingerprint : Fingerprint(
    name = "sendTypingNotification",
    returnType = "V",
    parameters = listOf(UUID, "Lcom/snapchat/client/messaging/TypingActivityType;", CALLBACK),
    custom = { _, classDef -> classDef.type == PROXY },
)

// Chat read / opened receipts: displayedMessages(conversationId, lastMessageId, callback).
object DisplayedMessagesFingerprint : Fingerprint(
    name = "displayedMessages",
    returnType = "V",
    parameters = listOf(UUID, "J", CALLBACK),
    custom = { _, classDef -> classDef.type == PROXY },
)

// Media viewed receipts ("opened" for snaps/media inside chat).
object MediaMessagesDisplayedFingerprint : Fingerprint(
    name = "mediaMessagesDisplayed",
    returnType = "V",
    parameters = listOf(UUID, "Ljava/util/ArrayList;", CALLBACK),
    custom = { _, classDef -> classDef.type == PROXY },
)

// READ / SAVE / UNSAVE / SCREENSHOT / SCREEN_RECORD / REPLAY updates.
object UpdateMessageFingerprint : Fingerprint(
    name = "updateMessage",
    returnType = "V",
    parameters = listOf(UUID, "J", "Lcom/snapchat/client/messaging/MessageUpdate;", CALLBACK),
    custom = { _, classDef -> classDef.type == PROXY },
)

// Modern Valdi presence typing event builder (14.33.1.0: Luqi0;->d(PlatformTypingAction)V;
// 14.37.0.56: Llrj0;->d(PlatformTypingAction)V). Match the model by its _typingAction field so
// obfuscation churn does not break the hook; the body is replaced with a generic setter helper.
object TypingActionSetterFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/snap/presence/PlatformTypingAction;"),
    custom = { _, classDef -> classDef.fields.any { it.name == "_typingAction" } },
)

// Android 14+ screenshot callback (14.33.1.0: Lnt2;->onScreenCaptured()V; 14.37.0.56: Lqa3;).
// Snapchat's wrapper registered through Activity.registerScreenCaptureCallback. Neutralising the
// callback means the detector never runs while the "Saved, screenshot & replay alerts" switch is on.
object ScreenCaptureCallbackFingerprint : Fingerprint(
    name = "onScreenCaptured",
    returnType = "V",
    parameters = listOf(),
    custom = { _, classDef ->
        classDef.fields.any { it.name == "a" && it.type == "Lkotlin/jvm/functions/Function0;" } &&
            (classDef.interfaces.any { it == "Landroid/app/Activity\$ScreenCaptureCallback;" } ||
                classDef.type == "Lnt2;" || classDef.type == "Lqa3;")
    },
)

// Android 14+ screen-recording callback (14.33.1.0: Lvcl0;->accept(Ljava/lang/Object;)V;
// 14.37.0.56: Lbkm0;->accept(Ljava/lang/Object;)V). The synthetic consumer is also used for
// profiling with selector a == 0, so only the recording arm (a != 0) is dropped when ghost-capture
// is on; blockRecordingCallback reads the selector generically.
object ScreenRecordingCallbackFingerprint : Fingerprint(
    name = "accept",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { _, classDef -> classDef.type == "Lvcl0;" || classDef.type == "Lbkm0;" },
)

// Chat presence: ConversationManager.CppProxy.enterConversation / exitConversation. Dropping
// them (and answering the callback) suppresses the "active in chat" presence signal.
object EnterConversationFingerprint : Fingerprint(
    name = "enterConversation",
    returnType = "V",
    parameters = listOf(UUID, "Lcom/snapchat/client/messaging/ConversationType;", CALLBACK),
    custom = { _, classDef -> classDef.type == PROXY },
)

object ExitConversationFingerprint : Fingerprint(
    name = "exitConversation",
    returnType = "V",
    parameters = listOf(UUID, "Ljava/lang/Long;", CALLBACK),
    custom = { _, classDef -> classDef.type == PROXY },
)

/**
 * Ghost receipts: wraps the native messaging proxy, the modern presence typing builder, the
 * Android 14+ screenshot/screen-recording callbacks and chat enter/exit presence.
 * All switches are evaluated live from SharedPreferences (Hooks.hideReads / hideTyping /
 * filterMessageUpdate / ghostCapture / hidePresence), so nothing changes until the user enables
 * a toggle in Privacy.
 */
val privacyControlsPatch = patch(
    name = "Privacy controls",
    description = "Account risk: Ghost receipts, ghost typing, ghost capture and ghost presence: runtime switches " +
        "(default off) that drop outgoing opened/read/viewed receipts, save/unsave/screenshot/" +
        "screen-record/replay alerts, typing indicators, chat enter/exit presence signals and " +
        "Android screenshot/screen-recording detection callbacks before Snapchat sends them.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)

    execute {
        // 1. Legacy typing notifications.
        SendTypingFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS->hideTypingLegacy()Z
                move-result v0
                if-eqz v0, :snaptweaks_continue
                if-eqz p3, :snaptweaks_done
                invoke-virtual {p3}, $CALLBACK->onSuccess()V
                :snaptweaks_done
                return-void
                :snaptweaks_continue
                nop
            """,
        )

        // 2. displayedMessages -> read / opened receipts.
        DisplayedMessagesFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS->hideReadsChat()Z
                move-result v0
                if-eqz v0, :snaptweaks_continue
                if-eqz p4, :snaptweaks_done
                invoke-virtual {p4}, $CALLBACK->onSuccess()V
                :snaptweaks_done
                return-void
                :snaptweaks_continue
                nop
            """,
        )

        // 3. mediaMessagesDisplayed -> media viewed receipts.
        MediaMessagesDisplayedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS->hideReadsMedia()Z
                move-result v0
                if-eqz v0, :snaptweaks_continue
                if-eqz p3, :snaptweaks_done
                invoke-virtual {p3}, $CALLBACK->onSuccess()V
                :snaptweaks_done
                return-void
                :snaptweaks_continue
                nop
            """,
        )

        // 4. updateMessage -> READ / SAVE / UNSAVE / SCREENSHOT / SCREEN_RECORD / REPLAY.
        UpdateMessageFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p4}, $HOOKS->filterMessageUpdate(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :snaptweaks_continue
                if-eqz p5, :snaptweaks_done
                invoke-virtual {p5}, $CALLBACK->onSuccess()V
                :snaptweaks_done
                return-void
                :snaptweaks_continue
                nop
            """,
        )

        // 5. Modern presence typing: filter the PlatformTypingAction before it is stored.
        val setter = TypingActionSetterFingerprint.method
        setter.removeInstructions(0, setter.implementation!!.instructions.count())
        setter.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $HOOKS->setTypingAction(Ljava/lang/Object;Ljava/lang/Object;)V
                return-void
            """,
        )

        // 6. Android 14+ screenshot callback: skip the detector when ghost-capture is on.
        ScreenCaptureCallbackFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS->ghostCaptureScreenshot()Z
                move-result v0
                if-eqz v0, :snaptweaks_capture_continue
                return-void
                :snaptweaks_capture_continue
                nop
            """,
        )

        // 7. Android 14+ screen-recording callback (recording arm only: selector a != 0).
        ScreenRecordingCallbackFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $HOOKS->blockRecordingCallback(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :snaptweaks_record_continue
                return-void
                :snaptweaks_record_continue
                nop
            """,
        )

        // 8. Chat presence: drop enterConversation / exitConversation.
        EnterConversationFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS->hideEnterPresence()Z
                move-result v0
                if-eqz v0, :snaptweaks_enter_continue
                if-eqz p3, :snaptweaks_enter_done
                invoke-virtual {p3}, $CALLBACK->onSuccess()V
                :snaptweaks_enter_done
                return-void
                :snaptweaks_enter_continue
                nop
            """,
        )
        ExitConversationFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS->hideExitPresence()Z
                move-result v0
                if-eqz v0, :snaptweaks_exit_continue
                if-eqz p3, :snaptweaks_exit_done
                invoke-virtual {p3}, $CALLBACK->onSuccess()V
                :snaptweaks_exit_done
                return-void
                :snaptweaks_exit_continue
                nop
            """,
        )

        addManifestMeta(META_PREFIX + "privacy")
    }
}
