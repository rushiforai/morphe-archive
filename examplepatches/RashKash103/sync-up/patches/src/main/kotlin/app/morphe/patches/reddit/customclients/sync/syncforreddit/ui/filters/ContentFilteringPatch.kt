package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.filters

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
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.help.helpPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/filters/ContentFilters;"

private const val FILTER_SCREEN =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/preferences/filters/FilterFragment;"

private const val SETTINGS_SCREEN = "Lpa/d;"

private const val FILTERS_XML = "res/xml/cat_filters.xml"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

private const val SYNC_PREFERENCE =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"

private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"

/**
 * The score limits, each as stored and as it reads. Off comes first and is the default, and says
 * so in words: a limit reading "Any score" was taken to mean no comment would be shown at all.
 */
private val LOWEST = listOf(
    "none" to "Off",
    "-50" to "Below -50",
    "-20" to "Below -20",
    "-10" to "Below -10",
    "-5" to "Below -5",
    "0" to "Below 0",
    "1" to "Below 1",
    "custom" to "Another number…",
)

private val HIGHEST = listOf(
    "none" to "Off",
    "5000" to "Above 5,000",
    "1000" to "Above 1,000",
    "500" to "Above 500",
    "100" to "Above 100",
    "50" to "Above 50",
    "custom" to "Another number…",
)

private val MODES = listOf(
    "stub" to "As [filtered] under its author",
    "leave_out" to "Left out, with its replies",
)

/** Sync's filter store: five lists, each kept under its own setting. */
/** The row opening the help page, which is pressed rather than set. */
private const val HELP_ROW = "sync_up_filter_comment_help"

internal val filterStoreFingerprint = Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("I"),
    strings = listOf("filter_keyword", "filter_flair"),
)

/** Where Sync reads a post or a comment and applies its filters to it. */
internal val applyFiltersFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("Keyword filter excluded a post: ", "User filter excluded a comment!"),
)

/**
 * The comment filters' rows, in a category of their own under Sync's post filters, and the
 * keyword filters' summary saying what more they take.
 */
internal val contentFilteringSettingsPatch = resourcePatch(
    description = "Adds the comment filters to the Filters screen.",
) {
    execute {
        GatheredSettings.gather(
            "Comment filters",
            summary = "Filter comments by words, who wrote them, or score",
            ours = listOf("sync_up_filter_comment_"),
            icon = "outline_filter_list_24",
        )

        document(FILTERS_XML).use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val posts = (0 until headers.length).map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Post filters" }
                ?.parentNode as? Element
                ?: throw PatchException("The Filters screen has no Post filters")

            // Sync's keyword filters take a regular expression and one subreddit's rule now.
            val rows = posts.getElementsByTagName(SYNC_PREFERENCE)
            (0 until rows.length).map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == "filters_keywords" }
                ?.setAttribute(
                    "android:summary",
                    "Hide posts by words in the title, such as spoiler. Start one with " +
                        "regex: for a regular expression, or r/pics: for one subreddit only",
                )
                ?: throw PatchException("The Filters screen has no keyword filters")

            val category = document.createElement("PreferenceCategory")
            val header = document.createElement(CATEGORY_HEADER)
            header.setAttribute("app:categoryTitle", "Comment filters")
            category.appendChild(header)

            fun row(key: String, title: String, summary: String) {
                val row = document.createElement(SYNC_PREFERENCE)
                row.setAttribute("android:key", key)
                row.setAttribute("android:title", title)
                row.setAttribute("android:summary", summary)
                category.appendChild(row)
            }
            fun list(key: String, title: String, entries: List<Pair<String, String>>) {
                val row = document.createElement(LIST)
                row.setAttribute("android:key", key)
                row.setAttribute("android:title", title)
                row.setAttribute("android:entries", "@array/${key}_entries")
                row.setAttribute("android:entryValues", "@array/${key}_values")
                row.setAttribute("android:defaultValue", entries.first().first)
                row.setAttribute("android:summary", "%s")
                category.appendChild(row)
            }

            row(
                HELP_ROW,
                "How comment filters work",
                "Examples of words, regular expressions, users, and score limits",
            )
            row(
                "sync_up_filter_comment_words_row",
                "Comment keyword filters",
                "Filter comments containing a word or phrase, such as spoiler. Start one with " +
                    "regex: for a regular expression, or r/movies: for one subreddit only",
            )
            row(
                "sync_up_filter_comment_users_row",
                "Comment user filters",
                "Filter comments by who wrote them, such as u/AutoModerator, without " +
                    "blocking anyone",
            )
            list("sync_up_filter_comment_lowest", "Filter comments with a low score", LOWEST)
            list("sync_up_filter_comment_highest", "Filter comments with a high score", HIGHEST)
            list("sync_up_filter_comment_mode", "How a filtered comment is shown", MODES)

            posts.parentNode.insertBefore(category, posts.nextSibling)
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
            listOf(
                "sync_up_filter_comment_lowest" to LOWEST,
                "sync_up_filter_comment_highest" to HIGHEST,
                "sync_up_filter_comment_mode" to MODES,
            ).forEach { (key, entries) ->
                array("${key}_entries", entries.map { it.second })
                array("${key}_values", entries.map { it.first })
            }
        }
    }
}

