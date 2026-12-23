package app.morphe.patches.reddit.customclients.sync.syncforreddit.http.x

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
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.openLinkFingerprint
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
import app.morphe.patches.util.X_MARK
import app.morphe.patches.util.drawableNamed
import app.morphe.patches.util.requireExtensionMethods
import app.morphe.patches.util.writeBrandMark
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private const val EXTENSION = "Lapp/morphe/extension/syncforreddit/http/x/"

private const val INTERCEPTOR_CLASS_DESCRIPTOR = "${EXTENSION}XPatch;"

private const val X_CLASS_DESCRIPTOR = "${EXTENSION}X;"

private const val LINKS_CLASS_DESCRIPTOR = "${EXTENSION}XLinks;"

private const val OPENS_ACCOUNT_METHOD =
    "opensAccount(Landroid/content/Context;Ljava/lang/String;)Z"

private const val SETTINGS_CLASS_DESCRIPTOR = "${EXTENSION}XSettings;"

private const val SCREEN_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirror/MirrorScreen;"

private const val INSTEAD_OF_METHOD = "insteadOf(Ljava/lang/String;)Ljava/lang/String;"

private const val SETTLE_METHOD = "settle(Lpa/d;)V"

/** Sync's own settings screen, which every one of its screens is. */
private const val SETTINGS_SCREEN = "Lpa/d;"

/** Where a link's fate is decided, which is what this changes. */
private const val LINKS_SCREEN = "res/xml/cat_links.xml"

/** The section of that screen listing which links Sync opens itself. */
private const val OPENED_IN_APP = "Links opened in app"

private const val OUR_SCREEN = "cat_sync_up_x"

private const val OUR_SCREEN_ID = "SYNC_UP_X"

private const val OUR_SCREEN_NUMBER = 8230

private const val ON_KEY = "sync_up_x"

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"

private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"

private const val CHECK_BOX = "$PREFERENCES.defaults.SyncCheckBoxPreference"

private const val SYNC_PREFERENCE = "$PREFERENCES.defaults.SyncPreference"

private const val HEADER = "$PREFERENCES.HeaderPreference"

private const val ROOT_ROW = "$PREFERENCES.custom.RootPreference"

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

/**
 * Puts the switch on *Link handling* and the setting up on a screen of its own.
 *
 * <p>The same shape as the Instagram mirror's, and for the same reasons: what this changes is
 * where an X link goes, and Sync's own list of which links it opens itself is exactly the list a
 * reader looks down to find out whether X is one of them.
 *
 * <p>Has no name, and so is not offered on its own.
 */
internal val xSettingsPatch = resourcePatch(
    description = "Adds the X switch to Link handling and the screen that sets it up.",
) {
    dependsOn(settingsSearchPatch)

    execute {
        GatheredSettings.page(
            "X mirror (Experimental)",
            "The Shitter instance you host, and what it asks for",
            "sync_up_brand_x_row",
            reference = "SYNC_UP_X",
            files = listOf("res/xml/cat_sync_up_x.xml"),
            ours = listOf("sync_up_x"),
            section = "Mirrors",
        )

        GatheredSettings.searchOn(
            "cat_sync_up_x",
            "X mirror",
            "sync_up_brand_x_row",
            reference = "SYNC_UP_X",
        )
        writeBrandMark("sync_up_brand_x", X_MARK)
        // The same outlines the heading carries, tinted for a row: a settings row gives its
        // icon no colour of its own, and the heading's copy is a white stroke that the code
        // drawing it colours in.
        writeBrandMark("sync_up_brand_x_row", X_MARK, "?attr/colorControlNormal")
        writeBrandMark("sync_up_heart", HEART_MARK)

        document("res/values/integers.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val id = document.createElement("integer")
            id.setAttribute("name", OUR_SCREEN_ID)
            id.appendChild(document.createTextNode(OUR_SCREEN_NUMBER.toString()))
            resources.appendChild(id)
        }

        // Line by line rather than as one indented block: trimming the indent off a template
        // happens after what is interpolated into it has been put in, so four spaces end up in
        // front of the declaration and the patch fails while the APK is rebuilt.
        val rows = """
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="Your instance" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_x_row"
                    android:title="Address"
                    android:summary="Not set" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_x_try"
                    android:title="Try it"
                    android:summary="Asks the instance whether it is there and says what came back" />
            </PreferenceCategory>
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="If it asks for a password" />
                <$CHECK_BOX
                    android:key="sync_up_x_basic"
                    android:title="Send a username and password"
                    android:summary="For an instance behind something asking for one (HTTP Basic authentication)"
                    android:defaultValue="false" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_x_user"
                    android:title="Username"
                    android:summary="Not set" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_x_password"
                    android:title="Password"
                    android:summary="Not set" />
            </PreferenceCategory>
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="If it asks for a certificate" />
                <$CHECK_BOX
                    android:key="sync_up_x_mtls"
                    android:title="Send a client certificate"
                    android:summary="For an instance that asks for one (mTLS)"
                    android:defaultValue="false" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_x_certificate"
                    android:title="Certificate"
                    android:summary="Not set" />
            </PreferenceCategory>
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="About Shitter" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_x_project"
                    android:title="Shitter"
                    android:summary="The front end your instance runs, and what this reads an X post out of. Tap to open the project on Codeberg." />
                <$SYNC_PREFERENCE
                    android:key="sync_up_x_signin"
                    android:title="It needs an X account"
                    android:summary="Shitter is a Nitter fork, and X removed guest access in 2024 — so an instance can only read posts while signed in to a real account. Its own documentation covers making session tokens. X has been known to ban accounts used this way, so do not use one you care about."
                    android:selectable="false" />
            </PreferenceCategory>
            <PreferenceCategory>
                <$CATEGORY_HEADER app:categoryTitle="Kept out of a backup" />
                <$SYNC_PREFERENCE
                    android:key="sync_up_x_note"
                    android:title="Where this is kept"
                    android:summary="The address, the password, and the certificate are kept in a file of their own rather than in Sync's settings, so that Sync's Backup cannot write them out. The address of a server you run says that you run one and where."
                    android:selectable="false" />
            </PreferenceCategory>
        """.trimIndent().prependIndent("    ")

        get("res/xml/$OUR_SCREEN.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                    "    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n" +
                    "    <$HEADER app:title=\"X mirror\" />\n" +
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
            on.setAttributeNS(ANDROID_NAMESPACE, "android:title", "X posts (Experimental)")
            on.setAttributeNS(
                ANDROID_NAMESPACE,
                "android:summary",
                "Read an X post as a thread instead of leaving for a browser. Needs a "
                    + "Shitter instance you host.",
            )
            on.setAttributeNS(ANDROID_NAMESPACE, "android:defaultValue", "false")
            on.setAttribute("app:isPreferenceVisible", "false")
            // With the service's mark, as the way in to its screen beside it has, so the two
            // start their words in the same place.
            drawableNamed("sync_up_brand_x_row")?.let { on.setAttribute("app:icon", it) }
            mirrors.appendChild(on)

            val row = document.createElement(ROOT_ROW)
            row.setAttributeNS(ANDROID_NAMESPACE, "android:title", "X mirror (Experimental)")
            row.setAttributeNS(
                ANDROID_NAMESPACE,
                "android:summary",
                "The Shitter instance you host, and what it asks for",
            )
            drawableNamed("sync_up_brand_x_row")?.let { row.setAttribute("app:custom_icon", it) }
            row.setAttribute("app:preference_ref", "@integer/$OUR_SCREEN_ID")
            row.setAttribute("app:isPreferenceVisible", "false")
            mirrors.appendChild(row)
        }
    }
}

