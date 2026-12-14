package app.moneta.patches

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

// Moneta is a Flutter app. Its RevenueCat CustomerInfo is mapped in SubscriptionRepository to a
// local premium Future, a BehaviorSubject used by live feature gates, and a SharedPreferences cache.
// Converter limits, rates, charts, the camera price lens, settings, and banners all consume one of
// those three local views. The edits below keep every local view true:
//
// 1. make getCachedIsPremium() return true;
// 2. publish true to the subject in _applyCustomerInfo(); and
// 3. make _loadPremium() return true after customer-info loading succeeds or throws.
//
// _applyCustomerInfo() still caches and returns the real RevenueCat value. This avoids writing a
// forged premium flag to Moneta's backend data and keeps purchase/restore outcomes real; only the
// local subject publication and _loadPremium() result are forced true.
//
// Unlike the 1.2.2 baseline (hooman/morphe-patches), the BehaviorSubject<bool?> constructor seed
// is not patched: the seed is passed on the stack via `stp NULL, x16, [SP]`, which cannot be
// redirected to the true singleton in a single instruction. Initial UI state still comes from the
// patched getCachedIsPremium(), and the first _loadPremium() publishes true to the subject.
//
// The signatures are pinned to one exact arm64 libapp.so per build and must be re-derived for a
// different build. 1.4.1 ships the same Dart 3.13.4 snapshot hash with shifted code and pool
// offsets; its sites were re-derived structurally (identical instruction sequences and cluster
// layout, unique raw signatures), not with Blutter.
private class MonetaTarget(
    val versionName: String,
    val versionCode: String,
    val experimental: Boolean,
    val cachedPremiumSig: ByteArray,
    val applyPublishSig: ByteArray,
    val premiumLoadSuccessSig: ByteArray,
    val premiumLoadFallbackSig: ByteArray,
)

private val moneta140 = MonetaTarget(
    versionName = "1.4.0",
    versionCode = "179178627",
    experimental = false,
    // SubscriptionRepository::getCachedIsPremium() @ 0x4edb20. The signature spans the frame
    // setup, the stack-overflow check, and the SharedPreferences containsKey/getBool calls.
    // Replace its stack allocation at offset 8 with a constant-true return, using the
    // function's own frame teardown.
    cachedPremiumSig = intArrayOf(
        0xfd, 0x79, 0xbf, 0xa9, 0xfd, 0x03, 0x0f, 0xaa,
        0xef, 0x21, 0x00, 0xd1, 0x50, 0x27, 0x40, 0xf9,
        0xff, 0x01, 0x10, 0xeb, 0x09, 0x02, 0x00, 0x54,
        0x20, 0x70, 0x40, 0xb8, 0x00, 0x80, 0x1c, 0x8b,
        0xe1, 0x03, 0x00, 0xaa, 0xa0, 0x83, 0x1f, 0xf8,
        0x62, 0xb7, 0x4e, 0xf9, 0x3d, 0x00, 0x00, 0x94,
        0xa0, 0x00, 0x20, 0x37,
    ).toBytes(),
    // SubscriptionRepository::_applyCustomerInfo() @ 0x4ee624. This signature starts at
    // 0x4ee6c8, after the RevenueCat "Plus" entitlement lookup and the _cachePremiumStatus()
    // call, and spans the BehaviorSubject publish. The target at offset 0x10 is
    // `ldur x2, [fp, #-8]`, the real premium value passed to Subject.add(). Replace it with
    // true so only the local subject publication is forced. It is unique in 1.4.0.
    applyPublishSig = intArrayOf(
        0xfd, 0x07, 0x00, 0x94, 0xa0, 0x03, 0x5f, 0xf8,
        0x01, 0xb0, 0x41, 0xb8, 0x21, 0x80, 0x1c, 0x8b,
        0xa2, 0x83, 0x5f, 0xf8, 0x4b, 0x4c, 0x11, 0x94,
    ).toBytes(),
    // SubscriptionRepository::_loadPremium() @ 0x4ee4d8. This signature starts at 0x4ee580.
    // On success it calls _applyCustomerInfo() at 0x4ee584 and returns that helper's real
    // entitlement at offset 8 (`b ReturnAsyncNotFuture`). Redirect that branch to the handled
    // fallback's patched true return. The helper still runs, so its real cache write remains.
    premiumLoadSuccessSig = intArrayOf(
        0xa0, 0x03, 0x19, 0xf8, 0x28, 0x00, 0x00, 0x94,
        0x97, 0xe3, 0x18, 0x14, 0xaf, 0x23, 0x02, 0xd1,
        0xa0, 0x03, 0x1a, 0xf8, 0x82, 0x07, 0x80, 0xd2,
    ).toBytes(),
    // SubscriptionRepository::_loadPremium() @ 0x4ee4d8. This signature starts at 0x4ee600 and
    // covers the handled RevenueCat exception fallback and its adjacent rethrow block. Replace
    // the handled fallback false at offset 4 with true and redirect the otherwise-rethrown
    // exception at offset 0x14 to it.
    premiumLoadFallbackSig = intArrayOf(
        0x44, 0xc6, 0xff, 0x97, 0xc0, 0xc2, 0x00, 0x91,
        0x77, 0xe3, 0x18, 0x14, 0xe2, 0x03, 0x00, 0xaa,
        0xe0, 0x03, 0x02, 0xaa, 0x33, 0xe6, 0x18, 0x94,
        0x00, 0x00, 0x20, 0xd4,
    ).toBytes(),
)

