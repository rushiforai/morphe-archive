package app.czyeru.patches.tasks.misc.branding

import app.czyeru.patches.shared.Constants.COMPATIBILITY_TASKS
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.resourcePatch
import java.io.File

private const val PICTURE_NAME = "czyeru_launcher_picture"
private const val ICON_NAME = "czyeru_launcher"
private const val ICON = "@mipmap/$ICON_NAME"

/** Below this the icon is blurry even on mdpi; an adaptive layer is 432 px on xxxhdpi. */
private const val MIN_PICTURE_SIDE = 192

/** The launcher decodes the file whole, so this keeps the picture to 4 MB of memory. */
private const val MAX_PICTURE_SIDE = 1024

private val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a)

@Suppress("unused")
val customLauncherIconPatch = resourcePatch(
    name = "Custom launcher icon",
    description = "Replaces the home screen icon with a square PNG of your own. Every icon color " +
        "Tasks.org offers in its settings shows the same picture.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TASKS)

    val picturePath by filePathOption(
        key = "iconPicture",
        default = null,
        title = "Icon picture",
        description = "A square PNG, $MIN_PICTURE_SIDE to $MAX_PICTURE_SIDE pixels on each side. " +
            "Home screens trim icons to their own shape, so keep what matters in the middle two thirds.",
        required = true,
        allowedExtensions = listOf("png"),
    )

    execute {
        val bytes = checkedPicture(picturePath)

        get("res/drawable-nodpi/$PICTURE_NAME.png").also { it.parentFile.mkdirs() }.writeBytes(bytes)
        // A white background shows through transparent parts, as most launchers draw legacy icons.
        get("res/mipmap-anydpi/$ICON_NAME.xml").also { it.parentFile.mkdirs() }.writeText(
            """
                <?xml version="1.0" encoding="utf-8"?>
                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                    <background android:drawable="@android:color/white" />
                    <foreground android:drawable="@drawable/$PICTURE_NAME" />
                </adaptive-icon>
            """.trimIndent() + "\n",
        )

        document("AndroidManifest.xml").use { manifest ->
            val entries = listOf(manifest.application("Custom launcher icon")) +
                manifest.launcherEntries("Custom launcher icon")
            for (entry in entries) {
                entry.setAttribute("android:icon", ICON)
                entry.setAttribute("android:roundIcon", ICON)
            }
        }
    }
}

/** The PNG's bytes, or a refusal that says what to change. Nothing is written before this passes. */
private fun checkedPicture(path: String?): ByteArray {
    fun refuse(why: String): Nothing = throw PatchException("Custom launcher icon: $why Nothing was changed.")
    val file = File(path ?: refuse("choose a PNG picture in this patch's options."))
    if (!file.isFile) refuse("$file was not found.")
    val bytes = file.readBytes()
    // A PNG starts with its signature and then the IHDR chunk: length 13, "IHDR", width, height.
    if (bytes.size < 24 || !bytes.copyOfRange(0, 8).contentEquals(PNG_SIGNATURE) ||
        String(bytes, 12, 4, Charsets.US_ASCII) != "IHDR"
    ) {
        refuse("$file is not a PNG picture.")
    }
    val width = bytes.bigEndianInt(16)
    val height = bytes.bigEndianInt(20)
    if (width != height) refuse("the picture is $width x $height pixels; it has to be square.")
    if (width !in MIN_PICTURE_SIDE..MAX_PICTURE_SIDE) {
        refuse("the picture is $width pixels wide; use $MIN_PICTURE_SIDE to $MAX_PICTURE_SIDE.")
    }
    return bytes
}

private fun ByteArray.bigEndianInt(at: Int): Int =
    (this[at].toInt() and 0xff shl 24) or (this[at + 1].toInt() and 0xff shl 16) or
        (this[at + 2].toInt() and 0xff shl 8) or (this[at + 3].toInt() and 0xff)
