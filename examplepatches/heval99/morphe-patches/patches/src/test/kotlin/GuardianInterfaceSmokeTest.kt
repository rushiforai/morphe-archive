import app.template.patches.guardian.headlines.EMPTIED_FIELD
import app.template.patches.guardian.headlines.HIDE_HEADLINES
import app.template.patches.guardian.headlines.ModelList
import app.template.patches.guardian.headlines.TITLE_PIECE
import app.template.patches.guardian.headlines.hideHeadlinesPatch
import app.template.patches.guardian.headlines.isFailedCollectionInit
import app.template.patches.guardian.headlines.mapi
import app.template.patches.guardian.tabs.GUARDIAN_TAB
import app.template.patches.guardian.tabs.guardianTab
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class GuardianInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Hide main tabs leaves the chosen tabs out of the list`() {
        val root = repoRoot()
        val apk = File(root, "apks/guardian/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.guardian", version = "6.244.23717",
            patchNames = setOf("Hide main tabs"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide main tabs" to mapOf("hidePodcasts" to true)),
        )

        // Puzzles is the default; Podcasts is added. The constants are renamed: "name", then its field.
        val clinit = classes.single { it.type == GUARDIAN_TAB }.method("<clinit>").instructions()
        fun field(tab: String) = clinit.drop(clinit.indexOfFirst { it.stringRef() == tab }).first { it.opcode == Opcode.SPUT_OBJECT }.fieldRef()!!.name

        val model = classes.theMethod("home model") { m ->
            m.name == "<init>" && m.definingClass != GUARDIAN_TAB && m.instructions().any { it.guardianTab() != null }
        }
        val stock = stockOf(model).instructions()
        assertEquals(listOf("Home", "MyGuardian", "Podcasts", "Puzzles", "Menu").map { field(it) }, stock.mapNotNull { it.guardianTab() }, "stock tabs")
        val adds = listOf("Podcasts", "Puzzles").map { tab -> stock.indexOfFirst { it.guardianTab() == field(tab) } + 2 }
        adds.forEach { assertEquals("add", stock[it].methodRef()?.name, "what follows the tab") }
        assertRemoved("home model", model, adds.toSet())
    }

    @Test
    fun `Hide headlines with chosen words filters the models and leaves out an emptied collection`() {
        assertEquals(false, hideHeadlinesPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/guardian/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val words = "Trump, Pel\u00e9 \"x\""
        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.guardian", version = "6.244.23717",
            patchNames = setOf("Hide headlines with chosen words"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide headlines with chosen words" to mapOf("words" to words)),
        )
        val byType = classes.associateBy { it.type }

        // 1. The words reach the extension as they were typed.
        assertEquals(words, byType.getValue(HIDE_HEADLINES).method("words", emptyList()).instructions().first().stringRef(), "the words")

        // 2. Every model hands its list to the extension right before it copies it.
        val texts = listOf("title", "kicker", "trail_text").map { Triple("Article", it, "Ljava/lang/String;") } + Triple("Card", "article", mapi("Article")) +
            Triple("Row", "thrasher", mapi("Thrasher")) + Triple("Collection", "design", mapi("Collection\$CollectionDesign"))
        for ((model, field, type) in texts + ModelList.entries.map { Triple(it.model, it.field, "Ljava/util/List;") }) {
            assertTrue(byType.getValue(mapi(model)).fields.any { it.name == field && it.type == type }, "$model.$field")
        }
        assertTrue(TITLE_PIECE in byType.getValue(mapi("Collection\$CollectionDesign")).method("<clinit>").strings(), "the title piece")
        for (list in ModelList.entries) {
            val constructor = byType.getValue(mapi(list.model)).methods.single { it.name == "<init>" }
            // The mark is a plain field of ours, off until the filter sets it, and left out when the model is saved.
            val marks = byType.getValue(mapi(list.model)).fields.filter { it.name == EMPTIED_FIELD }
            assertEquals(if (list.marked) listOf("Z" to (AccessFlags.PUBLIC.value or AccessFlags.TRANSIENT.value)) else emptyList(), marks.map { it.type to it.accessFlags }, "${list.model}: the mark")
            val stock = stockOf(constructor).instructions()
            val name = stock.indices.single { stock[it].stringRef() == list.field }
            val register = (stock[name + 1] as FiveRegisterInstruction).registerD
            val store = (name until stock.size).first { stock[it].opcode == Opcode.IPUT_OBJECT }
            assertEquals(list.field, stock[store].fieldRef()?.name, "${list.model}: what the copy is stored in")
            // The register still holds the constructor's own ArrayList, which it may change.
            val first = stockOf(constructor).implementation!!.registerCount - constructor.parameterTypes.size
            assertEquals("Ljava/util/ArrayList;", constructor.parameterTypes[register - first].toString(), "${list.model}: v$register")
            assertTrue(stock.take(name).none { it.opcode != Opcode.IPUT_OBJECT && it.opcode != Opcode.IPUT && it.opcode != Opcode.IPUT_BOOLEAN && (it as? OneRegisterInstruction)?.registerA == register }, "${list.model}: v$register is written before")
            // It goes along with the model itself, which has what the filter reads of it by then.
            val self = first - 1
            assertEquals(self, (stock[store] as TwoRegisterInstruction).registerB, "${list.model}: v$self is the model")
            for (field in listOf("thrasher", "design").filter { f -> byType.getValue(mapi(list.model)).fields.any { it.name == f } }) {
                assertTrue(stock.take(name).any { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.name == field }, "${list.model}: $field is set after the list")
            }
            assertInserted(list.model, constructor, mapOf(name + 1 to listOf("invoke-static[$self, $register] $HIDE_HEADLINES->${list.filter}(Ljava/lang/Object;Ljava/util/List;)V")), takesJumps = false)
            // Only the server's answer is built this way, so nothing else goes through the filter.
            val builders = classes.methodsWithCodeWhere { m -> m.instructions().any { it.methodRef()?.let { call -> call.definingClass == mapi(list.model) && call.name == "<init>" } == true } }
            assertEquals(1, builders.size, "${list.model} is built by ${builders.map { "${it.definingClass}->${it.name}" }}")
        }

        // 3. A collection with nothing left becomes what a collection that failed to load is, and takes its way out.
        val collections = classes.theMethod("collections") { m ->
            m.name == "invokeSuspend" && m.instructions().any { it.opcode == Opcode.CHECK_CAST && it.typeRef() == mapi("Collection") } &&
                m.instructions().any { it.isFailedCollectionInit() }
        }
        val stock = stockOf(collections)
        val code = stock.instructions()
        val failedInit = code.indices.single { code[it].isFailedCollectionInit() }
        val (failed, id, scratch) = (code[failedInit] as FiveRegisterInstruction).let { Triple(it.registerC, it.registerD, it.registerE) }
        val type = code[failedInit].methodRef()!!.definingClass
        val at = 1 + code.indices.single { code[it].opcode == Opcode.CHECK_CAST && code[it].typeRef() == mapi("Collection") }
        assertEquals(failed, code[at - 1].registerOf(), "both end up in one register")
        assertTrue(scratch !in stock.liveRegistersAt(at) && id !in setOf(failed, scratch), "v$scratch is in use")
        assertInserted(
            "collections", collections,
            mapOf(
                at to listOf(
                    "invoke-static/range v$failed..+1 $HIDE_HEADLINES->isHidden(Ljava/lang/Object;)Z",
                    "move-result v$scratch",
                    "if-eqz v$scratch",
                    "new-instance v$failed $type",
                    "const/4 v$scratch #0",
                    "invoke-direct[$failed, $id, $scratch] $type-><init>(Ljava/lang/String;Ljava/lang/Exception;)V",
                    "goto",
                ),
            ),
            takesJumps = false,
        )
        val patched = collections.instructions()
        assertEquals(at + 7, branchTargetOf(patched, at + 2), "a collection with cards goes on as in stock")
        assertEquals(failedInit + 1, branchTargetOf(patched, at + 6), "an empty one goes on behind the failed one")
    }
}
