package app.laftel.patches.layout.chat

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.bundle.registerRuntimeBundleEdits
import app.laftel.patches.shared.misc.bundle.runtimeBundlePatch
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch

/** Must match FullScreenChat.PATCH_NAME in the extension, which shows the overlay only when applied. */
private const val PATCH_NAME = "Full screen chat"

/**
 * PROTOTYPE (2026-12-24): keeps the premiere (같이보기) chat mounted while the player is full screen,
 * so the extension (FullScreenChat) can show its newest rows over the player and copy typed text
 * into the app's own chat input, which sends it on the keyboard's send key. The patch makes no
 * request of its own.
 *
 * `PremiereScreenImpl` skips the whole chat subtree (PremiereChatState > chat list, chatInputSlot,
 * ChatComposer, ad banner, video meta, pinned message) with `Not r21, r9; JmpTrueLong L18, r9`,
 * r9 = isFullscreenAtom. The jump's condition register becomes r1, which is only ever
 * `LoadConstUndefined` in that function, so the jump is never taken and the subtree mounts
 * (off-screen below the full-screen stage).
 *
 * Evidence: docs/analysis/findings/2026-12-24-premiere-fullscreen-chat.md §2.1, §4.
 */
private val FULL_SCREEN_CHAT_PATTERNS: Map<String, Set<Pair<String, String>>> = mapOf(
    // PremiereScreenImpl @1406 (abs 0x78bf66): Not r21, r9; JmpTrueLong +734, r9 -> r1. JmpTrueLong is B2 in v99.
    "3.126.0" to setOf("13 15 09 B2 DE 02 00 00 09" to "13 15 09 B2 DE 02 00 00 01"),
    // PremiereScreenImpl @1419 (abs 0x782e7e): Not r21, r9; JmpTrueLong +735, r9 -> r1. B1 in v98.
    "3.124.0" to setOf("13 15 09 B1 DF 02 00 00 09" to "13 15 09 B1 DF 02 00 00 01"),
)

/** Runtime bundle group. No patch settings toggle exists for it yet, so it is always on. */
private const val FULL_SCREEN_CHAT_GROUP = "fullscreen_chat"

@Suppress("unused")
val fullScreenChatPatch = patch(
    name = PATCH_NAME,
    description = "(실험적) 같이보기를 가로 전체 화면으로 볼 때 영상 위에 채팅을 보여 주고, " +
        "채팅을 입력해 보낼 수 있게 합니다. 보낼 때는 앱의 채팅 입력창을 그대로 거칩니다. " +
        "채팅 목록을 접거나 채팅을 닫을 수 있고, 닫으면 둥근 버튼이 남아 다시 열 수 있습니다.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(runtimeBundlePatch, playerOverlayPatch, patchSettingsPatch)

    execute {
        val version = packageMetadata.versionName
        val patterns = FULL_SCREEN_CHAT_PATTERNS[version]
            ?: throw PatchException("No Full screen chat bundle patterns for version $version")
        registerRuntimeBundleEdits(FULL_SCREEN_CHAT_GROUP, patterns)
        registerAppliedPatch(PATCH_NAME)
    }
}
