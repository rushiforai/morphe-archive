package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val SKIP_SUGGESTIONS_LOG = "Cursor is not at first position, skipping suggestions"
internal const val FLOATING_CURSOR_KEY = "SEC_FLOATING_FEATURE_SIP_SUPPORT_CURSOR_CONTROL"
internal const val FLOATING_ONEHAND_KEY = "SEC_FLOATING_FEATURE_COMMON_CONFIG_ONEHAND_MODE_POLICY"

internal const val CUSTOM_GESTURES_LOG = "createGestureDetectInfoList by custom gesture"
internal const val DEFAULT_GESTURES_LOG = "createGestureDetectInfoList by default gesture"

internal const val CLIP = "Lcom/samsung/android/honeyboard/icecone/clipboard/data/entity/Clip;"

/*
 * Anchors are Samsung/Android names the keyboard keeps (its clipboard data classes, floating-feature keys, a log line),
 * never the R8 names of the classes they sit in.
 */

/** Trims the clipboard history: drops the oldest unpinned clip while there are more clips than the cap. */
internal object ClipEnforcerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", CLIP),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        methodCall(definingClass = CLIP, name = "getOrigin"),
        methodCall(definingClass = CLIP, name = "getUserId"),
        methodCall(definingClass = CLIP, name = "getPinned"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "get", parameters = listOf("I")),
    ),
)

/** The number of columns of the clipboard panel. */
internal object ClipboardColCountFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/honeyboard/icecone/clipboard/viewmodel/ClipboardViewModel;",
    name = "getColCount",
    returnType = "I",
    parameters = listOf(),
)

/** The class initializer that reads the phone's floating features (cursor control, one-handed mode, key vibration). */
internal object FeaturesClinitFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf(FLOATING_CURSOR_KEY, FLOATING_ONEHAND_KEY),
)

/**
 * A method of the toolbar view model's preset (it names its lateinit `currentSetting` in every delegate). The
 * preset implements the same interface as the loader's one, so its cap has the same name as the loader's.
 */
internal object ToolbarPresetFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "I", "I"),
    strings = listOf("currentSetting"),
)

/** Loads the user's saved toolbar order and clamps it with the cap its base class delegates to the active preset. */
internal object ToolbarUserSetLoaderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("loadUserSet"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Math;", name = "min", parameters = listOf("I", "I"), returnType = "I"),
    ),
)

/** Receives the inline autofill suggestions and skips them when the field already has text before the cursor. */
internal object InlineSuggestionsResponseFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/util/List;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/CharSequence;", name = "length", parameters = listOf(), returnType = "I"),
        string(SKIP_SUGGESTIONS_LOG),
    ),
)

/** Vibrates for a key and logs when it may not; its first call is the key-vibration gate. */
internal object KeyVibrationLogFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("vib is off"),
)

/** Pastes the clip of a card with formatted text: with its formatting, or only its text when the second value is 0. */
internal object FormattedClipPasteFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("clipItem"),
    filters = listOf(
        methodCall(name = "isMainInputConnection", parameters = listOf(), returnType = "Z"),
    ),
)

/** Makes the keyboard's list of multi-finger swipes, from the list of Samsung's Keys Cafe or its own two. */
internal object GestureListFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    strings = listOf(CUSTOM_GESTURES_LOG, DEFAULT_GESTURES_LOG),
)
