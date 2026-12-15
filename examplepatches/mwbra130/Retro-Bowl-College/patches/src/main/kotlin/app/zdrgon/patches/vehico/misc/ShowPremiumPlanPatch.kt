package app.zdrgon.patches.vehico.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.vehico.shared.Constants.COMPATIBILITY_VEHICO
import app.zdrgon.patches.vehico.shared.Strings.PLAN_TYPE_NON_STRING_LABEL
import app.zdrgon.patches.vehico.shared.Strings.PLAN_TYPE_NULL_LABEL
import app.zdrgon.patches.vehico.shared.Strings.PLAN_TYPE_OTHER_LABEL
import app.zdrgon.patches.vehico.shared.Strings.PLANS_PLAN_NAME_LABEL
import app.zdrgon.patches.vehico.shared.Strings.SHOW_PREMIUM_PLAN_DESCRIPTION
import app.zdrgon.patches.vehico.shared.Strings.SHOW_PREMIUM_PLAN_FORCED
import app.zdrgon.patches.vehico.shared.Strings.SHOW_PREMIUM_PLAN_LIB_NOT_FOUND
import app.zdrgon.patches.vehico.shared.Strings.SHOW_PREMIUM_PLAN_NAME
import app.zdrgon.patches.vehico.shared.Strings.SHOW_PREMIUM_PLAN_SIGNATURE_MISMATCH
import app.zdrgon.patches.vehico.shared.Strings.STATUS_PLAN_NAME_LABEL
import java.util.logging.Logger

private val PLAN_TYPE_NULL_SIGNATURE = byteArrayOf(
    0x84.toByte(), 0xA8.toByte(), 0x42, 0xF9.toByte(), 0x21, 0x00, 0x00, 0x14,
    0x81.toByte(), 0x07, 0x80.toByte(), 0xD2.toByte(), 0x60, 0x00, 0x00, 0x36,
    0x01, 0xF0.toByte(), 0x5F, 0xF8.toByte(), 0x21, 0x7C, 0x4C, 0xD3.toByte(),
    0x30, 0x78, 0x01, 0xD1.toByte(), 0x1F, 0x06, 0x00, 0xF1.toByte(),
    0x08, 0x03, 0x00, 0x54, 0x01, 0xF0.toByte(), 0x5F, 0xF8.toByte(),
    0x21, 0x7C, 0x4C, 0xD3.toByte(), 0xE0.toByte(), 0x01, 0x00, 0xF9.toByte(),
    0xE0.toByte(), 0x03, 0x01, 0xAA.toByte(), 0x1E, 0xF8.toByte(), 0x3F, 0xD1.toByte(),
    0xBE.toByte(), 0x7A, 0x7E, 0xF8.toByte(), 0xC0.toByte(), 0x03, 0x3F, 0xD6.toByte(),
    0x01, 0xF0.toByte(), 0x5F, 0xF8.toByte(), 0x21, 0x7C, 0x4C, 0xD3.toByte(),
    0x70, 0x2F, 0x40, 0x91.toByte(), 0x10, 0x76, 0x41, 0xF9.toByte(),
    0xF0.toByte(), 0x01, 0x00, 0xA9.toByte(), 0xE0.toByte(), 0x03, 0x01, 0xAA.toByte(),
    0xFE.toByte(), 0x03, 0x00, 0xAA.toByte(), 0xBE.toByte(), 0x7A, 0x7E, 0xF8.toByte(),
    0xC0.toByte(), 0x03, 0x3F, 0xD6.toByte(), 0x80.toByte(), 0x00, 0x20, 0x37,
    0x64, 0x2F, 0x40, 0x91.toByte(), 0x84.toByte(), 0x70, 0x41, 0xF9.toByte(),
    0x06, 0x00, 0x00, 0x14, 0x64, 0x2F, 0x40, 0x91.toByte(),
    0x84.toByte(), 0xA8.toByte(), 0x42, 0xF9.toByte(), 0x03, 0x00, 0x00, 0x14,
    0x64, 0x2F, 0x40, 0x91.toByte(), 0x84.toByte(), 0xA8.toByte(), 0x42, 0xF9.toByte(),
    0xA3.toByte(), 0x03, 0x5F, 0xF8.toByte(), 0xA4.toByte(), 0x83.toByte(), 0x1F, 0xF8.toByte(),
)

private val PLAN_TYPE_OTHER_SIGNATURE = byteArrayOf(
    0x84.toByte(), 0xA8.toByte(), 0x42, 0xF9.toByte(), 0x03, 0x00, 0x00, 0x14,
    0x64, 0x2F, 0x40, 0x91.toByte(), 0x84.toByte(), 0xA8.toByte(), 0x42, 0xF9.toByte(),
    0xA3.toByte(), 0x03, 0x5F, 0xF8.toByte(), 0xA4.toByte(), 0x83.toByte(), 0x1F, 0xF8.toByte(),
    0x61, 0xF0.toByte(), 0x40, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
)

