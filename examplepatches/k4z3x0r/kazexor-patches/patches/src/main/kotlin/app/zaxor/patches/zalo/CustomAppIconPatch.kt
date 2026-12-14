/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ImageSize
import app.morphe.patcher.patch.colorOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.imageOption
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.io.File
import org.w3c.dom.Element

// Launcher icon presets: one LAUNCHER activity-alias per preset, switched at runtime by the
// extension (appearance/CustomIcon). Alias names are a contract with the extension and with
// already-installed builds: never rename them.
private const val ALIAS_PREFIX = "com.zing.zalo.zaxor.icon."
private const val LAUNCHER_TARGET = "com.zing.zalo.ui.ZaloLauncherActivity"
private const val STOCK_LAUNCHER_ALIAS = "com.zing.zalo.ui.SplashActivity"
private const val SHORTCUTS_META_DATA = "android.app.shortcuts"
private const val CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER"
private const val SPLASH_BACKGROUND_COLOR = "zaxor_splash_background"

/** Preset key (resource names, preference value) to alias class suffix. Original uses Zalo's own mipmaps. */
private val bundledPresets = listOf(
    "nature" to "Nature",
    "glitch" to "Glitch",
    "pixel" to "Pixel",
    "amoled" to "Amoled",
    "cyberpunk" to "Cyberpunk",
    "gold" to "Gold",
    "minimal" to "Minimal",
    "stealth" to "Stealth",
    "black_classic" to "BlackClassic",
    "black_inverted" to "BlackInverted",
)
private val bundledLayers = listOf("background", "foreground", "monochrome")

private val customForegroundOption = imageOption(
    key = "customForeground",
    default = null,
    title = "Custom icon: foreground",
    description = "Adaptive icon foreground layer, 432x432 (108dp at xxxhdpi). Keep the art inside the centre 288x288.",
    required = false,
    recommendedSize = ImageSize(432, 432),
)
private val customMonochromeOption = imageOption(
    key = "customMonochrome",
    default = null,
    title = "Custom icon: monochrome",
    description = "Themed-icon silhouette (Android 13+), 432x432, white on transparent.",
    required = false,
    recommendedSize = ImageSize(432, 432),
)
private val customNotificationOption = imageOption(
    key = "customNotification",
    default = null,
    title = "Custom icon: notification",
    description = "Status-bar notification icon, 96x96, white on transparent.",
    required = false,
    recommendedSize = ImageSize(96, 96),
)
private val customBackgroundImageOption = imageOption(
    key = "customBackgroundImage",
    default = null,
    title = "Custom icon: background image",
    description = "Adaptive icon background layer, 432x432. Set this or the background color, not both.",
    required = false,
    recommendedSize = ImageSize(432, 432),
)
private val customBackgroundColorOption = colorOption(
    key = "customBackgroundColor",
    default = null,
    title = "Custom icon: background color",
    description = "Solid adaptive icon background. Set this or the background image, not both.",
    required = false,
)
private val alternateAppNameOption = stringOption(
    key = "alternateAppName",
    default = null,
    title = "Disguise alias: alternate app name",
    description = "Optional custom disguise launcher name (e.g. \"Work Notes\") switchable live inside Aurora Settings without re-patching.",
    required = false,
)

/** `zalo-launcher-shortcut` pinned shortcut: `setActivity(new ComponentName(ctx, "...SplashActivity"))`. */
private object LauncherShortcutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/content/pm/ShortcutInfo;",
    parameters = listOf("Landroid/content/Context;", "I", "Ljava/lang/String;", "Landroid/content/Intent;"),
    filters = listOf(
        string("zalo-launcher-shortcut"),
        string(STOCK_LAUNCHER_ALIAS),
        methodCall(definingClass = "Landroid/content/ComponentName;", name = "<init>",
            location = MatchAfterImmediately()),
    ),
)

/** Legacy launcher badge counters: class name is `getPackageName() + ".ui.SplashActivity"`. */
private object LauncherBadgeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string("content://com.android.badge/badge"),
        string(".ui.SplashActivity"),
    ),
)

