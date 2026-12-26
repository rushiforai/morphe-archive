package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.haptics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.answerTheScreenLookupWith
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.settingsSearchPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.nav.navigationTapFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val HAPTICS = "Lapp/morphe/extension/syncforreddit/ui/haptics/Haptics;"

private const val SETTING_KEY = "sync_up_haptics"
private const val MOTION = "Lapp/morphe/extension/syncforreddit/ui/haptics/Motion;"

/** The viewer's drag-to-close, whose base is Sync's own and whose subclasses keep their names. */
private const val VIEWER_DRAG = "Lcom/laurencedawson/reddit_sync/ui/views/drag/SubsamplingViewVerticalDragLayout;"

private const val IMAGE_VIEWER = "Lcom/laurencedawson/reddit_sync/ui/fragments/ImageViewerFragment;"
private const val VIDEO_VIEW =
    "Lcom/laurencedawson/reddit_sync/ui/views/video/CustomExoPlayerView;"

/** The video's position bar's listener on the viewer. */
private const val VIDEO_BAR_LISTENER =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/ImageViewerFragment\$j;"

private const val SWIPE_REFRESH = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;"
private const val TWO_STATE = "Landroidx/preference/TwoStatePreference;"
private const val COMMENTS_FRAGMENT =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;"
private const val ALBUM_PAGES =
    "Lcom/laurencedawson/reddit_sync/ui/activities/media/MultiImageActivity\$i;"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"

/**
 * Sync's one vibration: a 10 ms one-shot on its `Vibrator`, behind Android's Touch feedback
 * setting unless the caller forces it. Its swipe actions call it as a swipe crosses the point of
 * acting; the image peek calls it, through a sibling taking nothing, as it moves between buttons.
 */
private val syncBuzzFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("vibrator"),
)

private val collapseFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Setting CollapseAnimation"),
)

private val expandFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Setting ExpandAnimation"),
)

/** The advanced page's id, which no screen of Sync's own uses, and which the extension answers to. */
private const val SCREEN_ID = "8500"

private const val SCREEN_REFERENCE = "SYNC_UP_HAPTICS"

private const val SCREEN_XML = "cat_sync_up_haptics"

private const val SCREEN = "Lapp/morphe/extension/syncforreddit/ui/haptics/HapticsScreen;"

private const val ROOT_ROW = "com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference"
private const val HEADER = "com.laurencedawson.reddit_sync.ui.preferences.HeaderPreference"

private const val MAIN_TITLE = "Haptic feedback"
private const val SWITCH_TITLE = "Haptic feedback (Experimental)"
private const val MAIN_SUMMARY = "Shaped taps when you vote, swipe, scroll, open things, and " +
    "more, in place of Sync's own buzz. Follows Android's Touch feedback setting"

private const val ADVANCED_TITLE = "Advanced haptics"

/**
 * Material's vibration icon, written as a drawable of our own: Sync's own copy, and every other
 * icon about touch or vibration, was replaced with a stub by its resource shrinker. Tinted the
 * way Sync's own row icons are, so it follows the theme.
 */
private const val ICON = "sync_up_haptics"

/**
 * Every thing that can be felt, under the heading it is drawn beneath, each with a switch of its
 * own that is on until turned off. The keys match `Haptics` in the extension.
 */
