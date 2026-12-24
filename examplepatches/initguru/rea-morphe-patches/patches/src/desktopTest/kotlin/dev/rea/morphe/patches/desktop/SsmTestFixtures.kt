package dev.rea.morphe.patches.desktop

import dev.rea.morphe.patches.common.AddonDexSpec
import dev.rea.morphe.patches.common.DbDatSpec
import dev.rea.morphe.patches.common.DexCertificateReferenceSpec
import dev.rea.morphe.patches.common.DexKey
import dev.rea.morphe.patches.common.DexMethodKey
import dev.rea.morphe.patches.common.ElfSiteSpec
import dev.rea.morphe.patches.common.ManifestSpec
import dev.rea.morphe.patches.common.NativeLibrarySpec
import dev.rea.morphe.patches.common.PinnedDexSite
import dev.rea.morphe.patches.common.PinnedDexTarget
import dev.rea.morphe.patches.common.SsmSpec
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

internal const val SSM_TEST_ELF_ENTRY = "lib/arm64-v8a/libfixture.so"
internal const val SSM_TEST_PACKER_ENTRY = "lib/arm64-v8a/libpacker.so"
internal const val SSM_TEST_PACKER_ASSET = "assets/packer-asset"
internal const val SSM_TEST_UNRELATED_ENTRY = "res/keep.xml"

internal fun ssmDesktopSpec(
    manifest: ManifestSpec = ssmManifestSpec(),
): SsmSpec = SsmSpec(
    schemaVersion = 1,
    packageName = "com.sktelecom.ssm",
    versionName = "5.5.14.2648",
    dbDat = DbDatSpec(
        entry = "assets/db.dat",
        packerLibrary = SSM_TEST_PACKER_ENTRY,
        blowfishOffset = 4,
        blowfishLength = 4168,
        blockHeaderSize = 40,
        hmacAlgorithm = "HmacSHA1",
        maskHex = "101112131415161718191a1b1c1d1e1f",
        keySeedHex = "00112233445566778899aabbccddeeff",
        hmacMessageHex = "0102030405060708090a0b0c0d0e0f10",
        innerDexNames = listOf("classes.dex", "classes2.dex"),
    ),
    targetDex = "classes.dex",
    dexTargets = listOf(PinnedDexTarget(
        id = "cert_signature",
        key = DexKey(DexMethodKey(DEX_OWNER, DEX_METHOD), "()V"),
        codeUnits = DEX_CODE_UNITS,
        registers = 1,
        sites = listOf(PinnedDexSite(14, "0000", "0700")),
    )),
    certificateReference = DexCertificateReferenceSpec(
        targetId = "cert_signature",
        relativeOffset = 0,
        originalHex = "00".repeat(14),
        shortOpcodeHex = "1a00",
        longOpcodeHex = "1b00",
        defaultCertificateSha1 = "0".repeat(40),
    ),
    addonDex = AddonDexSpec(resource = "ssm/classes3.dex", outputName = "classes3.dex"),
    nativePatches = listOf(NativeLibrarySpec(
        SSM_TEST_ELF_ENTRY,
        listOf(ElfSiteSpec("fixture_symbol", 128, "ff4305d1", "c0035fd6")),
    )),
    manifest = manifest,
    deletedEntries = listOf(SSM_TEST_PACKER_ASSET, SSM_TEST_PACKER_ENTRY),
    expectedDexSites = 2,
    expectedNativeSites = 1,
)

internal fun ssmManifestSpec(): ManifestSpec = ManifestSpec(
    applicationClassFrom = "com.app.luncher.LuncherApplication",
    applicationClassTo = "com.sktelecom.ssm.MainApplication",
    decoyAttributeName = "android:name",
    decoyLookupKey = ":android:name",
    removedPermissions = setOf("android.permission.REMOVE_A", "android.permission.REMOVE_B"),
    removedServices = setOf("com.example.RemoveService"),
    scrubStrings = setOf(
        "android.permission.REMOVE_A",
        "android.permission.REMOVE_B",
        "com.example.RemoveService",
        "android.permission.BIND_ACCESSIBILITY_SERVICE",
        "android.accessibilityservice.AccessibilityService",
        "android.accessibilityservice",
    ),
    compileSdkVersion = 30,
    compileSdkVersionCodename = "R",
    platformBuildVersionCode = 30,
    platformBuildVersionName = 11,
    targetSdkVersion = 30,
    inPlaceVersionCode = 9102648,
)

private data class AxmlAttr(
    val namespace: String?,
    val name: String,
    val type: Int,
    val text: String? = null,
    val data: Int = 0,
)

private class AxmlElement(val name: String) {
    val attributes = ArrayList<AxmlAttr>()
    val children = ArrayList<AxmlElement>()

