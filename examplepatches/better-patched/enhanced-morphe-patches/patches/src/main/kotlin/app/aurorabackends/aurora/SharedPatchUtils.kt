package app.aurorabackends.aurora

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
internal const val BRIDGE_CLASS = "Lapp/aurorabackends/aurora/AuroraBridge;"

internal val COMPATIBILITY_AURORA = Compatibility(
    name = "Aurora Store",
    packageName = "com.aurora.store",
    targets = listOf(
        AppTarget(version = "4.8.6"),
        AppTarget(version = "4.8.5"),
        AppTarget(version = null),
    ),
)

internal val COMPATIBILITY_AURORA_485 = Compatibility(
    name = "Aurora Store",
    packageName = "com.aurora.store",
    targets = listOf(
        AppTarget(version = "4.8.5"),
    ),
)

internal fun argRegister(insn: Instruction, index: Int): Int =
    when (insn) {
        is RegisterRangeInstruction -> insn.startRegister + index
        is FiveRegisterInstruction -> when (index) {
            0 -> insn.registerC
            1 -> insn.registerD
            2 -> insn.registerE
            3 -> insn.registerF
            4 -> insn.registerG
            else -> error("Invalid 35c arg index $index")
        }
        else -> error("Unsupported invoke instruction: ${insn.opcode}")
    }

internal fun hasBridgeHook(method: Method): Boolean =
    method.implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass?.startsWith("Lapp/aurorabackends/") == true
    } == true

internal fun hasMethodCall(method: Method, definingClass: String, methodName: String): Boolean =
    method.implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == definingClass && ref.name == methodName
    } == true

internal fun MutableMethod.replaceOrInit(smali: String) {
    val placeholderIdx = implementation!!.instructions.lastIndex
    addInstructions(0, smali)
    val newLast = implementation!!.instructions.size - 1
    if (newLast > placeholderIdx && implementation!!.instructions[newLast].opcode == Opcode.RETURN_VOID) {
        removeInstruction(newLast)
    }
}

internal fun BytecodePatchContext.ensureBridgeInitInAuroraApp() {
    val auroraAppMutable = mutableClassDefBy("Lcom/aurora/store/AuroraApp;")
    val auroraOnCreate = auroraAppMutable.methods.first { it.name == "onCreate" }
    if (hasMethodCall(auroraOnCreate, BRIDGE_CLASS, "init")) return

    val superIdx = auroraOnCreate.instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER
    }
    require(superIdx >= 0) { "invoke-super not found in AuroraApp.onCreate" }
    auroraOnCreate.addInstructions(
        superIdx + 1,
        "invoke-static {p0}, $BRIDGE_CLASS->init(Landroid/content/Context;)V",
    )
}

internal val uiPreferenceThemeStyleFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf(
        "PREFERENCE_THEME_STYLE",
        "PREFERENCE_DEFAULT_SELECTED_TAB",
        "PREFERENCE_FOR_YOU",
        "PREFERENCE_DYNAMIC_COLORS",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 2 && method.parameterTypes[1].toString() == "I"
    },
)

internal val auroraThemeFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf(
        "PREFERENCE_THEME_STYLE",
        "PREFERENCE_DYNAMIC_COLORS",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 3 &&
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroid/view/View;" && ref.name == "isInEditMode"
            } == true
    },
)

internal data class AuroraColorSchemeInfo(
    val themeInvokeRangeIdx: Int,
    val colorSchemeType: String,
    val colorSchemeInit: Method,
    val fieldsInOrder: List<FieldReference>,
)

internal fun BytecodePatchContext.resolveAuroraColorScheme(auroraThemeMethod: MutableMethod): AuroraColorSchemeInfo {
    val insns = auroraThemeMethod.instructions
    val themeInvokeRangeIdx = insns.indexOfLast { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.parameterTypes.size == 4 && mr.parameterTypes[3].toString() == "I" && mr.returnType == "V") {
            val cs = classDefByOrNull(mr.parameterTypes[0].toString())
            cs?.fields?.any { it.name == "background" && it.type == "J" } == true &&
                cs.fields.any { it.name == "surfaceContainerLowest" && it.type == "J" }
        } else {
            false
        }
    }
    require(themeInvokeRangeIdx > 0) { "Could not locate MaterialExpressiveTheme call in AuroraTheme" }
    val themeCallRef = (insns[themeInvokeRangeIdx] as ReferenceInstruction).reference as MethodReference
    val colorSchemeType = themeCallRef.parameterTypes[0].toString()
    val colorSchemeClass = classDefBy(colorSchemeType)
    val colorSchemeInit = colorSchemeClass.methods.first {
        it.name == "<init>" && it.parameterTypes.size >= 40 && it.parameterTypes.all { p -> p.toString() == "J" }
    }
    val fieldsInOrder = colorSchemeInit.implementation!!.instructions.mapNotNull { insn ->
        if (insn.opcode == Opcode.IPUT_WIDE) {
            (insn as ReferenceInstruction).reference as FieldReference
        } else {
            null
        }
    }
    require(fieldsInOrder.size == colorSchemeInit.parameterTypes.size) {
        "ColorScheme field count mismatch: ${fieldsInOrder.size} vs ${colorSchemeInit.parameterTypes.size}"
    }
    return AuroraColorSchemeInfo(themeInvokeRangeIdx, colorSchemeType, colorSchemeInit, fieldsInOrder)
}
