package fr.josselinonduty.snapchat.messages

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import fr.josselinonduty.snapchat.META_PREFIX
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.addManifestMeta
import fr.josselinonduty.snapchat.snapTweaksCorePatch

private const val VAULT = "Lfr/josselinonduty/snapchat/tools/MessageVault;"
private const val SENDER = "Lfr/josselinonduty/snapchat/tools/NativeSender;"
private const val HOOKS = "Lfr/josselinonduty/snapchat/Hooks;"
private const val MSG = "Lcom/snapchat/client/messaging/Message;"
private const val PROXY = "Lcom/snapchat/client/messaging/ConversationManager\$CppProxy;"
private const val CALLBACK = "Lcom/snapchat/client/messaging/Callback;"
private const val DESC = "Lcom/snapchat/client/messaging/MessageDescriptor;"
private const val UUID = "Lcom/snapchat/client/messaging/UUID;"
private const val CONTENT = "Lcom/snapchat/client/messaging/MessageContent;"
private const val META = "Lcom/snapchat/client/messaging/MessageMetadata;"
private const val POLICY = "Lcom/snapchat/client/messaging/MessageReleasePolicy;"
private const val STATE = "Lcom/snapchat/client/messaging/MessageState;"
private const val ANALYTICS = "Lcom/snapchat/client/messaging/MessageAnalytics;"

// Snapchat 14.33.1.0: the two Djinni record constructors of com.snapchat.client.messaging.Message.
// One includes the initial MessageContent, the other (updates / placeholders) omits it. Native
// code builds every message through these; hooking the tail lets MessageVault see the finished
// object, log original content and swap the deleted placeholder's mMessageContent/mMetadata
// back to the cached original (see MessageVault.onMessageBuilt).
object MessageCtorWithContentFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(DESC, UUID, CONTENT, META, POLICY, STATE, ANALYTICS, "J"),
    custom = { _, classDef -> classDef.type == MSG },
)

object MessageCtorNoContentFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(DESC, UUID, META, POLICY, STATE, ANALYTICS, "J"),
    custom = { _, classDef -> classDef.type == MSG },
)

// Capture the ConversationManager.CppProxy instance for NativeSender (experimental native chat
// send). These methods are called constantly during normal app use; the hook only stores p0 the
// first time and uses no local registers.
object CaptureDisplayedMessagesFingerprint : Fingerprint(
    name = "displayedMessages",
    returnType = "V",
    parameters = listOf("Lcom/snapchat/client/messaging/UUID;", "J", CALLBACK),
    custom = { _, classDef -> classDef.type == PROXY },
)

object CaptureTypingFingerprint : Fingerprint(
    name = "sendTypingNotification",
    returnType = "V",
    parameters = listOf("Lcom/snapchat/client/messaging/UUID;", "Lcom/snapchat/client/messaging/TypingActivityType;", CALLBACK),
    custom = { _, classDef -> classDef.type == PROXY },
)

object CaptureUpdateMessageFingerprint : Fingerprint(
    name = "updateMessage",
    returnType = "V",
    parameters = listOf("Lcom/snapchat/client/messaging/UUID;", "J", "Lcom/snapchat/client/messaging/MessageUpdate;", CALLBACK),
    custom = { _, classDef -> classDef.type == PROXY },
)

object CaptureListLocalConversationsFingerprint : Fingerprint(
    name = "listLocalConversations",
    returnType = "V",
    parameters = listOf("Lcom/snapchat/client/messaging/ListLocalConversationsCallback;"),
    custom = { _, classDef -> classDef.type == PROXY },
)

