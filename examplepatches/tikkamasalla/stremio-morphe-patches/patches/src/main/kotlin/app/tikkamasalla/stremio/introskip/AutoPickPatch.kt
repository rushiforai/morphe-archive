package app.tikkamasalla.stremio.introskip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.tikkamasalla.stremio.inactive
import app.tikkamasalla.stremio.tryHook
import com.android.tools.smali.dexlib2.Opcode

private const val AUTOPICK = "Lapp/tikkamasalla/stremio/introskip/StreamAutoPick;"
private const val AUTO_SETTINGS = "Lapp/tikkamasalla/stremio/introskip/IntroSkipSettings;"

private object StreamsObserverFingerprint : Fingerprint(
    definingClass = "Lcom/stremio/tv/views/metadetails/streams/StreamsListFragment\$onCreate\$3;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
)

private object EpisodeSelectedFingerprint : Fingerprint(
    definingClass = "Lcom/stremio/tv/views/metadetails/videos/VideosListFragment;",
    name = "onCreate\$lambda\$0",
    parameters = listOf(
        "Lcom/stremio/tv/views/metadetails/videos/VideosListFragment;",
        "Landroidx/leanback/widget/Presenter\$ViewHolder;",
        "Ljava/lang/Object;",
        "Landroidx/leanback/widget/RowPresenter\$ViewHolder;",
        "Ljava/lang/Object;",
    ),
)

private object AutoPrefsFingerprint : Fingerprint(
    definingClass = "Lcom/stremio/tv/views/settings/PreferencesFragment;",
    name = "onCreatePreferences",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
)

/** Skips the stream list and plays the top ranked stream. Default ON. */
val autoPickPatch = bytecodePatch(
    name = "Auto-pick best stream",
    description = "Skips the stream list and plays the top ranked stream. Enable Always show stream list to see every stream.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Leanback stream list (1.6.12 and 1.10.x): hook its observer. Where that class is gone (Compose
        // list: TV 1.12.x, phone 2.x) the core model path below is used instead; never both.
        val legacyList = tryHook("stream list screen of 1.6.12 / 1.10.x") {
            StreamsObserverFingerprint.method.addInstructions(
                0,
                "invoke-static {p0}, $AUTOPICK->onStreams(Ljava/lang/Object;)V",
            )
        }
        if (legacyList == null) {
            tryHook("core stream model") {
                // Streams page opened/closed, player started/ended: Core.dispatch(Action, Field).
                CoreDispatchFingerprint.method.addInstructions(
                    0,
                    "invoke-static {p1, p2}, $AUTOPICK->onCoreDispatch(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
                // The streams of every addon: the decoded MetaDetails model.
                hookReturnObject(
                    MetaDetailsModelFingerprint.method,
                    "$AUTOPICK->onMetaDetails(Ljava/lang/Object;)V",
                    replace = false,
                )
            } ?: inactive("Auto-pick best stream")
            // Activity for the launch and the Back/key watcher (TV and phone class; one exists per build).
            val activities = listOf(MainActivityOnCreateFingerprint, PhoneMainActivityOnCreateFingerprint).mapNotNull { fingerprint ->
                tryHook("main activity") {
                    fingerprint.method.addInstructions(
                        0,
                        "invoke-static {p0}, $AUTOPICK->onMainActivity(Ljava/lang/Object;)V",
                    )
                }
            }
            if (activities.isEmpty()) inactive("Auto-pick best stream")
        }
        val longPress = tryHook("episode list of 1.6.12 / 1.10.x") {
            // Long-press on an episode tile opens its stream list.
            EpisodeSelectedFingerprint.method.addInstructions(
                0,
                "invoke-static {p1, p2}, $AUTOPICK->onEpisodeSelected(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
        // Without that list (1.12.0+, phone) a held OK is seen by the key watcher of the activity hook (StreamAutoPick.portKey).
        // If that hook is missing too, auto-pick is off (reported above) and a plain OK already opens the stream list.
        if (longPress == null && legacyList != null) inactive("Hold OK on an episode for its stream list")
        tryHook("rows in the 1.6.12 settings screens") {
            hookReturnVoidWithThis(AutoPrefsFingerprint.method, "$AUTO_SETTINGS->add(Landroidx/preference/PreferenceFragmentCompat;)V")
        }
    }
}