/**
 * Reads an X post in Sync, out of a Shitter the reader hosts.
 *
 * <p>Unlike the Instagram mirror, this reads **markup**: Shitter serves HTML and nothing else —
 * RSS covers only timelines, and its one JSON route is an oEmbed. The parse is written to fail
 * softly, so a template change costs a missing line rather than a post that will not open.
 */
@Suppress("unused")
val xPatch = bytecodePatch(
    name = "Read X posts in Sync",
    description = "Opens an X post as a thread, with its words, its pictures or video, and " +
            "the replies under it, read from a Shitter instance you host yourself. Nothing is " +
            "fetched until you set that address, nothing is ever asked of X directly, and a " +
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

    dependsOn(sharedExtensionPatch, privateSettingsPatch, interceptHttpRequests, xSettingsPatch, mirroredLinksPatch, mirroredVideoPatch, mirroredPicturePatch,
        mirroredViewsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$LINKS_CLASS_DESCRIPTOR->$INSTEAD_OF_METHOD",
            "$LINKS_CLASS_DESCRIPTOR->$OPENS_ACCOUNT_METHOD",
            "$SETTINGS_CLASS_DESCRIPTOR->$SETTLE_METHOD",
            "$SCREEN_CLASS_DESCRIPTOR->screenFor(I)Lpa/d;",
            "$SCREEN_CLASS_DESCRIPTOR->titleFor(I)Ljava/lang/String;",
        )

        // Both halves of the feature answer for themselves whether this patch is in the build.
        Fingerprint(
            definingClass = INTERCEPTOR_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        Fingerprint(
            definingClass = X_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // At the very top, where the address is still what was handed in. Anything that is not
        // an X post, and everything at all where no instance is set, comes back unchanged.
        openLinkFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $LINKS_CLASS_DESCRIPTOR->$INSTEAD_OF_METHOD
                move-result-object p1
            """,
        )

        // A tapped account is opened rather than rewritten, because no address reaches a
        // mirrored feed — see `opensAccount`. Answered in front of the method that decides what
        // to do with a link, which then returns before deciding anything.
        //
        // **What it returns does not matter.** Every caller of this one discards the answer, so
        // consuming the tap is a matter of returning before Sync's dispatcher runs at all.
        //
        // **In front of the rewrite above, so it is asked first.** Both are inserted at index
        // 0, so what goes in last runs first — and the rewrite would otherwise have turned a
        // mention into something this no longer recognises.
        openLinkFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $LINKS_CLASS_DESCRIPTOR->$OPENS_ACCOUNT_METHOD
                    move-result v0
                    if-eqz v0, :sync_up_lets_sync
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("sync_up_lets_sync", getInstruction(0)),
            )
        }

        // The switch and the way in to the screen, readied as a screen finishes loading its
        // rows. **At the end, not the top**: `t3` is what loads the screen's XML, so a call
        // placed in front of it is handed a fragment with no rows in it yet and finds nothing
        // to show — which is a switch that stays hidden and a feature that looks absent.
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

        // More than one patch does this to the same two methods; each declines what is not its
        // own, so whichever was injected last is simply asked first.
        answerTheScreenLookupWith(SCREEN_CLASS_DESCRIPTOR)

        classDefByOrNull(SCREEN_CLASS_DESCRIPTOR)?.let { screen ->
            if (screen.accessFlags and AccessFlags.PUBLIC.value == 0) {
                throw PatchException("$SCREEN_CLASS_DESCRIPTOR is not public")
            }
        }
    }
}
