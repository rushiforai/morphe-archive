package app.template.patches.bing.tier

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal const val USER_RESPONSE =
    "Lcom/microsoft/copilotnative/foundation/usersettings/network/UserResponse;"
internal const val ACCOUNT_TIER =
    "Lcom/microsoft/copilotnative/foundation/usersettings/api/AccountTier;"

// Verified against Bing / Copilot 34.7.441217022 (441217022) and
// 34.7.441218006 (441218006).
internal val userSettingsSuccessMapper = Fingerprint(
    definingClass = "Lq4x;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("ad_personalization"),
        string("google_dma"),
    ),
)
