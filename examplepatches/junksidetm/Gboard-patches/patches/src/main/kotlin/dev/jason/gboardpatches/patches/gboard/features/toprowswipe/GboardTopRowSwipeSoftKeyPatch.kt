package dev.jason.gboardpatches.patches.gboard.features.toprowswipe

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.afterDelegate
import dev.jason.gboardpatches.patches.gboard.shared.beforeDelegate
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val TOP_ROW_SWIPE_PATCH_INCOMING_METADATA_DELEGATE by lazy {
    GboardSoftKeyFamilyFeature.TOP_ROW_SWIPE.beforeDelegate()
}
internal val TOP_ROW_SWIPE_ENTRY_DELEGATE: String
    get() = TOP_ROW_SWIPE_PATCH_INCOMING_METADATA_DELEGATE
internal val TOP_ROW_SWIPE_AFTER_BIND_DELEGATE by lazy {
    GboardSoftKeyFamilyFeature.TOP_ROW_SWIPE.afterDelegate()
}

internal val gboardTopRowSwipeSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Intercept SoftKeyView binding to rewrite top-row key metadata for the custom page state.",
    feature = GboardSoftKeyFamilyFeature.TOP_ROW_SWIPE,
)
