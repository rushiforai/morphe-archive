package app.voidhack.patches.applemusic.library

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21t
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SmartPlaylistPatchTest {
    private val obj = "Ljava/lang/Object;"
    private val screen = "Lcom/apple/android/music/library/fragments/LibraryDetailsPageFragment;"

    private fun method(name: String, argument: String, result: String) = ImmutableMethod(
        screen, name, listOf(ImmutableMethodParameter(argument, null, null)), result, 1,
        null, null, MutableMethodImplementation(4),
    ).toMutable()

    @Test
    fun readyLibraryNeverReceivesANullArtworkIdentifier() {
        // 7.0.3 reuses p0 for the identifier, 7.1.0 uses v0.
        for (id in listOf(2, 0)) {
            val apply = method("apply", obj, obj)
            apply.addInstructions(0, """
                invoke-static {v1}, LFactory;->identify(Lcom/apple/android/music/model/CollectionItemView;)LItemInfo;
                move-result-object v$id
                invoke-static {v$id}, Ljava/util/Collections;->singletonList($obj)Ljava/util/List;
                move-result-object v1
                invoke-static {v1}, LReadyLibrary;->queryArtworkForItems(Ljava/util/List;)V
                invoke-virtual {v$id}, LItemInfo;->release()V
                return-object p1
            """)
            val original = apply.instructions.toList()
            guardPlaylistArtwork(apply)
            val code = apply.instructions
            val branch = code[2] as Instruction21t
            assertEquals(Opcode.IF_NEZ, branch.opcode)
            assertEquals(id, branch.registerA)
            assertEquals(Opcode.RETURN_OBJECT, code[3].opcode)
            assertEquals(3, (code[3] as OneRegisterInstruction).registerA)
            assertEquals(branch.codeUnits + code[3].codeUnits, branch.codeOffset)
            original.drop(2).forEachIndexed { i, instruction -> assertSame(instruction, code[i + 4]) }
        }
    }

    @Test
    fun readsVisibilityAfterNativePreparationWithOriginalMenuAndFragment() {
        val prepare = method("onPrepareOptionsMenu", "Landroid/view/Menu;", "V")
        val wrapper = wrapPlaylistMenu(prepare, "${screen}->model:Lcom/apple/android/music/library/LibraryDetailsViewModel;")
        val code = wrapper.instructions
        fun target(index: Int) = ((code[index] as ReferenceInstruction).reference as MethodReference).name
        assertEquals("voidhackPrepareNativePlaylistMenu", target(0))
        assertEquals(Opcode.IGET_OBJECT, code[1].opcode)
        assertEquals("prepare", target(2))
        val native = code[0] as FiveRegisterInstruction
        val hook = code[2] as FiveRegisterInstruction
        assertEquals(native.registerC, hook.registerC)
        assertEquals(native.registerD, hook.registerE)
        assertEquals(Opcode.RETURN_VOID, code.last().opcode)
    }
}
