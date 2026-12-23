package io.github.jordanwoodson.patches.kick.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import io.github.jordanwoodson.patches.kick.player.ApplyMaxResolutionFingerprint
import io.github.jordanwoodson.patches.kick.player.ApplyStartupMaxHeightFingerprint
import io.github.jordanwoodson.patches.kick.player.EXO_PLAYER
import io.github.jordanwoodson.patches.kick.player.GetMaxResolutionFingerprint
import io.github.jordanwoodson.patches.kick.player.MEDIA3_PLAYER
import io.github.jordanwoodson.patches.kick.player.PlayerCloseFingerprint
import io.github.jordanwoodson.patches.kick.player.PlayerPrepareFingerprint
import io.github.jordanwoodson.patches.kick.player.TRACK_SELECTION_BUILDER
import io.github.jordanwoodson.patches.kick.player.VIDEO_PLAYER
import io.github.jordanwoodson.patches.kick.player.VIDEO_SIZE
import io.github.jordanwoodson.patches.kick.player.kickSpeedPatch
import io.github.jordanwoodson.patches.kick.player.onPlaybackState
import io.github.jordanwoodson.patches.kick.player.onPositionJump
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.kick.shared.HermesOp.CALL1
import io.github.jordanwoodson.patches.kick.shared.HermesOp.EQ
import io.github.jordanwoodson.patches.kick.shared.HermesOp.JMP_FALSE
import io.github.jordanwoodson.patches.kick.shared.HermesOp.JMP_TRUE
import io.github.jordanwoodson.patches.kick.shared.HermesOp.LOAD_CONST_UNDEFINED
import io.github.jordanwoodson.patches.kick.shared.HermesOp.MOV
import io.github.jordanwoodson.patches.kick.shared.OTA_UPDATES_OFF
import io.github.jordanwoodson.patches.kick.shared.kickHermes
import io.github.jordanwoodson.patches.kick.shared.kickHermesPatch
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "pin_quality"

@Suppress("unused")
val keepQualityPatch = bytecodePatch(
    name = "Keep the chosen quality",
    description = "Plays the quality you pick in the player instead of anything up to it, also in the next streams." +
        OTA_UPDATES_OFF,
) {
    compatibleWith(COMPATIBILITY_KICK)
    // kickSpeedPatch fills the bridge that names the player.
    dependsOn(kickHermesPatch, qualityCeilingPatch, kickSpeedPatch)

    execute {
        PlayerPrepareFingerprint.kickMatch("player prepare").method.apply {
            addInstructions(0, invokeStatic("$KICK_QUALITY->onLoad(Ljava/lang/Object;)V", parameterRegister(0)))
        }
        PlayerCloseFingerprint.kickMatch("player close").method.apply {
            addInstructions(0, invokeStatic("$KICK_QUALITY->onClose(Ljava/lang/Object;)V", parameterRegister(0)))
        }
        onPlaybackState("$KICK_QUALITY->onPlaybackState(Ljava/lang/Object;I)V")
        onPositionJump("$KICK_QUALITY->onSeek(Ljava/lang/Object;)V")
        constrain(ApplyMaxResolutionFingerprint, "player ceiling")
        constrain(ApplyStartupMaxHeightFingerprint, "player startup ceiling")

        returnPicked()
        qualityMenu()

        bridge(KICK_QUALITY, "exoPlayer", """
            check-cast p0, $VIDEO_PLAYER
            invoke-virtual { p0 }, $VIDEO_PLAYER->getPlayer()$EXO_PLAYER
            move-result-object p0
            return-object p0
        """)
        bridge(KICK_QUALITY, "playing", """
            check-cast p0, $VIDEO_PLAYER
            invoke-virtual { p0 }, $VIDEO_PLAYER->getPlayer()$EXO_PLAYER
            move-result-object p0
            invoke-interface { p0 }, $MEDIA3_PLAYER->getPlayWhenReady()Z
            move-result p0
            return p0
        """)
        bridge(KICK_QUALITY, "setMaxResolution", """
            check-cast p0, $VIDEO_PLAYER
            check-cast p1, $VIDEO_SIZE
            invoke-virtual { p0, p1 }, $VIDEO_PLAYER->setMaxResolution($VIDEO_SIZE)V
            return-void
        """)
        bridge(KICK_QUALITY, "setMinVideoSize", """
            check-cast p0, $TRACK_SELECTION_BUILDER
            invoke-virtual { p0, p1, p2 }, $TRACK_SELECTION_BUILDER->setMinVideoSize(II)$TRACK_SELECTION_BUILDER
            return-void
        """)

        kickSettings.add(
            SwitchSetting(
                KEY,
                "Keep the chosen quality",
                "A quality you pick in the player stays, also in the next streams and videos, until you pick Auto. " +
                    "While your connection can't keep up, it goes lower.",
                Section.PLAYBACK,
                default = false,
                restart = true,
            ),
        )
    }
}

