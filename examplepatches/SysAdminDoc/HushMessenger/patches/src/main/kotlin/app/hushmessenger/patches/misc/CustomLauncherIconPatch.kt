package app.hushmessenger.patches.misc

import app.hushmessenger.patches.MessengerTarget
import app.hushmessenger.patches.coexist.validateVersionCode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val LAUNCHER_ICON_PATCH = "Custom launcher icon"
internal const val LAUNCHER_ICON_KEY = "iconStyle"
internal const val LAUNCHER_PICTURE_KEY = "iconPicture"
/** The resource name a picture of your own is written under, in res/drawable-nodpi. */
internal const val LAUNCHER_PICTURE = "hush_launcher_picture"
internal const val LAUNCHER_PICTURE_LIMIT = 1_048_576L
/** The icon's full size at mdpi, in dp: anything smaller comes out blurry on every screen. */
internal const val LAUNCHER_PICTURE_MIN = 108

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val ADAPTIVE_ICON = "adaptive-icon"

/**
 * The two looks #107 asked for, Hushfeed's plain styles. Each one draws Messenger's own themed-icon
 * shape (the adaptive icon's monochrome layer) in one color on a solid background, so no artwork ships.
 */
internal enum class LauncherIconStyle(val key: String, val label: String, val background: String, val glyph: String) {
    WHITE_ON_BLACK("white-on-black", "White on black", "#ff000000", "#ffffffff"),
    BLACK_ON_WHITE("black-on-white", "Black on white", "#ffffffff", "#ff000000"),
}

private fun refuse(reason: String): Nothing = throw PatchException("$LAUNCHER_ICON_PATCH: $reason. Nothing was changed.")

/** The chosen style by key or label, or a refusal that names the ones there are. */
internal fun launcherIconStyle(raw: String?): LauncherIconStyle {
    val key = raw?.trim().orEmpty()
    return LauncherIconStyle.entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.label.equals(key, ignoreCase = true) }
        ?: refuse("\"$key\" isn't a style. Pick one of ${LauncherIconStyle.entries.joinToString { it.key }}")
}

/**
 * The application's icon, `@mipmap/launcher_icon` on 584.1. The default launcher entry draws it, and Messenger sets no
 * round icon. One that differs would keep the old look on launchers that prefer it, so the patch refuses instead.
 */
internal fun applicationIcon(manifest: Document): String {
    val application = manifest.getElementsByTagName("application").item(0) as? Element ?: refuse("the manifest has no application")
    val icon = application.getAttribute("android:icon").takeIf { it.isNotEmpty() } ?: refuse("the app has no icon")
    val round = application.getAttribute("android:roundIcon")
    if (round.isNotEmpty() && round != icon) refuse("the app has a separate round icon ($round)")
    return icon
}

/** `@mipmap/launcher_icon` or `@com.facebook.orca:mipmap/launcher_icon` as type and name, or null for anything else. */
internal fun appResource(reference: String): Pair<String, String>? {
    val match = Regex("""@(?:([\w.]+):)?(\w+)/([\w.]+)""").matchEntire(reference.trim()) ?: return null
    if (match.groupValues[1] == "android") return null
    return match.groupValues[2] to match.groupValues[3]
}

/** The decoded glob that covers [icon] and every resource named after it, so one decode call reads them all. */
internal fun launcherIconGlob(icon: Pair<String, String>) = "res/${icon.first}*/${icon.second}*.xml"

/** The one decoded configuration of [icon] that is an adaptive icon (`res/mipmap-anydpi/launcher_icon.xml` on 584.1). */
internal fun adaptiveIconPath(decoded: List<String>, icon: Pair<String, String>, read: (String) -> Document): String {
    val (type, name) = icon
    val configurations = decoded.filter { path ->
        val folder = path.substringBeforeLast('/', "")
        path.substringAfterLast('/') == "$name.xml" && (folder == "res/$type" || folder.startsWith("res/$type-"))
    }
    val adaptive = configurations.filter { runCatching { read(it).documentElement.tagName == ADAPTIVE_ICON }.getOrDefault(false) }
    return adaptive.singleOrNull() ?: when {
        adaptive.isEmpty() -> refuse("Messenger's icon @$type/$name has no adaptive version. Use an unmodified Messenger ${MessengerTarget.supportedApks()}")
        else -> refuse("Messenger's icon has ${adaptive.size} adaptive versions (${adaptive.joinToString()}), so it can't tell which one the launcher shows")
    }
}

