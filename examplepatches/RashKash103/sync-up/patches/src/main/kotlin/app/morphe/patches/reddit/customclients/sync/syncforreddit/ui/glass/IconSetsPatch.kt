package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.glass

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import org.w3c.dom.Element

private const val BUNDLED = "icon_sets"

/** The sets offered besides Sync's own, by the folder their icons are bundled in. */
private val SETS = listOf(
    "tabler", "lucide", "phosphor", "material", "mdi", "heroicons", "fluent", "bootstrap", "iconoir",
)

/** What a drawable of Sync's is: which icon of a set stands in for it, and whether filled. */
private data class Icon(val concept: String, val filled: Boolean = false)

/** Every icon of Sync's a set replaces, by the drawable's name. */
private val ICONS = mapOf(
    // The bottom bar.
    "bottom_nav_outline_home_24" to Icon("home"),
    "baseline_home_24" to Icon("home", filled = true),
    "bottom_nav_outline_mail_outline_24" to Icon("mail"),
    "baseline_mail_24" to Icon("mail", filled = true),
    "ic_outline_sync_24" to Icon("grid"),
    "outline_settings_24" to Icon("settings"),
    "ic_settings_white_24dp" to Icon("settings"),
    // The toolbar.
    "ic_search_black_24" to Icon("search"),
    "ic_search_black_24dp" to Icon("search"),
    "ic_search_white_24dp" to Icon("search"),
    "ic_more_vert_white_24dp" to Icon("more"),
    "outline_more_vert_24" to Icon("more"),
    "ic_sort_white_24dp" to Icon("sort"),
    "outline_sort_24" to Icon("sort"),
    "outline_arrow_back_24" to Icon("back"),
    "ic_arrow_back_black_24" to Icon("back"),
    // A post's buttons.
    "outline_arrow_upward_24" to Icon("up"),
    "ic_arrow_upward_white_24dp" to Icon("up"),
    "outline_arrow_downward_24" to Icon("down"),
    "ic_arrow_downward_white_24dp" to Icon("down"),
    "outline_bookmark_border_24" to Icon("bookmark"),
    "outline_bookmark_24" to Icon("bookmark", filled = true),
    "comment_outline" to Icon("comment"),
    "ic_comment_outline" to Icon("comment"),
    "ic_comment_outline_small" to Icon("comment"),
    "outline_comments" to Icon("comment"),
    "ic_comment_white_24dp" to Icon("comment", filled = true),
    "ic_share_white_24dp" to Icon("share"),
    "ic_content_copy_white_24dp" to Icon("copy"),
    "ic_content_copy_black_24dp" to Icon("copy"),
    "ic_file_download_white_24dp" to Icon("download"),
    "outline_download_24" to Icon("download"),
    "ic_open_in_browser_white_24dp" to Icon("external"),
    "ic_close_white_24dp" to Icon("close"),
    "outline_close_24" to Icon("close"),
    // The video player's own buttons, in a feed and in the viewer.
    "ic_play_arrow_white_24dp" to Icon("play", filled = true),
    "outline_play_arrow_24" to Icon("play", filled = true),
    "ic_pause_white_24dp" to Icon("pause", filled = true),
    "outline_pause_24" to Icon("pause", filled = true),
    "ic_skip_previous_white_24dp" to Icon("skip_back", filled = true),
    "outline_skip_previous_24" to Icon("skip_back", filled = true),
    "ic_volume_up_white_24dp" to Icon("volume"),
    "ic_volume_mute_white_24dp" to Icon("volume_off"),
)

/**
 * Sync's vote arrows. Sync draws a vote by coloring the same arrow, so each of these is a
 * choice between the outline and the filled arrow, by whether the button is activated, which
 * the patch has it be while voted.
 */
private val VOTES = setOf(
    "outline_arrow_upward_24", "ic_arrow_upward_white_24dp",
    "outline_arrow_downward_24", "ic_arrow_downward_white_24dp",
)

/**
 * Sync's own themes, given stock Sync's icons, so that a screen the chosen set has not been
 * applied to yet draws Sync's icons rather than nothing. Every screen, dialog, sheet, and
 * popup of Sync's is drawn in one of these or in a theme built on one.
 */
