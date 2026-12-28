package me.toidicakhia.patches.gnav.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import me.toidicakhia.patches.gnav.LIFETIME_PRODUCT_ID
import me.toidicakhia.patches.gnav.referencesDescriptorSubstring

internal object EntitlementJsonParserFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Lorg/json/JSONObject;"),
    strings = listOf(
        "voiceReply",
        "phoneNavigation",
        "routePreview",
        LIFETIME_PRODUCT_ID,
        "ENTITLEMENT_STATUS_UNKNOWN",
    ),
)

internal object PremiumStoreWipeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf(
        "granted_until_epoch_millis",
        "scope",
        "phone_navigation",
        "phone_navigation_until",
        "phone_navigation_days",
        "seal",
        "trial_offered",
    ),
)

internal object PhoneNavStatusGateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Lcom/gnavigation/mobile/MainActivity;"),
    custom = { method, _ ->
        method.referencesDescriptorSubstring("->ENDED:") && method.referencesDescriptorSubstring("->PAUSED:")
    },
)

internal object VoiceReplyStoreFingerprint : Fingerprint(name = "<init>",
    parameters = listOf("Landroid/content/Context;"), strings = listOf("voice_reply_access"))

internal object VoiceNotesGateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "voice_notes_premium_required",
        "Thời gian dùng thử Ghi chú đã kết thúc. Nâng cấp Premium để tiếp tục sử dụng.",
    ),
)

internal object HuaweiVoiceTokenNeedsRefreshFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    strings = listOf("v1", "voice"),
    custom = { method, _ ->
        val params = method.parameterTypes
        params.size == 4 &&
            params[1].toString() == "Ljava/lang/String;" &&
            params[2].toString() == "J" &&
            params[3].toString() == "Z"
    },
)

internal object AccountSyncVerifyGrantFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(
        "SYNC_PREMIUM_CHECK_UNAVAILABLE",
        "Check failed.",
    ),
    custom = { method, _ ->
        val params = method.parameterTypes
        params.size == 4 && params[2].toString() == "Z"
    },
)

internal object SyncRevokeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, _ ->
        val params = method.parameterTypes
        params.size == 2 && params[1].toString() == "Z" && method.referencesDescriptorSubstring("->PREMIUM_REQUIRED:")
    },
)

internal object VoiceNotesFeatureSwitchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf(
        "notes.premium_required",
        "premium_access",
        "voice_notes_premium_required",
    ),
)

internal object WearOsCallsFeatureSwitchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf(
        "wear_os.calls_premium",
        "premium_access",
        "wear_os_calls_premium_required",
    ),
)

internal object ZeppTicketGetFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf(
        "ready",
        "premium_required",
        "signed_out",
        "pending",
    ),
)

internal object ZeppTicketNeedsRefreshFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    custom = { method, _ ->
        val params = method.parameterTypes
        if (params.size == 3 && params[1].toString() == "Ljava/lang/String;" && params[2].toString() == "J") {
            val wideLiterals = (method.implementation?.instructions ?: emptyList())
                .mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }
                .toSet()
            86400000L in wideLiterals && 2592000000L in wideLiterals
        } else {
            false
        }
    },
)

internal object MainActivityIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/gnavigation/mobile/MainActivity;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Lcom/gnavigation/mobile/MainActivity;"),
    custom = { method, _ ->
        method.referencesDescriptorSubstring("Ljava/lang/System;->currentTimeMillis()J")
    },
)

internal object MainActivityRefreshUiFingerprint : Fingerprint(
    definingClass = "Lcom/gnavigation/mobile/MainActivity;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf(
        "https://api.gnavigation.men",
        LIFETIME_PRODUCT_ID,
    ),
)

internal object MainActivityOnCreateFingerprint : Fingerprint(definingClass = "Lcom/gnavigation/mobile/MainActivity;",
    name = "onCreate", returnType = "V", parameters = listOf("Landroid/os/Bundle;"))

internal object SignOutHandlerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lcom/gnavigation/mobile/MainActivity;", "Z"),
    strings = listOf(
        "access_token",
        "https://api.gnavigation.men",
    ),
    custom = { method, _ ->
        method.referencesDescriptorSubstring("Ljava/io/File;->delete()Z")
    },
)

internal object EntitlementApplyStateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    custom = { method, _ ->
        val params = method.parameterTypes
        params.size == 3 &&
            params[0].toString() == "Lcom/gnavigation/mobile/MainActivity;" &&
            params[2].toString() == "I" &&
            method.referencesDescriptorSubstring("Ljava/lang/System;->currentTimeMillis()J")
    },
)

internal object ForcedSignOutWipeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z"),
    strings = listOf(
        "signed_out_elsewhere",
        "premium_access",
        "granted_until_epoch_millis",
        "account_status",
    ),
)
