package semicoloncolonel.mobilestream.patches.foxnews.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import semicoloncolonel.mobilestream.patches.foxnews.shared.Constants
import semicoloncolonel.mobilestream.patches.foxnews.shared.calls

// Fox News ships its debug menu (feature flags, experiments, network debugging,
// TV-provider and token tools). It is already reachable in the release build,
// but only by holding the Fox attribution logo at the bottom of Settings for a
// full 10 seconds. This shortens that hold to half a second, so a normal
// long-press on the logo opens it. Nothing else changes: the gesture and its
// target were already wired in the shipped app. 5.54.0 times the hold in
// CopyrightViewHolder, and 5.55.0 in the Compose SettingsCopyrightRow.
private const val HOLD_MS = 10000L

private fun Instruction.isHoldDelay() =
    opcode == Opcode.CONST_WIDE_16 && (this as WideLiteralInstruction).wideLiteral == HOLD_MS

internal object DebugLongPressDelayFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/foxnews/settings/ui/") && classDef.type.contains("Copyright") &&
            method.implementation?.instructions?.any { it.isHoldDelay() } == true
    },
)

// The feature-flag toggles in the debug menu save through
// RemoteConfigManager.setBooleanOverride, which bails out unless the flag
// reports it is overridable, and in the release build most flags are not. The
// read path already applies any stored override, so making every flag report
// overridable lets the debug toggles stick and take effect (after the app is
// reopened). Only flags the user changes in the menu are affected.
private const val BOOLEAN_FLAG = "Lcom/foxnews/core/remoteconfig/RemoteConfigFlagKey\$BooleanFlag;"

internal object FlagIsOverridableFingerprint : Fingerprint(
    definingClass = BOOLEAN_FLAG,
    name = "isOverridable",
    parameters = listOf(),
    returnType = "Z",
)

private const val FLAG_SNAPSHOT = "Lcom/foxnews/core/remoteconfig/RemoteConfigFlagSnapshot;"
private const val FLAG_ITEM = "Lcom/foxnews/debugmenu/ui/featureflags/FeatureFlagItem;"

// 5.55.0 renames the flag classes and reads the field in place of the getter.
// The flag list builds a row for each flag, and offers a toggle when the
// boolean flag's own field says it is overridable.
internal object BuildFlagItemsFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.calls(FLAG_ITEM, "<init>") && method.calls(FLAG_SNAPSHOT, "getFlagKey")
    },
)

/** Makes every boolean flag's constructor store true as "overridable". */
private fun BytecodePatchContext.makeFlagFieldOverridable() {
    val flagKey = classDefBy(FLAG_SNAPSHOT).methods.first { it.name == "getFlagKey" }.returnType
    val field = BuildFlagItemsFingerprint.method.implementation!!.instructions
        .filter { it.opcode == Opcode.IGET_BOOLEAN }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .filter { classDefByOrNull(it.definingClass)?.superclass == flagKey }
        .distinctBy { "${it.definingClass}->${it.name}" }
        .singleOrNull() ?: throw PatchException("The flag's overridable field was not found")

    var hooked = 0
    mutableClassDefBy(field.definingClass).methods.filter { it.name == "<init>" }.forEach { method ->
        val instructions = method.implementation!!.instructions.toList()
        instructions.indices.reversed().forEach { index ->
            val instruction = instructions[index]
            if (instruction.opcode != Opcode.IPUT_BOOLEAN) return@forEach
            val target = (instruction as ReferenceInstruction).reference as FieldReference
            if (target.definingClass != field.definingClass || target.name != field.name) return@forEach
            method.addInstructions(index, "const/4 v${(instruction as TwoRegisterInstruction).registerA}, 0x1")
            hooked++
        }
    }
    if (hooked == 0) throw PatchException("The flag's overridable field is never set")
}

@Suppress("unused")
val enableDeveloperMenuPatch = bytecodePatch(
    name = "Enable developer menu",
    description = "Opens the hidden developer menu with a long-press on the Fox logo in Settings.",
    default = false,
) {
    category("Setup")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        DebugLongPressDelayFingerprint.method.apply {
            val index = implementation!!.instructions.indexOfFirst { it.isHoldDelay() }
            val register = (implementation!!.instructions.toList()[index] as OneRegisterInstruction).registerA
            replaceInstruction(index, "const-wide/16 v$register, 0x1f4")
        }

        if (classDefByOrNull(BOOLEAN_FLAG) != null) {
            FlagIsOverridableFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        } else {
            makeFlagFieldOverridable()
        }
    }
}
