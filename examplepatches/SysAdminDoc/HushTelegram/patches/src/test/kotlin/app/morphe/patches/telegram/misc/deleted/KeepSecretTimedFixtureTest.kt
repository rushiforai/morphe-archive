/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.deleted

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.apps.SECRET_HELPER
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The same lookup by random ID Telegram's deleting of a secret chat's messages runs on the storage queue. */
private const val RANDOMS_LOOKUP = "SELECT mid, uid FROM randoms_v2 WHERE random_id IN("

/**
 * Keep self-destructing secret chat messages (#82): the self-destruct timer's two lists, handed over.
 * And the other person's deletes in a secret chat, handed over before Telegram carries them out (#120),
 * and the whole secret chat they delete, asked about before Telegram deletes it (#82), and the history
 * they clear for both of you, asked about before Telegram empties the chat (#82).
 */
class KeepSecretTimedFixtureTest {
    private fun shape(i: Instruction) = listOf(i.opcode, i.namedRegisters(), i.controlRef())

    @Test fun `each chat's due list goes over right after it's read, and the timer is otherwise unchanged`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveKeepSecretTimed()
            assertEquals("$name: ${plan.missing}", null, plan.missing)
            val run = plan.method!!
            val before = run.controlBody()
            // Read independently of the patch: where the deleting is, and each list it reads.
            val delete = before.indexOfFirst { it.controlRef() == TIMED_DELETE }
            assertTrue("$name: the timer deletes", delete > 0)
            val casts = before.indices.filter { before[it].opcode == Opcode.CHECK_CAST && before[it].controlRef() == "Ljava/util/ArrayList;" &&
                (before[it - 2].let { call -> call is ReferenceInstruction && (call.reference as? MethodReference)?.returnType == "Ljava/lang/Object;" }) }
            assertEquals("$name: two lists, the deleting's and the emptying's", 2, casts.size)
            assertTrue("$name: the deleting sits between them", casts[0] < delete && delete < casts[1])

            context.applyKeepSecretTimed(plan)

            val after = run.controlBody()
            val hooks = after.indices.filter { after[it].controlRef() == SECRET_TIMED_TASK }
            assertEquals("$name: one question per list", 2, hooks.size)
            val added = mutableSetOf<Int>()
            for (at in hooks) {
                val ask = after[at] as FiveRegisterInstruction
                assertEquals(name, Opcode.INVOKE_STATIC, after[at].opcode)
                assertEquals(name, 3, ask.registerCount)
                assertEquals("$name: the answer goes back into the list", Opcode.MOVE_RESULT_OBJECT, after[at + 1].opcode)
                assertEquals(name, ask.registerC, (after[at + 1] as OneRegisterInstruction).registerA)
                added += listOf(at, at + 1)
                // The list it asks with was cast right there, and its chat ID read right there too.
                val read = (at - 5 until at).map { after[it] }
                val cast = read.single { it.opcode == Opcode.CHECK_CAST }
                assertEquals(name, ask.registerC, (cast as OneRegisterInstruction).registerA)
                val chat = read.single { it.opcode == Opcode.MOVE_RESULT_WIDE }
                assertEquals("$name: the chat ID", ask.registerD, (chat as OneRegisterInstruction).registerA)
                assertEquals(name, ask.registerD + 1, ask.registerE)
                // Both read from the same sparse array at the same index.
                val calls = read.filter { it.opcode == Opcode.INVOKE_VIRTUAL }.map { (it as FiveRegisterInstruction).let { c -> c.registerC to c.registerD } }
                assertEquals(name, 2, calls.size)
                assertEquals("$name: the same array and index", calls[0], calls[1])
            }
            val deleteAfter = after.indexOfFirst { it.controlRef() == TIMED_DELETE }
            assertTrue("$name: the deleting's list is asked first", hooks[0] < deleteAfter && deleteAfter < hooks[1])
            assertEquals("$name: the timer's own code stays", before.map(::shape), after.indices.filter { it !in added }.map { shape(after[it]) })

