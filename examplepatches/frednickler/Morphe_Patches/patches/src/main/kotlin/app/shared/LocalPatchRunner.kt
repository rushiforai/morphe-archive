package app.shared

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.dex.BytecodeMode
import app.morphe.patcher.dex.DexVerifier
import app.morphe.patcher.patch.Patch
import java.io.File
import java.io.FileOutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking

/**
 * Configuration describing how to locally patch an app without any hardcoded machine paths.
 *
 * By default, all paths resolve relative to the repository root:
 * - Input:  `apps/<appKey>/apks/` (auto-detects `.xapk`, `.apkm`, `.zip`, or `.apk`)
 * - Output: `apps/<appKey>/output/unsigned/` (ready for `zipalign -P 16 4` + `apksigner`)
 * - Work:   `apps/<appKey>/work/` (automatically cleaned up unless `--keep-work` is passed)
 */
data class LocalPatchSpec(
    val appKey: String,
    val displayName: String,
    val packageName: String,
    val patches: Set<Patch<*>>,
    val ignoreCompatibility: Boolean = true,
    val nativeLibPath: String? = null,
    val nativeAnchors: List<Pair<String, Pair<String, String>>> = emptyList(),
)

/**
 * Shared, zero-hardcode local patch runner used by Into the Dead 2, True Surf, and Swellnet.
 *
 * ### Default mode (Standalone Single APK — individually installable)
 * Accepts an archive bundle (`.xapk`, `.apkm`, `.zip`), a directory of split `.apk` files, or a
 * single `.apk`. Merges all split APKs into ONE standalone `.apk` via Morphe's `ApkMerger`
 * (stripping `requiredSplitTypes` / `com.android.vending.splits.required` and setting
 * `android:extractNativeLibs="true"`), applies Morphe bytecode patches + ARM64 native hex patches
 * (if configured), and writes a single unsigned APK (`<appKey>-patched.apk`) so each app can be
 * installed individually via `adb install -r` or by tapping the `.apk` on a physical phone.
 *
 * ### Split mode (`--splits` / `-Psplits=true`)
 * Preserves the original split-APK layout (patching base + native split and setting
 * `android:extractNativeLibs="true"` on the base APK) for `adb install-multiple -r`.
 */
object LocalPatchRunner {

    private val NON_ARM64_ABI_PATTERNS = listOf(
        "armeabi_v7a",
        "armeabi-v7a",
        "armeabi",
        "x86_64",
        "x86",
        "mips",
    )

    fun run(spec: LocalPatchSpec, args: Array<String>) = runBlocking {
        val parsed = parseArgs(args)
        val repoRoot = resolveRepoRoot()
        val appDir = File(repoRoot, "apps/${spec.appKey}")

        val inputFile = parsed.input?.let(::File)
            ?: autoDetectInput(File(appDir, "apks"), spec.packageName)
            ?: error(
                "No input APK/XAPK/APKM/ZIP found in ${File(appDir, "apks").absolutePath}.\n" +
                    "Drop the original app bundle into apps/${spec.appKey}/apks/ or pass -Pinput=/path/to/file."
            )

        require(inputFile.exists()) { "Input path does not exist: ${inputFile.absolutePath}" }

        val outputRoot = parsed.output?.let(::File) ?: File(appDir, "output")
        val unsignedDir = File(outputRoot, "unsigned")
        val workDir = parsed.work?.let(::File) ?: File(appDir, "work")

        if (unsignedDir.exists()) unsignedDir.deleteRecursively()
        unsignedDir.mkdirs()
        if (workDir.exists()) workDir.deleteRecursively()
        workDir.mkdirs()

        val modeLabel = if (parsed.splits) "Split APKs (--splits)" else "Standalone Single APK"
        println("============================================================")
        println("  ${spec.displayName} Local Patch Runner")
        println("  Package : ${spec.packageName}")
        println("  Mode    : $modeLabel")
        println("  Input   : ${inputFile.absolutePath}")
        println("  Output  : ${unsignedDir.absolutePath}")
        println("============================================================")

        try {
            val extractedDir = File(workDir, "extracted")
            val allSplitApks = collectSplitApks(inputFile, extractedDir)
            require(allSplitApks.isNotEmpty()) {
                "No .apk files found inside ${inputFile.absolutePath}"
            }

            if (!parsed.splits) {
                runStandaloneMode(spec, allSplitApks, workDir, unsignedDir)
            } else {
                runSplitsMode(spec, allSplitApks, workDir, unsignedDir)
            }
        } finally {
            if (!parsed.keepWork && workDir.exists()) {
                workDir.deleteRecursively()
                println("Cleaned temporary work directory: ${workDir.name}")
            }
        }
    }

