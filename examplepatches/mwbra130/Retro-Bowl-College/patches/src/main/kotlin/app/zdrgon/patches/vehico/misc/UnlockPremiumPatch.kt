package app.zdrgon.patches.vehico.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.vehico.shared.Constants.COMPATIBILITY_VEHICO
import app.zdrgon.patches.vehico.shared.Strings.IS_ACTIVE_LABEL
import app.zdrgon.patches.vehico.shared.Strings.SHOULD_HAVE_PREMIUM_ACCESS_LABEL
import app.zdrgon.patches.vehico.shared.Strings.UNLOCK_PREMIUM_DESCRIPTION
import app.zdrgon.patches.vehico.shared.Strings.UNLOCK_PREMIUM_FORCED
import app.zdrgon.patches.vehico.shared.Strings.UNLOCK_PREMIUM_LIB_NOT_FOUND
import app.zdrgon.patches.vehico.shared.Strings.UNLOCK_PREMIUM_NAME
import app.zdrgon.patches.vehico.shared.Strings.UNLOCK_PREMIUM_SIGNATURE_MISMATCH
import java.util.logging.Logger

private val IS_ACTIVE_SIGNATURE = byteArrayOf(
    0xFD.toByte(), 0x79, 0xBF.toByte(), 0xA9.toByte(), 0xFD.toByte(), 0x03, 0x0F, 0xAA.toByte(),
    0xEF.toByte(), 0x81.toByte(), 0x00, 0xD1.toByte(), 0xA1.toByte(), 0x83.toByte(), 0x1F, 0xF8.toByte(),
    0x50, 0x1F, 0x40, 0xF9.toByte(), 0xFF.toByte(), 0x01, 0x10, 0xEB.toByte(),
    0x69, 0x09, 0x00, 0x54, 0x99.toByte(), 0x59, 0xF8.toByte(), 0x97.toByte(),
)

private val SHOULD_HAVE_PREMIUM_ACCESS_SIGNATURE = byteArrayOf(
    0xFD.toByte(), 0x79, 0xBF.toByte(), 0xA9.toByte(), 0xFD.toByte(), 0x03, 0x0F, 0xAA.toByte(),
    0xEF.toByte(), 0x41, 0x00, 0xD1.toByte(), 0xE0.toByte(), 0x03, 0x01, 0xAA.toByte(),
    0xA1.toByte(), 0x03, 0x1F, 0xF8.toByte(), 0x50, 0x1F, 0x40, 0xF9.toByte(),
    0xFF.toByte(), 0x01, 0x10, 0xEB.toByte(), 0xC9.toByte(), 0x07, 0x00, 0x54,
)

private val LOAD_TRUE_X0 = byteArrayOf(
    0xC0.toByte(), 0x82.toByte(), 0x00, 0x91.toByte(),
    0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(),
)

@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = UNLOCK_PREMIUM_NAME,
    description = UNLOCK_PREMIUM_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_VEHICO)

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
            Pair(IS_ACTIVE_SIGNATURE, IS_ACTIVE_LABEL),
            Pair(SHOULD_HAVE_PREMIUM_ACCESS_SIGNATURE, SHOULD_HAVE_PREMIUM_ACCESS_LABEL),
        )
        for ((signature, name) in sites) {
            val offset = findUnique(signature, name)
            for (j in LOAD_TRUE_X0.indices) {
                bytes[offset + j] = LOAD_TRUE_X0[j]
            }
            logger.info(UNLOCK_PREMIUM_FORCED.format(offset.toString()))
        }

        libFile.writeBytes(bytes)
    }
}
