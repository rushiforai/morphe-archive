package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.feedback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.actions.syncUpActionsPatch
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patches.util.drawableNamed
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PROBLEMS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/feedback/Problems;"

private const val ROWS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/feedback/ProblemRows;"

private const val NOTICE_MANAGER_METHOD = "noticeManager($FRAGMENT_MANAGER)V"

private const val CHOSE_METHOD = "chose(Ljava/lang/String;)Z"

private const val TITLE_METHOD = "titleWhileOurs()Ljava/lang/String;"

private const val ADD_ROW_METHOD =
    "addToPostMenu(Landroid/view/View;Ljava/lang/String;Ljava/lang/String;)V"

private const val MENU_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/feedback/ProblemMenu;"

private const val ADD_SHEET_ROW_METHOD =
    "addToSheet(Ljava/lang/Object;Ljava/lang/String;)V"

private const val SHEET_TAPPED_METHOD = "tapped(Ljava/lang/Object;Ljava/lang/Object;)Z"

/**
 * The sheet a problem is described in, which is a subclass of Sync's own input sheet.
 *
 * <p>Nothing is injected to reach it: Sync's sheet helper builds it with
 * `Class.newInstance()`, and androidx rebuilds it from its class name after the process has
 * been away. Both of those need it public with a public no-argument constructor, and neither
 * fails until a reader taps the row — so it is checked below instead.
 */
private const val INPUT_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/feedback/ProblemInput;"

private const val SETTINGS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/feedback/ProblemSettings;"

private const val SETTLE_METHOD = "settle(Lpa/d;)V"

/** Sync's own settings screen, which every one of its screens is. */
private const val SETTINGS_SCREEN = "Lpa/d;"

private const val ROOT_SCREEN = "res/xml/cat_root.xml"

/** *Everything else*, which is where the app's own meta rows live. */
private const val THE_META_SCREEN = "res/xml/cat_other.xml"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

/** The row this one is put after: the last of the ones that are not about reading Reddit. */
private const val THE_LAST_ROW = "Everything else"

private const val SETTINGS_ROW_KEY = "sync_up_report_problem"

private const val ROOT_ROW = "com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference"

private const val SYNC_PREFERENCE =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"

private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"

/** Whether the row appears in the menus. The settings row is always there, so it can be undone. */
internal const val IN_MENUS_KEY = "sync_up_report_in_menus"

/** A real vector that follows the theme, rather than one the shrinker left as a stub. */
private const val ROW_ICON = "@drawable/outline_report_24"

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

/**
 * Puts a row in the settings, which is the one way in that does not need a post in front of you.
 *
 * <p>Declared here and left hidden, then shown by the extension as the screen loads. Hiding
 * rather than adding at runtime is how this bundle adds a row the app has never heard of: Sync
 * builds its screens from these files, so a row that is not in one cannot be found at all.
 *
 * <p>Has no name, and so is not offered on its own.
 */
