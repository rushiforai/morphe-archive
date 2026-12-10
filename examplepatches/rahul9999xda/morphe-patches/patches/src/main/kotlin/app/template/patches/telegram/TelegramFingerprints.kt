package app.template.patches.telegram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ════════════════════════════════════════════════════════════════════════════════
// Telegram shared fingerprints
// Historical named-class and older obfuscation fingerprints retained for backward compatibility.
// Earlier audit targets include Telegram 13.1.1 build 72371, Telegram Web 13.1.1 build 72379,
// Current 13.2.2 R8 targets are additive in the current-R8 section below. Earlier descriptors remain separately named legacy
// fingerprints; Constants.kt exposes only the three current APK targets.
// Distinct legacy descriptors remain available where their signatures differ. A descriptor found only
// in a reference table is not considered a patchable method unless a local method body exists.
// Several old UI owners are R8-renamed in these builds; their old named fingerprints stay below
// for compatibility but must not be treated as current verified targets. AccessFlags are
// omitted where APK variants differ.
// ════════════════════════════════════════════════════════════════════════════════

// ─── Premium ──────────────────────────────────────────────────────────────────
// StoriesControllerIsPremiumFingerprint is a legacy named-class candidate: controller return
// descriptors differ across Telegram and Web.

val UserConfigIsPremiumFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/UserConfig;",
    name = "isPremium",
    returnType = "Z",
)

val MessagesControllerIsPremiumUserFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isPremiumUser",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)


// Instruction audit: both methods return translations_*_enabled != "disabled".
// Their values are populated from app config; these hooks force the client-side
// feature gates open. Server-side eligibility / translation service responses are
// not changed by this patch.
val MessagesControllerIsTranslationsManualEnabledFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isTranslationsManualEnabled",
    returnType = "Z",
    parameters = listOf(),
)

val MessagesControllerIsTranslationsAutoEnabledFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isTranslationsAutoEnabled",
    returnType = "Z",
    parameters = listOf(),
)

// ─── Integrity bypass ─────────────────────────────────────────────────────────

val AndroidUtilitiesGetCertFingerprintFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/AndroidUtilities;",
    name = "getCertificateSHA256Fingerprint",
    returnType = "Ljava/lang/String;",
)

val SafetyNetCheckFingerprint = Fingerprint(
    filters = listOf(
        string("basicIntegrity"),
        string("ctsProfileMatch"),
        methodCall(
            definingClass = "Lorg/json/JSONObject;",
            name = "optBoolean",
            returnType = "Z",
        ),
    ),
    // Match the actual boolean reads, not a method that merely logs these words.
    // All three supplied builds have a key const-string immediately followed by
    // JSONObject.optBoolean(String)Z and move-result.
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList() ?: emptyList()
        val keys = instructions.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode != Opcode.CONST_STRING) return@mapIndexedNotNull null
            val string = (instruction as? ReferenceInstruction)?.reference as? StringReference
            val invoke = instructions.getOrNull(index + 1)
            val methodRef = (invoke as? ReferenceInstruction)?.reference as? MethodReference
            val result = instructions.getOrNull(index + 2)
            if (string?.string in setOf("basicIntegrity", "ctsProfileMatch") &&
                invoke?.opcode == Opcode.INVOKE_VIRTUAL &&
                methodRef != null &&
                methodRef.definingClass == "Lorg/json/JSONObject;" &&
                methodRef.name == "optBoolean" &&
                result?.opcode == Opcode.MOVE_RESULT
            ) string?.string else null
        }
        keys.toSet() == setOf("basicIntegrity", "ctsProfileMatch")
    },
)

// ─── Ads ──────────────────────────────────────────────────────────────────────
// UI ad fingerprints are retained candidates; named-method matches need body/caller validation.

val MessagesControllerIsSponsoredDisabledFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isSponsoredDisabled",
    returnType = "Z",
)

val MessageObjectIsSponsoredFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isSponsored",
    returnType = "Z",
)

val VideoAdsLoadFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/video/VideoAds;",
    name = "load",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
)

// ─── Auto-update ──────────────────────────────────────────────────────────────
// Legacy UI/update names must not be redirected to obfuscated methods without body-level proof.

val SharedConfigIsAppUpdateAvailableFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/SharedConfig;",
    name = "isAppUpdateAvailable",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

// Web: setNewAppVersionAvailable(TL_help_appUpdate)Z static
val SharedConfigSetNewAppVersionAvailableFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/SharedConfig;",
    name = "setNewAppVersionAvailable",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;"),
)

val MessagesControllerCheckPromoInfoInternalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkPromoInfoInternal",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf("Z"),
)

// ─── No-forwards controller/message targets ───────────────────────────────────

val MessagesControllerIsChatNoForwardsLongFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isChatNoForwards",
    returnType = "Z",
    parameters = listOf("J"),
)

val MessagesControllerIsChatNoForwardsChatFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isChatNoForwards",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)

val MessagesControllerIsPeerNoForwardsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isPeerNoForwards",
    returnType = "Z",
    parameters = listOf("J"),
)

val CanForwardMessageFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "canForwardMessage",
    returnType = "Z",
    parameters = listOf(),
)

// ─── Channel restriction controller/message targets ───────────────────────────

val GetRestrictionReasonFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "getRestrictionReason",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/ArrayList;"),
)

val MessagesControllerIsSensitiveFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isSensitive",
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
)

val CheckChannelErrorFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkChannelError",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "J"),
)

val ShowSensitiveContentFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "showSensitiveContent",
    returnType = "Z",
    parameters = listOf(),
)

val MessageObjectIsSensitiveFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isSensitive",
    returnType = "Z",
    parameters = listOf(),
)

val MessageObjectIsHiddenSensitiveFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isHiddenSensitive",
    returnType = "Z",
    parameters = listOf(),
)

val CreateNoAccessAlertFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/Components/AlertsCreator;",
    name = "createNoAccessAlert",
    returnType = "Lorg/telegram/ui/ActionBar/AlertDialog\$Builder;",
)

val LoadFullChatErrorFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    returnType = "V",
    // 12.9.2: private synthetic lambda, params = (TL_error;J)
    // 12.10.0: R8 promoted to public static synthetic, added MessagesController as first param
    // Omit parameters so both generations match.
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/MessagesController;",
            name = "checkChannelError",
        ),
    ),
    // R8 name is unstable — exclude the NotificationCenter variant (GetChannelDiff)
    // by ensuring HashSet.remove is present in the body
    // LoadFullChat lambda calls HashSet.remove; GetChannelDiff calls postNotificationName.
    // This distinguishes the two without relying on unstable R8-generated method names.
    custom = { method, _ ->
        method.implementation?.instructions?.any { instr ->
            val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Ljava/util/HashSet;" && ref.name == "remove"
        } == true
    },
)

val GetChannelDiffErrorFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    returnType = "V",
    // 12.9.2: private synthetic lambda, params = (TL_error;J)
    // 12.10.0: R8 promoted to public static synthetic; params = (MessagesController;TL_error;J)
    // Omit parameters so both generations match.
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/MessagesController;",
            name = "checkChannelError",
        ),
        methodCall(
            definingClass = "Lorg/telegram/messenger/NotificationCenter;",
            name = "postNotificationName",
        ),
    ),
)

val SetContentSettingsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "setContentSettings",
    returnType = "V",
    parameters = listOf("Z"),
)

val CheckCanOpenChat4NormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/s2;",
        "Lorg/telegram/messenger/MessageObject;",
        "Lfe/e;",
    ),
)

val CheckCanOpenChat4WebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/s2;",
        "Lorg/telegram/messenger/MessageObject;",
        "Lie/e;",
    ),
)

// Telegram/Web channel-restriction targets. Identical historical/current descriptors are consolidated.
val ShowCantOpenAlertNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "showCantOpenAlert",
    returnType = "V",
    parameters = listOf("Lorg/telegram/ui/ActionBar/r2;", "Ljava/lang/String;"),
)

val CheckSensitiveNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkSensitive",
    returnType = "V",
    parameters = listOf("Lorg/telegram/ui/ActionBar/r2;", "J", "Ljava/lang/Runnable;", "Ljava/lang/Runnable;"),
)

val CheckCanOpenChat2NormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf("Landroid/os/Bundle;", "Lorg/telegram/ui/ActionBar/r2;"),
)

val CheckCanOpenChat3NormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf("Landroid/os/Bundle;", "Lorg/telegram/ui/ActionBar/r2;", "Lorg/telegram/messenger/MessageObject;"),
)

val CheckCanOpenChat4NormalCurrentFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf("Landroid/os/Bundle;", "Lorg/telegram/ui/ActionBar/r2;", "Lorg/telegram/messenger/MessageObject;", "Lge/e;"),
)

val CheckCanOpenChat4WebCurrentFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf("Landroid/os/Bundle;", "Lorg/telegram/ui/ActionBar/r2;", "Lorg/telegram/messenger/MessageObject;", "Lje/e;"),
)









// The older 13.0.2 descriptor Ldj/e$c; is retained separately below.


// Telegram 13.0.3 build 71831 changed the standard UI fragment from ActionBar/s2 to ActionBar/r2.
// Telegram Web 13.0.3 build 71839 retains ActionBar/s2 but changed its final callback type from ie/e to je/e.





val CheckCanOpenChat4Web1303Fingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;", "Lorg/telegram/ui/ActionBar/s2;", "Lorg/telegram/messenger/MessageObject;", "Lje/e;",
    ),
)


// ─── Anti-delete ──────────────────────────────────────────────────────────────

// Current 13.2.2 Telegram/Web storage deletion worker. The method reads the persisted
// `out` column while resolving IDs and later deletes from messages_v2/messages_topics.
// This is the correct storage-side ownership source for a future update-origin-scoped
// anti-delete filter; it is deliberately not patched globally because this worker is also
// reused by user-initiated/local deletion paths.
val TelegramR8MessagesStorageDeleteWorkerAndroidFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/is;",
    name = "Q0",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("I", "I", "J", "Ljava/util/ArrayList;", "Z"),
    filters = listOf(
        string("SELECT uid, data, read_state, out, mention, mid FROM messages_v2 WHERE mid IN("),
        string("DELETE FROM messages_v2 WHERE mid IN("),
        string("DELETE FROM messages_topics WHERE mid IN("),
    ),
)

val TelegramR8MessagesStorageDeleteWorkerWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/ds;",
    name = "Q0",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("I", "I", "J", "Ljava/util/ArrayList;", "Z"),
    filters = listOf(
        string("SELECT uid, data, read_state, out, mention, mid FROM messages_v2 WHERE mid IN("),
        string("DELETE FROM messages_v2 WHERE mid IN("),
        string("DELETE FROM messages_topics WHERE mid IN("),
    ),
)

// It resolves the same `out` column and performs the corresponding message/topic deletes.

val MarkMessagesAsDeletedFingerprint1 = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesStorage;",
    name = "markMessagesAsDeleted",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("J", "I", "Z", "Z"),
)

val MarkMessagesAsDeletedFingerprint2 = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesStorage;",
    name = "markMessagesAsDeleted",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("J", "Ljava/util/ArrayList;", "Z", "Z", "I", "I"),
)

val DeleteMessagesByPushFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "deleteMessagesByPush",
    returnType = "V",
    parameters = listOf("J", "Ljava/util/ArrayList;", "J"),
)

// deleteMessagesByPush(J, ArrayList, J)V method. The equivalent push-deletion
// worker is the verified synthetic method below: its body schedules a UI runnable,
// calls MessagesStorage.deletePushMessages(J, ArrayList), then
// MessagesStorage.markMessagesAsDeleted(J, ArrayList, Z, Z, I, I). Keep the
// named target above for Telegram/Web and any legacy build where its local body exists; use this exact


// Telegram and Telegram Web 13.0.2 declare this method locally with Lz/f;.
val NotificationsControllerRemoveDeletedMessagesFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/NotificationsController;",
    name = "removeDeletedMessagesFromNotifications",
    returnType = "V",
    parameters = listOf("Lz/f;", "Z"),
)




// ─── Anti-disappearing media ──────────────────────────────────────────────────

val IsSecretMediaInstanceFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isSecretMedia",
    returnType = "Z",
    parameters = listOf(),
)

val IsSecretMediaStaticFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isSecretMedia",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Message;"),
)

val IsSecretPhotoOrVideoFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isSecretPhotoOrVideo",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Message;"),
)

// Paresh uses this overload. The instance ()Z delegates to this,
// but targeting the static ensures we hit the actual implementation.
val ShouldEncryptPhotoOrVideoFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "shouldEncryptPhotoOrVideo",
    returnType = "Z",
    parameters = listOf("I", "Lorg/telegram/tgnet/TLRPC\$Message;"),
)

val IsVoiceOnceFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isVoiceOnce",
    returnType = "Z",
)

val IsRoundOnceFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isRoundOnce",
    returnType = "Z",
)

val SendSecretMediaDeleteFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatActivity;",
    name = "sendSecretMediaDelete",
    returnType = "Ljava/lang/Runnable;",
    parameters = listOf("Lorg/telegram/messenger/MessageObject;"),
)

val SendSecretMessageReadFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatActivity;",
    name = "sendSecretMessageRead",
    returnType = "Ljava/lang/Runnable;",
    parameters = listOf("Lorg/telegram/messenger/MessageObject;", "Z"),
)

// ─── Download boost ───────────────────────────────────────────────────────────

val FileLoadOperationUpdateParamsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/FileLoadOperation;",
    name = "updateParams",
    returnType = "V",
    parameters = listOf(),
)

// ─── Stories / translate / misc premium UI ────────────────────────────────────

val ApplicationLoaderOnCreateFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/ApplicationLoader;",
    name = "onCreate",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

val MessagesControllerStoriesEnabledFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "storiesEnabled",
    returnType = "Z",
)

val MessagesControllerStoryEntitiesAllowedFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "storyEntitiesAllowed",
    returnType = "Z",
    parameters = listOf(),
)

val MessagesControllerStoryEntitiesAllowedUserFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "storyEntitiesAllowed",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)

val TranslateControllerIsTranslateDialogHiddenFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/TranslateController;",
    name = "isTranslateDialogHidden",
    returnType = "Z",
    parameters = listOf("J"),
)

val ProfileActivityIsSwipeBackEnabledFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;",
    name = "isSwipeBackEnabled",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

val ChatActivityIsSwipeBackEnabledFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatActivity;",
    name = "isSwipeBackEnabled",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

val MediaDataControllerLoadPinnedMessagesFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MediaDataController;",
    name = "loadPinnedMessages",
    returnType = "V",
    parameters = listOf("J", "I", "I"),
)

// ─── VoiceToMusic ─────────────────────────────────────────────────────────────

val MessageObjectIsVoiceFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isVoice",
    returnType = "Z",
    parameters = listOf(),
)

val MessageObjectIsMusicFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isMusic",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/MessageObject;",
            name = "isMusicMessage",
        ),
    ),
)

// ─── Anti-disappearing media (additional) ────────────────────────────────────

