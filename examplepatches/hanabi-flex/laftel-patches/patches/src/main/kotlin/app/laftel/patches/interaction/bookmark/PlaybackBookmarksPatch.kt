package app.laftel.patches.interaction.bookmark

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.laftel.patches.shared.misc.moment.momentEditorHookPatch
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import com.android.tools.smali.dexlib2.formatter.DexFormatter

/** Must match Bookmarks.PATCH_NAME in the extension, which shows the bookmarks only when applied. */
private const val PATCH_NAME = "Playback bookmarks"

private const val EXTENSION_CLASS = "Lapp/laftel/extension/player/Bookmarks;"
private const val SOURCE_ACCESS = "Lapp/laftel/extension/player/PlaybackSourceAccess;"

/**
 * Bookmarks of playback positions, saved per episode (the player's `PlaybackSource.itemId`).
 * The buttons and lists are native views of the extension over the app's screens (player overlay,
 * moment editor overlay); seeking uses the player's own seek, the one JS calls.
 */
@Suppress("unused")
val playbackBookmarksPatch = patch(
    name = PATCH_NAME,
    description = "플레이어에서 재생 위치를 초 단위로 북마크합니다. 플레이어 위에 끌어서 옮길 수 있는 북마크 버튼을 두고, " +
        "짧게 누르면 지금 위치를 추가하고 길게 누르면 마지막으로 추가한 북마크를 지웁니다. " +
        "가로 전체 화면 위쪽(자막 버튼 왼쪽)의 스위치로 버튼을 켜고 끕니다. " +
        "OLED 화면의 번인을 줄이기 위해 일정 시간 입력이 없으면 버튼이 투명해지며, 대기 시간과 투명도는 패치 설정에서 바꿀 수 있습니다. " +
        "북마크는 에피소드마다 따로 저장되고 세로 플레이어의 에피소드 목록 아래에 보입니다. " +
        "누르면 그 위치로 이동합니다. 모먼트 만들기가 있는 3.124.0에서는 길게 누르면 그 위치에서 모먼트 만들기를 열고, " +
        "모먼트 만들기 화면에도 북마크를 보여 줍니다. 패치 설정에서 JSON으로 백업하고 복원할 수 있습니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch, playerOverlayPatch, momentEditorHookPatch, patchSettingsPatch)

    execute {
        registerAppliedPatch(PATCH_NAME)

        // The extension reads the episode id without reflection.
        PlaybackSourceGetItemIdFingerprint.classDef.apply {
            addPatchInterface(
                SOURCE_ACCESS,
                "patch_getItemId",
                """
                    invoke-virtual { p0 }, ${DexFormatter.INSTANCE.getMethodDescriptor(PlaybackSourceGetItemIdFingerprint.originalMethod)}
                    move-result-object v0
                    return-object v0
                """,
            )
            addPatchInterface(
                SOURCE_ACCESS,
                "patch_getContentId",
                """
                    invoke-virtual { p0 }, ${DexFormatter.INSTANCE.getMethodDescriptor(PlaybackSourceGetContentIdFingerprint.originalMethod)}
                    move-result-object v0
                    return-object v0
                """,
            )
        }

        // Before the player handles it: which episode the player now shows (null: none).
        LaftelPlayerViewSetSourceFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onSourceSet(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}