private val THEMES = listOf(
    "RedditSync", "RedditSync.Common", "RedditSync.Activity", "RedditSync.Activity.Swipeable",
    "AbstractImageActivityStyle", "CustomYouTubeVideoStyle", "RemoveAdsActivityStyle",
    "Theme.App.Starting", "EditFragmentStyle.Day", "EditFragmentStyle.Night", "Alert.Dark",
    "Alert.Day", "Popup.Day", "Popup.Night", "SyncPopupDay", "SyncPopupNight",
    "BottomSheet_Rounded", "MaterialBottomSheet", "MaterialTopSheet", "ImagePeekDialogStyle",
    "LoginFragment", "TransparentStyle", "DeviceCredentialHandlerTheme", "PiracyCheckerStyle",
)

private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"
private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val ROW = "$PREFERENCES.defaults.SyncPreference"
private const val ROW_KEY = "sync_up_icon_set"
private const val ROW_ICON = "outline_color_lens_24"

private const val EXTENSION = "Lapp/morphe/extension/syncforreddit/ui/icons/IconSets;"

private fun attr(name: String) = "syncUpIcon_$name"

private fun bundled(path: String): String? =
    object {}.javaClass.classLoader.getResourceAsStream("$BUNDLED/$path")
        ?.use { it.readBytes().toString(Charsets.UTF_8) }

