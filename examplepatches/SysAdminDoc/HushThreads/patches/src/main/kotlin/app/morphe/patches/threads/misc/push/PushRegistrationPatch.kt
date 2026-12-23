/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * The fix follows an idea in Reseam's patches (Reseam/patches on GitHub, AGPL-3.0).
 * None of its code is used. Read on 457 and 458 (2026-12-08).
 */
package app.morphe.patches.threads.misc.push

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.EXTENSION_ROOT
import app.morphe.patches.threads.misc.settings.sendToStandIn
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Fix notification setup crash"

/** The package Firebase's legacy push sign-up aims its identifying Intent at. Only that sign-up holds it. */
internal const val INVALID_PACKAGE = "com.google.example.invalidpackage"

internal const val GET_BROADCAST =
    "Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;"
internal const val SET_PACKAGE = "Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;"
internal const val PUSH_REGISTRATION = "$EXTENSION_PACKAGE/misc/PushRegistration;"
internal const val IMMUTABLE_BROADCAST =
    "$PUSH_REGISTRATION->immutableBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;"

/** The push sign-up's method and the index of its getBroadcast call. */
internal data class PushBroadcast(val method: Method, val call: Int)

/**
 * Stops the crash Threads' old push sign-up hits on Android 12 and later.
 *
 * Threads still carries Firebase's legacy way of asking Google Play services for a push token. It
 * identifies the app to Play services with a broadcast PendingIntent around an Intent aimed at
 * [INVALID_PACKAGE], made with flags 0. Android 12 refuses a PendingIntent that names neither
 * FLAG_IMMUTABLE nor FLAG_MUTABLE from an app that targets it, Threads does, and the sign-up catches
 * only IOException, so the IllegalArgumentException ends the process. Threads takes that path only
 * when Play services is older than 12.0 or answers that the newer sign-up isn't supported. The
 * getBroadcast call is sent to the extension, which adds FLAG_IMMUTABLE and makes the same call. The
 * Intent and its package are built as Threads builds them, and nothing else in the method changes.
 *
 * The method is the one holding [INVALID_PACKAGE], with exactly one getBroadcast call, whose Intent
 * is the one it aimed at a package. The patch refuses rather than guessing when it finds otherwise.
 */
@Suppress("unused")
val fixPushRegistrationPatch = patch(
    name = PATCH,
    description = "Stops a crash Threads can hit on Android 12 and later when it signs up for notifications the old " +
        "way, which it only does when Google Play services is very old or turns down the newer way. Notifications " +
        "work as before. Works as soon as you patch it in, with no switch.",
    default = true,
) {
    category("Fixes")
    dependsOn(settingsPatch, threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("fixPushRegistration")
        val site = pushSignUpBroadcast()
        mutableClassDefBy(site.method.definingClass).findMutableMethodOf(site.method)
            .sendToStandIn(site.call, IMMUTABLE_BROADCAST)
        enableStatus("fixPushRegistration")
    }
}

/** Finds the push sign-up's getBroadcast call, read apart from the change so a test can check it. */
internal fun pushSignUpBroadcast(): PushBroadcast {
    val method = classDefByStrings(INVALID_PACKAGE, StringComparisonType.EQUALS)
        .filterNot { it.type.startsWith(EXTENSION_ROOT) }
        .flatMap { it.methods }
        .filter { it.holds(INVALID_PACKAGE) }
        .distinctBy { it.signature() }
        .singleOrPatchException("$PATCH: the push sign-up, the method holding \"$INVALID_PACKAGE\"")
    val body = method.implementation!!.instructions.toList()
    val call = body.indices.filter { body[it].calls(GET_BROADCAST) }
        .singleOrPatchException("$PATCH: ${method.signature()}'s getBroadcast call")
    val intent = body[call].arguments().getOrNull(2)
        ?: throw PatchException("$PATCH: ${method.signature()}'s getBroadcast call has no Intent")
    if ((0 until call).none { body[it].calls(SET_PACKAGE) && body[it].arguments().firstOrNull() == intent }) {
        throw PatchException("$PATCH: ${method.signature()} wraps an Intent it didn't aim at a package")
    }
    return PushBroadcast(method, call)
}

private fun Instruction.calls(signature: String): Boolean =
    (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE || opcode == Opcode.INVOKE_VIRTUAL ||
        opcode == Opcode.INVOKE_VIRTUAL_RANGE) && getReference<MethodReference>()?.let(::signatureOf) == signature

private fun Instruction.arguments(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun Method.holds(value: String): Boolean =
    implementation?.instructions?.any { it.getReference<StringReference>()?.string == value } == true

private fun signatureOf(reference: MethodReference) =
    "${reference.definingClass}->${reference.name}(${reference.parameterTypes.joinToString("")})${reference.returnType}"

private fun Method.signature() = signatureOf(this)
