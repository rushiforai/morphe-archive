package dev.rea.morphe.patches.desktop

import dev.rea.morphe.patches.common.ElfPatcher
import dev.rea.morphe.patches.common.ElfSymbolSiteSpec
import dev.rea.morphe.patches.common.GuaranteeScope
import dev.rea.morphe.patches.common.HostCapabilities
import dev.rea.morphe.patches.common.PatchTransaction
import dev.rea.morphe.patches.common.SignerPolicy
import dev.rea.morphe.patches.common.SignerTrust
import dev.rea.morphe.patches.common.SpecMode
import dev.rea.morphe.patches.common.SpecRegistry
import java.io.IOException
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.util.concurrent.TimeUnit
import java.util.zip.CRC32
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.api.parallel.ResourceLock
import org.junit.jupiter.api.parallel.Resources

class DesktopStageTest {
    @TempDir
    lateinit var temp: Path

    private var scratch: StageScratch? = null

    @AfterEach
    fun cleanScratch() {
        scratch?.close()
    }

    private val posix get() = "posix" in FileSystems.getDefault().supportedFileAttributeViews()
    private fun target(name: String): Path = temp.toRealPath().resolve(name)
    private fun stageParent(): Path =
        if (posix) (scratch ?: StageScratch.create(temp).also { scratch = it }).path else temp.toRealPath()

    private fun destinationIfPosix(path: Path): Array<String> =
        if (posix) arrayOf("--stage-dir", path.toString()) else emptyArray()
    private fun stage(fixture: StoreFixture, vararg flags: String): CliResult = invokeCli(
        "stage", "--apk", fixture.apk.toString(), "--spec-id", "store-portable-native-v2",
        "--expected-cert-sha256", fixture.cert, *flags,
    )

    @Test
    fun `desktop host profile and bundled portable catalog expose truthful M1 metadata`() {
        assertEquals(64L * MIB, DesktopHost.admissionBudget.maxInputBytes)
        assertEquals(256L * MIB, DesktopHost.admissionBudget.maxWorkBytes)
        assertEquals(64L * MIB, DesktopHost.admissionBudget.maxStagedBytes)
        assertEquals(
            HostCapabilities(
                exclusiveSnapshot = true,
                privateStaging = true,
                noImplicitRepackaging = false,
                validatesStagedOutputs = false,
                singlePublication = false,
                rollback = false,
            ),
            DesktopHost.capabilities,
        )
        assertFalse(DesktopHost.capabilities.atomicPublicationSupported)

        val resolved = PortableSpecs.resolve("store-portable-native-v2")
        assertTrue(resolved is PortableSpecs.Resolution.Portable)
        val registration = (resolved as PortableSpecs.Resolution.Portable).registration
        assertEquals("store-portable-native-v2", registration.id)
        assertEquals("com.skhy.store", registration.packageName)
        assertEquals("store-stock", registration.signerPolicyId)
        assertEquals(SpecMode.PORTABLE, registration.mode)
        assertEquals(setOf("1.26.0"), registration.knownVersions)
        assertEquals(PortableSpecs.Resolution.Pinned, PortableSpecs.resolve("store-pinned-1.26.0"))
        assertEquals(PortableSpecs.Resolution.Pinned, PortableSpecs.resolve("ssm-pinned-5.5.14.2648"))
        assertEquals(PortableSpecs.Resolution.Unknown, PortableSpecs.resolve("unknown-portable-id"))
    }

