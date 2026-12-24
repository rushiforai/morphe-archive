package app.diegiwg.patches.original2048.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val EXTENSION_CLASS = "Lapp/diegiwg/extension/original2048/UndoManager;"
internal const val UNDO_SNAPSHOT_CLASS = "Lapp/diegiwg/extension/original2048/UndoSnapshot;"
internal const val MAIN_ACTIVITY_CLASS = "Lcom/androbaby/original2048/MainActivity;"
internal const val GAME_ENGINE_CLASS = "Lkq;"
internal const val BOARD_CLASS = "Lmb2;"
internal const val TOUCH_LISTENER_CLASS = "Lpm;"
internal const val INTERSTITIAL_AD_CLASS = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;"

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MainActivityLoadSavedGameFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_CLASS,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("undo game state"),
        methodCall(smali = "Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z"),
    ),
)

internal object NewGameFingerprint : Fingerprint(
    definingClass = GAME_ENGINE_CLASS,
    returnType = "V",
    filters = listOf(
        methodCall(smali = "$BOARD_CLASS->n()V"),
        methodCall(
            smali = "$BOARD_CLASS->c()V",
            location = InstructionLocation.MatchAfterWithin(20),
        ),
    ),
)

internal object InterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lvr;",
    returnType = "V",
    filters = listOf(
        string("ca-app-pub-6838441978875625/1096541995"),
    ),
)

internal object InterstitialShowFingerprint : Fingerprint(
    definingClass = "Lvr;",
    returnType = "Z",
    filters = listOf(
        methodCall(smali = "$INTERSTITIAL_AD_CLASS->show(Landroid/app/Activity;)V"),
    ),
)