/**
 * `builder.build()` with a new ceiling, and `player.setTrackSelectionParameters(it)` right after: the smallest video size
 * goes into the builder just before. The ExoPlayer is in the register of that call by then, as R8 loads it first.
 */
private fun BytecodePatchContext.constrain(fingerprint: Fingerprint, what: String) {
    fingerprint.kickMatch(what).method.apply {
        val code = implementation!!.instructions.toList()
        fun Instruction?.calls(owner: String, name: String) =
            ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let { it.definingClass == owner && it.name == name } == true
        val at = code.indices.singleOrNull { code[it].calls(TRACK_SELECTION_BUILDER, "build") }
            ?: throw PatchException("Kick: the $what no longer builds its parameters once")
        val builder = (code[at] as FiveRegisterInstruction).registerC
        val set = code.getOrNull(at + 2)
        if (!set.calls(EXO_PLAYER, "setTrackSelectionParameters")) {
            throw PatchException("Kick: the $what no longer sets its parameters right after building them")
        }
        val player = (set as FiveRegisterInstruction).registerC
        if (player == builder || (code[at - 1] as? OneRegisterInstruction)?.registerA != player) {
            throw PatchException("Kick: the $what no longer loads the player before building its parameters")
        }
        addInstructions(at, invokeStatic("$KICK_QUALITY->constrain(Ljava/lang/Object;Ljava/lang/Object;)V", player, builder))
    }
}

/**
 * `return maxResolution`, for React Native alone (Kick's own code reads the field), becomes
 * `return KickQuality.picked(this, maxResolution)`. R8 left the getter no register but the player's own, so it is made
 * again with one more.
 */
private fun BytecodePatchContext.returnPicked() {
    val getter = GetMaxResolutionFingerprint.kickMatch("player maxResolution getter").method
    val code = getter.implementation!!.instructions.toList()
    val field = "$VIDEO_PLAYER->maxResolution:$VIDEO_SIZE"
    if (code.map { it.opcode } != listOf(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT) ||
        (code[0] as ReferenceInstruction).reference.toString() != field
    ) {
        throw PatchException("Kick: the player's maxResolution getter changed")
    }
    val methods = mutableClassDefBy(VIDEO_PLAYER).methods
    if (!methods.remove(getter)) throw PatchException("Kick: the player has no maxResolution getter")
    methods.add(
        ImmutableMethod(
            getter.definingClass, getter.name, getter.parameters, getter.returnType, getter.accessFlags,
            getter.annotations, getter.hiddenApiRestrictions, MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(0, """
                iget-object v0, p0, $field
                invoke-static { p0, v0 }, $KICK_QUALITY->picked(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $VIDEO_SIZE
                return-object v0
            """)
        },
    )
}

/**
 * Kick's quality menu ticks `store.getState()?.userSelectedMaxResolution?.height ?? null`, which only a pick in the
 * running app sets. It becomes `store.getState()?.instance?.maxResolution?.height ?? null`: instance is the player,
 * whose maxResolution [returnPicked] answers. Kick tests each step with `== null`, a register and a jump; a jump on the
 * value itself is shorter, which makes room for the extra read. The result is undefined from the start here, so the
 * jumps don't set it again, and both reads share the replaced one's cache slot: the store's state and the player are
 * never the same kind of object.
 */
private fun qualityMenu() {
    fun code(vararg bytes: Int) = ByteArray(bytes.size) { bytes[it].toByte() }
    fun read(result: Int, from: Int, cache: Int, property: String) = kickHermes.getById(result, from, cache, property)
    val selected = kickHermes.functionUsing(
        "quality menu selection", reads = listOf("getState", "userSelectedMaxResolution", "height"),
    )
    val state = code(EQ, 2, 5, 1) + code(LOAD_CONST_UNDEFINED, 3) + code(JMP_TRUE, 0x2a, 2) +
        read(4, 5, 0, "getState") + code(CALL1, 4, 4, 5)
    kickHermes.replace(
        selected, KEY,
        state + code(EQ, 2, 4, 1) + code(LOAD_CONST_UNDEFINED, 3) + code(JMP_TRUE, 0x17, 2) +
            read(4, 4, 1, "userSelectedMaxResolution") +
            code(EQ, 2, 4, 1) + code(LOAD_CONST_UNDEFINED, 3) + code(JMP_TRUE, 0x08, 2),
        state + code(JMP_FALSE, 0x1d, 4) + read(4, 4, 1, "instance") +
            code(JMP_FALSE, 0x14, 4) + read(4, 4, 1, "maxResolution") +
            code(JMP_FALSE, 0x0b, 4) + code(MOV, 3, 3),
        defaultEnabled = false,
    )
}
