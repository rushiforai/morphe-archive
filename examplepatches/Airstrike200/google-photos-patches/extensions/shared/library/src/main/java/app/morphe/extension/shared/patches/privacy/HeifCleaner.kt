package app.morphe.extension.shared.patches.privacy

import java.io.IOException
import java.io.RandomAccessFile

/**
 * Takes the metadata out of a HEIC, HEIF or AVIF file, in place. Its index says where every part is
 * by position, so nothing in front of the picture is moved: metadata is overwritten where it
 * stands, and only what follows the last part the picture needs is cut off. The picture's own bytes
 * are not touched.
 */
internal object HeifCleaner {
    private const val FULL_BOX = 4
    private const val EXIF_HEAD = 4
    private const val EXIF_READ = 256 * 1024
    private const val BLOCK = 64 * 1024
    private const val VERSION_SHIFT = 24
    private const val METHOD_FILE = 0
    private const val METHOD_IDAT = 1
    private const val MAX_ITEMS = 1 shl 16
    private const val MAX_PIECES = 1024

    private val PICTURE_BOXES = setOf("ftyp", "meta", "mdat", "moov")
    private val SEQUENCE_METADATA = setOf("udta", "meta", "uuid")

    // Properties that hold text or times about the photo rather than how to draw it.
    private val TOLD_PROPERTIES = setOf("udes", "crtt", "mdft")
    private val EMPTY_XMP = "<x:xmpmeta xmlns:x=\"adobe:ns:meta/\"/>".toByteArray(Charsets.US_ASCII)

    /** A box: its [body] runs from after its header to [end]; [start] is where its size is. */
    private class Box(val type: String, val start: Long, val body: Long, val end: Long)

    /** An item's bytes in the file, which can be in several pieces. */
    private class Piece(val at: Long, val length: Long)

    private class Item(val id: Long, val type: String, val content: String)

    /** Throws when the file cannot be read as HEIF, in which case it is not clean. */
    @Throws(IOException::class)
    fun clean(file: RandomAccessFile) {
        val top = topLevel(file)
        val meta = top.firstOrNull { it.type == "meta" } ?: throw IOException("HEIF without an index")
        val parts = children(file, meta.body + FULL_BOX, meta.end)
        val pieces = locations(file, parts, file.length())
        items(file, parts).filter(::isMetadata).forEach { item ->
            wipeItem(file, item, pieces[item.id].orEmpty())
        }
        parts.filter { it.type == "uuid" }.forEach { wipeBox(file, it) }
        properties(file, parts).filter { it.type in TOLD_PROPERTIES }.forEach {
            zero(file, minOf(it.body + FULL_BOX, it.end), it.end)
        }
        top.filter { it.type == "moov" }.forEach { cleanSequence(file, it) }

        val last = top.last { it.type in PICTURE_BOXES }
        top.filter { it.type !in PICTURE_BOXES && it.end <= last.start }
            .forEach { wipeBox(file, it) }
        // What follows is a motion photo's clip or a maker's own data.
        file.setLength(last.end)
    }

    /** The file's outer boxes; what follows a complete picture and is no box ends the list. */
    private fun topLevel(file: RandomAccessFile): List<Box> {
        val boxes = ArrayList<Box>()
        var at = 0L
        while (at < file.length()) {
            val box = boxAt(file, at, file.length())
            if (box == null) {
                val complete = boxes.mapTo(HashSet()) { it.type }.containsAll(setOf("meta", "mdat"))
                if (complete) break
                throw IOException("Broken HEIF box at $at")
            }
            boxes.add(box)
            at = box.end
        }
        if (boxes.firstOrNull()?.type != "ftyp") throw IOException("Not a HEIF file")
        return boxes
    }

    private fun children(file: RandomAccessFile, from: Long, until: Long): List<Box> {
        val boxes = ArrayList<Box>()
        var at = from
        while (at < until) {
            val box = boxAt(file, at, until) ?: throw IOException("Broken HEIF box at $at")
            boxes.add(box)
            at = box.end
        }
        return boxes
    }