internal val reportProblemSettingsPatch = resourcePatch(
    description = "Adds the settings row that reports a problem with Sync.",
) {
    execute {
        // The row that opens the report sheet is something to press where it stands; the
        // switch beside it is the setting, and that one is gathered.
        GatheredSettings.notGathered("sync_up_report_problem")
        GatheredSettings.gather(
            "Reporting a problem",
            ours = listOf("sync_up_report_in_menus"),
        )

        document(ROOT_SCREEN).use { document ->
            val rows = document.getElementsByTagName("*")
            val last = (0 until rows.length)
                .map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("android:title") == THE_LAST_ROW }
                ?: throw PatchException("No row to put the report one after")

            val row = document.createElement(SYNC_PREFERENCE)
            row.setAttributeNS(ANDROID_NAMESPACE, "android:key", SETTINGS_ROW_KEY)
            row.setAttributeNS(ANDROID_NAMESPACE, "android:title", "Report a Sync problem")
            row.setAttributeNS(
                ANDROID_NAMESPACE,
                "android:summary",
                "Something wrong with Sync, or with the patches?",
            )
            // Hidden until the extension has given it something to do, so a build where the
            // bytecode half did not apply shows no row rather than one that does nothing.
            row.setAttributeNS(ANDROID_NAMESPACE, "android:icon", ROW_ICON)
            row.setAttribute("app:isPreferenceVisible", "false")

            last.parentNode.insertBefore(row, last.nextSibling)

            // And the way in to recording one, straight after it. Written here rather than by
            // the recording patch, which the report patch depends on, so that the row it is put
            // beside is certainly already there.
            val recording = document.createElement(ROOT_ROW)
            recording.setAttribute("android:title", "Record a problem")
            recording.setAttribute("android:summary", "Record what happens, to send with a report")
            drawableNamed("outline_videocam_24")?.let {
                recording.setAttribute("app:custom_icon", it)
            }
            recording.setAttribute("app:preference_ref", "@integer/$SCREEN_REFERENCE")
            row.parentNode.insertBefore(recording, row.nextSibling)
        }

        // Whether the menus carry it, which goes on *Everything else* rather than beside the
        // row on the main screen. Every row there is a navigation row, so a bare switch among
        // them read as a stray setting that belonged to nothing — it carried no icon either,
        // since a switch has no room for one, which made it look more adrift still.
        document(THE_META_SCREEN).use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as? Element
                ?: throw PatchException("The Everything else screen is not a screen")

            val category = document.createElement("PreferenceCategory")

            val header = document.createElement(CATEGORY_HEADER)
            header.setAttribute("app:categoryTitle", "Reporting a problem")
            category.appendChild(header)

            // Never hidden on its own: the settings row has to stay reachable or there is no
            // way to turn the menu rows back on.
            val inMenus = document.createElement(CHECK_BOX)
            inMenus.setAttributeNS(ANDROID_NAMESPACE, "android:key", IN_MENUS_KEY)
            inMenus.setAttributeNS(ANDROID_NAMESPACE, "android:title", "Show it in menus")
            inMenus.setAttributeNS(
                ANDROID_NAMESPACE,
                "android:summary",
                "Offer \"Report a Sync problem\" where a problem happens, not only in Settings",
            )
            inMenus.setAttributeNS(ANDROID_NAMESPACE, "android:defaultValue", "true")
            inMenus.setAttribute("app:isPreferenceVisible", "false")
            category.appendChild(inMenus)

            // Last, under what the app says about itself. It is a switch somebody sets once.
            screen.appendChild(category)
        }
    }
}

private const val POST_MODEL = "Lxa/d;"

private const val SHEET_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/PostMoreBottomSheetFragment;"

/** The post's own id, which is what a link back to it is built from. */
private const val POST_ID_METHOD = "U"

/** What the post points at, which is how the list offered is chosen. */
private const val POST_URL_METHOD = "e1"

/**
 * What a tapped row says, which is how one of ours is told from one of Sync's.
 *
 * <p>Found rather than written down. The class carries `a()Z` beside `b()Ljava/lang/String;`,
 * and naming the wrong one patches perfectly and then throws `NoSuchMethodError` the first time
 * a row is tapped — which takes the app down, not just the sheet.
 */
private fun optionSays(context: app.morphe.patcher.patch.BytecodePatchContext): String =
    context.mutableClassDefBy(SELECTION_OPTION_CLASS).methods
        .firstOrNull { method ->
            method.parameters.isEmpty() &&
                    method.returnType == "Ljava/lang/String;" &&
                    method.name != "toString"
        }
        ?.name
        ?: throw PatchException("A row of the sheet will not say what it is")

/**
 * Offers to report a problem with Sync, or with the patches, from where it happened.
 *
 * <p>A reader who meets a bug has the one thing nobody can reconstruct afterwards: what they were
 * doing. This puts a row in the post menu that offers the handful of things that commonly go
 * wrong there, and opens a prepared GitHub issue with the answer and the build already in it.
 *
 * <p>The sheet is Sync's own — the same one its moderator tools use — so it is a pane from the
 * bottom with the app's own rows rather than something of ours pretending to be one.
 */
