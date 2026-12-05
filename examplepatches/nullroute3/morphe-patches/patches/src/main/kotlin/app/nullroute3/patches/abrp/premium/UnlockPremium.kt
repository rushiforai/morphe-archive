package app.nullroute3.patches.abrp.premium

import app.nullroute3.patches.abrp.updates.disableExpoOtaPatch
import app.nullroute3.patches.abrp.shared.Constants.ABRP_7_1_13
import app.nullroute3.patches.abrp.shared.Constants.ABRP_8_0_1
import app.nullroute3.patches.abrp.shared.Constants.COMPATIBILITY_ABRP
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"

private const val HERMES_MAGIC = 0x1F1903C103BC1FC6L
private const val HERMES_VERSION = 98
private const val FILE_LENGTH_OFFSET = 32
private const val FOOTER_SIZE = 20
private const val LOAD_CONST_TRUE = 0x95.toByte()
private const val RET = 0x76.toByte()

/**
 * The selector's result function checks whether Premium is disabled, whether the app is
 * running on Android Automotive, and whether the roles include `premium` or `admin`.
 */
private val selectorResults = mapOf(
    ABRP_7_1_13 to (
        "890202b05d023402003b020202440202006745020201cff4b044028906019400160106009302b0110144" +
            "05060294900422976e02050604b01d02160106009303b011014405060294900454a06e03050604100203" +
            "d1060200960276029500760096007600"
        ).hexToByteArray(),
    ABRP_8_0_1 to (
        "890202b05d023402003b0202024402020066450202014bf5b044028906019400160106009302b0110144" +
            "05060296900417926e02050604b01d02160106009303b0110144050602969004789b6e03050604100203" +
            "d1060200960276029500760096007600"
        ).hexToByteArray(),
)

// Little-endian string ID operands for the GetById instructions that read isPremiumUser.
private val premiumUserOperands = mapOf(
    ABRP_7_1_13 to "37f7",
    ABRP_8_0_1 to "4df6",
)

private val premiumReads = mapOf(
    "constructChargingOptions" to "450b0400",
    "constructWeatherOptions" to "45050300",
    "ConnectLiveData" to "4513111a",
)

private fun String.hexToByteArray(): ByteArray =
    chunked(2).map { it.toInt(16).toByte() }.toByteArray()

/**
 * `LoadConstTrue r0; Ret r0`, padded with `Unreachable` to [size].
 *
 * Keep the function size and fill the space after the return with valid 2-byte loads.
 */
private fun returnTrue(size: Int): ByteArray {
    val code = byteArrayOf(LOAD_CONST_TRUE, 0, RET, 0)
    return code + loadTrue(0, size - code.size)
}

/** Repeat a 2-byte load to preserve the instruction width and allow fall-through. */
private fun loadTrue(register: Byte, size: Int): ByteArray {
    require(size % 2 == 0) { "the replacement size must be a multiple of 2" }
    return ByteArray(size) { i -> if (i % 2 == 0) LOAD_CONST_TRUE else register }
}

private fun ByteArray.indexOf(pattern: ByteArray, from: Int = 0): Int {
    outer@ for (i in from..size - pattern.size) {
        for (j in pattern.indices) {
            if (this[i + j] != pattern[j]) continue@outer
        }
        return i
    }
    return -1
}

private fun ByteArray.replaceExactlyOne(pattern: ByteArray, replacement: ByteArray, what: String) {
    require(pattern.size == replacement.size) { "$what: the replacement must keep the bytecode size" }

    val at = indexOf(pattern)
    if (at < 0) throw PatchException("$what: pattern not found in $BUNDLE_PATH")
    if (indexOf(pattern, at + 1) >= 0) throw PatchException("$what: pattern is not unique in $BUNDLE_PATH")

    replacement.copyInto(this, at)
}

private fun ByteArray.patchPremium(version: String) {
    val selector = selectorResults[version] ?: throw PatchException("Unsupported ABRP version: $version")
    val stringOperand = premiumUserOperands.getValue(version)
    val header = ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN)
    if (size < FILE_LENGTH_OFFSET + Int.SIZE_BYTES + FOOTER_SIZE ||
        header.long != HERMES_MAGIC ||
        header.int != HERMES_VERSION ||
        header.getInt(FILE_LENGTH_OFFSET) != size
    ) {
        throw PatchException("Unexpected Hermes header in $BUNDLE_PATH")
    }

    replaceExactlyOne(selector, returnTrue(selector.size), "isPremiumUserSelector result function")

    for ((function, instruction) in premiumReads) {
        val pattern = (instruction + stringOperand).hexToByteArray()
        val replacement = loadTrue(pattern[1], pattern.size)
        replaceExactlyOne(pattern, replacement, "$function isPremiumUser read")
    }

    val footerOffset = size - FOOTER_SIZE
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update(this, 0, footerOffset)
    digest.digest().copyInto(this, footerOffset)
}

/**
 * ABRP decides Premium in JS. `isPremiumUserSelector` is a reselect selector whose result
 * function checks the account roles, and every paywall, `PremiumGate` and `MissingPremium`
 * screen reads that selector. Forcing the result function to `true` unlocks the Premium
 * features.
 *
 * The bundle is Hermes bytecode v98, so the patch edits the function bodies in place and keeps
 * every bytecode size, which leaves the function header table untouched.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Forces isPremiumUserSelector and the isPremiumUser state reads to true, " +
        "which unlocks the Premium features and removes the paywalls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ABRP)
    dependsOn(disableExpoOtaPatch)

    finalize {
        val bundle = resourceFile(BUNDLE_PATH)
        val bytes = bundle.readBytes()
        bytes.patchPremium(packageMetadata.versionName)
        bundle.writeBytes(bytes)
    }
}