    /**
     * Merges split APKs into a single standalone APK, applies Morphe + native patches, and writes
     * `apps/<appKey>/output/unsigned/<appKey>-patched.apk`.
     */
    private suspend fun runStandaloneMode(
        spec: LocalPatchSpec,
        allSplitApks: List<File>,
        workDir: File,
        unsignedDir: File,
    ) {
        val filteredSplits = filterToArm64SplitsIfPresent(allSplitApks)
        val mergeStagingDir = File(workDir, "merge_staging").apply { mkdirs() }
        for (apk in filteredSplits) {
            apk.copyTo(File(mergeStagingDir, apk.name), overwrite = true)
        }
        val mergedApk = File(workDir, "${spec.appKey}-merged.apk")
        println("Preparing standalone APK from ${filteredSplits.size} APK(s) (extractNativeLibs=true)...")
        ApkMerger().merge(
            inputFile = mergeStagingDir,
            outputFile = mergedApk,
            extractNativeLibs = true,
        )
        println("Prepared standalone APK : ${mergedApk.name} (${mergedApk.length() / (1024 * 1024)} MB)")
        val targetApk: File = mergedApk

        val newDexFiles = applyMorpheBytecodePatches(spec, targetApk, workDir)

        val hasNativeLib = spec.nativeLibPath != null && zipContains(targetApk, spec.nativeLibPath)
        val outFile = File(unsignedDir, "${spec.appKey}-patched.apk")
        rewriteApk(
            inputApk = targetApk,
            outputApk = outFile,
            replacementDexFiles = newDexFiles,
            nativeLibPath = if (hasNativeLib) spec.nativeLibPath else null,
            nativeAnchors = if (hasNativeLib) spec.nativeAnchors else emptyList(),
        )

        if (spec.nativeLibPath != null && !hasNativeLib) {
            println(
                "WARNING: Native library ${spec.nativeLibPath} was not found in the merged APK.\n" +
                    "Make sure you provided the full XAPK/APKM/ZIP bundle (including arm64-v8a split)."
            )
        }

        println("Done! Standalone unsigned APK ready: ${outFile.absolutePath}")
        println("Next step: run `./scripts/patch-app.sh ${spec.appKey}` to 16KB-align & sign (add `--install` for ADB).")
    }

    /**
     * Preserves the split-APK structure (`--splits` mode) for `adb install-multiple -r`.
     */
    private suspend fun runSplitsMode(
        spec: LocalPatchSpec,
        allSplitApks: List<File>,
        workDir: File,
        unsignedDir: File,
    ) {
        val splitApks = filterToArm64SplitsIfPresent(allSplitApks)
        val baseApk = identifyBaseApk(splitApks, spec.packageName)
        println("Detected base APK : ${baseApk.name} (${splitApks.size} APK(s) kept)")

        val newDexFiles = applyMorpheBytecodePatches(spec, baseApk, workDir)

        val baseHasNativeLib = spec.nativeLibPath != null && zipContains(baseApk, spec.nativeLibPath)
        val baseOutFile = File(unsignedDir, baseApk.name)
        rewriteApk(
            inputApk = baseApk,
            outputApk = baseOutFile,
            replacementDexFiles = newDexFiles,
            nativeLibPath = if (baseHasNativeLib) spec.nativeLibPath else null,
            nativeAnchors = if (baseHasNativeLib) spec.nativeAnchors else emptyList(),
        )
        println("Wrote patched base APK: ${baseOutFile.name}")

        var nativePatched = baseHasNativeLib
        val otherSplits = splitApks.filter { it.absolutePath != baseApk.absolutePath }
        for (split in otherSplits) {
            val outSplit = File(unsignedDir, split.name)
            if (spec.nativeLibPath != null && !nativePatched && zipContains(split, spec.nativeLibPath)) {
                println("Patching native library inside split: ${split.name}")
                rewriteApk(
                    inputApk = split,
                    outputApk = outSplit,
                    replacementDexFiles = emptyMap(),
                    nativeLibPath = spec.nativeLibPath,
                    nativeAnchors = spec.nativeAnchors,
                )
                nativePatched = true
                println("Wrote patched native split: ${outSplit.name}")
            } else {
                stripSignaturesAndCopyApk(split, outSplit)
            }
        }

        if (spec.nativeLibPath != null && !nativePatched) {
            println(
                "WARNING: Native library ${spec.nativeLibPath} was not found in any APK.\n" +
                    "Make sure you provided the full XAPK/APKM/ZIP bundle (including arm64-v8a split)."
            )
        }

        println("Done! Unsigned split APK set ready in: ${unsignedDir.absolutePath}")
    }

