/*
 * Original HushPinterest implementation, 2026, after HushGram's launch screen.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.patch.ImageSize
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.imageOption
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.patchLog
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.pinterest.shared.PatcherMath
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import kotlin.math.max

private const val PATCH = "Custom splash logo"

/** The theme Pinterest's launcher activity wears, which names the launch screen's icon. */
internal const val PINTEREST_LAUNCH_THEME = "Theme.Pinterest.SplashScreen.Launch"

/** The theme the patch adds, which the extension's SplashLogo hands to Android by this name. */
internal const val SPLASH_LOGO_THEME = "HushPinterestSplashLogo"

/** The picture, copied in as it is, and the drawable placing it inside the launch screen's circle. */
internal const val SPLASH_LOGO = "hushpinterest_splash_logo"
internal const val SPLASH_MARK = "hushpinterest_splash_mark"

/**
 * AndroidX's attribute for the launch screen's icon, which Pinterest's launch theme sets, and
 * Android 12's, which AndroidX's Android 12 theme points at AndroidX's. The theme added sets both.
 */
internal const val SPLASH_ICON = "windowSplashScreenAnimatedIcon"
internal const val ANDROID_SPLASH_ICON = "android:$SPLASH_ICON"

/** HushPinterest's mark, carried in the bundle, for a patch with no picture picked. */
internal const val BUNDLED_LOGO = "splash-logo/hushpinterest.png"

/** The longest side taken, in pixels. Android's own process loads the picture on every start. */
internal const val LOGO_MAX_SIDE = 2048

internal const val LOGO_OPTION = "splashLogo"

private fun refuse(why: String): Nothing = throw PatchException("$PATCH: $why")

/** A picture's kind, as its first bytes say, which is also the extension it's copied in with, and its size in pixels. */
internal data class LogoPicture(val extension: String, val width: Int, val height: Int)

/**
 * The kind and size of a PNG, JPEG or WebP picture, read from its header, or null for anything
 * else. Manager patches on the phone, where Java's image classes don't exist, so the header is read
 * here. The size is the one stored, which is what Android draws: it doesn't turn a JPEG by its
 * camera orientation for a drawable.
 */
internal fun readLogoPicture(bytes: ByteArray): LogoPicture? =
    (pngSize(bytes) ?: jpegSize(bytes) ?: webpSize(bytes))?.takeIf { it.width > 0 && it.height > 0 }

private val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

/** A PNG's first chunk is its header: the width and height, four bytes each. */
private fun pngSize(bytes: ByteArray): LogoPicture? {
    if (bytes.size < 24 || PNG_SIGNATURE.indices.any { bytes[it] != PNG_SIGNATURE[it] }) return null
    if (bytes.ascii(12, 4) != "IHDR") return null
    return LogoPicture("png", bytes.int32be(16), bytes.int32be(20))
}

/** The JPEG markers starting a frame, which carry its size: C0 to CF but DHT (C4), JPG (C8) and DAC (CC). */
private val JPEG_FRAMES = (0xC0..0xCF).toSet() - setOf(0xC4, 0xC8, 0xCC)

/** Walks a JPEG's segments to its frame header: precision, then height and width, two bytes each. */
private fun jpegSize(bytes: ByteArray): LogoPicture? {
    if (bytes.size < 4 || bytes.u8(0) != 0xFF || bytes.u8(1) != 0xD8) return null
    var at = 2
    while (at + 1 < bytes.size) {
        if (bytes.u8(at) != 0xFF) return null
        val marker = bytes.u8(at + 1)
        when {
            // A fill byte ahead of the marker.
            marker == 0xFF -> at++
            // Markers with nothing after them.
            marker == 0x01 || marker in 0xD0..0xD8 -> at += 2
            // The end, or the compressed picture, with no frame header before it.
            marker == 0xD9 || marker == 0xDA -> return null
            else -> {
                if (at + 3 >= bytes.size) return null
                val length = bytes.u16be(at + 2)
                if (length < 2) return null
                if (marker in JPEG_FRAMES) {
                    if (at + 8 >= bytes.size) return null
                    return LogoPicture("jpg", bytes.u16be(at + 7), bytes.u16be(at + 5))
                }
                at += 2 + length
            }
        }
    }
    return null
}

