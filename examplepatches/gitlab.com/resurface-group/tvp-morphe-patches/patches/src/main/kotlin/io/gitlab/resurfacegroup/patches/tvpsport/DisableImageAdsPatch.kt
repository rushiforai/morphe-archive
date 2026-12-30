package io.gitlab.resurfacegroup.patches.tvpsport

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * The server sends all image ads (the full screen one at start, the logos and the backgrounds) in
 * AdsImagesConfigData objects. The app maps them to its own model, except for the logo on broadcasts,
 * which it reads directly. Without the model it skips the full screen ad, so the patch makes the
 * mapping return null, and the constructor drop the images for the direct read.
 */

private const val ADS_IMAGES_CONFIG_DATA = "Lpl/tvp/tvp_sport/data/pojo/AdsImagesConfigData;"
private const val AD_IMAGE_DATA = "Lpl/tvp/tvp_sport/data/pojo/AdImageData;"
private const val AD_IMAGE_COUNT = 10

private object MapAdsImagesFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(ADS_IMAGES_CONFIG_DATA),
)

private object AdsImagesConfigDataFingerprint : Fingerprint(
    definingClass = ADS_IMAGES_CONFIG_DATA,
    name = "<init>",
    parameters = List(AD_IMAGE_COUNT) { AD_IMAGE_DATA },
)

@Suppress("unused")
val tvpSportDisableImageAdsPatch = patch(
    name = "Disable image ads",
    description = "Removes the full screen ad at the start of the app and the ad images in the logos and backgrounds.",
) {
    compatibleWith(TVP_SPORT)

    execute {
        MapAdsImagesFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
        AdsImagesConfigDataFingerprint.method.addInstructions(
            0,
            (1..AD_IMAGE_COUNT).joinToString("\n") { "const/4 p$it, 0x0" },
        )
    }
}
