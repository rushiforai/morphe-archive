package app.markerwidth.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*

/** Optional native settings integration. Discover the AndroidX adder from its semantics;
 * no dependency on another patch's class, storage, entry method or resources. */
internal fun BytecodePatchContext.wireSettings() {
    val activity=mutableClassDefByOrNull("Ljp/syoboi/a2chMate/activity/SettingActivity;")
    val group=classDefByOrNull("Landroidx/preference/PreferenceGroup;")
    val ext=mutableClassDefByOrNull("Lapp/markerwidth/extension/Settings;")
    val setter=group?.methods?.singleOrNull { m ->
        m.parameterTypes.map(CharSequence::toString)==listOf("Landroidx/preference/Preference;") && m.returnType=="Z" &&
        m.implementation?.instructions?.any { i ->
            val r=(i as? ReferenceInstruction)?.reference as? MethodReference
            r?.definingClass == "Ljava/util/Collections;" && r.name=="binarySearch"
        }==true
    }
    val marker=ext?.methods?.singleOrNull { it.name=="adder" && it.parameterTypes.isEmpty() && it.returnType=="Ljava/lang/String;" }
    val const=marker?.implementation?.instructions?.withIndex()?.singleOrNull {
        ((it.value as? ReferenceInstruction)?.reference as? StringReference)?.string=="unbound"
    }
    val hooks=listOf("onResume" to "bind","onPause" to "unbind").mapNotNull { (lifecycle,hook) ->
        val m=activity?.methods?.singleOrNull {it.name==lifecycle && it.returnType=="V" && it.parameterTypes.isEmpty()} ?: return@mapNotNull null
        val returns=m.implementation?.instructions?.withIndex()?.filter { it.value.opcode==Opcode.RETURN_VOID }?.map{it.index}.orEmpty()
        if(returns.isEmpty()) null else Triple(m,returns,hook)
    }
    if(setter==null||marker==null||const==null||hooks.size!=2||!setter.name.matches(Regex("[a-zA-Z0-9_$]+"))) {
        println("marker-width: optional settings unavailable (stock shape not identified); width remains enabled");return
    }
    val out=(const.value as OneRegisterInstruction).registerA
    marker.replaceInstruction(const.index,"const-string v$out, \"${setter.name}\"")
    for((m,returns,hook) in hooks) for(i in returns.reversed()) m.addInstruction(i,"invoke-static/range {p0 .. p0}, Lapp/markerwidth/extension/Settings;->$hook(Landroid/app/Activity;)V")
    println("marker-width: optional settings observer attached to native settings lifecycle")
}
