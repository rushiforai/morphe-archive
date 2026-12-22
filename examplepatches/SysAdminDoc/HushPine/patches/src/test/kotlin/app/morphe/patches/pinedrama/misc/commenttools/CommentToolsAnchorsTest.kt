package app.morphe.patches.pinedrama.misc.commenttools

import app.morphe.Fixtures
import app.morphe.patches.pinedrama.misc.translation.BaseCommentCellBindFingerprint
import app.morphe.patches.pinedrama.misc.translation.CommentListLoadedFingerprint
import app.morphe.takes
import app.morphe.util.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Where Comment tools meets each comment row and each loaded page, held to every PineDrama build
 * the bundle declares. The row hook takes the comment the bind reads off the item it was handed,
 * straight after the PowerCell's own bind and ahead of every branch, in a register a plain
 * invoke-static can name; the state holder Translate comments reads is filled only on the
 * translation branch.
 */
class CommentToolsAnchorsTest {
    @Test
    fun `the row hook, the list hook and the block endpoint resolve on each declared build`() {
        Fixtures.forEachDeclared { apk ->
            val classes = HashMap<String, ClassDef>()
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) classes.putIfAbsent(classDef.type, classDef)
            }
            val version = Fixtures.versionOf(apk)
            fun matches(fingerprint: app.morphe.patcher.Fingerprint) = classes.values.flatMap { classDef ->
                classDef.methods.filter { fingerprint.takes(it, classDef) }
            }

            val binds = matches(BaseCommentCellBindFingerprint)
            assertEquals("$version: the cell bind fingerprint takes ${binds.map { "${it.definingClass}->${it.name}" }}",
                1, binds.size)
            val bind = binds.single()
            // Throws when the bind branches before reading the comment.
            val (index, register) = bind.commentBindSite()
            assertTrue("$version: the comment sits in v$register", register <= 15)
            // The row's view needs a low register of its own there, taken the way the patch takes it.
            bind.getFreeRegisterProvider(index, 1, listOf(register)).getFreeRegister4Bit()
            // The comment comes off the item this bind was handed, not off something the cell kept.
            val instructions = bind.implementation!!.instructions.toList()
            val receiver = (instructions[index - 2] as FiveRegisterInstruction).registerC
            val item = bind.implementation!!.registerCount - 1
            val copies = instructions.take(index - 2).any {
                it.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
                    (it as TwoRegisterInstruction).registerA == receiver && it.registerB == item
            }
            assertTrue("$version: the comment is read off v$receiver, not the bound item v$item", receiver == item || copies)

            assertEquals("$version: the loaded comment list", 1, matches(CommentListLoadedFingerprint).size)
            assertEquals("$version: PineDrama's block endpoint", 1, matches(CommentBlockServiceFingerprint).size)
        }
    }

    @Test
    fun `the patch hands both hooks and its status flag to the extension`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/misc/commenttools/CommentToolsPatch.kt").readText()
        listOf(
            "->registerCommentCell(Landroid/view/View;Ljava/lang/Object;)V",
            "->onCommentListLoaded(Ljava/lang/Object;)V",
            "SettingsStatus;->enableCommentTools()V",
        ).forEach { call -> assertTrue("CommentToolsPatch.kt calls $call", call in source) }
    }
}
