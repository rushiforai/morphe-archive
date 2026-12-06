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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.threads.feed.swipesearch.TABS_NOTE
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.extension.holdsNote
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Floating tab bar on each declared build: the tabs screen asks the extension for its overlay flag
 * right before checking it, the overlaid bar's color and modifier go through the extension right
 * before Threads uses them, each tab's modifier goes through it with whether it's the tab you're on,
 * and the extension's four stubs are written to call Threads' own padding, graphics layer,
 * background and rounded shape. What 512708508 holds was read off by hand.
 */
class FloatingTabBarFixtureTest {
    @Test
    fun `each declared build floats the bar through the extension`() {
        val extension = ExtensionDex.classDef(FLOATING_TAB_BAR)
        for (hook in listOf(OVERLAY_HOOK, BAR_COLOR_HOOK, PILL_HOOK, TAB_HOOK)) {
            val method = extension.methods.single { it.signature() == hook.substringAfter("->") }
            assertTrue(hook, AccessFlags.STATIC.isSet(method.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags))
        }

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = context(build)
            assertEquals(where, 0, status(context))
            val sites = context.floatingTabBarSites()
            BY_HAND[where.substringAfterLast('-').substringBefore('.')]?.let { hand ->
                assertEquals(where, hand.screen, sites.screen.definingClass)
                assertEquals(where, hand.gate, sites.gate)
                assertEquals(where, hand.gateRegister, sites.gateRegister)
                assertEquals(where, hand.content, sites.content.definingClass)
                assertEquals(where, hand.background, sites.background)
                assertEquals(where, hand.colorRegister, sites.colorRegister)
                assertEquals(where, hand.barCall, sites.barCall)
                assertEquals(where, hand.barModifierRegister, sites.barModifierRegister)
                assertEquals(where, hand.loop, sites.loop.definingClass)
                assertEquals(where, hand.buttonCall, sites.buttonCall)
                assertEquals(where, hand.tabModifierRegister, sites.tabModifierRegister)
                assertEquals(where, hand.selectedRegister, sites.selectedRegister)
                assertEquals(where, hand.modifier, sites.modifier)
                assertEquals(where, hand.shape, sites.shape)
                assertEquals(where, hand.padding, sites.padding.toString())
                assertEquals(where, hand.layer, sites.layer.toString())
                assertEquals(where, hand.layerMask, sites.layerMask)
                assertEquals(where, hand.paint, sites.paint.toString())
            }
            assertEquals(where, "$TDS_SHAPE->full:${sites.shape}", sites.pillShape)

            val screen = sites.screen.body()
            val content = sites.content.body()
            val loop = sites.loop.body()
            // Read apart from the search: the gate is an if-eqz, the content calls the one method
            // naming "tabs_bottom_bar" and paints a color first, and the loop calls the tab button.
            assertEquals(where, Opcode.IF_EQZ, screen[sites.gate].opcode)
            val bar = content[sites.barCall].getReference<MethodReference>()!!
            assertTrue(where, context.classDefBy(bar.definingClass).methods.single { it.same(bar) }.body()
                .any { it.getReference<StringReference>()?.string == BOTTOM_BAR_TAG })
            val paint = content[sites.background].getReference<MethodReference>()!!
            assertEquals(where, listOf(sites.modifier, sites.shape, "J"), paint.parameterTypes.map { it.toString() })
            val button = loop[sites.buttonCall].getReference<MethodReference>()!!
            assertTrue(where, context.classDefBy(button.definingClass).methods.single { it.same(button) }.holdsNote(BDS_TAB_BAR_BUTTON))

            floatingTabBarPatch.execute(context)

            // The screen: Threads' code up to the flag's check, the hook on the flag, the same check.
            val patchedScreen = context.patched(sites.screen)
            assertEquals(where, screen.take(sites.gate).kinds(), patchedScreen.take(sites.gate).kinds())
            patchedScreen[sites.gate].assertRangeCall(where, OVERLAY_HOOK, sites.gateRegister, 1)
            assertEquals(where, Opcode.MOVE_RESULT, patchedScreen[sites.gate + 1].opcode)
            assertEquals(where, sites.gateRegister, (patchedScreen[sites.gate + 1] as OneRegisterInstruction).registerA)
            assertEquals(where, Opcode.IF_EQZ, patchedScreen[sites.gate + 2].opcode)
            assertEquals(where, sites.gateRegister, (patchedScreen[sites.gate + 2] as OneRegisterInstruction).registerA)

            // The content: the color hook in front of the background, the pill hook in front of the bar.
            val patchedContent = context.patched(sites.content)
            val (b, c) = sites.background to sites.barCall
            assertEquals(where, content.take(b).kinds(), patchedContent.take(b).kinds())
            patchedContent[b].assertRangeCall(where, BAR_COLOR_HOOK, sites.colorRegister, 2)
            assertEquals(where, Opcode.MOVE_RESULT_WIDE, patchedContent[b + 1].opcode)
            assertEquals(where, sites.colorRegister, (patchedContent[b + 1] as OneRegisterInstruction).registerA)
            assertEquals(where, content.subList(b, c).kinds(), patchedContent.subList(b + 2, c + 2).kinds())
            assertEquals(where, paint.toString(), patchedContent[b + 2].getReference<MethodReference>().toString())
            patchedContent[c + 2].assertRangeCall(where, PILL_HOOK, sites.barModifierRegister, 1)
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, patchedContent[c + 3].opcode)
            assertEquals(where, sites.barModifierRegister, (patchedContent[c + 3] as OneRegisterInstruction).registerA)
            assertEquals(where, Opcode.CHECK_CAST, patchedContent[c + 4].opcode)
            assertEquals(where, sites.barModifierRegister, (patchedContent[c + 4] as OneRegisterInstruction).registerA)
            assertEquals(where, sites.modifier, patchedContent[c + 4].getReference<TypeReference>()!!.type)
            assertEquals(where, bar.toString(), patchedContent[c + 5].getReference<MethodReference>().toString())