// MessageObject.needDrawBluredPreview()Z — current method body verified in Telegram,
val MessageObjectNeedDrawBluredPreviewFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "needDrawBluredPreview",
    returnType = "Z",
    parameters = listOf(),
)

// ─── Anti-screenshot notification ─────────────────────────────────────────────

// SendMessagesHelper.sendScreenshotMessage(User,I,Message)V
// Notifies the other user when you screenshot a conversation.
val SendScreenshotMessageUserFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/SendMessagesHelper;",
    name = "sendScreenshotMessage",
    returnType = "V",
    parameters = listOf(
        "Lorg/telegram/tgnet/TLRPC\$User;",
        "I",
        "Lorg/telegram/tgnet/TLRPC\$Message;",
    ),
)

// SecretChatHelper.sendScreenshotMessage(EncryptedChat,ArrayList,Message)V
val SendScreenshotMessageSecretFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/SecretChatHelper;",
    name = "sendScreenshotMessage",
    returnType = "V",
    parameters = listOf(
        "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;",
        "Ljava/util/ArrayList;",
        "Lorg/telegram/tgnet/TLRPC\$Message;",
    ),
)

// ─── Stories hide-read receipt flow: current targets ─────────────────────────
// Instruction sequence verified in Telegram 13.1.1 build 72371, Web 13.1.1 build 72379,
// Each method accepts (PeerStories, StoryItem, boolean), returns boolean, then calls
// processReadStories(JI)V, constructs TL_stories_readStories, and sends it via sendRequest.
val StoriesReadReceiptFlowFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/NotificationsController;",
            name = "processReadStories",
            returnType = "V",
        ),
        methodCall(
            definingClass = "Lorg/telegram/tgnet/tl/TL_stories\$TL_stories_readStories;",
            name = "<init>",
            returnType = "V",
        ),
        methodCall(
            definingClass = "Lorg/telegram/tgnet/ConnectionsManager;",
            name = "sendRequest",
            returnType = "I",
        ),
    ),
    custom = { method, _ ->
        method.returnType.toString() == "Z" &&
            method.parameterTypes.map { it.toString() } == listOf(
                "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
                "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
                "Z",
            ) &&
            method.definingClass.toString() in setOf(
                "Lug/s5;", // Telegram 13.1.1 build 72371
                "Lxg/o5;", // Telegram Web 13.1.1 build 72379
            )
    },
)

// Legacy Stories owners are kept as a separate fingerprint and are not part of the current
// compatibility targets. This avoids silently treating an older obfuscated owner as current.
val StoriesReadReceiptFlowLegacyFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/NotificationsController;",
            name = "processReadStories",
            returnType = "V",
        ),
        methodCall(
            definingClass = "Lorg/telegram/tgnet/tl/TL_stories\$TL_stories_readStories;",
            name = "<init>",
            returnType = "V",
        ),
        methodCall(
            definingClass = "Lorg/telegram/tgnet/ConnectionsManager;",
            name = "sendRequest",
            returnType = "I",
        ),
    ),
    custom = { method, _ ->
        method.returnType.toString() == "Z" &&
            method.parameterTypes.map { it.toString() } == listOf(
                "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
                "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
                "Z",
            ) &&
            method.definingClass.toString() in setOf(
                "Ltg/p5;", // Telegram/Web 13.0.3 legacy owners
                "Lwg/m5;",
                "Lsg/q5;", // Telegram/Web 13.0.2 legacy owners
                "Lvg/o5;",
            )
    },
)

// ─── User no-forwards (missing from original set) ─────────────────────────────

val MessagesControllerIsUserNoForwardsLongFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isUserNoForwards",
    returnType = "Z",
    parameters = listOf("J"),
)

val MessagesControllerIsUserNoForwardsUserFullFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isUserNoForwards",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)

// ─── Premium account count / device class (Killergram) ───────────────────────

val UserConfigGetMaxAccountCountFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/UserConfig;",
    name = "getMaxAccountCount",
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

val UserConfigHasPremiumOnAccountsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/UserConfig;",
    name = "hasPremiumOnAccounts",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

val SharedConfigGetDevicePerformanceClassFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/SharedConfig;",
    name = "getDevicePerformanceClass",
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

// retained below as a legacy fallback; do not confuse the two method descriptors.



// MessagesController.getSponsoredMessages(J) — fetches sponsored msg cache entry
val MessagesControllerGetSponsoredMessagesFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "getSponsoredMessages",
    returnType = "Lorg/telegram/messenger/MessagesController\$SponsoredMessagesInfo;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("J"),
)

// ─── Copyright / restriction message bypass ───────────────────────────────────

// MessageObject.updateMessageText() — called at construction and on refresh.
// When getRestrictionReason returns non-null, this sets isRestrictedMessage=true
// and replaces messageText with the copyright string.
// Patching getRestrictionReason→null already prevents this, but patching
// updateMessageText directly gives belt-and-suspenders protection.
val MessageObjectUpdateMessageTextFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "updateMessageText",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

// DialogCell.buildLayout()V — calls getRestrictionReason twice; we use matchAll on the
// getRestrictionReason methodCall filter to find and neutralise both result registers.
val DialogCellBuildLayoutFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/Cells/DialogCell;",
    name = "buildLayout",
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/MessagesController;",
            name = "getRestrictionReason",
        ),
    ),
)

// DialogCell.updateMessageThumbs()V — also calls getRestrictionReason
val DialogCellUpdateMessageThumbsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/Cells/DialogCell;",
    name = "updateMessageThumbs",
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/MessagesController;",
            name = "getRestrictionReason",
        ),
    ),
)

// MessagesController is present in the 13.0.2.0 APK. Keep this declaration separate from
// active paid-entitlement behavior; signature presence alone does not authorize patching it.


// ─── Legacy declarations restored from the original catalogue ──────────────────
// Kept to avoid breaking downstream imports. The instruction-level audit found that these old
// Do not wire them into active patches until a body-level replacement is confirmed.

val StoriesControllerIsPremiumFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/Stories/StoriesController;",
    name = "isPremium",
    returnType = "Z",
    parameters = listOf("J"),
)

val ChatActivityAddSponsoredMessagesFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatActivity;",
    name = "addSponsoredMessages",
    returnType = "V",
    parameters = listOf("Z"),
)

val CheckAppUpdateFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/LaunchActivity;",
    name = "checkAppUpdate",
    returnType = "V",
    parameters = listOf("Z", "Lorg/telegram/messenger/browser/Browser\$Progress;"),
)

val BlockingUpdateViewShowFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/Components/BlockingUpdateView;",
    name = "show",
    returnType = "V",
    parameters = listOf("I", "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;", "Z"),
)

val ChatActivityIsPeerNoForwardsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatActivity;",
    name = "isPeerNoForwards",
    returnType = "Z",
)

val ProfileActivityIsPeerNoForwardsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;",
    name = "isPeerNoForwards",
    returnType = "Z",
)

val ChatActivityHasSelectedNoforwardsMessageFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatActivity;",
    name = "hasSelectedNoforwardsMessage",
    returnType = "Z",
)

val ShowCantOpenAlertFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "showCantOpenAlert",
    returnType = "V",
)

val CheckSensitiveFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkSensitive",
    returnType = "V",
    parameters = listOf(
        "Lorg/telegram/ui/ActionBar/BaseFragment;",
        "J",
        "Ljava/lang/Runnable;",
        "Ljava/lang/Runnable;",
    ),
)

val CheckCanOpenChat2Fingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf("Landroid/os/Bundle;", "Lorg/telegram/ui/ActionBar/BaseFragment;"),
)

val CheckCanOpenChat3Fingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/BaseFragment;",
        "Lorg/telegram/messenger/MessageObject;",
    ),
)

val CheckCanOpenChat4Fingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/BaseFragment;",
        "Lorg/telegram/messenger/MessageObject;",
        "Lorg/telegram/messenger/browser/Browser\$Progress;",
    ),
)

val SecretMediaViewerClosePhotoFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;",
    name = "closePhoto",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Z", "Z"),
)

val StoriesControllerHasStoriesFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/Stories/StoriesController;",
    name = "hasStories",
    returnType = "Z",
    parameters = listOf(),
)

val StoriesControllerMarkStoryAsReadFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/Stories/StoriesController;",
    name = "markStoryAsRead",
    returnType = "Z",
    parameters = listOf("J", "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;"),
)

val PeerStoriesViewAllowScreenshotsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/Stories/PeerStoriesView\$StoryItemHolder;",
    name = "allowScreenshots",
    returnType = "Z",
)

val ChatPullingDownDrawableGetNextFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatPullingDownDrawable;",
    name = "getNextUnreadDialog",
    returnType = "Lorg/telegram/tgnet/TLRPC\$Dialog;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

val ChatPullingDownDrawableDrawBottomPanelFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatPullingDownDrawable;",
    name = "drawBottomPanel",
    returnType = "V",
)

val ChatPullingDownDrawableNeedDrawBottomPanelFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatPullingDownDrawable;",
    name = "needDrawBottomPanel",
    returnType = "Z",
)

val ChatActivityGetSponsoredMessagesCountFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ChatActivity;",
    name = "getSponsoredMessagesCount",
    returnType = "I",
)

// ════════════════════════════════════════════════════════════════════════════════
// Privacy / telemetry fingerprints (merged from the 2026-10-04 instruction audit)
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Instruction-audited privacy/telemetry fingerprints for Telegram/Web 13.1.1.
 *
 * Telegram/Web do not bundle Firebase Analytics or Crashlytics in their standard
 * DEX files. Their ApplicationLoader App Center entry points are no-op stubs in
 * the audited builds.
 */

val TelegramPrivacyAppCenterLogFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/ApplicationLoader;",
    name = "appCenterLogInternal",
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
)

val TelegramPrivacyAppCenterStartFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/ApplicationLoader;",
    name = "startAppCenterInternal",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)


// ════════════════════════════════════════════════════════════════════════════════
// CURRENT TELEGRAM 13.2.2 R8 FINGERPRINTS (ADDITIVE)
// These exact R8 targets are preferred by revised patches; legacy fingerprints above
// remain available as fallbacks for earlier Telegram/Web builds.
// Do not delete or rename the legacy declarations when updating current R8 targets.
// ════════════════════════════════════════════════════════════════════════════════

// MessageObject: Telegram Android = mj; Telegram Web = hj.
private const val MESSAGE_OBJECT_NORMAL = "Lorg/telegram/messenger/mj;"
private const val MESSAGE_OBJECT_WEB = "Lorg/telegram/messenger/hj;"

val TelegramR8MessageObjectIsSecretMediaStaticNormalFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_NORMAL, name = "m4", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Message;"),
)
val TelegramR8MessageObjectIsSecretMediaStaticWebFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_WEB, name = "m4", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Message;"),
)
// Current-build instance classifiers that feed the secret-media expiry/view-once path.
val TelegramR8MessageObjectIsSecretMediaInstanceNormalFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_NORMAL, name = "l4", returnType = "Z", parameters = emptyList(),
)
val TelegramR8MessageObjectIsSecretMediaInstanceWebFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_WEB, name = "l4", returnType = "Z", parameters = emptyList(),
)
val TelegramR8MessageObjectIsSecretMediaExpiryNormalFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_NORMAL, name = "m5", returnType = "Z", parameters = emptyList(),
)
val TelegramR8MessageObjectIsSecretMediaExpiryWebFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_WEB, name = "m5", returnType = "Z", parameters = emptyList(),
)

// Current-build MessageObject predicates retained for anti-disappearing media are
// the static TTL-based secret-media classifier m4(Message) and the two separately
// l4/A6 are used to guard the close-time expiry callback; m5/T7 gate viewer eligibility.
// The other
// candidates (n4, S5, h4, T4, n5) were inspected in the supplied 13.2.2 DEX and
// do not represent the labelled predicates: T4 reads voice transcription state;
// S5 reads dialog-bar preferences; n4 checks send/video processing age.
val TelegramR8MessageObjectIsSponsoredNormalFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_NORMAL, name = "s4", returnType = "Z", parameters = emptyList(),
)
val TelegramR8MessageObjectIsSponsoredWebFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_WEB, name = "s4", returnType = "Z", parameters = emptyList(),
)

// Screenshot notification dispatchers independently verified in the supplied 13.2.2 APKs.
// Android and Web share the owner/name but their MessageObject descriptors differ.
val TelegramR8SendScreenshotNotificationNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/rz;", name = "k0", returnType = "Z",
    parameters = listOf("J", "Lorg/telegram/messenger/mj;", "Z"),
)
val TelegramR8SendScreenshotNotificationWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/rz;", name = "k0", returnType = "Z",
    parameters = listOf("J", "Lorg/telegram/messenger/hj;", "Z"),
)
// TL_messages_sendScreenshotNotification request.


// classes. Each target below is tied to the corresponding request or field semantics.

// static TTL classifier; A6() and T7() are the two instance secret-media/expiry
// gates, structurally matched to Telegram/Web l4() and m5(). C6() is deliberately
// not used: it checks send-state/date/video-processing age rather than media TTL.

// SecretMediaViewer close callbacks: Android/Web run SecretMediaViewer.o1 in
val TelegramR8SecretMediaViewerCloseFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "e", returnType = "Z",
    parameters = listOf("Z", "Z"),
)

// an explicitly selected story; O1(J)V advances the maximum-read marker and
// sends the receipt when the next unread story is selected.

// Stories read receipt senders: wg/f5 (Android) and zg/d5 (Web). Each is
// verified by the TL_stories_readStories request construction and sendRequest
// call in its own current APK; keep them independent to avoid cross-build aliasing.
val TelegramR8StoriesReadReceiptNormalFingerprint = Fingerprint(
    definingClass = "Lwg/f5;", name = "Y", returnType = "Z",
    parameters = listOf(
        "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
        "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
        "Z",
    ),
)
val TelegramR8StoriesReadReceiptWebFingerprint = Fingerprint(
    definingClass = "Lzg/d5;", name = "Y", returnType = "Z",
    parameters = listOf(
        "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
        "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
        "Z",
    ),
)

// Current controller methods: wp; (Android), sp; (Web).
val TelegramR8GetRestrictionReasonNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "F1", returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val TelegramR8GetRestrictionReasonWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "F1", returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val TelegramR8IsSensitiveNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "s", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val TelegramR8IsSensitiveWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "s", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val TelegramR8ShowSensitiveContentNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "T4", returnType = "Z", parameters = emptyList(),
)
val TelegramR8ShowSensitiveContentWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "T4", returnType = "Z", parameters = emptyList(),
)
val TelegramR8CheckCanOpenChat4NormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "E", returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;", "Lorg/telegram/ui/ActionBar/j2;",
        "Lorg/telegram/messenger/mj;", "Lorg/telegram/ui/aj;",
    ),
)
val TelegramR8CheckCanOpenChat4WebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "E", returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;", "Lorg/telegram/ui/ActionBar/i2;",
        "Lorg/telegram/messenger/hj;", "Lorg/telegram/ui/xi;",
    ),
)
val TelegramR8CheckPromoInfoInternalNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "N", returnType = "V", parameters = listOf("Z"),
)
val TelegramR8CheckPromoInfoInternalWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "N", returnType = "V", parameters = listOf("Z"),
)
val TelegramR8IsChatNoForwardsNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "o2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val TelegramR8IsChatNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "o2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val TelegramR8IsPeerNoForwardsNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "A2", returnType = "Z", parameters = listOf("J"),
)
val TelegramR8IsPeerNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "A2", returnType = "Z", parameters = listOf("J"),
)
val TelegramR8CanForwardMessageNormalFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_NORMAL, name = "w", returnType = "Z", parameters = emptyList(),
)
val TelegramR8CanForwardMessageWebFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_WEB, name = "w", returnType = "Z", parameters = emptyList(),
)

