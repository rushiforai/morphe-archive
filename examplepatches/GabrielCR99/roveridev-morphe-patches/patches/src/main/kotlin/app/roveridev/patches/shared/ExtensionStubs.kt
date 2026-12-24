/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/**
 * Replaces a stub method of an extension class with a new body.
 *
 * Extension code cannot reference obfuscated app classes, or values only known at patch time,
 * so it declares a stub, and the patch fills it in with smali. The new method keeps the stub's
 * signature and access flags.
 */
internal fun replaceExtensionStub(classType: String, methodName: String, registers: Int, smali: String) {
    mutableClassDefBy(classType).apply {
        val stub = methods.single { it.name == methodName }
        methods.remove(stub)
        methods.add(
            ImmutableMethod(
                type,
                stub.name,
                stub.parameters,
                stub.returnType,
                stub.accessFlags,
                null,
                null,
                MutableMethodImplementation(registers),
            ).toMutable().apply { addInstructions(0, smali) },
        )
    }
}
