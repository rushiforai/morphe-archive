package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.Patch
import com.google.gson.GsonBuilder

object PatchCatalog {
    val morpheRegistrations: List<Patch> = listOf(
        ramblerBanglaLiteScriptPatch, ramblerBanglaPhoneticEnginePatch, gboardAmoledDarkKeyboardPatch,
        gboardClipboardReorderPatch, ramblerToolbarExtrasPatch, gboardHiddenFlagsOverridePatch,
        ramblerAtMentionSuggestionsPatch, ramblerWaveformAnimationPatch, ramblerCustomInstructionsPatch,
        ramblerPersonalDictionaryPatch, ramblerContactNamesPatch, ramblerCursorEditingPatch,
        ramblerAppContextPatch, ramblerProductivityToolsPatch, ramblerVoiceOrbPatch,
        gboardRowSwipeUndoPatch, gboardUnlimitedUndoPatch, gboardUnlimitedTranslatePatch,
        gboardSpellCheckerChipsPatch, gboardFeaturesMenuAccessibilityPatch, ramblerBanglaAkkhorLayoutPatch,
        ramblerBanglaRidmikLayoutsPatch, ramblerLiveThemesPatch, ramblerSpoofVersionPatch,
    )

    fun publishedInventory(version: String): String {
        val patchesJson = morpheRegistrations.sortedBy { it.name.orEmpty() }.map { patch ->
            val compatMap = linkedMapOf<String, List<String>?>()
            patch.compatibility?.forEach { compat ->
                val pkg = compat.packageName ?: return@forEach
                val hasWildcard = compat.targets.isEmpty() || compat.targets.any { it.version == null }
                compatMap[pkg] = if (hasWildcard) null else compat.targets.mapNotNull { it.version }
            }
            linkedMapOf(
                "name" to patch.name, "description" to patch.description, "use" to patch.default,
                "dependencies" to patch.dependencies.mapNotNull { it.name }.distinct().sorted(),
                "compatiblePackages" to compatMap,
                "options" to patch.options.values.map { o ->
                    linkedMapOf(
                        "key" to o.key, "title" to o.title, "description" to o.description,
                        "required" to o.required, "type" to o.type.toString(),
                        "default" to o.default, "values" to o.values,
                    )
                },
            )
        }
        return GsonBuilder().serializeNulls().disableHtmlEscaping().setPrettyPrinting().create()
            .toJson(linkedMapOf("version" to version, "patches" to patchesJson)) + "\n"
    }
}
