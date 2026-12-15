package app.zdrgon.patches.mantis.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.mantis.shared.Constants.COMPATIBILITY_MANTIS
import app.zdrgon.patches.mantis.shared.Strings.UNLOCK_PREMIUM_ASYNC_GATE_LABEL
import app.zdrgon.patches.mantis.shared.Strings.UNLOCK_PREMIUM_DESCRIPTION
import app.zdrgon.patches.mantis.shared.Strings.UNLOCK_PREMIUM_GATE_FORCED
import app.zdrgon.patches.mantis.shared.Strings.UNLOCK_PREMIUM_LIB_NOT_FOUND
import app.zdrgon.patches.mantis.shared.Strings.UNLOCK_PREMIUM_NAME
import app.zdrgon.patches.mantis.shared.Strings.UNLOCK_PREMIUM_SIGNATURE_MISMATCH
import app.zdrgon.patches.mantis.shared.Strings.UNLOCK_PREMIUM_SYNC_GATE_LABEL
import java.util.logging.Logger

private val SYNC_GATE_SIGNATURE = byteArrayOf(
    0x38, 0x00, 0x00, 0x94.toByte(), 0x60, 0x00, 0x20, 0x37,
    0xC0.toByte(), 0x82.toByte(), 0x00, 0x91.toByte(), 0x03, 0x00, 0x00, 0x14,
    0xA1.toByte(), 0x83.toByte(), 0x5F, 0xF8.toByte(), 0x0E, 0x00, 0x00, 0x94.toByte(),
    0xEF.toByte(), 0x03, 0x1D, 0xAA.toByte(), 0xFD.toByte(), 0x79, 0xC1.toByte(), 0xA8.toByte(),
)

private val ASYNC_GATE_SIGNATURE = byteArrayOf(
    0xC0.toByte(), 0xC2.toByte(), 0x00, 0x91.toByte(), 0x79, 0xEC.toByte(), 0xF7.toByte(), 0x17,
    0xA2.toByte(), 0x03, 0x5F, 0xF8.toByte(), 0xA3.toByte(), 0x83.toByte(), 0x5E, 0xF8.toByte(),
    0x41, 0x70, 0x44, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0x20, 0xF0.toByte(), 0x5F, 0xF8.toByte(), 0x00, 0x7C, 0x4C, 0xD3.toByte(),
)

private val LOAD_TRUE_X0 = byteArrayOf(0xC0.toByte(), 0x82.toByte(), 0x00, 0x91.toByte())

@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = UNLOCK_PREMIUM_NAME,
    description = UNLOCK_PREMIUM_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_MANTIS)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val libPath = "lib/arm64-v8a/libapp.so"
        val libFile = get(libPath)
        if (!libFile.exists()) {
            throw PatchException(UNLOCK_PREMIUM_LIB_NOT_FOUND)
        }
        val bytes = libFile.readBytes()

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
                throw PatchException(UNLOCK_PREMIUM_SIGNATURE_MISMATCH.format(name, count.toString()))
            }
            return foundOffset
        }

        val sites = listOf(
            Triple(SYNC_GATE_SIGNATURE, LOAD_TRUE_X0, UNLOCK_PREMIUM_SYNC_GATE_LABEL),
            Triple(ASYNC_GATE_SIGNATURE, LOAD_TRUE_X0, UNLOCK_PREMIUM_ASYNC_GATE_LABEL),
        )
        for ((signature, replacement, name) in sites) {
            val offset = findUnique(signature, name)
            for (j in replacement.indices) {
                bytes[offset + j] = replacement[j]
            }
            logger.info(UNLOCK_PREMIUM_GATE_FORCED.format(offset.toString()))
        }

        libFile.writeBytes(bytes)
    }
}
