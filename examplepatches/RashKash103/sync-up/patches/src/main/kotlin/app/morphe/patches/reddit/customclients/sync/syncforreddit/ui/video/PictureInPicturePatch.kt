package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/video/PictureInPicture;"

/** The parent of both of Sync's viewers, the one for a single picture or video and a gallery's. */
private const val VIEWER = "Lcom/laurencedawson/reddit_sync/ui/activities/media/AbstractImageActivity;"

private val VIEWERS = listOf(
    "com.laurencedawson.reddit_sync.ui.activities.media.SingleImageActivity",
    "com.laurencedawson.reddit_sync.ui.activities.media.MultiImageActivity",
)

/** The switch, read by `PictureInPicture`. */
private const val PIP_KEY = "sync_up_picture_in_picture"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"
private const val CATEGORY_TITLE = "Picture-in-picture"

/**
 * Lets the viewers go into picture-in-picture, and adds the switch for it.
 *
 * A window going into picture-in-picture changes size and, from a phone held upright, which way
 * round it is. The viewers handle only a change of theme themselves and would otherwise be
 * built again on the way in, which throws the video away, so they are told to handle the rest
 * too. Both lay themselves out again when that happens, as they do for a fold.
 */
private val pictureInPictureResourcesPatch = resourcePatch(
    description = "Lets the viewers go into picture-in-picture, and adds its setting to Media.",
) {
    execute {
        GatheredSettings.gather(CATEGORY_TITLE, ours = listOf(PIP_KEY))

        document("AndroidManifest.xml").use { document ->
            val activities = document.getElementsByTagName("activity")
            var found = 0
            for (i in 0 until activities.length) {
                val activity = activities.item(i) as Element
                if (activity.getAttribute("android:name") !in VIEWERS) continue
                found++
                activity.setAttribute("android:supportsPictureInPicture", "true")
                activity.setAttribute("android:resizeableActivity", "true")
                activity.setAttribute(
                    "android:configChanges",
                    "uiMode|screenSize|smallestScreenSize|screenLayout|orientation",
                )
            }
            if (found != VIEWERS.size) {
                throw PatchException("Expected Sync's two viewers in the manifest, found $found")
            }
        }

        document("res/xml/cat_images.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val playback = (0 until headers.length)
                .map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Video / GIF playback" }
                ?.parentNode as? Element
                ?: throw PatchException("No Video / GIF playback category in the Media settings")

            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", CATEGORY_TITLE)
                category.appendChild(header)
            }
            document.createElement(CHECK_BOX).let { row ->
                mapOf(
                    "android:key" to PIP_KEY,
                    "android:title" to "Keep videos playing in a small window",
                    "android:summary" to "Leaving the viewer while a video plays keeps it " +
                        "playing in a small window over other apps",
                    "android:defaultValue" to "false",
                ).forEach { (name, value) -> row.setAttribute(name, value) }
                category.appendChild(row)
            }
            playback.parentNode.insertBefore(category, playback.nextSibling)
        }
    }
}

@Suppress("unused")
val pictureInPicturePatch = bytecodePatch(
    name = "Picture-in-picture for videos",
    description = "Adds a setting under Settings > Media that keeps a video playing in a " +
            "small window when you leave the viewer. Off until turned on.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch, pictureInPictureResourcesPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->leaving(Landroid/app/Activity;)V",
            "$EXTENSION_CLASS_DESCRIPTOR->resumed(Landroid/app/Activity;)V",
            "$EXTENSION_CLASS_DESCRIPTOR->changed(Landroid/app/Activity;Z)V",
            "$EXTENSION_CLASS_DESCRIPTOR->configured(Landroid/app/Activity;Landroid/content/res/Configuration;)V",
        )
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        val viewer = mutableClassDefBy(VIEWER)
        listOf("onUserLeaveHint", "onPictureInPictureModeChanged", "onConfigurationChanged").forEach { name ->
            if (viewer.methods.any { it.name == name }) {
                throw PatchException("Sync's viewer already has $name")
            }
        }

        // The home gesture only takes a window into picture-in-picture where it has said so
        // beforehand, so the viewer keeps saying so while it is on the screen. Index 0 of its
        // own onResume, which nothing can branch over.
        viewer.methods.singleOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() }
            ?.addInstructions(
                0,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->resumed(Landroid/app/Activity;)V",
            ) ?: throw PatchException("Sync's viewer has no onResume")

        // None of the three is overridden between the viewer and AppCompat, so the super call
        // reaches AppCompat's or the framework's own.
        viewer.methods.add(
            ImmutableMethod(
                VIEWER, "onUserLeaveHint", emptyList(), "V",
                AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(1),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                    invoke-super { p0 }, ${viewer.superclass}->onUserLeaveHint()V
                    invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->leaving(Landroid/app/Activity;)V
                    return-void
                    """,
                )
            },
        )
        // Turning the screen or opening a foldable no longer builds the viewer again, since the
        // manifest now says it handles that itself; a zoomed picture is fitted to the new shape.
        viewer.methods.add(
            ImmutableMethod(
                VIEWER, "onConfigurationChanged",
                listOf(ImmutableMethodParameter("Landroid/content/res/Configuration;", null, null)),
                "V", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                    invoke-super { p0, p1 }, ${viewer.superclass}->onConfigurationChanged(Landroid/content/res/Configuration;)V
                    invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->configured(Landroid/app/Activity;Landroid/content/res/Configuration;)V
                    return-void
                    """,
                )
            },
        )
        viewer.methods.add(
            ImmutableMethod(
                VIEWER, "onPictureInPictureModeChanged",
                listOf(
                    ImmutableMethodParameter("Z", null, null),
                    ImmutableMethodParameter("Landroid/content/res/Configuration;", null, null),
                ),
                "V", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(3),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                    invoke-super { p0, p1, p2 }, ${viewer.superclass}->onPictureInPictureModeChanged(ZLandroid/content/res/Configuration;)V
                    invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->changed(Landroid/app/Activity;Z)V
                    return-void
                    """,
                )
            },
        )
    }
}
