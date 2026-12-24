package dev.rea.morphe.patches.common

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.ZipInputStream
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Version-specific parameters for the packer's encrypted db.dat payload.
 *
 * The values are supplied by the app version spec so the decryptor itself stays app-agnostic.
 */
internal data class DbDatSpec(
    val entry: String,
    val packerLibrary: String,
    val blowfishOffset: Int,
    val blowfishLength: Int,
    val blockHeaderSize: Int,
    val hmacAlgorithm: String,
    val maskHex: String,
    val keySeedHex: String,
    val hmacMessageHex: String,
    val innerDexNames: List<String>,
)

/**
 * Decrypts the packer db.dat container and unpacks the inner DEX payload.
 *
 * This mirrors the verified reference pipeline: HMAC chain key derivation, chained-key
 * Blowfish, MD5 header integrity check, then a base64-wrapped ZIP of the inner DEX files.
 * Unpacking rejects admission if cumulative expanded bytes exceed the per-call expansion cap.
 */
internal object DbDatUnpacker {
    private const val INTEGRITY_MASK_OFFSET = 0x18
    private const val INTEGRITY_WINDOW_BYTES = 0x70
    private const val HMAC_CHAIN_ITERATIONS = 17
    private const val HMAC_ACCUMULATOR_BYTES = 16
    private const val BLOWFISH_P_WORDS = 18
    private const val BLOWFISH_S_BOXES = 4
    private const val BLOWFISH_S_WORDS = 256
    private const val BLOWFISH_WORD_COUNT = BLOWFISH_P_WORDS + BLOWFISH_S_BOXES * BLOWFISH_S_WORDS
    private const val BLOWFISH_BLOCK_BYTES = 8
    private const val ZIP_LOCAL_FILE_HEADER = 0x04034b50
    private const val EXPANSION_BUFFER_BYTES = 8 * 1024

