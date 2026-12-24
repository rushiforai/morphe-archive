package io.github.jordanwoodson.patches.twitch.theatre

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import io.github.jordanwoodson.patches.twitch.shared.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.twitch.emotes.hookFollowerEmotes
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val PACKAGE = "Ltv/twitch/android/feature/discovery/feed/rn/theatre/"

// Decides whether a live channel opens in the React Native "Ultralight" theatre (Route) or the native one
// (any Refuse value). Both callers only compare the result with Route.
private object TheatreRouteDecisionFingerprint : Fingerprint(
    definingClass = "${PACKAGE}RNTheatreRouteDecisionKt;",
    name = "rnTheatreRouteDecision",
    returnType = "${PACKAGE}RNTheatreRouteDecision;",
)

@Suppress("unused")
val useNativePlayerPatch = bytecodePatch(
    name = "Use native player",
    description = "Opens live channels in Twitch's native player.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)
    execute {
        // Where Twitch has decided on the React Native theatre (its last answer, Route), the switch turns that into
        // a refusal. Asking there and not before tells when it was the switch that opened the native one.
        TheatreRouteDecisionFingerprint.twitchMatch("React Native theatre route decision").method.apply {
            val decision = returnType
            val route = implementation!!.instructions.withIndex().singleOrNull { (_, instruction) ->
                ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                    it.definingClass == decision && it.name == "Route"
                } == true
            }?.index ?: throw PatchException("Twitch: the route decision has no single Route answer")
            val answer = getInstruction<OneRegisterInstruction>(route).registerA
            val returned = getInstruction(route + 1)
            if (returned.opcode != Opcode.RETURN_OBJECT || (returned as OneRegisterInstruction).registerA != answer) {
                throw PatchException("Twitch: the route decision does not return Route at once")
            }
            // Nothing is read after the answer, so the register of the second parameter (the channel) is free.
            val chosen = parameterRegister(1).also { if (it == answer) throw PatchException("Twitch: no free register at Route") }
            addInstructionsWithLabels(route + 1, """
                ${invokeStatic("Lio/github/jordanwoodson/extension/shared/twitch/TwitchPlayback;->routeToReactNative()Z")}
                move-result v$chosen
                if-nez v$chosen, :route
                sget-object v$answer, $decision->RefuseNotLiveChannel:$decision
                :route
                nop
            """)
        }
        // The native theatre's emote picker keeps follower emotes locked for some followers; the other player's doesn't.
        hookFollowerEmotes()
        twitchSettings.add(SwitchSetting("native_player", "Use native player",
            "Open live channels in the native player, which most Lurk patches act on.", Section.PLAYBACK))
    }
}
