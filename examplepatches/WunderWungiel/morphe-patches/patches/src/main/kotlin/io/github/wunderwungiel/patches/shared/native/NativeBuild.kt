package io.github.wunderwungiel.patches.shared.native

import app.morphe.patcher.patch.SupportedAbi

internal data class NativeEdit(
    val name: String,
    val pattern: NativePattern,
    val before: ByteArray,
    val replacement: NativeReplacement,
    val offset: Int = 0,
)

internal sealed interface NativeReplacement {
    data class Bytes(val bytes: ByteArray) : NativeReplacement
    data class BranchLink(val target: NativePattern) : NativeReplacement
}

/** One independently analyzed app release; signatures do not imply support for other builds. */
internal data class NativeBuild(
    val version: String,
    val versionCode: Int,
    val abi: SupportedAbi,
    val minSdk: Int,
    val originalSha256: String,
    val patchedSha256: String,
    val edits: List<NativeEdit>,
    /** Exact input -> output hashes when another independent patch has already run. */
    val compatibleInputs: Map<String, String> = emptyMap(),
)

internal fun hex(value: String) = value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
