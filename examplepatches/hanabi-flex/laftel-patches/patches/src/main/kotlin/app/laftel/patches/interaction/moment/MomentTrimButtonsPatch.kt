package app.laftel.patches.interaction.moment

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL_WITH_MOMENTS
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.laftel.patches.shared.misc.moment.LaftelClipViewSeekToFingerprint
import app.laftel.patches.shared.misc.moment.LaftelClipViewSetPausedFingerprint
import app.laftel.patches.shared.misc.moment.momentEditorHookPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import com.android.tools.smali.dexlib2.formatter.DexFormatter

/** Must match MomentTrim.PATCH_NAME in the extension, which shows the buttons only when applied. */
private const val PATCH_NAME = "Moment trim buttons"

private const val EXTENSION_CLASS = "Lapp/laftel/extension/moment/MomentTrim;"
private const val CLIP_ACCESS = "Lapp/laftel/extension/moment/ClipAccess;"

/**
 * The moment editor keeps its start and end only in JS (Reanimated shared values), so the
 * buttons drag the app's own trim handles with synthetic touches and check the result in the
 * editor's duration chip. The extension watches windows in which a clip view was created.
 * After the end moves, the preview is sought to just before the new end with the clip view's own
 * seek, once JS's own seek of the drag settled (its `paused` prop turns false again).
 * Evidence: docs/analysis/findings/2026-12-16-moment-trim-and-portrait-seek.md.
 */
@Suppress("unused")
val momentTrimButtonsPatch = patch(
    name = PATCH_NAME,
    description = "모먼트 만들기 화면에 구간의 시작과 끝을 1초씩 옮기는 버튼과, " +
        "손잡이를 드래그하는 동안 타임라인 가장자리 자동 스크롤을 멈추는 스위치를 추가합니다. " +
        "끝을 옮기면 미리보기를 끝 몇 초 전부터 재생해 끝 지점을 바로 확인할 수 있습니다. 같은 화면의 스위치로 켜고 끄며, 몇 초 전부터 재생할지 1~5초(기본 5초)로 정합니다. " +
        "라프텔 3.126.0부터 모먼트 만들기가 없어져 3.124.0에만 적용됩니다. 실험적 기능입니다. 라프텔의 손잡이를 대신 끌어 주는 방식이라 가끔 빗나갈 수 있습니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    // Off by default: experimental, works by injecting touches.
    default = false,
) {
    compatibleWith(COMPATIBILITY_LAFTEL_WITH_MOMENTS)
    dependsOn(sharedExtensionPatch, momentEditorHookPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)

        // After the end moves, the preview jumps to just before the new end: the clip view's
        // own seek and state, without reflection.
        val clipClass = LaftelClipViewSeekToFingerprint.classDef
        fun field(name: String, type: String) = clipClass.fields.firstOrNull { it.name == name && it.type == type }
            ?.let { DexFormatter.INSTANCE.getFieldDescriptor(it) }
            ?: throw PatchException("LaftelClipView: no field $name:$type")
        clipClass.addPatchInterface(
            CLIP_ACCESS,
            "patch_seekToMs",
            """
                invoke-virtual { p0, p1, p2 }, ${DexFormatter.INSTANCE.getMethodDescriptor(LaftelClipViewSeekToFingerprint.originalMethod)}
                return-void
            """,
        )
        clipClass.addPatchInterface(
            CLIP_ACCESS,
            "patch_isPaused",
            """
                iget-boolean v0, p0, ${field("paused", "Z")}
                return v0
            """,
        )
        clipClass.addPatchInterface(
            CLIP_ACCESS,
            "patch_hasPendingSeek",
            """
                iget-object v0, p0, ${field("pendingSeekSettleMs", "Ljava/lang/Long;")}
                if-eqz v0, :none
                const/4 v0, 0x1
                return v0
                :none
                const/4 v0, 0x0
                return v0
            """,
        )

        // Before the view stores it: the paused prop JS sets from the editor's playback state.
        LaftelClipViewSetPausedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onClipPausedSet(Ljava/lang/Object;Z)V",
        )
    }
}
