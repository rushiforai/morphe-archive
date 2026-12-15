package app.brokenn.patches.zee5.misc

import app.brokenn.patches.zee5.shared.COMPATIBILITY_ZEE5
import app.brokenn.patches.zee5.shared.returnFalse
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch

// Makes the app treat a rooted device as normal by neutralizing the root check.
@Suppress("unused")
val bypassRootDetectionPatch = bytecodePatch(
    name = "Bypass Root Detection",
    description = "Makes the app treat a rooted device as a normal one.",
) {
    compatibleWith(COMPATIBILITY_ZEE5)

    execute {
        Fingerprint(
            definingClass = "Lcom/zee5/framework/storage/information/a;",
            name = "isDeviceRooted",
            parameters = listOf(),
            returnType = "Z",
        ).returnFalse()
    }
}
