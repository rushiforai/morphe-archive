package app.laftel.patches.layout.skip

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.patch

/** Must match SkipButton.PATCH_NAME in the extension, which changes the button only when applied. */
private const val PATCH_NAME = "Opening and ending skip button"

/**
 * Everything is in the extension (SkipButton); the player overlay patch supplies the players.
 * Evidence: docs/analysis/findings/2026-12-24-skip-button.md.
 */
@Suppress("unused")
val openingAndEndingSkipButtonPatch = patch(
    name = PATCH_NAME,
    description = "플레이어 오른쪽 아래에 나타나는 '오프닝 스킵', '엔딩 스킵' 버튼을 작게 만들거나 숨깁니다. " +
        "패치 설정에서 작게, 더 작게, 원래 크기, 숨기기 중에 고르며 기본값은 작게입니다. 바꾸면 바로 적용됩니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(playerOverlayPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)
    }
}
