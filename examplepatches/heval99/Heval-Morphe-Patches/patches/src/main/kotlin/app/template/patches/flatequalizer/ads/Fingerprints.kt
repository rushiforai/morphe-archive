package app.template.patches.flatequalizer.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// PremiumHelper's "is this ad type allowed" check (ad type enum): reads the remote-config value
// "PH_ALLOWED_AD_TYPES" and tests the type name against it. The banner, interstitial and rewarded
// load and show paths all ask it first and end through their normal "forbidden" result.
internal object AllowedAdTypeFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("PH_ALLOWED_AD_TYPES"),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

// The banner view's reserved height: a private ()I that returns 0 for premium users (it calls the
// premium getter) and the configured height otherwise.
internal object BannerMinHeightFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf(),
    custom = { method, _ ->
        AccessFlags.PRIVATE.isSet(method.accessFlags) && method.implementation?.instructions?.any {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_VIRTUAL && call?.definingClass?.startsWith("Lcom/zipoapps/premiumhelper/") == true &&
                call.returnType == "Z" && call.parameterTypes.isEmpty()
        } == true
    },
)

// The splash screen's wait for the first interstitial (up to prevent_ad_fraud_timeout_seconds,
// default 10 s, when prevent_ad_fraud and wait_first_interstitial_on_ad_fraud are on, which is their
// default): PHSplashActivity's static suspend helper, logging "Ad-fraud: Waiting for Interstitial Ad".
// It calls the shared full-screen-ad wait helper, which the patch resolves from this method.
internal object SplashInterstitialWaitFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("Ad-fraud: Waiting for Interstitial Ad"),
)

// The banner view's collector of the "premium" flow (emit(Boolean, continuation)): premium hides the
// view and stops the shimmer, anything else shows the shimmer placeholder and loads a banner. Found by
// its two calls, Boolean.booleanValue() and View.setVisibility(I).
internal object BannerVisibilityCollectorFingerprint : Fingerprint(
    name = "emit",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.parameterTypes.size == 2 && method.parameterTypes[0] == "Ljava/lang/Object;" &&
            method.implementation?.instructions?.let { insns ->
                val calls = insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                calls.any { it.definingClass == "Ljava/lang/Boolean;" && it.name == "booleanValue" } &&
                    calls.any { it.name == "setVisibility" && it.parameterTypes.map(CharSequence::toString) == listOf("I") }
            } == true
    },
)
