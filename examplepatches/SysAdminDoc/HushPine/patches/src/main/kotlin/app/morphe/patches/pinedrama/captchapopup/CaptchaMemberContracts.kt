/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.captchapopup

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import java.util.ArrayDeque

/** True when this method has an instance receiver and can use p0 as that receiver. */
internal fun Method.hasInstanceReceiver(): Boolean =
    accessFlags and AccessFlags.STATIC.value == 0

/** The invoke opcode family required by a value whose declared type is this class or interface. */
internal fun ClassDef.instanceInvokeKind(): String =
    if (accessFlags and AccessFlags.INTERFACE.value != 0) "invoke-interface" else "invoke-virtual"

/**
 * Finds a public instance method using the same superclass and superinterface resolution available to
 * an invoke on [type]. Dexlib's [ClassDef.methods] contains declared members only, while a legal
 * callback or request can inherit the member the injected invoke names.
 */
internal fun ClassDef.hasInstanceMethodInHierarchy(
    resolve: (String) -> ClassDef?,
    name: String,
    returnType: String,
    parameterTypes: List<String>,
): Boolean = name in instanceMethodNamesInHierarchy(resolve, returnType, parameterTypes)

/** The names of the public instance methods of this shape that an invoke on this type can reach. */
internal fun ClassDef.instanceMethodNamesInHierarchy(
    resolve: (String) -> ClassDef?,
    returnType: String,
    parameterTypes: List<String>,
): Set<String> {
    val names = LinkedHashSet<String>()
    val pending = ArrayDeque<ClassDef>()
    val visited = HashSet<String>()
    pending.add(this)

    while (pending.isNotEmpty()) {
        val current = pending.removeFirst()
        if (!visited.add(current.type)) continue
        current.methods.filterTo(ArrayList()) { method ->
            method.hasInstanceReceiver() &&
                method.accessFlags and AccessFlags.PUBLIC.value != 0 &&
                method.returnType == returnType &&
                method.parameterTypes.map(CharSequence::toString) == parameterTypes
        }.mapTo(names) { it.name }

        current.superclass?.let(resolve)?.let(pending::addLast)
        current.interfaces.forEach { type -> resolve(type.toString())?.let(pending::addLast) }
    }

    return names
}

/**
 * The name of the risk control callback's failure method: `onFail(I)V`, or where R8 renamed it,
 * the callback's one other `(I)V` method (`LIZ` on 48.3.3, beside `onSuccess(ILorg/json/JSONObject;)V`;
 * RiskControlService.execute calls it with 998 when a dialog is already up). Null when neither holds.
 */
internal fun ClassDef.riskControlFailName(resolve: (String) -> ClassDef?): String? {
    val names = instanceMethodNamesInHierarchy(resolve, "V", listOf("I"))
    return if ("onFail" in names) "onFail" else names.singleOrNull()
}

/** Validates every virtual call emitted by the risk-control service hook. */
internal fun requireRiskControlMembers(
    requestType: String,
    callbackType: String,
    resolve: (String) -> ClassDef?,
): ClassDef {
    val feature = "Hide the risk control CAPTCHA"
    val request = resolve(requestType)
        ?: throw PatchException("$feature: $requestType is not a class in this build.")
    for ((getter, returns) in listOf(
        "getActivity" to "Landroid/app/Activity;",
        "getServiceType" to "Ljava/lang/String;",
    )) {
        check(request.hasInstanceMethodInHierarchy(resolve, getter, returns, emptyList())) {
            "$feature: $requestType has no $getter()$returns."
        }
    }

    val callback = resolve(callbackType)
        ?: throw PatchException("$feature: $callbackType is not a class in this build.")
    checkNotNull(callback.riskControlFailName(resolve)) {
        "$feature: $callbackType has no onFail(I)V, or one (I)V method in its place, to refuse the request with."
    }
    return callback
}

/** Builds a dismiss call only after its inherited instance-method contract has been proved. */
internal fun captchaDismissCall(
    type: String,
    name: String,
    resolve: (String) -> ClassDef?,
): String {
    val callback = resolve(type)
        ?: throw PatchException("Hide CAPTCHA popups: $type is not a class in this build.")
    if (!callback.hasInstanceMethodInHierarchy(resolve, name, "V", emptyList())) {
        throw PatchException("Hide CAPTCHA popups: $type has no $name()V to dismiss the request with.")
    }
    return "${callback.instanceInvokeKind()}/range {p3 .. p3}, $type->$name()V"
}
