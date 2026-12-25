package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

internal val promoLog = Logger.getLogger("YIHomePromoUi")
internal val promoCompatibility = Compatibility(
    name = "YI Home", packageName = "com.ants360.yicamera.international",
    targets = listOf(AppTarget(version = "7.0.4_20261208034542"), AppTarget(version = "7.0.5_20261223112652")),
)
internal const val ALERT = "Lcom/ants360/yicamera/fragment/NewAlertFragment;"
internal const val CLOUD = "Lcom/ants360/yicamera/account/view/UserAccountCloudView;"

internal fun promoMethod(owner: String, name: String, params: String, registers: Int, access: Int): MutableMethod {
    val method = mutableClassDefBy(owner).methods.singleOrNull {
        it.name == name && it.parameterTypes.joinToString("") == params && it.returnType == "V"
    } ?: throw PatchException("[YI Promo] Missing $owner->$name($params)V")
    if (method.implementation?.registerCount != registers || method.accessFlags != access)
        throw PatchException("[YI Promo] Unexpected shape $owner->$name")
    return method
}

