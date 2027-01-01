package app.win.patches.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.win.patches.shared.Constants.COMPATIBILITY_WIN

// ── Promotional surfaces in WIN 3.2.1 ────────────────────────────────────────
//
// Wheel of Fortune: Home (fragment) and Dashboard (activity) each have a view model that checks
// eligibility, loads the banner, and auto-opens WheelOfFortuneActivity when content arrives.
// Each step is its own coroutine launcher, so the three are skipped in both view models.
// Stories: HomeFragment.initStories hides the row for an empty/null list.
// What's New: BaseActivity.openWhatsNew and ClientActivity.showWhatsNewDialog build the dialog.
// The latter's dismiss listener tells the view model WhatsNewShown when its flag is set, which
// is replayed so the client flow carries on as if the dialog was closed.

private class MethodFingerprint(definingClass: String, name: String, parameters: List<String>) : Fingerprint(
    definingClass = definingClass,
    name = name,
    returnType = "V",
    parameters = parameters,
)

private val WHEEL_VIEW_MODELS = listOf(
    "Lma/inwi/noor/ui/home/HomeViewModel;",
    "Lma/inwi/noor/ui/dashboard/DashboardViewModel;",
)

private val WHEEL_LOADERS = listOf(
    "checkFortuneWheelEligibility" to listOf(),
    "fetchFortuneWheelContent" to listOf(),
    "fetchDashBoardFortuneWheelData" to listOf("Ljava/util/List;"),
)

private const val CLIENT_ACTIVITY = "Lma/inwi/noor/ui/client/ClientActivity;"
private const val CLIENT_VIEW_MODEL = "Lma/inwi/noor/ui/client/ClientViewModel;"

@Suppress("unused")
val hidePromotionsPatch = bytecodePatch(
    name = "Hide Promotions",
    description = "Hides the Wheel of Fortune (banner and pop-up), the stories row on Home and the " +
        "What's New pop-up.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WIN)

    execute {
        WHEEL_VIEW_MODELS.forEach { viewModel ->
            WHEEL_LOADERS.forEach { (name, parameters) ->
                MethodFingerprint(viewModel, name, parameters).method.addInstruction(0, "return-void")
            }
        }

        MethodFingerprint("Lma/inwi/noor/ui/home/HomeFragment;", "initStories", listOf("Ljava/util/List;"))
            .method.addInstruction(0, "const/4 p1, 0x0")

        MethodFingerprint(
            "Lma/inwi/noor/util/BaseActivity;",
            "openWhatsNew",
            listOf("Z", "Lma/inwi/noor/domain/entity/remoteConfig/WhatsNewConfig;", "Z"),
        ).method.addInstruction(0, "return-void")

        MethodFingerprint(
            CLIENT_ACTIVITY,
            "showWhatsNewDialog",
            listOf("Lma/inwi/noor/data/model/WhatsNewToShow;", "Z"),
        ).method.addInstructionsWithLabels(
            0,
            """
                if-eqz p2, :done
                invoke-direct {p0}, $CLIENT_ACTIVITY->getViewModel()$CLIENT_VIEW_MODEL
                move-result-object v0
                sget-object v1, Lma/inwi/noor/ui/client/ClientUiAction${'$'}WhatsNewShown;->INSTANCE:Lma/inwi/noor/ui/client/ClientUiAction${'$'}WhatsNewShown;
                invoke-virtual {v0, v1}, $CLIENT_VIEW_MODEL->onAction(Lma/inwi/noor/ui/client/ClientUiAction;)V
                :done
                return-void
            """,
        )
    }
}
