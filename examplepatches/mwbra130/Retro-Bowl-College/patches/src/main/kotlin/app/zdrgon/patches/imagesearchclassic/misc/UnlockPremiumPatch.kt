package app.zdrgon.patches.imagesearchclassic.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.imagesearchclassic.shared.Constants.COMPATIBILITY_IMAGE_SEARCH_CLASSIC
import app.zdrgon.patches.imagesearchclassic.shared.Strings
import java.util.logging.Logger

private val READER_APPLY_PREMIUM_SIGNATURE = byteArrayOf(
    0x00, 0x08, 0x51, 0xF9.toByte(), 0xC0.toByte(), 0x13, 0x20, 0x37,
    0x20, 0x70, 0x41, 0xB8.toByte(), 0x00, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0x1F, 0x00, 0x16, 0x6B, 0x21, 0x07, 0x00, 0x54,
    0x20, 0x30, 0x41, 0xB8.toByte(), 0x00, 0x80.toByte(), 0x1C, 0x8B.toByte(),
)

private val READER_WIDGET_LOCKED_SIGNATURE = byteArrayOf(
    0x21, 0x08, 0x51, 0xF9.toByte(), 0x61, 0x05, 0x20, 0x37,
    0x61, 0x63, 0x40, 0x91.toByte(), 0x21, 0xA8.toByte(), 0x44, 0xF9.toByte(),
    0x1D, 0x25, 0xFB.toByte(), 0x97.toByte(), 0xA1.toByte(), 0x03, 0x5F, 0xF8.toByte(),
    0xA0.toByte(), 0x03, 0x1E, 0xF8.toByte(), 0x64, 0x3F, 0x43, 0xF9.toByte(),
)

private val READER_WIDGET_VALUE_A_SIGNATURE = byteArrayOf(
    0x00, 0x08, 0x51, 0xF9.toByte(), 0x60, 0x00, 0x20, 0x37,
    0x60, 0xC3.toByte(), 0x6E, 0xF9.toByte(), 0x2A, 0x00, 0x00, 0x14,
    0x61, 0x63, 0x40, 0x91.toByte(), 0x21, 0xB0.toByte(), 0x44, 0xF9.toByte(),
    0xBA.toByte(), 0x24, 0xFB.toByte(), 0x97.toByte(), 0xA1.toByte(), 0x03, 0x5F, 0xF8.toByte(),
)

private val READER_WIDGET_VALUE_B_SIGNATURE = byteArrayOf(
    0x00, 0x08, 0x51, 0xF9.toByte(), 0x60, 0x00, 0x20, 0x37,
    0x60, 0xC3.toByte(), 0x6E, 0xF9.toByte(), 0x03, 0x00, 0x00, 0x14,
    0x60, 0xC7.toByte(), 0x40, 0x91.toByte(), 0x00, 0xB8.toByte(), 0x45, 0xF9.toByte(),
    0xA3.toByte(), 0x83.toByte(), 0x5F, 0xF8.toByte(), 0xA2.toByte(), 0x83.toByte(), 0x5D, 0xF8.toByte(),
)

private val READER_PAYWALL_SIGNATURE = byteArrayOf(
    0x00, 0x08, 0x51, 0xF9.toByte(), 0x80.toByte(), 0x00, 0x20, 0x37,
    0xC3.toByte(), 0x82.toByte(), 0x00, 0x91.toByte(), 0xC0.toByte(), 0xC2.toByte(), 0x00, 0x91.toByte(),
    0x1D, 0x00, 0x00, 0x14, 0xA0.toByte(), 0x83.toByte(), 0x5F, 0xF8.toByte(),
    0x61, 0x63, 0x40, 0x91.toByte(), 0x21, 0xF8.toByte(), 0x40, 0xF9.toByte(),
)

private val CONTROLLER_BOOL_SIGNATURE = byteArrayOf(
    0xC7.toByte(), 0xC2.toByte(), 0x00, 0x91.toByte(), 0x66, 0x8F.toByte(), 0x40, 0xF9.toByte(),
    0x65, 0x3F, 0x6E, 0xF9.toByte(), 0x64, 0x43, 0x6E, 0xF9.toByte(),
    0x63, 0xF7.toByte(), 0x6D, 0xF9.toByte(), 0x62, 0x47, 0x6E, 0xF9.toByte(),
    0x00, 0x00, 0x81.toByte(), 0xD2.toByte(), 0xA1.toByte(), 0x83.toByte(), 0x1F, 0xF8.toByte(),
)

