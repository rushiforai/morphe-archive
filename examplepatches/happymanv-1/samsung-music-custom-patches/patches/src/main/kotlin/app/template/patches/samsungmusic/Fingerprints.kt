package app.template.patches.samsungmusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * Fingerprints derived from the exact Samsung Music 16.2.46.0 DEX files.
 *
 * The app uses short/obfuscated method names. Keep these matches version-gated
 * and do not assume that they remain valid for another Samsung Music release.
 */
object FullPlayerCreateUiFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/player/fullplayer/k;",
    name = "d",
    returnType = "V",
    parameters = listOf(
        "Landroid/view/ViewGroup;",
        "Lcom/samsung/context/sdk/samsunganalytics/internal/c;"
    ),
    strings = listOf(
        "onViewCreated",
        " ms\tcreateUi[Full] |\t",
        "key_view_type"
    )
)

/**
 * Samsung creates Lyrics V3 and installs the album-art G9(action=21) callback in this
 * static factory. The callback must be replaced only after the factory has assigned it.
 */
object FullPlayerLyricsControllerFactoryFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/player/fullplayer/k;",
    name = "u",
    returnType = "Lcom/samsung/android/app/music/lyrics/v3/e;",
    parameters = listOf("Lcom/samsung/android/app/music/player/fullplayer/k;")
)

/** Full Player scene-detach boundary used to clean up extension-owned UI. */
object FullPlayerDetachFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/player/fullplayer/k;",
    name = "j",
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;"),
    strings = listOf(
        "detachScene",
        "deactivateFullPlayer"
    )
)

/** Final disposal of the Full Player controller; clears all extension session state. */
object FullPlayerReleaseFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/player/fullplayer/k;",
    name = "release",
    returnType = "V",
    parameters = emptyList()
)

/** Full Player metadata callback. Clears the previous track's lyric model. */
object FullPlayerMetadataChangedFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/player/fullplayer/k;",
    name = "m",
    returnType = "V",
    parameters = listOf("Lcom/samsung/android/app/musiclibrary/core/service/v3/aidl/model/d;"),
    strings = listOf(
        "onMetaChanged :",
        "lyricsController"
    )
)

/** Full Player playback-state callback, observed without changing Samsung's state handling. */
object FullPlayerPlaybackStateChangedFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/player/fullplayer/k;",
    name = "f",
    returnType = "V",
    parameters = listOf("Lcom/samsung/android/app/musiclibrary/core/service/v3/aidl/model/f;"),
    strings = listOf("lyricsController")
)

/** Mini Player scene setup. Included for the later Liquid Glass mini-player patch. */
object MiniPlayerCreateUiFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/player/miniplayer/e;",
    name = "d",
    returnType = "V",
    parameters = listOf(
        "Landroid/view/ViewGroup;",
        "Lcom/samsung/context/sdk/samsunganalytics/internal/c;"
    ),
    strings = listOf(
        " ms\tcreateUi[Mini] |\t",
        "MiniPlayer",
        "attachScene"
    )
)

/** Mini Player scene teardown. Exact j(ViewGroup) boundary for this target APK. */
object MiniPlayerDetachFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/player/miniplayer/e;",
    name = "j",
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;")
)

/** Receives Samsung Music's loaded lyric data and configures its synced-lyrics view. */
object SyncedLyricsLoadedFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/lyrics/v3/e;",
    name = "c",
    returnType = "V",
    parameters = listOf(
        "J",
        "Lcom/samsung/android/app/musiclibrary/core/meta/lyric/data/c;",
        "Ljava/lang/Object;"
    ),
    strings = listOf(
        "onLyricLoadFinished - ",
        "handleLyrics - "
    )
)

/**
 * Calculates the active synced lyric line from the live player position.
 * The MOVE_RESULT immediately after data.h.u0(long) holds the active line index.
 */
object SyncedLyricPositionFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/lyrics/v3/g;",
    name = "c",
    returnType = "J",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/samsung/android/app/musiclibrary/core/meta/lyric/data/h;",
            name = "u0"
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately())
    )
)


/** Samsung Music's native Preferences screen lifecycle. */
object MusicSettingsOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/settings/B;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    strings = listOf("preferenceKey")
)


/** Mini Player album-art loader; invoked whenever a new track's artwork is requested. */
object MiniPlayerAlbumUpdatedFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/player/miniplayer/h;",
    name = "e",
    returnType = "V",
    parameters = listOf("Lcom/samsung/android/app/musiclibrary/core/service/v3/aidl/model/d;"),
    strings = listOf(
        "com.samsung.android.app.music.metadata.ALBUM_ID",
        "com.samsung.android.app.music.metadata.CP_ATTRS"
    )
)


/** Samsung Music's actual Settings preference click dispatcher. */
object MusicSettingsPreferenceClickFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/settings/B;",
    name = "s0",
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;")
)


/** Samsung Music's native Lyrics V3 visibility callback; observer-only hook. */
object NativeLyricsVisibilityFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/lyrics/v3/e;",
    name = "e",
    returnType = "V",
    parameters = listOf("Lcom/samsung/android/app/music/lyrics/v3/e;", "Z"),
    strings = listOf("updateLyricsViewVisibility - ")
)


/** Samsung Music's My Music tab setup, including the native ViewPager and ScrollableTabLayout. */
object MyMusicTabViewSetupFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/main/E;",
    name = "x0",
    returnType = "V",
    parameters = listOf(
        "Landroid/view/View;",
        "Landroid/os/Bundle;",
        "Z"
    ),
    strings = listOf(
        "viewPager",
        "tabLayout",
        "ViewPager.Adapter should implement ScrollableTabAdapter"
    )
)

/**
 * Samsung Music 16.2.46.0 Sound quality and effects launch path.
 * The first Log.i call is followed by the cached SoundAlive availability IF_EQZ.
 */
object SoundAliveLaunchFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/util/d;",
    name = "o",
    returnType = "V",
    parameters = listOf("Landroidx/fragment/app/L;", "I", "Z"),
    strings = listOf(
        "android.media.action.DISPLAY_AUDIO_EFFECT_CONTROL_PANEL",
        "launch() but no action."
    )
)

/** Samsung Music 16.2.46.0 media-browser caller/signature validation method. */
object MediaBrowserCallerFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/musiclibrary/core/service/browser/b;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("This request is not valid name")
)

/** My Music fragment resume: reapply its optional custom Activity ActionBar title. */
object MyMusicFragmentResumeFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/main/E;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList()
)

/** My Music fragment pause: restore the original host Activity title. */
object MyMusicFragmentPauseFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/music/main/E;",
    name = "onPause",
    returnType = "V",
    parameters = emptyList()
)

/**
 * The common Samsung Music fragment visibility callbacks. The runtime extension
 * filters these callbacks to the exact My Music fragment class before acting.
 */
object MusicFragmentMenuVisibilityFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/musiclibrary/ui/k;",
    name = "setMenuVisibility",
    returnType = "V",
    parameters = listOf("Z")
)

object MusicFragmentUserVisibleHintFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/app/musiclibrary/ui/k;",
    name = "setUserVisibleHint",
    returnType = "V",
    parameters = listOf("Z")
)

