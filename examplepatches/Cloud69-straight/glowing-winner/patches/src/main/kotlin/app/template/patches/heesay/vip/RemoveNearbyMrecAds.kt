package app.template.patches.heesay.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val removeNearbyMrecAdsPatch = bytecodePatch(
    name = "Remove Nearby MREC Ads",
    description = "Prevents Nearby adapter from inserting MREC ad rows (and empty gaps) into the grid.",
) {
    compatibleWith(
        Compatibility(
            packageName = "com.blued.international",
            name = "HeeSay",
        )
    )

    execute {
        val targetClass = mutableClassDefByOrNull(
            "Lcom/blued/international/ui/nearby/adapter/o;"
        ) ?: throw PatchException("Nearby adapter class 'o' not found")

        val method = targetClass.methods.firstOrNull {
            it.name == "n" &&
                it.parameterTypes == listOf("Lcom/blued/international/model/BluedBizAdsData;")
        } ?: throw PatchException("adapter.o.n(BluedBizAdsData)V not found")

        method.addInstruction(0, "return-void")
    }
}
