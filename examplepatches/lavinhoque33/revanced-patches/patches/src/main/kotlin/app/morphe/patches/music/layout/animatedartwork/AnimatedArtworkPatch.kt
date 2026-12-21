/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5082
 * https://github.com/MorpheApp/morphe-patches/pull/5858
 * https://github.com/MorpheApp/morphe-patches/pull/6001
 * https://github.com/MorpheApp/morphe-patches/pull/6024
 * https://github.com/MorpheApp/morphe-patches/pull/6651
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.music.layout.animatedartwork

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.registersUsed
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils
import app.morphe.patches.music.utils.settings.addCustomPreference
import app.morphe.patches.music.utils.settings.addListPreference
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.music.video.information.videoInformationPatch
import app.morphe.patches.shared.misc.media.MediaSessionSetMetadataFingerprint
import app.morphe.patches.shared.misc.media.MediaSessionSetPlaybackStateFingerprint
import app.morphe.patches.shared.misc.media.hookMediaSessionArgument
import app.morphe.util.Utils.printInfo
import app.morphe.util.Utils.printWarn
import app.morphe.util.adoptChild
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private const val EXTENSION = "Lapp/morphe/extension/music/patches/animatedartwork/AnimatedArtworkPatch;"
private const val SPOTIFY = "morphe_music_spotify_canvas"
private const val SPOTIFY_TOKEN = "morphe_music_animated_artwork_spotify_token"
private const val APPLE = "morphe_music_apple_music_artwork"
private const val YANDEX = "morphe_music_yandex_music_video_shot"
private const val PREFERRED = "morphe_music_animated_artwork_priority"
private const val FULLSCREEN = "morphe_music_fullscreen_animated_player"
private const val EXCLUDE_APPLE = "morphe_music_fullscreen_exclude_apple_artwork"
private const val STATUS_BAR = "morphe_music_fullscreen_hide_status_bar"
private const val BRIGHTNESS = "morphe_music_artwork_background_brightness"
private const val GLASS = "morphe_music_glass_action_buttons"
private const val CORNERS = "morphe_music_sharp_album_art_corners"
private const val ABOUT = "morphe_music_animated_artwork_about"
private const val SCREEN = "morphe_music_animated_artwork_screen"

@Suppress("unused")
val animatedArtworkPatch = bytecodePatch(
    "Animated artwork",
    "Shows Spotify Canvas, Apple Music artwork or Yandex Music video shots in the player, " +
        "with an optional full-screen mode. " +
        "Supports YouTube Music 6.20.51 through 9.50.51 where the player hooks are available.",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    dependsOn(sharedExtensionPatch, settingsPatch, videoInformationPatch)

    var playerCorners: MutableMethod? = null
    var swipeCorners: MutableMethod? = null

    execute {
        val thumbnailMatch = PlayerThumbnailFingerprint.matchOrNull()
        val thumbnailHook = thumbnailMatch != null
        if (thumbnailMatch != null) {
            val index = thumbnailMatch.instructionMatches.last().index
            val register = thumbnailMatch.method.getInstruction<TwoRegisterInstruction>(index).registerA
            thumbnailMatch.method.addInstruction(
                index + 1,
                "invoke-static/range { v$register .. v$register }, " +
                    "$EXTENSION->setPlayerThumbnail(Landroid/widget/ImageView;)V"
            )
        } else {
            printWarn("Animated artwork: player thumbnail hook unavailable; artwork and glass buttons are not patched.")
        }

        val metadata = thumbnailHook && MediaSessionSetMetadataFingerprint.hookIfPresent(
            "metadata", "onSetMetadata(Landroid/media/MediaMetadata;)V"
        )
        val playback = metadata && MediaSessionSetPlaybackStateFingerprint.hookIfPresent(
            "playback state", "onSetPlaybackState(Landroid/media/session/PlaybackState;)V"
        )
        val interaction = playback && hookUserInteraction()
        playerCorners = WatchWhileLayoutConstructorFingerprint.matchCorners("player card")
        swipeCorners = SwipeableThumbnailAdapterConstructorFingerprint.matchCorners("swipe artwork")
        addArtworkPreferences(thumbnailHook, metadata, playback, playerCorners != null || swipeCorners != null)

        printInfo(
            "Animated artwork hooks: thumbnail=$thumbnailHook, metadata=$metadata, playback=$playback, " +
                "activity interaction=$interaction, player corners=${playerCorners != null}, " +
                "swipe corners=${swipeCorners != null}."
        )
    }

    finalize {
        // Jam fingerprints the native TypedArray call for bottom-sheet peek height in the same constructor.
        // Keep the original calls until every patch has had a chance to locate its stock instruction.
        playerCorners?.hookGetDimensionPixelSize(TYPED_ARRAY_CLASS)
        swipeCorners?.hookGetDimensionPixelSize(RESOURCES_CLASS)
    }
}

