package app.leoo0x1.patches.pixelcamera.gallery

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.leoo0x1.patches.pixelcamera.shared.mutableMethod
import app.leoo0x1.patches.pixelcamera.shared.replaceWithGalleryLaunch
import app.morphe.patcher.patch.patch

/**
 * Tapping the thumbnail (`mbw.b`) or the other review-photo buttons (`mbw.d`) checks
 * for `com.google.android.apps.photos` and shows the "Photos required" dialog when it
 * is missing. With Photos installed it builds an explicit review intent with
 * `setPackage("com.google.android.apps.photos")`.
 *
 * Both entry points are replaced with a generic implicit image-view intent, so the
 * system gallery (or any installed image viewer) opens instead. The concrete
 * `image/jpeg` type matches the same image wildcard filters but makes AOSP Gallery open
 * its all-media Albums view (photos and videos) instead of the photos-only view.
 */
@Suppress("unused")
val openSystemGalleryPatch = patch(
    name = "Open gallery instead of Google Photos",
    description = "Makes the thumbnail and review-photo buttons open the system image " +
        "gallery instead of requiring Google Photos. A plain implicit VIEW intent with " +
        "MIME type image/jpeg shows Android's Open-with resolver with Just once / " +
        "Always, remembers the chosen gallery, and opens the gallery's all-media " +
        "browser with photos and videos, so the Photos required dialog no longer appears."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        // Thumbnail click callback: mbw.b(Optional). Previously checked for Photos and
        // showed the "Photos required" dialog before starting the review flow.
        mutableMethod(
            "Lmbw;",
            "b",
            "Lj$/util/Optional;"
        ).replaceWithGalleryLaunch(
            successResult = "return-void",
            failResult = "return-void"
        )

        // Other review launchers (sqy.onClick, ihk): mbw.d()Z returns whether a review
        // activity was started.
        mutableMethod("Lmbw;", "d").replaceWithGalleryLaunch(
            successResult = "const/4 v0, 0x1\nreturn v0",
            failResult = "const/4 v0, 0x0\nreturn v0"
        )
    }
}