    private fun boxAt(file: RandomAccessFile, at: Long, until: Long): Box? {
        if (until - at < 8) return null
        file.seek(at)
        val short = file.readInt().toLong() and 0xFFFFFFFFL
        val type = text(file, 4)
        val size =
            when (short) {
                0L -> until - at
                1L -> if (until - at < 16) return null else file.readLong()
                else -> short
            }
        val body = file.filePointer
        val printable = type.all { it in ' '..'~' }
        return Box(type, at, body, at + size).takeIf {
            printable && size >= body - at && size <= until - at
        }
    }

    private fun items(file: RandomAccessFile, parts: List<Box>): List<Item> {
        val list = parts.firstOrNull { it.type == "iinf" } ?: return emptyList()
        file.seek(list.body)
        val countBytes = if (file.readInt() ushr VERSION_SHIFT == 0) 2 else 4
        return children(file, list.body + FULL_BOX + countBytes, list.end)
            .filter { it.type == "infe" }
            .map { item(file, it) }
    }

    private fun item(file: RandomAccessFile, box: Box): Item {
        file.seek(box.body)
        val version = file.readInt() ushr VERSION_SHIFT
        val id = number(file, if (version >= 3) 4 else 2)
        file.readUnsignedShort() // protection
        // Before version 2 an item has no type, only the mime type of what it holds.
        val type = if (version >= 2) text(file, 4) else "mime"
        string(file, box.end) // name
        return Item(id, type, if (type == "mime") string(file, box.end) else "")
    }

    private fun isMetadata(item: Item): Boolean =
        when (item.type) {
            "Exif",
            "uri " -> true
            "mime" -> !item.content.startsWith("image/")
            else -> false
        }

    /** Where each item's bytes are, by item id. */
    private fun locations(
        file: RandomAccessFile,
        parts: List<Box>,
        fileEnd: Long,
    ): Map<Long, List<Piece>> {
        val box = parts.firstOrNull { it.type == "iloc" } ?: throw IOException("HEIF without places")
        val data = parts.firstOrNull { it.type == "idat" }
        file.seek(box.body)
        val version = file.readInt() ushr VERSION_SHIFT
        val sizes = file.readUnsignedShort()
        val offsetBytes = sizes ushr 12
        val lengthBytes = sizes ushr 8 and 0xF
        val baseBytes = sizes ushr 4 and 0xF
        val indexBytes = if (version == 0) 0 else sizes and 0xF
        val count = number(file, if (version < 2) 2 else 4)
        if (count > MAX_ITEMS) throw IOException("HEIF with $count items")
        val found = HashMap<Long, List<Piece>>()
        repeat(count.toInt()) {
            val id = number(file, if (version < 2) 2 else 4)
            val method = if (version == 0) METHOD_FILE else file.readUnsignedShort() and 0xF
            val elsewhere = file.readUnsignedShort() != 0
            val base = number(file, baseBytes)
            val origin = if (method == METHOD_IDAT) data?.body else 0L
            val inPieces = file.readUnsignedShort()
            if (inPieces > MAX_PIECES) throw IOException("HEIF item in $inPieces pieces")
            val pieces =
                List(inPieces) {
                    number(file, indexBytes)
                    val offset = number(file, offsetBytes)
                    val length = number(file, lengthBytes)
                    Piece((origin ?: -1L) + base + offset, length)
                }
            val inFile =
                !elsewhere &&
                    origin != null &&
                    method <= METHOD_IDAT &&
                    pieces.all { it.at >= 0 && it.length > 0 && it.at + it.length <= fileEnd }
            // An item that is placed some other way is left out here, so wiping it fails.
            if (inFile) found[id] = pieces
        }
        return found
    }

