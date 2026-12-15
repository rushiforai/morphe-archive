package app.bettercord.patches

import app.morphe.patcher.patch.ImageSize
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.colorOption
import app.morphe.patcher.patch.imageOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element
import java.io.File

internal const val DISCORD_PACKAGE = "com.discord"
private const val BRAND_ICON = "bettercord_brand_icon"
private const val BRAND_IMAGE = "bettercord_brand_image"
private const val BRAND_FOREGROUND = "bettercord_brand_foreground"
private const val BRAND_BACKGROUND = "bettercord_brand_background"
private const val BRAND_NOTIF_COLOR = "bettercord_notification_color"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private val PACKAGE_NAME = Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")
private val HEX_COLOR = Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

/** Curated icon & accent palette (plus any custom hex code in Morphe). */
private val ICON_COLORS = mapOf(
    "Bettercord Indigo" to "#6366F1",
    "AMOLED Pitch Black" to "#000000",
    "Discord Dark" to "#23272A",
    "Blurple" to "#5865F2",
    "Midnight Navy" to "#0F172A",
    "Royal Purple" to "#7C3AED",
    "Cyber Cyan" to "#06B6D4",
    "Emerald" to "#10B981",
    "Discord Green" to "#57F287",
    "Sunset Gold" to "#F59E0B",
    "Discord Yellow" to "#FEE75C",
    "Crimson" to "#DC2626",
    "Discord Red" to "#ED4245",
    "Sakura Pink" to "#EC4899",
    "Fuchsia" to "#EB459E",
    "Slate" to "#475569",
)

private val ICON_FRAMING = mapOf(
    "Centered logo (16.7% safe-zone inset)" to "inset",
    "Full-bleed square (0% inset, no border)" to "full",
)

/** The user's image as an Android resource extension, by its first bytes (the file name can lie). */
internal fun imageExtension(bytes: ByteArray): String? = when {
    bytes.size >= 8 && bytes[0] == 0x89.toByte() && bytes[1] == 'P'.code.toByte() &&
        bytes[2] == 'N'.code.toByte() && bytes[3] == 'G'.code.toByte() -> "png"
    bytes.size >= 3 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() && bytes[2] == 0xFF.toByte() -> "jpg"
    bytes.size >= 12 && String(bytes, 0, 4, Charsets.US_ASCII) == "RIFF" &&
        String(bytes, 8, 4, Charsets.US_ASCII) == "WEBP" -> "webp"
    else -> null
}

/** aapt reads a leading @ or ? as a reference and treats quotes and backslashes specially. */
internal fun androidStringValue(text: String): String {
    val escaped = text.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'")
        .replace("\n", "\\n")
    return if (escaped.startsWith("@") || escaped.startsWith("?")) "\\$escaped" else escaped
}

/** Every manifest value that names com.discord itself, renamed so both apps install side by side. */
internal fun renamePackage(manifest: org.w3c.dom.Document, newPackage: String) {
    val root = manifest.documentElement
    root.setAttribute("package", newPackage)
    val prefix = "$DISCORD_PACKAGE."
    fun rename(value: String) = if (value.startsWith(prefix)) newPackage + value.substring(DISCORD_PACKAGE.length) else value
    fun each(tag: String, block: (Element) -> Unit) {
        val nodes = manifest.getElementsByTagName(tag)
        for (i in 0 until nodes.length) block(nodes.item(i) as Element)
    }
    // Android refuses a second app declaring the same permission, and androidx builds this one from getPackageName().
    for (tag in listOf("permission", "uses-permission", "uses-permission-sdk-23")) each(tag) {
        val name = it.getAttribute("android:name")
        if (name.isNotEmpty()) it.setAttribute("android:name", rename(name))
    }
    for (tag in listOf("activity", "activity-alias", "service", "receiver", "provider")) each(tag) {
        for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
            val value = it.getAttribute(attr)
            if (value.startsWith(prefix)) it.setAttribute(attr, rename(value))
        }
    }
    // Two apps can't share a provider authority. Discord builds its file provider's from getPackageName() too.
    each("provider") { provider ->
        val authorities = provider.getAttribute("android:authorities")
        if (authorities.isNotEmpty()) {
            provider.setAttribute("android:authorities", authorities.split(";").joinToString(";", transform = ::rename))
        }
    }
    // Activities sharing an affinity with real Discord's would open in its tasks.
    for (tag in listOf("activity", "activity-alias")) each(tag) {
        val affinity = it.getAttribute("android:taskAffinity")
        if (affinity.startsWith(prefix)) it.setAttribute("android:taskAffinity", rename(affinity))
    }
    each("meta-data") {
        if (it.getAttribute("android:value") == DISCORD_PACKAGE) it.setAttribute("android:value", newPackage)
    }
    each("package") {
        if (it.getAttribute("android:name") == DISCORD_PACKAGE) it.setAttribute("android:name", newPackage)
    }
}

