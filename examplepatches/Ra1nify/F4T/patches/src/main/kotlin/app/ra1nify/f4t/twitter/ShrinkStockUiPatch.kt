package app.ra1nify.f4t.twitter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.ra1nify.f4t.shared.TWITTER

private const val SHRINK_MANIFEST = "AndroidManifest.xml"
private const val STOCK_COMPOSER_ACTIVITY = "com.twitter.composer.ComposerActivity"
private const val SHRINK_HARPY_ACTIVITY = "app.ra1nify.f4t.extension.twitter.HarpyActivity"

/**
 * Removes stock entry points that Harpy fully replaces, keeping every stock surface
 * Harpy still needs as a fallback:
 *  - removed: the stock composer share target ([STOCK_COMPOSER_ACTIVITY] alias);
 *    external shares are re-pointed at HarpyActivity, whose ACTION_SEND handling
 *    opens the Harpy composer.
 *  - kept: MainActivity (host shell for the GROK/SPACES landing tabs, account-security
 *    deep links and the stock-login fallback), XChatShareActivity (external share-to-DM
 *    is not replaced by Harpy), SwapAccountActivity / DirectOpenActivity (account and
 *    notification trampolines), and all payment/premium SDK activities.
 *
 * Stock landing destinations inside MainActivity (HOME/EXPLORE/NOTIFICATIONS/DM/
 * COMMUNITIES) are Compose destinations, not activities; trimming them is L2 nav
 * surgery on the Decompose tab graph and is intentionally not done here.
 */
@Suppress("unused")
val shrinkStockUiPatch = patch(
    name = "Shrink Stock UI",
    description = "Removes stock entry points that Harpy already replaces: deletes the stock " +
        "composer share target and re-points external shares at the Harpy composer. Stock " +
        "surfaces Harpy does not replace (MainActivity landing with Grok/Spaces, account " +
        "security, stock login fallback, share-to-DM and premium/payment flows) are kept.",
    default = false,
) {
    compatibleWith(TWITTER)

    dependsOn(harpyPatch)

    execute {
        shrinkStockManifest()
    }
}

private fun shrinkStockManifest() {
    resourceXml(SHRINK_MANIFEST).use { manifest ->
        val root = manifest.root
        if (root.tag != "manifest") {
            throw PatchException(
                "$SHRINK_MANIFEST has root element \"${root.tag}\", expected \"manifest\""
            )
        }
        val application = manifest.elements("application").firstOrNull()
            ?: throw PatchException("$SHRINK_MANIFEST declares no <application> element")

        // The stock composer share target is an <activity-alias> pointing at
        // MainActivity in the 12.53 host manifest, not a plain <activity>.
        val composers = application.elements("activity").filter {
            it.attribute("android:name") == STOCK_COMPOSER_ACTIVITY
        }.toList() + application.elements("activity-alias").filter {
            it.attribute("android:name") == STOCK_COMPOSER_ACTIVITY
        }.toList()
        if (composers.size != 1) {
            throw PatchException(
                "found ${composers.size} $STOCK_COMPOSER_ACTIVITY declaration(s) in " +
                    "$SHRINK_MANIFEST, expected exactly 1"
            )
        }
        composers.single().remove()
        println("[twitter] manifest: removed stock composer activity $STOCK_COMPOSER_ACTIVITY")

        val harpyActivities = application.elements("activity").filter {
            it.attribute("android:name") == SHRINK_HARPY_ACTIVITY
        }.toList()
        if (harpyActivities.size != 1) {
            throw PatchException(
                "found ${harpyActivities.size} $SHRINK_HARPY_ACTIVITY declaration(s) in " +
                    "$SHRINK_MANIFEST, expected exactly 1 (apply the Harpy patch first)"
            )
        }
        val harpyActivity = harpyActivities.single()
        val alreadyHasSend = harpyActivity.elements("intent-filter").any { filter ->
            filter.elements("action").any { action ->
                action.attribute("android:name") == "android.intent.action.SEND" ||
                    action.attribute("android:name") == "android.intent.action.SEND_MULTIPLE"
            }
        }
        if (alreadyHasSend) {
            throw PatchException(
                "$SHRINK_HARPY_ACTIVITY already declares a SEND intent-filter"
            )
        }
        harpyActivity.setAttribute("android:exported", "true")
        harpyActivity.appendChild("intent-filter") {
            appendChild("action") { setAttribute("android:name", "android.intent.action.SEND") }
            appendChild("action") {
                setAttribute("android:name", "android.intent.action.SEND_MULTIPLE")
            }
            appendChild("category") {
                setAttribute("android:name", "android.intent.category.DEFAULT")
            }
            appendChild("data") { setAttribute("android:mimeType", "text/plain") }
            appendChild("data") { setAttribute("android:mimeType", "image/*") }
            appendChild("data") { setAttribute("android:mimeType", "video/*") }
        }
        println("[twitter] manifest: HarpyActivity exported with SEND/SEND_MULTIPLE share filter")
    }
}
