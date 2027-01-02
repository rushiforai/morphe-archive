package me.toidicakhia.patches.wifimap

import app.morphe.patches.all.misc.hex.hexPatch
import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.Constants.WIFIMAP_COMPATIBILITY

private const val LIBALICE = "lib/arm64-v8a/libalice.so"

/*
 * libalice.so decodes its own strings with a custom XOR/PRNG routine
 * (sub_5bc90): the first 8 bytes of a blob are the seed and the rest of the
 * blob is XORed with a generated keystream. The endpoints below are stored
 * that way, so a plain-text replacement is not possible. Instead, each
 * ciphertext host name is rewritten with the same keystream as the original
 * string, which keeps the blob decryptable and yields an unresolvable host of
 * exactly the same length.
 *
 * Replacements:
 *   https://aws-gate.licelus.com:9443/api/send
 *     -> https://xxxxxxxxxxxxxxxxxxxx:9443/api/send
 *   https://amdb.alice.licelus.com/v4/am_idx.dat
 *     -> https://xxxxxxxxxxxxxxxxxxxxxx/v4/am_idx.dat
 *   https://amdb.alice.licelus.com/ctloglist.env
 *     -> https://xxxxxxxxxxxxxxxxxxxxxx/ctloglist.env
 */
private const val AWS_GATE_HOST = "9eeb91bf0db102b29ff615a00c9976fcf3cf524b"
private const val AWS_GATE_HOST_BLOCKED = "87e49aea12a80eafc9e204bb118d7bf7a5d4455e"

private const val AMDB_INDEX_HOST = "dfb5837f86868aef64ff8742963eadb3d7c628f85eed"
private const val AMDB_INDEX_HOST_BLOCKED = "c6a09f65d09f9efe7fe2d1568725b0a7dacd7ee349f8"

private const val AMDB_CTLOG_HOST = "3dfec9322c11298d636ff93c97386dc93e7bd40b4ad2"
private const val AMDB_CTLOG_HOST_BLOCKED = "24ebd5287a083d9c7872af28862370dd337082105dc7"

internal val wiFiMapBlockProtectionTelemetryHexPatch = hexPatch(
    ignoreMissingTargetFiles = true,
    block = {
        AWS_GATE_HOST.asPatternTo(AWS_GATE_HOST_BLOCKED).inFile(LIBALICE)
        AMDB_INDEX_HOST.asPatternTo(AMDB_INDEX_HOST_BLOCKED).inFile(LIBALICE)
        AMDB_CTLOG_HOST.asPatternTo(AMDB_CTLOG_HOST_BLOCKED).inFile(LIBALICE)
    }
)

@Suppress("unused")
val wiFiMapBlockProtectionTelemetryPatch = bytecodePatch(
    name = "Block DexProtector telemetry",
    description = "Points the DexProtector crash-report and AMDB endpoints in libalice.so at an unresolvable host.",
    default = false
) {
    compatibleWith(WIFIMAP_COMPATIBILITY)
    dependsOn(wiFiMapBlockProtectionTelemetryHexPatch)

    execute {}
}
