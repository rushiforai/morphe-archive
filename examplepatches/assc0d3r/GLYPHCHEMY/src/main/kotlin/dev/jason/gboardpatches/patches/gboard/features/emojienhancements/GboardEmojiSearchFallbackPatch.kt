package dev.jason.gboardpatches.patches.gboard.features.emojienhancements

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val EMOJI_SEARCH_FALLBACK_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.emoji_search_fallback"

/**
 * Gboard's emoji search functionality. The hook provides a fallback when emoji search
 * returns no results, showing alternative suggestions or recent emojis.
 */
private const val EMOJI_SEARCH_DELEGATE = "Lcom/google/android/libraries/inputmethod/emoji/EmojiSearchDelegate;"
private const val ON_QUERY_TEXT_CHANGE_SIG = "(Ljava/lang/CharSequence;)Z"

/**
 * EmojiSearchViewModel handles the search logic for emojis. The hook intercepts empty
 * search results and provides fallback content.
 */
private const val EMOJI_SEARCH_VIEW_MODEL = "Lcom/google/android/libraries/inputmethod/emoji/EmojiSearchViewModel;"
private const val SEARCH_EMOJI_SIG = "(Ljava/lang/String;)V"

/**
 * EmojiRecentAdapter manages recently used emojis. The hook ensures recent emojis
 * are shown as fallback when search yields no results.
 */
private const val EMOJI_RECENT_ADAPTER = "Lcom/google/android/libraries/inputmethod/emoji/EmojiRecentAdapter;"
private const val UPDATE_RECENT_SIG = "(Ljava/util/List;)V"

private const val HELPER_CLASS =
    "Ldev/jason/gboardpatches/extension/emojienhancements/EmojiEnhancementsRuntime;"

/**
 * Declares the feature marker for the Emoji Search Fallback patch.
 */
internal val gboardEmojiSearchFallbackManifestPatch = resourcePatch(
    description = "Mark the Emoji Search Fallback enhancement feature.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize {
        applyFeatureMarker(EMOJI_SEARCH_FALLBACK_FEATURE_MARKER)
    }
}

/**
 * Bytecode hooks for Emoji Search Fallback.
 * Provides fallback content when emoji search returns no results.
 */
internal val gboardEmojiSearchFallbackBytecodePatch = bytecodePatch(
    description = "Add fallback suggestions when emoji search returns no results.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        if (listOf(EMOJI_SEARCH_DELEGATE, EMOJI_SEARCH_VIEW_MODEL, EMOJI_RECENT_ADAPTER)
                .any { mutableClassDefByOrNull(it) == null }) return@execute
        // Hook 1: EmojiSearchDelegate.onQueryTextChange - intercept search queries
        val searchDelegate = mutableClass(EMOJI_SEARCH_DELEGATE)
        val onQueryTextChange = searchDelegate.methods.firstOrNull { method ->
            method.name == "onQueryTextChange" &&
                method.returnType == "Z" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Ljava/lang/CharSequence;" &&
                method.implementation != null
        } ?: error("Expected EmojiSearchDelegate.onQueryTextChange in $EMOJI_SEARCH_DELEGATE.")

        if (!onQueryTextChange.callsRuntime("onEmojiSearchQuery")) {
            onQueryTextChange.addInstructions(
                0,
                "invoke-static {p0, p1}, $HELPER_CLASS->onEmojiSearchQuery(Lcom/google/android/libraries/inputmethod/emoji/EmojiSearchDelegate;Ljava/lang/CharSequence;)Z",
            )
        }
        check(onQueryTextChange.callsRuntime("onEmojiSearchQuery")) {
            "EmojiSearchDelegate onQueryTextChange hook was not installed."
        }

        // Hook 2: EmojiSearchViewModel.searchEmoji - handle empty results with fallback
        val searchViewModel = mutableClass(EMOJI_SEARCH_VIEW_MODEL)
        val searchEmoji = searchViewModel.methods.firstOrNull { method ->
            method.name == "searchEmoji" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                method.implementation != null
        } ?: error("Expected EmojiSearchViewModel.searchEmoji in $EMOJI_SEARCH_VIEW_MODEL.")

        if (!searchEmoji.callsRuntime("onEmojiSearchExecute")) {
            searchEmoji.addInstructions(
                0,
                "invoke-static {p0, p1}, $HELPER_CLASS->onEmojiSearchExecute(Lcom/google/android/libraries/inputmethod/emoji/EmojiSearchViewModel;Ljava/lang/String;)V",
            )
        }
        check(searchEmoji.callsRuntime("onEmojiSearchExecute")) {
            "EmojiSearchViewModel searchEmoji hook was not installed."
        }

        // Hook 3: EmojiRecentAdapter.updateRecent - ensure recent emojis are available for fallback
        val recentAdapter = mutableClass(EMOJI_RECENT_ADAPTER)
        val updateRecent = recentAdapter.methods.firstOrNull { method ->
            method.name == "updateRecent" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Ljava/util/List;" &&
                method.implementation != null
        } ?: error("Expected EmojiRecentAdapter.updateRecent in $EMOJI_RECENT_ADAPTER.")

        if (!updateRecent.callsRuntime("onEmojiRecentUpdate")) {
            updateRecent.addInstructions(
                0,
                "invoke-static {p0, p1}, $HELPER_CLASS->onEmojiRecentUpdate(Lcom/google/android/libraries/inputmethod/emoji/EmojiRecentAdapter;Ljava/util/List;)V",
            )
        }
        check(updateRecent.callsRuntime("onEmojiRecentUpdate")) {
            "EmojiRecentAdapter updateRecent hook was not installed."
        }
    }
}

@Suppress("unused")
val gboardEmojiSearchFallbackPatch = bytecodePatch(
    name = "Emoji Search Fallback",
    description = "Provides fallback suggestions (recent emojis, popular emojis) when emoji search " +
        "returns no results, ensuring users always have emoji options available.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardEmojiSearchFallbackManifestPatch,
        gboardEmojiSearchFallbackBytecodePatch,
    )
}

private fun MutableMethod.callsRuntime(name: String): Boolean =
    instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == HELPER_CLASS && reference.name == name
    }