// Current shared configuration, user configuration and file-load operation methods.
val TelegramR8IsAppUpdateAvailableWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tz;", name = "s", returnType = "Z", parameters = emptyList(),
)
val TelegramR8FileLoadOperationUpdateParamsNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/g7;", name = "t", returnType = "V", parameters = emptyList(),
)
val TelegramR8FileLoadOperationUpdateParamsWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/d7;", name = "t", returnType = "V", parameters = emptyList(),
)
// Its body computes chunk size in q, concurrent request limits in s/t, and CDN part cap in v.

val TelegramR8MessagesControllerIsSponsoredDisabledNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "E2", returnType = "Z", parameters = emptyList(),
)
val TelegramR8MessagesControllerIsSponsoredDisabledWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "E2", returnType = "Z", parameters = emptyList(),
)

// Telegram Android/Web 13.2.2 current-account Premium predicate. The DEX body
// reads UserConfig.currentUser.premium; this is distinct from the controller's
// per-user predicate below and is required for account-level Premium UI/features.
val TelegramR8UserConfigIsPremiumFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/d20;", name = "q", returnType = "Z", parameters = emptyList(),
)

val TelegramR8MessagesControllerIsPremiumUserNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "B2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val TelegramR8MessagesControllerIsPremiumUserWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "B2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val TelegramR8TranslationsManualNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "G2", returnType = "Z", parameters = emptyList(),
)
val TelegramR8TranslationsManualWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "G2", returnType = "Z", parameters = emptyList(),
)
val TelegramR8TranslationsAutoNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "H2", returnType = "Z", parameters = emptyList(),
)
val TelegramR8TranslationsAutoWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "H2", returnType = "Z", parameters = emptyList(),
)
val TelegramR8DevicePerformanceClassNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/uz;", name = "o", returnType = "I", parameters = emptyList(),
)
val TelegramR8DevicePerformanceClassWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tz;", name = "o", returnType = "I", parameters = emptyList(),
)
val TelegramR8IsUserNoForwardsUserFullNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "K2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val TelegramR8IsUserNoForwardsUserFullWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "K2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val TelegramR8MessageObjectIsSensitiveNormalFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_NORMAL, name = "q4", returnType = "Z", parameters = emptyList(),
)
val TelegramR8MessageObjectIsSensitiveWebFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_WEB, name = "q4", returnType = "Z", parameters = emptyList(),
)
val TelegramR8MessageObjectIsHiddenSensitiveNormalFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_NORMAL, name = "y3", returnType = "Z", parameters = emptyList(),
)
val TelegramR8MessageObjectIsHiddenSensitiveWebFingerprint = Fingerprint(
    definingClass = MESSAGE_OBJECT_WEB, name = "y3", returnType = "Z", parameters = emptyList(),
)
val TelegramR8ShowCantOpenAlertNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "S4", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/ui/ActionBar/j2;"),
)
val TelegramR8ShowCantOpenAlertWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "S4", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/ui/ActionBar/i2;"),
)

// The current R8 MessagesController.update-array dispatcher. Its two
// delete-update list appends are handled separately from scheduled/ephemeral deletes.
val TelegramR8ProcessUpdateArrayNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "N3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)
val TelegramR8ProcessUpdateArrayWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "N3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)



// Telegram Web 13.2.2 build 73039: storage-side normal/private deletion worker.
// Restored verbatim from the earlier telegram-web-antidelete-repair.zip which
// the user confirmed fixed private-chat deletion.
val TelegramWebR8MarkMessagesAsDeletedFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/ds;",
    name = "P0",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("J", "Ljava/util/ArrayList;", "Z", "Z", "I", "I"),
)

// signature are stable across the three supplied APKs; the notification-controller
// call inside it is variant-specific and is validated by AntiDeletePatch.
val TelegramR8PushRemoteMessageDeleteFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/PushListenerController;",
    name = "lambda\$processRemoteMessage\$6",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "J"),
)

// Android and Web 13.2.2 receive-content path on the same R8 EditText subclass.
// This is separate from onTextContextMenuItem: AndroidX can deliver rich ClipData
// directly through this method without invoking the context-menu override.

// DEX: androidx.appcompat.widget.l implements Ls0/b0 and receives Ls0/d;.

val TelegramR8SendTypingNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/wp;", name = "D4", returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)
val TelegramR8SendTypingWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/sp;", name = "D4", returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)

// Exact document-level music classifiers for the supplied three APKs.
// These are deliberately separate from MessageObject.isMusic(): the latter is a
// different API and does not accept a TLRPC.Document argument.
val TelegramR8DocumentIsMusicNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/mj;", name = "J3", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val TelegramR8DocumentIsMusicWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/hj;", name = "J3", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)

// The update-array dispatchers are fork/build-specific; do not reuse Android/Web

// Current 13.2.1 computes the certificate hash inline in ConnectionsManager.<init>(I).
val TelegramR8ConnectionManagerCertificateFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/tgnet/ConnectionsManager;",
    name = "<init>", returnType = "V", parameters = listOf("I"),
    filters = listOf(
        app.morphe.patcher.methodCall(
            definingClass = "Lorg/telegram/messenger/Utilities;",
            name = "f", returnType = "Ljava/lang/String;",
        ),
    ),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList() ?: emptyList()
        instructions.indices.any { index ->
            val reference = (instructions[index] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            reference?.definingClass == "Lorg/telegram/messenger/Utilities;" &&
                reference.name == "f" && reference.parameterTypes == listOf("[B") &&
                reference.returnType == "Ljava/lang/String;" &&
                instructions.getOrNull(index + 1)?.opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT
        }
    },
)

// in Utilities-adjacent helper m0.g2(). f2() is SHA-1 and must not be patched.
// ConnectionsManager invokes g2() directly while constructing its protocol config.

// Retained Telegram 13.3.1 R8 Settings row builders. These are static
// Fragment/list helpers and remain independent legacy fallbacks.
val TelegramR8MorpheSettingsRowsNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/v41;", name = "f0", returnType = "V",
    parameters = listOf("Lorg/telegram/ui/v41;", "Ljava/util/ArrayList;"),
)
val TelegramR8MorpheSettingsRowsWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/y41;", name = "f0", returnType = "V",
    parameters = listOf("Lorg/telegram/ui/y41;", "Ljava/util/ArrayList;"),
)

// Telegram Android/Web 13.4.0 current Settings row builders. These are
// instance methods: p0 is the Fragment and p1 is the row ArrayList.
val Telegram1340MorpheSettingsRowsNormalFingerprint = Fingerprint(
    definingClass = "Ld0a;", name = "a0", returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1340MorpheSettingsRowsWebFingerprint = Fingerprint(
    definingClass = "Lb1a;", name = "b0", returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
)
// Retain the pre-13.4 R8 Application startup fingerprints as legacy fallbacks.
// These are not the current 13.4.0 Application class (which is a in both APKs).
val TelegramR8ApplicationOnCreateNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/t0;", name = "onCreate", returnType = "V",
    parameters = emptyList(),
)
val TelegramR8ApplicationOnCreateWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/s0;", name = "onCreate", returnType = "V",
    parameters = emptyList(),
)

// Telegram 13.4.0 uses the same Application descriptor in Android and Web APKs.
val Telegram1340ApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/a;", name = "onCreate", returnType = "V",
    parameters = emptyList(),
)

// Telegram 13.4.0 Morphe Settings runtime anchors. These are deliberately split by
// Android/Web: both APKs use the same Application class but have different R8 owners.
val Telegram1340NotificationCenterAndroidGetInstanceFingerprint = Fingerprint(
    definingClass = "Lhe7;", name = "f", returnType = "Lhe7;",
    parameters = listOf("I"),
)
val Telegram1340NotificationCenterAndroidAddObserverFingerprint = Fingerprint(
    definingClass = "Lhe7;", name = "b", returnType = "V",
    parameters = listOf("Lde7;", "I"),
)
val Telegram1340NotificationCenterAndroidDelegateFingerprint = Fingerprint(
    definingClass = "Lde7;", name = "didReceivedNotification", returnType = "V",
    parameters = listOf("I", "I", "[Ljava/lang/Object;"),
)
val Telegram1340NotificationCenterWebGetInstanceFingerprint = Fingerprint(
    definingClass = "Lme7;", name = "f", returnType = "Lme7;",
    parameters = listOf("I"),
)
val Telegram1340NotificationCenterWebAddObserverFingerprint = Fingerprint(
    definingClass = "Lme7;", name = "b", returnType = "V",
    parameters = listOf("Lie7;", "I"),
)
val Telegram1340NotificationCenterWebDelegateFingerprint = Fingerprint(
    definingClass = "Lie7;", name = "didReceivedNotification", returnType = "V",
    parameters = listOf("I", "I", "[Ljava/lang/Object;"),
)
val Telegram1340NotificationCenterAndroidPostFingerprint = Fingerprint(
    definingClass = "Lhe7;", name = "k", returnType = "V",
    parameters = listOf("I", "[Ljava/lang/Object;"),
)
val Telegram1340NotificationCenterWebPostFingerprint = Fingerprint(
    definingClass = "Lme7;", name = "k", returnType = "V",
    parameters = listOf("I", "[Ljava/lang/Object;"),
)
// These update-dispatch methods post didReceivedNewMessages (event ID 1) with
// the dialog id and per-dialog MessageObject list in the first two payload slots.
val Telegram1340MessageNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Le47;", name = "X2", returnType = "V",
    parameters = listOf(
        "I", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;",
        "Ljava/util/ArrayList;", "Lh96;", "I", "Lorg/telegram/messenger/support/LongSparseIntArray;",
        "Lh96;", "Lh96;", "Ljava/util/ArrayList;", "Lh96;", "Lh96;", "Lxx3;",
        "Lh96;", "Z", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Lh96;",
        "Lh96;", "Lh96;", "Ljava/util/ArrayList;",
    ),
)
val Telegram1340MessageNotificationWebFingerprint = Fingerprint(
    definingClass = "Li47;", name = "Y2", returnType = "V",
    parameters = listOf(
        "I", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;",
        "Ljava/util/ArrayList;", "Lk96;", "I", "Lorg/telegram/messenger/support/LongSparseIntArray;",
        "Lk96;", "Lk96;", "Ljava/util/ArrayList;", "Lk96;", "Lk96;", "Lux3;",
        "Lk96;", "Z", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Lk96;",
        "Lk96;", "Lk96;", "Ljava/util/ArrayList;",
    ),
)
val Telegram1340MessageObjectAndroidCanForwardFingerprint = Fingerprint(
    definingClass = "Lbw6;", name = "w", returnType = "Z", parameters = emptyList(),
)
val Telegram1340MessageObjectWebCanForwardFingerprint = Fingerprint(
    definingClass = "Ldw6;", name = "w", returnType = "Z", parameters = emptyList(),
)
val Telegram1340AccountInstanceAndroidFactoryFingerprint = Fingerprint(
    definingClass = "Lh5;", name = "a", returnType = "Lh5;", parameters = listOf("I"),
)
val Telegram1340AccountInstanceWebFactoryFingerprint = Fingerprint(
    definingClass = "Li5;", name = "a", returnType = "Li5;", parameters = listOf("I"),
)
val Telegram1340SendHelperAndroidInstanceFingerprint = Fingerprint(
    definingClass = "Lex9;", name = "B", returnType = "Lex9;", parameters = listOf("I"),
)
val Telegram1340SendHelperWebInstanceFingerprint = Fingerprint(
    definingClass = "Ldy9;", name = "B", returnType = "Ldy9;", parameters = listOf("I"),
)
val Telegram1340SendHelperAndroidForwardFingerprint = Fingerprint(
    definingClass = "Lex9;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Lbw6;", "I", "J", "J", "Lly6;"),
)
val Telegram1340SendHelperWebForwardFingerprint = Fingerprint(
    definingClass = "Ldy9;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Ldw6;", "I", "J", "J", "Loy6;"),
)
// Telegram 13.4.0 native send options default factories. Both forward p0 and
// the native COPY composer b0 dereference the options object via c(); null is unsafe.
val Telegram1340ForwardOptionsAndroidDefaultFingerprint = Fingerprint(
    definingClass = "Lly6;", name = "a", returnType = "Lly6;", parameters = emptyList(),
)
val Telegram1340ForwardOptionsWebDefaultFingerprint = Fingerprint(
    definingClass = "Loy6;", name = "a", returnType = "Loy6;", parameters = emptyList(),
)
val Telegram1340SendHelperAndroidCopyFingerprint = Fingerprint(
    definingClass = "Lex9;", name = "b0", returnType = "V",
    parameters = listOf("Lbw6;", "J", "J", "J", "Lly6;"),
)
val Telegram1340SendHelperWebCopyFingerprint = Fingerprint(
    definingClass = "Ldy9;", name = "b0", returnType = "V",
    parameters = listOf("Ldw6;", "J", "J", "J", "Loy6;"),
)
val Telegram1340SendHelperAndroidCopySendFingerprint = Fingerprint(
    definingClass = "Lex9;", name = "q0", returnType = "V", parameters = listOf("Lcx9;"),
)
val Telegram1340SendHelperWebCopySendFingerprint = Fingerprint(
    definingClass = "Ldy9;", name = "q0", returnType = "V", parameters = listOf("Lby9;"),
)
val Telegram1340SendHelperAndroidTextCopyFingerprint = Fingerprint(
    definingClass = "Lex9;", name = "Z", returnType = "V",
    parameters = listOf("Lh5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)
val Telegram1340SendHelperWebTextCopyFingerprint = Fingerprint(
    definingClass = "Ldy9;", name = "Z", returnType = "V",
    parameters = listOf("Li5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)


// The 13.2.1.0 declarations above are intentionally retained unchanged as legacy
// fallbacks. Class names below were confirmed from the seven supplied DEX files.

// ─── Telegram / Telegram Web 13.3.1 (builds 73461 / 73469) ─────────────────────
// Independently extracted from the supplied APK DEX files. These are current
// target fingerprints; the pre-13.3.1 R8 and named legacy fingerprints above
// remain separate and are not repurposed.

val Telegram1331ProcessUpdateArrayNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tp;",
    name = "U3",
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)

val Telegram1331ProcessUpdateArrayWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pp;",
    name = "U3",
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)

val Telegram1331SendScreenshotNotificationNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/nz;",
    name = "k0",
    returnType = "Z",
    parameters = listOf("J", "Lorg/telegram/messenger/jj;", "Z"),
)

val Telegram1331SendScreenshotNotificationWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pz;",
    name = "k0",
    returnType = "Z",
    parameters = listOf("J", "Lorg/telegram/messenger/fj;", "Z"),
)

