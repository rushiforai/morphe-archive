package app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram

import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.privateSettingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests
import app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored.mirroredLinksPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored.mirroredPicturePatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored.mirroredVideoPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored.mirroredViewsPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored.mirrorsSectionIn
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.answerTheScreenLookupWith
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.settingsSearchPatch
import app.morphe.patches.util.HEART_MARK
import app.morphe.patches.util.INSTAGRAM_MARK
import app.morphe.patches.util.drawableNamed
import app.morphe.patches.util.requireExtensionMethods
import app.morphe.patches.util.writeBrandMark
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/instagram/InstagramPatch;"

private const val LINKS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/instagram/InstagramLinks;"

private const val REWRITE_METHOD = "rewrite(Ljava/lang/String;)Ljava/lang/String;"

/** What opens a tapped account in the app, since no address of ours ever reaches one. */
private const val OPENS_ACCOUNT_METHOD =
    "opensAccount(Landroid/content/Context;Ljava/lang/String;)Z"







private const val CHIP_ROW = "res/layout/view_chip_group_profile.xml"

private const val CHIP_CLASS =
    "com.laurencedawson.reddit_sync.ui.views.responsive.chips.ContentChip"

/** The chip ours is put after, so it is reachable without scrolling the row. */
private const val THE_CHIP_BEFORE = "About"

private const val CHIP_ID = "sync_up_instagram_open"

/** What it says, which is the wording the post's own menu already uses for the same thing. */
private const val CHIP_SAYS = "Open in browser"

/**
 * Icons that survived the resource shrinker, most apt first. Nothing cosmetic may fail a patch,
 * so a build where none of them is real gets a chip with no icon rather than no chip at all.
 */
private val CHIP_ICONS = listOf("outline_open_in_new_24", "outline_launch_24", "outline_info_24")





private const val INSTAGRAM_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/instagram/Instagram;"

private const val SCREEN_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirror/MirrorScreen;"

private const val SETTINGS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/instagram/InstagramSettings;"

private const val INPUT_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirror/MirrorInstanceInput;"

private const val SETTLE_METHOD = "settle(Lpa/d;)V"










































/** Sync's own settings screen, which every one of its screens is. */
private const val SETTINGS_SCREEN = "Lpa/d;"

/** Where a link's fate is decided, which is what this changes. */
private const val LINKS_SCREEN = "res/xml/cat_links.xml"

/** The section of that screen listing which links Sync opens itself. */
private const val OPENED_IN_APP = "Links opened in app"

/** The screen of ours, written where Sync keeps its own. */
private const val OUR_SCREEN = "cat_sync_up_instagram"

/** Its id, which has to be a number no screen of Sync's own uses. */
private const val OUR_SCREEN_ID = "SYNC_UP_INSTAGRAM"

private const val OUR_SCREEN_NUMBER = 8220

private const val ROW_KEY = "sync_up_instagram_row"

/** The switch that turns it on, which is Sync's own kind so it reads as one of that list. */
internal const val ON_KEY = "sync_up_instagram"

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"

private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"

private const val CHECK_BOX = "$PREFERENCES.defaults.SyncCheckBoxPreference"

private const val SYNC_PREFERENCE =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"

private const val HEADER = "$PREFERENCES.HeaderPreference"

private const val ROOT_ROW = "$PREFERENCES.custom.RootPreference"

/**
 * @return What a row of a selection sheet answers when asked what it reads, which is the only
 *         method on it taking nothing and giving back a string. Resolved rather than written
 *         down, since the name is the minifier's.
 */

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

/**
 * Puts the switch on *Link handling* and the setting up on a screen of its own.
 *
 * <p><b>It was one row on *Media*, and that was the wrong place twice over.</b> What this
 * changes is where an Instagram link goes, which is what *Link handling* is for — and Sync's own
 * list of which links it opens itself is exactly the list a reader would look down to find out
 * whether Instagram is one of them. So the switch goes in that list, among *Images*, *YouTube
 * videos* and the rest, and reads as one of them.
 *
 * <p>And an address was never the whole of it. An instance somebody runs for themselves is very
 * often behind a reverse proxy asking for a password or a client certificate, because publishing
 * an Instagram front end with nothing in front of it invites everybody else's traffic and the
 * rate limit that comes with it. None of that fits in a row, so there is a screen.
 *
 * <p>Has no name, and so is not offered on its own.
 */
