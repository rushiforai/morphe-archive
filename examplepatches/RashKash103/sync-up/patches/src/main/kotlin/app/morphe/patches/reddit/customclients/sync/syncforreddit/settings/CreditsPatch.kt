package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.util.drawableNamed
import org.w3c.dom.Element

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"
private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val ROW = "$PREFERENCES.defaults.SyncPreference"

/** The section of Everything else naming who had a hand in the app. */
private const val CREDITS = "Credits"

private const val EXTENSION = "Lapp/morphe/extension/syncforreddit/settings/Credits;"

/** The version of the bundle, which the build writes beside the help pages. */
private fun bundleVersion(): String =
    object {}.javaClass.classLoader.getResourceAsStream("help/version.txt")
        ?.use { it.readBytes().toString(Charsets.UTF_8).trim() }
        ?: throw PatchException("The bundle carries no version. Was it built from the repository?")

/**
 * Who wrote the patches, where they live, and which version the app was patched with, beside the
 * people Sync credits. This is the one place in the app that says it has been patched at all.
 *
 * <p>Left out rather than insisted on where that section is not where this expects: a credit is
 * a courtesy, and every patch brings this in, so failing here would fail all of them.
 */
internal val creditRowsPatch = resourcePatch(
    description = "Adds the Sync Up credits and version to Everything else.",
) {
    execute {
        // Something to read where it stands rather than a setting.
        GatheredSettings.notGathered(
            "sync_up_credit", "sync_up_repository", "sync_up_documentation", "sync_up_version",
        )

        val version = bundleVersion()
        // A prerelease is anything the release numbered with a suffix, as 1.19.0-dev.3 is.
        val prerelease = version.contains('-')

        document("res/xml/cat_other.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val credits = (0 until headers.length)
                .map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == CREDITS }
                ?.parentNode as? Element
                ?: return@use

            fun credit(key: String, title: String, summary: String, vararg icons: String) {
                val preference = document.createElement(ROW)
                preference.setAttribute("android:key", key)
                preference.setAttribute("android:title", title)
                preference.setAttribute("android:summary", summary)
                // The first of the icons that is a real drawing in this build, or none.
                icons.firstNotNullOfOrNull { drawableNamed(it) }
                    ?.let { preference.setAttribute("android:icon", it) }
                credits.appendChild(preference)
            }

            credit("sync_up_credit", "Sync Up patches", "RashKash103", "outline_person_24")
            credit(
                "sync_up_repository",
                "Sync Up on GitHub",
                "github.com/RashKash103/sync-up",
                "outline_link_24",
            )
            credit(
                "sync_up_documentation",
                "Sync Up documentation",
                "What each patch does, with pictures, and every setting it adds",
                "outline_menu_book_24",
                "outline_auto_stories_24",
                "outline_info_24",
            )
            // A prerelease says so, with a warning in place of the usual icon: it is what a
            // reader asking for help should be asked about first.
            credit(
                "sync_up_version",
                "Sync Up version",
                if (prerelease) "$version, a prerelease that may still have problems" else version,
                if (prerelease) "outline_report_24" else "outline_info_24",
            )
        }
    }
}

/**
 * Makes the credits open their pages. Called from the shared extension patch, which every Sync
 * Up patch brings in, once the extension is in the app.
 */
internal fun BytecodePatchContext.wireCredits() {
    Fingerprint(definingClass = EXTENSION, name = "isPatchIncluded").method.returnEarly(true)

    // As a settings screen finishes loading its rows, which every screen passes through.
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
