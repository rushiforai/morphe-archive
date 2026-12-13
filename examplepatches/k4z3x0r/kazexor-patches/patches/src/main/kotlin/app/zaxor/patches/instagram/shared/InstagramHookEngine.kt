/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramHookEngine.kt
// Kotlin / Morphe Patcher / Register-isolated zero-clobber bootstrap & feature registration engine

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.instagram.shared.InstagramConstants.APP_SHELL_TYPE
import app.zaxor.patches.instagram.shared.InstagramConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val BOOTSTRAP_HELPER_NAME = "zaxorIgBootstrap"

/**
 * Ensures a register-isolated {@code private static zaxorIgBootstrap(Context)V} helper exists on
 * {@code com.instagram.app.InstagramAppShell} and is invoked via a single zero-clobber
 * {@code invoke-static/range {p0 .. p0}} immediately after {@code super.onCreate()}.
 */
internal fun BytecodePatchContext.ensureInstagramBootstrap(): MutableMethod {
    val shellClass = mutableClassDefBy(APP_SHELL_TYPE)
    val existing = shellClass.methods.firstOrNull {
        it.name == BOOTSTRAP_HELPER_NAME &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
            it.returnType == "V"
    }
    if (existing != null) return existing

    val onCreate = shellClass.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Instagram X0R: $APP_SHELL_TYPE.onCreate()V not found")

    val helper = ImmutableMethod(
        shellClass.type,
        BOOTSTRAP_HELPER_NAME,
        listOf(ImmutableMethodParameter("Landroid/content/Context;", null, "ctx")),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(2),
    ).toMutable()

    helper.addInstructions(
        0,
        """
            invoke-static {p0}, $HOOKS_CLASS->onAppCreate(Landroid/content/Context;)V
            return-void
        """.trimIndent(),
    )
    shellClass.methods.add(helper)

    val insns = onCreate.implementation?.instructions?.toList().orEmpty()
    val superIdx = insns.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_SUPER &&
            ((ins as ReferenceInstruction).reference as? MethodReference)?.name == "onCreate"
    }
    val insertAt = if (superIdx >= 0) superIdx + 1 else 0
    onCreate.addInstructions(
        insertAt,
        "invoke-static/range {p0 .. p0}, ${shellClass.type}->$BOOTSTRAP_HELPER_NAME(Landroid/content/Context;)V",
    )
    return helper
}

/** Registers a Morphe patch feature ID inside the register-isolated bootstrap helper. */
internal fun BytecodePatchContext.markInstagramFeatureApplied(featureId: String) {
    val helper = ensureInstagramBootstrap()
    helper.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $HOOKS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}
