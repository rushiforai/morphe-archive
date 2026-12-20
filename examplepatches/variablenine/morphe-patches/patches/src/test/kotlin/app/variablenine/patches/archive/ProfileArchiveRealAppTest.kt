package app.variablenine.patches.archive

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.variablenine.patches.preview.editorPlaces
import app.variablenine.patches.preview.textLayouts
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val OURS = "Lapp/variablenine/archive/"
private const val BUILDER = "Lokhttp3/OkHttpClient\$Builder;"
private const val HOOK = "Lapp/variablenine/archive/net/ClientHook;->onClientBuild"

/**
 * What the extension takes for granted about the app, beyond what the patch checks by
 * itself while it is applied: names it sends, and names it looks for in Reddit's answers.
 * The app has each of them as a text of its own.
 */
private val NAMES = listOf(
    // The questions about single posts and comments that the extension asks the way the app does.
    "PostsByIds", "LiveCommentsByIds",
    // How the app says which question a request is.
    "X-APOLLO-OPERATION-NAME", "X-APOLLO-OPERATION-ID",
    // Where the lists are in the answers, and what is in them.
    "profileFeed", "redditorInfoByName", "postsInfoByIds", "commentsByIds", "elements", "pageInfo", "edges",
    "hasNextPage", "endCursor", "node", "cells", "crosspostCells", "groupId", "adPayload", "profileNoContentType",
    "statusIndicators", "createdAt", "postInfo", "commentStats", "richtextMedia", "preview", "prefixedName",
    // The kinds of things, as Reddit names them.
    "CellGroup", "MetadataCell", "TitleCell", "IndicatorsCell", "PreviewTextCell", "ImageCell", "LinkCell",
    "ActionCell", "ProfilesNoContentBannerUnit", "PostPreviewComponent", "NativeCellColor", "SubredditPost",
    "ProfilePost", "UnavailablePost", "DeletedSubredditPost",
    // What decides who is shown what: the parts of the question about posts that are switched
    // on, and what is read from its answer (docs/MAINTENANCE.md, "Who is shown what").
    "includeDeletedPosts", "includeUnavailablePostReason", "includeSubredditInPosts", "isNsfw", "removedByCategory",
)

/**
 * The patch applied to the real Reddit app, for whoever has the app file:
 *
 *     ./gradlew :patches:test -Parchive.redditApk=/path/to/base.apk
 *
 * (An .apkm or .xapk file is a zip archive with the base.apk inside.) Without the
 * property this test is skipped: an app file cannot be kept in the repository.
 *
 * It answers what [ProfileArchivePatchTest] cannot, with its stand-in app: whether this
 * version of Reddit is one the patch fits. See docs/MAINTENANCE.md for what to do with
 * each kind of failure.
 */
class ProfileArchiveRealAppTest {

    private val apk: File? = System.getProperty("archive.redditApk")?.takeIf { it.isNotBlank() }?.let(::File)

    private val bundle: Set<Patch> by lazy { loadPatchesFromJar(setOf(File(System.getProperty("patches.bundle")))) }

    private val archive: Patch get() = bundle.single { it.name == "Profile archive" }

    private val thread: Patch get() = bundle.single { it.name == "Thread archive" }

    private val community: Patch get() = bundle.single { it.name == "Subreddit archive" }

    private val preview: Patch get() = bundle.single { it.name == "Markdown preview" }

