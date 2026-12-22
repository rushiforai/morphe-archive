/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/**
 * Hide tips and tooltips (#48): the store that keeps the experiences Pinterest's server hands out,
 * and the code that shows one, in each declared APK.
 */
@Category(FixtureTests::class)
class TipsFixtureTest {
    @Test
    fun `each declared APK hands every model the store answers to the extension and asks before it shows one`() {
        for (build in Fixtures.declaredBuilds()) {
            val found = read(build)
            val context = PatchContexts.of(ExtensionDex.classes() + found.classes)
            context.asCurrent { educationTips() }
            assertEquals("${build.name}: tips", 1, flag(context, "tips"))

            // The stubs read each int field through the enum the router compares it with.
            val names = listOf("experienceName" to found.experience, "displayName" to found.display)
            for ((stub, source) in names) {
                val (field, enum) = source
                val body = stubBody(context, stub)
                assertEquals("${build.name}: $stub", STUB_OPCODES, body.map { it.opcode })
                assertEquals("${build.name}: $stub checks the model", found.model, reference(body[0]))
                assertEquals("${build.name}: $stub casts the model", found.model, reference(body[2]))
                assertEquals("${build.name}: $stub reads its field", field, reference(body[3]))
                assertEquals("${build.name}: $stub asks its enum", "$enum->findByValue(I)$enum", reference(body[4]))
                assertEquals("${build.name}: $stub reads the name", "Ljava/lang/Enum;->name()Ljava/lang/String;", reference(body[7]))
                assertEquals("${build.name}: $stub has nothing when it's not a model", Opcode.CONST_4, body[10].opcode)
                assertEquals(build.name, 0, (body[10] as NarrowLiteralInstruction).narrowLiteral)
                for (skip in listOf(1, 6)) {
                    assertTrue("${build.name}: $stub's skip $skip lands on its null", (body[skip] as BuilderOffsetInstruction).target.location.instruction === body[10])
                }
            }

            // The store's lookup and take hand what they answer to the extension, cast back to the model.
            for (store in listOf(found.getter, found.remover)) {
                val clean = store.instructions()
                val cleanReturn = clean.indices.single { clean[it].opcode == Opcode.RETURN_OBJECT }
                val register = (clean[cleanReturn] as OneRegisterInstruction).registerA
                val toReturn = branchesTo(clean, cleanReturn)
                val body = patched(context, store)
                val at = body.indices.single { reference(body[it]) == TIP_KEPT_HOOK }
                assertEquals("${build.name}: ${store.name}'s hook sits where its return was", cleanReturn, at)
                val ask = body[at] as RegisterRangeInstruction
                assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, body[at].opcode)
                assertEquals("${build.name}: ${store.name} hands over what it returns", listOf(register, 1), listOf(ask.startRegister, ask.registerCount))
                assertEquals(build.name, Opcode.MOVE_RESULT_OBJECT, body[at + 1].opcode)
                assertEquals(build.name, register, (body[at + 1] as OneRegisterInstruction).registerA)
                assertEquals(build.name, Opcode.CHECK_CAST, body[at + 2].opcode)
                assertEquals(build.name, register, (body[at + 2] as OneRegisterInstruction).registerA)
                assertEquals("${build.name}: the answer is the model again", found.model, reference(body[at + 2]))
                assertEquals(build.name, Opcode.RETURN_OBJECT, body[at + 3].opcode)
                assertEquals(build.name, register, (body[at + 3] as OneRegisterInstruction).registerA)
                assertEquals(build.name, 1, body.count { it.opcode == Opcode.RETURN_OBJECT })
                val branches = body.filterIsInstance<BuilderOffsetInstruction>()
                assertEquals("${build.name}: nothing skips the hook", emptyList<Instruction>(),
                    branches.filter { branch -> (at + 1..at + 3).any { branch.target.location.instruction === body[it] } })
                for (n in toReturn) {
                    assertTrue("${build.name}: ${store.name}'s branch $n lands on the hook", branches[n].target.location.instruction === body[at])
                }
                assertEquals("${build.name}: ${store.name} is otherwise Pinterest's", clean.map { kind(it.opcode) },
                    (body.take(at) + body.drop(at + 3)).map { kind(it.opcode) })
            }

            // The code that shows an experience asks about the model first and returns nothing for a tip.
            val clean = found.router.instructions()
            val body = patched(context, found.router)
            val model = found.router.implementation!!.registerCount - width(found.router) + 2
            assertTrue("${build.name}: v0 is a local", found.router.implementation!!.registerCount - width(found.router) >= 1)
            val ask = body[0] as RegisterRangeInstruction
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, body[0].opcode)
            assertEquals(build.name, TIP_DECLINE_HOOK, reference(body[0]))
            assertEquals("${build.name}: the hook takes the model", listOf(model, 1), listOf(ask.startRegister, ask.registerCount))
            assertEquals(build.name, Opcode.MOVE_RESULT, body[1].opcode)
            assertEquals(build.name, 0, (body[1] as OneRegisterInstruction).registerA)
            assertEquals(build.name, Opcode.IF_EQZ, body[2].opcode)
            assertEquals(build.name, 0, (body[2] as OneRegisterInstruction).registerA)
            assertTrue("${build.name}: no goes on to Pinterest's first instruction",
                (body[2] as BuilderOffsetInstruction).target.location.instruction === body[5])
            assertEquals(build.name, Opcode.CONST_4, body[3].opcode)
            assertEquals(build.name, listOf(0, 0), listOf((body[3] as OneRegisterInstruction).registerA, (body[3] as NarrowLiteralInstruction).narrowLiteral))
            assertEquals(build.name, Opcode.RETURN_OBJECT, body[4].opcode)
            assertEquals(build.name, 0, (body[4] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: the router is otherwise Pinterest's", clean.map { kind(it.opcode) }, body.drop(5).map { kind(it.opcode) })
        }
    }

