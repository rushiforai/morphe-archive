/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.inbox

import app.morphe.Fixtures
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.shared.CHAT_MODULE_LIBRARY
import app.morphe.patches.pinedrama.shared.ModuleDex
import app.morphe.patches.pinedrama.shared.ModuleMethod
import app.morphe.patches.pinedrama.shared.dexIn
import app.morphe.patches.pinedrama.shared.writtenEntries
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

private const val EXTENSION = "Lapp/morphe/extension/pinedrama/inbox/KeepUnsent;"

/** What brings a high argument within reach of a call. */
private val FETCHES = setOf(
    Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
    Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
)

/**
 * Keep unsent messages puts its question in front of the one method on PineDrama's recall updater
 * that applies a recall, and has it hand back the updater's own "applied" result when the answer
 * is yes. It also takes hold of the updater when PineDrama makes it, so a later clear has one to
 * hand the recalls back to, and rewrites the content getter of PineDrama's message so a kept
 * message can say it was unsent.
 *
 * All but the getter are in the chat module Google Play delivers, which no APKMirror bundle has.
 * The fixture folder holds a copy of it (`libdex_df_im_bootfinish-<version>.so`, taken from a Play
 * install), and the hooks are held to that copy here, where a rename would otherwise only show on
 * a phone as an unsent message that disappears anyway.
 */
class KeepUnsentAnchorsTest {
    @get:Rule val folder = TemporaryFolder()

    private fun modules(): List<File> = Fixtures.files {
        it.name.startsWith(CHAT_MODULE_LIBRARY.removeSuffix(".so") + "-") && it.extension == "so"
    }

    private fun forEachModule(check: (File, ModuleDex) -> Unit) = modules().forEach { file ->
        try {
            check(file, ModuleDex.read(file) ?: error("no code in it"))
        } catch (failure: AssertionError) {
            throw AssertionError("${file.name}: ${failure.message}", failure)
        }
    }

    private fun ModuleDex.only(wanted: ModuleMethod): Pair<ClassDef, Method> =
        find(wanted).also { assertEquals("methods matched for ${wanted.what}", 1, it.size) }.single()

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    private fun Instruction.calls(name: String): Boolean =
        getReference<MethodReference>()?.let { it.definingClass == EXTENSION && it.name == name } == true

    @Test
    fun `every step an unsend can come through is found once in the chat module`() {
        forEachModule { _, module ->
            val (updater, recall) = module.only(recallApply)
            assertTrue("the applied result is a class of its own", appliedResultTypeIn(recall) != updater.type)

            // The ext update is an instance method taking (Map, message, long, MessageBody): this is p0 and the
            // long fills p3 and p4, so the body is p5. Handing the long's upper half over as the body made ART
            // reject the whole class.
            val (_, extUpdate) = module.only(messageExtUpdate)
            assertTrue("the ext update became static", !AccessFlags.STATIC.isSet(extUpdate.accessFlags))
            assertEquals("ext update argument registers", Triple("p1", "p2", "p5"), extUpdateArguments(extUpdate))

            // The refresh save holds the stored message in a field of the ext update's message type, and the
            // converter hands that type back. One rename moves all three.
            val message = extUpdate.parameterTypes[1].toString()
            val (callback, _) = module.only(refreshedMessageSave)
            assertTrue("${callback.type} holds no $message", callback.fields.any { it.type == message })
            val (_, converter) = module.only(serverMessageConvert)
            assertEquals("the converter's message", message, converter.returnType)
        }
    }

    /**
     * The converter's call out sits right before its return. Inside a try block it would give that
     * return a second way into the handler, which ART can refuse the class for.
     */
    @Test
    fun `the converter returns from outside every try block`() {
        forEachModule { _, module ->
            val (_, converter) = module.only(serverMessageConvert)
            var address = 0
            val addresses = converter.body().map { instruction -> address.also { address += instruction.codeUnits } }
            val returned = converter.body().indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
            val covering = converter.implementation!!.tryBlocks.filter {
                addresses[returned] in it.startCodeAddress until it.startCodeAddress + it.codeUnitCount
            }
            assertTrue("a try block covers the converter's return", covering.isEmpty())
        }
    }