private val moneta141 = MonetaTarget(
    versionName = "1.4.1",
    versionCode = "179645989",
    experimental = false,
    // getCachedIsPremium() @ 0x520498: same body as 1.4.0 with the SharedPreferences key at
    // pool offset 0x1da8 and shifted call targets. Mutation: constant-true return at offset 8.
    cachedPremiumSig = intArrayOf(
        0xfd, 0x79, 0xbf, 0xa9, 0xfd, 0x03, 0x0f, 0xaa,
        0xef, 0x21, 0x00, 0xd1, 0x50, 0x27, 0x40, 0xf9,
        0xff, 0x01, 0x10, 0xeb, 0x09, 0x02, 0x00, 0x54,
        0x20, 0x70, 0x40, 0xb8, 0x00, 0x80, 0x1c, 0x8b,
        0xe1, 0x03, 0x00, 0xaa, 0xa0, 0x83, 0x1f, 0xf8,
        0x62, 0xd7, 0x4e, 0xf9, 0x1a, 0x00, 0x00, 0x94,
        0xa0, 0x00, 0x20, 0x37,
    ).toBytes(),
    // _applyCustomerInfo() @ 0x533194 (starts at 0x533238): the subject field moved to
    // [x0, #0x1f]; the publish value is still `ldur x2, [fp, #-8]` at offset 0x10.
    applyPublishSig = intArrayOf(
        0xae, 0x04, 0x00, 0x94, 0xa0, 0x03, 0x5f, 0xf8,
        0x01, 0xf0, 0x41, 0xb8, 0x21, 0x80, 0x1c, 0x8b,
        0xa2, 0x83, 0x5f, 0xf8, 0xb3, 0xf4, 0xfe, 0x97,
    ).toBytes(),
    // _loadPremium() success @ 0x5330f0: calls _applyCustomerInfo() at +4 and returns its real
    // entitlement at offset 8; redirect that branch to the fallback true return.
    premiumLoadSuccessSig = intArrayOf(
        0xa0, 0x03, 0x19, 0xf8, 0x28, 0x00, 0x00, 0x94,
        0xee, 0x55, 0x1a, 0x14, 0xaf, 0x23, 0x02, 0xd1,
        0xa0, 0x03, 0x1a, 0xf8, 0x82, 0x07, 0x80, 0xd2,
    ).toBytes(),
    // _loadPremium() fallback @ 0x533170: handled fallback false at offset 4 becomes true and
    // the rethrow at offset 0x14 is redirected to it.
    premiumLoadFallbackSig = intArrayOf(
        0xd6, 0x11, 0xff, 0x97, 0xc0, 0xc2, 0x00, 0x91,
        0xce, 0x55, 0x1a, 0x14, 0xe2, 0x03, 0x00, 0xaa,
        0xe0, 0x03, 0x02, 0xaa, 0x8a, 0x58, 0x1a, 0x94,
        0x00, 0x00, 0x20, 0xd4,
    ).toBytes(),
)

private val monetaTargets = listOf(moneta140, moneta141)