    private suspend fun applyMorpheBytecodePatches(
        spec: LocalPatchSpec,
        apkFile: File,
        workDir: File,
    ): Map<String, File> {
        val patcherTemp = File(workDir, "morphe_temp").apply { mkdirs() }
        val noopVerifier = object : DexVerifier {
            override fun verifyDexFile(dexFile: File) {}
            override fun verifyDexDirectory(dexDir: File) {}
            override fun verifyApkFile(apkFile: File) {}
        }

        val config = PatcherConfig(
            apkFile,
            patcherTemp,
            null,
            null,
            spec.ignoreCompatibility,
            emptySet(),
            BytecodeMode.FULL,
            noopVerifier
        )

        val patcher = Patcher(config)
        patcher.plusAssign(spec.patches)

        println("Applying ${spec.patches.size} Morphe patch(es)...")
        patcher.invoke().collect { progress ->
            val status = if (progress.exception == null) "OK" else "FAILED: ${progress.exception}"
            println("  -> ${progress.patch.name ?: "internal"}: $status")
            progress.exception?.let { throw it }
        }

        val result = patcher.get()
        println("Patched DEX count : ${result.dexFiles.size}")

        val dexDir = File(patcherTemp, "patched/dex")
        return dexDir.listFiles()?.associateBy { it.name } ?: emptyMap()
    }

    /**
     * When a split bundle ships multiple CPU architecture splits (e.g. `arm64_v8a` + `armeabi_v7a`
     * or `arm64_v8a` + `x86_64`), drop the non-ARM64 ABI splits so:
     * 1. The merged APK is smaller and cleanly targets modern ARM64 Android devices/emulators.
     * 2. Devices can never accidentally load an unpatched 32-bit or x86_64 native library.
     */
    private fun filterToArm64SplitsIfPresent(apks: List<File>): List<File> {
        val hasArm64 = apks.any {
            val lower = it.name.lowercase()
            lower.contains("arm64_v8a") || lower.contains("arm64-v8a")
        }
        if (!hasArm64) return apks

        val kept = mutableListOf<File>()
        for (apk in apks) {
            val lower = apk.name.lowercase()
            val isOtherAbi = (lower.contains("config.") || lower.contains("split_config.")) &&
                NON_ARM64_ABI_PATTERNS.any { abi ->
                    lower.contains(".$abi.") || lower.endsWith("_$abi.apk") || lower.endsWith("-$abi.apk")
                }
            if (isOtherAbi) {
                println("Skipping non-ARM64 ABI split: ${apk.name}")
            } else {
                kept += apk
            }
        }
        return kept
    }

    private data class CliArgs(
        val input: String? = null,
        val output: String? = null,
        val work: String? = null,
        val keepWork: Boolean = false,
        val splits: Boolean = false,
    )

