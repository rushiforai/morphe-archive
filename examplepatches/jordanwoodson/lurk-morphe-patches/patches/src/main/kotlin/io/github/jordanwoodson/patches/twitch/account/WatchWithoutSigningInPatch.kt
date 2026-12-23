package io.github.jordanwoodson.patches.twitch.account

import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val KEY = "watch_without_login"
private const val PRIVACY = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchPrivacy;"

@Suppress("unused")
val watchWithoutSigningInPatch = bytecodePatch(
    name = "Watch without signing in",
    description = "Skips the login screen so you can watch streams and read chat as a guest.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)
    execute {
        val authToken = AccountAuthTokenFingerprint.twitchMatch("account auth token")
        val isSignedIn = authToken.classDef.methods.singleOrNull { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@singleOrNull false
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                instructions.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Ltv/twitch/android/models/Tuid;" && ref.name == "isUnset" } == true } &&
                instructions.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == authToken.method.toString() }
        } ?: throw PatchException("Twitch: no unique signed-in getter on the account store")

        // The two places that send a signed-out launch to the Log In screen: the intent router (every
        // destination but the Family Center) and the main screen's navigation controller. Each one's signed-in
        // test passes through TwitchPrivacy, which answers yes while the switch is on so the main screen opens
        // in signed-out browsing mode. The legacy Eppo logged-out experiment was removed in 32.4.0.
        listOf(
            IntentRouterDestinationFingerprint to "intent router destination",
            NavigationControllerStartFingerprint to "navigation controller start",
        ).forEach { (fingerprint, what) ->
            fingerprint.twitchMatch(what).method.apply {
                val code = implementation!!.instructions
                val call = code.indices.singleOrNull { index ->
                    ((code[index] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == isSignedIn.toString()
                } ?: throw PatchException("Twitch: the $what has no single signed-in test")
                val result = code[call + 1]
                val test = code[call + 2]
                if (result.opcode != Opcode.MOVE_RESULT || (test.opcode != Opcode.IF_NEZ && test.opcode != Opcode.IF_EQZ) ||
                    (test as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA) {
                    throw PatchException("Twitch: unexpected signed-in test in the $what")
                }
                val register = result.registerA
                addInstructions(call + 2, """
                    invoke-static/range { v$register .. v$register }, $PRIVACY->opensMainScreen(Z)Z
                    move-result v$register
                """)
            }
        }

        // Home for a guest: on a phone Twitch picks its React Native Home, which only asks to log in.
        val home = HomeDestinationFingerprint.twitchMatch("home destination")
        home.method.apply {
            val chosen = home.instructionMatches.first().index + 1
            val register = getInstruction<OneRegisterInstruction>(chosen).also {
                if (it.opcode != Opcode.MOVE_RESULT) throw PatchException("Twitch: the Home choice is not read")
            }.registerA
            addInstructions(chosen + 1, """
                invoke-static/range { v$register .. v$register }, $PRIVACY->opensReactHome(Z)Z
                move-result v$register
            """)
        }

        twitchSettings.add(SwitchSetting(KEY, "Watch without signing in",
            "Skip the Log In / Sign Up screen while signed out. Account actions still ask you to sign in.",
            Section.PRIVACY, restart = true, keepWhenPaused = true))
    }
}
