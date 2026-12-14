package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val SKIP_SUGGESTIONS_LOG = "Cursor is not at first position, skipping suggestions"
internal const val FLOATING_CURSOR_KEY = "SEC_FLOATING_FEATURE_SIP_SUPPORT_CURSOR_CONTROL"
internal const val FLOATING_ONEHAND_KEY = "SEC_FLOATING_FEATURE_COMMON_CONFIG_ONEHAND_MODE_POLICY"

private const val CLIP = "Lcom/samsung/android/honeyboard/icecone/clipboard/data/entity/Clip;"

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
 * The toolbar item cap as the toolbar view model sees it (bl.c.i() in 5.9.50.48, an R8 name re-anchored
 * per release): it delegates i()I to the active uk.e preset.
 */
internal object ToolbarCapFingerprint : Fingerprint(
    definingClass = "Lbl/c;",
    name = "i",
    returnType = "I",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "i", parameters = listOf(), returnType = "I"),
    ),
)

/** The same cap as the saved-toolbar loader sees it (uk.g.i(), inherited by uk.b). */
internal object ToolbarUserSetCapFingerprint : Fingerprint(
    definingClass = "Luk/g;",
    name = "i",
    returnType = "I",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "i", parameters = listOf(), returnType = "I"),
    ),
)

/** Loads the user's saved toolbar order and clamps it with the same i() cap; the Math.min is the cross-check. */
internal object ToolbarUserSetLoaderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("loadUserSet"),
    filters = listOf(
        methodCall(name = "i", parameters = listOf(), returnType = "I"),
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

/** The key-vibration gate: qj.i.o() reads zh.j.p6 (haptic support) and the system vibration state. */
internal object KeyVibrationGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_BOOLEAN, definingClass = "Lzh/j;", name = "p6", type = "Z"),
        methodCall(definingClass = "Lem/f;", name = "Q", parameters = listOf(), returnType = "Z"),
    ),
)
