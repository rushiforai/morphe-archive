package app.godusopp.patches.websankul.misc

import app.godusopp.patches.websankul.shared.Constants
import app.godusopp.patches.websankul.shared.patchMethodInClass
import app.godusopp.patches.websankul.shared.returnBooleanEarly
import app.godusopp.patches.websankul.shared.returnVoidEarly
import app.morphe.patcher.patch.patch

private const val CONFIG_HELPER = "Lcom/appx/core/helper/ConfigHelper;"
private const val MAIN_ACTIVITY = "Lcom/appx/core/activity/MainActivity;"

/**
 * Disables Play Store in-app update prompts (which fail on re-signed builds) and promotional popups.
 */
@Suppress("unused")
val disableUpdatesAndPopupsPatch = patch(
    name = "Disable in-app updates and promo popups",
    description = "Disables Google Play in-app update prompts and promotional popup dialogs.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_WEBSANKUL)

    execute {
        listOf("getInAppUpdate", "getContinuousPopUps").forEach { getter ->
            patchMethodInClass(CONFIG_HELPER, getter, emptyList(), "Z") {
                it.returnBooleanEarly(false)
            }
        }

        patchMethodInClass(MAIN_ACTIVITY, "initInAppUpdate", emptyList(), "V") {
            it.returnVoidEarly()
        }

        listOf("openPopUpDialog", "openPopUpDialogHRanker").forEach { popupMethod ->
            patchMethodInClass(
                MAIN_ACTIVITY,
                popupMethod,
                listOf("Lcom/appx/core/model/PopUpModel;"),
                "V",
            ) { it.returnVoidEarly() }
        }
    }
}
