package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LocketChatWallpaperPatchTest {
    @Test
    fun `adds the wallpaper to the tagged message list modifier`() {
        val method = method(40, emptyList(), """
            const-string v4, "conversation-messages"
            invoke-static {v1, v4}, Ledh;->g0(La5a;Ljava/lang/String;)La5a;
            move-result-object v16
            invoke-static/range {v16 .. v29}, $column
            return-void
        """.trimIndent())

        method.hookConversationWallpaper()

        val body = method.instructions.toList()
        assertEquals("Lz07;->b:Ljava/util/List;", (body[3] as ReferenceInstruction).reference.toString())
        assertEquals(12, (body[3] as TwoRegisterInstruction).registerB)
        val invoke = body[5] as FiveRegisterInstruction
        assertEquals(listOf(4, 1), listOf(invoke.registerC, invoke.registerD))
        assertEquals(hook, (invoke as ReferenceInstruction).reference.toString())
        assertEquals(16, (body[6] as OneRegisterInstruction).registerA)
        assertEquals(column, (body[8] as ReferenceInstruction).reference.toString())
    }

    @Test
    fun `adds the wallpaper to the direct conversation message list modifier`() {
        val method = method(31, emptyList(), """
            const-string v6, "conversation-messages"
            invoke-static {v2, v6}, Ledh;->g0(La5a;Ljava/lang/String;)La5a;
            move-result-object v20
            invoke-static/range {v5 .. v18}, $column
            return-void
        """.trimIndent())

        method.hookDirectConversationWallpaper()

        val body = method.instructions.toList()
        assertEquals("Lwi4;->a:Lqi4;", (body[4] as ReferenceInstruction).reference.toString())
        assertEquals(0, (body[4] as TwoRegisterInstruction).registerB)
        assertEquals("Lqi4;->a:Ldg4;", (body[5] as ReferenceInstruction).reference.toString())
        assertEquals("Ldg4;->a:Ljava/util/List;", (body[6] as ReferenceInstruction).reference.toString())
        val invoke = body[7] as FiveRegisterInstruction
        assertEquals(listOf(6, 7), listOf(invoke.registerC, invoke.registerD))
        assertEquals(hook, (invoke as ReferenceInstruction).reference.toString())
        assertEquals(20, (body[8] as OneRegisterInstruction).registerA)
        assertEquals(20, (body[9] as OneRegisterInstruction).registerA)
        assertEquals(column, (body[10] as ReferenceInstruction).reference.toString())
    }

    @Test
    fun `restores the sheet list argument after passing conversation state to the hook`() {
        val method = method(85, listOf("Lz07;"), """
            const/4 v3, 0x0
            invoke-static/range {v0 .. v13}, $column
            return-void
        """.trimIndent())

        method.hookConversationSheetWallpaper()

        val body = method.instructions.toList()
        val invoke = body[3] as FiveRegisterInstruction
        assertEquals(listOf(0, 3), listOf(invoke.registerC, invoke.registerD))
        assertEquals(hook, (invoke as ReferenceInstruction).reference.toString())
        assertEquals(0, (body[4] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.CONST_4, body[6].opcode)
        assertEquals(3, (body[6] as OneRegisterInstruction).registerA)
        assertEquals(column, (body[7] as ReferenceInstruction).reference.toString())
    }

    @Test
    fun `rejects a list whose modifier register changed`() {
        val method = method(85, listOf("Lz07;"), """
            invoke-static/range {v1 .. v14}, $column
            return-void
        """.trimIndent())

        assertFailsWith<PatchException> { method.hookConversationSheetWallpaper() }
    }

    private fun method(registers: Int, parameters: List<String>, smali: String): MutableMethod {
        val type = "LTest;"
        val access = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
        val original = ImmutableMethod(type, "test", parameters.map { ImmutableMethodParameter(it, null, null) },
            "V", access, null, null, MutableMethodImplementation(registers))
        val mutableClass = ImmutableClassDef(type, AccessFlags.PUBLIC.value, "Ljava/lang/Object;",
            emptyList(), null, emptySet(), emptyList(), listOf(original)).toMutable()
        return mutableClass.methods.single().apply { addInstructions(0, smali) }
    }

    private companion object {
        const val column = "Lggh;->j(La5a;Lgz8;Ld3b;ZLfs0;Lni1;Ly06;ZLs1b;Lo34;Lkotlin/jvm/functions/Function1;Lso6;II)V"
        const val hook = "Lme/toidicakhia/extension/locket/chat/LocketChatWallpaper;" +
            "->background(Ljava/lang/Object;Ljava/util/List;)Ljava/lang/Object;"
    }
}
