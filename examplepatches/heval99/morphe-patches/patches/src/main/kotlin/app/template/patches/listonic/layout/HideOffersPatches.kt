// Based on JoFSlash/morphe-patches (GPL-3.0), https://github.com/JoFSlash/morphe-patches:
// patches/src/main/kotlin/app/jofslash/patches/listonic/prompts/HidePromptsPatch.kt,
// patches/src/main/kotlin/app/jofslash/patches/listonic/assistant/HideAssistantSuggestionsPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: re-anchored on 9.27.1, split into separate patches.

package app.template.patches.listonic.layout

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.listonic.shared.composableFingerprint
import app.template.patches.listonic.shared.hideComposable
import app.template.patches.shared.Constants.COMPATIBILITY_LISTONIC

// The partner leaflets card on the lists screen and the leaflet offers widget inside a list.
internal val LeafletsCardFingerprint =
    composableFingerprint("com.l.shared.lists.ui.listoflists.components.LeafletsCardItem (LeafletsCardItem.kt:")
internal val LeafletsOffersWidgetFingerprint = composableFingerprint(
    "com.l.shared.lists.ui.shoppinglist.components.offers.LeafletsOffersWidget (LeafletsOffersWidget.kt:",
)

// The row of Assistant suggestions below a list ("Suggest missing products", "Quick dinner idea").
internal val AssistantSuggestionsFingerprint = composableFingerprint(
    "com.l.shared.ui.aichat.screen.components.AIChatSuggestionsWidget (AIChatSuggestionsWidget.kt:",
)

@Suppress("unused")
val hidePartnerOffersPatch = bytecodePatch(
    name = "Hide partner offers",
    description = "Hides the shop leaflets and partner offers on the lists screen and inside lists.",
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        // Both are drawn by their own composables; only the drawing goes, the data the app loads for
        // them is left alone.
        LeafletsCardFingerprint.hideComposable("Hide partner offers (lists screen card)")
        LeafletsOffersWidgetFingerprint.hideComposable("Hide partner offers (list widget)")
    }
}

@Suppress("unused")
val hideAssistantSuggestionsPatch = bytecodePatch(
    name = "Hide Assistant suggestions",
    description = "Hides the Assistant suggestions below your lists.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        AssistantSuggestionsFingerprint.hideComposable("Hide Assistant suggestions")
    }
}