            val stub = context.tgMutableClassDefBy(KEEP_SECRET_TIMED).methods.single { it.origName == "secretDialog" }
            assertEquals(name, listOf(TIMED_IS_ENCRYPTED), stub.controlBody().mapNotNull { it.controlRef() })
        }
    }

    @Test fun `a moved timer leaves the switch out before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val known = context(build).resolveKeepSecretTimed()
            assertNotNull(build.name, known.method)
            val changes = linkedMapOf<String, (BytecodePatchContext) -> Unit>(
                "no timer runnable" to { context ->
                    context.tgMutableClassDefBy(known.method!!.definingClass).methods.removeAll { it.name == "run" }
                },
                "no checkDeletingTask" to { context ->
                    context.tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.removeAll { it.origName == "checkDeletingTask" }
                },
                "no chat kind" to { context ->
                    context.tgMutableClassDefBy(TIMED_DIALOG_OBJECT).methods.removeAll { it.origName == "isEncryptedDialog" }
                },
            )
            for ((change, mutate) in changes) {
                val context = context(build)
                mutate(context)
                val plan = context.resolveKeepSecretTimed()
                assertNotNull("${build.name}: $change", plan.missing)
                assertEquals("${build.name}: $change", null, plan.method)
                val hooked = listOf(MESSAGES_CONTROLLER, known.method!!.definingClass).flatMap { type ->
                    context.tgMutableClassDefBy(type).methods.filter { m -> m.controlBody().any { it.controlRef()?.startsWith(KEEP_SECRET_TIMED) == true } }
                }
                assertEquals("${build.name}: $change hooks nothing", emptyList<Any>(), hooked)
            }
        }
    }

    @Test fun `a secret chat's deletes go over right after they're read, and the rest runs as it was`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = secretContext(build)
            val plan = context.resolveKeepSecretDeletes()
            assertEquals("$name: ${plan.missing}", null, plan.missing)
            val run = plan.method!!
            val before = run.controlBody()
            // Read independently of the patch: the list it starts with, and the lookup by random ID it posts.
            assertEquals(name, Opcode.IGET_OBJECT, before[0].opcode)
            assertEquals(name, SECRET_PENDING, before[0].controlRef())
            val lookups = before.filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.controlRef() }.distinct()
                .mapNotNull { context.tgMutableClassDefByOrNull(it) }
                .filter { type -> type.methods.any { m -> m.name == "run" && m.controlBody().any { it.controlString() == RANDOMS_LOOKUP } } }
            assertEquals("$name: the storage queue's lookup by random ID", 1, lookups.size)

            applyKeepSecretDeletes(plan)

            val after = run.controlBody()
            assertEquals(name, before.size + 1, after.size)
            assertEquals(name, Opcode.INVOKE_STATIC, after[1].opcode)
            assertEquals(name, SECRET_DELETES, after[1].controlRef())
            val call = after[1] as FiveRegisterInstruction
            assertEquals(name, 2, call.registerCount)
            assertEquals("$name: the list just read", (before[0] as TwoRegisterInstruction).registerA, call.registerC)
            assertEquals("$name: and the helper", run.implementation!!.registerCount - 1, call.registerD)
            assertEquals("$name: the rest stays", before.map(::shape), after.filterIndexed { at, _ -> at != 1 }.map(::shape))
        }
    }

    @Test fun `a moved secret chat delete leaves it to Telegram before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val changes = linkedMapOf<String, (BytecodePatchContext) -> Unit>(
                "no processPendingEncMessages" to { context ->
                    context.tgMutableClassDefBy(SECRET_HELPER).methods.removeAll { it.origName == "processPendingEncMessages" }
                },
                "nothing adds a delete to the list" to { context ->
                    context.tgMutableClassDefBy(SECRET_HELPER).methods.removeAll { m -> m.controlBody().any { it.controlRef() == SECRET_DELETE_ACTION } }
                },
                "the list isn't read first" to { context ->
                    context.tgMutableClassDefBy(SECRET_HELPER).methods.single { it.origName == "processPendingEncMessages" }.addInstructions(0, "nop")
                },
            )
            for ((change, mutate) in changes) {
                val context = secretContext(build)
                mutate(context)
                val plan = context.resolveKeepSecretDeletes()
                assertNotNull("${build.name}: $change", plan.missing)
                assertEquals("${build.name}: $change", null, plan.method)
                val hooked = context.tgMutableClassDefBy(SECRET_HELPER).methods
                    .filter { m -> m.controlBody().any { it.controlRef()?.startsWith(KEEP_SECRET_TIMED) == true } }
                assertEquals("${build.name}: $change hooks nothing", emptyList<Any>(), hooked)
            }
        }
    }

    @Test fun `a secret chat the other person deletes asks first, right after its flag is read`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = secretContext(build)
            val plan = context.resolveKeepSecretHistory()
            assertEquals("$name: ${plan.missing}", null, plan.missing)
            val update = plan.method!!
            val before = update.controlBody()
            // Read independently of the patch: the flag's one read, on a discarded chat, and the branch on it.
            val reads = before.indices.filter { before[it].controlRef() == SECRET_HISTORY_DELETED }
            assertEquals(name, 1, reads.size)
            val read = reads.single()
            val flag = (before[read] as TwoRegisterInstruction).registerA
            assertEquals(name, Opcode.IF_EQZ, before[read + 1].opcode)
            assertEquals("$name: the branch is on the flag", flag, (before[read + 1] as OneRegisterInstruction).registerA)
            assertEquals(name, Opcode.INSTANCE_OF, before[read - 2].opcode)
            assertEquals("$name: only for a discarded chat", SECRET_DISCARDED, before[read - 2].controlRef())

            applyKeepSecretHistory(plan)

            val after = update.controlBody()
            assertEquals(name, before.size + 2, after.size)
            assertEquals(name, SECRET_HISTORY_DELETED, after[read].controlRef())
            assertEquals(name, Opcode.INVOKE_STATIC, after[read + 1].opcode)
            assertEquals(name, SECRET_HISTORY, after[read + 1].controlRef())
            val ask = after[read + 1] as FiveRegisterInstruction
            assertEquals("$name: asked with the flag alone", 1, ask.registerCount)
            assertEquals(name, flag, ask.registerC)
            assertEquals(name, Opcode.MOVE_RESULT, after[read + 2].opcode)
            assertEquals("$name: the answer is what's branched on", flag, (after[read + 2] as OneRegisterInstruction).registerA)
            assertEquals("$name: the rest stays", before.map(::shape), after.filterIndexed { at, _ -> at != read + 1 && at != read + 2 }.map(::shape))
        }
    }

    @Test fun `a moved deleted chat flag leaves it to Telegram before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val changes = linkedMapOf<String, (BytecodePatchContext) -> Unit>(
                "no processUpdateEncryption" to { context ->
                    context.tgMutableClassDefBy(SECRET_HELPER).methods.removeAll { it.origName == "processUpdateEncryption" }
                },
                "the flag isn't branched on right away" to { context ->
                    val update = context.tgMutableClassDefBy(SECRET_HELPER).methods.single { it.origName == "processUpdateEncryption" }
                    update.addInstructions(update.controlBody().indexOfFirst { it.controlRef() == SECRET_HISTORY_DELETED } + 1, "nop")
                },
            )
            for ((change, mutate) in changes) {
                val context = secretContext(build)
                mutate(context)
                val plan = context.resolveKeepSecretHistory()
                assertNotNull("${build.name}: $change", plan.missing)
                assertEquals("${build.name}: $change", null, plan.method)
                val hooked = context.tgMutableClassDefBy(SECRET_HELPER).methods
                    .filter { m -> m.controlBody().any { it.controlRef()?.startsWith(KEEP_SECRET_TIMED) == true } }
                assertEquals("${build.name}: $change hooks nothing", emptyList<Any>(), hooked)
            }
        }
    }

    @Test fun `a secret chat history the other person clears asks first, and a yes goes straight to the return`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = secretContext(build)
            val plan = context.resolveKeepSecretCleared()
            assertEquals("$name: ${plan.missing}", null, plan.missing)
            val decrypted = plan.method!!
            val before = decrypted.controlBody()
            // Read independently of the patch: the one check for a cleared history, and its arm.
            val checks = before.indices.filter { before[it].opcode == Opcode.INSTANCE_OF && before[it].controlRef() == SECRET_FLUSH_ACTION }
            assertEquals(name, 1, checks.size)
            val arm = checks.single() + 2
            val armShape = listOf(Opcode.IGET, Opcode.INT_TO_LONG, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_WIDE, Opcode.NEW_INSTANCE,
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_STATIC, Opcode.RETURN_OBJECT)
            assertEquals(name, armShape, before.subList(arm, arm + armShape.size).map { it.opcode })
            assertEquals(name, SECRET_DIALOG_ID, before[arm + 2].controlRef())
            assertEquals(name, SECRET_ON_UI, before[arm + 6].controlRef())
            val built = before[arm + 5] as FiveRegisterInstruction
            val made = before[arm + 4]
            val back = before[arm + 7]
            assertEquals(name, arm + 4, plan.at)

            applyKeepSecretCleared(plan)

            val after = decrypted.controlBody()
            assertEquals(name, before.size + 3, after.size)
            val ask = after[arm + 4] as FiveRegisterInstruction
            assertEquals(name, Opcode.INVOKE_STATIC, ask.opcode)
            assertEquals(name, SECRET_CLEARED, after[arm + 4].controlRef())
            assertEquals("$name: asked with the helper and the chat's dialog ID", listOf(built.registerD, built.registerE, built.registerE + 1),
                after[arm + 4].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, after[arm + 5].opcode)
            val answer = (after[arm + 5] as OneRegisterInstruction).registerA
            assertEquals("$name: the answer goes in the register the emptying is about to take", (made as OneRegisterInstruction).registerA, answer)
            assertEquals(name, Opcode.IF_NEZ, after[arm + 6].opcode)
            assertEquals(name, answer, (after[arm + 6] as OneRegisterInstruction).registerA)
            val target = (decrypted.implementation!!.instructions.toList()[arm + 6] as BuilderOffsetInstruction).target.location
            assertEquals("$name: a yes lands on the return", arm + 10, target.index)
            assertEquals(name, shape(back), shape(after[arm + 10]))
            assertEquals("$name: the rest stays", before.map(::shape), after.filterIndexed { at, _ -> at !in arm + 4..arm + 6 }.map(::shape))
        }
    }

    @Test fun `a moved cleared history leaves it to Telegram before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val changes = linkedMapOf<String, (BytecodePatchContext) -> Unit>(
                "no processDecryptedObject" to { context ->
                    context.tgMutableClassDefBy(SECRET_HELPER).methods.removeAll { m -> m.clearsHistory() }
                },
                "the emptying isn't posted right after it's built" to { context ->
                    val decrypted = context.tgMutableClassDefBy(SECRET_HELPER).methods.single { m -> m.clearsHistory() }
                    val check = decrypted.controlBody().indexOfFirst { it.opcode == Opcode.INSTANCE_OF && it.controlRef() == SECRET_FLUSH_ACTION }
                    val made = decrypted.controlBody().drop(check).indexOfFirst { it.opcode == Opcode.NEW_INSTANCE } + check
                    decrypted.addInstructions(made + 2, "nop")
                },
            )
            for ((change, mutate) in changes) {
                val context = secretContext(build)
                mutate(context)
                val plan = context.resolveKeepSecretCleared()
                assertNotNull("${build.name}: $change", plan.missing)
                assertEquals("${build.name}: $change", null, plan.method)
                val hooked = context.tgMutableClassDefBy(SECRET_HELPER).methods
                    .filter { m -> m.controlBody().any { it.controlRef()?.startsWith(KEEP_SECRET_TIMED) == true } }
                assertEquals("${build.name}: $change hooks nothing", emptyList<Any>(), hooked)
            }
        }
    }

    /** SecretChatHelper and what processPendingEncMessages posts, read independently of the patch. */
    private fun secretContext(build: File): BytecodePatchContext {
        val helper = FixtureDex.classes(build, setOf(SECRET_HELPER))
        assertEquals("${build.name}: SecretChatHelper", setOf(SECRET_HELPER), helper.keys)
        val made = helper.getValue(SECRET_HELPER).methods.filter { it.origName == "processPendingEncMessages" }
            .flatMap { it.implementation?.instructions?.toList() ?: emptyList() }
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }.toSet()
        val posted = FixtureDex.classes(build, made).values.map(ImmutableClassDef::of)
        assertEquals("${build.name}: the main thread's marking and the storage queue's deleting", 2, posted.size)
        return PatchContexts.of(ExtensionDex.classes() + helper.values + posted)
    }

    private fun context(build: File): BytecodePatchContext {
        val types = setOf(MESSAGES_CONTROLLER, TIMED_DIALOG_OBJECT)
        val telegram = FixtureDex.classes(build, types)
        assertEquals("${build.name}: every class the switch reads", types, telegram.keys)
        val controller = telegram.getValue(MESSAGES_CONTROLLER)
        val made = controller.methods.filter { it.origName == "checkDeletingTask" }
            .flatMap { it.implementation?.instructions?.toList() ?: emptyList() }
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }.toSet() - controller.type
        val runnables = FixtureDex.classes(build, made).values.map(ImmutableClassDef::of)
        assertTrue("${build.name}: what checkDeletingTask builds", runnables.isNotEmpty())
        return PatchContexts.of(ExtensionDex.classes() + telegram.values + runnables)
    }
}
