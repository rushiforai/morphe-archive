/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.promobanners

import app.morphe.Fixtures
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.shared.LazyAbGateSearch
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

private const val PATCH = "Hide profile shortcuts"
private const val THOUGHTS = "Lapp/morphe/extension/pinedrama/profile/ProfileThoughts;"

/**
 * What Hide Thoughts on profiles (#122) and Turn on Thoughts (#186) rest on, held to each declared
 * build: the one store of the Thoughts bubble in the profile picture's onViewCreated, the
 * visibility callback the note binding hands the Thoughts builder, and the two Thoughts gates.
 */
class ProfileThoughtsAnchorsTest {
    @Test
    fun `the profile picture keeps its Thoughts bubble in one store and the hide follows it`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val taken = methodsOf(apk) { classDef, method -> ProfileAvatarViewCreatedFingerprint.takes(method, classDef) }
            assertEquals("$version: onViewCreated ${taken.size}", 1, taken.size)
            val native = taken.single().second
            val store = native.thoughtBubbleStore(PATCH)
            assertTrue("$version: answer v${store.answer}", store.answer < 16)

            // The field holds the bubble: its type declares the prompt PineDrama shows on your own profile.
            val bubbleType = store.field.substringAfterLast(':')
            val bubble = methodsOf(apk) { classDef, method ->
                classDef.type == bubbleType && method.name == "getNotePromptText" &&
                    method.returnType == "Ljava/lang/String;" && method.parameterTypes.isEmpty()
            }
            assertEquals("$version: $bubbleType has no prompt getter", 1, bubble.size)

