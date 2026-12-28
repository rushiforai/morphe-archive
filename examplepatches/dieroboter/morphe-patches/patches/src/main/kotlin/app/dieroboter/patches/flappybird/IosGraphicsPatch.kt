package app.dieroboter.patches.flappybird

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FLAPPY_BIRD

/*
 * iOS graphics (issue #53): the iOS build's sprite atlas and launcher icons,
 * as shipped in the 4pda mod APK the reporter linked. That mod is a pure
 * asset swap - its dex is byte-identical to stock 1.3 and only
 * assets/gfx/atlas.png plus the six legacy ic_launcher densities differ,
 * all at stock dimensions with the same sprite layout, so no code or
 * resource-table change is needed. The adaptive icon from the modernize
 * patch is deliberately kept; the legacy densities cover pre-API 26
 * launchers and fallback paths. Opt-in, default-off: it changes the game's
 * look, which nobody should get from a routine re-patch unasked.
 */
@Suppress("unused")
val iosGraphicsPatch = resourcePatch(
    name = "iOS graphics",
    description = "Replaces the sprite atlas and legacy launcher icons with the iOS " +
        "v1.1 graphics. The ground strip is widened slightly so it scrolls cleanly " +
        "at Android's speed. The adaptive icon is kept as is.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FLAPPY_BIRD)

    execute {
        fun overwrite(resourcePath: String, apkPath: String) {
            val file = get(apkPath)
            if (!file.exists()) {
                throw PatchException("iOS graphics anchor failed: $apkPath missing from the APK.")
            }
            file.outputStream().use { it.write(BundledResources.read(resourcePath)) }
        }
        overwrite("/flappy/ios/atlas.png", "assets/gfx/atlas.png")
        for (density in listOf("ldpi", "mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")) {
            overwrite(
                "/flappy/ios/ic_launcher-$density.png",
                "res/drawable-$density/ic_launcher.png",
            )
        }
    }
}