private fun Element.layer(tag: String): Element? =
    (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>().firstOrNull { it.tagName == tag }

/** The themed-icon picture the icon's monochrome layer draws, or a refusal when it has none to reuse. */
internal fun monochromeReference(icon: Document): Pair<String, String> {
    val root = icon.documentElement
    if (root?.tagName != ADAPTIVE_ICON) refuse("the icon isn't an adaptive icon")
    val drawable = root.layer("monochrome")?.getAttribute("android:drawable").orEmpty()
    return appResource(drawable) ?: refuse("the icon has no themed-icon layer to draw the logo from")
}

/**
 * Restyles one adaptive icon in place: the background becomes a solid color, and the foreground draws the monochrome
 * layer's picture tinted with the style's color. A bitmap's tint uses SRC_IN, so only the logo's shape takes the color.
 * Both layers are written inline, which AdaptiveIconDrawable reads when a layer names no drawable, so Messenger's own
 * drawables stay as they are for everything else that draws them. The monochrome layer stays, so Android 13 themed
 * icons still work. Every check runs before the first change.
 */
internal fun restyleLauncherIcon(icon: Document, style: LauncherIconStyle) {
    val (type, name) = monochromeReference(icon)
    val root = icon.documentElement
    val background = root.layer("background") ?: refuse("the icon has no background layer")
    val foreground = root.layer("foreground") ?: refuse("the icon has no foreground layer")
    if (!root.hasAttribute("xmlns:android")) root.setAttribute("xmlns:android", ANDROID_NS)
    background.drawInline(icon.createElement("color").apply { setAttribute("android:color", style.background) })
    foreground.drawInline(icon.createElement("bitmap").apply {
        setAttribute("android:src", "@$type/$name")
        setAttribute("android:tint", style.glyph)
    })
}

/** A picture of your own, as it goes in the APK: its bytes and the extension its resource file takes. */
internal class LauncherPicture(val bytes: ByteArray, val extension: String) {
    val path get() = "res/drawable-nodpi/$LAUNCHER_PICTURE.$extension"
}

private fun ByteArray.u16(at: Int) = ((this[at].toInt() and 0xFF) shl 8) or (this[at + 1].toInt() and 0xFF)
private fun ByteArray.u32(at: Int) = (u16(at) shl 16) or u16(at + 2)

/** A PNG's width and height from its IHDR chunk, or null when the bytes don't start like a PNG. */
internal fun pngSize(bytes: ByteArray): Pair<Int, Int>? {
    val signature = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
    if (bytes.size < 24 || !bytes.copyOfRange(0, 8).contentEquals(signature) || String(bytes, 12, 4, Charsets.US_ASCII) != "IHDR") return null
    return bytes.u32(16) to bytes.u32(20)
}

/** A JPEG's width and height from its first start-of-frame segment, or null when there's none to read. */
internal fun jpegSize(bytes: ByteArray): Pair<Int, Int>? {
    if (bytes.size < 4 || bytes[0] != 0xFF.toByte() || bytes[1] != 0xD8.toByte()) return null
    var at = 2
    while (at + 8 < bytes.size) {
        if (bytes[at] != 0xFF.toByte()) return null
        val marker = bytes[at + 1].toInt() and 0xFF
        when {
            marker == 0xFF -> at++
            marker == 0x01 || marker in 0xD0..0xD8 -> at += 2
            marker in 0xC0..0xCF && marker != 0xC4 && marker != 0xC8 && marker != 0xCC -> return bytes.u16(at + 7) to bytes.u16(at + 5)
            else -> {
                val length = bytes.u16(at + 2)
                if (length < 2) return null
                at += 2 + length
            }
        }
    }
    return null
}

/** The picture types Android draws from an app's resources, by extension, each with how to read its size. */
internal val LAUNCHER_PICTURE_FORMATS: Map<String, (ByteArray) -> Pair<Int, Int>?> = linkedMapOf(
    "png" to ::pngSize, "jpg" to ::jpegSize, "jpeg" to ::jpegSize,
)

/** Reads the chosen picture, or refuses with the reason when it isn't a square .png or .jpg of 108 pixels or more and 1 MB or less. */
internal fun readLauncherPicture(path: String): LauncherPicture {
    val file = File(path.trim())
    val extension = file.extension.lowercase()
    val size = LAUNCHER_PICTURE_FORMATS[extension] ?: refuse("${file.name} isn't a .png or .jpg file")
    if (!file.isFile) refuse("${file.path} doesn't exist or isn't a file")
    if (file.length() > LAUNCHER_PICTURE_LIMIT) refuse("${file.name} is ${file.length()} bytes, over the 1,048,576-byte (1 MB) limit")
    val bytes = file.inputStream().use { it.readNBytes(LAUNCHER_PICTURE_LIMIT.toInt() + 1) }
    if (bytes.size > LAUNCHER_PICTURE_LIMIT) refuse("${file.name} grew past the 1,048,576-byte (1 MB) limit while it was read")
    val (width, height) = size(bytes) ?: refuse("${file.name} doesn't read as a .$extension picture")
    if (width != height) refuse("${file.name} is $width by $height pixels. Crop it to a square first")
    if (width < LAUNCHER_PICTURE_MIN) refuse("${file.name} is $width by $height pixels, smaller than $LAUNCHER_PICTURE_MIN by $LAUNCHER_PICTURE_MIN")
    return LauncherPicture(bytes, if (extension == "jpeg") "jpg" else extension)
}

/**
 * Puts a picture of your own on one adaptive icon in place: the background layer draws it over the whole icon and the
 * foreground goes clear, so the launcher's mask cuts the picture to its shape. The monochrome layer stays, so Android 13
 * themed icons still show Messenger's logo. Every check runs before the first change.
 */
internal fun pictureLauncherIcon(icon: Document) {
    val root = icon.documentElement
    if (root?.tagName != ADAPTIVE_ICON) refuse("the icon isn't an adaptive icon")
    val background = root.layer("background") ?: refuse("the icon has no background layer")
    val foreground = root.layer("foreground") ?: refuse("the icon has no foreground layer")
    if (!root.hasAttribute("xmlns:android")) root.setAttribute("xmlns:android", ANDROID_NS)
    background.drawInline(icon.createElement("bitmap").apply {
        setAttribute("android:src", "@drawable/$LAUNCHER_PICTURE")
        setAttribute("android:gravity", "fill")
    })
    foreground.drawInline(icon.createElement("color").apply { setAttribute("android:color", "#00000000") })
}

private fun Element.drawInline(drawable: Element) {
    removeAttribute("android:drawable")
    while (firstChild != null) removeChild(firstChild)
    appendChild(drawable)
}

private fun readXml(file: File): Document =
    DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)

