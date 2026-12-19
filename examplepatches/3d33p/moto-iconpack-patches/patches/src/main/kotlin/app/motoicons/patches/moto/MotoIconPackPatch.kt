package app.motoicons.patches.moto

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.stringsOption
import app.morphe.patcher.xml.XmlElement
import java.util.logging.Logger

/*
 * Motorola's stock launcher (com.motorola.launcher3) only lists and applies an icon pack when:
 *  1. an activity of the pack declares the com.motorola.launcher.ACTION_ICON_PACK intent action,
 *  2. the pack has res/xml/icon_config.xml (the same item format as appfilter.xml),
 *  3. every icon in that config is an AdaptiveIconDrawable. The launcher fills the layer canvas
 *     with black first, so the artwork gets a solid background plate.
 *
 * This patch works on any icon pack: it needs no bytecode changes, only resources.
 */

private val logger = Logger.getLogger("MotoIconPackPatch")

private const val MOTO_ACTION_ICON_PACK = "com.motorola.launcher.ACTION_ICON_PACK"
private const val MOTO_ACTION_ICON_PACK_CHANGED = "com.motorola.launcher3.ICON_PACK_CHANGED"
private const val PLATE_COLOR_NAME = "moto_icon_plate"
private const val WRAPPER_DIR = "res/drawable-anydpi-v26"

private val RESOURCE_NAME = Regex("^[a-z_][a-z0-9_]*$")
private val COLOR = Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

private val ICON_PACK_ACTIONS = setOf(
    "org.adw.launcher.THEMES",
    "com.novalauncher.THEME",
    "com.teslacoilsw.launcher.THEME",
    "com.gau.go.launcherex.theme",
    "com.anddoes.launcher.THEME",
    "com.fede.launcher.THEME_ICONPACK",
)

/** Writes a new resource file, creating its directory first, as the APK may not have that directory yet. */
private fun writeResource(path: String, text: String) =
    resourceFile(path, copy = false).apply { parentFile?.mkdirs() }.writeText(text)

private fun String.escapeXml() = replace("&", "&amp;").replace("\"", "&quot;")
    .replace("<", "&lt;").replace(">", "&gt;")

/** An appfilter entry kept as its tag and attributes. */
private class Entry(val tag: String, val attributes: Map<String, String>)

private fun XmlElement.toEntries(): List<Entry> = elements()
    .drop(1)
    .map { element -> Entry(element.tag, element.attributeNames.associateWith { element.attribute(it)!! }) }
    .toList()

private val COMPONENT_INFO = Regex("""^ComponentInfo\{([^/\}]+)/([^\}]*)\}$""")
private val PACKAGE_NAME = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")
private val ACTIVITY_NAME = Regex("^\\.?[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)*$")

private fun componentInfo(packageName: String, activity: String) =
    "ComponentInfo{$packageName/${if (activity.startsWith(".")) packageName + activity else activity}}"

private fun String.normalized() = lowercase().filter { it.isLetterOrDigit() }

/** The package of an appfilter item, from its component or package attribute. */
private fun Entry.packageName(): String? {
    val component = attributes["component"]
    if (!component.isNullOrEmpty()) {
        return (COMPONENT_INFO.matchEntire(component)?.groupValues?.get(1) ?: component.substringBefore('/'))
            .ifEmpty { null }
    }
    return attributes["package"]?.removePrefix("PackageInfo{")?.removeSuffix("}")?.ifEmpty { null }
}

/**
 * How Moto Launcher (IconPack.getDrawableName in com.motorola.launcher3) picks an icon for an app:
 *  1. the exact component, compared against lowercased config keys, so it rarely matches CamelCase activities,
 *  2. "package/", which the launcher registers for the FIRST item of each package in the config,
 *  3. <item package="..."> entries.
 * So it effectively matches by package name, and the first item of a package wins. A custom mapping
 * therefore removes every pack item of its package and is written before all other items.
 */
private class CustomMappings(val items: List<Entry>, val packages: Set<String>)

/**
 * Parses the "Custom icon mappings" option. Bad entries are logged and skipped,
 * so one typo does not fail the whole patch.
 */
