package app.laftel.patches.interaction.speed

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.bundle.registerRuntimeBundleEdits
import app.laftel.patches.shared.misc.bundle.runtimeBundlePatch
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.laftel.patches.shared.misc.player.playerOverlayPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.formatter.DexFormatter
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "Lapp/laftel/extension/player/SpeedBoost;"
private const val LONG_PRESS_ACCESS = "Lapp/laftel/extension/player/LongPressAccess;"

/**
 * Hold-to-speed-up gesture of the episode player (`useSpeedBoostGesture`, module `useVideoGestures`):
 * `Gesture.LongPress().minDuration(<env 4>)`, and on start `setRate({rate: <env 5>})` while the
 * episode allows speed control and the video is playing. The module factory stores the constants:
 * `LoadConstInt r0, 500; StoreNPToEnvironment r3, 4, r0; LoadConstUInt8 r0, 2;
 * StoreNPToEnvironment r3, 5, r0`. The extension (SpeedBoost) rewrites the int32 duration
 * (offset 2) or the uint8 rate (offset 12).
 *
 * [label]: storage of the "2배" indicator string (UTF-16, code units at offset 2..5), with the
 * preceding code unit of the previous string for uniqueness. The Loop (shorts) indicator shows
 * the same string; its own boost (SHORTS_BOOST_SPEED) is not changed.
 *
 * Re-derive for every release. Evidence: docs/analysis/findings/2026-12-15-playback-speed.md.
 */
private class BoostData(val window: String, val label: String)

private val BOOST_DATA: Map<String, BoostData> = mapOf(
    "3.126.0" to BoostData(
        // Module factory #5310, abs 0x51ceca.
        window = "8C 00 F4 01 00 00 39 03 04 00 8B 00 02 39 03 05 00",
        // String s22958 "2배" at abs 0x3118bc.
        label = "2E 00 32 00 30 BC 32 00 84 BD",
    ),
    "3.124.0" to BoostData(
        // Module factory hasm 579784, abs 0x5254fc.
        window = "8C 00 F4 01 00 00 39 03 04 00 8B 00 02 39 03 05 00",
        // String s22931 "2배" at abs 0x32288e.
        label = "2E 00 32 00 30 BC 32 00 84 BD",
    ),
)

/** Patch settings key and runtime bundle group (SpeedBoost.GROUP in the extension). */
private const val SPEED_BOOST_SETTING = "speed_boost"

@Suppress("unused")
val longPressSpeedPatch = patch(
    name = "Long press speed",
    description = "플레이어를 길게 눌러 빨리 재생하는 기능의 배속을 패치 설정에서 바꾸거나 기능을 끌 수 있게 하고, " +
        "가로 전체 화면 플레이어에 이 기능을 켜고 끄는 스위치를 추가합니다. " +
        "재생 속도를 바꿀 수 없는 에피소드에는 적용되지 않습니다. " +
        "패치한 내용이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch, runtimeBundlePatch, patchSettingsPatch, playerOverlayPatch)

    execute {
        val version = packageMetadata.versionName
        val data = BOOST_DATA[version]
            ?: throw PatchException("No Long press speed bundle data for version $version")

        // Replacements here are the app's own bytes; the extension writes the saved value at start-up.
        registerRuntimeBundleEdits(SPEED_BOOST_SETTING, setOf(data.window to data.window), "window:2,12")
        registerRuntimeBundleEdits(SPEED_BOOST_SETTING, setOf(data.label to data.label), "label:2")

        // A fractional boost reaches the player as a sentinel rate; map it back before it is applied.
        PlaybackConfigGetPlaybackRateFingerprint.let {
            val returnIndex = it.instructionMatches.last().index
            val register = it.method.getInstruction<OneRegisterInstruction>(returnIndex).registerA
            it.method.addInstructions(
                returnIndex,
                """
                    invoke-static/range { v$register .. v${register + 1} }, $EXTENSION_CLASS->remapRate(D)D
                    move-result-wide v$register
                """,
            )
        }

        // In-player switch. The bundle edit gives this gesture a marker duration (SpeedBoost.MARKER_MS);
        // the gesture handler's setConfig reports the handler and the value it stored, and the
        // extension replaces the marker with the switch's duration through LongPressAccess.
        LongPressGestureSetConfigFingerprint.let {
            val method = it.method
            val storeIndex = it.instructionMatches.last().index
            val store = method.getInstruction<Instruction>(storeIndex)
            if (store.opcode != Opcode.IPUT_WIDE) throw PatchException("Long press setConfig: no iput-wide")
            val field = store.getReference<FieldReference>()
                ?: throw PatchException("Long press setConfig: no field reference")
            if (field.type != "J") throw PatchException("Long press setConfig: unexpected field $field")
            val value = (store as TwoRegisterInstruction).registerA
            val handler = store.registerB
            // The int-to-long just before writes the value register.
            val widen = method.getInstruction<TwoRegisterInstruction>(storeIndex - 1)
            if (widen.registerA != value || value + 1 > 15 || handler > 15) {
                throw PatchException("Long press setConfig: unexpected registers v$value, v$handler")
            }

            mutableClassDefBy(field.definingClass).addPatchInterface(
                LONG_PRESS_ACCESS,
                "patch_setMinDurationMs",
                """
                    iput-wide p1, p0, ${DexFormatter.INSTANCE.getFieldDescriptor(field)}
                    return-void
                """,
            )
            method.addInstruction(
                storeIndex + 1,
                "invoke-static { v$handler, v$value, v${value + 1} }, " +
                    "$EXTENSION_CLASS->onLongPressConfigured(Ljava/lang/Object;J)V",
            )
        }

        registerAppliedPatch("Long press speed")
    }
}