/** androidx NotificationCompat.Builder.build(): the only caller of Notification.Builder.build() in Zalo. */
private object NotificationBuildFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Landroid/app/Notification;",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Notification\$Builder;", name = "build"),
        fieldAccess(definingClass = "Landroid/app/Notification;", name = "contentView",
            type = "Landroid/widget/RemoteViews;"),
    ),
)

/** NotificationCompatBuilder(NotificationCompat.Builder): copies the builder's color into setColor(int). */
private object NotificationColorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Notification\$Builder;", name = "setSmallIcon",
            parameters = listOf("I", "I")),
        methodCall(definingClass = "Landroid/app/Notification\$Builder;", name = "setColor"),
    ),
)

private class CustomImages(
    val foreground: File,
    val monochrome: File,
    val notification: File,
    val backgroundImage: File?,
    val backgroundColor: String?,
)

@Suppress("unused")
val customAppIconPatch = patch(
    name = "Adaptive Launcher Icon Studio",
    description = "[15+ Presets] • 11 Adaptive Icons (incl. Black Classic & Black Inverted) + Live Disguise Aliases (Notes, Calculator, Calendar & optional Alternate App Name) + Custom Icon Import • Live switching in Aurora v5.0 Hub without re-patching",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("04 · Appearance")
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)
    customForegroundOption()
    customMonochromeOption()
    customNotificationOption()
    customBackgroundImageOption()
    customBackgroundColorOption()
    alternateAppNameOption()

    execute {
        val custom = readCustomImages()
        val alternateName = alternateAppNameOption.value?.trim()?.takeIf { it.isNotEmpty() }?.take(32)
        addIconResources(custom)
        rewriteManifest(custom != null, alternateName)
        neutralizeSplash()

        registerApplied(PatchId.CUSTOM_APP_ICON, mapOf("custom" to (custom != null), "disguiseName" to (alternateName != null)))
        check(LauncherShortcutFingerprint.matchAll(1..1).size == 1)
        check(LauncherBadgeFingerprint.matchAll(1..1).size == 1)
        check(NotificationBuildFingerprint.matchAll(1..1).size == 1)
        check(NotificationColorFingerprint.matchAll(1..1).size == 1)

        // Pinned launcher shortcut: target the active alias instead of the hardcoded SplashActivity.
        val shortcut = LauncherShortcutFingerprint.method
        val shortcutName = LauncherShortcutFingerprint.instructionMatches[1]
        val shortcutRegister = shortcutName.getInstruction<OneRegisterInstruction>().registerA
        check(shortcutRegister < 16) { "Launcher shortcut register out of invoke range" }
        shortcut.addInstructions(shortcutName.index + 1, """
            invoke-static {v$shortcutRegister}, $CUSTOM_ICON->launcherComponentClass(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$shortcutRegister
        """.trimIndent())

        // Badge counters: swap the ".ui.SplashActivity" suffix once, before every launcher branch uses it.
        val badge = LauncherBadgeFingerprint.method
        val badgeSuffix = LauncherBadgeFingerprint.instructionMatches[1]
        val badgeRegister = badgeSuffix.getInstruction<OneRegisterInstruction>().registerA
        check(badgeRegister < 16) { "Badge suffix register out of invoke range" }
        badge.addInstructions(badgeSuffix.index + 1, """
            invoke-static {v$badgeRegister}, $CUSTOM_ICON->badgeClassSuffix(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$badgeRegister
        """.trimIndent())

        // Notifications: swap the template small icon and color before the platform builder is created.
        val build = NotificationBuildFingerprint.method
        val builderType = NotificationBuildFingerprint.classDef.type
        val templateField = NotificationBuildFingerprint.classDef.fields
            .filter { it.type == "Landroid/app/Notification;" }
        check(templateField.size == 1) { "Expected one Notification template field in $builderType" }
        val template = templateField.single()
        val colorCall = NotificationColorFingerprint.instructionMatches[1]
        check(NotificationColorFingerprint.originalMethod.parameterTypes.single().toString() == builderType)
        val colorLoad = NotificationColorFingerprint.originalMethod.implementation!!.instructions
            .elementAt(colorCall.index - 1)
        val colorField = (colorLoad as? ReferenceInstruction)?.reference as? FieldReference
        check(colorLoad.opcode == Opcode.IGET && colorField != null &&
            colorField.definingClass == builderType && colorField.type == "I") {
            "Notification color field not found before setColor"
        }
        val buildImplementation = build.implementation!!
        check(buildImplementation.registerCount - 1 >= 2) { "Notification build has no two free registers" }
        build.addInstructions(0, """
            iget-object v0, p0, $builderType->${template.name}:Landroid/app/Notification;
            iget v1, p0, $builderType->${colorField.name}:I
            invoke-static {v0, v1}, $CUSTOM_ICON->applyNotification(Landroid/app/Notification;I)I
            move-result v1
            iput v1, p0, $builderType->${colorField.name}:I
        """.trimIndent())

        registerHooks(PatchId.CUSTOM_APP_ICON, shortcut, badge, build)
        attachZaxorSettings("attachAppIcon")
    }
}

