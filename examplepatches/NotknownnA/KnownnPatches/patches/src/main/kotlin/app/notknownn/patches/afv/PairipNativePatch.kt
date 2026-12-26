package app.notknownn.patches.afv

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import app.notknownn.patches.afv.Constants.AFV_VERSION_HINT
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.util.zip.InflaterInputStream

// Precomputed PairIP native delta for the three protected arm64 libraries of AFV 5.2.1.
//
// The payload is a zlib-compressed stream (afv/pairip_native.bin). Per library it holds:
//   - the SHA-256 and length of the pristine library (identity check on the input),
//   - the SHA-256 and length of the resulting 6D library (verification of the output),
//   - the changed byte ranges inside the pristine file, coalesced: the restored 51,120-byte
//     PairIP-encrypted code region, the neutralized DT_INIT stub (`bti c; mov x6,#0` ->
//     `bti c; ret`), the extended last PT_LOAD sizes, the .dynamic entries, the SysV hash
//     nchain and the moved section headers,
//   - the tail appended at the next 16K-aligned offset after EOF: the new .dynsym, .gnu.version,
//     .rela.plt and .dynstr tables that re-add the hidden PLT imports as normal undefined
//     dynamic symbols + JUMP_SLOT relocations (mbsrtowcs_l is imported as mbsrtowcs, see the
//     phase 6D report).
//
// The payload is generated from the arm64 split and the original capture by
// workbench/afv-5.2.1/port/gen_morphe_data.py (the app is version-locked to 5.2.1); every application is
// guarded by the pristine SHA-256 before and the final SHA-256 after, so a mismatched build fails
// loudly instead of writing a broken library.
private const val PAIRIP_NATIVE_RESOURCE = "afv/pairip_native.bin"
private const val PAIRIP_NATIVE_MAGIC = "AFVNAT1\u0000"
private const val NATIVE_LIBRARY_DIRECTORY = "lib/arm64-v8a/"
private const val HASH_LENGTH = 32
private const val IO_CHUNK_SIZE = 64 * 1024
private const val ZERO_CHUNK_SIZE = 8 * 1024
private val EXPECTED_NATIVE_LIBRARIES = listOf("libPDFNetC.so", "lib7zjni.so", "libFreeImagejni.so")

internal fun patchPairipNativeLibraries() {
    bundledResourceStream(PAIRIP_NATIVE_RESOURCE).use { compressed ->
        InflaterInputStream(compressed).use { inflated ->
            val input = DataInputStream(inflated)
            val magic = readNativeBytes(input, PAIRIP_NATIVE_MAGIC.length)
            if (String(magic, Charsets.US_ASCII) != PAIRIP_NATIVE_MAGIC) {
                throw PatchException("Unexpected PairIP native payload header in $PAIRIP_NATIVE_RESOURCE.")
            }
            val libraryCount = input.readInt()
            if (libraryCount != EXPECTED_NATIVE_LIBRARIES.size) {
                throw PatchException(
                    "Unexpected PairIP native payload library count $libraryCount in $PAIRIP_NATIVE_RESOURCE."
                )
            }
            for (expectedName in EXPECTED_NATIVE_LIBRARIES) {
                applyNativeLibrary(input, expectedName)
            }
            if (input.read() != -1) {
                throw PatchException("Unexpected trailing data in $PAIRIP_NATIVE_RESOURCE.")
            }
        }
    }
}

