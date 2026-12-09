package app.hellvetica.patches.sankaku

import app.hellvetica.patches.shared.Constants.COMPATIBILITY_SANKAKU
import app.morphe.patcher.patch.rawResourcePatch

/**
 * Patch to disable the "Want unlimited access? Get Sankaku Infinite!" upsell popup
 * in the Sankaku Channel app (com.sankakucomplex.channel.black).
 *
 * Sankaku Channel is a React Native app. Its UI and business logic are compiled
 * into Hermes bytecode at `assets/index.android.bundle`.
 *
 * The popup display path is controlled by `showPopupUpsell`, and the trigger
 * decision is controlled by `checkShowPopupUpsellModal`.
 *
 * 4.23-rc91:
 * - Function #43041 at file offset 0x00DE772B.
 * - Change `JmpTrue 116, r1` to `JmpTrue 116, r0`.
 *
 * 4.24-rc92:
 * - Function #36745 at file offset 0x01151617.
 * - Change `JmpTrue 112, r4` to `JmpTrue 112, r3`.
 * - Function #19195 at file offset 0x00E9821F.
 * - Change the final `true` returns in `checkShowPopupUpsellModal` to `false`.
 *
 * 4.25-rc93:
 * - Function #37517 at file offset 0x012749D8.
 * - Change `JmpTrue 108, r4` to `JmpTrue 108, r3`.
 *   (Same structure as rc92; only the Addr8 operand changed: 0x70 → 0x6C.)
 * - Function #19483 at file offset 0x00F94E29.
 * - Change the final `true` returns in `checkShowPopupUpsellModal` to `false`.
 *   (Identical byte pattern to rc92; bundle offset shifted.)
 *
 * 4.26-rc96:
 * - showPopupUpsell: bundle offset 0x12C7C47 (bundle is zlib-compressed inside APK).
 * - Change `JmpTrue 112, r4` to `JmpTrue 112, r3`.
 *   (Addr8 returned to 0x70 as in rc92; same 10-byte pattern, unique in bundle.)
 * - Function #19759 (checkShowPopupUpsellModal, 428 bytes) at offset 0x00FC65D3.
 * - Change the final `true` returns to `false`.
 *   (Identical byte pattern to rc92/rc93; bundle offset shifted.)
 * - Function #21661 (checkForUpdate, 43 bytes) at offset 0x010312E5.
 * - Disable OTA hot-updater: replace function prologue with LoadConstNull r1; Ret r1.
 *   This prevents Sankaku from downloading a new JS bundle that would override the above patches.
 *   The 14-byte prefix is unique in the bundle. Bytes 4-13 are retained as dead code.
 *
 * 4.28-rc100:
 * - showPopupUpsell: bundle offset 0x132EAB5. Same 10-byte pattern as rc92/rc96 (unique).
 * - checkShowPopupUpsellModal: bundle offset 0x100D4E5. Same r2 pattern as rc92/rc96 (unique).
 * - checkForUpdate: bundle offset 0x107E28F. Same 14-byte pattern as rc96 (unique).
 *   All three patterns from rc96 apply without modification; only bundle offsets shifted.
 *
 * 4.29-rc103:
 * - showPopupUpsell (#39839, 123 bytes) at bundle offset 0x136DB63. Same 10-byte pattern as rc92/rc96 (unique).
 * - checkShowPopupUpsellModal (#20239, 428 bytes): pattern at bundle offset 0x102E9EB.
 *   Same r2 pattern as rc92/rc96 (unique); same in-function position as rc100 (+0x190).
 * - checkForUpdate (#22383, 43 bytes) at bundle offset 0x10A067F. Same 14-byte pattern as rc96 (unique).
 *   All three patterns from rc96 apply without modification; only bundle offsets shifted.
 *
 * 4.30-rc107:
 * - showPopupUpsell (#40066, 119 bytes) at bundle offset 0x135E02D. Sankaku recompiled it back to the older
 *   rc93 codegen shape (JmpTrue addr8 = 0x6C instead of 0x70), so the rc93 pattern pair applies unchanged.
 *   Verified unique in the bundle and absent from every older release (rc91..rc103).
 * - checkShowPopupUpsellModal (#20358, 428 bytes): pattern at bundle offset 0x1034E2D. Same r2 pattern as rc92
 *   (unique); same in-function position (+0x190).
 * - checkForUpdate (#22644, 43 bytes) at bundle offset 0x10B3562. Same 14-byte pattern as rc96 (unique).
 */
