package app.zaxor.patches.maps.saved

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val UI = "Lorg/ungoogled/ui/"
private const val PLACE = "${UI}SavedStore\$Place;"
private const val ACTIVITY = "Landroid/app/Activity;"

private fun BytecodePatchContext.requireExtMethod(
    owner: String,
    name: String,
    result: String,
    vararg params: String,
): MutableMethod {
    val matches = mutableClassDefByOrNull(owner)?.methods?.filter {
        it.name == name && it.returnType == result && it.parameterTypes.map(CharSequence::toString) == params.toList()
    }.orEmpty()
    if (matches.size != 1) {
        throw PatchException("Local enhancements: expected single $owner->$name(${params.joinToString("")})$result, found ${matches.size}")
    }
    return matches.single()
}

private fun BytecodePatchContext.hookSavedFrontLifecycle(helper: String) {
    for ((event, action) in listOf("Resumed" to "resume", "Paused" to "pause", "Destroyed" to "pause")) {
        val m = requireExtMethod("${UI}SavedPlaces\$Front;", "onActivity$event", "V", ACTIVITY)
        m.addInstructions(0, "invoke-static { p1 }, $helper->$action($ACTIVITY)V")
    }
}

/**
 * Adds one-tap Home & Work shortcut chips beside Google Maps' category carousel,
 * powered by Offline Saved Places. Toggleable at runtime in Customization Hub.
 * Based on selim-durmus/ungoogled-maps-local-enhancements (GPL-3.0).
 */
@Suppress("unused")
val homeWorkShortcutsPatch = bytecodePatch(
    name = "Home and Work shortcuts",
    description = "Adds Home and Work shortcut chips beside Maps' category carousel for one-tap routing from Offline " +
        "saved places, with clean Back navigation. Toggleable at runtime in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, localSavedPlacesPatch)

    execute {
        markZaxorPatched("homeWorkChipsPatched")
        hookSavedFrontLifecycle("${UI}HomeWorkShortcuts;")
    }
}

/**
 * Displays matching local Home, Work, custom labels, saved places, and recent places above
 * Google Maps' online search suggestions — 100% on-device, accent-insensitive, never sent to Google.
 * Toggleable at runtime in Customization Hub.
 * Based on selim-durmus/ungoogled-maps-local-enhancements (GPL-3.0).
 */
@Suppress("unused")
val labelSearchSuggestionsPatch = bytecodePatch(
    name = "Label search suggestions",
    description = "Shows matching local Home, Work, custom labels, saved places (by name, note, or category), and " +
        "recent places above Maps' search suggestions as you type — case/accent-insensitive and 100% on-device. " +
        "Toggleable at runtime in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, localSavedPlacesPatch)

    execute {
        markZaxorPatched("labelSuggestionsPatched")
        val helper = "${UI}LabelSuggestions;"
        val labelled = requireExtMethod("${UI}SavedStore;", "labelled", PLACE, "Ljava/lang/String;")
        if ((labelled.implementation?.registerCount ?: 0) <= 1) {
            throw PatchException("SavedStore.labelled has insufficient registers")
        }
        labelled.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $helper->picked(Ljava/lang/String;)$PLACE
                move-result-object v0
                if-eqz v0, :original
                return-object v0
            """,
            ExternalLabel("original", labelled.getInstruction(0)),
        )
        hookSavedFrontLifecycle(helper)
    }
}
