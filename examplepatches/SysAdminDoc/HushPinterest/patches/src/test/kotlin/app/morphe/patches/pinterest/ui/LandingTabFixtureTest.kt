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
import app.morphe.patches.pinterest.misc.extension.PatchLogCapture
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

private const val INTENT = "Landroid/content/Intent;"

/**
 * Opening tab: the main screen's pending tab reader in each declared APK, the signed-in check its one
 * caller asks first, and the bottom bar interface whose lookup the extension asks where a tab sits.
 */
@Category(FixtureTests::class)
class LandingTabFixtureTest {
    /** What the test finds on its own, to hold the patch's choices against. */
    private class Host(
        val classes: List<ClassDef>,
        val screen: ClassDef,
        val reader: Method,
        val caller: Method,
        val signedIn: String,
        val valueOf: String,
        val tabType: String,
        val bar: ClassDef,
        val field: FieldReference,
        val place: Method,
    )

    @Test
    fun `each declared APK's pending tab reader takes the hook first and both stubs ask Pinterest's own code`() {
        for (build in Fixtures.declaredBuilds()) {
            val host = read(build)
            val name = build.name
            val clean = host.reader.instructions()
            // The reader opens on the extra's name, and nothing jumps back to its start.
            assertEquals(name, Opcode.CONST_STRING, clean.first().opcode)
            assertEquals(name, PENDING_TAB, (clean.first() as ReferenceInstruction).reference.toString())
            val addresses = clean.runningFold(0) { address, instruction -> address + instruction.codeUnits }
            assertTrue("$name: a branch lands on the reader's start", clean.indices.none { at ->
                (clean[at] as? OffsetInstruction)?.let { addresses[at] + it.codeOffset == 0 } == true
            })
            // The tab enum, the bar's interface, and the bar Pinterest draws behind that interface.
            val tabs = host.classes.single { it.type == host.tabType }.fields.map { it.name }
            assertTrue("$name: $tabs", tabs.containsAll(listOf("HOME", "PROFILE", "SEARCH", "NOTIFICATIONS")))
            assertTrue("$name: ${host.bar.type} is an interface", AccessFlags.INTERFACE.isSet(host.bar.accessFlags))
            assertTrue("$name: the floating bar is the bar", host.bar.type in host.classes.single { it.type == BOTTOM_BAR }.interfaces)
            // Its screen is an Activity, which the hook takes it as.
            assertTrue("$name: ${host.screen.type} reaches Activity", superclasses(build, host.screen).contains("Landroid/app/Activity;"))

            val context = PatchContexts.of(ExtensionDex.classes() + host.classes)
            val warnings = PatchLogCapture.warnings {
                optionalTarget("Hide navigation buttons", "Opening tab") { context.asCurrent { landingTab() } }
            }
            assertEquals("$name warnings", emptyList<String>(), warnings)
            assertEquals("$name: landingTab", 1, flag(context, "landingTab"))

            val body = patched(context, host.reader)
            val hook = body.first()
            val registers = host.reader.implementation!!.registerCount
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals(name, LANDING_TAB_HOOK, (hook as ReferenceInstruction).reference.toString())
            assertEquals("$name: this and the intent", listOf(registers - 2, 2),
                (hook as RegisterRangeInstruction).let { listOf(it.startRegister, it.registerCount) })
            assertEquals("$name: the reader is otherwise Pinterest's own", clean.map { kind(it.opcode) },
                body.drop(1).map { kind(it.opcode) })
            assertEquals(name, 1, body.count { (it as? ReferenceInstruction)?.reference?.toString() == LANDING_TAB_HOOK })

            // signedIn() answers the check Pinterest's caller makes before it reads a pending tab.
            val signedIn = stub(context, "signedIn")
            assertEquals(name, 1, signedIn.implementation!!.registerCount)
            assertEquals(name, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN),
                signedIn.implementation!!.instructions.map { it.opcode })
            assertEquals(name, host.signedIn, (signedIn.implementation!!.instructions.first() as ReferenceInstruction).reference.toString())

            // tabIndex(activity, tab) asks the screen's bar where the tab sits, or answers -1 with no bar.
            val index = stub(context, "tabIndex")
            val code = index.implementation!!.instructions.toList()
            assertEquals(name, 4, index.implementation!!.registerCount)
            assertEquals(name, listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_STATIC,
                Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT, Opcode.RETURN, Opcode.CONST_4,
                Opcode.RETURN), code.map { it.opcode })
            assertEquals("$name: the activity", 2, (code[0] as OneRegisterInstruction).registerA)
            assertEquals(name, host.field.definingClass, (code[0] as ReferenceInstruction).reference.toString())
            assertEquals(name, listOf(0, 2), (code[1] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
            assertEquals(name, host.field.toString(), (code[1] as ReferenceInstruction).reference.toString())
            assertEquals("$name: no bar answers -1", 8, (code[2] as BuilderOffsetInstruction).target.location.index)
            assertEquals("$name: the tab's name", listOf(1, 3), (code[3] as FiveRegisterInstruction).let { listOf(it.registerCount, it.registerC) })
            assertEquals(name, host.valueOf, (code[3] as ReferenceInstruction).reference.toString())
            assertEquals(name, "${host.bar.type}->${host.place.name}(${host.tabType})I", (code[5] as ReferenceInstruction).reference.toString())
            assertEquals(name, listOf(2, 0, 1), (code[5] as FiveRegisterInstruction).let { listOf(it.registerCount, it.registerC, it.registerD) })
            assertEquals(name, -1, (code[8] as NarrowLiteralInstruction).narrowLiteral)
        }
    }

