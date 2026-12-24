package semicoloncolonel.mobilestream.patches.foxnews.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import semicoloncolonel.mobilestream.patches.foxnews.shared.Constants
import semicoloncolonel.mobilestream.patches.foxnews.shared.calls
import semicoloncolonel.mobilestream.patches.foxnews.shared.loadsString
import semicoloncolonel.mobilestream.patches.shared.misc.hasSignature
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

private const val AD_VIEW = "Lcom/foxnews/adKit/FoxNewsAdView;"
private const val GAM_ERROR = "Lcom/foxnews/adKit/gam/GamErrorWrapper;"
private const val INTERSTITIAL_DELEGATE = "Lcom/foxnews/core/ads/InterstitialDelegate;"
private const val MEDIA_PREPARER = "Lcom/foxnews/foxplayer/service/MediaPreparer;"
private const val VIDEO_MODEL = "Lcom/foxnews/data/model/video/VideoModel;"

// Every display ad (GAM, Prebid, Amazon, Taboola, and their mediation
// partners) is loaded through FoxNewsAdView.setAdType. Its callers already
// handle a failed load: the adhesion bar hides itself, the welcome ad
// dismisses, and feed slots collapse. 5.55.0 renames the parameter's type.
internal object SetAdTypeFingerprint : Fingerprint(
    definingClass = AD_VIEW,
    name = "setAdType",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

// Decides whether a full-screen ad is due. 5.55.0 renames the class, but its
// log messages still start with the old class name.
internal object ShouldShowInterstitialFingerprint : Fingerprint(
    parameters = listOf("I", "Z"),
    returnType = "Z",
    custom = { _, classDef ->
        classDef.type == INTERSTITIAL_DELEGATE ||
            classDef.methods.any { method -> method.loadsString { it.startsWith("InterstitialDelegate: ") } }
    },
)

// The Games section loads its full-screen ad ahead of time, and skips the check
// above when the server sets no frequency cap. With nothing loaded, the game
// opens at once.
internal object PreloadInterstitialFingerprint : Fingerprint(
    custom = { method, _ ->
        method.loadsString("InterstitialDelegate: clearing preload after orientation change")
    },
)

// Video ads are inserted server-side by Google IMA DAI. When this returns
// false, the player builds its fallback MediaItem from the plain stream URL.
// 5.55.0 renames it. It is the only yes-or-no check of a video that reads both
// of the video's IMA IDs.
internal object ShouldLoadImaStreamFingerprint : Fingerprint(
    parameters = listOf(VIDEO_MODEL),
    returnType = "Z",
    custom = { method, classDef ->
        (classDef.type == MEDIA_PREPARER && method.name == "shouldLoadImaStream") ||
            (method.calls(VIDEO_MODEL, "getImaAssetId") && method.calls(VIDEO_MODEL, "getImaContentId"))
    },
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the banner, feed, sponsored, and full-screen ads, and the ad breaks in videos.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // Collapse the slot the same way the app collapses a Taboola unit
        // that fails to render, then report a no-fill (GAM code 3) so the
        // caller takes its own failed-ad path.
        //
        // setAdType(null) is how callers clear a slot, and the feed's
        // failure handler does exactly that. Null calls run the original
        // code; intercepting them too made the failure handler call back
        // into this patch forever (StackOverflowError on 5.49.2).
        //
        // 5.55.0 renames the listener's type, field, and methods, so they are
        // read from the view's getter and from the callback's parameter.
        val setAdType = SetAdTypeFingerprint.method
        val adView = classDefBy(AD_VIEW)
        val listener = adView.methods.firstOrNull { it.name == "getFoxAdListener" }?.returnType
            ?: throw PatchException("The ad view has no listener getter")
        val listenerField = adView.fields.singleOrNull { it.type == listener }?.name
            ?: throw PatchException("The ad view's listener field was not found")
        val onAdFailed = classDefBy(listener).methods
            .singleOrNull { it.hasSignature("V", GAM_ERROR) }?.name
            ?: throw PatchException("The ad listener's failure callback was not found")
        setAdType.addInstructionsWithLabels(
            0,
            """
                if-eqz p1, :original
                invoke-virtual {p0}, Landroid/view/ViewGroup;->removeAllViews()V
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                move-result-object v0
                if-eqz v0, :no_params
                const/4 v1, 0x0
                iput v1, v0, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
                invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
                :no_params
                iget-object v0, p0, $AD_VIEW->$listenerField:$listener
                if-eqz v0, :done
                const/4 v1, 0x3
                invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v1
                const-string v2, "ads_blocked"
                const/4 v3, 0x0
                new-instance v4, $GAM_ERROR
                invoke-direct {v4, v1, v2, v3}, $GAM_ERROR-><init>(Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)V
                invoke-interface {v0, v4}, $listener->$onAdFailed($GAM_ERROR)V
                :done
                return-void
            """,
            ExternalLabel("original", setAdType.getInstruction(0)),
        )

        listOf(ShouldShowInterstitialFingerprint, ShouldLoadImaStreamFingerprint).forEach {
            it.method.returnEarly("const/4 v0, 0x0\nreturn v0")
        }

        // Older versions may not load this ad ahead of time. A delegate that
        // mentions preloading must have the method.
        val preload = PreloadInterstitialFingerprint.methodOrNull
        if (preload != null) {
            preload.returnEarly(if (preload.returnType == "V") "return-void" else "const/4 v0, 0x0\nreturn v0")
        } else if (ShouldShowInterstitialFingerprint.classDef.methods.any { method ->
                method.loadsString { it.contains("preload", ignoreCase = true) }
            }
        ) {
            throw PatchException("The full-screen ad preload was not found")
        }
    }
}
