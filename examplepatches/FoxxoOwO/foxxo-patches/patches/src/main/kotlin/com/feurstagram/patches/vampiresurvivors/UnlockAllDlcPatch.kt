package com.feurstagram.patches.vampiresurvivors

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import com.feurstagram.patches.shared.Constants.COMPATIBILITY_VAMPIRESURVIVORS
import java.io.RandomAccessFile

/*
 * Vampire Survivors is an IL2CPP build, so the DLC licensing lives in native code and there is
 * no smali to rewrite. `PurchasingController.GetOwnedDlcTypes()` is the only place the game asks
 * the store which DLC the player owns, and `LicenseManager` copies its result into `OwnedDlc`,
 * which every content gate reads.
 *
 * The method is replaced by a tail branch into `DlcSorting.get_SortedDlcTypes()`, the list the
 * game itself uses to enumerate every DLC, so no store object, Play Billing session or cached
 * receipt is needed. Patching only the first instruction is enough: the rest of the original body
 * stays in place, complete but unreachable.
 *
 * The offsets are absolute file offsets inside the 1.17.129 arm64 `libil2cpp.so`, not RVAs
 * (`file offset = VA - 0x4000`). Any new app version shifts them.
 */

/** `PurchasingController.GetOwnedDlcTypes()`, starts with `stp x30, x25, [sp, #-0x40]!`. */
private val GET_OWNED_DLC_TYPES = "FE67BCA9".toBytes()

/** `b DlcSorting.get_SortedDlcTypes` from `0xAED46E0`: `0x17FF45F8`. */
private val SORTED_DLC_TYPES_BRANCH = "F845FF17".toBytes()

private const val GET_OWNED_DLC_TYPES_OFFSET = 0xAED06E0L

private const val ARM64_LIBRARY = "lib/arm64-v8a/libil2cpp.so"

/** Marks every DLC as owned by redirecting the purchase lookup to the game's full DLC list. */
val unlockAllDlcPatch = resourcePatch(
    name = "Unlock all DLC",
    description = "Unlocks every expansion. The purchase lookup returns the game's own list of " +
        "all DLC, so no store session or receipt is involved. Only the arm64 build is patched. " +
        "Requires the Android 12L+ (API 32) bundle variant of the APK — on APKMirror pick the " +
        "\"Android 12L+\" variant, not the \"Android 7.1+\" one.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VAMPIRESURVIVORS)

    execute {
        forceOwnedDlc()
    }
}

private fun ResourcePatchContext.forceOwnedDlc() {
    if (!listApkEntries("").contains(ARM64_LIBRARY)) {
        throw PatchException("The bundle has no $ARM64_LIBRARY to patch")
    }

    val library = get(ARM64_LIBRARY, true)
    if (!library.exists()) {
        throw PatchException("Could not extract $ARM64_LIBRARY")
    }

    RandomAccessFile(library, "rw").use { file ->
        file.seek(GET_OWNED_DLC_TYPES_OFFSET)
        val original = ByteArray(GET_OWNED_DLC_TYPES.size)
        file.readFully(original)
        if (!original.contentEquals(GET_OWNED_DLC_TYPES)) {
            throw PatchException(
                "Unexpected PurchasingController.GetOwnedDlcTypes prologue ${original.toHex()}; " +
                    "the patch targets version 1.17.129 only",
            )
        }

        file.seek(GET_OWNED_DLC_TYPES_OFFSET)
        file.write(SORTED_DLC_TYPES_BRANCH)
    }
}

private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }

private fun String.toBytes() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
