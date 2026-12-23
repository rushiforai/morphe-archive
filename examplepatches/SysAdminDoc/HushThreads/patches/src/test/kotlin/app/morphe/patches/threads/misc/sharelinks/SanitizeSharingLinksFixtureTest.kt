/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.misc.sharelinks

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.download.POST_TYPE_NAME
import app.morphe.patches.threads.download.TreeModelFixtures
import app.morphe.patches.threads.download.isTreeModel
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.util.BitSet

/**
 * Sanitize sharing links on each declared build: one parser of the permalink answer in the whole
 * build, and the patch sends the link it parses through the extension right before the response
 * object keeps it.
 */
class SanitizeSharingLinksFixtureTest {
    private companion object {
        /** Send and WhatsApp status or Instagram story: each fetches the link and is resumed without its post. */
        val RESUMED = listOf(
            "Lcom/instagram/barcelona/share/viewmodel/usecases/SendUseCase;",
            "Lcom/instagram/barcelona/share/usecase/CreateWAStatusOrIGStoryUseCase;",
        )

        /**
         * What the post link hook runs, from clearing its scratch registers to the call's answer:
         * the post's code and author read off its data, then the author's username off the
         * author's data, each null skipping to the call.
         */
        val POST_READS = listOf(
            Opcode.CONST_4, Opcode.CONST_4, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT,
            Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
        )
    }

    private val sanitize ="$EXTENSION_PACKAGE/misc/LinkCleaner;->sanitizeShared(Ljava/lang/String;)Ljava/lang/String;"

    @Test
    fun `the extension's link cleaner takes and answers a string`() {
        val cleaner = ExtensionDex.classDef("$EXTENSION_PACKAGE/misc/LinkCleaner;")
        val method = cleaner.methods.single { it.name == "sanitizeShared" }
        assertTrue(AccessFlags.STATIC.isSet(method.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags))
        assertEquals(listOf("Ljava/lang/String;"), method.parameterTypes.map { it.toString() })
        assertEquals("Ljava/lang/String;", method.returnType)
    }

    @Test
    fun `the extension's post link takes the link, an author and a code`() {
        val cleaner = ExtensionDex.classDef("$EXTENSION_PACKAGE/misc/LinkCleaner;")
        val method = cleaner.methods.single { it.name == "postLink" }
        assertTrue(AccessFlags.STATIC.isSet(method.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags))
        assertEquals(POST_LINK, "${method.definingClass}->postLink(${method.parameterTypes.joinToString("")})${method.returnType}")
        val inApp = cleaner.methods.single { it.name == "inAppLink" }
        assertTrue(AccessFlags.STATIC.isSet(inApp.accessFlags) && AccessFlags.PUBLIC.isSet(inApp.accessFlags))
        assertEquals(IN_APP_LINK, "${inApp.definingClass}->inAppLink(${inApp.parameterTypes.joinToString("")})${inApp.returnType}")
        val story = cleaner.methods.single { it.name == "storyLink" }
        assertTrue(AccessFlags.STATIC.isSet(story.accessFlags) && AccessFlags.PUBLIC.isSet(story.accessFlags))
        assertEquals(STORY_LINK, "${story.definingClass}->storyLink(${story.parameterTypes.joinToString("")})${story.returnType}")
    }

