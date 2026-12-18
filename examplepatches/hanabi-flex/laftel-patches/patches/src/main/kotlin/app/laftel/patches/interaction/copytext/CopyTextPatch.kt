package app.laftel.patches.interaction.copytext

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.patch

/** Must match TextCopy.PATCH_NAME in the extension, which watches long presses only when applied. */
private const val PATCH_NAME = "Copy text"

/**
 * Long press on a title or comment opens a native dialog with the whole text, selectable, and a
 * button that copies all of it. Everything is in the extension (TextCopy, TextTargets): it watches
 * the activity's touches from ActivityTracker and needs no fingerprint of its own.
 * The player overlay patch supplies the tracked players, over which nothing responds.
 * Evidence: docs/analysis/findings/2026-12-17-text-long-press-copy.md.
 */
@Suppress("unused")
val copyTextPatch = patch(
    name = PATCH_NAME,
    description = "작품명, 에피소드 제목·줄거리, 작품 정보의 줄거리·성우 정보·제작 정보, 댓글, 신작톡 글과 댓글을 " +
        "길게 누르면 잘린 부분까지 전체 내용을 창에 보여 줍니다. 창에서 일부를 골라 복사하거나 한 번에 전체를 복사할 수 있습니다. " +
        "패치 설정에서 끄거나, 화면별 항목을 고르거나, 대상을 '모든 텍스트'로 넓힐 수 있습니다. " +
        "플레이어 화면 위에서는 동작하지 않습니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    // Off by default: changes what a long press does on the app's screens.
    default = false,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch, playerOverlayPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)
    }
}
