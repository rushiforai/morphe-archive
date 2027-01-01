package me.toidicakhia.patches.quickedit

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.shared.Constants.QUICKEDIT_COMPATIBILITY

/**
 * ZN.y(Context) is the free-version Play Store rating dialog, shown after a
 * few launches and file opens. ZN.y returns immediately in the Pro build, so
 * Unlock Pro already hides it; this patch stubs it as well so the prompt can
 * never appear even with Unlock Pro turned off. BaseApplication.onCreate()
 * also updates the tracker prefs ("launches", "track_time") that gate the
 * dialog; forcing its "track" default to false stops the counter on a fresh
 * install and freezes the hit increment on an existing install.
 */
@Suppress("unused")
val quickEditDisableRatePromptPatch = patch(name = "Disable rate prompt",
    description = "Disables the free-version Play Store rating prompt and stops the launch/hit tracker that triggers it.",
    default = true) {
    compatibleWith(QUICKEDIT_COMPATIBILITY)

    execute {
        QuickEditRatePromptFingerprint.matchSingle().method.returnEarly()

        val launchMethod = QuickEditTrackerLaunchFingerprint.matchSingle().method
        val instructions = launchMethod.implementation?.instructions?.toList()
            ?: throw PatchException("BaseApplication.onCreate has no implementation.")
        val trackKeyIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.CONST_STRING &&
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "track"
        }
        if (trackKeyIndex < 0) {
            throw PatchException("BaseApplication.onCreate does not check the tracker \"track\" pref.")
        }
        val getBooleanIndex = instructions.withIndex().firstOrNull { (index, instruction) ->
            if (index <= trackKeyIndex) return@firstOrNull false
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Landroid/content/SharedPreferences;" &&
                reference.name == "getBoolean" &&
                reference.parameterTypes.toList() == listOf("Ljava/lang/String;", "Z")
        }?.index ?: -1
        if (getBooleanIndex < 0) {
            throw PatchException("BaseApplication.onCreate does not read the tracker \"track\" pref.")
        }
        // v2 is the true default and the launch-count increment; setting it
        // false freezes launches. The ZN.y stub above stops the separate hits
        // increment.
        launchMethod.addInstructions(getBooleanIndex, "const/4 v2, 0x0")
    }
}
