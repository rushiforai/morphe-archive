package app.template.patches.bale

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Class names are R8-obfuscated and only valid for Bale 10.05.08 (180792).
// RPC path strings and protobuf class names are not obfuscated and anchor each match.

/** Read-receipt sender: K0(peer, date). */
internal object MessageReadFingerprint : Fingerprint(
    definingClass = "Lir/nasim/mk6;",
    returnType = "V",
    parameters = listOf("Lir/nasim/ikh;", "J"),
    strings = listOf("/bale.messaging.v2.Messaging/MessageRead"),
)

/** Presence actor message handler. */
internal object SetOnlineFingerprint : Fingerprint(
    definingClass = "Lir/nasim/uwg;",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("/bale.presence.v1.Presence/SetOnline"),
)

/** Typing actor message handler. */
internal object TypingFingerprint : Fingerprint(
    definingClass = "Lir/nasim/axg;",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("/bale.presence.v1.Presence/Typing"),
)

/** Parser for the server's "messages deleted" update. Already returns null for unusable updates. */
internal object IncomingDeleteFingerprint : Fingerprint(
    definingClass = "Lir/nasim/l9p;",
    returnType = "Lir/nasim/hap;",
    parameters = listOf("Lai/bale/proto/MessagingOuterClass\$UpdateMessageDelete;"),
)

/** Flow collector that turns group/channel protection flags into the chat's restriction state. */
internal object ContentRestrictionFingerprint : Fingerprint(
    definingClass = "Lir/nasim/xya;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lir/nasim/i96;"),
)

/** Coroutine that reports a story view (ReactToStory with the "view" reaction type). */
internal object StoryViewFingerprint : Fingerprint(
    definingClass = "Lir/nasim/qmp;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

/** Channel post view counter request. */
internal object MessageViewsFingerprint : Fingerprint(
    definingClass = "Lir/nasim/eqf;",
    returnType = "Ljava/lang/Object;",
    strings = listOf("/bale.abacus.v1.Abacus/GetMessagesViews"),
)

/** Loader of the sponsored banner shown under a chat's title bar. */
internal object UnderPeerAdFingerprint : Fingerprint(
    definingClass = "Lir/nasim/zge;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "Lir/nasim/k96;"),
    strings = listOf("/bale.advertisement.v1.Advertisement/GetAdProvider"),
)

/** Bale's own signing certificate check: true means "not signed by the publisher". */
internal object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lir/nasim/bg7;",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("f3r+DpgBgPku7zibAY3thpdMcxw=\n"),
)

/** Parser for the server's "message content changed" update. */
internal object IncomingEditFingerprint : Fingerprint(
    definingClass = "Lir/nasim/l9p;",
    returnType = "Lir/nasim/gap;",
    parameters = listOf("Lai/bale/proto/MessagingOuterClass\$UpdateMessageContentChanged;"),
)

/** Developer override that every remote feature flag check consults first. */
internal object FeatureFlagOverrideFingerprint : Fingerprint(
    definingClass = "Lir/nasim/d4m;",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Lir/nasim/pi9;"),
    strings = listOf("app.settings.developer.feature_flag_override."),
)

/** Loader of the ads placed in the chat list. Returns an empty list when the request fails. */
internal object ChatListAdFingerprint : Fingerprint(
    definingClass = "Lir/nasim/zge;",
    returnType = "Ljava/io/Serializable;",
    parameters = listOf("Lir/nasim/k96;"),
    strings = listOf("/bale.advertisement.v1.Advertisement/GetAdProvider"),
)

/** Loader of bot and sponsored-message ads. Returns null when the request fails. */
internal object SponsoredMessageAdFingerprint : Fingerprint(
    definingClass = "Lir/nasim/zge;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "Lir/nasim/k96;", "Z"),
    strings = listOf("/bale.advertisement.v1.Advertisement/GetAdProvider"),
)

/** Account info screen: the only caller in its class of the phone display formatter jbe.B. */
internal object AccountInfoPhoneFingerprint : Fingerprint(
    definingClass = "Lir/nasim/jbe;",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Lir/nasim/jbe;" && reference.name == "B" &&
                reference.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;")
        } == true
    },
)
