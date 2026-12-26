package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.mature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.api.redditCredentialsPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.onboarding.writeIcons
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import org.w3c.dom.Element

private const val DIALOG = "Lapp/morphe/extension/syncforreddit/ui/mature/MatureContentDialog;"
private const val NOTICE = "Lapp/morphe/extension/syncforreddit/ui/mature/MatureNotice;"

private const val KEY = "sync_up_mature_content"
private const val ICON = "sync_up_ic_explicit"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val ROW = "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"

/**
 * The row, in a category of its own straight after the one holding Sync's *Show NSFW content*,
 * under *Filters*, where Sync keeps everything else about NSFW posts.
 */
private val matureContentSettingsPatch = resourcePatch(
    description = "Adds the row that turns on mature content to Filters.",
) {
    execute {
        writeIcons(this, listOf(ICON))
        GatheredSettings.gather(
            "Mature content",
            "",
            ours = listOf(KEY),
            icon = ICON,
        )
        document("res/xml/cat_filters.xml").use { document ->
            val rows = document.getElementsByTagName("*")
            val nsfw = (0 until rows.length).map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == "nsfw_preference" }
                ?: throw PatchException("Filters has no Show NSFW content row")
            val after = nsfw.parentNode as Element

            val category = document.createElement("PreferenceCategory")
            val header = document.createElement(CATEGORY_HEADER)
            header.setAttribute("app:categoryTitle", "Mature content")
            category.appendChild(header)
            val row = document.createElement(ROW)
            row.setAttribute("android:key", KEY)
            row.setAttribute("android:title", "Show mature content")
            row.setAttribute(
                "android:summary",
                "Reddit hides NSFW posts from apps like Sync unless the account moderates a " +
                    "community. Sync Up can make you a private one and turn them on.",
            )
            category.appendChild(row)
            after.parentNode.insertBefore(category, after.nextSibling)
        }
    }
}

@Suppress("unused")
val matureContentPatch = bytecodePatch(
    name = "Show mature content",
    description = "Turns on NSFW posts in one tap, from Filters or when a subreddit comes back " +
            "hidden, by making the account a private community of its own and turning its " +
            "mature content setting on.",
    default = true,
) {
    category("4. Feed")

    dependsOn(
        sharedExtensionPatch,
        interceptHttpRequests,
        redditCredentialsPatch,
        matureContentSettingsPatch,
    )

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$DIALOG->watch(Landroid/app/Application;)V",
            "$DIALOG->settle(Lpa/d;)V",
        )
        Fingerprint(definingClass = DIALOG, name = "isPatchIncluded").method.returnEarly(true)
        Fingerprint(definingClass = NOTICE, name = "isPatchIncluded").method.returnEarly(true)

        // As the app starts, so the screen in front is known when Reddit's answer arrives.
        applicationStartsFingerprint.method.apply {
            val self = implementation!!.registerCount - 1
            addInstruction(0, "invoke-static { v$self }, $DIALOG->watch(Landroid/app/Application;)V")
        }

        // As a settings screen finishes loading its rows, which every screen passes through.
        Fingerprint(
            definingClass = "Lpa/d;",
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                instructions.count() - 1,
                "invoke-static { p0 }, $DIALOG->settle(Lpa/d;)V",
            )
        }
    }
}
