package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import java.io.ByteArrayInputStream
import kotlin.test.*

class StartupEditsTest {
    @Test
    fun `reject an unexpected startup body`() {
        val method = ImmutableMethod(StartupEdits.activityType, "onFlutterUiDisplayed", emptyList(), "V", 1,
            emptySet(), emptySet(), ImmutableMethodImplementation(3, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), emptyList(), emptyList()))
        val activity = MutableClass(ImmutableClassDef(StartupEdits.activityType, 1, "Ljava/lang/Object;", emptyList(), null,
            emptySet(), emptyList(), listOf(method)))
        assertFailsWith<PatchException> { StartupEdits.hook { activity } }
        assertEquals(listOf(Opcode.RETURN_VOID), activity.methods.single().implementation!!.instructions.map { it.opcode })
    }

    @Test
    fun `integration - exact original startup hook retains all original instructions`() {
        val dex = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(EduVulcanArchive.read("classes.dex")))
        val activity = MutableClass(dex.classes.single { it.type == StartupEdits.activityType })
        val method = activity.methods.single { it.name == "onFlutterUiDisplayed" }
        val original = method.implementation!!.instructions.toList()
        StartupEdits.hook { activity }
        val instructions = method.implementation!!.instructions.toList()
        val invoke = instructions.first() as FiveRegisterInstruction
        val reference = (invoke as ReferenceInstruction).reference as MethodReference
        assertEquals(Opcode.INVOKE_STATIC, invoke.opcode)
        assertEquals(BridgeEdits.helperType, reference.definingClass)
        assertEquals("start", reference.name)
        assertEquals(listOf("Landroid/app/Activity;"), reference.parameterTypes.map { it.toString() })
        assertEquals(1, invoke.registerCount)
        assertEquals(2, invoke.registerC)
        assertEquals(original, instructions.drop(1))
        assertFailsWith<PatchException> { StartupEdits.hook { activity } }
    }
}
