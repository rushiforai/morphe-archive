package dev.zioyre.geminipatches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

internal object GoogleAppHooks {
    private const val TRUE_RETURN = "const/4 v0, 0x1\nreturn v0"
    private const val FALSE_RETURN = "const/4 v0, 0x0\nreturn v0"

    fun forceTrueReturn(method: MutableMethod) {
        if (method.returnType != "Z") {
            throw PatchException("Not a Z-returning method: ${method.definingClass}->${method.name}")
        }
        method.addInstructions(0, TRUE_RETURN)
    }

    fun forceFalseReturn(method: MutableMethod) {
        if (method.returnType != "Z") {
            throw PatchException("Not a Z-returning method: ${method.definingClass}->${method.name}")
        }
        method.addInstructions(0, FALSE_RETURN)
    }
}
