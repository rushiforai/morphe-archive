package app.polishapps.patches.blix.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.polishapps.patches.inpost.shared.singleClass
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal fun Method.calls(predicate: (MethodReference) -> Boolean) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let(predicate) == true
} == true

private fun Method.hasPath(path: String) = annotations.any { annotation ->
    annotation.elements.any { (it.value as? StringEncodedValue)?.value == path }
}

/** The Retrofit interface of Blix's ad server, api.adsrvr.io. */
internal fun BytecodePatchContext.adServerApi(): ClassDef = singleClass("ad server API") { classDef ->
    classDef.methods.any { it.hasPath("ad/insert") }
}
