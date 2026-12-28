package app.laftel.patches.interaction.swipe

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/** Must match SwipeControls.PATCH_NAME in the extension, which handles touches only when applied. */
private const val PATCH_NAME = "Brightness and volume gestures"

private const val EXTENSION_CLASS = "Lapp/laftel/extension/player/SwipeControls;"
private const val READABLE_MAP = "Lcom/facebook/react/bridge/ReadableMap;"

/**
 * The gestures are in the extension (SwipeControls, a filter on the window callback); the player
 * overlay patch supplies the players. The hook here only tells the extension whether the player is
 * locked: the app gives its full screen pan `enabled(!locked)`.
 * Evidence: docs/analysis/findings/2026-12-27-swipe-controls.md.
 */
@Suppress("unused")
val swipeControlsPatch = patch(
    name = PATCH_NAME,
    description = "가로 전체 화면 플레이어의 왼쪽과 오른쪽을 위아래로 쓸어 밝기와 볼륨을 조절할 수 있게 합니다. " +
        "조절하는 동안 현재 값을 보여 주고 1%마다 짧게 진동합니다. " +
        "어느 쪽에 무엇을 둘지, 제스처 영역, 최소 움직임, 감도, 진동, 값 표시를 패치 설정에서 바꿀 수 있습니다. " +
        "제스처 영역에서는 아래로 쓸어 전체 화면을 나가는 라프텔의 동작이 동작하지 않습니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch, playerOverlayPatch, patchSettingsPatch)

    execute {
        PanGestureSetConfigFingerprint.method.addInstructions(
            0,
            """
                const-string t0, "activeOffsetYStart"
                invoke-interface { p2, t0 }, $READABLE_MAP->hasKey(Ljava/lang/String;)Z
                move-result t0
                if-eqz t0, :not_a_pan
                invoke-interface { p2 }, $READABLE_MAP->toHashMap()Ljava/util/HashMap;
                move-result-object t0
                invoke-static { t0 }, $EXTENSION_CLASS->onPanConfigured(Ljava/util/Map;)V
                :not_a_pan
                nop
            """,
        )
        registerAppliedPatch(PATCH_NAME)
    }
}