val Telegram1331SendTypingNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tp;",
    name = "O4",
    returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)

val Telegram1331SendTypingWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pp;",
    name = "O4",
    returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)

val Telegram1331IsChatNoForwardsNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tp;", name = "r2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1331IsChatNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pp;", name = "r2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1331IsUserFullNoForwardsNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tp;", name = "Q2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1331IsUserFullNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pp;", name = "Q2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1331IsPeerNoForwardsNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tp;", name = "G2", returnType = "Z", parameters = listOf("J"),
)
val Telegram1331IsPeerNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pp;", name = "G2", returnType = "Z", parameters = listOf("J"),
)

val Telegram1331GetRestrictionReasonNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tp;", name = "H1", returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1331GetRestrictionReasonWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pp;", name = "H1", returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1331ShowSensitiveContentNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tp;", name = "f5", returnType = "Z",
)
val Telegram1331ShowSensitiveContentWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pp;", name = "f5", returnType = "Z",
)
val Telegram1331IsSponsoredDisabledNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tp;", name = "K2", returnType = "Z",
)
val Telegram1331IsSponsoredDisabledWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pp;", name = "K2", returnType = "Z",
)

val Telegram1331PremiumUserNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/tp;", name = "H2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1331PremiumUserWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/pp;", name = "H2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1331UserConfigPremiumNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/y10;", name = "q", returnType = "Z",
)
val Telegram1331UserConfigPremiumWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/a20;", name = "q", returnType = "Z",
)

val Telegram1331DocumentIsMusicNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/jj;", name = "J3", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1331DocumentIsMusicWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/fj;", name = "J3", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)

val Telegram1331MessageObjectIsSecretMediaNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/jj;", name = "m5", returnType = "Z",
)
val Telegram1331MessageObjectIsSecretMediaWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/fj;", name = "m5", returnType = "Z",
)
val Telegram1331WebMarkMessagesAsDeletedFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/as;",
    name = "P0",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("J", "Ljava/util/ArrayList;", "Z", "Z", "I", "I"),
)

val Telegram1331FileLoadOperationUpdateParamsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/d7;",
    name = "t",
    returnType = "V",
    parameters = emptyList(),
)
val Telegram1331StoriesReadReceiptNormalFingerprint = Fingerprint(
    definingClass = "Lyg/e5;",
    name = "Y",
    returnType = "Z",
    parameters = listOf(
        "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
        "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
        "Z",
    ),
)
val Telegram1331StoriesReadReceiptWebFingerprint = Fingerprint(
    definingClass = "Lbh/b9;",
    name = "Y",
    returnType = "Z",
    parameters = listOf(
        "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
        "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
        "Z",
    ),
)
// Telegram 13.4.0 story read receipt dispatchers. The implementation bodies
// construct TL_stories_readStories and preserve the boolean handled contract.
val Telegram1340StoriesReadReceiptNormalFingerprint = Fingerprint(
    definingClass = "Lzta;",
    name = "X",
    returnType = "Z",
    parameters = listOf(
        "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
        "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
        "Z",
    ),
)
val Telegram1340StoriesReadReceiptWebFingerprint = Fingerprint(
    definingClass = "Lxua;",
    name = "X",
    returnType = "Z",
    parameters = listOf(
        "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
        "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
        "Z",
    ),
)


// Telegram Android 13.4.0 (build 73711). The update-array dispatcher was
// renamed and moved to e47.W3; Web 13.4.0 does not expose this handler in
// its DEX and is intentionally not aliased to this Android fingerprint.
val Telegram1340ProcessUpdateArrayNormalFingerprint = Fingerprint(
    definingClass = "Le47;",
    name = "W3",
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)
val Telegram1340ProcessUpdateArrayWebFingerprint = Fingerprint(
    definingClass = "Li47;",
    name = "X3",
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)

// Telegram Android 13.4.0 screenshot action processor. The safe hook is the
// single outbound sendRequest call inside this method, not an early return:
// the same method processes other secret-chat actions and local state.
val Telegram1340SendScreenshotNotificationNormalFingerprint = Fingerprint(
    definingClass = "Lex9;",
    name = "j0",
    returnType = "Z",
    parameters = listOf("J", "Lbw6;", "Z"),
)
val Telegram1340SendScreenshotNotificationWebFingerprint = Fingerprint(
    definingClass = "Ldy9;",
    name = "j0",
    returnType = "Z",
    parameters = listOf("J", "Ldw6;", "Z"),
)


// Telegram Android 13.4.0 (build 73711): MessageObject's active instance
// classifier is bw6.k4(), and the SecretMediaViewer close callback remains
// o1 but its close method is now c(ZZ)Z. These are separate from Web.
val Telegram1340MessageObjectIsSecretMediaInstanceNormalFingerprint = Fingerprint(
    definingClass = "Lbw6;",
    name = "k4",
    returnType = "Z",
)
val Telegram1340MessageObjectIsSecretMediaInstanceWebFingerprint = Fingerprint(
    definingClass = "Ldw6;",
    name = "k4",
    returnType = "Z",
)
val Telegram1340SecretMediaViewerCloseNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Z", "Z"),
)
val Telegram1340SecretMediaViewerCloseWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Z", "Z"),
)


// Telegram Android 13.4.0 (build 73711) classifiers/dispatchers.
val Telegram1340DocumentIsMusicNormalFingerprint = Fingerprint(
    definingClass = "Lbw6;",
    name = "J3",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1340DocumentIsMusicWebFingerprint = Fingerprint(
    definingClass = "Ldw6;",
    name = "J3",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1340SendTypingNormalFingerprint = Fingerprint(
    definingClass = "Le47;",
    name = "P4",
    returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)
val Telegram1340SendTypingWebFingerprint = Fingerprint(
    definingClass = "Li47;",
    name = "Q4",
    returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)


val Telegram1340IsChatNoForwardsNormalFingerprint = Fingerprint(
    definingClass = "Le47;",
    name = "m2",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1340IsChatNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Li47;",
    name = "m2",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1340IsUserFullNoForwardsNormalFingerprint = Fingerprint(
    definingClass = "Le47;",
    name = "P2",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1340IsUserFullNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Li47;",
    name = "Q2",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1340GetSponsoredMessagesNormalFingerprint = Fingerprint(
    definingClass = "Le47;",
    name = "N1",
    returnType = "Lb47;",
    parameters = listOf("J"),
)
val Telegram1340GetSponsoredMessagesWebFingerprint = Fingerprint(
    definingClass = "Li47;",
    name = "N1",
    returnType = "Lf47;",
    parameters = listOf("J"),
)


// Telegram Android 13.4.0 (build 73711) content-restriction gates.
val Telegram1340GetRestrictionReasonNormalFingerprint = Fingerprint(
    definingClass = "Le47;", name = "E1", returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1340GetRestrictionReasonWebFingerprint = Fingerprint(
    definingClass = "Li47;", name = "E1", returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1340IsSensitiveNormalFingerprint = Fingerprint(
    definingClass = "Le47;", name = "H2", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1340IsSensitiveWebFingerprint = Fingerprint(
    definingClass = "Li47;", name = "I2", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1340ShowSensitiveContentNormalFingerprint = Fingerprint(
    definingClass = "Le47;", name = "g5", returnType = "Z",
)
val Telegram1340ShowSensitiveContentWebFingerprint = Fingerprint(
    definingClass = "Li47;", name = "h5", returnType = "Z",
)
val Telegram1340MessageObjectIsSensitiveNormalFingerprint = Fingerprint(
    definingClass = "Lbw6;", name = "o4", returnType = "Z",
)
val Telegram1340MessageObjectIsSensitiveWebFingerprint = Fingerprint(
    definingClass = "Ldw6;", name = "o4", returnType = "Z",
)


val Telegram1340PremiumUserNormalFingerprint = Fingerprint(
    definingClass = "Le47;", name = "E2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1340PremiumUserWebFingerprint = Fingerprint(
    definingClass = "Li47;", name = "F2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1340UserConfigPremiumNormalFingerprint = Fingerprint(
    definingClass = "Lgyb;", name = "p", returnType = "Z",
)
val Telegram1340UserConfigPremiumWebFingerprint = Fingerprint(
    definingClass = "Lizb;", name = "p", returnType = "Z",
)


// Telegram 13.4.0 update cache: the R8 SharedConfig owner differs between
// Android and Web. Both fields are static TL_help_appUpdate references;
// matching only SPUT_OBJECT to these exact fields avoids touching unrelated
// request dispatch or update-related preferences.
val Telegram1340UpdateObjectStoreNormalFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Lz2a;",
            name = "f1",
            type = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;",
            opcode = Opcode.SPUT_OBJECT,
        ),
    ),
)
val Telegram1340UpdateObjectStoreWebFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Lz3a;",
            name = "f1",
            type = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;",
            opcode = Opcode.SPUT_OBJECT,
        ),
    ),
)

// Telegram 13.4.0 FileLoadOperation.updateParams equivalents. The method
// names remain r()V, but Android and Web have distinct R8 class owners.
// In both APKs o and p are byte fields (not ints).
val Telegram1340FileLoadOperationUpdateParamsNormalFingerprint = Fingerprint(
    definingClass = "Li44;",
    name = "r",
    returnType = "V",
    parameters = emptyList(),
)
val Telegram1340FileLoadOperationUpdateParamsWebFingerprint = Fingerprint(
    definingClass = "Lj44;",
    name = "r",
    returnType = "V",
    parameters = emptyList(),
)


// checked against its own local DEX class_data and complete method descriptor.

// Update dispatchers and their per-dialog delete maps.
val Telegram1341ProcessUpdateArrayAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "W3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)
val Telegram1341ProcessUpdateArrayWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "X3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)

// MESSAGE_DELETED push route: the false-flag and true-flag callbacks both remain
val Telegram1341DeleteNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lkj7;", name = "M", returnType = "V", parameters = listOf("Lpb6;", "Z"),
)
val Telegram1341DeleteNotificationWebFingerprint = Fingerprint(
    definingClass = "Loj7;", name = "M", returnType = "V", parameters = listOf("Lsb6;", "Z"),
)

// 13.4.1 Web local delete worker. It is kept separate from the update-array
// dispatcher and is only used by the Web-specific storage guard.
val Telegram1341WebMarkMessagesAsDeletedFingerprint = Fingerprint(
    definingClass = "Li97;", name = "P0", returnType = "Ljava/util/ArrayList;",
    parameters = listOf("J", "Ljava/util/ArrayList;", "Z", "Z", "I", "I"),
)

// Main message/update notification dispatchers used by Morphe's observer.
val Telegram1341MessageNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "X2", returnType = "V",
    parameters = listOf(
        "I", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;",
        "Lpb6;", "I", "Lorg/telegram/messenger/support/LongSparseIntArray;", "Lpb6;", "Lpb6;",
        "Ljava/util/ArrayList;", "Lpb6;", "Lpb6;", "Lfy3;", "Lpb6;", "Z",
        "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Lpb6;", "Lpb6;", "Lpb6;", "Ljava/util/ArrayList;",
    ),
)
val Telegram1341MessageNotificationWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "Y2", returnType = "V",
    parameters = listOf(
        "I", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;",
        "Lsb6;", "I", "Lorg/telegram/messenger/support/LongSparseIntArray;", "Lsb6;", "Lsb6;",
        "Ljava/util/ArrayList;", "Lsb6;", "Lsb6;", "Lcy3;", "Lsb6;", "Z",
        "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Lsb6;", "Lsb6;", "Lsb6;", "Ljava/util/ArrayList;",
    ),
)

// NotificationCenter profiles (Android and Web have independent owner/delegate types).
val Telegram1341NotificationCenterAndroidGetInstanceFingerprint = Fingerprint(
    definingClass = "Llh7;", name = "f", returnType = "Llh7;", parameters = listOf("I"),
)
val Telegram1341NotificationCenterAndroidAddObserverFingerprint = Fingerprint(
    definingClass = "Llh7;", name = "a", returnType = "V", parameters = listOf("Lhh7;", "I"),
)
val Telegram1341NotificationCenterAndroidDelegateFingerprint = Fingerprint(
    definingClass = "Lhh7;", name = "didReceivedNotification", returnType = "V",
    parameters = listOf("I", "I", "[Ljava/lang/Object;"),
)
val Telegram1341NotificationCenterAndroidPostFingerprint = Fingerprint(
    definingClass = "Llh7;", name = "k", returnType = "V", parameters = listOf("I", "[Ljava/lang/Object;"),
)
val Telegram1341NotificationCenterWebGetInstanceFingerprint = Fingerprint(
    definingClass = "Lqh7;", name = "f", returnType = "Lqh7;", parameters = listOf("I"),
)
val Telegram1341NotificationCenterWebAddObserverFingerprint = Fingerprint(
    definingClass = "Lqh7;", name = "a", returnType = "V", parameters = listOf("Lmh7;", "I"),
)
val Telegram1341NotificationCenterWebDelegateFingerprint = Fingerprint(
    definingClass = "Lmh7;", name = "didReceivedNotification", returnType = "V",
    parameters = listOf("I", "I", "[Ljava/lang/Object;"),
)
val Telegram1341NotificationCenterWebPostFingerprint = Fingerprint(
    definingClass = "Lqh7;", name = "k", returnType = "V", parameters = listOf("I", "[Ljava/lang/Object;"),
)
val Telegram1341ApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/a;", name = "onCreate", returnType = "V", parameters = emptyList(),
)

