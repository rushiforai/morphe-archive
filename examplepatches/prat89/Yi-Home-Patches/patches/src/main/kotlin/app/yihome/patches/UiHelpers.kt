package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

internal val homeUiLog = Logger.getLogger("YIHomeUiPatches")
internal val homeUiCompatibility = Compatibility(
    name = "YI Home",
    packageName = "com.ants360.yicamera.international",
    targets = listOf(AppTarget(version = "7.0.4_20261208034542"), AppTarget(version = "7.0.5_20261223112652")),
)

internal fun resolveUi(owner: String, name: String, registers: Int, access: Int): MutableMethod {
    val method = mutableClassDefBy(owner).methods.singleOrNull {
        it.name == name && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("[YI UI] Missing target: $owner->$name()V")
    if (method.implementation?.registerCount != registers || method.accessFlags != access)
        throw PatchException("[YI UI] Unexpected method shape: $owner->$name()V")
    return method
}