private val PLAN_TYPE_NON_STRING_SIGNATURE = byteArrayOf(
    0x84.toByte(), 0xA8.toByte(), 0x42, 0xF9.toByte(), 0xA3.toByte(), 0x03, 0x5F, 0xF8.toByte(),
    0xA4.toByte(), 0x83.toByte(), 0x1F, 0xF8.toByte(), 0x61, 0xF0.toByte(), 0x40, 0xB8.toByte(),
    0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(), 0x20, 0xF0.toByte(), 0x5F, 0xF8.toByte(),
    0x00, 0x7C, 0x4C, 0xD3.toByte(), 0x62, 0x2F, 0x40, 0x91.toByte(),
)

private val STATUS_PLAN_NAME_SIGNATURE = byteArrayOf(
    0xFD.toByte(), 0x79, 0xBF.toByte(), 0xA9.toByte(), 0xFD.toByte(), 0x03, 0x0F, 0xAA.toByte(),
    0xEF.toByte(), 0x81.toByte(), 0x00, 0xD1.toByte(), 0xE0.toByte(), 0x03, 0x01, 0xAA.toByte(),
    0xE1.toByte(), 0x03, 0x03, 0xAA.toByte(), 0xA2.toByte(), 0x83.toByte(), 0x1F, 0xF8.toByte(),
    0xA3.toByte(), 0x03, 0x1F, 0xF8.toByte(), 0x50, 0x1F, 0x40, 0xF9.toByte(),
    0xFF.toByte(), 0x01, 0x10, 0xEB.toByte(), 0xC9.toByte(), 0x10, 0x00, 0x54,
)

private val PLANS_PLAN_NAME_SIGNATURE = byteArrayOf(
    0xFD.toByte(), 0x79, 0xBF.toByte(), 0xA9.toByte(), 0xFD.toByte(), 0x03, 0x0F, 0xAA.toByte(),
    0xEF.toByte(), 0x81.toByte(), 0x00, 0xD1.toByte(), 0xE0.toByte(), 0x03, 0x01, 0xAA.toByte(),
    0xE1.toByte(), 0x03, 0x03, 0xAA.toByte(), 0xA2.toByte(), 0x83.toByte(), 0x1F, 0xF8.toByte(),
    0xA3.toByte(), 0x03, 0x1F, 0xF8.toByte(), 0x50, 0x1F, 0x40, 0xF9.toByte(),
    0xFF.toByte(), 0x01, 0x10, 0xEB.toByte(), 0xE9.toByte(), 0x13, 0x00, 0x54,
)

private val LOAD_PREMIUM_PLAN_TYPE_X4 = byteArrayOf(
    0x84.toByte(), 0x70, 0x41, 0xF9.toByte(),
)

private val RETURN_PREMIUM_PLAN_NAME = byteArrayOf(
    0x60, 0x33, 0x40, 0x91.toByte(), 0x00, 0x1C, 0x45, 0xF9.toByte(),
    0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(),
)

@Suppress("unused")
val showPremiumPlanPatch = rawResourcePatch(
    name = SHOW_PREMIUM_PLAN_NAME,
    description = SHOW_PREMIUM_PLAN_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_VEHICO)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val libPath = "lib/arm64-v8a/libapp.so"
        val libFile = get(libPath)
        if (!libFile.exists()) {
            throw PatchException(SHOW_PREMIUM_PLAN_LIB_NOT_FOUND)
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
                throw PatchException(SHOW_PREMIUM_PLAN_SIGNATURE_MISMATCH.format(name, count.toString()))
            }
            return foundOffset
        }

        val sites = listOf(
            Triple(PLAN_TYPE_NULL_SIGNATURE, LOAD_PREMIUM_PLAN_TYPE_X4, PLAN_TYPE_NULL_LABEL),
            Triple(PLAN_TYPE_OTHER_SIGNATURE, LOAD_PREMIUM_PLAN_TYPE_X4, PLAN_TYPE_OTHER_LABEL),
            Triple(PLAN_TYPE_NON_STRING_SIGNATURE, LOAD_PREMIUM_PLAN_TYPE_X4, PLAN_TYPE_NON_STRING_LABEL),
            Triple(STATUS_PLAN_NAME_SIGNATURE, RETURN_PREMIUM_PLAN_NAME, STATUS_PLAN_NAME_LABEL),
            Triple(PLANS_PLAN_NAME_SIGNATURE, RETURN_PREMIUM_PLAN_NAME, PLANS_PLAN_NAME_LABEL),
        )
        val offsets = sites.map { (signature, _, name) -> findUnique(signature, name) }
        for ((index, site) in sites.withIndex()) {
            val offset = offsets[index]
            val replacement = site.second
            for (j in replacement.indices) {
                bytes[offset + j] = replacement[j]
            }
            logger.info(SHOW_PREMIUM_PLAN_FORCED.format(offset.toString()))
        }

        libFile.writeBytes(bytes)
    }
}
