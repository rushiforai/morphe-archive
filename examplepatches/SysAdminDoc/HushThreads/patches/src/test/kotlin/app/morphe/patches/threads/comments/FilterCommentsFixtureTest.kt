/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.comments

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
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.threads.download.TreeModelFixtures
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Filter comments on each declared build: the opened post's parse hands the answer to the
 * extension first thing, and the answer's reply list right after reading it, into the register it
 * iterates. The reads the extension needs are written in from getters Threads can actually call
 * and fields of the post's data. A second reply list, a second caption field or a second caption
 * text getter, or a branch back to the parse's start, is refused before anything changes.
 */
class FilterCommentsFixtureTest {
    @Test
    fun `each declared build filters an opened post's reply list and fills the five reads`() {
        val filter = ExtensionDex.classDef(COMMENTS).methods.single { it.name == "filter" && it.parameterTypes.size == 1 }
        assertTrue(AccessFlags.STATIC.isSet(filter.accessFlags) && AccessFlags.PUBLIC.isSet(filter.accessFlags))
        assertEquals(LIST, filter.parameterTypes.joinToString(""))
        assertEquals(LIST, filter.returnType)
        val capture = ExtensionDex.classDef(COMMENTS).methods.single { it.name == "captureResponse" }
        assertTrue(AccessFlags.STATIC.isSet(capture.accessFlags) && AccessFlags.PUBLIC.isSet(capture.accessFlags))
        assertEquals(CAPTURE, "$COMMENTS->${capture.name}(${capture.parameterTypes.joinToString("")})${capture.returnType}")

        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val where = build.name
            val classes = classes(build)
            assertTrue("$where: kept types", classes.keys.containsAll(TYPES))

            // Read apart from the patch: the one parse of an opened post's answer, by what it logs as.
            val parses = classes.values.flatMap { it.methods }.filter { it.parsesReplies() }
            assertEquals("$where: parses of the answer", 1, parses.size)
            val stock = parses.single()
            val stockBody = stock.body()
            // Its calls for one of the answer's lists, and the one whose entries it reads as replies.
            val listCalls = stockBody.indices.filter { i ->
                stockBody[i].getReference<MethodReference>()?.let {
                    it.definingClass == REPLIES_RESPONSE && it.parameterTypes.isEmpty() && it.returnType == LIST
                } == true
            }
            assertTrue("$where: list calls on the answer", listCalls.isNotEmpty())
            val replyCalls = listCalls.filter { stockBody.castsEntriesTo(it + 1) == THREAD }
            assertEquals("$where: reply list calls", 1, replyCalls.size)
            val site = replyCalls.single()
            val kept = stockBody[site + 1]
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, kept.opcode)
            val list = (kept as OneRegisterInstruction).registerA
            // The register the answer arrives in: past the locals, after `this` when there is one
            // and the parameters before it, a long or a double taking two.
            val types = stock.parameterTypes.map { it.toString() }
            val self = if (AccessFlags.STATIC.isSet(stock.accessFlags)) 0 else 1
            val words = self + types.sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()
            fun parameter(type: String) = self +
                types.take(types.indexOf(type)).sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()
            val locals = stock.implementation!!.registerCount - words
            val arguments = listOf(REPLIES_RESPONSE, FUNCTION0).map { locals + parameter(it) }
            // Nothing in the stock parse comes back to its first instruction, so the answer is read
            // once, before anything writes over its register.
            assertTrue("$where: a branch lands on the parse's first instruction", stockBody.indices.none { i ->
                (stockBody[i] as? com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction)?.let {
                    stockBody.subList(0, i).sumOf { before -> before.codeUnits } + it.codeOffset == 0
                } == true
            })
            assertTrue("$where: a try block's handler is the parse's first instruction",
                stock.implementation!!.tryBlocks.none { block -> block.exceptionHandlers.any { it.handlerCodeAddress == 0 } })