// MessageObject and SendMessagesHelper native methods.
val Telegram1341MessageObjectAndroidCanForwardFingerprint = Fingerprint(
    definingClass = "Lmy6;", name = "w", returnType = "Z", parameters = emptyList(),
)
val Telegram1341MessageObjectWebCanForwardFingerprint = Fingerprint(
    definingClass = "Lny6;", name = "w", returnType = "Z", parameters = emptyList(),
)
val Telegram1341AccountInstanceAndroidFactoryFingerprint = Fingerprint(
    definingClass = "Lh5;", name = "a", returnType = "Lh5;", parameters = listOf("I"),
)
val Telegram1341AccountInstanceWebFactoryFingerprint = Fingerprint(
    definingClass = "Li5;", name = "a", returnType = "Li5;", parameters = listOf("I"),
)
val Telegram1341SendHelperAndroidInstanceFingerprint = Fingerprint(
    definingClass = "Lw0a;", name = "B", returnType = "Lw0a;", parameters = listOf("I"),
)
val Telegram1341SendHelperWebInstanceFingerprint = Fingerprint(
    definingClass = "Lv1a;", name = "B", returnType = "Lv1a;", parameters = listOf("I"),
)
val Telegram1341SendHelperAndroidForwardFingerprint = Fingerprint(
    definingClass = "Lw0a;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Lmy6;", "I", "J", "J", "Lw07;"),
)
val Telegram1341SendHelperWebForwardFingerprint = Fingerprint(
    definingClass = "Lv1a;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Lny6;", "I", "J", "J", "Ly07;"),
)
val Telegram1341ForwardOptionsAndroidDefaultFingerprint = Fingerprint(
    definingClass = "Lw07;", name = "a", returnType = "Lw07;", parameters = emptyList(),
)
val Telegram1341ForwardOptionsWebDefaultFingerprint = Fingerprint(
    definingClass = "Ly07;", name = "a", returnType = "Ly07;", parameters = emptyList(),
)
val Telegram1341SendHelperAndroidCopyFingerprint = Fingerprint(
    definingClass = "Lw0a;", name = "b0", returnType = "V", parameters = listOf("Lmy6;", "J", "J", "J", "Lw07;"),
)
val Telegram1341SendHelperWebCopyFingerprint = Fingerprint(
    definingClass = "Lv1a;", name = "b0", returnType = "V", parameters = listOf("Lny6;", "J", "J", "J", "Ly07;"),
)
val Telegram1341SendHelperAndroidCopySendFingerprint = Fingerprint(
    definingClass = "Lw0a;", name = "q0", returnType = "V", parameters = listOf("Lu0a;"),
)
val Telegram1341SendHelperWebCopySendFingerprint = Fingerprint(
    definingClass = "Lv1a;", name = "q0", returnType = "V", parameters = listOf("Lt1a;"),
)
val Telegram1341SendHelperAndroidTextCopyFingerprint = Fingerprint(
    definingClass = "Lw0a;", name = "Z", returnType = "V",
    parameters = listOf("Lh5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)
val Telegram1341SendHelperWebTextCopyFingerprint = Fingerprint(
    definingClass = "Lv1a;", name = "Z", returnType = "V",
    parameters = listOf("Li5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)

// Current content, privacy and premium helpers.
val Telegram1341MessageObjectSecretMediaAndroidFingerprint = Fingerprint(
    definingClass = "Lmy6;", name = "k4", returnType = "Z", parameters = emptyList(),
)
val Telegram1341MessageObjectSecretMediaWebFingerprint = Fingerprint(
    definingClass = "Lny6;", name = "k4", returnType = "Z", parameters = emptyList(),
)
val Telegram1341MessageObjectSensitiveAndroidFingerprint = Fingerprint(
    definingClass = "Lmy6;", name = "o4", returnType = "Z", parameters = emptyList(),
)
val Telegram1341MessageObjectSensitiveWebFingerprint = Fingerprint(
    definingClass = "Lny6;", name = "o4", returnType = "Z", parameters = emptyList(),
)
val Telegram1341DocumentIsMusicAndroidFingerprint = Fingerprint(
    definingClass = "Lmy6;", name = "J3", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1341DocumentIsMusicWebFingerprint = Fingerprint(
    definingClass = "Lny6;", name = "J3", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1341SendTypingAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "P4", returnType = "Z", parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)
val Telegram1341SendTypingWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "Q4", returnType = "Z", parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)
val Telegram1341ChatNoForwardsAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "m2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1341ChatNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "m2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1341UserFullNoForwardsAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "P2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1341UserFullNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "Q2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1341GetRestrictionReasonAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "E1", returnType = "Ljava/lang/String;", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1341GetRestrictionReasonWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "E1", returnType = "Ljava/lang/String;", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1341IsSensitiveAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "H2", returnType = "Z", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1341IsSensitiveWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "I2", returnType = "Z", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1341ShowSensitiveContentAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "g5", returnType = "Z", parameters = emptyList(),
)
val Telegram1341ShowSensitiveContentWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "h5", returnType = "Z", parameters = emptyList(),
)
val Telegram1341PremiumUserAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "E2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1341PremiumUserWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "F2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1341UserConfigPremiumAndroidFingerprint = Fingerprint(
    definingClass = "Lg2c;", name = "p", returnType = "Z", parameters = emptyList(),
)
val Telegram1341UserConfigPremiumWebFingerprint = Fingerprint(
    definingClass = "Li3c;", name = "p", returnType = "Z", parameters = emptyList(),
)
val Telegram1341StoriesReadReceiptAndroidFingerprint = Fingerprint(
    definingClass = "Lvxa;", name = "X", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;", "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;", "Z"),
)
val Telegram1341StoriesReadReceiptWebFingerprint = Fingerprint(
    definingClass = "Luya;", name = "X", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;", "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;", "Z"),
)
val Telegram1341ScreenshotNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lw0a;", name = "j0", returnType = "Z", parameters = listOf("J", "Lmy6;", "Z"),
)
val Telegram1341ScreenshotNotificationWebFingerprint = Fingerprint(
    definingClass = "Lv1a;", name = "j0", returnType = "Z", parameters = listOf("J", "Lny6;", "Z"),
)

// Update-object cache static stores; the field types and write opcodes are exact.
val Telegram1341UpdateObjectStoreAndroidFingerprint = Fingerprint(
    filters = listOf(fieldAccess(definingClass = "Lt6a;", name = "f1", type = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;", opcode = Opcode.SPUT_OBJECT)),
)
val Telegram1341UpdateObjectStoreWebFingerprint = Fingerprint(
    filters = listOf(fieldAccess(definingClass = "Ls7a;", name = "f1", type = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;", opcode = Opcode.SPUT_OBJECT)),
)
val Telegram1341GetSponsoredMessagesAndroidFingerprint = Fingerprint(
    definingClass = "Lq67;", name = "N1", returnType = "Ln67;", parameters = listOf("J"),
)
val Telegram1341GetSponsoredMessagesWebFingerprint = Fingerprint(
    definingClass = "Lt67;", name = "N1", returnType = "Lq67;", parameters = listOf("J"),
)

val Telegram1341FileLoadOperationUpdateParamsAndroidFingerprint = Fingerprint(
    definingClass = "Li54;", name = "r", returnType = "V", parameters = emptyList(),
)
val Telegram1341FileLoadOperationUpdateParamsWebFingerprint = Fingerprint(
    definingClass = "Lj54;", name = "r", returnType = "V", parameters = emptyList(),
)

val Telegram1341ProfileActivityCreateViewFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
)
val Telegram1341ProfileActivityUserIdFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(
        definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "e1", type = "J", opcode = Opcode.IGET_WIDE,
    )),
)
val Telegram1341UserConfigClientIdAndroidFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Lg2c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1341UserConfigClientIdWebFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Li3c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1341DeleteMapGetAndroidFingerprint = Fingerprint(
    definingClass = "Lpb6;", name = "f", returnType = "Ljava/lang/Object;", parameters = listOf("J"),
)
val Telegram1341DeleteMapRemoveAndroidFingerprint = Fingerprint(
    definingClass = "Lpb6;", name = "l", returnType = "V", parameters = listOf("J"),
)
val Telegram1341DeleteMapGetWebFingerprint = Fingerprint(
    definingClass = "Lsb6;", name = "f", returnType = "Ljava/lang/Object;", parameters = listOf("J"),
)
val Telegram1341DeleteMapRemoveWebFingerprint = Fingerprint(
    definingClass = "Lsb6;", name = "l", returnType = "V", parameters = listOf("J"),
)
val Telegram1341PushRemoteMessageDeleteFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/PushListenerController;", name = "lambda\$processRemoteMessage\$6",
    returnType = "V", parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "J"),
)

val Telegram1341SafetyNetCheckAndroidFingerprint = Fingerprint(
    definingClass = "Lib6;", name = "t1", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/tgnet/TLRPC\$auth_SentCode;", "Landroid/os/Bundle;", "Z", "Lwl9;"),
)
val Telegram1341SafetyNetCheckWebFingerprint = Fingerprint(
    definingClass = "Llb6;", name = "q1", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/tgnet/TLRPC\$auth_SentCode;", "Landroid/os/Bundle;", "Z", "Ltm9;"),
)
val Telegram1341SecretMediaViewerCloseAndroidFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "c", returnType = "Z",
    parameters = listOf("Z", "Z"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "g0", type = "Lmy6;", opcode = Opcode.IGET_OBJECT),
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "o1", type = "Ljava/lang/Runnable;", opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Runnable;", name = "run", returnType = "V"),
    ),
)
val Telegram1341SecretMediaViewerCloseWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "c", returnType = "Z",
    parameters = listOf("Z", "Z"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "g0", type = "Lny6;", opcode = Opcode.IGET_OBJECT),
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "o1", type = "Ljava/lang/Runnable;", opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Runnable;", name = "run", returnType = "V"),
    ),
)
val Telegram1341MessageObjectAndroidOwnerFieldFingerprint = fieldAccess(
    definingClass = "Lmy6;", name = "k", type = "Lorg/telegram/tgnet/TLRPC\$Message;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1341MessageObjectAndroidTextFieldFingerprint = fieldAccess(
    definingClass = "Lmy6;", name = "v", type = "Ljava/lang/CharSequence;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1341MessageObjectWebOwnerFieldFingerprint = fieldAccess(
    definingClass = "Lny6;", name = "k", type = "Lorg/telegram/tgnet/TLRPC\$Message;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1341MessageObjectWebTextFieldFingerprint = fieldAccess(
    definingClass = "Lny6;", name = "v", type = "Ljava/lang/CharSequence;", opcode = Opcode.IGET_OBJECT,
)


