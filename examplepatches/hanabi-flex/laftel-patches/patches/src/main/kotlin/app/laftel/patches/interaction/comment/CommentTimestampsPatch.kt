package app.laftel.patches.interaction.comment

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.patch

/** Must match CommentTimestamps.PATCH_NAME in the extension, which shows the panel only when applied. */
private const val PATCH_NAME = "Comment timestamps"

/**
 * While the player page's comment input has focus, a movable panel puts the playback position or a
 * bookmark's time into the comment as plain text, and seeks by 1 second or 1 frame. Everything is in the
 * extension (CommentTimestamps); the player overlay patch supplies the players, so this patch needs
 * no fingerprint of its own. The bookmarks show only when Playback bookmarks is applied too.
 * Evidence: docs/analysis/findings/2026-12-25-comment-timestamps.md.
 */
@Suppress("unused")
val commentTimestampsPatch = patch(
    name = PATCH_NAME,
    description = "플레이어 화면에서 댓글이나 답글을 입력하는 동안 끌어서 옮길 수 있는 작은 도구 창을 띄웁니다. " +
        "'현재' 버튼을 누르면 지금 재생 시점이, 북마크를 누르면 그 북마크의 시간이 '12:34'처럼 댓글에 들어갑니다. " +
        "1초·1프레임 앞뒤로 이동하는 버튼도 있습니다. " +
        "북마크는 Playback bookmarks 패치를 함께 적용한 경우에 보입니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch, playerOverlayPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)
    }
}
