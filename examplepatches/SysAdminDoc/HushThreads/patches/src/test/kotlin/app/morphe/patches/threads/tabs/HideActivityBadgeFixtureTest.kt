/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.tabs

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.extension.holdsNote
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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide the Activity badge on each declared build: every tab item's badge getter hands its answer
 * and the item to the extension right before returning it, and the extension's two reads are
 * written in, the item's screen name and Threads' "no badge". What 513008701 holds was read off
 * by hand; every build is also checked apart from the patch's own search.
 */
class HideActivityBadgeFixtureTest {
    @Test
    fun `each declared build hands every tab's badge to the extension`() {
        val hook = ExtensionDex.classDef(ACTIVITY_BADGE).methods.single { it.name == "badge" }
        assertTrue(AccessFlags.STATIC.isSet(hook.accessFlags) && AccessFlags.PUBLIC.isSet(hook.accessFlags))
        assertEquals(BADGE_HOOK.substringAfter("->"), hook.name + "(" + hook.parameterTypes.joinToString("") + ")" + hook.returnType)

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = context(build)
            assertEquals(where, 0, status(context))
            val tabs = tabBadges()
            BY_HAND[where.substringAfterLast('-').substringBefore('.')]?.let { hand ->
                assertEquals(where, hand.tab, tabs.tab)
                assertEquals(where, hand.nameField, tabs.nameField)
                assertEquals(where, hand.badge, tabs.badge)
                assertEquals(where, hand.none, tabs.none)
                assertEquals(where, hand.items, tabs.getters.map { it.first.definingClass })
            }
            // Read apart from the search: the table's Activity id is made with Activity's screen
            // name, and the field that name lands in is what the extension is handed.
            val table = fixture(build).classes.single { it.isTabTable() }
            val init = table.methods.single { it.name == "<clinit>" }.body()
            val named = init.indexOfFirst { it.getReference<StringReference>()?.string == ACTIVITY_TAB }
            val made = (named + 1 until init.size).first { init[it].opcode == Opcode.INVOKE_DIRECT }
            val given = (init[made] as FiveRegisterInstruction).let { listOf(it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount - 1) }
            assertEquals(where, 1, given.count { it == (init[named] as OneRegisterInstruction).registerA })
            assertEquals(where, tabs.id, init[made].getReference<MethodReference>()!!.definingClass)
            // The bar's button takes the badge type, and "no badge" is one of its kinds.
            val button = fixture(build).classes.flatMap { it.methods }.single { it.holdsNote(BDS_TAB_BAR_BUTTON) }
            assertTrue(where, button.parameterTypes.any { it.toString() == tabs.badge })
            assertTrue(where, tabs.badge in fixture(build).classes.single { it.type == tabs.none.substringBefore("->") }.interfaces)

            hideActivityBadgePatch.execute(context)
            for ((getter, at) in tabs.getters) {
                val stock = getter.body()
                val patched = context.mutableClassDefBy(getter.definingClass).methods.single { it.same(getter) }.body()
                assertEquals("$where ${getter.definingClass}", stock.size + 3, patched.size)
                // Threads' own code up to the return, then the hook, then the same return.
                assertEquals(where, stock.take(at).map { it.opcode }, patched.take(at).map { it.opcode })
                val call = patched[at]
                assertEquals(where, Opcode.INVOKE_STATIC, call.opcode)
                assertEquals(where, BADGE_HOOK, call.getReference<MethodReference>().toString())
                val returned = (stock[at] as OneRegisterInstruction).registerA
                call as FiveRegisterInstruction
                assertEquals(where, 2, call.registerCount)
                assertEquals("$where: the item, this", getter.implementation!!.registerCount - 1, call.registerC)
                assertEquals("$where: the badge Threads answers", returned, call.registerD)
                assertEquals(where, Opcode.MOVE_RESULT_OBJECT, patched[at + 1].opcode)
                assertEquals(where, returned, (patched[at + 1] as OneRegisterInstruction).registerA)
                assertEquals(where, Opcode.CHECK_CAST, patched[at + 2].opcode)
                assertEquals(where, tabs.badge, patched[at + 2].getReference<TypeReference>()!!.type)
                assertEquals(where, Opcode.RETURN_OBJECT, patched[at + 3].opcode)
                assertEquals(where, returned, (patched[at + 3] as OneRegisterInstruction).registerA)
            }
            // The reads the extension calls: the item's id and its screen name, and "no badge".
            val name = context.mutableClassDefBy(ACTIVITY_BADGE).methods.single { it.name == "tabName" }.body()
            assertTrue(where, name.any { it.opcode == Opcode.INVOKE_INTERFACE &&
                it.getReference<MethodReference>()!!.let { call -> call.definingClass == tabs.tab && call.name == tabs.idGetter } })
            assertTrue(where, name.any { it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>().toString() == tabs.nameField })
            val none = context.mutableClassDefBy(ACTIVITY_BADGE).methods.single { it.name == "noBadge" }.body()
            assertEquals(where, listOf(Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT), none.map { it.opcode })
            assertEquals(where, tabs.none, none[0].getReference<FieldReference>().toString())
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a second table of tabs is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val table = fixture(build).classes.single { it.isTabTable() }
            val copy = ImmutableClassDef(
                "LHushThreadsOtherTabs;", table.accessFlags, table.superclass, table.interfaces, table.sourceFile,
                table.annotations, table.staticFields, table.instanceFields, table.directMethods, table.virtualMethods,
            )
            val context = PatchContexts.of(classes(build) + copy)
            val error = assertThrows(build.name, PatchException::class.java) { hideActivityBadgePatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("the table of the bottom bar's tabs") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertUnchanged(build.name, context)
        }
    }