@Suppress("unused")
val disableInfinitePopupPatch = rawResourcePatch(
    name = "Disable Infinite Upgrade Popup",
    description = "Disables the \"Want unlimited access? Get Sankaku Infinite!\" " +
            "upsell popup that periodically appears while browsing the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SANKAKU)

    execute {
        val bundlePath = "assets/index.android.bundle"

        fun ByteArray.indexOfPattern(pattern: ByteArray): Int {
            outer@ for (i in 0..(size - pattern.size)) {
                for (j in pattern.indices) {
                    if (this[i + j] != pattern[j]) continue@outer
                }

                return i
            }

            return -1
        }

        data class BundlePatch(
            val label: String,
            val target: ByteArray,
            val replacement: ByteArray,
        )

        val rc92ShowPopupTargetPattern = byteArrayOf(
            0x34, 0x03, 0x00,              // GetParentEnvironment r3, 0
            0x3B, 0x04, 0x03, 0x03,        // LoadFromEnvironment r4, r3, 3
            0xB0.toByte(), 0x70, 0x04,     // JmpTrue 112, r4
        )

        val rc92ShowPopupReplacementPattern = byteArrayOf(
            0x34, 0x03, 0x00,
            0x3B, 0x04, 0x03, 0x03,
            0xB0.toByte(), 0x70, 0x03,     // JmpTrue 112, r3
        )

        // rc93: same GetParentEnvironment+LoadFromEnvironment prologue; Addr8 changed 0x70→0x6C
        val rc93ShowPopupTargetPattern = byteArrayOf(
            0x34, 0x03, 0x00,              // GetParentEnvironment r3, 0
            0x3B, 0x04, 0x03, 0x03,        // LoadFromEnvironment r4, r3, 3
            0xB0.toByte(), 0x6C, 0x04,     // JmpTrue 108, r4
        )

        val rc93ShowPopupReplacementPattern = byteArrayOf(
            0x34, 0x03, 0x00,
            0x3B, 0x04, 0x03, 0x03,
            0xB0.toByte(), 0x6C, 0x03,     // JmpTrue 108, r3 (early return always taken)
        )

        val rc92CheckPopupTargetPattern = byteArrayOf(
            0x96.toByte(), 0x02, 0x76, 0x02, // LoadConstFalse r2; Ret r2
            0x95.toByte(), 0x02, 0x76, 0x02, // LoadConstTrue r2; Ret r2
            0x95.toByte(), 0x02, 0x76, 0x02,
            0x95.toByte(), 0x02, 0x76, 0x02,
            0x95.toByte(), 0x02, 0x76, 0x02,
            0x95.toByte(), 0x02, 0x76, 0x02,
            0x96.toByte(), 0x02, 0x76, 0x02, // LoadConstFalse r2; Ret r2
        )

        val rc92CheckPopupReplacementPattern = byteArrayOf(
            0x96.toByte(), 0x02, 0x76, 0x02,
            0x96.toByte(), 0x02, 0x76, 0x02,
            0x96.toByte(), 0x02, 0x76, 0x02,
            0x96.toByte(), 0x02, 0x76, 0x02,
            0x96.toByte(), 0x02, 0x76, 0x02,
            0x96.toByte(), 0x02, 0x76, 0x02,
            0x96.toByte(), 0x02, 0x76, 0x02,
        )

        // rc96: disable the hot-updater checkForUpdate (#21661) so it returns null immediately.
        // This prevents Sankaku from downloading a new OTA bundle that would override our patches.
        // Function at 0x010312E5 (43 bytes). The 14-byte prefix is unique; bytes 4-13 are dead code.
        val rc96CheckForUpdateTargetPattern = byteArrayOf(
            0x93.toByte(), 0x01, 0x89.toByte(), 0x03, 0x00, 0x34, 0x02, 0x00,
            0x3B, 0x02, 0x02, 0x05, 0x44, 0x04,
        )

        val rc96CheckForUpdateReplacementPattern = byteArrayOf(
            0x94.toByte(), 0x01,               // LoadConstNull r1
            0x76, 0x01,                        // Ret r1  (returns null; caller awaits null → no update)
            0x00, 0x34, 0x02, 0x00,            // dead code (original bytes 4-7, retained for size parity)
            0x3B, 0x02, 0x02, 0x05, 0x44, 0x04, // dead code (original bytes 8-13)
        )

        val rc91TargetPattern = byteArrayOf(
            0x29, 0x00, 0x00,              // GetEnvironment r0, 0
            0x2E.toByte(), 0x01, 0x00, 0x03, // LoadFromEnvironment r1, r0, 3
            0x90.toByte(), 0x74, 0x01,     // JmpTrue 116, r1
        )

        val rc91ReplacementPattern = byteArrayOf(
            0x29, 0x00, 0x00,
            0x2E.toByte(), 0x01, 0x00, 0x03,
            0x90.toByte(), 0x74, 0x00,     // JmpTrue 116, r0
        )

        val patchTargets = listOf(
            // rc107: showPopupUpsell reverted to the older rc93 codegen shape (JmpTrue addr8 0x6C); the other
            // two patterns are unchanged from rc92/rc96. All verified UNIQUE in the rc107 bundle.
            "4.30-rc107" to listOf(
                BundlePatch("showPopupUpsell early return", rc93ShowPopupTargetPattern, rc93ShowPopupReplacementPattern),
                BundlePatch("checkShowPopupUpsellModal returns false", rc92CheckPopupTargetPattern, rc92CheckPopupReplacementPattern),
                BundlePatch("disable hot-updater checkForUpdate", rc96CheckForUpdateTargetPattern, rc96CheckForUpdateReplacementPattern),
            ),
            // rc103: all three patterns from rc96/rc100 apply unchanged; only bundle offsets shifted.
            "4.29-rc103" to listOf(
                BundlePatch("showPopupUpsell early return", rc92ShowPopupTargetPattern, rc92ShowPopupReplacementPattern),
                BundlePatch("checkShowPopupUpsellModal returns false", rc92CheckPopupTargetPattern, rc92CheckPopupReplacementPattern),
                BundlePatch("disable hot-updater checkForUpdate", rc96CheckForUpdateTargetPattern, rc96CheckForUpdateReplacementPattern),
            ),
            // rc100: all three patterns from rc96 apply unchanged; only bundle offsets shifted.
            "4.28-rc100" to listOf(
                BundlePatch("showPopupUpsell early return", rc92ShowPopupTargetPattern, rc92ShowPopupReplacementPattern),
                BundlePatch("checkShowPopupUpsellModal returns false", rc92CheckPopupTargetPattern, rc92CheckPopupReplacementPattern),
                BundlePatch("disable hot-updater checkForUpdate", rc96CheckForUpdateTargetPattern, rc96CheckForUpdateReplacementPattern),
            ),
            // rc96: same showPopup/checkShowPopup patterns as rc92; plus OTA update disabler.
            "4.26-rc96" to listOf(
                BundlePatch("showPopupUpsell early return", rc92ShowPopupTargetPattern, rc92ShowPopupReplacementPattern),
                BundlePatch("checkShowPopupUpsellModal returns false", rc92CheckPopupTargetPattern, rc92CheckPopupReplacementPattern),
                BundlePatch("disable hot-updater checkForUpdate", rc96CheckForUpdateTargetPattern, rc96CheckForUpdateReplacementPattern),
            ),
            "4.25-rc93" to listOf(
                BundlePatch("showPopupUpsell early return", rc93ShowPopupTargetPattern, rc93ShowPopupReplacementPattern),
                BundlePatch("checkShowPopupUpsellModal returns false", rc92CheckPopupTargetPattern, rc92CheckPopupReplacementPattern),
            ),
            "4.24-rc92" to listOf(
                BundlePatch("showPopupUpsell early return", rc92ShowPopupTargetPattern, rc92ShowPopupReplacementPattern),
                BundlePatch("checkShowPopupUpsellModal returns false", rc92CheckPopupTargetPattern, rc92CheckPopupReplacementPattern),
            ),
            "4.23-rc91" to listOf(
                BundlePatch("showPopupUpsell early return", rc91TargetPattern, rc91ReplacementPattern),
            ),
        )

        val bundleFile = get(bundlePath)
        val patched = bundleFile.readBytes()

        var matchedPatches: List<Pair<BundlePatch, Int>> = emptyList()
        var matchedVersion = ""

        for ((version, bundlePatches) in patchTargets) {
            val matches = bundlePatches.map { bundlePatch ->
                require(bundlePatch.target.size == bundlePatch.replacement.size) {
                    "Patch ${bundlePatch.label} has mismatched target/replacement sizes"
                }

                bundlePatch to patched.indexOfPattern(bundlePatch.target)
            }

            if (matches.all { (_, index) -> index >= 0 }) {
                matchedPatches = matches
                matchedVersion = version
                break
            }
        }

        require(matchedPatches.isNotEmpty()) {
            "Infinite popup patch signatures not found in $bundlePath. " +
                    "The app may have been updated. Expected one of: " +
                    patchTargets.joinToString("; ") { (version, bundlePatches) ->
                        "$version=" + bundlePatches.joinToString(", ") { bundlePatch ->
                            "${bundlePatch.label}[${
                                bundlePatch.target.joinToString(" ") { "0x%02X".format(it) }
                            }]"
                        }
                    }
        }

        matchedPatches.forEach { (bundlePatch, index) ->
            bundlePatch.replacement.copyInto(patched, index)
            println("Patched ${bundlePatch.label} for $matchedVersion at 0x${index.toString(16)}")
        }

        bundleFile.writeBytes(patched)
    }
}
