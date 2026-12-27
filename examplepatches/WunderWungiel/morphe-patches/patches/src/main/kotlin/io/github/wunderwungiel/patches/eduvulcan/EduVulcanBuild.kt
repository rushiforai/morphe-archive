package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativeBuild
import io.github.wunderwungiel.patches.shared.native.NativeEdit
import io.github.wunderwungiel.patches.shared.native.NativeLibraries
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.NativePattern
import io.github.wunderwungiel.patches.shared.native.NativeReplacement
import io.github.wunderwungiel.patches.shared.native.hex
import java.io.File

internal object EduVulcanBuild {
    const val packageName = "pl.edu.vulcan.hebe.ce"
    const val version = "26.09.02 (G)"
    const val versionCode = 1042
    private const val minSdk = 29
    const val nativePath = "lib/arm64-v8a/libapp.so"
    const val nativeSha256 = "e0214f31826c94f0c34fa4be94066d2503aa811cbde9c567e45b5e2867ff13e7"
    const val premiumSha256 = "18be9ffdd6d0d1d2e78611405b7198c500ad429d2ac983466ecc52c8fe3dd666"
    const val messagesSha256 = "99825e0ef13b431bb128d9d6901ab953d949ad29a7ea85672ddace72d5747d2f"
    const val premiumMessagesSha256 = "14cdcaf57c5b807dc2406e0f3dd5c4c9ff18b57d9692c4c0d35ba4c754e1bae3"
    const val refreshSha256 = "92056c9a26c566e4a4d1fa135825ea43419f5f1b1d8a8f0fcf5cd6571aeb058e"
    const val premiumRefreshSha256 = "aaa0aec5b05a8188d4ea9987e2c1dff16cc41b60a3adcf35672826b83ce6d717"
    const val messagesRefreshSha256 = "b6a48efd9314c7f091a902e389a5f8d2cc21f5866df365365fcdd09d03954b81"
    const val allPatchesSha256 = "8b66af0f0432a27a4c4776744c057bc6c241692083ed3ed99e3346474df48591"
    private const val originalSize = 0xb3e930
    private const val messagesSize = 0xb3e954
    private const val refreshSize = 0xb3ff1c

    val dexSha256 = mapOf(
        "classes.dex" to "4eb612ae2bd0a7a8a16b150dc4fa695eb230022ef355d20397d47f2a5329e909",
        "classes2.dex" to "9075412a8d65396d0e28556affcb21a34fa45289c87ebc9490da62d21b5f499a",
    )

    val compatibility = Compatibility(
        packageName = packageName,
        name = "eduVULCAN",
        // The APKPure XAPK of this version is a different build.
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x006BD6,
        signatures = setOf("7fbb10cf07b3029bb74efbe528167dad4fe4adb92dac2b650d18cba3b71f6388"),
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
        if (!library.isFile) throw NativeLibraries.missing("eduVULCAN", "ARM64")
        library.writeBytes(apply(library.readBytes()))
    }
}
