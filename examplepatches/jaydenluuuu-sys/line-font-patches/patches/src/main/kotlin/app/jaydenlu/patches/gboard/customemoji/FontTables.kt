package app.jaydenlu.patches.gboard.customemoji

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.io.RandomAccessFile

/** Color glyph tables Android can draw. */
private val ANDROID_COLOR_TABLES = setOf("CBDT", "COLR")

/**
 * The table tags of the first font in [file]: a .ttf/.otf file, or the first font of a .ttc
 * collection, which is the one Android uses.
 */
internal fun fontTableTags(file: File): Set<String> = RandomAccessFile(file, "r").use { font ->
    var offset = 0L
    if (font.length() < 12) throw PatchException("${file.name} is too short to be a font file")
    if (font.tag(0) == "ttcf") {
        if (font.readUInt(8) == 0L) throw PatchException("${file.name} is an empty font collection")
        offset = font.readUInt(12)
    }
    val version = font.readUInt(offset)
    if (version != 0x00010000L && font.tag(offset) != "OTTO" && font.tag(offset) != "true") {
        throw PatchException("${file.name} is not a TrueType or OpenType font")
    }
    font.seek(offset + 4)
    val tables = font.readUnsignedShort()
    (0 until tables).map { index -> font.tag(offset + 12 + 16L * index) }.toSet()
}

/**
 * Refuses a font with no color glyphs Android can draw, before it is put in the APK. Apple's own
 * Apple Color Emoji keeps its images in an `sbix` table, which Android does not draw.
 */
internal fun checkFontTables(file: File) {
    val tags = fontTableTags(file)
    if (tags.any(ANDROID_COLOR_TABLES::contains)) return
    if ("sbix" in tags) {
        throw PatchException(
            "${file.name} keeps its emoji in an sbix table (Apple's format), which Android cannot draw. " +
                "Use a version converted for Android, with CBDT/CBLC tables.",
        )
    }
    throw PatchException("${file.name} has no color emoji (CBDT or COLR table)")
}

private fun RandomAccessFile.tag(position: Long): String {
    seek(position)
    val bytes = ByteArray(4)
    readFully(bytes)
    return String(bytes, Charsets.ISO_8859_1)
}

private fun RandomAccessFile.readUInt(position: Long): Long {
    seek(position)
    return readInt().toLong() and 0xFFFFFFFFL
}
