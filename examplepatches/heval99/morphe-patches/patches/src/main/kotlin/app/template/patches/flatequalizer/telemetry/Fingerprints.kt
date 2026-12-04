package app.template.patches.flatequalizer.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val SINGULAR = "Lcom/singular/sdk/Singular;"

// The suspend body that reads the saved "app_instance_id" and otherwise asks Firebase Analytics for
// the instance id (stock waits up to 120 s once, then falls back to a saved random UUID).
internal object AppInstanceIdCoroutineFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    strings = listOf("app_instance_id"),
)

// The suspend entry that builds that coroutine ("get the analytics user id"). Found as the one
// method that creates the coroutine class; PremiumHelper's startup and Toto await its result.
internal fun BytecodePatchContext.appInstanceIdEntry(): MutableMethod {
    val coroutine = AppInstanceIdCoroutineFingerprint.classDef.type
    return Fingerprint(
        returnType = "Ljava/lang/Object;",
        custom = { method, _ ->
            method.parameterTypes.size == 1 && method.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as? TypeReference)?.type == coroutine
            } == true
        },
    ).method
}

/**
 * The two field references stock reads right before the "app_instance_id" const-string in the
 * coroutine: entry object -> PremiumHelper preferences holder, then holder -> SharedPreferences.
 * Returned as smali field operands (`Lowner;->name:Ltype;`), so no obfuscated name is hard-coded.
 */
internal fun BytecodePatchContext.appInstanceIdFields(): Pair<String, String> {
    val insns = AppInstanceIdCoroutineFingerprint.method.implementation!!.instructions.toList()
    val at = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "app_instance_id" }
    fun field(index: Int) = (insns.getOrNull(index) as? ReferenceInstruction)
        ?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.reference as? FieldReference
    val holder = field(at - 2)
    val prefs = field(at - 1)
    if (at < 2 || holder == null || prefs == null || prefs.type != "Landroid/content/SharedPreferences;" || holder.type != prefs.definingClass) {
        throw PatchException("Disable telemetry: the field chain before \"app_instance_id\" is not holder -> SharedPreferences")
    }
    fun FieldReference.smali() = "$definingClass->$name:$type"
    return holder.smali() to prefs.smali()
}