/** A WebP's first chunk says how it's coded, and each coding keeps the size its own way. */
private fun webpSize(bytes: ByteArray): LogoPicture? {
    if (bytes.ascii(0, 4) != "RIFF" || bytes.ascii(8, 4) != "WEBP") return null
    return when (bytes.ascii(12, 4)) {
        // Lossy: a key frame's start code, then the width and height, fourteen bits each.
        "VP8 " -> if (bytes.size >= 30 && bytes.u8(23) == 0x9D && bytes.u8(24) == 0x01 && bytes.u8(25) == 0x2A) {
            LogoPicture("webp", bytes.u16le(26) and 0x3FFF, bytes.u16le(28) and 0x3FFF)
        } else null
        // Lossless: its signature byte, then the width and height less one, fourteen bits each.
        "VP8L" -> if (bytes.size >= 25 && bytes.u8(20) == 0x2F) {
            val bits = bytes.u16le(21) or (bytes.u16le(23) shl 16)
            LogoPicture("webp", (bits and 0x3FFF) + 1, ((bits ushr 14) and 0x3FFF) + 1)
        } else null
        // Extended: the canvas's width and height less one, three bytes each.
        "VP8X" -> if (bytes.size >= 30) LogoPicture("webp", bytes.u24le(24) + 1, bytes.u24le(27) + 1) else null
        else -> null
    }
}

private fun ByteArray.u8(at: Int): Int = this[at].toInt() and 0xFF
private fun ByteArray.u16be(at: Int): Int = (u8(at) shl 8) or u8(at + 1)
private fun ByteArray.u16le(at: Int): Int = u8(at) or (u8(at + 1) shl 8)
private fun ByteArray.u24le(at: Int): Int = u16le(at) or (u8(at + 2) shl 16)
private fun ByteArray.int32be(at: Int): Int = (u16be(at) shl 16) or u16be(at + 2)
private fun ByteArray.ascii(at: Int, length: Int): String? =
    if (at + length <= size) String(this, at, length, Charsets.ISO_8859_1) else null

/**
 * How far in from the launch screen icon's edges the picture is drawn, as fractions of the icon's
 * side: left and right first, then top and bottom.
 *
 * Android 12 and newer show an icon with no background of its own through a circle two thirds of
 * the icon across, cut to the phone's icon shape, which always holds that circle. The picture is
 * scaled to fit inside the circle, its corners on it, so none of it is cut whatever its shape.
 * [round] is for a picture whose round shape fills its square, as HushPinterest's mark does: its
 * longer side spans the circle instead.
 */
internal fun logoInsets(width: Int, height: Int, round: Boolean): Pair<Double, Double> {
    val circle = 2.0 / 3.0
    val scale = if (round) circle / max(width, height) else circle / PatcherMath.sqrt(width.toDouble() * width + height.toDouble() * height)
    return (1 - scale * width) / 2 to (1 - scale * height) / 2
}

/**
 * The drawable Android draws as the launch screen's icon: [logo] with [insets] around it. The insets
 * are fractions of the icon's own size, so the picture sits the same whatever size Android draws
 * the icon at.
 */
internal fun splashMarkXml(logo: String, insets: Pair<Double, Double>): String {
    fun percent(fraction: Double) = PatcherMath.fixed(fraction * 100, 4) + "%"
    return """
<?xml version="1.0" encoding="utf-8"?>
<inset xmlns:android="http://schemas.android.com/apk/res/android"
    android:drawable="@drawable/$logo"
    android:insetLeft="${percent(insets.first)}"
    android:insetRight="${percent(insets.first)}"
    android:insetTop="${percent(insets.second)}"
    android:insetBottom="${percent(insets.second)}" />
""".trimStart()
}

private fun Document.styles(): List<Element> {
    val list = getElementsByTagName("style")
    return (0 until list.length).map { list.item(it) as Element }
}

private fun Element.items(): List<Element> {
    val list = getElementsByTagName("item")
    return (0 until list.length).map { list.item(it) as Element }
}

/**
 * Adds [SPLASH_LOGO_THEME] to the decoded res/values/styles.xml: Pinterest's launch theme with
 * [SPLASH_MARK] as the launch screen's icon. The background, its night version and the theme
 * Pinterest moves on to all come from Pinterest's. Refuses unless Pinterest's theme is there and
 * names an icon, so a build drawing its launch screen another way isn't patched blind, and refuses
 * a second theme of this name.
 *
 * A [picked] logo also goes in Pinterest's launch theme itself (#66): Android restarts a task it
 * killed, and starts the app after a force stop, from the manifest's theme, and Android 12 and older
 * never read anything else. Pinterest's logo then stays as [SPLASH_STOCK_THEME], built on the launch
 * theme with Pinterest's icon, which the extension hands Android while the switch is off.
 */
