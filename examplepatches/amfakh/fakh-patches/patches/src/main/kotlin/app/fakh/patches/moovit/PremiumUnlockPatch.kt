/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.moovit

import app.fakh.patches.moovit.shared.Constants.COMPATIBILITY_MOOVIT
import app.fakh.patches.shared.disableProviders
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil

private const val STATE_CHANGED = "Subscription state changed: productIds=%s."

/**
 * Every premium check in the app funnels through one boolean on the subscription bridge
 * (`SubscriptionBridgeImpl`, R8 name `nbo`):
 *
 * ```
 * boolean a() { return !subscribedSkus().isEmpty(); }   // "subscribed_skus" in the "subscriptions_manager" prefs
 * ```
 *
 * The ad-free check, the package states (`oo.a` returns `ACTIVE` for every `SubscriptionPackageType`) and the
 * "moovitplus" analytics tag all read it. The same bridge keeps a state flow for the UI (default tab, More menu),
 * which the RevenueCat entitlement stream rewrites to false on every update, so that write is forced to true too.
 */
private val bridgeFingerprint = Fingerprint(
    filters = listOf(string("subscriptions_manager")),
    custom = { method, _ -> method.name == "<init>" },
)

private val stateWriterFingerprint = Fingerprint(
    filters = listOf(string(STATE_CHANGED)),
)

/**
 * The paywall that opens after onboarding and after a delay (`kg5.s0` builds its intent). Both callers start nothing
 * when it returns null, which it already does when the activity cannot be resolved.
 */
private val paywallIntentFingerprint = Fingerprint(
    returnType = "Landroid/content/Intent;",
    filters = listOf(string("com.moovit.app.plus.onboarding.MoovitSubscriptionOnBoardingActivity")),
)

/**
 * The promo banner's UI state (`xuh.calculateUiState`, R8 class `wuh`) reads the RevenueCat entitlement stream, not the
 * bridge above, so it is made to answer "hidden" (its last `sget-object`) for everyone. The method reads the
 * "purchase" query parameter of the banner's link, which keeps it findable by that string.
 */
private val promoBannerStateFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(string("purchase")),
    custom = { method, _ -> method.name == "L" && method.parameters.size == 5 },
)

/**
 * The ad manager (`flh`) is created in `n(MoovitAppApplication)`, which is the one method that names "ads_initialize". Its
 * sibling static `(MoovitAppApplication)V` registers the manager's listeners and sets every ad network up (Google Ads,
 * Audience Network, Vungle, BidMachine). The manager itself stays, because other code asks for it.
 */
private val adManagerFingerprint = Fingerprint(
    filters = listOf(string("ads_initialize")),
)

/** The ad networks that start from their own content provider, before the app's code runs. */
private val adProvidersPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use {
            it.disableProviders("com.facebook.ads.AudienceNetworkContentProvider", "io.bidmachine.BidMachineInitProvider", "com.vungle.ads.VungleProvider")
        }
    }
}

@Suppress("unused")
val premiumUnlockPatch = patch(
    name = "Premium unlock",
    description = "Unlocks Moovit Plus (ad-free and every locked feature), removes its paywall screen and promo banner and does not start the ad networks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    category("Premium")
    dependsOn(adProvidersPatch)

    execute {
        val getters = mutableClassDefBy(bridgeFingerprint.classDef).methods
            .filter { it.returnType == "Z" && it.parameters.isEmpty() && it.name != "<init>" }
        if (getters.size != 1) throw PatchException("Expected 1 subscription getter, found ${getters.size}")
        getters.single().addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        paywallIntentFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
        val banner = promoBannerStateFingerprint.method
        val hidden = banner.implementation!!.instructions.toList().lastOrNull {
            it.opcode == Opcode.SGET_OBJECT
        } as? ReferenceInstruction ?: throw PatchException("Promo banner hidden state not found")
        banner.addInstructions(
            0,
            """
                sget-object v0, ${ReferenceUtil.getReferenceString(hidden.reference)}
                return-object v0
            """,
        )
        // No ad is shown once premium is on, so the ad networks are not started either.
        val adSetup = mutableClassDefBy(adManagerFingerprint.classDef).methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Lcom/moovit/app/MoovitAppApplication;") &&
                it.name != adManagerFingerprint.method.name
        }
        if (adSetup.size != 1) throw PatchException("Expected 1 ad setup method, found ${adSetup.size}")
        adSetup.single().addInstructions(0, "return-void")
        forceBoxedTrue(bridgeFingerprint.method, "subscriptions_manager")
        forceBoxedTrue(stateWriterFingerprint.method, STATE_CHANGED)
    }
}

/** Makes the first `Boolean.valueOf(Z)` after the string [marker] in [method] box `true`, whatever the app computed. */
private fun forceBoxedTrue(method: MutableMethod, marker: String) {
    val instructions = method.implementation!!.instructions.toList()
    val start = instructions.indexOfFirst {
        it is ReferenceInstruction && (it.reference as? StringReference)?.string == marker
    }
    val boxing = instructions.indices.firstOrNull {
        it > start && (instructions[it] as? ReferenceInstruction)?.reference.toString() ==
            "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;"
    } ?: throw PatchException("Boolean.valueOf not found near \"$marker\"")
    val register = (instructions[boxing] as FiveRegisterInstruction).registerC
    method.addInstruction(boxing, "const/16 v$register, 0x1")
}