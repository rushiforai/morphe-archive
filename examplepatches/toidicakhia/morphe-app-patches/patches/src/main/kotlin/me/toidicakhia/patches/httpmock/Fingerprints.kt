package me.toidicakhia.patches.httpmock

import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val VIP_CONFIG_CLASS = "Lcom/mock/sample/respository/model/VipConfigModel;"

internal fun fieldNames(method: com.android.tools.smali.dexlib2.iface.Method): List<String> =
    method.implementation?.instructions
        ?.filterIsInstance<ReferenceInstruction>()
        ?.mapNotNull { (it.reference as? FieldReference)?.name }
        .orEmpty()

internal fun hasMethodCall(method: com.android.tools.smali.dexlib2.iface.Method): Boolean =
    method.implementation?.instructions
        ?.filterIsInstance<ReferenceInstruction>()
        ?.any { it.reference is MethodReference } == true