internal fun addSplashTheme(styles: Document, picked: Boolean = false) {
    val all = styles.styles()
    val launch = all.firstOrNull { it.getAttribute("name") == PINTEREST_LAUNCH_THEME }
        ?: refuse("res/values/styles.xml has no $PINTEREST_LAUNCH_THEME")
    val icons = launch.items().filter { it.getAttribute("name").substringAfterLast(':') == SPLASH_ICON }
    if (icons.isEmpty()) refuse("$PINTEREST_LAUNCH_THEME names no launch screen icon")
    if (all.any { it.getAttribute("name") == SPLASH_LOGO_THEME }) refuse("res/values/styles.xml already has a $SPLASH_LOGO_THEME")
    if (picked && all.any { it.getAttribute("name") == SPLASH_STOCK_THEME }) {
        refuse("res/values/styles.xml already has a $SPLASH_STOCK_THEME")
    }
    val mark = "@drawable/$SPLASH_MARK"
    styles.documentElement.appendChild(styles.launchTheme(SPLASH_LOGO_THEME, mark))
    if (!picked) return
    val pinterest = icons.first().textContent
    styles.documentElement.appendChild(styles.launchTheme(SPLASH_STOCK_THEME, pinterest))
    for (icon in icons) icon.textContent = mark
    if (icons.none { it.getAttribute("name") == ANDROID_SPLASH_ICON }) {
        val item = styles.createElement("item")
        item.setAttribute("name", ANDROID_SPLASH_ICON)
        item.textContent = mark
        launch.appendChild(item)
    }
}

/** A theme built on Pinterest's launch theme with [icon] as both launch screen icons. */
private fun Document.launchTheme(name: String, icon: String): Element {
    val style = createElement("style")
    style.setAttribute("name", name)
    style.setAttribute("parent", "@style/$PINTEREST_LAUNCH_THEME")
    for (attribute in listOf(SPLASH_ICON, ANDROID_SPLASH_ICON)) {
        val item = createElement("item")
        item.setAttribute("name", attribute)
        item.textContent = icon
        style.appendChild(item)
    }
    return style
}

/**
 * Pinterest's launch theme as it came, which a build with a picked logo carries since its launch
 * theme itself shows the picked logo (#66). The extension hands it to Android while the switch is off.
 */
internal const val SPLASH_STOCK_THEME = "HushPinterestSplashStock"

/** The experiment Pinterest's check for its holiday launch animation reads (14.46.0). */
internal const val HOLIDAY_EXPERIMENT = "android_holiday_launch_screen_animation"

internal const val HOLIDAY_LAUNCH_HOOK = "Lapp/hushpinterest/extension/pinterest/ui/SplashLogo;->holidayLaunch(I)I"

/**
 * Pinterest's check for its holiday launch animation, the Christmas one of 14.46.0 (#66): the one
 * static method answering a boolean that loads [HOLIDAY_EXPERIMENT]. Its main screen plays the
 * animation over the launch screen when it answers true.
 */
internal fun holidayLaunchGate(): Method =
    methodsWithString(HOLIDAY_EXPERIMENT).filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" && method.implementation != null
    }.one("$PATCH: holiday launch check")

private object BundledLogo

/** HushPinterest's mark as the bundle carries it. */
internal fun bundledLogo(): ByteArray =
    BundledLogo::class.java.classLoader.getResourceAsStream(BUNDLED_LOGO)?.use { it.readBytes() }
        ?: refuse("the patches carry no $BUNDLED_LOGO")

/**
 * Adds the theme, the picture at [picked] (HushPinterest's mark when nothing was picked) and the
 * drawable placing it. Refuses a file that isn't a PNG, JPEG or WebP picture, or one over
 * [LOGO_MAX_SIDE] pixels a side, before anything changes.
 */
internal fun addSplashLogo(picked: String?) {
    val path = picked?.trim().orEmpty()
    val bytes = if (path.isEmpty()) bundledLogo() else File(path).let { file ->
        if (!file.isFile) refuse("can't find the picked logo, $path")
        file.readBytes()
    }
    val picture = readLogoPicture(bytes) ?: refuse("the picked logo isn't a PNG, JPEG or WebP picture, $path")
    if (max(picture.width, picture.height) > LOGO_MAX_SIDE) {
        refuse("the picked logo is ${picture.width} by ${picture.height} pixels. Pick a copy $LOGO_MAX_SIDE pixels a side or smaller")
    }
    // Patcher 2 decodes only the files a patch asks for. The two names are asked for so a build
    // that already has either shows up here and is refused.
    decode("res/values/styles.xml", "res/drawable*/$SPLASH_LOGO.*", "res/drawable*/$SPLASH_MARK.*")
    val res = resourceFile("res")
    val taken = res.listFiles { file -> file.isDirectory && file.name.startsWith("drawable") }.orEmpty()
        .flatMap { it.listFiles().orEmpty().asList() }
        .filter { it.nameWithoutExtension == SPLASH_LOGO || it.nameWithoutExtension == SPLASH_MARK }
    if (taken.isNotEmpty()) refuse("res already has ${taken.first().relativeTo(res).invariantSeparatorsPath}")
    document("res/values/styles.xml").use { addSplashTheme(it, picked = path.isNotEmpty()) }
    val logo = File(res, "drawable-nodpi/$SPLASH_LOGO.${picture.extension}")
    logo.parentFile.mkdirs()
    logo.writeBytes(bytes)
    val mark = File(res, "drawable/$SPLASH_MARK.xml")
    mark.parentFile.mkdirs()
    mark.writeText(splashMarkXml(SPLASH_LOGO, logoInsets(picture.width, picture.height, round = path.isEmpty())))
    patchLog.info(
        "$PATCH: ${if (path.isEmpty()) "HushPinterest's mark" else "the picked logo"}, " +
            "${picture.width} by ${picture.height} ${picture.extension}, added as $SPLASH_LOGO_THEME" +
            if (path.isEmpty()) "." else ", in $PINTEREST_LAUNCH_THEME too, with Pinterest's kept as $SPLASH_STOCK_THEME.",
    )
}

