package app.template.patches.yarakids.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_YARAKIDS
import app.template.patches.yarakids.ActivityIntReaderFingerprint
import app.template.patches.yarakids.BannerCtorFingerprint
import app.template.patches.yarakids.PremiumGetterFingerprint
import app.template.patches.yarakids.SubscribedReadersFingerprint
import app.template.patches.yarakids.forceSubscribedReadTrue

/**
 * The subscription is a local flag: SharedPreferences "name_is_subscribed", boolean
 * "key_is_subscribed", written only by the Play Billing listener. It is read by one static getter
 * (many callers: locked list items, the interstitial) and directly, bypassing the getter, by the banner
 * constructor and an (Activity, int) method. The getter answers true and both direct reads are
 * forced; the writer is never touched. The locked content is on the device.
 */
@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks the locked content and removes the ads.",
) {
    compatibleWith(COMPATIBILITY_YARAKIDS)

    execute {
        // Every reader of the flag must be one of the three handled below, so a new reader cannot slip by.
        val readers = SubscribedReadersFingerprint.matchAllOrNull().orEmpty().size
        if (readers != 3) throw PatchException("Yara Kids: $readers readers of key_is_subscribed, expected 3")

        PremiumGetterFingerprint.method.returnEarly(true)
        BannerCtorFingerprint.method.forceSubscribedReadTrue()
        ActivityIntReaderFingerprint.method.forceSubscribedReadTrue()
    }
}
