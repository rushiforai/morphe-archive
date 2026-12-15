package dev.jason.gboardpatches.patches.gboard.features.toolbar

import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

internal const val CONTROLLER_INIT_REGISTER_COUNT = 11

internal class ControllerCanvas(
    val controllerType: String,
    val registerCall: String,
    val initDescriptor: String,
)

internal fun BytecodePatchContext.resolveControllerCanvas(): ControllerCanvas {
    val splits = methodsMatching { it.splitsAccessPoints() }
    val controllerType = splits.sole {
        "The bar-controller anchor moved: expected exactly one method that splits a List around " +
            "subList+Math.min, found $it: ${splits.map { it.toDescriptor() }}"
    }.definingClass
    val controllerClass = classDefByOrNull(controllerType)
        ?: error("$controllerType is not in the APK; the bar controller cannot be hooked")

    val registerCall = resolveControllerRegisterCall(controllerClass)
    val initDescriptor = resolveInitDef(controllerClass).toDescriptor()
    return ControllerCanvas(controllerType, registerCall, initDescriptor)
}

private fun Method.splitsAccessPoints(): Boolean {
    if (parameterTypes.map(Any::toString) != listOf("Ljava/util/List;")) return false
    if (returnType != "V") return false
    val called = calledDescriptors()
    return called.count { it == "Ljava/util/List;->subList(II)Ljava/util/List;" } == 2 &&
        called.any { it == "Ljava/lang/Math;->min(II)I" }
}

private fun resolveControllerRegisterCall(controllerClass: ClassDef): String {
    // In 18.8.3, the controller's registration field `h` is Lbar; (not Lays;),
    // and the registration method calls Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)
    val lBarPut = "Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
    val candidates = controllerClass.methods.filter { method ->
        val params = method.parameterTypes.map(Any::toString)
        params.size == 2 &&
            params[1] == "Z" &&
            method.returnType == "V" &&
            method.implementation?.instructions?.any { instruction ->
                instruction.opcodeName() == "INVOKE_VIRTUAL" &&
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                        ?.toString() == lBarPut
            } == true
    }
    return candidates.sole {
        "The bar controller's register call moved: expected exactly one (*, Z)V method on " +
            "${controllerClass.type} that invokes Lbar.put on `h`, found $it: " +
            candidates.map { it.toDescriptor() }
    }.toDescriptor()
}

private fun resolveInitDef(controllerClass: ClassDef): Method {
    val candidates = controllerClass.methods.filter {
        it.name == "<init>" &&
            it.parameterTypes.size == 2 &&
            it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            it.parameterTypes[1].toString().startsWith("L")
    }
    return candidates.sole {
        "${controllerClass.type} has $it <init>(Context, object) candidate(s), expected one"
    }
}

internal data class ControllerInit(
    val canvas: ControllerCanvas,
    val init: MutableMethod,
    val tailIndex: Int,
)

internal fun BytecodePatchContext.resolveControllerInit(scratch: List<Int>): ControllerInit {
    val canvas = resolveControllerCanvas()
    val init = mutableClassDefBy(canvas.controllerType).methods.single {
        it.toDescriptor() == canvas.initDescriptor
    }
    init.assertRegisterCount(CONTROLLER_INIT_REGISTER_COUNT, canvas.initDescriptor)

    val tailIndex = init.implementation!!.instructions
        .indexOfLast { it.opcodeName() == "RETURN_VOID" }
    check(tailIndex >= 0) {
        "${canvas.initDescriptor} has no return-void — the constructor's shape has changed"
    }

    validateScratchRegisters(
        scratch = scratch,
        avoid = listOf(10, 11, 12),
        what = canvas.initDescriptor,
        registerCount = CONTROLLER_INIT_REGISTER_COUNT,
    )
    return ControllerInit(canvas, init, tailIndex)
}