    private fun parseArgs(args: Array<String>): CliArgs {
        var input: String? = null
        var output: String? = null
        var work: String? = null
        var keepWork = false
        var splits = false
        var i = 0
        while (i < args.size) {
            when (args[i]) {
                "--input", "-i" -> input = args.getOrNull(++i)
                "--output", "-o" -> output = args.getOrNull(++i)
                "--work", "-w" -> work = args.getOrNull(++i)
                "--keep-work" -> keepWork = true
                "--splits" -> splits = true
                else -> {
                    if (!args[i].startsWith("-") && input == null) {
                        input = args[i]
                    }
                }
            }
            i++
        }
        return CliArgs(input = input, output = output, work = work, keepWork = keepWork, splits = splits)
    }

    private fun resolveRepoRoot(): File {
        var dir = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (File(dir, "settings.gradle.kts").exists() && File(dir, "apps").exists()) {
                return dir
            }
            dir = dir.parentFile ?: return File(System.getProperty("user.dir")).canonicalFile
        }
        return File(System.getProperty("user.dir")).canonicalFile
    }

    private fun autoDetectInput(apksDir: File, packageName: String): File? {
        if (!apksDir.exists() || !apksDir.isDirectory) return null
        val files = apksDir.listFiles()?.filter { it.isFile && !it.name.startsWith(".") } ?: return null

        val bundle = files
            .filter { it.extension.lowercase() in setOf("xapk", "apkm", "zip") }
            .maxByOrNull { it.lastModified() }
        if (bundle != null) return bundle

        val apks = files.filter { it.extension.equals("apk", ignoreCase = true) }
        if (apks.size > 1) return apksDir
        if (apks.size == 1) return apks.first()

        val subDirWithApks = apksDir.listFiles()?.firstOrNull { sub ->
            sub.isDirectory && (sub.listFiles()?.any { it.extension.equals("apk", ignoreCase = true) } == true)
        }
        if (subDirWithApks != null) return subDirWithApks

        return files.firstOrNull { it.name.contains(packageName, ignoreCase = true) }
    }

    private fun collectSplitApks(input: File, extractDir: File): List<File> {
        if (input.isDirectory) {
            return input.listFiles()
                ?.filter { it.isFile && it.extension.equals("apk", ignoreCase = true) }
                ?.sortedBy { it.name }
                ?: emptyList()
        }

        if (input.extension.equals("apk", ignoreCase = true)) {
            return listOf(input)
        }

        extractDir.mkdirs()
        val extracted = mutableListOf<File>()
        ZipFile(input).use { zip ->
            val entries = zip.entries()
            while (entries.hasMoreElements()) {
                val entry = entries.nextElement()
                if (!entry.isDirectory && entry.name.endsWith(".apk", ignoreCase = true)) {
                    val outFile = File(extractDir, File(entry.name).name)
                    zip.getInputStream(entry).use { ins ->
                        FileOutputStream(outFile).use { outs -> ins.copyTo(outs) }
                    }
                    extracted += outFile
                }
            }
        }
        return extracted.sortedBy { it.name }
    }

    private fun identifyBaseApk(apks: List<File>, packageName: String): File {
        if (apks.size == 1) return apks.first()
        return apks.firstOrNull { it.name.equals("base.apk", ignoreCase = true) }
            ?: apks.firstOrNull { it.name.equals("$packageName.apk", ignoreCase = true) }
            ?: apks.firstOrNull {
                val lower = it.name.lowercase()
                !lower.startsWith("split_") && !lower.startsWith("config.")
            }
            ?: apks.maxBy { it.length() }
    }

    private fun zipContains(zipFile: File, entryPath: String): Boolean =
        ZipFile(zipFile).use { it.getEntry(entryPath) != null }

    private fun rewriteApk(
        inputApk: File,
        outputApk: File,
        replacementDexFiles: Map<String, File>,
        nativeLibPath: String?,
        nativeAnchors: List<Pair<String, Pair<String, String>>>,
    ) {
        ZipFile(inputApk).use { zipIn ->
            ZipOutputStream(FileOutputStream(outputApk)).use { zipOut ->
                val entries = zipIn.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    if (isSignatureEntry(name)) continue
                    if (replacementDexFiles.containsKey(name)) continue

                    if (nativeLibPath != null && name == nativeLibPath) {
                        val bytes = zipIn.getInputStream(entry).readBytes()
                        applyNativeAnchors(bytes, name, nativeAnchors)
                        writeStoredEntry(zipOut, name, bytes)
                    } else if (name == "resources.arsc" || (name.endsWith(".so") && entry.method == ZipEntry.STORED)) {
                        val bytes = zipIn.getInputStream(entry).readBytes()
                        writeStoredEntry(zipOut, name, bytes)
                    } else if (entry.method == ZipEntry.STORED) {
                        val bytes = zipIn.getInputStream(entry).readBytes()
                        writeStoredEntry(zipOut, name, bytes)
                    } else {
                        zipOut.putNextEntry(ZipEntry(name))
                        zipIn.getInputStream(entry).copyTo(zipOut)
                        zipOut.closeEntry()
                    }
                }

                replacementDexFiles.toSortedMap().forEach { (fileName, file) ->
                    zipOut.putNextEntry(ZipEntry(fileName))
                    file.inputStream().use { it.copyTo(zipOut) }
                    zipOut.closeEntry()
                }
            }
        }
    }

    private fun stripSignaturesAndCopyApk(inputApk: File, outputApk: File) {
        ZipFile(inputApk).use { zipIn ->
            ZipOutputStream(FileOutputStream(outputApk)).use { zipOut ->
                val entries = zipIn.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    if (isSignatureEntry(name)) continue

                    if (entry.method == ZipEntry.STORED) {
                        val bytes = zipIn.getInputStream(entry).readBytes()
                        writeStoredEntry(zipOut, name, bytes)
                    } else {
                        zipOut.putNextEntry(ZipEntry(name))
                        zipIn.getInputStream(entry).copyTo(zipOut)
                        zipOut.closeEntry()
                    }
                }
            }
        }
    }

    private fun applyNativeAnchors(
        bytes: ByteArray,
        libName: String,
        anchors: List<Pair<String, Pair<String, String>>>,
    ) {
        for ((label, patterns) in anchors) {
            val (findHex, replaceHex) = patterns
            val findBytes = hexToBytes(findHex)
            val replaceBytes = hexToBytes(replaceHex)
            require(findBytes.size == replaceBytes.size) {
                "Anchor length mismatch for $label: find=${findBytes.size} vs replace=${replaceBytes.size}"
            }

            val matches = findAllOffsets(bytes, findBytes)
            when (matches.size) {
                1 -> {
                    val offset = matches.first()
                    replaceBytes.copyInto(bytes, offset)
                    println("  -> Native patch [$label] applied to $libName @ 0x${offset.toString(16)}")
                }
                0 -> error(
                    "Native anchor NOT FOUND in $libName: $label\n" +
                        "Run `python3 scripts/verify-anchors.py` to inspect broken anchors for this app version."
                )
                else -> error(
                    "Native anchor AMBIGUOUS (${matches.size} matches) in $libName: $label"
                )
            }
        }
    }

    private fun isSignatureEntry(name: String): Boolean =
        name.startsWith("META-INF/") && (name.endsWith(".SF") || name.endsWith(".RSA") || name.endsWith(".DSA") || name.endsWith(".EC") || name.endsWith(".MF"))

    private fun writeStoredEntry(zipOut: ZipOutputStream, name: String, bytes: ByteArray) {
        val entry = ZipEntry(name).apply {
            method = ZipEntry.STORED
            size = bytes.size.toLong()
            compressedSize = bytes.size.toLong()
            crc = CRC32().apply { update(bytes) }.value
        }
        zipOut.putNextEntry(entry)
        zipOut.write(bytes)
        zipOut.closeEntry()
    }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = hex.replace(" ", "")
        return ByteArray(clean.length / 2) { clean.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    }

    private fun findAllOffsets(haystack: ByteArray, needle: ByteArray): List<Int> {
        val offsets = mutableListOf<Int>()
        var i = 0
        val limit = haystack.size - needle.size
        while (i <= limit) {
            var match = true
            for (j in needle.indices) {
                if (haystack[i + j] != needle[j]) {
                    match = false
                    break
                }
            }
            if (match) {
                offsets += i
                i += needle.size
            } else {
                i++
            }
        }
        return offsets
    }
}
