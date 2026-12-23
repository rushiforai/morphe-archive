package io.github.jordanwoodson.patches.twitch.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import io.github.jordanwoodson.patches.twitch.layout.LANDING_ACTIVITY

// Twitch's read of its saved autoplay choice. Since 32.3.0 the "" it falls back to is no longer in the reader: the
// preferences' getString(key, default = "") is called through its default-argument bridge, a static method taking
// (preferences, key, default, flags, marker), right after the key is loaded.
private val autoplayChoiceRead = listOf(
    string("autoplay_enabled"),
    methodCall(parameters = listOf("L", "Ljava/lang/String;", "Ljava/lang/String;", "I", "Ljava/lang/Object;"),
        returnType = "Ljava/lang/String;", opcode = Opcode.INVOKE_STATIC, location = MatchAfterImmediately()),
)

internal object AutoplayPreferenceFingerprint : Fingerprint(
    parameters = emptyList(), returnType = "L", filters = autoplayChoiceRead,
)

// R8 shares this Function2 class with other lambdas. Only its autoplay preference case is changed.
internal object AutoplayObserverFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", filters = autoplayChoiceRead,
)

internal object QualityPreferencesFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V", strings = listOf("should_video_auto_quality_downgrade", "last_used_video_quality", "auto"),
)

// The native player's select-by-name (live, VOD and vertical video): Twitch matches the requested name
// against each IVS Quality's name. A pending request is retried through this method once qualities load.
internal object PlayerQualityByNameFingerprint : Fingerprint(
    returnType = "V", parameters = listOf("Ljava/lang/String;", "Z"), strings = listOf("auto"),
    filters = listOf(
        methodCall(definingClass = "Lcom/amazonaws/ivs/player/Player;", name = "getQualities"),
        methodCall(definingClass = "Lcom/amazonaws/ivs/player/Quality;", name = "getName"),
    ),
)

// Stable React Native library boundary. Exactly one pushNull produces an absent-key result row.
internal object MissingAsyncStorageValueFingerprint : Fingerprint(
    returnType = "V", strings = listOf("catalystLocalStorage", "key", "value"),
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/reactnativecommunity/asyncstorage/AsyncStorageModule$") &&
            method.name == "doInBackgroundGuarded"
    },
)

internal object RecommendationAutoplayFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;",
    strings = listOf("player_rec_autoplay", "player_rec_select"),
)

internal object RecommendationCountdownFingerprint : Fingerprint(
    parameters = listOf("L"), returnType = "V",
    strings = listOf("progress", "Recommended model: ", " cannot be bound"),
)

// The app setting "Continue Playing Audio in the Background", which every player reads when the app is
// left. Twitch's fallback when none is saved is "never".
internal object BackgroundAudioSettingFingerprint : Fingerprint(
    returnType = "L", parameters = emptyList(),
    strings = listOf("background_audio_setting", "never", "headphones_speaker", "always"),
)

// Twitch's picture-in-picture actions (pause or play, none behind a mature-content warning): built into a list and
// set on the activity's picture-in-picture parameters each time playback starts or stops.
internal object PipActionsFingerprint : Fingerprint(
    returnType = "V", parameters = listOf("Z", "Z"),
    strings = listOf("tv.twitch.android.media.action.pause_playback", "tv.twitch.android.media.action.resume_playback"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/PictureInPictureParams\$Builder;", name = "setActions"),
    ),
)

// The theatre being left (its activity stopped). It asks its player for background audio unless a Chromecast
// hand-off is under way, the activity is finishing, background audio was turned down for this leave, or the
// theatre is in picture-in-picture: the last flag it reads, right before the player's mode.
internal object TheatreLeftFingerprint : Fingerprint(
    returnType = "V", parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lcom/comscore/Analytics;", name = "notifyExitForeground"),
        methodCall(definingClass = "Landroid/app/Activity;", name = "isFinishing"),
        opcode(Opcode.IGET_BOOLEAN),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.IGET_BOOLEAN, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "Z", location = MatchAfterWithin(3)),
    ),
)

// The main activity told that picture-in-picture began or ended. When it ends while the activity is stopped
// (the window was closed), it notes that, and closes the theatre the next time it starts.
internal object PipClosedFingerprint : Fingerprint(
    definingClass = LANDING_ACTIVITY, name = "onPictureInPictureModeChanged",
    returnType = "V", parameters = listOf("Z", "Landroid/content/res/Configuration;"),
    filters = listOf(
        fieldAccess(definingClass = LANDING_ACTIVITY, type = "Z", opcode = Opcode.IGET_BOOLEAN),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(definingClass = LANDING_ACTIVITY, type = "Z", opcode = Opcode.IPUT_BOOLEAN,
            location = MatchAfterWithin(1)),
    ),
)

// Whether the native player's video stats panel is available: staff accounts with a debug preference.
internal object VideoDebugPanelFingerprint : Fingerprint(
    returnType = "Z", parameters = emptyList(), strings = listOf("showVideoDebugPanel"),
    filters = listOf(methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getBoolean")),
)

// The two player controls (the theatre's and the older overlay's) looking up the stats button.
internal object VideoStatsButtonFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR), returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "video_debug_info_button"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterWithin(2)),
    ),
)

// Twitch's master playlist parser: reads EXT-X-TWITCH-INFO, whose STREAM-TIME (the stream's age) it drops.
internal object MasterPlaylistFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "L", parameters = listOf("Ljava/lang/String;"),
    strings = listOf("#EXT-X-TWITCH-INFO:", "STREAM-TIME", "SERVING-ID"),
)

// The stats panel's rows: each entry of the panel's state becomes a row from its label and value.
internal object VideoStatsRowsFingerprint : Fingerprint(
    name = "invoke", returnType = "Ljava/lang/Object;", parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(name = "getLabel", parameters = emptyList(), returnType = "Ljava/lang/String;"),
        methodCall(name = "<init>", parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            location = MatchAfterWithin(2)),
    ),
)
