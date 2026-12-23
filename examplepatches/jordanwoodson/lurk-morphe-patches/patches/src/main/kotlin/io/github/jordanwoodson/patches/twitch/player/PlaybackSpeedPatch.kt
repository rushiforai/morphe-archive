package io.github.jordanwoodson.patches.twitch.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.replaceInstruction
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val SPEED = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchSpeed;"

/**
 * Lets TwitchSpeed choose the speed a past broadcast starts at and hear the one picked in the player's options.
 * Shared by Default playback speed and Remember playback speed.
 */
internal val playbackSpeedPatch = bytecodePatch(
    description = "Lets the Twitch patches choose the playback speed of past broadcasts.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // The theatre's player configuration (quality, playbackRate, captions) is made with 1x in two places: when a
        // theatre opens, and when the player changes to audio or chat only.
        val configuration = TheatreConfigurationFingerprint.twitchMatch("theatre configuration").classDef.type
        val normal = listOf(
            literal(0x3f800000), // 1.0f
            methodCall(definingClass = configuration, name = "<init>", location = MatchAfterImmediately()),
        )
        listOf(
            Fingerprint(name = "<init>", returnType = "V", strings = listOf("video_cc"), filters = normal)
                .twitchMatch("theatre configuration start"),
            Fingerprint(returnType = "V", parameters = listOf("L"), strings = listOf("video_cc"), filters = normal)
                .twitchMatch("theatre configuration reset"),
        ).forEach { match ->
            val (one, create) = match.instructionMatches
            val register = (one.instruction as OneRegisterInstruction).registerA
            // (this, quality, speed, captions)
            if ((create.instruction as FiveRegisterInstruction).registerE != register) {
                throw PatchException("Twitch: the player configuration's 1.0 is not its speed")
            }
            match.method.requireNotBranchTarget(one.index + 1, "theatre configuration")
            match.method.replaceInstruction(one.index, invokeStatic("$SPEED->startSpeed()F"))
            match.method.addInstructions(one.index + 1, "move-result v$register")
        }

        // The video presenter following the configuration's speed. It ends a hold for 2x first, which tells it from
        // the handler that puts the speed back after one.
        val follow = VodSpeedFingerprint.twitchMatch("VOD speed")
        val call = follow.instructionMatches.last()
        val speed = (call.instruction as FiveRegisterInstruction).registerD
        follow.method.requireNotBranchTarget(call.index, "VOD speed")
        follow.method.addInstructions(call.index, invokeStatic("$SPEED->onSpeed(Ljava/lang/Float;)V", speed))
    }
}

@Suppress("unused")
val defaultPlaybackSpeedPatch = bytecodePatch(
    name = "Default playback speed",
    description = "Sets the speed past broadcasts start at.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, playbackSpeedPatch)

    execute {
        // Values are the speed in hundredths, and only speeds Twitch's own list has.
        twitchSettings.add(ChoiceSetting("default_speed", "Default playback speed",
            "The speed past broadcasts start at. A speed you pick in the player is for that video only, unless " +
                "Remember playback speed is on. Live streams and clips stay at 1x.",
            Section.PLAYBACK, default = "0",
            choices = listOf("1x (Twitch's)" to "0", "0.5x" to "50", "0.75x" to "75", "1.25x" to "125",
                "1.5x" to "150", "1.75x" to "175", "2x" to "200")))
    }
}

@Suppress("unused")
val rememberPlaybackSpeedPatch = bytecodePatch(
    name = "Remember playback speed",
    description = "Starts past broadcasts at the speed you last picked, also after an app restart.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, playbackSpeedPatch)

    execute {
        twitchSettings.add(SwitchSetting("remember_speed", "Remember playback speed",
            "Keep the speed you last picked for every past broadcast, also after a restart. Live streams and clips " +
                "stay at 1x.",
            Section.PLAYBACK, default = false))
    }
}
