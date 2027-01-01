package app.win.patches.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.win.patches.shared.Constants.COMPATIBILITY_WIN

// ── Remote Config gates in WIN 3.2.1 ─────────────────────────────────────────
//
// Force update: Guest/Client view models read ForceUpdateRequiredRemoteConfigLocal, BaseActivity
// reads ForceUpdateRequired; the data-layer ForceUpdateRequiredRemoteConfig carries the same flag.
// Maintenance: every screen (Guest, Client, BaseActivity) decides from MaintenanceCheckModel:
// isForceMaintenance, or a start/end window that needs a non-null start time.

private class GetterFingerprint(definingClass: String, name: String, returnType: String) : Fingerprint(
    definingClass = definingClass,
    name = name,
    returnType = returnType,
    parameters = listOf(),
)

private const val MAINTENANCE_MODEL = "Lma/inwi/noor/domain/entity/MaintenanceCheckModel;"

private val GETTERS = listOf(
    GetterFingerprint("Lma/inwi/noor/core/model/remoteconfig/ForceUpdateRequiredRemoteConfigLocal;", "getEnabled", "Z"),
    GetterFingerprint("Lma/inwi/noor/data/model/remoteconfig/ForceUpdateRequiredRemoteConfig;", "getEnabled", "Z"),
    GetterFingerprint("Lma/inwi/noor/domain/entity/remoteConfig/ForceUpdateRequired;", "getEnabled", "Z"),
    GetterFingerprint(MAINTENANCE_MODEL, "isForceMaintenance", "Z"),
    GetterFingerprint(MAINTENANCE_MODEL, "getMaintenanceStartTime", "Lorg/joda/time/DateTime;"),
)

@Suppress("unused")
val skipUpdateAndMaintenancePatch = bytecodePatch(
    name = "Skip Update & Maintenance Screens",
    description = "Stops the app from locking you out behind the forced update screen or the " +
        "maintenance screen that WIN turns on remotely.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WIN)

    execute {
        GETTERS.forEach { fingerprint ->
            val ret = if (fingerprint.returnType == "Z") "return p0" else "return-object p0"
            fingerprint.method.addInstructions(
                0,
                """
                    const/4 p0, 0x0
                    $ret
                """,
            )
        }
    }
}