    private fun wipeItem(file: RandomAccessFile, item: Item, pieces: List<Piece>) {
        if (pieces.isEmpty()) throw IOException("HEIF metadata in an unknown place")
        val total = pieces.sumOf { it.length }
        val instead = if (item.type == "Exif") exifInstead(file, pieces, total) else xmpInstead(item)
        val blank: Byte = if (item.type == "mime") ' '.code.toByte() else 0
        val fits = instead.takeIf { it.size <= total } ?: ByteArray(0)
        var written = 0
        pieces.forEach { piece ->
            val count = minOf(piece.length, (fits.size - written).toLong()).toInt()
            file.seek(piece.at)
            file.write(fits, written, count)
            written += count
            fill(file, piece.at + count, piece.at + piece.length, blank)
        }
    }

    /** EXIF that keeps only the orientation, behind the position its TIFF part starts at. */
    private fun exifInstead(file: RandomAccessFile, pieces: List<Piece>, total: Long): ByteArray {
        val old = ByteArray(minOf(total, EXIF_READ.toLong()).toInt())
        var read = 0
        for (piece in pieces) {
            val count = minOf(piece.length, (old.size - read).toLong()).toInt()
            file.seek(piece.at)
            file.readFully(old, read, count)
            read += count
        }
        val start =
            if (old.size < EXIF_HEAD) {
                -1L
            } else {
                EXIF_HEAD + old.take(EXIF_HEAD).fold(0L) { sum, b -> sum shl 8 or (b.toLong() and 0xFF) }
            }
        val orientation =
            if (start in 0L until old.size) {
                MinimalExif.orientation(old, start.toInt())
            } else {
                MinimalExif.UPRIGHT
            }
        return byteArrayOf(0, 0, 0, 6) + MinimalExif.block(orientation)
    }

    private fun xmpInstead(item: Item): ByteArray =
        if ("xml" in item.content) EMPTY_XMP else ByteArray(0)

    private fun properties(file: RandomAccessFile, parts: List<Box>): List<Box> =
        parts
            .filter { it.type == "iprp" }
            .flatMap { children(file, it.body, it.end) }
            .filter { it.type == "ipco" }
            .flatMap { children(file, it.body, it.end) }

    private fun cleanSequence(file: RandomAccessFile, moov: Box) {
        val parts = children(file, moov.body, moov.end)
        val tracks = parts.filter { it.type == "trak" }.flatMap { children(file, it.body, it.end) }
        (parts + tracks).filter { it.type in SEQUENCE_METADATA }.forEach { wipeBox(file, it) }
    }

    /** Makes [box] free space of the same size. */
    private fun wipeBox(file: RandomAccessFile, box: Box) {
        file.seek(box.start + 4)
        file.write("free".toByteArray(Charsets.US_ASCII))
        zero(file, box.body, box.end)
    }

    private fun zero(file: RandomAccessFile, from: Long, until: Long) = fill(file, from, until, 0)

    private fun fill(file: RandomAccessFile, from: Long, until: Long, with: Byte) {
        if (from >= until) return
        val block = ByteArray(minOf(until - from, BLOCK.toLong()).toInt()) { with }
        file.seek(from)
        var left = until - from
        while (left > 0L) {
            val count = minOf(left, block.size.toLong()).toInt()
            file.write(block, 0, count)
            left -= count
        }
    }

    private fun number(file: RandomAccessFile, bytes: Int): Long {
        var value = 0L
        repeat(bytes) { value = value shl 8 or file.readUnsignedByte().toLong() }
        return value
    }

    private fun text(file: RandomAccessFile, length: Int): String =
        String(ByteArray(length).also(file::readFully), Charsets.ISO_8859_1)

    /** Text up to a 0 byte, or up to [until]. */
    private fun string(file: RandomAccessFile, until: Long): String = buildString {
        while (file.filePointer < until) {
            val byte = file.readUnsignedByte()
            if (byte == 0) break
            append(byte.toChar())
        }
    }
}