    @Test
    fun `stage requires spec id and explicit expected certificate without echoing arguments`() {
        val fixture = storeFixture()
        val stageDir = temp.resolve("stage-missing-flags")
        assertEquals(
            CliResult(2, "", "Usage: rea-patch stage --apk <path> --spec-id <portable-id> " +
                "--expected-cert-sha256 <hex>... [--snapshot-sha256 <hex>] [--stage-dir <path>] " +
                "[--allow-unverified-version]\n"),
            invokeCli("stage", "--apk", fixture.apk.toString(), "--expected-cert-sha256", fixture.cert),
        )
        assertEquals(
            CliResult(2, "", "Usage: rea-patch stage --apk <path> --spec-id <portable-id> " +
                "--expected-cert-sha256 <hex>... [--snapshot-sha256 <hex>] [--stage-dir <path>] " +
                "[--allow-unverified-version]\n"),
            invokeCli("stage", "--apk", fixture.apk.toString(), "--spec-id", "store-portable-native-v2"),
        )
        assertEquals(
            CliResult(2, "", "Usage: rea-patch stage --apk <path> --spec-id <portable-id> " +
                "--expected-cert-sha256 <hex>... [--snapshot-sha256 <hex>] [--stage-dir <path>] " +
                "[--allow-unverified-version]\n"),
            invokeCli(
                "stage", "--spec-id", "store-portable-native-v2",
                "--expected-cert-sha256", fixture.cert,
            ),
        )
        assertEquals(
            CliResult(
                2, "",
                "ERROR stage requires a portable --spec-id; use patch for pinned specs\n",
            ),
            invokeCli(
                "stage", "--apk", fixture.apk.toString(), "--spec-id", "store-pinned-1.26.0",
                "--expected-cert-sha256", fixture.cert, "--stage-dir", stageDir.toString(),
            ),
        )
        assertEquals(
            CliResult(2, "", "ERROR unknown --spec-id\n"),
            invokeCli(
                "stage", "--apk", fixture.apk.toString(), "--spec-id", "secret-unknown",
                "--expected-cert-sha256", fixture.cert, "--stage-dir", stageDir.toString(),
            ),
        )
        assertFalse(Files.exists(stageDir))
    }

    @Test
    fun `stage rejects snapshot mismatch and wrong certificate before authorization or staging`() {
        val fixture = storeFixture()
        val stageDir = stageParent().resolve("stage-reject")
        val verified = "VERIFIED package=com.skhy.store versionName=1.26.0 versionCode=1260 " +
            "snapshotSha256=${fixture.snapshot}\nSCHEME V2 sha256=${fixture.cert}\n"

        assertEquals(
            CliResult(3, "", "ERROR snapshot SHA-256 mismatch\n"),
            invokeCli(
                "stage", "--apk", fixture.apk.toString(), "--spec-id", "store-portable-native-v2",
                "--expected-cert-sha256", fixture.cert, "--snapshot-sha256", "0".repeat(64),
                *destinationIfPosix(stageDir),
            ),
        )
        assertFalse(Files.exists(stageDir))

        assertEquals(
            CliResult(3, verified, "ERROR signer authorization failed\n"),
            invokeCli(
                "stage", "--apk", fixture.apk.toString(), "--spec-id", "store-portable-native-v2",
                "--expected-cert-sha256", "0".repeat(64), *destinationIfPosix(stageDir),
            ),
        )
        assertFalse(Files.exists(stageDir))
    }

    @Test
    fun `stage rejects a spec package mismatch after verification before authorization`() {
        val signer = fixtureSigner(1)
        val cert = sha256(signer.certificates.single().encoded)
        val apk = signApk(
            writeApk(
                temp.resolve("ssm-unsigned.apk"),
                mapOf(
                    "AndroidManifest.xml" to fixtureManifest(
                        packageName = "com.sktelecom.ssm",
                        versionName = "5.5.14.2648",
                        versionCode = 910,
                    ),
                    "payload.bin" to byteArrayOf(1, 2, 3, 4),
                ),
            ),
            temp.resolve("ssm-signed.apk"),
            listOf(signer),
        )
        val stageDir = stageParent().resolve("stage-package-mismatch")
        val result = invokeCli(
            "stage", "--apk", apk.toString(), "--spec-id", "store-portable-native-v2",
            "--expected-cert-sha256", cert, *destinationIfPosix(stageDir),
        )
        val hash = sha256(Files.readAllBytes(apk))
        assertNotEquals(0, result.status)
        assertEquals(4, result.status)
        assertEquals(
            "VERIFIED package=com.sktelecom.ssm versionName=5.5.14.2648 versionCode=910 snapshotSha256=$hash\n" +
                "SCHEME V2 sha256=$cert\n",
            result.out,
        )
        assertEquals("ERROR spec package mismatch\n", result.err)
        assertFalse(Files.exists(stageDir))
    }

