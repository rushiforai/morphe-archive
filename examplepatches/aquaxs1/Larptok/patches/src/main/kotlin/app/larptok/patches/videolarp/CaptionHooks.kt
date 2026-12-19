package app.larptok.patches.videolarp

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val LAYOUT = "Landroid/text/Layout;"
private const val CAPTION_LAYOUT = "Lapp/larptok/extension/videolarp/CaptionLayout;"

/**
 * The feed's caption view (X.09AL on 47.4.3): a plain View that draws a prepared text Layout,
 * with setTextLayout(Layout) and its own fling/scroll-handoff switches.
 */
internal object CaptionViewFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(LAYOUT),
    custom = { method, classDef ->
        method.name == "setTextLayout" && classDef.superclass == "Landroid/view/View;" &&
            classDef.methods.any { it.name == "setEnableScrollBoundaryHandoff" }
    },
)

private fun MutableMethod.replaceLayoutParameter() {
    if (implementation!!.registerCount > 15) throw PatchException("Video Larp: $definingClass->$name uses high registers.")
    addInstructions(
        0,
        """
            invoke-static { p0, p1 }, $CAPTION_LAYOUT->replace(Landroid/view/View;$LAYOUT)$LAYOUT
            move-result-object p1
        """,
    )
}

private const val VIDEO_DESC_ASSEM = "Lcom/ss/android/ugc/aweme/feed/assem/desc/VideoDescAssem;"
private const val VIDEO_ITEM_PARAMS = "Lcom/ss/android/ugc/aweme/feed/model/VideoItemParams;"

/**
 * VideoDescAssem, the feed's caption slot, is handed each video as VideoItemParams. Every such
 * method first tells CaptionLayout which caption view now shows which video, so a video without
 * any caption can still be given a larped one.
 */
internal fun BytecodePatchContext.hookCaptionBind() {
    val binds = mutableClassDefBy(VIDEO_DESC_ASSEM).methods.filter {
        it.returnType == "V" && it.parameterTypes.joinToString("") == VIDEO_ITEM_PARAMS &&
            it.implementation != null && (it.accessFlags and 0x0008) == 0
    }
    if (binds.isEmpty()) throw PatchException("Video Larp: VideoDescAssem has no (VideoItemParams)V method.")
    binds.forEach { method ->
        method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $CAPTION_LAYOUT->bind(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}

/** Every layout the caption view is given passes CaptionLayout.replace first. */
internal fun BytecodePatchContext.hookCaptionView() {
    CaptionViewFingerprint.method.replaceLayoutParameter()
    mutableClassDefBy(CaptionViewFingerprint.classDef).methods
        .firstOrNull { it.name == "setLayout" && it.parameterTypes.joinToString("") == LAYOUT && it.returnType == "V" }
        ?.replaceLayoutParameter()
}
