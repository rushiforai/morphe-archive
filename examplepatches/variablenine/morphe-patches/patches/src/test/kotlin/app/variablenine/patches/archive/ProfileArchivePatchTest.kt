package app.variablenine.patches.archive

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.fail

private const val REDDIT = "com.reddit.frontpage"
private const val BUILDER = "Lokhttp3/OkHttpClient\$Builder;"
private const val HOOK_CLASS = "Lapp/variablenine/archive/net/ClientHook;"
private const val PROVIDER = "app.variablenine.archive.ArchiveProvider"
private const val KEEPER = "Lstub/keeper;"
private const val REPORT = "Lapp/variablenine/archive/core/Viewer;->keeper"

/**
 * A method's code, one line for each instruction: where it stands, what it is, the
 * registers it names, what it refers to, and for a jump, where to.
 */
internal fun code(method: Method): List<String> {
    var address = 0
    return method.implementation!!.instructions.map { instruction ->
        val at = address
        address += instruction.codeUnits
        val registers = when (instruction) {
            is RegisterRangeInstruction ->
                (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
            is FiveRegisterInstruction -> listOf(
                instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF,
                instruction.registerG,
            ).take(instruction.registerCount)
            is TwoRegisterInstruction -> listOf(instruction.registerA, instruction.registerB)
            is OneRegisterInstruction -> listOf(instruction.registerA)
            else -> emptyList()
        }.joinToString("") { " v$it" }
        val reference = when (val reference = (instruction as? ReferenceInstruction)?.reference) {
            is MethodReference -> " ${reference.definingClass}->${reference.name}"
            is StringReference -> " \"${reference.string}\""
            else -> ""
        }
        val target = (instruction as? OffsetInstruction)?.let { " to ${at + it.codeOffset}" } ?: ""
        "$at: ${(instruction.opcode as Enum<*>).name}$registers$reference$target"
    }
}

/** What the tests read back out of a patched app. */
private class Facts(
    /** The methods called by build(), in order, as "Lclass;->name". */
    val callsInBuild: List<String>,
    val hasExtension: Boolean,
    val authorities: List<String>,
    val providerExported: String?,
)

/**
 * Applies the bundle, exactly as it is released, to a stand-in app that contains OkHttp
 * as far as its classes and method signatures go, and checks what comes out.
 *
 * That the patch fits the real Reddit app is a different question, answered by
 * [ProfileArchiveRealAppTest] for whoever has the app file (see docs/MAINTENANCE.md).
 */
private val PROFILE_LISTS = arrayOf("SubmittedPostsFeedSdui", "SubmittedComments")
private val THREAD_LISTS = arrayOf("PostComments", "GetCommentByIdWithChildren")
private val COMMUNITY_LISTS = arrayOf("SubredditFeedSdui")

class ProfileArchivePatchTest {

    private val bundle = File(System.getProperty("patches.bundle"))

    private val patches: Set<Patch> by lazy { loadPatchesFromJar(setOf(bundle)) }

    private val archive: Patch get() = patches.single { it.name == "Profile archive" }

    private val thread: Patch get() = patches.single { it.name == "Thread archive" }

    private val community: Patch get() = patches.single { it.name == "Subreddit archive" }

    /**
     * Which parts of the extension are switched on in an app. A switch that is on answers
     * yes before anything else: two instructions in front of the two it was built with.
     */
    private fun switchedOn(apk: File): Set<String> =
        codeOf(apk, "Lapp/variablenine/archive/core/Features;").methods
            .filter { (name, code) -> name.endsWith("Patch") && code.size == 4 }.keys

    private fun run(apk: File, vararg selected: Patch, out: File? = null) {
        val work = createTempDirectory("archive-patcher").toFile()
        try {
            Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = work)).use { patcher ->
                patcher += selected.toSet()
                runBlocking {
                    patcher().collect { result -> result.exception?.let { throw it } }
                }
                out?.let { patcher.writeApk(it) }
            }
        } finally {
            work.deleteRecursively()
        }
    }

    private fun failure(apk: File, vararg selected: Patch): String {
        try {
            run(apk, *selected)
        } catch (e: Exception) {
            return generateSequence<Throwable>(e) { it.cause }.mapNotNull { it.message }.joinToString(" | ")
        }
        fail("the patch was applied to an app it must refuse")
    }

    /**
     * Applies patches the way a manager does that goes on after one of them has failed,
     * and writes the app that the others made.
     *
     * @return what the patches that failed said
     */
    private fun runRegardless(apk: File, out: File, vararg selected: Patch): List<String> {
        val failures = ArrayList<String>()
        val work = createTempDirectory("archive-patcher").toFile()
        try {
            Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = work)).use { patcher ->
                patcher += selected.toSet()
                runBlocking {
                    patcher().collect { result -> result.exception?.let { failures += it.message.orEmpty() } }
                }
                patcher.writeApk(out)
            }
        } finally {
            work.deleteRecursively()
        }
        return failures
    }

    private fun inspect(apk: File): Facts {
        lateinit var facts: Facts
        val reader = patch(name = "Read back", description = "Test only", default = true) {
            execute {
                val build = classDefBy(BUILDER).methods.single { it.name == "build" && it.parameterTypes.isEmpty() }
                val calls = build.implementation!!.instructions
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    .map { "${it.definingClass}->${it.name}" }
                resourceXml("AndroidManifest.xml").use { manifest ->
                    val providers = manifest.root.children("application").single().children("provider")
                    val ours = providers.filter { it.attribute("android:name") == PROVIDER }
                    facts = Facts(
                        callsInBuild = calls,
                        hasExtension = classDefByOrNull(HOOK_CLASS) != null &&
                            classDefByOrNull("Lapp/variablenine/archive/net/ArchiveInterceptor;") != null &&
                            classDefByOrNull("Lapp/variablenine/archive/ArchiveProvider;") != null,
                        authorities = ours.mapNotNull { it.attribute("android:authorities") },
                        providerExported = ours.firstOrNull()?.attribute("android:exported"),
                    )
                }
            }
        }
        run(apk, reader)
        return facts
    }

    private fun tempDir() = createTempDirectory("archive-test").toFile()

    /**
     * The stand-in app: OkHttp, the two lists asked for by name, the keeper of the
     * account's settings among things that look like it, and whatever a test adds.
     */
    private fun app(
        dir: File,
        vararg more: ClassDef,
        okHttp: Set<ClassDef> = OkHttpStub.classes(),
        settings: Set<ClassDef> = setOf(ReadingStub.settings()),
    ): File = StubApk.build(
        dir,
        REDDIT,
        okHttp + ReadingStub.operations(*PROFILE_LISTS, *THREAD_LISTS, *COMMUNITY_LISTS) + ReadingStub.lookalikes() +
            settings + more,
    )

    /** The code of every constructor of a class, and of its other methods by name, read out of an app. */
    private class Code(val constructors: List<List<String>>, val methods: Map<String, List<String>>)

    private fun codeOf(apk: File, type: String = KEEPER): Code {
        lateinit var read: Code
        val reader = patch(name = "Read code", description = "Test only", default = true) {
            execute {
                val classDef = classDefBy(type)
                read = Code(
                    classDef.methods.filter { it.name == "<init>" }.map(::code),
                    classDef.methods.filter { it.name != "<init>" }.associate { it.name to code(it) },
                )
            }
        }
        run(apk, reader)
        return read
    }

    @Test
    fun `the bundle offers the patch for Reddit, switched off until someone chooses it`() {
        // Three for the archive, and the preview of a comment's markdown (MarkdownPreviewPatchTest).
        assertEquals(
            setOf("Profile archive", "Thread archive", "Subreddit archive", "Markdown preview"),
            patches.map { it.name }.toSet(),
        )
        // The one for a community's list sends a third party the name of every community somebody reads.
        assertFalse(community.default)
        assertTrue(community.description!!.contains("arctic-shift.photon-reddit.com"))
        assertEquals(REDDIT, community.compatibility!!.single().packageName)
        // The one for the comments of a post sends a third party what somebody reads, too.
        assertFalse(thread.default)
        assertTrue(thread.description!!.contains("arctic-shift.photon-reddit.com"))
        assertEquals(REDDIT, thread.compatibility!!.single().packageName)
        val patch = archive
        // It sends the names of the profiles a person opens to a third party. That is theirs to decide.
        assertFalse(patch.default)
        assertTrue(patch.description!!.contains("arctic-shift.photon-reddit.com"))
        val compatibility = patch.compatibility!!.single()
        assertEquals(REDDIT, compatibility.packageName)
        // Morphe Manager matches this exact name against the changelog.
        assertEquals("Reddit", compatibility.name)
        assertTrue(compatibility.targets.all { it.version == null })
    }

    @Test
    fun `the client builder calls the hook first, and the app gains the extension and the provider`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        run(app(dir), archive, out = out)
        val facts = inspect(out)
        assertEquals(listOf("$HOOK_CLASS->onClientBuild"), facts.callsInBuild)
        assertTrue(facts.hasExtension, "extension classes merged into the app")
        assertEquals(listOf("$REDDIT.profilearchive"), facts.authorities)
        assertEquals("false", facts.providerExported)
        dir.deleteRecursively()
    }

    @Test
    fun `patching an already patched app adds nothing twice`() {
        val dir = tempDir()
        val once = dir.resolve("once.apk")
        run(app(dir), archive, out = once)
        val twice = dir.resolve("twice.apk")
        run(once, archive, out = twice)
        val facts = inspect(twice)
        assertEquals(listOf("$HOOK_CLASS->onClientBuild"), facts.callsInBuild)
        assertEquals(listOf("$REDDIT.profilearchive"), facts.authorities)
        assertEquals(codeOf(once).constructors, codeOf(twice).constructors)
        assertEquals(1, codeOf(twice).constructors.single().count { it.contains(REPORT) })
        dir.deleteRecursively()
    }

    @Test
    fun `each patch switches on its own part of the extension and no other`() {
        val dir = tempDir()
        val profileOnly = dir.resolve("profile.apk")
        run(app(dir), archive, out = profileOnly)
        assertEquals(setOf("profilePatch"), switchedOn(profileOnly))

        val threadOnly = dir.resolve("thread.apk")
        run(app(dir), thread, out = threadOnly)
        assertEquals(setOf("threadPatch"), switchedOn(threadOnly))
        // Chosen alone, it brings everything the two share.
        val facts = inspect(threadOnly)
        assertEquals(listOf("$HOOK_CLASS->onClientBuild"), facts.callsInBuild)
        assertTrue(facts.hasExtension)
        assertEquals(listOf("$REDDIT.profilearchive"), facts.authorities)
        assertEquals(1, codeOf(threadOnly).constructors.single().count { it.contains(REPORT) })

        val communityOnly = dir.resolve("community.apk")
        run(app(dir), community, out = communityOnly)
        assertEquals(setOf("communityPatch"), switchedOn(communityOnly))
        assertEquals(listOf("$HOOK_CLASS->onClientBuild"), inspect(communityOnly).callsInBuild)
        assertEquals(listOf("$REDDIT.profilearchive"), inspect(communityOnly).authorities)
        dir.deleteRecursively()
    }

    @Test
    fun `the two patches together change the app once and switch on both parts`() {
        val dir = tempDir()
        val both = dir.resolve("both.apk")
        run(app(dir), archive, thread, out = both)
        assertEquals(setOf("profilePatch", "threadPatch"), switchedOn(both))
        val facts = inspect(both)
        assertEquals(listOf("$HOOK_CLASS->onClientBuild"), facts.callsInBuild)
        assertEquals(listOf("$REDDIT.profilearchive"), facts.authorities)
        assertEquals(1, codeOf(both).constructors.single().count { it.contains(REPORT) })

        // One after the other, and once more: nothing is added twice, and nothing is switched off.
        val first = dir.resolve("first.apk")
        run(app(dir), archive, out = first)
        val second = dir.resolve("second.apk")
        run(first, thread, out = second)
        val third = dir.resolve("third.apk")
        run(second, thread, archive, out = third)
        assertEquals(setOf("profilePatch", "threadPatch"), switchedOn(third))
        // And the third patch on top of the two: one more part, nothing else.
        val fourth = dir.resolve("fourth.apk")
        run(third, community, out = fourth)
        assertEquals(setOf("profilePatch", "threadPatch", "communityPatch"), switchedOn(fourth))
        assertEquals(listOf("$HOOK_CLASS->onClientBuild"), inspect(fourth).callsInBuild)
        assertEquals(codeOf(both).constructors, codeOf(fourth).constructors)
        assertEquals(listOf("$HOOK_CLASS->onClientBuild"), inspect(third).callsInBuild)
        assertEquals(codeOf(both).constructors, codeOf(third).constructors)
        dir.deleteRecursively()
    }

    @Test
    fun `an app that asks for comments under other names is refused by the patch for them alone`() {
        val dir = tempDir()
        val renamed = StubApk.build(
            dir,
            REDDIT,
            OkHttpStub.classes() + ReadingStub.operations(*PROFILE_LISTS, "PostComments") +
                ReadingStub.lookalikes() + setOf(ReadingStub.settings()),
        )
        val message = failure(renamed, thread)
        assertTrue(message.contains("no longer asks for a list named GetCommentByIdWithChildren"), message)
        assertTrue(message.contains("the comments of a post"), message)
        // The other patch has nothing to do with those requests.
        val out = dir.resolve("profile.apk")
        run(renamed, archive, out = out)
        assertEquals(setOf("profilePatch"), switchedOn(out))
        dir.deleteRecursively()
    }

    @Test
    fun `an app without OkHttp is refused with a reason`() {
        val dir = tempDir()
        val message = failure(StubApk.build(dir, REDDIT), archive)
        assertTrue(message.contains("OkHttp"), message)
        dir.deleteRecursively()
    }

    @Test
    fun `an app whose OkHttp lacks a method the extension calls is refused, and the method is named`() {
        val dir = tempDir()
        val without = OkHttpStub.classes { owner, name, flags ->
            if (owner == "Lokhttp3/ResponseBody;" && name == "string") null else flags
        }
        val message = failure(app(dir, okHttp = without), archive)
        assertTrue(message.contains("okhttp3.ResponseBody.string"), message)
        assertTrue(message.contains("was not applied"), message)
        dir.deleteRecursively()
    }

    @Test
    fun `a method that exists but has to be called differently is refused too`() {
        val dir = tempDir()
        // The method the extension makes answers with, no longer static.
        val changed = OkHttpStub.classes { owner, name, flags ->
            if (owner == "Lokhttp3/ResponseBody;" && name == "create") flags and AccessFlags.STATIC.value.inv() else flags
        }
        val message = failure(app(dir, okHttp = changed), archive)
        assertTrue(message.contains("okhttp3.ResponseBody.create"), message)
        assertTrue(message.contains("not static"), message)
        dir.deleteRecursively()
    }

    @Test
    fun `what the extension looks up by name while running is checked as well`() {
        val dir = tempDir()
        val without = OkHttpStub.classes { owner, name, flags ->
            if (owner == "Lokhttp3/RequestBody;" && name == "writeTo") null else flags
        }
        val message = failure(app(dir, okHttp = without), archive)
        assertTrue(message.contains("okhttp3.RequestBody.writeTo"), message)
        dir.deleteRecursively()
    }

    /** What the patch finds out about the code with which an app reads rows. */
    private fun rowCheck(apk: File): RowCheck {
        lateinit var check: RowCheck
        val reader = patch(name = "Read rows", description = "Test only", default = true) {
            execute { check = checkRows("profile", PROFILE_LISTS.toList()) }
        }
        run(apk, reader)
        return check
    }

    @Test
    fun `an app that reads a row the way the patch writes it is patched`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        run(app(dir, ReadingStub.metadataCell()), archive, out = out)
        // The list of what is written comes out of the extension, which is part of the app by now.
        val check = rowCheck(out)
        assertEquals(emptyList(), check.problems)
        assertEquals(12, check.readings.size)
        val metadata = check.readings.single { it.kind.name == "MetadataCell" }
        assertEquals(1, metadata.readers)
        assertTrue(metadata.kind.written.containsAll(listOf("__typename", "createdAt", "statusIndicators", "trend")))
        // Nothing else of the kind is in the stand-in app, and that says nothing against it.
        assertTrue(check.readings.filter { it.kind.name != "MetadataCell" }.all { it.readers == 0 && it.lacking.isEmpty() })
        dir.deleteRecursively()
    }

    @Test
    fun `an app that insists on a field the patch does not write is refused, and the field is named`() {
        val dir = tempDir()
        val message = failure(app(dir, ReadingStub.metadataCell(alsoInsistsOn = listOf("somethingNew"))), archive)
        assertTrue(message.contains("somethingNew in a MetadataCell"), message)
        assertTrue(message.contains("was not applied"), message)
        dir.deleteRecursively()
    }

    @Test
    fun `code that reads something else by the same field names does not stand in the way`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        val other = ReadingStub.metadataCell("Lstub/other;", alsoInsistsOn = listOf("somethingElse"))
        run(app(dir, ReadingStub.metadataCell(), other), archive, out = out)
        assertEquals(listOf("$HOOK_CLASS->onClientBuild"), inspect(out).callsInBuild)
        assertEquals(2, rowCheck(out).readings.single { it.kind.name == "MetadataCell" }.readers)
        dir.deleteRecursively()
    }

    @Test
    fun `a check of an argument is not taken for a field that is insisted on`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        // Kotlin's code checks every argument that must not be null, by its name.
        val checksItsArguments = ReadingStub.reader(
            "Lstub/checks;",
            names = listOf("isOverflowButtonHidden", "statusIndicators"),
            insistsOn = listOf("reader"),
            report = "Lkotlin/jvm/internal/Intrinsics;" to "Ljava/lang/Object;",
        )
        run(app(dir, checksItsArguments), archive, out = out)
        assertEquals(0, rowCheck(out).readings.single { it.kind.name == "MetadataCell" }.readers)
        dir.deleteRecursively()
    }

    @Test
    fun `an app that asks for its lists under other names is refused`() {
        val dir = tempDir()
        val renamed = StubApk.build(dir, REDDIT, OkHttpStub.classes() + ReadingStub.operations("SubmittedPostsFeedSdui"))
        val message = failure(renamed, archive)
        assertTrue(message.contains("no longer asks for a list named SubmittedComments"), message)
        assertFalse(message.contains("SubmittedPostsFeedSdui"), message)
        dir.deleteRecursively()
    }

    @Test
    fun `the keeper of the account's settings reports to the extension when it is made`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        val before = codeOf(app(dir))
        run(app(dir), archive, out = out)
        val after = codeOf(out)
        // The object is in v0 here, where the call wants it. The name goes over the first parameter,
        // which nothing reads any more where a method returns.
        assertEquals(
            listOf(
                listOf(
                    "0: INVOKE_DIRECT v0 Ljava/lang/Object;-><init>",
                    "3: CONST_STRING v1 \"j\"",
                    "5: INVOKE_STATIC v0 v1 $REPORT",
                    "8: RETURN_VOID",
                ),
            ),
            after.constructors,
        )
        // The method that is asked is not touched. Other patches change it, and it stays theirs.
        assertEquals(before.methods, after.methods)
        // Neither is anything that only looks like the keeper.
        assertEquals(codeOf(app(dir), "Lstub/lookalikes;").methods, codeOf(out, "Lstub/lookalikes;").methods)
        dir.deleteRecursively()
    }

    @Test
    fun `the name the extension is told is the one the method has in the app at hand`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        val renamed = ReadingStub.settings(type = "Lstub/renamed;", getter = "zz")
        run(app(dir, settings = setOf(renamed)), archive, out = out)
        assertTrue(codeOf(out, "Lstub/renamed;").constructors.single().contains("3: CONST_STRING v1 \"zz\""))
        dir.deleteRecursively()
    }

    @Test
    fun `every way out of a constructor reports, and a jump to a way out arrives at the report`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        val keeper = ReadingStub.settings(constructors = arrayOf(ReadingStub.Made.twoWaysOut()))
        run(app(dir, settings = setOf(keeper)), archive, out = out)
        assertEquals(
            listOf(
                "0: INVOKE_DIRECT v2 Ljava/lang/Object;-><init>",
                // It went to the second return, at 6. That is where the second report begins now.
                "3: IF_EQZ v3 to 13",
                "5: MOVE_OBJECT_FROM16 v0 v2",
                "7: CONST_STRING v1 \"j\"",
                "9: INVOKE_STATIC v0 v1 $REPORT",
                "12: RETURN_VOID",
                "13: MOVE_OBJECT_FROM16 v0 v2",
                "15: CONST_STRING v1 \"j\"",
                "17: INVOKE_STATIC v0 v1 $REPORT",
                "20: RETURN_VOID",
            ),
            codeOf(out).constructors.single(),
        )
        dir.deleteRecursively()
    }

    @Test
    fun `the object is taken out of its register before the name goes into it`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        val keeper = ReadingStub.settings(constructors = arrayOf(ReadingStub.Made.oneToSpare()))
        run(app(dir, settings = setOf(keeper)), archive, out = out)
        assertEquals(
            listOf(
                "0: INVOKE_DIRECT v1 Ljava/lang/Object;-><init>",
                "3: MOVE_OBJECT_FROM16 v0 v1",
                "5: CONST_STRING v1 \"j\"",
                "7: INVOKE_STATIC v0 v1 $REPORT",
                "10: RETURN_VOID",
            ),
            codeOf(out).constructors.single(),
        )
        dir.deleteRecursively()
    }

    @Test
    fun `whichever constructor makes the keeper, it reports`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        val keeper = ReadingStub.settings(
            constructors = arrayOf(ReadingStub.Made.plain(), ReadingStub.Made.plain("I", "I"), ReadingStub.Made.oneToSpare()),
        )
        run(app(dir, settings = setOf(keeper)), archive, out = out)
        val constructors = codeOf(out).constructors
        assertEquals(3, constructors.size)
        constructors.forEach { code ->
            assertEquals(1, code.count { it.contains(REPORT) }, code.toString())
            assertTrue(code[code.size - 2].contains(REPORT) && code.last().endsWith("RETURN_VOID"), code.toString())
        }
        dir.deleteRecursively()
    }

    @Test
    fun `an app in which the setting for mature content is not found is refused`() {
        val dir = tempDir()
        // The things that look like the keeper are in it. None of them is taken for it.
        val message = failure(app(dir, settings = emptySet()), archive)
        assertTrue(message.contains("does not keep its setting for mature content"), message)
        assertTrue(message.contains("was not applied"), message)
        dir.deleteRecursively()
    }

    @Test
    fun `an app with two places that say whether mature content is shown is refused, and both are named`() {
        val dir = tempDir()
        val two = setOf(ReadingStub.settings(), ReadingStub.settings(type = "Lstub/other;", getter = "k"))
        val message = failure(app(dir, settings = two), archive)
        assertTrue(message.contains("more than one place"), message)
        assertTrue(message.contains("stub.keeper.j") && message.contains("stub.other.k"), message)
        dir.deleteRecursively()
    }

    @Test
    fun `an app whose keeper has a constructor that cannot be changed safely is refused, and the reason is named`() {
        val reasons = mapOf(
            ReadingStub.Made.catching() to "catches errors",
            ReadingStub.Made.reusingItsRegister() to "reuses the register",
            ReadingStub.Made.reusingItsRegisterForAWideNumber() to "reuses the register",
            ReadingStub.Made.single() to "single register",
        )
        for ((made, reason) in reasons) {
            val dir = tempDir()
            // A constructor that could be changed stands beside it. One that cannot is enough.
            val keeper = ReadingStub.settings(constructors = arrayOf(ReadingStub.Made.plain("I"), made))
            val message = failure(app(dir, settings = setOf(keeper)), archive)
            assertTrue(message.contains(reason), "$reason: $message")
            assertTrue(message.contains("stub.keeper") && message.contains("was not applied"), message)
            dir.deleteRecursively()
        }
    }

    @Test
    fun `an app that is refused comes out as it went in`() {
        // Each of the three things that are looked at before anything is changed, wrong in turn.
        val refused: Map<String, (File) -> File> = mapOf(
            "catches errors" to { dir ->
                val keeper = ReadingStub.settings(
                    constructors = arrayOf(ReadingStub.Made.plain("I"), ReadingStub.Made.catching()),
                )
                app(dir, settings = setOf(keeper))
            },
            "somethingNew in a MetadataCell" to { dir ->
                app(dir, ReadingStub.metadataCell(alsoInsistsOn = listOf("somethingNew")))
            },
            "okhttp3.ResponseBody.string" to { dir ->
                app(
                    dir,
                    okHttp = OkHttpStub.classes { owner, name, flags ->
                        if (owner == "Lokhttp3/ResponseBody;" && name == "string") null else flags
                    },
                )
            },
        )
        for ((reason, build) in refused) {
            val dir = tempDir()
            val apk = build(dir)
            val out = dir.resolve("refused.apk")
            val failures = runRegardless(apk, out, archive)
            assertEquals(1, failures.size, failures.toString())
            assertTrue(failures.single().contains(reason), failures.single())

            // Not a line of the app's code is different, and nothing calls the extension.
            val builder = codeOf(out, BUILDER)
            assertEquals(codeOf(apk, BUILDER).constructors, builder.constructors, reason)
            assertEquals(codeOf(apk, BUILDER).methods, builder.methods, reason)
            assertEquals(codeOf(apk).constructors, codeOf(out).constructors, reason)
            assertEquals(codeOf(apk).methods, codeOf(out).methods, reason)
            val facts = inspect(out)
            assertFalse(facts.callsInBuild.any { it.startsWith(HOOK_CLASS) }, reason)
            assertEquals(emptyList(), facts.authorities, reason)
            dir.deleteRecursively()
        }
    }

    /**
     * Stands in for a patch of somebody else's that changes the method the extension
     * asks, the way Morphe's own "Permanently disable NSFW content" does: a way out with
     * the answer no, in front of everything the method did before.
     */
    private fun block(name: String, sawTheReport: (Boolean) -> Unit) =
        patch(name = name, description = "Test only", default = true) {
            execute {
                val keeper = mutableClassDefBy(KEEPER)
                sawTheReport(keeper.methods.filter { it.name == "<init>" }.any { made -> code(made).any { it.contains(REPORT) } })
                val asked = keeper.methods.single { it.name == "j" }
                val whatItDidBefore = asked.implementation!!.newLabelForIndex(0)
                listOf(
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
                        ImmutableMethodReference("Lstub/block;", "isEnabled", emptyList(), "Z"),
                    ),
                    BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
                    BuilderInstruction21t(Opcode.IF_EQZ, 0, whatItDidBefore),
                    BuilderInstruction11n(Opcode.CONST_4, 0, 0),
                    BuilderInstruction11x(Opcode.RETURN, 0),
                ).forEachIndexed { i, instruction -> asked.addInstruction(i, instruction) }
            }
        }

    @Test
    fun `it goes together with a patch that changes the method that is asked, whichever of the two runs first`() {
        // Patches run in the order of their names. Morphe's own comes before this one.
        val names = mapOf("Permanently disable NSFW content" to false, "Zz, the same after this patch" to true)
        for ((name, afterThisPatch) in names) {
            val dir = tempDir()
            val out = dir.resolve("both.apk")
            val before = codeOf(app(dir))
            var sawTheReport: Boolean? = null
            run(app(dir), archive, block(name) { sawTheReport = it }, out = out)
            assertEquals(afterThisPatch, sawTheReport, name)

            val after = codeOf(out)
            // The keeper reports, once, and is told the same name.
            assertEquals(
                listOf(
                    listOf(
                        "0: INVOKE_DIRECT v0 Ljava/lang/Object;-><init>",
                        "3: CONST_STRING v1 \"j\"",
                        "5: INVOKE_STATIC v0 v1 $REPORT",
                        "8: RETURN_VOID",
                    ),
                ),
                after.constructors,
                name,
            )
            // The other patch's way out stands in front of what the method did before, and all of that is still there.
            val asked = after.methods.getValue("j")
            assertEquals(
                listOf(
                    "0: INVOKE_STATIC Lstub/block;->isEnabled",
                    "3: MOVE_RESULT v0",
                    "4: IF_EQZ v0 to 8",
                    "6: CONST_4 v0",
                    "7: RETURN v0",
                ),
                asked.take(5),
                name,
            )
            assertEquals(
                before.methods.getValue("j").map { it.substringAfter(": ") },
                asked.drop(5).map { it.substringAfter(": ") },
                name,
            )
            dir.deleteRecursively()
        }
    }

    @Test
    fun `a keeper that nothing makes is refused`() {
        val dir = tempDir()
        val message = failure(app(dir, settings = setOf(ReadingStub.settings(constructors = emptyArray()))), archive)
        assertTrue(message.contains("nothing in the app makes it"), message)
        dir.deleteRecursively()
    }

    @Test
    fun `the stand-in OkHttp is the real one as far as names go`() {
        val classes = OkHttpStub.classes().associateBy { it.type }
        assertNotNull(classes[BUILDER])
        assertTrue(classes.size > 50, "only ${classes.size} classes")
        val chain = classes["Lokhttp3/Interceptor\$Chain;"]!!
        assertTrue(AccessFlags.INTERFACE.isSet(chain.accessFlags))
        assertTrue(chain.methods.any { it.name == "proceed" && it.implementation == null })
    }

    // The entry "Removed" of the sort menu (SortMenuHook.kt).

    private val opened = "Lapp/variablenine/archive/core/SortMenu;->opened"
    private val told = "Lapp/variablenine/archive/core/SortMenu;->chosen"

    private fun menuCode(apk: File) = codeOf(apk, ReadingStub.MENU).constructors.single()

    private fun choiceCode(apk: File) = codeOf(apk, ReadingStub.CHOICE).constructors.single()

    @Test
    fun `the sort menu hands its entries to the extension first, and a choice hands over what was chosen`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        run(app(dir, *ReadingStub.sortMenu().toTypedArray()), community, out = out)
        // Twenty registers: the object arrives in v11, the screen in v13, the list in v16.
        // That is too high for a call, so both are brought down first.
        val menu = menuCode(out)
        assertTrue(menu[0].endsWith(": MOVE_OBJECT_FROM16 v0 v13"), menu.toString())
        assertTrue(menu[1].endsWith(": MOVE_OBJECT_FROM16 v1 v16"), menu.toString())
        assertTrue(menu[2].endsWith(": INVOKE_STATIC v0 v1 $opened"), menu.toString())
        assertTrue(menu[3].contains("INVOKE_DIRECT v11"), menu.toString())
        assertEquals(5, menu.size)
        // Three registers: the entry lies in v1, where a call can take it from.
        val choice = choiceCode(out)
        assertTrue(choice[0].endsWith(": INVOKE_STATIC v1 $told"), choice.toString())
        assertEquals(3, choice.size)
        assertEquals(setOf("communityPatch"), switchedOn(out))

        // Patched again, and with the other patches: nothing is added twice.
        val twice = dir.resolve("twice.apk")
        run(out, community, archive, thread, out = twice)
        assertEquals(menu, menuCode(twice))
        assertEquals(choice, choiceCode(twice))
        dir.deleteRecursively()
    }

    @Test
    fun `a menu whose parameters lie low is called without moving anything`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        // Nine registers: the object in v0, the screen in v2, the list in v5.
        run(app(dir, *ReadingStub.sortMenu(menuRegisters = 9).toTypedArray()), community, out = out)
        val menu = menuCode(out)
        assertTrue(menu[0].endsWith(": INVOKE_STATIC v2 v5 $opened"), menu.toString())
        assertEquals(3, menu.size)
        dir.deleteRecursively()
    }

    @Test
    fun `only the patch for communities touches the sort menu`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        run(app(dir, *ReadingStub.sortMenu().toTypedArray()), archive, thread, out = out)
        assertEquals(2, menuCode(out).size)
        assertEquals(2, choiceCode(out).size)
        dir.deleteRecursively()
    }

    @Test
    fun `a sort menu that is not as expected is left alone, and the patch is applied without the entry`() {
        val dir = tempDir()
        // The menu's constructor catches: a call at its start could be caught with registers as they are not expected.
        val catching = dir.resolve("catching.apk")
        run(app(dir, *ReadingStub.sortMenu(menuCatches = true).toTypedArray()), community, out = catching)
        assertEquals(2, menuCode(catching).size)
        // Both calls or neither: an entry nobody is told about would be New under another name.
        assertEquals(2, choiceCode(catching).size)
        assertEquals(setOf("communityPatch"), switchedOn(catching))

        // Two classes are made like the menu: which one is it?
        val two = dir.resolve("two.apk")
        run(app(dir, *ReadingStub.sortMenu(menus = 2).toTypedArray()), community, out = two)
        assertEquals(2, menuCode(two).size)
        assertEquals(2, choiceCode(two).size)

        // And an app without any of it, which every other test here patches.
        val none = dir.resolve("none.apk")
        run(app(dir), community, out = none)
        assertEquals(setOf("communityPatch"), switchedOn(none))
        dir.deleteRecursively()
    }

    // The switches in the settings screen of the official Morphe patches (SettingsHook.kt).

    private val added = "Lapp/variablenine/archive/core/SettingsScreen;->add"

    private fun screenCode(apk: File) = codeOf(apk, ReadingStub.MORPHE_SCREEN).methods.getValue("initialize")

    @Test
    fun `the Morphe settings screen hands itself to the extension before it goes over its pages`() {
        val dir = tempDir()
        for (patch in listOf(archive, thread, community)) {
            val out = dir.resolve("patched.apk")
            run(app(dir, ReadingStub.morpheScreen()), patch, out = out)
            assertEquals(
                listOf(
                    "0: CONST_4 v0",
                    "1: INVOKE_STATIC_RANGE v2 $added",
                    "4: INVOKE_STATIC Lstub/style;->isModernStyle",
                    "7: MOVE_RESULT v0",
                    "8: RETURN_VOID",
                ),
                screenCode(out),
                patch.name,
            )
            // Patched again, and with the other patches: the call is not added twice.
            val twice = dir.resolve("twice.apk")
            run(out, archive, thread, community, out = twice)
            assertEquals(screenCode(out), screenCode(twice))
        }
        dir.deleteRecursively()
    }

    @Test
    fun `a screen that does not go over its pages hands itself over at every way out`() {
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        run(app(dir, ReadingStub.morpheScreen(goesOverItsPages = false, twoWaysOut = true)), archive, out = out)
        assertEquals(
            listOf(
                "0: CONST_4 v0",
                // The jump over the first way out still arrives at the second, in front of which the call stands.
                "1: IF_EQZ v0 to 7",
                "3: INVOKE_STATIC_RANGE v2 $added",
                "6: RETURN_VOID",
                "7: INVOKE_STATIC_RANGE v2 $added",
                "10: RETURN_VOID",
            ),
            screenCode(out),
        )
        dir.deleteRecursively()
    }

    @Test
    fun `the call is added when every patch has run, so a patch that runs later is not too late to bring the screen`() {
        // Patches run in the order of their names, and the official ones that bring the screen
        // may come after these. So nothing is added while the patches run: a patch that runs
        // last still sees the screen as it was, and the call is there in the end.
        val dir = tempDir()
        val out = dir.resolve("patched.apk")
        var sawTheCall: Boolean? = null
        val last = patch(name = "Zz, runs last", description = "Test only", default = true) {
            execute {
                sawTheCall = code(classDefBy(ReadingStub.MORPHE_SCREEN).methods.single { it.name == "initialize" })
                    .any { it.contains(added) }
            }
        }
        run(app(dir, ReadingStub.morpheScreen()), archive, last, out = out)
        assertEquals(false, sawTheCall)
        assertTrue(screenCode(out).any { it.contains(added) })
        dir.deleteRecursively()
    }

    @Test
    fun `a settings screen that is not as expected is left alone, and an app without one is patched all the same`() {
        val dir = tempDir()
        // The screen is no longer in the register it arrived in: handing that over would hand over something else.
        val reused = dir.resolve("reused.apk")
        val stub = app(dir, ReadingStub.morpheScreen(reusesItsRegister = true))
        val before = screenCode(stub)
        run(stub, archive, thread, community, out = reused)
        assertEquals(before, screenCode(reused))
        assertEquals(setOf("profilePatch", "threadPatch", "communityPatch"), switchedOn(reused))

        // No such screen: every other test here.
        val none = dir.resolve("none.apk")
        run(app(dir), archive, out = none)
        assertEquals(setOf("profilePatch"), switchedOn(none))
        dir.deleteRecursively()
    }
}