    /** Threads numbers its screens by the same names in a map; that class isn't the bar's table. */
    @Test
    fun `the map numbering the same screens isn't taken for the tabs`() {
        for (build in Fixtures.declaredBuilds()) {
            val table = fixture(build).classes.single { it.isTabTable() }.type
            val maps = FixtureDex.classesWhere(build, { true }) { it.name == "<clinit>" && it.namesTheTabs() }.filter { it.type != table }
            assertEquals(build.name, 1, maps.size)
            assertFalse(build.name, maps.single().isTabTable())
            val context = PatchContexts.of((classes(build) + maps).distinctBy { it.type })
            assertTrue(build.name, tabBadges().getters.isNotEmpty())
        }
    }

    @Test
    fun `a badge getter that branches is refused before any getter changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val getter = tabBadges().getters.last().first
            // A goto onto a nop in front of Threads' own body: same answer, but a branch.
            context.mutableClassDefBy(getter.definingClass).findMutableMethodOf(getter)
                .addInstructions(0, "goto :x\n:x\nnop")
            val error = assertThrows(build.name, PatchException::class.java) { hideActivityBadgePatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("isn't a plain getter"))
            assertUnchanged(build.name, context)
        }
    }

    /** Nothing hooked, the extension's reads still unwritten, and the status still off. */
    private fun assertUnchanged(where: String, context: BytecodePatchContext) {
        assertEquals(where, 0, status(context))
        context.classDefForEach { classDef ->
            if (classDef.type == ACTIVITY_BADGE) return@classDefForEach
            classDef.methods.forEach { method ->
                assertFalse("$where: ${classDef.type}->${method.name} calls the hook",
                    method.body().any { it.getReference<MethodReference>()?.toString() == BADGE_HOOK })
            }
        }
        val stubs = context.mutableClassDefBy(ACTIVITY_BADGE).methods.filter { it.name == "tabName" || it.name == "noBadge" }
        assertEquals(where, 2, stubs.size)
        stubs.forEach { stub -> assertEquals("$where ${stub.name}", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), stub.body().map { it.opcode }) }
    }

    private class Fixture(val classes: List<ClassDef>)

    /**
     * The classes the hook touches, read once per build: the table naming the tabs and the class
     * holding the button's note; the tab id the table makes for Activity's screen name and the
     * interfaces with an abstract getter for that id; the types those interfaces answer that the
     * button also takes (the badge); and every class implementing a tab interface or a badge.
     */
    private fun fixture(build: File): Fixture = fixtures.getOrPut(build) {
        val first = FixtureDex.classesWhere(build, { true }) { method ->
            (method.name == "<clinit>" && method.namesTheTabs()) || method.holdsNote(BDS_TAB_BAR_BUTTON)
        }.filter { it.isTabTable() || it.methods.any { method -> method.holdsNote(BDS_TAB_BAR_BUTTON) } }
        val init = first.single { it.isTabTable() }.methods.single { it.name == "<clinit>" }.body()
        val named = init.indexOfFirst { it.getReference<StringReference>()?.string == ACTIVITY_TAB }
        val id = init.drop(named + 1).first { it.opcode == Opcode.INVOKE_DIRECT }.getReference<MethodReference>()!!.definingClass
        val buttonTakes = first.flatMap { it.methods }.filter { it.holdsNote(BDS_TAB_BAR_BUTTON) }
            .flatMap { method -> method.parameterTypes.map { it.toString() } }.toSet()

        val idClass = mutableListOf<ClassDef>()
        val tabInterfaces = mutableListOf<ClassDef>()
        FixtureDex.forEach(build) { dex ->
            for (classDef in dex.classes) {
                if (classDef.type == id) idClass += ImmutableClassDef.of(classDef)
                if (AccessFlags.INTERFACE.isSet(classDef.accessFlags) && classDef.methods.any { m ->
                        m.parameterTypes.isEmpty() && m.returnType == id && AccessFlags.ABSTRACT.isSet(m.accessFlags)
                    }
                ) tabInterfaces += ImmutableClassDef.of(classDef)
            }
        }
        val tabs = tabInterfaces.map { it.type }.toSet()
        val badges = tabInterfaces.flatMap { it.methods }
            .filter { it.parameterTypes.isEmpty() && AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType in buttonTakes }
            .map { it.returnType }.toSet()
        val rest = mutableListOf<ClassDef>()
        FixtureDex.forEach(build) { dex ->
            for (classDef in dex.classes) {
                if (classDef.type in badges || classDef.interfaces.any { it in tabs || it in badges }) {
                    rest += ImmutableClassDef.of(classDef)
                }
            }
        }
        Fixture((first + idClass + tabInterfaces + rest).distinctBy { it.type })
    }

    private fun classes(build: File) = (ExtensionDex.classes() + fixture(build).classes).distinctBy { it.type }

    private fun context(build: File) = PatchContexts.of(classes(build))

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "hideActivityBadge" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    /** The bar's table names the tabs and keeps nothing but the ids it makes for them, all of one type. */
    private fun ClassDef.isTabTable() = methods.any { it.name == "<clinit>" && it.namesTheTabs() } &&
        staticFields.map { it.type }.toSet().singleOrNull()?.let { id ->
            methods.single { it.name == "<clinit>" }.body()
                .count { it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == id } > OTHER_TABS.size
        } == true

    private fun Method.namesTheTabs() = body().strings().let { s -> ACTIVITY_TAB in s && OTHER_TABS.all { it in s } }

    private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    private fun List<Instruction>.strings() = mapNotNull { it.getReference<StringReference>()?.string }.toSet()

    private fun Method.same(other: Method) = definingClass == other.definingClass && name == other.name &&
        returnType == other.returnType && parameterTypes.map { it.toString() } == other.parameterTypes.map { it.toString() }

    private class Hand(val tab: String, val nameField: String, val badge: String, val none: String, val items: List<String>)

    private companion object {
        /** What 513008701 holds, read off by hand: tabs LX/8jV, the tab item interface LX/0dW and its five kinds. */
        val BY_HAND = mapOf(
            "513008701" to Hand(
                tab = "LX/0dW;",
                nameField = "LX/8jY;->A02:Ljava/lang/String;",
                badge = "LX/0db;",
                none = "LX/0dZ;->A00:LX/0dZ;",
                items = listOf("LX/0dV;", "LX/0dX;", "LX/0dw;", "LX/1cL;", "LX/1cM;"),
            ),
        )

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Fixture>()
    }
}
