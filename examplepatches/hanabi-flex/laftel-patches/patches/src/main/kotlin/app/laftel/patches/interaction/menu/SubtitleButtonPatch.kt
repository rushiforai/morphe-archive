package app.laftel.patches.interaction.menu

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.patch

/** Must match SubtitleButton.PATCH_NAME in the extension, which shows the button only when applied. */
private const val SUBTITLE_PATCH_NAME = "Subtitle button"

@Suppress("unused")
val subtitleButtonPatch = patch(
    name = SUBTITLE_PATCH_NAME,
    description = "자막이 있는 에피소드에서 가로 전체 화면 플레이어의 오른쪽 위 아이콘(잠금, 전송 버튼이 있으면 전송) 왼쪽에 자막을 켜고 끄는 스위치를 추가합니다. " +
        "누르면 라프텔의 자막 메뉴에서 '끄기' 또는 직전에 켜져 있던 자막을 골라 줍니다. 패치 설정에서 끌 수 있습니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    // Off by default: draws over the app's own player controls and taps its menu for you.
    default = false,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(playerOverlayPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(SUBTITLE_PATCH_NAME)
    }
}
