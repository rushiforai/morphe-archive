package app.laftel.patches.interaction.brightness

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.patch

/** Must match AutoBrightness.PATCH_NAME in the extension, which shows the switch only when applied. */
private const val PATCH_NAME = "Auto brightness switch"

/**
 * Everything is in the extension (AutoBrightness, PlayerBrightness); the player overlay patch
 * supplies the players. Evidence: docs/analysis/findings/2026-12-27-swipe-controls.md.
 */
@Suppress("unused")
val autoBrightnessSwitchPatch = patch(
    name = PATCH_NAME,
    description = "가로 전체 화면 플레이어 오른쪽 위에 자동 밝기를 켜고 끄는 스위치를 추가합니다. " +
        "끄면 전체 화면으로 보는 동안 화면 밝기가 주변 밝기에 따라 바뀌지 않습니다. 기기의 밝기 설정은 바꾸지 않습니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(playerOverlayPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)
    }
}
