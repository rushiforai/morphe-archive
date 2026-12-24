package dev.rea.morphe.patches.desktop

import java.io.File
import java.nio.file.Files
import java.nio.file.FileSystems
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class InstalledLauncherTest {
    private val installed = Path.of(System.getProperty("smoke.installDir"))
    private val fixtures = Path.of(System.getProperty("smoke.fixtures"))
    private val posix = "posix" in FileSystems.getDefault().supportedFileAttributeViews()
    private val launcher = installed.resolve("bin/rea-patch").toString().let {
        if (File.separatorChar == '\\') listOf("cmd.exe", "/d", "/c", "$it.bat") else listOf(it)
    }
    private val store = fixtures.resolve("store.apk")
    private val cert = Files.readString(fixtures.resolve("store.cert"))
    private val unusableJnaTmpdir = "-Djna.nosys=true -Djna.tmpdir=/dev/null/rea-jna"

    @Test
    fun `installed launcher verifies a signed APK without the test classpath`(@TempDir temp: Path) {
        val apk = fixtures.resolve("launcher.apk")
        val snapshot = sha256(Files.readAllBytes(apk))
        val result = launch(temp, launcher + listOf("verify", "--apk", apk.toString(), "--snapshot-sha256", snapshot))
        val lines = result.lines
        assertEquals(0, result.status, result.err)
        assertEquals("", result.err)
        assertEquals(3, lines.size, lines.joinToString("\n"))
        assertEquals("VERIFIED package=dev.rea.fixture versionName=1.2.3 versionCode=42 snapshotSha256=$snapshot",
            lines[0])
        assertTrue(lines[1].matches(Regex("SCHEME V2 sha256=[0-9a-f]{64}")), lines[1])
        assertEquals(lines[1].replace("SCHEME V2 ", "SCHEME V3 "), lines[2])
    }

    @Test
    fun `installed patch rejects unsupported workflows and configuration without mutating output`(@TempDir temp: Path) {
        val usage = launch(temp, launcher + "patch")
        assertEquals(2, usage.status)
        assertEquals("", usage.out)
        assertTrue(usage.err.startsWith("Usage: rea-patch patch --apk <path> --output <path> "))
        if (!posix) return
        StageScratch.create(temp).use { scratch ->
            val output = scratch.path.resolve("published.apk")
            val password = Files.createFile(temp.resolve("password"),
                PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")))
            Files.writeString(password, "fixture-password")
            val command = launcher + listOf("patch", "--apk", store.toString(), "--output", output.toString(),
                "--snapshot-sha256", sha256(Files.readAllBytes(store)), "--expected-cert-sha256", cert,
                "--keystore", fixtures.resolve("launcher-fixture.p12").toString(), "--key-alias", "fixture",
                "--store-password-file", password.toString())
            assertEquals(Result(4, "", "ERROR patch planning or rewrite failed$eol"), launch(temp, command))
            assertEquals(Result(4, "", "ERROR portable publication disabled$eol"),
                launch(temp, command + listOf("--spec-id", "store-portable-native-v2")))
            assertEquals(Result(4, "", "ERROR unknown --spec-id$eol"),
                launch(temp, command + listOf("--spec-id", "unlisted")))
            Files.setPosixFilePermissions(password, PosixFilePermissions.fromString("rw-r--r--"))
            assertEquals(Result(2, "", "ERROR invalid keystore, key alias or password$eol"), launch(temp, command))
            assertFalse(Files.exists(output))
            Files.writeString(output, "existing")
            assertEquals(Result(2, "", "ERROR --output must not exist or alias an input$eol"), launch(temp, command))
            assertEquals("existing", Files.readString(output))
        }
    }

    @Test
    fun `distribution has external desktop libraries but no Morphe Gson or BouncyCastle`() {
        val names = Files.list(installed.resolve("lib")).use { it.map { file -> file.fileName.toString() }.toList() }
        for (prefix in listOf("apksig-", "ARSCLib-", "jna-")) assertTrue(names.any { it.startsWith(prefix) }, "$names")
        val excluded = listOf("morphe-patcher", "gson", "bcprov", "bcpkix", "bcutil")
        assertFalse(names.any { name -> excluded.any(name::startsWith) }, "$names")
    }

    @Test
    fun `installed launcher stages four files and reports their digests`(@TempDir temp: Path) =
        (if (posix) StageScratch.create(temp) else null).use { checkStage(temp, it?.path ?: temp.toRealPath()) }

    @Test
    fun `installed verify and stage reject a signed archive missing its manifest with exit three`(@TempDir temp: Path) {
        val apk = fixtures.resolve("missing-manifest.apk")
        val expected = Result(3, "", "ERROR APK verification failed$eol")
        assertEquals(expected, launch(temp, launcher + listOf("verify", "--apk", apk.toString())))
        assertEquals(expected, launch(temp, launcher + stage(apk = apk)))
    }

    @Test
    fun `installed verify and stage accept signed APKs with source stamps or pinlists`(@TempDir temp: Path) {
        assumeTrue(posix, "Native staging requires POSIX")
        StageScratch.create(temp).use { scratch ->
            for (name in listOf("stamped.apk", "pinned.apk")) {
                val apk = fixtures.resolve(name)
                val verified = launch(temp, launcher + listOf("verify", "--apk", apk.toString()))
                val staged = launch(temp, launcher + stage(scratch.path.resolve("$name-stage"), apk))
                assertEquals(0, verified.status, "$name: ${verified.err}")
                assertEquals(0, staged.status, "$name: ${staged.err}")
                assertEquals("", verified.err)
                assertEquals("", staged.err)
                assertTrue(staged.lines.any { it.startsWith("STAGED entries=") }, name)
            }
        }
    }

    private fun checkStage(temp: Path, parent: Path) {
        val stageDir = parent.resolve("stage")
        val result = launch(temp, launcher + stage(stageDir))
        if (!posix) {
            assertEquals(Result(7, "", "ERROR secure staging unavailable$eol"), result)
            assertFalse(Files.exists(stageDir))
            return
        }
        assertEquals(0, result.status, result.err)
        assertEquals("", result.err)
        val entries = listOf(
            "lib/arm64-v8a/libsecurity-checker-lib.so",
            "lib/armeabi-v7a/libsecurity-checker-lib.so",
            "lib/x86/libsecurity-checker-lib.so",
            "lib/x86_64/libsecurity-checker-lib.so",
        )
        assertEquals("AUTHORIZED policy=store-stock cert=$cert", result.lines[2])
        assertEquals("STAGED entries=${entries.joinToString(",")}", result.lines[3])
        assertEquals(entries, Files.walk(stageDir).use { paths ->
            paths.filter { Files.isRegularFile(it) }.map { stageDir.relativize(it).joinToString("/") }.sorted().toList()
        })
        ZipFile(store.toFile()).use { zip ->
            assertEquals(entries.map { entry ->
                val input = zip.getInputStream(zip.getEntry(entry)).use { sha256(it.readBytes()) }
                val output = sha256(Files.readAllBytes(stageDir.resolve(entry)))
                assertNotEquals(input, output)
                "ARTIFACT entry=$entry input=$input output=$output"
            }, result.lines.drop(4))
        }
    }

    @Test
    fun `missing JNA native runtime is a sanitized process failure`(@TempDir temp: Path) {
        val stageDir = temp.toRealPath().resolve("stage")
        val java = Path.of(System.getProperty("java.home"), "bin", "java").toString()
        val command = listOf(java, "-Djna.nosys=true", "-Djna.nounpack=true",
            "-Djna.boot.library.path=${temp.resolve("missing")}", "-cp", installed.resolve("lib/*").toString(),
            "dev.rea.morphe.patches.desktop.cli.MainKt")
        assertEquals(Result(7, "", "ERROR secure staging unavailable$eol"), launch(temp, command + stage(stageDir)))
        assertFalse(Files.exists(stageDir))
    }

    @Test
    fun `JNA unpack failure prints only the sanitized stage error`(@TempDir temp: Path) {
        assumeTrue(posix, "Native staging and /dev/null are required to exercise JNA unpacking")
        val stageDir = temp.toRealPath().resolve("stage")
        val result = launch(temp, launcher + stage(stageDir), patchOpts = unusableJnaTmpdir)
        assertEquals(Result(7, "", "ERROR secure staging unavailable$eol"), result)
        assertFalse(Files.exists(stageDir))
    }

    @Test
    fun `JNA unpack failure without stage dir prints only the sanitized stage error`(@TempDir temp: Path) {
        assumeTrue(posix, "Native staging and /dev/null are required to exercise JNA unpacking")
        val result = launch(temp, launcher + stage(), patchOpts = unusableJnaTmpdir)
        assertEquals(Result(7, "", "ERROR secure staging unavailable$eol"), result)
    }

    @Test
    fun `FIFO in stage parent path is rejected without blocking`(@TempDir temp: Path) {
        if (!posix) return // Non-POSIX hosts have no FIFO; their failure contract is tested above.
        val fifo = temp.toRealPath().resolve("fifo")
        val mkfifo = ProcessBuilder("mkfifo", fifo.toString()).start()
        try {
            assertTrue(mkfifo.waitFor(5, TimeUnit.SECONDS), "mkfifo timed out")
            assertEquals(0, mkfifo.exitValue())
        } finally {
            mkfifo.destroyForcibly()
        }
        assertEquals(Result(7, "", "ERROR staging failed$eol"), launch(temp, launcher + stage(fifo.resolve("stage")), 5))
        assertTrue(Files.readAttributes(fifo, java.nio.file.attribute.BasicFileAttributes::class.java).isOther)
    }

    private fun stage(path: Path? = null, apk: Path = store) = buildList {
        addAll(listOf("stage", "--apk", apk.toString(), "--spec-id", "store-portable-native-v2",
            "--expected-cert-sha256", cert))
        if (path != null) addAll(listOf("--stage-dir", path.toString()))
    }

    private val eol = System.lineSeparator()

    private data class Result(val status: Int, val out: String, val err: String) {
        val lines: List<String> get() = out.removeSuffix(System.lineSeparator()).lines()
    }

    private fun launch(temp: Path, command: List<String>, seconds: Long = 30, patchOpts: String = ""): Result {
        val output = temp.resolve("launcher.log").toFile()
        val errors = temp.resolve("launcher.err").toFile()
        val process = ProcessBuilder(command)
            .redirectOutput(output).redirectError(errors).apply {
                environment().remove("CLASSPATH")
                environment()["REA_PATCH_OPTS"] = patchOpts
                environment()["JAVA_HOME"] = System.getProperty("java.home")
            }.start()
        try {
            assertTrue(process.waitFor(seconds, TimeUnit.SECONDS), "Installed launcher timed out")
            return Result(process.exitValue(), output.readText(), errors.readText())
        } finally {
            process.destroyForcibly()
        }
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()
}
