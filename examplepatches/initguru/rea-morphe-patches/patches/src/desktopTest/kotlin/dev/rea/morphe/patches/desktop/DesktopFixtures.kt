package dev.rea.morphe.patches.desktop

import com.android.apksig.ApkSigner
import com.android.apksig.DefaultApkSignerEngine
import com.android.apksig.KeyConfig
import com.android.apksig.SigningCertificateLineage
import com.android.apksig.apk.ApkUtils
import com.android.apksig.util.DataSources
import dev.rea.morphe.patches.desktop.cli.runCli
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.time.Instant
import java.util.Date
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder

internal data class CliResult(val status: Int, val out: String, val err: String)

internal fun invokeCli(
    vararg args: String, workflow: PinnedPatchWorkflow? = null, checks: PublicationChecks = PublicationChecks(),
): CliResult {
    val out = ByteArrayOutputStream()
    val err = ByteArrayOutputStream()
    val status = PrintStream(out, true, Charsets.UTF_8).use { stdout ->
        PrintStream(err, true, Charsets.UTF_8).use { stderr -> runCli(arrayOf(*args), stdout, stderr, workflow, checks) }
    }
    return CliResult(status, out.toString(Charsets.UTF_8).replace("\r\n", "\n"),
        err.toString(Charsets.UTF_8).replace("\r\n", "\n"))
}

internal fun fixtureManifest(
    packageName: String = "dev.rea.fixture",
    versionName: String = "1.2.3",
    versionCode: Int = 42,
    versionNameId: Int = 0x0101021c,
    versionNameType: Int = 3,
    emptyStyleSection: Boolean = false,
    longStringAliases: Int = 0,
    publishing: Boolean = false,
    minSdkId: Int = 0x0101020c,
): ByteArray {
    require(!publishing || longStringAliases == 0)
    val initialStrings = listOf(
        "versionCode", "versionName", "manifest", "package", packageName,
        versionName, "android", "http://schemas.android.com/apk/res/android",
    ) + if (longStringAliases > 0) listOf("a".repeat(4096)) else if (publishing) listOf(
        "name", "minSdkVersion", "application", "android:name", "synthetic.decoy", "synthetic.Old",
        "uses-permission", "synthetic.permission.REMOVE", "service", "synthetic.RemoveService",
        "uses-sdk", "keep", "keep-value",
    ) else emptyList()
    val stringOrder = if (publishing) listOf(0, 1, 8, 9, 2, 3, 4, 5, 6, 7) + (10 until initialStrings.size)
        else initialStrings.indices.toList()
    val strings = stringOrder.map(initialStrings::get)
    fun index(original: Int): Int = if (original < 0) original else stringOrder.indexOf(original)
    val b = ByteBuffer.allocate(2048 + if (longStringAliases > 0) 4096 + longStringAliases * 32 else 0)
        .order(LITTLE_ENDIAN)
    fun chunk(type: Int, header: Int, size: Int) {
        b.putShort(type.toShort()).putShort(header.toShort()).putInt(size)
    }
    fun node(type: Int, size: Int) {
        chunk(type, 16, size)
        b.putInt(1).putInt(-1)
    }
    fun attr(namespace: Int, name: Int, raw: Int, type: Int, value: Int) {
        b.putInt(index(namespace)).putInt(index(name)).putInt(index(raw)).putShort(8).put(0).put(type.toByte())
            .putInt(if (type == 3) index(value) else value)
    }
    chunk(3, 8, 0)
    val poolStart = b.position()
    chunk(1, 28, 0)
    val count = strings.size + longStringAliases
    b.putInt(count).putInt(0).putInt(0x100).putInt(28 + 4 * count).putInt(0)
    var offset = 0
    fun lengthBytes(length: Int) = if (length < 128) 1 else 2
    fun putLength(length: Int) {
        if (length >= 128) b.put((0x80 or (length shr 8)).toByte())
        b.put(length.toByte())
    }
    for (s in strings) {
        b.putInt(offset)
        offset += s.length + 2 * lengthBytes(s.length) + 1
    }
    repeat(longStringAliases) { b.putInt(b.getInt(b.position() - 4)) }
    for (s in strings) {
        putLength(s.length)
        putLength(s.length)
        b.put(s.encodeToByteArray()).put(0)
    }
    while (b.position() % 4 != 0) b.put(0)
    b.putInt(poolStart + 4, b.position() - poolStart)
    if (emptyStyleSection) b.putInt(poolStart + 24, b.position() - poolStart)
    chunk(0x180, 8, if (publishing) 24 else 16)
    b.putInt(0x0101021b).putInt(versionNameId)
    if (publishing) {
        b.putInt(0x01010003).putInt(minSdkId)
    }
    node(0x100, 24)
    b.putInt(index(6)).putInt(index(7))
    node(0x102, 96)
    b.putInt(-1).putInt(index(2)).putShort(20).putShort(20).putShort(3).putShort(0).putShort(0).putShort(0)
    attr(7, 0, -1, 0x10, versionCode)
    attr(7, 1, 5, versionNameType, 5)
    attr(-1, 3, 4, 3, 4)
    if (publishing) {
        fun start(name: Int, count: Int) {
            node(0x102, 36 + 20 * count)
            b.putInt(-1).putInt(index(name)).putShort(20).putShort(20).putShort(count.toShort())
                .putShort(0).putShort(0).putShort(0)
        }
        fun end(name: Int) { node(0x103, 24); b.putInt(-1).putInt(index(name)) }
        start(18, 1)
        attr(7, 9, -1, 0x10, 26)
        end(18)
        start(14, 1)
        attr(7, 8, 15, 3, 15)
        end(14)
        start(10, 3)
        attr(7, 8, 13, 3, 13)
        attr(-1, 11, 12, 3, 12)
        attr(-1, 19, 20, 3, 20)
        start(16, 1)
        attr(7, 8, 17, 3, 17)
        end(16)
        end(10)
    }
    repeat(longStringAliases) {
        node(0x104, 28)
        b.putInt(strings.size + it).putShort(8).put(0).put(3).putInt(strings.size + it)
    }
    node(0x103, 24)
    b.putInt(-1).putInt(index(2))
    node(0x101, 24)
    b.putInt(index(6)).putInt(index(7))
    return b.putInt(4, b.position()).array().copyOf(b.position())
}