            // The post's model and the object it keeps the post's fields on, since 458 drops its getters.
            val models = TreeModelFixtures.of(build)
            val post = models.post
            val holder = models.holder(post)
            val data = models.data(post)

            // The getters and fields, each the only one of its shape and each one the extension may reach.
            val threadList = classes.getValue(THREAD).methods.single { it.parameterTypes.isEmpty() && it.returnType == LIST }
            val itemMedia = classes.getValue(THREAD_ITEM).methods.single { it.parameterTypes.isEmpty() && it.returnType == post }
            val mediaText = classes.getValue(holder).fields.single {
                it.type == TEXT_WITH_ENTITIES && !AccessFlags.STATIC.isSet(it.accessFlags)
            }.let { "$holder->${it.name}:${it.type}" }
            val textBody = classes.getValue(TEXT_WITH_ENTITIES).methods.single { it.parameterTypes.isEmpty() && it.returnType == STRING }
            // The caption: the field the post's model hands out for the server's "caption", then the
            // getter its Pando models read from the field "text".
            val caption = models.field(post, CAPTION_FIELD)
            val captionType = caption.type
            assertTrue("$where: $captionType is an interface", AccessFlags.INTERFACE.isSet(classes.getValue(captionType).accessFlags))
            val captionModels = classes.values.filter { captionType in it.interfaces }
            assertTrue("$where: the caption's Pando models", captionModels.isNotEmpty())
            val captionText = classes.getValue(captionType).methods.single { method ->
                method.parameterTypes.isEmpty() && method.returnType == STRING && captionModels.any { model ->
                    model.methods.any { it.name == method.name && it.parameterTypes.isEmpty() && it.readsField("text") }
                }
            }
            // The link a reply shares as an attachment: the post's info, the preview on it, and the
            // preview's address, which keeps its name.
            val info = models.field(post, TEXT_POST_INFO_FIELD)
            val preview = classes.getValue(info.type).methods.single {
                it.parameterTypes.isEmpty() && it.returnType == LINK_PREVIEW
            }
            val previewUrl = classes.getValue(LINK_PREVIEW).methods.single {
                it.parameterTypes.isEmpty() && it.returnType == STRING && it.name == "getUrl"
            }
            assertTrue("$where: $LINK_PREVIEW is an interface", AccessFlags.INTERFACE.isSet(classes.getValue(LINK_PREVIEW).accessFlags))
            BY_HAND[where.substringAfterLast('-').substringBefore('.')]?.let { reads ->
                assertEquals(where, reads, listOf(mediaText, caption.toString(), captionText.name, info.toString(), preview.name))
            }
            for (method in listOf(threadList, itemMedia, textBody, captionText, preview, previewUrl)) {
                assertTrue("$where: ${method.signature()} is public", AccessFlags.PUBLIC.isSet(method.accessFlags))
            }
            for (field in listOf(mediaText, caption.toString(), info.toString())) {
                val name = field.substringAfter("->").substringBefore(':')
                assertTrue("$where: $field is public", classes.getValue(holder).fields.single { it.name == name }.accessFlags.let {
                    AccessFlags.PUBLIC.isSet(it) && !AccessFlags.STATIC.isSet(it)
                })
            }

            val context = context(build)
            assertEquals(where, 0, status(context))
            filterCommentsPatch.execute(context)

