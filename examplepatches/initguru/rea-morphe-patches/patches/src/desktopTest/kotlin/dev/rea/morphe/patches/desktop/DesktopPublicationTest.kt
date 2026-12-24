package dev.rea.morphe.patches.desktop

import com.android.apksig.ApkSigner
import com.android.apksig.apk.ApkUtils
import com.android.apksig.util.DataSources
import dev.rea.morphe.patches.common.AuthorizedSnapshot
import dev.rea.morphe.patches.common.DexCertificateReferenceSpec
import dev.rea.morphe.patches.common.DexKey
import dev.rea.morphe.patches.common.DexMethodKey
import dev.rea.morphe.patches.common.DexPatchJob
import dev.rea.morphe.patches.common.ElfPatchJob
import dev.rea.morphe.patches.common.ElfSiteSpec
import dev.rea.morphe.patches.common.GuaranteeScope
import dev.rea.morphe.patches.common.PinnedDexSite
import dev.rea.morphe.patches.common.PinnedDexTarget
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import java.nio.file.StandardOpenOption.READ
import java.nio.file.StandardOpenOption.WRITE
import java.nio.file.attribute.PosixFilePermissions
import java.security.KeyStore
import java.util.zip.CRC32
import java.util.zip.Adler32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class DesktopPublicationTest {
    @TempDir lateinit var temp: Path

    @Test
    fun `authorized pinned workflow publishes only independently validated signed bytes`() = fixture { request ->
        val source = ApkVerifierHost.verify(request.apk).zip
        val outputKey = OutputSigningKey.load(request.keystore, request.alias, request.passwordFile)
        var original: FileChannel? = null
        val report = PatchPublication.execute(request, syntheticWorkflow, PublicationChecks(
            beforeForce = { original = it; assertTrue(it.isOpen && it.size() > 0) },
            afterForce = { assertSame(original, it); assertTrue(it.isOpen) },
            beforeValidation = {
                assertFalse(checkNotNull(original).isOpen)
                assertEquals("r--------", PosixFilePermissions.toString(Files.getPosixFilePermissions(it)))
            },
        ))
        assertTrue(report.published)
        assertFalse(report.cleanupWarning || report.durabilityWarning)
        assertEquals(GuaranteeScope.IN_MEMORY_MATERIALIZATION, report.engineScope)
        assertEquals(GuaranteeScope.HOST_ATOMIC_PUBLICATION, report.hostScope)
        assertEquals(sha256(Files.readAllBytes(request.output)), report.sha256)
        assertEquals(Files.size(request.output), report.size)
        val output = ApkVerifierHost.verifyOutput(request.output, outputKey)
        assertEquals(mapOf("V2" to setOf(outputKey.sha256), "V3" to setOf(outputKey.sha256)), output.evidence.schemes)
        val zip = output.zip
        assertEquals(listOf("opaque.bin", MANIFEST_ENTRY, LIB, DEX_ENTRY, "stored.bin", "META-INF/services/example.SF",
            "META-INF/keep.MF", "a-new.bin", "z-cert.bin"), zip.records.keys.toList())
        assertEquals(0, zip.records.getValue(LIB).start % 16384)
        assertEquals(0, zip.records.getValue("stored.bin").start % 4)
        assertEquals(ZipEntry.STORED, zip.records.getValue(LIB).method)
        assertEquals("c0035fd6", zip.readEntry(LIB, 4096).copyOfRange(128, 132).toHexString())
        assertEquals(outputKey.sha1, zip.readEntry("z-cert.bin", 40).decodeToString())
        val fixtureDex = publicationDex(outputKey.sha1)
        val dex = zip.readEntry(DEX_ENTRY, 4096)
        assertEquals("1a00%02x00".format(fixtureDex.certIndex),
            dex.copyOfRange(fixtureDex.instructions, fixtureDex.instructions + 4).toHexString())
        assertEquals("07000e00", dex.copyOfRange(fixtureDex.instructions + 14, fixtureDex.instructions + 18)
            .toHexString())
        assertEquals(digestHex("SHA-1", dex.copyOfRange(32, dex.size)), dex.copyOfRange(12, 32).toHexString())
        assertEquals(Adler32().apply { update(dex, 12, dex.size - 12) }.value.toInt(),
            java.nio.ByteBuffer.wrap(dex).order(java.nio.ByteOrder.LITTLE_ENDIAN).getInt(8))
        for (name in listOf("opaque.bin", "stored.bin", "META-INF/services/example.SF", "META-INF/keep.MF")) {
            val before = source.records.getValue(name)
            val after = zip.records.getValue(name)
            assertEquals(before.crc, after.crc)
            assertEquals(before.flags, after.flags)
            assertArrayEquals(source.range(before.start, before.end), zip.range(after.start, after.end))
        }
        val opaque = zip.records.getValue("opaque.bin")
        assertEquals("3412010007", zip.range(opaque.local + 30 + opaque.nameBytes, opaque.start).toHexString())
        assertEquals("archive-comment", zip.comment.decodeToString())
        val manifest = BinaryManifest.inspect(zip.readEntry(MANIFEST_ENTRY, 2048))
        assertEquals(ManifestMetadata("dev.rea.fixture", "1.2.3", 43), manifest.metadata)
        assertEquals(listOf("manifest", "uses-sdk", "application"), manifest.nodes.map { it.name.local })
        val app = manifest.nodes.last()
        assertEquals("synthetic.New", app.attributes.getValue(XmlName(BinaryManifest.ANDROID_NS, "name")).text)
        assertEquals("keep-value", app.attributes.getValue(XmlName(null, "keep")).text)
        assertFalse(XmlName(null, "android:name") in app.attributes)
        assertTrue(manifest.strings.none { it.startsWith("synthetic.") && it != "synthetic.New" })
        assertNoStage(request.output.parent)
    }

    @Test
    fun `explicit directories survive signing and atomic publication`() = fixture(directoryPayload = byteArrayOf()) { request ->
        val source = ApkVerifierHost.verify(request.apk).zip
        val result = invokeCli(*request.cliArgs(), workflow = syntheticWorkflow)
        assertEquals(0, result.status, result.err)
        assertTrue(result.out.lines().any { it.startsWith("PUBLISHED ") && it.endsWith("HOST_ATOMIC_PUBLICATION") })
        val output = ApkVerifierHost.verify(request.output)
        assertEquals(setOf("V2", "V3"), output.evidence.schemes.keys)
        for ((name, method) in mapOf("assets/" to ZipEntry.STORED, "assets/empty/" to ZipEntry.DEFLATED)) {
            assertEquals(method, source.records.getValue(name).method)
            assertEquals(method, output.zip.records.getValue(name).method)
            assertArrayEquals(byteArrayOf(), output.zip.readEntry(name, 0))
        }
        assertFalse(output.zip.records.keys.any(::isRemovableV1SignatureEntry))
    }

    @Test
    fun `a signed deflated directory with undeclared payload is rejected before publication`() =
        fixture(directoryPayload = byteArrayOf(42)) { request ->
            val verified = ApkVerifierHost.verify(request.apk)
            val directory = verified.zip.records.getValue("assets/empty/")
            assertEquals(ZipEntry.DEFLATED, directory.method)
            assertEquals(0, directory.size)
            assertEquals(0, directory.crc)
            val result = invokeCli(*request.cliArgs(), workflow = syntheticWorkflow)
            assertEquals(CliResult(3, "", "ERROR APK verification failed\n"), result)
            assertFalse(Files.exists(request.output))
            assertNoStage(request.output.parent)
        }

    @Test
    fun `signing sink appends after a nonterminal read without changing signed bytes`() {
        val unsigned = writeApk(temp.resolve("input.zip"), mapOf(MANIFEST_ENTRY to fixtureManifest()))
        val expected = Files.readAllBytes(signApk(unsigned, temp.resolve("expected.apk"), listOf(outputSigner), v3 = true))
        val actual = temp.resolve("actual.apk")
        val prefixSize = expected.size / 2
        FileChannel.open(actual, CREATE_NEW, READ, WRITE).use { writer ->
            FileChannel.open(actual, READ).use { reader ->
                val sink = SigningSink(writer, reader, expected.size.toLong())
                sink.consume(expected, 0, prefixSize)
                val first = ByteBuffer.allocate(1)
                sink.copyTo(0, 1, first)
                assertEquals(expected[0], first.get(0))
                sink.consume(expected, prefixSize, expected.size - prefixSize)
            }
        }
        assertArrayEquals(expected, Files.readAllBytes(actual))
        assertEquals(setOf("V2", "V3"), ApkVerifierHost.verify(actual).evidence.schemes.keys)
    }

    @Test
    fun `publication preserves a stored payload across the signing chunk boundary`() {
        val payload = ByteArray(1024 * 1024 + 4096) { (it xor (it ushr 20)).toByte() }
        fixture(storedPayload = payload) { request ->
            val result = invokeCli(*request.cliArgs(), workflow = syntheticWorkflow)
            assertEquals(0, result.status, result.err)
            val published = ApkVerifierHost.verify(request.output)
            assertEquals(setOf("V2", "V3"), published.evidence.schemes.keys)
            assertArrayEquals(payload, published.zip.readEntry("stored.bin", payload.size.toLong()))
        }
    }

    @Test
    fun `same inode content mutation fails without reporting validated digest`() = rejectLateWrite { channel ->
        val size = channel.size()
        assertEquals(1, channel.write(ByteBuffer.wrap(byteArrayOf(0)), 0))
        assertEquals(size, channel.size())
    }

    @Test
    fun `same inode truncation fails without reporting validated digest`() = rejectLateWrite { channel ->
        channel.truncate(0)
        assertEquals(0L, channel.size())
    }

    private fun rejectLateWrite(write: (FileChannel) -> Unit) = fixture { request ->
        lateinit var signed: Path
        var writer: FileChannel? = null
        try {
            val result = invokeCli(*request.cliArgs(), workflow = syntheticWorkflow, checks = PublicationChecks(
                beforeValidation = {
                    signed = it
                    assertEquals("r--------", PosixFilePermissions.toString(Files.getPosixFilePermissions(it)))
                    Files.setPosixFilePermissions(it, PosixFilePermissions.fromString("rw-------"))
                    writer = FileChannel.open(it, java.nio.file.StandardOpenOption.WRITE)
                    Files.setPosixFilePermissions(it, PosixFilePermissions.fromString("r--------"))
                },
                beforeLink = {
                    val inode = Files.getAttribute(signed, "unix:ino")
                    write(checkNotNull(writer))
                    assertEquals(inode, Files.getAttribute(signed, "unix:ino"))
                },
            ))
            assertEquals(CliResult(6, "", "ERROR APK publication unavailable\n"), result)
        } finally {
            writer?.close()
        }
        assertFalse(Files.exists(request.output))
        assertNoStage(request.output.parent)
    }

    @Test
    fun `mismapped min SDK fails the publication CLI validation contract`() =
        fixture(minSdkId = 0x01010001) { request ->
            val result = invokeCli(*request.cliArgs(), workflow = syntheticWorkflow, checks = PublicationChecks(
                beforeSign = { throw AssertionError("mismapped manifest reached signing") },
            ))
            assertEquals(CliResult(6, "", "ERROR signed APK validation failed\n"), result)
            assertFalse(Files.exists(request.output))
        }

    @Test
    fun `failed signing force validation and publication probes never create the destination`() = fixture { request ->
        val fail = { throw IOException("private test error") }
        val cases = listOf(
            PatchError.SIGNING to PublicationChecks(beforeSign = fail),
            PatchError.SIGNING to PublicationChecks(beforeForce = { it.close() }),
            PatchError.SIGNING to PublicationChecks(afterForce = { fail() }),
            PatchError.VALIDATION to PublicationChecks(beforeValidation = { fail() }),
            PatchError.PUBLICATION to PublicationChecks(probeSync = fail),
            PatchError.PUBLICATION to PublicationChecks(beforeLink = fail),
        )
        for ((expected, checks) in cases) {
            assertFailure(expected) { PatchPublication.execute(request, syntheticWorkflow, checks) }
            assertFalse(Files.exists(request.output))
            assertNoStage(request.output.parent)
        }
        val report = PatchPublication.execute(request.copy(dryRun = true), syntheticWorkflow,
            PublicationChecks(probeSync = fail))
        assertFalse(report.published || report.capabilities.atomicPublicationSupported)
        assertEquals(GuaranteeScope.IN_MEMORY_MATERIALIZATION, report.hostScope)
        assertFalse(Files.exists(request.output))
        assertNoStage(request.output.parent)
    }

    @Test
    fun `dry run validates the no-bump artifact but reports no publication scope even with working probes`() =
        fixture { request ->
            val report = PatchPublication.execute(request.copy(dryRun = true, noBumpVersionCode = true),
                syntheticWorkflow, PublicationChecks(beforeValidation = {
                    assertEquals("42", ApkVerifierHost.verify(it).evidence.versionCode)
                }))
            assertTrue(report.capabilities.atomicPublicationSupported)
            assertFalse(report.published)
            assertEquals(GuaranteeScope.IN_MEMORY_MATERIALIZATION, report.hostScope)
            assertFalse(Files.exists(request.output))
            assertNoStage(request.output.parent)
        }

    @Test
    fun `link race keeps competing inode and post-commit failure remains published`() = fixture { request ->
        val competitor = Files.writeString(request.output.parent.resolve("competitor"), "do not replace")
        assertFailure(PatchError.PUBLICATION) {
            PatchPublication.execute(request, syntheticWorkflow, PublicationChecks(beforeLink = {
                val writer = ProcessBuilder("/bin/ln", competitor.toString(), request.output.toString()).start()
                assertEquals(0, writer.waitFor())
            }))
        }
        assertTrue(Files.isSameFile(competitor, request.output))
        assertEquals("do not replace", Files.readString(request.output))
        assertNoStage(request.output.parent)
        Files.delete(request.output)
        val report = PatchPublication.execute(request, syntheticWorkflow, PublicationChecks(afterLink = {
            throw IOException("durability error")
        }))
        assertTrue(report.published && report.durabilityWarning)
        assertEquals(report.sha256, sha256(Files.readAllBytes(request.output)))
        assertNoStage(request.output.parent)
    }

    @Test
    fun `validly signed undeclared bytes and incorrect signer configurations fail final validation`() = fixture { request ->
        val alternateKey = fixtureSigner(39)
        val other = temp.resolve("wrong.apk")
        val key = OutputSigningKey.load(request.keystore, request.alias, request.passwordFile)
        val replacement = "changed undeclared entry".encodeToByteArray()
        val unsigned = temp.resolve("alternate-unsigned.apk")
        assertFailure(PatchError.VALIDATION) {
            PatchPublication.execute(request, syntheticWorkflow, PublicationChecks(beforeValidation = {
                val staged = ApkVerifierHost.verifyOutput(it, key)
                val changed = ReplaceOuter("opaque.bin", null, replacement, sha256(replacement))
                ApkRewritePlan(staged.zip, listOf(changed), null).write(unsigned)
                key.sign(unsigned, other, {}, {})
                assertEquals(setOf("V2", "V3"), ApkVerifierHost.verifyOutput(other, key).evidence.schemes.keys)
                Files.copy(other, it, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
            }))
        }
        val wrongCert = signApk(unsigned, temp.resolve("wrong-cert.apk"), listOf(alternateKey), v3 = true)
        val onlyV2 = signApk(unsigned, temp.resolve("only-v2.apk"), listOf(outputSigner))
        assertThrows(VerificationFailure::class.java) { ApkVerifierHost.verifyOutput(wrongCert, key) }
        assertThrows(VerificationFailure::class.java) { ApkVerifierHost.verifyOutput(onlyV2, key) }
        assertFailure(PatchError.VALIDATION) {
            PatchPublication.execute(request, syntheticWorkflow, PublicationChecks(beforeValidation = {
                Files.copy(wrongCert, it, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
            }))
        }
        assertFalse(Files.exists(request.output))
        assertNoStage(request.output.parent)
    }

    @Test
    fun `preflight rejects destination aliases and untrusted or symbolic parents`() = fixture { request ->
        val password = checkNotNull(request.passwordFile)
        val paths = listOf(request.apk, request.keystore, password)
        for (input in paths) {
            val alias = Files.createLink(request.output.parent.resolve("aliased"), input)
            assertFailure(PatchError.DESTINATION) { PatchPublication.execute(request.copy(output = input)) }
            assertFailure(PatchError.DESTINATION) { PatchPublication.execute(request.copy(output = alias)) }
            assertTrue(Files.isSameFile(input, alias))
            Files.delete(alias)
            Files.createSymbolicLink(alias, input)
            assertFailure(PatchError.DESTINATION) { PatchPublication.execute(request.copy(output = alias)) }
            assertTrue(Files.isSymbolicLink(alias))
            Files.delete(alias)
        }
        val invalidInput = request.copy(apk = temp.resolve("not-an-apk"), snapshot = "0".repeat(64))
        Files.writeString(request.output, "existing")
        assertFailure(PatchError.DESTINATION) { PatchPublication.execute(invalidInput, syntheticWorkflow) }
        assertEquals("existing", Files.readString(request.output))
        val existingDirectory = Files.createDirectory(request.output.parent.resolve("directory"))
        val dangling = Files.createSymbolicLink(request.output.parent.resolve("dangling"), temp.resolve("missing"))
        for (path in listOf(existingDirectory, dangling)) {
            assertFailure(PatchError.DESTINATION) { PatchPublication.execute(invalidInput.copy(output = path)) }
        }
        val realParent = Files.createDirectory(request.output.parent.resolve("real"))
        val aliasParent = Files.createSymbolicLink(request.output.parent.resolve("parent-link"), realParent)
        for (path in listOf(aliasParent.resolve("out.apk"), aliasParent.resolve("child/out.apk"),
            realParent.resolve("missing/out.apk"))) {
            assertFailure(PatchError.STAGING) { PatchPublication.execute(request.copy(output = path)) }
        }
        Files.setPosixFilePermissions(realParent, PosixFilePermissions.fromString("rwxrwx---"))
        assertFailure(PatchError.STAGING) { PatchPublication.execute(request.copy(output = realParent.resolve("out"))) }
        assertNoStage(request.output.parent)
    }

    @Test
    fun `credential and disabled catalog CLI failures are fixed and silent`() = fixture { request ->
        val args = arrayOf("patch", "--apk", request.apk.toString(), "--output", request.output.toString(),
            "--snapshot-sha256", request.snapshot, "--expected-cert-sha256", request.expectedCerts.single(),
            "--keystore", request.keystore.toString(), "--key-alias", request.alias,
            "--store-password-file", request.passwordFile.toString())
        assertEquals(CliResult(4, "", "ERROR pinned patch workflow unavailable\n"), invokeCli(*args))
        assertEquals(CliResult(3, "", "ERROR signer authorization failed\n"),
            invokeCli(*args, "--spec-id", "ssm-pinned-5.5.14.2648"))
        assertEquals(CliResult(4, "", "ERROR portable publication disabled\n"),
            invokeCli(*args, "--spec-id", "store-portable-native-v2"))
        assertEquals(CliResult(4, "", "ERROR unknown --spec-id\n"), invokeCli(*args, "--spec-id", "secret"))
        Files.setPosixFilePermissions(request.passwordFile, PosixFilePermissions.fromString("rw-r-----"))
        assertEquals(CliResult(2, "", "ERROR invalid keystore, key alias or password\n"), invokeCli(*args))
        assertFalse(Files.exists(request.output))
    }

    @Test
    fun `publication rejects stamps pins and hints before signing without generating pinlist`() = fixture { request ->
        val hints = "assets/com.android.hints.pins.txt"
        val unstamped = writeApk(temp.resolve("unstamped.zip"), storeFixtureEntries())
        val stamped = temp.resolve("stamped.apk")
        ApkSigner.Builder(listOf(inputSigner)).setInputApk(unstamped.toFile()).setOutputApk(stamped.toFile())
            .setSourceStampSignerConfig(inputSigner).setMinSdkVersion(26).setV1SigningEnabled(false)
            .setV2SigningEnabled(true).setV3SigningEnabled(false).setV4SigningEnabled(false).build().sign()
        val pin = signFixtureZipSections(writeApk(temp.resolve("pin.zip"), storeFixtureEntries() +
            ("pinlist.meta" to ByteArray(8))), temp.resolve("pin.apk"), inputSigner)
        val stampEntry = signFixtureZipSections(writeApk(temp.resolve("stamp-entry.zip"), storeFixtureEntries() +
            ("stamp-cert-sha256" to ByteArray(32))), temp.resolve("stamp-entry.apk"), inputSigner)
        val hintZip = writeApk(temp.resolve("hint.zip"), storeFixtureEntries() + (hints to byteArrayOf()))
        val hint = signFixtureZipSections(hintZip, temp.resolve("hint.apk"), inputSigner)
        val apksigControl = signApk(hintZip, temp.resolve("apksig-pin.apk"), listOf(inputSigner))
        assertTrue("pinlist.meta" in ApkVerifierHost.verify(apksigControl).zip.records)
        assertFalse("pinlist.meta" in ApkVerifierHost.verify(hint).zip.records)
        val expected = CliResult(6, "", "ERROR unsupported APK publication metadata\n")
        for (apk in listOf(stamped, stampEntry, pin, hint)) {
            val input = request.copy(apk = apk, snapshot = sha256(Files.readAllBytes(apk)))
            assertEquals(expected, invokeCli(*input.cliArgs(), workflow = syntheticWorkflow,
                checks = PublicationChecks(beforeSign = { throw AssertionError("metadata reached signing") })),
                apk.fileName.toString())
            assertFalse(Files.exists(request.output))
            assertNoStage(request.output.parent)
        }
    }

    @Test
    fun `parent ownership sticky rule and non POSIX provider fail closed`() {
        assertTrue(StageDirectory.trustedDirectoryMode(0, 501, 0x3ff, destinationParent = false))
        assertFalse(StageDirectory.trustedDirectoryMode(0, 501, 0x3ff, destinationParent = true))
        assertFalse(StageDirectory.trustedDirectoryMode(501, 501, 0x1ff, destinationParent = false))
        assertFalse(StageDirectory.trustedDirectoryMode(502, 501, 0x3ff, destinationParent = false))
        assertTrue(StageDirectory.trustedDirectoryMode(501, 501, 0x1ed, destinationParent = true))
        val zip = temp.resolve("non-posix.zip")
        java.nio.file.FileSystems.newFileSystem(java.net.URI.create("jar:${zip.toUri()}"), mapOf("create" to "true"))
            .use { fs ->
                val output = fs.getPath("/result.apk")
                assertThrows(SecureStagingUnavailable::class.java) { TrustedStagingLocation.prove(output, emptyList()) }
                assertFalse(Files.exists(output))
            }
    }

    @Test
    @org.junit.jupiter.api.condition.EnabledOnOs(org.junit.jupiter.api.condition.OS.MAC)
    fun `Darwin ancestor ACL rejects a non-owner write grant but accepts a deny entry`() =
        StageScratch.create(temp).use { scratch ->
            val child = Files.createDirectory(scratch.path.resolve("child"))
            val output = child.resolve("out.apk")
            fun chmod(vararg flags: String) {
                val process = ProcessBuilder(listOf("/bin/chmod") + flags + scratch.path.toString()).start()
                assertEquals(0, process.waitFor(), process.errorStream.bufferedReader().readText())
            }
            try {
                chmod("+a", "group:everyone allow add_file,delete_child")
                assertThrows(SecureStagingUnavailable::class.java) { TrustedStagingLocation.prove(output, emptyList()) }
                chmod("-N")
                chmod("+a", "group:everyone deny delete")
                TrustedStagingLocation.prove(output, emptyList()).use { assertEquals(output, it.destination) }
            } finally {
                chmod("-N")
            }
        }

    @Test
    fun `wrong snapshot and wrong signer never reach pinned planning`() = fixture { request ->
        assertFailure(PatchError.SNAPSHOT_MISMATCH) {
            PatchPublication.execute(request.copy(snapshot = "0".repeat(64)), syntheticWorkflow)
        }
        assertFailure(PatchError.TRUST) {
            PatchPublication.execute(request.copy(expectedCerts = setOf("0".repeat(64))), syntheticWorkflow)
        }
        assertFalse(Files.exists(request.output))
        assertNoStage(request.output.parent)
    }

    @Test
    fun `manifest edit removes only the literal decoy and fails on scrub residue`() {
        val original = fixtureManifest(publishing = true)
        val edit = ManifestEdit("synthetic.decoy", "synthetic.Old", "synthetic.New", 43, 27,
            "synthetic.permission.REMOVE", "synthetic.RemoveService", setOf("synthetic.decoy", "synthetic.Old"))
        val (operation, expectations) = ManifestEditor.edit(original, edit)
        val manifest = BinaryManifest.inspect(operation.bytes)
        val app = manifest.nodes.single { it.name.local == "application" }
        assertEquals("synthetic.New", app.attributes[XmlName(BinaryManifest.ANDROID_NS, "name")]?.text)
        assertFalse(XmlName(null, "android:name") in app.attributes)
        assertEquals(27, manifest.nodes.single { it.name.local == "uses-sdk" }
            .attributes[XmlName(BinaryManifest.ANDROID_NS, "minSdkVersion")]?.data)
        assertThrows(IllegalArgumentException::class.java) { expectations.validate(original) }
        val (scrubbed, scrubExpectations) = ManifestEditor.edit(original, edit.copy(scrub = setOf("keep")))
        assertThrows(IllegalArgumentException::class.java) { scrubExpectations.validate(scrubbed.bytes) }
    }

    @Test
    fun `independent manifest readback rejects a label ID on the edited min SDK`() {
        val edit = ManifestEdit("synthetic.decoy", "synthetic.Old", "synthetic.New", 43, 27,
            "synthetic.permission.REMOVE", "synthetic.RemoveService", setOf("synthetic.decoy", "synthetic.Old"))
        val (operation, expectations) = ManifestEditor.edit(fixtureManifest(publishing = true), edit)
        expectations.validate(operation.bytes)
        val wrong = operation.bytes.copyOf()
        val axml = ByteBuffer.wrap(wrong).order(LITTLE_ENDIAN)
        val map = 8 + axml.getInt(12)
        assertEquals(0x0180, axml.getShort(map).toInt())
        val minSdk = (map + 8 until map + axml.getInt(map + 4) step 4).single { axml.getInt(it) == 0x0101020c }
        axml.putInt(minSdk, 0x01010001)
        assertEquals(1, com.android.apksig.apk.ApkUtils.getMinSdkVersionFromBinaryAndroidManifest(axml))
        assertThrows(IllegalArgumentException::class.java) { expectations.validate(wrong) }
    }

    @Test
    fun `direct v1 removal keeps unrelated direct and nested META INF files`() {
        for (name in listOf("META-INF/MANIFEST.Mf", "META-INF/fixture.RsA", "META-INF/fixture.sf",
            "META-INF/fixture.DSA", "META-INF/fixture.EC", "META-INF/SIG-custom")) {
            assertTrue(isRemovableV1SignatureEntry(name), name)
        }
        for (name in listOf("META-INF/services/example.SF", "META-INF/unrelated.MF", "meta-inf/fixture.SF",
            "META-INF/nested/", "META-INF/")) {
            assertFalse(isRemovableV1SignatureEntry(name), name)
        }
    }

    @Test
    fun `writer rejects missing bindings duplicate producers and protected entry collisions before writing`() =
        fixture { request ->
            val zip = ApkVerifierHost.verify(request.apk).zip
            val bytes = byteArrayOf(1)
            val digest = sha256(bytes)
            val replacement = ReplaceOuter("stored.bin", sha256(byteArrayOf(9)), bytes, digest)
            for (operations in listOf(
                listOf(replacement), listOf(DeleteOuter("absent.bin")), listOf(DeleteOuter(MANIFEST_ENTRY)),
                listOf(AddOuter("stored.bin", bytes, digest)), listOf(AddOuter("META-INF/x.SF", bytes, digest)),
                listOf(AddOuter("pinlist.meta", bytes, digest)), listOf(AddOuter("../outside", bytes, digest)),
                listOf(AddOuter("assets/com.android.hints.pins.txt", bytes, digest)),
                listOf(AddOuter("new.bin", bytes, digest), DeleteOuter("new.bin")),
            )) assertThrows(IllegalArgumentException::class.java) { ApkRewritePlan(zip, operations, null) }
            assertNoStage(request.output.parent)
        }

    @Test
    fun `raw index admits both descriptor forms and rejects descriptor mismatch and boundary crossing`() =
        fixture { request ->
            val original = Files.readAllBytes(request.apk)
            fun index(bytes: ByteArray) = SnapshotZip(bytes, DataSources.asDataSource(ByteBuffer.wrap(bytes)))
            val before = index(original)
            val record = before.records.getValue("opaque.bin")
            val descriptor = record.start + record.compressed
            assertEquals(16, record.end - descriptor)
            val withoutMarker = original.copyOfRange(0, descriptor) +
                original.copyOfRange(descriptor + 4, original.size)
            val header = ByteBuffer.wrap(withoutMarker).order(LITTLE_ENDIAN)
            for (entry in before.records.values) {
                header.putInt(entry.central - 4 + 42, entry.local - if (entry.local > descriptor) 4 else 0)
            }
            val eocd = withoutMarker.size - before.comment.size - 22
            header.putInt(eocd + 16, header.getInt(eocd + 16) - 4)
            val after = index(withoutMarker)
            assertArrayEquals(before.readEntry("opaque.bin", 512), after.readEntry("opaque.bin", 512))
            assertEquals(12, after.records.getValue("opaque.bin").let { it.end - it.start - it.compressed })
            header.putInt(descriptor, 0)
            assertThrows(IllegalArgumentException::class.java) { index(withoutMarker) }
            val outside = original.copyOf()
            ByteBuffer.wrap(outside).order(LITTLE_ENDIAN).putInt(record.central + 20, before.contentEnd)
            assertThrows(IllegalArgumentException::class.java) { index(outside) }
        }

    private fun PatchRequest.cliArgs() = arrayOf("patch", "--apk", apk.toString(), "--output", output.toString(),
        "--snapshot-sha256", snapshot, "--expected-cert-sha256", expectedCerts.single(), "--keystore",
        keystore.toString(), "--key-alias", alias, "--store-password-file", passwordFile.toString())

    private fun fixture(
        directoryPayload: ByteArray? = null,
        minSdkId: Int = 0x0101020c,
        storedPayload: ByteArray = byteArrayOf(1, 2, 3),
        run: (PatchRequest) -> Unit,
    ) = StageScratch.create(temp).use { scratch ->
        val inputs = Files.createDirectory(scratch.path.resolve("inputs"))
        val passwordFile = Files.createFile(inputs.resolve("password"), TrustedStagingLocation.ownerFile)
        Files.writeString(passwordFile, "fixture-password\n")
        val keystore = inputs.resolve("fixture.p12")
        writeKeystore(keystore, outputSigner)
        val unsigned = inputs.resolve("input.zip")
        ZipOutputStream(Files.newOutputStream(unsigned)).use { zip ->
            zip.setComment("archive-comment")
            fun put(name: String, bytes: ByteArray, stored: Boolean = false) {
                val entry = ZipEntry(name)
                if (name == "opaque.bin") entry.extra = byteArrayOf(0x34, 0x12, 1, 0, 7)
                if (stored) {
                    entry.method = ZipEntry.STORED
                    entry.size = bytes.size.toLong()
                    entry.crc = CRC32().apply { update(bytes) }.value
                }
                zip.putNextEntry(entry)
                zip.write(bytes)
                zip.closeEntry()
            }
            if (directoryPayload != null) {
                put("assets/empty/", directoryPayload)
                put("assets/", byteArrayOf(), true)
            }
            put("opaque.bin", "verbatim compressed payload".repeat(5).encodeToByteArray())
            put(MANIFEST_ENTRY, fixtureManifest(publishing = true, minSdkId = minSdkId))
            put(LIB, syntheticElf(SyntheticElf(183, true, "ff4305d1", false), ELF_SYMBOL), true)
            put(DEX_ENTRY, publicationDex(digestHex("SHA-1", outputSigner.certificates.single().encoded)).bytes)
            put("stored.bin", storedPayload, true)
            put("META-INF/services/example.SF", byteArrayOf(4))
            put("META-INF/keep.MF", byteArrayOf(5))
            put("delete.bin", byteArrayOf(6))
        }
        val apk = inputs.resolve("input.apk")
        if (directoryPayload != null && directoryPayload.isNotEmpty()) {
            val bytes = Files.readAllBytes(unsigned)
            val headers = ByteBuffer.wrap(bytes).order(LITTLE_ENDIAN)
            val central = ApkUtils.findZipSections(DataSources.asDataSource(headers.duplicate()))
                .zipCentralDirectoryOffset.toInt()
            // The first entry uses a descriptor. Falsify both declarations without changing the DEFLATE stream.
            val descriptor = 30 + headers.u16(26) + headers.u16(28) + headers.getInt(central + 20)
            headers.putInt(descriptor + 4, 0).putInt(descriptor + 12, 0)
            headers.putInt(central + 16, 0).putInt(central + 24, 0)
            Files.write(unsigned, bytes)
            signFixtureZipSections(unsigned, apk, inputSigner)
        } else {
            ApkSigner.Builder(listOf(inputSigner)).setInputApk(unsigned.toFile()).setOutputApk(apk.toFile())
                .setMinSdkVersion(26).setV1SigningEnabled(true).setV2SigningEnabled(true)
                .setOtherSignersSignaturesPreserved(directoryPayload != null)
                .setV3SigningEnabled(false).setV4SigningEnabled(false).build().sign()
        }
        run(PatchRequest(apk, scratch.path.resolve("result.apk"), sha256(Files.readAllBytes(apk)),
            setOf(sha256(inputSigner.certificates.single().encoded)), keystore, "fixture", passwordFile,
            null, allowUnverifiedVersion = false, noBumpVersionCode = false, dryRun = false))
    }

    private fun assertNoStage(parent: Path) = Files.list(parent).use { files ->
        assertFalse(files.anyMatch { it.fileName.toString().startsWith(".rea-") })
    }

    private fun assertFailure(expected: PatchError, action: () -> Unit) {
        val failure = assertThrows(PatchFailure::class.java, action)
        assertEquals(expected, failure.error, { failure.stackTraceToString() })
    }

    companion object {
        private const val LIB = "lib/arm64-v8a/libfixture.so"
        private const val ELF_SYMBOL = "synthetic_function"
        private val inputSigner by lazy { fixtureSigner(30) }
        private val outputSigner by lazy { fixtureSigner(31, ec = true) }

        private val syntheticWorkflow = object : PinnedPatchWorkflow {
            override val packageName = "dev.rea.fixture"
            override val versionName = "1.2.3"
            override val policyId = "synthetic-fixture"
            override fun prepare(source: AuthorizedSnapshot, outputCertificateSha1: String, bumpVersionCode: Boolean):
                PinnedWork {
                assertEquals("42", source.versionCode)
                fun addition(name: String, text: String): AddOuter {
                    val bytes = text.encodeToByteArray()
                    return AddOuter(name, bytes, sha256(bytes))
                }
                return PinnedWork(
                    listOf(
                        ElfPatchJob(LIB, listOf(ElfSiteSpec(ELF_SYMBOL, 128, "ff4305d1", "c0035fd6"))),
                        DexPatchJob(DEX_ENTRY, listOf(PinnedDexTarget(
                            "certificate", DexKey(DexMethodKey(DEX_OWNER, DEX_METHOD), "()V"), DEX_CODE_UNITS, 1,
                            listOf(PinnedDexSite(14, "0000", "0700")),
                        )), DexCertificateReferenceSpec("certificate", 0, "00".repeat(14),
                            "1a00", "1b00", "0".repeat(40)), outputCertificateSha1),
                    ),
                    listOf(addition("z-cert.bin", outputCertificateSha1), DeleteOuter("delete.bin"),
                        addition("a-new.bin", "addition")),
                    ManifestEdit("synthetic.decoy", "synthetic.Old", "synthetic.New", if (bumpVersionCode) 43 else 42,
                        27, "synthetic.permission.REMOVE", "synthetic.RemoveService",
                        setOf("synthetic.decoy", "synthetic.Old", "synthetic.permission.REMOVE", "synthetic.RemoveService")),
                )
            }
        }
    }
}

internal fun writeKeystore(path: Path, signer: ApkSigner.SignerConfig) {
    val password = "fixture-password".toCharArray()
    val store = KeyStore.getInstance("PKCS12")
    try {
        store.load(null, password)
        store.setKeyEntry("fixture", (signer.keyConfig as com.android.apksig.KeyConfig.Jca).privateKey,
            password, signer.certificates.toTypedArray())
        Files.newOutputStream(path).use { store.store(it, password) }
    } finally {
        password.fill('\u0000')
    }
}