    /** The tip from the report and the invite pop-up after a save are values of the enum the stub reads. */
    @Test
    fun `each declared APK names the Save button hint and the invite pop-up in the enum the stub reads`() {
        for (build in Fixtures.declaredBuilds()) {
            val found = read(build)
            val enum = found.classes.single { it.type == found.experience.second }
            val names = enum.fields.map { it.name }.toSet()
            for (name in listOf(SAVE_HINT, SAVE_INVITE)) assertTrue("${build.name}: ${enum.type} has $name", name in names)
            val shown = found.classes.single { it.type == found.display.second }.fields.map { it.name }
            assertTrue("${build.name}: how it's shown has TOOLTIP", "TOOLTIP" in shown)
        }
        val tips = ExtensionDex.classDef(EDUCATION_TIPS)
        for (hook in listOf(TIP_KEPT_HOOK, TIP_DECLINE_HOOK)) {
            assertTrue("the extension has $hook", tips.methods.any { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == hook && AccessFlags.STATIC.isSet(it.accessFlags) })
        }
    }

    /**
     * Hide Save button hint rides on the same two hooks and turns down one experience by its name,
     * so its switch is there only where the enum the name stub reads has that name.
     */
    @Test
    fun `each declared APK turns on the Save button hint switch, anchored on the save-for-later experience`() {
        for (build in Fixtures.declaredBuilds()) {
            val found = read(build)
            val context = PatchContexts.of(ExtensionDex.classes() + found.classes)
            context.asCurrent { educationTips() }
            assertEquals("${build.name}: tips", 1, flag(context, "tips"))
            assertEquals("${build.name}: saveButtonHint", 1, flag(context, "saveButtonHint"))
            val enum = found.experience.second
            assertEquals("${build.name}: the name stub reads the enum that has the hint", "$enum->findByValue(I)$enum",
                reference(stubBody(context, "experienceName")[4]))
            assertTrue("${build.name}: $enum has $SAVE_HINT", found.classes.single { it.type == enum }.fields.any { it.name == SAVE_HINT })
        }
    }