// Telegram / Telegram Web 13.4.2 exact DEX profiles (builds 73941 / 73949).
// Kept separate from 13.4.1 so older targets retain their independently audited maps.
val Telegram1342ProcessUpdateArrayAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "X3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)
val Telegram1342ProcessUpdateArrayWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "X3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)
val Telegram1342DeleteMapGetAndroidFingerprint = Fingerprint(
    definingClass = "Lmc6;", name = "f", returnType = "Ljava/lang/Object;", parameters = listOf("J"),
)
val Telegram1342DeleteMapRemoveAndroidFingerprint = Fingerprint(
    definingClass = "Lmc6;", name = "l", returnType = "V", parameters = listOf("J"),
)
val Telegram1342DeleteMapGetWebFingerprint = Fingerprint(
    definingClass = "Loc6;", name = "f", returnType = "Ljava/lang/Object;", parameters = listOf("J"),
)
val Telegram1342DeleteMapRemoveWebFingerprint = Fingerprint(
    definingClass = "Loc6;", name = "l", returnType = "V", parameters = listOf("J"),
)
val Telegram1342DeleteNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lmk7;", name = "M", returnType = "V", parameters = listOf("Lmc6;", "Z"),
)
val Telegram1342DeleteNotificationWebFingerprint = Fingerprint(
    definingClass = "Lqk7;", name = "M", returnType = "V", parameters = listOf("Loc6;", "Z"),
)
val Telegram1342MessageNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "Y2", returnType = "V",
    parameters = listOf(
        "I", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;",
        "Lmc6;", "I", "Lorg/telegram/messenger/support/LongSparseIntArray;", "Lmc6;", "Lmc6;",
        "Ljava/util/ArrayList;", "Lmc6;", "Lmc6;", "Lcz3;", "Lmc6;", "Z",
        "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Lmc6;", "Lmc6;", "Lmc6;", "Ljava/util/ArrayList;",
    ),
)
val Telegram1342MessageNotificationWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "Y2", returnType = "V",
    parameters = listOf(
        "I", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;",
        "Loc6;", "I", "Lorg/telegram/messenger/support/LongSparseIntArray;", "Loc6;", "Loc6;",
        "Ljava/util/ArrayList;", "Loc6;", "Loc6;", "Lyy3;", "Loc6;", "Z",
        "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Loc6;", "Loc6;", "Loc6;", "Ljava/util/ArrayList;",
    ),
)
val Telegram1342NotificationCenterAndroidGetInstanceFingerprint = Fingerprint(
    definingClass = "Lmi7;", name = "f", returnType = "Lmi7;", parameters = listOf("I"),
)
val Telegram1342NotificationCenterAndroidAddObserverFingerprint = Fingerprint(
    definingClass = "Lmi7;", name = "a", returnType = "V", parameters = listOf("Lii7;", "I"),
)
val Telegram1342NotificationCenterAndroidDelegateFingerprint = Fingerprint(
    definingClass = "Lii7;", name = "didReceivedNotification", returnType = "V",
    parameters = listOf("I", "I", "[Ljava/lang/Object;"),
)
val Telegram1342NotificationCenterAndroidPostFingerprint = Fingerprint(
    definingClass = "Lmi7;", name = "k", returnType = "V", parameters = listOf("I", "[Ljava/lang/Object;"),
)
val Telegram1342NotificationCenterWebGetInstanceFingerprint = Fingerprint(
    definingClass = "Lri7;", name = "f", returnType = "Lri7;", parameters = listOf("I"),
)
val Telegram1342NotificationCenterWebAddObserverFingerprint = Fingerprint(
    definingClass = "Lri7;", name = "a", returnType = "V", parameters = listOf("Lni7;", "I"),
)
val Telegram1342NotificationCenterWebDelegateFingerprint = Fingerprint(
    definingClass = "Lni7;", name = "didReceivedNotification", returnType = "V",
    parameters = listOf("I", "I", "[Ljava/lang/Object;"),
)
val Telegram1342NotificationCenterWebPostFingerprint = Fingerprint(
    definingClass = "Lri7;", name = "k", returnType = "V", parameters = listOf("I", "[Ljava/lang/Object;"),
)
val Telegram1342ApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/a;", name = "onCreate", returnType = "V", parameters = emptyList(),
)
val Telegram1342MessageObjectAndroidCanForwardFingerprint = Fingerprint(
    definingClass = "Ljz6;", name = "w", returnType = "Z", parameters = emptyList(),
)
val Telegram1342MessageObjectWebCanForwardFingerprint = Fingerprint(
    definingClass = "Llz6;", name = "w", returnType = "Z", parameters = emptyList(),
)
val Telegram1342AccountInstanceAndroidFactoryFingerprint = Fingerprint(
    definingClass = "Lh5;", name = "a", returnType = "Lh5;", parameters = listOf("I"),
)
val Telegram1342AccountInstanceWebFactoryFingerprint = Fingerprint(
    definingClass = "Li5;", name = "a", returnType = "Li5;", parameters = listOf("I"),
)
val Telegram1342SendHelperAndroidInstanceFingerprint = Fingerprint(
    definingClass = "Lz1a;", name = "B", returnType = "Lz1a;", parameters = listOf("I"),
)
val Telegram1342SendHelperWebInstanceFingerprint = Fingerprint(
    definingClass = "Ly2a;", name = "B", returnType = "Ly2a;", parameters = listOf("I"),
)
val Telegram1342SendHelperAndroidForwardFingerprint = Fingerprint(
    definingClass = "Lz1a;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Ljz6;", "I", "J", "J", "Lu17;"),
)
val Telegram1342SendHelperWebForwardFingerprint = Fingerprint(
    definingClass = "Ly2a;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Llz6;", "I", "J", "J", "Lx17;"),
)
val Telegram1342ForwardOptionsAndroidDefaultFingerprint = Fingerprint(
    definingClass = "Lu17;", name = "a", returnType = "Lu17;", parameters = emptyList(),
)
val Telegram1342ForwardOptionsWebDefaultFingerprint = Fingerprint(
    definingClass = "Lx17;", name = "a", returnType = "Lx17;", parameters = emptyList(),
)
val Telegram1342SendHelperAndroidCopyFingerprint = Fingerprint(
    definingClass = "Lz1a;", name = "b0", returnType = "V", parameters = listOf("Ljz6;", "J", "J", "J", "Lu17;"),
)
val Telegram1342SendHelperWebCopyFingerprint = Fingerprint(
    definingClass = "Ly2a;", name = "b0", returnType = "V", parameters = listOf("Llz6;", "J", "J", "J", "Lx17;"),
)
val Telegram1342SendHelperAndroidCopySendFingerprint = Fingerprint(
    definingClass = "Lz1a;", name = "q0", returnType = "V", parameters = listOf("Lx1a;"),
)
val Telegram1342SendHelperWebCopySendFingerprint = Fingerprint(
    definingClass = "Ly2a;", name = "q0", returnType = "V", parameters = listOf("Lw2a;"),
)
val Telegram1342SendHelperAndroidTextCopyFingerprint = Fingerprint(
    definingClass = "Lz1a;", name = "Z", returnType = "V",
    parameters = listOf("Lh5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)
val Telegram1342SendHelperWebTextCopyFingerprint = Fingerprint(
    definingClass = "Ly2a;", name = "Z", returnType = "V",
    parameters = listOf("Li5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)
val Telegram1342MessageObjectAndroidOwnerFieldFingerprint = fieldAccess(
    definingClass = "Ljz6;", name = "k", type = "Lorg/telegram/tgnet/TLRPC\$Message;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1342MessageObjectAndroidTextFieldFingerprint = fieldAccess(
    definingClass = "Ljz6;", name = "v", type = "Ljava/lang/CharSequence;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1342MessageObjectWebOwnerFieldFingerprint = fieldAccess(
    definingClass = "Llz6;", name = "k", type = "Lorg/telegram/tgnet/TLRPC\$Message;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1342MessageObjectWebTextFieldFingerprint = fieldAccess(
    definingClass = "Llz6;", name = "v", type = "Ljava/lang/CharSequence;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1342MessageObjectSecretMediaAndroidFingerprint = Fingerprint(
    definingClass = "Ljz6;", name = "k4", returnType = "Z", parameters = emptyList(),
)
val Telegram1342MessageObjectSecretMediaWebFingerprint = Fingerprint(
    definingClass = "Llz6;", name = "k4", returnType = "Z", parameters = emptyList(),
)
val Telegram1342MessageObjectSensitiveAndroidFingerprint = Fingerprint(
    definingClass = "Ljz6;", name = "o4", returnType = "Z", parameters = emptyList(),
)
val Telegram1342MessageObjectSensitiveWebFingerprint = Fingerprint(
    definingClass = "Llz6;", name = "o4", returnType = "Z", parameters = emptyList(),
)
val Telegram1342DocumentIsMusicAndroidFingerprint = Fingerprint(
    definingClass = "Ljz6;", name = "J3", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1342DocumentIsMusicWebFingerprint = Fingerprint(
    definingClass = "Llz6;", name = "J3", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1342SecretMediaViewerCloseAndroidFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "c", returnType = "Z", parameters = listOf("Z", "Z"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "g0", type = "Ljz6;", opcode = Opcode.IGET_OBJECT),
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "o1", type = "Ljava/lang/Runnable;", opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Runnable;", name = "run", returnType = "V"),
    ),
)
val Telegram1342SecretMediaViewerCloseWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "c", returnType = "Z", parameters = listOf("Z", "Z"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "g0", type = "Llz6;", opcode = Opcode.IGET_OBJECT),
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "o1", type = "Ljava/lang/Runnable;", opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Runnable;", name = "run", returnType = "V"),
    ),
)
val Telegram1342ProfileActivityCreateViewAndroidFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Ll3c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1342ProfileActivityCreateViewWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Ln4c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1342ProfileActivityUserIdFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "e1", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1342UserConfigClientIdAndroidFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Ll3c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1342UserConfigClientIdWebFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Ln4c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)

val Telegram1342WebMarkMessagesAsDeletedFingerprint = Fingerprint(
    definingClass = "Lia7;", name = "P0", returnType = "Ljava/util/ArrayList;",
    parameters = listOf("J", "Ljava/util/ArrayList;", "Z", "Z", "I", "I"),
)

// Remaining 13.4.2 patch targets verified from the two supplied DEX sets.
val Telegram1342SendTypingAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "Q4", returnType = "Z", parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)
val Telegram1342SendTypingWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "Q4", returnType = "Z", parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)
val Telegram1342ChatNoForwardsAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "m2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1342ChatNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "m2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1342UserFullNoForwardsAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "Q2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1342UserFullNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "Q2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1342GetRestrictionReasonAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "E1", returnType = "Ljava/lang/String;", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1342GetRestrictionReasonWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "E1", returnType = "Ljava/lang/String;", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1342IsSensitiveAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "I2", returnType = "Z", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1342IsSensitiveWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "I2", returnType = "Z", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1342ShowSensitiveContentAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "h5", returnType = "Z", parameters = emptyList(),
)
val Telegram1342ShowSensitiveContentWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "h5", returnType = "Z", parameters = emptyList(),
)
val Telegram1342PremiumUserAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "F2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1342PremiumUserWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "F2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1342UserConfigPremiumAndroidFingerprint = Fingerprint(
    definingClass = "Ll3c;", name = "p", returnType = "Z", parameters = emptyList(),
)
val Telegram1342UserConfigPremiumWebFingerprint = Fingerprint(
    definingClass = "Ln4c;", name = "p", returnType = "Z", parameters = emptyList(),
)
val Telegram1342StoriesReadReceiptAndroidFingerprint = Fingerprint(
    definingClass = "Lzya;", name = "X", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;", "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;", "Z"),
)
val Telegram1342StoriesReadReceiptWebFingerprint = Fingerprint(
    definingClass = "Lyza;", name = "X", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;", "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;", "Z"),
)
val Telegram1342ScreenshotNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lz1a;", name = "j0", returnType = "Z", parameters = listOf("J", "Ljz6;", "Z"),
)
val Telegram1342ScreenshotNotificationWebFingerprint = Fingerprint(
    definingClass = "Ly2a;", name = "j0", returnType = "Z", parameters = listOf("J", "Llz6;", "Z"),
)
val Telegram1342UpdateObjectStoreAndroidFingerprint = Fingerprint(
    filters = listOf(fieldAccess(definingClass = "Ly7a;", name = "f1", type = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;", opcode = Opcode.SPUT_OBJECT)),
)
val Telegram1342UpdateObjectStoreWebFingerprint = Fingerprint(
    filters = listOf(fieldAccess(definingClass = "Ly8a;", name = "f1", type = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;", opcode = Opcode.SPUT_OBJECT)),
)
val Telegram1342GetSponsoredMessagesAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "N1", returnType = "Ll77;", parameters = listOf("J"),
)
val Telegram1342GetSponsoredMessagesWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "N1", returnType = "Lp77;", parameters = listOf("J"),
)
val Telegram1342FileLoadOperationUpdateParamsFingerprint = Fingerprint(
    definingClass = "Lf64;", name = "r", returnType = "V", parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lf64;", name = "n", type = "I", opcode = Opcode.IPUT),
        fieldAccess(definingClass = "Lf64;", name = "o", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lf64;", name = "p", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lf64;", name = "q", type = "I", opcode = Opcode.IPUT),
    ),
)

val Telegram1342SafetyNetCheckAndroidFingerprint = Fingerprint(
    definingClass = "Lfc6;", name = "u1", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/tgnet/TLRPC\$auth_SentCode;", "Landroid/os/Bundle;", "Z", "Lym9;"),
)
val Telegram1342SafetyNetCheckWebFingerprint = Fingerprint(
    definingClass = "Lhc6;", name = "r1", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/tgnet/TLRPC\$auth_SentCode;", "Landroid/os/Bundle;", "Z", "Lxn9;"),
)

val Telegram1342ShowCantOpenAlertAndroidFingerprint = Fingerprint(
    definingClass = "Lo77;", name = "g5", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/ui/ActionBar/e;"),
)
val Telegram1342ShowCantOpenAlertWebFingerprint = Fingerprint(
    definingClass = "Ls77;", name = "g5", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/ui/ActionBar/e;"),
)


// Telegram / Telegram Web 13.4.3 exact DEX profiles (builds 74031 / 74039).
// These remain separate from 13.4.2 because R8 owner classes changed again.
val Telegram1343ApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/a;", name = "onCreate", returnType = "V", parameters = emptyList(),
)
val Telegram1343NotificationCenterAndroidGetInstanceFingerprint = Fingerprint(
    definingClass = "Lxi7;", name = "f", returnType = "Lxi7;", parameters = listOf("I"),
)
val Telegram1343NotificationCenterAndroidAddObserverFingerprint = Fingerprint(
    definingClass = "Lxi7;", name = "a", returnType = "V", parameters = listOf("Lti7;", "I"),
)
val Telegram1343NotificationCenterAndroidDelegateFingerprint = Fingerprint(
    definingClass = "Lti7;", name = "didReceivedNotification", returnType = "V",
    parameters = listOf("I", "I", "[Ljava/lang/Object;"),
)
val Telegram1343NotificationCenterAndroidPostFingerprint = Fingerprint(
    definingClass = "Lxi7;", name = "k", returnType = "V", parameters = listOf("I", "[Ljava/lang/Object;"),
)
val Telegram1343NotificationCenterWebGetInstanceFingerprint = Fingerprint(
    definingClass = "Lfj7;", name = "f", returnType = "Lfj7;", parameters = listOf("I"),
)
val Telegram1343NotificationCenterWebAddObserverFingerprint = Fingerprint(
    definingClass = "Lfj7;", name = "a", returnType = "V", parameters = listOf("Lbj7;", "I"),
)
val Telegram1343NotificationCenterWebDelegateFingerprint = Fingerprint(
    definingClass = "Lbj7;", name = "didReceivedNotification", returnType = "V",
    parameters = listOf("I", "I", "[Ljava/lang/Object;"),
)
val Telegram1343NotificationCenterWebPostFingerprint = Fingerprint(
    definingClass = "Lfj7;", name = "k", returnType = "V", parameters = listOf("I", "[Ljava/lang/Object;"),
)
val Telegram1343MessageNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "Y2", returnType = "V",
    parameters = listOf("I", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Lbd6;", "I", "Lorg/telegram/messenger/support/LongSparseIntArray;", "Lbd6;", "Lbd6;", "Ljava/util/ArrayList;", "Lbd6;", "Lbd6;", "Lrz3;", "Lbd6;", "Z", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Lbd6;", "Lbd6;", "Lbd6;", "Ljava/util/ArrayList;"),
)
val Telegram1343MessageNotificationWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "Y2", returnType = "V",
    parameters = listOf("I", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Lgd6;", "I", "Lorg/telegram/messenger/support/LongSparseIntArray;", "Lgd6;", "Lgd6;", "Ljava/util/ArrayList;", "Lgd6;", "Lgd6;", "Lpz3;", "Lgd6;", "Z", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Lgd6;", "Lgd6;", "Lgd6;", "Ljava/util/ArrayList;"),
)
val Telegram1343MessageObjectAndroidCanForwardFingerprint = Fingerprint(
    definingClass = "Lyz6;", name = "w", returnType = "Z", parameters = emptyList(),
)
val Telegram1343MessageObjectWebCanForwardFingerprint = Fingerprint(
    definingClass = "Ld07;", name = "w", returnType = "Z", parameters = emptyList(),
)
val Telegram1343MessageObjectAndroidOwnerFieldFingerprint = fieldAccess(
    definingClass = "Lyz6;", name = "k", type = "Lorg/telegram/tgnet/TLRPC\$Message;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1343MessageObjectAndroidTextFieldFingerprint = fieldAccess(
    definingClass = "Lyz6;", name = "v", type = "Ljava/lang/CharSequence;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1343MessageObjectWebOwnerFieldFingerprint = fieldAccess(
    definingClass = "Ld07;", name = "k", type = "Lorg/telegram/tgnet/TLRPC\$Message;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1343MessageObjectWebTextFieldFingerprint = fieldAccess(
    definingClass = "Ld07;", name = "v", type = "Ljava/lang/CharSequence;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1343AccountInstanceAndroidFactoryFingerprint = Fingerprint(
    definingClass = "Lh5;", name = "a", returnType = "Lh5;", parameters = listOf("I"),
)
val Telegram1343AccountInstanceWebFactoryFingerprint = Fingerprint(
    definingClass = "Li5;", name = "a", returnType = "Li5;", parameters = listOf("I"),
)
val Telegram1343SendHelperAndroidInstanceFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "B", returnType = "Lj2a;", parameters = listOf("I"),
)
val Telegram1343SendHelperWebInstanceFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "B", returnType = "Lj3a;", parameters = listOf("I"),
)
val Telegram1343SendHelperAndroidForwardFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Lyz6;", "I", "J", "J", "Lj27;"),
)
val Telegram1343SendHelperWebForwardFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Ld07;", "I", "J", "J", "Lp27;"),
)
val Telegram1343ForwardOptionsAndroidDefaultFingerprint = Fingerprint(
    definingClass = "Lj27;", name = "a", returnType = "Lj27;", parameters = emptyList(),
)
val Telegram1343ForwardOptionsWebDefaultFingerprint = Fingerprint(
    definingClass = "Lp27;", name = "a", returnType = "Lp27;", parameters = emptyList(),
)
val Telegram1343SendHelperAndroidCopyFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "b0", returnType = "V", parameters = listOf("Lyz6;", "J", "J", "J", "Lj27;"),
)
val Telegram1343SendHelperWebCopyFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "b0", returnType = "V", parameters = listOf("Ld07;", "J", "J", "J", "Lp27;"),
)
val Telegram1343SendHelperAndroidCopySendFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "q0", returnType = "V", parameters = listOf("Lh2a;"),
)
val Telegram1343SendHelperWebCopySendFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "q0", returnType = "V", parameters = listOf("Lh3a;"),
)
val Telegram1343SendHelperAndroidTextCopyFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "Z", returnType = "V",
    parameters = listOf("Lh5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)
val Telegram1343SendHelperWebTextCopyFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "Z", returnType = "V",
    parameters = listOf("Li5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)
val Telegram1343ProfileActivityCreateViewAndroidFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Lb4c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1343ProfileActivityCreateViewWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Le5c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1343ProfileActivityUserIdFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "e1", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1343UserConfigClientIdAndroidFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Lb4c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1343UserConfigClientIdWebFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView", returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Le5c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1343MessageObjectSecretMediaAndroidFingerprint = Fingerprint(
    definingClass = "Lyz6;", name = "k4", returnType = "Z", parameters = emptyList(),
)
val Telegram1343MessageObjectSecretMediaWebFingerprint = Fingerprint(
    definingClass = "Ld07;", name = "k4", returnType = "Z", parameters = emptyList(),
)
val Telegram1343SecretMediaViewerCloseAndroidFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "c", returnType = "Z", parameters = listOf("Z", "Z"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "g0", type = "Lyz6;", opcode = Opcode.IGET_OBJECT),
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "o1", type = "Ljava/lang/Runnable;", opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Runnable;", name = "run", returnType = "V"),
    ),
)
val Telegram1343SecretMediaViewerCloseWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "c", returnType = "Z", parameters = listOf("Z", "Z"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "g0", type = "Ld07;", opcode = Opcode.IGET_OBJECT),
        fieldAccess(definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "o1", type = "Ljava/lang/Runnable;", opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Runnable;", name = "run", returnType = "V"),
    ),
)
val Telegram1343DocumentIsMusicAndroidFingerprint = Fingerprint(
    definingClass = "Lyz6;", name = "J3", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1343DocumentIsMusicWebFingerprint = Fingerprint(
    definingClass = "Ld07;", name = "J3", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1343ScreenshotNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "j0", returnType = "Z", parameters = listOf("J", "Lyz6;", "Z"),
)
val Telegram1343ScreenshotNotificationWebFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "j0", returnType = "Z", parameters = listOf("J", "Ld07;", "Z"),
)
val Telegram1343ProcessUpdateArrayAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "X3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)
val Telegram1343ProcessUpdateArrayWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "X3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)
val Telegram1343DeleteMapGetAndroidFingerprint = Fingerprint(
    definingClass = "Lbd6;", name = "f", returnType = "Ljava/lang/Object;", parameters = listOf("J"),
)
val Telegram1343DeleteMapRemoveAndroidFingerprint = Fingerprint(
    definingClass = "Lbd6;", name = "l", returnType = "V", parameters = listOf("J"),
)
val Telegram1343DeleteMapGetWebFingerprint = Fingerprint(
    definingClass = "Lgd6;", name = "f", returnType = "Ljava/lang/Object;", parameters = listOf("J"),
)
val Telegram1343DeleteMapRemoveWebFingerprint = Fingerprint(
    definingClass = "Lgd6;", name = "l", returnType = "V", parameters = listOf("J"),
)
val Telegram1343DeleteNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lxk7;", name = "M", returnType = "V", parameters = listOf("Lbd6;", "Z"),
)
val Telegram1343DeleteNotificationWebFingerprint = Fingerprint(
    definingClass = "Lel7;", name = "M", returnType = "V", parameters = listOf("Lgd6;", "Z"),
)
val Telegram1343WebMarkMessagesAsDeletedFingerprint = Fingerprint(
    definingClass = "Lab7;", name = "P0", returnType = "Ljava/util/ArrayList;",
    parameters = listOf("J", "Ljava/util/ArrayList;", "Z", "Z", "I", "I"),
)
val Telegram1343FileLoadOperationUpdateParamsAndroidFingerprint = Fingerprint(
    definingClass = "Lv64;", name = "r", returnType = "V", parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lv64;", name = "n", type = "I", opcode = Opcode.IPUT),
        fieldAccess(definingClass = "Lv64;", name = "o", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lv64;", name = "p", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lv64;", name = "q", type = "I", opcode = Opcode.IPUT),
    ),
)
val Telegram1343FileLoadOperationUpdateParamsWebFingerprint = Fingerprint(
    definingClass = "Lw64;", name = "r", returnType = "V", parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lw64;", name = "n", type = "I", opcode = Opcode.IPUT),
        fieldAccess(definingClass = "Lw64;", name = "o", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lw64;", name = "p", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lw64;", name = "q", type = "I", opcode = Opcode.IPUT),
    ),
)
val Telegram1343UpdateObjectStoreAndroidFingerprint = Fingerprint(
    filters = listOf(fieldAccess(definingClass = "Lj8a;", name = "e1", type = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;", opcode = Opcode.SPUT_OBJECT)),
)
val Telegram1343UpdateObjectStoreWebFingerprint = Fingerprint(
    filters = listOf(fieldAccess(definingClass = "Lk9a;", name = "e1", type = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;", opcode = Opcode.SPUT_OBJECT)),
)

// Telegram 13.4.3 build 74031 / Web 74039: controller hooks re-mapped by R8.
// Keep these distinct from the 13.4.2 fingerprints above; the method semantics
// were checked against both supplied 13.4.3 DEX files.
val Telegram1343GetRestrictionReasonAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "E1", returnType = "Ljava/lang/String;", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1343GetRestrictionReasonWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "E1", returnType = "Ljava/lang/String;", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1343IsSensitiveAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "I2", returnType = "Z", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1343IsSensitiveWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "I2", returnType = "Z", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1343ShowSensitiveContentAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "h5", returnType = "Z", parameters = emptyList(),
)
val Telegram1343ShowSensitiveContentWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "h5", returnType = "Z", parameters = emptyList(),
)
val Telegram1343MessageObjectSensitiveAndroidFingerprint = Fingerprint(
    definingClass = "Lyz6;", name = "o4", returnType = "Z", parameters = emptyList(),
)
val Telegram1343MessageObjectSensitiveWebFingerprint = Fingerprint(
    definingClass = "Ld07;", name = "o4", returnType = "Z", parameters = emptyList(),
)
val Telegram1343ShowCantOpenAlertAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "g5", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/ui/ActionBar/e;"),
)
val Telegram1343ShowCantOpenAlertWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "g5", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/ui/ActionBar/e;"),
)
val Telegram1343ChatNoForwardsAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "m2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1343ChatNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "m2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1343UserFullNoForwardsAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "Q2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1343UserFullNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "Q2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1343SendTypingAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "Q4", returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)
val Telegram1343SendTypingWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "Q4", returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)
val Telegram1343PremiumUserAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "F2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1343PremiumUserWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "F2", returnType = "Z", parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1343UserConfigPremiumAndroidFingerprint = Fingerprint(
    definingClass = "Lb4c;", name = "p", returnType = "Z", parameters = emptyList(),
)
val Telegram1343UserConfigPremiumWebFingerprint = Fingerprint(
    definingClass = "Le5c;", name = "p", returnType = "Z", parameters = emptyList(),
)
val Telegram1343GetSponsoredMessagesAndroidFingerprint = Fingerprint(
    definingClass = "Ld87;", name = "N1", returnType = "La87;", parameters = listOf("J"),
)
val Telegram1343GetSponsoredMessagesWebFingerprint = Fingerprint(
    definingClass = "Lk87;", name = "N1", returnType = "Lh87;", parameters = listOf("J"),
)


