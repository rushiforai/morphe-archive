package app.musescore.patches.unlock

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The React Native module used to read launch arguments
 * (react-native-launch-arguments). getConstants() returns a map whose single
 * "value" entry is the Map built here, and the JS side reads it as
 * `LaunchArguments.value()`.
 *
 * The JS bundle reads `value.devSubscription` once at startup and, when it is a
 * known plan, dispatches the engineer-menu grant:
 *   devSubscription=pro -> isPro = true, currentSubscriptionProInfo filled,
 *   re-applied after every server access-rights sync.
 *
 * Injecting the key here is equivalent to launching the app with
 * `adb shell am start ... --es devSubscription pro`, without needing adb.
 */
object LaunchArgumentsIntentExtrasFingerprint : Fingerprint(
    definingClass = "Lcom/reactnativelauncharguments/LaunchArgumentsModule;",
    name = "parseIntentExtras",
    parameters = listOf(),
    returnType = "Ljava/util/Map;",
    accessFlags = listOf(AccessFlags.PRIVATE),
)
