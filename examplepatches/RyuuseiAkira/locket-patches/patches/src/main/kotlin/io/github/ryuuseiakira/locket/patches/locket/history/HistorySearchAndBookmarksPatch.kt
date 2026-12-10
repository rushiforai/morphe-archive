// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/HistorySearchAndBookmarksPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / History search, filters & Bookmarks Vault patch (#7, #8)

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_BRAND_ICONS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.containsCallToMethod
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val vectorDrawableSetResourceNameFingerprint = Fingerprint(
    definingClass = "Lcom/klarna/vectordrawable/VectorDrawableManager;",
    name = "setResourceName",
    parameters = listOf("Landroid/widget/ImageView;", "Ljava/lang/String;"),
    returnType = "V",
)

@Suppress("unused")
val historySearchAndBookmarksPatch = patch(
    name = "History search, filters & bookmarks",
    description = "Adds live History search & filters (caption/overlay text, media type, date range, bookmarks) " +
        "affecting both vertical History and 3-column Grid, a Bookmarks Vault saving full captions & multi-overlays " +
        "with caption-pill photo export and offline cached photo & video backups, native Bookmarks feed mode with " +
        "live expired/offline snapshot merge and translucent Bookmarks / Search mode indicators, a toggleable " +
        "translucent Quick-Action Pill (on History moments and the Camera viewfinder) with Bookmark (tap to save, hold for Bookmarks Feed), " +
        "Search, and Confirm VIP actions, and a sorted Custom category (Bookmark/Saved, Bookmarks Vault, Search) in the " +
        "History Share & overflow menus. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(Constants.CATEGORY_FEED_PRIVACY)
    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HISTORY_SEARCH_FILTER)
        markFeatureAppliedInMainApplication(PatchFeatureId.BOOKMARKS_VAULT)

        applyPatchDefaultInMainApplication(PatchOptionId.SHOW_MOMENT_ACTION_PILL, "true")
        applyPatchDefaultInMainApplication(PatchOptionId.PILL_SHOW_BOOKMARK_ICON, "true")
        applyPatchDefaultInMainApplication(PatchOptionId.PILL_SHOW_SEARCH_ICON, "true")
        applyPatchDefaultInMainApplication(PatchOptionId.PILL_SHOW_VIP_ICON, "true")

        val setResourceNameMethod = vectorDrawableSetResourceNameFingerprint.method
        if (!setResourceNameMethod.containsCallToMethod(LOCKET_BRAND_ICONS_CLASS, "resolveVectorResourceName")) {
            setResourceNameMethod.addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p2}, $LOCKET_BRAND_ICONS_CLASS->resolveVectorResourceName(Landroid/widget/ImageView;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p2
                """.trimIndent(),
            )
        }

        queueBundleMutations(
            "History search, filters & bookmarks",
            HermesMutation.CommandChannel,
            HermesMutation.FriendDirectorySync,
            HermesMutation.HistorySearchFilter(
                configKey = "filteredHistory",
                bookmarksKey = "bookmarks",
            ),
            HermesMutation.BookmarksVault(
                configKey = "bookmark",
                uidMapKey = "bookmarks",
                searchConfigKey = "filteredHistory",
            ),
        )
    }
}
