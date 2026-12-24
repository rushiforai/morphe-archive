package semicoloncolonel.mobilestream.patches.foxnews.privacy

import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.foxnews.shared.calls
import semicoloncolonel.mobilestream.patches.foxnews.shared.loadsString
import semicoloncolonel.mobilestream.patches.foxnews.shared.readsField
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

private const val PRIVACY_STRING = "Lcom/foxnews/data/model/DnsPrivacyString;"

private const val PREFERENCES = "Landroid/content/SharedPreferences;"
private const val PREFERENCES_EDITOR = "Landroid/content/SharedPreferences\$Editor;"

// Fox News keeps a US Privacy string (IABUSPrivacy_String) that its ad and
// measurement SDKs read. Until the user makes a choice in the Ketch consent
// screen, the app stores DEFAULT ("1---", no choice made). Two places seed that
// default; this patch seeds DO_NOT_SELL_DATA ("1YYN", opted out of sale and
// sharing) instead. A later choice in the consent screen still replaces it, so
// the user stays in control.
//
// 5.54.0 names them FoxDataPersistence.ensureDNSValueExists and
// IabConsentPreferenceSync.syncStoredUsPrivacyString. 5.55.0 renames both and
// inlines the first into the getter, so they are found by what they do.
private fun Method.seedsDefaultChoice() =
    loadsString("IABUSPrivacy_String") && readsField(PRIVACY_STRING, "DEFAULT")

/** Stores the default when the app's own preferences hold no choice. */
internal object EnsureDnsValueFingerprint : Fingerprint(
    custom = { method, _ -> method.seedsDefaultChoice() && method.calls(PREFERENCES, "contains") },
)

/** Copies the choice, or the default, to the preferences that the SDKs read. */
internal object SyncStoredUsPrivacyStringFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    custom = { method, _ -> method.seedsDefaultChoice() && method.calls(PREFERENCES_EDITOR, "putString") },
)

// Nielsen measurement asks Ketch whether the user opted out.
internal object KetchIsUserOptedOutFingerprint : Fingerprint(
    definingClass = "Lcom/foxnews/privacy/data/KetchManager;",
    name = "isUserOptedOut",
    returnType = "Z",
)

// 5.55.0 inlines that check into the two places that act on it, the consent
// screen and the Ketch listener. Each compares the choice with "1YNN" and sends
// Nielsen its opt-out (1) or opt-in (0) address.
private const val NIELSEN_OPT_OUT = "nielsenappsdk://1"
private const val NIELSEN_OPT_IN = "nielsenappsdk://0"

private fun Method.setsNielsenChoice() =
    loadsString("1YNN") && loadsString(NIELSEN_OPT_OUT) && loadsString(NIELSEN_OPT_IN)

// Part of blockAnalyticsPatch: runs only when its "dataSale" option is on.
internal val optOutOfDataSalePatch = bytecodePatch {
    execute {
        if (!isOptionOn(blockAnalyticsPatch, "dataSale")) return@execute
        listOf(EnsureDnsValueFingerprint, SyncStoredUsPrivacyStringFingerprint).forEach { fingerprint ->
            fingerprint.method.apply {
                implementation!!.instructions.toList().forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.SGET_OBJECT) return@forEachIndexed
                    val field = (instruction as ReferenceInstruction).reference as FieldReference
                    if (field.definingClass != PRIVACY_STRING || field.name != "DEFAULT") return@forEachIndexed
                    val register = (instruction as OneRegisterInstruction).registerA
                    replaceInstruction(
                        index,
                        "sget-object v$register, $PRIVACY_STRING->DO_NOT_SELL_DATA:$PRIVACY_STRING",
                    )
                }
            }
        }

        val isUserOptedOut = KetchIsUserOptedOutFingerprint.methodOrNull
        if (isUserOptedOut != null) {
            isUserOptedOut.returnEarly("const/4 v0, 0x1\nreturn v0")
            return@execute
        }
        val hooked = forEachMatchingMethod({ true }, { it.setsNielsenChoice() }) { method ->
            method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
                val string = (instruction as? ReferenceInstruction)?.reference as? StringReference
                if (string?.string != NIELSEN_OPT_IN) return@forEachIndexed
                val register = (instruction as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "const-string v$register, \"$NIELSEN_OPT_OUT\"")
            }
        }
        if (hooked < 2) throw PatchException("Expected two Nielsen opt-out checks, found $hooked")
    }
}
