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
import app.morphe.patches.pinterest.misc.extension.parameterRegisterNumber
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

private const val SCREEN = "Lcom/pinterest/framework/screens/ScreenLocation;"

/** The bottom bar with what it holds and what it calls: its Inbox tab's builder, the tabs, their model and the counts. */
internal fun bottomBarClasses(build: File): List<ClassDef> {
    val bar = FixtureDex.classes(build, setOf(BOTTOM_BAR))[BOTTOM_BAR] ?: error("${build.name}: no $BOTTOM_BAR")
    val types = (bar.fields.map { it.type } + bar.methods.flatMap { it.calls() }.flatMap { listOf(it.definingClass, it.returnType) } +
        CONVERSATIONS).filter { it.startsWith("L") && !it.startsWith("Landroid/") && !it.startsWith("Ljava/") }.toSet() - BOTTOM_BAR
    return FixtureDex.classes(build, types).values.toList() + bar
}

/**
 * Messages tab: Pinterest's conversation list, a screen it opens itself, and what the bottom bar has
 * for a tab of ours to use: its tab factory, its Inbox tab, its way to open a screen and its counts.
 */
@Category(FixtureTests::class)
class MessagesTabFixtureTest {
    private class Host(val classes: List<ClassDef>, val bar: ClassDef, val model: ClassDef, val replace: Method)

