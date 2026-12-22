/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.feed.holdrepost

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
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
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hold to repost on each declared build: the repost button's one hold, found by the strings its
 * handler logs, hands its handler, kind, id and flags to the extension first thing and returns when
 * the extension takes it, and the stubs the extension calls build the repost menu's model with the
 * factory the menu builds, run the model's repost, and open the menu through the handler's tap.
 */
class HoldToRepostFixtureTest {
    @Test
    fun `each declared build asks the extension first thing in the repost button's hold`() {
        val entry = ExtensionDex.classDef(HOLD_TO_REPOST).methods.single { it.name == "hold" }
        assertTrue(AccessFlags.STATIC.isSet(entry.accessFlags) && AccessFlags.PUBLIC.isSet(entry.accessFlags))
        assertEquals(HOLD, entry.signature())

        val builds = Fixtures.declaredBuilds()
        assertEquals("one build of each declared version and ABI", AppCompatibilities.THREADS_TARGET_VERSION_CODES.size, builds.size)
        for (build in builds) {
            val where = build.name
            val strings = listOf(REPOST_BUTTON_TAP, REPOST_MENU_TAP, REPOST_MENU_ROW)
            val holders = FixtureDex.classesWhere(build, { true }) { method -> strings.any { method.loads(it) } }

            // Read apart from the patch: one method logs the button's tap. In its class, one method
            // takes the tap's kind, three Strings and two booleans and logs a quote: the hold, which
            // nothing branches back into and which has locals for the call to borrow.
            val taps = holders.flatMap { it.methods }.filter { it.loads(REPOST_BUTTON_TAP) }
            assertEquals("$where: methods logging $REPOST_BUTTON_TAP", 1, taps.size)
            val tap = taps.single()
            val handler = holders.single { it.type == tap.definingClass }
            val holds = handler.methods.filter {
                it.loads(QUOTE) && it.returnType == "V" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf(tap.parameterTypes[0].toString(), STRING, STRING, STRING, "Z", "Z")
            }
            assertEquals("$where: holds in ${handler.type}", 1, holds.size)
            val stock = holds.single()
            val stockBody = stock.body()
            val addresses = stockBody.runningFold(0) { at, instruction -> at + instruction.codeUnits }
            assertTrue(where, stockBody.indices.none { (stockBody[it] as? OffsetInstruction)?.let { jump -> addresses[it] + jump.codeOffset == 0 } == true })
            // The hold is one method of its own, not siblings Redex merged behind a switch or an
            // instance-of, so returning from it early returns from nothing else.
            val dispatch = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.INSTANCE_OF)
            assertTrue("$where: ${stock.signature()} dispatches", stockBody.none { it.opcode in dispatch })
            val locals = stock.implementation!!.registerCount - 7
            assertTrue("$where: ${stock.signature()} has $locals locals", locals >= 5)

            // One class logs a tap on the menu's Repost row: the menu's model. The menu's function
            // builds one class whose method taking nothing makes that model: the factory.
            val models = holders.filter { holder -> holder.methods.any { it.loads(REPOST_MENU_TAP) } }
            assertEquals("$where: classes logging $REPOST_MENU_TAP", 1, models.size)
            val model = models.single().type
            val sheets = holders.flatMap { it.methods }.filter { it.loads(REPOST_MENU_ROW) }
            val built = sheets.flatMap { sheet -> sheet.body().mapNotNull { it.takeIf { it.opcode == Opcode.NEW_INSTANCE }?.getReference<TypeReference>()?.type } }.toSet()
            val newed = FixtureDex.classes(build, built)
            val factories = newed.values.filter { factory -> factory.methods.any { it.makes(model) } }
            assertEquals("$where: factories the repost menu builds", 1, factories.size)
            val factory = factories.single()
            val create = factory.methods.single { it.makes(model) }
            // 459 copies the new object into a range before its constructor runs, so the constructor
            // is the first <init> call on the register the allocation filled or a copy still holding it.
            val inits = sheets.flatMap { sheet ->
                val body = sheet.body()
                body.indices.filter { body[it].opcode == Opcode.NEW_INSTANCE && body[it].getReference<TypeReference>()?.type == factory.type }
                    .map { at -> body.constructorOf(at).getReference<MethodReference>()!!.signature() }
            }.distinct()
            assertEquals("$where: the factory's constructor call", 1, inits.size)
            val reposts = models.single().methods.filter { method ->
                AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.map { it.toString() } == listOf(model) &&
                    method.body().any { it.getReference<MethodReference>()?.definingClass == POST_REPOSITORY }
            }
            assertEquals("$where: the model's repost", 1, reposts.size)
            // The factory picks the menu's repost row with one static of the model's, handed a value
            // and a list: it adds Remove for a post you've reposted, Repost, or Repost greyed out.
            val rowCalls = create.body().mapNotNull { instruction ->
                instruction.getReference<MethodReference>()?.takeIf {
                    instruction.opcode == Opcode.INVOKE_STATIC && it.definingClass == model && it.returnType == "V" &&
                        it.parameterTypes.size == 2 && it.parameterTypes[1].toString() == "Ljava/util/List;"
                }?.signature()
            }.distinct()
            assertEquals("$where: the factory's repost row choice", 1, rowCalls.size)
            val rowChoice = models.single().methods.single { it.signature() == rowCalls.single() }
            val rowTypes = rowChoice.body().mapNotNull {
                it.takeIf { it.opcode == Opcode.SGET_OBJECT }?.getReference<FieldReference>()?.takeIf { field -> field.definingClass == field.type }?.type
            }.distinct()
            assertEquals("$where: the row enums ${rowChoice.signature()} adds", 1, rowTypes.size)
            val rowEnum = FixtureDex.classes(build, rowTypes.toSet()).values.single()
            assertEquals(where, "Ljava/lang/Enum;", rowEnum.superclass)
            val rowNames = rowEnum.methods.single { it.name == "<clinit>" }.body().mapNotNull { it.getReference<StringReference>()?.string }
            assertTrue("$where: $rowNames", rowNames.containsAll(listOf("REPOST", "REMOVE", "REPOST_DISABLED")))

            val held = holders.map { it.type }.toSet()
            val context = PatchContexts.of(ExtensionDex.classes() + holders + newed.values.filter { it.type !in held } + rowEnum)
            assertEquals(where, 0, status(context))
            holdToRepostPatch.execute(context)
            assertEquals(where, 1, status(context))

            // The hold: this, the kind, the id, whether Threads quotes and the permalink flag, copied
            // into v0 to v4 and handed to the extension, which answers in v0. True returns.
            val patched = context.mutableClassDefBy(stock.definingClass).methods.single { it.signature() == stock.signature() }
            val body = patched.body()
            assertEquals(where, stock.implementation!!.registerCount, patched.implementation!!.registerCount)
            val copied = listOf(0, 1, 2, 5, 6).map { locals + it }
            body.take(5).forEachIndexed { at, move ->
                assertEquals(where, if (at < 3) Opcode.MOVE_OBJECT_FROM16 else Opcode.MOVE_FROM16, move.opcode)
                assertEquals(where, at, (move as TwoRegisterInstruction).registerA)
                assertEquals(where, copied[at], move.registerB)
            }
            assertEquals(where, Opcode.INVOKE_STATIC, body[5].opcode)
            assertEquals(where, HOLD, body[5].getReference<MethodReference>()!!.signature())
            assertEquals(where, listOf(0, 1, 2, 3, 4), (body[5] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG) })
            assertEquals(where, Opcode.MOVE_RESULT, body[6].opcode)
            assertEquals(where, 0, (body[6] as OneRegisterInstruction).registerA)
            assertEquals(where, Opcode.IF_EQZ, body[7].opcode)
            assertEquals(where, Opcode.RETURN_VOID, body[8].opcode)
            // The branch lands on Threads' own first instruction, and the rest is Threads' own.
            val patchedAddresses = body.runningFold(0) { at, instruction -> at + instruction.codeUnits }
            assertEquals(where, patchedAddresses[9], patchedAddresses[7] + (body[7] as OffsetInstruction).codeOffset)
            assertEquals(where, stockBody.kinds(), body.drop(9).kinds())

