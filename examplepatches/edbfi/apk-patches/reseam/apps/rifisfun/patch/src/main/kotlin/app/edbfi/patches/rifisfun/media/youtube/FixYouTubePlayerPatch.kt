// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.media.youtube

import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.dex.Opcode
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

private const val RIF_PACKAGE = "com.andrewshu.android.reddit"
private const val OLD_ORIGIN = "https://www.youtube.com"

/** The IFrame player's WebView, from android-youtube-player. R8 kept its name: the app's layouts name it. */
private const val PLAYER_WEBVIEW = "com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.WebViewYouTubePlayer"

// R8 renamed the library's IFramePlayerOptions and its Builder, so these match on the player vars and signatures.
private val playerOptionsConstructor = method("YouTube iframe options constructor") {
    name("<init>")
    params()
    returns(Type.Void)
    strings("origin", OLD_ORIGIN, "enablejsapi", "iv_load_policy")
}

/** The options' origin getter, which reads `origin` back; the options class holds the builder. */
private val originGetter = method("YouTube iframe options origin getter") {
    inClass(klass(playerOptionsConstructor.owner.substringBefore('$') + ";"))
    params()
    returns(Type.String)
    strings("origin")
}

private val loadPlayer = method("load the YouTube player page") {
    inClass(klass(PLAYER_WEBVIEW))
    calls(originGetter)
    calls { owner("android.webkit.WebView"); name("loadDataWithBaseURL") }
}

val fixYouTubePlayer = patch(RifPatchStrings.fixYoutubePlayer) {
    description(RifPatchStrings.fixYoutubePlayerDescription)
    compatibleWith(rifIsFun)

    execute {
        // The one origin is the player's `origin` var and the base URL, and so the Referer, of its page: the
        // WebView loads the page with the base URL the origin getter returns.
        val origin = loadPlayer.points("read the player's origin") {
            calls(originGetter)
            then { opcode(Opcode.MOVE_RESULT_OBJECT) }
        }.single()
        val load = loadPlayer.points("load the player page") {
            invokeVirtual { owner("android.webkit.WebView"); name("loadDataWithBaseURL") }
        }.single()
        // Argument 0 is the WebView itself; the base URL follows it.
        check(load.writer(1, "player page base URL").index == origin.index) {
            "The YouTube player page's base URL is not the options' origin"
        }
        playerOptionsConstructor.points("default YouTube origin") { string(OLD_ORIGIN) }.single()
            .captureAs("origin", Type.String)
            .after { capture("origin").assign(string("https://$RIF_PACKAGE")) }
    }
}
