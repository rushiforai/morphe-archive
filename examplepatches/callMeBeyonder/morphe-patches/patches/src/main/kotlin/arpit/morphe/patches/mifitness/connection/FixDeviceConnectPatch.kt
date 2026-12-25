package arpit.morphe.patches.mifitness.connection

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.mifitness.shared.Constants.COMPATIBILITY_MIFITNESS
import arpit.morphe.util.requireSideload

/**
 * Forces Mi Fitness to use its bundled local wear-core instead of the external
 * `com.xiaomi.mi_connect_service` ("Lyra") system service, restoring the Device tab
 * Connect button on re-signed builds.
 *
 * Standard non-root re-signed sideload installs only (`requireSideload`): the patch is
 * unavailable for root mount installs. Signature-gated Xiaomi system services (account
 * token/profile avatar, system Mi Connect service) remain unavailable under non-root
 * re-signing; this bundled local core is what keeps band Connect working without root.
 *
 * The app is re-signed with the Morphe certificate, so the remote Xiaomi system app's
 * `PermissionChecker.checkCert("com.xiaomi.wearable")` whitelist rejects the caller
 * with `SecurityException: ---------` (device logcat: `PermissionChecker: checkCert()
 * called com.xiaomi.wearable` / `org ...SecurityException: ---------` in
 * `com.xiaomi.wearable.core.b$a$a.getMiWearCoreBinder`). Because
 * `RemoteServiceConnector` never obtains the remote binder,
 * `MiWearCoreClient.addDeviceInfo` skips `coreServiceMap.put(did, ...)` and every
 * `connect(did)` logs `coreService = null` and returns without touching BLE.
 *
 * `CoreExtKt.useRemoteService()` is the single switch between the remote service and
 * the local `IMiWearCoreImpl`; it is consulted only by the role-3 and role-1 branches
 * of `MiWearCoreClient.init(...)` (`classes11/.../MiWearCoreClient.smali:3771` and
 * `:3837`). Early-returning `false` from it routes `init` through
 * `runningAsIndependent(...)`, which sets the local core as the active implementation
 * and lets `addDeviceInfo` populate `coreServiceMap` with the bundled local
 * `IMiWearCoreImpl` (no certificate check is enforced on this path). The remote
 * `com.xiaomi.mi_connect_service` handshake is never attempted, so connecting and
 * syncing devices (and the add-device flow, which runs through the same
 * `IMiWearCoreClient` machinery) work without the system service.
 *
 * Scope note: this switches all device operations in the `:device` process to the
 * bundled local core (the app's supported mode when Lyra is unavailable). The patch
 * changes one boolean method and leaves the existing patch set untouched.
 */
@Suppress("unused")
val fixDeviceConnectPatch = bytecodePatch(
    name = "Fix device connection (local core)",
    description = "Forces the app's bundled local wear-core instead of the remote " +
        "com.xiaomi.mi_connect_service system service, which rejects the re-signed " +
        "build's signature and leaves the Device tab Connect button a silent no-op. " +
        "For standard non-root re-signed installs only (unavailable on root mount " +
        "installs); signature-gated Xiaomi account and system services remain unavailable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MIFITNESS)

    // Standard non-root re-signed sideload only; never offered for root mount installs.
    availability(requireSideload)

    execute {
        // `CoreExtKt.useRemoteService()Z` (`.registers 6`) normally returns true only
        // when remote support, Lyra enablement and Lyra permission are all present.
        // Returning false at entry selects the local `IMiWearCoreImpl` path.
        MiWearCoreUseRemoteServiceFingerprint.method.returnEarly(false)
    }
}