context(_: BytecodePatchContext)
private fun Fingerprint.hookIfPresent(label: String, method: String): Boolean {
    clearMatch()
    if (matchOrNull() == null) {
        printWarn("Animated artwork: media $label hook unavailable.")
        return false
    }
    hookMediaSessionArgument("$EXTENSION->$method")
    return true
}

context(context: BytecodePatchContext)
private fun hookUserInteraction(): Boolean {
    val activity = context.mutableClassDefBy("Lcom/google/android/apps/youtube/music/activities/MusicActivity;")
    val existing = activity.methods.firstOrNull {
        it.name == "onUserInteraction" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
    val hook = "invoke-static {}, $EXTENSION->onUserInteraction()V"
    if (existing != null) {
        if (existing.implementation == null) {
            printWarn("Animated artwork: activity interaction hook unavailable.")
            return false
        }
        existing.addInstruction(0, hook)
    } else {
        activity.methods.add(
            ImmutableMethod(
                activity.type, "onUserInteraction", emptyList(), "V", AccessFlags.PUBLIC.value,
                null, null, MutableMethodImplementation(1)
            ).toMutable().apply {
                addInstructions(0, """
                    invoke-super { p0 }, ${activity.superclass}->onUserInteraction()V
                    $hook
                    return-void
                """)
            }
        )
    }
    return true
}

context(_: BytecodePatchContext)
private fun Fingerprint.matchCorners(label: String): MutableMethod? {
    return matchOrNull()?.method ?: run {
        printWarn("Animated artwork: sharp corners hook for $label unavailable.")
        null
    }
}

private fun MutableMethod.hookGetDimensionPixelSize(owner: String) {
    findInstructionIndicesReversed(methodCall(definingClass = owner, name = "getDimensionPixelSize")).forEach { index ->
        val instruction = getInstruction(index)
        val parameters = instruction.getReference<MethodReference>()!!.parameterTypes.joinToString("")
        val registers = instruction.registersUsed
        val call = if (instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
            "invoke-static/range { v${registers.first()} .. v${registers.last()} }"
        } else {
            "invoke-static { ${registers.joinToString { "v$it" }} }"
        }
        replaceInstruction(index, "$call, $EXTENSION->getDimensionPixelSize($owner$parameters)I")
    }
}

private fun addArtworkPreferences(thumbnail: Boolean, metadata: Boolean, playback: Boolean, corners: Boolean) {
    if (!thumbnail && !corners) return

    val player = CategoryType.PLAYER
    if (metadata) {
        addSwitchPreference(player, SPOTIFY, "false")
        addCustomPreference(
            player, SPOTIFY_TOKEN, "app.morphe.extension.music.settings.preference.SpotifyTokenPreference",
            dependencyKey = SPOTIFY
        )
        addSwitchPreference(player, APPLE, "false")
        addSwitchPreference(player, YANDEX, "false")
        addListPreference(player, PREFERRED, setSummary = false)
        addCustomPreference(
            player, BRIGHTNESS, "app.morphe.extension.shared.settings.preference.SeekBarPreference", setSummary = false
        )
    }
    if (playback) {
        addSwitchPreference(player, FULLSCREEN, "false")
        addSwitchPreference(player, EXCLUDE_APPLE, "false", FULLSCREEN)
        addSwitchPreference(player, STATUS_BAR, "false", FULLSCREEN)
    }
    if (thumbnail) addSwitchPreference(player, GLASS, "false")
    if (corners) addSwitchPreference(player, CORNERS, "false")

    ResourceUtils.editPreferenceCategory(player.value) {
        val preferences = List(childNodes.length) { childNodes.item(it) }.filterIsInstance<Element>()
            .associateBy { it.getAttribute("android:key") }
        adoptChild("PreferenceScreen") {
            setAttribute("android:key", SCREEN)
            setAttribute("android:title", "@string/${SCREEN}_title")
            setAttribute("android:summary", "@string/${SCREEN}_summary")
            appendArtworkCategory(preferences, "sources", SPOTIFY, SPOTIFY_TOKEN, APPLE, YANDEX, PREFERRED)
            appendArtworkCategory(preferences, "fullscreen", FULLSCREEN, EXCLUDE_APPLE, STATUS_BAR)
            listOf(BRIGHTNESS, GLASS, CORNERS).forEach { preferences[it]?.let(::appendChild) }
            adoptChild("Preference") {
                setAttribute("android:key", ABOUT)
                setAttribute("android:summary", "@string/${ABOUT}_summary")
                setAttribute("android:selectable", "false")
            }
        }
    }
}

private fun Element.appendArtworkCategory(preferences: Map<String, Element>, name: String, vararg keys: String) {
    val rows = keys.mapNotNull(preferences::get)
    if (rows.isEmpty()) return
    val key = "morphe_music_animated_artwork_${name}_category"
    adoptChild("PreferenceCategory") {
        setAttribute("android:key", key)
        setAttribute("android:title", "@string/${key}_title")
        rows.forEach(::appendChild)
    }
}