@Suppress("unused")
val customLauncherIconPatch = patch(
    name = LAUNCHER_ICON_PATCH,
    description = "Makes Messenger's home screen icon white on black, black on white, or a square picture of your own. Pick it and its style or picture in Morphe Manager's Expert mode. Works as soon as you patch it in, with no switch.",
    default = false,
) {
    category("Theme")
    compatibleWith(MessengerTarget.COMPATIBILITY)

    val style by stringOption(
        key = LAUNCHER_ICON_KEY,
        default = LauncherIconStyle.WHITE_ON_BLACK.key,
        values = LauncherIconStyle.entries.associate { it.label to it.key },
        title = "Icon style",
        description = "White on black draws Messenger's logo in white on a black icon. Black on white draws it in black on a white one.",
        required = true,
    )

    val iconPicture by filePathOption(
        key = LAUNCHER_PICTURE_KEY,
        default = null,
        title = "Your own picture",
        description = "A square .png or .jpg, at least 108 by 108 pixels and 1 MB or smaller, that fills the whole icon in place of the style. Leave it empty to use the style.",
        required = false,
    ) { it.isNullOrBlank() || File(it.trim()).extension.lowercase() in LAUNCHER_PICTURE_FORMATS }

    execute {
        validateVersionCode(packageMetadata.versionCode)
        val chosen = launcherIconStyle(style)
        val picture = iconPicture?.takeIf { it.isNotBlank() }?.let(::readLauncherPicture)
        val icon = applicationIcon(readXml(resourceFile("AndroidManifest.xml")))
        val resource = appResource(icon) ?: refuse("the app's icon $icon isn't one of Messenger's own resources")
        val path = adaptiveIconPath(decode(launcherIconGlob(resource)), resource) { readXml(resourceFile(it)) }
        if (picture == null) {
            // A dry run on a throwaway copy: a refusal leaves the icon file as it was.
            restyleLauncherIcon(readXml(resourceFile(path)), chosen)
            document(path).use { restyleLauncherIcon(it, chosen) }
            return@execute
        }
        val target = resourceFile(picture.path)
        if (target.exists()) refuse("${picture.path} is already in the APK. Start with the stock APK")
        pictureLauncherIcon(readXml(resourceFile(path)))
        target.parentFile.mkdirs()
        target.writeBytes(picture.bytes)
        document(path).use { pictureLauncherIcon(it) }
    }
}
