package app.template.patches.samsungkeyboard.look

import app.morphe.patcher.Fingerprint

/*
 * Anchors are names the keyboard keeps (its input method service, size-table names, a floating-feature key, a log line),
 * never the R8 names of the classes they sit in.
 */

internal const val KEYBOARD_SERVICE = "Lcom/samsung/android/honeyboard/service/HoneyBoardService;"
internal const val INSETS = "Landroid/inputmethodservice/InputMethodService\$Insets;"

/** Logged with the backspace's repeat interval (ms) each time it is read. */
internal const val BACKSPACE_INTERVAL_LOG = "getRepeatIntervalTime : "

/** One UI's speed class for the suggestion bar's animation: "low"/"medium" phones get 150 ms instead of 300 ms. */
internal const val CANDIDATE_DURATION_KEY = "SEC_FLOATING_FEATURE_SIP_CONFIG_CANDIDATE_DURATION_TYPE"

/** The keyboard service's onCreate: the window theme has to be set before InputMethodService.onCreate creates the window. */
internal object GlassServiceCreateFingerprint : Fingerprint(
    definingClass = KEYBOARD_SERVICE,
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/** Runs each time the keyboard works out its area (its window shows, resizes, changes mode). */
internal object KeyboardServiceInsetsFingerprint : Fingerprint(
    definingClass = KEYBOARD_SERVICE,
    name = "onComputeInsets",
    returnType = "V",
    parameters = listOf(INSETS),
)

/** The backspace's repeat interval getter (Slow / Normal / Fast; halved again while the key keeps repeating). */
internal object BackspaceIntervalFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf(),
    strings = listOf(BACKSPACE_INTERVAL_LOG),
)

/** The keyboard size tables' constructor: each {smallest, default, largest} table is checked by name as it is built. */
internal object SizeTablesFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("NORMAL_HEIGHT", "FLOATING_HEIGHT", "ONEHAND_HEIGHT"),
)

/** The keyboard's feature table, which reads the suggestion animation speed class once. */
internal object SuggestionSpeedFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf(CANDIDATE_DURATION_KEY),
)
