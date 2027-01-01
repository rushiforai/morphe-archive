package app.template.patches.pocketpal

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourceFile
import app.template.patches.shared.Constants.COMPATIBILITY_POCKETPAL
import java.io.File
import java.security.MessageDigest

private const val HBC_MAGIC = 0x1f1903c103bc1fc6L
private const val HBC_VERSION = 98L
private const val FILE_HEADER_SIZE = 128
private const val SMALL_FUNCTION_HEADER_SIZE = 12
private const val LARGE_FUNCTION_HEADER_SIZE = 40
private const val LARGE_HEADER_OFFSET_OFFSET = 0
private const val LARGE_HEADER_BYTECODE_SIZE_OFFSET = 12
private const val LARGE_HEADER_FUNCTION_NAME_OFFSET = 16
private const val OVERFLOWED_FLAG = 0x20
private const val SHA1_SIZE = 20
private const val TARGET_FUNCTION_NAME = "isPlusUnlocked"
private val UNLOCKED_FUNCTION_BODY = byteArrayOf(0x95.toByte(), 0x00, 0x76, 0x00)

@Suppress("unused")
val pocketpalPlusUnlockPatch = rawResourcePatch(
    name = "Unlock PocketPal Plus",
    description = "Unlocks PocketPal Plus premium features (hands-free voice mode and local API server).",
    default = true
) {
    compatibleWith(COMPATIBILITY_POCKETPAL)

    execute {
        patchHermesBundle(resourceFile("assets/index.android.bundle"))
    }
}

