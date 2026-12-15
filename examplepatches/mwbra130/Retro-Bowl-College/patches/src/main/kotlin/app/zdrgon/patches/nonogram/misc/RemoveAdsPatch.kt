package app.zdrgon.patches.nonogram.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.nonogram.shared.Constants.COMPATIBILITY_NONOGRAM

@Suppress("unused")
val nonogramPurchasedStatePatch = rawResourcePatch {
    compatibleWith(COMPATIBILITY_NONOGRAM)

    execute {
        val libPath = "lib/arm64-v8a/libil2cpp.so"
        val lib = get(libPath)
        if (!lib.exists()) {
            throw PatchException(
                "$libPath not found in the APK. This patch targets the arm64 " +
                    "Nonogram.com 5.35.0 XAPK; the native library layout likely " +
                    "changed and the signature must be re-derived.",
            )
        }

        val signature = intArrayOf(
            0xFE, 0x0F, 0x1F, 0xF8,
            0x00, 0x60, 0x40, 0xF9,
            0xE0, 0x00, 0x00, 0xB4,
            0xE1, 0x03, 0x1F, 0xAA,
            0xF0, 0x09, 0x01, 0x94,
            0x28, 0x00, 0x80, 0x52,
            0x00, 0x01, 0x20, 0x0A,
            0xFE, 0x07, 0x41, 0xF8,
            0xC0, 0x03, 0x5F, 0xD6,
        ).map { it.toByte() }.toByteArray()

        val bytes = lib.readBytes()
        val match = bytes.findUnique(signature)
            ?: throw PatchException(
                "IsAdsEnabled getter signature not found in $libPath. This patch " +
                    "targets Nonogram.com 5.35.0 (arm64); the IL2CPP layout likely " +
                    "changed in a newer build and the signature must be re-derived.",
            )

        val pin = intArrayOf(
            0xE0, 0x03, 0x1F, 0x2A,
            0xC0, 0x03, 0x5F, 0xD6,
        ).map { it.toByte() }
        pin.forEachIndexed { i, b -> bytes[match + i] = b }

        lib.writeBytes(bytes)
    }
}

private fun ByteArray.findUnique(pattern: ByteArray): Int? {
    var found: Int? = null
    val last = size - pattern.size
    outer@ for (i in 0..last) {
        for (j in pattern.indices) {
            if (this[i + j] != pattern[j]) continue@outer
        }
        if (found != null) {
            throw PatchException(
                "IsAdsEnabled getter signature is ambiguous (matched more than once).",
            )
        }
        found = i
    }
    return found
}

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Stops the full-screen and banner ads without buying anything: the game is put in the same no-ads state as the Remove Ads purchase, so it also looks bought — the Remove Ads offer is gone from the Me tab like it is for a buyer. Hints take the same no-ads path a buyer gets instead of asking you to watch an ad. The NBO premium product is not included.",
    default = true,
) {
    dependsOn(nonogramPurchasedStatePatch)

    compatibleWith(COMPATIBILITY_NONOGRAM)

    execute {

        SetRemoveAdsPurchasedFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x1
            """.trimIndent()
        )

        ShowInterstitialFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        ShowBannerFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent()
        )
        ShowBannerOffsetFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent()
        )
    }
}