    /**
     * A website of the person's own goes only in links that leave Meta's apps. Threads' chats, Instagram
     * and a WhatsApp status know a post by Threads' address, so those keep it.
     */
    @Test
    fun `each declared build tells links that leave Meta's apps from links that stay in them`() {
        val share = "Lcom/instagram/barcelona/share/usecase/"
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val classes = parserClasses(build)
            val reads = linkReader(classes)
            fun readers(type: String) = classes.single { it.type == type }.methods.filter { reads(it).isNotEmpty() }
            val leaving = readers("${share}CopyToClipboardUseCase\$copyLink\$result\$1;") +
                readers("${share}ShareToAppUseCase\$shareToApp\$result\$1;") +
                listOfNotNull(fetchOf(classes).method, quickSends(build, classes))
            val staying = RESUMED.flatMap { readers(it) } + shareToInstagram(classes)
            assertTrue("${build.name}: ${leaving.size} leave, ${staying.size} stay", leaving.size >= 3 && staying.size == 3)

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            sanitizeSharingLinksPatch.execute(context)

            for ((stocks, hook, other) in listOf(Triple(leaving, POST_LINK, IN_APP_LINK), Triple(staying, IN_APP_LINK, POST_LINK))) {
                for (stock in stocks) {
                    val calls = context.mutableClassDefBy(stock.definingClass).methods
                        .single { it.name == stock.name && it.parameterTypes == stock.parameterTypes }
                        .instructions().mapNotNull { it.method()?.toString() }
                    assertEquals("${build.name} ${stock.definingClass}", listOf(reads(stock).size, 0),
                        listOf(calls.count { it == hook }, calls.count { it == other }))
                }
            }
        }
    }

    @Test
    fun `each declared build hands the post's author and code to the extension after both link reads`() {
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val where = build.name
            val classes = parserClasses(build)
            val fetch = fetchOf(classes)
            val stock = fetch.body
            assertEquals("$where: the fetch reads the link twice", 2, fetch.reads.size)
            if ("513008701" in where) {
                // Read off the models' switch cases by hand.
                val models = TreeModelFixtures.of(build)
                assertEquals(where, listOf("LX/AA0;->A6r:Ljava/lang/String;", "LX/AA0;->A37:LX/2pa;", "LX/2nh;->A7R:Ljava/lang/String;"),
                    listOf(models.field(models.post, "code"), models.field(models.post, "user"), models.field(models.user, "username"))
                        .map { it.toString() })
            }

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            sanitizeSharingLinksPatch.execute(context)

            val mutable = context.mutableClassDefBy(PERMALINK_REPOSITORY).methods.single { it.isPostLinkFetch(classes.postModel()) }
            val patched = mutable.instructions()
            assertEquals("$where: twelve instructions after each read", stock.size + 24 + stock.lowLinkCopies(fetch.reads), patched.size)
            assertEquals("$where: no new registers", fetch.method.implementation!!.registerCount, mutable.implementation!!.registerCount)
            for ((n, read) in fetch.reads.withIndex()) {
                val at = read + 2 + 12 * n + stock.copiesBefore(fetch.reads, n)
                val high = fetch.link(read)
                val link = lowLink(where, patched, at, 12, high)
                val block = patched.subList(at, at + 12)
                assertEquals("$where: hook shape after read $read", POST_READS, block.map { it.opcode })
                val (code, name) = assertPostReads("$where read $read", block, 0, fetch.post, link, TreeModelFixtures.of(build))
                assertTrue("$where: two scratch registers apart from the link and the post",
                    setOf(code, name, link, high, fetch.post).size == if (link == high) 4 else 5)
                val live = RegisterLiveness.of(fetch.method).liveInto(read + 2)
                assertTrue("$where: nothing reads v$code or v$name after read $read",
                    listOfNotNull(code, name, link.takeIf { it != high }).none { it in live })
                assertEquals("$where: a post without a value skips to the call", at + 10, patched.target(at + 2))
                assertEquals("$where: no author skips to the call", at + 10, patched.target(at + 7))
                assertEquals("$where: then the fetch goes on as it did", stock[read + 2].opcode,
                    patched[at + 12 + if (link == high) 0 else 1].opcode)
            }
            assertEquals("$where: one parser call, two fetch calls", 2, patched.count { it.method()?.toString() == POST_LINK })
        }
    }

    @Test
    fun `the fetch selector skips a result without a post and refuses missing or duplicate post results`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = parserClasses(build)
            val fetch = fetchOf(classes)
            for (variant in listOf("decoy", "missing", "duplicate")) {
                clearMatches()
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val repository = context.mutableClassDefBy(PERMALINK_REPOSITORY)
                val selected = repository.methods.single { it.name == fetch.method.name && it.parameterTypes == fetch.method.parameterTypes }
                val duplicate = ImmutableMethod(
                    PERMALINK_REPOSITORY, "decoyFetch", fetch.method.parameters, fetch.method.returnType,
                    fetch.method.accessFlags, fetch.method.annotations, fetch.method.hiddenApiRestrictions, fetch.method.implementation,
                ).toMutable()
                if (variant == "missing") {
                    selected.replaceInstruction(fetch.store, "nop")
                } else {
                    if (variant == "decoy") duplicate.replaceInstruction(fetch.store, "nop")
                    repository.methods.add(duplicate)
                }
                if (variant == "decoy") {
                    sanitizeSharingLinksPatch.execute(context)
                    assertEquals("${build.name}: the real fetch still gets both hooks", 2,
                        selected.instructions().count { it.method()?.toString() == POST_LINK })
                    assertEquals("${build.name}: the decoy gets no hook", 0,
                        duplicate.instructions().count { it.method()?.toString() == POST_LINK })
                } else {
                    val error = assertThrows(PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }.message.orEmpty()
                    assertTrue("$variant: $error", error.contains("the fetch that stores the post with its links"))
                    assertTrue("$variant: $error", error.contains("found ${if (variant == "missing") 0 else 2}"))
                }
            }
        }
    }

    @Test
    fun `each declared build hands the post out of its holder where Copy link and the other rows read the link`() {
        val share = "Lcom/instagram/barcelona/share/"
        val copy = "${share}usecase/CopyToClipboardUseCase\$copyLink\$result\$1;"
        val shareToApp = "${share}usecase/ShareToAppUseCase\$shareToApp\$result\$1;"
        val kept = RESUMED
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val where = build.name
            val classes = parserClasses(build)
            val fetch = fetchOf(classes)
            val getter = fetch.body[fetch.reads.first()].method()!!
            fun Method.reads() = instructions().indices.filter { index ->
                instructions()[index].method()?.let { it.name == getter.name && it.definingClass == getter.definingClass } == true
            }
            val models = TreeModelFixtures.of(build)
            val postType = models.post
            val holders = classes.filter { holder ->
                holder.type != PERMALINK_REPOSITORY && holder.instanceFields.count { it.type == postType } == 1 &&
                    holder.methods.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.reads().isNotEmpty() }
            }.associateBy { it.type }
            // Share to Instagram's coroutine kept its post in a typed field until 459, which merged it with another.
            assertTrue("$where: Copy link and Share to another app hold their post: ${holders.keys}",
                holders.keys.containsAll(listOf(copy, shareToApp)))
            for (type in kept) assertTrue("$where: $type keeps no post the hook could read", type !in holders)

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            sanitizeSharingLinksPatch.execute(context)

            for ((type, holder) in holders) {
                val post = holder.instanceFields.single { it.type == postType }
                for (stock in holder.methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.reads().isNotEmpty() }) {
                    val mutable = context.mutableClassDefBy(type).methods.single { it.name == stock.name && it.parameterTypes == stock.parameterTypes }
                    val patched = mutable.instructions()
                    val self = stock.implementation!!.registerCount - 1 -
                        stock.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
                    val reads = stock.reads()
                    val body = stock.instructions()
                    assertEquals("$where $type: fourteen instructions after each read", body.size + 14 * reads.size + body.lowLinkCopies(reads), patched.size)
                    for ((n, read) in reads.withIndex()) {
                        val at = read + 2 + 14 * n + body.copiesBefore(reads, n)
                        val high = body.linkAt(read)
                        val link = lowLink("$where $type", patched, at, 14, high)
                        val block = patched.subList(at, at + 14)
                        assertEquals("$where $type: hook shape after read $read",
                            listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT) + POST_READS, block.map { it.opcode })
                        val media = (block[0] as TwoRegisterInstruction).registerA
                        assertEquals("$where $type: the post comes from this", self, (block[0] as TwoRegisterInstruction).registerB)
                        val load = block[1] as TwoRegisterInstruction
                        assertEquals("$where $type: out of the holder's one post field", listOf(media, media, "$type->${post.name}:$postType"),
                            listOf(load.registerA, load.registerB, block[1].field().toString()))
                        val (code, name) = assertPostReads("$where $type read $read", block, 2, media, link, models)
                        assertTrue("$where $type: three scratch registers apart from the link",
                            setOf(media, code, name, link, high).size == if (link == high) 4 else 5)
                        val live = RegisterLiveness.of(stock).liveInto(read + 2)
                        assertTrue("$where $type: nothing reads the scratch registers after read $read",
                            listOfNotNull(media, code, name, link.takeIf { it != high }).none { it in live })
                        assertEquals("$where $type: a missing post skips to the call", at + 12, patched.target(at + 4))
                        assertEquals("$where $type: no author skips to the call", at + 12, patched.target(at + 9))
                    }
                    assertEquals("$where $type: one call per read", reads.size, patched.count { it.method()?.toString() == POST_LINK })
                }
            }
        }
    }

    @Test
    fun `each declared build keeps the post against its continuation where Send and the story share fetch the link`() {
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val where = build.name
            val classes = parserClasses(build)
            val reads = linkReader(classes)
            val stocks = RESUMED.map { type -> classes.single { it.type == type }.methods.single { reads(it).isNotEmpty() } }
            val models = TreeModelFixtures.of(build)

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            sanitizeSharingLinksPatch.execute(context)

            for (stock in stocks) {
                val name = "$where ${stock.definingClass}"
                val body = stock.instructions()
                val call = body.indices.single { body[it].isPlainFetchCall(models.post) }
                val arguments = (body[call] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG) }
                val coroutine = arguments[4]
                val last = stock.implementation!!.registerCount - 1
                val copy = body.indices.single { body[it].isObjectMoveTo(coroutine) }
                assertTrue("$name: v$coroutine copies the continuation the method was called with",
                    stock.keepsEntryObjectAt(copy, (body[copy] as TwoRegisterInstruction).registerB, last))
                val mediaParameter = stock.parameterTypes.indexOfFirst { it.toString() == models.post }
                assertTrue("$name: a typed post parameter", mediaParameter >= 0)
                val parametersStart = stock.implementation!!.registerCount - stock.parameterTypes.sumOf { it.registerWidth() }
                assertTrue("$name: the fetch gets its typed post parameter, including a low-register copy",
                    stock.keepsEntryObjectAt(call, arguments[2],
                        parametersStart + stock.parameterTypes.take(mediaParameter).sumOf { it.registerWidth() }))

                val patched = context.mutableClassDefBy(stock.definingClass).methods
                    .single { it.name == stock.name && it.parameterTypes == stock.parameterTypes }.instructions()
                val stockReads = reads(stock)
                assertEquals("$name: one call before the fetch, fifteen after each read",
                    body.counted() + 1 + 15 * stockReads.size + body.lowLinkCopies(stockReads), patched.counted())
                assertEquals("$name: the post goes in just before the fetch", REMEMBER_POST, patched[call].method().toString())
                assertEquals(listOf(coroutine, arguments[2]), (patched[call] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
                assertEquals("$name: then the fetch as it was", body[call].method().toString(), patched[call + 1].method().toString())
                for ((n, read) in stockReads.withIndex()) {
                    val at = read + 2 + (if (read > call) 1 else 0) + 15 * n + body.copiesBefore(stockReads, n)
                    assertRecall("$name read $read", stock, read, patched, at, coroutine, models, IN_APP_LINK)
                }
            }
        }
    }

    @Test
    fun `each declared build with quick sends keeps the post against their coroutine before it empties its post field`() {
        var seen = 0
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val where = build.name
            val classes = parserClasses(build)
            // A build can resolve no link for WhatsApp quick sends, as 448 did.
            val stock = quickSends(build, classes) ?: continue
            seen++
            val body = stock.instructions()
            val owner = stock.implementation!!.registerCount - 2
            val stockReads = linkReader(classes)(stock)
            val models = TreeModelFixtures.of(build)
            val cast = (0 until stockReads.first()).last { body[it].opcode == Opcode.CHECK_CAST && body[it].type() == models.post }
            val load = body[cast - 1] as TwoRegisterInstruction
            val post = (body[cast] as OneRegisterInstruction).registerA
            val self = load.registerB
            assertEquals("$where: the post comes out of the coroutine's own field", listOf(Opcode.IGET_OBJECT, post, self),
                listOf(body[cast - 1].opcode, load.registerA, load.registerB))
            assertTrue("$where: the field receiver copies the coroutine's entry this",
                stock.keepsEntryObjectAt(cast - 1, self, owner))
            assertTrue("$where: which it empties before it waits",
                body.any { it.opcode == Opcode.IPUT_OBJECT && it.field() == body[cast - 1].field() })

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            sanitizeSharingLinksPatch.execute(context)

            val patched = context.mutableClassDefBy(stock.definingClass).methods.single { it.name == stock.name }.instructions()
            assertEquals("$where: one call after the cast, fifteen after each read",
                body.counted() + 1 + 15 * stockReads.size + body.lowLinkCopies(stockReads), patched.counted())
            assertEquals("$where: the post goes in right after its cast", REMEMBER_POST, patched[cast + 1].method().toString())
            assertEquals(listOf(self, post), (patched[cast + 1] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
            for ((n, read) in stockReads.withIndex()) {
                // Through this, as 452 reuses the alias between the cast and the read.
                assertRecall("$where read $read", stock, read, patched, read + 3 + 15 * n + body.copiesBefore(stockReads, n), owner, models)
            }
        }
        assertTrue("a declared build has quick sends", seen > 0)
    }

    @Test
    fun `each declared build cleans Share to Instagram's link right after its coroutine casts the post`() {
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val where = build.name
            val classes = parserClasses(build)
            val reads = linkReader(classes)
            val models = TreeModelFixtures.of(build)
            val stock = shareToInstagram(classes)
            val body = stock.instructions()
            val read = reads(stock).single()
            val link = body.linkAt(read)
            val cast = (read until body.size).first { body[it].opcode == Opcode.CHECK_CAST && body[it].type() == models.post }
            val post = (body[cast] as OneRegisterInstruction).registerA
            val owner = stock.implementation!!.registerCount - 2
            assertEquals("$where: the post comes out of the coroutine's own field", listOf(Opcode.IGET_OBJECT, post, stock.definingClass),
                listOf(body[cast - 1].opcode, (body[cast - 1] as TwoRegisterInstruction).registerA, body[cast - 1].field()!!.definingClass))
            assertTrue("$where: through the coroutine's entry this",
                stock.keepsEntryObjectAt(cast - 1, (body[cast - 1] as TwoRegisterInstruction).registerB, owner))
            // Straight from the read to the cast: no branch, nothing jumps in, nothing writes the link.
            val flow = ControlFlow.of(stock)
            for (at in read + 1..cast) {
                assertEquals("$where: $at leads only on", listOf(at + 1), flow.normal[at])
                assertTrue("$where: $at keeps the link", at == read + 1 || !body[at].opcode.setsRegister() ||
                    (body[at] as? OneRegisterInstruction)?.registerA != link)
            }
            assertTrue("$where: nothing jumps between the read and the cast", (read + 2..cast + 1).all { at ->
                flow.normal.indices.none { from -> from != at - 1 && at in flow.normal[from] } && flow.exceptional.none { at in it }
            })
            assertTrue("$where: no handler between the read and the cast", (read + 1..cast).all { flow.exceptional[it].isEmpty() })

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            sanitizeSharingLinksPatch.execute(context)

            val patched = context.mutableClassDefBy(stock.definingClass).methods
                .single { it.name == stock.name && it.parameterTypes == stock.parameterTypes }.instructions()
            assertEquals("$where: twelve instructions after the cast", body.size + 12, patched.size)
            assertEquals("$where: nothing up to the cast changed", body.take(cast + 1).map { it.opcode }, patched.take(cast + 1).map { it.opcode })
            assertEquals("$where: nor after the hook", body.drop(cast + 1).map { it.opcode }, patched.drop(cast + 13).map { it.opcode })
            val block = patched.subList(cast + 1, cast + 13)
            assertEquals("$where: hook shape", POST_READS, block.map { it.opcode })
            val (code, name) = assertPostReads("$where", block, 0, post, link, models, IN_APP_LINK)
            val live = RegisterLiveness.of(stock).liveInto(cast + 1)
            assertTrue("$where: the hook's scratch registers are free there", listOf(code, name).none { it in live || it == post || it == link })
            assertEquals("$where: one call", 1, patched.count { it.method()?.toString() == IN_APP_LINK })
        }
    }

    @Test
    fun `Share to Instagram's link written over or jumped past before the post's cast is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = parserClasses(build)
            val stock = shareToInstagram(classes)
            val body = stock.instructions()
            val read = linkReader(classes)(stock).single()
            val link = body.linkAt(read)
            val cast = (read until body.size).first { body[it].opcode == Opcode.CHECK_CAST && body[it].type() == TreeModelFixtures.of(build).post }
            for ((label, at, code) in listOf(
                Triple("link written over", cast - 1, "const/16 v$link, 0x0"),
                Triple("a branch in the run", read + 2, listOf("goto :skip", "nop", ":skip", "nop").joinToString("\n")),
            )) {
                clearMatches()
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                context.mutableClassDefBy(stock.definingClass).methods
                    .single { it.name == stock.name && it.parameterTypes == stock.parameterTypes }
                    .addInstructions(at, code)
                val error = assertThrows("${build.name} $label", PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }
                assertTrue("$label: ${error.message}", error.message.orEmpty().contains("without one cast of its own post field on every path there"))
            }
        }
    }

    /** Share to Instagram's coroutine body: since 459 one class with another coroutine, which reads the link before it casts its post. */
    private fun shareToInstagram(classes: List<ClassDef>): Method {
        val reads = linkReader(classes)
        return classes.flatMap { it.methods }.single { method ->
            method.name == "invokeSuspend" && reads(method).isNotEmpty() && method.instructions().any {
                it.opcode == Opcode.CHECK_CAST && it.type() == SHARE_TO_INSTAGRAM
            }
        }
    }

    @Test
    fun `continuation and coroutine aliases refuse foreign values wide clobbers and mixed paths`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = parserClasses(build)
            val reads = linkReader(classes)
            val story = classes.single { it.type == RESUMED.last() }.methods.single { reads(it).isNotEmpty() }
            val body = story.instructions()
            val postType = TreeModelFixtures.of(build).post
            val call = body.indices.single { body[it].isPlainFetchCall(postType) }
            val key = (body[call] as FiveRegisterInstruction).registerG
            val copy = body.indices.single { body[it].isObjectMoveTo(key) }
            val source = (body[copy] as TwoRegisterInstruction).registerB
            val mediaParameter = story.parameterTypes.indexOfFirst { it.toString() == postType }
            val post = story.implementation!!.registerCount - story.parameterTypes.sumOf { it.registerWidth() } +
                story.parameterTypes.take(mediaParameter).sumOf { it.registerWidth() }
            for ((label, code) in listOf(
                "foreign alias" to "move-object/from16 v$source, v$post",
                "alias overwritten" to "const/16 v$source, 0x0",
                "wide alias overwritten" to "const-wide/16 v${source - 1}, 0x0",
                "mixed alias paths" to "if-eqz v$source, :kept\nconst/16 v$source, 0x0\n:kept\nnop",
            )) {
                clearMatches()
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                context.mutableClassDefBy(story.definingClass).methods.single { it.name == story.name && it.parameterTypes == story.parameterTypes }
                    .addInstructions(copy, code)
                val error = assertThrows(label, PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }.message.orEmpty()
                assertTrue("$label: $error", error.contains("copies something other than its continuation"))
            }
            val quick = quickSends(build, classes) ?: continue
            val quickBody = quick.instructions()
            val read = reads(quick).first()
            val cast = (0 until read).last { quickBody[it].opcode == Opcode.CHECK_CAST && quickBody[it].type() == postType }
            val self = (quickBody[cast - 1] as TwoRegisterInstruction).registerB
            val owner = quick.implementation!!.registerCount - 2
            // Some builds read the post straight off `this`; others copy it to a local first.
            val entryCopy = quickBody.indices.firstOrNull {
                quickBody[it].isObjectMoveTo(self) && (quickBody[it] as TwoRegisterInstruction).registerB == owner
            } ?: (cast - 1)
            val result = quick.implementation!!.registerCount - 1
            // The recall reads this, which the next test overwrites, so only the load is mutated here.
            for ((label, at, code) in listOf(
                Triple("foreign field receiver", entryCopy, "move-object/from16 v$self, v$result"),
                Triple("mixed field receiver paths", cast - 1, "if-eqz v$self, :kept\nconst/16 v$self, 0x0\n:kept\nnop"),
            )) {
                clearMatches()
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val mutable = context.mutableClassDefBy(quick.definingClass).methods.single { it.name == quick.name }
                if (label == "foreign field receiver") mutable.replaceInstruction(at, code) else mutable.addInstructions(at, code)
                val error = assertThrows(label, PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }.message.orEmpty()
                assertTrue("$label: $error", error.contains("without one cast of its own post field") ||
                    error.contains("writes over this"))
            }
        }
    }

    /**
     * Opening a post in an Instagram story reads the link with no post in hand, only a server record
     * it made for the post, and answers the link as it is. So the record's post ID, read the way the
     * request's own builder reads it, waits against the coroutine, and the link goes to the story hook.
     */
    @Test
    fun `each declared build keeps the post's ID where a coroutine has only the post's server record`() {
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val where = build.name
            val classes = parserClasses(build)
            val stock = postless(build, classes)
            val body = stock.instructions()
            val stockReads = linkReader(classes)(stock)
            val request = linkRequest(classes)
            val call = body.indices.single { body[it].method()?.toString() == request.builder.descriptor() }
            val record = body[call].argumentRegisters()[request.record]
            val self = stock.implementation!!.registerCount - 2
            assertTrue("$where: this sits above v15, so each call gets a copy", self > 15)

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            sanitizeSharingLinksPatch.execute(context)

            val patched = context.mutableClassDefBy(stock.definingClass).methods.single { it.name == stock.name }.instructions()
            assertEquals("$where: six before the request, three after each read",
                body.counted() + 6 + 3 * stockReads.size, patched.counted())
            val keep = patched.subList(call, call + 6)
            assertEquals("$where: the ID goes in just before the request",
                listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC),
                keep.map { it.opcode })
            val id = (keep[0] as TwoRegisterInstruction).registerA
            val copy = (keep[4] as TwoRegisterInstruction).registerA
            assertEquals("$where: off the record the request gets", record, (keep[0] as TwoRegisterInstruction).registerB)
            assertEquals(listOf(id, id), (keep[1] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
            assertEquals("$where: through the field the builder reads", request.held, keep[1].field().toString())
            assertEquals("$where: and the builder's own ID reader", request.id, keep[2].method().toString())
            assertEquals(listOf(id), keep[2].argumentRegisters())
            assertEquals(id, (keep[3] as OneRegisterInstruction).registerA)
            assertEquals("$where: against the coroutine", self, (keep[4] as TwoRegisterInstruction).registerB)
            assertEquals(REMEMBER_POST, keep[5].method().toString())
            assertEquals(listOf(copy, id), keep[5].argumentRegisters())
            val liveAtCall = RegisterLiveness.of(stock).liveInto(call)
            assertTrue("$where: nothing reads v$id or v$copy from the request on", id != copy && id !in liveAtCall && copy !in liveAtCall)
            assertEquals("$where: then the request as it was", body[call].method().toString(), patched[call + 6].method().toString())

            for ((n, read) in stockReads.withIndex()) {
                val at = read + 2 + (if (read > call) 6 else 0) + 3 * n
                val link = body.linkAt(read)
                val after = patched.subList(at, at + 4)
                assertEquals("$where: the link goes to the story hook and comes back to be answered",
                    listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), after.map { it.opcode })
                val held = (after[0] as TwoRegisterInstruction).registerA
                assertEquals("$where: with the coroutine", self, (after[0] as TwoRegisterInstruction).registerB)
                assertEquals(STORY_LINK, after[1].method().toString())
                assertEquals(listOf(link, held), after[1].argumentRegisters())
                assertEquals(listOf(link, link), listOf(after[2], after[3]).map { (it as OneRegisterInstruction).registerA })
                assertTrue("$where: nothing reads v$held after the read",
                    held != link && held !in RegisterLiveness.of(stock).liveInto(read + 2))
            }
        }
    }

    @Test
    fun `a story route whose request or post ID can't be told is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = parserClasses(build)
            val stock = postless(build, classes)
            val request = linkRequest(classes)
            val call = stock.instructions().indices.single { stock.instructions()[it].method()?.toString() == request.builder.descriptor() }
            val self = stock.implementation!!.registerCount - 2
            for ((label, expected) in listOf(
                "no request" to "the link request",
                "no ID" to "the post ID",
                "record overwritten" to "writes over parameter",
                "this overwritten" to "writes over this",
            )) {
                clearMatches()
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                fun mutable(method: Method) = context.mutableClassDefBy(method.definingClass).methods.single { it.descriptor() == method.descriptor() }
                when (label) {
                    "no request" -> mutable(stock).replaceInstruction(call, "nop")
                    "no ID" -> mutable(request.builder).replaceInstruction(request.read, "nop")
                    "record overwritten" -> mutable(request.builder).addInstructions(0,
                        "const/4 v${request.builder.implementation!!.registerCount - request.builder.parameterTypes.size + request.record}, 0x0")
                    else -> mutable(stock).addInstructions(0, "const/16 v$self, 0x0")
                }
                val refused = assertThrows("${build.name} $label", PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }
                assertTrue("${build.name} $label: ${refused.message}", refused.message!!.contains(expected))
            }
            // And a build whose story route reads its link some other way.
            clearMatches()
            val refused = assertThrows("${build.name} no route", PatchException::class.java) {
                sanitizeSharingLinksPatch.execute(PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != stock.definingClass }))
            }
            assertTrue("${build.name} no route: ${refused.message}", refused.message!!.contains("so an Instagram story would keep the short link"))
        }
    }

    /** The coroutine body that never holds a post and answers the link it reads: opening a post in an Instagram story. */
    private fun postless(build: File, classes: List<ClassDef>): Method {
        val reads = linkReader(classes)
        val postType = TreeModelFixtures.of(build).post
        val found = classes.flatMap { it.methods }.filter { method ->
            val body = method.instructions()
            method.name == "invokeSuspend" && reads(method).isNotEmpty() &&
                body.none { it.opcode == Opcode.CHECK_CAST && it.type() == postType } &&
                reads(method).all { read ->
                    body[read + 1].opcode == Opcode.MOVE_RESULT_OBJECT && body[read + 2].opcode == Opcode.RETURN_OBJECT &&
                        (body[read + 1] as OneRegisterInstruction).registerA == (body[read + 2] as OneRegisterInstruction).registerA
                }
        }
        return found.singleOrNull() ?: throw AssertionError("${build.name}: ${found.map { it.definingClass }}")
    }

    /** The builder of the link request, the argument it reads the post's ID off, and the instruction, field and helper it reads it with. */
    private class LinkRequestStock(val builder: Method, val record: Int, val read: Int, val held: String, val id: String)

    /** Read back from the value the builder puts in its address, apart from the patch, which reads forward from the arguments. */
    private fun linkRequest(classes: List<ClassDef>): LinkRequestStock {
        val builder = classes.flatMap { it.methods }.single { method -> method.instructions().any { it.string() == LINK_REQUEST } }
        val body = builder.instructions()
        val values = (0 until body.indexOfFirst { it.string() == LINK_REQUEST }).last { body[it].opcode == Opcode.FILLED_NEW_ARRAY }
        val put = body[values].argumentRegisters().single()
        val answer = (0 until values).last { body[it].opcode == Opcode.MOVE_RESULT_OBJECT && (body[it] as OneRegisterInstruction).registerA == put }
        val held = body[answer - 1].argumentRegisters().single()
        val read = (0 until answer).last { body[it].opcode == Opcode.IGET_OBJECT && (body[it] as TwoRegisterInstruction).registerA == held }
        val record = (body[read] as TwoRegisterInstruction).registerB - (builder.implementation!!.registerCount - builder.parameterTypes.size)
        return LinkRequestStock(builder, record, read, body[read].field().toString(), body[answer - 1].method().toString())
    }

    private fun Method.descriptor(): String = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun Instruction.argumentRegisters(): List<Int> = when (this) {
        is RegisterRangeInstruction -> List(registerCount) { startRegister + it }
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        else -> emptyList()
    }

    @Test
    fun `a coroutine whose key or post the hook can't trust is refused`() {
        val send = RESUMED.first()
        for (build in Fixtures.declaredBuilds()) {
            val classes = parserClasses(build)
            val reads = linkReader(classes)
            val sendStock = classes.single { it.type == send }.methods.single { reads(it).isNotEmpty() }
            val sendBody = sendStock.instructions()
            val postType = TreeModelFixtures.of(build).post
            val call = sendBody.indices.single { sendBody[it].isPlainFetchCall(postType) }
            val coroutine = (sendBody[call] as FiveRegisterInstruction).registerG
            val copy = sendBody.indexOfFirst { it.opcode == Opcode.MOVE_OBJECT && (it as TwoRegisterInstruction).registerA == coroutine }
            val quick = quickSends(build, classes)
            val cases = mutableListOf(
                Triple("key overwritten", send, "writes something other than its continuation"),
                Triple("key copied from the post", send, "copies something other than its continuation"),
            )
            if (quick != null) {
                cases += Triple("no cast", quick.definingClass, "without one cast of its own post field")
                cases += Triple("this overwritten", quick.definingClass, "writes over this")
            }
            for ((label, type, expected) in cases) {
                clearMatches()
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val mutable = context.mutableClassDefBy(type).methods.single { reads(it).isNotEmpty() }
                when (label) {
                    "key overwritten" -> mutable.addInstructions(reads(sendStock).first(), "const/4 v$coroutine, 0x0")
                    "key copied from the post" ->
                        mutable.replaceInstruction(copy, "move-object v$coroutine, v${(sendBody[call] as FiveRegisterInstruction).registerE}")
                    "no cast" -> {
                        val body = quick!!.instructions()
                        mutable.replaceInstruction((0 until reads(quick).first()).last { body[it].opcode == Opcode.CHECK_CAST && body[it].type() == postType }, "nop")
                    }
                    else -> mutable.addInstructions(0, "const/16 v${quick!!.implementation!!.registerCount - 2}, 0x0")
                }
                val error = assertThrows(label, PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }.message.orEmpty()
                assertTrue("$label: $error", error.contains(expected))
            }
            clearMatches()
            val error = assertThrows(PatchException::class.java) {
                sanitizeSharingLinksPatch.execute(PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type !in RESUMED }))
            }.message.orEmpty()
            assertTrue(error, error.contains("so Send would keep short links"))
            if (quick == null) continue
            // Without quick sends the rest still goes in.
            clearMatches()
            val context = PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != quick.definingClass })
            sanitizeSharingLinksPatch.execute(context)
            assertTrue(context.mutableClassDefBy(send).methods.any { m -> m.instructions().any { it.method()?.toString() == REMEMBER_POST } })
        }
    }

    /**
     * The fifteen instructions after [read] at [at] in [patched]: the post kept against [key] comes
     * back, cast to a post, then the fetch's hook runs with it, in registers [stock] doesn't read there.
     */
    private fun assertRecall(
        where: String,
        stock: Method,
        read: Int,
        patched: List<Instruction>,
        at: Int,
        key: Int,
        models: TreeModelFixtures.Models,
        hook: String = POST_LINK,
    ) {
        val high = stock.instructions().linkAt(read)
        val link = lowLink(where, patched, at, 15, high)
        val block = patched.subList(at, at + 15)
        // A key above v15, as this is in a coroutine body, is named by the range form.
        val recall = if (key > 15) Opcode.INVOKE_STATIC_RANGE else Opcode.INVOKE_STATIC
        assertEquals("$where: hook shape", listOf(recall, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST) + POST_READS,
            block.map { it.opcode })
        assertEquals("$where: the kept post comes back", REMEMBERED_POST, block[0].method().toString())
        val named = when (val call = block[0]) {
            is RegisterRangeInstruction -> List(call.registerCount) { call.startRegister + it }
            else -> (call as FiveRegisterInstruction).let { listOf(it.registerC).take(it.registerCount) }
        }
        assertEquals("$where: for the coroutine", listOf(key), named)
        val post = (block[1] as OneRegisterInstruction).registerA
        assertEquals("$where: cast to a post", listOf(post, models.post), listOf((block[2] as OneRegisterInstruction).registerA, block[2].type()))
        val (code, name) = assertPostReads(where, block, 3, post, link, models, hook)
        assertTrue("$where: three scratch registers apart from the link and the key",
            setOf(post, code, name, link, high, key).size == if (link == high) 5 else 6)
        val live = RegisterLiveness.of(stock).liveInto(read + 2)
        assertTrue("$where: nothing reads the scratch registers after the read",
            listOfNotNull(post, code, name, link.takeIf { it != high }).none { it in live })
        assertEquals("$where: a missing post skips to the call", at + 13, patched.target(at + 5))
        assertEquals("$where: no author skips to the call", at + 13, patched.target(at + 10))
        assertEquals("$where: then the method goes on as it did", stock.instructions()[read + 2].opcode,
            patched[at + 15 + if (link == high) 0 else 1].opcode)
    }

    /**
     * The twelve instructions from [from] in [block] that hand the extension the post in [post]:
     * both scratch registers cleared, the post's code and its author read field by field off the
     * post's data, the author's username off the author's data, a missing post or author skipping
     * to the call, and the call to [hook], whose answer replaces the link in [link]. The fields are the ones
     * the models hand out for "code", "user" and "username", read apart from the patch. Answers the
     * code's and the name's registers.
     */
    private fun assertPostReads(
        where: String,
        block: List<Instruction>,
        from: Int,
        post: Int,
        link: Int,
        models: TreeModelFixtures.Models,
        hook: String = POST_LINK,
    ): Pair<Int, Int> {
        val code = (block[from] as OneRegisterInstruction).registerA
        val name = (block[from + 1] as OneRegisterInstruction).registerA
        fun read(at: Int) = (block[from + at] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB, block[from + at].field().toString()) }
        val postData = models.data(models.post)
        assertEquals("$where: a missing post skips", post, (block[from + 2] as OneRegisterInstruction).registerA)
        assertEquals("$where: the post's data", listOf(code, post, postData), read(3))
        assertEquals("$where: its code", listOf(code, code, models.field(models.post, "code").toString()), read(4))
        assertEquals("$where: the post's data again", listOf(name, post, postData), read(5))
        assertEquals("$where: its author", listOf(name, name, models.field(models.post, "user").toString()), read(6))
        assertEquals("$where: the author is a user", models.user, models.field(models.post, "user").type)
        assertEquals("$where: a missing author skips", name, (block[from + 7] as OneRegisterInstruction).registerA)
        assertEquals("$where: the author's data", listOf(name, name, models.data(models.user)), read(8))
        assertEquals("$where: the username", listOf(name, name, models.field(models.user, "username").toString()), read(9))
        assertEquals("$where: the hook", hook, block[from + 10].method().toString())
        assertEquals(listOf(link, name, code), (block[from + 10] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE) })
        assertEquals("$where: the post's own link replaces the read one", link, (block[from + 11] as OneRegisterInstruction).registerA)
        return code to name
    }

    /**
     * The register a hook of [size] instructions at [at] in [patched] hands the extension the link
     * in: [link] itself, or for a link above v15 the low local it is copied into right before the
     * hook and back out of right after.
     */
    private fun lowLink(where: String, patched: List<Instruction>, at: Int, size: Int, link: Int): Int {
        if (link <= 15) return link
        val down = patched[at - 1] as TwoRegisterInstruction
        val up = patched[at + size] as TwoRegisterInstruction
        assertEquals("$where: v$link comes down", listOf(Opcode.MOVE_OBJECT_FROM16, link), listOf(patched[at - 1].opcode, down.registerB))
        assertTrue("$where: into a low local", down.registerA <= 15)
        assertEquals("$where: and goes back up", listOf(Opcode.MOVE_OBJECT_FROM16, link, down.registerA),
            listOf(patched[at + size].opcode, up.registerA, up.registerB))
        return down.registerA
    }

    /** The register the read at [read] keeps the link in. */
    private fun List<Instruction>.linkAt(read: Int) = (this[read + 1] as OneRegisterInstruction).registerA

    /** Copies of links above v15 the hooks after [reads] add: two each. */
    private fun List<Instruction>.lowLinkCopies(reads: List<Int>) = 2 * reads.count { linkAt(it) > 15 }

    /** Copies ahead of the hook after the [n]th of [reads]: two per earlier high link and one for its own. */
    private fun List<Instruction>.copiesBefore(reads: List<Int>, n: Int) =
        lowLinkCopies(reads.take(n)) + if (linkAt(reads[n]) > 15) 1 else 0

    /** The reads of the answer's link getter in a method, by the getter the share sheet's fetch reads. */
    private fun linkReader(classes: List<ClassDef>): (Method) -> List<Int> {
        val getter = fetchOf(classes).let { it.body[it.reads.first()].method()!! }
        return { method ->
            method.instructions().indices.filter { index ->
                method.instructions()[index].method()?.let { it.name == getter.name && it.definingClass == getter.definingClass } == true
            }
        }
    }

    /**
     * WhatsApp quick sends' coroutine body, the one that names its share source and reads the link.
     * 452 asks the build's shared-string pool for the name by a constant instead of loading it.
     */
    private fun quickSends(build: File, classes: List<ClassDef>): Method? {
        val reads = linkReader(classes)
        val candidates = classes.flatMap { it.methods }.filter { method -> method.name == "invokeSuspend" && reads(method).isNotEmpty() }
        val pools = candidates.flatMap { it.instructions() }.mapNotNull { it.method() }
            .filter { it.parameterTypes.map(Any::toString) == listOf("I") && it.returnType == "Ljava/lang/String;" }
            .map { it.definingClass }.toSet()
        val loaded = FixtureDex.classes(build, pools).values
        return candidates.singleOrNull { method ->
            val body = method.instructions()
            body.indices.any { at ->
                body[at].string() == "quick_sends" || body[at].opcode == Opcode.INVOKE_STATIC && at > 0 &&
                    body[at - 1] is NarrowLiteralInstruction && (body[at - 1] as OneRegisterInstruction).registerA ==
                    (body[at] as FiveRegisterInstruction).registerC &&
                    loaded.pooled(body[at].method()!!, (body[at - 1] as NarrowLiteralInstruction).narrowLiteral) == "quick_sends"
            }
        }
    }

    /** The string the shared-string pool [call] answers for [key]: the string its switch case for the key returns. */
    private fun Collection<ClassDef>.pooled(call: MethodReference, key: Int): String? {
        val pool = singleOrNull { it.type == call.definingClass }?.methods?.singleOrNull { method ->
            method.name == call.name && method.parameterTypes.map(Any::toString) == listOf("I") && method.returnType == call.returnType
        } ?: return null
        val body = pool.instructions()
        val addresses = body.runningFold(0) { address, instruction -> address + instruction.codeUnits }
        val switch = body.indices.singleOrNull { body[it].opcode == Opcode.PACKED_SWITCH || body[it].opcode == Opcode.SPARSE_SWITCH } ?: return null
        val payload = body[addresses.indexOf(addresses[switch] + (body[switch] as OffsetInstruction).codeOffset)] as SwitchPayload
        val case = payload.switchElements.singleOrNull { it.key == key } ?: return null
        return body.getOrNull(addresses.indexOf(addresses[switch] + case.offset))?.string()
    }

    private fun Instruction.isPlainFetchCall(post: String): Boolean = method()?.let {
        it.definingClass == PERMALINK_REPOSITORY && it.parameterTypes.size == 4 && it.parameterTypes[1].toString() == post
    } == true

    /** Instructions apart from nops: a stock body carries the nop that aligns a switch's data, a patched one adds it back when written. */
    private fun List<Instruction>.counted(): Int = count { it.opcode != Opcode.NOP }

    private fun Instruction.type(): String? = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

    @Test
    fun `a holder that writes over this before its read is refused`() {
        val copy = "Lcom/instagram/barcelona/share/usecase/CopyToClipboardUseCase\$copyLink\$result\$1;"
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val classes = parserClasses(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val fetch = fetchOf(classes)
            val getter = fetch.body[fetch.reads.first()].method()!!
            val method = context.mutableClassDefBy(copy).methods.single { m -> m.instructions().any { it.method()?.name == getter.name } }
            val self = method.implementation!!.registerCount - 1 - method.parameterTypes.size
            method.addInstructions(0, "const/4 v$self, 0x0")
            val error = assertThrows(PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }.message.orEmpty()
            assertTrue(error, error.contains("writes over this"))
        }
    }

    @Test
    fun `a holder with two post fields keeps the post it fetched instead, since either field could be the post`() {
        val copy = "Lcom/instagram/barcelona/share/usecase/CopyToClipboardUseCase\$copyLink\$result\$1;"
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val classes = parserClasses(build)
            val reads = linkReader(classes)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            context.mutableClassDefBy(copy).instanceFields.add(
                MutableField(ImmutableField(copy, "secondPost", TreeModelFixtures.of(build).post, AccessFlags.PUBLIC.value, null, null, null)),
            )
            val stock = classes.single { it.type == copy }.methods.single { reads(it).isNotEmpty() }
            sanitizeSharingLinksPatch.execute(context)
            val patched = context.mutableClassDefBy(copy).methods.single { it.name == stock.name && it.parameterTypes == stock.parameterTypes }.instructions()
            fun count(call: String) = patched.count { it.method()?.toString() == call }
            assertEquals("${build.name}: no post field read", 0,
                patched.counted() - stock.instructions().counted() - 1 - 15 * reads(stock).size)
            assertEquals("${build.name}: the fetched post kept once", 1, count(REMEMBER_POST))
            assertEquals("${build.name}: and recalled at each read", listOf(reads(stock).size, reads(stock).size),
                listOf(count(REMEMBERED_POST), count(POST_LINK)))
        }
    }

    @Test
    fun `a build where nothing holding a post reads the link is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val all = parserClasses(build)
            val getter = fetchOf(all).let { it.body[it.reads.first()].method()!! }
            val models = TreeModelFixtures.of(build)
            val classes = all.filter { holder ->
                holder.type == PERMALINK_REPOSITORY || holder.type in models.classes || holder.instanceFields.count { it.type == models.post } != 1 ||
                    holder.methods.none { m -> m.instructions().any { it.method()?.name == getter.name && it.method()?.definingClass == getter.definingClass } }
            }
            val error = assertThrows(PatchException::class.java) {
                sanitizeSharingLinksPatch.execute(PatchContexts.of(ExtensionDex.classes() + classes))
            }.message.orEmpty()
            assertTrue(error, error.contains("nothing that holds a post reads its link"))
        }
    }

    @Test
    fun `the post link hook skips other getters and refuses a fetch it can't follow`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = parserClasses(build)
            val fetch = fetchOf(classes)
            val first = fetch.reads.first()
            val response = (fetch.body[first] as FiveRegisterInstruction).registerC
            val getter = fetch.body[first].method()!!
            val owner = fetch.body[fetch.store] as TwoRegisterInstruction
            val cases = listOf(
                Triple("decoy", fetch.reads.last() + 2, "invoke-interface { v$response }, Lfixture/Decoy;->${getter.name}()Ljava/lang/String;\nmove-result-object v${fetch.link(first)}"),
                Triple("no read", -1, ""),
                Triple("other getter", fetch.reads.last() + 2, ""),
                Triple("overwritten post", fetch.store, "const/4 v${fetch.post}, 0x0"),
                Triple("branch", fetch.store, "if-eqz v${fetch.post}, :store\nnop\n:store\nnop"),
                Triple("two posts", fetch.store, "iput-object v${fetch.post}, v${owner.registerB}, ${fetch.body[fetch.store].field()}"),
            )
            for ((label, index, code) in cases) {
                clearMatches()
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val mutable = context.mutableClassDefBy(PERMALINK_REPOSITORY).methods.single { it.isPostLinkFetch(classes.postModel()) }
                if (label == "no read") {
                    for (read in fetch.reads) mutable.replaceInstruction(read, "invoke-interface { v$response }, Lfixture/Decoy;->${getter.name}()Ljava/lang/String;")
                } else if (label == "other getter") {
                    // A String getter on the answer itself that doesn't read the link isn't a link read.
                    val answer = classes.single { answer ->
                        getter.definingClass in answer.interfaces && answer.methods.any { m ->
                            m.name == getter.name && m.instructions().any { it.opcode == Opcode.IGET_OBJECT && it.field()?.type == "Ljava/lang/String;" }
                        }
                    }.type
                    context.mutableClassDefBy(answer).methods.add(ImmutableMethod(
                        answer, "decoyLink", emptyList(), "Ljava/lang/String;", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(2),
                    ).toMutable().apply { addInstructions(0, "const-string v0, \"decoy\"\nreturn-object v0") })
                    mutable.addInstructions(index, "invoke-interface { v$response }, ${getter.definingClass}->decoyLink()Ljava/lang/String;\n" +
                        "move-result-object v${fetch.link(first)}")
                } else {
                    mutable.addInstructions(index, code)
                }
                if (label == "decoy" || label == "other getter") {
                    sanitizeSharingLinksPatch.execute(context)
                    assertEquals("$label: only the answer's own getter", 2, mutable.instructions().count { it.method()?.toString() == POST_LINK })
                    continue
                }
                val error = assertThrows("$label: refused", PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }.message.orEmpty()
                val expected = when (label) {
                    "no read" -> "never reads"
                    "overwritten post" -> "writes v${fetch.post}"
                    "branch" -> "branches between"
                    else -> "expected exactly one match, found 2"
                }
                assertTrue("$label: $error", error.contains(expected))
            }
        }
    }

    @Test
    fun `an unrelated String store before the response field is not sanitized`() {
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val classes = parserClasses(build)
            val parser = classes.flatMap { it.methods }.single { it.isPermalinkParser() }
            val stock = parser.instructions()
            val typeName = stock.indexOfFirst { it.string() == "XDTPermalinkResponse" }
            val created = (typeName until stock.size).first { stock[it].opcode == Opcode.NEW_INSTANCE }
            val store = (created until stock.size).first { stock[it].opcode == Opcode.IPUT_OBJECT && stock[it].field()?.type == "Ljava/lang/String;" }
            val original = stock[store] as TwoRegisterInstruction
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val mutable = context.mutableClassDefBy(parser.definingClass).methods.single { it.name == parser.name }
            mutable.addInstructions(
                store,
                "iput-object v${original.registerA}, v${original.registerB}, Lfixture/Unrelated;->label:Ljava/lang/String;",
            )

            sanitizeSharingLinksPatch.execute(context)

            val after = mutable.instructions()
            val call = after.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == sanitize }
            assertEquals("the sanitizer immediately precedes the owned response field", stock[store].field(), after[call + 2].field())
        }
    }

    @Test
    fun `response selection tolerates decoys and aliases but rejects duplicate or overwritten receivers`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = parserClasses(build)
            val parser = classes.flatMap { it.methods }.single { it.isPermalinkParser() }
            val stock = parser.instructions()
            val typeName = stock.indexOfFirst { it.string() == "XDTPermalinkResponse" }
            val created = (typeName until stock.size).first { stock[it].opcode == Opcode.NEW_INSTANCE }
            val owner = ((stock[created] as ReferenceInstruction).reference as TypeReference).type
            val store = (created until stock.size).first { stock[it].opcode == Opcode.IPUT_OBJECT && stock[it].field()?.type == "Ljava/lang/String;" }
            val original = stock[store] as TwoRegisterInstruction
            val field = stock[store].field()!!
            val cases = listOf(
                Triple("unrelated allocation", created, "new-instance v2, Lfixture/Decoy;\ninvoke-direct { v2 }, Lfixture/Decoy;-><init>()V"),
                Triple("wrong receiver", store, "iput-object v${original.registerA}, v2, $field"),
                Triple("aliases", store, "move-object v2, v${original.registerB}\nconst/4 v${original.registerB}, 0x0\nmove-object v${original.registerB}, v2\ncheck-cast v${original.registerB}, $owner"),
                Triple("duplicate stores", store, "iput-object v${original.registerA}, v${original.registerB}, $field"),
                Triple("overwritten receiver", store, "const/4 v${original.registerB}, 0x0"),
            )
            for ((label, index, code) in cases) {
                clearMatches()
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val mutable = context.mutableClassDefBy(parser.definingClass).methods.single { it.name == parser.name }
                mutable.addInstructions(index, code)
                if (label == "duplicate stores" || label == "overwritten receiver") {
                    val error = assertThrows(PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }
                    assertTrue("$label: diagnostic identifies candidates", error.message.orEmpty().contains("candidates"))
                } else {
                    sanitizeSharingLinksPatch.execute(context)
                    val after = mutable.instructions()
                    val call = after.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == sanitize }
                    assertTrue("$label: sanitizer installed", call >= 0)
                    assertEquals("$label: owned field", field, after[call + 2].field())
                    assertEquals("$label: original receiver", original.registerB, (after[call + 2] as TwoRegisterInstruction).registerB)
                }
            }
        }
    }

    @Test
    fun `each declared build parses the permalink once, and the link is cleaned before it's kept`() {
        for (build in Fixtures.declaredBuilds()) {
            clearMatches()
            val where = build.name
            val classes = parserClasses(build)
            val parsers = classes.flatMap { it.methods }.filter { it.isPermalinkParser() }
            assertEquals("$where: permalink parsers", 1, parsers.size)
            val parser = parsers.single()

            // Read apart from the patch: the object created after the type name, and its String field.
            val stock = parser.instructions()
            val typeName = stock.indexOfFirst { it.string() == "XDTPermalinkResponse" }
            val created = (typeName until stock.size).first { stock[it].opcode == Opcode.NEW_INSTANCE }
            val response = ((stock[created] as ReferenceInstruction).reference as TypeReference).type
            val store = (created until stock.size).first {
                stock[it].opcode == Opcode.IPUT_OBJECT && (stock[it].field()?.type == "Ljava/lang/String;")
            }
            assertEquals("$where: the String goes into the response it created", response, stock[store].field()!!.definingClass)
            val link = (stock[store] as TwoRegisterInstruction).registerA

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            sanitizeSharingLinksPatch.execute(context)

            val patched = context.mutableClassDefBy(parser.definingClass).methods
                .single { it.name == parser.name && it.parameterTypes.map(CharSequence::toString) == parser.parameterTypes.map(CharSequence::toString) }
                .instructions()
            assertEquals("$where: two instructions added", stock.size + 2, patched.size)
            val call = patched[store]
            assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
            assertEquals(sanitize, (call as ReferenceInstruction).reference.toString())
            assertEquals("$where: the call reads the link", link, (call as RegisterRangeInstruction).startRegister)
            assertEquals(1, call.registerCount)
            assertEquals(Opcode.MOVE_RESULT_OBJECT, patched[store + 1].opcode)
            assertEquals("$where: the clean link replaces it", link, (patched[store + 1] as OneRegisterInstruction).registerA)
            assertEquals("$where: then the response keeps it", stock[store].field(), patched[store + 2].field())
            assertEquals("$where: one call in the parser", 1, patched.count { (it as? ReferenceInstruction)?.reference?.toString() == sanitize })

            val status = context.mutableClassDefBy(SETTINGS_STATUS).methods
                .single { it.name == "sanitizeSharingLinks" }.instructions()
            assertEquals("$where: SettingsStatus.sanitizeSharingLinks() answers true", Opcode.CONST_4, status[0].opcode)
            assertEquals(1, (status[0] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.RETURN, status[1].opcode)
        }
    }

    @Test
    fun constructorOwnershipAndWideTypeNameWrites() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = parserClasses(build)
            val parser = classes.flatMap { it.methods }.single { it.isPermalinkParser() }
            val stock = parser.instructions()
            val typeName = stock.indexOfFirst { it.string() == "XDTPermalinkResponse" }
            val created = (typeName until stock.size).first { stock[it].opcode == Opcode.NEW_INSTANCE }
            val constructor = (created + 1 until stock.size).first { stock[it].opcode == Opcode.INVOKE_DIRECT }
            val call = (stock[constructor] as ReferenceInstruction).reference as MethodReference
            val receiver = (stock[constructor] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC
            val store = (constructor + 1 until stock.size).first { stock[it].opcode == Opcode.IPUT_OBJECT }
            val owner = ((stock[created] as ReferenceInstruction).reference as TypeReference).type
            for (variant in listOf("wide before allocation", "wide before constructor", "unrelated constructor", "cast alias")) {
                clearMatches()
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val mutable = context.mutableClassDefBy(parser.definingClass).methods.single { it.name == parser.name }
                when (variant) {
                    "wide before allocation", "wide before constructor" -> {
                        mutable.replaceInstruction(typeName, "const-string v3, \"XDTPermalinkResponse\"")
                        mutable.replaceInstruction(constructor, "invoke-direct { v$receiver, v3 }, $call")
                        mutable.addInstructions(if (variant == "wide before allocation") created else constructor, "const-wide/16 v2, 0x0")
                    }
                    "unrelated constructor" -> mutable.replaceInstruction(constructor,
                        "invoke-direct { v$receiver, v${(stock[typeName] as OneRegisterInstruction).registerA} }, Lfixture/Unrelated;-><init>(Ljava/lang/String;)V")
                    else -> mutable.addInstructions(store, "check-cast v$receiver, Ljava/lang/Object;\ncheck-cast v$receiver, $owner")
                }
                if (variant == "cast alias") {
                    sanitizeSharingLinksPatch.execute(context)
                    assertEquals(1, mutable.instructions().count { (it as? ReferenceInstruction)?.reference?.toString() == sanitize })
                } else {
                    val error = assertThrows(PatchException::class.java) { sanitizeSharingLinksPatch.execute(context) }
                    assertTrue("$variant: identifies candidate refusal", error.message.orEmpty().contains("candidates"))
                }
            }
        }
    }

    private fun parserClasses(build: File): List<ClassDef> {
        val parsers = FixtureDex.classesWhere(build, { dex -> "XDTPermalinkResponse" in dex.stringSection }) {
            it.isPermalinkParser()
        }
        val allocated = parsers.flatMap { it.methods }.filter { it.isPermalinkParser() }.flatMap { it.instructions() }
            .filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }.toMutableSet()
        val hierarchy = mutableMapOf<String, String?>()
        FixtureDex.forEach(build) { dex -> dex.classes.forEach { hierarchy[it.type] = it.superclass } }
        // Only the build's own classes. With StringBuilder or java.lang.Object in the set, every toString()
        // call in the APK read as a link read, and the scan below held thousands of classes.
        allocated.retainAll(hierarchy.keys)
        for (type in allocated.toList()) {
            var parent = hierarchy[type]
            while (parent != null && parent in hierarchy && allocated.add(parent)) parent = hierarchy[parent]
        }
        // The share sheet's fetch, and the post's and user's models and data, whose fields the hook reads.
        val models = TreeModelFixtures.of(build)
        val loaded = parsers + FixtureDex.classes(build, allocated + PERMALINK_REPOSITORY - models.classes.keys).values +
            models.classes.values
        // Copy link and the other rows that read the answer's link themselves.
        val types = allocated + loaded.filter { it.type in allocated }.flatMap { it.interfaces }
        val getters = loaded.filter { it.type in allocated }.flatMap { it.methods }.filter { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Ljava/lang/String;" &&
                method.instructions().any { it.opcode == Opcode.IGET_OBJECT && it.field()?.type == "Ljava/lang/String;" }
        }.map { it.name }.toSet()
        val readers = FixtureDex.classesWhere(build, { true }) { method -> method.linkReads(types, getters).isNotEmpty() }
        // The builder of the link request, where the story route's post ID is read.
        val builder = FixtureDex.classesWhere(build, { dex -> LINK_REQUEST in dex.stringSection }) { method ->
            method.instructions().any { it.string() == LINK_REQUEST }
        }
        return (loaded + readers + builder).distinctBy { it.type }
    }

    private fun Method.linkReads(types: Set<String>, getters: Set<String>): List<Int> {
        val body = instructions()
        return body.indices.filter { index ->
            val call = body[index].method()
            (body[index].opcode == Opcode.INVOKE_INTERFACE || body[index].opcode == Opcode.INVOKE_VIRTUAL) && call != null &&
                call.definingClass in types && call.name in getters && call.parameterTypes.isEmpty() &&
                call.returnType == "Ljava/lang/String;" && body.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
        }
    }

    private fun clearMatches() {
        for (fingerprint in listOf(PermalinkResponseParserFingerprint, PostLinkFetchFingerprint)) fingerprint.clearMatch()
    }

    // Read independently from the patch's post store guard: this fetch has its own resume state,
    // while the plain network fetch returns the task directly, even when both name itas-android.
    private fun Method.isPostLinkFetch(post: String): Boolean = definingClass == PERMALINK_REPOSITORY &&
        returnType == "Ljava/lang/Object;" && parameterTypes.size == 4 && parameterTypes[1].toString() == post &&
        instructions().any { it.string() == "call to 'resume' before 'invoke' with coroutine" }

    /** The post's live tree model among [this], which [parserClasses] loads. */
    private fun List<ClassDef>.postModel(): String = single { it.isTreeModel(POST_TYPE_NAME) }.type

    /** The stock shape the hook reads, found apart from the patch. */
    private class Fetch(val method: Method, val body: List<Instruction>, val reads: List<Int>, val store: Int) {
        val post get() = (body[store] as TwoRegisterInstruction).registerA
        fun link(read: Int) = (body[read + 1] as OneRegisterInstruction).registerA
    }

    private fun fetchOf(classes: List<ClassDef>): Fetch {
        val parser = classes.flatMap { it.methods }.single { it.isPermalinkParser() }.instructions()
        val typeName = parser.indexOfFirst { it.string() == "XDTPermalinkResponse" }
        val created = (typeName until parser.size).first { parser[it].opcode == Opcode.NEW_INSTANCE }
        val response = ((parser[created] as ReferenceInstruction).reference as TypeReference).type
        val field = parser[(created until parser.size).first { parser[it].opcode == Opcode.IPUT_OBJECT && parser[it].field()?.type == "Ljava/lang/String;" }].field()
        val getter = classes.single { it.type == response }.methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Ljava/lang/String;" &&
                method.instructions().any { it.opcode == Opcode.IGET_OBJECT && it.field() == field }
        }
        val post = classes.postModel()
        val fetch = classes.flatMap { it.methods }.single { it.isPostLinkFetch(post) }
        val body = fetch.instructions()
        val reads = body.indices.filter {
            body[it].opcode == Opcode.INVOKE_INTERFACE && (body[it].method()?.name == getter.name) && body[it].method()?.returnType == "Ljava/lang/String;"
        }
        val store = body.indexOfLast { it.opcode == Opcode.IPUT_OBJECT && it.field()?.type == post }
        return Fetch(fetch, body, reads, store)
    }

    private fun Instruction.method(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

    private fun Instruction.isObjectMoveTo(register: Int) =
        opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
            (this as TwoRegisterInstruction).registerA == register

    private fun CharSequence.registerWidth() = if (toString() in setOf("J", "D")) 2 else 1

    /** Independent forward oracle: intersect object identity at joins, rather than the patch's backwards traversal. */
    private fun Method.keepsEntryObjectAt(use: Int, register: Int, parameter: Int): Boolean {
        val flow = ControlFlow.of(this)
        val before = arrayOfNulls<BitSet>(flow.instructions.size)
        before[0] = BitSet().apply { set(parameter) }
        val pending = ArrayDeque<Int>().apply { add(0) }
        fun merge(at: Int, incoming: BitSet) {
            val old = before[at]
            val joined = incoming.clone() as BitSet
            if (old != null) joined.and(old)
            if (old == null || old != joined) {
                before[at] = joined
                pending += at
            }
        }
        while (pending.isNotEmpty()) {
            val at = pending.removeFirst()
            val instruction = flow.instructions[at]
            val input = before[at]!!
            val output = input.clone() as BitSet
            if (instruction.opcode.setsRegister() && instruction.opcode != Opcode.CHECK_CAST) {
                val destination = (instruction as OneRegisterInstruction).registerA
                val copy = instruction.isObjectMoveTo(destination)
                output.set(destination, copy && input[(instruction as TwoRegisterInstruction).registerB])
                if (instruction.opcode.setsWideRegister()) output.clear(destination + 1)
            }
            flow.normal[at].forEach { merge(it, output) }
            flow.exceptional[at].forEach { merge(it, input) }
        }
        return before[use]?.get(register) == true
    }

    /** The index [index]'s branch lands on. */
    private fun List<Instruction>.target(index: Int): Int {
        var address = 0
        val at = IntArray(size) { i -> address.also { address += this[i].codeUnits } }
        return at.indexOfFirst { it == at[index] + (this[index] as OffsetInstruction).codeOffset }
    }

    private fun Method.isPermalinkParser(): Boolean {
        if (name != "unsafeParseFromJson" || returnType != "Ljava/lang/Object;") return false
        val strings = instructions().mapNotNull { it.string() }.toSet()
        return "permalink" in strings && "XDTPermalinkResponse" in strings
    }

    private fun Instruction.string(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

    private fun Instruction.field(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

    private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
}
