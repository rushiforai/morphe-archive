package semicoloncolonel.mobilestream.patches.tubi.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.shared.misc.TRANSLATE_OPTION_DESCRIPTION
import semicoloncolonel.mobilestream.patches.shared.misc.TRANSLATE_OPTION_TITLE
import semicoloncolonel.mobilestream.patches.shared.misc.enableAdBreakTranslation
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Tubi Android TV 10.48.5000 — Mask live ad breaks (EXPERIMENTAL, OPT-IN,
// default OFF).
//
// Skip ads removes on-demand ads. Live ads are stitched into the stream
// server-side, so they cannot be removed. This covers them with the "We'll be
// right back!" screen and mutes them, as Pluto TV's Mask live ad breaks does.
//
// Tubi's TV interface is a web app in TubiWebView, and live channels play two
// ways:
//
// - Third-party channels (Dateline 24/7 and most others) play in the web app's
//   own hls.js player, with Apollo or Yospace SSAI. The web app raises
//   tb_adStart / tb_adTime / tb_adComplete / tb_adPodComplete player events.
//   The patch adds a JavaScript bridge to every TubiWebView, and the extension
//   injects a script that forwards the live player's ad events to it (see
//   TubiLiveWeb).
// - Channels the web app marks as Fox content (WebVideo.isFox) go to Fox's
//   native player SDK (TubiFoxPlayerTVWrapperFragment / TubiFoxPlayerTVFragment).
//   The SDK funnels every ad event through FoxPlayer.dispatchAdEvent(FoxAdEvent):
//   AD_BREAK_STARTED, AD_STARTED, AD_PROGRESS (about once a second),
//   AD_COMPLETED, and AD_BREAK_ENDED. The Fox SDK is kept un-obfuscated, so the
//   hook is found by name.
// ─────────────────────────────────────────────────────────────────────────────

private const val LIVE_MASK = "Lsemicoloncolonel/mobilestream/extension/tubi/ads/TubiLiveMask;"
private const val LIVE_WEB = "Lsemicoloncolonel/mobilestream/extension/tubi/ads/TubiLiveWeb;"

// The web view that hosts Tubi's TV web app. Its class keeps its real name.
private const val TUBI_WEB_VIEW = "Lcom/tubitv/tv/fragments/TubiWebView;"

// FoxPlayer is abstract; dispatchAdEvent is its only implementation of
// EventPlayer.dispatchAdEvent, and no subclass overrides it.
internal object FoxPlayerDispatchAdEventFingerprint : Fingerprint(
    definingClass = "Lcom/fox/android/video/player/FoxPlayer;",
    name = "dispatchAdEvent",
    returnType = "V",
    parameters = listOf("Lcom/fox/android/video/player/event/FoxAdEvent;"),
)

// Tubi's only activity: it hosts the web UI and every player fragment.
private const val MAIN_ACTIVITY = "Lcom/tubitv/activities/MainActivity;"

@Suppress("unused")
val maskLiveAdBreaksPatch = bytecodePatch(
    name = "Mask live ad breaks",
    description = "Covers live ad breaks with a \"We'll be right back!\" screen and mutes them.",
    default = false,
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val translate by booleanOption(
        key = "translate",
        default = false,
        title = TRANSLATE_OPTION_TITLE,
        description = TRANSLATE_OPTION_DESCRIPTION,
    )

    execute {
        if (translate == true) enableAdBreakTranslation()

        // 1) The web player: give every TubiWebView the bridge in its
        //    constructor, before the web app is loaded into it. The call goes
        //    right after the super call to WebView's constructor: later in the
        //    constructor R8 reuses p0 for a caught exception, so a call placed
        //    before return-void fails verification.
        val webViewConstructors = mutableClassDefBy(TUBI_WEB_VIEW).methods.filter { it.name == "<init>" }
        if (webViewConstructors.isEmpty()) throw PatchException("Tubi live mask: TubiWebView constructor not found")
        webViewConstructors.forEach { constructor ->
            val superIndex = constructor.implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "Landroid/webkit/WebView;" && ref.name == "<init>"
                    }
            }
            if (superIndex == -1) throw PatchException("Tubi live mask: WebView super call not found")
            constructor.addInstructions(
                superIndex + 1,
                "invoke-static/range { p0 .. p0 }, $LIVE_WEB->attach(Landroid/webkit/WebView;)V",
            )
        }

        // 2) Every Fox ad event, before the SDK handles it.
        FoxPlayerDispatchAdEventFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $LIVE_MASK->onFoxAdEvent(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        // 3) The activity the cover goes over: register on resume, lift on
        //    pause (so the audio is never left muted in another app), forget
        //    on destroy.
        val methods = mutableClassDefBy(MAIN_ACTIVITY).methods
        fun lifecycle(name: String): MutableMethod =
            methods.firstOrNull { it.name == name && it.parameterTypes.isEmpty() && it.returnType == "V" }
                ?: throw PatchException("Tubi live mask: MainActivity.$name() not found")
        listOf(
            "onResume" to "registerActivity",
            "onPause" to "onPlayerPause",
            "onDestroy" to "unregisterActivity",
        ).forEach { (name, helper) ->
            lifecycle(name).addInstructions(
                0,
                "invoke-static { p0 }, $LIVE_MASK->$helper(Landroid/app/Activity;)V",
            )
        }
    }
}