@Suppress("unused")
val reportProblemPatch = bytecodePatch(
    name = "Report a Sync problem",
    description = "Adds a row that reports a problem with Sync, or with the patches, as a " +
            "GitHub issue with the build and the link already filled in, and a way to record " +
            "what the app logs, and the screen, while the problem happens. Nothing about your " +
            "account is included, and a GitHub account is needed to post it.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, reportProblemSettingsPatch, syncUpActionsPatch,
        recordProblemPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        // Sync builds this one itself, by Class.newInstance() out of its sheet helper, so it
        // has to be public and so does its constructor. A package-private class or a missing
        // no-argument constructor throws on a device the first time the row is tapped, and
        // nothing earlier says a word about it.
        classDefByOrNull(INPUT_CLASS_DESCRIPTOR)?.let { sheet ->
            if (sheet.accessFlags and AccessFlags.PUBLIC.value == 0) {
                throw PatchException("$INPUT_CLASS_DESCRIPTOR is not public, so Sync cannot build it")
            }
            val builds = sheet.methods.firstOrNull { it.name == "<init>" && it.parameters.isEmpty() }
                ?: throw PatchException("$INPUT_CLASS_DESCRIPTOR has no no-argument constructor")
            if (builds.accessFlags and AccessFlags.PUBLIC.value == 0) {
                throw PatchException(
                    "$INPUT_CLASS_DESCRIPTOR's constructor is not public, so newInstance fails",
                )
            }
        } ?: throw PatchException("$INPUT_CLASS_DESCRIPTOR is not in the app to be shown")

        // Every sheet in the app is opened through one helper, and each of those calls is handed
        // a fragment manager. Ours needs one and cannot ask for it — androidx's own accessors
        // are renamed with everything else — so the last one Sync used is remembered instead.
        var noticed = 0
        mutableClassDefBy(SHEET_HELPER_CLASS).methods
            .filter { method ->
                method.parameters.size >= 2 && method.parameters[1].toString() == FRAGMENT_MANAGER
            }
            .forEach { method ->
                method.addInstructions(
                    0,
                    "invoke-static { p1 }, " +
                            "$PROBLEMS_CLASS_DESCRIPTOR->$NOTICE_MANAGER_METHOD",
                )
                noticed++
            }
        if (noticed == 0) {
            throw PatchException("Nothing in $SHEET_HELPER_CLASS opens a sheet with a manager")
        }

        // The row itself. This goes in just after the view binding call and nowhere later:
        // Sync reuses p1 as a scratch local two instructions in, so by the end of the method it
        // holds a different view entirely — which still patches, still runs, and quietly finds
        // none of the rows.
        postMenuBuiltFingerprint.method.apply {
            val bound = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.definingClass == "Lbutterknife/ButterKnife;"
            } + 1

            addInstructions(
                bound,
                """
                    iget-object        v0, p0, $SHEET_CLASS->P0:$POST_MODEL
                    invoke-virtual     { v0 }, $POST_MODEL->$POST_ID_METHOD()Ljava/lang/String;
                    move-result-object v0
                    iget-object        v1, p0, $SHEET_CLASS->P0:$POST_MODEL
                    invoke-virtual     { v1 }, $POST_MODEL->$POST_URL_METHOD()Ljava/lang/String;
                    move-result-object v1
                    invoke-static      { p1, v0, v1 }, $ROWS_CLASS_DESCRIPTOR->$ADD_ROW_METHOD
                """,
            )
        }

        // A tap on one of our rows, answered before Sync treats it as a moderator's reason.
        val says = optionSays(this)

        rowChosenFingerprint.method.apply {
            val registers = implementation!!.registerCount
            if (registers < 3) {
                throw PatchException("The sheet answers a tap with no register to borrow")
            }
            val sheet = registers - 2
            val row = registers - 1
            if (row > 15) {
                throw PatchException("The row is in v$row, which a call cannot reach")
            }
            // A local rather than the row's own register: every local is undefined until the
            // method writes it, so borrowing one at the very top is safe, while writing over the
            // row leaves Sync reading a boolean where its object was.
            addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { v$row }, $SELECTION_OPTION_CLASS->$says()Ljava/lang/String;
                    move-result-object v0
                    invoke-static { v0 }, $PROBLEMS_CLASS_DESCRIPTOR->$CHOSE_METHOD
                    move-result v0
                    if-eqz v0, :sync
                    invoke-virtual { v$sheet }, Lt9/z1;->x3()V
                    return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }

        // Sync's list menus, which are lists rather than layouts: the entry is registered
        // the way Sync registers its own and the tap comes back as the entry object. Each is
        // paired with the list of problems that belongs where it is opened from.
        val menus = mapOf(
            commentMenuBuiltFingerprint.originalClassDef.type to "COMMENTS",
            subredditMenuFingerprint.originalClassDef.type to "FEED",
        )

        sheetBuiltFingerprint.method.apply {
            // The last thing a sheet does is ask itself for its entries, so just after that
            // call is where ours is appended. Found by shape: the sheet calls several methods
            // of its own here, and the ones taking nothing and answering nothing are the two
            // that lay it out, of which the entries are the last.
            val built = implementation!!.instructions.withIndex()
                .filter { (_, instruction) ->
                    instruction.getReference<MethodReference>()?.let { reference ->
                        reference.definingClass == SELECTION_SHEET_CLASS &&
                                reference.parameterTypes.isEmpty() &&
                                reference.returnType == "V"
                    } == true
                }
                .map { (index, _) -> index }
            if (built.isEmpty()) {
                throw PatchException("A sheet never asks itself for its entries")
            }
            val sheet = implementation!!.registerCount - parameters.size - 1

            // Guarded on the class, because this is the base of every selection sheet there is
            // — the one this bundle's own list is drawn in among them, where a *Report a Sync
            // problem* entry inside the list of things to report would be absurd.
            menus.entries.forEachIndexed { which, (menu, area) ->
                val after = built.last() + 1
                addInstructionsWithLabels(
                    after,
                    """
                        instance-of v0, v$sheet, $menu
                        if-eqz v0, :not_this_menu$which
                        const-string v0, "$area"
                        invoke-static { v$sheet, v0 }, $MENU_CLASS_DESCRIPTOR->$ADD_SHEET_ROW_METHOD
                    """,
                    ExternalLabel("not_this_menu$which", getInstruction(after)),
                )
            }
        }

        // And the tap. `Translate posts and comments` hooks the comment menu's own at the top
        // as well; whichever lands second is asked first, and each declines an entry that is
        // not its own.
        menus.keys.forEach { menu ->
            Fingerprint(
                definingClass = menu,
                name = "r0",
                parameters = listOf(SELECTION_OPTION_CLASS),
                returnType = "V",
            ).method.apply {
                if (implementation!!.registerCount < 3) {
                    throw PatchException("$menu answers a tap with no register to borrow")
                }
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p0, p1 }, $MENU_CLASS_DESCRIPTOR->$SHEET_TAPPED_METHOD
                        move-result v0
                        if-eqz v0, :sync
                        return-void
                    """,
                    ExternalLabel("sync", getInstruction(0)),
                )
            }
        }

        // The settings row, readied as a screen finishes loading its rows. Every screen comes
        // through here and one that does not hold the row is left alone.
        Fingerprint(
            definingClass = SETTINGS_SCREEN,
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                implementation!!.instructions.count() - 1,
                "invoke-static { p0 }, $SETTINGS_CLASS_DESCRIPTOR->$SETTLE_METHOD",
            )
        }

        // And its heading, which otherwise says Report reasons over a list about Sync itself.
        sheetTitleFingerprint.method.apply {
            if (implementation!!.registerCount < 2) {
                throw PatchException("The heading is built with no register to borrow")
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $PROBLEMS_CLASS_DESCRIPTOR->$TITLE_METHOD
                    move-result-object v0
                    if-eqz v0, :sync
                    return-object v0
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }
    }
}
