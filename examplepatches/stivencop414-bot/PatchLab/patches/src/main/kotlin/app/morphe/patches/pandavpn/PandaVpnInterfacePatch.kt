package app.morphe.patches.pandavpn

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object BannerListFingerprint : Fingerprint(
    definingClass = "Lvm;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object BannerPosterUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/pandavpn/androidproxy/ui/main/banner/BannerFragment;",
    name = "x",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
)

internal object BannerPosterMeasureFingerprint : Fingerprint(
    definingClass = "Lcom/pandavpn/androidproxy/ui/main/banner/HomeBannerPosterView;",
    name = "onMeasure",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "I"),
)

internal object PurchaseCapsuleStyleFingerprint : Fingerprint(
    definingClass = "Lcom/pandavpn/androidproxy/widget/HomePurchaseCapsuleView;",
    name = "setCapsuleStyle",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lpf1;"),
)

/**
 * Removes promotional content without changing the home container's visibility.
 * The banner adapter keeps its traffic item, while the capsule is cleared through
 * its original setter. The crown and poster are hidden by the resource patch.
 */
@Suppress("unused")
val pandavpnVipInterfacePatch = patch(
    name = "PandaVPN: VIP interface without promotions",
    description = "Keeps a VIP home screen and hides the free-trial capsule, crown and promotional banners.",
    default = true,
) {
    compatibleWith(PANDA_VPN)

    execute {
        // vm.c() feeds BannerFragment's banner list. Returning the read-only
        // empty list removes promotions but preserves the separate traffic item.
        BannerListFingerprint.method.addInstructions(
            0,
            """
                sget-object p0, Lzu0;->q:Lzu0;
                return-object p0
            """,
        )

        // With the banner list empty, the adapter can still leave ivDefaultPoster
        // visible. Hide only that poster immediately before its visibility update;
        // do not collapse bannerFragment or bannerContainer (which caused an ANR).
        // x() has three visibility updates; the last one is ivDefaultPoster.
        val posterUpdateIndex = BannerPosterUpdateFingerprint.method.implementation!!
            .instructions.indexOfLast { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setVisibility"
            }
        check(posterUpdateIndex >= 0) { "Banner poster visibility update not found" }
        BannerPosterUpdateFingerprint.method.addInstructions(
            posterUpdateIndex,
            "const/16 v4, 0x8",
        )

        // The poster can also be shown directly by the inflater when x() is not
        // called. Enforce GONE on every measure; setVisibility is a no-op when
        // the view is already hidden, so this does not create a layout loop.
        BannerPosterMeasureFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
            """,
        )

        // Let the original setter clear its style, text, content description and
        // visibility instead of returning early with stale state.
        PurchaseCapsuleStyleFingerprint.method.addInstructions(
            0,
            "const/4 p1, 0x0",
        )

    }
}
