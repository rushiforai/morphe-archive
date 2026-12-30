package at.libmatti.morphe.patches.timetree

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import at.libmatti.morphe.patches.shared.Constants.COMPATABILITY_TIMETREE
import at.libmatti.morphe.patches.shared.VerifyIntegrityFingerprint
import at.libmatti.morphe.patches.shared.VerifySignatureMatchesFingerprint

val removeSignatureCheck = patch(name = "Remove Signature Check", default = true) {
    compatibleWith(COMPATABILITY_TIMETREE)
    execute {
        VerifySignatureMatchesFingerprint.method.returnEarly(true)
        VerifyIntegrityFingerprint.method.returnEarly()
    }
}