private fun parseCustomMappings(text: String?, drawables: Set<String>): CustomMappings {
    val items = mutableListOf<Entry>()
    val packages = mutableSetOf<String>()
    if (text.isNullOrBlank()) return CustomMappings(items, packages)

    text.split('\n', ';', ',').map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.forEach { line ->
        val parts = line.split('=', limit = 2).map { it.trim() }
        if (parts.size != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            logger.warning("Custom mapping skipped, expected package=icon_name: $line")
            return@forEach
        }
        val (target, drawable) = parts

        if (drawable !in drawables) {
            val wanted = drawable.normalized()
            val similar = drawables.filter { wanted.isNotEmpty() && wanted in it.normalized() }.sorted().take(10)
            logger.warning(
                "Custom mapping skipped, the pack has no icon named \"$drawable\": $line" +
                    if (similar.isEmpty()) "" else ". Similar icons: ${similar.joinToString()}"
            )
            return@forEach
        }

        val componentMatch = COMPONENT_INFO.matchEntire(target)
        val (packageName, activity) = when {
            componentMatch != null -> componentMatch.groupValues[1] to componentMatch.groupValues[2].ifEmpty { null }
            '/' in target -> target.substringBefore('/') to target.substringAfter('/').ifEmpty { null }
            else -> target to null
        }
        if (!PACKAGE_NAME.matches(packageName) || (activity != null && !ACTIVITY_NAME.matches(activity))) {
            logger.warning("Custom mapping skipped, not a valid package or activity name: $line")
            return@forEach
        }
        if (!packages.add(packageName.lowercase())) {
            logger.warning("Custom mapping skipped, $packageName is already mapped by an earlier entry: $line")
            return@forEach
        }

        // An activity, if given, is kept for other tools reading the config. The package entries do the matching:
        // "ComponentInfo{package/}" is registered as "package/" (lowercased), and package="..." keeps the case.
        if (activity != null) {
            items += Entry("item", mapOf("component" to componentInfo(packageName, activity), "drawable" to drawable))
        }
        items += Entry("item", mapOf("component" to "ComponentInfo{$packageName/}", "drawable" to drawable))
        items += Entry("item", mapOf("package" to packageName, "drawable" to drawable))
        logger.info("Custom mapping: $packageName -> $drawable")
    }
    return CustomMappings(items, packages)
}

