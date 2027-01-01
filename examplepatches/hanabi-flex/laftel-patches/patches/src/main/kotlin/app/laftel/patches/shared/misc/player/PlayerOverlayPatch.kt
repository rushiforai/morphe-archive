package app.laftel.patches.shared.misc.player

import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.formatter.DexFormatter

private const val OVERLAY_CLASS = "Lapp/laftel/extension/player/PlayerOverlay;"
private const val PLAYER_ACCESS = "Lapp/laftel/extension/player/PlayerAccess;"

/**
 * Internal patch: native buttons over the episode player's controls.
 *
 * 1. `LaftelPlayerView` implements the extension's `PlayerAccess` (position, duration, seek,
 *    playback rate, quality, and the OS media controls and picture-in-picture flags as JS set them),
 *    so the extension needs neither reflection nor obfuscated Media3 names.
 * 2. Its constructor registers each player view with `PlayerOverlay`, which adds a transparent
 *    layer over the activity content and follows the JS controller's visibility.
 *
 * Feature patches (Seek buttons, …) depend on this and register their name; the extension shows
 * only the buttons of applied patches.
 * Evidence: docs/analysis/findings/2026-12-15-player-controls-feasibility.md §8.
 */
internal val playerOverlayPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        val playerClass = LaftelPlayerViewConstructorFingerprint.classDef

        // Copy `((Impl) this.player).<call>()` from emitProgress for position and duration.
        val progress = LaftelPlayerViewEmitProgressFingerprint
        val matches = progress.instructionMatches
        val method = progress.method
        val playerField = method.getInstruction<Instruction>(matches[1].index).getReference<FieldReference>()
            ?: throw PatchException("emitProgress: no player field reference")
        val playerType = method.getInstruction<Instruction>(matches[2].index).getReference<TypeReference>()
            ?: throw PatchException("emitProgress: no player cast")
        val fieldSmali = DexFormatter.INSTANCE.getFieldDescriptor(playerField)

        // The call must be on the value just read from `player` and cast: iget-object vX; check-cast vX; invoke {vX}.
        fun requireCallOnPlayer(callIndex: Int) {
            val read = method.getInstruction<Instruction>(callIndex - 2)
            val cast = method.getInstruction<Instruction>(callIndex - 1)
            val call = method.getInstruction<FiveRegisterInstruction>(callIndex)
            val register = (read as? TwoRegisterInstruction)?.registerA
            val linked = read.opcode == Opcode.IGET_OBJECT &&
                read.getReference<FieldReference>()?.let { DexFormatter.INSTANCE.getFieldDescriptor(it) } == fieldSmali &&
                cast.opcode == Opcode.CHECK_CAST &&
                cast.getReference<TypeReference>()?.type == playerType.type &&
                (cast as OneRegisterInstruction).registerA == register &&
                call.registerCount == 1 && call.registerC == register
            if (!linked) throw PatchException("emitProgress: call at $callIndex is not on the player field")
        }
        requireCallOnPlayer(matches[0].index)
        requireCallOnPlayer(matches[3].index)
        // The position result is what Math.max(0, position) takes.
        val positionResult = method.getInstruction<OneRegisterInstruction>(matches[4].index).registerA
        val max = method.getInstruction<FiveRegisterInstruction>(matches[5].index)
        if (max.registerCount != 4 || (max.registerC != positionResult && max.registerE != positionResult)) {
            throw PatchException("emitProgress: position is not passed to Math.max")
        }

        fun getter(index: Int): String {
            val instruction = method.getInstruction<Instruction>(index)
            val call = instruction.getReference<MethodReference>()
                ?: throw PatchException("emitProgress: no call at $index")
            if (call.returnType != "J" || call.parameterTypes.isNotEmpty() || call.definingClass != playerType.type) {
                throw PatchException("emitProgress: unexpected call $call")
            }
            val invoke = when (instruction.opcode) {
                Opcode.INVOKE_VIRTUAL -> "invoke-virtual"
                Opcode.INVOKE_INTERFACE -> "invoke-interface"
                else -> throw PatchException("emitProgress: unexpected opcode ${instruction.opcode}")
            }
            return """
                iget-object v0, p0, $fieldSmali
                check-cast v0, ${playerType.type}
                $invoke { v0 }, ${DexFormatter.INSTANCE.getMethodDescriptor(call)}
                move-result-wide v0
                return-wide v0
            """
        }

        playerClass.addPatchInterface(PLAYER_ACCESS, "patch_getPositionMs", getter(matches[3].index))
        playerClass.addPatchInterface(PLAYER_ACCESS, "patch_getDurationMs", getter(matches[0].index))

        val seekTo = LaftelPlayerViewSeekToFingerprint.originalMethod
        playerClass.addPatchInterface(
            PLAYER_ACCESS,
            "patch_seekToMs",
            """
                invoke-virtual { p0, p1, p2 }, ${DexFormatter.INSTANCE.getMethodDescriptor(seekTo)}
                return-void
            """,
        )

        // Rate and quality as JS last set them: `this.playbackConfig.getPlaybackRate()` / `.getQuality()`.
        val config = LaftelPlayerViewSetPlaybackConfigFingerprint
        val configMethod = config.method
        val configField = configMethod.getInstruction<Instruction>(config.instructionMatches[0].index)
            .getReference<FieldReference>() ?: throw PatchException("setPlaybackConfig: no playbackConfig field")
        val rateGetter = configMethod.getInstruction<Instruction>(config.instructionMatches[1].index)
            .getReference<MethodReference>() ?: throw PatchException("setPlaybackConfig: no getPlaybackRate call")
        val configFieldSmali = DexFormatter.INSTANCE.getFieldDescriptor(configField)
        playerClass.addPatchInterface(
            PLAYER_ACCESS,
            "patch_getPlaybackRate",
            """
                iget-object v0, p0, $configFieldSmali
                invoke-virtual { v0 }, ${DexFormatter.INSTANCE.getMethodDescriptor(rateGetter)}
                move-result-wide v0
                return-wide v0
            """,
        )
        playerClass.addPatchInterface(
            PLAYER_ACCESS,
            "patch_getQuality",
            """
                iget-object v0, p0, $configFieldSmali
                invoke-virtual { v0 }, ${DexFormatter.INSTANCE.getMethodDescriptor(PlaybackConfigGetQualityFingerprint.originalMethod)}
                move-result-object v0
                return-object v0
            """,
        )

        // Whether JS left the OS media controls on: false only on the premiere and live TV players.
        playerClass.addPatchInterface(
            PLAYER_ACCESS,
            "patch_hasOsMediaControls",
            """
                iget-object v0, p0, $configFieldSmali
                invoke-virtual { v0 }, ${DexFormatter.INSTANCE.getMethodDescriptor(PlaybackConfigGetOsMediaControlsFingerprint.originalMethod)}
                move-result v0
                return v0
            """,
        )

        // Read only: tells live TV (on) from the premiere (off), which both have no OS media controls.
        playerClass.addPatchInterface(
            PLAYER_ACCESS,
            "patch_isPipEnabled",
            """
                iget-object v0, p0, $configFieldSmali
                invoke-virtual { v0 }, ${DexFormatter.INSTANCE.getMethodDescriptor(PlaybackConfigGetPipEnabledFingerprint.originalMethod)}
                move-result v0
                return v0
            """,
        )

        LaftelPlayerViewConstructorFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_VOID)).forEach { index ->
                addInstruction(
                    index,
                    "invoke-static/range { p0 .. p0 }, $OVERLAY_CLASS->onPlayerCreated(Ljava/lang/Object;)V",
                )
            }
        }
    }
}
