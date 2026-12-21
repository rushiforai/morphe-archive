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

private const val EMOJI_FREQUENT_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.emoji_frequent"

/**
 * Gboard's emoji panel frequent section. The hook improves the display of frequently used emojis
 * by ensuring better rendering and ordering in the emoji picker.
 */
private const val EMOJI_FREQUENT_ADAPTER = "Lcom/google/android/libraries/inputmethod/emoji/EmojiFrequentAdapter;"
private const val ON_BIND_VIEW_HOLDER_SIG = "(Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;I)V"

/**
 * EmojiPagerAdapter handles paging in the emoji panel. The hook ensures frequent emojis
 * are properly loaded and displayed.
 */
private const val EMOJI_PAGER_ADAPTER = "Lcom/google/android/libraries/inputmethod/emoji/EmojiPagerAdapter;"
private const val GET_ITEM_SIG = "(I)Ljava/lang/Object;"

/**
 * EmojiCategoryView manages the emoji category grid. The hook enhances frequent emoji display.
 */
private const val EMOJI_CATEGORY_VIEW = "Lcom/google/android/libraries/inputmethod/emoji/EmojiCategoryView;"
private const val ON_MEASURE_SIG = "(II)V"

private const val HELPER_CLASS =
    "Ldev/jason/gboardpatches/extension/emojienhancements/EmojiEnhancementsRuntime;"

/**
 * Declares the feature marker for the Emoji Frequent patch.
 */
internal val gboardEmojiFrequentManifestPatch = resourcePatch(
    description = "Mark the Emoji Frequent enhancement feature.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize {
        applyFeatureMarker(EMOJI_FREQUENT_FEATURE_MARKER)
    }
}

/**
 * Bytecode hooks for Emoji Frequent panel improvements.
 * Improves frequent emoji display in the emoji picker.
 */
internal val gboardEmojiFrequentBytecodePatch = bytecodePatch(
    description = "Improve frequent emoji panel display: better rendering, ordering, and loading.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        if (listOf(EMOJI_FREQUENT_ADAPTER, EMOJI_PAGER_ADAPTER, EMOJI_CATEGORY_VIEW)
                .any { mutableClassDefByOrNull(it) == null }) return@execute
        // Hook 1: EmojiFrequentAdapter.onBindViewHolder - enhance frequent emoji binding
        val frequentAdapter = mutableClass(EMOJI_FREQUENT_ADAPTER)
        val onBindViewHolder = frequentAdapter.methods.firstOrNull { method ->
            method.name == "onBindViewHolder" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;" &&
                method.parameterTypes[1].toString() == "I" &&
                method.implementation != null
        } ?: error("Expected EmojiFrequentAdapter.onBindViewHolder in $EMOJI_FREQUENT_ADAPTER.")

        if (!onBindViewHolder.callsRuntime("onFrequentEmojiBind")) {
            onBindViewHolder.addInstructions(
                0,
                "invoke-static {p1, p2}, $HELPER_CLASS->onFrequentEmojiBind(Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;I)V",
            )
        }
        check(onBindViewHolder.callsRuntime("onFrequentEmojiBind")) {
            "EmojiFrequentAdapter onBindViewHolder hook was not installed."
        }

        // Hook 2: EmojiPagerAdapter.getItem - ensure frequent emojis are properly paged
        val pagerAdapter = mutableClass(EMOJI_PAGER_ADAPTER)
        val getItem = pagerAdapter.methods.firstOrNull { method ->
            method.name == "getItem" &&
                method.returnType == "Ljava/lang/Object;" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "I" &&
                method.implementation != null
        } ?: error("Expected EmojiPagerAdapter.getItem in $EMOJI_PAGER_ADAPTER.")

        if (!getItem.callsRuntime("onEmojiPageItem")) {
            val returnIndex = getItem.instructions.indexOfFirst { it.opcode.name == "ARETURN" }
            check(returnIndex >= 0) {
                "EmojiPagerAdapter.getItem does not have an ARETURN instruction."
            }
            getItem.addInstructions(
                returnIndex,
                "invoke-static {p0, p1}, $HELPER_CLASS->onEmojiPageItem(Lcom/google/android/libraries/inputmethod/emoji/EmojiPagerAdapter;I)Ljava/lang/Object;",
            )
        }
        check(getItem.callsRuntime("onEmojiPageItem")) {
            "EmojiPagerAdapter getItem hook was not installed."
        }

        // Hook 3: EmojiCategoryView.onMeasure - enhance category view measurement for frequent emojis
        val categoryView = mutableClass(EMOJI_CATEGORY_VIEW)
        val onMeasure = categoryView.methods.firstOrNull { method ->
            method.name == "onMeasure" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == "I" &&
                method.parameterTypes[1].toString() == "I" &&
                method.implementation != null
        } ?: error("Expected EmojiCategoryView.onMeasure in $EMOJI_CATEGORY_VIEW.")

        if (!onMeasure.callsRuntime("onEmojiCategoryMeasure")) {
            onMeasure.addInstructions(
                0,
                "invoke-static {p0, p1, p2}, $HELPER_CLASS->onEmojiCategoryMeasure(Landroid/view/View;II)V",
            )
        }
        check(onMeasure.callsRuntime("onEmojiCategoryMeasure")) {
            "EmojiCategoryView onMeasure hook was not installed."
        }
    }
}

@Suppress("unused")
val gboardEmojiFrequentPatch = bytecodePatch(
    name = "Emoji Frequent Enhancements",
    description = "Improves the frequent emoji panel in Gboard's emoji picker with better rendering, " +
        "ordering, and loading of frequently used emojis.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardEmojiFrequentManifestPatch,
        gboardEmojiFrequentBytecodePatch,
    )
}

private fun MutableMethod.callsRuntime(name: String): Boolean =
    instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == HELPER_CLASS && reference.name == name
    }