internal val instagramSettingsPatch = resourcePatch(
    description = "Adds the Instagram switch to Link handling and the screen that sets it up.",
) {
    dependsOn(settingsSearchPatch)

    execute {
        GatheredSettings.page(
            "Instagram mirror (Experimental)",
            "The Kittygram instance you host, and what it asks for",
            "sync_up_brand_instagram_row",
            reference = "SYNC_UP_INSTAGRAM",
            files = listOf("res/xml/cat_sync_up_instagram.xml"),
            ours = listOf("sync_up_instagram"),
            section = "Mirrors",
        )

        GatheredSettings.searchOn(
            "cat_sync_up_instagram",
            "Instagram mirror",
            "sync_up_brand_instagram_row",
            reference = "SYNC_UP_INSTAGRAM",
        )
        writeBrandMark("sync_up_brand_instagram", INSTAGRAM_MARK)
        // The same outlines the heading carries, tinted for a row: a settings row gives its
        // icon no colour of its own, and the heading's copy is a white stroke that the code
        // drawing it colours in.
        writeBrandMark("sync_up_brand_instagram_row", INSTAGRAM_MARK, "?attr/colorControlNormal")
        writeBrandMark("sync_up_heart", HEART_MARK)

        // An id for the screen, which is how Sync tells its screens apart.
        document("res/values/integers.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val id = document.createElement("integer")
            id.setAttribute("name", OUR_SCREEN_ID)
            id.appendChild(document.createTextNode(OUR_SCREEN_NUMBER.toString()))
            resources.appendChild(id)
        }

        // The screen, written where Sync keeps its own. Line by line rather than as one
        // indented block: trimming the indent off a template happens after what is interpolated
        // into it has been put in, so four spaces end up in front of the declaration and the
        // patch fails while the APK is rebuilt, naming neither the file nor the line.
        val rows = """
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="Your instance" />
                <$SYNC_PREFERENCE
                    android:key="$ROW_KEY"
                    android:title="Address"
                    android:summary="Not set" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_instagram_try"
                    android:title="Try it"
                    android:summary="Asks the instance whether it is there and says what came back" />
            </PreferenceCategory>
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="If it asks for a password" />
                <$CHECK_BOX
                    android:key="sync_up_instagram_basic"
                    android:title="Send a username and password"
                    android:summary="For an instance behind something asking for one (HTTP Basic authentication)"
                    android:defaultValue="false" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_instagram_user"
                    android:title="Username"
                    android:summary="Not set" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_instagram_password"
                    android:title="Password"
                    android:summary="Not set" />
            </PreferenceCategory>
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="If it asks for a certificate" />
                <$CHECK_BOX
                    android:key="sync_up_instagram_mtls"
                    android:title="Send a client certificate"
                    android:summary="For an instance that asks for one (mTLS)"
                    android:defaultValue="false" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_instagram_certificate"
                    android:title="Certificate"
                    android:summary="Not set" />
            </PreferenceCategory>
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="About Kittygram" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_instagram_project"
                    android:title="Kittygram"
                    android:summary="The front end your instance runs, and what this reads an Instagram post out of. Tap to open the project on Codeberg." />
                <$SYNC_PREFERENCE
                    android:key="sync_up_instagram_json"
                    android:title="It needs ALLOW_JSON=true"
                    android:summary="Start your instance with ALLOW_JSON set to true. It is off by default, and without it the instance serves its website but answers nothing here." />
                <$SYNC_PREFERENCE
                    android:key="sync_up_instagram_selfhost"
                    android:title="You have to run your own"
                    android:summary="There are public instances, and this does not offer them: a public one sees every post you open and is shared with whoever else found it, which is most of what a front end exists to avoid. Running one is a container and a port."
                    android:selectable="false" />
            </PreferenceCategory>
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="Kept out of a backup" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_instagram_note"
                    android:title="Where this is kept"
                    android:summary="The address, the password, and the certificate are kept in a file of their own rather than in Sync's settings, so that Sync's Backup cannot write them out. The address of a server you run says that you run one and where."
                    android:selectable="false" />
            </PreferenceCategory>
        """.trimIndent().prependIndent("    ")

        get("res/xml/$OUR_SCREEN.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                    "    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n" +
                    "    <$HEADER app:title=\"Instagram mirror\" />\n" +
                    rows + "\n" +
                    "</PreferenceScreen>\n",
        )

        document(LINKS_SCREEN).use { document ->
            // **One section both mirrors share**, found or made rather than placed here: the
            // switch and the way in to the setting-up screen are one feature and belong
            // together. See `mirrorsSectionIn`.
            val mirrors = mirrorsSectionIn(document)

            val on = document.createElement(CHECK_BOX)
            on.setAttributeNS(ANDROID_NAMESPACE, "android:key", ON_KEY)
            on.setAttributeNS(ANDROID_NAMESPACE, "android:title", "Instagram posts (Experimental)")
            on.setAttributeNS(
                ANDROID_NAMESPACE,
                "android:summary",
                "Read an Instagram post as a thread instead of leaving for a browser. Needs "
                    + "a Kittygram instance you host.",
            )
            on.setAttributeNS(ANDROID_NAMESPACE, "android:defaultValue", "false")
            on.setAttribute("app:isPreferenceVisible", "false")
            // With the service's mark, as the way in to its screen beside it has, so the two
            // start their words in the same place.
            drawableNamed("sync_up_brand_instagram_row")?.let { on.setAttribute("app:icon", it) }
            mirrors.appendChild(on)

            val row = document.createElement(ROOT_ROW)
            row.setAttributeNS(ANDROID_NAMESPACE, "android:title", "Instagram mirror (Experimental)")
            row.setAttributeNS(
                ANDROID_NAMESPACE,
                "android:summary",
                "The Kittygram instance you host, and what it asks for",
            )
            drawableNamed("sync_up_brand_instagram_row")?.let { row.setAttribute("app:custom_icon", it) }
            row.setAttribute("app:preference_ref", "@integer/$OUR_SCREEN_ID")
            row.setAttribute("app:isPreferenceVisible", "false")
            mirrors.appendChild(row)
        }
    }
}