// Telegram 13.4.3 Settings-list row models, verified against both clean APK DEX files.
val Telegram1343SettingsRowsAndroidFingerprint = Fingerprint(
    definingClass = "Lkn8;", name = "H", returnType = "[Ljn8;",
    parameters = listOf("Lorg/telegram/ui/ActionBar/e;"),
)
val Telegram1343SettingsAdapterRebuildAndroidFingerprint = Fingerprint(
    definingClass = "Lkn8;", name = "J", returnType = "V", parameters = emptyList(),
)
val Telegram1343SettingsRowsWebFingerprint = Fingerprint(
    definingClass = "Lj6a;", name = "a0", returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1343SettingsRowClickWebFingerprint = Fingerprint(
    definingClass = "Lj6a;", name = "i0", returnType = "V",
    parameters = listOf("Lg2c;"),
)
val Telegram1343SettingsRowBindWebFingerprint = Fingerprint(
    definingClass = "Lf6a;", name = "b", returnType = "V",
    parameters = listOf("Landroid/view/View;", "Lg2c;", "Z", "Lp3c;", "Lu3c;"),
)


val Telegram1343SettingsRowConstructorAndroidFingerprint = Fingerprint(
    definingClass = "Ljn8;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;", "Ljava/lang/String;", "I", "Ljava/lang/Runnable;"),
)

val Telegram1343SettingsRowFactoryWebFingerprint = Fingerprint(
    definingClass = "Lf6a;",
    name = "i",
    returnType = "Lg2c;",
    parameters = listOf(
        "I", "I", "I", "I",
        "Ljava/lang/CharSequence;",
        "Ljava/lang/CharSequence;",
        "Ljava/lang/CharSequence;",
    ),
)

// Telegram Android 13.4.4 native Settings row binder. The image is set before
// Lh5a.updateColors(), which can reapply Telegram's accent tint.
val Telegram1344SettingsRowBindAndroidFingerprint = Fingerprint(
    definingClass = "Lg5a;", name = "b", returnType = "V",
    parameters = listOf("Landroid/view/View;", "Lh1c;", "Z", "Lq2c;", "Lv2c;"),
)

// Telegram Web 13.4.4 Settings row binder. Its updateColors() call reapplies
// the native blue tint after setImageResource(), so Morphe's drawable must be
// reapplied after that exact call. Verified in Web build 74079.
val Telegram1344SettingsRowBindWebFingerprint = Fingerprint(
    definingClass = "Lf6a;", name = "b", returnType = "V",
    parameters = listOf("Landroid/view/View;", "Lg2c;", "Z", "Lp3c;", "Lu3c;"),
)

// Telegram / Telegram Web 13.4.4 exact send-helper DEX profiles
// Builds 74071 / 74079. These descriptors were read from the supplied APK
// method tables; they are separate from 13.4.3 so legacy maps remain intact.
val Telegram1344ApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/a;", name = "onCreate", returnType = "V", parameters = emptyList(),
)
val Telegram1344MessageObjectAndroidCanForwardFingerprint = Fingerprint(
    definingClass = "Lzz6;", name = "p5", returnType = "Z", parameters = emptyList(),
)
val Telegram1344MessageObjectWebCanForwardFingerprint = Fingerprint(
    definingClass = "Le07;", name = "p5", returnType = "Z", parameters = emptyList(),
)
val Telegram1344MessageObjectAndroidSecretMediaFingerprint = Fingerprint(
    definingClass = "Lzz6;", name = "l4", returnType = "Z", parameters = emptyList(),
)
val Telegram1344MessageObjectWebSecretMediaFingerprint = Fingerprint(
    definingClass = "Le07;", name = "l4", returnType = "Z", parameters = emptyList(),
)
val Telegram1344DocumentIsMusicAndroidFingerprint = Fingerprint(
    definingClass = "Lzz6;", name = "K3", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1344DocumentIsMusicWebFingerprint = Fingerprint(
    definingClass = "Le07;", name = "K3", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Document;"),
)
val Telegram1344AccountInstanceAndroidFactoryFingerprint = Fingerprint(
    definingClass = "Lh5;", name = "a", returnType = "Lh5;", parameters = listOf("I"),
)
val Telegram1344AccountInstanceWebFactoryFingerprint = Fingerprint(
    definingClass = "Li5;", name = "a", returnType = "Li5;", parameters = listOf("I"),
)
val Telegram1344SendHelperAndroidInstanceFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "B", returnType = "Lj2a;", parameters = listOf("I"),
)
val Telegram1344SendHelperWebInstanceFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "B", returnType = "Lj3a;", parameters = listOf("I"),
)
val Telegram1344SendHelperAndroidForwardFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Lzz6;", "I", "J", "J", "Lk27;"),
)
val Telegram1344SendHelperWebForwardFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "p0", returnType = "I",
    parameters = listOf("Ljava/util/ArrayList;", "J", "Z", "Z", "Z", "I", "I", "Le07;", "I", "J", "J", "Lq27;"),
)
val Telegram1344ForwardOptionsAndroidDefaultFingerprint = Fingerprint(
    definingClass = "Lk27;", name = "a", returnType = "Lk27;", parameters = emptyList(),
)
val Telegram1344ForwardOptionsWebDefaultFingerprint = Fingerprint(
    definingClass = "Lq27;", name = "a", returnType = "Lq27;", parameters = emptyList(),
)
val Telegram1344SendHelperAndroidCopyFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "b0", returnType = "V",
    parameters = listOf("Lzz6;", "J", "J", "J", "Lk27;"),
)
val Telegram1344SendHelperWebCopyFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "b0", returnType = "V",
    parameters = listOf("Le07;", "J", "J", "J", "Lq27;"),
)
val Telegram1344SendHelperAndroidCopySendFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "q0", returnType = "V", parameters = listOf("Lh2a;"),
)
val Telegram1344SendHelperWebCopySendFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "q0", returnType = "V", parameters = listOf("Lh3a;"),
)
val Telegram1344SendHelperAndroidTextCopyFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "Z", returnType = "V",
    parameters = listOf("Lh5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)
val Telegram1344SendHelperWebTextCopyFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "Z", returnType = "V",
    parameters = listOf("Li5;", "Ljava/lang/CharSequence;", "J", "J", "Z", "I", "I"),
)
val Telegram1344ScreenshotNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lj2a;", name = "j0", returnType = "Z", parameters = listOf("J", "Lzz6;", "Z"),
)
val Telegram1344ScreenshotNotificationWebFingerprint = Fingerprint(
    definingClass = "Lj3a;", name = "j0", returnType = "Z", parameters = listOf("J", "Le07;", "Z"),
)

// Telegram / Telegram Web 13.4.4 (Normal build 74071 / Web build 74079).
// Verified against the supplied 13.4.4 DEX: update-array delete-ID aggregation,
// delete-map storage, notification dispatch, push handler and Web storage guard.
val Telegram1344ProcessUpdateArrayAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "X3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)
val Telegram1344ProcessUpdateArrayWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "Y3", returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z", "I"),
)
val Telegram1344DeleteMapGetAndroidFingerprint = Fingerprint(
    definingClass = "Lcd6;", name = "f", returnType = "Ljava/lang/Object;", parameters = listOf("J"),
)
val Telegram1344DeleteMapRemoveAndroidFingerprint = Fingerprint(
    definingClass = "Lcd6;", name = "l", returnType = "V", parameters = listOf("J"),
)
val Telegram1344DeleteMapGetWebFingerprint = Fingerprint(
    definingClass = "Lhd6;", name = "f", returnType = "Ljava/lang/Object;", parameters = listOf("J"),
)
val Telegram1344DeleteMapRemoveWebFingerprint = Fingerprint(
    definingClass = "Lhd6;", name = "l", returnType = "V", parameters = listOf("J"),
)
val Telegram1344DeleteNotificationAndroidFingerprint = Fingerprint(
    definingClass = "Lxk7;", name = "M", returnType = "V", parameters = listOf("Lcd6;", "Z"),
)
val Telegram1344DeleteNotificationWebFingerprint = Fingerprint(
    definingClass = "Lel7;", name = "M", returnType = "V", parameters = listOf("Lhd6;", "Z"),
)
val Telegram1344WebMarkMessagesAsDeletedFingerprint = Fingerprint(
    definingClass = "Lab7;", name = "Q0", returnType = "Ljava/util/ArrayList;",
    parameters = listOf("J", "Ljava/util/ArrayList;", "Z", "Z", "I", "I"),
)
val Telegram1344PushRemoteMessageDeleteFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/PushListenerController;",
    name = "lambda\$processRemoteMessage\$6", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "J"),
)

