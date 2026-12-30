package app.southstar21.patches.youtubemusic.misc.extension

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.southstar21.patches.youtubemusic.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.southstar21.patches.youtubemusic.shared.MusicActivityOnCreateFingerprint
import app.southstar21.patches.youtubemusic.shared.MusicActivityWindowFocusFingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val YOUTUBE_MUSIC_HOOKS_CLASS = "Lapp/southstar21/extension/youtubemusic/YouTubeMusicHooks;"

/** Its settings pages: one flat list, and in newer versions one in groups, which the server picks. */
private val SETTINGS_PAGES = listOf("settings_headers", "settings_headers_grouped")

private const val SETTINGS_ENTRY_LAYOUT = "southstar21_settings_entry"

/**
 * The southstar21 Patches card at the top of YouTube Music's own Settings: a Preference with the
 * extension's view as its layout, which opens the menu itself. A page that isn't there is left out,
 * the button in the top bar opens the menu either way.
 */
private val settingsEntryPatch = resourcePatch {
    execute {
        get("res/layout").mkdirs()
        get("res/layout/$SETTINGS_ENTRY_LAYOUT.xml").writeText(
            """<?xml version="1.0" encoding="utf-8"?>
            |<app.southstar21.extension.youtubemusic.settings.SettingsEntry
            |    xmlns:android="http://schemas.android.com/apk/res/android"
            |    android:layout_width="match_parent"
            |    android:layout_height="wrap_content"
            |    android:background="@android:color/transparent" />
            |
            """.trimMargin(),
        )
        SETTINGS_PAGES.map { "res/xml/$it.xml" }.filter { get(it).exists() }.forEach { page ->
            document(page).use { document ->
                val screen = document.documentElement
                screen.insertBefore(
                    document.createElement("Preference").apply {
                        setAttribute("android:key", "southstar21_patches")
                        setAttribute("android:layout", "@layout/$SETTINGS_ENTRY_LAYOUT")
                        setAttribute("android:persistent", "false")
                        // The card is the button, not the row around it.
                        setAttribute("android:selectable", "false")
                        // First whatever other patches put at the top.
                        setAttribute("android:order", "-1")
                    },
                    screen.firstChild,
                )
            }
        }
    }
}

/**
 * Bundles the YouTube Music extension (extensions/youtubemusic) into the app and calls its
 * shared hook, which starts every included patch. Every YouTube Music patch depends on this.
 */
val youTubeMusicSharedExtensionPatch = bytecodePatch {
    dependsOn(settingsEntryPatch)

    extendWith("extensions/youtubemusic.mpe")

    execute {
        MusicActivityWindowFocusFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $YOUTUBE_MUSIC_HOOKS_CLASS->onMainActivityWindowFocusChanged(Landroid/app/Activity;)V",
        )
    }
}

/**
 * A named YouTube Music patch: for the versions in Constants, its [description] followed by the note that it needs
 * Morphe Patches' MicroG support (GmsCore support before Morphe Patches 2.8), and stopping the build
 * without it (see requireGmsCoreSupport).
 */
internal fun youTubeMusicPatch(
    name: String,
    description: String,
    default: Boolean,
    block: BytecodePatchBuilder.() -> Unit,
) = bytecodePatch(
    name = name,
    description = "$description Requires Morphe Patches with MicroG support, applied together in Expert mode.",
    default = default,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    block()

    finalize {
        requireGmsCoreSupport()
    }
}

/**
 * Stops the build when Morphe Patches' MicroG support (GmsCore support before 2.8) isn't part of
 * it. A patched YouTube Music can only sign in to Google through MicroG, which that patch sets up;
 * without it the app installs but can't sign in.
 *
 * Called from every named YouTube Music patch's `finalize` (see youTubeMusicPatch), which runs
 * after every patch of the run, from every source. (Not from this shared patch: Morphe Manager only stops the build when
 * a patch the user selected fails, and nobody selects a dependency.)
 *
 * That patch adds a call to its checkGmsCore(Activity) at the start of MusicActivity.onCreate.
 * Only the method is matched, not its class, which was renamed along with the patch. Its extension
 * classes alone prove nothing: Morphe Patches add them whenever any of its patches is used.
 */
context(patchContext: BytecodePatchContext)
internal fun requireGmsCoreSupport() {
    val hasGmsCoreSupport = MusicActivityOnCreateFingerprint.method.instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.name == "checkGmsCore" &&
            reference.parameterTypes.map { it.toString() } == listOf("Landroid/app/Activity;")
    }
    if (!hasGmsCoreSupport) {
        throw PatchException(
            "YouTube Music can't sign in without the MicroG support patch from Morphe Patches " +
                "(called GmsCore support in older versions). In Morphe Manager, turn on Expert mode " +
                "and patch YouTube Music with both Morphe Patches (with MicroG support) and " +
                "southstar21 Patches. YouTube Music 9.40.51 is the stable version and needs Morphe " +
                "Patches 2.9 or newer; with Morphe Patches 2.8 use 9.35.54. 9.51.51 is experimental.",
        )
    }
}