    @Test
    fun `an experience list without the save-for-later hint keeps tips and leaves the hint switch out`() {
        val build = Fixtures.declaredBuilds().last()
        val found = read(build)
        val classes = found.classes.map { owner -> if (owner.type != found.experience.second) owner else
            ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields.filterNot { it.name == SAVE_HINT }, owner.methods) }
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        context.asCurrent { educationTips() }
        assertEquals("tips stays", 1, flag(context, "tips"))
        assertEquals("no Save button hint switch", 0, flag(context, "saveButtonHint"))
        assertEquals("the router is still asked first", TIP_DECLINE_HOOK, reference(patched(context, found.router)[0]))
    }

    @Test
    fun `a missing router, store, status stub or name stub refuses with everything untouched`() {
        val build = Fixtures.declaredBuilds().last()
        val found = read(build)
        val extension = ExtensionDex.classes()
        fun without(type: String, name: String) = extension.map { owner -> if (owner.type != type) owner else
            ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.name == name }) }
        val cases = linkedMapOf(
            "missing router" to (extension + found.classes.filter { it.type != found.router.definingClass } to "the code that shows an experience"),
            "missing store" to (extension + found.classes.filter { it.type != found.getter.definingClass } to "the store's lookup by spot"),
            "missing tips stub" to (without(SETTINGS_STATUS, "tips") + found.classes to "tips"),
            "missing saveButtonHint stub" to (without(SETTINGS_STATUS, "saveButtonHint") + found.classes to "saveButtonHint"),
            "missing experienceName stub" to (without(EDUCATION_TIPS, "experienceName") + found.classes to "experienceName"),
            "missing displayName stub" to (without(EDUCATION_TIPS, "displayName") + found.classes to "displayName"),
        )
        for ((reason, case) in cases) {
            val (input, message) = case
            val context = PatchContexts.of(input)
            val thrown = assertThrows(reason, PatchException::class.java) { context.asCurrent { educationTips() } }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(message))
            if (context.mutableClassDefBy(SETTINGS_STATUS).methods.any { it.name == "tips" }) {
                assertEquals("$reason left tips set", 0, flag(context, "tips"))
            }
            for (method in listOf(found.router, found.getter, found.remover)) {
                if (input.none { it.type == method.definingClass }) continue
                assertEquals("$reason changed ${method.name}", method.instructions().map { it.opcode }, patched(context, method).map { it.opcode })
            }
            for (stub in listOf("experienceName", "displayName")) {
                val stock = ExtensionDex.classDef(EDUCATION_TIPS).methods.single { it.name == stub }.instructions().map { it.opcode }
                val now = context.mutableClassDefBy(EDUCATION_TIPS).methods.singleOrNull { it.name == stub } ?: continue
                assertEquals("$reason wrote $stub", stock, now.instructions().map { it.opcode })
            }
        }
    }

    /** What the tests need from one build, found by shape: the classes, the three methods and the two fields with their enums. */
    private class Found(
        val classes: List<ClassDef>,
        val router: Method,
        val getter: Method,
        val remover: Method,
        val model: String,
        val experience: Pair<String, String>,
        val display: Pair<String, String>,
    )

    private fun read(build: File): Found {
        val shows = FixtureDex.classesWhere(build, { dex -> dex.methodSection.any { it.name == INFLATE } }) { method ->
            method.calls().any { it.name == INFLATE && it.returnType == "V" && it.parameterTypes.isEmpty() }
        }
        val router = shows.flatMap { it.methods }.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size >= 3 &&
                method.parameterTypes[0].toString() == "Ljava/lang/String;" && method.calls().any { it.name == INFLATE }
        }.singleOrNull() ?: error("${build.name}: no single router")
        val model = router.parameterTypes[1].toString()
        val spot = router.parameterTypes[2].toString()

        // Each int field of the model the router reads, with the enum whose value it's compared with next.
        val code = router.instructions()
        val reads = code.indices.mapNotNull { at ->
            val field = reference(code[at])
            val next = code.getOrNull(at + 1) ?: return@mapNotNull null
            val constant = (next as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapNotNull null
            if (code[at].opcode != Opcode.IGET || !field.startsWith("$model->") || !field.endsWith(":I") ||
                next.opcode != Opcode.SGET_OBJECT || constant.type != constant.definingClass
            ) return@mapNotNull null
            field to constant.type
        }.distinct()
        val enums = FixtureDex.classes(build, reads.map { it.second }.toSet())
        val experience = reads.single { enums[it.second]?.fields?.any { field -> field.name == SAVE_HINT } == true }
        val display = reads.single { enums[it.second]?.fields?.map { field -> field.name }?.containsAll(listOf("TOOLTIP", "GUIDE", "NUX")) == true }

        val stores = FixtureDex.classesWhere(build, { dex -> dex.methodSection.any { it.returnType == model && it.parameterTypes.map(CharSequence::toString) == listOf(spot) } }) { method ->
            storeShaped(method, model, spot) && method.calls().any { it.definingClass == HASH_MAP_TYPE }
        }
        val store = stores.singleOrNull() ?: error("${build.name}: ${stores.size} stores")
        fun take(name: String) = store.methods.single { storeShaped(it, model, spot) && it.calls().filter { call -> call.definingClass == HASH_MAP_TYPE }.map { call -> call.name } == listOf(name) }
        val classes = (shows + store + enums.values).distinctBy { it.type }
        return Found(classes, router, take("get"), take("remove"), model, experience, display)
    }

    private fun storeShaped(method: Method, model: String, spot: String) =
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == model &&
            method.parameterTypes.map(CharSequence::toString) == listOf(spot)

    /** The places, among a body's branches, of the ones that land on instruction [target]. */
    private fun branchesTo(code: List<Instruction>, target: Int): List<Int> {
        val addresses = code.runningFold(0) { address, instruction -> address + instruction.codeUnits }
        val branches = code.indices.filter { code[it] is OffsetInstruction }
        return branches.indices.filter { n ->
            addresses[branches[n]] + (code[branches[n]] as OffsetInstruction).codeOffset == addresses[target]
        }
    }

    /** Registers the parameters take, this included. */
    private fun width(method: Method) = 1 + method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }

    private fun reference(instruction: Instruction) = (instruction as? ReferenceInstruction)?.reference?.toString().orEmpty()

    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode

    private fun stubBody(context: TestPatchContext, name: String) =
        context.mutableClassDefBy(EDUCATION_TIPS).methods.single { it.name == name }.instructions()

    private fun flag(context: TestPatchContext, name: String) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun patched(context: TestPatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single {
            it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
        }.instructions()

    private companion object {
        const val INFLATE = "inflateEducationContainer"
        const val HASH_MAP_TYPE = "Ljava/util/HashMap;"
        /** The Save button hint from the report. */
        const val SAVE_HINT = "ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP"
        /** The "Invite collaborators" pop-up after a save. */
        const val SAVE_INVITE = "ANDROID_POST_REPIN_BOARD_UPSELL"
        val STUB_OPCODES = listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET, Opcode.INVOKE_STATIC,
            Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT,
            Opcode.CONST_4, Opcode.RETURN_OBJECT)
    }
}
