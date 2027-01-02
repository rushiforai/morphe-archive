package tw.pamogug.engine

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkManifest
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.apk.ApkUtils
import app.morphe.patcher.apk.SplitArchive
import app.morphe.patcher.apk.TargetDevice
import app.morphe.patcher.patch.Patch
import kotlinx.coroutines.runBlocking
import tw.pamogug.core.ApkInfo
import tw.pamogug.core.Packages
import tw.pamogug.core.PatchEngine
import tw.pamogug.core.PatchInfo
import tw.pamogug.core.PatchListener
import tw.pamogug.core.PatchRequest
import tw.pamogug.core.PatchStep
import tw.pamogug.core.SupportedMaps
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

/**
 * Runs the bundled patches with Morphe Patcher (GPLv3, https://github.com/MorpheApp/morphe-patcher).
 *
 * @param loadPatches Reads a patch bundle: from class files on a JVM, from dex on Android.
 * @param platformVersion The API level signatures are verified for.
 */
class MorphePatchEngine(
    private val platformVersion: Int,
    private val loadPatches: (File) -> Collection<Patch>,
) : PatchEngine {

    override fun inspect(apk: File): ApkInfo {
        val split = SplitArchive.isSplitArchive(apk)
        val manifest = ApkManifest.of(apk)
        val signers = if (split) withBaseModule(apk, ::signersOf) else signersOf(apk)
        return ApkInfo(manifest.packageName, manifest.versionName.orEmpty(), manifest.versionCode, signers, split)
    }

    override fun patches(bundle: File): List<PatchInfo> = loadPatches(bundle)
        .mapNotNull { patch -> patch.name?.let { PatchInfo(it, patch.description, patch.default) } }
        .sortedBy { it.name }

    /** The Maps builds the patches of [bundle] name; empty if they take any. */
    fun supported(bundle: File): List<SupportedMaps> = loadPatches(bundle)
        .flatMap { patch -> patch.compatibility.orEmpty() }
        .filter { it.packageName == Packages.STOCK_MAPS }
        .flatMap { it.targets }
        .flatMap { target ->
            val name = target.version ?: return@flatMap emptyList()
            target.versionCodes?.values?.distinct()?.map { SupportedMaps(name, it.toLong()) } ?: listOf(SupportedMaps(name, 0))
        }
        .distinct()

    override fun run(request: PatchRequest, listener: PatchListener) {
        request.output.delete()
        request.workDir.mkdirs()
        try {
            listener.step(PatchStep.LOADING)
            val available = loadPatches(request.bundle).filter { it.name != null }
            val wanted = request.patches ?: available.filter { it.default }.mapTo(HashSet()) { it.name!! }
            val missing = wanted - available.mapTo(HashSet()) { it.name!! }
            require(missing.isEmpty()) { "Not in the bundle: $missing" }
            val selected = available.filterTo(LinkedHashSet()) { it.name in wanted }

            val input = if (SplitArchive.isSplitArchive(request.input)) {
                listener.step(PatchStep.MERGING)
                val device = request.device?.let { TargetDevice(it.abis, it.localeTags, it.densityDpi) }
                ApkMerger().mergeBundle(request.input, request.workDir.resolve("merged").apply { mkdirs() }, device).apk
            } else request.input

            listener.step(PatchStep.PATCHING)
            val unsigned = request.workDir.resolve("unsigned.apk")
            val config = PatcherConfig(
                apkFile = input,
                temporaryFilesPath = request.workDir.resolve("patcher"),
                fileWorkspacePath = request.workDir.resolve("workspace"),
            )
            Patcher(config).use { patcher ->
                patcher += selected + markPatch(revisionOf(request.bundle))
                var done = 0
                runBlocking {
                    patcher { patch ->
                        patch.name?.takeIf { patch in selected }?.let { listener.patch(it, done, selected.size) }
                    }.collect { result ->
                        result.exception?.let { throw IllegalStateException("Patch failed: ${result.patch}", it) }
                        if (result.patch in selected) listener.log("applied (${++done}/${selected.size}): ${result.patch.name}")
                    }
                }
                listener.step(PatchStep.WRITING)
                patcher.writeApk(unsigned)
            }

            listener.step(PatchStep.SIGNING)
            val key = request.signingKey
            val signed = request.workDir.resolve("signed.apk")
            ApkUtils.signApk(unsigned, signed, key.alias, ApkUtils.KeyStoreDetails(key.keyStore, key.password, key.alias, key.password))
            request.output.absoluteFile.parentFile?.mkdirs()
            moveInPlace(signed, request.output)
        } catch (e: Throwable) {
            request.output.delete()
            throw e
        } finally {
            request.workDir.deleteRecursively()
        }
    }

    /** [target] is either absent or complete, also when this process is killed half way. */
    private fun moveInPlace(source: File, target: File) {
        if (source.renameTo(target)) return
        // The two are on different file systems.
        val part = target.resolveSibling("${target.name}.part")
        try {
            source.copyTo(part, overwrite = true)
            check(part.renameTo(target)) { "Cannot create $target" }
        } finally {
            part.delete()
        }
    }

    private fun signersOf(apk: File): List<String> =
        ApkUtils.verifiedSigningCertificates(apk, platformVersion).orEmpty().map { certificate ->
            MessageDigest.getInstance("SHA-256").digest(certificate.encoded).joinToString("") { "%02x".format(it) }
        }

    private fun <T> withBaseModule(archive: File, block: (File) -> T): T {
        val base = File.createTempFile("base", ".apk")
        try {
            ZipFile(archive).use { zip ->
                val entry = requireNotNull(SplitArchive.baseModule(zip)) { "No base APK in the archive" }
                zip.getInputStream(entry).use { input -> base.outputStream().use(input::copyTo) }
            }
            return block(base)
        } finally {
            base.delete()
        }
    }
}
