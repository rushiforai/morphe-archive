package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.HERMES_BUNDLE_PATH
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.hermesStringId
import me.toidicakhia.patches.locket.rehashHermes
import me.toidicakhia.patches.locket.requireHermes96
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.uniqueOffset

/**
 * Object keys for the `VideoMoment` player: `useTextureView`, `ref`, `style`,
 * `onLoad`, `muted`, `repeat`. The `muted` key is rewritten to `paused`, so
 * every player starts paused; the bytecode patch below adds `muted: false`.
 */
private val VIDEO_PLAYER_KEYS =
    "510281621fe753b7c409a91e61".hexToByteArray()

/**
 * `VideoMoment`'s player construction. It builds the prop object with
 * `muted: true`, then sets `disableFocus` from `LoadConstTrue r9`. After the
 * key rewrite the literal means `paused: true`; flipping the load to false and
 * pointing the store at `muted` yields `paused: true, muted: false`. Leaving
 * `disableFocus` unset keeps the player's default audio-focus management.
 *
 * The component only resumes playback from its `onLoad` handler when
 * `shouldVideoPlay` is true, so starting paused prevents off-screen players
 * from leaking audio while the focused moment still plays normally.
 */
private val VIDEO_PLAYER_BUILD = (
    "01060c000600c31d2f2c78093b0611011f003b061002e7003b060f03b7c43f060ed740060d6897370c0c" +
        "138a7d370c0c14626f40060cbdca40060b198140060ab469400609378a"
    ).hexToByteArray()

private const val TRUE_LOAD_OFFSET = 0x0a
private const val PLAYER_STORE_OFFSET = 0x42

/**
 * The `HistoryCell` video gate. It first compares the cell index with 0, then
 * falls back to `currentScreen === 'history'`; that makes every mounted
 * history cell play (which is harmless while they are muted). The patch turns
 * the first comparison into `index === currentMomentIndex`, makes non-current
 * cells skip the fallback, and checks `currentScreen === 'history'`.
 */
private val HISTORY_PLAY_GATE = (
    "0f1e2107" +
        "920b1e" +
        "73077e61" +
        "111e1207" +
        "900b1e" +
        "73071971" +
        "0f1e1207"
    ).hexToByteArray()

private const val HISTORY_INDEX_OFFSET = 3
private const val HISTORY_SKIP_OFFSET = 5
private const val HISTORY_SCREEN_ID_OFFSET = 9
private const val HISTORY_SCREEN_COMPARE_OFFSET = 11

/**
 * `PagerPage`'s VideoMoment props. `shouldVideoPlay` is hardcoded to true, so
 * every mounted page starts its own player. The patch stores the `isFocused`
 * register instead, so only the page the user is viewing resumes playback.
 */
private val PAGER_PLAY_GATE =
    "781840151853e2".hexToByteArray()

private const val PAGER_VALUE_OFFSET = 4
private const val IS_FOCUSED_REGISTER = 0x0b

@Suppress("unused")
val locketUnmuteVideoPatch = resourcePatch(
    name = "Unmute video playback",
    description = "Plays Locket videos with sound instead of muting them.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val mutedId = bytecode.hermesStringId("muted")
        val pausedId = bytecode.hermesStringId("paused")
        val historyId = bytecode.hermesStringId("history")
        if (mutedId > 0xFFFF || pausedId > 0xFFFF || historyId > 0xFFFF) {
            throw PatchException(
                "The video player property IDs do not fit in the Hermes object tables."
            )
        }

        val keysOffset = bytecode.uniqueOffset(
            VIDEO_PLAYER_KEYS,
            "the VideoMoment player keys"
        )
        // The muted identifier is the fifth key in the run.
        val mutedKeyOffset = keysOffset + 9
        bytecode[mutedKeyOffset] = pausedId.toByte()
        bytecode[mutedKeyOffset + 1] = (pausedId ushr 8).toByte()

        val buildOffset = bytecode.uniqueOffset(
            VIDEO_PLAYER_BUILD,
            "the VideoMoment player construction"
        )
        // LoadConstTrue r9 -> LoadConstFalse r9.
        bytecode[buildOffset + TRUE_LOAD_OFFSET] = 0x79
        // PutNewOwnById r6, r9, "disableFocus" -> "muted".
        val storeOffset = buildOffset + PLAYER_STORE_OFFSET
        bytecode[storeOffset + 3] = mutedId.toByte()
        bytecode[storeOffset + 4] = (mutedId ushr 8).toByte()

        val historyOffset = bytecode.uniqueOffset(
            HISTORY_PLAY_GATE,
            "the History video playback gate"
        )
        // StrictEq r30, r33, r7 (index === 0) -> r33, r11 (index === currentMomentIndex).
        bytecode[historyOffset + HISTORY_INDEX_OFFSET] = 0x0b
        // Non-current cells skip the screen fallback and keep shouldVideoPlay false.
        bytecode[historyOffset + HISTORY_SKIP_OFFSET] = 0x16
        // The screen check compares currentScreen with 'history' instead of 'capture'.
        bytecode[historyOffset + HISTORY_SCREEN_ID_OFFSET] = historyId.toByte()
        bytecode[historyOffset + HISTORY_SCREEN_ID_OFFSET + 1] = (historyId ushr 8).toByte()
        // StrictNeq -> StrictEq for the screen comparison.
        bytecode[historyOffset + HISTORY_SCREEN_COMPARE_OFFSET] = 0x0f

        val pagerOffset = bytecode.uniqueOffset(
            PAGER_PLAY_GATE,
            "the pager video playback gate"
        )
        // Use the isFocused register instead of the hardcoded true value.
        bytecode[pagerOffset + PAGER_VALUE_OFFSET] = IS_FOCUSED_REGISTER.toByte()

        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}
