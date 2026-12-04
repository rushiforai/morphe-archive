package app.template.patches.mp3tagger.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Automatic Tag Editor uses the next-generation Google Mobile Ads SDK (mostly renamed). Every
// anchor below is an AdMob unit id of the developer's account or a method shape.

internal const val BANNER_UNIT = "ca-app-pub-8785732201600906/4728926010"
internal const val REWARDED_UNIT = "ca-app-pub-8785732201600906/9060528872"

// The ads-free state (Context): true when "adsfree", "premium" or "fingerprint" reads as bought.
// It hides the banner and gates the consent + SDK start. The only (Context)Z holding these skus.
internal object AdsFreeFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("adsfree", "premium", "fingerprint"),
    custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) },
)

private fun com.android.tools.smali.dexlib2.iface.Method.isAdsStart() =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
        parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
        implementation?.instructions?.let { insns ->
            val calls = insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            calls.any { it.definingClass == "Ljava/util/concurrent/atomic/AtomicBoolean;" && it.name == "getAndSet" } &&
                calls.any { it.definingClass == "Ljava/lang/Thread;" && it.name == "start" }
        } == true

// The SDK start (Context): a once-only AtomicBoolean.getAndSet guard, then a new Thread running
// the MobileAds initialisation. Reached from the consent flow and from the rewarded loader.
internal object AdsStartFingerprint : Fingerprint(
    custom = { method, _ -> method.isAdsStart() },
)

// The consent step (Activity, Runnable): asks for UMP consent, then calls the SDK start above and
// runs the continuation. Static (Activity, X)V in the same class as the SDK start, calling it.
internal object AdsConsentFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 2 &&
            method.parameterTypes[0] == "Landroid/app/Activity;" && run {
                val startNames = classDef.methods.filter { it.isAdsStart() }.map { it.name }.toSet()
                method.implementation?.instructions?.any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == classDef.type && call.name in startNames &&
                        call.returnType == "V" && call.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
                } == true
            }
    },
)

// The runnable (switch on a case byte) that builds the banner request for BANNER_UNIT and loads it.
internal object BannerLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf(BANNER_UNIT),
)

// The same runnable class, other case: the rewarded request for REWARDED_UNIT (batch credits).
internal object RewardedLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf(REWARDED_UNIT),
)
