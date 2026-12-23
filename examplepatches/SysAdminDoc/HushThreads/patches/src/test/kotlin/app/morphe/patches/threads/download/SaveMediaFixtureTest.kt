/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.download

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.threads.comments.CAPTION_FIELD
import app.morphe.patches.threads.comments.COMMENTS
import app.morphe.patches.threads.comments.TEXT_WITH_ENTITIES
import app.morphe.patches.threads.comments.filterCommentsClasses
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.extension.holdsNote
import app.morphe.patches.threads.misc.settings.FUNCTION0
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderPackedSwitchPayload
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Save in a post's menu, on each declared build: the menu asks the extension for the row just after
 * it draws Copy link, the extension's stubs draw the row with Copy link's own calls, read the menu's
 * post and activity and close the menu the way Copy link's click does, and the media bridges are
 * written.
 */
class SaveMediaFixtureTest {
    @Test
    fun `the extension's row and stubs have the shapes the patch writes against`() {
        val row = ExtensionDex.classDef(SAVE_MEDIA_ROW)
        val add = row.methods.single { it.name == "add" }
        assertTrue(AccessFlags.STATIC.isSet(add.accessFlags) && AccessFlags.PUBLIC.isSet(add.accessFlags))
        assertEquals(ADD_SAVE_ROW, add.signature())
        val stubs = mapOf(
            "showRow" to "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;I)V",
            "media" to "(Ljava/lang/Object;)Ljava/lang/Object;",
            "activity" to "(Ljava/lang/Object;)Landroid/app/Activity;",
            "dismiss" to "(Ljava/lang/Object;)V",
        )
        for ((name, shape) in stubs) {
            val stub = row.methods.single { it.name == name }
            assertTrue(name, AccessFlags.STATIC.isSet(stub.accessFlags))
            assertEquals(name, "$SAVE_MEDIA_ROW->$name$shape", stub.signature())
        }
        val click = ExtensionDex.classDef(SAVE_MEDIA_CLICK)
        assertTrue(click.interfaces.isEmpty())
        val invoke = click.methods.single { it.name == "invoke" }
        assertTrue(AccessFlags.PUBLIC.isSet(invoke.accessFlags) && !AccessFlags.STATIC.isSet(invoke.accessFlags))
        assertEquals("Ljava/lang/Object;", invoke.returnType)
        assertTrue(invoke.parameterTypes.isEmpty())
    }

    @Test
    fun `each declared build asks for the row just after Copy link and the stubs draw it with Copy link's calls`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val fixture = fixture(build)
            val expected = EXPECTED.entries.single {
                build.name.startsWith("threads-${it.key}.") || build.name.startsWith("threads-${it.key}-")
            }.value
            assertEquals("$where: the menu lambda", expected.menu, fixture.menu.definingClass)
            val stock = fixture.menu.body()
            val rowAt = copyLinkRow(fixture.copyLink, stock)

            val context = context(fixture)
            saveMediaPatch.execute(context)

            // Copy link's own path gets a copy of the row call, the hook and a goto to where the row
            // call went on; the original call stays for any other item that branches to it.
            val patched = context.menu(fixture).body()
            assertTrue("$where: no alignment before the row", stock.subList(0, rowAt).none { it.opcode == Opcode.NOP })
            assertEquals("$where: three instructions added", stock.code().size + 3, patched.code().size)
            assertEquals("$where: no new registers", fixture.menu.implementation!!.registerCount,
                context.menu(fixture).implementation!!.registerCount)
            assertEquals("$where: the copied row call", stock[rowAt].opcode, patched[rowAt].opcode)
            assertEquals("$where: the copied row call", stock[rowAt].method().toString(), patched[rowAt].method().toString())
            assertEquals("$where: the copied row call's registers", stock[rowAt].registers(), patched[rowAt].registers())
            val hook = patched[rowAt + 1] as RegisterRangeInstruction
            assertEquals("$where: the hook", Opcode.INVOKE_STATIC_RANGE, patched[rowAt + 1].opcode)
            assertEquals(ADD_SAVE_ROW, patched[rowAt + 1].method().toString())
            val p0 = fixture.menu.implementation!!.registerCount - 1 - fixture.menu.parameterTypes.size
            assertEquals("$where: the lambda and its composer", p0, hook.startRegister)
            assertEquals(2, hook.registerCount)
            assertEquals("$where: Copy link's row call is still there", stock[rowAt].method().toString(), patched[rowAt + 3].method().toString())
            assertEquals("$where: the rest is the stock menu", stock.code().map { it.opcode },
                patched.filterIndexed { index, _ -> index !in rowAt..rowAt + 2 }.code().map { it.opcode })
            fun moved(index: Int) = if (index < rowAt) index else index + 3
            val expectedBranches = branches(stock).map { (from, to) -> moved(from) to moved(to) } + ((rowAt + 2) to (rowAt + 4))
            assertEquals("$where: every branch lands where it did, and the copy goes on past the row call",
                expectedBranches.sortedBy { it.first }, branches(patched).sortedBy { it.first })
            assertEquals("$where: one call in the menu", 1, patched.count { it.method()?.toString() == ADD_SAVE_ROW })

