/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.ads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.threads.download.TreeModelFixtures
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide reposts on each declared build: the extension's reads of a post's reposted post and of its
 * author's username are the getters Threads' own serializers call, read apart from the view state
 * JSON writer the patch finds them in.
 */
class HideRepostsFixtureTest {
    private companion object {
        val REPOSTED_READS = listOf(
            Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IF_EQZ,
            Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_INTERFACE,
            Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT,
        )
        val AUTHOR_READS = listOf(
            Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IF_EQZ,
            Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT,
        )
        private val loaded = PerBuild<List<ClassDef>>()
        private val witnessed = PerBuild<Witness>()
    }

    /** A post's reads to its reposted post as a build's serializers make them. */
    private class Witness(val info: FieldReference, val shareInfo: MethodReference, val repostedPost: MethodReference)

    /**
     * The Threads info field the post's model hands out for "text_post_app_info", the getter the
     * info's static serializer calls on it last before it writes "share_info", and the getter the
     * share info's serializer calls last before "reposted_post".
     */
    private fun witness(build: File): Witness = witnessed.getOrPut(build) {
        val models = TreeModelFixtures.of(build)
        val info = models.field(models.post, "text_post_app_info")
        val shareInfo = serializedGetter(build, info.type, SHARE_INFO)
        val repostedPost = serializedGetter(build, shareInfo.returnType, REPOSTED_POST)
        Witness(info, shareInfo, repostedPost)
    }

    /**
     * The no-argument getter on [type] that Threads' one static serializer of [type] (a writer and a
     * [type] in, a Map out) calls last before it loads [key].
     */
    private fun serializedGetter(build: File, type: String, key: String): MethodReference {
        val serializers = FixtureDex.methodsWhere(build, { key in it.stringSection }) { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Ljava/util/Map;" &&
                method.parameterTypes.map { it.toString() }.let { it.size == 2 && it[1] == type } &&
                method.instructions().any { it.string() == key }
        }.distinctBy { "${it.definingClass}->${it.name}" }
        val serializer = serializers.singleOrNull()
            ?: throw AssertionError("${build.name}: serializers of $type writing $key: ${serializers.map { it.definingClass }}")
        val body = serializer.instructions()
        val at = body.indexOfFirst { it.string() == key }
        return (at - 1 downTo 0).firstNotNullOfOrNull { i ->
            body[i].takeIf { it.opcode == Opcode.INVOKE_INTERFACE }?.method()
                ?.takeIf { it.definingClass == type && it.parameterTypes.isEmpty() }
        } ?: throw AssertionError("${build.name}: ${serializer.definingClass} calls nothing on $type before $key")
    }

    /**
     * Every class with a method loading "reposted_post" (the view state writer among serializers
     * and parsers), the post's and user's models with their data, and the two interfaces.
     */
    private fun classes(build: File): List<ClassDef> = loaded.getOrPut(build) {
        val models = TreeModelFixtures.of(build)
        val witness = witness(build)
        val writers = FixtureDex.classesWhere(build, { REPOSTED_POST in it.stringSection }) { method ->
            method.instructions().any { it.string() == REPOSTED_POST }
        }
        val interfaces = FixtureDex.classes(build, setOf(witness.info.type, witness.shareInfo.returnType)).values
        (writers + models.classes.values + interfaces).distinctBy { it.type }
    }

    /** The view state writer, read apart from the patch: a post and a flag in, a JSONObject out, "reposted_post" loaded. */
    private fun viewStateWriter(build: File): Method {
        val post = TreeModelFixtures.of(build).post
        return classes(build).flatMap { it.methods }.filter { method ->
            method.returnType == "Lorg/json/JSONObject;" && method.parameterTypes.map { it.toString() } == listOf(post, "Z") &&
                method.instructions().any { it.string() == REPOSTED_POST }
        }.distinctBy { "${it.definingClass}->${it.name}" }.single()
    }

    @Test
    fun `the extension's repost reads are static stubs taking an object`() {
        val feedAds = ExtensionDex.classDef(FEED_ADS)
        for ((name, returns) in listOf("repostedPost" to "Ljava/lang/Object;", "postAuthor" to "Ljava/lang/String;")) {
            val method = feedAds.methods.single { it.name == name }
            assertTrue(name, AccessFlags.STATIC.isSet(method.accessFlags))
            assertEquals(name, listOf("Ljava/lang/Object;"), method.parameterTypes.map { it.toString() })
            assertEquals(name, returns, method.returnType)
        }
    }