/** The picture picked when patching, which the resource patch below reads as it runs. */
private var logoOption: Option<String>? = null

private val splashLogoResourcesPatch = patch {
    execute {
        addSplashLogo(logoOption?.value)
    }
}

/**
 * A logo picked when patching on the screen Android shows while Pinterest starts. Included in the
 * default selection with its switch off.
 *
 * Android draws that screen itself, from the launch theme, before any of Pinterest's code runs, so
 * the picture has to be in the APK: Manager copies it in as the patch runs. The patch adds a theme
 * next to Pinterest's launch theme with the picture as its icon, and the extension, on Android 13
 * and newer, tells Android to use it for later starts while the switch is on
 * (Activity.getSplashScreen().setSplashScreenTheme). Android keeps that answer itself, so the switch
 * costs a start nothing. Android 12 and older only ever use the manifest's theme.
 *
 * That answer didn't hold for a cold start after a force stop or a killed task's restart, which
 * showed Pinterest's logo (#66), so a picked picture goes in the manifest's launch theme itself and
 * Pinterest's logo stays as a theme to hand back. HushPinterest's own mark stays on Android 13 and
 * newer only. Pinterest 14.46.0 also plays a holiday animation over the launch screen once its code
 * starts; its check answers no through the extension while the switch is on. A second switch, Hide
 * holiday animation, answers no on its own for someone who keeps Pinterest's logo (#75). Its
 * capability is recorded only once the check is hooked, and the logo works whole without it.
 */
@Suppress("unused")
val customSplashLogoPatch = patch(
    name = PATCH,
    description = "Shows a logo you pick on the screen you see while Pinterest starts, in place of Pinterest's " +
        "logo and its holiday animation. Pick the picture in the patch's Logo option when you patch. A picked " +
        "picture is built into the launch screen, so Android 12 and older and the first start after a force stop " +
        "show it even with the switch off. Leave it empty for HushPinterest's logo, shown on Android 13 and newer. " +
        "A switch of its own, Hide holiday animation, skips only the seasonal animation and keeps Pinterest's logo. " +
        "Both start off. Turn them on in HushPinterest settings > Interface.",
) {
    category("Theme")
    dependsOn(settingsPatch, pinterestExtensionPatch, splashLogoResourcesPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    logoOption = imageOption(
        key = LOGO_OPTION,
        default = null,
        title = "Logo",
        description = "A PNG, JPEG or WebP picture, up to $LOGO_MAX_SIDE pixels a side. All of it shows, " +
            "centered inside a circle, so a square picture with a clear background looks best. Leave it " +
            "empty for HushPinterest's logo.",
        required = false,
        allowedExtensions = listOf("png", "jpg", "jpeg", "webp"),
        recommendedSize = ImageSize(512, 512),
    )

    execute {
        requireStatusMethod("customSplashLogo")
        requireStatusMethod("holidayLaunch")
        optionalTarget(PATCH, "holiday launch animation") {
            val gate = holidayLaunchGate()
            val body = gate.instructions()
            val method = mutable(gate)
            // From the last return up, so each index still names its return. Every branch onto a
            // return lands on its hook instead.
            for (at in body.indices.filter { body[it].opcode == Opcode.RETURN }.sortedDescending()) {
                val answer = (body[at] as OneRegisterInstruction).registerA
                method.addInstructionsAtControlFlowLabel(
                    at,
                    """
                        invoke-static/range { v$answer .. v$answer }, $HOLIDAY_LAUNCH_HOOK
                        move-result v$answer
                    """,
                )
            }
            enableCapability("holidayLaunch")
        }
        enableStatus("customSplashLogo")
    }
}
