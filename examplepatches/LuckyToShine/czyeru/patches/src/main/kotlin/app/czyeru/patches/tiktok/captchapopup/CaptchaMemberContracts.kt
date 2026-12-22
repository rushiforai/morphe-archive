/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.captchapopup

import app.morphe.patcher.patch.PatchException
import app.czyeru.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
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
): Boolean {
    val pending = ArrayDeque<ClassDef>()
    val visited = HashSet<String>()
    pending.add(this)

    while (pending.isNotEmpty()) {
        val current = pending.removeFirst()
        if (!visited.add(current.type)) continue
        if (current.methods.any { method ->
                method.hasInstanceReceiver() &&
                    method.accessFlags and AccessFlags.PUBLIC.value != 0 &&
                    method.name == name &&
                    method.returnType == returnType &&
                    method.parameterTypes.map(CharSequence::toString) == parameterTypes
            }
        ) {
            return true
        }

        current.superclass?.let(resolve)?.let(pending::addLast)
        current.interfaces.forEach { type -> resolve(type.toString())?.let(pending::addLast) }
    }

    return false
}

/**
 * Validates every virtual call emitted by the risk-control service hook. Returns the callback and
 * the name of its failure notice: onFail, or on 48.3.2, where R8 renamed it (`LX/0DTP;->LIZ(I)V`),
 * the callback's one other `(I)V` beside its onSuccess(I, JSONObject).
 */
internal fun requireRiskControlMembers(
    requestType: String,
    callbackType: String,
    resolve: (String) -> ClassDef?,
): Pair<ClassDef, String> {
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
    val failure = if (callback.hasInstanceMethodInHierarchy(resolve, "onFail", "V", listOf("I"))) {
        "onFail"
    } else {
        callback.renamedFailure()
    }
    checkNotNull(failure) { "$feature: $callbackType has no onFail(I)V to refuse the request with." }
    return callback to failure
}

private fun ClassDef.renamedFailure(): String? {
    val declares = { name: String, parameters: List<String> ->
        methods.filter {
            it.hasInstanceReceiver() && it.accessFlags and AccessFlags.PUBLIC.value != 0 && it.returnType == "V" &&
                (name.isEmpty() || it.name == name) && it.parameterTypes.map(CharSequence::toString) == parameters
        }
    }
    if (declares("onSuccess", listOf("I", "Lorg/json/JSONObject;")).size != 1) return null
    return declares("", listOf("I")).singleOrNull()?.name
}

/**
 * What the LIVE host tells its callback when it has no Activity to show the puzzle on: the one
 * `()V` its own popCaptchaV2 invokes on [callbackType]. The callback's methods are renumbered every
 * build (LIZLLL on 47.4.3, LIZJ on 47.5.3, LIZIZ on 47.6.3), and that no-Activity branch is the
 * host's own way of dropping a request, so it is the notice the patch sends too.
 */
internal fun Method.liveDismissName(callbackType: String): String {
    val notices = implementation?.instructions
        ?.mapNotNull { it.getReference<MethodReference>() }
        .orEmpty()
        .filter { it.definingClass == callbackType && it.returnType == "V" && it.parameterTypes.isEmpty() }
        .map { it.name }
        .distinct()
    return notices.singleOrNull() ?: throw PatchException(
        "Hide CAPTCHA popups: expected the LIVE host to tell its callback one thing when it has " +
            "no Activity; found ${notices.ifEmpty { listOf("nothing") }.joinToString()}.",
    )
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
