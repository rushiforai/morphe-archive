/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.premium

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
