package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.views

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION = "Lapp/morphe/extension/syncforreddit/ui/views/ViewModes;"
private const val UI = "Lcom/laurencedawson/reddit_sync/singleton/c;"
private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"
private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val ROW = "$PREFERENCES.defaults.SyncPreference"

/** The six views' customization screens, each of which is given the rows. */
private val SCREENS = listOf(
    "cat_post_list_view", "cat_post_compact_view", "cat_post_smaller_card_view",
    "cat_post_small_card_view", "cat_post_card_view", "cat_post_slide_view",
)

/** The rows, by key, title, and what they say before the page has settled them. */
private val ROWS = listOf(
    Triple("sync_up_view_editing", "Which view to customize", "Its settings are below"),
    Triple("sync_up_view_default", "Default view", "For every feed without a view of its own"),
    Triple("sync_up_view_feed", "View for this feed", "Its own view, or the default"),
    Triple("sync_up_view_feeds", "Feeds with their own view", "Change or reset each"),
)

private val viewsPerFeedResourcePatch = resourcePatch(
    description = "Puts the view rows at the top of each view's customization screen.",
) {
    execute {
        // Wired up as the screen loads, so a copy elsewhere would be a row that does nothing.
        GatheredSettings.notGathered("sync_up_view_")
        SCREENS.forEach { name ->
            document("res/xml/$name.xml").use { document ->
                val screen = document.getElementsByTagName("PreferenceScreen").item(0)
                    ?: throw PatchException("$name has no screen to add the view rows to")
                val category = document.createElement("PreferenceCategory")
                document.createElement(CATEGORY_HEADER).let { header ->
                    header.setAttribute("app:categoryTitle", "View")
                    category.appendChild(header)
                }
                ROWS.forEach { (key, title, summary) ->
                    document.createElement(ROW).let { row ->
                        row.setAttribute("android:key", key)
                        row.setAttribute("android:title", title)
                        row.setAttribute("android:summary", summary)
                        category.appendChild(row)
                    }
                }
                screen.insertBefore(category, screen.firstChild)
            }
        }
    }
}

/** Replaces every read of the default view in a method with a call of the same shape. */
private fun MutableMethod.answerTheDefaultWith(method: String) {
    val reads = instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == UI && it.name == "e" && it.parameterTypes.isEmpty()
            } == true
    }
    if (reads.isEmpty()) throw PatchException("$name no longer reads the default view")
    reads.forEach { (index, instruction) ->
        val register = (instruction as FiveRegisterInstruction).registerC
        replaceInstruction(index, "invoke-static { v$register }, $EXTENSION->$method($UI)I")
    }
}

@Suppress("unused")
val viewsPerFeedPatch = bytecodePatch(
    name = "Views per feed",
    description = "Change view shows and changes the view of the feed it is opened on where the " +
        "feed has one of its own, and Customize view opens on that view, with the default view, " +
        "this feed's view, and every feed's own view at the top. Its View type chips show any " +
        "view's settings without making it the default.",
) {
    category("4. Feed")

    dependsOn(sharedExtensionPatch, viewsPerFeedResourcePatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION->opened(Ljava/lang/Object;)V",
            "$EXTENSION->shown($UI)I",
            "$EXTENSION->title(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;",
            "$EXTENSION->picked(Ljava/lang/Object;Ljava/lang/Object;)Z",
            "$EXTENSION->editing($UI)I",
            "$EXTENSION->settle(Lpa/d;)V",
            "$EXTENSION->customize(I)V",
        )

        // The Change view sheet: about the feed it is opened on, which it is told as it builds
        // its rows, and which of them is chosen.
        Fingerprint(
            definingClass = "Lt9/q;",
            name = "G4",
            parameters = emptyList(),
            returnType = "V",
        ).method.apply {
            answerTheDefaultWith("shown")
            addInstruction(0, "invoke-static { p0 }, $EXTENSION->opened(Ljava/lang/Object;)V")
        }
        Fingerprint(
            definingClass = "Lt9/q;",
            name = "getTitle",
            returnType = "Ljava/lang/String;",
        ).method.apply {
            instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
                .reversed()
                .forEach { (index, register) ->
                    addInstructions(
                        index,
                        """
                        invoke-static { p0, v$register }, $EXTENSION->title(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$register
                        """,
                    )
                }
        }

        // A pick in the sheet, which Sync makes the default for every feed: on a feed with a
        // view of its own it is that view alone. Nothing is set at index 0, so v0 is free.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragments/posts/VerticalPostsFragment;",
            name = "onUiModeChanged",
            parameters = listOf("Lh7/q;"),
            returnType = "V",
        ).method.apply {
            addInstructionsWithLabels(
                0,
                """
                invoke-static { p0, p1 }, $EXTENSION->picked(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sync_makes_it_the_default
                return-void
                """,
                ExternalLabel("sync_makes_it_the_default", getInstruction(0)),
            )
        }

        // Customize view: the settings of the view being customized, rather than the default's.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragments/preferences/PreferenceWrapperFragment;",
            name = "B3",
            parameters = listOf("I"),
            returnType = "Landroidx/fragment/app/Fragment;",
        ).method.answerTheDefaultWith("editing")

        // The View type chips on that page: the one chosen is the view being customized, and a
        // tap shows another view's settings rather than asking to make it the default.
        val chips = "Lcom/laurencedawson/reddit_sync/ui/preferences/custom/ViewChipGroundPreference;"
        Fingerprint(
            definingClass = chips,
            name = "Q0",
            returnType = "V",
        ).method.answerTheDefaultWith("editing")
        Fingerprint(
            definingClass = chips,
            name = "P0",
            parameters = listOf("I", "Landroid/view/View;"),
            returnType = "V",
        ).method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION->customize(I)V\nreturn-void",
        )

        // As a settings screen finishes loading its rows, to wire up the view rows.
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
