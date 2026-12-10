package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.images

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/images/TransparentPictures;"

private const val MATTED_METHOD =
    "matted(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;"

private const val BACKDROP_METHOD = "backdrop(Ljava/lang/Object;Ljava/lang/Object;)V"

/** The zooming view the viewer draws a large still in, which decodes the file for itself. */
private const val THE_ZOOMING_VIEW =
    "Lcom/davemorrissey/labs/subscaleview/SubsamplingScaleImageView;"

/** What it is handed to decode. Every one of its `setImage` overloads funnels into this one. */
private const val AN_IMAGE_SOURCE = "Lcom/davemorrissey/labs/subscaleview/ImageSource;"

private const val A_VIEW_STATE = "Lcom/davemorrissey/labs/subscaleview/ImageViewState;"

/**
 * The view the picture viewer draws a still picture in.
 *
 * <p>It is the PhotoView library, which the build leaves under its own name because nothing
 * obfuscates it — so this is one of the few places here that can be named outright rather than
 * fingerprinted. Its `setImageDrawable` is the single door every still picture goes through, and
 * it holds two registers, which is `this` and the drawable and nothing spare; the drawable's own
 * register is written back into, so none is needed.
 */
private const val THE_VIEWER_PHOTO_VIEW = "Luk/co/senab/photoview/PhotoView;"

/**
 * Gives a backdrop to a picture that would otherwise be invisible.
 *
 * <p>A PNG whose ink is black and whose paper is transparent is composited onto the viewer's
 * black backdrop and disappears — not faintly, but exactly, since black over black is black.
 * Reported against a gallery whose second and third pictures measure an ink luminance of 0.0 out
 * of 255 with 98% of each fully clear.
 *
 * <p>The backdrop is given to the picture rather than to the viewer: it is a colour laid under
 * the picture's own drawable, so it is the size of the picture, it scales and pans with it, and
 * the rest of the screen stays black. See the extension for what decides a picture needs one,
 * which is a single number — how bright the ink is — rather than anything that tries to
 * understand the picture.
 */
@Suppress("unused")
val transparentPicturesPatch = bytecodePatch(
    name = "Back a see-through picture with grey",
    description = "Draws a grey backdrop behind a picture whose ink is dark and whose " +
        "background is transparent, which would otherwise be invisible against the viewer.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$MATTED_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$BACKDROP_METHOD",
        )

        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        Fingerprint(
            definingClass = THE_VIEWER_PHOTO_VIEW,
            name = "setImageDrawable",
            parameters = listOf("Landroid/graphics/drawable/Drawable;"),
            returnType = "V",
        ).method.addInstructions(
            0,
            """
                invoke-static       { p1 }, $EXTENSION_CLASS_DESCRIPTOR->$MATTED_METHOD
                move-result-object  p1
            """,
        )

        // **And the zooming view, which is what a large still is actually drawn in.** It is
        // handed a file rather than a picture and decodes it for itself, so there is no drawable
        // to wrap; what it has instead is a backdrop of its own, painted behind every tile and
        // already the size of the picture, which is asked for where the picture needs one.
        Fingerprint(
            definingClass = THE_ZOOMING_VIEW,
            name = "setImage",
            parameters = listOf(AN_IMAGE_SOURCE, AN_IMAGE_SOURCE, A_VIEW_STATE),
            returnType = "V",
        ).method.addInstructions(
            0,
            "invoke-static       { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$BACKDROP_METHOD",
        )
    }
}
