package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.sheet

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/sheet/PostMenu;"
private const val ARRANGE = "arrange(Landroid/view/View;)V"
private const val SETTLE = "settle(Lpa/d;)V"
private const val SHOWING = "showing(Ljava/lang/Object;)V"
private const val MENU =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/PostMoreBottomSheetFragment;"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val ROW = "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"
private const val ROW_KEY = "sync_up_post_menu_rows"

/** The row opening the editor, in a category of its own at the end of *Settings > Posts*. */
private val postMenuSettingsPatch = resourcePatch(
    description = "Adds the post menu's row to Posts.",
) {
    execute {
        GatheredSettings.gather(
            "Post menu",
            "Which rows a post's menu shows, and in what order",
            ours = listOf("sync_up_post_menu"),
            icon = "outline_more_vert_24",
        )
        document("res/xml/cat_posts.xml").use { document ->
            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Post menu")
                category.appendChild(header)
            }
            document.createElement(ROW).let { row ->
                row.setAttribute("android:key", ROW_KEY)
                row.setAttribute("android:title", "Choose what the post menu shows")
                row.setAttribute("android:summary", "As Sync draws it")
                category.appendChild(row)
            }
            document.documentElement.appendChild(category)
        }
    }
}

@Suppress("unused")
val postMenuPatch = bytecodePatch(
    name = "Choose the post menu's rows",
    description = "Lets the rows of a post's menu be put in any order and left out, under " +
            "Settings > Posts.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, postMenuSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$ARRANGE",
            "$EXTENSION_CLASS_DESCRIPTOR->$SETTLE",
            "$EXTENSION_CLASS_DESCRIPTOR->$SHOWING",
        )
        Fingerprint(definingClass = EXTENSION_CLASS_DESCRIPTOR, name = "isPatchIncluded")
            .method.returnEarly(true)

        // Just after the menu binds its views, where p1 is still the view it was handed (Sync
        // reuses the register two instructions later). The rows are arranged as the sheet is
        // shown, once everything has been added and hidden and before anything is measured.
        val built = mutableClassDefBy(MENU).methods.firstOrNull {
            it.name == "o2" && it.parameterTypes.size == 2
        } ?: throw PatchException("Sync's post menu no longer builds itself in o2")
        val bound = built.instructions.indexOfFirst {
            it.getReference<MethodReference>()?.definingClass == "Lbutterknife/ButterKnife;"
        }
        if (bound < 0) throw PatchException("Sync's post menu no longer binds its views")
        built.addInstruction(bound + 1, "invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->$ARRANGE")

        // The base of Sync's sheets, as it starts: before its own onStart, which shows it.
        val start = mutableClassDefBy("Ls9/f;").methods.firstOrNull {
            it.name == "m2" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Sync's sheets no longer start in m2")
        start.addInstruction(0, "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$SHOWING")

        // The row, wired as any settings screen finishes loading.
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
