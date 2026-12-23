package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativeBuild
import io.github.wunderwungiel.patches.shared.native.NativeEdit
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.NativePattern
import io.github.wunderwungiel.patches.shared.native.NativeReplacement
import io.github.wunderwungiel.patches.shared.native.hex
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
    const val premiumMessagesSha256 = "6e108a734c0a783782488a840aca70ef504c4a1a86d5a8d1cbbb89f5ba77f26f"
    const val refreshSha256 = "247c2276bd8d82b562007befc9b70638d3ad417e904bf8ccdc365a83ce43e6b9"
    const val premiumRefreshSha256 = "8ee4454cbbba7cbb7e242f177b0fa94340e5cba1867ae94f728de732ae973764"
    const val messagesRefreshSha256 = "1a0f8be6fd459e2b0a6d97514942e6546c6194fd1015919c15f2c29f610b33ee"
    const val allPatchesSha256 = "1dd0f2f3048acb147908faacc3a7fd73ddd45b4a41ae3a5f3e9509402a90b5a3"
    private const val originalSize = 0xb3e3a0
    private const val messagesSize = 0xb3e3c4
    private const val refreshSize = 0xb3f0c0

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

    private fun nativeBuild(
        input: String,
        output: String,
        edits: List<NativeEdit>,
        compatibleInputs: Map<String, String>,
    ) = NativeBuild(
        version = version,
        versionCode = versionCode,
        abi = SupportedAbi.ARM64_V8A,
        minSdk = minSdk,
        originalSha256 = input,
        patchedSha256 = output,
        edits = edits,
        compatibleInputs = compatibleInputs,
    )

    private fun le64(value: Int) = ByteArray(8) { (value.toLong() ushr (it * 8)).toByte() }

    private fun elfSizeEdits(from: Int, to: Int): List<NativeEdit> {
        val old = le64(from)
        val new = le64(to)
        val segmentPrefix = hex("0100000005000000000076000000000000007600000000000000760000000000")
        val segmentSuffix = hex("0000010000000000")
        val sectionPrefix = hex("1400000001000000060000000000000000007600000000000000760000000000")
        val sectionSuffix = hex("000000000000000040000000000000000000000000000000")
        return listOf(
            NativeEdit(
                name = "Extend executable segment for added native code",
                pattern = NativePattern(segmentPrefix + old + old + segmentSuffix),
                before = old + old,
                replacement = NativeReplacement.Bytes(new + new),
                offset = 32,
            ),
            NativeEdit(
                name = "Extend text section for added native code",
                pattern = NativePattern(sectionPrefix + old + sectionSuffix),
                before = old,
                replacement = NativeReplacement.Bytes(new),
                offset = 32,
            ),
        )
    }

    fun premiumBuilds(edits: List<NativeEdit>) = listOf(
        nativeBuild(
            nativeSha256, premiumSha256, edits,
            mapOf(
                messagesSha256 to premiumMessagesSha256,
                refreshSha256 to premiumRefreshSha256,
                messagesRefreshSha256 to allPatchesSha256,
            ),
        ),
    )

    // Refresh already covers the selector slot, so adding Messages afterwards needs no ELF edits.
    fun messagesBuilds(edits: List<NativeEdit>) = listOf(
        nativeBuild(
            nativeSha256, messagesSha256, edits + elfSizeEdits(originalSize, messagesSize),
            mapOf(premiumSha256 to premiumMessagesSha256),
        ),
        nativeBuild(
            refreshSha256, messagesRefreshSha256, edits,
            mapOf(premiumRefreshSha256 to allPatchesSha256),
        ),
    )

    fun refreshBuilds(edits: List<NativeEdit>) = listOf(
        nativeBuild(
            nativeSha256, refreshSha256, edits + elfSizeEdits(originalSize, refreshSize),
            mapOf(premiumSha256 to premiumRefreshSha256),
        ),
        nativeBuild(
            messagesSha256, messagesRefreshSha256, edits + elfSizeEdits(messagesSize, refreshSize),
            mapOf(premiumMessagesSha256 to allPatchesSha256),
        ),
    )

    fun patchNative(library: File, apply: (ByteArray) -> ByteArray) {
        if (!library.isFile) {
            throw PatchException("ARM64 libapp.so is missing. Select the complete XAPK or a merged APK, not the base split.")
        }
        library.writeBytes(apply(library.readBytes()))
    }
}