@Suppress("unused")
val motoIconPackPatch = patch(
    name = "Moto Launcher support",
    description = "Makes an icon pack work with Motorola's stock launcher (Personalize → Icon packs). " +
        "Adds what the launcher needs and is missing: its intent filter, an icon_config.xml and adaptive " +
        "versions of icons that are not adaptive. Packs that support Moto Launcher already keep their own config. " +
        "Optionally assigns icons to apps of your choice. The pack keeps working with other launchers.",
    default = false,
) {
    // No compatibleWith(): a universal patch that can be applied to any icon pack.

    val plateColor by stringOption(
        key = "plateColor",
        default = "#1C1C1E",
        values = mapOf(
            "Dark glass" to "#1C1C1E",
            "Black" to "#000000",
            "White" to "#FFFFFF",
            "Material dark grey" to "#303030",
        ),
        title = "Background plate color",
        description = "Color behind icons that are not adaptive. Moto Launcher draws transparent areas as black, " +
            "so a solid plate keeps line and translucent icons readable. Use #RRGGBB or #AARRGGBB.",
        required = true,
    ) { it != null && COLOR.matches(it) }

    val inset by intOption(
        key = "inset",
        default = 24,
        values = mapOf("Small icons (30%)" to 30, "Default (24%)" to 24, "Large icons (16%)" to 16),
        title = "Icon inset",
        description = "How far, in percent from 5 to 45, the artwork is shrunk inside the adaptive icon. " +
            "Larger values give smaller icons; about 24% keeps square artwork inside circle masks.",
        required = true,
    ) { it != null && it in 5..45 }

    // The key avoids "icon": Morphe Manager shows a folder picker for text options whose key contains it.
    val packName by stringOption(
        key = "packName",
        default = null,
        title = "Icon pack name",
        description = "Optional. A new name for the pack in Moto Launcher's icon pack picker and in the app " +
            "drawer, e.g. \"Pix (custom)\". Useful when the same pack is installed twice with Clone app. " +
            "Leave empty to keep the pack's own name.",
    )

    val hideAppIcon by booleanOption(
        key = "hideAppIcon",
        default = false,
        title = "Hide the pack's app icon",
        description = "Removes the icon pack's own app from the app drawer and home screen. The icons keep " +
            "working in Moto Launcher, but the pack's app (wallpapers, icon requests, its icon list) can no " +
            "longer be opened. Patch again without this option to get it back.",
        required = true,
    )

    // A list option, so Morphe Manager always shows its list editor with a + button.
    val customMappings by stringsOption(
        key = "customMappings",
        title = "Custom icon mappings",
        description = """
            Optional. Type a mapping into the box and tap + to add it; no file is needed.
            Add one mapping per entry, or several in one entry separated by ; or ,

            Each mapping is:  app package = icon name

            • App package: the app's package name, e.g. com.whatsapp. Find it in the app's
              Play Store link (…?id=com.whatsapp) or in Settings → Apps → the app → App info.
            • Icon name: the name of an icon in this pack. Most pack apps show it when you tap
              or long-press an icon in their icon list. If the name is wrong, the patch log
              lists similar names to pick from.

            Example:
            com.whatsapp = whatsapp_alt
            com.google.android.apps.photos = gallery

            A mapping themes an app the pack misses, or swaps the icon the pack chose for it.
        """.trimIndent(),
    )

    execute {
        // 1. The icon mapping: the pack's own Moto config if it has one, else the appfilter that maps the most apps.
        fun read(path: String): List<Entry> = try {
            if (path.startsWith("assets/")) {
                resourceFile(path).inputStream().use { readXml(it) }.use { it.root.toEntries() }
            } else {
                resourceXml(path).use { it.root.toEntries() }
            }
        } catch (e: Exception) {
            logger.warning("Could not read $path: ${e.message}")
            emptyList()
        }
        fun List<Entry>.itemCount() = count { it.tag == "item" }

        val ownConfig = listDecodableFiles("res/xml*/icon_config.xml")
            .map { it to read(it) }
            .maxByOrNull { (_, entries) -> entries.itemCount() }
            ?.takeIf { (_, entries) -> entries.itemCount() > 0 }
        val (source, entries) = ownConfig
            ?: (listDecodableFiles("res/xml*/appfilter.xml") + listDecodableFiles("assets/appfilter.xml"))
                .map { it to read(it) }
                .maxByOrNull { (_, entries) -> entries.itemCount() }
                ?.takeIf { (_, entries) -> entries.itemCount() > 0 }
            ?: throw PatchException("This app has no appfilter.xml, so it is not an icon pack this patch can convert.")

        val packItems = entries.filter {
            it.tag == "item" && !it.attributes["drawable"].isNullOrEmpty() &&
                (!it.attributes["component"].isNullOrEmpty() || !it.attributes["package"].isNullOrEmpty())
        }
        logger.info("Icon mapping read from $source: ${packItems.size} items")

        // 2. The drawables of the pack and which of them are adaptive icons already.
        val drawableFiles = listDecodableFiles("res/drawable*").groupBy { it.substringAfterLast('/').substringBefore('.') }
        val drawables = drawableFiles.keys

        // User mappings come first and replace every mapping the pack has for the same package.
        val custom = parseCustomMappings(customMappings?.joinToString("\n"), drawables)
        val items = custom.items + packItems.filter { it.packageName()?.lowercase() !in custom.packages }

        // Moto checks calendar entries before anything else, so a custom mapping drops them for its package.
        val calendars = entries.filter { it.tag == "calendar" && it.packageName()?.lowercase() !in custom.packages }
        val calendarDays = calendars.mapNotNull { it.attributes["prefix"] }.distinct()
            .associateWith { prefix -> (1..31).map { "$prefix$it" }.filter { it in drawables } }

        val referenced = items.mapNotNull { it.attributes["drawable"] }.toSet() + calendarDays.values.flatten()

        // An XML drawable in an -anydpi directory is an adaptive icon in practice. Other XML drawables
        // are read, as they may be vectors.
        fun isAdaptive(name: String): Boolean {
            val files = drawableFiles[name] ?: return false
            if (files.any { it.endsWith(".xml") && "-anydpi" in it }) return true
            return files.filter { it.endsWith(".xml") }.any { path ->
                try {
                    resourceXml(path).use { it.root.tag == "adaptive-icon" }
                } catch (e: Exception) {
                    false
                }
            }
        }
        val adaptive = referenced.filter { it in drawables && isAdaptive(it) }.toSet()
        val toWrap = referenced.filter { it in drawables && it !in adaptive && RESOURCE_NAME.matches(it) }.toSet()

        // Wrappers are named prefix + icon name, so a calendar prefix maps onto them too.
        var wrapperPrefix = "moto_"
        while (referenced.any { wrapperPrefix + it in drawables }) wrapperPrefix = "m$wrapperPrefix"
        fun mapped(name: String) = if (name in toWrap) wrapperPrefix + name else name

        // 3. Plate color and adaptive-icon wrappers.
        if (toWrap.isNotEmpty()) {
            resourceXml("res/values/colors.xml", copy = false).use { colors ->
                colors.root.appendChild("color") {
                    setAttribute("name", PLATE_COLOR_NAME)
                    text = plateColor!!
                }
            }
        }
        // Moto Launcher animates the clock app's icon. It treats the foreground as a layer list, takes the hand
        // layers' positions from the clock app's own metadata, and removes the second hand's layer. Wherever
        // those positions fall, artwork in the foreground could be removed, so clock icons carry it in the
        // background beside the plate, under a foreground of empty layers that the launcher may move or drop.
        val clockIcons = items
            .filter { it.packageName()?.contains("clock", ignoreCase = true) == true }
            .mapNotNull { it.attributes["drawable"] }
            .toSet()

        toWrap.forEach { name ->
            val plate = """<item android:drawable="@color/$PLATE_COLOR_NAME" />"""
            val artwork = """<inset android:drawable="@drawable/$name" android:inset="${inset!!}%" />"""
            val (background, foreground) = if (name in clockIcons) {
                val hand = """<item><rotate android:drawable="@android:color/transparent" /></item>"""
                "<background><layer-list>$plate<item>$artwork</item></layer-list></background>" to
                    "<foreground><layer-list>${hand.repeat(8)}</layer-list></foreground>"
            } else {
                """<background android:drawable="@color/$PLATE_COLOR_NAME" />""" to "<foreground>$artwork</foreground>"
            }
            writeResource(
                "$WRAPPER_DIR/$wrapperPrefix$name.xml",
                """
                <?xml version="1.0" encoding="utf-8"?>
                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                    $background
                    $foreground
                </adaptive-icon>
                """.trimIndent() + "\n"
            )
        }

        // A calendar prefix moves to the wrappers when any of its days was wrapped. Days that were
        // adaptive already get an alias under the new name, so all 31 still resolve.
        val movedPrefixes = calendarDays.filterValues { days -> days.any { it in toWrap } }.keys
        val aliases = calendarDays.filterKeys { it in movedPrefixes }.values.flatten().filter { it !in toWrap }
        if (aliases.isNotEmpty()) {
            resourceXml("res/values/drawables.xml", copy = false).use { values ->
                aliases.forEach { name ->
                    values.root.appendChild("item") {
                        setAttribute("type", "drawable")
                        setAttribute("name", wrapperPrefix + name)
                        text = "@drawable/$name"
                    }
                }
            }
        }
        logger.info("Wrapped ${toWrap.size} icons that are not adaptive, ${adaptive.size} are adaptive already")

        // 4. icon_config.xml, pointing at adaptive drawables.
        val config = buildString {
            appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
            appendLine("<resources>")
            appendLine("    <version>1</version>")
            items.forEach { item ->
                val drawable = mapped(item.attributes["drawable"]!!).escapeXml()
                val component = item.attributes["component"]
                val target = if (!component.isNullOrEmpty()) {
                    "component=\"${component.escapeXml()}\""
                } else {
                    "package=\"${item.attributes["package"].orEmpty().escapeXml()}\""
                }
                appendLine("""    <item $target drawable="$drawable" />""")
            }
            calendars.forEach { calendar ->
                val component = calendar.attributes["component"].orEmpty().escapeXml()
                val prefix = calendar.attributes["prefix"].orEmpty()
                val newPrefix = if (prefix in movedPrefixes) wrapperPrefix + prefix else prefix
                appendLine("""    <calendar component="$component" prefix="${newPrefix.escapeXml()}" />""")
            }
            entries.filter { it.tag !in setOf("item", "calendar", "resources", "version") }.forEach { extra ->
                val attributes = extra.attributes.entries.joinToString(" ") { (k, v) -> "$k=\"${v.escapeXml()}\"" }
                appendLine("    <${extra.tag} $attributes />")
            }
            appendLine("</resources>")
        }
        writeResource("res/xml/icon_config.xml", config)

        // 5. Make the pack discoverable by Moto Launcher.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val activities = (manifest.elements("activity") + manifest.elements("activity-alias")).toList()

            if (activities.any { MOTO_ACTION_ICON_PACK in it.intentActions() }) {
                logger.info("Moto intent filter already present")
            } else {
                addMotoIntentFilter(activities)
            }

            // 6. Optionally rename the pack. Moto's picker may read the name from the app, the icon pack
            // activity or its intent filter, so all three get it.
            val newName = packName?.trim()
            if (!newName.isNullOrEmpty()) {
                manifest.elements("application").firstOrNull()?.setAttribute("android:label", newName)
                activities.filter { MOTO_ACTION_ICON_PACK in it.intentActions() }.forEach { activity ->
                    activity.setAttribute("android:label", newName)
                    activity.children("intent-filter")
                        .filter { filter ->
                            filter.children("action").any { it.attribute("android:name") == MOTO_ACTION_ICON_PACK }
                        }
                        .forEach { it.setAttribute("android:label", newName) }
                }
                logger.info("Renamed the pack to \"$newName\"")
            }

            // 7. Optionally hide the pack's own app. Removing the launcher category from the manifest itself,
            // not only disabling the activity, also keeps Android from adding a placeholder "App info" icon.
            if (hideAppIcon == true) {
                val launcherCategories = activities
                    .flatMap { it.children("intent-filter").toList() }
                    .flatMap { it.children("category").toList() }
                    .filter { it.attribute("android:name") == LAUNCHER_CATEGORY }
                launcherCategories.forEach { it.remove() }
                logger.info("Hid the app icon: removed ${launcherCategories.size} launcher entries")
            }
        }
    }
}

