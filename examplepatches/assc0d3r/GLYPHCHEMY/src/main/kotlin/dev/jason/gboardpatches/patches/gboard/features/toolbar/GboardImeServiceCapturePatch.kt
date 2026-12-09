package dev.jason.gboardpatches.patches.gboard.features.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

// 18.8.3 release renamed the Latin IME service to Lpki;. It still directly extends InputMethodService and
// declares a single public final onCreate()V, which is where the extension learns the live service,
// and a single public final onDestroy()V, which is where that reference is released again.
private const val LATIN_IME_SERVICE_CLASS = "Lpki;"
private const val INPUT_METHOD_SERVICE_CLASS = "Landroid/inputmethodservice/InputMethodService;"
private const val ON_CREATE_NAME = "onCreate"
private const val ON_CREATE_DESCRIPTOR = "$LATIN_IME_SERVICE_CLASS->onCreate()V"
private const val ON_DESTROY_NAME = "onDestroy"
private const val ON_DESTROY_DESCRIPTOR = "$LATIN_IME_SERVICE_CLASS->onDestroy()V"
private const val IME_SERVICE_CLASS = "Ldev/jason/gboardpatches/extension/ime/ImeService;"
private const val SET_SERVICE_DESCRIPTOR =
    "$IME_SERVICE_CLASS->setService(Landroid/inputmethodservice/InputMethodService;)V"
private const val CLEAR_SERVICE_DESCRIPTOR = "$IME_SERVICE_CLASS->clearService()V"

@Suppress("unused")
internal val gboardImeServiceCapturePatch = bytecodePatch(
    name = "Toolbar Text Action Service Capture",
    description = "Bind Gboard's InputMethodService instance to the extension so toolbar text actions " +
        "can operate on the current input connection, and release it when the service is destroyed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val owner = mutableClass(LATIN_IME_SERVICE_CLASS)
        check(owner.superclass == INPUT_METHOD_SERVICE_CLASS) {
            "Expected $LATIN_IME_SERVICE_CLASS to directly extend $INPUT_METHOD_SERVICE_CLASS, " +
                "found ${owner.superclass}"
        }

        val create = selectNoArgVoidMethod(owner, ON_CREATE_NAME, ON_CREATE_DESCRIPTOR)
        val createImplementation = create.implementation
            ?: error("$ON_CREATE_DESCRIPTOR has no implementation")
        check(createImplementation.registerCount > 0) {
            "$ON_CREATE_DESCRIPTOR has no receiver register"
        }
        if (createImplementation.instructions.none(Instruction::isSetServiceCall)) {
            create.addInstructions(0, "invoke-static { p0 }, $SET_SERVICE_DESCRIPTOR")
        }

        val destroy = selectNoArgVoidMethod(owner, ON_DESTROY_NAME, ON_DESTROY_DESCRIPTOR)
        val destroyImplementation = destroy.implementation
            ?: error("$ON_DESTROY_DESCRIPTOR has no implementation")
        if (destroyImplementation.instructions.none(Instruction::isClearServiceCall)) {
            destroy.addInstructions(0, "invoke-static {}, $CLEAR_SERVICE_DESCRIPTOR")
        }
    }
}

private fun selectNoArgVoidMethod(
    owner: MutableClass,
    methodName: String,
    descriptor: String,
): MutableMethod {
    val matches = owner.methods.filter { method ->
        method.name == methodName &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
    check(matches.size == 1) {
        "Expected exactly one $descriptor, found ${matches.size}"
    }
    return matches.single()
}

private fun Instruction.isSetServiceCall(): Boolean =
    isImeServiceCall("setService")

private fun Instruction.isClearServiceCall(): Boolean =
    isImeServiceCall("clearService")

private fun Instruction.isImeServiceCall(methodName: String): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.definingClass == IME_SERVICE_CLASS && reference.name == methodName
}