    @Test
    fun `stage requires allow-unverified-version for an unlisted Store version`() {
        val fixture = storeFixture(versionName = "1.26.1", versionCode = 1261)
        val stageDir = stageParent().resolve("stage-unverified")
        val rejected = invokeCli(
            "stage", "--apk", fixture.apk.toString(), "--spec-id", "store-portable-native-v2",
            "--expected-cert-sha256", fixture.cert, *destinationIfPosix(stageDir),
        )
        assertEquals(4, rejected.status)
        assertTrue(rejected.out.contains("AUTHORIZED policy=store-stock cert=${fixture.cert}\n"))
        assertFalse(rejected.out.contains("STAGED"))
        assertEquals("ERROR spec selection failed\n", rejected.err)
        assertFalse(Files.exists(stageDir))

        val accepted = invokeCli(
            "stage", "--apk", fixture.apk.toString(), "--spec-id", "store-portable-native-v2",
            "--expected-cert-sha256", fixture.cert, "--allow-unverified-version",
            "--stage-dir", stageDir.toString(),
        )
        if (!posix) {
            assertEquals(7, accepted.status)
            assertEquals("ERROR secure staging unavailable\n", accepted.err)
            return
        }
        assertEquals(0, accepted.status, accepted.err)
        assertTrue(accepted.out.contains("STAGED entries="))
        assertEquals("", accepted.err)
    }

    @Test
    fun `stage writes private entries matching reported digests`() {
        val fixture = storeFixture()
        val stageDir = stageParent().resolve("stage-out")
        val result = invokeCli(
            "stage", "--apk", fixture.apk.toString(), "--spec-id", "store-portable-native-v2",
            "--expected-cert-sha256", fixture.cert, "--snapshot-sha256", fixture.snapshot,
            "--stage-dir", stageDir.toString(),
        )
        if (!posix) {
            assertEquals(7, result.status)
            assertEquals("ERROR secure staging unavailable\n", result.err)
            assertFalse(Files.exists(stageDir))
            return
        }
        assertEquals(0, result.status, result.err)
        assertEquals("", result.err)
        val expectedEntries = listOf(
            "lib/arm64-v8a/libsecurity-checker-lib.so",
            "lib/armeabi-v7a/libsecurity-checker-lib.so",
            "lib/x86/libsecurity-checker-lib.so",
            "lib/x86_64/libsecurity-checker-lib.so",
        )
        assertEquals(
            "VERIFIED package=com.skhy.store versionName=1.26.0 versionCode=1260 " +
                "snapshotSha256=${fixture.snapshot}\n" +
                "SCHEME V2 sha256=${fixture.cert}\n" +
                "AUTHORIZED policy=store-stock cert=${fixture.cert}\n" +
                "STAGED entries=${expectedEntries.joinToString(",")}\n",
            result.out.substringBefore("ARTIFACT "),
        )
        val artifacts = result.out.lines().filter { it.startsWith("ARTIFACT ") }
        assertEquals(expectedEntries.size, artifacts.size)
        val files = Files.walk(stageDir).use { stream ->
            stream.filter { Files.isRegularFile(it) }
                .map { stageDir.relativize(it).toString().replace('\\', '/') }
                .sorted().toList()
        }
        assertEquals(expectedEntries, files)
        assertEquals("rwx------", PosixFilePermissions.toString(Files.getPosixFilePermissions(stageDir)))
        for ((index, entry) in expectedEntries.withIndex()) {
            val original = fixture.entries.getValue(entry)
            val staged = Files.readAllBytes(stageDir.resolve(entry))
            assertEquals("rw-------", PosixFilePermissions.toString(Files.getPosixFilePermissions(stageDir.resolve(entry))))
            val outputDigest = sha256(staged)
            assertEquals(
                "ARTIFACT entry=$entry input=${sha256(original)} output=$outputDigest",
                artifacts[index],
            )
            assertNotEquals(sha256(original), outputDigest)
            assertEquals(crc32(original), crc32(staged))
            val plan = ElfPatcher.plan(
                original,
                fixture.siteSpecs.getValue(entry),
                entry,
            )
            assertArrayEquals(plan.materialize(), staged)
        }
    }

