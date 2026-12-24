package dev.rea.morphe.patches.common

import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class DbDatUnpackerTest {
    @Test
    fun `unpackInnerDex and decryptPayload return exact inner payload bytes`() {
        val fixture = buildFixture()

        val decrypted = DbDatUnpacker.decryptPayload(
            fixture.dbDat,
            fixture.packerLibrary,
            fixture.spec,
        )
        assertArrayEquals(fixture.zipBytes, decrypted)

        val unpacked = DbDatUnpacker.unpackInnerDex(
            fixture.dbDat,
            fixture.packerLibrary,
            fixture.spec,
        )
        assertEquals(setOf("classes.dex", "classes2.dex"), unpacked.keys)
        assertArrayEquals(
            fixture.dexByName.getValue("classes.dex"),
            unpacked.getValue("classes.dex"),
        )
        assertArrayEquals(
            fixture.dexByName.getValue("classes2.dex"),
            unpacked.getValue("classes2.dex"),
        )
    }

    @Test
    fun `unpackInnerDex rejects expanded payload over cap while the default remains unbounded`() {
        val fixture = buildFixture()
        val total = fixture.dexByName.values.sumOf { it.size.toLong() }

        val error = assertThrows(PatchDiagnosticException::class.java) {
            DbDatUnpacker.unpackInnerDex(
                fixture.dbDat,
                fixture.packerLibrary,
                fixture.spec,
                maxTotalBytes = total - 1L,
            )
        }
        assertEquals(ValidationPhase.ADMISSION, error.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, error.diagnostic.code)
        assertEquals("expanded payload", error.diagnostic.detail)
        assertTrue(error.message.orEmpty().contains("expanded payload"), "rendered message: ${error.message}")

        val atLimit = DbDatUnpacker.unpackInnerDex(
            fixture.dbDat,
            fixture.packerLibrary,
            fixture.spec,
            maxTotalBytes = total,
        )
        assertEquals(fixture.dexByName.keys, atLimit.keys)
        val defaulted = DbDatUnpacker.unpackInnerDex(
            fixture.dbDat,
            fixture.packerLibrary,
            fixture.spec,
        )
        assertEquals(fixture.dexByName.keys, defaulted.keys)
    }

    @Test
    fun `tampered integrity mask or window is rejected`() {
        val fixture = buildFixture()

        val tamperedMask = fixture.dbDat.copyOf()
        tamperedMask[INTEGRITY_MASK_OFFSET] = (tamperedMask[INTEGRITY_MASK_OFFSET].toInt() xor 0x01).toByte()
        assertThrows(IllegalArgumentException::class.java) {
            DbDatUnpacker.decryptPayload(tamperedMask, fixture.packerLibrary, fixture.spec)
        }

        val tamperedWindow = fixture.dbDat.copyOf()
        tamperedWindow[BLOCK_HEADER_SIZE] = (tamperedWindow[BLOCK_HEADER_SIZE].toInt() xor 0x01).toByte()
        assertThrows(IllegalArgumentException::class.java) {
            DbDatUnpacker.decryptPayload(tamperedWindow, fixture.packerLibrary, fixture.spec)
        }
    }

    @Test
    fun `unexpected inner zip member is rejected`() {
        val dex1 = fakeDex(0x11)
        val dex2 = fakeDex(0x22)
        val fixture = buildFixture(
            entries = listOf(
                "classes.dex" to dex1,
                "classes2.dex" to dex2,
                "extra.dex" to fakeDex(0x33),
            ),
            innerDexNames = listOf("classes.dex", "classes2.dex"),
        )
        assertThrows(IllegalArgumentException::class.java) {
            DbDatUnpacker.unpackInnerDex(fixture.dbDat, fixture.packerLibrary, fixture.spec)
        }
    }

    @Test
    fun `duplicate inner zip member is rejected`() {
        val dex1 = fakeDex(0x11)
        val fixture = buildFixture(
            rawZip = storedZip(
                listOf(
                    "classes.dex" to dex1,
                    "classes.dex" to dex1,
                ),
            ),
            dexByName = mapOf("classes.dex" to dex1),
            innerDexNames = listOf("classes.dex"),
        )
        assertThrows(IllegalArgumentException::class.java) {
            DbDatUnpacker.unpackInnerDex(fixture.dbDat, fixture.packerLibrary, fixture.spec)
        }
    }

    @Test
    fun `non-dex inner zip member is rejected`() {
        val fixture = buildFixture(
            entries = listOf(
                "classes.dex" to fakeDex(0x11),
                "classes2.dex" to ByteArray(120) { 0x41 },
            ),
        )
        assertThrows(IllegalArgumentException::class.java) {
            DbDatUnpacker.unpackInnerDex(fixture.dbDat, fixture.packerLibrary, fixture.spec)
        }
    }

    @Test
    fun `missing expected inner zip member is rejected`() {
        val fixture = buildFixture(
            entries = listOf("classes.dex" to fakeDex(0x11)),
            innerDexNames = listOf("classes.dex", "classes2.dex"),
        )
        assertThrows(IllegalArgumentException::class.java) {
            DbDatUnpacker.unpackInnerDex(fixture.dbDat, fixture.packerLibrary, fixture.spec)
        }
    }

    @Test
    fun `shared SSM unpack validates DEX checksums and expansion cap`() {
        val dex = buildDex().bytes
        val fixture = buildFixture(
            entries = listOf("classes.dex" to dex, "classes2.dex" to buildDex(extraStrings = listOf("x")).bytes),
        )
        val unpacked = SsmWorkflow.unpackInnerDex(fixture.dbDat, fixture.packerLibrary, fixture.spec)
        assertEquals(setOf("classes.dex", "classes2.dex"), unpacked.keys)
        assertArrayEquals(dex, unpacked.getValue("classes.dex"))
        val total = fixture.dexByName.values.sumOf { it.size.toLong() }
        assertThrows(PatchDiagnosticException::class.java) {
            SsmWorkflow.unpackInnerDex(
                fixture.dbDat, fixture.packerLibrary, fixture.spec, maxTotalBytes = total - 1L,
            )
        }
        val badDex = dex.copyOf().apply { this[8] = (this[8].toInt() xor 1).toByte() }
        val bad = buildFixture(
            entries = listOf("classes.dex" to badDex, "classes2.dex" to buildDex(extraStrings = listOf("x")).bytes),
        )
        assertThrows(IllegalArgumentException::class.java) {
            SsmWorkflow.unpackInnerDex(bad.dbDat, bad.packerLibrary, bad.spec)
        }
    }

    private data class DbDatFixture(
        val dbDat: ByteArray,
        val packerLibrary: ByteArray,
        val spec: DbDatSpec,
        val zipBytes: ByteArray,
        val dexByName: Map<String, ByteArray>,
    )

    private fun buildFixture(
        entries: List<Pair<String, ByteArray>> = listOf(
            "classes.dex" to fakeDex(0x11),
            "classes2.dex" to fakeDex(0x22),
        ),
        innerDexNames: List<String> = entries.map { it.first },
        rawZip: ByteArray? = null,
        dexByName: Map<String, ByteArray> = entries.toMap(),
    ): DbDatFixture {
        val zipBytes = rawZip ?: buildZip(entries)
        val base64Text = Base64.getEncoder()
            .withoutPadding()
            .encodeToString(zipBytes)
            .toByteArray(Charsets.US_ASCII)
        require(base64Text.size >= INTEGRITY_WINDOW_BYTES)
        val plaintext = base64Text + byteArrayOf(0)

        val mask = parseHex("101112131415161718191a1b1c1d1e1f")
        val actualMask = MessageDigest.getInstance("MD5")
            .digest(plaintext.copyOfRange(0, INTEGRITY_WINDOW_BYTES))
        val header = ByteArray(BLOCK_HEADER_SIZE)
        for (index in mask.indices) {
            header[INTEGRITY_MASK_OFFSET + index] =
                (actualMask[index].toInt() xor mask[index].toInt()).toByte()
        }

        val keySeedHex = "00112233445566778899aabbccddeeff"
        val hmacMessageHex = "0102030405060708090a0b0c0d0e0f10"
        val chainKey = deriveChainKey(
            parseHex(keySeedHex),
            parseHex(hmacMessageHex),
            HMAC_ALGORITHM,
        )
        val packerLibrary = buildPackerLibrary()
        val contextWords = IntArray(BLOWFISH_WORD_COUNT) { index ->
            readU32LE(packerLibrary, BLOWFISH_OFFSET + index * 4)
        }
        val encrypted = BlowfishCipher(contextWords, chainKey).encrypt(plaintext)
        val dbDat = header + encrypted

        val spec = DbDatSpec(
            entry = "assets/db.dat",
            packerLibrary = "lib/arm64-v8a/libalib.so",
            blowfishOffset = BLOWFISH_OFFSET,
            blowfishLength = BLOWFISH_LENGTH,
            blockHeaderSize = BLOCK_HEADER_SIZE,
            hmacAlgorithm = HMAC_ALGORITHM,
            maskHex = hex(mask),
            keySeedHex = keySeedHex,
            hmacMessageHex = hmacMessageHex,
            innerDexNames = innerDexNames,
        )
        return DbDatFixture(
            dbDat = dbDat,
            packerLibrary = packerLibrary,
            spec = spec,
            zipBytes = zipBytes,
            dexByName = dexByName,
        )
    }

    private fun fakeDex(fill: Byte): ByteArray {
        val dex = ByteArray(128) { fill }
        dex[0] = 'd'.code.toByte()
        dex[1] = 'e'.code.toByte()
        dex[2] = 'x'.code.toByte()
        dex[3] = '\n'.code.toByte()
        return dex
    }

    private fun buildZip(entries: List<Pair<String, ByteArray>>): ByteArray {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            for ((name, data) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(data)
                zip.closeEntry()
            }
        }
        return output.toByteArray()
    }

    private fun storedZip(entries: List<Pair<String, ByteArray>>): ByteArray {
        val output = ByteArrayOutputStream()
        for ((name, data) in entries) {
            val nameBytes = name.toByteArray(Charsets.UTF_8)
            val crc = CRC32().apply { update(data) }.value.toInt()
            output.writeU32LE(0x04034b50)
            output.writeU16LE(20)
            output.writeU16LE(0)
            output.writeU16LE(0)
            output.writeU16LE(0)
            output.writeU16LE(0)
            output.writeU32LE(crc)
            output.writeU32LE(data.size)
            output.writeU32LE(data.size)
            output.writeU16LE(nameBytes.size)
            output.writeU16LE(0)
            output.write(nameBytes)
            output.write(data)
        }
        return output.toByteArray()
    }

    private fun buildPackerLibrary(): ByteArray {
        val library = ByteArray(BLOWFISH_OFFSET + BLOWFISH_LENGTH)
        library[0] = 0x7f
        library[1] = 'E'.code.toByte()
        library[2] = 'L'.code.toByte()
        library[3] = 'F'.code.toByte()
        for (index in 0 until BLOWFISH_WORD_COUNT) {
            val word = (0x01020304 + index * 0x9e3779b9L).toInt()
            writeU32LE(library, BLOWFISH_OFFSET + index * 4, word)
        }
        return library
    }

    private fun deriveChainKey(
        keySeed: ByteArray,
        hmacMessage: ByteArray,
        algorithm: String,
    ): ByteArray {
        val encodedKey = Base64.getEncoder().encode(keySeed)
        fun hmac(message: ByteArray): ByteArray {
            val mac = Mac.getInstance(algorithm)
            mac.init(SecretKeySpec(encodedKey, algorithm))
            return mac.doFinal(message)
        }
        var digest = hmac(hmacMessage)
        val accumulator = digest.copyOfRange(0, 16)
        repeat(17) {
            digest = hmac(digest)
            for (index in 0 until 16) {
                accumulator[index] =
                    (accumulator[index].toInt() xor digest[index].toInt()).toByte()
            }
        }
        return accumulator
    }

    private inner class BlowfishCipher(contextWords: IntArray, key: ByteArray) {
        private val p = contextWords.copyOfRange(0, BLOWFISH_P_WORDS)
        private val s = Array(BLOWFISH_S_BOXES) { box ->
            contextWords.copyOfRange(
                BLOWFISH_P_WORDS + BLOWFISH_S_WORDS * box,
                BLOWFISH_P_WORDS + BLOWFISH_S_WORDS * (box + 1),
            )
        }

        init {
            require(contextWords.size == BLOWFISH_WORD_COUNT)
            require(key.size >= 16)
            for (index in 0 until BLOWFISH_P_WORDS) {
                val start = (4 * index) % 16
                p[index] = p[index] xor readU32BE(key, start)
            }
            expandKey()
        }

        fun encrypt(data: ByteArray): ByteArray {
            val output = ByteArray(data.size)
            val fullBlocks = data.size - data.size % BLOWFISH_BLOCK_BYTES
            var offset = 0
            while (offset < fullBlocks) {
                val left = readU32BE(data, offset)
                val right = readU32BE(data, offset + 4)
                val block = encryptBlock(left, right)
                writeU32BE(output, offset, (block ushr 32).toInt())
                writeU32BE(output, offset + 4, block.toInt())
                offset += BLOWFISH_BLOCK_BYTES
            }
            if (fullBlocks < data.size) {
                System.arraycopy(data, fullBlocks, output, fullBlocks, data.size - fullBlocks)
            }
            return output
        }

        private fun encryptBlock(left: Int, right: Int): Long {
            var u1 = p[0] xor left
            var u2 = p[1] xor right xor f(u1)
            var index = 2
            while (index < 16) {
                if (index and 1 != 0) {
                    u2 = p[index] xor u2 xor f(u1)
                } else {
                    u1 = p[index] xor u1 xor f(u2)
                }
                index++
            }
            val first = p[17] xor u2
            val second = p[16] xor u1 xor f(u2)
            return (first.toLong() shl 32) or (second.toLong() and 0xffffffffL)
        }

        private fun f(value: Int): Int {
            val s0 = s[0]
            val s1 = s[1]
            val s2 = s[2]
            val s3 = s[3]
            val mixed = (s0[(value ushr 24) and 0xff] + s1[(value ushr 16) and 0xff]) xor
                s2[(value ushr 8) and 0xff]
            return mixed + s3[value and 0xff]
        }

        private fun expandKey() {
            var left = 0
            var right = 0
            for (index in 0 until 9) {
                val block = encryptBlock(left, right)
                left = (block ushr 32).toInt()
                right = block.toInt()
                p[2 * index] = left
                p[2 * index + 1] = right
            }
            for (index in 0 until 512) {
                val block = encryptBlock(left, right)
                left = (block ushr 32).toInt()
                right = block.toInt()
                val box = (2 * index) / BLOWFISH_S_WORDS
                val boxOffset = (2 * index) % BLOWFISH_S_WORDS
                s[box][boxOffset] = left
                s[box][boxOffset + 1] = right
            }
        }
    }

    private fun parseHex(value: String): ByteArray {
        require(value.length % 2 == 0)
        return ByteArray(value.length / 2) { index ->
            val high = Character.digit(value[index * 2], 16)
            val low = Character.digit(value[index * 2 + 1], 16)
            require(high >= 0 && low >= 0)
            ((high shl 4) or low).toByte()
        }
    }

    private fun hex(value: ByteArray): String = value.joinToString("") {
        (it.toInt() and 0xff).toString(16).padStart(2, '0')
    }

    private fun readU32LE(data: ByteArray, offset: Int): Int =
        (data[offset].toInt() and 0xff) or
            ((data[offset + 1].toInt() and 0xff) shl 8) or
            ((data[offset + 2].toInt() and 0xff) shl 16) or
            ((data[offset + 3].toInt() and 0xff) shl 24)

    private fun readU32BE(data: ByteArray, offset: Int): Int =
        ((data[offset].toInt() and 0xff) shl 24) or
            ((data[offset + 1].toInt() and 0xff) shl 16) or
            ((data[offset + 2].toInt() and 0xff) shl 8) or
            (data[offset + 3].toInt() and 0xff)

    private fun writeU32BE(data: ByteArray, offset: Int, value: Int) {
        data[offset] = (value ushr 24).toByte()
        data[offset + 1] = (value ushr 16).toByte()
        data[offset + 2] = (value ushr 8).toByte()
        data[offset + 3] = value.toByte()
    }

    private fun writeU32LE(data: ByteArray, offset: Int, value: Int) {
        data[offset] = (value and 0xff).toByte()
        data[offset + 1] = ((value ushr 8) and 0xff).toByte()
        data[offset + 2] = ((value ushr 16) and 0xff).toByte()
        data[offset + 3] = ((value ushr 24) and 0xff).toByte()
    }

    private fun ByteArrayOutputStream.writeU16LE(value: Int) {
        write(value and 0xff)
        write((value ushr 8) and 0xff)
    }

    private fun ByteArrayOutputStream.writeU32LE(value: Int) {
        write(value and 0xff)
        write((value ushr 8) and 0xff)
        write((value ushr 16) and 0xff)
        write((value ushr 24) and 0xff)
    }

    private companion object {
        const val INTEGRITY_MASK_OFFSET = 0x18
        const val INTEGRITY_WINDOW_BYTES = 0x70
        const val BLOCK_HEADER_SIZE = 0x28
        const val BLOWFISH_OFFSET = 4
        const val BLOWFISH_P_WORDS = 18
        const val BLOWFISH_S_BOXES = 4
        const val BLOWFISH_S_WORDS = 256
        const val BLOWFISH_WORD_COUNT = BLOWFISH_P_WORDS + BLOWFISH_S_BOXES * BLOWFISH_S_WORDS
        const val BLOWFISH_LENGTH = BLOWFISH_WORD_COUNT * 4
        const val BLOWFISH_BLOCK_BYTES = 8
        const val HMAC_ALGORITHM = "HmacSHA1"
    }
}