private fun readCustomImages(): CustomImages? {
    val foreground = customForegroundOption.value?.takeIf { it.isNotBlank() }
    val monochrome = customMonochromeOption.value?.takeIf { it.isNotBlank() }
    val notification = customNotificationOption.value?.takeIf { it.isNotBlank() }
    val backgroundImage = customBackgroundImageOption.value?.takeIf { it.isNotBlank() }
    val backgroundColor = customBackgroundColorOption.value?.takeIf { it.isNotBlank() }
    val supplied = listOf(foreground, monochrome, notification, backgroundImage, backgroundColor)
    if (supplied.all { it == null }) return null

    check(backgroundImage == null || backgroundColor == null) {
        "Custom app icon: set either the background image or the background color, not both."
    }
    val missing = buildList {
        if (foreground == null) add("foreground")
        if (monochrome == null) add("monochrome")
        if (notification == null) add("notification")
        if (backgroundImage == null && backgroundColor == null) add("background image or background color")
    }
    check(missing.isEmpty()) {
        "Custom app icon: the Custom icon needs a foreground, monochrome, notification and background. " +
            "Missing: ${missing.joinToString()}. Supply all of them, or none to skip the Custom icon."
    }
    if (backgroundColor != null) {
        check(customBackgroundColorOption.colorInt != null) {
            "Custom app icon: background color \"$backgroundColor\" is not a #RRGGBB or #AARRGGBB color."
        }
    }
    fun image(path: String, what: String): File {
        val file = File(path)
        check(file.isFile) { "Custom app icon: $what image not found: $path" }
        check(imageExtension(file) != null) { "Custom app icon: $what image must be PNG, JPEG or WebP: $path" }
        return file
    }
    return CustomImages(
        foreground = image(foreground!!, "foreground"),
        monochrome = image(monochrome!!, "monochrome"),
        notification = image(notification!!, "notification"),
        backgroundImage = backgroundImage?.let { image(it, "background") },
        backgroundColor = backgroundColor,
    )
}

/** File extension Android will accept for the image's actual content, or null. */
private fun imageExtension(file: File): String? {
    val header = file.inputStream().use { stream -> ByteArray(12).also { stream.read(it) } }
    return when {
        header[0] == 0x89.toByte() && header[1] == 'P'.code.toByte() && header[2] == 'N'.code.toByte() -> "png"
        header[0] == 0xFF.toByte() && header[1] == 0xD8.toByte() -> "jpg"
        String(header, 0, 4, Charsets.US_ASCII) == "RIFF" && String(header, 8, 4, Charsets.US_ASCII) == "WEBP" -> "webp"
        else -> null
    }
}

/** Existing decoded directory for [qualifier] (with or without the `-v4` suffix aapt adds), else [qualifier]. */
private fun resDirectory(qualifier: String): File {
    val res = resourceFile("res")
    val existing = listOf(qualifier, "$qualifier-v4").map { res.resolve(it) }.firstOrNull { it.isDirectory }
    return (existing ?: res.resolve(qualifier)).also { it.mkdirs() }
}