    @Test
    fun `Linux staging filesystem policy admits only known local types`() {
        for (magic in listOf(0xef53L, 0x58465342L, 0x9123683eL, 0x1021994L, 0xf2f52010L, 0x2fc12fc1L)) {
            assertTrue(StageFilesystems.isSupportedLinuxMagic(magic), "magic 0x${magic.toString(16)}")
        }
        assertFalse(StageFilesystems.isSupportedLinuxMagic(0x794c7630L), "OverlayFS")
        assertFalse(StageFilesystems.isSupportedLinuxMagic(0x6969L), "NFS")
    }

    @Test
    fun `stage rejects an OverlayFS parent before APK verification`() {
        assumeTrue(System.getProperty("os.name") == "Linux" && Files.getFileStore(temp).type() == "overlay",
            "OverlayFS is unavailable at the Linux test temp directory")
        val destination = target("overlay-stage")
        assertEquals(
            CliResult(7, "", "ERROR secure staging unavailable\n"),
            invokeCli(
                "stage", "--apk", target("missing.apk").toString(), "--spec-id", "store-portable-native-v2",
                "--expected-cert-sha256", "0".repeat(64), "--stage-dir", destination.toString(),
            ),
        )
        assertFalse(Files.exists(destination))
    }

    @Test
    fun `stage rejects supplied symlink components and noncanonical spelling`() {
        val fixture = storeFixture()
        val parent = if (System.getProperty("os.name") == "Mac OS X") {
            Files.createTempDirectory(Path.of("/private/tmp"), "rea-stage-test-")
        } else {
            Files.createTempDirectory(temp.toRealPath(), "rea-stage-test-")
        }
        try {
            val outside = Files.createDirectory(parent.resolve("outside"))
            val linked = parent.resolve("linked")
            if (posix) Files.createSymbolicLink(linked, outside)
            for (destination in listOf("$linked/nested", "$outside/.", "$outside/../child",
                "$outside//child", "$outside/")) {
                val result = stage(fixture, "--stage-dir", destination)
                assertEquals(7, result.status, destination)
                assertEquals(if (posix) "ERROR staging failed\n" else "ERROR secure staging unavailable\n", result.err)
                assertFalse(result.out.contains("STAGED"))
                assertFalse(result.out.contains("ARTIFACT"))
            }
            assertEquals(0L, Files.list(outside).use { it.count() })
        } finally {
            Files.walk(parent).use { paths ->
                paths.sorted(Comparator.reverseOrder()).forEach { Files.delete(it) }
            }
        }
    }

    @Test
    fun `stage rejects existing directory file and dangling symlink before APK verification`() {
        val root = Files.createDirectory(target("existing"))
        val file = Files.writeString(root.resolve("sentinel"), "pre-existing bytes")
        val missing = target("missing")
        val existing = mutableListOf(root, file)
        if (posix) existing.add(Files.createSymbolicLink(target("existing-link"), missing))
        for (path in existing) {
            val result = invokeCli(
                "stage", "--apk", missing.toString(), "--spec-id", "store-portable-native-v2",
                "--expected-cert-sha256", "0".repeat(64), "--stage-dir", path.toString(),
            )
            assertEquals(if (posix) CliResult(2, "", "ERROR --stage-dir must not exist\n")
                else CliResult(7, "", "ERROR secure staging unavailable\n"), result)
        }
        assertEquals(listOf(file), Files.list(root).use { it.toList() })
        assertEquals("pre-existing bytes", Files.readString(file))
        if (posix) assertEquals(missing, Files.readSymbolicLink(target("existing-link")))
        assertFalse(Files.exists(missing))
    }

