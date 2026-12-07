/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Vendored from hxreborn/morphe-patches (GPL-3.0-only), file
 * patches/src/main/kotlin/app/morphe/patches/shared/BinaryFiles.kt, trimmed
 * to the dex header constants and little-endian read/write helpers used by
 * the Ijiami payload support. Attribution preserved as required.
 */
package app.fyfix.internal.util

internal val DEX_MAGIC = byteArrayOf(0x64, 0x65, 0x78, 0x0a)
internal const val DEX_CHECKSUM_OFFSET = 8
internal const val DEX_SIGNATURE_OFFSET = 12
internal const val DEX_FILE_SIZE_OFFSET = 32
internal const val DEX_MAP_OFF_OFFSET = 52
internal const val DEX_HEADER_SIZE = 0x70
internal const val DEX_MAP_ITEM_SIZE = 12

internal fun ByteArray.readInt(offset: Int) =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8) or
        ((this[offset + 2].toInt() and 0xFF) shl 16) or
        ((this[offset + 3].toInt() and 0xFF) shl 24)

internal fun ByteArray.writeInt(offset: Int, value: Int) {
    this[offset] = value.toByte()
    this[offset + 1] = (value ushr 8).toByte()
    this[offset + 2] = (value ushr 16).toByte()
    this[offset + 3] = (value ushr 24).toByte()
}

internal fun ByteArray.writeShort(offset: Int, value: Int) {
    this[offset] = value.toByte()
    this[offset + 1] = (value ushr 8).toByte()
}

internal fun ByteArray.readShort(offset: Int) =
    (this[offset].toInt() and 0xFF) or ((this[offset + 1].toInt() and 0xFF) shl 8)
