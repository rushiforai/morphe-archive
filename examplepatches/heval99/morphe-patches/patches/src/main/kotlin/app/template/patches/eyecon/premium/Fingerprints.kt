package app.template.patches.eyecon.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Eyecon is R8-obfuscated; every anchor below is a log/preference string or a method shape.

// The cached entitlement getter: Boolean (Boolean fallback), logging "isPremiumFromCache_ false,
// local cache not valid" when the cached premium answer is stale. Instance, final.
internal object CachedPremiumFingerprint : Fingerprint(
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Ljava/lang/Boolean;"),
    strings = listOf("isPremiumFromCache_ false, local cache not valid"),
)

// The free/viral/video premium tracker: its <clinit> reads the "SP_KEY_LAST_DATE_FOR_FREE_PREMIUM"
// preference into a long field.
internal object FreePremiumTrackerFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("SP_KEY_LAST_DATE_FOR_FREE_PREMIUM"),
)

// Same class: the static ()Z that is true while the free-premium expiry (a long field) is still in
// the future, compared with System.currentTimeMillis(). The sibling instance methods take a long.
internal object FreePremiumActiveFingerprint : Fingerprint(
    classFingerprint = FreePremiumTrackerFingerprint,
    returnType = "Z",
    parameters = listOf(),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation?.instructions?.any {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == "Ljava/lang/System;" && call.name == "currentTimeMillis"
        } == true
    },
)

// Static "does the user own this one-off feature" check (feature id), logging "Did purchase ".
// It gates the locally checked "Ai chat", "Talk to me", "Whatsapp Id" and "Custom background".
internal object FeaturePurchasedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I"),
    strings = listOf("Did purchase "),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)
