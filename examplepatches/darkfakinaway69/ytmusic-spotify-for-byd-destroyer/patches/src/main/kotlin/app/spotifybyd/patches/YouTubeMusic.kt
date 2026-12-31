package app.spotifybyd.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// YouTube Music's side of "Assistant autoplay" and "Live card: Now playing support" (from
// google-maps-automotive-for-byd-destroyer, where they were until 1.2.8). Each of the two patches is for Spotify and
// YouTube Music: it does the Spotify part when Spotify's player is found (OnGetRootFingerprint), else these.

// The same app as Morphe's own YouTube Music patches, so Morphe Manager offers both sources for it.
internal val COMPATIBILITY_YOUTUBE_MUSIC = Compatibility(
    name = "YouTube Music",
    packageName = "com.google.android.apps.youtube.music",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF0000,
    signatures = setOf(
        "6a2f65ec694a6a632acdcb5080912a565f903d4b8d83f0eb8e44fbdf2660d8e1",
        "a2a1ad7ba7f41dfca4514e2afeb90691719af6d0fdbed4b09bbf0ed897701ceb",
    ),
    targets = listOf(AppTarget(version = "9.35.54", minSdk = 26)),
)

// The BYD Destroyer Assistant looks this class up in YouTube Music to know it has the patch: keep its name.
private const val AUTOPLAY_CLASS = "Lapp/mapsvoice/extension/AssistantAutoplay;"
private const val YOUTUBE_MUSIC_SUPPORT_CLASS = "Lapp/spotifybyd/extension/livecard/YouTubeMusicSupport;"
private const val PLAY_FROM_SEARCH = "android.media.action.MEDIA_PLAY_FROM_SEARCH"
private const val STRING = "Ljava/lang/String;"

/** MusicActivity's intent handler: a method taking the Intent, with the play-from-search branch. */
internal object MusicIntentFingerprint : Fingerprint(
    returnType = "Lcom/google/common/util/concurrent/ListenableFuture;",
    parameters = listOf("Landroid/content/Intent;"),
    filters = listOf(
        string("com.google.android.youtube.music.action.shortcut"),
        string(PLAY_FROM_SEARCH),
        string("android.intent.extra.artist", location = MatchAfterWithin(8)),
    ),
)

/**
 * AllowlistManager.isAllowlistedForMediaBrowser(caller, client, uid): decides which apps may connect to YouTube
 * Music's player (MusicBrowserService), like Android Auto and Google Assistant do. Not allowed = connection refused.
 */
internal object MediaBrowserAllowlistFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("isAllowlistedForMediaBrowser"),
    ),
)

internal val everyRequestOption = booleanOption(
    key = "everyRequest",
    default = false,
    title = "Every request",
    description = "YouTube Music: play the top result for every \"play from search\" request, not only the BYD " +
        "Destroyer Assistant's (which asks for it with its AUTOPLAY extra).",
)

/** Whether the app being patched is Spotify (its player is found), else YouTube Music. */
internal val isSpotify: Boolean
    get() = OnGetRootFingerprint.methodOrNull != null

/**
 * Assistant autoplay, YouTube Music. MusicActivity only opens the search for another app's "play from search"; it
 * hands the request to its own media session instead, so the top result plays:
 * - at the start of the intent handler, AssistantAutoplay.onIntent(intent) notes whether this request asks for
 *   autoplay (the assistant's AUTOPLAY extra, or every request if chosen);
 * - where the play-from-search branch would open the search, AssistantAutoplay.playInstead(query) plays it instead;
 * - the player allowlist also accepts the BYD Destroyer Assistant, so it plays songs with no YouTube Music screen.
 */
internal fun youTubeMusicAutoplay(everyRequest: Boolean) {
    if (everyRequest) {
        mutableClassDefBy(AUTOPLAY_CLASS).methods.single { it.name == "everyRequest" }
            .addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }

    MusicIntentFingerprint.method.apply {
        // The search call in the play-from-search branch: invoke-static {query}, X(String) -> command,
        // move-result-object, invoke-virtual {this, command}, open(command) -> V.
        val branch = MusicIntentFingerprint.instructionMatches[1].index
        val all = instructions.toList()
        val search = (branch until all.size - 2).firstOrNull { i ->
            val call = all[i]
            val ref = call.getReference<MethodReference>() ?: return@firstOrNull false
            val open = all[i + 2].getReference<MethodReference>()
            call.opcode == Opcode.INVOKE_STATIC &&
                ref.parameterTypes.map { it.toString() } == listOf(STRING) &&
                ref.returnType.startsWith("L") && ref.returnType != STRING &&
                all[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                all[i + 2].opcode == Opcode.INVOKE_VIRTUAL && open != null &&
                open.definingClass == definingClass && open.returnType == "V" &&
                open.parameterTypes.map { it.toString() } == listOf(ref.returnType)
        } ?: throw PatchException("Assistant autoplay: the play-from-search branch has an unknown layout.")
        val query = getInstruction<FiveRegisterInstruction>(search).registerC

        addInstructions(0, "invoke-static/range { p1 .. p1 }, $AUTOPLAY_CLASS->onIntent(Landroid/content/Intent;)V")
        val at = search + 1   // shifted by the instruction added above
        addInstructionsAtControlFlowLabel(
            at,
            """
                invoke-static/range { v$query .. v$query }, $AUTOPLAY_CLASS->playInstead($STRING)Z
                move-result t0
                if-nez t0, :played
            """,
            ExternalLabel("played", getInstruction(at + 3)),
        )
    }

    allowYouTubeMusicCaller(AUTOPLAY_CLASS)
}

/**
 * Live card: Now playing support, YouTube Music: its player allowlist also accepts Maps (YouTubeMusicSupport). Optional
 * since Maps' 1.5.3-dev.4, which sees the player without it.
 */
internal fun youTubeMusicAllowsMaps() = allowYouTubeMusicCaller(YOUTUBE_MUSIC_SUPPORT_CLASS)

/** YouTube Music's player allowlist also accepts the apps [extensionClass].allowCaller(caller) lets in. p1 = the caller. */
internal fun allowYouTubeMusicCaller(extensionClass: String) {
    MediaBrowserAllowlistFingerprint.method.apply {
        addInstructionsAtControlFlowLabel(
            0,
            """
                invoke-static/range { p1 .. p1 }, $extensionClass->allowCaller(Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :check
                return t0
            """,
            ExternalLabel("check", getInstruction(0)),
        )
    }
}