    @Test
    fun `the written module has each hook where it belongs and the rest untouched`() {
        forEachModule { file, module ->
            val before = writtenEntries(file)
            keepUnsentIn(module)
            val written = folder.newFile().apply { writeBytes(module.write()) }

            val entries = writtenEntries(written)
            assertEquals("classes.dex", entries.first().name)
            assertEquals("dex files", before.size + 1, entries.size)
            for (own in before) {
                val number = own.name.removePrefix("classes").removeSuffix(".dex").ifEmpty { "1" }.toInt()
                val moved = entries.single { it.name == "classes${number + 1}.dex" }
                assertArrayEquals("${own.name} came through as it was", own.bytes, moved.bytes)
                assertEquals("${moved.name} is kept as it was", own.stored, moved.stored)
            }
            for (entry in entries.filter { it.stored }) assertEquals("${entry.name}'s place", 0, entry.offset % 4)

            // Read back from the file, the way PineDrama will.
            val front = dexIn(entries.first().bytes).classes.toList()
            val methods = front.flatMap { it.methods }.filter { it.implementation != null }
            fun hooked(name: String): Pair<Method, Int> {
                val sites = methods.flatMap { method ->
                    method.body().withIndex().filter { it.value.calls(name) }.map { method to it.index }
                }
                assertEquals("calls to $name", 1, sites.size)
                return sites.single()
            }
            fun onlyFetchesBefore(method: Method, index: Int) = method.body().take(index).all { it.opcode in FETCHES }

            val (recall, asked) = hooked("shouldKeep")
            assertTrue("the question is in the recall", recallApply.takes(recall))
            assertTrue("the question comes before anything the recall does", onlyFetchesBefore(recall, asked))
            for (name in listOf("updaterCreated", "imCreated")) {
                val (constructor, index) = hooked(name)
                assertEquals("$name is in a constructor", "<init>", constructor.name)
                assertEquals("$name runs right after the super call", 1, index)
            }
            assertEquals(recall.definingClass, hooked("updaterCreated").first.definingClass)
            for ((name, wanted) in listOf("keepExtUpdate" to messageExtUpdate, "keepRefreshed" to refreshedMessageSave)) {
                val (method, index) = hooked(name)
                assertTrue("$name is in ${wanted.what}", wanted.takes(method))
                assertTrue("$name runs first", onlyFetchesBefore(method, index))
                assertEquals("$name's answer is taken", Opcode.MOVE_RESULT_OBJECT, method.body()[index + 1].opcode)
            }
            val (converter, arriving) = hooked("arriving")
            assertTrue("arriving is in the converter", serverMessageConvert.takes(converter))
            assertEquals("the stored copy is looked at before anything is built", 0, arriving)
            val (_, arrived) = hooked("keepArrived")
            assertEquals("the built message is handed over on its way out", Opcode.RETURN_OBJECT, converter.body()[arrived + 1].opcode)
        }
    }

    @Test
    fun `the message content getter is found once and marks what it returns`() {
        Fixtures.forEachDeclared { apk ->
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val getters = ArrayList<Pair<ClassDef, Method>>()
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) {
                    // Only the message class has a protobuf copy of its content next to the getter.
                    if (classDef.methods.none { it.name == "getContentPB" }) continue
                    classDef.methods.filter { MessageContentFingerprint.takes(it, classDef) }.forEach { getters.add(classDef to it) }
                }
            }
            assertEquals("content getters matched", 1, getters.size)

            // The keep steps read the message through these, by name.
            val (message, getter) = getters.single()
            for (name in listOf("getExt", "getContent", "getSender", "getMsgId", "getMsgType", "isRecalled")) {
                assertTrue("${message.type} has no $name", message.methods.any { it.name == name && it.parameterTypes.isEmpty() })
            }
            assertTrue("${message.type} has no setExt(Map)", message.methods.any {
                it.name == "setExt" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Map;")
            })

            val body = markKeptIn(MutableMethod(getter)).body()
            val call = body.indexOfFirst { it.calls("markContent") }
            assertTrue("the getter asks for the mark", call > 0)
            assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), body.drop(call + 1).map { it.opcode })
            assertEquals(
                "the marked text is what goes back",
                (body[call + 1] as OneRegisterInstruction).registerA,
                (body[call + 2] as OneRegisterInstruction).registerA,
            )
        }
    }
}
