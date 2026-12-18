package app.laftel.patches.interaction.menu

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.patch

/** Must match MenuButtons.PATCH_NAME in the extension, which shows the buttons only when applied. */
private const val PATCH_NAME = "Quality and speed buttons"

@Suppress("unused")
val qualityAndSpeedButtonsPatch = patch(
    name = PATCH_NAME,
    description = "가로 전체 화면 플레이어의 오른쪽 아래에 화질 버튼과 재생 속도 버튼을 추가합니다. " +
        "현재 값을 보여 주고, 누르면 라프텔의 화질·재생 속도 메뉴가 열립니다. " +
        "재생 속도 버튼을 길게 누르면 1배속으로 돌아갑니다. 다운로드한 에피소드는 화질이 고정되어 있어 화질 버튼을 숨깁니다. " +
        "패치 설정에서 끌 수 있습니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    // Off by default: draws over the app's own player controls and taps its menu for you.
    default = false,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(playerOverlayPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)
    }
}
