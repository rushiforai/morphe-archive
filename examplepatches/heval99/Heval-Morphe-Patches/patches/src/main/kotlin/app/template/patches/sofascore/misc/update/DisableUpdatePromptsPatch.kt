package app.template.patches.sofascore.misc.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMPONENT_ACTIVITY = "Landroidx/activity/ComponentActivity;"
private const val CONTEXT = "Landroid/content/Context;"
private const val ON_SUCCESS_LISTENER = "Lcom/google/android/gms/tasks/OnSuccessListener;"
private const val PENDING_INTENT = "Landroid/app/PendingIntent;"

private fun Method.calls(definingClass: String, name: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
        ref.definingClass == definingClass && ref.name == name
    } == true
} == true

// 26.11.30 fetches the update info through Play Core's Task wrapper (R8 `ugt`) and registers the
// success listener with e(OnSuccessListener) instead of Task.addOnSuccessListener, so the listener
// parameter type is the stable part across both shapes.
private fun Method.takesOnSuccessListener() = implementation?.instructions?.any { insn ->
    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes?.any {
        it.toString() == ON_SUCCESS_LISTENER
    } == true
} == true

// The update check: (Context, <activity result launcher>)V asking Play Core for the update info.
private fun Method.isUpdateCheck() = returnType == "V" && implementation != null &&
    parameterTypes.size == 2 && parameterTypes[0].toString() == CONTEXT &&
    takesOnSuccessListener()

// The update flow: (<AppUpdateInfo>, <launcher>)V launching Play's update screen through the
// info's PendingIntent.
private fun Method.isUpdateFlow() = returnType == "V" && implementation != null &&
    parameterTypes.size == 2 && calls(PENDING_INTENT, "getIntentSender")

// Sofascore's in-app update helper (R8-renamed, o7o in 26.10.26, n2p in 26.11.23, n1p in
// 26.11.30), built per activity with (ComponentActivity) (up to 26.11.16 also a coordinator layout
// id; 26.11.23 dropped it). The check's success listener decides between an immediate update
// (Remote Config "force_update_to_version" above the installed build, or an update older than 60
// days) and a flexible one at most once a day; MainActivity.onStart resumes an update in progress
// through the same flow method. A patched build is re-signed, so Play cannot install its update.
// With both methods returning at once there is no check and no update screen.
private fun ClassDef.isUpdateHelper() =
    methods.any { it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == COMPONENT_ACTIVITY } &&
        methods.any { it.isUpdateCheck() } &&
        methods.any { it.isUpdateFlow() }

// The Feed's "update the app" card (2026-11-22): static (Context)Z deciding whether the card shows,
// from Remote Config "feed_min_version" above the installed build and the PREF_FEED_UPDATE_* prefs
// (26.11.09: an R8-relocated class; its only caller is the Feed ViewModel's <init>, which keeps the
// answer in the feed state). nd9.invoke also holds PREF_FEED_UPDATE_ON_VERSION, but is no (Context)Z.
internal object FeedUpdateCardFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(CONTEXT),
    strings = listOf("feed_min_version", "PREF_FEED_UPDATE_ON_VERSION"),
)

@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = "Disable update prompts",
    description = "Disables the update prompts.",
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    execute {
        val helpers = mutableListOf<String>()
        classDefForEach { if (it.isUpdateHelper()) helpers += it.type }
        val helper = helpers.singleOrNull()
        if (helper == null) {
            if (helpers.isNotEmpty()) throw PatchException("Expected at most one in-app update helper, found $helpers")
        } else {
            val methods = mutableClassDefBy(helper).methods
            val check = methods.singleOrNull { it.isUpdateCheck() }
                ?: throw PatchException("$helper: expected one update check")
            val flow = methods.singleOrNull { it.isUpdateFlow() }
                ?: throw PatchException("$helper: expected one update flow")
            check.returnEarly()
            flow.returnEarly()
        }
        // The Feed's update card never shows (when the build still ships it).
        FeedUpdateCardFingerprint.matchAllOrNull().orEmpty().forEach { it.method.returnEarly(false) }
    }
}
