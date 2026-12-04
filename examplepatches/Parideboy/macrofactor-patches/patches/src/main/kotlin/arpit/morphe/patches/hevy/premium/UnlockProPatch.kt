package arpit.morphe.patches.hevy.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.hevy.shared.COMPATIBILITY_HEVY

/**
 * Unlocks Hevy's Pro features that are computed on the device: unlimited routines, the full
 * exercise/analytics views and the rest of the local Pro surface.
 *
 * Hevy is React Native and keeps Pro in Hermes bytecode, so there is no DEX to hook. The gate is
 * `HevyProStore.isWithinProOfflineGracePeriod`, one of the two sources the store's `isPro` getter
 * accepts, so forcing it to `true` puts the store in the offline-Pro state Hevy already supports
 * instead of faking a paid subscription. The getter is located at patch time by [HermesBundle]:
 * string ids, bytecode offsets and opcodes are all read off the bundle, so no Hevy version is
 * pinned here and an unexpected bundle fails the patch instead of corrupting it.
 *
 * Everything Hevy serves only to paying accounts (cloud sync, live workout sharing, server-side
 * analytics) still requires a real subscription.
 */
@Suppress("unused")
val unlockProPatch = rawResourcePatch(
    name = "Unlock Pro",
    description = "Unlocks Hevy's Pro features that run on the device, like unlimited routines and " +
        "advanced workout analytics, by forcing the Pro store's offline grace-period flag. Features " +
        "Hevy serves only to subscribed accounts can still stay locked.",
) {
    compatibleWith(COMPATIBILITY_HEVY)

    execute {
        val bundlePath = "assets/index.android.bundle"
        val bundle = get(bundlePath)
        if (!bundle.exists()) {
            throw PatchException(
                "$bundlePath is missing from the APK. Apply this to the base APK of an installed Hevy " +
                    "(the Hermes bundle lives in the base split; split configs never contain it).",
            )
        }

        val bytes = bundle.readBytes()
        val hermes = HermesBundle(bytes)
        val prologue = hermes.legacyPrologueOffset() ?: hermes.prologueOffset()
        val override = hermes.returnTrue()

        // The getter is short and its whole body stays valid: only the first instructions are
        // replaced, the rest becomes unreachable but unchanged, so the bundle keeps its length.
        for (i in override.indices) bytes[prologue + i] = override[i]
        bundle.writeBytes(bytes)
    }
}
