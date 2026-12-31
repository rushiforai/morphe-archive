package io.github.materialcapsule.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Material Capsule's encrypted "Pro" entitlement reader.
 *
 * The obfuscated class and method names are intentionally not part of this
 * fingerprint. It is identified by its continuation parameter, its Object
 * return type, and the coroutine state-machine strings in its body.
 */
object EntitlementReaderFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(
        string("call to 'resume' before 'invoke' with coroutine"),
        string("yes"),
    ),
)

/**
 * The mapper that turns DataStore preferences into the Boolean emitted by the
 * app's "is Pro" flow. All premium gates observe that flow.
 *
 * The two filters capture the mapper's downstream collector field and its
 * `s03.b(Object, Continuation)` call, so the patch keeps working if R8 renames
 * the obfuscated classes or members in a later test build.
 */
object EntitlementFlowMapperFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "L"),
    filters = listOf(
        // First mapper instruction: the literal "yes" entitlement value.
        string("yes"),
        // The mapper reads its downstream Flow collector from `this` before
        // loading the coroutine state-machine message.
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "L",
        ),
        string("call to 'resume' before 'invoke' with coroutine"),
        // Forwarding to the original downstream collector preserves Flow's
        // suspension protocol instead of emitting outside a coroutine.
        methodCall(
            definingClass = "L",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;", "L"),
        ),
    ),
)
