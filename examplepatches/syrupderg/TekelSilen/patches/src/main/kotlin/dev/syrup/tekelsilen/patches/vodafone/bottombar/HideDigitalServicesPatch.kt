package dev.syrup.tekelsilen.patches.vodafone.bottombar

import app.morphe.patcher.patch.bytecodePatch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.FILTERS
import dev.syrup.tekelsilen.patches.vodafone.shared.addInstructionsBeforeReturnObject
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

@Suppress("unused")
val hideDigitalServicesPatch =
    bytecodePatch(
        name = "Hide Dijital servisler",
        description = "Hides the Dijital servisler entry from the Tarife tab.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("hide_digital_services")

            methodOf(
                "Lcom/vodafone/selfservis/core/ui/components/tray/model/BottomNavigationItem;",
                "getSubItems",
            ).addInstructionsBeforeReturnObject { result ->
                """
                    invoke-static { $result }, $FILTERS->trayItems(Ljava/util/List;)Ljava/util/List;
                    move-result-object $result
                """
            }
        }
    }
