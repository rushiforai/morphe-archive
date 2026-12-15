package app.zdrgon.patches.goatlas.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.goatlas.shared.Constants.COMPATIBILITY_GOATLAS
import app.zdrgon.patches.goatlas.shared.Strings.BADGE_JOURNEY_CAROUSEL_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.BADGE_JOURNEY_EDIT_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_FEED_POST_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_HOME_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_JOURNEY_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_LIMITED_OFFER_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_PAYWALL_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_ROUTE_PARTICIPANT_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_SELECTOR_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_SETTINGS_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_SETTINGS_SECTION_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.READER_STEP_INSIGHTS_LABEL
import app.zdrgon.patches.goatlas.shared.Strings.UNLOCK_PREMIUM_DESCRIPTION
import app.zdrgon.patches.goatlas.shared.Strings.UNLOCK_PREMIUM_LIB_NOT_FOUND
import app.zdrgon.patches.goatlas.shared.Strings.UNLOCK_PREMIUM_NAME
import app.zdrgon.patches.goatlas.shared.Strings.UNLOCK_PREMIUM_READER_FORCED
import app.zdrgon.patches.goatlas.shared.Strings.UNLOCK_PREMIUM_SIGNATURE_MISMATCH
import java.util.logging.Logger

private val READER_PAYWALL_SIGNATURE = byteArrayOf(
    0x41, 0x70, 0x40, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0x61, 0x00, 0x20, 0x37, 0xC0.toByte(), 0xC2.toByte(), 0x00, 0x91.toByte(),
    0x81.toByte(), 0x22, 0xF2.toByte(), 0x17, 0x31, 0x20, 0x00, 0x94.toByte(),
    0xE1.toByte(), 0x03, 0x00, 0xAA.toByte(), 0xA1.toByte(), 0x83.toByte(), 0x12, 0xF8.toByte(),
)

private val READER_HOME_SIGNATURE = byteArrayOf(
    0x01, 0x70, 0x40, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0x81.toByte(), 0x02, 0x20, 0x36, 0xA0.toByte(), 0x83.toByte(), 0x5F, 0xF8.toByte(),
    0x01, 0xF0.toByte(), 0x40, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0x3F, 0x00, 0x16, 0x6B, 0xA0.toByte(), 0x02, 0x00, 0x54,
)

private val READER_FEED_POST_SIGNATURE = byteArrayOf(
    0x01, 0x70, 0x40, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0xA0.toByte(), 0x83.toByte(), 0x5E, 0xF8.toByte(), 0x02, 0xB0.toByte(), 0x42, 0xB8.toByte(),
    0x42, 0x80.toByte(), 0x1C, 0x8B.toByte(), 0xA2.toByte(), 0x03, 0x1D, 0xF8.toByte(),
    0x02, 0x01, 0x20, 0x37, 0xE1.toByte(), 0x00, 0x20, 0x36,
)

private val READER_LIMITED_OFFER_SIGNATURE = byteArrayOf(
    0x01, 0x70, 0x40, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0x61, 0x00, 0x20, 0x37, 0xE0.toByte(), 0x03, 0x16, 0xAA.toByte(),
    0x0B, 0x3F, 0xEA.toByte(), 0x17, 0xA0.toByte(), 0x83.toByte(), 0x57, 0xF8.toByte(),
    0x16, 0x30, 0x01, 0xB8.toByte(), 0xA3.toByte(), 0x03, 0x58, 0xF8.toByte(),
)

private val READER_JOURNEY_SIGNATURE = byteArrayOf(
    0x01, 0x70, 0x40, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0xA0.toByte(), 0x83.toByte(), 0x55, 0xF8.toByte(), 0x02, 0x30, 0x44, 0xB8.toByte(),
    0x42, 0x80.toByte(), 0x1C, 0x8B.toByte(), 0xC2.toByte(), 0x04, 0x20, 0x37,
    0xA1.toByte(), 0x04, 0x20, 0x36, 0xA0.toByte(), 0x03, 0x56, 0xF8.toByte(),
)

