package app.zdrgon.patches.steeltools.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.steeltools.shared.Constants.COMPATIBILITY_STEEL_TOOLS

/**
 * Unlocks Pro and Max in Steel Tools (Fabora) 1.0.23.
 *
 * Derived 2026-12-07. See
 * ~/workspace/checklist-sweep/steel-tools/RECON.md for the full recon.
 *
 * Why a raw bundle patch: Steel Tools is an Expo / React Native app. All of
 * its own logic is Hermes bytecode in assets/index.android.bundle; there is
 * no dex entitlement reader. The app's whole entitlement flow funnels
 * through two small local reader functions in that bundle:
 *
 *   isEntitled(customerInfo)     -> !!info.entitlements.active["pro"]
 *                                   || !!info.entitlements.active["max"]
 *   isMaxEntitled(customerInfo)  -> !!info.entitlements.active["max"]
 *
 * EntitlementProvider's CustomerInfo callback (bundle function #21114) calls
 * exactly these two (plus activePro, which only extracts display fields),
 * stores the results in React state, and every feature gate in the app reads
 * that state through the usePro() context hook (40 references in the
 * bundle). Pinning the two readers to `return true` is the same move as
 * Matsen's shipped dex reader pins (Echo / Moises / Roku): pin the app's own
 * local reader, never touch Billing, RevenueCat, or any server data.
 *
 * The byte edit follows the rawResourcePatch byte-signature precedent:
 * Matsen's own Smashy Road 2 "Unlock All Slot Machines" (rawResourcePatch
 * over libil2cpp.so) and Hooman's Cronometer "Unlock Gold" / Finch
 * "Unlock Plus" (rawResourcePatch over libapp.so) — find a unique byte
 * signature, overwrite at a fixed offset inside it, abort unless the match
 * count is exactly 1.
 *
 * Hermes details (bytecode version 98, verified against this exact bundle):
 * function bytecode starts exactly at the function-table offset (no inline
 * header). LoadConstTrue r0 = 95 00, Ret r0 = 76 00 — attested by the
 * bundle's own 4-byte `storageAvailable` function (95 00 76 00) at
 * 0x010f53fd. Overwriting the first 4 bytes of each reader with
 * LoadConstTrue r0 / Ret r0 leaves the rest of the function as dead bytes;
 * Hermes functions are length-delimited in the function table.
 *
 *   isMaxEntitled  @ bundle offset 0x011a310f, 69 bytes, function #10885
 *   isEntitled     @ bundle offset 0x011a3154, 131 bytes, function #10886
 *
 * Both 16-byte entry signatures occur exactly once in the 25,816,052-byte
 * bundle (verified 2026-12-07; local byte-apply test changed exactly 8
 * bytes, at the two entries only — work/bytepatch_test.txt).
 *
 * Honest limits: Pro/Max tools that run on Fabora/RevenueCat servers (the
 * Max photo-read features, up to 100 reads/month) still talk to those
 * servers and may not work; everything that runs on-device (the ~20 locked
 * calculators/tools) gates only on these readers. PairIP is the LIGHT
 * licensecheck variant — the companion "Bypass PairIP license check" patch
 * must be applied with this one or a re-signed build will not launch.
 */

private val IS_ENTITLED_SIGNATURE = byteArrayOf(
    0x34, 0x05, 0x00, 0x89.toByte(), 0x06, 0x01, 0x94.toByte(), 0x01,
    0x16, 0x00, 0x06, 0x01, 0x93.toByte(), 0x04, 0xB0.toByte(), 0x2F,
)

private val IS_MAX_ENTITLED_SIGNATURE = byteArrayOf(
    0x89.toByte(), 0x04, 0x01, 0x94.toByte(), 0x00, 0x16, 0x02, 0x04,
    0x00, 0x93.toByte(), 0x03, 0xB0.toByte(), 0x32, 0x02, 0x45, 0x04,
)

private val RETURN_TRUE = byteArrayOf(0x95.toByte(), 0x00, 0x76, 0x00)

@Suppress("unused")
val enableProPatch = rawResourcePatch(
    name = "Enable Pro",
    description = "Unlocks the Pro and Max tools that run on your device. " +
        "Tools that run on Fabora's servers, like the Max photo reads, may still need the real subscription.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STEEL_TOOLS)

    execute {
        val bundlePath = "assets/index.android.bundle"
        val bundleFile = get(bundlePath, true)
        val bytes = bundleFile.readBytes()

        fun findUnique(pattern: ByteArray, name: String): Int {
            var foundOffset = -1
            var count = 0
            for (i in 0..bytes.size - pattern.size) {
                var match = true
                for (j in pattern.indices) {
                    if (bytes[i + j] != pattern[j]) {
                        match = false
                        break
                    }
                }
                if (match) {
                    count++
                    if (foundOffset == -1) foundOffset = i
                }
            }
            if (count != 1) {
                throw PatchException(
                    "Enable Pro: expected 1 match for $name in $bundlePath, found $count. " +
                        "This patch only supports Steel Tools 1.0.23. Aborting safely.",
                )
            }
            return foundOffset
        }

        for ((signature, name) in listOf(
            IS_ENTITLED_SIGNATURE to "isEntitled",
            IS_MAX_ENTITLED_SIGNATURE to "isMaxEntitled",
        )) {
            val offset = findUnique(signature, name)
            for (j in RETURN_TRUE.indices) {
                bytes[offset + j] = RETURN_TRUE[j]
            }
        }

        bundleFile.writeBytes(bytes)
    }
}