    @Test
    fun `a missing reader, signed-in check, bar interface, stub or status refuses with the reader untouched`() {
        val build = Fixtures.declaredBuilds().last()
        val host = read(build)
        val extension = ExtensionDex.classes()
        val callerCall = host.caller.instructions().indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == host.signedIn }
        val cases = linkedMapOf(
            "no reader" to (extension + without(host.classes, host.screen.type) { it == host.reader } to "pending tab reader"),
            "no signed-in check" to (extension + edit(host.classes, host.caller) { code ->
                val asked = code[callerCall] as ReferenceInstruction
                val reference = asked.reference as MethodReference
                code.toMutableList().also {
                    it[callerCall] = ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
                        ImmutableMethodReference(reference.definingClass, reference.name, emptyList<String>(), "I"))
                }
            } to "signed-in check"),
            "a jump back to the reader's start" to (extension + edit(host.classes, host.reader) { code ->
                val addresses = code.runningFold(0) { address, instruction -> address + instruction.codeUnits }
                val last = code.indices.last { code[it].opcode == Opcode.RETURN_VOID }
                code.toMutableList().also { it[last] = ImmutableInstruction10t(Opcode.GOTO, -addresses[last]) }
            } to "jumps back to its start"),
            "no bar interface" to (extension + host.classes.filter { it.type != host.bar.type } to "isn't the bar's interface"),
            "no tabIndex stub" to (without(extension, LANDING_TAB) { it.name == "tabIndex" } + host.classes to "tabIndex"),
            "no signedIn stub" to (without(extension, LANDING_TAB) { it.name == "signedIn" } + host.classes to "signedIn"),
            "no landingTab status" to (without(extension, SETTINGS_STATUS) { it.name == "landingTab" } + host.classes to "landingTab"),
        )
        for ((reason, case) in cases) {
            val (input, message) = case
            val context = PatchContexts.of(input)
            val readerBefore = context.mutableClassDefBy(host.reader.definingClass).methods.singleOrNull { it.name == host.reader.name &&
                it.parameterTypes == host.reader.parameterTypes }?.implementation?.instructions?.map { it.opcode }
            val thrown = assertThrows(reason, PatchException::class.java) { context.asCurrent { landingTab() } }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(message))
            if (context.mutableClassDefBy(SETTINGS_STATUS).methods.any { it.name == "landingTab" }) {
                assertEquals("$reason left landingTab set", 0, flag(context, "landingTab"))
            }
            if (readerBefore != null) {
                assertEquals("$reason changed the reader", readerBefore, patched(context, host.reader).map { it.opcode })
            }
        }
        // The patch turns a refusal into one warning and carries on with its other switches.
        val context = PatchContexts.of(extension + without(host.classes, host.screen.type) { it == host.reader })
        val warnings = PatchLogCapture.warnings { optionalTarget("Hide navigation buttons", "Opening tab") { context.asCurrent { landingTab() } } }
        assertEquals(1, warnings.size)
        assertTrue(warnings.single(), warnings.single().startsWith("Hide navigation buttons: Opening tab left out ("))
    }

    private fun read(build: File): Host {
        val screens = FixtureDex.classesWhere(build, { true }) { method ->
            method.strings().let { PENDING_TAB in it && PENDING_TAB_KEPT in it }
        }
        val reader = screens.flatMap { it.methods }.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf(INTENT) &&
                method.strings().let { PENDING_TAB in it && PENDING_TAB_KEPT in it }
        }.singleOrNull() ?: error("${build.name}: no single pending tab reader")
        val screen = screens.single { it.type == reader.definingClass }
        val caller = screen.methods.filter { method ->
            method.calls().any { it.definingClass == screen.type && it.name == reader.name && it.parameters() == listOf(INTENT) }
        }.singleOrNull() ?: error("${build.name}: no single caller of ${reader.name}")
        val beforeCall = caller.instructions().takeWhile { (it as? ReferenceInstruction)?.reference?.toString()?.contains("->${reader.name}(") != true }
        val signedIn = beforeCall.filter { it.opcode == Opcode.INVOKE_STATIC }.map { (it as ReferenceInstruction).reference as MethodReference }
            .filter { it.parameterTypes.isEmpty() && it.returnType == "Z" }.map { it.toString() }.distinct()
            .singleOrNull() ?: error("${build.name}: no single signed-in check before the reader")
        val valueOf = reader.calls().filter {
            it.name == "valueOf" && it.parameters() == listOf("Ljava/lang/String;") && it.returnType == it.definingClass
        }.map { it.toString() }.distinct().single()
        val tabType = valueOf.substringBefore("->")
        val select = reader.calls().filter { it.parameters() == listOf(tabType, "I", "Landroid/os/Bundle;", "Z") }
            .distinctBy { it.toString() }.single()
        val field = reader.fields().filter { it.type == select.definingClass }.distinctBy { it.toString() }.single()
        val loaded = FixtureDex.classes(build, setOf(tabType, select.definingClass, BOTTOM_BAR))
        val bar = loaded[select.definingClass] ?: error("${build.name}: no ${select.definingClass}")
        val place = bar.methods.filter { it.parameterTypes.map(CharSequence::toString) == listOf(tabType) && it.returnType == "I" }.single()
        val classes = (screens + loaded.values).distinctBy { it.type }
        return Host(classes, screen, reader, caller, signedIn, valueOf, tabType, bar, field, place)
    }

    /** The superclasses of [owner] the build holds, and the first one it doesn't, which is the framework's. */
    private fun superclasses(build: File, owner: ClassDef): List<String> {
        val chain = mutableListOf<String>()
        var next = owner.superclass
        while (next != null) {
            chain += next
            next = FixtureDex.classes(build, setOf(next))[next]?.superclass
        }
        return chain
    }

    private fun without(classes: List<ClassDef>, type: String, drop: (Method) -> Boolean) = classes.map { owner ->
        if (owner.type != type) owner else ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces,
            owner.sourceFile, owner.annotations, owner.fields, owner.methods.filterNot(drop))
    }

    private fun edit(classes: List<ClassDef>, method: Method, change: (List<Instruction>) -> List<Instruction>) = classes.map { owner ->
        if (owner.type != method.definingClass) owner else ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass,
            owner.interfaces, owner.sourceFile, owner.annotations, owner.fields, owner.methods.map { candidate ->
                val implementation = candidate.implementation
                if (candidate.name != method.name || candidate.parameterTypes != method.parameterTypes || implementation == null) candidate
                else ImmutableMethod(candidate.definingClass, candidate.name, candidate.parameters, candidate.returnType,
                    candidate.accessFlags, candidate.annotations, candidate.hiddenApiRestrictions,
                    ImmutableMethodImplementation(implementation.registerCount, change(implementation.instructions.toList()),
                        implementation.tryBlocks, null))
            })
    }

    private fun stub(context: TestPatchContext, name: String) =
        context.mutableClassDefBy(LANDING_TAB).methods.single { it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) }

    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode

    private fun flag(context: TestPatchContext, name: String) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun patched(context: TestPatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single {
            it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
        }.implementation!!.instructions.toList()
}
