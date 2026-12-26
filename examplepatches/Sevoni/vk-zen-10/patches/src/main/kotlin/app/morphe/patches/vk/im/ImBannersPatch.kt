package app.morphe.patches.vk.im

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vk.shared.Constants.COMPATIBILITY_VK

private const val EXTENSION_CLASS = "Lapp/morphe/extension/vk/im/ImBannerFilter;"

internal object AsyncAdapterSetItemsFingerprint : Fingerprint(
    custom = { _, classDef ->
        classDef.sourceFile == "AsyncDiffUtilDelegationAdapter.kt" && !classDef.type.contains("\$")
    },
    name = "setItems",
    returnType = "V",
    parameters = listOf("Ljava/util/List;")
)

// AsyncDiffUtilDelegationAdapter submit list with result callback (f1 in 10.0, F1 in 10.4)
internal object AsyncAdapterSubmitListFingerprint : Fingerprint(
    custom = { _, classDef ->
        classDef.sourceFile == "AsyncDiffUtilDelegationAdapter.kt" && !classDef.type.contains("\$")
    },
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "L")
)

/**
 * Removes promo/info banners at the top of the chat list (InfoBar like "Подарок ко Дню хоккея",
 * friends birthday banners, midscreen banners, promo links).
 */
@Suppress("unused")
val imBannersPatch = bytecodePatch(
    name = "Hide chat list banners",
    description = "Removes promotional and info banners above the chat list (for example " +
        "\"Подарок ко Дню хоккея\", friends birthday banners, promo links and midscreen banners).",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK)

    extendWith("extensions/extension.mpe")

    execute {
        AsyncAdapterSetItemsFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->filterItems(Ljava/util/List;)Ljava/util/List;
                    move-result-object p1
                """
            )
        }

        AsyncAdapterSubmitListFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->filterItems(Ljava/util/List;)Ljava/util/List;
                    move-result-object p1
                """
            )
        }
    }
}