    @Test
    fun `each declared APK opens its own conversation list from a tab the bar builds`() {
        for (build in Fixtures.declaredBuilds()) {
            val host = read(build)
            val context = PatchContexts.of(ExtensionDex.classes() + host.classes)
            context.asCurrent { messagesTab(context.mutableClassDefBy(BOTTOM_BAR), host.model, host.replace) }
            assertEquals("${build.name}: messagesTab", 1, flag(context))

            // The one screen a tap can open is Pinterest's INBOX_MESSAGES_AND_CONTACTS, whose own code
            // shows it over the bar, and it goes through Pinterest's navigation with nothing added to it.
            val open = stub(context, "open")
            assertEquals(build.name, listOf("$CONVERSATIONS->$MESSAGES_SCREEN:$CONVERSATIONS"), references(open, Opcode.SGET_OBJECT))
            val opened = references(open, Opcode.INVOKE_STATIC).single()
            assertTrue("${build.name}: $opened", opened.startsWith("Lcom/pinterest/navigation/Navigation;->") &&
                opened.endsWith("($SCREEN)Lcom/pinterest/navigation/NavigationImpl;"))
            assertTrue("${build.name}: Pinterest's own bar opens its screens this way",
                host.bar.methods.any { opened in it.calls().map(Any::toString) })
            assertEquals("${build.name}: the bar posts it", 2, references(open, Opcode.INVOKE_VIRTUAL).size)

            // The tab is the bar's own factory's work, from the Inbox tab's model with our title in both
            // places the Inbox tab has its name.
            val newTab = stub(context, "newTab")
            val body = newTab.instructions()
            val factories = references(newTab, Opcode.INVOKE_VIRTUAL).filter { it.startsWith("$BOTTOM_BAR->") && "(${host.model.type}" in it }
            assertEquals("${build.name}: the bar's tab factory", 1, factories.size)
            assertTrue(build.name, factories.single() in host.replace.calls().map(Any::toString))
            val title = newTab.parameterRegisterNumber(1)
            val titled = body.filter { it.opcode == Opcode.MOVE }.map { (it as TwoRegisterInstruction).registerA to it.registerB }
            assertEquals("${build.name}: the name and its spoken form", listOf(title, title), titled.map { it.second })
            val make = body.single { it.opcode == Opcode.INVOKE_DIRECT_RANGE } as RegisterRangeInstruction
            val constructor = host.model.methods.single { it.name == "<init>" && it.parameterTypes.size == make.registerCount - 1 }
            val from = body.filter { it.opcode.name.startsWith("iget") && ((it as ReferenceInstruction).reference as FieldReference).definingClass == host.model.type }
                .associate { (it as TwoRegisterInstruction).registerA to ((it as ReferenceInstruction).reference as FieldReference).toString() }
            assertEquals("${build.name}: every argument is filled", (1 until make.registerCount).toSet(), from.keys + titled.map { it.first })
            for ((register, field) in from) {
                val keeps = constructor.instructions().single { it.opcode.name.startsWith("iput") && (it as ReferenceInstruction).reference.toString() == field }
                assertEquals("${build.name}: $field goes back where it came from",
                    constructor.parameterRegisterNumber(register - 1), (keeps as TwoRegisterInstruction).registerA)
            }

            // The count is the one Pinterest words as messages, not the one it words as updates.
            val change = host.bar.methods.single { method -> method.returnType == "V" && method.parameterTypes.isEmpty() &&
                method.calls().any { it.definingClass == BOTTOM_BAR && it.parameters() == listOf("I", "I") && it.returnType == "V" } }
            val words = host.bar.methods.single { method -> method.parameters() == listOf("I", "I") && method.fields().any { it.name == MESSAGES_COUNT } }
            val hands = change.instructions().single { (it as? ReferenceInstruction)?.reference.toString() == "$BOTTOM_BAR->${words.name}(II)V" }
            val read = references(stub(context, "unread"), Opcode.IGET).single()
            val register = change.instructions().filter { it.opcode == Opcode.IGET && (it as ReferenceInstruction).reference.toString() == read }
                .map { (it as OneRegisterInstruction).registerA }.distinct().single()
            assertEquals("${build.name}: $read is the first of the two counts", (hands as FiveRegisterInstruction).registerD, register)
            assertEquals("${build.name}: the first count is worded as messages", words.parameterRegisterNumber(0),
                words.instructions().dropWhile { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name != MESSAGES_COUNT }
                    .first { (it as? ReferenceInstruction)?.reference.toString().contains("->getQuantityString(") }
                    .let { (it as FiveRegisterInstruction).registerE })

            // Both hooks go first, and a touch that's ours goes straight to the plain dispatch.
            val counted = patched(context, change)
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, counted[0].opcode)
            assertEquals(build.name, MESSAGES_COUNT_HOOK, (counted[0] as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the bar itself", change.implementation!!.registerCount - 1, (counted[0] as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, change.instructions().map { it.opcode }, counted.drop(1).map { it.opcode })
            val dispatch = host.bar.methods.single { it.name == "dispatchTouchEvent" }
            val touched = patched(context, dispatch)
            assertEquals(build.name, MESSAGES_TOUCH_HOOK, (touched[0] as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the bar and the touch", listOf(dispatch.implementation!!.registerCount - 2, 2),
                (touched[0] as RegisterRangeInstruction).let { listOf(it.startRegister, it.registerCount) })
            assertEquals(build.name, listOf(Opcode.MOVE_RESULT, Opcode.IF_NEZ), touched.subList(1, 3).map { it.opcode })
            val target = (touched[2] as BuilderOffsetInstruction).target.location.instruction!!
            assertEquals("${build.name}: ours goes the plain way", Opcode.INVOKE_SUPER_RANGE, target.opcode)
            assertEquals(build.name, dispatch.instructions().size, touched.size - 3)
        }
    }

    @Test
    fun `a build with no conversation list, Inbox tab or stub is refused with the bar untouched`() {
        val build = Fixtures.declaredBuilds().last()
        val host = read(build)
        val extension = ExtensionDex.classes()
        fun without(type: String, keep: (Method) -> Boolean, classes: List<ClassDef>) = classes.map { owner ->
            if (owner.type != type) owner else ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces,
                owner.sourceFile, owner.annotations, owner.fields, owner.methods.filter(keep))
        }
        val inbox = host.classes.single { owner -> owner.methods.any { it.isInboxTab(host.model) } }
        val renamed = host.classes.map { owner -> if (owner.type != CONVERSATIONS) owner else
            ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
                owner.fields.filterNot { it.name == MESSAGES_SCREEN }, owner.methods) }
        val cases = linkedMapOf(
            "no conversation screens" to (extension + host.classes.filterNot { it.type == CONVERSATIONS } to CONVERSATIONS),
            "no conversation list among them" to (extension + renamed to "conversation list"),
            "no Inbox tab" to (extension + without(inbox.type, { !it.isInboxTab(host.model) }, host.classes) to "Inbox tab"),
            "no capability flag" to (without(SETTINGS_STATUS, { it.name != "messagesTab" }, extension) + host.classes to "messagesTab"),
            "no stub" to (without(MESSAGES_TAB, { it.name != "unread" }, extension) + host.classes to "unread"),
        )
        for ((reason, case) in cases) {
            val (input, message) = case
            val context = PatchContexts.of(input)
            val thrown = assertThrows(reason, PatchException::class.java) {
                context.asCurrent { messagesTab(context.mutableClassDefBy(BOTTOM_BAR), host.model, host.replace) }
            }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(message))
            if (reason != "no capability flag") assertEquals("$reason left messagesTab set", 0, flag(context))
            for (method in host.bar.methods.filter { it.implementation != null }) {
                assertEquals("$reason changed ${method.name}", method.instructions().size, patched(context, method).size)
            }
        }
    }

    private fun Method.isInboxTab(model: ClassDef) =
        returnType == model.type && parameterTypes.isEmpty() && fields().any { it.name == INBOX_LABEL }

    private fun references(method: Method, opcode: Opcode) =
        method.instructions().filter { it.opcode == opcode }.map { (it as ReferenceInstruction).reference.toString() }

    private fun stub(context: TestPatchContext, name: String): Method =
        context.mutableClassDefBy(MESSAGES_TAB).methods.single { it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) }

    private fun flag(context: TestPatchContext) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == "messagesTab" }.implementation!!.instructions.first()
            as NarrowLiteralInstruction).narrowLiteral

    private fun patched(context: TestPatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single {
            it.name == method.name && it.parameters() == method.parameters() && it.returnType == method.returnType
        }.instructions()

    private fun read(build: File): Host {
        val classes = bottomBarClasses(build)
        val bar = classes.single { it.type == BOTTOM_BAR }
        val replace = bar.methods.single { method -> method.returnType == "V" && method.parameters().let { it.size == 2 && it[1] == "I" } &&
            method.calls().any { it.name == "setId" } && method.calls().any { it.name == "removeViewAt" } }
        val model = classes.single { owner -> owner.methods.any { "BottomNavTabModel(type=" in it.strings() } }
        return Host(classes, bar, model, replace)
    }
}
