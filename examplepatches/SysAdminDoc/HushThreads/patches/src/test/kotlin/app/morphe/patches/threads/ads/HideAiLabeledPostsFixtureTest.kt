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
 * Hide AI-labeled posts on each declared build: the extension's reads of a post's AI label and of
 * its AI detection are the getters Threads' own serializer of a label into a Map calls, read apart
 * from the JSON writer the patch finds them in. That one names each key first and calls its getter
 * after, the other way around.
 */
class HideAiLabeledPostsFixtureTest {
    private companion object {
        val LABEL_READS = listOf(
            Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IF_EQZ,
            Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT,
            Opcode.IF_EQZ, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4,
            Opcode.RETURN_OBJECT,
        )
        val DETECTION_READS = listOf(
            Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IF_EQZ,
            Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT,
        )
        private val loaded = PerBuild<List<ClassDef>>()
        private val witnessed = PerBuild<Witness>()
    }

    /** What marks a post as made with AI, as a build's own Map serializer and models have it. */
    private class Witness(
        val label: FieldReference,
        val shows: MethodReference,
        val text: MethodReference,
        val detection: FieldReference,
        val method: Method,
    )

    private fun witness(build: File): Witness = witnessed.getOrPut(build) {
        val models = TreeModelFixtures.of(build)
        val label = models.field(models.post, AI_LABEL_FIELD)
        val detection = models.field(models.post, AI_DETECTION_FIELD)
        val serializer = FixtureDex.methodsWhere(build, { AI_LABEL_SHOWS in it.stringSection }) { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Ljava/util/Map;" &&
                method.parameterTypes.map { it.toString() } == listOf(label.type) &&
                method.instructions().any { it.string() == AI_LABEL_SHOWS }
        }.distinctBy { "${it.definingClass}->${it.name}" }.let { found ->
            found.singleOrNull() ?: throw AssertionError("${build.name}: serializers of ${label.type}: ${found.map { it.definingClass }}")
        }
        val body = serializer.instructions()
        val getters = body.indices.filter { body[it].opcode == Opcode.INVOKE_INTERFACE && body[it].method()?.definingClass == label.type }
        val key = body.indexOfFirst { it.string() == AI_LABEL_SHOWS }
        // The text's key comes out of a pool on ARMv7, so there the first key's getter is the text's by its place alone.
        val textKey = body.indexOfFirst { it.string() == "attribution_label_text" }
        val text = body[getters.first { it > textKey }].method()!!
        assertEquals("${build.name}: the text is the label's first key", body[getters.first()].method().toString(), text.toString())
        val method = FixtureDex.classes(build, setOf(detection.type)).values.single().methods
            .single { it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() }
        Witness(label, body[getters.first { it > key }].method()!!, text, detection, method)
    }

    /**
     * Every class with a method loading the label's own key (its JSON writer among serializers and
     * parsers), the post's model with its data, and the two interfaces.
     */
    private fun classes(build: File): List<ClassDef> = loaded.getOrPut(build) {
        val witness = witness(build)
        val writers = FixtureDex.classesWhere(build, { AI_LABEL_SHOWS in it.stringSection }) { method ->
            method.instructions().any { it.string() == AI_LABEL_SHOWS }
        }
        val interfaces = FixtureDex.classes(build, setOf(witness.label.type, witness.detection.type)).values
        (writers + TreeModelFixtures.of(build).classes.values + interfaces).distinctBy { it.type }
    }

    /** The label's JSON writer, read apart from the patch: a label in, nothing out, the label's own key loaded. */
    private fun writer(build: File): Method {
        val label = witness(build).label.type
        return classes(build).flatMap { it.methods }.filter { method ->
            method.returnType == "V" && method.parameterTypes.any { it.toString() == label } &&
                method.instructions().any { it.string() == AI_LABEL_SHOWS }
        }.distinctBy { "${it.definingClass}->${it.name}" }.single()
    }

    @Test
    fun `the extension's AI reads are static stubs taking an object`() {
        val feedAds = ExtensionDex.classDef(FEED_ADS)
        for (name in listOf("aiLabelText", "aiDetectionMethod")) {
            val method = feedAds.methods.single { it.name == name }
            assertTrue(name, AccessFlags.STATIC.isSet(method.accessFlags))
            assertEquals(name, listOf("Ljava/lang/Object;"), method.parameterTypes.map { it.toString() })
            assertEquals(name, "Ljava/lang/String;", method.returnType)
        }
    }

