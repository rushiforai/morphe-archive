package at.libmatti.morphe.patches.sherlock

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import at.libmatti.morphe.patches.shared.Constants.SHERLOCK_COMPATIBILITY

val removeAdsPatch = patch(name = "Remove Ads", description = "Makes the user feel better", default = true) {
    compatibleWith(SHERLOCK_COMPATIBILITY)
    execute {
        /*val method = SherlockAdsLoadFingerprint.originalMethod

        println("Billing method: ${method.name}")
        println("Class: ${method.definingClass}")
        println("Return type: ${method.returnType}")
        println("Parameters: ${method.parameters}")*/
        SherlockAdsLoadFingerprint.method.returnEarly()
    }
}