    fun attr(name: String, value: String, namespace: String? = null) =
        apply { attributes += AxmlAttr(namespace, name, 3, text = value) }

    fun intAttr(name: String, value: Int, namespace: String? = null) =
        apply { attributes += AxmlAttr(namespace, name, 0x10, data = value) }

    fun child(name: String, block: AxmlElement.() -> Unit = {}): AxmlElement {
        val child = AxmlElement(name).apply(block)
        children += child
        return child
    }
}

internal fun ssmManifest(
    manifest: ManifestSpec = ssmManifestSpec(),
    packageName: String = "com.sktelecom.ssm",
    versionName: String = "5.5.14.2648",
    versionCode: Int = 910,
    frameworkIds: Map<String, Int> = emptyMap(),
): ByteArray {
    val ns = BinaryManifest.ANDROID_NS
    val root = AxmlElement("manifest").apply {
        intAttr("versionCode", versionCode, ns)
        attr("versionName", versionName, ns)
        intAttr("compileSdkVersion", 28, ns)
        attr("compileSdkVersionCodename", "9", ns)
        attr("package", packageName)
        intAttr("platformBuildVersionCode", 28)
        intAttr("platformBuildVersionName", 9)
        attr("android:name", "decoy-root")
    }
    root.child("uses-sdk") {
        intAttr("minSdkVersion", 21, ns)
        intAttr("targetSdkVersion", 28, ns)
    }
    root.child("uses-permission") {
        attr("name", "android.permission.KEEP", ns)
        attr("android:name", "decoy-keep-permission")
    }
    for (permission in manifest.removedPermissions) {
        root.child("uses-permission") {
            attr("name", permission, ns)
            attr("android:name", "decoy-removed-permission")
        }
    }
    val application = root.child("application") {
        attr("name", manifest.applicationClassFrom, ns)
        attr("android:name", "decoy-application")
        attr("label", "Synthetic SSM", ns)
        attr("keep", "keep-value")
    }
    application.child("activity") {
        attr("name", "com.example.KeepActivity", ns)
        attr("android:name", "decoy-activity")
        intAttr("exported", 1, ns)
    }
    application.child("service") {
        attr("name", "com.example.KeepService", ns)
        attr("android:name", "decoy-kept-service")
        intAttr("enabled", 1, ns)
    }
    application.child("provider") {
        attr("name", "com.example.KeepProvider", ns)
        attr("android:name", "decoy-provider")
    }
    val extraScrub = (manifest.scrubStrings - manifest.removedPermissions - manifest.removedServices).sorted()
    for ((serviceIndex, serviceName) in manifest.removedServices.sorted().withIndex()) {
        application.child("service") {
            attr("name", serviceName, ns)
            attr("android:name", "decoy-removed-service")
            attr("permission", extraScrub.firstOrNull() ?: "android.permission.BIND_ACCESSIBILITY_SERVICE", ns)
            child("intent-filter") {
                child("action") {
                    attr("name", extraScrub.getOrNull(1)
                        ?: "android.accessibilityservice.AccessibilityService", ns)
                }
                child("meta-data") {
                    attr("name", extraScrub.getOrNull(2) ?: "android.accessibilityservice", ns)
                }
            }
        }
        if (serviceIndex == 0) {
            for (index in 3 until extraScrub.size) {
                application.child("service") {
                    attr("name", serviceName, ns)
                    attr("android:name", extraScrub[index])
                }
            }
        }
    }
    if (manifest.removedServices.isEmpty()) {
        for (value in extraScrub) root.child("uses-permission") { attr("name", value, ns) }
    }

    val resourceIds = mapOf(
        "name" to 0x01010003,
        "label" to 0x01010001,
        "minSdkVersion" to 0x0101020c,
        "targetSdkVersion" to 0x01010270,
        "versionCode" to 0x0101021b,
        "versionName" to 0x0101021c,
        "compileSdkVersion" to 0x01010572,
        "compileSdkVersionCodename" to 0x01010573,
        "exported" to 0x01010010,
        "enabled" to 0x0101000e,
        "permission" to 0x01010006,
    ) + frameworkIds
    // AAPT puts resource-mapped attribute names first and sizes the resource map to
    // exactly that prefix; ARSCLib links string-pool entries to resource IDs by index.
    val mappedNames = LinkedHashSet<String>()
    fun collectMapped(element: AxmlElement) {
        for (attr in element.attributes) if (attr.name in resourceIds) mappedNames += attr.name
        for (child in element.children) collectMapped(child)
    }
    collectMapped(root)
    val strings = ArrayList<String>(mappedNames)
    val indices = HashMap<String, Int>().apply {
        for (name in mappedNames) put(name, strings.indexOf(name))
    }
    fun intern(value: String): Int = indices.getOrPut(value) {
        strings += value
        strings.size - 1
    }
    val ids = IntArray(mappedNames.size) { resourceIds.getValue(mappedNames.elementAt(it)) }
    val prefixIndex = intern("android")
    val uriIndex = intern(ns)
    fun collect(element: AxmlElement) {
        intern(element.name)
        for (attr in element.attributes) {
            attr.namespace?.let(::intern)
            intern(attr.name)
            attr.text?.let(::intern)
        }
        for (child in element.children) collect(child)
    }
    collect(root)

    val body = ByteArrayOutputStream()
    fun chunk(type: Int, header: Int, size: Int, block: ByteArrayOutputStream.() -> Unit) {
        val chunk = ByteArrayOutputStream()
        chunk.writeU16(type)
        chunk.writeU16(header)
        chunk.writeU32(size)
        chunk.writeU32(1)
        chunk.writeU32(-1)
        chunk.block()
        require(chunk.size() == size) { "chunk size mismatch" }
        body.write(chunk.toByteArray())
    }
    chunk(0x0100, 16, 24) {
        writeU32(prefixIndex)
        writeU32(uriIndex)
    }
    fun emit(element: AxmlElement, depth: Int) {
        val nameIndex = indices.getValue(element.name)
        val size = 16 + 20 + 20 * element.attributes.size
        chunk(0x0102, 16, size) {
            writeU32(-1)
            writeU32(nameIndex)
            writeU16(20)
            writeU16(20)
            writeU16(element.attributes.size)
            writeU16(0)
            writeU16(0)
            writeU16(0)
            for (attr in element.attributes) {
                writeU32(attr.namespace?.let(indices::getValue) ?: -1)
                writeU32(indices.getValue(attr.name))
                val raw = if (attr.type == 3) indices.getValue(attr.text!!) else -1
                writeU32(raw)
                writeU16(8)
                write(0)
                write(attr.type)
                writeU32(if (attr.type == 3) indices.getValue(attr.text!!) else attr.data)
            }
        }
        for (child in element.children) emit(child, depth + 1)
        chunk(0x0103, 16, 24) {
            writeU32(-1)
            writeU32(nameIndex)
        }
    }
    emit(root, 0)
    chunk(0x0101, 16, 24) {
        writeU32(prefixIndex)
        writeU32(uriIndex)
    }

    val poolData = ByteArrayOutputStream()
    val offsets = ArrayList<Int>(strings.size)
    for (value in strings) {
        offsets += poolData.size()
        val utf8 = value.toByteArray(Charsets.UTF_8)
        poolData.write(utf8.size)
        poolData.write(value.length)
        poolData.write(utf8)
        poolData.write(0)
    }
    while ((28 + 4 * strings.size + poolData.size()) % 4 != 0) poolData.write(0)
    val poolSize = 28 + 4 * strings.size + poolData.size()
    val output = ByteArrayOutputStream()
    output.writeU16(0x0003)
    output.writeU16(8)
    output.writeU32(0)
    output.writeU16(0x0001)
    output.writeU16(28)
    output.writeU32(poolSize)
    output.writeU32(strings.size)
    output.writeU32(0)
    output.writeU32(0x100)
    output.writeU32(28 + 4 * strings.size)
    output.writeU32(0)
    offsets.forEach(output::writeU32)
    output.write(poolData.toByteArray())
    output.writeU16(0x0180)
    output.writeU16(8)
    output.writeU32(8 + 4 * ids.size)
    ids.forEach(output::writeU32)
    output.write(body.toByteArray())
    val result = output.toByteArray()
    ByteBuffer.wrap(result).order(LITTLE_ENDIAN).putInt(4, result.size)
    return result
}

