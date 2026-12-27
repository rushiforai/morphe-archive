package tw.pamogug.core

import java.io.File

/** The one Maps build the bundled patches were written for. */
data class SupportedMaps(val versionName: String, val versionCode: Long)

data class ApkInfo(
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    /** Lower-case hex SHA-256 of each signing certificate; empty when the signature does not verify. */
    val signerSha256: List<String>,
    /** True for an .apkm/.xapk/.apks archive that has to be merged first. */
    val split: Boolean,
)

data class PatchInfo(val name: String, val description: String?, val enabledByDefault: Boolean)

/** What the phone needs of a split archive; everything else is left out. */
data class DeviceSpec(val abis: List<String>, val localeTags: List<String>, val densityDpi: Int?)

data class SigningKey(val keyStore: File, val alias: String, val password: String)

data class PatchRequest(
    val input: File,
    val bundle: File,
    val output: File,
    /** Scratch space owned by the run, deleted when it ends. */
    val workDir: File,
    val signingKey: SigningKey,
    val device: DeviceSpec?,
    /** Names of the patches to apply, or null for those enabled by default. */
    val patches: Set<String>? = null,
)

enum class PatchStep { LOADING, MERGING, PATCHING, WRITING, SIGNING }

interface PatchListener {
    fun step(step: PatchStep) {}
    /** [done] of [total] patches are applied; [name] is the one that starts now. */
    fun patch(name: String, done: Int, total: Int) {}
    fun log(message: String) {}
}

interface PatchEngine {
    fun inspect(apk: File): ApkInfo
    fun patches(bundle: File): List<PatchInfo>
    /** Blocks until [PatchRequest.output] is a signed APK. Throws, and leaves no output, if anything fails. */
    fun run(request: PatchRequest, listener: PatchListener)
}