/** The first value of an attribute on the root element of a drawable's XML. */
private fun rootAttribute(xml: String, name: String): String? {
    val root = Regex("<vector[^>]*>", RegexOption.DOT_MATCHES_ALL).find(xml)?.value ?: return null
    return Regex("""$name="([^"]*)"""").find(root)?.groupValues?.get(1)
}

/** The color Sync draws an icon in: its first visible fill or stroke. */
private fun colorOf(name: String, xml: String): String {
    Regex("""android:(?:fillColor|strokeColor)="([^"]*)"""").findAll(xml)
        .map { it.groupValues[1] }
        .firstOrNull { it.isNotEmpty() && !it.matches(Regex("#0{6,8}")) && it != "@android:color/transparent" }
        ?.let { return it }
    return if (name.contains("_black")) "#FF000000" else "#FFFFFFFF"
}

/** A set's icon, drawn at the size and in the color of the icon of Sync's it stands in for. */
private fun drawn(template: String, width: String, height: String, tint: String?, color: String): String {
    val sized = template.replaceFirst(
        "<vector ",
        "<vector android:width=\"$width\" android:height=\"$height\" " +
            (tint?.let { "android:tint=\"$it\" " } ?: ""),
    )
    return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" + sized.replace("@COLOR@", color)
}

/** A drawable that is whichever drawable the screen's theme names for it. */
private fun themed(attribute: String) =
    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
        "<layer-list xmlns:android=\"$ANDROID\">\n" +
        "    <item android:drawable=\"?attr/$attribute\" />\n" +
        "</layer-list>\n"

private val iconSetsResourcePatch = resourcePatch(
    description = "Adds every icon set, the themes that choose between them, and the row that does.",
) {
    execute {
        // Each set's license travels with its icons, as each license asks.
        (SETS).forEach { set ->
            val licence = object {}.javaClass.classLoader.getResourceAsStream("$BUNDLED/$set/LICENSE")
                ?.use { it.readBytes() } ?: throw PatchException("The $set license is not in the bundle")
            get("assets/sync_up_icons/$set/LICENSE").apply { parentFile.mkdirs() }.writeBytes(licence)
        }

        val attributes = linkedSetOf<String>()
        // For each set, including stock Sync, the drawable each attribute names.
        val styles = (listOf("stock") + SETS).associateWith { linkedMapOf<String, String>() }

        ICONS.forEach { (name, icon) ->
            val file = get("res/drawable/$name.xml")
            if (!file.exists()) return@forEach
            val original = file.readText()
            // Stock Sync is the drawing Sync shipped, kept under a name of our own.
            get("res/drawable/sync_up_icon_stock_$name.xml").writeText(original)
            val width = rootAttribute(original, "android:width") ?: "24dp"
            val height = rootAttribute(original, "android:height") ?: "24dp"
            val tint = rootAttribute(original, "android:tint")
            val color = colorOf(name, original)

            val voted = name in VOTES
            val states = if (voted) listOf("" to false, "_on" to true) else listOf("" to icon.filled)
            states.forEach { (suffix, filled) ->
                val attribute = attr(name + suffix)
                attributes += attribute
                styles.getValue("stock")[attribute] = "sync_up_icon_stock_$name"
                SETS.forEach { set ->
                    val template = (if (filled) bundled("$set/${icon.concept}-fill.xml") else null)
                        ?: bundled("$set/${icon.concept}.xml")
                        ?: bundled("$set/${icon.concept}-fill.xml")
                        ?: throw PatchException("$set has no ${icon.concept}")
                    val drawable = "sync_up_icon_${set}_$name$suffix"
                    get("res/drawable/$drawable.xml").writeText(drawn(template, width, height, tint, color))
                    styles.getValue(set)[attribute] = drawable
                }
            }

            if (voted) {
                // Filled while the button is activated, which it is while voted.
                get("res/drawable/sync_up_icon_on_$name.xml").writeText(themed(attr("${name}_on")))
                get("res/drawable/sync_up_icon_off_$name.xml").writeText(themed(attr(name)))
                file.writeText(
                    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                        "<selector xmlns:android=\"$ANDROID\">\n" +
                        "    <item android:state_activated=\"true\" android:drawable=\"@drawable/sync_up_icon_on_$name\" />\n" +
                        "    <item android:drawable=\"@drawable/sync_up_icon_off_$name\" />\n" +
                        "</selector>\n",
                )
            } else {
                file.writeText(themed(attr(name)))
            }
        }

        // Written in the patcher's own form of these files: it calls the attribute's kind
        // `formats`, and a file of attributes of our own is refused.
        get("res/values/attrs.xml").apply {
            val added = attributes.joinToString("") { "  <attr name=\"$it\" formats=\"reference\" />\n" }
            writeText(readText().replace("</resources>", "$added</resources>"))
        }
        get("res/values/styles.xml").apply {
            var text = readText()
            val stockItems = styles.getValue("stock").entries.joinToString("") { (attribute, drawable) ->
                "    <item name=\"$attribute\">@drawable/$drawable</item>\n"
            }
            // Stock Sync's icons in Sync's own themes, so nothing is ever drawn blank.
            THEMES.forEach { theme ->
                val open = Regex("""<style name="${Regex.escape(theme)}"[^>]*?(/?)>""").find(text)
                    ?: return@forEach
                text = if (open.groupValues[1] == "/") {
                    text.replaceRange(open.range, open.value.removeSuffix("/>") + ">\n$stockItems  </style>")
                } else {
                    val close = text.indexOf("</style>", open.range.last)
                    text.substring(0, close) + stockItems + "  " + text.substring(close)
                }
            }
            val sets = styles.entries.joinToString("") { (set, items) ->
                "  <style name=\"SyncUpIcons.$set\" parent=\"\">\n" +
                    items.entries.joinToString("") { (attribute, drawable) ->
                        "    <item name=\"$attribute\">@drawable/$drawable</item>\n"
                    } + "  </style>\n"
            }
            writeText(text.replace("</resources>", "$sets</resources>"))
        }

        // The row choosing a set, in a category of its own after Gestures on General.
        GatheredSettings.gather("Icons", ours = listOf(ROW_KEY))
        document("res/xml/cat_general.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val gestures = (0 until headers.length).map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Gestures" }
                ?.parentNode as? Element
                ?: throw PatchException("No Gestures category to put the icon set's row after")
            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Icons")
                category.appendChild(header)
            }
            document.createElement(ROW).let { row ->
                row.setAttribute("android:key", ROW_KEY)
                row.setAttribute("android:title", "Icon set")
                row.setAttribute("android:summary", "Stock Sync")
                row.setAttribute("app:icon", "@drawable/$ROW_ICON")
                category.appendChild(row)
            }
            gestures.parentNode.insertBefore(category, gestures.nextSibling)
        }
    }
}