private fun ResourcePatchContext.writeResource(path: String, text: String) {
    get(path, false).apply { parentFile.mkdirs(); writeText(text) }
}

private fun ResourcePatchContext.addColor(name: String, color: String) {
    val colors = get("res/values/colors.xml", false)
    if (!colors.exists()) colors.apply { parentFile.mkdirs(); writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n") }
    document("res/values/colors.xml").use { document ->
        val existing = document.getElementsByTagName("color")
        for (i in 0 until existing.length) {
            val el = existing.item(i) as Element
            if (el.getAttribute("name") == name) {
                el.textContent = color
                return@use
            }
        }
        val element = document.createElement("color")
        element.setAttribute("name", name)
        element.textContent = color
        document.documentElement.appendChild(element)
    }
}

private fun normalizeHexColor(raw: String?): String? =
    raw?.trim()?.takeIf { it.isNotEmpty() }
        ?.let { if (it.length == 7) "#FF${it.substring(1)}" else it }?.uppercase()

private val PACKAGE_MODES = mapOf(
    "Side-by-side next to Discord (Recommended)" to "com.discord.bettercord",
    "Replace stock Discord" to "com.discord",
)

@Suppress("unused")
val customBranding = resourcePatch(
    name = "Custom branding",
    description = "Optional: Install side-by-side next to stock Discord, or pick a custom app name, icon color, and icon picture. " +
        "Leave OFF to keep the normal Discord name and package.",
    default = false,
) {
    compatibleWith(discord)
    section(CORE)
    dependsOn(passkeyErrorHint)
    // A root mount (#121) lays the patched APK over the installed Discord, and Android keeps reading that Discord's own
    // manifest: a new package name can't be mounted over com.discord, and a new name or icon would never show. Morphe's
    // own Custom branding patches are left out of mounts for the same reason.
    // DISABLED means offered but unticked. This rule replaces Morphe's own, which turns `default` into ENABLED/DISABLED,
    // so returning ENABLED here ticked Custom branding for everyone who added the source, despite default = false.
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
    }

    val appName = stringOption(
        key = "appName",
        default = "Bettercord",
        title = "App name",
        description = "Name shown under the icon. Leave as Bettercord, or clear / type Discord to keep the original name.",
        required = false,
    ) { it == null || it.trim().length <= 50 }

    val packageName = stringOption(
        key = "packageName",
        default = "com.discord.bettercord",
        values = PACKAGE_MODES,
        title = "Install mode (Package name)",
        description = "Side-by-side installs next to Play Store Discord without uninstalling it first. Replace overwrites stock Discord.",
        required = true,
    ) { it != null && it.trim().matches(PACKAGE_NAME) }

    val iconBackground = colorOption(
        key = "iconBackground",
        values = ICON_COLORS,
        title = "Icon color",
        description = "The color behind the logo, to tell the two apps apart at a glance. Leave empty for Discord's blurple.",
    ) { it.isNullOrBlank() || it.trim().matches(HEX_COLOR) }

    val appIcon = imageOption(
        key = "appIcon",
        title = "Icon picture",
        description = "Replaces Discord's logo with your own square picture (PNG, JPG or WebP). Icon color still shows " +
            "through any transparent parts. Leave empty to keep Discord's logo.",
        recommendedSize = ImageSize(512, 512),
    ) { it.isNullOrBlank() || File(it).isFile }

    val iconFraming = stringOption(
        key = "iconFraming",
        default = "inset",
        values = ICON_FRAMING,
        title = "Icon picture fit",
        description = "Use Centered logo (16.7% inset) for transparent logos, or Full-bleed square (0% inset) so full square icons fill edge-to-edge without a border.",
    ) { it == null || it == "inset" || it == "full" }

    val notificationColor = colorOption(
        key = "notificationColor",
        values = ICON_COLORS,
        title = "Notification accent color",
        description = "Accent color for Android push notifications (FCM default_notification_color). Leave empty to keep Discord's default.",
    ) { it.isNullOrBlank() || it.trim().matches(HEX_COLOR) }

    finalize {
        val newPackage = packageName.value?.trim().orEmpty()
        if (!newPackage.matches(PACKAGE_NAME))
            throw PatchException("\"$newPackage\" isn't a valid package name. Use lowercase letters, digits and dots, like com.discord.bettercord")
        val name = appName.value?.trim().orEmpty().ifEmpty { "Discord" }
        val image = appIcon.file
        val color = normalizeHexColor(iconBackground.value)
        val notifColor = normalizeHexColor(notificationColor.value)
        val fullBleed = iconFraming.value == "full"

        if (name != "Discord") document("res/values/strings.xml").use { document ->
            val strings = document.getElementsByTagName("string")
            val label = (0 until strings.length).map { strings.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == "app_name" }
                ?: throw PatchException("Discord's app_name string is missing")
            label.textContent = androidStringValue(name)
        }

        if (notifColor != null) addColor(BRAND_NOTIF_COLOR, notifColor)

        val iconChanged = image != null || color != null
        if (iconChanged) {
            addColor(BRAND_BACKGROUND, color ?: "#FF5865F2")
            val foreground = if (image != null) {
                val bytes = image.readBytes()
                val extension = imageExtension(bytes) ?: throw PatchException("The App icon must be a PNG, JPG or WebP image")
                get("res/drawable-nodpi/$BRAND_IMAGE.$extension", false).apply { parentFile.mkdirs(); writeBytes(bytes) }
                // Centered logos use the 72/108 (16.667%) adaptive safe-zone inset; full-bleed icons fill 100% edge-to-edge.
                if (fullBleed) {
                    writeResource("res/drawable-anydpi-v26/$BRAND_FOREGROUND.xml", """
                        <?xml version="1.0" encoding="utf-8"?>
                        <bitmap xmlns:android="$ANDROID_NS" android:src="@drawable/$BRAND_IMAGE" android:gravity="fill" />
                    """.trimIndent() + "\n")
                } else {
                    writeResource("res/drawable-anydpi-v26/$BRAND_FOREGROUND.xml", """
                        <?xml version="1.0" encoding="utf-8"?>
                        <inset xmlns:android="$ANDROID_NS" android:drawable="@drawable/$BRAND_IMAGE" android:inset="16.667%" />
                    """.trimIndent() + "\n")
                }
                // Phones before Android 8 have no adaptive icons and show the image as it is.
                writeResource("res/mipmap-anydpi/$BRAND_ICON.xml", """
                    <?xml version="1.0" encoding="utf-8"?>
                    <bitmap xmlns:android="$ANDROID_NS" android:src="@drawable/$BRAND_IMAGE" android:gravity="fill" />
                """.trimIndent() + "\n")
                "@drawable/$BRAND_FOREGROUND"
            } else {
                writeResource("res/mipmap-anydpi/$BRAND_ICON.xml", """
                    <?xml version="1.0" encoding="utf-8"?>
                    <bitmap xmlns:android="$ANDROID_NS" android:src="@mipmap/ic_logo_square" android:gravity="fill" />
                """.trimIndent() + "\n")
                "@mipmap/ic_logo_foreground"
            }
            // A themed (monochrome) icon only keeps a picture's outline, so a custom image goes without one.
            val monochrome = if (image == null) "\n    <monochrome android:drawable=\"@mipmap/ic_logo_foreground\" />" else ""
            writeResource("res/mipmap-anydpi-v26/$BRAND_ICON.xml", """
                <?xml version="1.0" encoding="utf-8"?>
                <adaptive-icon xmlns:android="$ANDROID_NS">
                    <background android:drawable="@color/$BRAND_BACKGROUND" />
                    <foreground android:drawable="$foreground" />
                """.trimIndent() + monochrome + "\n</adaptive-icon>\n")
        }

        document("AndroidManifest.xml").use { manifest ->
            if (newPackage != DISCORD_PACKAGE) renamePackage(manifest, newPackage)
            val application = manifest.getElementsByTagName("application").item(0) as Element
            if (iconChanged) {
                application.setAttribute("android:icon", "@mipmap/$BRAND_ICON")
                application.setAttribute("android:roundIcon", "@mipmap/$BRAND_ICON")
            }
            if (notifColor != null) {
                val metas = application.getElementsByTagName("meta-data")
                var updated = false
                for (i in 0 until metas.length) {
                    val el = metas.item(i) as Element
                    if (el.getAttribute("android:name") == "com.google.firebase.messaging.default_notification_color") {
                        el.setAttribute("android:resource", "@color/$BRAND_NOTIF_COLOR")
                        el.removeAttribute("android:value")
                        updated = true
                    }
                }
                if (!updated) {
                    val meta = manifest.createElement("meta-data")
                    meta.setAttribute("android:name", "com.google.firebase.messaging.default_notification_color")
                    meta.setAttribute("android:resource", "@color/$BRAND_NOTIF_COLOR")
                    application.appendChild(meta)
                }
            }
        }
    }
}

