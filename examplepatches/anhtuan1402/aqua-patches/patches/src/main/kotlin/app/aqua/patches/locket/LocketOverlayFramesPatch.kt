package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private val OVERLAY_FRAME_FILES = listOf(
    // Locket.vn & Viral Cute 1-Slot Frames
    "locket_gold_1.webp",
    "locket_news.webp",
    "dom_dom.webp",
    "hello_kitty_1.webp",
    "sweet_cute_1.webp",
    "seal_cute.webp",
    "polaroid_lidi.webp",
    "loopy_1.webp",
    "my_melody_1.webp",
    "cinnamoroll_1.webp",
    // iOS & Viral Trend Frames
    "ios_camera.webp",
    "macos_y2k.webp",
    "fuji_cam_ui.webp",
    "staff_id.webp",
    "love_receipt.webp",
    "cd_player.webp",
    "ig_post.webp",
    "doodle_cute.webp",
    "haru_film.webp",
    "love_letter.webp",
    "vhs_tape.webp",
    "ghibli_sky.webp",
    // Idol & Photoism
    "idol_heart.webp",
    "idol_peace.webp",
    "idol_photocard.webp",
    "idol_concert.webp",
    "idol_fansign.webp",
    "couple_polaroid.webp",
    // Mascots & Cute
    "capybara_chill.webp",
    "bunny_kuromi.webp",
    "cloud_puppy.webp",
    "cat_plushie.webp",
    // Aesthetic & Magazine
    "vogue_mag.webp",
    "camcorder_rec.webp",
    "coquette_bow.webp",
    "y2k_wings.webp",
    "manga_panel.webp",
    "cherry_picnic.webp",
    "matcha_cafe.webp",
    "sparkle_gold.webp",
)

@Suppress("unused")
val locketOverlayFramesPatch = patch(
    name = "Live WebP frames & Photobooth",
    description = "Adds live WebP camera frame overlays (Locket.vn, iOS, Idol, Mascots) and multi-shot Photobooth mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("cameraPatchRegistered")
        registerLocketSetting("photoboothPatchRegistered")

        val classLoader = LocketOverlayFramesAnchor::class.java.classLoader
        for (fileName in OVERLAY_FRAME_FILES) {
            val stream = classLoader?.getResourceAsStream("locket/frames/$fileName")
                ?: throw PatchException("Missing bundled WebP frame resource: locket/frames/$fileName")
            val dest = resourceFile("assets/aqua_frames/$fileName", copy = false)
            dest.parentFile?.mkdirs()
            stream.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
    }
}

private object LocketOverlayFramesAnchor