            // The stubs: the menu opens through the handler's tap, with the eleven registers it takes,
            // and no repost snapshot, which the tap only logs its event from.
            val openMenu = context.stub("openMenu")
            val call = openMenu.single { it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
            assertEquals(where, tap.signature(), call.getReference<MethodReference>()!!.signature())
            assertEquals(where, 11, (call as RegisterRangeInstruction).registerCount)
            val snapshot = call.startRegister + 2
            val snapshotWrite = openMenu.subList(0, openMenu.indexOf(call)).last { (it as? OneRegisterInstruction)?.registerA == snapshot }
            assertEquals(where, Opcode.CONST_4, snapshotWrite.opcode)
            assertEquals(where, 0, (snapshotWrite as NarrowLiteralInstruction).narrowLiteral)
            // The model is the factory's, built as the menu builds it, and asked by its own method.
            val model0 = context.stub("repostMenuModel")
            val idRegister = context.mutableClassDefBy(HOLD_TO_REPOST).methods.single { it.name == "repostMenuModel" }
                .implementation!!.registerCount - 1
            assertEquals(where, factory.type, model0.single { it.opcode == Opcode.NEW_INSTANCE }.getReference<TypeReference>()!!.type)
            val construct = model0.single { it.getReference<MethodReference>()?.name == "<init>" }
            assertEquals(where, inits.single(), construct.getReference<MethodReference>()!!.signature())
            assertEquals(where, create.signature(), model0.single { it.opcode == Opcode.INVOKE_VIRTUAL }.getReference<MethodReference>()!!.signature())
            // The id, the session and the module reach three of the factory's fields: through 458 the
            // stub stored them after a constructor taking nothing, and 459's constructor takes them,
            // its other arguments null or false.
            val filled = factoryFields(factory, construct, model0)
            assertEquals(where, setOf(factory.type), filled.map { it.first.definingClass }.toSet())
            assertEquals(where, 3, filled.map { it.first.name }.distinct().size)
            assertEquals(where, STRING, filled.single { it.second == idRegister }.first.type)
            assertEquals(where, USER_SESSION, filled.single { it.second == 0 }.first.type)
            // The repost is the model's own, and the reads are of the model and its post.
            assertEquals(where, reposts.single().signature(),
                context.stub("repostWith").single { it.opcode == Opcode.INVOKE_STATIC }.getReference<MethodReference>()!!.signature())
            val postField = context.stub("post").single { it.opcode == Opcode.IGET_OBJECT }.getReference<FieldReference>()!!
            assertEquals(where, model, postField.definingClass)
            val asksFirst = context.stub("asksFirst").single { it.opcode == Opcode.IGET_BOOLEAN }.getReference<FieldReference>()!!
            assertEquals(where, model, asksFirst.definingClass)

            // #39: the repost row is the factory's own choice, run on the model's post and a new list
            // the stub answers, never a Boolean read off the post (459's first retarget read the flag
            // that picks Markup, true on posts nobody reposted, so every hold opened the menu).
            val rows = context.stub("repostRows")
            assertEquals(where, Opcode.CHECK_CAST, rows.first().opcode)
            assertEquals(where, postField.type, rows.first().getReference<TypeReference>()!!.type)
            val choice = rows.single { it.opcode == Opcode.INVOKE_STATIC && it.getReference<MethodReference>()!!.definingClass == model }
            assertEquals(where, rowCalls.single(), choice.getReference<MethodReference>()!!.signature())
            val list = (choice as FiveRegisterInstruction).registerD
            val made = rows.filter { it.opcode == Opcode.NEW_INSTANCE }.associate { (it as OneRegisterInstruction).registerA to it.getReference<TypeReference>()!!.type }
            assertEquals(where, "Ljava/util/ArrayList;", made[list])
            assertEquals(where, rowChoice.parameterTypes[0].toString(), made[choice.registerC])
            assertEquals(where, Opcode.RETURN_OBJECT, rows.last().opcode)
            assertEquals(where, list, (rows.last() as OneRegisterInstruction).registerA)
            assertTrue(where, rows.none { it.getReference<MethodReference>()?.returnType == "Ljava/lang/Boolean;" })
        }
    }

    /**
     * The stubs open the menu without a repost snapshot, so a tap that reads the snapshot on the way
     * to the menu even when it has none is refused before anything changes.
     */
    @Test
    fun `a tap that reads its repost snapshot without one is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val classes = classes(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val tap = classes.flatMap { it.methods }.single { it.loads(REPOST_BUTTON_TAP) }
            val mutable = context.mutableClassDefBy(tap.definingClass).methods.single { it.signature() == tap.signature() }
            // The parameters sit last: this, the kind, then the snapshot.
            val words = mutable.parameterTypes.sumOf { type -> if (type.toString() == "J" || type.toString() == "D") 2 else 1 }
            val snapshot = mutable.implementation!!.registerCount - words - 1 + 2
            mutable.addInstructions(0, "invoke-virtual/range { v$snapshot .. v$snapshot }, Ljava/lang/Object;->hashCode()I")
            val refused = assertThrows(where, PatchException::class.java) { holdToRepostPatch.execute(context) }
            assertTrue(refused.message, refused.message!!.contains("doesn't branch past its own work when it has no repost snapshot"))
            assertEquals(where, 0, status(context))
        }
    }

    /** The classes logging the tap, the menu's Repost tap or its row, and what the menu's function builds. */
    private fun classes(build: File): List<ClassDef> {
        val strings = listOf(REPOST_BUTTON_TAP, REPOST_MENU_TAP, REPOST_MENU_ROW)
        val holders = FixtureDex.classesWhere(build, { true }) { method -> strings.any { method.loads(it) } }
        val built = holders.flatMap { it.methods }.filter { it.loads(REPOST_MENU_ROW) }.flatMap { sheet ->
            sheet.body().mapNotNull { it.takeIf { it.opcode == Opcode.NEW_INSTANCE }?.getReference<TypeReference>()?.type }
        }.toSet()
        val held = holders.map { it.type }.toSet()
        return holders + FixtureDex.classes(build, built).values.filter { it.type !in held }
    }

    private fun Method.loads(value: String): Boolean =
        implementation?.instructions?.any { it.getReference<StringReference>()?.string == value } == true

    private fun Method.makes(model: String): Boolean =
        !AccessFlags.STATIC.isSet(accessFlags) && parameterTypes.isEmpty() &&
            implementation?.instructions?.any { it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == model } == true

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    /** Whether this calls a constructor on the object in one of [registers]. */
    private fun Instruction.constructs(registers: Set<Int>): Boolean {
        if (getReference<MethodReference>()?.name != "<init>") return false
        return when (opcode) {
            Opcode.INVOKE_DIRECT -> (this as FiveRegisterInstruction).registerC in registers
            Opcode.INVOKE_DIRECT_RANGE -> (this as RegisterRangeInstruction).startRegister in registers
            else -> false
        }
    }

    /** The constructor call on the object the `new-instance` at [at] makes, read down through its copies. */
    private fun List<Instruction>.constructorOf(at: Int): Instruction {
        val made = mutableSetOf((this[at] as OneRegisterInstruction).registerA)
        for (next in drop(at + 1)) {
            if (next.constructs(made)) return next
            val written = (next as? OneRegisterInstruction)?.registerA?.takeIf { next.opcode.setsRegister() } ?: continue
            val copied = next.opcode in OBJECT_MOVES && (next as TwoRegisterInstruction).registerB in made
            if (copied) made += written else made -= written
        }
        throw AssertionError("no constructor call on the object made at $at")
    }

    /**
     * The factory's fields [stub] fills, each with the register its value came from: what it stores
     * itself, or what it hands [construct] where the factory's constructor keeps that parameter in
     * a field. Every other argument is a null or a false.
     */
    private fun factoryFields(factory: ClassDef, construct: Instruction, stub: List<Instruction>): List<Pair<FieldReference, Int>> {
        val init = construct.getReference<MethodReference>()!!
        if (init.parameterTypes.isEmpty()) {
            return stub.filter { it.opcode == Opcode.IPUT_OBJECT }.map { it.getReference<FieldReference>()!! to (it as TwoRegisterInstruction).registerA }
        }
        val constructor = factory.methods.single { it.signature() == init.signature() }
        val words = init.parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
        val first = constructor.implementation!!.registerCount - words.sum()
        val before = stub.subList(0, stub.indexOf(construct))
        return init.parameterTypes.indices.mapNotNull { index ->
            val register = (construct as RegisterRangeInstruction).startRegister + 1 + words.take(index).sum()
            val load = before.last { (it as? OneRegisterInstruction)?.registerA == register }
            if (load.opcode != Opcode.MOVE_OBJECT_FROM16) {
                assertTrue("argument $index is ${load.opcode}", (load as? NarrowLiteralInstruction)?.narrowLiteral == 0)
                return@mapNotNull null
            }
            val parameter = first + words.take(index).sum()
            val store = constructor.body().single { it.opcode in FIELD_STORES && (it as TwoRegisterInstruction).registerA == parameter }
            store.getReference<FieldReference>()!! to (load as TwoRegisterInstruction).registerB
        }
    }

    private fun BytecodePatchContext.stub(name: String): List<Instruction> =
        mutableClassDefBy(HOLD_TO_REPOST).methods.single { it.name == name }.body()

    // Alignment nops move with the insert, and a goto pushed out of reach comes back wider.
    private fun List<Instruction>.kinds(): List<Opcode> = map { it.opcode }.filter { it != Opcode.NOP }.map {
        when (it) {
            Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
            else -> it
        }
    }

    private fun MethodReference.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "holdToRepost" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        const val STRING = "Ljava/lang/String;"
        val OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
        val FIELD_STORES = setOf(
            Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_BYTE, Opcode.IPUT_CHAR, Opcode.IPUT_SHORT,
        )
    }
}
