package app.crack.gradle

import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.tukaani.xz.ARM64Options
import org.tukaani.xz.ARMThumbOptions
import org.tukaani.xz.FilterOptions
import org.tukaani.xz.LZMA2Options
import org.tukaani.xz.X86Options
import org.tukaani.xz.XZOutputStream
import java.io.File

/** The largest dictionary a library is compressed with, which is what unpacking it takes in memory. */
private const val MAX_DICTIONARY = 64 shl 20

/** The XZ preset of the plugins' bytecode. A megabyte of it comes out no smaller with a higher one. */
private const val BYTECODE_PRESET = 6

/**
 * Writes the native library [source], built for [abi], to [target] as XZ. The filter for the ABI's
 * machine code turns relative branch targets into absolute ones, which repeat, and the dictionary
 * spans the whole library. The stream names its filters, so whoever unpacks it needs only an XZ reader.
 */
internal fun compressLibrary(source: File, target: File, abi: String) {
    val library = source.readBytes()
    val machineCode: FilterOptions? = when (abi) {
        "arm64-v8a" -> ARM64Options()
        "armeabi-v7a" -> ARMThumbOptions()
        "x86", "x86_64" -> X86Options()
        else -> null
    }
    val lzma = LZMA2Options(LZMA2Options.PRESET_MAX).apply {
        dictSize = library.size.coerceIn(LZMA2Options.DICT_SIZE_MIN, MAX_DICTIONARY)
    }
    target.parentFile.mkdirs()
    XZOutputStream(target.outputStream(), listOfNotNull(machineCode, lzma).toTypedArray()).use { it.write(library) }
}

/**
 * Writes every Hermes bytecode file under [directory] to [target] as one XZ stream, in which what
 * the files share is written once. The stream is a tar archive of the files by their paths in
 * [directory], in the order of the paths, so `tar -xJ` unpacks it. The Palace patch reads it with
 * a reader of its own, which knows only plain files with paths under 100 characters; the writer
 * fails on a longer one.
 */
internal fun packBytecode(directory: File, target: File) {
    val files = directory.walk()
        .filter { it.isFile && it.extension == "hbc" }
        .map { it.relativeTo(directory).invariantSeparatorsPath to it }
        .sortedBy { it.first }
        .toList()
    target.parentFile.mkdirs()
    TarArchiveOutputStream(XZOutputStream(target.outputStream(), LZMA2Options(BYTECODE_PRESET))).use { output ->
        for ((path, file) in files) {
            val bytecode = file.readBytes()
            output.putArchiveEntry(TarArchiveEntry(path).apply {
                size = bytecode.size.toLong()
                setModTime(0L)
            })
            output.write(bytecode)
            output.closeArchiveEntry()
        }
    }
}
