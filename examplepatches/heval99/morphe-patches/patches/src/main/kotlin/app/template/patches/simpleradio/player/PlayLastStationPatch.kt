package app.template.patches.simpleradio.player

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_SIMPLERADIO
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val PLAY_LAST_STATION = "Play last station at launch"
internal const val STARTED_FROM_ICON = "hevalStartedFromIcon"
internal const val LAUNCH_DECIDED = "hevalLaunchDecided"
internal const val ON_CREATE_HELPER = "hevalOnCreate"
internal const val ON_START_INTENT_HELPER = "hevalOnStartIntent"
internal const val DECIDE_HELPER = "hevalDecideLaunch"
internal const val PLAY_LAST_HELPER = "hevalPlayLastStation"

internal const val ONBOARDING_DUE = "willShowOnboarding"

private const val INTENT = "Landroid/content/Intent;"
private const val AUDIO_MANAGER = "Landroid/media/AudioManager;"

private fun helper(name: String, registers: Int, vararg parameters: String): MutableMethod = ImmutableMethod(
    MAIN_ACTIVITY, name, parameters.map { ImmutableMethodParameter(it, null, null) }, "V",
    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(registers),
).toMutable()

/**
 * Stock already remembers the last station and shows it, stopped, in the small player. This plays it, with the call of
 * the play button, the first time a new main screen shows, and only when that is a start from the icon.
 *
 * The intent the main screen has is no proof of that: Android hands it back when it makes the screen again from the recent
 * apps. So a start counts when the screen is new (no saved state), or when a new intent comes in: the activity is
 * singleTask, and a tap on the icon delivers one even after Android killed the app, while the recent apps do not.
 *
 * The answer holds for as long as the screen lives, also when it is rotated: Home and then the icon brings back the same
 * screen, and must not start a station that was stopped a moment ago.
 *
 * The app has no setting for mobile data, Wi-Fi or starting to play (no settings screen for playback at all).
 */
