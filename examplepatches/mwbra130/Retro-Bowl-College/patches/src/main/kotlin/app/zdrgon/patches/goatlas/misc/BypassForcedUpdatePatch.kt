package app.zdrgon.patches.goatlas.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.goatlas.shared.Constants.COMPATIBILITY_GOATLAS
import app.zdrgon.patches.goatlas.shared.Strings.BYPASS_FORCED_UPDATE_DESCRIPTION
import app.zdrgon.patches.goatlas.shared.Strings.BYPASS_FORCED_UPDATE_GATE_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.BYPASS_FORCED_UPDATE_GATE_SKIPPED
import app.zdrgon.patches.goatlas.shared.Strings.BYPASS_FORCED_UPDATE_LIB_NOT_FOUND
import app.zdrgon.patches.goatlas.shared.Strings.BYPASS_FORCED_UPDATE_NAME
import app.zdrgon.patches.goatlas.shared.Strings.BYPASS_FORCED_UPDATE_SIGNATURE_MISMATCH
import java.util.logging.Logger

private val GATE_FORCED_UPDATE_SIGNATURE = byteArrayOf(
    0x60, 0x00, 0x00, 0x54, 0xE0.toByte(), 0x03, 0x16, 0xAA.toByte(),
    0x69, 0x99.toByte(), 0xF3.toByte(), 0x17, 0x01, 0xB0.toByte(), 0x40, 0xB8.toByte(),
    0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(), 0x3F, 0x00, 0x16, 0x6B,
    0x61, 0x00, 0x00, 0x54, 0xE0.toByte(), 0x03, 0x16, 0xAA.toByte(),
)

private val BRANCH_TO_NULL_RETURN = byteArrayOf(0x01, 0x00, 0x00, 0x14)

@Suppress("unused")
val bypassForcedUpdatePatch = rawResourcePatch(
    name = BYPASS_FORCED_UPDATE_NAME,
    description = BYPASS_FORCED_UPDATE_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOATLAS)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val libPath = "lib/arm64-v8a/libapp.so"
        val libFile = get(libPath)
        if (!libFile.exists()) {
            throw PatchException(BYPASS_FORCED_UPDATE_LIB_NOT_FOUND)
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
                throw PatchException(BYPASS_FORCED_UPDATE_SIGNATURE_MISMATCH.format(name, count.toString()))
            }
            return foundOffset
        }

        val offset = findUnique(GATE_FORCED_UPDATE_SIGNATURE, BYPASS_FORCED_UPDATE_GATE_LABEL)
        for (j in BRANCH_TO_NULL_RETURN.indices) {
            bytes[offset + j] = BRANCH_TO_NULL_RETURN[j]
        }
        logger.info(BYPASS_FORCED_UPDATE_GATE_SKIPPED.format(offset.toString()))

        libFile.writeBytes(bytes)
    }
}