private val TRIGGERS: List<Pair<String, List<Triple<String, String, String>>>> = listOf(
    "Buttons and actions" to listOf(
        Triple(
            "sync_up_haptics_votes", "Voting",
            "A rise when you vote up, a fall when you vote down, and a light tap when you take " +
                "a vote back",
        ),
        Triple(
            "sync_up_haptics_saves", "Saving",
            "A tap when you save or unsave a post or a comment",
        ),
        Triple(
            "sync_up_haptics_joins", "Joining subreddits",
            "A tap when you join or leave a subreddit",
        ),
        Triple(
            "sync_up_haptics_sending", "Sending",
            "A lift and a landing when a comment, an edit, a post, or a message is sent, or two " +
                "knocks if Reddit refuses it",
        ),
        Triple(
            "sync_up_haptics_switches", "Settings switches",
            "A tap when you turn a switch in the settings on or off",
        ),
        Triple(
            "sync_up_haptics_errors", "Error messages",
            "Two knocks when Sync pops up a message saying something went wrong, such as " +
                "Error loading album",
        ),
        Triple(
            "sync_up_haptics_copying", "Copying",
            "A double tap when something is copied to the clipboard",
        ),
        Triple(
            "sync_up_haptics_eyedropper", "Picking a color",
            "A tap when a color taken from the screen or a picture goes into a color picker",
        ),
    ),
    "Gestures" to listOf(
        Triple(
            "sync_up_haptics_refresh", "Pull to refresh",
            "A snap as a pull passes the point of refreshing, a fall if it is pulled back, and " +
                "a spin as the refresh starts",
        ),
        Triple(
            "sync_up_haptics_swipe_actions", "Swipe actions",
            "A snap as a swipe on a post or a comment passes the point of acting, in place of " +
                "Sync's own buzz. Off, the swipe is silent",
        ),
        Triple(
            "sync_up_haptics_folding", "Collapsing comments",
            "A closing tone when you collapse a comment thread, and an opening one when you " +
                "expand it",
        ),
        Triple(
            "sync_up_haptics_peek", "Image peek",
            "A tick as a held finger moves between the buttons of a picture's peek, in place " +
                "of Sync's own buzz. Off, it is silent",
        ),
        Triple(
            "sync_up_haptics_drag_out", "Dragging a picture out",
            "A lift when a picture in the viewer is long-pressed and picked up to drop into " +
                "another app",
        ),
    ),
    "Opening and closing" to listOf(
        Triple(
            "sync_up_haptics_posts_opening", "Opening a post",
            "A tap as a post opens, on its own or beside the feed",
        ),
        Triple(
            "sync_up_haptics_media_opening", "Opening media",
            "A short pop as a picture, an album, or a video opens in the viewer",
        ),
        Triple(
            "sync_up_haptics_sheets", "Menus and sheets",
            "A soft swell as a menu, the search panel, or another of Sync's sheets slides up",
        ),
        Triple(
            "sync_up_haptics_swipe_back", "Swiping a post away",
            "Felt all the way while you drag a post sideways to close it, firmer the faster " +
                "and further it goes",
        ),
        Triple(
            "sync_up_haptics_swipe_away", "Swiping media away",
            "Felt all the way while you drag a picture or a video up or down to close it",
        ),
        Triple(
            "sync_up_haptics_back_gesture", "Back gesture",
            "Felt while Android's back gesture is pulled out, then a snap if it closes the " +
                "screen, or slack if you let it go back",
        ),
    ),
    "Moving around" to listOf(
        Triple(
            "sync_up_haptics_scroll", "Tick past each post",
            "A soft tick for each post or comment scrolled past, and a firmer one going back up",
        ),
        Triple(
            "sync_up_haptics_album", "Turning album pages",
            "A tick for each picture turned to in an album, firmer going back",
        ),
        Triple(
            "sync_up_haptics_bar", "Bars and buttons",
            "The same tick for every button on the bottom bar, the side bar, the floating " +
                "button and its actions, and the comment navigation bar",
        ),
        Triple(
            "sync_up_haptics_pill", "Navigation pill",
            "Each button felt as what it does, a refusal where there is nowhere further to go, " +
                "a lift as the pill is picked up, and a landing as it settles",
        ),
    ),
    "Video" to listOf(
        Triple(
            "sync_up_haptics_video_buttons", "Video buttons",
            "A stop, a start, an off or an on tap, and a step down or up for the pause, play, " +
                "volume, speed, and back-to-start buttons",
        ),
        Triple(
            "sync_up_haptics_scrubbing", "Position bar",
            "A notch every fortieth of the video as you drag its position bar, firmer going " +
                "forward",
        ),
        Triple(
            "sync_up_haptics_seeking", "Seeking by swiping",
            "A notch every fortieth of the video, or every second, as you swipe sideways " +
                "across it to seek",
        ),
        Triple(
            "sync_up_haptics_volume", "Volume by swiping",
            "A firm click at each step the volume takes as you double-tap and drag up or down",
        ),
    ),
)

