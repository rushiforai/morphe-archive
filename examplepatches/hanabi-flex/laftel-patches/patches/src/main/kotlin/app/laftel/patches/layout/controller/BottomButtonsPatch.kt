package app.laftel.patches.layout.controller

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.patch

/** Must match BottomButtons.PATCH_NAME in the extension, which changes the buttons only when applied. */
private const val PATCH_NAME = "Player bottom buttons"

@Suppress("unused")
val playerBottomButtonsPatch = patch(
    name = PATCH_NAME,
    description = "가로 전체 화면 플레이어 아래쪽의 에피소드, 다음 화, 모먼트 버튼을 라벨 없이 아이콘만 보이게 하거나 숨깁니다. " +
        "버튼마다 패치 설정에서 표시, 아이콘만, 숨기기 중에 고르며 기본값은 아이콘만입니다. 바꾸면 바로 적용됩니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    // Off by default: changes how the app's own player controls draw.
    default = false,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(playerOverlayPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)
    }
}
