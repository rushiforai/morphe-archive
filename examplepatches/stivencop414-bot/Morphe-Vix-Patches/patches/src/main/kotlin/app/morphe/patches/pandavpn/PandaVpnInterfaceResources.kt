package app.morphe.patches.pandavpn

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val MAIN_LAYOUT = "res/layout/layout_main.xml"
private const val BANNER_LAYOUT = "res/layout/fragment_banner.xml"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private fun Element.resourceId(): String =
    getAttribute("android:id").ifEmpty { getAttributeNS(ANDROID_NS, "id") }

private fun Document.elementById(id: String): Element {
    val elements = getElementsByTagName("*")
    val matches = (0 until elements.length).mapNotNull { elements.item(it) as? Element }
        .filter { it.resourceId() == "@id/$id" || it.resourceId() == "@+id/$id" }
    return matches.singleOrNull()
        ?: throw PatchException("$MAIN_LAYOUT: expected exactly one view with id $id")
}

/**
 * Hides the Free Trial capsule and crown, collapses the promotional banner to zero
 * height without using GONE, and hides the default banner poster. Stock view IDs and
 * classes remain intact so view binding and the connection controls keep working.
 */
@Suppress("unused")
val pandavpnVipInterfaceResourcesPatch = resourcePatch(
    name = "PandaVPN: VIP home layout",
    description = "Hides purchase prompts and collapses the promotional banner.",
    default = true,
) {
    compatibleWith(PANDA_VPN)

    execute {
        decode(MAIN_LAYOUT, BANNER_LAYOUT)
        document(MAIN_LAYOUT).use { doc ->
            listOf("purchaseTipsCapsule", "vipButton").forEach { id ->
                doc.elementById(id).setAttributeNS(ANDROID_NS, "android:visibility", "gone")
            }
            doc.elementById("bannerFragment").apply {
                setAttributeNS(ANDROID_NS, "android:visibility", "invisible")
                setAttributeNS(ANDROID_NS, "android:layout_height", "0dp")
            }
        }
        document(BANNER_LAYOUT).use { doc ->
            doc.elementById("ivDefaultPoster").setAttributeNS(ANDROID_NS, "android:visibility", "gone")
        }
    }
}
