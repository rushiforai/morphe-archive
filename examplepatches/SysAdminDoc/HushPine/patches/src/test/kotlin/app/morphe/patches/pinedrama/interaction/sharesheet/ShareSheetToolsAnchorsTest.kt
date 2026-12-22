package app.morphe.patches.pinedrama.interaction.sharesheet

import app.morphe.Fixtures
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Where Share sheet tools meets PineDrama's share model, held to every PineDrama build the bundle
 * declares: the snapshot constructor, its builder with the one BaseSharePackage, and a read of
 * each of the three rows the filter goes after, typed the way the filter takes it.
 */
class ShareSheetToolsAnchorsTest {
    @Test
    fun `the share model snapshot reads each row the filter goes after on each declared build`() {
        Fixtures.forEachDeclared { apk ->
            val classes = HashMap<String, ClassDef>()
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) classes.putIfAbsent(classDef.type, classDef)
            }
            val version = Fixtures.versionOf(apk)

            val snapshots = classes.values.flatMap { classDef ->
                classDef.methods.filter { ShareSnapshotFingerprint.takes(it, classDef) }
            }
            assertEquals("$version: the share sheet snapshot constructor", 1, snapshots.size)
            val snapshot = snapshots.single()
            val builder = classes[snapshot.parameterTypes.single().toString()]
            assertNotNull("$version: the builder ${snapshot.parameterTypes.single()} is in the dex", builder)
            builder!!.checkShareModelBuilder()

            val reads = snapshot.shareModelReads()
            assertEquals("$version: every row is read", SHARE_MODEL_ROWS.keys, reads.map { it.field }.toSet())
            val code = snapshot.implementation!!.instructions.toList()
            reads.forEach { read ->
                val expected = if (SHARE_MODEL_ROWS.getValue(read.field).type == "Z") Opcode.IGET_BOOLEAN else Opcode.IGET_OBJECT
                assertEquals("$version: ${read.field} at ${read.index}", expected, code[read.index].opcode)
                assertTrue("$version: ${read.field} lands in v${read.register}", read.register in 0..15)
                // The filter goes in after the read, so the read can't be the method's last instruction.
                assertTrue("$version: something follows the read of ${read.field}", read.index + 1 < code.size)
            }
        }
    }

    @Test
    fun `the patch calls each filter the extension declares`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/sharesheet/ShareSheetToolsPatch.kt").readText()
        listOf("\"channels\"", "\"actions\"", "\"contacts\"", "contacts(I)Z", "SettingsStatus;->enableShareSheet()V")
            .forEach { call -> assertTrue("ShareSheetToolsPatch.kt names $call", call in source) }
        val repo = File("..").takeIf { File(it, "extensions").isDirectory } ?: File(".")
        val extension = File(repo, "extensions/pinedrama/src/main/java/app/morphe/extension/pinedrama/share/ShareModelFilter.java").readText()
        listOf(
            "public static List<?> channels(List<?> items)",
            "public static List<?> actions(List<?> items)",
            "public static boolean contacts(int original)",
        ).forEach { declaration -> assertTrue("ShareModelFilter declares $declaration", declaration in extension) }
    }
}
