package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.googlephotos.misc.gms.Constants.PHOTOS_PACKAGE_NAME
import app.morphe.patches.googlephotos.misc.methodRefs
import app.morphe.patches.googlephotos.misc.referencesString
import app.morphe.patches.googlephotos.misc.stringConstants
import app.morphe.util.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

internal fun BytecodePatchContext.applyGmsCoreSystemCompat() {
    // 1. GMS Core availability & PackageInfo signature checks
    classDefForEach { cd ->
        val mutableClass by lazy { mutableClassDefBy(cd) }
        cd.methods.forEach { method ->
            val p = method.parameterTypes
            val isAvail = method.returnType == "I" && p.firstOrNull() == "Landroid/content/Context;" &&
                (p.size == 1 || (p.size == 2 && p[1] == "I")) &&
                method.stringConstants().any { "android.gms" in it || "GooglePlayServices" in it }
            if (isAvail) {
                mutableClass.findMutableMethodOf(method).returnEarly(0)
                return@forEach
            }
            if (method.returnType == "Z" && p.size in 1..2 && p[0] == "Landroid/content/pm/PackageInfo;") {
                mutableClass.findMutableMethodOf(method).returnEarly(true)
            }
        }
    }

    // 2. Disable resume AccountValidityMonitor check
    val avmClass = mutableClassDefBy(AccountValidityMonitorFingerprint.method.definingClass)
    val checkMethod = avmClass.methods.firstOrNull { m ->
        m.name != "<init>" && m.name != "<clinit>" && m.parameterTypes.isEmpty() && m.returnType == "V" &&
            m.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type?.contains("CheckAccountTask") == true
            } == true
    } ?: avmClass.methods.first { it.name == "d" && it.parameterTypes.isEmpty() && it.returnType == "V" }
    checkMethod.addInstruction(0, "return-void")

    // 3. Prevent MicroG failure path in frictionless eligibility check from clearing selected account
    val frictionClass = mutableClassDefBy(FrictionlessEligibilityTaskFingerprint.method.definingClass)
    val isClearCall: (MethodReference) -> Boolean = { ref ->
        ref.returnType == "V" && ref.parameterTypes.toList() == listOf("I") &&
            !ref.definingClass.startsWith("Landroid/") && !ref.definingClass.startsWith("Ljava/")
    }
    val eligMethod = frictionClass.methods.firstOrNull {
        it.parameterTypes.isEmpty() && it.returnType == "Z" && it.methodRefs().any(isClearCall)
    } ?: frictionClass.methods.first { it.name == "f" && it.parameterTypes.isEmpty() && it.returnType == "Z" }

    eligMethod.apply {
        val clearIdx = indexOfFirstInstructionOrThrow { getReference<MethodReference>()?.let(isClearCall) == true }
        val orig = getInstruction(clearIdx)
        val clearRef = orig.getReference<MethodReference>()!!
        val rx = (orig as? FiveRegisterInstruction)?.registerC ?: (orig as? RegisterRangeInstruction)?.startRegister
        val handlerCls = clearRef.definingClass
        val noArgClear = classDefByOrNull(handlerCls)?.methods?.firstOrNull { m ->
            m.name != "<init>" && m.name != "<clinit>" && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                m.methodRefs().filter { it.definingClass == handlerCls }.toList().let { calls ->
                    calls.size == 1 && calls[0].name == clearRef.name && calls[0].parameterTypes == clearRef.parameterTypes
                }
        }?.name ?: "p"

        Logger.getLogger("GmsCoreSystemCompat").info("Bound GmsCoreSystemCompat (avm=${avmClass.type}->${checkMethod.name}, frictionless=${frictionClass.type}->${eligMethod.name}, clear=$handlerCls->${clearRef.name} => $noArgClear, reg=$rx)")
        if (rx != null) {
            val isIface = orig.opcode == Opcode.INVOKE_INTERFACE || orig.opcode == Opcode.INVOKE_INTERFACE_RANGE
            val kind = if (isIface) "invoke-interface" else "invoke-virtual"
            val args = if (rx >= 16) "$kind/range { v$rx .. v$rx }" else "$kind { v$rx }"
            replaceInstruction(clearIdx, "$args, $handlerCls->$noArgClear()V")
        }
    }

    // 4. Bypass concurrent permission request crash guard
    PermissionCoordinatorRequestPermissionsFingerprint.methodOrNull?.let { m ->
        val insns = m.implementation?.instructions?.toList() ?: return@let
        val sizeIdx = insns.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL && it.getReference<MethodReference>()?.toString()?.contains("SparseArray;->size()I") == true }
        val branchRel = if (sizeIdx != -1) insns.drop(sizeIdx).indexOfFirst { it.opcode.name.startsWith("if-") } else -1
        if (branchRel != -1) mutableClassDefBy(m.definingClass).findMutableMethodOf(m).replaceInstruction(sizeIdx + branchRel, "nop")
    }

    // 5. Google Lens Binder caller_package spoofing
    LensActivityBinderHandshakeFingerprint.methodOrNull?.let { m ->
        val mm = mutableClassDefBy(m.definingClass).findMutableMethodOf(m)
        val insns = m.implementation?.instructions?.toList() ?: return@let
        val idx = insns.indexOfFirst { it.getReference<MethodReference>()?.let { r -> r.name == "getPackageName" && r.definingClass == "Landroid/content/Context;" } == true }
        val move = insns.getOrNull(idx + 1)
        if (idx != -1 && move?.opcode == Opcode.MOVE_RESULT_OBJECT) {
            mm.replaceInstruction(idx, "const-string v${(move as OneRegisterInstruction).registerA}, \"$PHOTOS_PACKAGE_NAME\"")
            mm.replaceInstruction(idx + 1, "nop")
        }
    }

    // 6. Suppress repeated 24-hour notification permission prompt
    SecondChanceNotificationOptInFingerprint.methodOrNull?.let { clinit ->
        mutableClassDefBy(clinit.definingClass).methods.filter { m ->
            (m.name != "<init>" && m.returnType == "V" && m.parameterTypes.toList() == listOf("Landroid/os/Bundle;")) ||
                m.referencesString("android.permission.POST_NOTIFICATIONS")
        }.forEach { it.addInstructions(0, "return-void") }
    }
}
