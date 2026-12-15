package app.zdrgon.patches.twoplayergames.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.twoplayergames.shared.Constants.COMPATIBILITY_TWO_PLAYER_GAMES
import java.util.logging.Logger

private val GET_REMOVED_ADS_SIGNATURE = byteArrayOf(
    0xFE.toByte(), 0x0F, 0x1F, 0xF8.toByte(), 0xE0.toByte(), 0x03, 0x1F, 0xAA.toByte(),
    0x76, 0x31, 0xFA.toByte(), 0x97.toByte(), 0x80.toByte(), 0x00, 0x00, 0xB4.toByte(),
    0x00, 0x60, 0x40, 0x39, 0xFE.toByte(), 0x07, 0x41, 0xF8.toByte(),
    0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), 0xCC.toByte(), 0xBA.toByte(), 0xF3.toByte(), 0x97.toByte(),
)

private val LOAD_STORE_SIGNATURE = byteArrayOf(
    0x21, 0x00, 0x80.toByte(), 0x52, 0xE2.toByte(), 0x03, 0x1F, 0x2A,
    0x7F, 0x9A.toByte(), 0x11, 0x94.toByte(), 0x68, 0x02, 0x40, 0xF9.toByte(),
    0x09, 0x00, 0x00, 0x12, 0xE0.toByte(), 0x03, 0x13, 0xAA.toByte(),
    0x69, 0x62, 0x00, 0x39, 0x0A, 0x85.toByte(), 0x58, 0xA9.toByte(),
)

private val BASE_LOAD_STORE_SIGNATURE = byteArrayOf(
    0xE0.toByte(), 0x03, 0x13, 0xAA.toByte(), 0xE2.toByte(), 0x03, 0x1F, 0x2A,
    0xE3.toByte(), 0x03, 0x1F, 0xAA.toByte(), 0xD4.toByte(), 0xF0.toByte(), 0xFF.toByte(), 0x97.toByte(),
    0x08, 0x00, 0x00, 0x12, 0x68, 0x62, 0x00, 0x39,
    0xF4.toByte(), 0x4F, 0x41, 0xA9.toByte(), 0xFE.toByte(), 0x57, 0xC2.toByte(), 0xA8.toByte(),
)

private val RETURN_TRUE = byteArrayOf(
    0x20, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(),
)

private val MOV_W9_1 = byteArrayOf(0x29, 0x00, 0x80.toByte(), 0x52)

private val MOV_W8_1 = byteArrayOf(0x28, 0x00, 0x80.toByte(), 0x52)

@Suppress("unused")
val removeAdsPatch = rawResourcePatch(
    name = "Remove ads",
    description = "Removes the banner and interstitial ads, the same as the paid Remove Ads purchase. " +
        "Rewarded ads you choose to watch for a reward still work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWO_PLAYER_GAMES)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val libPath = "lib/arm64-v8a/libil2cpp.so"
        val libFile = get(libPath)
        if (!libFile.exists()) {
            throw PatchException(
                "Remove ads: $libPath not found. This patch targets the arm64 split of " +
                    "2 Player Games 7.21.3; apply it to the XAPK so the arm64 split is included.",
            )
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
                throw PatchException(
                    "Remove ads: expected 1 match for $name in $libPath, found $count. " +
                        "This patch only supports 2 Player Games 7.21.3. Aborting safely.",
                )
            }
            return foundOffset
        }

        val getterOffset = findUnique(GET_REMOVED_ADS_SIGNATURE, "Controller.get_removedAds")
        for (j in RETURN_TRUE.indices) {
            bytes[getterOffset + j] = RETURN_TRUE[j]
        }
        logger.info("2 Player Games: Controller.get_removedAds pinned to true at file offset $getterOffset.")

        val loadOffset = findUnique(LOAD_STORE_SIGNATURE, "TwoPlayersRemoveAds.Load purchased store")
        for (j in MOV_W9_1.indices) {
            bytes[loadOffset + 0x10 + j] = MOV_W9_1[j]
        }
        logger.info("2 Player Games: RemoveAds purchased state forced on in Load at file offset ${loadOffset + 0x10}.")

        val baseLoadOffset = findUnique(BASE_LOAD_STORE_SIGNATURE, "RemoveAds.Load base purchased store")
        for (j in MOV_W8_1.indices) {
            bytes[baseLoadOffset + 0x10 + j] = MOV_W8_1[j]
        }
        logger.info("2 Player Games: RemoveAds base Load purchased store forced on at file offset ${baseLoadOffset + 0x10}.")

        libFile.writeBytes(bytes)
    }
}