private val PLAY_UPDATE_VERSION_CODES = mapOf(
    "Maximum (2147483647) — Block Play Store updates (Recommended)" to "2147483647",
    "High (999999999)" to "999999999",
)

@Suppress("unused")
val disablePlayStoreUpdates = resourcePatch(
    name = "Disable Play Store updates",
    description = "Raises AndroidManifest versionCode to 2147483647 so Google Play Store treats stock-package (com.discord) " +
        "installs as up to date and stops prompting or queuing updates. Keep enabled across future Morphe updates.",
    default = true,
) {
    compatibleWith(discord)
    section(CORE)
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.ENABLED
    }

    val versionCode = stringOption(
        key = "versionCode",
        default = "2147483647",
        values = PLAY_UPDATE_VERSION_CODES,
        title = "Version code override",
        description = "Android manifest versionCode written into the patched APK (1 to 2147483647). " +
            "Leaves versionName and Discord's internal build number unchanged.",
        required = true,
    ) { raw ->
        val num = raw?.trim()?.toLongOrNull()
        num != null && num in 1L..Int.MAX_VALUE.toLong()
    }

    finalize {
        val rawCode = versionCode.value?.trim().orEmpty()
        val numericCode = rawCode.toLongOrNull()
        if (numericCode == null || numericCode !in 1L..Int.MAX_VALUE.toLong()) {
            throw PatchException("\"$rawCode\" isn't a valid Android versionCode (expected 1..2147483647).")
        }
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            root.setAttribute("android:versionCode", numericCode.toString())
            // Android's 64-bit longVersionCode shifts versionCodeMajor into the high 32 bits if present.
            if (root.hasAttribute("android:versionCodeMajor")) {
                root.removeAttribute("android:versionCodeMajor")
            }
        }
    }
}
