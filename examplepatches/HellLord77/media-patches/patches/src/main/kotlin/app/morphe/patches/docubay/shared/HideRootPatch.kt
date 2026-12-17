package app.morphe.patches.docubay.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.docubay.shared.Constants.COMPATIBILITY_DOCUBAY

@Suppress("unused")
val hideRootPatch =
    patch(
        name = "Hide root",
        description = "Hides device root status.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_DOCUBAY)

        execute {
            Fingerprint(
                filters = listOf(methodCall(XposedBridgeFingerprint.matchSingle().originalMethod)),
            ).matchSingle().method.returnEarly(
                false,
            )
        }
    }
