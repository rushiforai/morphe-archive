package app.template.patches.drtv.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

// The Massive Axis SDK keeps its class and member names (see COMPATIBILITY_DRTV), so the player
// anchors use those names together with the calls that make each method what it is.

internal const val BINGE_MARKER_UTILITY = "Laxis/android/sdk/common/bingemarkers/BingeMarkerUtility;"

// PlayerFragment.checkForBingMarkerButton(J)V runs on every VOD progress tick. It looks up the
// server time code (intro, recap or end credits) at the current position and shows the Skip
// button when BingeMarkerUtility.checkSkipThresholdInRange says so. That check only passes for the
// intro ("INTRO") and recap ("SUMMARY") codes: end credits get no button title and stay hidden.
internal object SkipButtonCheckFingerprint : Fingerprint(
    definingClass = "Laxis/android/sdk/app/player/PlayerFragment;",
    name = "checkForBingMarkerButton",
    returnType = "V",
    parameters = listOf("J"),
    filters = listOf(
        methodCall(definingClass = BINGE_MARKER_UTILITY, name = "getTimeCodeWrapper"),
        methodCall(definingClass = BINGE_MARKER_UTILITY, name = "checkSkipThresholdInRange"),
    ),
)

internal const val PLAYER_VIEW_MODEL = "Laxis/android/sdk/app/player/viewmodel/PlayerViewModel;"
private const val CALENDAR = "Ljava/util/Calendar;"

// PlayerViewModel.shouldAutoPlayNextEpisode()Z, read by PlayerFragment.onEndPlayback: true only
// with a next item, a countdown above 0 and (now - lastInteraction) <= chainPlayTimeout +
// chainPlayCountdown. The single cmp-long + if-gtz is that inactivity comparison.
internal object ShouldAutoPlayNextEpisodeFingerprint : Fingerprint(
    definingClass = PLAYER_VIEW_MODEL,
    name = "shouldAutoPlayNextEpisode",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = CALENDAR, name = "getTimeInMillis"),
        opcode(Opcode.CMP_LONG),
        opcode(Opcode.IF_GTZ),
    ),
)

// PlayerViewModel.chainplayTimedOut()Z (private): (now - lastInteraction) > chainPlayTimeout. Its
// only caller, shouldShowChainplayCountdown, hides the countdown that starts the next episode.
internal object ChainplayTimedOutFingerprint : Fingerprint(
    definingClass = PLAYER_VIEW_MODEL,
    name = "chainplayTimedOut",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = CALENDAR, name = "getTimeInMillis"),
    ),
)

// The PlayerViewModel constructor stores TimeUnit.SECONDS.toMillis(AppConfigPlayback
// .getChainPlayCountdown()) in chainPlayCountdown, the one value every chainplay check reads.
internal object PlayerViewModelInitFingerprint : Fingerprint(
    definingClass = PLAYER_VIEW_MODEL,
    name = "<init>",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Laxis/android/sdk/service/model/AppConfigPlayback;", name = "getChainPlayCountdown"),
    ),
)

// PlayerActivity.onResume() requests SCREEN_ORIENTATION_SENSOR_LANDSCAPE (6) on API 27 and later,
// on top of the same value in the manifest.
internal object PlayerActivityResumeFingerprint : Fingerprint(
    definingClass = "Laxis/android/sdk/app/player/PlayerActivity;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "setRequestedOrientation"),
    ),
)
