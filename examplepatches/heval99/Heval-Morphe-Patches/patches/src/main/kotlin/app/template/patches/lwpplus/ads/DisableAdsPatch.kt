package app.template.patches.lwpplus.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.lwpplus.shared.AD_SDK_INITIALIZATION
import app.template.patches.lwpplus.shared.AdSdkStateEnumFingerprint
import app.template.patches.lwpplus.shared.adFreeStatePatch
import app.template.patches.lwpplus.shared.enumConstantFields
import app.template.patches.shared.Constants.COMPATIBILITY_LWPPLUS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes ads.",
) {
    compatibleWith(COMPATIBILITY_LWPPLUS)

    // 1. The app's ad state always reads Donated (its own "no ads" value), see AdFreeState.kt.
    dependsOn(adFreeStatePatch)

    execute {
        // 2. No ad SDK starts. The app's ad SDK starter is the only method that moves the SDK start
        // state to "Initialization" (static (Context)V; callers in 3.83: the ad-state decision, the
        // rewarded "ad-free time" screen and one more lambda). It returns at once, so Google's
        // next-gen Mobile Ads SDK and its mediation adapters are never initialised and the start
        // state stays where it was. The rewarded "ad-free time" screen then has no ad to load.
        val initialization = AdSdkStateEnumFingerprint.method.enumConstantFields()[AD_SDK_INITIALIZATION]
            ?: throw PatchException("Disable ads: no \"$AD_SDK_INITIALIZATION\" ad SDK state")
        val starters = Fingerprint(
            returnType = "V",
            parameters = listOf("Landroid/content/Context;"),
            custom = { method, _ ->
                AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.SGET_OBJECT &&
                            ((insn as ReferenceInstruction).reference as FieldReference).let {
                                it.definingClass == initialization.definingClass && it.name == initialization.name
                            }
                    } == true
            },
        ).matchAllOrNull().orEmpty()
        if (starters.size != 1) {
            throw PatchException(
                "Disable ads: expected one ad SDK starter reading ${initialization.definingClass}->${initialization.name}, " +
                    "found ${starters.map { "${it.method.definingClass}->${it.method.name}" }}",
            )
        }
        starters.single().method.returnEarly()

        // 3. The four ad SDK startup providers answer "created" at once, so none of those SDKs
        // starts on cold start (bytecode, no manifest edit: rule 12).
        listOf(
            YandexAdsProviderFingerprint,
            AdMobIntegrityProviderFingerprint,
            AudienceNetworkProviderFingerprint,
            VungleProviderFingerprint,
        ).forEach { fingerprint ->
            val provider = fingerprint.method
            if (provider.implementation == null) {
                throw PatchException("Disable ads: ${provider.definingClass}->onCreate has no implementation")
            }
            provider.returnEarly(true)
        }
    }
}