private fun patchHermesBundle(file: File) {
    val bytes = file.readBytes()
    if (bytes.size < FILE_HEADER_SIZE) {
        throw PatchException("Hermes bundle is too small to contain a file header.")
    }

    val magic = bytes.readU32(0) or (bytes.readU32(4) shl 32)
    if (magic != HBC_MAGIC) {
        throw PatchException("Unsupported Hermes bundle magic: 0x${magic.toString(16)}")
    }

    val version = bytes.readU32(8)
    if (version != HBC_VERSION) {
        throw PatchException("Unsupported Hermes bytecode version $version (expected $HBC_VERSION).")
    }

    val fileLength = bytes.readU32(32).toInt("file length", bytes.size)
    if (fileLength < FILE_HEADER_SIZE + SHA1_SIZE) {
        throw PatchException("Invalid Hermes file length: $fileLength")
    }

    val functionCount = bytes.readU32(40).toInt("function count")
    val stringKindCount = bytes.readU32(44).toInt("string kind count").toLong()
    val identifierCount = bytes.readU32(48).toInt("identifier count").toLong()
    val stringCount = bytes.readU32(52).toInt("string count").toLong()
    val overflowStringCount = bytes.readU32(56).toInt("overflow string count").toLong()
    val stringStorageSize = bytes.readU32(60).toInt("string storage size").toLong()

    val stringKindsOffset = align4(FILE_HEADER_SIZE.toLong() + functionCount.toLong() * SMALL_FUNCTION_HEADER_SIZE)
    val identifierHashesOffset = align4(stringKindsOffset + stringKindCount * 4)
    val smallStringTableOffset = align4(identifierHashesOffset + identifierCount * 4)
    val overflowStringTableOffset = align4(smallStringTableOffset + stringCount * 4)
    val stringStorageOffset = align4(overflowStringTableOffset + overflowStringCount * 8)
    val stringTableEnd = stringStorageOffset + stringStorageSize
    if (stringTableEnd > fileLength) {
        throw PatchException("Hermes string table extends past the end of the file.")
    }

    fun readString(id: Long): String {
        if (id < 0 || id >= stringCount) {
            throw PatchException("Invalid Hermes string id $id")
        }

        val entryOffset = (smallStringTableOffset + id * 4).toInt("string table entry")
        val entry = bytes.readU32(entryOffset)
        val isUtf16 = (entry and 1L) != 0L
        var stringOffset = (entry ushr 1) and 0x7fffffL
        var stringLength = entry ushr 24

        if (stringLength == 0xffL) {
            if (stringOffset >= overflowStringCount) {
                throw PatchException("Invalid Hermes overflow string index $stringOffset")
            }
            val overflowOffset = (overflowStringTableOffset + stringOffset * 8).toInt("overflow string entry")
            stringOffset = bytes.readU32(overflowOffset)
            stringLength = bytes.readU32(overflowOffset + 4)
        }

        val charCount = stringLength.toInt("string length")
        val byteCount = if (isUtf16) charCount * 2L else charCount.toLong()
        val storageOffset = stringStorageOffset + stringOffset
        if (storageOffset + byteCount > stringTableEnd) {
            throw PatchException("Hermes string extends past the string table.")
        }

        val start = storageOffset.toInt("string storage")
        val result = StringBuilder(charCount)
        if (isUtf16) {
            for (i in 0 until charCount) {
                val value = (bytes[start + i * 2].toInt() and 0xff) or
                    ((bytes[start + i * 2 + 1].toInt() and 0xff) shl 8)
                result.append(value.toChar())
            }
        } else {
            for (i in 0 until charCount) {
                result.append((bytes[start + i].toInt() and 0xff).toChar())
            }
        }
        return result.toString()
    }

    val functionNameCache = HashMap<Long, String>()
    var patchedFunctions = 0

    for (functionIndex in 0 until functionCount) {
        val headerOffset = (align4(FILE_HEADER_SIZE.toLong()) +
            functionIndex.toLong() * SMALL_FUNCTION_HEADER_SIZE).toInt("function header")
        if (headerOffset + SMALL_FUNCTION_HEADER_SIZE > fileLength) {
            throw PatchException("Hermes function header extends past the end of the file.")
        }

        val word1 = bytes.readU32(headerOffset)
        val word2 = bytes.readU32(headerOffset + 4)
        val flags = bytes[headerOffset + 11].toInt() and 0xff
        val functionName = (word2 ushr 14) and 0xff

        val bodyOffset: Long
        val bodySize: Long
        val functionNameId: Long

        if ((flags and OVERFLOWED_FLAG) != 0) {
            val largeHeaderOffset = (functionName shl 24) or (word1 and 0x1ffffffL)
            val largeHeader = largeHeaderOffset.toInt("large function header", fileLength)
            if (largeHeader + LARGE_FUNCTION_HEADER_SIZE > fileLength) {
                throw PatchException("Hermes large function header extends past the end of the file.")
            }
            bodyOffset = bytes.readU32(largeHeader + LARGE_HEADER_OFFSET_OFFSET)
            bodySize = bytes.readU32(largeHeader + LARGE_HEADER_BYTECODE_SIZE_OFFSET)
            functionNameId = bytes.readU32(largeHeader + LARGE_HEADER_FUNCTION_NAME_OFFSET)
        } else {
            bodyOffset = word1 and 0x1ffffffL
            bodySize = word2 and 0x3fffL
            functionNameId = functionName
        }

        val name = functionNameCache.getOrPut(functionNameId) { readString(functionNameId) }
        if (name != TARGET_FUNCTION_NAME) continue

        val bodyStart = bodyOffset.toInt("function body offset", fileLength)
        if (bodyStart < FILE_HEADER_SIZE || bodyOffset + bodySize > fileLength) {
            throw PatchException("Invalid Hermes function body for $TARGET_FUNCTION_NAME.")
        }
        if (bodySize < UNLOCKED_FUNCTION_BODY.size) {
            throw PatchException("Hermes function $TARGET_FUNCTION_NAME is too small to patch.")
        }

        for (i in UNLOCKED_FUNCTION_BODY.indices) {
            bytes[bodyStart + i] = UNLOCKED_FUNCTION_BODY[i]
        }
        patchedFunctions++
    }

    if (patchedFunctions == 0) {
        throw PatchException("Could not find Hermes function $TARGET_FUNCTION_NAME.")
    }

    updateBytecodeHash(bytes, fileLength)
    file.writeBytes(bytes)
}

private fun updateBytecodeHash(bytes: ByteArray, fileLength: Int) {
    val footerOffset = fileLength - SHA1_SIZE
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update(bytes, 0, footerOffset)
    val hash = digest.digest()
    System.arraycopy(hash, 0, bytes, footerOffset, hash.size)
}

private fun align4(value: Long): Long = (value + 3L) and 3L.inv()

private fun ByteArray.readU32(offset: Int): Long {
    if (offset < 0 || offset + 4 > size) {
        throw PatchException("Hermes bundle read past the end of the file.")
    }
    return (this[offset].toLong() and 0xff) or
        ((this[offset + 1].toLong() and 0xff) shl 8) or
        ((this[offset + 2].toLong() and 0xff) shl 16) or
        ((this[offset + 3].toLong() and 0xff) shl 24)
}

private fun Long.toInt(name: String, max: Int = Int.MAX_VALUE): Int {
    if (this < 0 || this > max) {
        throw PatchException("Invalid Hermes $name: $this")
    }
    return toInt()
}
