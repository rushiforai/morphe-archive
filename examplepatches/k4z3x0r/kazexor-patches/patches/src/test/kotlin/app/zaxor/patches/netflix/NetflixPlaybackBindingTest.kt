/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.netflix

import app.zaxor.patches.netflix.playback.locateSkipCta
import app.zaxor.patches.netflix.playback.locateSerializedGetters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private fun singleton(register: Int, type: String) =
    ImmutableInstruction21c(Opcode.SGET_OBJECT, register, ImmutableFieldReference(type, "a", type))

private fun call(opcode: Opcode, owner: String, name: String, params: List<String>, ret: String, vararg regs: Int) =
    ImmutableInstruction35c(
        opcode, regs.size,
        regs.getOrElse(0) { 0 }, regs.getOrElse(1) { 0 }, regs.getOrElse(2) { 0 }, 0, 0,
        ImmutableMethodReference(owner, name, params, ret),
    )

private fun equalsCall(state: Int, other: Int) = call(
    Opcode.INVOKE_VIRTUAL, "Ljava/lang/Object;", "equals", listOf("Ljava/lang/Object;"), "Z", state, other,
)

private fun label(register: Int, id: Long) = ImmutableInstruction31i(Opcode.CONST, register, id.toInt())

private fun text(value: String) =
    ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference(value))

private val labels = mapOf(1L to "SKIP INTRO", 2L to "SKIP", 3L to "SKIP RECAP")

class NetflixPlaybackBindingTest {

    // Same shape as the 74920 composable: a self-typed style enum is loaded before the first guard.
    private val composable: List<Instruction> = listOf(
        singleton(3, "Lo/Style;"),
        singleton(8, "Lo/Recap;"),
        equalsCall(1, 8),
        label(8, 2),
        label(8, 3),
        singleton(8, "Lo/Intro;"),
        equalsCall(1, 8),
        label(9, 1),
        call(Opcode.INVOKE_DIRECT, "Lo/Click;", "<init>", listOf("Lo/A;", "Ljava/lang/Object;", "B"), "V", 2, 9, 1),
    )

    @Test
    fun `skip states follow their label text, not their load order`() {
        val found = locateSkipCta(composable) { labels[it] }
        assertEquals("o.Intro", found.introState)
        assertEquals("o.Recap", found.recapState)
        assertEquals(1, found.stateRegister)
        assertEquals(2, found.clickRegister)
        assertEquals(8, found.clickInitIndex)
    }

    @Test
    fun `missing label fails instead of guessing`() {
        assertFailsWith<IllegalStateException> { locateSkipCta(composable) { null } }
    }

    private fun method(owner: String, name: String, ret: String, insns: List<Instruction>?) = ImmutableMethod(
        owner, name, emptyList(), ret,
        AccessFlags.PUBLIC.value or (if (insns == null) AccessFlags.ABSTRACT.value else 0),
        emptySet(), emptySet(),
        insns?.let { ImmutableMethodImplementation(4, it, null, null) },
    )

    private fun type(name: String, interfaces: List<String>, methods: List<ImmutableMethod>) = ImmutableClassDef(
        name, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", interfaces, null, emptySet(), emptyList(), methods,
    )

    private fun serialize(getter: String, key: String) = listOf(
        call(Opcode.INVOKE_VIRTUAL, "Lo/Profile;", getter, emptyList(), "Z", 1),
        text(key),
        call(
            Opcode.INVOKE_VIRTUAL, "Lorg/json/JSONObject;", "put",
            listOf("Ljava/lang/String;", "Z"), "Lorg/json/JSONObject;", 0, 2, 3,
        ),
    )

    @Test
    fun `every implementation of the profile interface is bound, serializer or not`() {
        val getter = emptyList<Instruction>()
        val classes = listOf(
            type("Lo/IProfile;", emptyList(), listOf(method("Lo/IProfile;", "r", "Z", null))),
            type(
                "Lo/Profile;", listOf("Lo/IProfile;"),
                listOf(
                    method("Lo/Profile;", "r", "Z", getter),
                    method("Lo/Profile;", "toJson", "V", serialize("r", "autoPlayOn")),
                ),
            ),
            type("Lo/Other;", listOf("Lo/IProfile;"), listOf(method("Lo/Other;", "r", "Z", getter))),
        )
        val found = locateSerializedGetters(classes, setOf("autoPlayOn", "disableVideoMerchAutoPlay"))
        assertEquals(setOf("Lo/Profile;" to "r", "Lo/Other;" to "r"), found["autoPlayOn"])
        assertEquals(null, found["disableVideoMerchAutoPlay"])
    }
}
