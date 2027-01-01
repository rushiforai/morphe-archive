/*
 * The fingerprints of the commands are based on the "Playlist track tap action" patch of Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3446
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package io.github.jibrilfr.truequeue.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

/** Runs the command of what the user tapped. Every tap of the app goes through it. */
internal object RunCommandFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/util/Map;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/concurrent/Executor;", name = "execute"),
        string("Unknown command not resolved", StringComparisonType.CONTAINS),
    ),
)

internal fun commandType() = RunCommandFingerprint.originalMethod.parameterTypes.first().toString()

/** Reads a message of any class. Other patches can add their own copy of the library of the messages. */
private object ParseMessageFingerprint : Fingerprint(
    name = "parseFrom",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("L", "[B", "Lcom/google/protobuf/ExtensionRegistryLite;"),
    returnType = "L",
    custom = { method, classDef ->
        method.returnType == classDef.type && classDef.type in supertypes(commandType())
    },
)

/** If the app sends or receives this type. */
internal fun isMessage(type: String) = ParseMessageFingerprint.originalMethod.definingClass in supertypes(type)

/** Reads a message from an array of bytes. The registers can be the same, except the one of the registry. */
private fun parseMessage(type: String, bytes: String, result: String, registry: String): String {
    val registryType = "Lcom/google/protobuf/ExtensionRegistryLite;"
    // Every class of messages keeps an empty one, which is needed to read others.
    val empty = classDefBy(type).staticFields.single { it.type == type }
    return """
        invoke-static { }, $registryType->getGeneratedRegistry()$registryType
        move-result-object $registry
        sget-object $result, $empty
        invoke-static { $result, $bytes, $registry }, ${ParseMessageFingerprint.originalMethod}
        move-result-object $result
        check-cast $result, $type
    """
}

/** Reads a command from the array of bytes in p1. It ends in v0, and v1 is used too. */
internal fun parseCommand() = parseMessage(commandType(), bytes = "p1", result = "v0", registry = "v1")

/**
 * Lets the extension change a message that this method receives, before the method uses it.
 *
 * @param parameter The index of the message in the parameters.
 * @param change A static method that gets the message as bytes, and gives the new one, or null to change nothing.
 */
internal fun MutableMethod.changeMessage(parameter: Int, change: String) {
    val type = parameterTypes[parameter].toString()
    // The parameters before this one are all objects or small numbers, which take a single register.
    val message = "p${parameter + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1}"
    addInstructions(
        0,
        """
            if-eqz $message, :unchanged
            invoke-virtual { $message }, $type->toByteArray()[B
            move-result-object t0
            invoke-static { t0 }, $change([B)[B
            move-result-object t0
            if-eqz t0, :unchanged
            ${parseMessage(type, bytes = "t0", result = "t1", registry = "t2")}
            move-object $message, t1
            :unchanged
            nop
        """,
    )
}