@Suppress("unused")
val contentFilteringPatch = bytecodePatch(
    name = "Filter comments",
    description = "Filters comments by words, by who wrote them, or by score, on Sync's own " +
            "Filters screen, and lets post keyword filters take a regular expression or apply " +
            "to one subreddit.",
    default = true,
) {
    category("4. Feed")

    dependsOn(sharedExtensionPatch, contentFilteringSettingsPatch, helpPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->keyFor(I)Ljava/lang/String;",
            "$EXTENSION_CLASS_DESCRIPTOR->listFor(I)Ljava/util/ArrayList;",
            "$EXTENSION_CLASS_DESCRIPTOR->forget()V",
            "$EXTENSION_CLASS_DESCRIPTOR->titleFor(I)Ljava/lang/String;",
            "$EXTENSION_CLASS_DESCRIPTOR->writtenLike(I)I",
            "$EXTENSION_CLASS_DESCRIPTOR->titleMatches(Landroid/content/ContentValues;Ljava/lang/String;Ljava/lang/String;)Z",
            "$EXTENSION_CLASS_DESCRIPTOR->filterComment(Landroid/content/ContentValues;)V",
            "$EXTENSION_CLASS_DESCRIPTOR->settle(Lpa/d;)V",
        )

        // **Sync's filter store, answered for two lists of ours.** Which setting a list is kept
        // under, and the list itself, are the only two things everything else asks of it --
        // adding, removing, and clearing all go through them -- so answering both for the
        // numbers after Sync's five is the whole of a new list.
        val store = filterStoreFingerprint.originalClassDef
        val storeClass = mutableClassDefBy(store.type)
        filterStoreFingerprint.method.addInstructionsWithLabels(
            0,
            """
            invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->keyFor(I)Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :sync_up_syncs
            return-object v0
            """,
            ExternalLabel("sync_up_syncs", filterStoreFingerprint.method.getInstruction(0)),
        )
        storeClass.methods.single {
            it.parameterTypes.map { p -> p.toString() } == listOf("I") &&
                it.returnType == "Ljava/util/ArrayList;" &&
                it.implementation?.instructions?.any { i ->
                    i.getReference<StringReference>()?.string == "Invalid mode"
                } == true
        }.apply {
            addInstructionsWithLabels(
                0,
                """
                invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->listFor(I)Ljava/util/ArrayList;
                move-result-object v0
                if-eqz v0, :sync_up_syncs
                return-object v0
                """,
                ExternalLabel("sync_up_syncs", getInstruction(0)),
            )
        }
        // The store is made again when the account changes, and so are ours.
        storeClass.methods.single {
            it.parameterTypes.isEmpty() && it.returnType == "V" &&
                it.implementation?.instructions?.any { i ->
                    i.opcode == Opcode.NEW_INSTANCE
                } == true && it.name != "<init>" && it.name != "<clinit>"
        }.addInstruction(0, "invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->forget()V")

        // **Sync's filter screen, for the same two.** Its heading is chosen by the number and
        // throws for any other.
        val screen = mutableClassDefBy(FILTER_SCREEN)
        val modeField = screen.fields.singleOrNull { it.type == "I" }
            ?: throw PatchException("Sync's filter screen keeps no number for its list")
        val mode = "$FILTER_SCREEN->${modeField.name}:I"
        screen.methods.single { it.name == "getTitle" }.apply {
            addInstructionsWithLabels(
                0,
                """
                iget v0, p0, $mode
                invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->titleFor(I)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :sync_up_syncs
                return-object v0
                """,
                ExternalLabel("sync_up_syncs", getInstruction(0)),
            )
        }
        // And what is typed is tidied by the list it goes in: Sync takes the spaces out for every
        // list but keywords and flair. The first time it asks which list this is, it is told the
        // one of Sync's that ours is written like.
        screen.methods.single { method ->
            method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                method.returnType == "V" &&
                method.implementation?.instructions?.any {
                    it.getReference<StringReference>()?.string == " "
                } == true
        }.apply {
            val at = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.IGET && it.getReference<FieldReference>()?.name == modeField.name
            }
            if (at < 0) throw PatchException("Sync's filter screen does not ask which list it is")
            val register = getInstruction<TwoRegisterInstruction>(at).registerA
            addInstructions(
                at + 1,
                """
                invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->writtenLike(I)I
                move-result v$register
                """,
            )
        }

        // **Where Sync applies its filters to what it reads.**
        applyFiltersFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()

            // A post's title against a keyword: Sync asks whether the lowered title contains the
            // lowered keyword. Asked of the extension instead, with the post and both as written,
            // so a regular expression keeps its case and a rule can name a subreddit.
            val excluded = instructions.indexOfFirst {
                it.getReference<StringReference>()?.string == "Keyword filter excluded a post: "
            }
            val contains = (excluded downTo 0).first {
                val called = instructions[it].getReference<MethodReference>()
                called?.definingClass == "Ljava/lang/String;" && called.name == "contains"
            }
            val test = instructions[contains] as FiveRegisterInstruction
            fun lowered(register: Int): Int {
                val at = (contains downTo 1).first {
                    val result = instructions[it] as? OneRegisterInstruction
                    instructions[it].opcode == Opcode.MOVE_RESULT_OBJECT && result?.registerA == register
                }
                val call = instructions[at - 1]
                if (call.getReference<MethodReference>()?.name != "toLowerCase") {
                    throw PatchException("Sync's keyword test does not lower what it compares")
                }
                return (call as FiveRegisterInstruction).registerC
            }
            val title = lowered(test.registerC)
            val rule = lowered(test.registerD)
            val values = (contains downTo 0).firstNotNullOf {
                val called = instructions[it].getReference<MethodReference>()
                if (called?.definingClass == "Landroid/content/ContentValues;" &&
                    called.name == "getAsString"
                ) (instructions[it] as FiveRegisterInstruction).registerC else null
            }
            if (listOf(title, rule, values).any { it > 15 }) {
                throw PatchException("Sync's keyword test is out of reach of a call")
            }
            replaceInstruction(
                contains,
                "invoke-static { v$values, v$title, v$rule }, $EXTENSION_CLASS_DESCRIPTOR->" +
                    "titleMatches(Landroid/content/ContentValues;Ljava/lang/String;Ljava/lang/String;)Z",
            )

            // A comment, beside Sync's own user filters: asked just before Sync reads the
            // comment's author for them, which is where every comment passes on its way in.
            val userFilter = instructions.indexOfFirst {
                it.getReference<StringReference>()?.string == "User filter excluded a comment!"
            }
            val store = (userFilter downTo 0).first {
                instructions[it].getReference<MethodReference>()?.let { called ->
                    called.definingClass == storeClass.type && called.parameterTypes.isEmpty()
                } == true
            }
            val author = (store downTo 0).first {
                instructions[it].getReference<MethodReference>()?.let { called ->
                    called.definingClass == "Landroid/content/ContentValues;" &&
                        called.name == "getAsString"
                } == true
            }
            val comment = (instructions[author] as FiveRegisterInstruction).registerC
            if (comment > 15) throw PatchException("A comment is out of reach of a call")
            addInstruction(
                author,
                "invoke-static { v$comment }, $EXTENSION_CLASS_DESCRIPTOR->" +
                    "filterComment(Landroid/content/ContentValues;)V",
            )
        }

        // The rows that open the two lists, readied as a screen finishes loading its rows.
        Fingerprint(
            definingClass = SETTINGS_SCREEN,
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                implementation!!.instructions.count() - 1,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->settle(Lpa/d;)V",
            )
        }

        // The sheet a score of the reader's own is typed into. Sync's helper builds it by name,
        // so it has to be public with a public no-argument constructor, and neither fails until
        // a device says so.
        val input = "Lapp/morphe/extension/syncforreddit/ui/filters/ScoreLimitInput;"
        val built = classDefByOrNull(input) ?: throw PatchException("$input is not in the app")
        if (built.accessFlags and AccessFlags.PUBLIC.value == 0) {
            throw PatchException("$input is not public, so it cannot be built")
        }
        built.methods.firstOrNull { method ->
            method.name == "<init>" && method.parameters.isEmpty() &&
                method.accessFlags and AccessFlags.PUBLIC.value != 0
        } ?: throw PatchException("$input has no public no-argument constructor")

        // What a filtered comment says in place of its words. Sync writes it capitalized, beside
        // its own [deleted] and [score hidden], and Reddit's [removed], all in lower case.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/viewholders/comments/CommentHolder;",
            strings = listOf("[Filtered]"),
        ).method.apply {
            val at = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    it.getReference<StringReference>()?.string == "[Filtered]"
            }
            val register = getInstruction<OneRegisterInstruction>(at).registerA
            replaceInstruction(at, "const-string v$register, \"[filtered]\"")
        }
    }
}