private fun bundled(key: String, name: String): ByteArray {
    val path = "/zalo/icon/$key/$name.png"
    val stream = CustomAppIconMarker::class.java.getResourceAsStream(path)
        ?: error("Custom app icon: bundled asset $path is missing from the patches file")
    return stream.use { it.readBytes() }
}

private fun adaptiveIcon(background: String, foreground: String, monochrome: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
        <background android:drawable="$background" />
        <foreground android:drawable="$foreground" />
        <monochrome android:drawable="$monochrome" />
    </adaptive-icon>
""".trimIndent() + "\n"

private fun addIconResources(custom: CustomImages?) {
    val layers = resDirectory("mipmap-xxxhdpi")
    val adaptive = resDirectory("mipmap-anydpi-v26")
    val notifications = resDirectory("drawable-xxxhdpi")

    fun requireNew(file: File) = check(!file.exists()) { "Custom app icon: ${file.name} already exists; applied twice?" }

    for ((key, _) in bundledPresets) {
        val base = "zaxor_icon_$key"
        for (layer in bundledLayers) {
            layers.resolve("${base}_$layer.png").also(::requireNew).writeBytes(bundled(key, layer))
        }
        layers.resolve("$base.png").also(::requireNew).writeBytes(bundled(key, "legacy"))
        adaptive.resolve("$base.xml").also(::requireNew).writeText(adaptiveIcon(
            "@mipmap/${base}_background", "@mipmap/${base}_foreground", "@mipmap/${base}_monochrome"))
        notifications.resolve("${base}_notification.png").also(::requireNew).writeBytes(bundled(key, "notification"))
    }

    if (custom != null) {
        val base = "zaxor_icon_custom"
        fun copy(source: File, directory: File, name: String) {
            directory.resolve("$name.${imageExtension(source)}").also(::requireNew).writeBytes(source.readBytes())
        }
        copy(custom.foreground, layers, "${base}_foreground")
        copy(custom.monochrome, layers, "${base}_monochrome")
        copy(custom.notification, notifications, "${base}_notification")
        val background = if (custom.backgroundImage != null) {
            copy(custom.backgroundImage, layers, "${base}_background")
            "@mipmap/${base}_background"
        } else {
            addColor(resourceFile("res/values/colors.xml"), "res/values/colors.xml", "${base}_background",
                argb(customBackgroundColorOption.colorInt!!))
            "@color/${base}_background"
        }
        adaptive.resolve("$base.xml").also(::requireNew).writeText(adaptiveIcon(
            background, "@mipmap/${base}_foreground", "@mipmap/${base}_monochrome"))
        // Non-adaptive variant next to the bundled presets' legacy PNGs (anydpi-v26 still wins on API 26+).
        layers.resolve("$base.xml").also(::requireNew).writeText(legacyIcon(background, "@mipmap/${base}_foreground"))
    }
}

/**
 * Background and foreground stacked, expanded by 25% on each side so the visible square is the
 * centre 72dp of the 108dp layers, as an adaptive icon would show it.
 */
private fun legacyIcon(background: String, foreground: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <inset xmlns:android="http://schemas.android.com/apk/res/android" android:inset="-25%">
        <layer-list>
            <item android:drawable="$background" />
            <item android:drawable="$foreground" />
        </layer-list>
    </inset>
""".trimIndent() + "\n"

private fun argb(color: Int) = "#%08x".format(color)

/** Adds `<color name=name>value</color>` to a values file, creating the file if the config does not exist yet. */
private fun addColor(file: File, path: String, name: String, value: String) {
    if (!file.exists()) {
        file.parentFile.mkdirs()
        file.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
    }
    document(path).use { document ->
        val colors = document.getElementsByTagName("color")
        check((0 until colors.length).none { (colors.item(it) as Element).getAttribute("name") == name }) {
            "Custom app icon: color/$name already exists"
        }
        val color = document.createElement("color")
        color.setAttribute("name", name)
        color.textContent = value
        document.documentElement.appendChild(color)
    }
}

private fun Element.childElements(tag: String): List<Element> {
    val nodes = childNodes
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.filter { it.tagName == tag }
}

private data class AliasSpec(val alias: String, val icon: String, val roundIcon: String, val label: String)

private fun rewriteManifest(hasCustom: Boolean, alternateAppName: String?) {
    document("AndroidManifest.xml").use { document ->
        val application = document.getElementsByTagName("application").item(0) as Element
        if (hasCustom) {
            // App info, package installers and file managers read the application icon, not the alias icon.
            for (attribute in listOf("android:icon", "android:roundIcon")) {
                check(application.hasAttribute(attribute)) { "Custom app icon: <application> has no $attribute" }
                application.setAttribute(attribute, "@mipmap/zaxor_icon_custom")
            }
        }
        val aliases = application.childElements("activity-alias")
        val stock = aliases.singleOrNull {
            it.getAttribute("android:name") == STOCK_LAUNCHER_ALIAS || it.getAttribute("android:name") == ".ui.SplashActivity"
        } ?: error("Custom app icon: $STOCK_LAUNCHER_ALIAS alias not found")
        check(aliases.none { it.getAttribute("android:name").startsWith(ALIAS_PREFIX) }) {
            "Custom app icon: icon aliases already exist; applied twice?"
        }

        // Keep SplashActivity enabled and exported (Zalo's own launcher shortcut intent targets it),
        // but it is no longer what the launcher shows.
        var removed = 0
        for (filter in stock.childElements("intent-filter")) {
            for (category in filter.childElements("category")) {
                if (category.getAttribute("android:name") == CATEGORY_LAUNCHER) {
                    filter.removeChild(category)
                    removed++
                }
            }
        }
        check(removed == 1) { "Custom app icon: expected one LAUNCHER category on SplashActivity, found $removed" }

        val shortcuts = stock.childElements("meta-data").singleOrNull {
            it.getAttribute("android:name") == SHORTCUTS_META_DATA
        } ?: error("Custom app icon: android.app.shortcuts meta-data not found on SplashActivity")
        val label = stock.getAttribute("android:label").ifEmpty { "@string/app_name" }

        val presets = buildList {
            add(AliasSpec("Original", "@mipmap/ic_launcher", "@mipmap/ic_launcher_round", label))
            for ((key, alias) in bundledPresets) {
                add(AliasSpec(alias, "@mipmap/zaxor_icon_$key", "@mipmap/zaxor_icon_$key", label))
            }
            if (hasCustom) {
                add(AliasSpec("Custom", "@mipmap/zaxor_icon_custom", "@mipmap/zaxor_icon_custom", label))
            }
            // Live-switchable App Name Disguise aliases (reusing existing clean-room adaptive icons).
            add(AliasSpec("DisguiseNotes", "@mipmap/zaxor_icon_stealth", "@mipmap/zaxor_icon_stealth", "Notes"))
            add(AliasSpec("DisguiseCalculator", "@mipmap/zaxor_icon_minimal", "@mipmap/zaxor_icon_minimal", "Calculator"))
            add(AliasSpec("DisguiseCalendar", "@mipmap/zaxor_icon_amoled", "@mipmap/zaxor_icon_amoled", "Calendar"))
            if (alternateAppName != null) {
                add(AliasSpec("DisguiseCustom", "@mipmap/zaxor_icon_stealth", "@mipmap/zaxor_icon_stealth", alternateAppName))
            }
        }
        val enabledAlias = if (hasCustom) "Custom" else "Original"
        var anchor: org.w3c.dom.Node = stock
        for (spec in presets) {
            val element = document.createElement("activity-alias")
            element.setAttribute("android:name", ALIAS_PREFIX + spec.alias)
            element.setAttribute("android:targetActivity", LAUNCHER_TARGET)
            element.setAttribute("android:enabled", (spec.alias == enabledAlias).toString())
            element.setAttribute("android:exported", "true")
            element.setAttribute("android:label", spec.label)
            element.setAttribute("android:icon", spec.icon)
            element.setAttribute("android:roundIcon", spec.roundIcon)
            val filter = document.createElement("intent-filter")
            filter.appendChild(document.createElement("action").also {
                it.setAttribute("android:name", "android.intent.action.MAIN")
            })
            filter.appendChild(document.createElement("category").also {
                it.setAttribute("android:name", CATEGORY_LAUNCHER)
            })
            element.appendChild(filter)
            // Direct Share targets and manifest shortcuts are read only from the enabled main activity.
            element.appendChild(shortcuts.cloneNode(true))
            application.insertBefore(element, anchor.nextSibling)
            anchor = element
        }
    }
}

/**
 * Splash follows the launched alias: on Android 12+ no style sets the platform splash icon, so the
 * system uses the alias icon; on 10/11 the androidx compat splash gets a transparent icon. The
 * background becomes neutral (white, black at night) instead of Zalo blue with the Zalo wordmark.
 */
private fun neutralizeSplash() {
    addColor(resourceFile("res/values/colors.xml"), "res/values/colors.xml", SPLASH_BACKGROUND_COLOR, "#ffffffff")
    val res = resourceFile("res")
    val night = res.listFiles()!!.map { it.name }
        .firstOrNull { it == "values-night" || it == "values-night-v8" } ?: "values-night"
    addColor(res.resolve("$night/colors.xml"), "res/$night/colors.xml", SPLASH_BACKGROUND_COLOR, "#ff000000")

    // Resources are decoded lazily, so list what can be decoded rather than what is on disk.
    val styleFiles = listDecodableFiles("res/values*/styles.xml").sorted()
    var splashStyles = 0
    var removedIcons = 0
    var startBackgrounds = 0
    for (path in styleFiles) {
        document(path).use { document ->
            val styles = document.getElementsByTagName("style")
            for (index in 0 until styles.length) {
                val style = styles.item(index) as Element
                val items = style.childElements("item")
                fun set(name: String, value: String): Boolean {
                    val item = items.singleOrNull { it.getAttribute("name") == name } ?: return false
                    item.textContent = value
                    return true
                }
                fun remove(name: String) {
                    items.filter { it.getAttribute("name") == name }.forEach {
                        style.removeChild(it)
                        removedIcons++
                    }
                }
                when (style.getAttribute("name")) {
                    "ThemeDefault.Splash" -> {
                        check(set("windowSplashScreenAnimatedIcon", "@android:color/transparent")) {
                            "Custom app icon: ThemeDefault.Splash in $path has no windowSplashScreenAnimatedIcon"
                        }
                        set("windowSplashScreenBackground", "@color/$SPLASH_BACKGROUND_COLOR")
                        set("android:navigationBarColor", "@color/$SPLASH_BACKGROUND_COLOR")
                        splashStyles++
                    }
                    "Theme.SplashScreen" -> remove("android:windowSplashScreenAnimatedIcon")
                    "ThemeDefault.Start" -> {
                        remove("android:windowSplashScreenAnimatedIcon")
                        if (set("android:windowSplashScreenBackground", "@color/$SPLASH_BACKGROUND_COLOR")) startBackgrounds++
                    }
                }
            }
        }
    }
    check(splashStyles >= 1) { "Custom app icon: ThemeDefault.Splash style not found" }
    check(removedIcons >= 2) {
        "Custom app icon: expected android:windowSplashScreenAnimatedIcon in Theme.SplashScreen and ThemeDefault.Start (v31), removed $removedIcons"
    }
    check(startBackgrounds >= 1) { "Custom app icon: ThemeDefault.Start (v31) splash background not found" }

    // Starting window before Android 12 (and the window background behind the app): a plain color.
    val windowBackgrounds = listDecodableFiles("res/drawable*/splash_window_background.xml")
        .map { resourceFile(it) }.filter { it.isFile }
    check(windowBackgrounds.size == 1) {
        "Custom app icon: expected one splash_window_background.xml, found ${windowBackgrounds.size}"
    }
    windowBackgrounds.single().writeText("""
        <?xml version="1.0" encoding="utf-8"?>
        <layer-list xmlns:android="http://schemas.android.com/apk/res/android" android:opacity="opaque">
            <item android:drawable="@color/$SPLASH_BACKGROUND_COLOR" />
        </layer-list>
    """.trimIndent() + "\n")
}

private object CustomAppIconMarker
