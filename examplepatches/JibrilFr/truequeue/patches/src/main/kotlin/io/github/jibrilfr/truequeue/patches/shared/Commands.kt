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
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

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

/** Every message creates an empty one of its class, which is needed to read others. */
private object EmptyCommandFingerprint : Fingerprint(
    definingClass = { commandType() },
    name = "<clinit>",
    filters = listOf(
        fieldAccess(definingClass = { commandType() }, type = { commandType() }, opcode = Opcode.SPUT_OBJECT),
    ),
)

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

/** Reads a command from the array of bytes in p1. It ends in v0, and v1 is used too. */
internal fun parseCommand(): String {
    val emptyCommand = EmptyCommandFingerprint.instructionMatches.single().fieldReference
    val registry = "Lcom/google/protobuf/ExtensionRegistryLite;"
    return """
        sget-object v0, $emptyCommand
        invoke-static { }, $registry->getGeneratedRegistry()$registry
        move-result-object v1
        invoke-static { v0, p1, v1 }, ${ParseMessageFingerprint.originalMethod}
        move-result-object v0
        check-cast v0, ${commandType()}
    """
}
