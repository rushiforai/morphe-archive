/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.notifications

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide notification prompts on each declared build: the two places Threads decides whether a "Turn
 * on notifications" prompt may show hand their answer to the extension, Activity's check right
 * before it branches on the answer and the pacing filter of the promotions right before it returns
 * it. Each is found here apart from the patch: the pacer by the impression key its public question
 * reads, Activity's check by the Activity view model it reads and the "footer" it picks, and the
 * filter by building the pacer and returning its answer. A second filter or a second check is
 * refused before anything changes.
 */
class HideNotificationPromptsFixtureTest {
    @Test
    fun `each declared build asks the extension where Threads decides on a notification prompt`() {
        for (name in listOf("activity", "promotion")) {
            val hook = ExtensionDex.classDef(NOTIFICATION_PROMPTS).methods.single { it.name == name }
            assertTrue(name, AccessFlags.STATIC.isSet(hook.accessFlags) && AccessFlags.PUBLIC.isSet(hook.accessFlags))
            assertEquals(name, listOf("I"), hook.parameterTypes.map { it.toString() })
            assertEquals(name, "Z", hook.returnType)
        }

        val builds = Fixtures.declaredBuilds()
        assertEquals(AppCompatibilities.THREADS_TARGET_VERSION_CODES.size, builds.size)
        for (build in builds) {
            val where = build.name
            val code = where.substringAfterLast('-').substringBefore('.')
            val stock = fixture(build)
            val pacer = stock.pacer(where)
            val activity = stock.activityCheck(where, pacer)
            val filter = stock.filter(where, pacer)
            BY_HAND[code]?.let { (pacerName, activityName, filterName) ->
                assertEquals(where, pacerName, "${pacer.definingClass}->${pacer.name}")
                assertEquals(where, activityName, "${activity.definingClass}->${activity.name}")
                assertEquals(where, filterName, "${filter.definingClass}->${filter.name}")
            }

            val context = context(build)
            assertEquals(where, 0, status(context))
            hideNotificationPromptsPatch.execute(context)
            val cooldowns = checkActivity(where, pacer, activity.body(), patched(context, activity))
            COOLDOWN_BRANCHES[code]?.let { assertEquals(where, it, cooldowns) }
            checkFilter(where, pacer, filter.body(), patched(context, filter))
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a second pacing filter is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val found = context.promptChecks().filter
            context.mutableClassDefBy(found.definingClass).methods.add(copyOf(found))
            val error = assertThrows(build.name, PatchException::class.java) { hideNotificationPromptsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("the reachability pacing filter") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertUnchanged(build, context)
        }
    }

    @Test
    fun `a second Activity check is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val found = context.promptChecks().activity
            context.mutableClassDefBy(found.definingClass).methods.add(copyOf(found))
            val error = assertThrows(build.name, PatchException::class.java) { hideNotificationPromptsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("Activity's notification prompt check") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertUnchanged(build, context)
        }
    }

    /**
     * Activity's check: the extension's call sits where Threads' branch on the pacer's answer was,
     * on the same register, every branch that reached the branch reaches the call now, and the rest
     * is Threads' own. Answers how many branches besides the fall-through reach the check, the
     * cooldown path taken when the pacer isn't switched on for Activity.
     */
    private fun checkActivity(where: String, pacer: Method, original: List<Instruction>, patched: List<Instruction>): Int {
        val ask = original.indices.single { original[it].calls(pacer) }
        assertEquals(where, Opcode.MOVE_RESULT, original[ask + 1].opcode)
        val answer = (original[ask + 1] as OneRegisterInstruction).registerA
        val check = ask + 2
        assertTrue(where, original[check].opcode == Opcode.IF_NEZ || original[check].opcode == Opcode.IF_EQZ)
        assertEquals(where, answer, (original[check] as OneRegisterInstruction).registerA)

        assertEquals(where, original.size + 2, patched.size)
        assertHook(where, patched, check, "$NOTIFICATION_PROMPTS->activity(I)Z", answer)
        assertEquals(where, original[check].opcode, patched[check + 2].opcode)
        assertEquals(where, answer, (patched[check + 2] as OneRegisterInstruction).registerA)
        assertEquals(where, original.map { it.opcode }, patched.filterIndexed { i, _ -> i != check && i != check + 1 }.map { it.opcode })

        // Every branch into Threads' check lands on the call now; the check's own branch keeps its target.
        fun moved(index: Int) = if (index >= check) index + 2 else index
        val into = targets(original).filterValues { it == check }.keys
        val patchedTargets = targets(patched)
        for (source in into) assertEquals(where, check, patchedTargets[moved(source)])
        assertEquals(where, moved(targets(original).getValue(check)), patchedTargets[check + 2])
        assertFalse(where, patchedTargets.values.contains(check + 2))
        return into.size
    }

    /**
     * The filter: the pacer's answer goes to Threads' own log first, as it always did, and only then
     * through the extension, right before the filter returns it.
     */
    private fun checkFilter(where: String, pacer: Method, original: List<Instruction>, patched: List<Instruction>) {
        val ask = original.indices.single { original[it].calls(pacer) }
        val answer = (original[ask + 1] as OneRegisterInstruction).registerA
        val back = original.indices.single { original[it].opcode == Opcode.RETURN }
        assertEquals(where, answer, (original[back] as OneRegisterInstruction).registerA)
        assertTrue(where, (ask + 2 until back).any { original[it].opcode == Opcode.INVOKE_STATIC && answer in original[it].registers() })

        assertEquals(where, original.size + 2, patched.size)
        assertHook(where, patched, back, "$NOTIFICATION_PROMPTS->promotion(I)Z", answer)
        assertEquals(where, Opcode.RETURN, patched[back + 2].opcode)
        assertEquals(where, answer, (patched[back + 2] as OneRegisterInstruction).registerA)
        assertEquals(where, original.map { it.opcode }, patched.filterIndexed { i, _ -> i != back && i != back + 1 }.map { it.opcode })
    }

    private fun assertHook(where: String, body: List<Instruction>, at: Int, call: String, register: Int) {
        assertEquals(where, Opcode.INVOKE_STATIC_RANGE, body[at].opcode)
        assertEquals(where, call, body[at].getReference<MethodReference>().toString())
        assertEquals(where, register, (body[at] as RegisterRangeInstruction).startRegister)
        assertEquals(where, 1, (body[at] as RegisterRangeInstruction).registerCount)
        assertEquals(where, Opcode.MOVE_RESULT, body[at + 1].opcode)
        assertEquals(where, register, (body[at + 1] as OneRegisterInstruction).registerA)
    }

    private fun assertUnchanged(build: File, context: BytecodePatchContext) {
        assertEquals(build.name, 0, status(context))
        for (type in fixture(build).classes.map { it.type }.toSet()) {
            assertFalse(build.name, context.mutableClassDefBy(type).methods.any { method ->
                method.implementation?.instructions?.any { it.getReference<MethodReference>()?.definingClass == NOTIFICATION_PROMPTS } == true
            })
        }
    }

    private class Fixture(val classes: List<ClassDef>) {
        private val methods get() = classes.flatMap { it.methods }

        /** The pacer's public question: the one `()Z` instance method that reads the global impression key. */
        fun pacer(where: String): Method = methods.filter {
            it.parameterTypes.isEmpty() && it.returnType == "Z" && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                !AccessFlags.PRIVATE.isSet(it.accessFlags) && GLOBAL_IMPRESSION in it.strings()
        }.distinctBy { "${it.definingClass}->${it.name}" }.also { assertEquals(where, 1, it.size) }.single()

        /** Activity's check: reads the Activity view model, picks "footer" and asks the pacer. */
        fun activityCheck(where: String, pacer: Method): Method = methods.filter { method ->
            val body = method.body()
            body.any { it.getReference<FieldReference>()?.definingClass == ACTIVITY_VIEW_MODEL } &&
                "footer" in method.strings() && body.any { it.calls(pacer) }
        }.also { assertEquals(where, 1, it.size) }.single()

        /** The filter: builds a pacer, asks it, and answers a boolean about the one thing it's handed. */
        fun filter(where: String, pacer: Method): Method = methods.filter { method ->
            val body = method.body()
            method.returnType == "Z" && method.parameterTypes.size == 1 && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                body.any { it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == pacer.definingClass } &&
                body.any { it.calls(pacer) }
        }.also { assertEquals(where, 1, it.size) }.single()
    }

    /** The classes holding the filter's name, the pacer's keys or the notification permission, read once per build. */
    private fun fixture(build: File): Fixture = fixtures.getOrPut(build) {
        Fixture(FixtureDex.classesWhere(build, { true }) { method ->
            method.strings().any { it == PACING_FILTER || it == GLOBAL_IMPRESSION || it == LAST_DISMISS || it == NOTIFICATION_PERMISSION }
        })
    }

    private fun context(build: File) = PatchContexts.of((ExtensionDex.classes() + fixture(build).classes).distinctBy { it.type })

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "hideNotificationPrompts" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    /** The patched copy of [stock], found by its signature. */
    private fun patched(context: BytecodePatchContext, stock: Method): List<Instruction> =
        context.mutableClassDefBy(stock.definingClass).methods.single {
            it.name == stock.name && it.returnType == stock.returnType &&
                it.parameterTypes.map { type -> type.toString() } == stock.parameterTypes.map { type -> type.toString() }
        }.body()

    private fun copyOf(found: Method) = ImmutableMethod(
        found.definingClass, "hushThreadsOther", found.parameters, found.returnType,
        found.accessFlags, found.annotations, found.hiddenApiRestrictions, found.implementation,
    ).toMutable()

    private companion object {
        /** The pacer, Activity's check and the filter on 512814873, read off by hand. */
        val BY_HAND = mapOf("512814873" to Triple("LX/03Mj;->AQD", "LX/05EE;->EDu", "LX/03Mi;->ENA"))

        /** 512814873's check is reached by one goto from the cooldown path, read off by hand. */
        val COOLDOWN_BRANCHES = mapOf("512814873" to 1)

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Fixture>()
    }
}

/** Read apart from the patch's keys: the pacer's public question is the one reading it. */
private const val GLOBAL_IMPRESSION = "THREADS_REACHABILITY_GLOBAL_LAST_IMPRESSION_TIMESTAMP"
private const val ACTIVITY_VIEW_MODEL = "Lcom/instagram/barcelona/activityfeed/viewmodel/ActivityFeedViewModel;"

private val INVOKES = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
    Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE, Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE,
)

private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

private fun Method.strings(): Set<String> = body().mapNotNull { it.getReference<StringReference>()?.string }.toSet()

/** Whether this calls [method], a question taking nothing. */
private fun Instruction.calls(method: Method): Boolean {
    val called = getReference<MethodReference>() ?: return false
    return opcode in INVOKES && called.definingClass == method.definingClass && called.name == method.name &&
        called.returnType == method.returnType && called.parameterTypes.isEmpty() && method.parameterTypes.isEmpty()
}

private fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/** Each branch's target, by instruction index, from the code unit offsets. */
private fun targets(body: List<Instruction>): Map<Int, Int> {
    val addresses = body.runningFold(0) { at, instruction -> at + instruction.codeUnits }
    val index = addresses.withIndex().associate { (i, address) -> address to i }
    return body.withIndex().filter { it.value is OffsetInstruction }
        .associate { (i, instruction) -> i to index.getValue(addresses[i] + (instruction as OffsetInstruction).codeOffset) }
}
