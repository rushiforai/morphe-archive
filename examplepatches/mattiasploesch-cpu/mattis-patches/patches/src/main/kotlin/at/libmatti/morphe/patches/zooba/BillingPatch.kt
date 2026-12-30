package at.libmatti.morphe.patches.zooba

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import at.libmatti.morphe.patches.shared.Constants.COMPATABILITY_ZOOBA

val billingPatch = patch(name = "Billing", description = "Gives a paid subscription", default = true) {
    compatibleWith(COMPATABILITY_ZOOBA)
    execute {
        IsSignatureValidFingerprint.method.returnEarly(true)
    }
}