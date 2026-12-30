package app.template.patches.sofascore.misc.memory

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val LOW_MEMORY_MODE = HevalFeature(
    id = "sofascore.low_memory_mode",
    name = "Low memory mode",
    description = "Uses Sofascore's own mode for weak phones, without live match animations or in-app video.",
    category = SofascoreControlsCategory.PERFORMANCE,
    default = false,
    restartRequired = true,
    icon = "speed",
)

/**
 * The app's one answer to "is this a weak phone?": a static (Context)Z that is true for the developer option
 * DEV_MODE_SIMULATE_LOW_RAM, for ActivityManager.isLowRamDevice() and for a list of device names, and keeps its
 * answer in a static field. In 26.12.14, 22 methods ask it (what each one leaves out: docs/app-notes/sofascore.md).
 */
internal object LowRamDeviceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(string("DEV_MODE_SIMULATE_LOW_RAM", StringComparisonType.EQUALS)),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == "Landroid/app/ActivityManager;" && it.name == "isLowRamDevice"
                } == true
        } == true
    },
)

// Off by default. The gate is in front of the app's own check and its remembered answer, so with the switch off the
// app decides as before.
@Suppress("unused")
val lowMemoryModePatch = sofascoreControls.featurePatch(
    LOW_MEMORY_MODE,
    description = "Experimental: adds a switch for Sofascore's own mode for weak phones. Leaves out some videos and live extras.",
    default = true,
) {
    LowRamDeviceFingerprint.method.hevalReturnEarly(LOW_MEMORY_MODE.id, true)
}