internal fun writeApk(path: Path, entries: Map<String, ByteArray>): Path {
    ZipOutputStream(Files.newOutputStream(path)).use { zip ->
        for ((name, bytes) in entries) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(bytes)
            zip.closeEntry()
        }
    }
    return path
}

internal fun signApk(
    input: Path,
    output: Path,
    signers: List<ApkSigner.SignerConfig>,
    v2: Boolean = true,
    v3: Boolean = false,
    lineage: SigningCertificateLineage? = null,
): Path {
    ApkSigner.Builder(signers)
        .setInputApk(input.toFile()).setOutputApk(output.toFile())
        .setMinSdkVersion(26).setV1SigningEnabled(!v2 && !v3).setV2SigningEnabled(v2)
        .setV3SigningEnabled(v3).setV4SigningEnabled(false)
        .apply { if (lineage != null) setSigningCertificateLineage(lineage) }
        .build().sign()
    return output
}

// Sign raw sections to produce a valid hints-only APK without ApkSigner's pinlist generation.
internal fun signFixtureZipSections(input: Path, output: Path, signer: ApkSigner.SignerConfig): Path {
    val bytes = Files.readAllBytes(input)
    val source = DataSources.asDataSource(ByteBuffer.wrap(bytes))
    val zip = ApkUtils.findZipSections(source)
    val central = zip.zipCentralDirectoryOffset
    val eocd = zip.zipEndOfCentralDirectory
    val config = DefaultApkSignerEngine.SignerConfig.Builder("fixture", signer.keyConfig, signer.certificates).build()
    DefaultApkSignerEngine.Builder(listOf(config), 26).setV1SigningEnabled(false)
        .setV2SigningEnabled(true).setV3SigningEnabled(false).build().use { engine ->
            val block = engine.outputZipSections2(source.slice(0, central),
                source.slice(central, zip.zipCentralDirectorySizeBytes), DataSources.asDataSource(eocd.duplicate()))
            val padding = block.paddingSizeBeforeApkSigningBlock
            ApkUtils.setZipEocdCentralDirectoryOffset(eocd, central + padding + block.apkSigningBlock.size)
            Files.newOutputStream(output).use {
                it.write(bytes, 0, central.toInt())
                it.write(ByteArray(padding))
                it.write(block.apkSigningBlock)
                it.write(bytes, central.toInt(), zip.zipCentralDirectorySizeBytes.toInt())
                it.write(ByteArray(eocd.remaining()).also(eocd::get))
            }
            block.done()
            engine.outputDone()
        }
    return output
}

