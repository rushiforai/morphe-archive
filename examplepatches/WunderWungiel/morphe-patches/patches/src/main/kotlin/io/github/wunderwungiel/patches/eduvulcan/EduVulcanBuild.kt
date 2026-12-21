package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativeBuild
import io.github.wunderwungiel.patches.shared.native.NativeEdit
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import java.io.File

internal object EduVulcanBuild {
    const val packageName = "pl.edu.vulcan.hebe.ce"
    const val version = "26.09.01 (G)"
    const val versionCode = 1037
    private const val minSdk = 32
    const val nativePath = "lib/arm64-v8a/libapp.so"
    const val nativeSha256 = "c64f7c56544fc1f908e21924c6db69b673315a0aeabdaf74892832e05d8bf364"
    const val premiumSha256 = "b88c0dc720942a5fd024831bb2a700eb9b2a3fbb11267e1adc2adb6b326e24c1"
    const val messagesSha256 = "7e45e51bdf5b5767b928db4a2a8aa9e22197004faf5ca8fca04005de547be8ae"
    /** Both patches, in either order. */
    const val combinedSha256 = "6e108a734c0a783782488a840aca70ef504c4a1a86d5a8d1cbbb89f5ba77f26f"
    val dexSha256 = mapOf(
        "classes.dex" to "6c47630a8656be6f5e2a1b17fdc1f1fe3e28632bb3c7bf59759f3d9d00b3dd60",
        "classes2.dex" to "9075412a8d65396d0e28556affcb21a34fa45289c87ebc9490da62d21b5f499a",
    )

    val compatibility = Compatibility(
        packageName = packageName,
        name = "eduVULCAN",
        targets = listOf(AppTarget(
            version = version,
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to versionCode),
            minSdk = minSdk,
            isExperimental = false,
        )),
    )

    fun validate(metadata: PackageMetadata) {
        if (metadata.packageName != packageName || metadata.versionName != version ||
            metadata.versionCode != versionCode.toString()) {
            throw PatchException("Only the analyzed eduVULCAN $version ($versionCode) build is accepted.")
        }
    }

    fun validateDex(path: String, dex: File) {
        if (!dex.isFile || NativePatcher.sha256(dex.readBytes()) != dexSha256.getValue(path)) {
            throw PatchException("eduVULCAN requires the original analyzed $path.")
        }
    }

    fun nativeBuild(patchedSha256: String, edits: List<NativeEdit>, compatibleInputs: Map<String, String>) = NativeBuild(
        version = version,
        versionCode = versionCode,
        abi = SupportedAbi.ARM64_V8A,
        minSdk = minSdk,
        originalSha256 = nativeSha256,
        patchedSha256 = patchedSha256,
        edits = edits,
        compatibleInputs = compatibleInputs,
    )

    fun patchNative(library: File, apply: (ByteArray) -> ByteArray) {
        if (!library.isFile) {
            throw PatchException("ARM64 libapp.so is missing. Select the complete XAPK or a merged APK, not the base split.")
        }
        library.writeBytes(apply(library.readBytes()))
    }
}
