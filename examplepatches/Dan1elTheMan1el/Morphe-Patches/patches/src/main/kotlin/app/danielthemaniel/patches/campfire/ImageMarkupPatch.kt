package app.danielthemaniel.patches.campfire

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val EXT = "Lapp/danielthemaniel/patches/campfire/extension/ImageMarkup;"

/**
 * Adds an edit button to the photo preview when posting to the map (catch cards and other photos
 * shared from Pokémon GO) or sharing an image to a chat. Implemented in the injected page script
 * (see ImageMarkup), so it also works on OTA web bundles.
 */
@Suppress("unused")
val imageMarkupPatch = patch(
    name = "Mark up photos before posting",
    description = "Adds an edit button to catch cards and other shared photos, to draw, highlight, " +
        "add arrows or text, or blur parts of the picture before posting it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMPFIRE)
    dependsOn(sharedPermissionFixPatch, campfireExtensionPatch)

    execute {
        mutableClassDefBy(JS_INJECTOR).methods.firstOrNull {
            it.name == "getScriptString" && it.parameterTypes.isEmpty() && it.returnType == STRING
        }.orScriptStringNotFound()
            .filterReturns("$EXT->appendScript($STRING)$STRING")
    }
}