internal fun fixtureSigner(serial: Long, ec: Boolean = false): ApkSigner.SignerConfig {
    val keys = KeyPairGenerator.getInstance(if (ec) "EC" else "RSA")
        .apply { initialize(if (ec) 256 else 2048) }.generateKeyPair()
    val name = X500Name("CN=Desktop fixture $serial")
    val certificate = JcaX509v3CertificateBuilder(
        name, BigInteger.valueOf(serial), Date.from(Instant.parse("2020-01-01T00:00:00Z")),
        Date.from(Instant.parse("2100-01-01T00:00:00Z")), name, keys.public,
    ).build(JcaContentSignerBuilder(if (ec) "SHA256withECDSA" else "SHA256withRSA").build(keys.private))
    return ApkSigner.SignerConfig.Builder(
        "fixture$serial", KeyConfig.Jca(keys.private),
        listOf(JcaX509CertificateConverter().getCertificate(certificate)),
    ).build()
}

internal fun sha256(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()

fun main(args: Array<String>) {
    val directory = Files.createDirectories(Path.of(args.single()))
    val unsigned = Files.createTempFile(directory, "unsigned-", ".apk")
    val signer = fixtureSigner(1)
    try {
        writeApk(unsigned, mapOf("AndroidManifest.xml" to fixtureManifest()))
        signApk(unsigned, directory.resolve("launcher.apk"), listOf(signer), v3 = true)
        writeApk(unsigned, storeFixtureEntries())
        signApk(unsigned, directory.resolve("store.apk"), listOf(signer))
        writeApk(unsigned, mapOf("payload.bin" to byteArrayOf(1)))
        signApk(unsigned, directory.resolve("missing-manifest.apk"), listOf(signer))
        writeApk(unsigned, storeFixtureEntries() + ("pinlist.meta" to ByteArray(8)))
        signFixtureZipSections(unsigned, directory.resolve("pinned.apk"), signer)
        writeApk(unsigned, storeFixtureEntries())
        ApkSigner.Builder(listOf(signer)).setInputApk(unsigned.toFile())
            .setOutputApk(directory.resolve("stamped.apk").toFile()).setSourceStampSignerConfig(signer)
            .setMinSdkVersion(26).setV1SigningEnabled(false).setV2SigningEnabled(true)
            .setV3SigningEnabled(false).setV4SigningEnabled(false).build().sign()
        Files.writeString(directory.resolve("store.cert"), sha256(signer.certificates.single().encoded))
        writeKeystore(directory.resolve("launcher-fixture.p12"), signer)
    } finally {
        Files.delete(unsigned)
    }
}

internal fun storeFixtureEntries(versionName: String = "1.26.0", versionCode: Int = 1260): Map<String, ByteArray> =
    mapOf("AndroidManifest.xml" to fixtureManifest("com.skhy.store", versionName, versionCode)) + storeElfEntries()

private fun storeElfEntries(): Map<String, ByteArray> = linkedMapOf(
    "lib/arm64-v8a/libsecurity-checker-lib.so" to syntheticElf(SyntheticElf(183, true, "ff4305d1", false)),
    "lib/armeabi-v7a/libsecurity-checker-lib.so" to syntheticElf(SyntheticElf(40, false, "f0b5", true)),
    "lib/x86/libsecurity-checker-lib.so" to syntheticElf(SyntheticElf(3, false, "55", false)),
    "lib/x86_64/libsecurity-checker-lib.so" to syntheticElf(SyntheticElf(62, true, "55", false)),
)

internal data class SyntheticElf(
    val machine: Int,
    val wide: Boolean,
    val originalHex: String,
    val thumbBit: Boolean,
)

internal fun syntheticElf(spec: SyntheticElf, symbol: String = "Java_com_skhy_common_util_Y_cs"): ByteArray {
    val original = spec.originalHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    val headerSize = if (spec.wide) 64 else 52
    val programHeaderSize = if (spec.wide) 56 else 32
    val sectionHeaderSize = if (spec.wide) 64 else 40
    val symbolSize = if (spec.wide) 24 else 16
    val textOffset = align(headerSize + programHeaderSize, 16)
    val textSize = 32
    val textAddress = 0x1000L
    val symbolName = symbol.toByteArray(Charsets.US_ASCII)
    val dynstr = byteArrayOf(0) + symbolName + byteArrayOf(0)
    val dynsymOffset = align(textOffset + textSize, 16)
    val dynsymSize = symbolSize * 2
    val dynstrOffset = align(dynsymOffset + dynsymSize, 8)
    val commentOffset = align(dynstrOffset + dynstr.size, 16)
    val commentSize = 16
    val shstrtabNames = listOf(".text", ".dynsym", ".dynstr", ".comment", ".shstrtab")
    val shstrtab = buildList {
        add(0.toByte())
        for (name in shstrtabNames) {
            addAll(name.toByteArray(Charsets.US_ASCII).toList())
            add(0.toByte())
        }
    }.toByteArray()
    val shstrtabOffset = align(commentOffset + commentSize, 8)
    val sectionTableOffset = align(shstrtabOffset + shstrtab.size, 8)
    val sectionCount = 6
    val data = ByteArray(sectionTableOffset + sectionCount * sectionHeaderSize)

    data[0] = 0x7f
    data[1] = 'E'.code.toByte()
    data[2] = 'L'.code.toByte()
    data[3] = 'F'.code.toByte()
    data[4] = if (spec.wide) 2 else 1
    data[5] = 1
    data[6] = 1
    putU16(data, 16, 3)
    putU16(data, 18, spec.machine)
    putU32(data, 20, 1)
    putUnsigned(data, if (spec.wide) 32 else 28, headerSize.toLong(), spec.wide)
    putUnsigned(data, if (spec.wide) 40 else 32, sectionTableOffset.toLong(), spec.wide)
    putU16(data, if (spec.wide) 52 else 40, headerSize)
    putU16(data, if (spec.wide) 54 else 42, programHeaderSize)
    putU16(data, if (spec.wide) 56 else 44, 1)
    putU16(data, if (spec.wide) 58 else 46, sectionHeaderSize)
    putU16(data, if (spec.wide) 60 else 48, sectionCount)
    putU16(data, if (spec.wide) 62 else 50, 5)

    val ph = headerSize
    putU32(data, ph, 1)
    if (spec.wide) {
        putU32(data, ph + 4, 5)
        putU64(data, ph + 8, textOffset.toLong())
        putU64(data, ph + 16, textAddress)
        putU64(data, ph + 32, textSize.toLong())
        putU64(data, ph + 40, textSize.toLong())
        putU64(data, ph + 48, 16)
    } else {
        putU32(data, ph + 4, textOffset.toLong())
        putU32(data, ph + 8, textAddress)
        putU32(data, ph + 12, textAddress)
        putU32(data, ph + 16, textSize.toLong())
        putU32(data, ph + 20, textSize.toLong())
        putU32(data, ph + 24, 5)
        putU32(data, ph + 28, 16)
    }

    original.copyInto(data, textOffset)
    for (i in textOffset + original.size until textOffset + textSize) data[i] = 0x90.toByte()

    val sym = dynsymOffset + symbolSize
    val symbolValue = if (spec.thumbBit) textAddress + 1 else textAddress
    if (spec.wide) {
        putU32(data, sym, 1)
        data[sym + 4] = 0x12
        putU16(data, sym + 6, 1)
        putU64(data, sym + 8, symbolValue)
        putU64(data, sym + 16, textSize.toLong())
    } else {
        putU32(data, sym, 1)
        putU32(data, sym + 4, symbolValue)
        putU32(data, sym + 8, textSize.toLong())
        data[sym + 12] = 0x12
        putU16(data, sym + 14, 1)
    }
    dynstr.copyInto(data, dynstrOffset)
    shstrtab.copyInto(data, shstrtabOffset)

    var nameCursor = 1L
    val nameOffsets = LinkedHashMap<String, Long>()
    for (name in shstrtabNames) {
        nameOffsets[name] = nameCursor
        nameCursor += name.length + 1
    }
    fun section(
        index: Int,
        nameOffset: Long,
        type: Int,
        flags: Long,
        addr: Long,
        offset: Long,
        size: Long,
        link: Int,
        entrySize: Long,
    ) {
        val base = sectionTableOffset + index * sectionHeaderSize
        putU32(data, base, nameOffset)
        putU32(data, base + 4, type.toLong())
        if (spec.wide) {
            putU64(data, base + 8, flags)
            putU64(data, base + 16, addr)
            putU64(data, base + 24, offset)
            putU64(data, base + 32, size)
            putU32(data, base + 40, link.toLong())
            putU64(data, base + 56, entrySize)
        } else {
            putU32(data, base + 8, flags)
            putU32(data, base + 12, addr)
            putU32(data, base + 16, offset)
            putU32(data, base + 20, size)
            putU32(data, base + 24, link.toLong())
            putU32(data, base + 36, entrySize)
        }
    }
    section(1, nameOffsets.getValue(".text"), 1, 6, textAddress, textOffset.toLong(), textSize.toLong(), 0, 0)
    section(
        2, nameOffsets.getValue(".dynsym"), 11, 2, 0, dynsymOffset.toLong(),
        dynsymSize.toLong(), 3, symbolSize.toLong(),
    )
    section(
        3, nameOffsets.getValue(".dynstr"), 3, 2, 0, dynstrOffset.toLong(),
        dynstr.size.toLong(), 0, 0,
    )
    section(
        4, nameOffsets.getValue(".comment"), 1, 0, 0, commentOffset.toLong(),
        commentSize.toLong(), 0, 0,
    )
    section(
        5, nameOffsets.getValue(".shstrtab"), 3, 0, 0, shstrtabOffset.toLong(),
        shstrtab.size.toLong(), 0, 0,
    )
    return data
}

private fun align(value: Int, alignment: Int): Int = (value + alignment - 1) / alignment * alignment

private fun putU16(data: ByteArray, offset: Int, value: Int) {
    data[offset] = (value and 0xff).toByte()
    data[offset + 1] = ((value ushr 8) and 0xff).toByte()
}

private fun putU32(data: ByteArray, offset: Int, value: Long) {
    for (i in 0 until 4) data[offset + i] = ((value ushr (8 * i)) and 0xff).toByte()
}

private fun putU64(data: ByteArray, offset: Int, value: Long) {
    for (i in 0 until 8) data[offset + i] = ((value ushr (8 * i)) and 0xff).toByte()
}

private fun putUnsigned(data: ByteArray, offset: Int, value: Long, wide: Boolean) {
    if (wide) putU64(data, offset, value) else putU32(data, offset, value)
}
