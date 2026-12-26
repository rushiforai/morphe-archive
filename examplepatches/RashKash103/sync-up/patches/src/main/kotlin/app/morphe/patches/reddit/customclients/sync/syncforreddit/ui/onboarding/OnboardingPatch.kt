package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.onboarding

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.api.redditCredentialsPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/onboarding/OnboardingPages;"
private const val ARRANGE_METHOD = "arrange(Ljava/util/ArrayList;)V"

private const val SETTINGS_XML = "sync_up_onboarding_settings"
private const val CREDITS_XML = "sync_up_onboarding_credits"

private const val SYNC_PREFERENCE =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"

/**
 * Sync Up's switches that are commonly changed, after Sync's own two on its Settings page. A row
 * is copied from its own screen, so only those whose patch is in the build are offered.
 */
private val ROWS = listOf(
    "sync_up_inline_comment_media",
    "ultra_website_previews",
    "sync_up_picture_in_picture",
)

/** Sync's own rows on its Settings page, kept: the new style of flair and of awards. */
private val SYNCS_ROWS = listOf("onboarding_flair", "onboarding_awards")

/** Choices that have a page of their own, offered where their row is in the build. */
private val CHOICES = listOf("sync_up_menus_dropdowns", "sync_up_media_badge")

/** Where the rows above live, searched in this order. */
private val SOURCES = listOf(
    "cat_onboarding_settings",
    "cat_comments",
    "cat_images",
    "cat_links",
    "cat_sync_up_style",
    "cat_other",
)

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

/** Who made Sync Up and where it lives, copied from *Everything else*. */
private val CREDITS = listOf("sync_up_credit", "sync_up_repository", "sync_up_version")

/** Whether the floating bar is in the build: its patch says so as it runs. */
internal object OnboardingOptions {
    var floatingBar = false
}

/**
 * Icons for the pages, from Material's outlined set (Apache 2.0). Sync's own of these were left as
 * stubs by its resource shrinker, which take a screen down when drawn, so they are drawn here.
 * Tinted as Sync tints its own row icons, so they follow the theme on a row as well as on a page.
 */
internal val ICONS = mapOf(
    "sync_up_ic_kofi" to "M18.5,3H6C4.9,3 4,3.9 4,5v5.71c0,3.83 2.95,7.18 6.78,7.29c3.96,0.12 " +
        "7.22,-3.06 7.22,-7v-1h0.5c1.93,0 3.5,-1.57 3.5,-3.5S20.43,3 18.5,3zM16,5v3H6V5H16z" +
        "M16,10v1c0,2.76 -2.24,5 -5,5s-5,-2.24 -5,-5v-1H16zM18.5,7H18V5h0.5C19.33,5 20,5.67 " +
        "20,6.5S19.33,7 18.5,7zM4,19h16v2H4V19z",
    "sync_up_ic_heart" to "M16.5,3c-1.74,0 -3.41,0.81 -4.5,2.09C10.91,3.81 9.24,3 7.5,3 " +
        "4.42,3 2,5.42 2,8.5c0,3.78 3.4,6.86 8.55,11.54L12,21.35l1.45,-1.32C18.6,15.36 22," +
        "12.28 22,8.5 22,5.42 19.58,3 16.5,3zM12.1,18.55l-0.1,0.1 -0.1,-0.1C7.14,14.24 4," +
        "11.39 4,8.5 4,6.5 5.5,5 7.5,5c1.54,0 3.04,0.99 3.57,2.36h1.87C13.46,5.99 14.96,5 " +
        "16.5,5c2,0 3.5,1.5 3.5,3.5 0,2.89 -3.14,5.74 -7.9,10.05z",
    "sync_up_ic_explicit" to "M19,3H5C3.9,3 3,3.9 3,5v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 " +
        "2,-2V5C21,3.9 20.1,3 19,3zM19,19H5V5h14V19zM9,17h6v-2h-4v-2h4v-2h-4V9h4V7H9V17z",
    "sync_up_ic_menu" to "M3,18h18v-2H3v2zM3,13h18v-2H3v2zM3,6v2h18V6H3z",
    "sync_up_ic_badge" to "M10,16.5l6,-4.5 -6,-4.5v9zM12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 " +
        "10,-4.48 10,-10S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8 8,3.59 8,8 " +
        "-3.59,8 -8,8z",
    "sync_up_ic_tune" to "M3,17v2h6v-2H3zM3,5v2h10V5H3zM13,21v-2h8v-2h-8v-2h-2v6H13zM7,9v2H3" +
        "v2h4v2h2V9H7zM21,13v-2H11v2H21zM15,9h2V7h4V5h-4V3h-2V9z",
)

/** Writes these of the icons above as drawables. */
internal fun writeIcons(context: app.morphe.patcher.patch.ResourcePatchContext, names: Collection<String>) {
    names.forEach { name ->
        val path = ICONS[name] ?: return@forEach
        context.get("res/drawable/$name.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    android:width=\"24dp\" android:height=\"24dp\"\n" +
                "    android:viewportWidth=\"24\" android:viewportHeight=\"24\"\n" +
                "    android:tint=\"?attr/colorControlNormal\">\n" +
                "    <path android:fillColor=\"@android:color/white\"\n" +
                "        android:pathData=\"$path\" />\n" +
                "</vector>\n",
        )
    }
}