    private fun run(apk: File, vararg selected: Patch, out: File? = null) {
        val work = createTempDirectory("archive-real").toFile()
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

    @Test
    fun `the real app takes the patch, and has everything the patch relies on`() {
        assumeTrue(apk != null, "no app file named with -Parchive.redditApk")
        val app = apk!!
        assertTrue(app.isFile, "$app is not a file")

        val dir = createTempDirectory("archive-real-out").toFile()
        try {
            // All the way: the patched app is written out and read again.
            val patched = dir.resolve("patched.apk")
            run(app, archive, thread, community, preview, out = patched)

            var calls = emptyList<String>()
            var authorities = emptyList<String?>()
            var extension = false
            var check: RowCheck? = null
            var threadCheck: RowCheck? = null
            var communityCheck: RowCheck? = null
            // The sort menu as the patch finds it again, and how its two constructors start.
            var menu: SortMenuPlaces? = null
            var menuStart = emptyList<String>()
            var choiceStart = emptyList<String>()
            var switches = emptyMap<String, Int>()
            // The preview: where a text is made ready to be laid out, and where the editor tells its text.
            var layouts = emptyList<String>()
            var editors = emptyList<String>()
            var missingNames = emptyList<String>()
            var ids = emptyMap<String, Boolean>()
            var took = 0L
            var keeper: SettingsKeeper? = null
            var silent = -1
            // Of every constructor: the register the new object arrives in, and the code.
            var made = emptyList<Pair<Int, List<String>>>()
            val reader = patch(name = "Read back", description = "Test only", default = true) {
                execute {
                    val build = classDefBy(BUILDER).methods.single { it.name == "build" && it.parameterTypes.isEmpty() }
                    calls = build.implementation!!.instructions
                        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                        .map { "${it.definingClass}->${it.name}" }
                    extension = classDefByOrNull("${OURS}net/ArchiveInterceptor;") != null
                    resourceXml("AndroidManifest.xml").use { manifest ->
                        authorities = manifest.root.children("application").single().children("provider")
                            .filter { it.attribute("android:name") == "app.variablenine.archive.ArchiveProvider" }
                            .map { it.attribute("android:authorities") }
                    }

                    val start = System.nanoTime()
                    check = checkRows("profile", listOf("SubmittedPostsFeedSdui", "SubmittedComments"))
                    took = (System.nanoTime() - start) / 1_000_000
                    threadCheck = checkRows("thread", listOf("PostComments", "GetCommentByIdWithChildren"))
                    communityCheck = checkRows("community", listOf("SubredditFeedSdui"))
                    menu = sortMenu()?.also {
                        menuStart = code(it.made).take(4)
                        choiceStart = code(it.chosen).take(2)
                    }
                    // A switch that is on answers yes before anything else: two instructions more than one that is off.
                    switches = classDefBy("${OURS}core/Features;").methods.filter { it.name.endsWith("Patch") }
                        .associate { it.name to it.implementation!!.instructions.count() }

                    // The places of the preview, found again the way the patch found them, with what stands there now.
                    layouts = textLayouts().map { place ->
                        val lines = code(place.made)
                        "${place.classDef.type}: " + lines.subList(place.index - 2, place.index + 1).joinToString(" | ")
                    }
                    editors = editorPlaces().map { place ->
                        "${place.classDef.type}->${place.method.name}: " + code(place.method)[place.index]
                    }

                    // Found again in the patched app, the way the patch found it. Nothing is left to change.
                    val found = settingsKeeper()
                    keeper = found
                    silent = found.report()
                    made = classDefBy(found.type).methods.filter { it.name == "<init>" }.map {
                        it.implementation!!.registerCount - MethodUtil.getParameterRegisterCount(it) to code(it)
                    }

                    fun inTheApp(text: String) = classDefByStrings(text).any { !it.type.startsWith(OURS) }
                    missingNames = NAMES.filterNot(::inTheApp)
                    // The ids under which Reddit knows the two questions, as the extension sends them.
                    ids = listOf("Posts", "Comments").associate { feed ->
                        val id = classDefBy("${OURS}gql/$feed;").methods.single { it.name == "lookupId" }
                            .implementation!!.instructions
                            .firstNotNullOf { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
                        assertTrue(id.matches(Regex("[0-9a-f]{64}")), id)
                        feed to inTheApp(id)
                    }
                }
            }
            run(patched, reader)

            assertEquals(HOOK, calls.first(), "the first thing build() does")
            assertEquals(1, calls.count { it == HOOK }, "the hook, once")
            assertTrue(extension, "extension classes merged into the app")
            assertEquals(listOf<String?>("com.reddit.frontpage.profilearchive"), authorities)

            // The keeper of the account's settings: every constructor hands the object and the
            // name of the method to the extension, as the last thing before it returns.
            val found = keeper!!
            println("Profile archive, mature content is asked of ${found.type}->${found.getter}()Z")
            assertEquals(0, silent, "constructors of the keeper of settings that do not report")
            assertTrue(made.isNotEmpty(), "the keeper of settings has no constructor")
            val name = Regex("\\d+: CONST_STRING(_JUMBO)? v1 \"${Regex.escape(found.getter)}\"")
            made.forEach { (itself, code) ->
                val returns = code.indices.filter { code[it].endsWith(": RETURN_VOID") }
                assertTrue(returns.isNotEmpty(), code.toString())
                returns.forEach { i ->
                    assertTrue(i >= 2 && code[i - 1].endsWith(" INVOKE_STATIC v0 v1 ${OURS}core/Viewer;->keeper"), code.toString())
                    assertTrue(name.matches(code[i - 2]), code.toString())
                    // What is handed over in v0 is the object: it arrived there, or was put there just before.
                    if (itself != 0) {
                        assertTrue(i >= 3 && code[i - 3].endsWith(": MOVE_OBJECT_FROM16 v0 v$itself"), code.toString())
                    }
                }
                // And nothing else ever went into the register it arrived in.
                println("  the object arrives in v$itself: " + code.takeLast(if (itself == 0) 4 else 5).joinToString(" | "))
            }

            val rows = check!!
            println("Profile archive, row check on the real app (${took} ms):")
            rows.readings.forEach { reading ->
                println("  ${reading.kind.name} by ${reading.kind.foundBy}: ${reading.readers} reader(s)")
            }
            // Said before anything is held against the app, so that one run shows all of it.
            println("Profile archive, names the extension relies on that this app lacks: " + missingNames.ifEmpty { "none" })
            println("Profile archive, whether this app knows the questions by id under the ids the extension sends: $ids")
            assertEquals(emptyList(), rows.problems)
            // If a kind is no longer found, the check has stopped checking it. That is no
            // danger by itself, but the patch then guards less than it says.
            val unread = rows.readings.filter { it.readers == 0 }
                // Read without insisting on anything, in the version this was written for.
                .filterNot { it.kind.name == "CellGroup" && "adPayload" in it.kind.foundBy }
                .map { "${it.kind.name} by ${it.kind.foundBy}" }
            assertEquals(emptyList(), unread, "kinds whose reading code was not recognised in this app")

            val threadRows = threadCheck!!
            println("Thread archive, row check on the real app:")
            threadRows.readings.forEach { reading ->
                println("  ${reading.kind.name} by ${reading.kind.foundBy}: ${reading.readers} reader(s)")
            }
            assertEquals(emptyList(), threadRows.problems)
            assertEquals(
                emptyList(),
                threadRows.readings.filter { it.readers == 0 }.map { "${it.kind.name} by ${it.kind.foundBy}" },
                "kinds whose reading code was not recognised in this app",
            )
            val communityRows = communityCheck!!
            println("Subreddit archive, row check on the real app:")
            communityRows.readings.forEach { reading ->
                println("  ${reading.kind.name} by ${reading.kind.foundBy}: ${reading.readers} reader(s)")
            }
            assertEquals(emptyList(), communityRows.problems)
            assertEquals(
                emptyList(),
                communityRows.readings.filter { it.readers == 0 }
                    .filterNot { it.kind.name == "CellGroup" && "adPayload" in it.kind.foundBy }
                    .map { "${it.kind.name} by ${it.kind.foundBy}" },
                "kinds whose reading code was not recognised in this app",
            )
            val places = menu
            assertTrue(places != null, "the sort menu is found in this app")
            println("Subreddit archive, the sort menu is ${places!!.menu.type}, a choice is ${places.choice.type}:")
            println("  menu: " + menuStart.joinToString(" | "))
            println("  choice: " + choiceStart.joinToString(" | "))
            assertEquals(1, menuStart.count { it.contains("${OURS}core/SortMenu;->opened") }, menuStart.toString())
            assertEquals(1, choiceStart.count { it.contains("${OURS}core/SortMenu;->chosen") }, choiceStart.toString())
            assertTrue(choiceStart.first().contains("INVOKE_STATIC"), choiceStart.toString())

            assertEquals(
                mapOf("profilePatch" to 4, "threadPatch" to 4, "communityPatch" to 4, "previewPatch" to 4),
                switches,
                "all parts switched on",
            )

            println("Markdown preview, a text is made ready to be laid out in: $layouts")
            println("Markdown preview, the editor for comments tells its text in:")
            editors.forEach { println("  $it") }
            assertEquals(1, layouts.size, "places where a text is made ready to be laid out")
            val previewCalls = "${OURS}editor/Preview;"
            assertTrue(
                Regex(".*: \\d+: INVOKE_STATIC_RANGE v\\d+ ${Regex.escape(previewCalls)}->styled \\| \\d+: MOVE_RESULT_OBJECT v\\d+ \\| \\d+: IPUT_OBJECT v\\d+ v\\d+")
                    .matches(layouts.single()),
                layouts.single(),
            )
            assertTrue(editors.isNotEmpty(), "places where the editor for comments tells its text")
            editors.forEach { assertTrue(it.contains("INVOKE_STATIC_RANGE") && it.contains(previewCalls), it) }
            // Both forms of the editor this version has: the one handed its text, and the one that keeps it.
            assertTrue(editors.any { it.contains("$previewCalls->value") }, editors.toString())
            assertTrue(editors.any { it.contains("$previewCalls->state") }, editors.toString())

            assertEquals(emptyList(), missingNames, "names the extension relies on and this app does not have")
            assertEquals(mapOf("Posts" to true, "Comments" to true), ids, "ids of the questions by id, as this app has them")
        } finally {
            dir.deleteRecursively()
        }
    }
}
