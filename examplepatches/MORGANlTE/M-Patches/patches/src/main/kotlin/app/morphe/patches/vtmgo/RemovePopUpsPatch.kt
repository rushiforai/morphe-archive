package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

@Suppress("unused")
val removePopUpsPatch = patch(
    name = "Remove pop-ups",
    description = "Removes the \"Mis niks van je favoriete programma's\" screen at startup " +
            "(the one with \"Dit doe ik later\") and promotional pop-ups that VTM can " +
            "switch on remotely. The normal login screens are left alone."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)

    execute {
        // 1) Start-up sequence step for the push-permission screen. It emits
        //    Action.RequestNotificationPermission when
        //    PushHelper.pushNotificationState.shouldRequestPermission is set and then
        //    waits for the onboarding screen to complete. Returning Unit immediately
        //    skips both the screen and the wait; the sequence continues with the
        //    privacy gate. The notifications entry in Settings still opens it.
        //    Suspend function, so return the Unit object (return-void would fail
        //    dex verification).
        EnsureRequestPushNotificationPermissionFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """
        )

        // 2) Marketing overlays are pop-up screens the storefront config pushes at the
        //    app (promo's, campaigns). No-op the mobile navigator entry point so they
        //    never open; nothing else consumes the call.
        MobileNavigateToMarketingPopUpFingerprint.method.addInstruction(0, "return-void")
    }
}
