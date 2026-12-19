package app.template.patches.mailcom.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.mailcom.shared.forceGettersFalse
import app.template.patches.shared.Constants.COMPATIBILITY_MAILCOM
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PATCH = "Disable ads"

// Every ad switch of AdvertisingIdentityConfig. isUnifiedInboxAdsEnabled is left alone: it is
// inverted (when true, AdPlacementManager.isAdPlacementAllowed answers false), so forcing it
// false would allow more placements.
internal val AD_SWITCHES = listOf(
    "isAdEnabled",
    "isGoogleInboxAdEnabled",
    "isGoogleBannerEnabled",
    "isHtmlBannerEnabled",
    "isEndlessIbaEnabled",
    "isMetaNativeIBAsEnabled",
    "isMetaNativeBannerEnabled",
    "isAdsInCustomFoldersEnabled",
    "isId5Enabled",
)

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = PATCH,
    description = "Turns off the inbox ads, banners, native ads and interstitials and stops the " +
        "ad tracking pixels. The promotional cards the server places in the inbox (storage and " +
        "eSIM hints, for example) go away with them.",
) {
    compatibleWith(COMPATIBILITY_MAILCOM)

    execute {
        // 1. The remote-config ad switches answer false, so no placement asks for an ad. The
        // paid ad-free entitlement (PayMailManager / BillingAdFreeStateProvider) is not touched,
        // and neither is the Google Mobile Ads SDK itself (rule 9).
        AdvertisingIdentityConfigToStringFingerprint.classDef.forceGettersFalse(PATCH, AD_SWITCHES)

        // 2. Interstitials stay off.
        InterstitialAdConfigToStringFingerprint.classDef.forceGettersFalse(PATCH, listOf("isEnabled"))

        // 3. Ad pixels (display, read, delete and click beacons) are not sent: the sender returns
        // Unit at once (it is a suspend method whose body never suspends). Unit is the field the
        // stock method itself returns: R8 renamed kotlin.Unit in 9.23.4, so it is not hard-coded.
        val sender = AdTrackerSendFingerprint.method
        val unit = unitReturnedBy(sender.implementation!!.instructions.toList())
        sender.addInstructionsChecked(
            0,
            """
                sget-object v0, $unit
                return-object v0
            """,
        )
    }
}

/**
 * The singleton field a suspend method returns as its Unit result: the last sget-object of the
 * method's own type that feeds a return-object (as "Lcls;->name:Lcls;").
 */
internal fun unitReturnedBy(instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>): String {
    val fields = instructions.zipWithNext().mapNotNull { (load, next) ->
        if (load.opcode != Opcode.SGET_OBJECT || next.opcode != Opcode.RETURN_OBJECT) return@mapNotNull null
        val field = (load as ReferenceInstruction).reference as FieldReference
        field.takeIf { it.type == it.definingClass }
    }.map { "${it.definingClass}->${it.name}:${it.type}" }.distinct()
    return fields.singleOrNull()
        ?: throw PatchException("$PATCH: expected one Unit singleton returned by the AdTracker sender, found $fields")
}
