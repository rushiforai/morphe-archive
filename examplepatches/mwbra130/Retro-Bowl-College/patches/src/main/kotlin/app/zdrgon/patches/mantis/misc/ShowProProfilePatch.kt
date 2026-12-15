package app.zdrgon.patches.mantis.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.mantis.shared.Constants.COMPATIBILITY_MANTIS
import app.zdrgon.patches.mantis.shared.Strings.SHOW_PRO_PROFILE_BADGE_LABEL
import app.zdrgon.patches.mantis.shared.Strings.SHOW_PRO_PROFILE_DESCRIPTION
import app.zdrgon.patches.mantis.shared.Strings.SHOW_PRO_PROFILE_FORCED
import app.zdrgon.patches.mantis.shared.Strings.SHOW_PRO_PROFILE_LIB_NOT_FOUND
import app.zdrgon.patches.mantis.shared.Strings.SHOW_PRO_PROFILE_NAME
import app.zdrgon.patches.mantis.shared.Strings.SHOW_PRO_PROFILE_SIGNATURE_MISMATCH
import java.util.logging.Logger

private val PROFILE_BADGE_SIGNATURE = byteArrayOf(
    0x78, 0x5C, 0xFE.toByte(), 0x97.toByte(), 0xA0.toByte(), 0x03, 0x1B, 0xF8.toByte(),
    0xFA.toByte(), 0x09, 0x00, 0x94.toByte(), 0xE3.toByte(), 0x03, 0x00, 0xAA.toByte(),
    0xA0.toByte(), 0x83.toByte(), 0x5C, 0xF8.toByte(), 0xA3.toByte(), 0x83.toByte(), 0x1A, 0xF8.toByte(),
    0x60, 0xB0.toByte(), 0x00, 0xB8.toByte(), 0x61, 0x7B, 0x40, 0x91.toByte(),
)

private val LOAD_TRUE_X0 = byteArrayOf(0xC0.toByte(), 0x82.toByte(), 0x00, 0x91.toByte())

@Suppress("unused")
val showProProfilePatch = rawResourcePatch(
    name = SHOW_PRO_PROFILE_NAME,
    description = SHOW_PRO_PROFILE_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_MANTIS)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val libPath = "lib/arm64-v8a/libapp.so"
        val libFile = get(libPath)
        if (!libFile.exists()) {
            throw PatchException(SHOW_PRO_PROFILE_LIB_NOT_FOUND)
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
                throw PatchException(SHOW_PRO_PROFILE_SIGNATURE_MISMATCH.format(name, count.toString()))
            }
            return foundOffset
        }

        val offset = findUnique(PROFILE_BADGE_SIGNATURE, SHOW_PRO_PROFILE_BADGE_LABEL)
        for (j in LOAD_TRUE_X0.indices) {
            bytes[offset + j] = LOAD_TRUE_X0[j]
        }
        logger.info(SHOW_PRO_PROFILE_FORCED.format(offset.toString()))

        libFile.writeBytes(bytes)
    }
}
