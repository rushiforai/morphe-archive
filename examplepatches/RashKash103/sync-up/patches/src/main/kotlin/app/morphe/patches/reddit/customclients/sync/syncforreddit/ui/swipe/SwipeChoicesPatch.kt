package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.requireExtensionMethods
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/swipe/SwipeChoices;"
private const val SETTLE = "settle(Lpa/d;)V"
private const val ROW = "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"

/**
 * In Posts and in Comments, one row of ours in place of Sync's three lists of swipe actions,
 * which are hidden where they stand: the sheet writes the same three settings, so a backup and
 * an older build read them as ever, and a row still in the tree is a row anything looking for it
 * still finds.
 */
private val swipeChoicesSettingsPatch = resourcePatch(
    description = "Puts one row for each kind of swipe action in place of Sync's three.",
) {
    execute {
        GatheredSettings.gather(
            "Swipe actions",
            "The three actions a long swipe on a post or a comment steps through",
            ours = listOf("sync_up_post_swipe", "sync_up_comment_swipe"),
            icon = "swipe",
        )
        for ((file, prefix, key, title) in listOf(
            listOf("res/xml/cat_posts.xml", "post_navigation", "sync_up_post_swipe_rows",
                "Swipe actions for posts"),
            listOf("res/xml/cat_comments.xml", "comment_navigation", "sync_up_comment_swipe_rows",
                "Swipe actions for comments"),
        )) {
            document(file).use { document ->
                val rows = document.getElementsByTagName("*")
                val all = (0 until rows.length).map { rows.item(it) as Element }
                val three = listOf("first", "second", "third").map { step ->
                    all.firstOrNull { it.getAttribute("android:key") == "${prefix}_$step" }
                        ?: throw PatchException("Sync no longer has $prefix $step in $file")
                }
                val row = document.createElement(ROW)
                row.setAttribute("android:key", key)
                row.setAttribute("android:title", title)
                row.setAttribute("android:summary", "The three a long swipe steps through")
                three.first().parentNode.insertBefore(row, three.first())
                three.forEach { it.setAttribute("app:isPreferenceVisible", "false") }
            }
        }
    }
}

@Suppress("unused")
val swipeChoicesPatch = bytecodePatch(
    name = "Choose swipe actions in one sheet",
    description = "Chooses the three actions a long swipe on a post or a comment steps " +
            "through in one sheet, in order, in place of Sync's three separate lists.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, swipeChoicesSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->$SETTLE")
        Fingerprint(definingClass = EXTENSION_CLASS_DESCRIPTOR, name = "isPatchIncluded")
            .method.returnEarly(true)
        Fingerprint(
            definingClass = "Lpa/d;",
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstruction(instructions.count() - 1,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$SETTLE")
        }
    }
}
