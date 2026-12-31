package app.geniusboard.patches.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val IMS_SUPERCLASS = "Landroid/inputmethodservice/InputMethodService;"
private const val CANDIDATES_HOLDER_CLASS =
    "Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;"

object InputMethodServiceOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
    custom = { _, classDef -> classDef.superclass == IMS_SUPERCLASS }
)

object InputMethodServiceOnStartInputViewFingerprint : Fingerprint(
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
    custom = { _, classDef -> classDef.superclass == IMS_SUPERCLASS }
)

object InputMethodServiceOnUpdateSelectionFingerprint : Fingerprint(
    name = "onUpdateSelection",
    returnType = "V",
    parameters = listOf("I", "I", "I", "I", "I", "I"),
    custom = { _, classDef -> classDef.superclass == IMS_SUPERCLASS }
)

object InputMethodServiceOnFinishInputFingerprint : Fingerprint(
    name = "onFinishInput",
    returnType = "V",
    parameters = listOf(),
    custom = { _, classDef -> classDef.superclass == IMS_SUPERCLASS }
)

object InputMethodServiceOnDestroyFingerprint : Fingerprint(
    name = "onDestroy",
    returnType = "V",
    parameters = listOf(),
    custom = { _, classDef -> classDef.superclass == IMS_SUPERCLASS }
)

object SettingsActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

object ApkSignatureCheckFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("APK is signed by unrecognized certificates: "),
        opcode(Opcode.THROW)
    )
)

object CandidateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("Candidate : text = '")
    )
)

object CandidateBuilderBuildFingerprint : Fingerprint(
    parameters = emptyList(),
    filters = listOf(
        string("Image model %s is not supported")
    )
)

object AppendCandidatesInternalFingerprint : Fingerprint(
    definingClass = CANDIDATES_HOLDER_CLASS,
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Ljava/util/ArrayList;"),
    filters = listOf(
        string("appendCandidatesInternal")
    )
)

object HolderSetCandidatesFingerprint : Fingerprint(
    definingClass = CANDIDATES_HOLDER_CLASS,
    returnType = "V",
    parameters = listOf("Ljava/util/List;")
)

object HolderClearCandidatesFingerprint : Fingerprint(
    definingClass = CANDIDATES_HOLDER_CLASS,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            name = "setVisibility",
            parameters = listOf("I")
        )
    )
)

/**
 * LatinPrimeKeyboard.appendTextCandidates(List, Candidate, boolean). The keyboard forwards it to whichever candidates
 * controller this Gboard layout uses.
 */
object KeyboardAppendCandidatesFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 3 && method.parameterTypes[0] == "Ljava/util/List;" && method.parameterTypes[2] == "Z"
    }
)

/** LatinPrimeKeyboard.textCandidatesUpdated(boolean): false switches the bar to the toolbar. */
object KeyboardCandidatesUpdatedFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(
            returnType = "I",
            parameters = listOf("Z")
        )
    )
)

object CandidateSelectFingerprint : Fingerprint(
    returnType = "Z",
    custom = { _, classDef -> classDef.superclass == IMS_SUPERCLASS },
    filters = listOf(
        string("CANDIDATE_SELECT: expected text candidate")
    )
)

object PreferenceHeaderInitFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/inputmethod/preferencewidgets/PreferenceHeaderFragment;",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            returnType = "Landroidx/preference/PreferenceScreen;"
        ),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "Landroidx/preference/Preference;"
        )
    )
)

object PreferenceSetSummaryFingerprint : Fingerprint(
    definingClass = "Landroidx/preference/Preference;",
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;"),
    filters = listOf(
        string("Preference already has a SummaryProvider set.")
    )
)

object PreferenceGroupAddFingerprint : Fingerprint(
    definingClass = "Landroidx/preference/PreferenceGroup;",
    returnType = "V",
    parameters = listOf("Landroidx/preference/Preference;"),
    filters = listOf(
        string("Found duplicated key: \"")
    )
)

object PreferenceSetKeyFingerprint : Fingerprint(
    definingClass = "Landroidx/preference/Preference;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("Preference does not have a key assigned.")
    )
)

/** Builds one toolbar or panel button, which Gboard calls an access point. */
object AccessPointBuilderBuildFingerprint : Fingerprint(
    parameters = emptyList(),
    filters = listOf(
        string(" additionalContentDescription"),
        string(" a11yClickActionLabel")
    )
)

/** AccessPoint.builder() */
object AccessPointNewBuilderFingerprint : Fingerprint(
    parameters = emptyList(),
    filters = listOf(
        string("Cannot set shortcuts after calling shortcutsBuilder()")
    )
)

/** AddAccessPointNotification.notify(AccessPoint, boolean, int...) */
object AddAccessPointFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("AddAccessPointNotification.notifyInternal->NotificationCenter.notify")
    )
)

/** AccessPointOrderHelper, whose constructor loads the ids of all buttons that may be shown. */
object AccessPointOrderHelperFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string("Invalid access points count on bar %d")
    )
)
