package app.x70ny0.patches.opto

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.*

private const val DIDOMI = "Lio/didomi/sdk/Didomi;"
private const val FRAGMENT_ACTIVITY = "Landroidx/fragment/app/FragmentActivity;"

@Suppress("unused")
val removeDidomiConsentPatch = patch(
    name = "Remove Didomi consent screen",
    description = "Skips the Didomi privacy consent and preferences screens, so the app opens " +
        "straight to its content with no consent prompt and no Didomi network traffic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPTO)

    execute {
        // The SDK never starts and never shows any UI.
        noOp(DIDOMI, "initialize", "Landroid/app/Application;", "Lio/didomi/sdk/DidomiInitializeParameters;")
        noOp(DIDOMI, "setupUI", FRAGMENT_ACTIVITY)
        noOp(DIDOMI, "showPreferences", FRAGMENT_ACTIVITY)
        noOp(DIDOMI, "showPreferences", FRAGMENT_ACTIVITY, "Ljava/lang/String;")

        // isError() and isReady() both true send the app down its existing no-notice path.
        returnTrue(DIDOMI, "isError")
        returnTrue(DIDOMI, "isReady")

        // No consent is required, no notice is visible, no user status is collected.
        returnFalse(DIDOMI, "isConsentRequired")
        returnFalse(DIDOMI, "isNoticeVisible")
        returnFalse(DIDOMI, "shouldUserStatusBeCollected")
    }
}
