// Ported from Jl4cTuk/morphe-patches (GPLv3), app/template/patches/rustore/session/RestoreSecureSessionCompatibilityPatch.kt.
package app.ru_apps.rustore_jl4ctuk.session

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.rawResourcePatch
import app.ru_apps.rustore_jl4ctuk.shared.Constants.COMPATIBILITY_RUSTORE
import app.ru_apps.rustore_jl4ctuk.shared.Constants.OFFICIAL_RUSTORE_SIGNER_SHA256

private fun String.decodeHex(): ByteArray {
    require(length % 2 == 0) { "Hex string must contain complete bytes" }
    return chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}

private val officialRuStoreCertificateDigest =
    OFFICIAL_RUSTORE_SIGNER_SHA256.decodeHex()

internal data class NativeSignaturePatchSpec(
    val abi: String,
    val elfClass: Int,
    val elfMachine: Int,
    val digestOffset: Int,
    val codeOffset: Int,
    val expectedCode: ByteArray,
    val replacementCode: ByteArray,
)

internal val nativeSignaturePatchSpecs = listOf(
    NativeSignaturePatchSpec(
        abi = "arm64-v8a",
        elfClass = 2,
        elfMachine = 183,
        digestOffset = 0x87e0,
        codeOffset = 0x1594c,
        expectedCode =
            "220340f9e10216cbe00316aad3fcff97760000b4e00316aaf9030094".decodeHex(),
        replacementCode =
            "280340f98974f910200540ad000500ad760000b4e00316aaf9030094".decodeHex(),
    ),
    NativeSignaturePatchSpec(
        abi = "armeabi-v7a",
        elfClass = 1,
        elfMachine = 40,
        digestOffset = 0x3e96,
        codeOffset = 0x9c40,
        expectedCode =
            "d9f80020a8eb07013846fff729fb002f1cbf384600f088fc".decodeHex(),
        replacementCode =
            "d9f8000045f6b6517a46a2eb010121f90f0200f90f02ffe7".decodeHex(),
    ),
    NativeSignaturePatchSpec(
        abi = "x86",
        elfClass = 1,
        elfMachine = 3,
        digestOffset = 0x320e,
        codeOffset = 0x140f4,
        expectedCode =
            "29f78b450089442408897c2404893424e807f3ffff85f67408893424e84b0e0000"
                .decodeHex(),
        replacementCode =
            "568b7d008db35ae7fcffb908000000f3a55e85f6740b893424e84e0e0000909090"
                .decodeHex(),
    ),
    NativeSignaturePatchSpec(
        abi = "x86_64",
        elfClass = 2,
        elfMachine = 62,
        digestOffset = 0x8600,
        codeOffset = 0x15556,
        expectedCode =
            "4c29ed488b134c89ef4889eee8d9f3ffff4d85ed74084c89efe84c0f0000".decodeHex(),
        replacementCode =
            "488b3b488d35a030ffff6a0459f348a54d85ed74094c89efe84d0f000090".decodeHex(),
    ),
)

internal val expectedDigestStorage =
    "(base != 0) && \"DW_EH_PE_datarel".encodeToByteArray()

/** Validate every supplied ABI before returning new buffers. Originals are never modified. */
internal fun prepareNativeSignatureLibraries(libraries: Map<String, ByteArray>): Map<String, ByteArray> {
    require(libraries.isNotEmpty()) {
        "RuStore libbridge_helper.so is missing; provide a complete APK or ABI split set"
    }
    val specs = nativeSignaturePatchSpecs.associateBy { it.abi }
    val unknownAbis = libraries.keys - specs.keys
    require(unknownAbis.isEmpty()) {
        "Unsupported RuStore native ABI(s): ${unknownAbis.sorted().joinToString()}"
    }

    return libraries.mapValues { (abi, original) ->
        val spec = specs.getValue(abi)
        val requiredSize = maxOf(
            spec.digestOffset + expectedDigestStorage.size,
            spec.digestOffset + officialRuStoreCertificateDigest.size,
            spec.codeOffset + spec.expectedCode.size,
            20,
        )
        require(original.size >= requiredSize) { "RuStore native library is truncated for $abi" }
        require(
            original.copyOfRange(0, 4).contentEquals(byteArrayOf(0x7f, 0x45, 0x4c, 0x46)) &&
                original[4].toInt() == spec.elfClass && original[5].toInt() == 1 &&
                (original[18].toInt() and 0xff) == spec.elfMachine && original[19].toInt() == 0,
        ) { "RuStore native ELF architecture does not match $abi" }
        require(
            original.copyOfRange(spec.digestOffset, spec.digestOffset + expectedDigestStorage.size)
                .contentEquals(expectedDigestStorage),
        ) { "RuStore native signature digest storage anchor changed for $abi" }
        require(
            original.copyOfRange(spec.codeOffset, spec.codeOffset + spec.expectedCode.size)
                .contentEquals(spec.expectedCode),
        ) { "RuStore native signature code anchor changed for $abi" }
        require(spec.expectedCode.size == spec.replacementCode.size) {
            "RuStore native signature patch size changed for $abi"
        }

        original.copyOf().also { bytes ->
            officialRuStoreCertificateDigest.copyInto(bytes, spec.digestOffset)
            spec.replacementCode.copyInto(bytes, spec.codeOffset)
        }
    }
}

@Suppress("unused")
val restoreSecureSessionCompatibilityPatch = rawResourcePatch(
    name = "Restore secure-session compatibility",
    description =
        "Preserves RuStore secure-session requests when the APK is re-signed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_RUSTORE)

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.DISABLED
        }
    }

    execute {
        val libraryPath = Regex("^lib/([^/]+)/libbridge_helper\\.so$")
        val libraries = listApkEntries("lib/")
            .mapNotNull { path -> libraryPath.matchEntire(path)?.let { it.groupValues[1] to get(path) } }
            .toMap()
        // A single-ABI APK is valid. An absent ABI must not be read, while an
        // unexpected library in any present ABI must fail the entire operation.
        val prepared = prepareNativeSignatureLibraries(libraries.mapValues { (_, file) -> file.readBytes() })
        prepared.forEach { (abi, bytes) ->
            libraries.getValue(abi).writeBytes(bytes)
        }
        println("Restore secure-session compatibility: patched ${prepared.keys.sorted().joinToString()}")
    }
}
