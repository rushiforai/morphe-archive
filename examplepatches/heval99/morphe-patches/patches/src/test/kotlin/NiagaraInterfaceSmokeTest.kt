import app.template.patches.niagara.font.FONT_SIZES
import app.template.patches.niagara.font.LAST_STOCK_LABEL
import app.template.patches.niagara.font.NIAGARA_FONT_SIZES
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class NiagaraInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Larger font sizes adds 160 and 180 percent behind the stock sizes`() {
        val root = repoRoot()
        val apk = File(root, "apks/niagara/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        var patched: File? = null
        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "bitpit.launcher", version = "1.16.42",
            patchNames = setOf("Larger font sizes"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { patched = it },
        )

        val init = classes.theMethod("font sizes") { it.name == "<clinit>" && it.strings().containsAll(listOf("scale_80", "SCALE_140")) }
        val type = init.definingClass
        val stock = stockOf(init)
        val code = stock.instructions()
        val array = code.indexOfFirst { it.opcode == Opcode.FILLED_NEW_ARRAY_RANGE }
        assertEquals("filled-new-array/range v0..+6 [$type", code[array].code(), "the stock sizes")
        assertEquals(0, code[array + 1].registerOf(), "the array of the stock sizes")
        // Only the array is read again behind it, so v1..v7 are free for the new constants.
        assertEquals(setOf(0), stock.liveRegistersAt(array + 2), "registers in use")
        assertTrue(stock.implementation!!.registerCount >= 8, "registers")

        val stockTable = resourceTable(apk)
        val table = resourceTable(patched!!)
        val label = stockTable.getLocalResource("string", LAST_STOCK_LABEL)!!.resourceId
        assertEquals(1, code.count { it.code().endsWith(" #$label") }, "the largest stock size's label")
        val make = code[array - 1].code().substringAfter("L").let { "L$it" }
        assertEquals("$type-><init>(Ljava/lang/String;IFILjava/lang/String;)V", make, "the constructor")

        fun constant(v: Int, percent: Int, ordinal: Int, scale: Float, name: String) = listOf(
            "new-instance v$v $type",
            "const v${v + 4} #$label",
            "const-string v${v + 5} $name",
            "invoke-static[${v + 4}, ${v + 5}] $FONT_SIZES->labelId(ILjava/lang/String;)I",
            "move-result v${v + 4}",
            "const-string v${v + 1} SCALE_$percent",
            "const/16 v${v + 2} #$ordinal",
            "const v${v + 3} #${scale.toRawBits()}",
            "const-string v${v + 5} scale_$percent",
            "invoke-direct/range v$v..+6 $make",
        )
        val inserted = constant(1, 160, 6, 1.6f, "heval_font_scaling_160") + constant(2, 180, 7, 1.8f, "heval_font_scaling_180") + listOf(
            "const/16 v3 #8",
            "invoke-static[0, 3] Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;",
            "move-result-object v0",
            "check-cast v0 [$type",
            "const/16 v3 #6", "aput-object v1 v0 v3",
            "const/16 v3 #7", "aput-object v2 v0 v3",
        )
        assertInserted("font sizes", init, mapOf(array + 2 to inserted), takesJumps = false)

        // Nothing in the app looks at a size's place in the list, so two more at the end are safe.
        val ordinals = classes.flatMap { it.methods }.filter { method ->
            method.instructions().any { it.methodRef()?.let { call -> call.definingClass == type && call.name == "ordinal" } == true }
        }
        assertEquals(emptyList<String>(), ordinals.map { "${it.definingClass}->${it.name}" }, "readers of the ordinal")

        // The new labels, and the helper that finds them.
        val labelId = classes.single { it.type == FONT_SIZES }.method("labelId", listOf("I", "Ljava/lang/String;"))
        assertTrue(AccessFlags.STATIC.isSet(labelId.accessFlags) && AccessFlags.PUBLIC.isSet(labelId.accessFlags), "labelId is not public static")
        for (size in NIAGARA_FONT_SIZES) {
            val entry = table.getLocalResource("string", size.label) ?: error("string/${size.label} was not added")
            assertEquals(listOf("${size.percent}%"), entry.stringValues.asSequence().toList(), size.label)
        }
        for (i in 1..6) {
            val name = "dialog_font_scaling_option$i"
            val (before, after) = listOf(stockTable, table).map { it.getLocalResource("string", name)!! }
            assertEquals(before.resourceId, after.resourceId, "id of $name")
            assertEquals(before.stringValues.asSequence().toList(), after.stringValues.asSequence().toList(), name)
        }
    }
}