    fun unpackInnerDex(
        dbDat: ByteArray,
        packerLibrary: ByteArray,
        spec: DbDatSpec,
        maxTotalBytes: Long = Long.MAX_VALUE,
    ): Map<String, ByteArray> {
        if (maxTotalBytes < 0L) failExpandedPayload()
        val expectedNames = spec.innerDexNames.toSet()
        require(spec.innerDexNames.size == expectedNames.size && expectedNames.isNotEmpty()) {
            "db.innerDexNames must contain unique names"
        }
        val zip = decryptPayload(dbDat, packerLibrary, spec)
        val result = LinkedHashMap<String, ByteArray>()
        var totalExpanded = 0L
        ZipInputStream(ByteArrayInputStream(zip)).use { input ->
            val buffer = ByteArray(EXPANSION_BUFFER_BYTES)
            while (true) {
                val entry = input.nextEntry ?: break
                require(!entry.isDirectory && entry.name !in result) {
                    "Unexpected or duplicate inner ZIP member: ${entry.name}"
                }
                val output = ByteArrayOutputStream()
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    if (read == 0) continue
                    if (read.toLong() > maxTotalBytes - totalExpanded) failExpandedPayload()
                    totalExpanded += read
                    output.write(buffer, 0, read)
                }
                val bytes = output.toByteArray()
                require(bytes.size >= 112 && bytes[0] == 'd'.code.toByte() &&
                    bytes[1] == 'e'.code.toByte() && bytes[2] == 'x'.code.toByte() &&
                    bytes[3] == '\n'.code.toByte()
                ) {
                    "Inner ZIP member ${entry.name} is not a DEX file"
                }
                result[entry.name] = bytes
            }
        }
        require(result.keys == expectedNames) {
            "Unexpected inner ZIP members: expected ${expectedNames.sorted()}, found ${result.keys.sorted()}"
        }
        return result
    }

    private fun failExpandedPayload(): Nothing =
        failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED, detail = "expanded payload")

    fun decryptPayload(
        dbDat: ByteArray,
        packerLibrary: ByteArray,
        spec: DbDatSpec,
    ): ByteArray {
        require(spec.entry.isNotBlank()) { "db.entry is blank" }
        require(spec.packerLibrary.isNotBlank()) { "db.packerLibrary is blank" }
        require(spec.blockHeaderSize >= INTEGRITY_MASK_OFFSET + 16) {
            "db.blockHeaderSize is too small"
        }
        require(dbDat.size > spec.blockHeaderSize) { "truncated db.dat" }
        require(spec.blowfishOffset >= 0 && spec.blowfishLength == BLOWFISH_WORD_COUNT * 4) {
            "unexpected packer Blowfish context size"
        }
        require(
            spec.blowfishOffset.toLong() + spec.blowfishLength.toLong() <= packerLibrary.size.toLong()
        ) {
            "truncated packer library"
        }
        require(
            packerLibrary[0] == 0x7f.toByte() && packerLibrary[1] == 'E'.code.toByte() &&
                packerLibrary[2] == 'L'.code.toByte() && packerLibrary[3] == 'F'.code.toByte()
        ) {
            "invalid packer library header"
        }

        val mask = parseHex(spec.maskHex, "db.maskHex")
        require(mask.size == 16) { "db.maskHex must be 16 bytes" }
        val expectedMask = ByteArray(mask.size) { index ->
            (dbDat[INTEGRITY_MASK_OFFSET + index].toInt() xor mask[index].toInt()).toByte()
        }

        val keySeed = parseHex(spec.keySeedHex, "db.keySeedHex")
        val encodedKey = Base64.getEncoder().encode(keySeed)
        val hmacMessage = parseHex(spec.hmacMessageHex, "db.hmacMessageHex")
        val chainKey = hmacChain(encodedKey, hmacMessage, spec.hmacAlgorithm)

        val contextWords = readU32ArrayLittleEndian(
            packerLibrary,
            spec.blowfishOffset,
            BLOWFISH_WORD_COUNT,
        )
        val cipher = Blowfish(contextWords, chainKey)
        val payload = dbDat.copyOfRange(spec.blockHeaderSize, dbDat.size)
        val decrypted = ByteArray(payload.size)
        val fullBlocks = payload.size - payload.size % BLOWFISH_BLOCK_BYTES
        var offset = 0
        while (offset < fullBlocks) {
            val left = readU32BigEndian(payload, offset)
            val right = readU32BigEndian(payload, offset + 4)
            val block = cipher.decryptBlock(left, right)
            writeU32BigEndian(decrypted, offset, highWord(block))
            writeU32BigEndian(decrypted, offset + 4, lowWord(block))
            offset += BLOWFISH_BLOCK_BYTES
        }
        if (fullBlocks < payload.size) {
            System.arraycopy(payload, fullBlocks, decrypted, fullBlocks, payload.size - fullBlocks)
        }

        val actualMask = MessageDigest.getInstance("MD5")
            .digest(decrypted.copyOfRange(0, INTEGRITY_WINDOW_BYTES))
        require(actualMask.contentEquals(expectedMask)) { "db.dat integrity check failed" }

        var encodedLength = 0
        while (encodedLength < decrypted.size && isBase64Alphabet(decrypted[encodedLength])) {
            encodedLength++
        }
        require(encodedLength > 0) { "empty db.dat payload" }
        val paddingLength = (4 - encodedLength % 4) % 4
        val padded = ByteArray(encodedLength + paddingLength) { index ->
            if (index < encodedLength) decrypted[index] else '='.code.toByte()
        }
        val zip = try {
            Base64.getDecoder().decode(padded)
        } catch (exception: IllegalArgumentException) {
            throw IllegalStateException("db.dat payload is not valid base64", exception)
        }
        require(zip.size >= 4 && readU32LittleEndian(zip, 0) == ZIP_LOCAL_FILE_HEADER.toLong()) {
            "decrypted payload is not a ZIP archive"
        }
        return zip
    }

    private fun hmacChain(key: ByteArray, message: ByteArray, algorithm: String): ByteArray {
        require(algorithm.isNotBlank()) { "db.hmacAlgorithm is blank" }
        var digest = hmac(key, message, algorithm)
        require(digest.size >= HMAC_ACCUMULATOR_BYTES) { "unsupported HMAC output size" }
        val accumulator = digest.copyOfRange(0, HMAC_ACCUMULATOR_BYTES)
        repeat(HMAC_CHAIN_ITERATIONS) {
            digest = hmac(key, digest, algorithm)
            for (index in 0 until HMAC_ACCUMULATOR_BYTES) {
                accumulator[index] =
                    (accumulator[index].toInt() xor digest[index].toInt()).toByte()
            }
        }
        return accumulator
    }

    private fun hmac(key: ByteArray, message: ByteArray, algorithm: String): ByteArray {
        val mac = Mac.getInstance(algorithm)
        mac.init(SecretKeySpec(key, algorithm))
        return mac.doFinal(message)
    }

    private fun isBase64Alphabet(value: Byte): Boolean {
        val byte = value.toInt() and 0xff
        return byte in 'A'.code..'Z'.code ||
            byte in 'a'.code..'z'.code ||
            byte in '0'.code..'9'.code ||
            byte == '+'.code ||
            byte == '/'.code
    }

    private fun parseHex(value: String, label: String): ByteArray {
        require(value.length % 2 == 0) { "$label must have an even number of hex digits" }
        val result = ByteArray(value.length / 2)
        for (index in result.indices) {
            val high = hexDigit(value[index * 2])
            val low = hexDigit(value[index * 2 + 1])
            require(high >= 0 && low >= 0) { "$label contains a non-hex character" }
            result[index] = ((high shl 4) or low).toByte()
        }
        return result
    }

    private fun hexDigit(char: Char): Int = when (char) {
        in '0'..'9' -> char - '0'
        in 'a'..'f' -> char - 'a' + 10
        in 'A'..'F' -> char - 'A' + 10
        else -> -1
    }

    private fun readU32ArrayLittleEndian(
        data: ByteArray,
        offset: Int,
        count: Int,
    ): IntArray {
        val values = IntArray(count)
        var cursor = offset
        for (index in 0 until count) {
            values[index] = readU32LittleEndian(data, cursor).toInt()
            cursor += 4
        }
        return values
    }

    private fun readU32LittleEndian(data: ByteArray, offset: Int): Long =
        (data[offset].toLong() and 0xffL) or
            ((data[offset + 1].toLong() and 0xffL) shl 8) or
            ((data[offset + 2].toLong() and 0xffL) shl 16) or
            ((data[offset + 3].toLong() and 0xffL) shl 24)

    private fun readU32BigEndian(data: ByteArray, offset: Int): Int =
        ((data[offset].toInt() and 0xff) shl 24) or
            ((data[offset + 1].toInt() and 0xff) shl 16) or
            ((data[offset + 2].toInt() and 0xff) shl 8) or
            (data[offset + 3].toInt() and 0xff)

    private fun writeU32BigEndian(data: ByteArray, offset: Int, value: Int) {
        data[offset] = (value ushr 24).toByte()
        data[offset + 1] = (value ushr 16).toByte()
        data[offset + 2] = (value ushr 8).toByte()
        data[offset + 3] = value.toByte()
    }

    private fun highWord(value: Long): Int = (value ushr 32).toInt()
    private fun lowWord(value: Long): Int = value.toInt()

    /**
     * Decrypt-only Blowfish with the packer's chained key schedule.
     */
    private class Blowfish(contextWords: IntArray, key: ByteArray) {
        private val p = contextWords.copyOfRange(0, BLOWFISH_P_WORDS)
        private val s = Array(BLOWFISH_S_BOXES) { box ->
            contextWords.copyOfRange(
                BLOWFISH_P_WORDS + BLOWFISH_S_WORDS * box,
                BLOWFISH_P_WORDS + BLOWFISH_S_WORDS * (box + 1),
            )
        }

        init {
            require(contextWords.size == BLOWFISH_WORD_COUNT) { "unexpected packer Blowfish context size" }
            require(key.isNotEmpty()) { "empty Blowfish key" }
            for (index in 0 until BLOWFISH_P_WORDS) {
                val start = (4 * index) % 16
                p[index] = p[index] xor readU32BigEndian(key, start)
            }
            expandKey()
        }

        fun decryptBlock(left: Int, right: Int): Long {
            var u1 = p[17] xor left
            var u2 = p[16] xor right xor f(u1)
            var index = 15
            while (index >= 2) {
                if (index and 1 != 0) {
                    u1 = p[index] xor u1 xor f(u2)
                } else {
                    u2 = p[index] xor u2 xor f(u1)
                }
                index--
            }
            val first = p[0] xor u2
            val second = p[1] xor u1 xor f(u2)
            return (first.toLong() shl 32) or (second.toLong() and 0xffffffffL)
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
                left = highWord(block)
                right = lowWord(block)
                p[2 * index] = left
                p[2 * index + 1] = right
            }
            for (index in 0 until 512) {
                val block = encryptBlock(left, right)
                left = highWord(block)
                right = lowWord(block)
                val box = (2 * index) / BLOWFISH_S_WORDS
                val boxOffset = (2 * index) % BLOWFISH_S_WORDS
                s[box][boxOffset] = left
                s[box][boxOffset + 1] = right
            }
        }
    }
}
