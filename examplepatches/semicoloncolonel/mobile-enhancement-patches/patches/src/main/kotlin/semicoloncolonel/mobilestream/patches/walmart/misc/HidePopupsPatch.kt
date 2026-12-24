package semicoloncolonel.mobilestream.patches.walmart.misc

import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.walmart.shared.filterWalmartTempoModules
import semicoloncolonel.mobilestream.patches.walmart.shared.forceWalmartFlagsOff

// ─────────────────────────────────────────────────────────────────────────────
// Hide pop-ups.
//
// Walmart 26.42.2:
//
//   Flags        thank-you surveys and review requests, the thank-you
//                notification banner, the upgrade nudges, the home, cart,
//                search, and Services pharmacy tooltips and coach marks,
//                the holiday splash,
//                and the Qualtrics and help surveys. The keys in
//                ShoppingAdsFilter.isWalmartPopupKey read as off.
//   Nudges       sign-in, write-a-review, and survey nudges that arrive as
//                Tempo modules are dropped from the page.
//   Feedback     the "We'd love to hear what you think! Give feedback" row
//                on item, list, and content pages. Its view state is always
//                built with isEnabled false, and the row collapses.
//   Notification prompt
//                the "Get order and savings updates" sheet that asks for
//                notification access once after install. RootActivity queues
//                it as the in-app message "Post_Notifications_BottomSheet";
//                the observer that queues it returns at once. Notifications
//                can still be turned on in Android's settings, and the
//                thank-you page's own opt-in is not touched.
//   Aisle tooltip
//                "Tap to view aisle location on store map" on list rows, a
//                callout sent through the in-app message queue. The queue's
//                show method returns a stand-in id for it, as Walmart does
//                when callouts are off. Callouts opened from an info icon
//                still show.
//   Store mode banner
//                "Shop smarter with store mode" at the bottom of the store
//                map. Its view data has a hide flag, set when bit 0 of the
//                constructor's defaults mask is clear, as Walmart does once
//                store mode is on. The bit is cleared at entry.
// ─────────────────────────────────────────────────────────────────────────────

// The RootActivity observer that queues the notification permission sheet.
internal object NotificationPromptQueueFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("Post_Notifications_BottomSheet"),
)

// The in-app message queue's show method, (message) -> message id. Its name
// changes per build (g1 in 26.38, c1 in 26.42.3).
internal object InAppMessageShowFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    custom = { method, classDef ->
        classDef.type.startsWith("Lglass/platform/inappmessaging/") &&
            !classDef.type.startsWith("Lglass/platform/inappmessaging/api/") &&
            method.implementation != null &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString().startsWith("Lglass/platform/inappmessaging/api/")
    },
)

// The store map's nudge banner view data (NudgeBannerViewData).
internal object StoreMapNudgeBannerFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/instoremaps/model/g;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lcom/walmart/glass/instoremaps/model/b;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ldesign/foundation/utils/drawable/a;",
        "Lkotlin/jvm/functions/Function0;",
        "I",
    ),
)

internal object FeedbackViewStateFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/tempo/shared/component/feedback/viewstate/a;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z"),
)

// Part of hidePromptsAndPopupsPatch: runs only when its "popUps" option is on.
internal val hidePopupsPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        if (!isOptionOn(hidePromptsAndPopupsPatch, "popUps")) return@execute
        forceWalmartFlagsOff("isWalmartPopupKey")
        filterWalmartTempoModules("walmartNagModules")
        FeedbackViewStateFingerprint.method.addInstructions(0, "const/4 p1, 0x0")
        NotificationPromptQueueFingerprint.method.addInstructions(
            0,
            "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0",
        )
        StoreMapNudgeBannerFingerprint.method.addInstructions(0, "and-int/lit8 p6, p6, -0x2")
        InAppMessageShowFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, Lsemicoloncolonel/mobilestream/extension/walmart/WalmartCallouts;->skip(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :msp_show_message
                return-object v0
                :msp_show_message
                nop
            """,
        )
    }
}
