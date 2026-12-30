package app.template.patches.easylauncher.layout

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_EASYLAUNCHER
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** The manifest's `feature_id` of the Shopping page. */
private const val SHOPPING_FEATURE_ID = "shopping"

@Suppress("unused")
val hideSponsoredContentPatch = bytecodePatch(
    name = "Hide sponsored content",
    description = "Hides sponsored links, sponsored articles and the Shopping folder, so the news feed may show few posts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EASYLAUNCHER)

    execute {
        // 1. Every source hands back an empty list. The suspend ones (suggestions, Shopping tiles and
        // categories) may return their result directly instead of suspending, so they do the same.
        // The home screen shows the Shopping folder, and the app drawer its icon, only when there are
        // stores in it; the folder is a fixed view, so no saved home layout is involved.
        listOf(
            SponsoredLinksDataFingerprint,
            SponsoredSitesFingerprint,
            SponsoredPostsArticlesFingerprint,
            SponsoredLinkSuggestionsFingerprint,
            ShoppingTilesFingerprint,
            ShoppingCategoriesFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.addInstructionsChecked(
                0,
                """
                    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                """,
            )
        }

        // 2. The Shopping card in search.
        ShoppingCardIsEnabledFingerprint.method.returnEarly(false)

        // 3. The Shopping search suggestion: the feature list goes on to the next feature. The insert
        // sits behind the null check of the id, in front of the read of the description.
        AppFeatureListFingerprint.method.apply {
            val matches = AppFeatureListFingerprint.instructionMatches
            val nextFeature = matches[0].index
            val index = matches[4].index + 1
            val id = getInstruction<OneRegisterInstruction>(matches[3].index).registerA
            requireNoBranchTargetAt(index, "Shopping feature check")
            val scratch = findFreeRegister(index, id)
            addInstructionsWithLabelsChecked(
                index,
                """
                    const-string v$scratch, "$SHOPPING_FEATURE_ID"
                    invoke-virtual { v$scratch, v$id }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v$scratch
                    if-nez v$scratch, :next_feature
                """,
                ExternalLabel("next_feature", getInstruction(nextFeature)),
            )
        }
    }
}
