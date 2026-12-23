package io.github.jordanwoodson.patches.twitch.raids

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.shared.invoke
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.settings.isEnabled
import io.github.jordanwoodson.patches.shared.thisRegister
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructionsIfEnabled
import io.github.jordanwoodson.patches.twitch.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchHermes
import io.github.jordanwoodson.patches.twitch.shared.twitchHermesPatch
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

/**
 * Twitch joins a viewer to every raid its channel announces, and takes along whoever is still joined when it starts.
 * With the switch on nobody is joined by Twitch itself: the raid's message offers Join instead of Leave.
 */
@Suppress("unused")
val stopRaidRedirectsPatch = bytecodePatch(
    name = "Stop raid redirects",
    description = "Stops Twitch from switching channels by itself when a channel raids another.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, twitchHermesPatch)

    execute {
        // The classic theatre: joins if it hasn't yet, then draws the raid's message.
        val presenter = RaidPresenterFingerprint.twitchMatch("raid presenter").originalClassDef.type
        val join = raidAutoJoin(presenter).twitchMatch("raid automatic join").method
        val draw = join.implementation!!.instructions.toList().dropLast(1).last()
            .let { (it as? ReferenceInstruction)?.reference as? MethodReference }
        if (draw?.definingClass != presenter || draw.returnType != "V" || draw.parameterTypes.isNotEmpty()) {
            throw PatchException("Twitch: a raid's message is no longer drawn after joining it")
        }
        join.addInstructionsIfEnabled(STAY_ON_RAID, invoke("invoke-virtual", draw.toString(), join.thisRegister()) + "\nreturn-void")

        // The vertical theatre: the same, but its state is joined from the start, before any raid.
        val model = VerticalRaidsFingerprint.twitchMatch("vertical raid model").originalClassDef.type
        verticalRaidAutoJoin(model).twitchMatch("vertical raid automatic join").method
            .addInstructionsIfEnabled(STAY_ON_RAID, "return-void")
        val start = verticalRaidStart(model).twitchMatch("vertical raid state")
        val joined = start.instructionMatches.single()
        val state = joined.getInstruction<OneRegisterInstruction>().registerA
        val field = joined.getInstruction<ReferenceInstruction>().reference as FieldReference
        if (classDefBy(field.definingClass).fields.none { it.name == "NOT_JOINED" && it.type == field.type }) {
            throw PatchException("Twitch: the vertical raid state has no NOT_JOINED")
        }
        // The next instruction puts a constant in a register, which is free until then.
        val next = start.method.getInstruction(joined.index + 1)
        val free = (next as? OneRegisterInstruction)?.registerA
        if (next.opcode != Opcode.CONST_4 || free == null || free == state) throw PatchException("Twitch: the vertical raid state changed")
        start.method.requireNotBranchTarget(joined.index + 1, "vertical raid state")
        start.method.addInstructionsWithLabels(
            joined.index + 1,
            isEnabled(STAY_ON_RAID, "v$free") + """
                if-eqz v$free, :joined
                sget-object v$state, ${field.definingClass}->NOT_JOINED:${field.type}
            """,
            ExternalLabel("joined", next),
        )

        twitchHermes.staysUnlessJoined()

        twitchSettings.add(SwitchSetting(STAY_ON_RAID, "Stop raid redirects",
            "You stay when a channel raids another. Tap Join on the raid's message to go along.",
            Section.INTERFACE, default = false, restart = true))
    }
}
