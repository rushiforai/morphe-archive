package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.aipatterns

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.privateSettingsPatch
import app.morphe.patches.util.requireExtensionMethods
import org.w3c.dom.Element

private const val EXTENSION = "Lapp/morphe/extension/syncforreddit/ui/aipatterns/"
private const val EXTENSION_CLASS_DESCRIPTOR = "${EXTENSION}AiPatterns;"
private const val SETTINGS_CLASS_DESCRIPTOR = "${EXTENSION}AiSettings;"
private const val SEEN = "seen(Ljava/lang/Object;Ljava/lang/Object;)V"
private const val DRAWN = "drawn(Ljava/lang/Object;Landroid/graphics/drawable/Drawable;)V"
private const val SETTLE = "settle(Lpa/d;)V"

/** The zooming view a large still is drawn in. It keeps its name, being a library's. */
private const val THE_ZOOMING_VIEW =
    "Lcom/davemorrissey/labs/subscaleview/SubsamplingScaleImageView;"
private const val AN_IMAGE_SOURCE = "Lcom/davemorrissey/labs/subscaleview/ImageSource;"
private const val A_VIEW_STATE = "Lcom/davemorrissey/labs/subscaleview/ImageViewState;"

/** The view a smaller still is drawn in, a library's too. */
private const val THE_PHOTO_VIEW = "Luk/co/senab/photoview/PhotoView;"

/** Every one of Sync's settings screens. */
private const val SETTINGS_SCREEN = "Lpa/d;"

private const val BUNDLED = "sync_up_ai_patterns"
private const val ON_PHONE = "sync_up_ai_check"
private const val ONLINE = "sync_up_ai_online"
private const val ONLINE_WHEN = "sync_up_ai_online_when"
private const val OPENAI_KEY = "sync_up_ai_openai_key"
private const val GOOGLE_ACCOUNT = "sync_up_ai_google_account"

private val ON_PHONE_CHOICES = listOf(
    "every" to "Every picture I open",
    "asked" to "Only when I ask",
    "never" to "Never",
)
private val ONLINE_CHOICES = listOf(
    "none" to "Nothing",
    "openai" to "OpenAI",
    "google" to "Google Verify AI (Untested)",
)
private val ONLINE_WHEN_CHOICES = listOf(
    "asked" to "Only when I ask",
    "every" to "Every picture I open",
)

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"
private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val LIST = "$PREFERENCES.defaults.SyncListPreference"
private const val ROW = "$PREFERENCES.defaults.SyncPreference"

private fun bundled(name: String) =
    object {}.javaClass.classLoader.getResourceAsStream("$BUNDLED/$name")?.use { it.readBytes() }
        ?: throw PatchException("$name is missing from the bundle")

/** A white vector drawing of Material's (Apache 2.0), 24 by 24. */
private fun icon(path: String) =
    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
        "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
        "    android:width=\"24dp\"\n" +
        "    android:height=\"24dp\"\n" +
        "    android:viewportWidth=\"24\"\n" +
        "    android:viewportHeight=\"24\">\n" +
        "    <path\n" +
        "        android:fillColor=\"#FFFFFFFF\"\n" +
        "        android:pathData=\"$path\" />\n" +
        "</vector>\n"

