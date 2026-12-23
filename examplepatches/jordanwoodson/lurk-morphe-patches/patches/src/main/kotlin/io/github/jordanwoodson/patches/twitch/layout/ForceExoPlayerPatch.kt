package io.github.jordanwoodson.patches.twitch.layout

import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

@Suppress("unused")
val forceExoPlayerPatch = bytecodePatch(
    name = "Force ExoPlayer",
    description = "Uses ExoPlayer for supported streams and videos in the native player.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)
    execute {
        // PlayerConfiguration(crashReporterUtil, forceExoPlayer, contentFormat): its backend getter returns
        // IVS for encrypted streams, ExoPlayer when forced, and IVS for every content format otherwise.
        val configuration = PlayerConfigurationFingerprint.twitchMatch("player configuration").classDef
        val constructor = configuration.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.size == 3 && it.parameterTypes[1].toString() == "Z"
        } ?: throw PatchException("Twitch: no player configuration constructor")
        val format = constructor.parameterTypes[2].toString()
        constructor.addInstructions(0, """
            invoke-static/range { p2 .. p3 }, $LAYOUT_CLASS->forceExoPlayer(ZLjava/lang/Enum;)Z
            move-result p2
        """)
        if (!format.startsWith("L")) throw PatchException("Twitch: content format isn't an enum: $format")

        // Without a hold-back in the playlist, ExoPlayer starts a live stream three target durations before the
        // playlist's end: 18 seconds, as Twitch announces 6 for its segments of about 2. It loads the playlist again
        // every target duration, so starting closer to live alone would leave it without segments.
        val playlist = ExoMediaPlaylistFingerprint.twitchMatch("ExoPlayer media playlist").originalClassDef.type
        val distance = Fingerprint(
            returnType = "V", parameters = listOf(playlist),
            filters = listOf(
                literal(3),
                fieldAccess(definingClass = playlist, type = "J", opcode = Opcode.IGET_WIDE, location = MatchAfterImmediately()),
                opcode(Opcode.MUL_LONG_2ADDR, MatchAfterImmediately()),
            ),
        ).twitchMatch("ExoPlayer live distance")
        val target = (distance.instructionMatches[1].instruction as ReferenceInstruction).reference as FieldReference
        distance.instructionMatches[2].let { product ->
            val register = (product.instruction as OneRegisterInstruction).registerA
            distance.method.addInstructions(product.index + 1, """
                invoke-static/range { v$register .. v${register + 1} }, $LAYOUT_CLASS->exoLiveDistance(J)J
                move-result-wide v$register
            """)
        }
        val reload = Fingerprint(
            filters = listOf(
                fieldAccess(definingClass = playlist, name = target.name, type = "J", opcode = Opcode.IGET_WIDE),
                opcode(Opcode.IF_EQ, MatchAfterImmediately()),
                literal(2),
                opcode(Opcode.DIV_LONG_2ADDR, MatchAfterImmediately()),
            ),
        ).twitchMatch("ExoPlayer live playlist reload")
        reload.instructionMatches[0].let { read ->
            val register = (read.instruction as OneRegisterInstruction).registerA
            reload.method.requireNotBranchTarget(read.index + 1, "ExoPlayer live playlist reload")
            reload.method.addInstructions(read.index + 1, """
                invoke-static/range { v$register .. v${register + 1} }, $LAYOUT_CLASS->exoPlaylistReload(J)J
                move-result-wide v$register
            """)
        }

        twitchSettings.add(SwitchSetting("force_exoplayer", "Force ExoPlayer",
            "Play live channels and videos with ExoPlayer instead of Amazon IVS. Live streams run about 10 seconds " +
                "behind. Applies to the next stream or video you open. Lurk's IVS player options don't act on ExoPlayer.",
            Section.PLAYBACK, default = false))
    }
}
