package app.morphe.patches.instagram.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly

private object ProfileIconIncludedFingerprint : Fingerprint(
    definingClass = INSTAGRAM_LAYOUT_EXTENSION_CLASS,
    name = "isProfileIconPatchIncluded",
    returnType = "Z",
    parameters = listOf(),
)

private object SwapProfileIconDefaultFingerprint : Fingerprint(
    definingClass = INSTAGRAM_LAYOUT_EXTENSION_CLASS,
    name = "defaultSwapProfileIcon",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val replaceProfilePhotoWithIconPatch = patch(
    name = "Replace profile photo with icon",
    description = "Replaces your profile photo and circular border ring on Instagram's bottom tab bar with a crisp vector person silhouette (outlined when unselected, filled when selected) matching sibling tab icon sizes and GlassTabBar / AccentTheme colors.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM_ANY)
    extendWith("extensions/iglayout.mpe")

    val swapProfilePhotoIcon by stringOption(
        key = "swapProfilePhotoIcon",
        default = "true",
        values = FEATURE_TOGGLE_VALUES,
        title = "Enabled by default",
        description = "Whether the vector profile icon replaces your profile photo by default. Can also be toggled live inside HushGram Settings > Tab bar.",
    ) {
        it == null || FEATURE_TOGGLE_VALUES.containsValue(it)
    }

    finalize {
        val initialSwapProfile = swapProfilePhotoIcon != "false"

        ProfileIconIncludedFingerprint.clearMatch()
        ProfileIconIncludedFingerprint.method.returnEarly(true)

        SwapProfileIconDefaultFingerprint.clearMatch()
        SwapProfileIconDefaultFingerprint.method.returnEarly(initialSwapProfile)

        hookInstagramLifecycleIfNeeded("Replace profile photo with icon")
        hookHushgramTabBarCategoryIfNeeded()
    }
}
