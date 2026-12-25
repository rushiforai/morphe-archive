package dev.jason.gboardpatches.patches.gboard.features.cursormagnifier

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId

internal val gboardCursorAnchorInfoBytecodePatch = bytecodePatch(
    description = "Forwards InputMethodService.onUpdateCursorAnchorInfo to GboardCursorMagnifierPopup for near-cursor loupe placement.",
) {
    compatibleWith(gboardCompatibility18_8_3())
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val abi = RuntimeAbiCatalog.abi(RuntimeCallId.CURSOR_MAGNIFIER_UPDATE_CURSOR_ANCHOR_INFO)
        val invokeCall = RuntimeCallEmitter.invoke(
            RuntimeCallId.CURSOR_MAGNIFIER_UPDATE_CURSOR_ANCHOR_INFO,
            "p1",
        )

        val overrideClassTypes = mutableListOf<String>()
        val imsSubclassTypes = mutableListOf<String>()

        classDefForEach { classDef ->
            val hasOverride = classDef.methods.any { m ->
                m.name == METHOD_NAME &&
                    m.returnType == "V" &&
                    m.parameterTypes == PARAMS &&
                    m.implementation != null
            }
            if (hasOverride) {
                overrideClassTypes.add(classDef.type)
            } else if (classDef.superclass == IMS_CLASS) {
                imsSubclassTypes.add(classDef.type)
            }
        }

        if (overrideClassTypes.isNotEmpty()) {
            for (classType in overrideClassTypes) {
                val mutableClass = mutableClassDefBy(classType)
                val mutableMethod = mutableClass.methods.firstOrNull { m ->
                    m.name == METHOD_NAME &&
                        m.returnType == "V" &&
                        m.parameterTypes == PARAMS &&
                        m.implementation != null
                } ?: continue

                val alreadyHooked = mutableMethod.implementation?.instructions?.any { insn ->
                    isMethodReference(insn, abi.reference)
                } == true
                if (!alreadyHooked) {
                    mutableMethod.addInstructions(0, invokeCall)
                }
            }
        } else {
            for (classType in imsSubclassTypes) {
                val mutableClass = mutableClassDefBy(classType)
                val alreadyDeclared = mutableClass.methods.any { m ->
                    m.name == METHOD_NAME && m.returnType == "V" && m.parameterTypes == PARAMS
                }
                if (alreadyDeclared) continue

                val overrideMethod = ImmutableMethod(
                    mutableClass.type,
                    METHOD_NAME,
                    listOf(ImmutableMethodParameter(CURSOR_ANCHOR_INFO_TYPE, null, null)),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    MutableMethodImplementation(2),
                ).toMutable()

                overrideMethod.addInstructions(
                    0,
                    """
                    $invokeCall
                    invoke-super {p0, p1}, $IMS_CLASS->$METHOD_NAME($CURSOR_ANCHOR_INFO_TYPE)V
                    return-void
                    """.trimIndent(),
                )
                mutableClass.methods.add(overrideMethod)
            }
        }
    }
}

private fun isMethodReference(
    instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction,
    descriptor: String,
): Boolean =
    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == descriptor

private const val IMS_CLASS = "Landroid/inputmethodservice/InputMethodService;"
private const val CURSOR_ANCHOR_INFO_TYPE = "Landroid/view/inputmethod/CursorAnchorInfo;"
private const val METHOD_NAME = "onUpdateCursorAnchorInfo"
private val PARAMS = listOf(CURSOR_ANCHOR_INFO_TYPE)
