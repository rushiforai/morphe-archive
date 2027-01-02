package dev.hyzor.patches.chesscom.premium

import app.morphe.patcher.Fingerprint

/** toString() of the app's settings row (obfuscated class, original name in the string). */
internal object SettingsRowToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("SettingsMenuItem(id="),
)

/** toString() of the app's bot group model. */
internal object BotGroupToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("BotGroup(uuid="),
)

/**
 * toString() of the redesigned Home's toolbar state for a signed-in player. 4.10.33 renamed the
 * diamond flag to the paywall icon (`shouldShowPaywallIcon`); the second string is the one that
 * tells the logged-in variant from the guest one.
 */
internal object HomeToolbarStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("LoggedIn(userAvatarUrl=", ", shouldShowPaywallIcon="),
)

/**
 * SessionStore.G() in 4.10.42 (F() until 4.10.40): the account's PremiumStatus tier, read from
 * the session's premium_status field. Every tier check in the app (k() = basic, q() =
 * isAtLeastGold, and any screen that reads the tier directly) goes through this one default
 * method, which SharedPreferencesSessionStore does not override. 4.10.42 added a Flow wrapper
 * (F()) for updates; the synchronous getter moved to G(), and this fingerprint matches it by
 * return type alone.
 */
internal object SessionStoreGetPremiumStatusFingerprint : Fingerprint(
    definingClass = "Lcom/chess/net/v1/users/SessionStore;",
    parameters = listOf(),
    returnType = "Lcom/chess/entities/PremiumStatus;",
)