private const val LAUNCHER_CATEGORY = "android.intent.category.LAUNCHER"

private fun XmlElement.intentActions() = children("intent-filter")
    .flatMap { it.children("action") }
    .mapNotNull { it.attribute("android:name") }

/** Adds the Moto intent filter to the pack's launcher activity, or else to its icon pack activity. */
private fun addMotoIntentFilter(activities: List<XmlElement>) {
    val target = activities.firstOrNull { activity ->
        activity.children("intent-filter").any { filter ->
            filter.children("action").any { it.attribute("android:name") == "android.intent.action.MAIN" } &&
                filter.children("category").any { it.attribute("android:name") == LAUNCHER_CATEGORY }
        }
    } ?: activities.firstOrNull { activity -> activity.intentActions().any { it in ICON_PACK_ACTIONS } }
        ?: activities.firstOrNull()
        ?: throw PatchException("The manifest has no activity to add the Moto intent filter to.")

    if (target.attribute("android:exported") == "false") target.setAttribute("android:exported", "true")

    target.appendChild("intent-filter") {
        appendChild("action") { setAttribute("android:name", MOTO_ACTION_ICON_PACK) }
        appendChild("action") { setAttribute("android:name", MOTO_ACTION_ICON_PACK_CHANGED) }
        appendChild("category") { setAttribute("android:name", "android.intent.category.DEFAULT") }
    }
    logger.info("Added the Moto intent filter to ${target.attribute("android:name")}")
}
