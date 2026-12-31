package app.markgyoni.patches.beeper.upgradebanners

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.returnEarlyIfEnabled
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/markgyoni/extension/beeper/UpgradeBannersPatch;"

/** Must be the same as SETTING_KEY in UpgradeBannersPatch.java. */
private const val SETTING_KEY = "hide_upgrade_banners"

/** Updates the state of the subscription warning in the inbox. Its input says if the warning is shown. */
private object SubscriptionWarningFingerprint : Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        string(
            "null cannot be cast to non-null type " +
                "com.beeper.chat.booper.inbox.view.popover.PopoverKind.SubscriptionWarningPopover",
        ),
    ),
)

/** Draws "Upgrade for more" on the screen that adds chat accounts. */
private object RemainingAccountsUpgradeTextFingerprint : Fingerprint(
    definingClass = "Lcom/beeper/chat/booper/connect/ui/AddAccountsV2ScreenKt;",
    name = "RemainingAccountsUpgradeText",
    returnType = "V",
)

/** toString() of the state of the Incognito trial: State(advertise, expired, optedIn, dismissed, daysRemaining). */
private object IncognitoTrialStateFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("State(advertise=")),
)

@Suppress("unused")
val hideUpgradeBannersPatch = bytecodePatch(
    name = "Hide upgrade banners",
    description = "Hide the Beeper Plus adverts and the subscription warning.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.ADVERTS,
            key = SETTING_KEY,
            title = "Hide upgrade banners",
            summary = "Hide adverts for Beeper Plus, and the warning that your subscription is ending. " +
                    "Restart Beeper after a change.",
        )

        SubscriptionWarningFingerprint.method.apply {
            val inputType = instructions.first { it.opcode == Opcode.CHECK_CAST }
                .let { ((it as ReferenceInstruction).reference as TypeReference).type }
            val showIndices = instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.IGET_BOOLEAN &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).definingClass == inputType
            }.map { it.index }
            val fields = showIndices.map { (instructions[it] as ReferenceInstruction).reference.toString() }.toSet()
            if (fields.size != 1) throw PatchException("Unexpected conditions of the subscription warning: $fields")

            showIndices.asReversed().forEach { index ->
                val register = (instructions[index] as TwoRegisterInstruction).registerA
                addInstructions(index + 1, overrideShow("v$register"))
            }
        }

        RemainingAccountsUpgradeTextFingerprint.method.returnEarlyIfEnabled(SETTING_KEY)

        val stateConstructor = IncognitoTrialStateFingerprint.classDef.methods.singleOrNull { method ->
            method.name == "<init>" && method.parameterTypes.map { it.toString() } ==
                listOf("Z", "Z", "Z", "Z", "Ljava/lang/Integer;")
        } ?: throw PatchException("Could not find the constructor of the Incognito trial state")
        // p1 is advertise and p2 is expired.
        stateConstructor.addInstructions(0, overrideShow("p1") + "\n" + overrideShow("p2"))
    }
}

private fun overrideShow(register: String) = """
    invoke-static/range { $register .. $register }, $EXTENSION_CLASS->shouldShow(Z)Z
    move-result $register
"""
