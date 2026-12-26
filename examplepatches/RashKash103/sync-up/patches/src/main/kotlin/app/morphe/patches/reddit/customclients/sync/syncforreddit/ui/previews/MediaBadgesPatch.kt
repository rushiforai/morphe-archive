package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.previews

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.requireExtensionMethods
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/previews/MediaBadges;"
private const val SETTLED = "settled(Landroid/view/View;Lxa/d;)V"
private const val INDICATOR = "Lcom/laurencedawson/reddit_sync/ui/views/posts/simple/IndicatorView;"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"

private const val KEY = "sync_up_media_badge"
private const val DETAILS_KEY = "sync_up_media_badge_details"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"

private val STYLES = listOf(
    "sync" to "In the middle, as Sync draws them",
    "words" to "In a corner, in words",
    "icons" to "In a corner, as icons where one says it",
)

/** The row, in a category of its own at the end of *Settings > Images*. */
private val mediaBadgesSettingsPatch = resourcePatch(
    description = "Adds the media badges' setting to Images.",
) {
    execute {
        GatheredSettings.gather(
            "Media badges",
            "Where a picture's badge for a video, a GIF, or an album is drawn",
            ours = listOf(KEY, DETAILS_KEY),
            icon = "outline_image_24",
        )
        document("res/xml/cat_images.xml").use { document ->
            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Media badges")
                category.appendChild(header)
            }
            document.createElement(LIST).let { row ->
                row.setAttribute("android:key", KEY)
                row.setAttribute("android:title", "Where a preview's badge is drawn")
                row.setAttribute("android:entries", "@array/${KEY}_entries")
                row.setAttribute("android:entryValues", "@array/${KEY}_values")
                row.setAttribute("android:defaultValue", STYLES.first().first)
                row.setAttribute("android:summary", "%s")
                category.appendChild(row)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", DETAILS_KEY)
                row.setAttribute("android:title", "Show how long and how many")
                row.setAttribute("android:summary", "A badge in a corner says how long a video " +
                        "runs and how many pictures a gallery holds")
                row.setAttribute("android:defaultValue", "true")
                category.appendChild(row)
            }
            document.documentElement.appendChild(category)
        }
        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            fun array(name: String, items: List<String>) {
                val array = document.createElement("string-array")
                array.setAttribute("name", name)
                items.forEach {
                    val item = document.createElement("item")
                    item.appendChild(document.createTextNode(it))
                    array.appendChild(item)
                }
                resources.appendChild(array)
            }
            array("${KEY}_entries", STYLES.map { it.second })
            array("${KEY}_values", STYLES.map { it.first })
        }
    }
}

@Suppress("unused")
val mediaBadgesPatch = bytecodePatch(
    name = "Media badges",
    description = "Lets the badge on a picture for a video, a GIF, an album, or NSFW be drawn as " +
            "a small label in a corner, in words or as an icon, under Settings > Images.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch, interceptHttpRequests, mediaBadgesSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->$SETTLED")
        Fingerprint(definingClass = EXTENSION_CLASS_DESCRIPTOR, name = "isPatchIncluded")
            .method.returnEarly(true)

        // At the start of the method that hands the badge view its picture, where nothing can
        // branch over it. The badge itself is settled a frame later, after Sync, and anything
        // else, has set it.
        val method = mutableClassDefBy(INDICATOR).methods.firstOrNull {
            it.name == "b" && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Lxa/d;", "I")
        } ?: throw PatchException("Sync no longer sets its media badge")
        method.addInstruction(0, "invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$SETTLED")
    }
}