            // The row's stub makes calls Copy link's case makes, ending on Copy link's row.
            val caseCalls = stock.subList(stock.indexOfFirst { it.isCopyLinkCheck(fixture.copyLink) }, rowAt + 1)
                .mapNotNull { it.method()?.toString() }.toSet()
            val stub = context.stub("showRow")
            val calls = stub.filter { it.opcode == Opcode.INVOKE_STATIC_RANGE }.map { it.method().toString() }
            assertEquals("$where: role, click, style, icon and row", 5, calls.size)
            assertEquals("$where: Copy link's row", stock[rowAt].method().toString(), calls.last())
            assertTrue("$where: $calls in $caseCalls", caseCalls.containsAll(calls))
            val click = stub.single { it.method()?.toString() == calls[1] }
            val clickAt = stub.indexOf(click)
            val clickParameters = click.method()!!.parameterTypes.map { it.toString() }
            assertEquals("$where: the stub passes every click argument", clickParameters.size, click.registers().size)
            assertEquals("$where: Copy link's enabled flag", 1, (stub[clickAt - 1] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals("$where: the enabled flag occupies the last click argument",
                click.registers().last(), (stub[clickAt - 1] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA)
            assertEquals("$where: a null click label only on the older API", clickParameters.size == 5,
                stub[clickAt - 2].opcode == Opcode.CONST_4)
            assertEquals(Opcode.RETURN_VOID, stub.last().opcode)

            assertEquals("$where: the post", expected.media, context.stub("media").single { it.opcode == Opcode.IGET_OBJECT }.getReference<FieldReference>().toString())
            val activity = context.stub("activity").single { it.opcode == Opcode.IGET_OBJECT }.getReference<FieldReference>()!!
            assertEquals("$where: the activity", "Landroid/app/Activity;", activity.type)
            assertEquals("$where: the activity's owner", expected.menu, activity.definingClass)
            val dismiss = context.stub("dismiss")
            assertEquals("$where: the controller", expected.controller, dismiss.single { it.opcode == Opcode.IGET_OBJECT }.getReference<FieldReference>().toString())
            assertEquals("$where: how Copy link closes the menu", expected.dismiss, dismiss.single { it.opcode == Opcode.INVOKE_VIRTUAL }.method().toString())

            assertEquals("$where: the click is a Function0", listOf(FUNCTION0), context.mutableClassDefBy(SAVE_MEDIA_CLICK).interfaces.toList())
            val status = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == "saveMedia" }.body()
            assertEquals("$where: the status answers true", 1, (status.first() as NarrowLiteralInstruction).narrowLiteral)
            val unwritten = context.mutableClassDefBy(INSTAGRAM_MEDIA).methods
                .filter { it.name in BRIDGES && it.body().first().opcode != Opcode.CHECK_CAST }.map { it.name }
            assertEquals("$where: every bridge is written", emptyList<String>(), unwritten)

            // The host reads these from LiveTreeJNI as optional values: like_count itself, not the
            // separate fb_like_count or a UI's fallback zero. Read off 513008701 by hand: the post's
            // reader switches answer each key's hash with these fields of its data.
            val models = TreeModelFixtures.of(build)
            for ((stub, key, descriptor) in listOf(
                Triple("storedLikeCount", "like_count", "Ljava/lang/Integer;"),
                Triple("likeCountsDisabled", "like_and_view_counts_disabled", "Ljava/lang/Boolean;"),
                Triple("shareCountDisabled", "share_count_disabled", "Ljava/lang/Boolean;"),
            )) {
                val field = models.field(fixture.post, key)
                val bridge = context.mutableClassDefBy(INSTAGRAM_MEDIA).methods.single { it.name == stub }
                assertEquals("$where: $key remains nullable", descriptor, bridge.returnType)
                assertEquals("$where: $key type", descriptor, field.type)
                assertEquals("$where: $key is read from the post's own data",
                    listOf(models.data(fixture.post), field.toString()), bridge.body().mapNotNull { it.getReference<FieldReference>()?.toString() })
                if ("513008701" in build.name) {
                    val stock = when (key) {
                        "like_count" -> "A5t"
                        "share_count_disabled" -> "A56"
                        else -> "A4x"
                    }
                    assertEquals("$where: stock $key", "LX/AA0;->$stock:$descriptor", field.toString())
                }
            }

            // A reply's GIF: the post's giphy_media_info, its images or their first party copy, the
            // fixed height rendition, then that rendition's url and webp. The same rendition also
            // has an MP4, which neither URL bridge may pick.
            val gif = context.mutableClassDefBy(INSTAGRAM_MEDIA).methods.associateBy { it.name }
            assertEquals("$where: GIPHY info comes from the reply itself",
                listOf(models.data(fixture.post), models.field(fixture.post, "giphy_media_info").toString()),
                gif.getValue("giphyInfo").body().mapNotNull { it.getReference<FieldReference>()?.toString() })
            val gifCalls = listOf("giphyImages", "proxiedGiphyImages", "giphyFixedHeight", "giphyUrl", "giphyWebp")
                .associateWith { gif.getValue(it).body().mapNotNull { instruction -> instruction.method() }.single() }
            for ((stub, owner) in mapOf("giphyImages" to GIPHY_INFO, "proxiedGiphyImages" to GIPHY_INFO,
                    "giphyFixedHeight" to GIPHY_IMAGES, "giphyUrl" to GIPHY_RENDITION, "giphyWebp" to GIPHY_RENDITION)) {
                assertEquals("$where: $stub reads its own model", owner, gifCalls.getValue(stub).definingClass)
            }
            assertTrue("$where: two different image lists", gifCalls.getValue("giphyImages").name != gifCalls.getValue("proxiedGiphyImages").name)
            assertTrue("$where: two different addresses", gifCalls.getValue("giphyUrl").name != gifCalls.getValue("giphyWebp").name)
            // Read off 513008701 by hand: the Pando getters asking for the hash of each key.
            if ("513008701" in build.name) {
                assertEquals("$where: GIPHY info, read by hand", listOf("LX/A6m;->A09:LX/AA0;", "LX/AA0;->A0c:$GIPHY_INFO"),
                    gif.getValue("giphyInfo").body().mapNotNull { it.getReference<FieldReference>()?.toString() })
                for ((stub, target) in mapOf(
                    "giphyImages" to "$GIPHY_INFO->BfJ()$GIPHY_IMAGES",
                    "proxiedGiphyImages" to "$GIPHY_INFO->BRT()$GIPHY_IMAGES",
                    "giphyFixedHeight" to "$GIPHY_IMAGES->BRl()$GIPHY_RENDITION",
                    "giphyUrl" to "$GIPHY_RENDITION->getUrl()$STRING",
                    "giphyWebp" to "$GIPHY_RENDITION->D1N()$STRING",
                )) assertEquals("$where: $stub", target, gifCalls.getValue(stub).signature())
            }

            // 457 dropped the post's getId(), so the id's bridge makes the two reads its hashCode() makes.
            val id = context.mutableClassDefBy(INSTAGRAM_MEDIA).methods.single { it.name == "mediaId" }.body().take(4)
            assertEquals("$where: the id's reads", listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT),
                id.map { it.opcode })
            val reads = id.filter { it.opcode == Opcode.IGET_OBJECT }.map { it.getReference<FieldReference>()!! }
            assertEquals("$where: read off the post", fixture.post, reads[0].definingClass)
            assertEquals("$where: then off what that holds", reads[0].type, reads[1].definingClass)
            assertEquals("$where: the id is a String", "Ljava/lang/String;", reads[1].type)
            if ("513008701" in build.name) {
                assertEquals("$where: read by hand", listOf("LX/A6m;->A09:LX/AA0;", "LX/AA0;->AAI:Ljava/lang/String;"), reads.map { it.toString() })
            }
        }
    }

    /**
     * A post with no media of its own saves the post it shows, and these read it. Read off 513008701
     * by hand: the getters the post info's serializer calls, and the post's info, the field the
     * post's model answers "text_post_app_info" with. On every build the three shared posts are
     * three different getters of one interface, answering a post.
     */
    @Test
    fun `each declared build reads a post's linked and shared posts through their own getters`() {
        val readByHand = mapOf(
            "linkedInlineMedia" to "Bnl", "shareInfo" to "CVC",
            "quotedAttachmentPost" to "CI5", "quotedPost" to "CI9", "repostedPost" to "CMV",
        )
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val fixture = fixture(build)
            val context = context(fixture)
            saveMediaPatch.execute(context)
            val bridge = context.mutableClassDefBy(INSTAGRAM_MEDIA).methods.associateBy { it.name }
            fun call(name: String) = bridge.getValue(name).body().mapNotNull { it.method() }.single()

            // Since 458 the post has no getters, so its info is two reads: the post's data, then the info on it.
            val infoReads = bridge.getValue("textPostInfo").body().mapNotNull { it.getReference<FieldReference>() }
            assertEquals("$where: the info's reads", 2, infoReads.size)
            assertEquals("$where: read off the post", fixture.post, infoReads[0].definingClass)
            assertEquals("$where: then off what that holds", infoReads[0].type, infoReads[1].definingClass)
            val info = infoReads[1].type
            val linked = call("linkedInlineMedia")
            val forward = call("storedForwardCount")
            val repost = call("storedRepostCount")
            val quote = call("storedQuoteCount")
            val counts = listOf(forward, repost, quote)
            assertEquals("$where: three distinct count getters", 3, counts.map { it.name }.toSet().size)
            for (count in counts) {
                assertEquals("$where: $count comes from the Threads post info", info, count.definingClass)
                assertEquals("$where: $count preserves null", "Ljava/lang/Integer;", count.returnType)
            }
            if ("513008701" in build.name) {
                // Read by hand off the info's Pando model: the getters asking for the hashes of
                // reshare_count (the paper plane), repost_count and quote_count.
                assertEquals("$where: stock paper plane", "LX/A9n;->CNU()Ljava/lang/Integer;", forward.signature())
                assertEquals("$where: stock reposts", "LX/A9n;->CMO()Ljava/lang/Integer;", repost.signature())
                assertEquals("$where: stock quotes", "LX/A9n;->CI2()Ljava/lang/Integer;", quote.signature())
            }
            val share = call("shareInfo")
            assertEquals("$where: the linked post comes from the post's info", info, linked.definingClass)
            assertEquals("$where: the share info comes from the post's info", info, share.definingClass)
            assertEquals("$where: the linked post is a post", fixture.post, linked.returnType)
            val shared = listOf("quotedAttachmentPost", "repostedPost", "quotedPost").map { call(it) }
            assertEquals("$where: three different getters", 3, shared.map { it.name }.toSet().size)
            for (post in shared) {
                assertEquals("$where: ${post.name} comes from the share info", share.returnType, post.definingClass)
                assertEquals("$where: ${post.name} is a post", fixture.post, post.returnType)
            }
            if ("513008701" in build.name) {
                assertEquals("$where: the info, read by hand", listOf("LX/A6m;->A09:LX/AA0;", "LX/AA0;->A2u:LX/A9n;"),
                    infoReads.map { it.toString() })
                for ((name, getter) in readByHand) assertEquals("$where: $name", getter, call(name).name)
            }
        }
    }

    /**
     * The text file's reads, found apart from the patch: the post's text is the one field of its data
     * holding a text with entities, read out through that text's one String getter, and its caption is
     * the field the post's model hands out for "caption", read out through the getter its Pando models
     * read "text" with. Save writes these itself, so Filter comments' own reads stay empty.
     */
    @Test
    fun `each declared build reads a post's text and caption for the text file without Filter comments`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val fixture = fixture(build)
            val classes = fixture.classes.associateBy { it.type }
            val models = TreeModelFixtures.of(build)
            val holder = models.holder(fixture.post)
            val data = models.data(fixture.post)
            val text = classes.getValue(holder).fields.single {
                it.type == TEXT_WITH_ENTITIES && !AccessFlags.STATIC.isSet(it.accessFlags)
            }.let { "$holder->${it.name}:${it.type}" }
            val textGetter = classes.getValue(TEXT_WITH_ENTITIES).methods.single { it.parameterTypes.isEmpty() && it.returnType == STRING }
            val caption = models.field(fixture.post, CAPTION_FIELD)
            val captionModels = classes.values.filter { caption.type in it.interfaces }
            assertTrue("$where: the caption's Pando models", captionModels.isNotEmpty())
            val captionGetter = classes.getValue(caption.type).methods.single { method ->
                method.parameterTypes.isEmpty() && method.returnType == STRING && captionModels.any { model ->
                    model.methods.any { it.name == method.name && it.parameterTypes.isEmpty() && it.readsPandoText() }
                }
            }

            val context = context(fixture)
            saveMediaPatch.execute(context)
            val bridge = context.mutableClassDefBy(INSTAGRAM_MEDIA).methods.associateBy { it.name }
            fun written(name: String): List<Pair<Opcode, String?>> {
                val body = bridge.getValue(name).body().take(4)
                val p0 = bridge.getValue(name).implementation!!.registerCount - 1
                assertEquals("$where: $name works in its argument's register alone", setOf(p0), body.flatMap { it.used() }.toSet())
                return body.map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() }
            }
            assertEquals("$where: the post's text", listOf(
                Opcode.CHECK_CAST to fixture.post, Opcode.IGET_OBJECT to data, Opcode.IGET_OBJECT to text, Opcode.RETURN_OBJECT to null,
            ), written("postText"))
            assertEquals("$where: what the text says", listOf(
                Opcode.CHECK_CAST to TEXT_WITH_ENTITIES, Opcode.INVOKE_INTERFACE to "$TEXT_WITH_ENTITIES->${textGetter.name}()$STRING",
                Opcode.MOVE_RESULT_OBJECT to null, Opcode.RETURN_OBJECT to null,
            ), written("textBody"))
            assertEquals("$where: the post's caption", listOf(
                Opcode.CHECK_CAST to fixture.post, Opcode.IGET_OBJECT to data, Opcode.IGET_OBJECT to caption.toString(), Opcode.RETURN_OBJECT to null,
            ), written("postCaption"))
            assertEquals("$where: what the caption says", listOf(
                Opcode.CHECK_CAST to caption.type, Opcode.INVOKE_INTERFACE to "${caption.type}->${captionGetter.name}()$STRING",
                Opcode.MOVE_RESULT_OBJECT to null, Opcode.RETURN_OBJECT to null,
            ), written("captionText"))
            for (stub in listOf("mediaText", "mediaCaption")) {
                val body = context.mutableClassDefBy(COMMENTS).methods.single { it.name == stub }.body()
                assertTrue("$where: Save wrote Filter comments' $stub", body.none { it is ReferenceInstruction })
            }
        }
    }

    /**
     * 460's arm64 builds read "url" in one static method that every model's getUrl() hands itself
     * to. The bridge follows that call, and only counts it when the shared method reads the field
     * asked for: with another field's hash in there the patch stops.
     */
    @Test
    fun `a GIF address read through a shared method is refused when that method reads another field`() {
        var shared = 0
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val getter = fixture.classes.single { it.type == PANDO_GIPHY_RENDITION }.methods.single { it.name == "getUrl" }
            val called = getter.body().singleOrNull { it.opcode == Opcode.INVOKE_STATIC }?.method() ?: continue
            shared++
            val context = context(fixture)
            val read = context.mutableClassDefBy(called.definingClass).methods.single { method ->
                method.name == called.name && method.parameterTypes.map { it.toString() } == called.parameterTypes.map { it.toString() }
            }
            val at = read.body().indexOfFirst { it.opcode == Opcode.CONST }
            val load = read.body()[at]
            assertEquals("${build.name}: the hash of url", "url".hashCode(), (load as NarrowLiteralInstruction).narrowLiteral)
            read.replaceInstruction(at, "const v${(load as OneRegisterInstruction).registerA}, ${"webp".hashCode()}")
            val refused = assertThrows(build.name, PatchException::class.java) { saveMediaPatch.execute(context) }.message.orEmpty()
            assertTrue("${build.name}: $refused", "$PANDO_GIPHY_RENDITION answering $STRING for url, found none" in refused)
        }
        assertTrue("460's arm64 builds share the read", shared > 0)
    }

    @Test
    fun `a build whose post writer is gone is refused before anything changes`() {
        val fixture = fixture(Fixtures.declaredBuilds().first())
        val writer = fixture.classes.single { classDef -> classDef.methods.any { it.writesLinkedPosts() } }
        val context = PatchContexts.of(ExtensionDex.classes() + fixture.classes.filter { it.type != writer.type })
        val refused = runCatching { saveMediaPatch.execute(context) }.exceptionOrNull()
        assertTrue("${refused?.message}", refused is PatchException && "writes" in refused.message!!)
        assertEquals("the status stays off", 0,
            (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == "saveMedia" }.body().first() as NarrowLiteralInstruction).narrowLiteral)
    }

    /**
     * Each way the menu could stop being what was read refuses the build: a second Copy link
     * check, a branch into its case, a branch, switch case or handler in its case straight to its
     * row call, a composer that isn't the lambda's parameter, a parameter the lambda overwrites, a
     * click that no longer closes the menu, a second post field, and a closing call the extension
     * couldn't reach.
     */
    @Test
    fun `a post menu that differs from the one read is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val stock = fixture.menu.body()
            val rowAt = copyLinkRow(fixture.copyLink, stock)
            val composer = (stock[rowAt] as? RegisterRangeInstruction)?.startRegister
                ?: (stock[rowAt] as FiveRegisterInstruction).registerC
            val site = context(fixture).run { saveRowSite() }
            val cases = listOf<Pair<String, (BytecodePatchContext) -> Unit>>(
                "checks for Copy link 2 times" to { context ->
                    context.menu(fixture).addInstructions(0, "instance-of v0, v0, ${fixture.copyLink}")
                },
                "branches into its Copy link case" to { context ->
                    val menu = context.menu(fixture)
                    menu.addInstructions(0, "if-eqz v0, :inside", ExternalLabel("inside", menu.getInstruction(rowAt - 1)))
                },
                // A label stays on the original call, so this branch would skip the Save row put in front of it.
                "straight to its row call" to { context ->
                    val menu = context.menu(fixture)
                    val check = stock.indexOfFirst { it.isCopyLinkCheck(fixture.copyLink) }
                    menu.addInstructions(check + 2, "if-eqz v0, :row", ExternalLabel("row", menu.getInstruction(rowAt)))
                },
                // A case of a switch aimed at the call leaves the same way: the label stays on the original.
                "straight to its row call" to { context ->
                    val implementation = context.menu(fixture).implementation!!
                    val check = stock.indexOfFirst { it.isCopyLinkCheck(fixture.copyLink) }
                    val row = implementation.newLabelForIndex(rowAt)
                    val payload = BuilderPackedSwitchPayload(0, listOf(row))
                    implementation.addInstruction(payload)
                    val table = payload.location.addNewLabel()
                    implementation.addInstruction(check + 2, BuilderInstruction31t(Opcode.PACKED_SWITCH, 0, table))
                },
                // So does an exception handler: a throw from inside the case lands on the original call.
                "straight to its row call" to { context ->
                    val implementation = context.menu(fixture).implementation!!
                    val check = stock.indexOfFirst { it.isCopyLinkCheck(fixture.copyLink) }
                    val thrower = (check + 2 until rowAt).first { stock[it].opcode.canThrow() }
                    implementation.addCatch(
                        implementation.newLabelForIndex(thrower), implementation.newLabelForIndex(thrower + 1),
                        implementation.newLabelForIndex(rowAt),
                    )
                },
                "isn't passed the menu's composer parameter" to { context ->
                    context.menu(fixture).addInstructions(rowAt, "move-object/from16 v$composer, p0")
                },
                "overwrites its own parameters" to { context ->
                    context.menu(fixture).addInstructions(rowAt + 1, "const/16 p1, 0x0")
                },
                "closes the menu with" to { context ->
                    val invoke = context.mutableClassDefBy(fixture.click).methods.single { it.name == "invoke" && it.parameterTypes.isEmpty() }
                    invoke.body().indices.filter { invoke.body()[it].method()?.toString() == site.dismiss.toString() }
                        .forEach { invoke.replaceInstruction(it, "nop") }
                },
                "modifier isn't built by a click call" to { context ->
                    val menu = context.menu(fixture)
                    val check = stock.indexOfFirst { it.isCopyLinkCheck(fixture.copyLink) }
                    val at = (check until rowAt).single { stock[it].method()?.toString() == site.clickModifier.toString() }
                    val call = stock[at]
                    val parameters = site.clickModifier.parameterTypes.map { it.toString() }.toMutableList()
                    parameters[0] = "Ljava/lang/Object;"
                    val registers = call.registers()
                    val invoke = if (call is RegisterRangeInstruction) {
                        "invoke-static/range { v${registers.first()} .. v${registers.last()} }"
                    } else {
                        "invoke-static { ${registers.joinToString { "v$it" }} }"
                    }
                    menu.replaceInstruction(at, "$invoke, Lfixture/UnsupportedClick;->create(${parameters.joinToString("")})${site.clickModifier.returnType}")
                },
                "merged lambda over one object" to { context ->
                    context.mutableClassDefBy(fixture.click).fields.add(MutableField(ImmutableField(
                        fixture.click, "secondCapture", "Ljava/lang/Object;", AccessFlags.PUBLIC.value, null, null, null,
                    )))
                },
                "the post menu's post" to { context ->
                    context.mutableClassDefBy(fixture.menu.definingClass).fields.add(MutableField(ImmutableField(
                        fixture.menu.definingClass, "copyOfPost", fixture.post, AccessFlags.PUBLIC.value, null, null, null,
                    )))
                },
                "isn't public" to { context ->
                    context.mutableClassDefBy(site.dismiss.definingClass).methods
                        .single { it.name == site.dismiss.name && it.parameterTypes.isEmpty() && it.returnType == "V" }
                        .accessFlags = AccessFlags.PRIVATE.value
                },
            )
            for ((expected, mutate) in cases) {
                val context = context(fixture)
                mutate(context)
                val error = assertThrows("${build.name}: $expected", PatchException::class.java) { saveRowSite() }
                    .message.orEmpty()
                assertTrue("${build.name}: $error", error.contains(expected))
            }
        }
    }

    /** Read apart from the patch: the first row call after the menu's Copy link check. */
    private fun copyLinkRow(copyLink: String, body: List<Instruction>): Int {
        val check = body.indexOfFirst { it.isCopyLinkCheck(copyLink) }
        return (check until body.size).first { at ->
            body[at].opcode.let { it == Opcode.INVOKE_STATIC || it == Opcode.INVOKE_STATIC_RANGE } &&
                body[at].method()?.let { it.returnType == "V" && it.parameterTypes.size == 5 && it.parameterTypes[4].toString() == "Ljava/lang/String;" } == true
        }
    }

    private fun Instruction.isCopyLinkCheck(copyLink: String) =
        opcode == Opcode.INSTANCE_OF && getReference<TypeReference>()?.type == copyLink

    private fun Instruction.makesOwnType() =
        opcode == Opcode.INVOKE_STATIC && method()?.let { it.definingClass == it.returnType } == true

    private data class Expected(val menu: String, val media: String, val controller: String, val dismiss: String)

    private data class Fixture(val classes: Collection<ClassDef>, val menu: Method, val copyLink: String, val click: String, val post: String)

    private fun fixture(build: File): Fixture = fixtures.getOrPut(build) {
        val found = FixtureDex.classesWhere(build, { true }) { method ->
            method.holdsNote(MENU_NOTE) || method.writesLinkedPosts() ||
                method.name == "toString" && method.body().any { it.getReference<StringReference>()?.string == COPY_LINK }
        }
        val copyLink = found.single { classDef ->
            classDef.methods.any { m -> m.name == "toString" && m.body().any { it.getReference<StringReference>()?.string == COPY_LINK } }
        }.type
        val menu = found.flatMap { it.methods }.single { method ->
            method.holdsNote(MENU_NOTE) && method.body().any { it.opcode == Opcode.INSTANCE_OF && it.getReference<TypeReference>()?.type == copyLink }
        }
        val writer = found.flatMap { it.methods }.single { it.writesLinkedPosts() }
        val linkedPosts = (writer.linkedPostFields().map { it.definingClass } + writer.linkedPostGetters().map { it.definingClass }).toSet()
        val models = TreeModelFixtures.of(build)
        val read = FixtureDex.classes(build, menu.body().flatMap { it.types() }.toSet() + FUNCTION0 + MODEL + linkedPosts - models.classes.keys) +
            models.classes
        val mediaHash = read.getValue(models.post).methods.single { it.name == "hashCode" && it.parameterTypes.isEmpty() }.body().flatMap { it.types() }
        // Copy link's click is the first object its case makes, there or through the click's own
        // static factory, as some 455 builds do.
        val check = menu.body().indexOfFirst { it.isCopyLinkCheck(copyLink) }
        val click = menu.body().drop(check).first { it.opcode == Opcode.NEW_INSTANCE || it.makesOwnType() }
            .let { it.getReference<TypeReference>()?.type ?: it.method()!!.returnType }
        val clickTypes = read.getValue(click).methods.flatMap { m -> m.body().flatMap { it.types() } }.toSet() - read.keys
        val interfaces = linkedPosts.flatMap { read.getValue(it).interfaces }.toSet() - read.keys
        // A model's getter may read its field through a static method it shares with other models' getters.
        val sharedReads = MODEL.flatMap { read.getValue(it).methods }.flatMap { it.body() }
            .filter { it.opcode == Opcode.INVOKE_STATIC }.mapNotNull { it.method() }
            .filter { called -> called.parameterTypes.map { it.toString() } == listOf("Lcom/facebook/pando/TreeJNI;") }
            .map { it.definingClass }.toSet()
        val more = FixtureDex.classes(build, clickTypes + interfaces + mediaHash + sharedReads - read.keys)
        // The post's text and caption, with the caption's Pando models, for the text file's reads.
        val text = filterCommentsClasses(build, setOf(TEXT_WITH_ENTITIES))
        Fixture((found + read.values + more.values + text.values).distinctBy { it.type }, menu, copyLink, click, models.post)
    }

    private fun Instruction.types(): List<String> = when (val reference = (this as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference) {
        is MethodReference -> listOf(reference.definingClass)
        is FieldReference -> listOf(reference.definingClass, reference.type)
        is TypeReference -> listOf(reference.type)
        else -> emptyList()
    }

    private fun context(fixture: Fixture) = PatchContexts.of(ExtensionDex.classes() + fixture.classes)

    private fun BytecodePatchContext.menu(fixture: Fixture) =
        mutableClassDefBy(fixture.menu.definingClass).methods.single {
            it.name == fixture.menu.name &&
                it.parameterTypes.map { p -> p.toString() } == fixture.menu.parameterTypes.map { p -> p.toString() }
        }

    private fun BytecodePatchContext.stub(name: String) =
        mutableClassDefBy(SAVE_MEDIA_ROW).methods.single { it.name == name }.body()

    private fun Instruction.method(): MethodReference? = getReference<MethodReference>()

    private fun Instruction.registers(): List<Int> = when (this) {
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        else -> emptyList()
    }

    /** Each if and goto as (from, to), counted without the nops that align payloads. */
    private fun branches(body: List<Instruction>): List<Pair<Int, Int>> {
        var address = 0
        val at = IntArray(body.size) { i -> address.also { address += body[i].codeUnits } }
        val code = body.indices.filter { body[it].opcode != Opcode.NOP }.withIndex().associate { (counted, index) -> index to counted }
        return body.indices.filter {
            body[it] is OffsetInstruction && body[it].opcode !in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)
        }.map { from ->
            code.getValue(from) to code.getValue(at.indexOfFirst { it == at[from] + (body[from] as OffsetInstruction).codeOffset })
        }
    }

    private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    /** Every register an instruction names, in its two-, one-, five-register or range form. */
    private fun Instruction.used(): List<Int> = when (this) {
        is TwoRegisterInstruction -> listOf(registerA, registerB)
        is OneRegisterInstruction -> listOf(registerA)
        else -> registers()
    }

    /** Whether this reads Pando's String "text" by the hash of that name, and nothing else. */
    private fun Method.readsPandoText() = body().let { body ->
        body.size == 4 && body[0].opcode == Opcode.CONST && (body[0] as NarrowLiteralInstruction).narrowLiteral == "text".hashCode() &&
            body[1].method()?.name == "getStringValueByHashCode"
    }

    private fun MethodReference.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun List<Instruction>.code() = filter { it.opcode != Opcode.NOP }

    private companion object {
        val fixtures = PerBuild<Fixture>()

        /** The kept classes the bridges read; the post's and user's models come from [TreeModelFixtures]. */
        val MODEL = setOf(
            VIDEO_VERSION, PANDO_VIDEO_VERSION, IMAGE_INFO, PANDO_IMAGE_INFO, IMAGE_URL,
            GIPHY_INFO, PANDO_GIPHY_INFO, GIPHY_IMAGES, PANDO_GIPHY_IMAGES, GIPHY_RENDITION, PANDO_GIPHY_RENDITION,
        )

        val BRIDGES = setOf(
            "videoVersions", "dashManifest", "mediaId", "owner", "takenAt", "carouselMedia", "username",
            "versionUrl", "versionWidth", "versionHeight",
            "imageVersions", "imageCandidates", "candidateUrl", "candidateWidth", "candidateHeight",
            "textPostInfo", "linkedInlineMedia", "shareInfo", "quotedAttachmentPost", "repostedPost", "quotedPost",
            "postText", "textBody", "postCaption", "captionText", "storedLikeCount", "likeCountsDisabled",
            "storedForwardCount", "storedRepostCount", "storedQuoteCount", "shareCountDisabled",
            "giphyInfo", "giphyImages", "proxiedGiphyImages", "giphyFixedHeight", "giphyUrl", "giphyWebp",
        )

        const val STRING = "Ljava/lang/String;"

        /** Read off each build by hand: the menu lambda, its post and controller, and how Copy link's click closes the menu. */
        val EXPECTED = mapOf(
            "460.0.0.49.74-513008701" to Expected("LX/Ynn;", "LX/Ynn;->A0C:LX/A6m;", "LX/Ynn;->A09:LX/CPc;", "LX/CPc;->A24()V"),
            "460.0.0.49.74-513008705" to Expected("LX/0Xll;", "LX/0Xll;->A0C:LX/0A3l;", "LX/0Xll;->A09:LX/0CIX;", "LX/0CIX;->A24()V"),
            "460.0.0.49.74-513008725" to Expected("LX/0Rzj;", "LX/0Rzj;->A0C:LX/002C;", "LX/0Rzj;->A09:LX/0CWj;", "LX/0CWj;->A22()V"),
            "460.0.0.49.74-513008726" to Expected("LX/Ynn;", "LX/Ynn;->A0C:LX/A6m;", "LX/Ynn;->A09:LX/CPc;", "LX/CPc;->A24()V"),
        )
    }
}
