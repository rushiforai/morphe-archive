package app.mapsvoice.patches.music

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
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// When another app asks YouTube Music to "play from search" (android.media.action.MEDIA_PLAY_FROM_SEARCH),
// MusicActivity only opens the search results; it plays the song itself only for Google's own apps, which use its
// media session instead. This patch makes MusicActivity hand the request to its own media session (YouTube Music is
// always allowed there), so the top result starts playing:
// - At the start of the method that handles MusicActivity's intent, AssistantAutoplay.onIntent(intent) notes whether
//   this request asks for autoplay (the BYD Destroyer Assistant's AUTOPLAY extra, or every request if chosen).
// - Where the play-from-search branch is about to open the search for the query, AssistantAutoplay.playInstead(query)
//   plays it instead and skips the search page. If the player can't be reached, the extension opens the search.
// - If the request also has the assistant's BACKGROUND extra, YouTube Music moves its screen to the back once the
//   song plays, so the music keeps going behind whatever was open before.
// - YouTube Music's player allowlist (AllowlistManager.isAllowlistedForMediaBrowser) also accepts BYD Destroyer
//   Assistant, so it can play songs in the background with no YouTube Music screen at all, like Google Assistant.
// Spotify: its player accepts the BYD Destroyer Assistant as the Google app (Google Assistant), so the assistant plays
// songs in the background the same way (SpotifyPlayerAccess.kt; the extension's assistant/SpotifyAutoplay).

private const val EXTENSION_CLASS = "Lapp/mapsvoice/extension/AssistantAutoplay;"
private const val SPOTIFY_EXTENSION_CLASS = "Lapp/mapsvoice/extension/assistant/SpotifyAutoplay;"
private const val PLAY_FROM_SEARCH = "android.media.action.MEDIA_PLAY_FROM_SEARCH"
private const val STRING = "Ljava/lang/String;"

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

private val everyRequestOption = booleanOption(
    key = "everyRequest",
    default = false,
    title = "Every request",
    description = "YouTube Music: play the top result for every \"play from search\" request, not only the BYD " +
        "Destroyer Assistant's (which asks for it with its AUTOPLAY extra).",
)

@Suppress("unused")
val assistantAutoplayPatch = patch(
    name = "Assistant autoplay",
    description = "Lets the BYD Destroyer Assistant play songs in the background, like Google Assistant (no YouTube " +
        "Music or Spotify screen). In YouTube Music it also plays the top result for its (or, optionally, any " +
        "app's) play-from-search requests instead of only showing the search results.",
) {
    // Spotify: BYD Multi Patcher's (com.spotify.musia, 8.9.76 and 9.1.82) only, for now.
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC, COMPATIBILITY_SPOTIFY_BYD)
    extendWith("extensions/extension.mpe")
    everyRequestOption()

    execute {
        // Spotify: the assistant connects to its player as Google Assistant.
        spotifyOnGetRoot?.let { root ->
            allowSpotifyCaller(root, SPOTIFY_EXTENSION_CLASS, "Assistant autoplay")
            // Not in 8.9.76, whose manifest Morphe can't rebuild (see spotifyResourcesMismatch); binding to Spotify's
            // player makes the assistant visible to it anyway.
            if (!spotifyResourcesMismatch()) spotifySees("com.overlay.byd.destroyer.assistant")
            return@execute
        }

        if (everyRequestOption.value == true) {
            mutableClassDefBy(EXTENSION_CLASS).methods.single { it.name == "everyRequest" }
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

            addInstructions(0, "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onIntent(Landroid/content/Intent;)V")
            val at = search + 1   // shifted by the instruction added above
            addInstructionsAtControlFlowLabel(
                at,
                """
                    invoke-static/range { v$query .. v$query }, $EXTENSION_CLASS->playInstead($STRING)Z
                    move-result t0
                    if-nez t0, :played
                """,
                ExternalLabel("played", getInstruction(at + 3)),
            )
        }

        // Let BYD Destroyer Assistant connect to YouTube Music's player, like Google Assistant: it then plays songs
        // in the background (play from URI / search) without opening YouTube Music. p1 = the calling app.
        MediaBrowserAllowlistFingerprint.method.apply {
            addInstructionsAtControlFlowLabel(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->allowCaller(Ljava/lang/Object;)Z
                    move-result t0
                    if-eqz t0, :check
                    return t0
                """,
                ExternalLabel("check", getInstruction(0)),
            )
        }
    }
}