/**
 * The main switch, in a category of its own straight after Sync's Gestures, since Sync hides
 * whole categories of the General screen in tablet mode, with the way to the advanced page under
 * it. That page carries the main switch again, so the gathered screen can lead straight there.
 */
private val hapticsSettingsPatch = resourcePatch(
    description = "Adds the haptics switch to General, and the page of switches for each haptic.",
) {
    dependsOn(settingsSearchPatch)

    execute {
        // One row on the gathered screen, leading to the page that carries the main switch and
        // every switch under it, rather than the switch on its own above a second row.
        GatheredSettings.page(
            MAIN_TITLE,
            "Turn on haptics, and choose which play",
            ICON,
            reference = SCREEN_REFERENCE,
            files = listOf("res/xml/$SCREEN_XML.xml"),
        )
        GatheredSettings.notGathered(SETTING_KEY)
        GatheredSettings.searchOn(
            SCREEN_XML,
            MAIN_TITLE,
            ICON,
            reference = SCREEN_REFERENCE,
        )

        get("res/drawable/$ICON.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    android:width=\"24dp\"\n" +
                "    android:height=\"24dp\"\n" +
                "    android:tint=\"?attr/colorControlNormal\"\n" +
                "    android:viewportWidth=\"24\"\n" +
                "    android:viewportHeight=\"24\">\n" +
                "    <path\n" +
                "        android:fillColor=\"@android:color/white\"\n" +
                "        android:pathData=\"M0,15h2V9H0v6zM3,17h2V7H3v10zM22,9v6h2V9h-2zM19,17h2V7h-2v10z" +
                "M16.5,3h-9C6.67,3 6,3.67 6,4.5v15c0,0.83 0.67,1.5 1.5,1.5h9c0.83,0 1.5,-0.67 " +
                "1.5,-1.5v-15C18,3.67 17.33,3 16.5,3zM16,19H8V5h8v14z\" />\n" +
                "</vector>\n",
        )

        document("res/values/integers.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val id = document.createElement("integer")
            id.setAttribute("name", SCREEN_REFERENCE)
            id.appendChild(document.createTextNode(SCREEN_ID))
            resources.appendChild(id)
        }

        // Built line by line: an indented template is trimmed after what goes into it, which
        // would put spaces in front of the declaration.
        get("res/xml/$SCREEN_XML.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n" +
                "    <$HEADER app:title=\"$MAIN_TITLE\" />\n" +
                "</PreferenceScreen>\n",
        )
        document("res/xml/$SCREEN_XML.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as Element

            fun category(title: String): Element {
                val category = document.createElement("PreferenceCategory")
                document.createElement(CATEGORY_HEADER).let { header ->
                    header.setAttribute("app:categoryTitle", title)
                    category.appendChild(header)
                }
                screen.appendChild(category)
                return category
            }

            fun Element.switch(key: String, title: String, summary: String, default: Boolean) =
                document.createElement(CHECK_BOX).also { row ->
                    row.setAttribute("android:key", key)
                    row.setAttribute("android:title", title)
                    row.setAttribute("android:summary", summary)
                    row.setAttribute("android:defaultValue", default.toString())
                    appendChild(row)
                }

            // Straight under the page's own heading, which already says what it is.
            screen.switch(SETTING_KEY, SWITCH_TITLE, MAIN_SUMMARY, false)
            TRIGGERS.forEach { (heading, rows) ->
                val category = category(heading)
                rows.forEach { (key, title, summary) ->
                    // Greyed out while the main switch is off, which is on this same screen.
                    category.switch(key, title, summary, true)
                        .setAttribute("android:dependency", SETTING_KEY)
                }
            }
        }

        document("res/xml/cat_general.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val gestures = (0 until headers.length).map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Gestures" }
                ?.parentNode as? Element
                ?: throw PatchException("No Gestures category to put the switch after")

            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", MAIN_TITLE)
                category.appendChild(header)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", SETTING_KEY)
                row.setAttribute("android:title", SWITCH_TITLE)
                row.setAttribute("android:summary", MAIN_SUMMARY)
                row.setAttribute("android:defaultValue", "false")
                category.appendChild(row)
            }
            document.createElement(ROOT_ROW).let { row ->
                row.setAttribute("android:title", ADVANCED_TITLE)
                row.setAttribute("android:summary", "Choose which haptics play")
                row.setAttribute("app:custom_icon", "@drawable/$ICON")
                row.setAttribute("app:preference_ref", "@integer/$SCREEN_REFERENCE")
                category.appendChild(row)
            }
            gestures.parentNode.insertBefore(category, gestures.nextSibling)
        }
    }
}

