/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.patches.music.utils.playermenu

import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerMenuItemMethodTest {
    private val method = buildAddMenuItemMethod(
        "LMenuItems;",
        "Lapp/morphe/extension/music/patches/VideoEffectMenuPatch;",
        "VideoEffect",
        "LMenuItem;->DEFAULT_INSTANCE:LMenuItem;",
        "LParser;->parseFrom(LParser;[B)LParser;"
    )

    private val code by lazy { method.implementation!!.instructions.toList() }

    @Test
    fun methodIsPrivateStaticAndMapsTheListOfTheAppToAList() {
        assertEquals("patch_addVideoEffectMenuItem", method.name)
        assertEquals("Ljava/util/List;", method.returnType)
        assertEquals(listOf("Ljava/util/List;"), method.parameterTypes.map(CharSequence::toString))
        assertEquals(AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, method.accessFlags)
    }

    @Test
    fun itemIsAskedFromTheExtensionBeforeTheAppItemIsParsedAndInserted() {
        val calls = code.filter { it.opcode == Opcode.INVOKE_STATIC }
            .map { it.getReference<MethodReference>()!! }

        assertEquals(
            listOf("getVideoEffectMenuItem", "parseFrom", "addVideoEffectMenuItem"),
            calls.map { it.name }
        )
        assertEquals("Lapp/morphe/extension/music/patches/VideoEffectMenuPatch;", calls[0].definingClass)
        assertEquals("LParser;", calls[1].definingClass)
        assertEquals("Lapp/morphe/extension/music/patches/VideoEffectMenuPatch;", calls[2].definingClass)
        val defaultInstance = code.single { it.opcode == Opcode.SGET_OBJECT }.getReference<FieldReference>()!!
        assertEquals("LMenuItem;", defaultInstance.type)
    }

    @Test
    fun noItemFromTheExtensionReturnsTheListOfTheAppUnchanged() {
        val jump = code.single { it.opcode == Opcode.IF_EQZ } as BuilderInstruction21t
        val lastIndex = code.lastIndex

        assertEquals(Opcode.RETURN_OBJECT, code[lastIndex].opcode)
        // The jump skips the parse and the insert, and lands on the return of the list in p0.
        assertEquals(lastIndex, jump.target.location.index)
        assertTrue(code.indexOf(jump) < code.indexOfFirst { it.opcode == Opcode.SGET_OBJECT })
    }

    @Test
    fun itemsOfTwoPatchesGetMethodsOfTheirOwn() {
        val startTime = buildAddMenuItemMethod(
            "LMenuItems;",
            "Lapp/morphe/extension/music/patches/SaveStartTimePatch;",
            "StartTime",
            "LMenuItem;->DEFAULT_INSTANCE:LMenuItem;",
            "LParser;->parseFrom(LParser;[B)LParser;"
        )

        assertEquals("patch_addStartTimeMenuItem", startTime.name)
        assertTrue(startTime.name != method.name)
    }
}
