package app.ru_apps.avito

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

/** Hooks that pass p0 to runtime helpers must never target an uninitialized constructor. */
internal fun Method.isRegularInstanceMethod(): Boolean =
    name != "<init>" && name != "<clinit>" && !AccessFlags.STATIC.isSet(accessFlags)

internal fun Method.parameterRegisterCount(): Int =
    (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }

/** Entry hooks may clobber locals, but not parameter aliases that stock code still needs. */
internal fun Method.requireLocalRegisters(count: Int, hook: String) {
    val registers = implementation?.registerCount
        ?: throw PatchException("$hook: $definingClass->$name has no implementation")
    val locals = registers - parameterRegisterCount()
    if (locals < count) {
        throw PatchException(
            "$hook: $definingClass->$name needs $count local register(s), found $locals; " +
                "refusing to overwrite method parameters",
        )
    }
}

/** Non-range invoke encodings only hold register numbers 0..15. */
internal fun Method.requireShortParameterRegisters(lastParameterRegister: Int, hook: String) {
    val registers = implementation?.registerCount
        ?: throw PatchException("$hook: $definingClass->$name has no implementation")
    val parameterCount = parameterRegisterCount()
    val register = registers - parameterCount + lastParameterRegister
    if (lastParameterRegister !in 0 until parameterCount || register !in 0..15) {
        throw PatchException(
            "$hook: $definingClass->$name parameter p$lastParameterRegister cannot be " +
                "encoded in a non-range invoke (v$register)",
        )
    }
}
