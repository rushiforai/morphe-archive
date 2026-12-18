package app.packpatches.patches.deliveries.dpdfr

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES
import com.android.tools.smali.dexlib2.AccessFlags


@Suppress("unused")
val fixDpdFrPatch = patch(
    name = "Fix DPD France tracking",
    description = "Fixes the tracking of DPD France parcels, whose site is now behind a Cloudflare challenge. " +
        "The tracking page opens in a dialog, so these parcels only update on a manual refresh.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        val dpd = DpdFrTrackingLinkFingerprint.classDef
        val type = dpd.type

        // A0() makes the app call z0() instead of downloading the page itself.
        dpd.addMethod("A0", listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), "Z", emptyList(), """
            const/4 v0, 0x1
            return v0
        """)

        dpd.addMethod(
            "z0",
            listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            "Z",
            listOf("LR5/a;", "I", "Lokhttp3/m;", "Ld6/c;"),
            """
                iget-object v0, p4, Ld6/c;->g:Landroid/app/Activity;
                const/4 v1, 0x0
                invoke-virtual { p0, p1, p2, v1 }, $type->m(LR5/a;ILjava/lang/String;)Ljava/lang/String;
                move-result-object v1
                invoke-static { v0, v1 }, Lapp/packpatches/extension/deliveries/DpdFrPatch;->page(Landroid/app/Activity;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :failed
                invoke-virtual { p0, v0, p1, p2, p4 }, $type->o0(Ljava/lang/String;LR5/a;ILd6/c;)V
                const/4 v0, 0x1
                return v0
                :failed
                const/4 v0, 0x0
                return v0
            """
        )
    }
}
