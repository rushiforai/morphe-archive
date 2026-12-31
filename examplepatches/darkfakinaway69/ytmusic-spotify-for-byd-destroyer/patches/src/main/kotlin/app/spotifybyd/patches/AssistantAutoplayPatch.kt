package app.spotifybyd.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Assistant autoplay, for Spotify and YouTube Music.
// - Spotify: its player accepts the BYD Destroyer Assistant as the Google app (Google Assistant), so the assistant
//   plays songs in the background with no Spotify screen (SpotifyPlayerAccess.kt; the extension's SpotifyAutoplay).
// - YouTube Music: see youTubeMusicAutoplay (YouTubeMusic.kt; the extension's AssistantAutoplay).

// The BYD Destroyer Assistant looks this class up in Spotify to know it has the patch: keep its name.
private const val EXTENSION_CLASS = "Lapp/mapsvoice/extension/assistant/SpotifyAutoplay;"

@Suppress("unused")
val assistantAutoplayPatch = patch(
    name = "Assistant autoplay",
    description = "Lets the BYD Destroyer Assistant play songs in the background, like Google Assistant (no Spotify " +
        "or YouTube Music screen). In YouTube Music it also plays the top result for its (or, optionally, any " +
        "app's) play-from-search requests instead of only showing the search results.",
) {
    compatibleWith(COMPATIBILITY_SPOTIFY, COMPATIBILITY_YOUTUBE_MUSIC)
    extendWith(EXTENSION)
    everyRequestOption()

    execute {
        if (!isSpotify) {
            youTubeMusicAutoplay(everyRequestOption.value == true)
            return@execute
        }
        allowSpotifyCaller(OnGetRootFingerprint.method, EXTENSION_CLASS, "Assistant autoplay")
        renameSpotifyCommandCaller("Assistant autoplay")
        playDjBySearch()
        spotifySees("com.gil.byd.destroyer.assistant")
    }
}

/** Spotify 8.9's "play this item" (media id, extras), which takes the caller from the id for the Google app. */
internal object PlayItemFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
    filters = listOf(
        string("---"),
        string("com.google.android.googlequicksearchbox"),
    ),
)

private const val PLAY_FROM_MEDIA_ID = 1024L // PlaybackState.ACTION_PLAY_FROM_MEDIA_ID
private const val PLAY_FROM_SEARCH = 2048L // PlaybackState.ACTION_PLAY_FROM_SEARCH

/**
 * Spotify 8.9's play from search takes the first song it finds, so "DJ" plays a song with DJ in its name. A request
 * for Spotify's DJ goes to "play this item" instead, with the DJ's playlist, which is how Spotify 8.9 starts it too.
 * Spotify 9.2 has no such method: its own search finds the DJ.
 */
private fun playDjBySearch() {
    val playItem = PlayItemFingerprint.methodOrNull ?: return
    fun MutableMethod.asks(action: Long) = instructions.any { (it as? WideLiteralInstruction)?.wideLiteral == action }
    val search = mutableClassDefBy(playItem.definingClass).methods.singleOrNull {
        it.name != playItem.name && it.returnType == "V" && it.parameterTypes == playItem.parameterTypes &&
            it.asks(PLAY_FROM_SEARCH)
    }
    if (search == null || !playItem.asks(PLAY_FROM_MEDIA_ID)) {
        throw PatchException("Assistant autoplay: no play from search next to Spotify's $playItem")
    }
    // Right after it reads the calling app's name; the two registers after that name are still free there.
    val code = search.instructions.toList()
    val call = code.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_STATIC &&
            ((ins as ReferenceInstruction).reference as? MethodReference)?.returnType == "Ljava/lang/String;"
    }
    val caller = (code.getOrNull(call + 1) as? OneRegisterInstruction)?.registerA
    if (call < 0 || caller != 0 || search.implementation!!.registerCount < 6) {
        throw PatchException("Assistant autoplay: unexpected Spotify play from search $search")
    }
    search.addInstructions(
        call + 2,
        """
            invoke-static { v0, p1 }, $EXTENSION_CLASS->djItem(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            if-eqz v1, :search
            new-instance v2, Landroid/os/Bundle;
            invoke-direct { v2 }, Landroid/os/Bundle;-><init>()V
            invoke-virtual { p0, v1, v2 }, $playItem
            return-void
        """,
        ExternalLabel("search", search.getInstruction(call + 2)),
    )
}
