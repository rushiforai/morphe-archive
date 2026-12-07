package app.likith007.patches.bizom

import app.likith007.patches.shared.COMPATIBILITY_BIZOM_NEXT
import app.likith007.patches.shared.SETTINGS_CLASSES
import app.likith007.patches.shared.constStringValue
import app.likith007.patches.shared.constantInstruction
import app.likith007.patches.shared.hideMockLocationChecks
import app.likith007.patches.shared.methodReference
import app.likith007.patches.shared.resultRegister
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t

/**
 * Verified against Bizom Next 3.0.47.010 (versionCode 1100).
 *
 * The app is obfuscated, so the patch finds the checks by the stable Android setting
 * names and location APIs they use.
 */
@Suppress("unused")
val bizomNextBypassPatch = patch(
    name = "Bizom Next: bypass device checks",
    description = "Bypasses Bizom Next's developer options, automatic time zone, and mock " +
        "location checks.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BIZOM_NEXT)

    execute {
        bypassDeveloperSettings()
        bypassAutomaticTimeZone()
        hideMockLocationChecks()
    }
}

private fun bypassDeveloperSettings() {
    val method = DeveloperSettingsFingerprint.method
    val instructions = method.instructions

    val settingIndex = instructions.indexOfFirst {
        it.constStringValue() == "development_settings_enabled"
    }
    check(settingIndex >= 0) { "development_settings_enabled string not found" }

    val getIntIndex = (settingIndex + 1 until instructions.size).firstOrNull { index ->
        val calledMethod = instructions[index].methodReference()
        calledMethod != null &&
            calledMethod.definingClass in SETTINGS_CLASSES &&
            calledMethod.name == "getInt" &&
            calledMethod.returnType == "I"
    } ?: error("Settings.Global.getInt not found after development_settings_enabled")

    val resultIndex = (getIntIndex + 1 until instructions.size).firstOrNull { index ->
        instructions[index].opcode == Opcode.MOVE_RESULT
    } ?: error("MOVE_RESULT not found after development_settings_enabled getInt")

    val register = instructions[resultIndex].resultRegister()
    method.addInstructions(resultIndex + 1, constantInstruction(register, 0))
}

private fun bypassAutomaticTimeZone() {
    val method = DeveloperSettingsFingerprint.method
    val instructions = method.instructions

    val autoTimeZoneIndex = instructions.indexOfFirst {
        it.constStringValue() == "auto_time_zone"
    }
    check(autoTimeZoneIndex >= 0) { "auto_time_zone string not found" }

    // Bizom validates automatic time and time zone together. The verified bypass skips
    // the validation block instead of changing what the settings report.
    val ifNezIndex = (autoTimeZoneIndex + 1 until instructions.size).firstOrNull { index ->
        instructions[index].opcode == Opcode.IF_NEZ
    } ?: error("IF_NEZ not found after auto_time_zone")

    val ifEqzIndex = (ifNezIndex + 1 until instructions.size).firstOrNull { index ->
        instructions[index].opcode == Opcode.IF_EQZ
    } ?: error("IF_EQZ not found after auto_time_zone IF_NEZ")

    val target = (instructions[ifEqzIndex] as? BuilderOffsetInstruction)?.target
        ?: error("IF_EQZ does not have a label target")

    // Replace the check instead of inserting before it. Inserting would keep the
    // original IF_NEZ and only skip the block on one branch.
    method.replaceInstruction(
        ifNezIndex,
        BuilderInstruction30t(Opcode.GOTO_32, target),
    )
}
