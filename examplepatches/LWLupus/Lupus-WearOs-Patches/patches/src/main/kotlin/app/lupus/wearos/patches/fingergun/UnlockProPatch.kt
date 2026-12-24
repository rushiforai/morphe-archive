package app.lupus.wearos.patches.fingergun

import app.lupus.wearos.patches.shared.Constants.FINGER_GUN
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

/**
 * Entry of `InGamePurchaseProcesser.get_IsLock()` (Unity 6 / IL2CPP ARM32, FingerGun 0.5.1).
 * `MainUI.OnEnable()` calls it exactly once, stores `!IsLock` in the global Pro flag and uses
 * that flag for every `GameModeLevelManager` (via `CanPlayThisGame()` / `SetThisModeVipState()`).
 */
private const val GET_IS_LOCK_SIGNATURE =
    "70 40 2d e9 08 d0 4d e2 2c 51 9f e5 00 40 a0 e1 05 50 8f e0 " +
        "00 00 d5 e5 00 00 50 e3 0d 00 00 1a 18 01 9f e5 00 00 9f e7 73 97 fc eb"

/**
 * Entry of `InGamePurchaseProcesser.CheckIfProductPurchased(string)` (FingerGun 0.5.1).
 * `get_IsLock()` calls this and negates the result, so returning true also yields `IsLock == false`.
 */
private const val CHECK_IF_PRODUCT_PURCHASED_SIGNATURE =
    "70 40 2d e9 18 d0 4d e2 b0 52 9f e5 00 40 a0 e1 05 50 8f e0 " +
        "00 00 d5 e5 00 00 50 e3"

private const val LIBIL2CPP_PATH = "lib/armeabi-v7a/libil2cpp.so"

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock VIP (Pro)",
    description = "Unlocks the one-time VIP purchase in FingerGun-MotionGame. " +
        "The game treats the VIP product as owned, removes the Pro paywall and unlocks all VIP games. " +
        "Requires the armeabi-v7a split that contains libil2cpp.so.",
    default = true,
) {
    compatibleWith(FINGER_GUN)

    execute {
        if (LIBIL2CPP_PATH !in listApkEntries("lib/")) {
            throw PatchException(
                "libil2cpp.so was not found. FingerGun-MotionGame ships its native code in " +
                    "split_config.armeabi_v7a.apk; include that split (or use an .apks/.xapk bundle) when patching."
            )
        }

        val libil2cpp = resourceFile(LIBIL2CPP_PATH)
        val bytes = libil2cpp.readBytes()

        // get_IsLock() -> false: the Pro/VIP flag in MainUI becomes active.
        NativePatcher.patchFunctionReturn(bytes, GET_IS_LOCK_SIGNATURE, 0, "InGamePurchaseProcesser.get_IsLock")
        // CheckIfProductPurchased(productId) -> true: purchase is treated as owned everywhere.
        NativePatcher.patchFunctionReturn(
            bytes,
            CHECK_IF_PRODUCT_PURCHASED_SIGNATURE,
            1,
            "InGamePurchaseProcesser.CheckIfProductPurchased",
        )

        libil2cpp.writeBytes(bytes)
    }
}
