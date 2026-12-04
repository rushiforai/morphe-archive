package app.template.patches.sofascore.misc.time

import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.sofascore.controls.SOFASCORE_HOUR_FORMAT
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

internal val TIME_24_HOUR = HevalFeature(
    id = "sofascore.time_24_hour",
    name = "24-hour time",
    description = "Shows match times on a 24-hour clock whatever your phone is set to.",
    category = SofascoreControlsCategory.DISPLAY,
    default = false,
    icon = "clock",
)

/** The framework check every time label in the app asks. */
private val IS_24_HOUR_FORMAT = ImmutableMethodReference(
    "Landroid/text/format/DateFormat;",
    "is24HourFormat",
    listOf("Landroid/content/Context;"),
    "Z",
)

/** The same signature on the extension: true while the switch is on, the framework answer otherwise. */
private val EXTENSION_IS_24_HOUR_FORMAT = ImmutableMethodReference(
    SOFASCORE_HOUR_FORMAT,
    "is24HourFormat",
    listOf("Landroid/content/Context;"),
    "Z",
)

private const val EXTENSION_PACKAGE = "Lapp/template/extension/"

private fun MethodReference.isIs24HourFormat() =
    definingClass == IS_24_HOUR_FORMAT.definingClass && name == IS_24_HOUR_FORMAT.name &&
        returnType == IS_24_HOUR_FORMAT.returnType &&
        parameterTypes.map(CharSequence::toString) == IS_24_HOUR_FORMAT.parameterTypes

// A Heval Controls feature, off by default. Every app call to DateFormat.is24HourFormat(Context)
// (the match time labels, the date headers, the widget and the Compose rows: 35 methods in 26.11.16,
// found by the framework reference so R8 renames do not matter) becomes HourFormat.is24HourFormat with
// the same register, which answers true while the switch is on and the framework's answer otherwise.
// Only the 24-hour answer changes: the date format skeletons the app builds are left as they are, so
// a label that formats its time from a fixed 12-hour pattern stays 12-hour. Every app-side call is
// redirected (all 35 sites in 26.11.16 are app code; no SDK is skipped); only the Heval extension
// classes are never scanned, so the extension's own framework call stays.
@Suppress("unused")
val twentyFourHourTimePatch = sofascoreControls.featurePatch(
    TIME_24_HOUR,
    name = "24-hour time",
    description = "Shows match times on a 24-hour clock whatever your phone is set to.",
    default = false,
) {
    classDefBy(SOFASCORE_HOUR_FORMAT)

    // Validate every site (including its call form) before the first edit.
    val owners = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        var calls = false
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEach { insn ->
                if (((insn as? ReferenceInstruction)?.reference as? MethodReference)?.isIs24HourFormat() != true) return@forEach
                if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                    throw PatchException("24-hour time: unexpected ${insn.opcode} to is24HourFormat in ${classDef.type}->${method.name}")
                }
                calls = true
            }
        }
        if (calls) owners += classDef
    }
    if (owners.isEmpty()) throw PatchException("24-hour time: no DateFormat.is24HourFormat call found")

    // Each call becomes the extension's static with the same registers.
    var redirected = 0
    owners.forEach { owner ->
        mutableClassDefBy(owner).methods.forEach { method ->
            val implementation = method.implementation ?: return@forEach
            implementation.instructions.toList().forEachIndexed { index, insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (ref?.isIs24HourFormat() != true) return@forEachIndexed
                val replacement = when (insn.opcode) {
                    Opcode.INVOKE_STATIC -> (insn as FiveRegisterInstruction).let {
                        BuilderInstruction35c(
                            Opcode.INVOKE_STATIC, it.registerCount,
                            it.registerC, it.registerD, it.registerE, it.registerF, it.registerG,
                            EXTENSION_IS_24_HOUR_FORMAT,
                        )
                    }
                    Opcode.INVOKE_STATIC_RANGE -> (insn as RegisterRangeInstruction).let {
                        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, it.startRegister, it.registerCount, EXTENSION_IS_24_HOUR_FORMAT)
                    }
                    else -> throw PatchException("24-hour time: unexpected ${insn.opcode} to is24HourFormat in ${method.definingClass}->${method.name}")
                }
                implementation.replaceInstruction(index, replacement)
                redirected++
            }
        }
    }
    if (redirected == 0) throw PatchException("24-hour time: no is24HourFormat call was redirected")
}