            // The loop: the tab's modifier and its selected flag copied low, the hook, the button.
            val patchedLoop = context.patched(sites.loop)
            val at = sites.buttonCall
            val (held, flag) = sites.tabLocals
            assertEquals(where, loop.take(at).kinds(), patchedLoop.take(at).kinds())
            assertEquals(where, Opcode.MOVE_OBJECT_FROM16, patchedLoop[at].opcode)
            assertEquals(where, listOf(held, sites.tabModifierRegister), (patchedLoop[at] as TwoRegisterInstruction).pair())
            assertEquals(where, Opcode.MOVE_FROM16, patchedLoop[at + 1].opcode)
            assertEquals(where, listOf(flag, sites.selectedRegister), (patchedLoop[at + 1] as TwoRegisterInstruction).pair())
            val tab = patchedLoop[at + 2] as FiveRegisterInstruction
            assertEquals(where, Opcode.INVOKE_STATIC, tab.opcode)
            assertEquals(where, TAB_HOOK, tab.getReference<MethodReference>().toString())
            assertEquals(where, listOf(held, flag), listOf(tab.registerC, tab.registerD).take(tab.registerCount))
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, patchedLoop[at + 3].opcode)
            assertEquals(where, sites.tabModifierRegister, (patchedLoop[at + 3] as OneRegisterInstruction).registerA)
            assertEquals(where, Opcode.CHECK_CAST, patchedLoop[at + 4].opcode)
            assertEquals(where, sites.modifier, patchedLoop[at + 4].getReference<TypeReference>()!!.type)
            assertEquals(where, button.toString(), patchedLoop[at + 5].getReference<MethodReference>().toString())

            // The stubs call Threads' own functions.
            val padding = context.stub("padding")
            assertEquals(where, listOf(Opcode.CHECK_CAST, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
                padding.map { it.opcode })
            assertEquals(where, sites.padding.toString(), padding[1].getReference<MethodReference>().toString())
            val layer = context.stub("layer")
            val layerCall = layer.single { it.opcode == Opcode.INVOKE_STATIC_RANGE }
            assertEquals(where, sites.layer.toString(), layerCall.getReference<MethodReference>().toString())
            assertEquals(where, 14, (layerCall as RegisterRangeInstruction).registerCount)
            val mask = layer.single { it.opcode == Opcode.CONST } as NarrowLiteralInstruction
            assertEquals(where, sites.layerMask, mask.narrowLiteral)
            assertEquals("$where: the shadow's elevation isn't left to its default", 0, mask.narrowLiteral and SHADOW_DEFAULT)
            assertEquals(where, 10, (mask as OneRegisterInstruction).registerA)
            val background = context.stub("paint")
            assertEquals(where, sites.paint.toString(),
                background.single { it.opcode == Opcode.INVOKE_STATIC }.getReference<MethodReference>().toString())
            val shape = context.stub("pillShape")
            assertEquals(where, listOf(Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT), shape.map { it.opcode })
            assertEquals(where, sites.pillShape, shape[0].getReference<FieldReference>().toString())
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a second tabs screen is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val screen = context(build).floatingTabBarSites().screen.definingClass
            val copy = copy(fixture(build).classes.single { it.type == screen }, "LHushThreadsOtherTabsScreen;")
            val context = PatchContexts.of(classes(build) + copy)
            val error = assertThrows(build.name, PatchException::class.java) { floatingTabBarPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("the tabs screen's check") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertUnchanged(build.name, context)
        }
    }

    @Test
    fun `a branch onto the bar's call is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sites = context.floatingTabBarSites()
            // A goto onto the bar's call from right above it: the same code, reached by a branch.
            context.mutableClassDefBy(sites.content.definingClass).findMutableMethodOf(sites.content).apply {
                addInstructionsWithLabels(sites.barCall, "goto :x", ExternalLabel("x", getInstruction(sites.barCall)))
            }
            val error = assertThrows(build.name, PatchException::class.java) { floatingTabBarPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("the call of the bottom bar") &&
                error.message.orEmpty().contains("not only by falling from the instruction above"))
            assertUnchanged(build.name, context)
        }
    }

    /** No method calls a hook, the stubs are as the extension ships them, and the status is still off. */
    private fun assertUnchanged(where: String, context: BytecodePatchContext) {
        assertEquals(where, 0, status(context))
        val hooks = setOf(OVERLAY_HOOK, BAR_COLOR_HOOK, PILL_HOOK, TAB_HOOK)
        context.classDefForEach { classDef ->
            if (classDef.type == FLOATING_TAB_BAR) return@classDefForEach
            classDef.methods.forEach { method ->
                assertFalse("$where: ${classDef.type}->${method.name} calls a hook",
                    method.body().any { it.getReference<MethodReference>()?.toString().let { call -> call != null && call in hooks } })
            }
        }
        for (name in listOf("padding", "layer", "paint", "pillShape")) {
            val shipped = ExtensionDex.classDef(FLOATING_TAB_BAR).methods.single { it.name == name }.body()
            assertEquals("$where $name", shipped.map { it.opcode }, context.stub(name).map { it.opcode })
        }
    }

    private class Fixture(val classes: List<ClassDef>)

    /**
     * The classes the patch reads, read once per build: those holding the tabs screen's or the tab
     * button's note, the one naming "tabs_bottom_bar" and those reading TdsShape.none; TdsShape
     * itself; the clips called right after TdsShape.none and the functions those clips call; and the
     * classes the bottom bar makes, its tab loop among them.
     */
    private fun fixture(build: File): Fixture = fixtures.getOrPut(build) {
        val first = FixtureDex.classesWhere(build, { true }) { method ->
            method.holdsNote(TABS_NOTE) || method.holdsNote(BDS_TAB_BAR_BUTTON) || method.body().any {
                it.getReference<StringReference>()?.string == BOTTOM_BAR_TAG ||
                    (it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>()?.isNone() == true)
            }
        }
        val methods = first.flatMap { it.methods }
        val clips = methods.flatMap { method ->
            val code = method.body()
            code.indices.filter { it + 1 < code.size && code[it].getReference<FieldReference>()?.isNone() == true }
                .mapNotNull { code[it + 1].getReference<MethodReference>()?.definingClass }
        }.toSet()
        val bar = methods.single { method -> method.body().any { it.getReference<StringReference>()?.string == BOTTOM_BAR_TAG } }
        val made = bar.body().filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.getReference<TypeReference>()?.type }
        val second = FixtureDex.classes(build, clips + made + TDS_SHAPE).values
        val layers = second.filter { it.type in clips }.flatMap { it.methods }.flatMap { it.body() }
            .filter { it.opcode == Opcode.INVOKE_STATIC_RANGE }.mapNotNull { it.getReference<MethodReference>()?.definingClass }.toSet()
        val third = FixtureDex.classes(build, layers).values
        Fixture((first + second + third).distinctBy { it.type })
    }

    private fun classes(build: File) = (ExtensionDex.classes() + fixture(build).classes).distinctBy { it.type }

    private fun context(build: File) = PatchContexts.of(classes(build))

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "floatingTabBar" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun BytecodePatchContext.patched(method: Method) =
        mutableClassDefBy(method.definingClass).methods.single { it.same(method) }.body()

    private fun BytecodePatchContext.stub(name: String) =
        mutableClassDefBy(FLOATING_TAB_BAR).methods.single { it.name == name }.body()

    /** The same class under another name, its methods moved with it, as a second copy of Threads' code would look. */
    private fun copy(stock: ClassDef, type: String): ClassDef = ImmutableClassDef(
        type, stock.accessFlags, stock.superclass, stock.interfaces, stock.sourceFile, stock.annotations,
        emptyList<Field>(),
        stock.methods.map {
            ImmutableMethod(type, it.name, it.parameters, it.returnType, it.accessFlags, it.annotations,
                it.hiddenApiRestrictions, it.implementation)
        },
    )

    private fun Instruction.assertRangeCall(where: String, hook: String, start: Int, count: Int) {
        assertEquals(where, Opcode.INVOKE_STATIC_RANGE, opcode)
        assertEquals(where, hook, getReference<MethodReference>().toString())
        this as RegisterRangeInstruction
        assertEquals(where, listOf(start, count), listOf(startRegister, registerCount))
    }

    private fun TwoRegisterInstruction.pair() = listOf(registerA, registerB)

    private fun FieldReference.isNone() = definingClass == TDS_SHAPE && name == "none"

    private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    private fun Method.signature() = name + "(" + parameterTypes.joinToString("") + ")" + returnType

    private fun Method.same(other: MethodReference) = definingClass == other.definingClass && name == other.name &&
        returnType == other.returnType && parameterTypes.map { it.toString() } == other.parameterTypes.map { it.toString() }

    /** Opcodes, with a goto read as a goto however far an insert pushed it. */
    private fun List<Instruction>.kinds() = map {
        when (it.opcode) {
            Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
            else -> it.opcode
        }
    }

    private class Hand(
        val screen: String, val gate: Int, val gateRegister: Int,
        val content: String, val background: Int, val colorRegister: Int, val barCall: Int, val barModifierRegister: Int,
        val loop: String, val buttonCall: Int, val tabModifierRegister: Int, val selectedRegister: Int,
        val modifier: String, val shape: String, val padding: String, val layer: String, val layerMask: Int, val paint: String,
    )

    private companion object {
        /** What 512708508 holds, read off by hand from its dex. */
        val BY_HAND = mapOf(
            "512708508" to Hand(
                screen = "LX/1mK;", gate = 891, gateRegister = 120,
                content = "LX/7dI;", background = 1058, colorRegister = 10, barCall = 1155, barModifierRegister = 51,
                loop = "LX/1yB;", buttonCall = 290, tabModifierRegister = 22, selectedRegister = 31,
                modifier = "LX/4uC;", shape = "LX/4uH;",
                padding = "LX/1xl;->A0J(LX/4uC;FF)LX/4uC;",
                layer = "LX/0b2;->A02(LX/4uC;LX/4uH;FFFFFFFIIJZ)LX/4uC;",
                layerMask = 0x7e7df,
                paint = "LX/0aV;->A01(LX/4uC;LX/4uH;J)LX/4uC;",
            ),
        )

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Fixture>()
    }
}
