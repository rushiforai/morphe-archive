package app.variablenine.patches.preview

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.variablenine.patches.archive.OkHttpStub
import app.variablenine.patches.archive.ReadingStub
import app.variablenine.patches.archive.StubApk
import app.variablenine.patches.archive.code
import com.android.tools.smali.dexlib2.iface.ClassDef
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.fail

private const val REDDIT = "com.reddit.frontpage"
private const val OURS = "Lapp/variablenine/archive/editor/Preview;"
private const val FEATURES = "Lapp/variablenine/archive/core/Features;"
private const val PROVIDER = "app.variablenine.archive.ArchiveProvider"

/**
 * Applies the preview patch, as it is released in the bundle, to a stand-in app that has
 * the three things the patch looks for, in the form the Reddit app has them, and checks
 * what comes out.
 *
 * Whether the real app has them is answered by ProfileArchiveRealAppTest for whoever has
 * the app file. What the patched editor then draws on a phone, no test here can tell.
 */
class MarkdownPreviewPatchTest {

    private val bundle = File(System.getProperty("patches.bundle"))

    private val patches: Set<Patch> by lazy { loadPatchesFromJar(setOf(bundle)) }

    private val preview: Patch get() = patches.single { it.name == "Markdown preview" }

    private fun named(name: String): Patch = patches.single { it.name == name }

    private fun tempDir() = createTempDirectory("preview-test").toFile()

    private fun app(dir: File, classes: Set<ClassDef> = EditorStub.classes()): File = StubApk.build(dir, REDDIT, classes)

