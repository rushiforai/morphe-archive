/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 */

package app.morphe.patches.shared.misc.debugging

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureFlagsHooksTest {
    private fun method(
        parameterTypes: List<String>,
        returnType: String,
        returnInstruction: String,
        static: Boolean
    ): MutableMethod {
        val accessFlags = AccessFlags.PUBLIC.value or if (static) AccessFlags.STATIC.value else 0

        return ImmutableMethod(
            "LTest;", "lookup", parameterTypes.map { ImmutableMethodParameter(it, null, null) }, returnType,
            accessFlags, null, null, MutableMethodImplementation(10)
        ).toMutable().apply {
            addInstructions(0, returnInstruction)
        }
    }

    @Test
    fun defaultParameterFollowsTheFlag() {
        assertTrue(method(listOf("I", "J", "D"), "D", "return-wide v0", false).hasDefaultValueParameter())
        assertTrue(method(listOf("J", "Z"), "Z", "return v0", false).hasDefaultValueParameter())
        assertTrue(method(listOf("Lcfg;", "J", "J"), "J", "return-wide v0", true).hasDefaultValueParameter())
    }

    @Test
    fun hotAndLegacyAccessorsHaveNoDefaultParameter() {
        assertFalse(method(listOf("I", "J"), "Z", "return v0", false).hasDefaultValueParameter())
        assertFalse(method(listOf("J"), "D", "return-wide v0", false).hasDefaultValueParameter())
        assertFalse(method(listOf("Lcfg;", "J"), "J", "return-wide v0", true).hasDefaultValueParameter())
    }
}
