package app.gautam.patches.snapchat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val TABLE_SHA256 = "f731ef6a8c461a8597303833e51de540d0c06c4a46732a6cf98520fe11087517"
private val darkColorOffsets = intArrayOf(
    43_421_856, // color 0x7f06023f, the dark palette's native background
    63_036_820, // style 0x7f140434, attribute 0x7f040292
    63_038_856, // style 0x7f14047b, attribute 0x7f040292
)

internal val snapchatBuild = Compatibility(
    packageName = "com.snapchat.android",
    name = "Snapchat",
    apkFileType = ApkFileType.APK,
    signatures = setOf("2f1caafca1ed30d0b4e38863eefabea0e815711fa4cf79b822519a8259d95a58"),
    targets = listOf(AppTarget(version = "14.35.1.0", versionCode = 332472)),
)

internal fun applyOledColors(table: ByteArray) {
    val digest = MessageDigest.getInstance("SHA-256").digest(table)
    val expected = TABLE_SHA256.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    require(digest.contentEquals(expected)) { "The resource table does not match the supported Snapchat build." }
    for (offset in darkColorOffsets) {
        require((0 until 3).all { table[offset + it] == 0x12.toByte() } && table[offset + 3] == 0xff.toByte()) {
            "The expected opaque dark background is missing at offset $offset."
        }
    }
    for (offset in darkColorOffsets) {
        table.fill(0, offset, offset + 3)
    }
}

@Suppress("unused")
val oledBackground = patch(
    name = "OLED black native backgrounds",
    description = "Use pure black for three native dark-theme background values in Snapchat 14.35.1.0.",
) {
    compatibleWith(snapchatBuild)
    execute {
        val resourceTable = resourceFile("resources.arsc")
        val bytes = resourceTable.readBytes()
        applyOledColors(bytes)
        resourceTable.writeBytes(bytes)
    }
}