    @Test
    fun `mid-write failure discards the invocation subtree but not siblings`() {
        val parent = stageParent()
        val root = parent.resolve("partial")
        val sibling = Files.writeString(parent.resolve("sibling"), "untouched")
        assertThrows(if (posix) IOException::class.java else SecureStagingUnavailable::class.java) {
            StageWriter.prepare(root.toString()).use {
                it.write(mapOf("a/first" to byteArrayOf(1), "a/first/b" to byteArrayOf(2)))
            }
        }
        assertFalse(Files.exists(root))
        assertEquals("untouched", Files.readString(sibling))
    }

    @Test
    fun `stage rejects a parent where another user could replace the stage root`() {
        if (!posix) return
        val parent = Files.createDirectory(stageParent().resolve("shared"))
        Files.setPosixFilePermissions(parent, PosixFilePermissions.fromString("rwxrwxrwx"))
        val stageDir = parent.resolve("stage")
        val fixture = storeFixture()
        val rejected = CliResult(7, "", "ERROR secure staging unavailable\n")
        assertEquals(rejected, stage(fixture, "--stage-dir", stageDir.toString()))
        if (System.getProperty("os.name") == "Mac OS X") {
            Files.setPosixFilePermissions(parent, PosixFilePermissions.fromString("rwx------"))
            val chmod = ProcessBuilder("chmod", "+a", "everyone allow add_subdirectory,delete_child",
                parent.toString()).start()
            try {
                assertTrue(chmod.waitFor(5, TimeUnit.SECONDS), "chmod timed out")
                assertEquals(0, chmod.exitValue())
            } finally {
                chmod.destroyForcibly()
            }
            assertEquals(rejected, stage(fixture, "--stage-dir", stageDir.toString()))
        }
        assertFalse(Files.exists(stageDir))
    }

    @Test
    @ResourceLock(Resources.SYSTEM_PROPERTIES)
    fun `stage without stage dir materializes privately and discards the temporary stage`() {
        val fixture = storeFixture()
        val tempParent = stageParent()
        fun tempStages(): Set<String> = Files.list(tempParent).use { stream ->
            stream.map { it.fileName.toString() }
                .filter { it.startsWith("rea-patch-stage-") }
                .toList().toSet()
        }
        val before = tempStages()
        val withDir = invokeCli(
            "stage", "--apk", fixture.apk.toString(), "--spec-id", "store-portable-native-v2",
            "--expected-cert-sha256", fixture.cert,
            "--stage-dir", tempParent.resolve("stage-reference").toString(),
        )
        val previousTemp = System.setProperty("java.io.tmpdir", tempParent.toString())
        val withoutDir = try {
            stage(fixture)
        } finally {
            System.setProperty("java.io.tmpdir", previousTemp)
        }
        assertEquals(if (posix) 0 else 7, withoutDir.status, withoutDir.err)
        assertEquals(if (posix) "" else "ERROR secure staging unavailable\n", withoutDir.err)
        if (posix) {
            assertEquals(0, withDir.status, withDir.err)
            assertEquals(withDir.out, withoutDir.out)
        }
        assertEquals(before, tempStages())
    }

