/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.ads

import app.morphe.ExtensionDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.threads.comments.CAPTION_FIELD
import app.morphe.patches.threads.comments.COMMENTS
import app.morphe.patches.threads.comments.FILTER_COMMENTS_TYPES
import app.morphe.patches.threads.comments.LINK_PREVIEW
import app.morphe.patches.threads.comments.RepliesParseFingerprint
import app.morphe.patches.threads.comments.TEXT_POST_INFO_FIELD
import app.morphe.patches.threads.comments.TEXT_WITH_ENTITIES
import app.morphe.patches.threads.comments.filterCommentsClasses
import app.morphe.patches.threads.comments.filterCommentsPatch
import app.morphe.patches.threads.download.TreeModelFixtures
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Filter feed posts on each declared build: the extension's reads of what a feed post says are the
 * fields and getters Threads keeps them in, read here apart from the patch, and they're the reads
 * Filter comments writes, so selecting both leaves one set. A refusal names Filter feed posts and
 * leaves the extension as it was.
 */
class FilterFeedPostsFixtureTest {
    @Test
    fun `each declared build fills a feed post's text, caption and link reads`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = context(build)
            assertEquals(where, 0, context.status(FEED_POSTS))
            filterFeedPostsPatch.execute(context)

            assertEquals(where, reads(build), STUBS.map { context.stubCalls(it) })
            assertEquals(where, 1, context.status(FEED_POSTS))
            // Filter comments' own reads of a reply and of its thread, and its switch, are left to it.
            for (stub in listOf("threadItems", "itemMedia", "threadId", "repliesRootId")) {
                assertEquals("$where: $stub", emptyList<String>(), context.stubCalls(stub))
            }
            assertEquals(where, 0, context.status(COMMENT_FILTER))
        }
    }

    @Test
    fun `the read of a repost's own post comes with the patch`() {
        assertTrue(filterFeedPostsPatch.dependencies.any { it === repostedPostPatch })
    }

    @Test
    fun `selected with Filter comments, the reads are written the same and both switches turn on`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val where = build.name
            val context = context(build)
            filterCommentsPatch.execute(context)
            val written = STUBS.map { context.stubBody(it) }
            filterFeedPostsPatch.execute(context)

            assertEquals(where, written, STUBS.map { context.stubBody(it) })
            assertEquals(where, reads(build), STUBS.map { context.stubCalls(it) })
            assertEquals(where, 1, context.status(COMMENT_FILTER))
            assertEquals(where, 1, context.status(FEED_POSTS))
        }
    }

    @Test
    fun `a second link preview getter is refused as Filter feed posts before anything is written`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val models = TreeModelFixtures.of(build)
            val info = context.mutableClassDefBy(models.field(models.post, TEXT_POST_INFO_FIELD).type)
            val preview = info.methods.single {
                it.parameterTypes.isEmpty() && it.returnType == LINK_PREVIEW && !AccessFlags.STATIC.isSet(it.accessFlags)
            }
            info.methods.add(
                ImmutableMethod(
                    preview.definingClass, "hushThreadsOther", preview.parameters, preview.returnType,
                    preview.accessFlags, preview.annotations, preview.hiddenApiRestrictions, preview.implementation,
                ).toMutable(),
            )

            val error = assertThrows(build.name, PatchException::class.java) { filterFeedPostsPatch.execute(context) }
            val message = error.message.orEmpty()
            assertTrue(message, message.startsWith("Filter feed posts: ") && message.contains("link preview getter") &&
                message.contains("expected exactly one match, found 2"))
            assertEquals(build.name, 0, context.status(FEED_POSTS))
            for (stub in STUBS) assertEquals("${build.name}: $stub", emptyList<String>(), context.stubCalls(stub))
        }
    }

    /**
     * The three reads, found the long way on [build]: the post's one text field and the text's one
     * String getter, the caption field the post's model answers "caption" with and the getter its
     * Pando models read "text" through, and the info answering "text_post_app_info", its one link
     * preview getter and the preview's getUrl. Each is read off the post's data first.
     */
    private fun reads(build: File): List<List<String>> {
        val classes = classes(build)
        val models = TreeModelFixtures.of(build)
        val post = models.post
        val holder = models.holder(post)
        val data = models.data(post)
        val text = classes.getValue(holder).fields.single {
            it.type == TEXT_WITH_ENTITIES && !AccessFlags.STATIC.isSet(it.accessFlags)
        }.let { "$holder->${it.name}:${it.type}" }
        val body = classes.getValue(TEXT_WITH_ENTITIES).methods.single { it.parameterTypes.isEmpty() && it.returnType == STRING }
        val caption = models.field(post, CAPTION_FIELD)
        val captionModels = classes.values.filter { caption.type in it.interfaces }
        val captionText = classes.getValue(caption.type).methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == STRING && captionModels.any { model ->
                model.methods.any { it.name == method.name && it.parameterTypes.isEmpty() && it.readsField("text") }
            }
        }
        val info = models.field(post, TEXT_POST_INFO_FIELD)
        val preview = classes.getValue(info.type).methods.single { it.parameterTypes.isEmpty() && it.returnType == LINK_PREVIEW }
        val url = classes.getValue(LINK_PREVIEW).methods.single {
            it.parameterTypes.isEmpty() && it.returnType == STRING && it.name == "getUrl"
        }
        return listOf(
            listOf(data, text, "$TEXT_WITH_ENTITIES->${body.name}()$STRING"),
            listOf(data, caption.toString(), "${caption.type}->${captionText.name}()$STRING"),
            listOf(data, info.toString(), "${info.type}->${preview.name}()$LINK_PREVIEW", "$LINK_PREVIEW->${url.name}()$STRING"),
        )
    }

    /** The app methods the stub [name] calls and the fields it reads, in order: none while it's the extension's empty stub. */
    private fun BytecodePatchContext.stubCalls(name: String): List<String> = stub(name).body().mapNotNull {
        it.getReference<MethodReference>()?.toString() ?: it.getReference<FieldReference>()?.toString()
    }

    /** The stub [name] whole, each instruction as its opcode and what it refers to. */
    private fun BytecodePatchContext.stubBody(name: String): List<String> = stub(name).body().map {
        "${it.opcode} ${it.getReference<MethodReference>() ?: it.getReference<FieldReference>() ?: ""}"
    }

    private fun BytecodePatchContext.stub(name: String): Method =
        mutableClassDefBy(COMMENTS).methods.single { it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) }
            .also { assertNotNull(it.implementation) }

    private fun BytecodePatchContext.status(name: String) = (mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == name }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    /** Whether this reads a String through Pando by the hash of [field]'s name. */
    private fun Method.readsField(field: String) = body().let { body ->
        body.any { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == field.hashCode() } &&
            body.any { it.getReference<MethodReference>()?.name == "getStringValueByHashCode" }
    }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + classes(build).values)

    private fun classes(build: File): Map<String, ClassDef> = fixtures.getOrPut(build) {
        filterCommentsClasses(build, FILTER_COMMENTS_TYPES)
    }

    private companion object {
        const val STRING = "Ljava/lang/String;"
        const val FEED_POSTS = "filterFeedPosts"
        const val COMMENT_FILTER = "filterComments"

        /** The extension's reads of what a post says, in the order [reads] answers them. */
        val STUBS = listOf("mediaText", "mediaCaption", "mediaLink")

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Map<String, ClassDef>>()
    }
}