private val READER_ROUTE_PARTICIPANT_SIGNATURE = byteArrayOf(
    0x01, 0x70, 0x40, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0x21, 0x0E, 0x20, 0x36, 0xA0.toByte(), 0x83.toByte(), 0x57, 0xF8.toByte(),
    0x01, 0x30, 0x41, 0xB8.toByte(), 0x21, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0x61, 0x00, 0x20, 0x37, 0xE0.toByte(), 0x03, 0x16, 0xAA.toByte(),
)

private val READER_SETTINGS_SIGNATURE = byteArrayOf(
    0x23, 0x70, 0x40, 0xB8.toByte(), 0x63, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0xC3.toByte(), 0x02, 0x20, 0x37, 0xE1.toByte(), 0x03, 0x00, 0xAA.toByte(),
    0xA8.toByte(), 0xC8.toByte(), 0xE4.toByte(), 0x97.toByte(), 0x01, 0xF0.toByte(), 0x5F, 0xF8.toByte(),
    0x21, 0x7C, 0x4C, 0xD3.toByte(), 0xF0.toByte(), 0x03, 0x00, 0xAA.toByte(),
)

private val READER_SELECTOR_SIGNATURE = byteArrayOf(
    0x20, 0x70, 0x40, 0xB8.toByte(), 0x00, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), 0xFD.toByte(), 0x79, 0xBF.toByte(), 0xA9.toByte(),
    0xFD.toByte(), 0x03, 0x0F, 0xAA.toByte(), 0xEF.toByte(), 0x81.toByte(), 0x00, 0xD1.toByte(),
    0xA1.toByte(), 0x83.toByte(), 0x1F, 0xF8.toByte(), 0x21, 0x00, 0x80.toByte(), 0xD2.toByte(),
)

private val READER_SETTINGS_SECTION_SIGNATURE = byteArrayOf(
    0x64, 0x70, 0x40, 0xB8.toByte(), 0x84.toByte(), 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0xA4.toByte(), 0x83.toByte(), 0x1E, 0xF8.toByte(), 0x43, 0x70, 0x40, 0xB8.toByte(),
    0x63, 0x80.toByte(), 0x1C, 0x8B.toByte(), 0x70, 0x2B, 0x40, 0x91.toByte(),
    0x10, 0x92.toByte(), 0x47, 0xF9.toByte(), 0x7F, 0x00, 0x10, 0x6B,
)

private val READER_STEP_INSIGHTS_SIGNATURE = byteArrayOf(
    0x40, 0x70, 0x40, 0xB8.toByte(), 0x00, 0x80.toByte(), 0x1C, 0x8B.toByte(),
    0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), 0xFD.toByte(), 0x79, 0xBF.toByte(), 0xA9.toByte(),
    0xFD.toByte(), 0x03, 0x0F, 0xAA.toByte(), 0xEF.toByte(), 0xE1.toByte(), 0x00, 0xD1.toByte(),
    0xA0.toByte(), 0x13, 0x40, 0xF9.toByte(), 0x01, 0x70, 0x41, 0xB8.toByte(),
)

private val BADGE_JOURNEY_CAROUSEL_SIGNATURE = byteArrayOf(
    0x63, 0x04, 0x20, 0x37, 0x80.toByte(), 0x00, 0x20, 0x37,
    0x63, 0x87.toByte(), 0x41, 0x91.toByte(), 0x63, 0x4C, 0x46, 0xF9.toByte(),
    0x03, 0x00, 0x00, 0x14, 0x63, 0x87.toByte(), 0x41, 0x91.toByte(),
    0x63, 0x50, 0x46, 0xF9.toByte(), 0xA3.toByte(), 0x83.toByte(), 0x1C, 0xF8.toByte(),
)