    /**
     * Applies patches the way a manager does that goes on after one of them has failed,
     * and writes the app that came of it.
     *
     * @return what the patches that failed said
     */
    private fun run(apk: File, vararg selected: Patch, out: File? = null): List<String> {
        val failures = ArrayList<String>()
        val work = createTempDirectory("preview-patcher").toFile()
        try {
            Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = work)).use { patcher ->
                patcher += selected.toSet()
                runBlocking {
                    patcher().collect { result ->
                        result.exception?.let { e ->
                            failures += generateSequence<Throwable>(e) { it.cause }.mapNotNull { it.message }
                                .joinToString(" | ")
                        }
                    }
                }
                out?.let { patcher.writeApk(it) }
            }
        } finally {
            work.deleteRecursively()
        }
        return failures
    }

    private fun applied(apk: File, vararg selected: Patch, out: File) {
        val failures = run(apk, *selected, out = out)
        if (failures.isNotEmpty()) fail(failures.toString())
    }

    /** What the tests read back out of an app. */
    private class Facts(
        /** The code of every method of the classes asked about, by "Lclass;->name". */
        val code: Map<String, List<String>>,
        /** The switches of the extension that are on. */
        val switchedOn: Set<String>,
        val authorities: List<String>,
        val hasExtension: Boolean,
    )

    private fun inspect(apk: File, vararg types: String): Facts {
        lateinit var facts: Facts
        val reader = patch(name = "Read back", description = "Test only", default = true) {
            execute {
                val read = LinkedHashMap<String, List<String>>()
                for (type in types) {
                    val classDef = classDefByOrNull(type) ?: continue
                    classDef.methods.filter { it.implementation != null }.forEach { read["$type->${it.name}"] = code(it) }
                }
                // A switch that is on answers yes before anything else: two instructions in front of the two it has.
                val on = (classDefByOrNull(FEATURES)?.methods ?: emptyList())
                    .filter { it.name.endsWith("Patch") && it.implementation!!.instructions.count() == 4 }
                    .map { it.name }.toSet()
                resourceXml("AndroidManifest.xml").use { manifest ->
                    val providers = manifest.root.children("application").single().children("provider")
                    facts = Facts(
                        read,
                        on,
                        providers.filter { it.attribute("android:name") == PROVIDER }
                            .mapNotNull { it.attribute("android:authorities") },
                        classDefByOrNull(OURS) != null,
                    )
                }
            }
        }
        val failures = run(apk, reader)
        if (failures.isNotEmpty()) fail(failures.toString())
        return facts
    }

    private val made = "${EditorStub.LAYOUT}-><init>"
    private val field = "${EditorStub.EDITOR}->field"
    private val watched = arrayOf(
        EditorStub.LAYOUT, EditorStub.EDITOR, EditorStub.ELSEWHERE, "Lstub/storesOnly;", "Lstub/storesTwice;",
        "Lstub/storesNothing;", ReadingStub.MORPHE_SCREEN,
    )

    @Test
    fun `the bundle offers the preview for Reddit, switched off until someone chooses it`() {
        val patch = preview
        // It reaches into the way the app draws every text. That is for a person to choose.
        assertFalse(patch.default)
        val description = patch.description!!
        assertTrue(description.contains("nothing is sent anywhere"), description)
        assertTrue(description.contains("not changed by a letter"), description)
        assertFalse(description.contains("arctic-shift"), description)
        val compatibility = patch.compatibility!!.single()
        assertEquals(REDDIT, compatibility.packageName)
        assertEquals("Reddit", compatibility.name)
        assertTrue(compatibility.targets.all { it.version == null })
    }

    @Test
    fun `a text on its way to being laid out passes the extension, and a jump to that place arrives at the call`() {
        val dir = tempDir()
        val stub = app(dir)
        assertEquals(
            listOf(
                "0: INVOKE_DIRECT v3 Ljava/lang/Object;-><init>",
                "3: MOVE_OBJECT v0 v4",
                "4: CONST_4 v1",
                "5: IF_EQZ v1 to 8",
                "7: NOP",
                "8: IPUT_OBJECT v0 v3",
                "10: INVOKE_STATIC v0 v1 Lstub/measure;->of",
                "13: RETURN_VOID",
            ),
            inspect(stub, *watched).code.getValue(made),
            "the stand-in, before",
        )

        val out = dir.resolve("patched.apk")
        applied(stub, preview, out = out)

        assertEquals(
            listOf(
                "0: INVOKE_DIRECT v3 Ljava/lang/Object;-><init>",
                "3: MOVE_OBJECT v0 v4",
                "4: CONST_4 v1",
                "5: IF_EQZ v1 to 8",
                "7: NOP",
                // What is stored and measured from here on is what the extension handed back.
                "8: INVOKE_STATIC_RANGE v0 $OURS->styled",
                "11: MOVE_RESULT_OBJECT v0",
                "12: IPUT_OBJECT v0 v3",
                "14: INVOKE_STATIC v0 v1 Lstub/measure;->of",
                "17: RETURN_VOID",
            ),
            inspect(out, *watched).code.getValue(made),
        )
        dir.deleteRecursively()
    }

    @Test
    fun `the editor tells the extension its text, in both forms the app keeps it in`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        applied(app(dir), preview, out = out)

        val code = inspect(out, *watched).code
        assertEquals(
            listOf(
                // The text arrived behind a wide number, which takes two registers: in v6.
                "0: INVOKE_STATIC_RANGE v6 $OURS->value",
                "3: INVOKE_STATIC v6 Lstub/compose;->field",
                "6: INVOKE_STATIC Lstub/compose;->remember",
                "9: MOVE_RESULT_OBJECT v0",
                "10: INVOKE_STATIC_RANGE v0 $OURS->state",
                "13: RETURN_VOID",
            ),
            code.getValue(field),
        )
        // Code of the editor that only passes the text around in the app is left alone.
        assertEquals(
            listOf("0: INVOKE_STATIC v0 Lcom/reddit/reply/stub/Other;->takes", "3: RETURN_VOID"),
            code.getValue("${EditorStub.EDITOR}->passesOn"),
        )
        dir.deleteRecursively()
    }

    @Test
    fun `only the one place is changed, it switches on its own part of the extension, and brings what the switch needs`() {
        val dir = tempDir()
        val stub = app(dir)
        val out = dir.resolve("patched.apk")
        applied(stub, preview, out = out)

        val before = inspect(stub, *watched)
        val after = inspect(out, *watched)
        assertEquals(setOf(made, field), after.code.filter { (name, code) -> before.code[name] != code }.keys)
        assertEquals(emptySet(), before.switchedOn)
        assertEquals(setOf("previewPatch"), after.switchedOn)
        assertTrue(after.hasExtension, "extension classes merged into the app")
        // The switch in the settings is read from a file, which takes a context: the provider hands one over.
        assertEquals(listOf("$REDDIT.profilearchive"), after.authorities)
        dir.deleteRecursively()
    }

    @Test
    fun `patching an already patched app adds nothing twice`() {
        val dir = tempDir()
        val once = dir.resolve("once.apk")
        applied(app(dir), preview, out = once)
        val twice = dir.resolve("twice.apk")
        applied(once, preview, out = twice)

        val first = inspect(once, *watched)
        val second = inspect(twice, *watched)
        assertEquals(first.code, second.code)
        assertEquals(1, second.code.getValue(made).count { it.contains(OURS) })
        assertEquals(2, second.code.getValue(field).count { it.contains(OURS) })
        assertEquals(setOf("previewPatch"), second.switchedOn)
        assertEquals(listOf("$REDDIT.profilearchive"), second.authorities)
        dir.deleteRecursively()
    }

    @Test
    fun `an app in which the places are not found as expected is refused, and comes out as it went in`() {
        val refused: List<Pair<List<String>, Set<ClassDef>>> = listOf(
            // No class is made like the one that makes a text ready.
            listOf("Places that fit: 0") to EditorStub.says() + EditorStub.lookalikes() + EditorStub.editor(),
            // Two are. Which of them is Compose's cannot be told, and the other may be anything.
            listOf("Places that fit: 2", EditorStub.LAYOUT, "Lstub/another;") to
                EditorStub.classes() + EditorStub.layout("Lstub/another;"),
            // The editor for comments is somewhere else, or built differently.
            listOf("editor for comments") to
                EditorStub.says() + EditorStub.layout() + EditorStub.editor(EditorStub.ELSEWHERE),
            // Nothing in the app says of itself what Compose's classes say.
            listOf("editor for comments") to setOf(EditorStub.layout(), EditorStub.editor()),
        )
        for ((reasons, classes) in refused) {
            val reason = reasons.first()
            val dir = tempDir()
            val stub = app(dir, classes)
            val out = dir.resolve("refused.apk")
            val failures = run(stub, preview, out = out)
            assertEquals(1, failures.size, "$reason: $failures")
            reasons.forEach { assertTrue(failures.single().contains(it), failures.single()) }
            assertTrue(failures.single().contains("It needs an update"), failures.single())

            val before = inspect(stub, *watched)
            val after = inspect(out, *watched)
            assertEquals(before.code, after.code, reason)
            assertEquals(emptySet(), after.switchedOn, reason)
            assertEquals(emptyList(), after.authorities, reason)
            dir.deleteRecursively()
        }
    }

    @Test
    fun `its switch is on the Morphe settings screen, if the app has one`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        applied(app(dir, EditorStub.classes() + ReadingStub.morpheScreen()), preview, out = out)

        val screen = "${ReadingStub.MORPHE_SCREEN}->initialize"
        val added = "Lapp/variablenine/archive/core/SettingsScreen;->add"
        assertEquals(
            listOf(
                "0: CONST_4 v0",
                "1: INVOKE_STATIC_RANGE v2 $added",
                "4: INVOKE_STATIC Lstub/style;->isModernStyle",
                "7: MOVE_RESULT v0",
                "8: RETURN_VOID",
            ),
            inspect(out, *watched).code.getValue(screen),
        )
        dir.deleteRecursively()
    }

    @Test
    fun `it goes together with the archive patches, in one run or one after the other`() {
        val dir = tempDir()
        val everything = OkHttpStub.classes() +
            ReadingStub.operations(
                "SubmittedPostsFeedSdui", "SubmittedComments", "PostComments", "GetCommentByIdWithChildren",
                "SubredditFeedSdui",
            ) + ReadingStub.lookalikes() + ReadingStub.settings() + ReadingStub.morpheScreen() + EditorStub.classes()
        val all = arrayOf(named("Profile archive"), named("Thread archive"), named("Subreddit archive"))
        val on = setOf("profilePatch", "threadPatch", "communityPatch", "previewPatch")
        val screen = "${ReadingStub.MORPHE_SCREEN}->initialize"

        val together = dir.resolve("together.apk")
        applied(app(dir, everything), *all, preview, out = together)
        val facts = inspect(together, *watched)
        assertEquals(on, facts.switchedOn)
        assertEquals(listOf("$REDDIT.profilearchive"), facts.authorities)
        assertEquals(1, facts.code.getValue(screen).count { it.contains("SettingsScreen;->add") })

        val first = dir.resolve("first.apk")
        applied(app(dir, everything), preview, out = first)
        assertEquals(setOf("previewPatch"), inspect(first, *watched).switchedOn)
        val second = dir.resolve("second.apk")
        applied(first, *all, out = second)
        val later = inspect(second, *watched)
        assertEquals(on, later.switchedOn)
        assertEquals(facts.code, later.code)
        assertEquals(listOf("$REDDIT.profilearchive"), later.authorities)
        dir.deleteRecursively()
    }
}