val deletedMessagesPatch = patch(
    name = "Deleted messages",
    description = "Safe: Keeps deleted/erased chat messages: hooks both com.snapchat.client.messaging.Message " +
        "constructors so original MessageContent/MessageMetadata are cached and restored when " +
        "Snapchat builds the deleted placeholder (text bubbles get a [deleted] marker), and logs " +
        "messages locally for the Message vault viewer. Runtime switch: Tools → Keep deleted messages.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)

    execute {
        for (fingerprint in listOf(MessageCtorWithContentFingerprint, MessageCtorNoContentFingerprint)) {
            val method = fingerprint.method
            val last = method.implementation!!.instructions.count() - 1
            method.addInstructions(last, "invoke-static {p0}, $VAULT->onMessageBuilt(Ljava/lang/Object;)V")
        }
        // ChapChap Section 1: every generic message-row binder goes through gy61.p(hy0,hy0,rns).
        // The tail hook runs after the native binder populated the row; DeletedItems then decorates
        // or clears the row in place (tint/bar/footer/edit history/compact Snap card).
        val rowBinder = mutableClassDefBy("Lgy61;").methods.firstOrNull {
            it.name == "p" && it.parameterTypes.size == 3 && it.returnType == "V" && it.implementation != null
        }
        if (rowBinder != null) {
            val last = rowBinder.implementation!!.instructions.count() - 1
            rowBinder.addInstructions(
                last,
                "invoke-static {p0, p1, p2}, Lfr/josselinonduty/snapchat/tools/DeletedItems;->onMessageRowBind(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
        // ChapChap Section 1 on the current live chat list: tap0.w(i721, i721) is the active
        // message row binder (SwipeableMessageLinearLayout > rap0 StackDrawLayout).
        try {
            // Shape-gated: 14.37.0.56 reuses tap0/xap0 for unrelated classes.
            val tapCls = mutableClassDefBy("Ltap0;")
            if (tapCls.fields.any { it.name == "m0" } && tapCls.fields.any { it.name == "q0" }) {
                val liveRowBinder = tapCls.methods.firstOrNull {
                    it.name == "w" && it.parameterTypes.size == 2 && it.returnType == "V" && it.implementation != null
                }
                if (liveRowBinder != null) {
                    val last = liveRowBinder.implementation!!.instructions.count() - 1
                    liveRowBinder.addInstructions(
                        last,
                        "invoke-static {p0, p1, p2}, Lfr/josselinonduty/snapchat/Hooks;->onLiveMessageRowBind(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
                    )
                }
            }
            val xapCls = mutableClassDefBy("Lxap0;")
            if (xapCls.fields.any { it.name == "m0" } && xapCls.fields.any { it.name == "q0" }) {
                val liveTextBinder = xapCls.methods.firstOrNull {
                    it.name == "w" && it.parameterTypes.size == 2 && it.returnType == "V" && it.implementation != null
                }
                if (liveTextBinder != null) {
                    val last = liveTextBinder.implementation!!.instructions.count() - 1
                    liveTextBinder.addInstructions(
                        last,
                        "invoke-static {p0, p1, p2}, Lfr/josselinonduty/snapchat/Hooks;->onLiveMessageRowBind(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
                    )
                }
            }
        } catch (t: Throwable) {
        }
        for (fingerprint in listOf(
            CaptureDisplayedMessagesFingerprint,
            CaptureTypingFingerprint,
            CaptureUpdateMessageFingerprint,
            CaptureListLocalConversationsFingerprint,
        )) {
            fingerprint.method.addInstructions(0, "invoke-static {p0}, $SENDER->captureManager(Ljava/lang/Object;)V")
        }
        // Capture the manager as soon as the Djinni proxy is constructed, so a background
        // alarm cold-start can send without opening the chat list first.
        val cppProxy = mutableClassDefBy(PROXY)
        cppProxy.methods
            .filter { it.name == "<init>" && it.implementation != null }
            .forEach { ctor ->
                // Insert right before return-void (after super()/field init; `this` is initialized).
                val retIndex = ctor.implementation!!.instructions
                    .indexOfFirst { it.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
                if (retIndex >= 0) {
                    ctor.addInstructions(
                        retIndex,
                        "invoke-static/range {p0 .. p0}, $SENDER->captureManager(Ljava/lang/Object;)V",
                    )
                }
            }
        // When Snapchat creates its native Session wrapper (lee0), force getConversationManager()
        // so background alarms can obtain the manager without waiting for a UI call.
        val sessionWrapper = mutableClassDefBy("Llee0;")
        // 14.33.1.0 lee0 wraps Session (fields a/b); 14.37.0.56 reuses lee0 for another class.
        if (sessionWrapper.fields.any { it.name == "a" } && sessionWrapper.fields.any { it.name == "b" }) {
            sessionWrapper.methods
                .filter { it.name == "<init>" && it.implementation != null }
                .forEach { ctor ->
                    val retIndex = ctor.implementation!!.instructions
                        .indexOfFirst { it.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
                    if (retIndex >= 0) {
                        ctor.addInstructions(
                            retIndex,
                            "invoke-static/range {p0 .. p0}, $HOOKS->onNativeSessionWrapperBuilt(Ljava/lang/Object;)V",
                        )
                    }
                }
        }
        // 14.37.0.56: native Session wrapper is y6f0 (Session a, AtomicBoolean b; same shape as
        // 14.33 lee0). Force getConversationManager() so a cold alarm process builds the native
        // messaging graph without opening the UI.
        try {
            val sessionWrapper1437 = try { mutableClassDefBy("Ly6f0;") } catch (t: Throwable) { null }
            if (sessionWrapper1437 != null
                && sessionWrapper1437.fields.any { it.name == "a" && it.type == "Lcom/snapchat/client/messaging/Session;" }
                && sessionWrapper1437.fields.any { it.name == "b" }) {
                sessionWrapper1437.methods
                    .filter { it.name == "<init>" && it.implementation != null }
                    .forEach { ctor ->
                        val retIndex = ctor.implementation!!.instructions
                            .indexOfFirst { it.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
                        if (retIndex >= 0) {
                            ctor.addInstructions(
                                retIndex,
                                "invoke-static/range {p0 .. p0}, $HOOKS->onNativeSessionWrapperBuilt1437(Ljava/lang/Object;)V",
                            )
                        }
                    }
                println("ChapChapPatch: native Session wrapper 14.37 hook installed on y6f0")
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: native Session wrapper 14.37 hook skipped: " + t.message)
        }
        addManifestMeta(META_PREFIX + "messages")
    }
}