@Suppress("unused")
val playLastStationPatch = bytecodePatch(
    name = PLAY_LAST_STATION,
    description = "Plays the last station when the app starts from its icon.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SIMPLERADIO)

    execute {
        val main = MainPostResumeFingerprint.classDef
        val toggle = TogglePlayFingerprint.method
        val service = TogglePlayFingerprint.classDef
        // The toggle's own question "is this station playing or connecting?", asked first so that it can never stop one.
        val isActive = toggle.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .singleOrNull { it.definingClass == PLAYER_SERVICE && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(RADIO) }
            ?: throw PatchException("$PLAY_LAST_STATION: the play button does not ask whether the station is playing")
        val state = service.methods.singleOrNull {
            it.returnType == PLAYER_STATE && it.parameterTypes.isEmpty() && AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException("$PLAY_LAST_STATION: expected one getter of the player's state in $PLAYER_SERVICE")

        val active = service.methods.single { it.name == isActive.name && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(RADIO) }
        listOf(toggle, active, state).firstOrNull { !AccessFlags.PUBLIC.isSet(it.accessFlags) }?.let {
            throw PatchException("$PLAY_LAST_STATION: $PLAYER_SERVICE->${it.name} is not public")
        }

        // What stock knows about an onboarding or a consent form that is due.
        fun requireMethod(type: String, name: String, parameters: List<String>, returnType: String) {
            if (classDefBy(type).methods.none { it.name == name && it.returnType == returnType && it.parameterTypes.map(CharSequence::toString) == parameters && AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
                throw PatchException("$PLAY_LAST_STATION: $type has no public $name")
            }
        }
        requireMethod(MAIN_ACTIVITY, ONBOARDING_DUE, listOf(), "Z")
        requireMethod(CONSENT_PLATFORM, "getConsentInformation", listOf("Landroid/content/Context;"), CONSENT_INFORMATION)
        requireMethod(CONSENT_INFORMATION, "getConsentStatus", listOf(), "I")

        // 1. What the main screen knows about its start.
        listOf(STARTED_FROM_ICON, LAUNCH_DECIDED).forEach { name ->
            main.fields.add(
                ImmutableField(MAIN_ACTIVITY, name, "Z", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
            )
        }

        // 2. An intent of the launcher: MAIN and LAUNCHER, no link, not from the recent apps, not from a notification.
        main.methods.add(
            helper(ON_START_INTENT_HELPER, 4, INTENT).apply {
                addInstructionsChecked(
                    0,
                    """
                        const/4 v0, 0x0
                        sput-boolean v0, $MAIN_ACTIVITY->$STARTED_FROM_ICON:Z
                        if-eqz p0, :no
                        const-string v0, "android.intent.action.MAIN"
                        invoke-virtual {p0}, $INTENT->getAction()Ljava/lang/String;
                        move-result-object v1
                        invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :no
                        const-string v0, "android.intent.category.LAUNCHER"
                        invoke-virtual {p0, v0}, $INTENT->hasCategory(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :no
                        invoke-virtual {p0}, $INTENT->getData()Landroid/net/Uri;
                        move-result-object v0
                        if-nez v0, :no
                        invoke-virtual {p0}, $INTENT->getFlags()I
                        move-result v0
                        const/high16 v1, 0x100000
                        and-int/2addr v0, v1
                        if-nez v0, :no
                        const-string v0, "google.message_id"
                        invoke-virtual {p0, v0}, $INTENT->hasExtra(Ljava/lang/String;)Z
                        move-result v0
                        if-nez v0, :no
                        const-string v0, "extra_radio_id"
                        invoke-virtual {p0, v0}, $INTENT->hasExtra(Ljava/lang/String;)Z
                        move-result v0
                        if-nez v0, :no
                        const/4 v0, 0x1
                        sput-boolean v0, $MAIN_ACTIVITY->$STARTED_FROM_ICON:Z
                        :no
                        return-void
                    """,
                )
            },
        )
        main.methods.add(
            helper(ON_CREATE_HELPER, 3, MAIN_ACTIVITY, "Landroid/os/Bundle;").apply {
                addInstructionsChecked(
                    0,
                    """
                        const/4 v0, 0x0
                        if-nez p1, :restored
                        sput-boolean v0, $MAIN_ACTIVITY->$LAUNCH_DECIDED:Z
                        invoke-virtual {p0}, $MAIN_ACTIVITY->getIntent()$INTENT
                        move-result-object v0
                        :restored
                        invoke-static {v0}, $MAIN_ACTIVITY->$ON_START_INTENT_HELPER($INTENT)V
                        return-void
                    """,
                )
            },
        )

        // 3. Once per screen, whatever the answer. Behind an onboarding nothing may play, and that start is over with it.
        main.methods.add(
            helper(DECIDE_HELPER, 2, MAIN_ACTIVITY).apply {
                addInstructionsChecked(
                    0,
                    """
                        sget-boolean v0, $MAIN_ACTIVITY->$LAUNCH_DECIDED:Z
                        if-nez v0, :no
                        const/4 v0, 0x1
                        sput-boolean v0, $MAIN_ACTIVITY->$LAUNCH_DECIDED:Z
                        invoke-virtual {p0}, $MAIN_ACTIVITY->$ONBOARDING_DUE()Z
                        move-result v0
                        if-eqz v0, :keep
                        :no
                        const/4 v0, 0x0
                        sput-boolean v0, $MAIN_ACTIVITY->$STARTED_FROM_ICON:Z
                        :keep
                        return-void
                    """,
                )
            },
        )

        // 4. The play, unless a consent form is due (status 2, "required"), a call or another app's sound is on, or a station
        // already plays. The status is the one of the last start, and it is only given out after stock's own request.
        main.methods.add(
            helper(PLAY_LAST_HELPER, 4, MAIN_ACTIVITY).apply {
                addInstructionsChecked(
                    0,
                    """
                        sget-boolean v0, $MAIN_ACTIVITY->$STARTED_FROM_ICON:Z
                        if-eqz v0, :done
                        const/4 v0, 0x0
                        sput-boolean v0, $MAIN_ACTIVITY->$STARTED_FROM_ICON:Z
                        invoke-static {p0}, $CONSENT_PLATFORM->getConsentInformation(Landroid/content/Context;)$CONSENT_INFORMATION
                        move-result-object v0
                        invoke-interface {v0}, $CONSENT_INFORMATION->getConsentStatus()I
                        move-result v0
                        const/4 v1, 0x2
                        if-eq v0, v1, :done
                        const-string v0, "audio"
                        invoke-virtual {p0, v0}, $MAIN_ACTIVITY->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
                        move-result-object v0
                        check-cast v0, $AUDIO_MANAGER
                        if-eqz v0, :done
                        invoke-virtual {v0}, $AUDIO_MANAGER->getMode()I
                        move-result v1
                        if-nez v1, :done
                        invoke-virtual {v0}, $AUDIO_MANAGER->isMusicActive()Z
                        move-result v1
                        if-nez v1, :done
                        invoke-static {}, $PLAYER_SERVICE->${state.name}()$PLAYER_STATE
                        move-result-object v0
                        if-eqz v0, :done
                        invoke-virtual {v0}, $PLAYER_STATE->getRadio()$RADIO
                        move-result-object v0
                        if-eqz v0, :done
                        invoke-static {v0}, $PLAYER_SERVICE->${isActive.name}($RADIO)Z
                        move-result v1
                        if-nez v1, :done
                        const/4 v1, 0x0
                        invoke-static {p0, v0, v1}, $PLAYER_SERVICE->${toggle.name}(Landroid/content/Context;${RADIO}Z)V
                        :done
                        return-void
                    """,
                )
            },
        )

        // 5. The three moments. onNewIntent comes before onPostResume, also when Android made the screen again for it.
        MainCreateFingerprint.method.addInstructionChecked(
            0, "invoke-static/range {p0 .. p1}, $MAIN_ACTIVITY->$ON_CREATE_HELPER(${MAIN_ACTIVITY}Landroid/os/Bundle;)V",
        )
        MainNewIntentFingerprint.method.addInstructionChecked(
            0, "invoke-static/range {p1 .. p1}, $MAIN_ACTIVITY->$ON_START_INTENT_HELPER($INTENT)V",
        )
        MainPostResumeFingerprint.method.apply {
            val (load, consent) = MainPostResumeFingerprint.instructionMatches.map { it.index }
            // The second call is stock's consent request, and nothing follows it.
            val request = (getInstruction(consent) as ReferenceInstruction).reference as MethodReference
            val asksForConsent = classDefBy(request.definingClass).methods.any { method ->
                method.name == request.name && method.parameterTypes.map(CharSequence::toString) == request.parameterTypes.map(CharSequence::toString) &&
                    method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref -> ref.definingClass == CONSENT_INFORMATION && ref.name == "requestConsentInfoUpdate" } == true
                    } == true
            }
            if (!asksForConsent || consent + 1 != instructions.lastIndex || instructions.last().opcode != Opcode.RETURN_VOID) {
                throw PatchException("$PLAY_LAST_STATION: $MAIN_ACTIVITY.onPostResume does not end with the consent request")
            }
            // Back to front, so that the first index stays right.
            for ((index, name) in listOf(consent + 1 to PLAY_LAST_HELPER, load + 1 to DECIDE_HELPER)) {
                requireNoBranchTargetAt(index, PLAY_LAST_STATION)
                addInstructionChecked(index, "invoke-static/range {p0 .. p0}, $MAIN_ACTIVITY->$name($MAIN_ACTIVITY)V")
            }
        }
    }
}
