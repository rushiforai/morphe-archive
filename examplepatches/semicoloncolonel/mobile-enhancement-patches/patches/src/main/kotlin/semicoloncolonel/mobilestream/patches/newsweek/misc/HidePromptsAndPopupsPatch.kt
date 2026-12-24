package semicoloncolonel.mobilestream.patches.newsweek.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import semicoloncolonel.mobilestream.patches.newsweek.shared.BOLT
import semicoloncolonel.mobilestream.patches.newsweek.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.blockPlayReviewSheet
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// The app's prompts and pop-ups in Newsweek 9.3, one option each.
//
// Rating prompt: Pugpig's ReviewManager opens Google Play's review sheet after
//   ten minutes of reading, at least three days after install. The shared
//   blocker skips the sheet, as Play does when it decides not to show it.
// Notification prompt: AnalyticsDispatcher.countScreenForPushRequest asks for
//   the notification permission on the third screen after onboarding. It now
//   returns at once. The app's pushpermissions links, which you tap, still ask.
// Screenshot share sheet: ContentGroupFragment.registerScreenshotObserver
//   opens the share sheet when you take a screenshot of an article. It is no
//   longer registered, so the app is not told about screenshots either.
// Marketing pop-ups: OneSignal in-app messages are paused once OneSignal is
//   set up. Push notifications are not affected.

private const val DISPATCHER = "${BOLT}net/analytics/AnalyticsDispatcher;"
private const val CONTENT_GROUP = "${BOLT}ui/fragment/ContentGroupFragment;"
private const val ONESIGNAL = "${BOLT}modules/AnalyticsOneSignal;"
private const val IAM = "Lcom/onesignal/inAppMessages/IInAppMessagesManager;"

@Suppress("unused")
val hidePromptsAndPopupsPatch: BytecodePatch = bytecodePatch(
    name = "Hide prompts and pop-ups",
    description = "Hides the prompts and pop-ups you choose in the patch options.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    booleanOption(
        key = "rating",
        default = true,
        title = "Rating prompt",
        description = "Stops Google Play's rate-this-app sheet.",
    )
    booleanOption(
        key = "notifications",
        default = true,
        title = "Notification prompt",
        description = "Stops the app from asking for the notification permission on its own. " +
            "A link in the app that asks you to turn on notifications still works.",
    )
    booleanOption(
        key = "screenshotShare",
        default = true,
        title = "Screenshot share sheet",
        description = "Stops the share sheet that opens when you take a screenshot of an article.",
    )
    booleanOption(
        key = "marketingPopUps",
        default = true,
        title = "Marketing pop-ups",
        description = "Stops OneSignal in-app messages, but not push notifications or the paywall.",
    )

    execute {
        if (isOptionOn(hidePromptsAndPopupsPatch, "rating")) {
            if (blockPlayReviewSheet() == 0) throw PatchException("Newsweek review sheet not found")
        }

        if (isOptionOn(hidePromptsAndPopupsPatch, "notifications")) {
            val count = forEachMatchingMethod(
                { it.type == DISPATCHER },
                { it.name == "countScreenForPushRequest" && it.parameterTypes.isEmpty() },
            ) { it.returnEarly("return-void") }
            if (count != 1) throw PatchException("Newsweek notification prompt not found")
        }

        if (isOptionOn(hidePromptsAndPopupsPatch, "screenshotShare")) {
            val count = forEachMatchingMethod(
                { it.type == CONTENT_GROUP },
                { it.name == "registerScreenshotObserver" && it.parameterTypes.isEmpty() },
            ) { it.returnEarly("return-void") }
            if (count != 1) throw PatchException("Newsweek screenshot observer not found")
        }

        if (isOptionOn(hidePromptsAndPopupsPatch, "marketingPopUps")) {
            // Pause in-app messages at the end of the constructor, after
            // OneSignal.initWithContext. The constructor has one local, v0;
            // p1 and p2 are free by then.
            val count = forEachMatchingMethod(
                { it.type == ONESIGNAL },
                { it.name == "<init>" && it.implementation != null },
            ) { method ->
                val instructions = method.implementation!!.instructions.toList()
                val last = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                if (last < 0) throw PatchException("Newsweek OneSignal setup has no return")
                method.addInstructions(
                    last,
                    """
                        invoke-static {}, Lcom/onesignal/OneSignal;->getInAppMessages()$IAM
                        move-result-object p1
                        const/4 p2, 0x1
                        invoke-interface {p1, p2}, $IAM->setPaused(Z)V
                    """.trimIndent(),
                )
            }
            if (count != 1) throw PatchException("Newsweek OneSignal setup not found")
        }
    }
}