/**
 * Puts the chip that leaves a mirrored profile into the profile's own row.
 *
 * <p>The row is a layout rather than something built at runtime — a `<merge>` of `ContentChip`
 * views, one per entry — so a chip of ours is declared beside Sync's own and found by its id.
 * The id is declared here with `@+id/`, where it is used, rather than in a values file: a file
 * holding nothing but `<item type="id">` is refused when the resource table is written back.
 *
 * <p>Hidden on every profile that is not a mirror, which the extension does as the row is
 * dressed. Declared visible would show it on all of Reddit's for the frame before that.
 *
 * <p>Has no name, and so is not offered on its own.
 */
internal val instagramChipPatch = resourcePatch(
    description = "Adds the chip that opens a mirrored account on Instagram itself.",
) {
    execute {
        val icon = CHIP_ICONS.firstNotNullOfOrNull { drawableNamed(it) }

        document(CHIP_ROW).use { document ->
            val chips = document.getElementsByTagName(CHIP_CLASS)
            val after = (0 until chips.length)
                .map { chips.item(it) as Element }
                .firstOrNull { it.getAttribute("android:text") == THE_CHIP_BEFORE }
                ?: throw PatchException("No chip to put the Instagram one after")

            val chip = document.createElement(CHIP_CLASS)
            chip.setAttributeNS(ANDROID_NAMESPACE, "android:id", "@+id/$CHIP_ID")
            chip.setAttributeNS(ANDROID_NAMESPACE, "android:layout_width", "wrap_content")
            chip.setAttributeNS(ANDROID_NAMESPACE, "android:layout_height", "wrap_content")
            chip.setAttributeNS(ANDROID_NAMESPACE, "android:text", CHIP_SAYS)
            chip.setAttributeNS(ANDROID_NAMESPACE, "android:visibility", "gone")
            if (icon != null) {
                chip.setAttribute("app:chipIcon", icon)
            }

            after.parentNode.insertBefore(chip, after.nextSibling)
        }
    }
}

/**
 * Reads an Instagram post inside Sync, as a thread, out of the reader's own Kittygram.
 *
 * <p>Nothing is drawn by this patch and no view is injected. Sync renders whatever
 * Reddit-shaped JSON reaches it, so a link is rewritten into a thread address, Sync asks for
 * that thread, and the interceptor answers it out of the instance — the same mechanism that
 * already stands in for a profile Reddit will not list. A tap on the name under such a post
 * asks for that author's feed, and that is answered too, so reading through works.
 *
 * <p><b>One address, typed by the reader, and never a published one.</b> Kittygram publishes a
 * list of instances and this deliberately never consults it. Reading Instagram through somebody
 * else's server tells that server what is being read, and a post here is fetched rather than
 * merely linked, so the choice is made once and knowingly. With nothing set, every part of this
 * stands aside and links behave exactly as they did.
 *
 * <p><b>Nothing can be written.</b> A vote, a save or a reply would carry an id Reddit has never
 * heard of. Each is refused and the reader is offered Instagram's own app instead, which is the
 * only place the thing they are reading can be acted on.
 */
