package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private const val EXTENSION_CLASS = "Lapp/template/extension/DetailsHero;"

/** Data binding of the video details page (fragment_video_info); i() = executeBindings, p0 = this (v71). */
private object DetailsHeroBindFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/kl1;",
    name = "i",
)

/** Season binding l15.i() has 22 registers, so p0 requires invoke-static/range. */
private object SeasonSelectorBindFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/l15;",
    name = "i",
)

private object DetailsScrollInterceptFingerprint : Fingerprint(
    definingClass = "Landroidx/core/widget/NestedScrollView;",
    name = "onInterceptTouchEvent",
)
private object DetailsScrollTouchFingerprint : Fingerprint(
    definingClass = "Landroidx/core/widget/NestedScrollView;",
    name = "onTouchEvent",
)
private object DetailsScrollDisallowFingerprint : Fingerprint(
    definingClass = "Landroidx/core/widget/NestedScrollView;",
    name = "requestDisallowInterceptTouchEvent",
)

private object SeasonDownloadQualityFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/zx1;",
    name = "invoke",
)

private object Season64ScopeContext : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/utils/download/IdleDownloadScope;",
    name = "f",
)
private object Season64NativeRequest : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/ey0;",
    name = "c",
)

private object Season64NativeCoroutine : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/dv0;",
    name = "t",
)
private object Season64NativeFailure : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/mc4;",
    name = "error",
)

private object Continue83DetailsResume : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/d15;",
    name = "onResume",
)

@Suppress("unused")
val detailsHeroPatch = patch(
    name = "Details page hero image",
    description = "On tablets in landscape, makes the top of the video details page taller and shows a " +
        "cinematic TMDb image there (falls back to the normal poster).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    extendWith("extensions/extension.mpe")

    execute {
        Continue83DetailsResume.method.addInstruction(0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/ContinueWatching83;->detailsResume(Ljava/lang/Object;)V")

        // Return application context only for the explicitly queue-owned native scope.
        // Ordinary scopes keep the original Fragment context and permission path.
        Season64ScopeContext.method.addInstructions(0, """
            invoke-static/range { p0 .. p0 }, Lapp/template/extension/SeasonDownload;->headlessContext(Ljava/lang/Object;)Landroid/content/Context;
            move-result-object v0
            if-eqz v0, :stage64_original_context
            return-object v0
            :stage64_original_context
            nop
        """.trimIndent())
        // Native manager entry, log only queued episode IDs (never the URL or ID itself).
        Season64NativeRequest.method.addInstructions(0, """
            invoke-static/range { p5 .. p5 }, Lapp/template/extension/SeasonDownload;->nativeRequest(Ljava/lang/String;)V
        """.trimIndent())

        Season64NativeCoroutine.method.addInstruction(0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/SeasonDownload;->nativeCoroutine(Ljava/lang/Object;)V")
        Season64NativeFailure.method.addInstruction(0,
            "invoke-static/range { p1 .. p2 }, Lapp/template/extension/SeasonDownload;->nativeFailure(Ljava/lang/Object;Ljava/lang/Throwable;)V")

        // Batch selection takes precedence; otherwise offer the compact manual episode quality menu.
        SeasonDownloadQualityFingerprint.method.addInstructions(0, """
            invoke-static/range { p0 .. p0 }, Lapp/template/extension/SeasonDownload;->autoQuality(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :season45_native
            sget-object v0, Lcom/shabakaty/downloader/qv4;->a:Lcom/shabakaty/downloader/qv4;
            return-object v0
            :season45_native
            invoke-static/range { p0 .. p1 }, Lapp/template/extension/SingleEpisodeQuality;->intercept(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :stage51_original
            sget-object v0, Lcom/shabakaty/downloader/qv4;->a:Lcom/shabakaty/downloader/qv4;
            return-object v0
            :stage51_original
            nop
        """.trimIndent())

        // Original APK methods have 13/24 registers. Use range for both, including p0/p1 > 15.
        val observe = "invoke-static/range { p0 .. p1 }, Lapp/template/extension/DetailsTouch;->observe(Landroid/view/View;Landroid/view/MotionEvent;)V"
        DetailsScrollInterceptFingerprint.method.addInstruction(0, observe)
        DetailsScrollTouchFingerprint.method.addInstruction(0, observe)
        // Replace only the boolean argument, leaving the original implementation and its
        // velocity tracker untouched for allowed requests and every unrelated screen.
        DetailsScrollDisallowFingerprint.method.addInstructions(0, """
            invoke-static { p0, p1 }, Lapp/template/extension/DetailsTouch;->allowDisallow(Landroid/view/View;Z)Z
            move-result p1
        """.trimIndent())

        SeasonSelectorBindFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/SeasonSelector;->onBind(Ljava/lang/Object;)V"
        )
        // the method has 72 registers, so p0 is v71: it needs the range form of invoke
        DetailsHeroBindFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onBind(Ljava/lang/Object;)V"
        )
    }
}