            val patched = context.mutable(stock).body()
            // Only the high parameters need copies. Check their sources, that they can't overwrite
            // another parameter or each other, and the order the actual invoke passes them in.
            val copies = arguments.filter { it > 15 }.mapIndexed { index, source ->
                val move = patched[index] as TwoRegisterInstruction
                assertEquals(where, Opcode.MOVE_OBJECT_FROM16, move.opcode)
                assertEquals(where, source, move.registerB)
                assertTrue(where, move.registerA < minOf(locals, 16))
                source to move.registerA
            }.toMap()
            assertEquals(where, copies.size, copies.values.distinct().size)
            val entry = patched[copies.size] as FiveRegisterInstruction
            assertEquals(where, Opcode.INVOKE_STATIC, entry.opcode)
            assertEquals(where, CAPTURE, entry.getReference<MethodReference>().toString())
            assertEquals(where, 2, entry.registerCount)
            assertEquals(where, arguments.map { copies[it] ?: it }, listOf(entry.registerC, entry.registerD))
            val version = where.substringAfterLast('-').substringBefore('.')
            BY_HAND_ANSWER[version]?.let { assertEquals(where, it, "p${parameter(REPLIES_RESPONSE)}") }
            if (version == "513008701") assertEquals(where, listOf(23, 24), arguments)
            val prefix = copies.size + 1
            assertEquals(where, stockBody.size + prefix + 2, patched.size)
            val filterSite = prefix + site + 2
            val hook = patched[filterSite] as RegisterRangeInstruction
            assertEquals(where, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals(where, FILTER, hook.getReference<MethodReference>().toString())
            assertEquals(where, 1, hook.registerCount)
            assertEquals(where, list, hook.startRegister)
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, patched[filterSite + 1].opcode)
            assertEquals(where, list, (patched[filterSite + 1] as OneRegisterInstruction).registerA)
            assertEquals(where, stockBody.take(site + 2).map { it.kind() }, patched.subList(prefix, filterSite).map { it.kind() })
            assertEquals(where, stockBody.drop(site + 2).map { it.kind() }, patched.drop(filterSite + 2).map { it.kind() })
            // What the parse iterates and casts is now the list the extension handed back.
            assertEquals(where, THREAD, patched.castsEntriesTo(filterSite + 1))

