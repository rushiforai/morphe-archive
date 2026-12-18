package app.laftel.patches.interaction.seek

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.patch

/** Must match SeekButtons.PATCH_NAME in the extension, which shows the buttons only when applied. */
private const val PATCH_NAME = "Seek buttons"

@Suppress("unused")
val seekButtonsPatch = patch(
    name = PATCH_NAME,
    description = "가로 전체 화면 플레이어의 왼쪽 아래와 세로 플레이어의 에피소드 목록 아래에 " +
        "1초·1프레임씩 앞뒤로 이동하는 버튼을 추가합니다. 각각 패치 설정에서 끌 수 있습니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    // Off by default: draws over the app's own player controls, and no OTA updates.
    default = false,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(playerOverlayPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)
    }
}