            val before = native.implementation!!.instructions.toList()
            val patched = MutableMethod(native)
            patched.hideThoughtBubble(store)
            val after = patched.implementation!!.instructions.toList()
            val inserted = after.subList(store.index + 1, store.index + 7)
            assertEquals(
                "$version: the hide",
                listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.IPUT_OBJECT, Opcode.NOP),
                inserted.map { it.opcode },
            )
            val call = inserted[0].getReference<MethodReference>()!!
            assertEquals(THOUGHTS, call.definingClass)
            assertEquals("hideBubble", call.name)
            assertEquals(store.bubble, (inserted[0] as RegisterRangeInstruction).startRegister)
            assertEquals(store.answer, (inserted[1] as OneRegisterInstruction).registerA)
            val empty = inserted[4] as TwoRegisterInstruction
            assertEquals(store.answer, empty.registerA)
            assertEquals(store.owner, empty.registerB)
            val field = inserted[4].getReference<FieldReference>()!!
            assertEquals(store.field, "${field.definingClass}->${field.name}:${field.type}")
            // PineDrama's own instructions are all still there, in their own order.
            val host = (after.take(store.index + 1) + after.drop(store.index + 7)).filter { it.opcode != Opcode.NOP }
            assertEquals(before.filter { it.opcode != Opcode.NOP }.map { it.opcode }, host.map { it.opcode })
        }
    }

    @Test
    fun `the visibility callback logs its third argument and the hide turns that argument false first`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val taken = methodsOf(apk) { classDef, method -> ThoughtVisibilityCallbackFingerprint.takes(method, classDef) }
            assertEquals(
                "$version: callbacks ${taken.map { "${it.second.definingClass}->${it.second.name}" }}",
                1,
                taken.size,
            )
            val native = taken.single().second
            val p3 = native.implementation!!.registerCount - 1
            val body = native.implementation!!.instructions.toList()

            // What the callback logs (pre-48.3.3) or unboxes as its third Boolean argument is p3.
            val log = body.indexOfFirst { it.getReference<StringReference>()?.string == THOUGHT_VISIBILITY_LOG }
            if (log >= 0) {
                val append = (log + 1 until body.size).first { at ->
                    body[at].getReference<MethodReference>()?.let {
                        it.name == "append" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
                    } == true
                }
                val logged = (body[append] as FiveRegisterInstruction).registerD
                assertEquals("$version: the logged visibility's source", p3, unboxedFrom(body, append, logged))
            } else {
                // 48.3.3 dropped the debug log string; verify p3 is still unboxed as Boolean.
                val unboxesP3 = body.any { ins ->
                    ins.opcode == Opcode.CHECK_CAST &&
                        (ins as OneRegisterInstruction).registerA == p3 &&
                        ins.getReference<com.android.tools.smali.dexlib2.iface.reference.TypeReference>()?.type == "Ljava/lang/Boolean;"
                }
                assertTrue("$version: p3 is not unboxed as Boolean", unboxesP3)
            }

            val patched = MutableMethod(native)
            patched.keepThoughtSpaceClosed(PATCH)
            val after = patched.implementation!!.instructions.toList()
            assertEquals(
                "$version: the hide",
                listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.SGET_OBJECT, Opcode.NOP),
                after.take(5).map { it.opcode },
            )
            assertEquals("hideOnProfiles", after[0].getReference<MethodReference>()!!.name)
            assertEquals("$version: the hide writes p3", p3, (after[3] as OneRegisterInstruction).registerA)
            assertEquals("Ljava/lang/Boolean;->FALSE", after[3].getReference<FieldReference>()!!.let { "${it.definingClass}->${it.name}" })
            assertEquals(body.map { it.opcode }, after.drop(5).map { it.opcode })
        }
    }

    @Test
    fun `Turn on Thoughts covers every read of both Thoughts settings`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)
            val search = LazyAbGateSearch { classes[it] }
            val every: ((ClassDef) -> Unit) -> Unit = { visit -> classes.values.forEach(visit) }
            val gate: (Method, ClassDef) -> Boolean = { method, _ -> isThoughtsGate(method) }
            val (publishClass, publish) = try {
                search.find("Turn on Thoughts", THOUGHTS_PUBLISH_KEY, gate, every)
            } catch (_: PatchException) {
                // PineDrama 48.3.3 stripped both Thoughts rollout keys completely; verify neither
                // string exists anywhere in the APK before treating Turn on Thoughts as absent.
                val anyKey = classes.values.any { cls ->
                    cls.methods.any { m ->
                        m.implementation?.instructions?.any { ins ->
                            val s = ins.getReference<StringReference>()?.string
                            s == THOUGHTS_PUBLISH_KEY || s == THOUGHTS_CONSUMPTION_KEY
                        } == true
                    }
                }
                assertTrue("$version: Thoughts rollout key exists but LazyAbGateSearch missed it", !anyKey)
                return@forEachDeclared
            }
            if (version !in THOUGHTS_CONSUMPTION_INLINED) {
                val (consumptionClass, _) = search.find("Turn on Thoughts", THOUGHTS_CONSUMPTION_KEY, gate, every)
                assertTrue("$version: both keys led to ${publishClass.type}", consumptionClass.type != publishClass.type)
                return@forEachDeclared
            }

            // Listed as inlined, so no gate of its own may read the key (else the listing is stale).
            assertThrows(PatchException::class.java) {
                search.find("Turn on Thoughts", THOUGHTS_CONSUMPTION_KEY, gate, every)
            }
            // The key's lazy value: a static field of the lazy type the publish gate reads, in a
            // class whose initialiser reaches the key. Exactly one, and read somewhere.
            val lazyType = publish.implementation!!.instructions
                .mapNotNull { it.getReference<MethodReference>() }
                .single { it.name == "getValue" && it.parameterTypes.isEmpty() }.definingClass
            val holders = classes.values.flatMap { classDef ->
                val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" && it.implementation != null }
                if (clinit == null || !search.readsSettingsKey(clinit, THOUGHTS_CONSUMPTION_KEY)) {
                    emptyList()
                } else {
                    classDef.staticFields.filter { it.type == lazyType }.map { "${classDef.type}->${it.name}:${it.type}" }
                }
            }
            assertEquals("$version: the consumption setting's lazy value", 1, holders.size)
            val holder = holders.single()
            val publishCall = "${publishClass.type}->${publish.name}()Z"

            var reads = 0
            for (classDef in classes.values) {
                for (method in classDef.methods) {
                    val body = method.implementation?.instructions?.toList() ?: continue
                    body.forEachIndexed { read, instruction ->
                        if (instruction.opcode != Opcode.SGET_OBJECT) return@forEachIndexed
                        val field = instruction.getReference<FieldReference>() ?: return@forEachIndexed
                        if ("${field.definingClass}->${field.name}:${field.type}" != holder) return@forEachIndexed
                        reads++
                        val where = "$version: ${method.definingClass}->${method.name} reads the consumption value"
                        val ask = (read - 1 downTo 0).firstOrNull { at ->
                            body[at].opcode == Opcode.INVOKE_STATIC &&
                                body[at].getReference<MethodReference>()?.let { "${it.definingClass}->${it.name}()${it.returnType}" } == publishCall
                        }
                        assertNotNull("$where without asking the publish gate first", ask)
                        assertEquals("$where: the publish answer", Opcode.MOVE_RESULT, body[ask!! + 1].opcode)
                        val answer = (body[ask + 1] as OneRegisterInstruction).registerA
                        val yes = (ask + 2 until minOf(read, ask + 5)).firstOrNull { at ->
                            body[at].opcode == Opcode.IF_NEZ && (body[at] as OneRegisterInstruction).registerA == answer
                        }
                        assertNotNull("$where after a publish answer it doesn't branch on", yes)
                        assertTrue("$where on a yes from the publish gate", targetIndex(body, yes!!) > read)
                    }
                }
            }
            assertTrue("$version: nothing reads the consumption value", reads > 0)
        }
    }

    /**
     * The register the boolean in [register] at [at] was unboxed from: the move-result of
     * Boolean.booleanValue on a cast value, followed back through one object move.
     */
    private fun unboxedFrom(body: List<Instruction>, at: Int, register: Int): Int? {
        val result = (at - 1 downTo 1).firstOrNull {
            body[it].opcode == Opcode.MOVE_RESULT && (body[it] as OneRegisterInstruction).registerA == register
        } ?: return null
        val unbox = body[result - 1].getReference<MethodReference>() ?: return null
        if (unbox.definingClass != "Ljava/lang/Boolean;" || unbox.name != "booleanValue") return null
        val boxed = (body[result - 1] as FiveRegisterInstruction).registerC
        for (index in (result - 2) downTo 0) {
            val instruction = body[index]
            if (instruction.opcode == Opcode.CHECK_CAST) continue
            val written = (instruction as? OneRegisterInstruction)?.registerA ?: continue
            if (written != boxed) continue
            if (instruction.opcode !in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)) return null
            return (instruction as TwoRegisterInstruction).registerB
        }
        return boxed
    }

    /** The index a branch at [at] lands on. */
    private fun targetIndex(body: List<Instruction>, at: Int): Int {
        val addresses = IntArray(body.size)
        var address = 0
        body.forEachIndexed { index, instruction ->
            addresses[index] = address
            address += instruction.codeUnits
        }
        return addresses.indexOf(addresses[at] + (body[at] as OffsetInstruction).codeOffset)
    }

    /** Every class of one build by type, walked once. */
    private fun classesOf(apk: File): Map<String, ClassDef> {
        val classes = HashMap<String, ClassDef>()
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) classes.putIfAbsent(classDef.type, classDef)
        }
        return classes
    }

    /** Every method of one build the filter takes, walked once and never held. */
    private fun methodsOf(apk: File, accept: (ClassDef, Method) -> Boolean): List<Pair<ClassDef, Method>> {
        val found = mutableListOf<Pair<ClassDef, Method>>()
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) {
                for (method in classDef.methods) {
                    if (accept(classDef, method)) found += classDef to method
                }
            }
        }
        return found
    }
}
