package app.laftel.patches.interaction.clipboard

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.patch

/** Must match TitleClipboard.PATCH_NAME in the extension, which does nothing unless it is applied. */
private const val PATCH_NAME = "Title clipboard"

/**
 * A button on the work detail screen keeps the work's title in a list, and a floating window with that
 * list puts a title into the comment and 신작톡 inputs. Everything is in the extension (clipboard
 * package), installed from ActivityTracker, so this patch needs no fingerprint of its own. The player
 * overlay patch supplies the check for sheets that cover the input.
 * Evidence: docs/analysis/findings/2026-12-31-title-clipboard.md.
 */
@Suppress("unused")
val titleClipboardPatch = patch(
    name = PATCH_NAME,
    description = "작품 상세 화면의 공유 버튼 왼쪽에 작품명을 클립보드에 추가하거나 삭제하는 버튼을 둡니다. " +
        "플레이어 화면의 댓글, 신작톡 글과 댓글을 입력하는 동안 추가한 작품명을 작은 창에 띄우고, 누르면 입력란에 넣습니다. " +
        "창은 끌어서 옮기고 크기를 바꿀 수 있습니다. 닫으면 둥근 버튼이 남고, 누르면 다시 나타납니다. " +
        "보관함에서 열어 본 시청 기록, 보고싶다, 다 본 작품도 창에서 고를 수 있습니다. " +
        "패치 설정에서 JSON으로 가져오고 내보낼 수 있습니다. " +
        "Comment timestamps 패치도 함께 적용하면 댓글 시간 도구가 이 창 안에 표시되고, 작품명 목록만 접을 수 있습니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch, playerOverlayPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)
    }
}