    @Test
    fun `StageWriter rejects unsafe entry names and creates no file`() {
        val parent = stageParent()
        val root = parent.resolve("writer")
        for (name in listOf("../escape", "/absolute", "a//b", "a/./b", "a/../b", "a\\b", "a:b", "dir/")) {
            assertThrows(if (posix) IllegalArgumentException::class.java else SecureStagingUnavailable::class.java) {
                StageWriter.prepare(root.toString()).use { it.write(mapOf(name to byteArrayOf(1))) }
            }
        }
        assertFalse(Files.exists(root))
        assertFalse(Files.exists(parent.resolve("escape")))
    }

    @Test
    fun `desktop stage transaction reports in-memory materialization for M1 capabilities`() {
        val fixture = storeFixture()
        val verified = ApkVerifierHost.verify(fixture.apk, fixture.snapshot)
        val authorized = SignerTrust.authorize(
            verified,
            SignerPolicy("store-stock", "com.skhy.store", setOf(fixture.cert)),
        )
        val registration = (PortableSpecs.resolve("store-portable-native-v2") as
            PortableSpecs.Resolution.Portable).registration
        val staged = PatchTransaction.planSelected(
            authorized,
            SpecRegistry(listOf(registration)),
            allowUnverifiedVersion = false,
            budget = DesktopHost.admissionBudget,
            host = DesktopHost.capabilities,
        )
        assertEquals(GuaranteeScope.IN_MEMORY_MATERIALIZATION, staged.guarantee)
        assertEquals(
            setOf(
                "lib/arm64-v8a/libsecurity-checker-lib.so",
                "lib/armeabi-v7a/libsecurity-checker-lib.so",
                "lib/x86/libsecurity-checker-lib.so",
                "lib/x86_64/libsecurity-checker-lib.so",
            ),
            staged.entries,
        )
    }

    private data class StoreFixture(
        val apk: Path,
        val snapshot: String,
        val cert: String,
        val entries: Map<String, ByteArray>,
        val siteSpecs: Map<String, List<ElfSymbolSiteSpec>>,
    )

    private fun storeFixture(versionName: String = "1.26.0", versionCode: Int = 1260): StoreFixture {
        val entries = storeFixtureEntries(versionName, versionCode)
        val unsigned = writeApk(
            temp.resolve("store-unsigned-$versionName.apk"),
            entries,
        )
        val signer = fixtureSigner(1)
        val apk = signApk(unsigned, temp.resolve("store-signed-$versionName.apk"), listOf(signer))
        return StoreFixture(
            apk = apk,
            snapshot = sha256(Files.readAllBytes(apk)),
            cert = sha256(signer.certificates.single().encoded),
            entries = entries,
            siteSpecs = storeSiteSpecs(),
        )
    }

    private fun storeSiteSpecs(): Map<String, List<ElfSymbolSiteSpec>> = mapOf(
        "lib/arm64-v8a/libsecurity-checker-lib.so" to listOf(
            ElfSymbolSiteSpec(
                "arm64-y-cs", "Java_com_skhy_common_util_Y_cs", "ff4305d1", "c0035fd6", "returnImmediate",
            ),
        ),
        "lib/armeabi-v7a/libsecurity-checker-lib.so" to listOf(
            ElfSymbolSiteSpec(
                "armeabi-v7a-y-cs", "Java_com_skhy_common_util_Y_cs", "f0b5", "7047", "returnImmediate",
            ),
        ),
        "lib/x86/libsecurity-checker-lib.so" to listOf(
            ElfSymbolSiteSpec(
                "x86-y-cs", "Java_com_skhy_common_util_Y_cs", "55", "c3", "returnImmediate",
            ),
        ),
        "lib/x86_64/libsecurity-checker-lib.so" to listOf(
            ElfSymbolSiteSpec(
                "x86_64-y-cs", "Java_com_skhy_common_util_Y_cs", "55", "c3", "returnImmediate",
            ),
        ),
    )

    private fun crc32(bytes: ByteArray): Long = CRC32().apply { update(bytes) }.value

    private companion object {
        const val MIB = 1024L * 1024L
    }
}
