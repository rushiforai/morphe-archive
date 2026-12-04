package app.axandel.patches.discord

import app.axandel.patches.shared.findMethod
import app.axandel.patches.shared.isStatic
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val EXTENSION_CLASS = "Lapp/axandel/extension/discord/GifGridPause;"
private const val FAST_IMAGE_VIEW_MANAGER = "Lcom/discord/image/fast_image/react/FastImageViewManager;"
private const val REACT_IMAGE_VIEW = "Lcom/facebook/react/views/image/ReactImageView;"
private const val READABLE_ARRAY = "Lcom/facebook/react/bridge/ReadableArray;"

@Suppress("unused")
val pauseGifPickerPatch = patch(
    name = "Pause GIFs in the GIF picker",
    description = "GIFs shown in a grid (GIF picker results, categories and favorites) stay still " +
        "instead of all playing at once, which saves battery and keeps scrolling smooth. " +
        "Long-press a GIF to see it move. Works alongside Venus Patches.",
    default = true,
) {
    compatibleWith(DISCORD_COMPATIBILITY)

    extendWith("extensions/discord.mpe")

    val animateLongPressPreview by booleanOption(
        key = "animateLongPressPreview",
        default = true,
        title = "Animate the long-press preview",
        description = "Keep a GIF that is shown on its own animated, such as the preview that " +
            "opens when you long-press a GIF in the picker. Turn off to keep every GIF still.",
    )

    execute {
        // Option, written into the extension.
        val extension = mutableClassDefBy(EXTENSION_CLASS)
        (extension.methods.firstOrNull { it.name == "keepSingleGifsAnimated" }
            ?: throw PatchException("Extension method keepSingleGifsAnimated not found"))
            .returnEarly(animateLongPressPreview != false)

        val manager = mutableClassDefByOrNull(FAST_IMAGE_VIEW_MANAGER)
            ?: throw PatchException(
                "Discord's FastImageViewManager was not found. This Discord version is not supported.",
            )

        // setSource(view, sources): remember which media the view shows.
        val setSource = manager.findMethod("setSource", listOf(REACT_IMAGE_VIEW, READABLE_ARRAY))
            ?.takeIf { it.implementation != null && !it.isStatic }
            ?: throw PatchException("FastImageViewManager.setSource(ReactImageView, ReadableArray) not found")
        setSource.addInstructions(
            0,
            "invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->onSetSource(Landroid/view/View;Ljava/lang/Object;)V",
        )

        // onAfterUpdateTransaction(view): every property from JavaScript has been applied, pause
        // or resume the animation.
        val transaction = manager.findMethod("onAfterUpdateTransaction", listOf(REACT_IMAGE_VIEW))
            ?.takeIf { it.implementation != null && !it.isStatic }
            ?: throw PatchException("FastImageViewManager.onAfterUpdateTransaction(ReactImageView) not found")
        transaction.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onTransaction(Ljava/lang/Object;Landroid/view/View;)V",
        )
    }
}