internal data class SsmDbFixture(
    val dbDat: ByteArray,
    val packerLibrary: ByteArray,
)

internal fun ssmDbDatFixture(
    innerDex: Map<String, ByteArray>,
    spec: DbDatSpec,
): SsmDbFixture {
    val zip = ByteArrayOutputStream()
    ZipOutputStream(zip).use { stream ->
        for ((name, bytes) in innerDex) {
            stream.putNextEntry(ZipEntry(name))
            stream.write(bytes)
            stream.closeEntry()
        }
    }
    val plaintext = Base64.getEncoder().withoutPadding()
        .encodeToString(zip.toByteArray()).toByteArray(Charsets.US_ASCII) + byteArrayOf(0)
    val mask = parseHexBytes(spec.maskHex)
    val actualMask = MessageDigest.getInstance("MD5").digest(plaintext.copyOfRange(0, 0x70))
    val header = ByteArray(spec.blockHeaderSize)
    for (index in mask.indices) header[0x18 + index] = (actualMask[index].toInt() xor mask[index].toInt()).toByte()
    val context = IntArray(1042) { (0x01020304 + it * 0x9e3779b9).toInt() }
    val packer = ByteArray(spec.blowfishOffset + spec.blowfishLength).apply {
        this[0] = 0x7f; this[1] = 'E'.code.toByte(); this[2] = 'L'.code.toByte(); this[3] = 'F'.code.toByte()
    }
    val words = ByteBuffer.wrap(packer, spec.blowfishOffset, spec.blowfishLength).order(LITTLE_ENDIAN)
    for (word in context) words.putInt(word)
    val key = hmacChain(
        Base64.getEncoder().encode(parseHexBytes(spec.keySeedHex)),
        parseHexBytes(spec.hmacMessageHex),
        spec.hmacAlgorithm,
    )
    val cipher = BlowfishEncrypt(context, key)
    val encrypted = cipher.encrypt(plaintext)
    return SsmDbFixture(header + encrypted, packer)
}