            assertEquals(where, listOf("$THREAD->${threadList.name}()$LIST"), context.stubCalls("threadItems"))
            assertEquals(where, listOf("$THREAD_ITEM->${itemMedia.name}()$post"), context.stubCalls("itemMedia"))
            assertEquals(
                where,
                listOf(data, mediaText, "$TEXT_WITH_ENTITIES->${textBody.name}()$STRING"),
                context.stubCalls("mediaText"),
            )
            assertEquals(
                where,
                listOf(data, caption.toString(), "$captionType->${captionText.name}()$STRING"),
                context.stubCalls("mediaCaption"),
            )
            assertEquals(
                where,
                listOf(
                    data,
                    info.toString(),
                    "${info.type}->${preview.name}()$LINK_PREVIEW",
                    "$LINK_PREVIEW->${previewUrl.name}()$STRING",
                ),
                context.stubCalls("mediaLink"),
            )
            // A reply's id, and the id of the thread the answer is about: the keys a saved video's
            // text file finds the loaded replies by. Each stub checks its argument's type first.
            val threadId = classes.getValue(THREAD).methods.single {
                it.name == "getId" && it.parameterTypes.isEmpty() && it.returnType == STRING
            }
            val answerThread = classes.getValue(REPLIES_RESPONSE).methods.single {
                it.parameterTypes.isEmpty() && it.returnType == THREAD
            }
            BY_HAND_THREAD[where.substringAfterLast('-').substringBefore('.')]?.let { name ->
                assertEquals(where, name, answerThread.name)
            }
            for (method in listOf(threadId, answerThread)) {
                assertTrue("$where: ${method.signature()} is public", AccessFlags.PUBLIC.isSet(method.accessFlags))
            }
            assertEquals(where, listOf("$THREAD->getId()$STRING"), context.stubCalls("threadId"))
            assertEquals(
                where,
                listOf("$REPLIES_RESPONSE->${answerThread.name}()$THREAD", "$THREAD->getId()$STRING"),
                context.stubCalls("repliesRootId"),
            )
            // The loader an answer came to is the object the function the parse gets was made on. Kotlin
            // keeps it on the class every function reference extends, the one marked NO_RECEIVER.
            val reference = classes.values.single { it.marksNoReceiver() }
            val receiver = reference.fields.single { it.name == "receiver" }
            assertTrue("$where: ${reference.type} is public", AccessFlags.PUBLIC.isSet(reference.accessFlags))
            assertTrue("$where: $receiver is public", AccessFlags.PUBLIC.isSet(receiver.accessFlags))
            BY_HAND_REFERENCE[version]?.let { assertEquals(where, it, reference.type) }
            assertEquals(where, listOf("${reference.type}->receiver:$OBJECT"), context.stubCalls("repliesLoader"))
            assertEquals(
                where,
                listOf(Opcode.INSTANCE_OF to reference.type, Opcode.CHECK_CAST to reference.type, Opcode.INSTANCE_OF to PERMALINK_SCREEN),
                context.mutableClassDefBy(COMMENTS).methods.single { it.name == "repliesLoader" }.body()
                    .mapNotNull { at -> at.getReference<TypeReference>()?.let { at.opcode to it.type } },
            )
            for ((stub, type) in listOf("threadId" to THREAD, "repliesRootId" to REPLIES_RESPONSE)) {
                val first = context.mutableClassDefBy(COMMENTS).methods.single { it.name == stub }.body().first()
                assertEquals("$where: $stub", Opcode.INSTANCE_OF, first.opcode)
                assertEquals("$where: $stub", type, first.getReference<TypeReference>()?.type)
            }
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a branch landing on the parse's first instruction is refused`() {
        // The answer is read where the parse starts. A loop back to that instruction would hand it
        // over again with whatever its register holds by then.
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val parse = context.mutable(stockParse(build))
            val returns = parse.body().indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
            parse.addInstructions(returns, "goto/32 :start", ExternalLabel("start", parse.getInstruction(0)))
            val error = assertThrows(build.name, PatchException::class.java) { filterCommentsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("lands on its first instruction"))
            assertUntouched(build.name, context, parse)
        }
    }

    @Test
    fun `a second reply list in the parse is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val parse = context.mutable(stockParse(build))
            parse.addInstructions(
                0,
                """
                    invoke-interface { v0 }, $REPLIES_RESPONSE->hushThreadsOther()$LIST
                    move-result-object v0
                    invoke-interface { v0 }, $LIST->iterator()Ljava/util/Iterator;
                    move-result-object v1
                    invoke-interface { v1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                    move-result-object v2
                    check-cast v2, $THREAD
                """,
            )
            val error = assertThrows(build.name, PatchException::class.java) { filterCommentsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("reply list") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertUntouched(build.name, context, parse)
        }
    }

    @Test
    fun `a second reply list read through range invokes is refused, not crashed on`() {
        // A list or iterator held above v15 is called through the /range form, which the search
        // has to read as well as the five-register one.
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val parse = context.mutable(stockParse(build))
            parse.addInstructions(
                0,
                """
                    invoke-interface/range { v0 .. v0 }, $REPLIES_RESPONSE->hushThreadsOther()$LIST
                    move-result-object v0
                    invoke-interface/range { v0 .. v0 }, $LIST->iterator()Ljava/util/Iterator;
                    move-result-object v1
                    invoke-interface/range { v1 .. v1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                    move-result-object v2
                    check-cast v2, $THREAD
                """,
            )
            val error = assertThrows(build.name, PatchException::class.java) { filterCommentsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertUntouched(build.name, context, parse)
        }
    }

    @Test
    fun `a branch landing where the hook goes is refused`() {
        // The hook goes in front of the instruction after the reply list's move-result-object. A
        // jump straight to that instruction would skip it, and that path would see every reply.
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val parse = context.mutable(stockParse(build))
            val body = parse.body()
            val site = body.indices.single { i ->
                body[i].getReference<MethodReference>()?.let {
                    it.definingClass == REPLIES_RESPONSE && it.parameterTypes.isEmpty() && it.returnType == LIST
                } == true && body.castsEntriesTo(i + 1) == THREAD
            }
            parse.addInstructions(0, "goto/32 :after", ExternalLabel("after", parse.getInstruction(site + 2)))
            val error = assertThrows(build.name, PatchException::class.java) { filterCommentsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("lands right after the reply list"))
            assertUntouched(build.name, context, parse)
        }
    }

    @Test
    fun `a second caption field or caption text getter is refused before any stub is written`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val models = TreeModelFixtures.of(build)
            // A second reader on the post's model hands out another field for "caption".
            val model = context.mutableClassDefBy(models.post)
            val reader = model.methods.first { TreeModelFixtures.cases(it, CAPTION_FIELD.hashCode()).isNotEmpty() && it.returnType == OBJECT }
            val copy = ImmutableMethod(
                reader.definingClass, "hushThreadsOther", reader.parameters, reader.returnType,
                reader.accessFlags, reader.annotations, reader.hiddenApiRestrictions, reader.implementation,
            ).toMutable()
            model.methods.add(copy)
            val at = TreeModelFixtures.cases(copy, CAPTION_FIELD.hashCode()).first() + 1
            val read = copy.getInstruction(at) as TwoRegisterInstruction
            // The post's text, a field of the same object the caption is kept on.
            val text = classes(build).getValue(models.holder(models.post)).fields.first {
                it.type == TEXT_WITH_ENTITIES && !AccessFlags.STATIC.isSet(it.accessFlags)
            }
            copy.replaceInstruction(at, "iget-object v${read.registerA}, v${read.registerB}, ${text.definingClass}->${text.name}:${text.type}")
            val error = assertThrows(build.name, PatchException::class.java) { filterCommentsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("answers $CAPTION_FIELD with, found ") &&
                error.message.orEmpty().contains(text.name))
            assertUntouched(build.name, context, context.mutable(stockParse(build)))
        }
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val models = TreeModelFixtures.of(build)
            val captionType = models.field(models.post, CAPTION_FIELD).type
            val names = classes(build).getValue(captionType).methods
                .filter { it.parameterTypes.isEmpty() && it.returnType == STRING }.map { it.name }.toSet()
            val type = classes(build).values.first { captionType in it.interfaces && it.methods.any { m -> m.name in names && m.readsField("text") } }.type
            val captionModel = context.mutableClassDefBy(type)
            // Another of the caption's String getters reads "text" too.
            val other = captionModel.methods.first { it.name in names && !it.readsField("text") && it.body().size == 4 }
            other.replaceInstruction(0, "const v${(other.getInstruction(0) as OneRegisterInstruction).registerA}, ${"text".hashCode()}")
            val error = assertThrows(build.name, PatchException::class.java) { filterCommentsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("\"text\" getter on") &&
                error.message.orEmpty().contains(other.name))
            assertUntouched(build.name, context, context.mutable(stockParse(build)))
        }
    }

    @Test
    fun `a second link preview getter on the post's info is refused before any stub is written`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val models = TreeModelFixtures.of(build)
            val info = models.field(models.post, TEXT_POST_INFO_FIELD)
            val holder = context.mutableClassDefBy(info.type)
            val preview = holder.methods.single {
                it.parameterTypes.isEmpty() && it.returnType == LINK_PREVIEW && !AccessFlags.STATIC.isSet(it.accessFlags)
            }
            holder.methods.add(
                ImmutableMethod(
                    preview.definingClass, "hushThreadsOther", preview.parameters, preview.returnType,
                    preview.accessFlags, preview.annotations, preview.hiddenApiRestrictions, preview.implementation,
                ).toMutable(),
            )
            val error = assertThrows(build.name, PatchException::class.java) { filterCommentsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("link preview getter") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertUntouched(build.name, context, context.mutable(stockParse(build)))
        }
    }

    @Test
    fun `a second class for function references is refused before any stub is written`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val reference = classes(build).values.single { it.marksNoReceiver() }
            val marker = reference.fields.single { it.name == "NO_RECEIVER" }
            context.mutableClassDefBy(THREAD_ITEM).fields.add(
                MutableField(ImmutableField(THREAD_ITEM, marker.name, marker.type, marker.accessFlags, null, null, null)),
            )
            val error = assertThrows(build.name, PatchException::class.java) { filterCommentsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("function reference") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertUntouched(build.name, context, context.mutable(stockParse(build)))
        }
    }

    /** Nothing changed: the switch's status is off, the parse calls no hook and every stub is still empty. */
    private fun assertUntouched(where: String, context: BytecodePatchContext, parse: Method) {
        assertEquals(where, 0, status(context))
        assertFalse(where, parse.body().any { it.getReference<MethodReference>()?.toString() in setOf(FILTER, CAPTURE) })
        for (stub in listOf("threadItems", "itemMedia", "mediaText", "mediaCaption", "mediaLink", "threadId", "repliesRootId", "repliesLoader")) {
            assertEquals("$where: $stub", emptyList<String>(), context.stubCalls(stub))
        }
    }

    /**
     * What the list the `move-result-object` at [result] holds is read as, found the long way: the
     * iterator made from that register within the next twenty instructions, and the first type its
     * next entry is cast to within twenty more.
     */
    private fun List<Instruction>.castsEntriesTo(result: Int): String? {
        val list = (getOrNull(result) as? OneRegisterInstruction)?.registerA ?: return null
        val iterator = (result + 1 until minOf(size, result + 20)).firstOrNull {
            this[it].calls("$LIST->iterator()Ljava/util/Iterator;") && this[it].receiver() == list
        } ?: return null
        val iteratorRegister = (getOrNull(iterator + 1) as? OneRegisterInstruction)?.registerA ?: return null
        val next = (iterator + 1 until minOf(size, iterator + 20)).firstOrNull {
            this[it].calls("Ljava/util/Iterator;->next()Ljava/lang/Object;") && this[it].receiver() == iteratorRegister
        } ?: return null
        val entry = (getOrNull(next + 1) as? OneRegisterInstruction)?.registerA ?: return null
        val cast = (next + 1 until minOf(size, next + 20)).firstOrNull {
            this[it].opcode == Opcode.CHECK_CAST && (this[it] as OneRegisterInstruction).registerA == entry
        } ?: return null
        return this[cast].getReference<TypeReference>()?.type
    }

    private fun Instruction.calls(signature: String) = getReference<MethodReference>()?.toString() == signature

    /** The register an invoke is made on, in its five-register or its range form. */
    private fun Instruction.receiver(): Int? = when (this) {
        is FiveRegisterInstruction -> registerC
        is RegisterRangeInstruction -> startRegister
        else -> null
    }

    /** The app methods the stub [name] calls and the fields it reads, in order: none while it's the extension's empty stub. */
    private fun BytecodePatchContext.stubCalls(name: String): List<String> {
        val stub = mutableClassDefBy(COMMENTS).methods.single { it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) }
        assertNotNull(stub.implementation)
        return stub.body().mapNotNull {
            it.getReference<MethodReference>()?.toString() ?: it.getReference<FieldReference>()?.toString()
        }
    }

    private fun stockParse(build: File): Method = classes(build).values.flatMap { it.methods }.single { it.parsesReplies() }

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    /**
     * The opcode, with a goto of any width read as one: the two inserted instructions can push a
     * branch past a plain goto's reach, and dexlib2 then writes it as goto/16 (454's parse does).
     */
    private fun Instruction.kind() = when (opcode) {
        Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
        else -> opcode
    }

    private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun BytecodePatchContext.mutable(method: Method) = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + classes(build).values)

    private fun classes(build: File): Map<String, ClassDef> = fixtures.getOrPut(build) { filterCommentsClasses(build, TYPES) }

    /** Whether this reads a String through Pando by the hash of [field]'s name. */
    private fun Method.readsField(field: String) = body().let { body ->
        body.any { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == field.hashCode() } &&
            body.any { it.getReference<MethodReference>()?.name == "getStringValueByHashCode" }
    }

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "filterComments" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        const val LIST = "Ljava/util/List;"
        const val STRING = "Ljava/lang/String;"
        const val OBJECT = "Ljava/lang/Object;"
        const val FILTER = "$COMMENTS->filter($LIST)$LIST"
        const val CAPTURE = "$COMMENTS->captureResponse($OBJECT$OBJECT)V"
        val TYPES = FILTER_COMMENTS_TYPES

        /** Read off 513008701's dex by hand: the parse, LX/1Hq;->A01, is static and takes the answer first. */
        val BY_HAND_ANSWER = mapOf("513008701" to "p0")

        /** Read off 513008701's dex by hand: the answer's one getter answering a thread. */
        val BY_HAND_THREAD = mapOf("513008701" to "B57")

        /** Read off each build's dex by hand: Kotlin's class for a function reference. */
        val BY_HAND_REFERENCE = mapOf("513008701" to "LX/351;", "513008705" to "LX/0284;", "513008725" to "LX/0307;", "513008726" to "LX/351;")

        /**
         * Read off 513008701's dex by hand: the post's text, its caption, the caption's text getter,
         * the post's info and the preview getter on it. The model's readers answer "caption" with
         * A2n and "text_post_app_info" with A2u, and of the caption's Pando models only 2Ua reads
         * "text", in ClU.
         */
        val BY_HAND = mapOf(
            "513008701" to listOf(
                "LX/AA0;->A2V:$TEXT_WITH_ENTITIES",
                "LX/AA0;->A2n:LX/A0F;",
                "ClU",
                "LX/AA0;->A2u:LX/A9n;",
                "BnS",
            ),
        )

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Map<String, ClassDef>>()
    }
}

