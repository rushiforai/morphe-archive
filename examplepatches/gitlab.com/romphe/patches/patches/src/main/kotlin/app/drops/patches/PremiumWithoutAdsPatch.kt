package app.drops.patches

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

// Per-build Hermes layout. The exact asset digest pins every offset; revalidate
// before supporting another build.
private class DropsTarget(
    val versionName: String,
    val versionCode: String,
    val hermesSha256: String,
    val minSdk: Int,
    val experimental: Boolean,
    // Small function headers start at byte 128 (the fixed file-header size) with
    // this per-entry stride: 16 bytes up to Hermes 97, 12 bytes from Hermes 98 on.
    val headerStride: Int,
    val gateSize: Int,
    // Offset inside each gate of its default-false LoadConstFalse; flipped to true.
    val gatePatchOffset: Int,
    val loadConstFalse: Byte,
    val loadConstTrue: Byte,
    val retOpcode: Byte,
    // shouldDisplayAllWordsInWordCollection, isPremiumExperienceEnforced
    val gates: List<Int>,
    // isAdDisabled, getHasUserPaid, getHasUserUsedTopUps with expected body sizes.
    val selectors: List<Pair<Int, Int>>,
) {
    val trueReturnBody
        get() = byteArrayOf(loadConstTrue, 0, retOpcode, 0)
}

private val drops3918 = DropsTarget(
    versionName = "39.18",
    versionCode = "110391800",
    hermesSha256 = "a0ab0de609a24247bfbeba866f396562de168ecbd1e053996f2fb4f391015596",
    minSdk = 26,
    experimental = false,
    headerStride = 16,
    gateSize = 823,
    gatePatchOffset = 0x333,
    loadConstFalse = 0x79,
    loadConstTrue = 0x78,
    retOpcode = 0x5C,
    gates = listOf(11370, 11371),
    selectors = listOf(11377 to 19, 30112 to 30, 30113 to 42),
)

private val drops3923 = DropsTarget(
    versionName = "39.23",
    versionCode = "110392301",
    hermesSha256 = "a21a6a0cae6f0bbc4f645a533f77f10f874549b58fd25d2add67d44514f3acc9",
    minSdk = 26,
    experimental = false,
    headerStride = 12,
    gateSize = 607,
    gatePatchOffset = 0x25b,
    loadConstFalse = 0x96.toByte(),
    loadConstTrue = 0x95.toByte(),
    retOpcode = 0x76,
    gates = listOf(35068, 35069),
    selectors = listOf(35075 to 19, 16922 to 30, 16923 to 73),
)

private val drops410 = DropsTarget(
    versionName = "41.0",
    versionCode = "110410000",
    hermesSha256 = "3b3809e7e87948af601d72407769b799345788beb287660481d241fa5f18fdb5",
    minSdk = 26,
    experimental = false,
    headerStride = 12,
    gateSize = 607,
    gatePatchOffset = 0x25b,
    loadConstFalse = 0x96.toByte(),
    loadConstTrue = 0x95.toByte(),
    retOpcode = 0x76,
    gates = listOf(35073, 35074),
    selectors = listOf(35080 to 19, 16923 to 30, 16924 to 73),
)

private val dropsTargets = listOf(drops3918, drops3923, drops410)

val dropsPremiumWithoutAdsPatch = patch(
    name = "Drops premium without ads",
    description = "Enable local premium gates and disable ad loading. Does not grant server entitlements.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Drops: Language Learning Games",
            packageName = "com.languagedrops.drops.international",
            appIconColor = 0x582C84,
            targets = dropsTargets.map {
                AppTarget(
                    version = it.versionName,
                    versionCode = it.versionCode.toInt(),
                    isExperimental = it.experimental,
                    minSdk = it.minSdk,
                )
            },
        ),
    )

    execute {
        val target = dropsTargets.firstOrNull {
            packageMetadata.packageName == "com.languagedrops.drops.international" &&
                packageMetadata.versionName == it.versionName &&
                packageMetadata.versionCode == it.versionCode
        } ?: throw PatchException(
            "Drops premium without ads supports only 39.18 (version code 110391800), " +
                "39.23 (version code 110392301), and 41.0 (version code 110410000).",
        )

        val asset = resourceFile("assets/index.android.bundle")
        val originalAssetTimestamp = asset.lastModified()
        val bundle = asset.readBytes()
        val digest = MessageDigest.getInstance("SHA-256").digest(bundle)
            .joinToString("") { "%02x".format(it) }
        if (digest != target.hermesSha256) {
            throw PatchException(
                "Unsupported Drops Hermes asset; use the clean, verified ${target.versionName} build.",
            )
        }

        val headers = ByteBuffer.wrap(bundle).order(ByteOrder.LITTLE_ENDIAN)

        // Resolves a function's bytecode offset and the location of its declared
        // body size. Small headers hold both; overflowed functions redirect to a
        // large header (Hermes 97+: (functionName << 24) | small offset), where
        // the size is a standalone 32-bit field.
        data class ResolvedFunction(val offset: Int, val sizeFieldAt: Int, val largeHeader: Boolean)

        fun resolveFunction(functionId: Int, expectedSize: Int): ResolvedFunction {
            val header = 128 + functionId * target.headerStride
            val word1 = headers.getInt(header)
            val word2 = headers.getInt(header + 4)
            if (target.headerStride == 12 && headers.get(header + 11).toInt() and 0x20 != 0) {
                val largeHeader = (word2 ushr 14 and 0xFF shl 24) or (word1 and 0x1FFFFFF)
                if (headers.getInt(largeHeader + 12) != expectedSize) {
                    throw PatchException("Unexpected Drops function header: $functionId.")
                }
                return ResolvedFunction(headers.getInt(largeHeader), largeHeader + 12, true)
            }
            val sizeMask = if (target.headerStride == 12) 0x3FFF else 0x7FFF
            if (word2 and sizeMask != expectedSize) {
                throw PatchException("Unexpected Drops function header: $functionId.")
            }
            return ResolvedFunction(word1 and 0x1FFFFFF, header + 4, false)
        }

        // Application-type gates: the default-false branch becomes true, every
        // other instruction and branch is retained.
        for (functionId in target.gates) {
            val (offset, _, _) = resolveFunction(functionId, target.gateSize)
            val patchAt = offset + target.gatePatchOffset
            if (bundle[patchAt] != target.loadConstFalse || bundle[patchAt + 1] != 0.toByte()) {
                throw PatchException("Unexpected Drops premium gate: $functionId.")
            }
            bundle[patchAt] = target.loadConstTrue
        }

        // Dedicated selectors: four-byte LoadConstTrue; Ret body with an updated
        // declared function length. Frame/parameters/flags remain intact.
        for ((functionId, size) in target.selectors) {
            val (offset, sizeFieldAt, largeHeader) = resolveFunction(functionId, size)
            if (largeHeader) {
                headers.putInt(sizeFieldAt, 4)
            } else {
                val sizeMask = if (target.headerStride == 12) 0x3FFF else 0x7FFF
                headers.putInt(sizeFieldAt, headers.getInt(sizeFieldAt) and sizeMask.inv() or 4)
            }
            target.trueReturnBody.copyInto(bundle, offset)
        }

        MessageDigest.getInstance("SHA-1").apply { update(bundle, 0, bundle.size - 20) }
            .digest().copyInto(bundle, bundle.size - 20)
        asset.writeBytes(bundle)
        if (!asset.setLastModified(originalAssetTimestamp + 1000)) {
            throw PatchException("Cannot mark the rewritten Drops asset as changed.")
        }
    }
}