private val onboardingResourcesPatch = resourcePatch(
    description = "Writes the rows the onboarding's pages of Sync Up settings show.",
) {
    execute {
        writeIcons(this, ICONS.keys)
        OnboardingPictures.write(this)
    }

    // Once every patch has written its rows, so that each is copied from where it really is.
    finalize {
        // The screens these rows live on. Named rather than listed from the folder: resources
        // are only decoded as they are asked for, so most screens are not in it to be found.
        val sources = SOURCES

        /** The rows for these keys, as their screens declare them, in the order asked for. */
        fun rows(keys: List<String>): List<String> {
            val found = linkedMapOf<String, String>()
            for (source in sources) {
                if (found.size == keys.size) break
                // A screen that is not in this build is passed over.
                runCatching { document("res/xml/$source.xml") }.getOrNull()?.use { document ->
                    val all = document.getElementsByTagName("*")
                    for (i in 0 until all.length) {
                        val element = all.item(i) as Element
                        val key = element.getAttribute("android:key")
                        if (key !in keys || key in found) continue
                        if (element.getAttribute("app:isPreferenceVisible") == "false") continue
                        val copy = element.cloneNode(true) as Element
                        // A dependency on a row that is not on this screen takes it down.
                        copy.removeAttribute("android:dependency")
                        found[key] = toText(copy)
                    }
                }
            }
            return keys.mapNotNull { found[it] }
        }

        fun write(name: String, rows: List<String>, footer: String?) {
            if (rows.isEmpty()) return
            val text = StringBuilder()
                .append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
                .append("<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n")
                .append("    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n")
            rows.forEach { text.append(it).append('\n') }
            if (footer != null) text.append(footer).append('\n')
            text.append("</PreferenceScreen>\n")
            get("res/xml/$name.xml").writeText(text.toString())
        }

        // Sync's own two rows, then a heading and Sync Up's, then Sync's closing words.
        val syncs = rows(SYNCS_ROWS)
        if (syncs.isNotEmpty()) {
            val ours = rows(ROWS)
            val footer = document("res/xml/cat_onboarding_settings.xml").use { document ->
                val categories = document.getElementsByTagName("PreferenceCategory")
                (0 until categories.length).map { categories.item(it) as Element }.lastOrNull()
                    ?.let { toText(it.cloneNode(true) as Element) }
            }
            val section = if (ours.isEmpty()) null else
                "<PreferenceCategory>\n<$CATEGORY_HEADER app:categoryTitle=\"Sync Up\" />\n" +
                    ours.joinToString("\n") + "\n</PreferenceCategory>"
            write(SETTINGS_XML, syncs + listOfNotNull(section), footer)
        }

        // Which choices can be offered a page of their own.
        val offered = CHOICES.filter { rows(listOf(it)).isNotEmpty() }
        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val array = document.createElement("string-array")
            array.setAttribute("name", "sync_up_onboarding_offered")
            offered.forEach {
                val item = document.createElement("item")
                item.appendChild(document.createTextNode(it))
                array.appendChild(item)
            }
            resources.appendChild(array)
        }

        val heart = "@drawable/sync_up_ic_kofi"
        write(
            CREDITS_XML,
            rows(CREDITS),
            "<$SYNC_PREFERENCE android:key=\"sync_up_kofi\" android:title=\"Support on Ko-fi\"" +
                " android:summary=\"If you like the Sync Up patches, please consider supporting" +
                " them\"" + " android:icon=\"$heart\"" + " />",
        )
    }
}

/** One element written back out as XML, namespaces and all, without its document's header. */
private fun toText(element: Element): String {
    val writer = java.io.StringWriter()
    val transformer = javax.xml.transform.TransformerFactory.newInstance().newTransformer()
    transformer.setOutputProperty(javax.xml.transform.OutputKeys.OMIT_XML_DECLARATION, "yes")
    transformer.transform(
        javax.xml.transform.dom.DOMSource(element),
        javax.xml.transform.stream.StreamResult(writer),
    )
    // The copy carries the namespaces its screen declared, which the new screen declares too.
    return writer.toString()
        .replace(Regex("""\s+xmlns:(android|app)="[^"]*""""), "")
}

@Suppress("unused")
val onboardingPatch = bytecodePatch(
    name = "Sync Up in Sync's setup",
    description = "Adds pages to Sync's own setup for the style, menus, media badges, " +
            "mature content, and the credits, puts a few Sync Up switches on its Settings " +
            "page, adds the floating bar to Navigation type, and takes away Restore purchases.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, redditCredentialsPatch, onboardingResourcesPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->$ARRANGE_METHOD")

        // Just after Sync adds its last page, when the list is whole and not yet handed over.
        onboardingCreateFingerprint.method.apply {
            val finallyIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_CLASS &&
                    (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference?.toString() == FINALLY_PAGE
            }
            if (finallyIndex < 0) throw PatchException("Onboarding adds no last page")
            val addIndex = (finallyIndex until instructions.size).firstOrNull {
                instructions[it].opcode == Opcode.INVOKE_VIRTUAL &&
                    getInstruction(it).getReference<MethodReference>()?.let { reference ->
                        reference.definingClass == "Ljava/util/ArrayList;" && reference.name == "add"
                    } == true
            } ?: throw PatchException("Onboarding's last page is never added")
            val list = getInstruction<FiveRegisterInstruction>(addIndex).registerC
            addInstruction(
                addIndex + 1,
                "invoke-static { v$list }, $EXTENSION_CLASS_DESCRIPTOR->$ARRANGE_METHOD",
            )
        }
    }

    finalize {
        floatingBarIncludedFingerprint.method.returnEarly(OnboardingOptions.floatingBar)
    }
}
