package dev.rea.morphe.patches.desktop

import dev.rea.morphe.patches.common.AuthorizedSnapshot
import dev.rea.morphe.patches.common.DexPatchJob
import dev.rea.morphe.patches.common.DexPatcher
import dev.rea.morphe.patches.common.ElfPatchJob
import dev.rea.morphe.patches.common.GuaranteeScope
import dev.rea.morphe.patches.common.SSM_PACKAGE_NAME
import dev.rea.morphe.patches.common.SSM_REGISTRATION_ID
import dev.rea.morphe.patches.common.SSM_SIGNER_POLICY_ID
import dev.rea.morphe.patches.common.SSM_VERSION_NAME
import dev.rea.morphe.patches.common.SignerPolicy
import dev.rea.morphe.patches.common.SignerTrust
import dev.rea.morphe.patches.common.SsmSpec
import dev.rea.morphe.patches.common.loadBundledSsmSpec
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.zip.Adler32
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class SsmPinnedWorkflowTest {
    @TempDir lateinit var temp: Path

    @Test
    fun `bundled catalog exposes pinned SSM registration and bundled job counts`() {
        assertSame(SsmPinnedWorkflow, BundledWorkflows.resolveExplicit(SSM_REGISTRATION_ID))
        assertSame(SsmPinnedWorkflow, BundledWorkflows.defaultFor(SSM_PACKAGE_NAME))
        assertEquals(SSM_SIGNER_POLICY_ID, SsmPinnedWorkflow.policyId)
        assertEquals(SSM_PACKAGE_NAME, SsmPinnedWorkflow.packageName)
        assertEquals(SSM_VERSION_NAME, SsmPinnedWorkflow.versionName)
        assertEquals(null, BundledWorkflows.defaultFor("com.example.other"))
        assertEquals(null, BundledWorkflows.resolveExplicit("store-portable-native-v2"))
        assertEquals(PortableSpecs.Resolution.Pinned, PortableSpecs.resolve(SSM_REGISTRATION_ID))
        assertEquals(PortableSpecs.Resolution.Pinned, PortableSpecs.resolve("store-pinned-1.26.0"))

        val spec = loadBundledSsmSpec()
        val jobs = dev.rea.morphe.patches.common.SsmWorkflow.jobs(spec, "c".repeat(40))
        val dex = jobs.first() as DexPatchJob
        assertEquals("classes.dex", dex.entry)
        assertEquals(spec.certificateReference, dex.certificateReference)
        assertEquals("c".repeat(40), dex.certificateSha1)
        assertEquals(91, dex.targets.sumOf { it.sites.size } + 1)
        val native = jobs.drop(1).filterIsInstance<ElfPatchJob>()
        assertEquals(12, native.size)
        assertEquals(32, native.sumOf { it.sites.size })
    }

    @Test
    fun `ssm manifest edit applies every bundled rule and independent readback validates`() {
        val spec = loadBundledSsmSpec()
        val manifest = spec.manifest
        val input = ssmManifest(manifest, spec.packageName, spec.versionName, 910)
        val before = BinaryManifest.inspect(input)
        val (operation, postconditions) = ManifestEditor.edit(input, SsmManifestEdit(spec, bumpVersionCode = true))
        postconditions.validate(operation.bytes)
        val after = BinaryManifest.inspect(operation.bytes)

        assertEquals(ManifestMetadata(spec.packageName, spec.versionName, manifest.inPlaceVersionCode), after.metadata)
        val decoy = XmlName(null, manifest.decoyAttributeName)
        assertTrue(after.nodes.none { decoy in it.attributes })
        val permissions = after.nodes.filter { it.name == XmlName(null, "uses-permission") }
            .mapNotNull { it.attributes[XmlName(BinaryManifest.ANDROID_NS, "name")]?.text }
        assertEquals(listOf("android.permission.KEEP"), permissions)
        val services = after.nodes.filter { it.name == XmlName(null, "service") }
            .mapNotNull { it.attributes[XmlName(BinaryManifest.ANDROID_NS, "name")]?.text }
        assertEquals(listOf("com.example.KeepService"), services)
        assertTrue(after.strings.none { it in manifest.scrubStrings })

        val root = after.nodes[0]
        assertAttr(root, FrameworkAttribute.VERSION_CODE, manifest.inPlaceVersionCode, null)
        assertAttr(root, FrameworkAttribute.COMPILE_SDK, manifest.compileSdkVersion, null)
        assertAttr(root, FrameworkAttribute.COMPILE_SDK_CODENAME, null, manifest.compileSdkVersionCodename)
        assertAttr(root, FrameworkAttribute.VERSION_NAME, null, spec.versionName)
        val platformCode = root.attributes.getValue(XmlName(null, "platformBuildVersionCode"))
        assertEquals(XmlValue(0x10, manifest.platformBuildVersionCode, null, 0), platformCode)
        val platformName = root.attributes.getValue(XmlName(null, "platformBuildVersionName"))
        assertEquals(XmlValue(0x10, manifest.platformBuildVersionName, null, 0), platformName)
        val packageAttr = root.attributes.getValue(XmlName(null, "package"))
        assertEquals(XmlValue(3, 0, spec.packageName, 0), packageAttr)

        val sdk = after.nodes.single { it.depth == 1 && it.name == XmlName(null, "uses-sdk") }
        assertAttr(sdk, FrameworkAttribute.MIN_SDK, 21, null)
        assertAttr(sdk, FrameworkAttribute.TARGET_SDK, manifest.targetSdkVersion, null)

        val app = after.nodes.single { it.depth == 1 && it.name == XmlName(null, "application") }
        assertAttr(app, FrameworkAttribute.NAME, null, manifest.applicationClassTo)
        assertEquals("Synthetic SSM", app.attributes.getValue(XmlName(BinaryManifest.ANDROID_NS, "label")).text)
        assertEquals(0x01010001, app.attributes.getValue(XmlName(BinaryManifest.ANDROID_NS, "label")).resourceId)
        assertEquals("keep-value", app.attributes.getValue(XmlName(null, "keep")).text)
        val activity = after.nodes.single { it.name == XmlName(null, "activity") }
        assertEquals("com.example.KeepActivity",
            activity.attributes.getValue(XmlName(BinaryManifest.ANDROID_NS, "name")).text)
        assertEquals(1, activity.attributes.getValue(XmlName(BinaryManifest.ANDROID_NS, "exported")).data)
        assertEquals(0x01010010, activity.attributes.getValue(XmlName(BinaryManifest.ANDROID_NS, "exported")).resourceId)

        assertEquals(7, after.nodes.size)
        assertThrows(IllegalArgumentException::class.java) { postconditions.validate(input) }
        val noBump = ManifestEditor.edit(input, SsmManifestEdit(spec, bumpVersionCode = false)).first
        assertEquals(910, BinaryManifest.inspect(noBump.bytes).metadata.versionCode)
        assertThrows(IllegalArgumentException::class.java) { postconditions.validate(noBump.bytes) }
        val otherExpectations = ManifestEditor.edit(
            input,
            SsmManifestEdit(spec.copy(manifest = manifest.copy(targetSdkVersion = 29)), bumpVersionCode = true),
        ).second
        assertThrows(IllegalArgumentException::class.java) { otherExpectations.validate(operation.bytes) }
    }

    @Test
    fun `ssm manifest edit rejects mismatched identity framework IDs and missing rules`() {
        val spec = ssmDesktopSpec()
        val manifest = spec.manifest
        val valid = ssmManifest(manifest, spec.packageName, spec.versionName, 910)
        ManifestEditor.edit(valid, SsmManifestEdit(spec, true))

        val mutatedSpecs = listOf(
            spec.copy(packageName = "com.example.other"),
            spec.copy(versionName = "1.0.0"),
            spec.copy(manifest = manifest.copy(removedPermissions = manifest.removedPermissions + "android.permission.ABSENT")),
            spec.copy(manifest = manifest.copy(removedServices = setOf("com.example.AbsentService"))),
            spec.copy(manifest = manifest.copy(applicationClassFrom = "com.example.OtherOld")),
            spec.copy(manifest = manifest.copy(scrubStrings = manifest.scrubStrings + "keep-value")),
        )
        for (mutated in mutatedSpecs) {
            assertThrows(IllegalArgumentException::class.java) {
                ManifestEditor.edit(ssmManifest(manifest, spec.packageName, spec.versionName, 910), SsmManifestEdit(mutated, true))
            }
        }
        val mismapped = ssmManifest(manifest, spec.packageName, spec.versionName, 910,
            frameworkIds = mapOf("compileSdkVersion" to 0x01010001))
        assertThrows(InvalidManifestResourceMapping::class.java) {
            ManifestEditor.edit(mismapped, SsmManifestEdit(spec, true))
        }
        val mismappedName = ssmManifest(manifest, spec.packageName, spec.versionName, 910,
            frameworkIds = mapOf("name" to 0x01010572))
        assertThrows(InvalidManifestResourceMapping::class.java) {
            ManifestEditor.edit(mismappedName, SsmManifestEdit(spec, true))
        }
    }

    @Test
    fun `ssm adapter plans add replace delete and manifest operations from authorized snapshot`() {
        val spec = ssmDesktopSpec()
        val outputSigner = fixtureSigner(81, ec = true)
        val certSha1 = sha1(outputSigner.certificates.single().encoded)
        val innerDex = publicationDex(certSha1).bytes
        val inner2 = publicationDex("f".repeat(40)).bytes
        val addon = bundledAddonDex()
        val db = ssmDbDatFixture(mapOf("classes.dex" to innerDex, "classes2.dex" to inner2), spec.dbDat)
        val elf = syntheticElf(SyntheticElf(183, true, "ff4305d1", false), "fixture_symbol")
        val stub = "outer packer stub".encodeToByteArray()
        val manifest = ssmManifest(spec.manifest, spec.packageName, spec.versionName, 910)
        val entries = linkedMapOf(
            "AndroidManifest.xml" to manifest,
            "classes.dex" to stub,
            spec.dbDat.entry to db.dbDat,
            spec.dbDat.packerLibrary to db.packerLibrary,
            SSM_TEST_ELF_ENTRY to elf,
            SSM_TEST_PACKER_ASSET to byteArrayOf(1, 2, 3),
            SSM_TEST_UNRELATED_ENTRY to byteArrayOf(4, 5, 6),
        )
        val signer = fixtureSigner(20)
        val snapshot = authorizeSsm(buildSsmApk("plan", entries, 20, signer), signer)
        val work = prepareSsmPinnedWork(spec, snapshot, certSha1, bumpVersionCode = true)
        assertEquals(setOf("classes.dex", SSM_TEST_ELF_ENTRY), work.jobs.map { it.entry }.toSet())
        val dexJob = work.jobs.first { it is DexPatchJob } as DexPatchJob
        assertEquals(spec.certificateReference, dexJob.certificateReference)
        assertEquals(certSha1, dexJob.certificateSha1)
        assertEquals(sha256(stub), work.outerInputDigests.getValue("classes.dex"))
        val transactionInputs = checkNotNull(work.transactionInputs)
        assertEquals(setOf("classes.dex", SSM_TEST_ELF_ENTRY), transactionInputs.keys)
        assertArrayEquals(innerDex, transactionInputs.getValue("classes.dex"))
        assertArrayEquals(elf, transactionInputs.getValue(SSM_TEST_ELF_ENTRY))
        val operations = work.otherOperations.associateBy { it.entry }
        assertEquals(setOf("classes2.dex", "classes3.dex") + spec.deletedEntries, operations.keys)
        val class2 = operations.getValue("classes2.dex") as AddOuter
        assertArrayEquals(inner2, class2.bytes)
        assertEquals(sha256(inner2), class2.digest)
        val class3 = operations.getValue("classes3.dex") as AddOuter
        assertArrayEquals(addon, class3.bytes)
        assertTrue(spec.deletedEntries.all { operations[it] is DeleteOuter })
        assertTrue(work.manifestEdit is SsmManifestEdit)

        val withExisting = entries + ("classes2.dex" to byteArrayOf(9, 9, 9)) +
            ("classes3.dex" to byteArrayOf(8, 8, 8))
        val existingSigner = fixtureSigner(21)
        val snapshotExisting = authorizeSsm(buildSsmApk("existing", withExisting, 21, existingSigner), existingSigner)
        val existingWork = prepareSsmPinnedWork(spec, snapshotExisting, certSha1, bumpVersionCode = true)
        val existingOps = existingWork.otherOperations.associateBy { it.entry }
        assertEquals(sha256(byteArrayOf(9, 9, 9)), (existingOps.getValue("classes2.dex") as ReplaceOuter).expectedOuterInputDigestSha256)
        assertEquals(sha256(byteArrayOf(8, 8, 8)), (existingOps.getValue("classes3.dex") as ReplaceOuter).expectedOuterInputDigestSha256)

        val protected = spec.copy(deletedEntries = spec.deletedEntries + "classes3.dex")
        assertThrows(IllegalArgumentException::class.java) {
            prepareSsmPinnedWork(protected, snapshot, certSha1, bumpVersionCode = true)
        }
    }

    @Test
    fun `ssm adapter publishes patched inner dex addon native library and manifest through pipeline`() {
        StageScratch.create(temp).use { scratch ->
            val spec = ssmDesktopSpec()
            val inputSigner = fixtureSigner(82)
            val outputSigner = fixtureSigner(83, ec = true)
            val outputKeySha1 = sha1(outputSigner.certificates.single().encoded)
            val key = temp.resolve("ssm-output.p12")
            writeKeystore(key, outputSigner)
            val passwordFile = Files.createFile(temp.resolve("password"), TrustedStagingLocation.ownerFile)
            Files.writeString(passwordFile, "fixture-password\n")

            val innerDex = publicationDex(outputKeySha1).bytes
            val inner2 = publicationDex("f".repeat(40)).bytes
            val addon = bundledAddonDex()
            val db = ssmDbDatFixture(mapOf("classes.dex" to innerDex, "classes2.dex" to inner2), spec.dbDat)
            val elf = syntheticElf(SyntheticElf(183, true, "ff4305d1", false), "fixture_symbol")
            val stub = "outer packer stub".encodeToByteArray()
            val originalManifest = ssmManifest(spec.manifest, spec.packageName, spec.versionName, 910)
            val entries = linkedMapOf(
                "AndroidManifest.xml" to originalManifest,
                "classes.dex" to stub,
                spec.dbDat.entry to db.dbDat,
                spec.dbDat.packerLibrary to db.packerLibrary,
                SSM_TEST_ELF_ENTRY to elf,
                SSM_TEST_PACKER_ASSET to byteArrayOf(1, 2, 3),
                SSM_TEST_UNRELATED_ENTRY to byteArrayOf(4, 5, 6),
            )
            val apk = buildSsmApk("publish", entries, 30, inputSigner, scratch.path)
            val request = PatchRequest(
                apk = apk,
                output = scratch.path.resolve("ssm-output.apk"),
                snapshot = sha256(Files.readAllBytes(apk)),
                expectedCerts = setOf(sha256(inputSigner.certificates.single().encoded)),
                keystore = key,
                alias = "fixture",
                passwordFile = passwordFile,
                specId = SSM_REGISTRATION_ID,
                allowUnverifiedVersion = false,
                noBumpVersionCode = false,
                dryRun = false,
            )
            val workflow = ssmWorkflow(spec)
            val report = PatchPublication.execute(request, workflow)
            assertTrue(report.published)
            assertFalse(report.cleanupWarning || report.durabilityWarning)
            assertEquals(GuaranteeScope.HOST_ATOMIC_PUBLICATION, report.hostScope)
            val output = ApkVerifierHost.verifyOutput(request.output,
                OutputSigningKey.load(key, "fixture", passwordFile))
            assertEquals(setOf("V2", "V3"), output.evidence.schemes.keys)
            val zip = output.zip
            assertTrue("classes.dex" in zip.records)
            assertTrue("classes2.dex" in zip.records)
            assertTrue("classes3.dex" in zip.records)
            assertFalse(spec.dbDat.packerLibrary in zip.records)
            assertFalse(SSM_TEST_PACKER_ASSET in zip.records)
            assertTrue(spec.dbDat.entry in zip.records)
            assertArrayEquals(byteArrayOf(4, 5, 6), zip.readEntry(SSM_TEST_UNRELATED_ENTRY, 16))
            assertArrayEquals(inner2, zip.readEntry("classes2.dex", inner2.size.toLong()))
            assertArrayEquals(addon, zip.readEntry("classes3.dex", addon.size.toLong()))

            val patchedDex = zip.readEntry("classes.dex", innerDex.size.toLong())
            assertFalse(patchedDex.contentEquals(stub))
            assertTrue(DexPatcher.isValid(patchedDex))
            val fixture = publicationDex(outputKeySha1)
            assertEquals("1a00%02x00".format(fixture.certIndex),
                patchedDex.copyOfRange(fixture.instructions, fixture.instructions + 4).toHexString())
            assertEquals("07000e00",
                patchedDex.copyOfRange(fixture.instructions + 14, fixture.instructions + 18).toHexString())
            assertDexChecksums(patchedDex)

            val patchedElf = zip.readEntry(SSM_TEST_ELF_ENTRY, elf.size.toLong())
            assertEquals("c0035fd6", patchedElf.copyOfRange(128, 132).toHexString())
            val manifest = BinaryManifest.inspect(zip.readEntry("AndroidManifest.xml", 4096))
            assertEquals(ManifestMetadata(spec.packageName, spec.versionName, spec.manifest.inPlaceVersionCode),
                manifest.metadata)
            assertEquals("com.sktelecom.ssm.MainApplication",
                manifest.nodes.single { it.depth == 1 && it.name == XmlName(null, "application") }
                    .attributes.getValue(XmlName(BinaryManifest.ANDROID_NS, "name")).text)
            assertTrue(manifest.nodes.none { XmlName(null, "android:name") in it.attributes })
            assertTrue(manifest.strings.none { it in spec.manifest.scrubStrings })

            val dryOutput = scratch.path.resolve("ssm-dry.apk")
            val dry = PatchPublication.execute(request.copy(output = dryOutput, dryRun = true), workflow)
            assertFalse(dry.published)
            assertFalse(Files.exists(dryOutput))
        }
    }

    @Test
    fun `ssm adapter rejects missing and duplicate output certificate strings before publication`() {
        StageScratch.create(temp).use { scratch ->
            val spec = ssmDesktopSpec()
            val inputSigner = fixtureSigner(84)
            val outputSigner = fixtureSigner(85, ec = true)
            val outputKeySha1 = sha1(outputSigner.certificates.single().encoded)
            val key = temp.resolve("ssm-bad.p12")
            writeKeystore(key, outputSigner)
            val passwordFile = Files.createFile(temp.resolve("password"), TrustedStagingLocation.ownerFile)
            Files.writeString(passwordFile, "fixture-password\n")
            val elf = syntheticElf(SyntheticElf(183, true, "ff4305d1", false), "fixture_symbol")
            val workflow = ssmWorkflow(spec)

            for ((name, innerDex) in listOf(
                "missing" to publicationDex("f".repeat(40)).bytes,
                "duplicate" to publicationDex(outputKeySha1, duplicateCertificate = true).bytes,
            )) {
                val db = ssmDbDatFixture(
                    mapOf("classes.dex" to innerDex, "classes2.dex" to publicationDex("e".repeat(40)).bytes),
                    spec.dbDat,
                )
                val entries = linkedMapOf(
                    "AndroidManifest.xml" to ssmManifest(spec.manifest, spec.packageName, spec.versionName, 910),
                    "classes.dex" to "stub".encodeToByteArray(),
                    spec.dbDat.entry to db.dbDat,
                    spec.dbDat.packerLibrary to db.packerLibrary,
                    SSM_TEST_ELF_ENTRY to elf,
                    SSM_TEST_PACKER_ASSET to byteArrayOf(1),
                )
                val apk = buildSsmApk(name, entries, 40 + name.length, inputSigner, scratch.path)
                val output = scratch.path.resolve("$name-output.apk")
                val request = PatchRequest(
                    apk, output, sha256(Files.readAllBytes(apk)),
                    setOf(sha256(inputSigner.certificates.single().encoded)), key, "fixture", passwordFile,
                    SSM_REGISTRATION_ID, false, false, false,
                )
                val failure = assertThrows(PatchFailure::class.java) {
                    PatchPublication.execute(request, workflow)
                }
                assertEquals(PatchError.WORKFLOW, failure.error)
                assertFalse(Files.exists(output))
                val cli = invokeCli("patch", "--apk", apk.toString(), "--output", output.toString(),
                    "--snapshot-sha256", sha256(Files.readAllBytes(apk)),
                    "--expected-cert-sha256", sha256(inputSigner.certificates.single().encoded),
                    "--keystore", key.toString(), "--key-alias", "fixture",
                    "--store-password-file", passwordFile.toString(), workflow = workflow)
                assertEquals(CliResult(4, "", "ERROR patch planning or rewrite failed\n"), cli)
                assertFalse(Files.exists(output))
            }
        }
    }

    @Test
    fun `ssm cli rejects wrong package trust without exposing certificate details`() {
        StageScratch.create(temp).use { scratch ->
            val spec = ssmDesktopSpec()
            val inputSigner = fixtureSigner(86)
            val outputSigner = fixtureSigner(87)
            val key = temp.resolve("ssm-trust.p12")
            writeKeystore(key, outputSigner)
            val passwordFile = Files.createFile(temp.resolve("password"), TrustedStagingLocation.ownerFile)
            Files.writeString(passwordFile, "fixture-password\n")
            val db = ssmDbDatFixture(
                mapOf("classes.dex" to publicationDex("f".repeat(40)).bytes,
                    "classes2.dex" to publicationDex("e".repeat(40)).bytes),
                spec.dbDat,
            )
            val entries = linkedMapOf(
                "AndroidManifest.xml" to ssmManifest(spec.manifest, "com.example.other", spec.versionName, 910),
                "classes.dex" to "stub".encodeToByteArray(),
                spec.dbDat.entry to db.dbDat,
                spec.dbDat.packerLibrary to db.packerLibrary,
                SSM_TEST_ELF_ENTRY to syntheticElf(SyntheticElf(183, true, "ff4305d1", false), "fixture_symbol"),
                SSM_TEST_PACKER_ASSET to byteArrayOf(1),
            )
            val apk = buildSsmApk("trust", entries, 55, inputSigner, scratch.path)
            val output = scratch.path.resolve("trust-output.apk")
            val result = invokeCli("patch", "--apk", apk.toString(), "--output", output.toString(),
                "--snapshot-sha256", sha256(Files.readAllBytes(apk)),
                "--expected-cert-sha256", sha256(inputSigner.certificates.single().encoded),
                "--keystore", key.toString(), "--key-alias", "fixture",
                "--store-password-file", passwordFile.toString(), workflow = ssmWorkflow(spec))
            assertEquals(CliResult(3, "", "ERROR signer authorization failed\n"), result)
            assertFalse(Files.exists(output))
        }
    }

    private fun ssmWorkflow(spec: SsmSpec): PinnedPatchWorkflow = object : PinnedPatchWorkflow {
        override val policyId = SSM_SIGNER_POLICY_ID
        override val packageName = SSM_PACKAGE_NAME
        override val versionName = SSM_VERSION_NAME
        override fun prepare(source: AuthorizedSnapshot, outputCertificateSha1: String, bumpVersionCode: Boolean) =
            prepareSsmPinnedWork(spec, source, outputCertificateSha1, bumpVersionCode)
    }

    private fun authorizeSsm(apk: Path, signer: com.android.apksig.ApkSigner.SignerConfig): AuthorizedSnapshot {
        val verified = ApkVerifierHost.verify(apk)
        return SignerTrust.authorize(
            verified,
            SignerPolicy(SSM_SIGNER_POLICY_ID, SSM_PACKAGE_NAME,
                setOf(sha256(signer.certificates.single().encoded)))
        )
    }

    private fun buildSsmApk(
        name: String,
        entries: Map<String, ByteArray>,
        serial: Int,
        signer: com.android.apksig.ApkSigner.SignerConfig = fixtureSigner(serial.toLong()),
        dir: Path = temp,
    ): Path {
        val unsigned = dir.resolve("$name-unsigned.apk")
        writeApk(unsigned, entries)
        return signApk(unsigned, dir.resolve("$name.apk"), listOf(signer), v3 = true)
    }

    private fun assertAttr(node: XmlNode, attribute: FrameworkAttribute, intValue: Int?, text: String?) {
        val value = node.attributes.getValue(attribute.xmlName)
        assertEquals(attribute.id, value.resourceId)
        if (intValue != null) {
            assertEquals(0x10, value.type)
            assertEquals(intValue, value.data)
        } else {
            assertEquals(3, value.type)
            assertEquals(text, value.text)
        }
    }

    private fun assertDexChecksums(dex: ByteArray) {
        assertEquals(sha1(dex.copyOfRange(32, dex.size)), dex.copyOfRange(12, 32).toHexString())
        assertEquals(Adler32().apply { update(dex, 12, dex.size - 12) }.value.toInt(),
            ByteBuffer.wrap(dex).order(LITTLE_ENDIAN).getInt(8))
    }

    private fun sha1(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-1").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun bundledAddonDex(): ByteArray =
        checkNotNull(SsmPinnedWorkflow::class.java.classLoader?.getResourceAsStream("ssm/classes3.dex"))
            .use { it.readBytes() }

    private fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it) }
}