/**
 * Whether [this] is the parse of an opened post's answer, read apart from the patch: static, taking
 * the answer and a function, answering an object, and logging as BarcelonaRepliesParser.
 */
internal fun Method.parsesReplies(): Boolean {
    if (!AccessFlags.STATIC.isSet(accessFlags) || !returnType.startsWith("L") || parameterTypes.size != 2) return false
    val types = parameterTypes.map { it.toString() }
    return REPLIES_RESPONSE in types && FUNCTION0 in types && implementation?.instructions?.any {
            it.getReference<StringReference>()?.string == "BarcelonaRepliesParser"
        } == true
}

/** Whether [this] is the class Kotlin's function references extend, by the static it marks one without an object with. */
internal fun ClassDef.marksNoReceiver(): Boolean = fields.any { it.name == "NO_RECEIVER" && AccessFlags.STATIC.isSet(it.accessFlags) }

/** The classes Filter comments reads that keep their names. */
internal val FILTER_COMMENTS_TYPES = setOf(PERMALINK_SCREEN, REPLIES_RESPONSE, THREAD, THREAD_ITEM, TEXT_WITH_ENTITIES)

/**
 * [types] from [build], with the tree models and their data, the link preview's kept interface,
 * the caption's interface and every class implementing it (its Pando models among them), the
 * post's info, which carries the preview, and two found by what they hold: the answer's parse and
 * Kotlin's class for a function reference.
 */
internal fun filterCommentsClasses(build: File, types: Set<String>): Map<String, ClassDef> {
    val models = TreeModelFixtures.of(build)
    val caption = models.field(models.post, CAPTION_FIELD).type
    val info = models.field(models.post, TEXT_POST_INFO_FIELD).type
    val found = mutableMapOf<String, ClassDef>()
    FixtureDex.forEach(build) { dex ->
        for (classDef in dex.classes) {
            if (caption in classDef.interfaces || classDef.marksNoReceiver() || classDef.methods.any { it.parsesReplies() }) {
                found[classDef.type] = ImmutableClassDef.of(classDef)
            }
        }
    }
    return FixtureDex.classes(build, types + setOf(LINK_PREVIEW, caption, info)) + models.classes + found
}