@Suppress("unused")
val instagramPatch = bytecodePatch(
    name = "Read Instagram posts in Sync",
    description = "Opens an Instagram post as a thread, with its caption, its picture, and its " +
            "comments, read from a Kittygram instance you host yourself. Nothing is fetched " +
            "until you set that address, nothing is ever asked of Instagram directly, and a " +
            "mirrored post cannot be voted on or replied to.",
    // **Ticked in the patcher, and off in the app.** Most readers never scroll the patch
    // list, so a patch left unticked is one they will never learn exists. Applying it puts
    // the switch and the way in to the instance screen in Sync's own settings, where they
    // can be found — and the switch itself is written `android:defaultValue="false"` with no
    // instance set, so nothing is turned on by it.
    //
    // Measured rather than assumed: with this applied and no instance configured, a feed, a
    // post and a comment box are pixel-identical to a build without it bar the clock and a
    // blinking caret, and not one line is logged. Both interceptors ask the host, then the
    // setting, then hand the request straight on without reading it.
    default = true,
) {
    category("2. Media")

    dependsOn(
        sharedExtensionPatch,
        privateSettingsPatch,
        interceptHttpRequests,
        instagramSettingsPatch,
        instagramChipPatch,
        mirroredLinksPatch,
        mirroredVideoPatch,
        mirroredPicturePatch,
        mirroredViewsPatch,
    )

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$LINKS_CLASS_DESCRIPTOR->$REWRITE_METHOD",
            "$LINKS_CLASS_DESCRIPTOR->$OPENS_ACCOUNT_METHOD",
            "$SETTINGS_CLASS_DESCRIPTOR->$SETTLE_METHOD",
            "$SCREEN_CLASS_DESCRIPTOR->screenFor(I)Lpa/d;",
            "$SCREEN_CLASS_DESCRIPTOR->titleFor(I)Ljava/lang/String;",
        )

        // The screen the switch leads to, answered before Sync looks the id up itself. More
        // than one patch does this to the same two methods; each declines what is not its own.
        answerTheScreenLookupWith(SCREEN_CLASS_DESCRIPTOR)

        // androidx rebuilds a fragment from its class name after the process has been away, so
        // the class and its constructor have to be public — and that does not fail until a
        // reader opens the screen, which is why it is checked here instead.
        classDefByOrNull(SCREEN_CLASS_DESCRIPTOR)?.let { screen ->
            if (screen.accessFlags and AccessFlags.PUBLIC.value == 0) {
                throw PatchException("$SCREEN_CLASS_DESCRIPTOR is not public")
            }
            val built = screen.methods.firstOrNull {
                it.name == "<init>" && it.parameters.isEmpty()
            } ?: throw PatchException("$SCREEN_CLASS_DESCRIPTOR has no empty constructor")
            if (built.accessFlags and AccessFlags.PUBLIC.value == 0) {
                throw PatchException("$SCREEN_CLASS_DESCRIPTOR's constructor is not public")
            }
        }

        // Sync's sheet helper builds a sheet with `Class.newInstance()`, and androidx rebuilds a
        // fragment from its class name after the process has been away. Both need the class and
        // its constructor public, and neither fails until a reader taps the row — so it is
        // checked here, where it is a patch failure instead.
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

        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // Asked by the alerts, which have to tell a copy restored from a backup apart from one
        // where nothing was ever set up — and the keys saying a password is needed travel in a
        // backup whether or not the build they land in has this patch at all.
        Fingerprint(
            definingClass = INSTAGRAM_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // At the very top, where the address is still what was handed in: the method copies it
        // into the call a few instructions later, so rewriting the parameter in place is what
        // reaches everything downstream. Anything that is not an Instagram post, and everything
        // at all where no instance is set, comes back unchanged.
        openLinkFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $LINKS_CLASS_DESCRIPTOR->$REWRITE_METHOD
                move-result-object p1
            """,
        )

        // A tapped account is opened rather than rewritten, because there is no address that
        // reaches a mirrored feed — see `opensAccount`. Answered here, in front of the method
        // that decides what to do with a link, and the method returns before deciding anything.
        //
        // **What it returns does not matter.** Every caller of this one discards the answer:
        // `LinkHelper.y` calls it and returns void, the download receiver ignores it, and the
        // method's own recursive calls hand back a register of their own. So consuming the tap
        // is a matter of returning before Sync's dispatcher runs at all, not of the verdict.
        openLinkFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $LINKS_CLASS_DESCRIPTOR->$OPENS_ACCOUNT_METHOD
                    move-result v0
                    if-eqz v0, :sync
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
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


        // And the link-post path, which does not pass through the method above. What it
        // answers is rewritten on the way out, at the single return every path reaches.
        postLinkFingerprint.method.apply {
            // **Every return, not the last instruction.** This one answers from four places
            // depending on what kind of post it is, so a call placed in front of the final
            // return would reach one of them and silently miss the rest — the same shape as
            // `M3`, where the branch that mattered jumped straight to the return.
            //
            // Taken from the end backwards, since inserting moves everything after it.
            val answers = implementation!!.instructions
                .withIndex()
                .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
                .map { (at, _) -> at }
            if (answers.isEmpty()) {
                throw PatchException("The link-post address is answered from nowhere")
            }
            answers.reversed().forEach { at ->
                val answered = (getInstruction(at) as OneRegisterInstruction).registerA
                addInstructions(
                    at,
                    """
                        invoke-static { v$answered }, $LINKS_CLASS_DESCRIPTOR->$REWRITE_METHOD
                        move-result-object v$answered
                    """,
                )
            }
        }

    }
}
