package app.morphe.patches.instants

import app.morphe.patcher.patch.bytecodePatch

/**
 * Version-isolated aggregate for Instants 457.0.0.56.73: gallery photo/video upload.
 * This is the only Instants patch active; 451 patches are no longer supported.
 *
 * The parts are unnamed (not loadable on their own) and are pulled in as dependencies:
 *  - [instantsGallery457Patch]: gallery upload path, HQ gate substitution and save-to-photos gating.
 *  - [instantsViewer457Patch]: viewer state hooks (friends' Instants menu).
 *  - [instantsIconPatch]: "W" launcher icon.
 *
 * The wordmark and About-screen Mod row still anchor on 451 resources/trace strings that are absent
 * in 457.0.0.56.73, so they are not part of this aggregate.
 */
@Suppress("unused")
val instantsMod457Patch = bytecodePatch(
    name = "Instants Mod (457)",
    description = "Gallery photo/video upload for Instagram Instants 457, with the camera's filters.",
) {
    compatibleWith(INSTANTS_457_COMPATIBILITY)
    dependsOn(
        instantsGallery457Patch,
        instantsViewer457Patch,
        instantsIconPatch,
    )
}
