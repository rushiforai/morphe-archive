package dev.syrup.tekelsilen.patches.vodafone.home

import app.morphe.patcher.patch.bytecodePatch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.addInstructionsBeforeReturn
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

@Suppress("unused")
val wheelOnHomePatch =
    bytecodePatch(
        name = "Hediye Çarkı on home screen",
        description = "Adds a card that opens Hediye Çarkı to the right of the bill. Only for postpaid lines.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("wheel_on_home")

            methodOf(POSTPAID_BILL, "<init>").addInstructionsBeforeReturn(
                "invoke-static/range { p0 .. p0 }, " +
                    "Ldev/syrup/tekelsilen/extension/WheelCard;->add(Landroid/view/ViewGroup;)V",
            )
        }
    }
