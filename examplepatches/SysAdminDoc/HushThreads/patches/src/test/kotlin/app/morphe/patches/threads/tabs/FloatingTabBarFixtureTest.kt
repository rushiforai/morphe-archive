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
 * background and rounded shape. What 512908289 holds was read off by hand.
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
            // The compose button's hook goes in above the background; its own test reads it.
            val composeCall = context.composeButtonSites(sites).call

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
            val patchedContent = context.patched(sites.content).withoutComposeHook(composeCall)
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

    /**
     * The compose button Threads keeps under the overlaid bar: its modifier goes through the
     * extension with what the lambda Threads hands it for how far the bar has slid away answers, and
     * the extension's fade stub is written to call Threads' own graphics layer with both scales and
     * the alpha. What 512908288 holds was read off by hand.
     */
    @Test
    fun `each declared build fades the compose button through the extension`() {
        val hook = ExtensionDex.classDef(FLOATING_TAB_BAR).methods.single { it.signature() == BUTTON_HOOK.substringAfter("->") }
        assertTrue(BUTTON_HOOK, AccessFlags.STATIC.isSet(hook.accessFlags) && AccessFlags.PUBLIC.isSet(hook.accessFlags))

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = context(build)
            val sites = context.floatingTabBarSites()
            val compose = context.composeButtonSites(sites)
            val content = sites.content.body()
            composeByHand[where.substringAfterLast('-').substringBefore('.')]?.let { hand ->
                assertEquals(where, hand.call, compose.call)
                assertEquals(where, hand.modifierRegister, compose.modifierRegister)
                assertEquals(where, hand.slideRegister, compose.slideRegister)
                assertEquals(where, hand.button, content[compose.call].getReference<MethodReference>().toString())
            }
            assertEquals(where, "$TDS_SHAPE->none:${sites.shape}", compose.noneShape)
            // Read apart from the search: a call answering nothing before the overlaid bar is painted,
            // handed a lambda last made, by layout, as a class whose invoke boxes what the getter of
            // the state the screen makes at its check answers.
            val button = content[compose.call].getReference<MethodReference>()!!
            assertEquals(where, "V", button.returnType)
            assertTrue(where, compose.call < sites.background)
            val state = sites.screen.body()[sites.gate - 3].getReference<MethodReference>()!!.returnType
            val getter = FixtureDex.classes(build, setOf(state)).values.single().methods
                .single { !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "F" }
            var register = compose.slideRegister
            var made: String? = null
            var from = compose.call
            while (made == null) {
                from = (from - 1 downTo 0).first { content[it].writesRegister(register) || content[it].opcode == Opcode.NEW_INSTANCE &&
                    (content[it] as OneRegisterInstruction).registerA == register }
                val write = content[from]
                when (write.opcode) {
                    Opcode.NEW_INSTANCE -> made = write.getReference<TypeReference>()!!.type
                    Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> register = (write as TwoRegisterInstruction).registerB
                    Opcode.CHECK_CAST -> Unit
                    else -> throw AssertionError("$where: the slide's lambda is last written by ${write.opcode} at $from")
                }
            }
            val invoke = FixtureDex.classes(build, setOf(made)).values.single().methods
                .single { it.name == "invoke" && it.parameterTypes.isEmpty() }.body()
            assertTrue("$where: $made boxes ${getter.definingClass}->${getter.name}", invoke.indices.any { at ->
                invoke[at].getReference<MethodReference>()?.let { it.definingClass == state && it.name == getter.name && it.returnType == "F" } == true &&
                    invoke.getOrNull(at + 2)?.getReference<MethodReference>()?.toString() == "Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;"
            })

            floatingTabBarPatch.execute(context)

            // The button's modifier and the slide's lambda copied low, the lambda asked, the hook,
            // then the button's own call.
            val patched = context.patched(sites.content)
            val at = compose.call
            val (heldModifier, heldHidden) = compose.locals
            assertEquals(where, content.take(at).kinds(), patched.take(at).kinds())
            assertEquals(where, Opcode.MOVE_OBJECT_FROM16, patched[at].opcode)
            assertEquals(where, listOf(heldModifier, compose.modifierRegister), (patched[at] as TwoRegisterInstruction).pair())
            assertEquals(where, Opcode.MOVE_OBJECT_FROM16, patched[at + 1].opcode)
            assertEquals(where, listOf(heldHidden, compose.slideRegister), (patched[at + 1] as TwoRegisterInstruction).pair())
            val asked = patched[at + 2] as FiveRegisterInstruction
            assertEquals(where, Opcode.INVOKE_INTERFACE, asked.opcode)
            assertEquals(where, "Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;", asked.getReference<MethodReference>().toString())
            assertEquals(where, listOf(heldHidden), listOf(asked.registerC).take(asked.registerCount))
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, patched[at + 3].opcode)
            assertEquals(where, heldHidden, (patched[at + 3] as OneRegisterInstruction).registerA)
            val call = patched[at + 4] as FiveRegisterInstruction
            assertEquals(where, Opcode.INVOKE_STATIC, call.opcode)
            assertEquals(where, BUTTON_HOOK, call.getReference<MethodReference>().toString())
            assertEquals(where, listOf(heldModifier, heldHidden), listOf(call.registerC, call.registerD).take(call.registerCount))
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, patched[at + 5].opcode)
            assertEquals(where, compose.modifierRegister, (patched[at + 5] as OneRegisterInstruction).registerA)
            assertEquals(where, Opcode.CHECK_CAST, patched[at + 6].opcode)
            assertEquals(where, sites.modifier, patched[at + 6].getReference<TypeReference>()!!.type)
            assertEquals(where, button.toString(), patched[at + 7].getReference<MethodReference>().toString())
            assertEquals(where, content.subList(at, sites.background).kinds(), patched.subList(at + 7, sites.background + 7).kinds())

            // The fade: the clip's graphics layer, both scales and the alpha passed, TdsShape.none's outline unclipped.
            val fade = context.stub("fade")
            val layer = fade.single { it.opcode == Opcode.INVOKE_STATIC_RANGE } as RegisterRangeInstruction
            assertEquals(where, sites.layer.toString(), layer.getReference<MethodReference>().toString())
            assertEquals(where, listOf(0, 14), listOf(layer.startRegister, layer.registerCount))
            val mask = fade.single { it.opcode == Opcode.CONST } as NarrowLiteralInstruction
            assertEquals(where, sites.layerMask and FADE_DEFAULTS.inv(), mask.narrowLiteral)
            assertEquals(where, 10, (mask as OneRegisterInstruction).registerA)
            assertEquals(where, compose.noneShape, fade.single { it.opcode == Opcode.SGET_OBJECT }.getReference<FieldReference>().toString())
            // p0 is v14, the scale p1 is v15 and the alpha p2 is v16.
            val moved = fade.filter { it.opcode == Opcode.MOVE_FROM16 }.map { (it as TwoRegisterInstruction).pair() }
            assertEquals(where, listOf(listOf(2, 15), listOf(3, 15), listOf(4, 16)), moved)
            val clip = fade.last { (it as? OneRegisterInstruction)?.registerA == 13 } as NarrowLiteralInstruction
            assertEquals("$where: the fade clips", 0, clip.narrowLiteral)
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a branch onto the compose button's call is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sites = context.floatingTabBarSites()
            val call = context.composeButtonSites(sites).call
            // A goto onto the button's call from right above it: the same code, reached by a branch.
            context.mutableClassDefBy(sites.content.definingClass).findMutableMethodOf(sites.content).apply {
                addInstructionsWithLabels(call, "goto :x", ExternalLabel("x", getInstruction(call)))
            }
            val error = assertThrows(build.name, PatchException::class.java) { floatingTabBarPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("the call of the compose button") &&
                error.message.orEmpty().contains("not only by falling from the instruction above"))
            assertUnchanged(build.name, context)
            assertButtonUnchanged(build.name, context)
        }
    }

    /** Nothing calls the compose button's hook and the fade stub is as the extension ships it. */
    private fun assertButtonUnchanged(where: String, context: BytecodePatchContext) {
        context.classDefForEach { classDef ->
            if (classDef.type == FLOATING_TAB_BAR) return@classDefForEach
            classDef.methods.forEach { method ->
                assertFalse("$where: ${classDef.type}->${method.name} calls the compose button's hook",
                    method.body().any { it.getReference<MethodReference>()?.toString() == BUTTON_HOOK })
            }
        }
        val shipped = ExtensionDex.classDef(FLOATING_TAB_BAR).methods.single { it.name == "fade" }.body()
        assertEquals("$where fade", shipped.map { it.opcode }, context.stub("fade").map { it.opcode })
    }

    /** The patched content without the compose button's hook, the seven instructions its own test reads. */
    private fun List<Instruction>.withoutComposeHook(call: Int) = take(call) + drop(call + 7)

    private fun Instruction.writesRegister(register: Int) = opcode.setsRegister() && (this as? OneRegisterInstruction)?.registerA == register

    private class ComposeHand(val call: Int, val modifierRegister: Int, val slideRegister: Int, val button: String)

    /**
     * What 512908288 holds for the compose button, read off by hand from its dex: `LX/8vT;->invoke`
     * hands the button the lambda `LX/9nU;` makes for its case 0x17, which boxes `LX/1tR;->A01()F`.
     */
    private val composeByHand = mapOf(
        "512908288" to ComposeHand(1204, 49, 51,
            "LX/5aX;->A00(LX/0LM;LX/0CE;LX/0CE;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;IIJ)V"),
    )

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
        // The classes whose getters of a size those methods call, the bar's hiding state among them.
        val sized = methods.flatMap { it.body() }.filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .mapNotNull { it.getReference<MethodReference>() }
            .filter { it.parameterTypes.isEmpty() && it.returnType == "F" }.map { it.definingClass }
        // Since 459 the compose button gets the slide as a lambda the screen's content makes, and
        // that lambda reads the bar's hiding state, so the lambdas those methods make come along too.
        val lambdas = methods.flatMap { it.body() }.filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { it.getReference<TypeReference>()?.type }.toSet()
        val second = FixtureDex.classes(build, clips + made + sized + lambdas + TDS_SHAPE).values
        val layers = second.filter { it.type in clips }.flatMap { it.methods }.flatMap { it.body() }
            .filter { it.opcode == Opcode.INVOKE_STATIC_RANGE }.mapNotNull { it.getReference<MethodReference>()?.definingClass }.toSet()
        val slid = second.filter { it.type in lambdas }.flatMap { it.methods }.flatMap { it.body() }
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }.mapNotNull { it.getReference<MethodReference>() }
            .filter { it.parameterTypes.isEmpty() && it.returnType == "F" }.map { it.definingClass }
        val third = FixtureDex.classes(build, layers + slid).values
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
        /** What 512908289 holds, read off by hand from its dex. */
        val BY_HAND = mapOf(
            "512908289" to Hand(
                screen = "LX/1cW;", gate = 1210, gateRegister = 130,
                content = "LX/8hF;", background = 1247, colorRegister = 6, barCall = 1330, barModifierRegister = 49,
                loop = "LX/1tN;", buttonCall = 290, tabModifierRegister = 22, selectedRegister = 31,
                modifier = "LX/Bfm;", shape = "LX/03O;",
                padding = "LX/1tK;->A0J(LX/Bfm;FF)LX/Bfm;",
                layer = "LX/0TB;->A02(LX/Bfm;LX/03O;FFFFFFFIIJZ)LX/Bfm;",
                layerMask = 0xfe7df,
                paint = "LX/0SV;->A01(LX/Bfm;LX/03O;J)LX/Bfm;",
            ),
        )

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Fixture>()
    }
}