@Suppress("unused")
val hapticsPatch = bytecodePatch(
    name = "Haptic feedback (Experimental)",
    description = "Adds shaped haptics, as Android's own apps have, when you vote, save, " +
        "refresh, swipe, scroll, send, or open things, each of which can be turned off. They " +
        "are off until turned on in Settings > General.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, interceptHttpRequests, hapticsSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$HAPTICS->watch(Landroid/app/Application;)V",
            "$HAPTICS->insteadOfSwipeBuzz(Z)Z",
            "$HAPTICS->insteadOfPeekBuzz()Z",
            "$HAPTICS->pulled(Landroid/view/View;FF)V",
            "$HAPTICS->released(Landroid/view/View;)V",
            "$HAPTICS->switched(Ljava/lang/Object;Z)V",
            "$HAPTICS->commentCollapsed()V",
            "$HAPTICS->commentExpanded()V",
            "$HAPTICS->pageTurned(I)V",
            "$HAPTICS->navigated()V",
            "$HAPTICS->button(Landroid/view/View;)V",
            "$HAPTICS->postOpened(Ljava/lang/Object;Landroid/view/View;)V",
            "$HAPTICS->sheetShown(Landroid/view/View;)V",
            "$HAPTICS->said(Ljava/lang/String;)V",
            "$MOTION->draggableAcross(Landroid/view/ViewGroup;)V",
            "$MOTION->draggableUpAndDown(Landroid/view/ViewGroup;)V",
            "$MOTION->scrubbed(Landroid/view/View;IZ)V",
            "$SCREEN->screenFor(I)Lpa/d;",
            "$SCREEN->titleFor(I)Ljava/lang/String;",
        )
        Fingerprint(definingClass = HAPTICS, name = "isPatchIncluded").method.returnEarly(true)

        // Built by the settings by name, so it has to be public with a public constructor.
        classDefByOrNull(SCREEN)?.takeIf { AccessFlags.PUBLIC.isSet(it.accessFlags) }
            ?: throw PatchException("$SCREEN is not public, so it cannot be built")
        answerTheScreenLookupWith(SCREEN)

        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $HAPTICS->watch(Landroid/app/Application;)V",
        )

        // Sync's buzz, answered where ours is on. Both have a local free at index 0: the one
        // taking a flag holds five registers for one parameter, and its sibling one for none.
        val buzz = syncBuzzFingerprint.method
        buzz.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $HAPTICS->insteadOfSwipeBuzz(Z)Z
                move-result v0
                if-eqz v0, :sync
                return-void
            """,
            ExternalLabel("sync", buzz.getInstruction(0)),
        )
        val peek = mutableClassDefBy(buzz.definingClass).methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "V" &&
                AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.implementation?.instructions?.any {
                    (it as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.name == buzz.name &&
                            reference.definingClass == buzz.definingClass
                    }
                } == true
        } ?: throw PatchException("No sibling of Sync's buzz that calls it")
        peek.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $HAPTICS->insteadOfPeekBuzz()Z
                move-result v0
                if-eqz v0, :sync
                return-void
            """,
            ExternalLabel("sync", peek.getInstruction(0)),
        )

        // Pull to refresh. The release decides by comparing how far it came with one float field,
        // which is the distance that refreshes; the drag is the other private (F)V that reads it.
        mutableClassDefBy(SWIPE_REFRESH).apply {
            val privateFloats = methods.filter {
                AccessFlags.PRIVATE.isSet(it.accessFlags) && it.returnType == "V" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("F")
            }
            val release = privateFloats.singleOrNull { method ->
                val first = method.implementation?.instructions?.firstOrNull()
                first?.opcode == Opcode.IGET && method.implementation!!.instructions.any {
                    (it as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.definingClass == SWIPE_REFRESH &&
                            reference.parameterTypes.map { type -> type.toString() } ==
                            listOf("Z", "Z")
                    }
                }
            } ?: throw PatchException("No release on SwipeRefreshLayout")
            val needed = (release.implementation!!.instructions.first() as ReferenceInstruction)
                .reference as FieldReference
            val drag = privateFloats.singleOrNull { method ->
                method != release && method.implementation!!.instructions.count() > 50 &&
                    method.implementation!!.instructions.take(8).any {
                        it.opcode == Opcode.IGET &&
                            (it as ReferenceInstruction).reference == needed
                    }
            } ?: throw PatchException("No drag on SwipeRefreshLayout")
            if (drag.implementation!!.registerCount - 2 < 1) {
                throw PatchException("The drag has no free register")
            }
            drag.addInstructions(
                0,
                """
                    iget v0, p0, $SWIPE_REFRESH->${needed.name}:F
                    invoke-static { p0, p1, v0 }, $HAPTICS->pulled(Landroid/view/View;FF)V
                """,
            )
            release.addInstruction(
                0,
                "invoke-static { p0 }, $HAPTICS->released(Landroid/view/View;)V",
            )
        }

        // A switch in the settings: its click toggles, asks the change to be accepted, and only
        // where it is calls the setter with the new value. Felt just after that call, which the
        // refusal branches past.
        mutableClassDefBy(TWO_STATE).methods.single {
            it.name == "T" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.apply {
            val set = instructions.indexOfLast {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    (it as ReferenceInstruction).reference.let { reference ->
                        reference is MethodReference && reference.definingClass == TWO_STATE &&
                            reference.parameterTypes.map { type -> type.toString() } ==
                            listOf("Z") && reference.returnType == "V"
                    }
            }
            if (set < 0) throw PatchException("No setter in a switch's click")
            val value = (getInstruction(set) as FiveRegisterInstruction).registerD
            addInstruction(
                set + 1,
                "invoke-static { p0, v$value }, $HAPTICS->switched(Ljava/lang/Object;Z)V",
            )
        }

        collapseFingerprint.method.addInstruction(0, "invoke-static { }, $HAPTICS->commentCollapsed()V")
        expandFingerprint.method.addInstruction(0, "invoke-static { }, $HAPTICS->commentExpanded()V")

        // An album's page listener keeps its class name; its page-selected answer is the (I)V
        // that is neither the scroll-state one nor the scrolled one, both of which are named by
        // ViewPager's own interface too, so the three are told apart by what they take.
        mutableClassDefBy(ALBUM_PAGES).methods.filter {
            it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf("I")
        }.let { candidates ->
            // Of the two taking one int, the scroll-state one reads the state against 1 (dragging)
            // straight away; page-selected does not.
            val selected = candidates.singleOrNull { method ->
                method.implementation!!.instructions.none { it.opcode == Opcode.IF_NE }
            } ?: candidates.singleOrNull { it.name == "c" }
            ?: throw PatchException("No page-selected on the album's listener")
            selected.addInstruction(0, "invoke-static { p1 }, $HAPTICS->pageTurned(I)V")
        }

        // Every one of Sync's sheets as it is given its view, which is it coming up: each
        // extends this one and calls it first.
        Fingerprint(
            definingClass = "Ls9/f;",
            name = "o2",
            parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
            returnType = "V",
        ).method.addInstruction(0, "invoke-static { p1 }, $HAPTICS->sheetShown(Landroid/view/View;)V")

        // A post's comments given their view, which is the post opening, whether in a screen of
        // its own or beside the feed on a tablet.
        mutableClassDefBy(COMMENTS_FRAGMENT).methods.singleOrNull {
            it.name == "o2" && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } ==
                listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        }?.addInstruction(
            0,
            "invoke-static { p0, p1 }, $HAPTICS->postOpened(Ljava/lang/Object;Landroid/view/View;)V",
        ) ?: throw PatchException("No onViewCreated on the comments")

        // Sync's two drag-to-close layouts, registered as each is made: the post's swipe back,
        // which is the class its "Starting drag" log is in and drags sideways, and the viewer's,
        // which drags up or down. After the superclass's constructor, where `this` is an object.
        fun registerFromConstructors(type: String, method: String) {
            mutableClassDefBy(type).methods.filter { it.name == "<init>" }.forEach { init ->
                val superCall = init.instructions.indexOfFirst {
                    it.opcode == Opcode.INVOKE_DIRECT &&
                        (it as ReferenceInstruction).reference.let { reference ->
                            reference is MethodReference && reference.name == "<init>"
                        }
                }
                if (superCall < 0) throw PatchException("$type has a constructor with no super call")
                init.addInstruction(
                    superCall + 1,
                    "invoke-static { p0 }, $MOTION->$method(Landroid/view/ViewGroup;)V",
                )
            }
        }
        val swipeBack = Fingerprint(
            returnType = "V",
            parameters = emptyList(),
            strings = listOf("Starting drag"),
        ).method.definingClass
        registerFromConstructors(swipeBack, "draggableAcross")
        val viewerDrag = mutableClassDefBy(VIEWER_DRAG).superclass
            ?: throw PatchException("The viewer's drag layout has no base")
        registerFromConstructors(viewerDrag, "draggableUpAndDown")

        // The video's position bar, moved by a finger: the listener keeps its name, and its
        // progress method is the one taking the bar, a position, and whether a finger moved it.
        mutableClassDefBy(VIDEO_BAR_LISTENER).methods.singleOrNull {
            it.name == "onProgressChanged"
        }?.addInstruction(
            0,
            "invoke-static { p1, p2, p3 }, $MOTION->scrubbed(Landroid/view/View;IZ)V",
        ) ?: throw PatchException("No progress listener on the video's position bar")

        // The viewer's video buttons, which ButterKnife binds and so keep their names, and the
        // player's own changes, which a press is read off. The player is paused by the viewer
        // too, so a change counts only straight after a press.
        fun atStart(type: String, name: String, call: String) {
            mutableClassDefBy(type).methods.singleOrNull { it.name == name }
                ?.addInstruction(0, "invoke-static { }, $HAPTICS->$call()V")
                ?: throw PatchException("No $name on $type")
        }
        listOf("onGifButtonClicked", "onVolumeButtonClicked").forEach {
            atStart(IMAGE_VIEWER, it, "videoButton")
        }
        atStart(IMAGE_VIEWER, "onSpeedPlusClicked", "videoFaster")
        atStart(IMAGE_VIEWER, "onSpeedMinusClicked", "videoSlower")
        atStart(IMAGE_VIEWER, "onGifBackButtonClicked", "videoBack")
        atStart(VIDEO_VIEW, "pause", "videoPaused")
        atStart(VIDEO_VIEW, "resume", "videoResumed")
        atStart(VIDEO_VIEW, "mute", "videoMuted")
        atStart(VIDEO_VIEW, "unmute", "videoUnmuted")

        // Sync's helper for saying something in passing, which nearly every message it pops up
        // goes through, errors included. Each of its three ways in is handed the words; which
        // parameter they are differs.
        mapOf(
            "c" to ("(Landroid/content/Context;Ljava/lang/String;)V" to "p1"),
            "d" to ("(Ljava/lang/String;)V" to "p0"),
            "e" to ("(Ljava/lang/String;Landroid/content/Context;)V" to "p0"),
        ).forEach { (name, shapeAndWords) ->
            val (shape, words) = shapeAndWords
            mutableClassDefBy("Lgb/p;").methods.singleOrNull { method ->
                method.name == name && AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.parameterTypes.joinToString("", "(", ")") + method.returnType == shape
            }?.addInstruction(
                0,
                "invoke-static { $words }, $HAPTICS->said(Ljava/lang/String;)V",
            ) ?: throw PatchException("No $name$shape on Sync's message helper")
        }

        navigationTapFingerprint.method.addInstruction(
            0,
            "invoke-static { }, $HAPTICS->navigated()V",
        )

        // Sync's floating button, felt as every other button on the bars is (issue #87). At the
        // top of its tap, which every press of it reaches, whatever it is set to do.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/posts/PostsFab;",
            name = "onClick",
            parameters = listOf("Landroid/view/View;"),
            returnType = "V",
        ).method.addInstruction(
            0,
            "invoke-static { p1 }, $HAPTICS->button(Landroid/view/View;)V",
        )
    }
}