@Suppress("unused")
val iconSetsPatch = bytecodePatch(
    name = "Icon sets",
    description = "Lets you choose the icons Sync draws from ten sets: Sync's own, Tabler, Lucide, " +
        "Phosphor, Material Symbols, Material Design Icons, Heroicons, Fluent, Bootstrap, and " +
        "Iconoir, with a preview of each. Starts on Sync's own. Votes and saves are drawn filled.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, iconSetsResourcePatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION->watch(Landroid/app/Application;)V",
            "$EXTENSION->voted(Landroid/view/View;Z)V",
            "$EXTENSION->settle(Lpa/d;)V",
            "$EXTENSION->sheetStarting(Ljava/lang/Object;)V",
            "$EXTENSION->$UNTHEMED",
        )

        // Sync loads some icons with Resources.getDrawable(id), which takes no theme. An icon
        // this patch has turned into a layer naming a theme attribute then draws nothing,
        // which is what left the swipe actions' icons blank (gb/k and gb/m). Each such call in
        // Sync's own code borrows the theme of a screen that is open; one of the same shape,
        // so nothing in the method moves.
        val callers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/laurencedawson/") &&
                !SYNC_SHORT_PACKAGE.matches(classDef.type)
            ) return@classDefForEach
            if (classDef.methods.any { method ->
                    method.implementation?.instructions?.any { it.callsUnthemed() } == true
                }
            ) callers += classDef.type
        }
        var replaced = 0
        callers.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val implementation = method.implementation ?: return@forEach
                implementation.instructions.forEachIndexed { index, instruction ->
                    if (!instruction.callsUnthemed()) return@forEachIndexed
                    val call = instruction as FiveRegisterInstruction
                    method.replaceInstruction(
                        index,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                            "$EXTENSION->$UNTHEMED",
                    )
                    replaced++
                }
            }
        }
        if (replaced == 0) throw PatchException("Sync no longer loads icons without a theme")

        // The base of Sync's sheets, as it starts and before it is shown: the post menu's
        // rows are all bound and worded by then.
        (mutableClassDefBy("Ls9/f;").methods.firstOrNull {
            it.name == "m2" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Sync's sheets no longer start in m2"))
            .addInstruction(0, "invoke-static { p0 }, $EXTENSION->sheetStarting(Ljava/lang/Object;)V")

        // Before any window exists, so the first screen is drawn with the chosen set.
        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION->watch(Landroid/app/Application;)V",
        )

        // Sync colors a vote arrow when it is voted and back when it is not; the arrow is
        // activated alongside, which is what fills it in.
        listOf("UpvoteButton", "DownvoteButton").forEach { button ->
            Fingerprint(
                definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/buttons/$button;",
                name = "f",
                parameters = listOf("Z"),
                returnType = "V",
            ).method.addInstruction(
                0,
                "invoke-static { p0, p1 }, $EXTENSION->voted(Landroid/view/View;Z)V",
            )
        }

        // As a settings screen finishes loading its rows, to wire up the icon set's row.
        Fingerprint(
            definingClass = "Lpa/d;",
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                instructions.count() - 1,
                "invoke-static { p0 }, $EXTENSION->settle(Lpa/d;)V",
            )
        }
    }
}

private const val UNTHEMED =
    "unthemed(Landroid/content/res/Resources;I)Landroid/graphics/drawable/Drawable;"

/** A class of Sync's own under the minifier's short package names, such as `gb/k`. */
private val SYNC_SHORT_PACKAGE = Regex("^L[a-z0-9]{1,3}/[^/]+;$")

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.callsUnthemed(): Boolean {
    if (opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL) return false
    val called = getReference<MethodReference>() ?: return false
    if (called.definingClass != "Landroid/content/res/Resources;" ||
        called.name != "getDrawable" || called.parameterTypes.map { it.toString() } != listOf("I")
    ) return false
    val call = this as? FiveRegisterInstruction ?: return false
    return call.registerC <= 15 && call.registerD <= 15
}