private fun hmacChain(key: ByteArray, message: ByteArray, algorithm: String): ByteArray {
    fun hmac(data: ByteArray): ByteArray {
        val mac = Mac.getInstance(algorithm)
        mac.init(SecretKeySpec(key, algorithm))
        return mac.doFinal(data)
    }
    var digest = hmac(message)
    val accumulator = digest.copyOfRange(0, 16)
    repeat(17) {
        digest = hmac(digest)
        for (index in 0 until 16) accumulator[index] = (accumulator[index].toInt() xor digest[index].toInt()).toByte()
    }
    return accumulator
}

private class BlowfishEncrypt(contextWords: IntArray, key: ByteArray) {
    private val p = contextWords.copyOfRange(0, 18)
    private val s = Array(4) { box -> contextWords.copyOfRange(18 + box * 256, 18 + (box + 1) * 256) }

    init {
        for (index in 0 until 18) {
            val start = (4 * index) % 16
            p[index] = p[index] xor readBe(key, start)
        }
        var left = 0
        var right = 0
        repeat(9) {
            val block = encryptBlock(left, right)
            left = (block ushr 32).toInt()
            right = block.toInt()
            p[2 * it] = left
            p[2 * it + 1] = right
        }
        repeat(512) { index ->
            val block = encryptBlock(left, right)
            left = (block ushr 32).toInt()
            right = block.toInt()
            val box = (2 * index) / 256
            val offset = (2 * index) % 256
            s[box][offset] = left
            s[box][offset + 1] = right
        }
    }

    fun encrypt(data: ByteArray): ByteArray {
        val output = ByteArray(data.size)
        val full = data.size - data.size % 8
        var offset = 0
        while (offset < full) {
            val block = encryptBlock(readBe(data, offset), readBe(data, offset + 4))
            writeBe(output, offset, (block ushr 32).toInt())
            writeBe(output, offset + 4, block.toInt())
            offset += 8
        }
        if (full < data.size) System.arraycopy(data, full, output, full, data.size - full)
        return output
    }

    private fun encryptBlock(left: Int, right: Int): Long {
        var u1 = p[0] xor left
        var u2 = p[1] xor right xor f(u1)
        var index = 2
        while (index < 16) {
            if (index and 1 != 0) u2 = p[index] xor u2 xor f(u1)
            else u1 = p[index] xor u1 xor f(u2)
            index++
        }
        return ((p[17] xor u2).toLong() shl 32) or ((p[16] xor u1 xor f(u2)).toLong() and 0xffffffffL)
    }

    private fun f(value: Int): Int {
        val mixed = (s[0][(value ushr 24) and 0xff] + s[1][(value ushr 16) and 0xff]) xor
            s[2][(value ushr 8) and 0xff]
        return mixed + s[3][value and 0xff]
    }

    private fun readBe(data: ByteArray, offset: Int): Int =
        ((data[offset].toInt() and 0xff) shl 24) or
            ((data[offset + 1].toInt() and 0xff) shl 16) or
            ((data[offset + 2].toInt() and 0xff) shl 8) or
            (data[offset + 3].toInt() and 0xff)

    private fun writeBe(data: ByteArray, offset: Int, value: Int) {
        data[offset] = (value ushr 24).toByte()
        data[offset + 1] = (value ushr 16).toByte()
        data[offset + 2] = (value ushr 8).toByte()
        data[offset + 3] = value.toByte()
    }
}

private fun parseHexBytes(value: String): ByteArray =
    ByteArray(value.length / 2) { ((Character.digit(value[it * 2], 16) shl 4) or
        Character.digit(value[it * 2 + 1], 16)).toByte() }

private fun ByteArrayOutputStream.writeU16(value: Int) {
    write(value and 0xff)
    write((value ushr 8) and 0xff)
}

private fun ByteArrayOutputStream.writeU32(value: Int) {
    write(value and 0xff)
    write((value ushr 8) and 0xff)
    write((value ushr 16) and 0xff)
    write((value ushr 24) and 0xff)
}