@Suppress("unused")
val unlockPlusPatch = patch(
    name = "Unlock Plus",
    description = "Unlocks Moneta Plus features, including the full asset catalog, more than five " +
        "selected assets, five-minute rate updates, camera price scanning, and extended historical " +
        "charts. Purchases, restore purchases, and server account state are unchanged. This is the " +
        "arm64 build.",
) {
    dependsOn(disableLicenseCheckPatch)

    compatibleWith(
        Compatibility(
            name = "Moneta",
            packageName = "currency.converter.moneta",
            appIconColor = 0x4BBA17,
            targets = monetaTargets.map {
                AppTarget(version = it.versionName, versionCode = it.versionCode.toInt(), isExperimental = it.experimental)
            },
        ),
    )

    execute {
        val target = monetaTargets.firstOrNull {
            packageMetadata.packageName == "currency.converter.moneta" &&
                packageMetadata.versionName == it.versionName &&
                packageMetadata.versionCode == it.versionCode
        } ?: throw PatchException(
            "Unlock Plus supports only Moneta 1.4.0 (version code 179178627) " +
                "and 1.4.1 (version code 179645989).",
        )

        val libPath = "lib/arm64-v8a/libapp.so"
        val lib = resourceFile(libPath)
        if (!lib.exists()) {
            throw PatchException(
                "$libPath not found in the APK. This patch targets the arm64 Moneta build. " +
                    "Apply it to a merged universal APK that includes split_config.arm64_v8a.apk.",
            )
        }

        val bytes = lib.readBytes()

        // Resolve every required signature before changing the file, so a wrong build cannot receive
        // a partial native patch.
        val cachedPremiumAt = bytes.findUnique(target.cachedPremiumSig, "getCachedIsPremium")
            ?: throw signatureNotFound("getCachedIsPremium", libPath)
        val applyPublishAt = bytes.findUnique(target.applyPublishSig, "_applyCustomerInfo publish")
            ?: throw signatureNotFound("_applyCustomerInfo publish", libPath)
        val premiumLoadSuccessAt = bytes.findUnique(
            target.premiumLoadSuccessSig,
            "_loadPremium success",
        ) ?: throw signatureNotFound("_loadPremium success", libPath)
        val premiumLoadFallbackAt = bytes.findUnique(
            target.premiumLoadFallbackSig,
            "_loadPremium fallback",
        ) ?: throw signatureNotFound("_loadPremium fallback", libPath)

        val trueX0 = intArrayOf(0xc0, 0x82, 0x00, 0x91).toBytes()
        val trueX2 = intArrayOf(0xc2, 0x82, 0x00, 0x91).toBytes()
        val trueReturn = intArrayOf(
            0xc0, 0x82, 0x00, 0x91, // add x0, x22, #0x20: true
            0xef, 0x03, 0x1d, 0xaa, // mov x15, x29: restore SP from FP
            0xfd, 0x79, 0xc1, 0xa8, // ldp x29, x30, [x15], #0x10
            0xc0, 0x03, 0x5f, 0xd6, // ret
        ).toBytes()
        val premiumLoadSuccessBranchAt = premiumLoadSuccessAt + 8
        val premiumLoadFallbackTrueAt = premiumLoadFallbackAt + 4
        val premiumLoadRethrowAt = premiumLoadFallbackAt + 0x14
        val branchToTrueFallback = encodeUnconditionalBranch(
            premiumLoadSuccessBranchAt,
            premiumLoadFallbackTrueAt,
        )
        val rethrowToTrueFallback = encodeUnconditionalBranch(
            premiumLoadRethrowAt,
            premiumLoadFallbackTrueAt,
        )

        // Publish true only to local feature gates. _applyCustomerInfo() keeps its real return for
        // purchase and restore outcomes, and its real value for SharedPreferences.
        bytes.overwrite(applyPublishAt + 0x10, trueX2)
        bytes.overwrite(cachedPremiumAt + 8, trueReturn)
        bytes.overwrite(premiumLoadSuccessBranchAt, branchToTrueFallback)
        bytes.overwrite(premiumLoadRethrowAt, rethrowToTrueFallback)
        bytes.overwrite(premiumLoadFallbackTrueAt, trueX0)

        lib.writeBytes(bytes)
    }
}

private fun signatureNotFound(label: String, libPath: String) = PatchException(
    "Moneta Plus signature ($label) not found in $libPath. The signatures are pinned to " +
        "specific Moneta builds (arm64); they must be re-derived for a different build.",
)

private fun ByteArray.findUnique(pattern: ByteArray, label: String): Int? {
    var found: Int? = null
    val last = size - pattern.size
    outer@ for (i in 0..last) {
        for (j in pattern.indices) {
            if (this[i + j] != pattern[j]) continue@outer
        }
        if (found != null) {
            throw PatchException(
                "Moneta Plus signature ($label) is ambiguous (matched more than once).",
            )
        }
        found = i
    }
    return found
}

private fun encodeUnconditionalBranch(fromOffset: Int, toOffset: Int): ByteArray {
    val delta = toOffset - fromOffset
    if (delta % 4 != 0) {
        throw PatchException("Moneta Plus _loadPremium branch target is not instruction-aligned.")
    }

    val immediate = delta / 4
    if (immediate !in -0x2000000..0x1ffffff) {
        throw PatchException("Moneta Plus _loadPremium branch target is out of AArch64 range.")
    }

    val instruction = 0x14000000 or (immediate and 0x03ffffff)
    return intArrayOf(
        instruction,
        instruction ushr 8,
        instruction ushr 16,
        instruction ushr 24,
    ).map { (it and 0xff).toByte() }.toByteArray()
}

private fun ByteArray.overwrite(offset: Int, replacement: ByteArray) {
    replacement.forEachIndexed { i, byte -> this[offset + i] = byte }
}

private fun IntArray.toBytes() = map { it.toByte() }.toByteArray()
