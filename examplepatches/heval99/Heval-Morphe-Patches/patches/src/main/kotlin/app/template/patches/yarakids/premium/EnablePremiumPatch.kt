package app.template.patches.yarakids.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_YARAKIDS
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
        // Force every reader of the flag true. 47 has six (the static getter, the banner constructor,
        // the (Activity,int) reader and three more direct readers), so a fixed three-reader list would
        // let the new ones bypass premium. The getter returns true at entry; the rest get their
        // getBoolean result overwritten in place.
        val getter = PremiumGetterFingerprint.method
        getter.returnEarly(true)
        val readers = SubscribedReadersFingerprint.matchAllOrNull().orEmpty()
        if (readers.size < 6) throw PatchException("Yara Kids: ${readers.size} readers of key_is_subscribed, expected at least 6")
        readers.filterNot { it.method.definingClass == getter.definingClass && it.method.name == getter.name }
            .forEach { it.method.forceSubscribedReadTrue() }
    }
}