private fun applyNativeLibrary(input: DataInputStream, expectedName: String) {
    val nameLength = input.readUnsignedShort()
    val name = String(readNativeBytes(input, nameLength), Charsets.UTF_8)
    if (name != expectedName) {
        throw PatchException(
            "PairIP native payload order mismatch: expected $expectedName, found $name."
        )
    }
    val pristineLength = input.readInt()
    if (pristineLength <= 0) {
        throw PatchException("Invalid pristine length for $name in $PAIRIP_NATIVE_RESOURCE.")
    }
    val pristineSha = readNativeBytes(input, HASH_LENGTH)
    val finalLength = input.readInt()
    if (finalLength < pristineLength) {
        throw PatchException("Invalid final length for $name in $PAIRIP_NATIVE_RESOURCE.")
    }
    val finalSha = readNativeBytes(input, HASH_LENGTH)
    val rangeCount = input.readInt()
    if (rangeCount <= 0) {
        throw PatchException("Invalid range count for $name in $PAIRIP_NATIVE_RESOURCE.")
    }

    val entryPath = NATIVE_LIBRARY_DIRECTORY + name
    val libraryFile = resourceFile(entryPath)
    if (!libraryFile.isFile) {
        throw PatchException(
            "Could not find $entryPath in the merged APK, so the PairIP-protected native library " +
                "cannot be restored. This patch needs the arm64-v8a build of Android File Viewer. " +
                AFV_VERSION_HINT
        )
    }
    verifyFileIdentity(libraryFile, name, pristineLength.toLong(), pristineSha, "pristine")

    RandomAccessFile(libraryFile, "rw").use { file ->
        repeat(rangeCount) {
            val offset = input.readInt()
            val length = input.readInt()
            if (offset < 0 || length < 0 || offset.toLong() + length > pristineLength.toLong()) {
                throw PatchException(
                    "PairIP native patch range 0x${offset.toString(16)}.." +
                        "0x${(offset.toLong() + length).toString(16)} is outside the " +
                        "pristine $name file. $AFV_VERSION_HINT"
                )
            }
            val bytes = readNativeBytes(input, length)
            file.seek(offset.toLong())
            file.write(bytes)
        }

        val tailLength = input.readInt()
        if (tailLength <= 0) {
            throw PatchException("Invalid tail length for $name in $PAIRIP_NATIVE_RESOURCE.")
        }
        val tail = readNativeBytes(input, tailLength)
        val tailOffset = finalLength - tailLength
        if (tailOffset < pristineLength) {
            throw PatchException(
                "The PairIP native tail for $name overlaps the pristine file ($tailOffset < $pristineLength). " +
                    AFV_VERSION_HINT
            )
        }

        // The gap up to the 16K-aligned tail offset is zero padding.
        file.seek(pristineLength.toLong())
        var remaining = tailOffset - pristineLength
        if (remaining > 0) {
            val zeros = ByteArray(minOf(ZERO_CHUNK_SIZE, remaining))
            while (remaining > 0) {
                val count = minOf(zeros.size, remaining)
                file.write(zeros, 0, count)
                remaining -= count
            }
        }
        file.seek(tailOffset.toLong())
        file.write(tail)
        if (file.length() < finalLength.toLong()) {
            file.setLength(finalLength.toLong())
        }
        if (file.length() != finalLength.toLong()) {
            throw PatchException(
                "Unexpected length ${file.length()} after writing $name, expected $finalLength. " +
                    AFV_VERSION_HINT
            )
        }
    }

    verifyFileIdentity(libraryFile, name, finalLength.toLong(), finalSha, "patched")
}

private fun verifyFileIdentity(
    file: File,
    name: String,
    expectedLength: Long,
    expectedSha: ByteArray,
    label: String,
) {
    if (file.length() != expectedLength) {
        throw PatchException(
            "Unexpected $label $name size: expected $expectedLength bytes, found ${file.length()}. " +
                AFV_VERSION_HINT
        )
    }
    val digest = MessageDigest.getInstance("SHA-256")
    FileInputStream(file).use { stream ->
        val buffer = ByteArray(IO_CHUNK_SIZE)
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    }
    val actualSha = digest.digest()
    if (!actualSha.contentEquals(expectedSha)) {
        throw PatchException(
            "Unexpected $label $name contents: sha256 ${actualSha.toHexString()}, expected " +
                "${expectedSha.toHexString()}. $AFV_VERSION_HINT"
        )
    }
}

private fun readNativeBytes(input: DataInputStream, length: Int): ByteArray {
    if (length < 0 || length > MAX_NATIVE_BLOCK) {
        throw PatchException("Invalid length $length in $PAIRIP_NATIVE_RESOURCE.")
    }
    val bytes = ByteArray(length)
    input.readFully(bytes)
    return bytes
}

private const val MAX_NATIVE_BLOCK = 64 * 1024 * 1024

private fun ByteArray.toHexString(): String {
    val digits = "0123456789abcdef"
    val builder = StringBuilder(size * 2)
    for (byte in this) {
        val value = byte.toInt() and 0xFF
        builder.append(digits[value ushr 4])
        builder.append(digits[value and 0x0F])
    }
    return builder.toString()
}
