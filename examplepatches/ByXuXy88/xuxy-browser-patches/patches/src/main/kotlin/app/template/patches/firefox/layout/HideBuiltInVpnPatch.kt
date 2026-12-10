package app.template.patches.firefox.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference

private const val PROVIDER = "Lorg/mozilla/fenix/ipprotection/VpnMenuItemProvider;"
private const val SETTINGS_FRAGMENT = "Lorg/mozilla/fenix/settings/SettingsFragment;"
private const val VPN_PREFERENCE = "Lorg/mozilla/fenix/settings/IPProtectionPreference;"
private const val PREFERENCE = "Landroidx/preference/Preference;"
private const val VPN_EMPTY_LIST = "Lkotlin/collections/EmptyList;"

@Suppress("unused")
val hideBuiltInVpnPatch = bytecodePatch(
    name = "Hide built-in Firefox VPN",
    description = "Hides Firefox VPN from the menu, menu customization and Settings. Turn off Firefox VPN before applying. Does not change Android VPN.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)

    execute {
        val provider = mutableClassDefByOrNull(PROVIDER) ?: throw PatchException("VPN menu provider not found")
        val constructor = provider.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == 3 }
            ?.implementation ?: throw PatchException("Expected the three-argument VPN menu provider constructor")
        val code = constructor.instructions.toList()
        val init = code.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_DIRECT &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Ljava/lang/Object;" && it.name == "<init>"
                } == true
        }
        val store = code.withIndex().singleOrNull { (_, insn) ->
            insn.opcode == Opcode.IPUT_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                    it.definingClass == PROVIDER && it.name == "ipProtectionStore"
                } == true
        } ?: throw PatchException("VPN menu store assignment not unique")
        val thisReg = (store.value as TwoRegisterInstruction).registerB
        if (init < 0 || init >= store.index || thisReg !in 1..15 ||
            thisReg != constructor.registerCount - 4 || constructor.tryBlocks.isNotEmpty()
        ) throw PatchException("Unexpected VPN menu constructor initialization")
        val flowField = provider.fields.singleOrNull { it.name == "itemsFlow" }
            ?: throw PatchException("VPN itemsFlow field not found")
        fun originalCall(name: String): MethodReference = code.mapNotNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                insn.opcode == Opcode.INVOKE_STATIC && it.name == name && it.parameterTypes.size == 1
            }
        }.singleOrNull() ?: throw PatchException("Expected one original VPN flow call named $name")
        val mutableStateFlow = originalCall("MutableStateFlow")
        val asStateFlow = originalCall("asStateFlow")
        if (mutableStateFlow.parameterTypes.single().toString() != "Ljava/lang/Object;" ||
            asStateFlow.parameterTypes.single().toString() != mutableStateFlow.returnType ||
            asStateFlow.returnType != flowField.type
        ) throw PatchException("Unexpected VPN menu flow types")
        if (classDefByOrNull(VPN_EMPTY_LIST)?.fields?.none { it.name == "INSTANCE" && it.type == VPN_EMPTY_LIST } != false) {
            throw PatchException("Kotlin EmptyList singleton not found")
        }

        // SettingsFragment.onResume inlines the VPN preference setup on 161.0.1.
        val settings = mutableClassDefByOrNull(SETTINGS_FRAGMENT)?.methods?.singleOrNull {
            it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }?.implementation ?: throw PatchException("SettingsFragment.onResume() not found")
        val settingsCode = settings.instructions.toList()
        val cast = settingsCode.withIndex().singleOrNull { (_, insn) ->
            insn.opcode == Opcode.CHECK_CAST &&
                ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == VPN_PREFERENCE
        } ?: throw PatchException("VPN settings row cast not unique")
        val castReg = (cast.value as OneRegisterInstruction).registerA
        val visible = settingsCode.withIndex().drop(cast.index + 1).take(16).singleOrNull { (_, insn) ->
            val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
            val invoke = insn as? FiveRegisterInstruction
            insn.opcode == Opcode.INVOKE_VIRTUAL && call?.definingClass == PREFERENCE &&
                call.name == "setVisible" && call.parameterTypes.map { it.toString() } == listOf("Z") &&
                call.returnType == "V" && invoke?.registerCount == 2 && invoke.registerC == castReg
        } ?: throw PatchException("VPN settings row visibility call not unique")
        val boolReg = (visible.value as FiveRegisterInstruction).registerD
        val last = settingsCode[visible.index - 1]
        if (last.opcode != Opcode.MOVE_RESULT || (last as OneRegisterInstruction).registerA != boolReg) {
            throw PatchException("Unexpected VPN settings row visibility calculation")
        }

        // Bypass both the dynamic VPN menu row and the static menu-customization entry.
        // Leave the VPN component itself, Android network configuration and other menus alone.
        val replacement = listOf(
            BuilderInstruction21c(Opcode.SGET_OBJECT, 0, ImmutableFieldReference(VPN_EMPTY_LIST, "INSTANCE", VPN_EMPTY_LIST)),
            BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0, mutableStateFlow),
            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0, asStateFlow),
            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            BuilderInstruction22c(Opcode.IPUT_OBJECT, 0, thisReg, ImmutableFieldReference(PROVIDER, flowField.name, flowField.type)),
            BuilderInstruction10x(Opcode.RETURN_VOID),
        )
        replacement.forEachIndexed { index, instruction -> constructor.addInstruction(store.index + index + 1, instruction) }
        settings.addInstruction(visible.index, BuilderInstruction21s(Opcode.CONST_16, boolReg, 0))
    }
}

