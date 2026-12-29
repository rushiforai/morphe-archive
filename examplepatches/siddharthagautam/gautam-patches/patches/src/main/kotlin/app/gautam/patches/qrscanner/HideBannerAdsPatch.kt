package app.gautam.patches.qrscanner

import app.gautam.patches.shared.Constants.COMPATIBILITY_QR_SCANNER
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private val bannerLayouts = listOf(
    "res/layout/activity_home.xml",
    "res/layout/activity_scan_result.xml"
)

@Suppress("unused")
val hideBannerAdsPatch = patch(
    name = "Hide banner ads",
    description = "Hides and collapses banner ads on the home and scan-result screens.",
    default = true
) {
    compatibleWith(COMPATIBILITY_QR_SCANNER)

    execute {
        for (layout in bannerLayouts) {
            resourceXml(layout).use { document ->
                val adViews = document.elements("com.google.android.gms.ads.AdView").toList()
                check(adViews.isNotEmpty()) { "No AdMob banner found in $layout" }
                for (view in adViews) {
                    view.setAttribute("android:visibility", "gone")
                    view.setAttribute("android:layout_width", "0dp")
                    view.setAttribute("android:layout_height", "0dp")
                }
            }
        }
    }
}