    @Test
    fun `each declared build reads a post's reposted post and its reposter the way Threads does`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val models = TreeModelFixtures.of(build)
            val witness = witness(build)
            assertEquals("$where: the share info carries a post", models.post, witness.repostedPost.returnType)
            assertEquals("$where: the getters are the share info's and its info's own",
                listOf(witness.info.type, witness.shareInfo.returnType),
                listOf(witness.shareInfo.definingClass, witness.repostedPost.definingClass))

            val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
            repostedPostPatch.execute(context)
            hideRepostsPatch.execute(context)

            val feedAds = context.mutableClassDefBy(FEED_ADS)
            val reposted = feedAds.methods.single { it.name == "repostedPost" }.instructions()
            assertEquals("$where: repostedPost", REPOSTED_READS, reposted.map { it.opcode })
            assertEquals("$where: a post's Threads info, its share info, then its reposted post",
                listOf(models.post, models.post, models.data(models.post), witness.info.toString(),
                    witness.shareInfo.toString(), witness.repostedPost.toString()),
                listOf(reposted[0].type(), reposted[2].type(), reposted[3].field().toString(), reposted[4].field().toString(),
                    reposted[6].method().toString(), reposted[9].method().toString()))
            for (branch in listOf(1, 5, 8)) assertEquals("$where: repostedPost's check $branch answers null", 12, reposted.target(branch))

            val author = feedAds.methods.single { it.name == "postAuthor" }.instructions()
            assertEquals("$where: postAuthor", AUTHOR_READS, author.map { it.opcode })
            assertEquals("$where: the author is a user", models.user, models.field(models.post, "user").type)
            assertEquals("$where: the post's author, then the author's username",
                listOf(models.post, models.data(models.post), models.field(models.post, "user").toString(),
                    models.data(models.user), models.field(models.user, "username").toString()),
                listOf(author[0].type(), author[3].field().toString(), author[4].field().toString(),
                    author[6].field().toString(), author[7].field().toString()))
            for (branch in listOf(1, 5)) assertEquals("$where: postAuthor's check $branch answers null", 9, author.target(branch))

            val status = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == "hideReposts" }.instructions()
            // The answer goes in front of the stub's own "false", which nothing reaches any more.
            assertEquals("$where: SettingsStatus.hideReposts() answers true", listOf(Opcode.CONST_4, Opcode.RETURN),
                status.take(2).map { it.opcode })
            assertEquals(1, (status[0] as NarrowLiteralInstruction).narrowLiteral)
        }
    }

    @Test
    fun `a second view state writer, an unchecked repost read, a second share getter or no info read is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val json = viewStateWriter(build)
            val witness = witness(build)
            val body = json.instructions()
            val key = body.indexOfFirst { it.string() == REPOSTED_POST }
            val infoReads = body.indices.filter { body[it].opcode == Opcode.IGET_OBJECT && body[it].field().toString() == witness.info.toString() }
            assertTrue("${build.name}: the writer reads the Threads info", infoReads.isNotEmpty())
            for ((label, expected) in listOf(
                "second writer" to "the post's view state JSON",
                "unchecked" to "isn't read by its own getter and tested first",
                "second share getter" to "expected one getter",
                "no info read" to "doesn't read the post's Threads info",
            )) {
                val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
                val owner = context.mutableClassDefBy(json.definingClass)
                val mutable = owner.methods.single { it.name == json.name && it.parameterTypes == json.parameterTypes }
                when (label) {
                    "second writer" -> owner.methods.add(ImmutableMethod(
                        json.definingClass, "decoyViewState", json.parameters, json.returnType, json.accessFlags,
                        json.annotations, json.hiddenApiRestrictions, json.implementation,
                    ).toMutable())
                    "unchecked" -> mutable.replaceInstruction(key - 1, "nop")
                    "second share getter" -> mutable.addInstructions(0,
                        "invoke-interface { p0 }, ${witness.info.type}->decoyShareInfo()${witness.shareInfo.returnType}")
                    else -> for (read in infoReads) mutable.replaceInstruction(read, "nop")
                }
                val error = assertThrows("${build.name} $label", PatchException::class.java) {
                    repostedPostPatch.execute(context)
                }.message.orEmpty()
                assertTrue("${build.name} $label: $error", error.contains("Hide reposts") && error.contains(expected))
            }
        }
    }

    /** The index [index]'s branch lands on. */
    private fun List<Instruction>.target(index: Int): Int {
        var address = 0
        val at = IntArray(size) { i -> address.also { address += this[i].codeUnits } }
        return at.indexOfFirst { it == at[index] + (this[index] as OffsetInstruction).codeOffset }
    }

    private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    private fun Instruction.string(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

    private fun Instruction.field(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

    private fun Instruction.method(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

    private fun Instruction.type(): String? = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type
}
