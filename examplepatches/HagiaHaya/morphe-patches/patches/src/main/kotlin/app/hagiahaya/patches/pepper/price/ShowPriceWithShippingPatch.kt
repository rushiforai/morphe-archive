package app.hagiahaya.patches.pepper.price

import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/PriceWithShippingPatch;"

/**
 * Deals in lists and with their details, as the REST API returns them. Their names are kept,
 * because kotlinx.serialization needs them, and the app reads them through the getters only.
 */
private val THREAD_CLASSES = listOf(
    "Lcom/pepper/network/apirepresentation/ThreadApiRepresentation;",
    "Lcom/pepper/network/apirepresentation/ThreadFullApiRepresentation;",
)

@Suppress("unused")
val showPriceWithShippingPatch = patch(
    name = "Show price with shipping",
    description = "Adds a setting to show the price with shipping next to the shipping costs of deals, " +
        "such as \"+ 9,99zł = 59,98zł\".",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "getShippingCostsDisplay")

        addPatchedFeature("showPriceWithShipping")

        THREAD_CLASSES.forEach { threadClass ->
            GetShippingCostsDisplayFingerprint(threadClass).let {
                // The getter only returns one field, so add free registers to read the fields
                // the extension needs and pass them to it.
                val firstFreeRegister = it.method.implementation!!.registerCount
                val lastFreeRegister = firstFreeRegister + 3
                val (clonedMethod, addedInstructions) = it.method.addFreeRegisters(4)

                clonedMethod.addInstructions(
                    addedInstructions,
                    """
                        iget-object v$firstFreeRegister, p0, $threadClass->shippingCostsDisplay:Ljava/lang/String;
                        iget-object v${firstFreeRegister + 1}, p0, $threadClass->price:Ljava/lang/Double;
                        iget-object v${firstFreeRegister + 2}, p0, $threadClass->shippingCosts:Ljava/lang/Double;
                        iget-object v$lastFreeRegister, p0, $threadClass->priceDisplay:Ljava/lang/String;
                        invoke-static/range { v$firstFreeRegister .. v$lastFreeRegister }, $EXTENSION_CLASS->getShippingCostsDisplay(Ljava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$firstFreeRegister
                        return-object v$firstFreeRegister
                    """
                )
            }
        }
    }
}