/** The patterns and their license into the app's assets, and the rows into Media. */
private val aiPatternsResourcesPatch = resourcePatch(
    description = "Adds the AI image patterns and their settings.",
) {
    execute {
        get("assets/sync_up_ai_patterns.bin").apply { parentFile.mkdirs() }
            .writeBytes(bundled("patterns.bin"))
        get("assets/sync_up_ai_patterns_LICENSE.txt").writeBytes(bundled("LICENSE.txt"))

        // The sparkle that has come to mean "AI" across apps: Material's `auto_awesome`.
        get("res/drawable/sync_up_ai_sparkle.xml").writeText(
            icon(
                "M19,9l1.25,-2.75L23,5l-2.75,-1.25L19,1l-1.25,2.75L15,5l2.75,1.25L19,9z" +
                    "M11.5,9.5L9,4L6.5,9.5L1,12l5.5,2.5L9,20l2.5,-5.5L17,12L11.5,9.5z" +
                    "M19,15l-1.25,2.75L15,19l2.75,1.25L19,23l1.25,-2.75L23,19l-2.75,-1.25L19,15z",
            ),
        )
        // A cloud, Material's `cloud`, for the row that asks an online service.
        get("res/drawable/sync_up_ai_cloud.xml").writeText(
            icon(
                "M19.35,10.04C18.67,6.59 15.64,4 12,4 9.11,4 6.6,5.64 5.35,8.04 2.34,8.36 0," +
                    "10.91 0,14c0,3.31 2.69,6 6,6h13c2.76,0 5,-2.24 5,-5 0,-2.64 -2.05,-4.78 " +
                    "-4.65,-4.96z",
            ),
        )

        GatheredSettings.gather(
            "AI pictures",
            "When pictures are checked for signs of AI, on the phone or online",
            ours = listOf(ON_PHONE, ONLINE, ONLINE_WHEN, OPENAI_KEY, GOOGLE_ACCOUNT),
            icon = "outline_image_24",
        )
        document("res/xml/cat_images.xml").use { document ->
            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "AI pictures")
                category.appendChild(header)
            }
            fun row(type: String, attributes: Map<String, String>) {
                document.createElement(type).let { row ->
                    attributes.forEach { (name, value) -> row.setAttribute(name, value) }
                    category.appendChild(row)
                }
            }
            row(
                LIST,
                mapOf(
                    "android:key" to ON_PHONE,
                    "android:title" to "Check on this phone",
                    "android:entries" to "@array/${ON_PHONE}_entries",
                    "android:entryValues" to "@array/${ON_PHONE}_values",
                    "android:defaultValue" to ON_PHONE_CHOICES.first().first,
                    "android:summary" to "%s. Nothing is uploaded. With Battery Saver on, only " +
                        "when you ask, from the picture's menu.",
                ),
            )
            row(
                LIST,
                mapOf(
                    "android:key" to ONLINE,
                    "android:title" to "Also check online with",
                    "android:entries" to "@array/${ONLINE}_entries",
                    "android:entryValues" to "@array/${ONLINE}_values",
                    "android:defaultValue" to ONLINE_CHOICES.first().first,
                    "android:summary" to "%s. Uploads the picture, on your own account.",
                ),
            )
            row(
                LIST,
                mapOf(
                    "android:key" to ONLINE_WHEN,
                    "android:title" to "When to check online",
                    "android:entries" to "@array/${ONLINE_WHEN}_entries",
                    "android:entryValues" to "@array/${ONLINE_WHEN}_values",
                    "android:defaultValue" to ONLINE_WHEN_CHOICES.first().first,
                    "android:summary" to "%s. Every picture uses more of your account's quota " +
                        "and may cost more.",
                ),
            )
            row(
                ROW,
                mapOf(
                    "android:key" to OPENAI_KEY,
                    "android:title" to "OpenAI API key",
                    "android:summary" to "Not set",
                ),
            )
            row(
                ROW,
                mapOf(
                    "android:key" to GOOGLE_ACCOUNT,
                    "android:title" to "Google service account",
                    "android:summary" to "Not set",
                ),
            )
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
            for ((key, choices) in listOf(
                ON_PHONE to ON_PHONE_CHOICES,
                ONLINE to ONLINE_CHOICES,
                ONLINE_WHEN to ONLINE_WHEN_CHOICES,
            )) {
                array("${key}_entries", choices.map { it.second })
                array("${key}_values", choices.map { it.first })
            }
        }
    }
}

@Suppress("unused")
val aiPatternsPatch = bytecodePatch(
    name = "Label AI pictures",
    description = "Labels a picture in the viewer that carries the pattern Google's or " +
        "OpenAI's image models leave, checked on the phone, and optionally asks OpenAI or " +
        "Google on your own account.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch, privateSettingsPatch, aiPatternsResourcesPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$SEEN",
            "$EXTENSION_CLASS_DESCRIPTOR->$DRAWN",
            "$SETTINGS_CLASS_DESCRIPTOR->$SETTLE",
        )

        Fingerprint(definingClass = EXTENSION_CLASS_DESCRIPTOR, name = "isPatchIncluded")
            .method.returnEarly(true)
        Fingerprint(definingClass = SETTINGS_CLASS_DESCRIPTOR, name = "isPatchIncluded")
            .method.returnEarly(true)

        // Every one of the zooming view's `setImage` overloads funnels into this one, so it is
        // handed every large still the viewer opens, as a file or a bitmap.
        Fingerprint(
            definingClass = THE_ZOOMING_VIEW,
            name = "setImage",
            parameters = listOf(AN_IMAGE_SOURCE, AN_IMAGE_SOURCE, A_VIEW_STATE),
            returnType = "V",
        ).method.addInstruction(0, "invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$SEEN")

        // And the plain view, which is handed a picture already decoded.
        Fingerprint(
            definingClass = THE_PHOTO_VIEW,
            name = "setImageDrawable",
            parameters = listOf("Landroid/graphics/drawable/Drawable;"),
            returnType = "V",
        ).method.addInstruction(0, "invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$DRAWN")

        // Sync's settings screens are its own fragments, so the rows are wired as a screen
        // finishes loading them; a screen without them is left alone.
        Fingerprint(
            definingClass = SETTINGS_SCREEN,
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                instructions.count() - 1,
                "invoke-static { p0 }, $SETTINGS_CLASS_DESCRIPTOR->$SETTLE",
            )
        }
    }
}