    @Test
    fun `each declared build reads a post's AI label and detection the way Threads does`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val models = TreeModelFixtures.of(build)
            val witness = witness(build)
            assertEquals("$where: whether the label shows is a Boolean, and its text a String",
                listOf("Ljava/lang/Boolean;", "Ljava/lang/String;"), listOf(witness.shows.returnType, witness.text.returnType))

            val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
            hideAiLabeledPostsPatch.execute(context)

            val feedAds = context.mutableClassDefBy(FEED_ADS)
            val label = feedAds.methods.single { it.name == "aiLabelText" }.instructions()
            assertEquals("$where: aiLabelText", LABEL_READS, label.map { it.opcode })
            assertEquals("$where: a post's label, whether it shows, then its text",
                listOf(models.post, models.post, models.data(models.post), witness.label.toString(), witness.shows.toString(),
                    "Ljava/lang/Boolean;->booleanValue()Z", witness.text.toString()),
                listOf(label[0].type(), label[2].type(), label[3].field().toString(), label[4].field().toString(),
                    label[6].method().toString(), label[9].method().toString(), label[12].method().toString()))
            for (branch in listOf(1, 5, 8, 11)) assertEquals("$where: aiLabelText's check $branch answers null", 15, label.target(branch))

            val detection = feedAds.methods.single { it.name == "aiDetectionMethod" }.instructions()
            assertEquals("$where: aiDetectionMethod", DETECTION_READS, detection.map { it.opcode })
            assertEquals("$where: a post's detection, then its name",
                listOf(models.post, models.post, models.data(models.post), witness.detection.toString(),
                    "${witness.detection.type}->${witness.method.name}()Ljava/lang/String;"),
                listOf(detection[0].type(), detection[2].type(), detection[3].field().toString(),
                    detection[4].field().toString(), detection[6].method().toString()))
            for (branch in listOf(1, 5)) assertEquals("$where: aiDetectionMethod's check $branch answers null", 9, detection.target(branch))

            val status = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == "hideAiLabeledPosts" }.instructions()
            // The answer goes in front of the stub's own "false", which nothing reaches any more.
            assertEquals("$where: SettingsStatus.hideAiLabeledPosts() answers true", listOf(Opcode.CONST_4, Opcode.RETURN),
                status.take(2).map { it.opcode })
            assertEquals(1, (status[0] as NarrowLiteralInstruction).narrowLiteral)
        }
    }

    @Test
    fun `a second label writer, an unread flag, a getter ahead of the text or a second detection name is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val writer = writer(build)
            val witness = witness(build)
            val key = writer.instructions().indexOfFirst { it.string() == AI_LABEL_SHOWS }
            for ((label, expected) in listOf(
                "second writer" to "the writer of a post's AI label",
                "unread flag" to "doesn't read a Boolean of the label's right before",
                "getter ahead of the text" to "doesn't start with the label's text and a Boolean",
                "second detection name" to "the String of a post's AI detection",
            )) {
                val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
                val owner = context.mutableClassDefBy(writer.definingClass)
                val mutable = owner.methods.single { it.name == writer.name && it.parameterTypes == writer.parameterTypes }
                when (label) {
                    "second writer" -> owner.methods.add(ImmutableMethod(
                        writer.definingClass, "decoyLabelWriter", writer.parameters, writer.returnType, writer.accessFlags,
                        writer.annotations, writer.hiddenApiRestrictions, writer.implementation,
                    ).toMutable())
                    "unread flag" -> mutable.replaceInstruction(key - 1, "nop")
                    "getter ahead of the text" -> mutable.addInstructions(0, "invoke-interface { p1 }, ${witness.shows}")
                    else -> context.mutableClassDefBy(witness.detection.type).methods.add(ImmutableMethod(
                        witness.detection.type, "decoyName", witness.method.parameters, witness.method.returnType,
                        witness.method.accessFlags, witness.method.annotations, witness.method.hiddenApiRestrictions, null,
                    ).toMutable())
                }
                val error = assertThrows("${build.name} $label", PatchException::class.java) {
                    hideAiLabeledPostsPatch.execute(context)
                }.message.orEmpty()
                assertTrue("${build.name} $label: $error", error.contains("Hide AI-labeled posts") && error.contains(expected))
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