private val CONTROLLER_BOOL_RESTORE_SIGNATURE = byteArrayOf(
    0x27, 0xB0.toByte(), 0x02, 0xB8.toByte(), 0x27, 0x30, 0x05, 0xB8.toByte(),
    0x27, 0x70, 0x05, 0xB8.toByte(), 0x27, 0xB0.toByte(), 0x05, 0xB8.toByte(),
    0x3F, 0x70, 0x06, 0xF8.toByte(), 0x27, 0xF0.toByte(), 0x06, 0xB8.toByte(),
    0x27, 0x30, 0x07, 0xB8.toByte(), 0x27, 0x70, 0x07, 0xB8.toByte(),
)

private val NOTIFIER_SIGNATURE = byteArrayOf(
    0xC1.toByte(), 0xC2.toByte(), 0x00, 0x91.toByte(), 0x93.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x97.toByte(),
    0xA1.toByte(), 0x83.toByte(), 0x5F, 0xF8.toByte(), 0x20, 0x30, 0x02, 0xB8.toByte(),
    0x30, 0xF0.toByte(), 0x5F, 0x38, 0x11, 0xF0.toByte(), 0x5F, 0x38,
    0x30, 0x0A, 0x50, 0x8A.toByte(), 0x1F, 0x82.toByte(), 0x5C, 0xEA.toByte(),
)

private val LOAD_TRUE_X0 = byteArrayOf(0xC0.toByte(), 0x82.toByte(), 0x00, 0x91.toByte())

private val LOAD_TRUE_X1 = byteArrayOf(0xC1.toByte(), 0x82.toByte(), 0x00, 0x91.toByte())

private val LOAD_TRUE_X7 = byteArrayOf(0xC7.toByte(), 0x82.toByte(), 0x00, 0x91.toByte())

private val LOAD_FALSE_X7 = byteArrayOf(0xC7.toByte(), 0xC2.toByte(), 0x00, 0x91.toByte())

@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = Strings.UNLOCK_PREMIUM_NAME,
    description = Strings.UNLOCK_PREMIUM_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMAGE_SEARCH_CLASSIC)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val libPath = Strings.UNLOCK_PREMIUM_LIB_PATH
        val libFile = get(libPath)
        if (!libFile.exists()) {
            throw PatchException(Strings.unlockPremiumLibNotFound(libPath))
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
                throw PatchException(Strings.unlockPremiumSignatureMismatch(name, libPath, count))
            }
            return foundOffset
        }

        val sites = listOf(
            Triple(READER_APPLY_PREMIUM_SIGNATURE, LOAD_TRUE_X0, Strings.UNLOCK_PREMIUM_READER_APPLY_LABEL),
            Triple(READER_WIDGET_LOCKED_SIGNATURE, LOAD_TRUE_X1, Strings.UNLOCK_PREMIUM_READER_WIDGET_LOCKED_LABEL),
            Triple(READER_WIDGET_VALUE_A_SIGNATURE, LOAD_TRUE_X0, Strings.UNLOCK_PREMIUM_READER_WIDGET_VALUE_A_LABEL),
            Triple(READER_WIDGET_VALUE_B_SIGNATURE, LOAD_TRUE_X0, Strings.UNLOCK_PREMIUM_READER_WIDGET_VALUE_B_LABEL),
            Triple(READER_PAYWALL_SIGNATURE, LOAD_TRUE_X0, Strings.UNLOCK_PREMIUM_READER_PAYWALL_LABEL),
            Triple(CONTROLLER_BOOL_SIGNATURE, LOAD_TRUE_X7, Strings.UNLOCK_PREMIUM_CONTROLLER_BOOL_LABEL),
            Triple(CONTROLLER_BOOL_RESTORE_SIGNATURE, LOAD_FALSE_X7, Strings.UNLOCK_PREMIUM_CONTROLLER_BOOL_RESTORE_LABEL),
            Triple(NOTIFIER_SIGNATURE, LOAD_TRUE_X1, Strings.UNLOCK_PREMIUM_NOTIFIER_LABEL),
        )
        val offsets = sites.map { (signature, _, name) -> findUnique(signature, name) }
        for ((index, site) in sites.withIndex()) {
            val offset = offsets[index]
            val replacement = site.second
            for (j in replacement.indices) {
                bytes[offset + j] = replacement[j]
            }
            logger.info(Strings.unlockPremiumSiteForced(site.third, offset))
        }

        libFile.writeBytes(bytes)
    }
}
