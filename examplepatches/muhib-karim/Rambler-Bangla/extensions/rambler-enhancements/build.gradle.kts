import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Properties
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.ZipInputStream

extension {
    name = "extensions/rambler-enhancements.rve"
}

val offlineNativeJavaDir = layout.buildDirectory.dir("generated/offlineNativeJava")
val offlineNativeAssetsDir = layout.buildDirectory.dir("generated/offlineNativeAssets")
val skipNativeOfflineBuild = providers.gradleProperty("skipNativeOfflineBuild")
    .map(String::toBoolean)
    .orElse(false)
    .get()

android {
    namespace = "dev.abotmaker.ramblerenhancements"

    defaultConfig {
        minSdk = 26
    }

    sourceSets.named("main") {
        // Hosts rambler_ml/*.bin.gz for JVM/Robolectric tests and patches module resource bundling.
        resources.directories.clear()
        resources.directories.add("src/main/resources")
        java.directories.add(offlineNativeJavaDir.get().asFile.absolutePath)
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        checkOnly += "NewApi"
    }
}

configurations.configureEach {
    if (!name.contains("Test", ignoreCase = true) && !name.contains("Lint", ignoreCase = true)) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains", module = "annotations")
    }
}

dependencies {
    implementation("org.itadaki:bzip2:0.9.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

fun sha256Hex(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

fun assertElf16KbAligned(file: File, bytes: ByteArray) {
    require(bytes.size >= 64 && bytes[0] == 0x7F.toByte() && bytes[1] == 'E'.code.toByte()
            && bytes[2] == 'L'.code.toByte() && bytes[3] == 'F'.code.toByte() && bytes[4] == 2.toByte()) {
        "Invalid ELF64 binary: $file"
    }
    val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    val phoff = buf.getLong(32).toInt()
    val phentsize = buf.getShort(54).toInt() and 0xFFFF
    val phnum = buf.getShort(56).toInt() and 0xFFFF
    var loadCount = 0
    for (i in 0 until phnum) {
        val off = phoff + i * phentsize
        val pType = buf.getInt(off)
        if (pType == 1) { // PT_LOAD
            loadCount++
            val pAlign = buf.getLong(off + 48)
            require(pAlign >= 16_384L && pAlign % 16_384L == 0L) {
                "${file.name} PT_LOAD[$i] p_align=$pAlign is not 16 KiB aligned"
            }
        }
    }
    require(loadCount > 0) { "${file.name} contains no PT_LOAD segments" }
}

fun gzipLevel9Deterministic(raw: ByteArray): ByteArray {
    val baos = ByteArrayOutputStream(raw.size / 2 + 64)
    // RFC 1952 GZIP header with zeroed MTIME for deterministic CI artifacts
    baos.write(byteArrayOf(0x1f.toByte(), 0x8b.toByte(), 0x08, 0x00, 0x00, 0x00, 0x00, 0x00, 0x02, 0x03))
    val deflater = Deflater(Deflater.BEST_COMPRESSION, true)
    try {
        deflater.setInput(raw)
        deflater.finish()
        val buf = ByteArray(16_384)
        while (!deflater.finished()) {
            val n = deflater.deflate(buf)
            if (n > 0) baos.write(buf, 0, n)
        }
    } finally {
        deflater.end()
    }
    val crc = CRC32().apply { update(raw) }.value
    val trailer = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
        .putInt(crc.toInt())
        .putInt(raw.size)
        .array()
    baos.write(trailer)
    return baos.toByteArray()
}

fun findSdkCandidates(sdkRoot: File?, localPropsFile: File?): List<File> {
    var localSdkDir: File? = null
    if (localPropsFile != null && localPropsFile.isFile) {
        val props = Properties()
        localPropsFile.inputStream().use { props.load(it) }
        props.getProperty("sdk.dir")?.takeIf { it.isNotBlank() }?.let { localSdkDir = File(it) }
    }
    return listOfNotNull(
        sdkRoot,
        localSdkDir,
        System.getenv("ANDROID_HOME")?.let(::File),
        System.getenv("ANDROID_SDK_ROOT")?.let(::File),
        File("/usr/local/lib/android/sdk").takeIf { it.isDirectory },
    ).distinct()
}

fun findNdkClang(sdkRoot: File?, localPropsFile: File?): File {
    val candidates = mutableListOf<File>()
    if (localPropsFile != null && localPropsFile.isFile) {
        val props = Properties()
        localPropsFile.inputStream().use { props.load(it) }
        props.getProperty("ndk.dir")?.takeIf { it.isNotBlank() }?.let { candidates += File(it) }
    }
    listOf("ANDROID_NDK_HOME", "ANDROID_NDK_LATEST_HOME", "ANDROID_NDK_ROOT").forEach { env ->
        System.getenv(env)?.takeIf { it.isNotBlank() }?.let { candidates += File(it) }
    }
    findSdkCandidates(sdkRoot, localPropsFile).forEach { sdk ->
        File(sdk, "ndk").listFiles()?.filter { it.isDirectory }?.sortedByDescending { it.name }
            ?.forEach { candidates += it }
        File(sdk, "ndk-bundle").takeIf { it.isDirectory }?.let { candidates += it }
    }
    for (ndk in candidates) {
        val prebuilt = File(ndk, "toolchains/llvm/prebuilt")
        val hosts = prebuilt.listFiles()?.filter { it.isDirectory }.orEmpty()
        for (host in hosts) {
            val clang = File(host, "bin/aarch64-linux-android26-clang")
            if (clang.isFile && clang.canExecute()) return clang
        }
    }
    throw GradleException("Android NDK aarch64-linux-android26-clang not found. Checked: ${candidates.distinct()}")
}

fun findExecutableOnPath(name: String): File? =
    System.getenv("PATH")?.split(File.pathSeparatorChar)
        ?.asSequence()
        ?.filter { it.isNotBlank() }
        ?.map { File(it, name) }
        ?.firstOrNull { it.isFile && it.canExecute() }

fun findCmakeExecutable(sdkRoot: File?, localPropsFile: File?): File {
    for (sdk in findSdkCandidates(sdkRoot, localPropsFile)) {
        val cmakeDir = File(sdk, "cmake")
        val versions = cmakeDir.listFiles()?.filter { it.isDirectory }?.sortedByDescending { it.name }.orEmpty()
        for (ver in versions) {
            val candidate = File(ver, "bin/cmake")
            if (candidate.isFile && candidate.canExecute()) return candidate
        }
    }
    return findExecutableOnPath("cmake")
        ?: throw GradleException("CMake executable not found in Android SDK cmake/ or PATH.")
}

fun findNdkRootFromClang(clang: File): File {
    var dir: File? = clang.parentFile
    while (dir != null) {
        if (File(dir, "build/cmake/android.toolchain.cmake").isFile) return dir
        dir = dir.parentFile
    }
    throw GradleException("Could not locate Android NDK root containing build/cmake/android.toolchain.cmake from $clang")
}

fun runCheckedCommand(cmd: List<String>, workDir: File? = null, label: String, env: Map<String, String> = emptyMap()) {
    val pb = ProcessBuilder(cmd).redirectErrorStream(true)
    if (workDir != null) pb.directory(workDir)
    if (env.isNotEmpty()) pb.environment().putAll(env)
    val proc = pb.start()
    val output = proc.inputStream.bufferedReader().readText()
    val exitCode = proc.waitFor()
    if (exitCode != 0) {
        throw GradleException("$label failed ($exitCode):\n$output")
    }
}

fun downloadVerifiedFile(url: String, destFile: File, expectedSha256: String, label: String) {
    if (destFile.isFile && sha256Hex(destFile.readBytes()) == expectedSha256) return
    destFile.parentFile.mkdirs()
    val tmp = File(destFile.parentFile, "${destFile.name}.part")
    URI(url).toURL().openStream().use { input ->
        tmp.outputStream().use { output -> input.copyTo(output) }
    }
    val actual = sha256Hex(tmp.readBytes())
    check(actual == expectedSha256) {
        tmp.delete()
        "$label SHA-256 mismatch: $actual != $expectedSha256"
    }
    if (destFile.exists()) destFile.delete()
    check(tmp.renameTo(destFile)) { "Failed to rename downloaded $label to $destFile" }
}

val sherpaAarVersion = "1.13.8"
val sherpaAarSha256 = "633c24321e06b1fe79feafa03ea16cbc0f8a286641e2da3559bac91bdb13bd96"
val sherpaAarCacheFile = layout.buildDirectory.file("caches/sherpa-onnx-$sherpaAarVersion.aar")
val ortShimSource = layout.projectDirectory.file("src/main/cpp/rambler_ort_jni.c")
val ortIncludeDir = layout.projectDirectory.dir("src/main/cpp/include")
val whisperCommit = "d1be6fde11ac6e0407606b4e42fe72d34add8037"
val whisperTarballSha256 = "645445da884df6dbd52b30f82d7be7c01d1767c938714e477e786b88d529e9f4"
val whisperTarballCacheFile = layout.buildDirectory.file("caches/whisper-cpp-$whisperCommit.tar.gz")
val hexspeechCppDir = layout.projectDirectory.dir("src/main/cpp/hexspeech")
val llamaTag = "b13510"
val llamaTarballSha256 = "b15da7edc3c1ba00174ff7907936e26ce7e40f2f0f5cace2fd39ee721e825f1d"
val llamaTarballCacheFile = layout.buildDirectory.file("caches/llama-cpp-$llamaTag.tar.gz")
val hexllmCppDir = layout.projectDirectory.dir("src/main/cpp/hexllm")
val tinyAsrCommit = "c2e03f26442ab2e4b9e14c3919a85eede2f86d84"
val tinyAsrCppDir = layout.projectDirectory.dir("src/main/cpp/tinyasr")
val tinyAsrPinnedFiles = linkedMapOf(
    "Cargo.toml" to "5dab821465c3c5bdbdbc9ec7b6738b77385054771b2f769d0b907feeba013507",
    "LICENSE" to "cfc7749b96f63bd31c3c42b5c471bf756814053e847c10f3eb003417bc523d30",
    "include/tinyasr.h" to "56637eb7785bbe79e38f97dc445ff47773f4f24ae1aa18bf379d1aec177962d5",
    "include/tinylid.h" to "ec9f63396528f6cdd334b81620dc48c1bb9c0f6d0d1329cf3667b066a64d719b",
    "src/compat.rs" to "614383a0ce7af31c866327faba418dab9911cd3c3124088af0a0e08b625fc3f0",
    "src/context.rs" to "0532367a667e7239d198368f196b5be100102c4835544988f201de58a89ab531",
    "src/fbank.rs" to "890d44a9b95c8713578043099470f6eb9c85f06bf65629a12eaba48e6a86b1f0",
    "src/ffi.rs" to "353a6fa6b764f3860819cd976e811615df386f329b087ba0197a2d97574912ed",
    "src/file.rs" to "5eda0b1b404576e085e2c12d82214f4dd0b97373c0f0c1d6054ef760a1ecc4ad",
    "src/kernels.rs" to "4d47ec9d2dccd5a5d1a97a9d86f155604392ae9f19b8d9da357fb84e36f6e08b",
    "src/lib.rs" to "ca2a8fb8882f19071f30cc39184c22e3e5949ce3cd04a2841529a6a7dfaeab08",
    "src/lid/ffi.rs" to "868efbf536ffe2bff50483eb9671a2dc0aaf35f7629926f7d1f97ab9db9b897a",
    "src/lid/gemm.rs" to "96caced11bfc060be46114b151ea1289dd1b60891a49ff1754cfcb9ff3d8ccfa",
    "src/lid/mod.rs" to "be8a8d08ce817d1617fa7d07f7d119a3efdf839cd8177856f458269746d00934",
    "src/model.rs" to "ad99b47f7e30680a27dff64a12d36dddd22c01a65fab979826830461de5bac96",
    "src/no_std_runtime.rs" to "33009222938f7172063f71c39ee6827112b08f41ca6ffc5d94676c7a70f597e7",
    "src/onnx.rs" to "0317d82b2f81170f25415414efe17d28d341ffe9150f78d665255a1a03ee0245",
    "src/par.rs" to "3549556d97823388fa3270cc1620687265a1fd7fafe4bd8b07ff99a20d21c05c",
    "src/pool.rs" to "9d4519d57b8d08dfcca6f54c05cb25c200ad59b3e8a228733bffa9c4e9926e24",
    "src/session.rs" to "1a5e2778bfc1f4bb550ed55d8299c759e45f5fadb90a6ef24c5b940d302b3285",
    "src/text.rs" to "2e4042106043cf88d0353242b1ae67ea4922e1cbea4c97b443ce86d08013f3d2",
    "src/tinypar.rs" to "0ecdbedf6b90130b2c075ea3daa425decc0f2a87e8d0f306e78a644c487ea694",
    "src/vad.rs" to "edc328e0feb44cade8e3d4678bd666413e79c427328815f5d825bde184d2a819",
    "src/zapformer.rs" to "45c60a80cbef8e01ff36adfeca3df5edd9d924c8a241f7d2cc0a51a2526ca984",
)

val prepareOfflineNativePayloads = tasks.register("prepareOfflineNativePayloads") {
    description = "Fetches verified sherpa-onnx 1.13.8, whisper.cpp, llama.cpp & tinyasr arm64 libs, compiles C11 ORT shim, libhexspeech.so, libhexllm.so & libtinyasr_jni.so (16KiB), and stages gzip assets."
    inputs.file(ortShimSource)
    inputs.dir(ortIncludeDir)
    inputs.dir(hexspeechCppDir)
    inputs.dir(hexllmCppDir)
    inputs.dir(tinyAsrCppDir)
    inputs.property("sherpaVersion", sherpaAarVersion)
    inputs.property("sherpaSha256", sherpaAarSha256)
    inputs.property("whisperCommit", whisperCommit)
    inputs.property("whisperTarballSha256", whisperTarballSha256)
    inputs.property("llamaTag", llamaTag)
    inputs.property("llamaTarballSha256", llamaTarballSha256)
    inputs.property("tinyAsrCommit", tinyAsrCommit)
    outputs.dir(offlineNativeAssetsDir)
    outputs.dir(offlineNativeJavaDir)

    val sdkDirectoryProvider = androidComponents.sdkComponents.sdkDirectory
    val localPropertiesFile = rootProject.file("local.properties")

    doLast {
        val aarFile = sherpaAarCacheFile.get().asFile
        val sherpaUrl = "https://github.com/k2-fsa/sherpa-onnx/releases/download/v$sherpaAarVersion/sherpa-onnx-$sherpaAarVersion.aar"
        logger.lifecycle("Preparing pinned sherpa-onnx AAR: $sherpaUrl")
        downloadVerifiedFile(sherpaUrl, aarFile, sherpaAarSha256, "sherpa-onnx-$sherpaAarVersion.aar")

        val whisperTarball = whisperTarballCacheFile.get().asFile
        val whisperUrl = "https://codeload.github.com/ggml-org/whisper.cpp/tar.gz/$whisperCommit"
        logger.lifecycle("Preparing pinned whisper.cpp tarball: $whisperUrl")
        downloadVerifiedFile(whisperUrl, whisperTarball, whisperTarballSha256, "whisper.cpp-$whisperCommit.tar.gz")

        val llamaTarball = llamaTarballCacheFile.get().asFile
        val llamaUrl = "https://codeload.github.com/ggml-org/llama.cpp/tar.gz/refs/tags/$llamaTag"
        logger.lifecycle("Preparing pinned llama.cpp tarball: $llamaUrl")
        downloadVerifiedFile(llamaUrl, llamaTarball, llamaTarballSha256, "llama.cpp-$llamaTag.tar.gz")

        val extracted = mutableMapOf<String, ByteArray>()
        ZipInputStream(aarFile.inputStream().buffered()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                when (entry.name) {
                    "jni/arm64-v8a/libonnxruntime.so" -> extracted["libonnxruntime.so"] = zis.readBytes()
                    "jni/arm64-v8a/libsherpa-onnx-jni.so" -> extracted["libsherpa-onnx-jni.so"] = zis.readBytes()
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        val ortBytes = extracted["libonnxruntime.so"]
            ?: throw GradleException("libonnxruntime.so missing in sherpa-onnx-$sherpaAarVersion.aar")
        val sherpaBytes = extracted["libsherpa-onnx-jni.so"]
            ?: throw GradleException("libsherpa-onnx-jni.so missing in sherpa-onnx-$sherpaAarVersion.aar")

        val shimOut = layout.buildDirectory.file("caches/librambler_shobdo_ort.so").get().asFile
        shimOut.parentFile.mkdirs()
        val resolvedSdk = runCatching { sdkDirectoryProvider.orNull?.asFile }.getOrNull()
        val clang = findNdkClang(resolvedSdk, localPropertiesFile)
        val ortCmd = listOf(
            clang.absolutePath,
            "-O2",
            "-std=c11",
            "-D_GNU_SOURCE",
            "-shared",
            "-fPIC",
            "-Wall",
            "-Wextra",
            "-Werror",
            "-Wno-unused-parameter",
            "-I", ortIncludeDir.asFile.absolutePath,
            ortShimSource.asFile.absolutePath,
            "-Wl,-z,max-page-size=16384",
            "-Wl,--gc-sections",
            "-Wl,-soname,librambler_shobdo_ort.so",
            "-llog",
            "-ldl",
            "-o", shimOut.absolutePath,
        )
        runCheckedCommand(ortCmd, label = "Clang compilation of rambler_ort_jni.c")
        val shimBytes = shimOut.readBytes()

        val whisperSrcDir = layout.buildDirectory.dir("caches/whisper-cpp-$whisperCommit-src").get().asFile
        val patchOrder = listOf(
            "ggml-no-debugger.patch",
            "whisper-state-timings.patch",
            "whisper-threadpool.patch",
            "whisper-language-choice.patch",
        )
        val patchFiles = patchOrder.map { name ->
            hexspeechCppDir.file("patches/$name").asFile.also {
                check(it.isFile) { "Missing Hex whisper.cpp patch: $it" }
            }
        }
        val expectedPatchStamp = buildString {
            append(whisperTarballSha256)
            for (pf in patchFiles) {
                append('|').append(pf.name).append(':').append(sha256Hex(pf.readBytes()))
            }
        }
        val patchStampFile = File(whisperSrcDir, ".rambler-hex-patches-applied")
        val hexspeechBuildDir = layout.buildDirectory.dir("caches/hexspeech-arm64-v8a").get().asFile
        if (!whisperSrcDir.isDirectory || !patchStampFile.isFile || patchStampFile.readText() != expectedPatchStamp) {
            whisperSrcDir.deleteRecursively()
            whisperSrcDir.mkdirs()
            hexspeechBuildDir.deleteRecursively()
            val tarExe = findExecutableOnPath("tar") ?: throw GradleException("tar executable not found on PATH")
            val patchExe = findExecutableOnPath("patch") ?: throw GradleException("patch executable not found on PATH")
            runCheckedCommand(
                listOf(tarExe.absolutePath, "-xzf", whisperTarball.absolutePath, "--strip-components=1", "-C", whisperSrcDir.absolutePath),
                label = "Extract whisper.cpp tarball",
            )
            for (pf in patchFiles) {
                runCheckedCommand(
                    listOf(patchExe.absolutePath, "-p1", "-N", "-t", "-F0", "-i", pf.absolutePath),
                    workDir = whisperSrcDir,
                    label = "Apply ${pf.name}",
                )
            }
            patchStampFile.writeText(expectedPatchStamp, StandardCharsets.UTF_8)
        }

        val ndkRoot = findNdkRootFromClang(clang)
        val toolchainFile = File(ndkRoot, "build/cmake/android.toolchain.cmake")
        val cmakeExe = findCmakeExecutable(resolvedSdk, localPropertiesFile)
        val ninjaExe = File(cmakeExe.parentFile, "ninja").takeIf { it.isFile && it.canExecute() }
            ?: findExecutableOnPath("ninja")
        val llvmNm = File(clang.parentFile, "llvm-nm").takeIf { it.isFile && it.canExecute() }
        val llvmStrip = File(clang.parentFile, "llvm-strip")
        check(llvmStrip.isFile && llvmStrip.canExecute()) {
            "Android NDK llvm-strip not found alongside clang: $llvmStrip"
        }

        hexspeechBuildDir.mkdirs()
        val cmakeConfigCmd = mutableListOf(
            cmakeExe.absolutePath,
            "-S", hexspeechCppDir.asFile.absolutePath,
            "-B", hexspeechBuildDir.absolutePath,
        )
        if (ninjaExe != null) {
            cmakeConfigCmd += listOf("-G", "Ninja", "-DCMAKE_MAKE_PROGRAM=${ninjaExe.absolutePath}")
        }
        cmakeConfigCmd += listOf(
            "-DCMAKE_TOOLCHAIN_FILE=${toolchainFile.absolutePath}",
            "-DANDROID_ABI=arm64-v8a",
            "-DANDROID_PLATFORM=android-26",
            "-DANDROID_STL=c++_static",
            "-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON",
            "-DCMAKE_BUILD_TYPE=Release",
            "-DWHISPER_SRC_DIR=${whisperSrcDir.absolutePath}",
        )
        if (llvmNm != null) {
            cmakeConfigCmd += "-DCMAKE_NM=${llvmNm.absolutePath}"
        }
        runCheckedCommand(cmakeConfigCmd, label = "CMake configure of hexspeech")

        val parallelJobs = Runtime.getRuntime().availableProcessors().coerceAtLeast(1).toString()
        runCheckedCommand(
            listOf(cmakeExe.absolutePath, "--build", hexspeechBuildDir.absolutePath, "--target", "hexspeech", "-j", parallelJobs),
            label = "CMake build of hexspeech",
        )
        val builtHexSo = File(hexspeechBuildDir, "libhexspeech.so")
        check(builtHexSo.isFile) { "Built libhexspeech.so not found: $builtHexSo" }
        val strippedHexSo = layout.buildDirectory.file("caches/libhexspeech.so").get().asFile
        strippedHexSo.parentFile.mkdirs()
        runCheckedCommand(
            listOf(llvmStrip.absolutePath, "--strip-unneeded", "-o", strippedHexSo.absolutePath, builtHexSo.absolutePath),
            label = "llvm-strip libhexspeech.so",
        )
        val hexBytes = strippedHexSo.readBytes()

        val llamaSrcDir = layout.buildDirectory.dir("caches/llama-cpp-$llamaTag").get().asFile
        val llamaStampFile = File(llamaSrcDir, ".rambler-llama-extracted")
        val llamaStampExpected = "$llamaTarballSha256|no-gradle-files"
        val hexllmBuildDir = layout.buildDirectory.dir("caches/hexllm-arm64-v8a").get().asFile
        if (!llamaSrcDir.isDirectory || !llamaStampFile.isFile || llamaStampFile.readText() != llamaStampExpected) {
            llamaSrcDir.deleteRecursively()
            llamaSrcDir.mkdirs()
            hexllmBuildDir.deleteRecursively()
            val tarExe = findExecutableOnPath("tar") ?: throw GradleException("tar executable not found on PATH")
            runCheckedCommand(
                listOf(tarExe.absolutePath, "-xzf", llamaTarball.absolutePath, "--strip-components=1", "-C", llamaSrcDir.absolutePath),
                label = "Extract llama.cpp tarball",
            )
            File(llamaSrcDir, "examples").deleteRecursively()
            File(llamaSrcDir, "tools").deleteRecursively()
            llamaSrcDir.walkTopDown()
                .filter { it.isFile && it.name in setOf("build.gradle", "build.gradle.kts", "settings.gradle", "settings.gradle.kts") }
                .forEach { it.delete() }
            llamaStampFile.writeText(llamaStampExpected, StandardCharsets.UTF_8)
        }
        File(llamaSrcDir, "examples").deleteRecursively()
        File(llamaSrcDir, "tools").deleteRecursively()
        llamaSrcDir.walkTopDown()
            .filter { it.isFile && it.name in setOf("build.gradle", "build.gradle.kts", "settings.gradle", "settings.gradle.kts") }
            .forEach { it.delete() }

        hexllmBuildDir.mkdirs()
        val hexllmConfigCmd = mutableListOf(
            cmakeExe.absolutePath,
            "-S", hexllmCppDir.asFile.absolutePath,
            "-B", hexllmBuildDir.absolutePath,
        )
        if (ninjaExe != null) {
            hexllmConfigCmd += listOf("-G", "Ninja", "-DCMAKE_MAKE_PROGRAM=${ninjaExe.absolutePath}")
        }
        hexllmConfigCmd += listOf(
            "-DCMAKE_TOOLCHAIN_FILE=${toolchainFile.absolutePath}",
            "-DANDROID_ABI=arm64-v8a",
            "-DANDROID_PLATFORM=android-26",
            "-DANDROID_STL=c++_static",
            "-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON",
            "-DCMAKE_BUILD_TYPE=Release",
            "-DBUILD_SHARED_LIBS=OFF",
            "-DGGML_NATIVE=OFF",
            "-DGGML_OPENMP=OFF",
            "-DGGML_LLAMAFILE=OFF",
            "-DGGML_CPU_ARM_ARCH=armv8-a",
            "-DLLAMA_BUILD_COMMON=OFF",
            "-DLLAMA_BUILD_TESTS=OFF",
            "-DLLAMA_BUILD_EXAMPLES=OFF",
            "-DLLAMA_BUILD_SERVER=OFF",
            "-DLLAMA_BUILD_TOOLS=OFF",
            "-DLLAMA_CURL=OFF",
            "-DLLAMA_SRC_DIR=${llamaSrcDir.absolutePath}",
        )
        if (llvmNm != null) {
            hexllmConfigCmd += "-DCMAKE_NM=${llvmNm.absolutePath}"
        }
        runCheckedCommand(hexllmConfigCmd, label = "CMake configure of hexllm")
        runCheckedCommand(
            listOf(cmakeExe.absolutePath, "--build", hexllmBuildDir.absolutePath, "--target", "hexllm", "-j", parallelJobs),
            label = "CMake build of hexllm",
        )
        val builtHexLlmSo = File(hexllmBuildDir, "libhexllm.so")
        check(builtHexLlmSo.isFile) { "Built libhexllm.so not found: $builtHexLlmSo" }
        val strippedHexLlmSo = layout.buildDirectory.file("caches/libhexllm.so").get().asFile
        strippedHexLlmSo.parentFile.mkdirs()
        runCheckedCommand(
            listOf(llvmStrip.absolutePath, "--strip-unneeded", "-o", strippedHexLlmSo.absolutePath, builtHexLlmSo.absolutePath),
            label = "llvm-strip libhexllm.so",
        )
        val hexLlmBytes = strippedHexLlmSo.readBytes()

        val tinyAsrSrcDir = layout.buildDirectory.dir("caches/tinyasr-$tinyAsrCommit").get().asFile
        val tinyAsrRawBase = "https://raw.githubusercontent.com/dkaraush/tinyasr/$tinyAsrCommit/"
        logger.lifecycle("Preparing pinned tinyasr Rust sources ($tinyAsrCommit)")
        for ((rel, sha) in tinyAsrPinnedFiles) {
            downloadVerifiedFile(tinyAsrRawBase + rel, File(tinyAsrSrcDir, rel), sha, "tinyasr/$rel")
        }
        val cargoExe = findExecutableOnPath("cargo")
            ?: File(System.getProperty("user.home"), ".cargo/bin/cargo").takeIf { it.isFile && it.canExecute() }
            ?: throw GradleException("cargo executable not found on PATH or ~/.cargo/bin/cargo (needed to build TinyASR)")
        val llvmAr = File(clang.parentFile, "llvm-ar")
        val cargoEnv = linkedMapOf(
            "CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER" to clang.absolutePath,
            "CC_aarch64_linux_android" to clang.absolutePath,
            "RUSTFLAGS" to "-C link-arg=-Wl,-z,max-page-size=16384",
        )
        if (llvmAr.isFile && llvmAr.canExecute()) {
            cargoEnv["AR_aarch64_linux_android"] = llvmAr.absolutePath
        }
        runCheckedCommand(
            listOf(cargoExe.absolutePath, "build", "--release", "--lib", "--features", "c-api", "--target", "aarch64-linux-android"),
            workDir = tinyAsrSrcDir,
            label = "Cargo build of libtinyasr.a (aarch64-linux-android)",
            env = cargoEnv,
        )
        val tinyAsrStaticLib = File(tinyAsrSrcDir, "target/aarch64-linux-android/release/libtinyasr.a")
        check(tinyAsrStaticLib.isFile) { "Built libtinyasr.a not found: $tinyAsrStaticLib" }

        val tinyAsrBuildDir = layout.buildDirectory.dir("caches/tinyasr-jni-arm64-v8a").get().asFile
        tinyAsrBuildDir.mkdirs()
        val tinyAsrConfigCmd = mutableListOf(
            cmakeExe.absolutePath,
            "-S", tinyAsrCppDir.asFile.absolutePath,
            "-B", tinyAsrBuildDir.absolutePath,
        )
        if (ninjaExe != null) {
            tinyAsrConfigCmd += listOf("-G", "Ninja", "-DCMAKE_MAKE_PROGRAM=${ninjaExe.absolutePath}")
        }
        tinyAsrConfigCmd += listOf(
            "-DCMAKE_TOOLCHAIN_FILE=${toolchainFile.absolutePath}",
            "-DANDROID_ABI=arm64-v8a",
            "-DANDROID_PLATFORM=android-26",
            "-DANDROID_STL=c++_static",
            "-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON",
            "-DCMAKE_BUILD_TYPE=Release",
            "-DTINYASR_SRC_DIR=${tinyAsrSrcDir.absolutePath}",
            "-DTINYASR_LIB_PATH=${tinyAsrStaticLib.absolutePath}",
        )
        if (llvmNm != null) {
            tinyAsrConfigCmd += "-DCMAKE_NM=${llvmNm.absolutePath}"
        }
        runCheckedCommand(tinyAsrConfigCmd, label = "CMake configure of tinyasr_jni")
        runCheckedCommand(
            listOf(cmakeExe.absolutePath, "--build", tinyAsrBuildDir.absolutePath, "--target", "tinyasr_jni", "-j", parallelJobs),
            label = "CMake build of tinyasr_jni",
        )
        val builtTinyAsrSo = File(tinyAsrBuildDir, "libtinyasr_jni.so")
        check(builtTinyAsrSo.isFile) { "Built libtinyasr_jni.so not found: $builtTinyAsrSo" }
        val strippedTinyAsrSo = layout.buildDirectory.file("caches/libtinyasr_jni.so").get().asFile
        strippedTinyAsrSo.parentFile.mkdirs()
        runCheckedCommand(
            listOf(llvmStrip.absolutePath, "--strip-unneeded", "-o", strippedTinyAsrSo.absolutePath, builtTinyAsrSo.absolutePath),
            label = "llvm-strip libtinyasr_jni.so",
        )
        val tinyAsrBytes = strippedTinyAsrSo.readBytes()

        val payloads = linkedMapOf(
            "libonnxruntime.so" to ortBytes,
            "libsherpa-onnx-jni.so" to sherpaBytes,
            "librambler_shobdo_ort.so" to shimBytes,
            "libhexspeech.so" to hexBytes,
            "libhexllm.so" to hexLlmBytes,
            "libtinyasr_jni.so" to tinyAsrBytes,
        )

        val assetAbiDir = offlineNativeAssetsDir.get().dir("rambler-offline-native/arm64-v8a").asFile
        assetAbiDir.mkdirs()
        val hashes = linkedMapOf<String, String>()
        for ((soName, rawBytes) in payloads) {
            val rawFile = File(assetAbiDir.parentFile, soName)
            assertElf16KbAligned(rawFile, rawBytes)
            hashes[soName] = sha256Hex(rawBytes)
            File(assetAbiDir, "$soName.gz").writeBytes(gzipLevel9Deterministic(rawBytes))
        }

        val manifestFile = offlineNativeJavaDir.get().file(
            "dev/abotmaker/ramblerenhancements/RamblerOfflineNativeManifest.java"
        ).asFile
        manifestFile.parentFile.mkdirs()
        manifestFile.writeText(
            """
            package dev.abotmaker.ramblerenhancements;

            /** Build-generated manifest of pinned SHA-256 digests and asset paths for offline voice libs. */
            public final class RamblerOfflineNativeManifest {
                public static final String ABI = "arm64-v8a";
                public static final String SHERPA_VERSION = "$sherpaAarVersion";

                public static final String ORT_LIB = "libonnxruntime.so";
                public static final String ORT_ASSET = "rambler-offline-native/arm64-v8a/libonnxruntime.so.gz";
                public static final String ORT_SHA256 = "${hashes["libonnxruntime.so"]}";

                public static final String SHERPA_LIB = "libsherpa-onnx-jni.so";
                public static final String SHERPA_ASSET = "rambler-offline-native/arm64-v8a/libsherpa-onnx-jni.so.gz";
                public static final String SHERPA_SHA256 = "${hashes["libsherpa-onnx-jni.so"]}";

                public static final String BRIDGE_LIB = "librambler_shobdo_ort.so";
                public static final String BRIDGE_ASSET = "rambler-offline-native/arm64-v8a/librambler_shobdo_ort.so.gz";
                public static final String BRIDGE_SHA256 = "${hashes["librambler_shobdo_ort.so"]}";

                public static final String HEXSPEECH_LIB = "libhexspeech.so";
                public static final String HEXSPEECH_ASSET = "rambler-offline-native/arm64-v8a/libhexspeech.so.gz";
                public static final String HEXSPEECH_SHA256 = "${hashes["libhexspeech.so"]}";

                public static final String HEXLLM_LIB = "libhexllm.so";
                public static final String HEXLLM_ASSET = "rambler-offline-native/arm64-v8a/libhexllm.so.gz";
                public static final String HEXLLM_SHA256 = "${hashes["libhexllm.so"]}";

                public static final String TINYASR_LIB = "libtinyasr_jni.so";
                public static final String TINYASR_ASSET = "rambler-offline-native/arm64-v8a/libtinyasr_jni.so.gz";
                public static final String TINYASR_SHA256 = "${hashes["libtinyasr_jni.so"]}";

                private RamblerOfflineNativeManifest() {}
            }
            """.trimIndent() + "\n",
            StandardCharsets.UTF_8,
        )
    }
}

val generateOfflineNativeManifestStub = tasks.register("generateOfflineNativeManifestStub") {
    description = "Generates stub RamblerOfflineNativeManifest.java for fast local JVM/Robolectric tests without NDK."
    outputs.dir(offlineNativeJavaDir)
    outputs.dir(offlineNativeAssetsDir)
    doLast {
        offlineNativeAssetsDir.get().dir("rambler-offline-native/arm64-v8a").asFile.mkdirs()
        val stubSha = "0".repeat(64)
        val manifestFile = offlineNativeJavaDir.get().file(
            "dev/abotmaker/ramblerenhancements/RamblerOfflineNativeManifest.java"
        ).asFile
        manifestFile.parentFile.mkdirs()
        manifestFile.writeText(
            """
            package dev.abotmaker.ramblerenhancements;

            /** Stub manifest generated under -PskipNativeOfflineBuild=true for local JVM unit tests only. */
            public final class RamblerOfflineNativeManifest {
                public static final String ABI = "arm64-v8a";
                public static final String SHERPA_VERSION = "$sherpaAarVersion";

                public static final String ORT_LIB = "libonnxruntime.so";
                public static final String ORT_ASSET = "rambler-offline-native/arm64-v8a/libonnxruntime.so.gz";
                public static final String ORT_SHA256 = "$stubSha";

                public static final String SHERPA_LIB = "libsherpa-onnx-jni.so";
                public static final String SHERPA_ASSET = "rambler-offline-native/arm64-v8a/libsherpa-onnx-jni.so.gz";
                public static final String SHERPA_SHA256 = "$stubSha";

                public static final String BRIDGE_LIB = "librambler_shobdo_ort.so";
                public static final String BRIDGE_ASSET = "rambler-offline-native/arm64-v8a/librambler_shobdo_ort.so.gz";
                public static final String BRIDGE_SHA256 = "$stubSha";

                public static final String HEXSPEECH_LIB = "libhexspeech.so";
                public static final String HEXSPEECH_ASSET = "rambler-offline-native/arm64-v8a/libhexspeech.so.gz";
                public static final String HEXSPEECH_SHA256 = "$stubSha";

                public static final String HEXLLM_LIB = "libhexllm.so";
                public static final String HEXLLM_ASSET = "rambler-offline-native/arm64-v8a/libhexllm.so.gz";
                public static final String HEXLLM_SHA256 = "$stubSha";

                public static final String TINYASR_LIB = "libtinyasr_jni.so";
                public static final String TINYASR_ASSET = "rambler-offline-native/arm64-v8a/libtinyasr_jni.so.gz";
                public static final String TINYASR_SHA256 = "$stubSha";

                private RamblerOfflineNativeManifest() {}
            }
            """.trimIndent() + "\n",
            StandardCharsets.UTF_8,
        )
    }
}

val offlineNativePrepTask = if (skipNativeOfflineBuild) {
    generateOfflineNativeManifestStub
} else {
    prepareOfflineNativePayloads
}

tasks.named("preBuild") {
    dependsOn(offlineNativePrepTask)
}

tasks.configureEach {
    if ((name.startsWith("compile") && name.contains("JavaWithJavac"))
        || name.startsWith("javaPreCompile")
        || name.startsWith("lint")
        || name.startsWith("extract")
        || (name.startsWith("merge") && name.endsWith("Assets"))
        || (name.startsWith("process") && name.endsWith("UnitTestJavaRes"))
    ) {
        dependsOn(offlineNativePrepTask)
    }
}

tasks.named("syncExtension") {
    dependsOn("lintDebug")
    doLast {
        val extensionDex = layout.buildDirectory.file(
            "morphe/extensions/rambler-enhancements.rve"
        ).get().asFile
        check(extensionDex.isFile) {
            "Morphe extension dex was not generated: $extensionDex"
        }
        val dexText = String(extensionDex.readBytes(), StandardCharsets.ISO_8859_1)
        listOf(
            "Ldev/abotmaker/ramblerenhancements/RamblerDynamicConfig;",
            "Ldev/abotmaker/ramblerenhancements/RamblerFlagRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerMuseStatsBridge;",
            "Ldev/abotmaker/ramblerenhancements/RamblerContactsRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerWaveformRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerWaveformEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerEnhancementsActivity;",
            "Ldev/abotmaker/ramblerenhancements/RamblerPlaygroundSection;",
            "Ldev/abotmaker/ramblerenhancements/RamblerStripMacroResolver;",
            "Ldev/abotmaker/ramblerenhancements/RamblerStripManagerDialog;",
            "Ldev/abotmaker/ramblerenhancements/RamblerAtMentionStripRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerClipboardReorderRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerAutoUpdater;",
            "Ldev/abotmaker/ramblerenhancements/RamblerByokCleanupEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerDirectAsrModelManager;",
            "Ldev/abotmaker/ramblerenhancements/RamblerDirectAsrEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerDirectAsrController;",
            "Ldev/abotmaker/ramblerenhancements/RamblerDictationSounds;",
            "Ldev/abotmaker/ramblerenhancements/RamblerLiveThemesSettings;",
            "Ldev/abotmaker/ramblerenhancements/RamblerLiveThemeRenderer;",
            "Ldev/abotmaker/ramblerenhancements/RamblerLiveThemeSoundEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerLiveThemeHapticsEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerLiveThemesRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerLiveThemePreviewView;",
            "Ldev/abotmaker/ramblerenhancements/HexOfflineSettings;",
            "Ldev/abotmaker/ramblerenhancements/HexSpokenCleanup;",
            "Ldev/abotmaker/ramblerenhancements/HexSpokenNumbers;",
            "Ldev/abotmaker/ramblerenhancements/HexSpokenText;",
            "Ldev/abotmaker/ramblerenhancements/HexVocabularyStore;",
            "Ldev/abotmaker/ramblerenhancements/HexLearnedFixesStore;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOfflineHeaderBarHost;",
            "Ldev/abotmaker/ramblerenhancements/HexInlineMenuView;",
            "Ldev/abotmaker/ramblerenhancements/HexOfflineStudioSection;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOfflineVoiceController;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOfflineVoiceSelectorRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOfflineNativeLoader;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOfflineNativeManifest;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOrtBridge;",
            "Ldev/abotmaker/ramblerenhancements/RamblerUnigramTokenizer;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOnnxNmtEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerShobdoEarEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerShobdoKnLm;",
            "Ldev/abotmaker/ramblerenhancements/RamblerHexWhisperNative;",
            "Ldev/abotmaker/ramblerenhancements/RamblerHexWhisperEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerTinyAsrNative;",
            "Ldev/abotmaker/ramblerenhancements/RamblerTinyAsrEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerHexLlmNative;",
            "Ldev/abotmaker/ramblerenhancements/RamblerBanglaLlmEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerBanglaNotificationListenerService;",
            "Ldev/abotmaker/ramblerenhancements/RamblerBanglaContextAccessibilityService;",
            "Ldev/abotmaker/ramblerenhancements/RamblerSherpaAsrEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerSherpaOnnxBridge;",
            "Ldev/abotmaker/ramblerenhancements/RamblerTarBz2Extractor;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOfflineModelCatalog;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOfflineIpc;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOfflineInferenceService;",
            "Ldev/abotmaker/ramblerenhancements/RamblerOfflineVoiceBackendClient;",
            "Lcom/k2fsa/sherpa/onnx/OfflineRecognizer;",
            "Lcom/k2fsa/sherpa/onnx/OnlineRecognizer;",
            "Lcom/k2fsa/sherpa/onnx/Vad;",
            "Ldev/abotmaker/ramblerenhancements/RamblerVoiceTranslateSettings;",
            "Ldev/abotmaker/ramblerenhancements/RamblerVoiceTranslateEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerVoiceTranslateRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerVoiceTranslateSheet;",
            "Ldev/abotmaker/ramblerenhancements/RamblerVoiceTranslateStripOverlay;",
            "Ldev/abotmaker/ramblerenhancements/RamblerBanglaAiSettings;",
            "Ldev/abotmaker/ramblerenhancements/RamblerWritingStyleStore;",
            "Ldev/abotmaker/ramblerenhancements/RamblerBanglaRewriteEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerBanglaSmartReplyEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerBanglaContextSuggester;",
            "Ldev/abotmaker/ramblerenhancements/RamblerBanglaAiSheet;",
            "Ldev/abotmaker/ramblerenhancements/RamblerBanglaAiSection;",
            "Ldev/abotmaker/ramblerenhancements/GboardTranslateRuntime;",
            "Ldev/abotmaker/ramblerenhancements/GboardFeaturesMenuAccessibilityRuntime;",
            "Lcom/akshaykadam/pixelboard/extension/ramblerlite/GboardRamblerLiteScriptRuntime;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerScriptFix;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerSegmentLock;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerSentenceLang;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerLoanSpell;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerLoanRepair;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerLoanRepairData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLexicon;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLexiconData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLM;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLMData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerCodeSwitchModel;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerCodeSwitchData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerPunctuation;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerPunctuationData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaITN;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerSpokenCommands;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerPhoneticDecoder;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerEnglishG2P;",
        ).forEach { descriptor ->
            check(dexText.contains(descriptor)) {
                "Morphe extension dex is missing required type: $descriptor"
            }
        }
    }
}

// Robolectric's runtime SDK jars are downloaded by MavenArtifactFetcher outside
// Gradle's repositories. Use Google's Maven Central mirror to avoid repo1 429s.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
    systemProperty(
        "robolectric.dependency.repo.url",
        providers.gradleProperty("robolectricDependencyRepoUrl")
            .orElse("https://maven-central.storage-download.googleapis.com/maven2")
            .get(),
    )
}