// 13.4.4 SecretChatHelper.processPendingEncMessages()V, Android 74071 and Web 74079.
// Obfuscated owners and pending-list field audited in SysAdminDoc/HushTelegram commit
// ba3635e3194e0e6a794a704884de76b1d05adaf7. The first instruction is validated again
// by the patch before inserting the hook; the fingerprint alone is not treated as proof.
val Telegram1344SecretChatDeleteQueueAndroidFingerprint = Fingerprint(
    definingClass = "Lns9;", name = "m", returnType = "V", parameters = emptyList(),
    filters = listOf(fieldAccess(
        definingClass = "Lns9;", name = "h", type = "Ljava/util/ArrayList;", opcode = Opcode.IGET_OBJECT,
    )),
    custom = { method, _ ->
        val first = method.implementation?.instructions?.firstOrNull()
        val field = (first as? ReferenceInstruction)?.reference as? FieldReference
        first?.opcode == Opcode.IGET_OBJECT && field?.definingClass == "Lns9;" &&
            field.name == "h" && field.type == "Ljava/util/ArrayList;"
    },
)
val Telegram1344SecretChatDeleteQueueWebFingerprint = Fingerprint(
    definingClass = "Lnt9;", name = "m", returnType = "V", parameters = emptyList(),
    filters = listOf(fieldAccess(
        definingClass = "Lnt9;", name = "h", type = "Ljava/util/ArrayList;", opcode = Opcode.IGET_OBJECT,
    )),
    custom = { method, _ ->
        val first = method.implementation?.instructions?.firstOrNull()
        val field = (first as? ReferenceInstruction)?.reference as? FieldReference
        first?.opcode == Opcode.IGET_OBJECT && field?.definingClass == "Lnt9;" &&
            field.name == "h" && field.type == "Ljava/util/ArrayList;"
    },
)

// Telegram / Telegram Web 13.4.4 channel/content restriction predicates.
// Owners and descriptors verified against Normal build 74071 and Web build 74079.
val Telegram1344GetRestrictionReasonAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "E1", returnType = "Ljava/lang/String;", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1344GetRestrictionReasonWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "E1", returnType = "Ljava/lang/String;", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1344IsSensitiveAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "H2", returnType = "Z", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1344IsSensitiveWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "I2", returnType = "Z", parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1344ShowSensitiveContentAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "h5", returnType = "Z", parameters = emptyList(),
)
val Telegram1344ShowSensitiveContentWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "i5", returnType = "Z", parameters = emptyList(),
)
val Telegram1344MessageObjectSensitiveAndroidFingerprint = Fingerprint(
    definingClass = "Lzz6;", name = "p4", returnType = "Z", parameters = emptyList(),
)
val Telegram1344MessageObjectSensitiveWebFingerprint = Fingerprint(
    definingClass = "Le07;", name = "p4", returnType = "Z", parameters = emptyList(),
)
val Telegram1344ShowCantOpenAlertAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "g5", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/ui/ActionBar/e;"),
)
val Telegram1344ShowCantOpenAlertWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "h5", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/ui/ActionBar/e;"),
)

// Telegram / Telegram Web 13.4.4 no-forwards predicates.
val Telegram1344ChatNoForwardsAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "m2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1344ChatNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "m2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
)
val Telegram1344UserFullNoForwardsAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "P2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)
val Telegram1344UserFullNoForwardsWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "Q2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
)

// Telegram / Telegram Web 13.4.4 sendTyping dispatchers.
val Telegram1344SendTypingAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "Q4", returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)
val Telegram1344SendTypingWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "R4", returnType = "Z",
    parameters = listOf("I", "I", "J", "J", "Ljava/lang/String;"),
)

// Telegram / Telegram Web 13.4.4 sponsored-message cache loaders.
val Telegram1344GetSponsoredMessagesAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "N1", returnType = "Lb87;", parameters = listOf("J"),
)
val Telegram1344GetSponsoredMessagesWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "N1", returnType = "Li87;", parameters = listOf("J"),
)

// Telegram / Telegram Web 13.4.4 premium predicates and UserConfig state.
val Telegram1344PremiumUserAndroidFingerprint = Fingerprint(
    definingClass = "Le87;", name = "E2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1344PremiumUserWebFingerprint = Fingerprint(
    definingClass = "Ll87;", name = "F2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
val Telegram1344UserConfigPremiumAndroidFingerprint = Fingerprint(
    definingClass = "La4c;", name = "p", returnType = "Z", parameters = emptyList(),
)
val Telegram1344UserConfigPremiumWebFingerprint = Fingerprint(
    definingClass = "Le5c;", name = "p", returnType = "Z", parameters = emptyList(),
)

// Telegram / Telegram Web 13.4.4 Stories read-receipt dispatchers.
// Both methods construct TL_stories_readStories and call ConnectionsManager.sendRequest.
val Telegram1344StoriesReadReceiptAndroidFingerprint = Fingerprint(
    definingClass = "Lnza;", name = "X", returnType = "Z",
    parameters = listOf(
        "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
        "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
        "Z",
    ),
)
val Telegram1344StoriesReadReceiptWebFingerprint = Fingerprint(
    definingClass = "Ln0b;", name = "X", returnType = "Z",
    parameters = listOf(
        "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
        "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;",
        "Z",
    ),
)

// Telegram / Telegram Web 13.4.4 SecretMediaViewer close handlers.
// The close callback remains c(ZZ)Z; DEX inspection verified active g0 and callback o1 fields.
val Telegram1344SecretMediaViewerCloseAndroidFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "c",
    returnType = "Z", parameters = listOf("Z", "Z"),
)
val Telegram1344SecretMediaViewerCloseWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/SecretMediaViewer;", name = "c",
    returnType = "Z", parameters = listOf("Z", "Z"),
)

// Telegram / Telegram Web 13.4.4 Morphe Settings entry and runtime selectors.
// The Android profile uses UserConfig La4c; the Web profile uses Le5c.
// Normal Settings rows are produced by Lln8.I(ActionBar)[Lkn8;; Web rows by Lj6a.a0(ArrayList).
val Telegram1344ProfileActivityCreateViewAndroidFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView",
    returnType = "Landroid/view/View;", parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "La4c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1344ProfileActivityCreateViewWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView",
    returnType = "Landroid/view/View;", parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Le5c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1344ProfileActivityUserIdFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView",
    returnType = "Landroid/view/View;", parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "e1", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1344UserConfigClientIdAndroidFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView",
    returnType = "Landroid/view/View;", parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "La4c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
val Telegram1344UserConfigClientIdWebFieldFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/ProfileActivity;", name = "createView",
    returnType = "Landroid/view/View;", parameters = listOf("Landroid/content/Context;"),
    filters = listOf(fieldAccess(definingClass = "Le5c;", name = "n", type = "J", opcode = Opcode.IGET_WIDE)),
)
// Native main Settings-page row builder and click dispatcher (13.4.4).
// These are distinct from Lln8/Lun8's settings-search row catalogue.
val Telegram1344NativeSettingsBuilderAndroidFingerprint = Fingerprint(
    definingClass = "Lk5a;", name = "b0", returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1344NativeSettingsClickAndroidFingerprint = Fingerprint(
    definingClass = "Lk5a;", name = "i0", returnType = "V",
    parameters = listOf("Lh1c;"),
)
val Telegram1344NativeSettingsBuilderWebFingerprint = Fingerprint(
    definingClass = "Lj6a;", name = "a0", returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
)
val Telegram1344NativeSettingsClickWebFingerprint = Fingerprint(
    definingClass = "Lj6a;", name = "i0", returnType = "V",
    parameters = listOf("Lg2c;"),
)

val Telegram1344MessageObjectAndroidOwnerFieldFingerprint = fieldAccess(
    definingClass = "Lzz6;", name = "k", type = "Lorg/telegram/tgnet/TLRPC\$Message;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1344MessageObjectAndroidTextFieldFingerprint = fieldAccess(
    definingClass = "Lzz6;", name = "v", type = "Ljava/lang/CharSequence;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1344MessageObjectWebOwnerFieldFingerprint = fieldAccess(
    definingClass = "Le07;", name = "k", type = "Lorg/telegram/tgnet/TLRPC\$Message;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1344MessageObjectWebTextFieldFingerprint = fieldAccess(
    definingClass = "Le07;", name = "v", type = "Ljava/lang/CharSequence;", opcode = Opcode.IGET_OBJECT,
)
val Telegram1344ShowAppUpdateWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/ui/LaunchActivity;", name = "L0", returnType = "V",
    parameters = listOf("I", "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;", "Z"),
)

// Telegram Android 13.4.4 (74071) persists the update object in Lj8a.e1.
// This exact DEX field write is retained separately from the 13.4.3 profile.
val Telegram1344UpdateObjectStoreAndroidFingerprint = Fingerprint(
    filters = listOf(fieldAccess(
        definingClass = "Lj8a;", name = "e1",
        type = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;",
        opcode = Opcode.SPUT_OBJECT,
    )),
)

// Telegram Web 13.4.4 update banner and progress views.
val Telegram1344UpdateAppUpdateViewsWebFingerprint = Fingerprint(
    definingClass = "Lp4c;", name = "updateAppUpdateViews", returnType = "V",
    parameters = listOf("I", "Z"),
)
val Telegram1344UpdateFileProgressWebFingerprint = Fingerprint(
    definingClass = "Lp4c;", name = "updateFileProgress", returnType = "V",
    parameters = listOf("[Ljava/lang/Object;"),
)

// Telegram / Telegram Web 13.4.4 integrity callback and certificate constructor.
val Telegram1344SafetyNetCheckAndroidFingerprint = Fingerprint(
    definingClass = "Lvc6;", name = "u1", returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;", "Lorg/telegram/tgnet/TLRPC\$auth_SentCode;",
        "Landroid/os/Bundle;", "Z", "Lin9;",
    ),
)
val Telegram1344SafetyNetCheckWebFingerprint = Fingerprint(
    definingClass = "Lad6;", name = "r1", returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;", "Lorg/telegram/tgnet/TLRPC\$auth_SentCode;",
        "Landroid/os/Bundle;", "Z", "Ljo9;",
    ),
)
val Telegram1344ConnectionManagerCertificateFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/tgnet/ConnectionsManager;", name = "<init>",
    returnType = "V", parameters = listOf("I"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/Utilities;",
            name = "f", returnType = "Ljava/lang/String;",
        ),
    ),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList() ?: emptyList()
        instructions.indices.any { index ->
            val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Lorg/telegram/messenger/Utilities;" &&
                reference.name == "f" && reference.parameterTypes == listOf("[B") &&
                reference.returnType == "Ljava/lang/String;" &&
                instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
        }
    },
)

// Telegram / Telegram Web 13.4.4 initial auth.sendCode CodeSettings builders.
val Telegram1344LoginCodeSettingsAndroidFingerprint = Fingerprint(
    definingClass = "Luc6;", name = "h", returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;", name = "allow_firebase", type = "Z", opcode = Opcode.IPUT_BOOLEAN),
        fieldAccess(definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;", name = "logout_tokens", type = "Ljava/util/ArrayList;", opcode = Opcode.IPUT_OBJECT),
    ),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val firebaseWrites = instructions.count { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IPUT_BOOLEAN &&
                field?.definingClass == "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;" &&
                field.name == "allow_firebase" && field.type == "Z"
        }
        firebaseWrites == 2 && instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            field?.definingClass == "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;" &&
                field.name == "logout_tokens" && field.type == "Ljava/util/ArrayList;"
        }
    },
)
val Telegram1344LoginCodeSettingsWebFingerprint = Fingerprint(
    definingClass = "Lzc6;", name = "h", returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;", name = "allow_firebase", type = "Z", opcode = Opcode.IPUT_BOOLEAN),
        fieldAccess(definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;", name = "logout_tokens", type = "Ljava/util/ArrayList;", opcode = Opcode.IPUT_OBJECT),
    ),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val firebaseWrites = instructions.count { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IPUT_BOOLEAN &&
                field?.definingClass == "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;" &&
                field.name == "allow_firebase" && field.type == "Z"
        }
        firebaseWrites == 2 && instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            field?.definingClass == "Lorg/telegram/tgnet/TLRPC\$TL_codeSettings;" &&
                field.name == "logout_tokens" && field.type == "Ljava/util/ArrayList;"
        }
    },
)

// Telegram / Telegram Web 13.4.4 BuildVars: APP_ID is byte-sized, APP_HASH is a String.
val Telegram1344BuildVarsAndroidStaticInitializerFingerprint = Fingerprint(
    definingClass = "Lby0;", name = "<clinit>", returnType = "V", parameters = emptyList(),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val appId = instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_BYTE && field?.definingClass == "Lby0;" &&
                field.name == "d" && field.type == "B"
        }
        val appHash = instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_OBJECT && field?.definingClass == "Lby0;" &&
                field.name == "e" && field.type == "Ljava/lang/String;"
        }
        appId && appHash
    },
)
val Telegram1344BuildVarsWebStaticInitializerFingerprint = Fingerprint(
    definingClass = "Lxx0;", name = "<clinit>", returnType = "V", parameters = emptyList(),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val appId = instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_BYTE && field?.definingClass == "Lxx0;" &&
                field.name == "d" && field.type == "B"
        }
        val appHash = instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_OBJECT && field?.definingClass == "Lxx0;" &&
                field.name == "e" && field.type == "Ljava/lang/String;"
        }
        appId && appHash
    },
)

// Telegram 13.4.4 APP_ID is stored in BuildVars as a byte, but the API ID
// registered at my.telegram.org is a 32-bit integer. These fingerprints cover
// every byte-field read that feeds auth requests, Firebase/passkey login, native
// ConnectionsManager initialization, and diagnostic strings. The credentials
// patch replaces all six reads per APK with full-width constants.
val Telegram1344BuildVarsApiIdReadAndroidFingerprint = Fingerprint(
    filters = listOf(fieldAccess(
        definingClass = "Lby0;", name = "d", type = "B", opcode = Opcode.SGET_BYTE,
    )),
)
val Telegram1344BuildVarsApiIdReadWebFingerprint = Fingerprint(
    filters = listOf(fieldAccess(
        definingClass = "Lxx0;", name = "d", type = "B", opcode = Opcode.SGET_BYTE,
    )),
)

// Telegram 13.4.4 Android/Web FileLoadOperation updateParams()V.
val Telegram1344FileLoadOperationUpdateParamsAndroidFingerprint = Fingerprint(
    definingClass = "Lv64;", name = "r", returnType = "V", parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lv64;", name = "n", type = "I", opcode = Opcode.IPUT),
        fieldAccess(definingClass = "Lv64;", name = "o", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lv64;", name = "p", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lv64;", name = "q", type = "I", opcode = Opcode.IPUT),
    ),
)
val Telegram1344FileLoadOperationUpdateParamsWebFingerprint = Fingerprint(
    definingClass = "Lw64;", name = "r", returnType = "V", parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lw64;", name = "n", type = "I", opcode = Opcode.IPUT),
        fieldAccess(definingClass = "Lw64;", name = "o", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lw64;", name = "p", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lw64;", name = "q", type = "I", opcode = Opcode.IPUT),
    ),
)

