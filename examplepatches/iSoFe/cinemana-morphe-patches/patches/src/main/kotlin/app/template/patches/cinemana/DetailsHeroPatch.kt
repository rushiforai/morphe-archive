package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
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

// Verified native per-episode download dispatchers (not click-to-play).
private object DirectEpisode100Details : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/d15;",
    name = "n2",
)
private object DirectEpisode100All : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/f91;",
    name = "K",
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

private const val DOWNLOAD_SCOPE101 = "Lcom/shabakaty/cinemana/utils/download/DownloadActionsHandlerScope;"
private const val VIDEO_MODEL101 = "Lcom/shabakaty/cinemana/domain/models/local/VideoModel;"
private const val NOTIFY101 = "Lcom/shabakaty/downloader/h13;"
private object SubtitleLoop101 : Fingerprint(definingClass = DOWNLOAD_SCOPE101, name = "m")
private object SubtitleCompletion101 : Fingerprint(definingClass = NOTIFY101, name = "t")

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
        // Native 5.3.3: filter only the local list consumed by the download
        // registration loop; never write VideoModel.subtitles.
        val sub = SubtitleLoop101.method
        val subImpl = sub.implementation ?: throw PatchException("Stage101 subtitle loop missing")
        val subBody = subImpl.instructions.toList()
        val model = (subBody.getOrNull(1) as? ReferenceInstruction)?.reference as? FieldReference
        val list = (subBody.getOrNull(2) as? ReferenceInstruction)?.reference as? FieldReference
        val modelRegs = subBody.getOrNull(1) as? TwoRegisterInstruction
        val listRegs = subBody.getOrNull(2) as? TwoRegisterInstruction
        if (subImpl.registerCount != 22 || subBody.size < 4 ||
            subBody[1].opcode != Opcode.IGET_OBJECT || model?.definingClass != DOWNLOAD_SCOPE101 ||
            model?.name != "r" || model?.type != VIDEO_MODEL101 ||
            modelRegs?.registerA != 1 || modelRegs?.registerB != 0 ||
            subBody[2].opcode != Opcode.IGET_OBJECT || list?.definingClass != VIDEO_MODEL101 ||
            list?.name != "subtitles" || list?.type != "Ljava/util/List;" ||
            listRegs?.registerA != 1 || listRegs?.registerB != 1 ||
            subBody[3].opcode != Opcode.NEW_INSTANCE
        ) throw PatchException("Stage101 native subtitle loop changed")
        sub.addInstructions(3, """
            invoke-static {v0, v1}, Lapp/template/extension/SubtitleDownloads101;->filter(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object v1
        """.trimIndent())

        // h13.t is only completion notification creation, not DB completion.
        // The preceding null branch already bypasses this block. v3 is dead
        // until the native b13 allocation; v0=coroutine and v2=pw0 record.
        val notify = SubtitleCompletion101.method
        val notifyImpl = notify.implementation ?: throw PatchException("Stage101 notification code missing")
        val notifyBody = notifyImpl.instructions.toList()
        val positions = notifyBody.indices.filter { i ->
            notifyBody[i].opcode == Opcode.NEW_INSTANCE &&
                ((notifyBody[i] as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Lcom/shabakaty/downloader/d13;"
        }
        val n = positions.singleOrNull() ?: throw PatchException("Stage101 notification anchor changed")
        val owner = (notifyBody.getOrNull(n - 1) as? ReferenceInstruction)?.reference as? FieldReference
        val taskId = (notifyBody.getOrNull(n - 2) as? ReferenceInstruction)?.reference as? FieldReference
        val ownerRegs = notifyBody.getOrNull(n - 1) as? TwoRegisterInstruction
        val taskRegs = notifyBody.getOrNull(n - 2) as? TwoRegisterInstruction
        if (notifyImpl.registerCount != 24 || n < 2 ||
            notifyBody[n - 1].opcode != Opcode.IGET_OBJECT || owner?.definingClass != NOTIFY101 ||
            owner?.name != "w" || owner?.type != "Lcom/shabakaty/downloader/i13;" ||
            ownerRegs?.registerA != 1 || ownerRegs?.registerB != 0 ||
            notifyBody[n - 2].opcode != Opcode.IGET || taskId?.definingClass != NOTIFY101 ||
            taskId?.name != "x" || taskId?.type != "I" ||
            taskRegs?.registerA != 4 || taskRegs?.registerB != 0 ||
            (notifyBody[n] as? OneRegisterInstruction)?.registerA != 12
        ) throw PatchException("Stage101 native completion notification changed")
        notify.addInstructions(n, """
            invoke-static {v0, v2}, Lapp/template/extension/SubtitleDownloads101;->suppressCompletion(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v3
            if-eqz v3, :stage101_post
            sget-object v3, Lcom/shabakaty/downloader/qv4;->a:Lcom/shabakaty/downloader/qv4;
            return-object v3
            :stage101_post
            nop
        """.trimIndent())

        Continue83DetailsResume.method.addInstruction(0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/ContinueWatching83;->detailsResume(Ljava/lang/Object;)V")

        // The original methods can replace the selected page episode to load
        // qualities. Only consume a verified click on the bound episode arrow.
        for (method in listOf(DirectEpisode100Details.method, DirectEpisode100All.method)) {
            method.addInstructions(0, """
                invoke-static/range { p0 .. p2 }, Lapp/template/extension/SeasonDownload;->openEpisode100(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :stage100_original_episode
                return-void
                :stage100_original_episode
                nop
            """.trimIndent())
        }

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