private val BADGE_JOURNEY_EDIT_SIGNATURE = byteArrayOf(
    0xC0.toByte(), 0x02, 0x20, 0x37, 0x80.toByte(), 0x00, 0x80.toByte(), 0xD2.toByte(),
    0xE2.toByte(), 0x03, 0x00, 0xAA.toByte(), 0xE1.toByte(), 0x03, 0x16, 0xAA.toByte(),
    0x8E.toByte(), 0x30, 0x09, 0x94.toByte(), 0xA0.toByte(), 0x83.toByte(), 0x1F, 0xF8.toByte(),
    0x70, 0x9B.toByte(), 0x40, 0x91.toByte(), 0x10, 0x8E.toByte(), 0x47, 0xF9.toByte(),
)

private val LOAD_TRUE_X1 = byteArrayOf(0xC1.toByte(), 0x82.toByte(), 0x00, 0x91.toByte())

private val LOAD_TRUE_X3 = byteArrayOf(0xC3.toByte(), 0x82.toByte(), 0x00, 0x91.toByte())

private val LOAD_TRUE_X0_NOP = byteArrayOf(
    0xC0.toByte(), 0x82.toByte(), 0x00, 0x91.toByte(), 0x1F, 0x20, 0x03, 0xD5.toByte(),
)

private val LOAD_TRUE_X4_NOP = byteArrayOf(
    0xC4.toByte(), 0x82.toByte(), 0x00, 0x91.toByte(), 0x1F, 0x20, 0x03, 0xD5.toByte(),
)

private val SKIP_BADGE_CAROUSEL = byteArrayOf(0x23, 0x00, 0x00, 0x14)

private val SKIP_BADGE_EDIT = byteArrayOf(0x16, 0x00, 0x00, 0x14)

@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = UNLOCK_PREMIUM_NAME,
    description = UNLOCK_PREMIUM_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOATLAS)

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
            Triple(READER_PAYWALL_SIGNATURE, LOAD_TRUE_X1, READER_PAYWALL_LABEL),
            Triple(READER_HOME_SIGNATURE, LOAD_TRUE_X1, READER_HOME_LABEL),
            Triple(READER_FEED_POST_SIGNATURE, LOAD_TRUE_X1, READER_FEED_POST_LABEL),
            Triple(READER_LIMITED_OFFER_SIGNATURE, LOAD_TRUE_X1, READER_LIMITED_OFFER_LABEL),
            Triple(READER_JOURNEY_SIGNATURE, LOAD_TRUE_X1, READER_JOURNEY_LABEL),
            Triple(READER_ROUTE_PARTICIPANT_SIGNATURE, LOAD_TRUE_X1, READER_ROUTE_PARTICIPANT_LABEL),
            Triple(READER_SETTINGS_SIGNATURE, LOAD_TRUE_X3, READER_SETTINGS_LABEL),
            Triple(READER_SELECTOR_SIGNATURE, LOAD_TRUE_X0_NOP, READER_SELECTOR_LABEL),
            Triple(READER_SETTINGS_SECTION_SIGNATURE, LOAD_TRUE_X4_NOP, READER_SETTINGS_SECTION_LABEL),
            Triple(READER_STEP_INSIGHTS_SIGNATURE, LOAD_TRUE_X0_NOP, READER_STEP_INSIGHTS_LABEL),
            Triple(BADGE_JOURNEY_CAROUSEL_SIGNATURE, SKIP_BADGE_CAROUSEL, BADGE_JOURNEY_CAROUSEL_LABEL),
            Triple(BADGE_JOURNEY_EDIT_SIGNATURE, SKIP_BADGE_EDIT, BADGE_JOURNEY_EDIT_LABEL),
        )
        for ((signature, replacement, name) in sites) {
            val offset = findUnique(signature, name)
            for (j in replacement.indices) {
                bytes[offset + j] = replacement[j]
            }
            logger.info(UNLOCK_PREMIUM_READER_FORCED.format(offset.toString()))
        }

        libFile.writeBytes(bytes)
    }
}
