package app.laftel.patches.interaction.speed

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.bundle.registerRuntimeBundleEdits
import app.laftel.patches.shared.misc.bundle.runtimeBundlePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch

/**
 * The speed list of the video player's drawer: `NewArrayWithBuffer r1, 7, 7, <buffer>` in the
 * `useVideoPlayerDrawerProps` module factory, stored in module environment slot 4 and mapped
 * into the "재생 속도" options. JS does not clamp the rate; the native player clamps to 0.25..4.
 *
 * [instruction]: StoreToEnvironment / NewArrayWithBuffer / StoreToEnvironment. Bytes 6..7 and
 * 8..9 are the preallocated size and the literal count (uint16).
 *
 * [buffer]: the serialized literals `32 [0.5 0.75] 71 [1] 33 [1.25 1.5 1.75] 71 [2]` (52 bytes).
 * Hermes shares literal bytes between buffers: the first [head] bytes are also the last element
 * (int 50) of another array, and the last [tail] bytes (int 2) start the values of another object
 * literal. The extension keeps those bytes and re-encodes the rest (PlaybackSpeeds).
 *
 * Re-derive for every release. Evidence: docs/analysis/findings/2026-12-15-playback-speed.md.
 */
private class SpeedListData(
    val instruction: String,
    val buffer: String,
    val head: Int,
    val tail: Int,
)

private val SPEED_LIST_DATA: Map<String, SpeedListData> = mapOf(
    // Module factory #5257 (abs 0x51ae87); buffer 186086 (abs 0x36170a). The offset no longer fits 16 bits,
    // so the list is loaded with NewArrayWithBufferLong (08): size and count stay at bytes 6..9.
    "3.126.0" to SpeedListData(
        instruction = "37 02 03 01 08 01 07 00 07 00 E6 D6 02 00 37 02 04 01",
        buffer = "32 00 00 00 00 00 00 E0 3F 00 00 00 00 00 00 E8 3F 71 01 00 00 00 33 00 00 00 00 00 00 F4 3F 00 " +
            "00 00 00 00 00 F8 3F 00 00 00 00 00 00 FC 3F 71 02 00 00 00",
        head = 4,
        tail = 5,
    ),
    // Module factory hasm 577983 (abs 0x523575); buffer 10441 (abs 0x3476ad).
    "3.124.0" to SpeedListData(
        instruction = "37 02 03 01 06 01 07 00 07 00 C9 28 37 02 04 01",
        buffer = "32 00 00 00 00 00 00 E0 3F 00 00 00 00 00 00 E8 3F 71 01 00 00 00 33 00 00 00 00 00 " +
            "00 F4 3F 00 00 00 00 00 00 F8 3F 00 00 00 00 00 00 FC 3F 71 02 00 00 00",
        head = 4,
        tail = 5,
    ),
)

@Suppress("unused")
val playbackSpeedsPatch = patch(
    name = "Playback speeds",
    description = "패치 설정에서 플레이어 재생 속도 메뉴에 넣을 배속을 0.25배속부터 3배속 사이에서 고를 수 있게 합니다. " +
        "재생 속도를 바꿀 수 없는 에피소드에는 적용되지 않습니다. " +
        "패치한 내용이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(runtimeBundlePatch, patchSettingsPatch)

    execute {
        val version = packageMetadata.versionName
        val data = SPEED_LIST_DATA[version]
            ?: throw PatchException("No Playback speeds bundle data for version $version")

        // Replacements here are the app's own bytes; the extension writes the saved list at start-up.
        registerRuntimeBundleEdits(PLAYBACK_SPEEDS_SETTING, setOf(data.instruction to data.instruction), "insn:6,8")
        registerRuntimeBundleEdits(
            PLAYBACK_SPEEDS_SETTING,
            setOf(data.buffer to data.buffer),
            "buffer:${data.head},${data.tail}",
        )
        registerAppliedPatch("Playback speeds")
    }
}

/** Patch settings key and runtime bundle group (PlaybackSpeeds.GROUP in the extension). */
private const val PLAYBACK_SPEEDS_SETTING = "playback_speeds"
