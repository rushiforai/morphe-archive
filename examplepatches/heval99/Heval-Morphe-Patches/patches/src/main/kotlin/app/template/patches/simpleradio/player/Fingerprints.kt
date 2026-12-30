package app.template.patches.simpleradio.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val MAIN_ACTIVITY = "Lcom/streema/simpleradio/MainActivity;"
internal const val PLAYER_SERVICE = "Lcom/streema/simpleradio/service/RadioPlayerService;"
internal const val PLAYER_STATE = "Lcom/streema/simpleradio/api/SimpleRadioState;"
internal const val RADIO = "Lcom/streema/simpleradio/database/model/Radio;"

internal const val CONSENT_INFORMATION = "Lcom/google/android/ump/ConsentInformation;"
internal const val CONSENT_PLATFORM = "Lcom/google/android/ump/UserMessagingPlatform;"

/** On every return to the main screen: puts the last station into the small player (stopped), then asks for consent if due. */
internal object MainPostResumeFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onPostResume",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = MAIN_ACTIVITY, name = "loadLastPlayedRadio", parameters = listOf(), returnType = "V"),
        methodCall(parameters = listOf("Landroid/app/Activity;"), returnType = "V"),
    ),
)

internal object MainCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MainNewIntentFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
)

/** The play button: stops the station when it is the one playing, else plays it (C(Context, Radio, by the user) on 6.3.2). */
internal object TogglePlayFingerprint : Fingerprint(
    definingClass = PLAYER_SERVICE,
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", RADIO, "Z"),
    filters = listOf(string("com.streema.stop"), string("com.streema.play"), string("extra.selected.radio")),
)
