/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What resolveScreenshots walks: the secure window helper and its builders, their conditions and the
 * three screens. MessageMenuFixtureTest slices these in too, since the whole patch must not warn.
 */
internal fun Method.isScreenshotSlice(): Boolean {
    if (definingClass == SECRET_VIEWER) return true
    val code = implementation?.instructions ?: return false
    return code.any { i ->
        val ref = (i as? ReferenceInstruction)?.reference
        val text = ref?.toString().orEmpty()
        text == "Landroid/view/Window;->addFlags(I)V" || text == "Landroid/view/SurfaceView;->setSecure(Z)V" ||
            text == "Landroid/view/WindowManager\$LayoutParams;->flags:I" ||
            (ref is MethodReference && ref.name == "<init>" && ref.parameterTypes.firstOrNull()?.toString() == "Landroid/view/Window;") ||
            (name == "run" && ref is FieldReference && ref.type == "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;") ||
            (name == "run" && ref is FieldReference && text == "Lorg/telegram/tgnet/TLRPC\$Message;->noforwards:Z")
    }
}

/** Every spot that blocks screen capture for protected content, in every declared build. */
class ScreenshotsFixtureTest {
    private fun operand(i: Instruction) = listOf(i.opcode, i.namedRegisters(), i.controlRef())

    @Test fun `each check hands its answer over right before Telegram acts on it, and the code is otherwise unchanged`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classesWhere(build, { true }) { it.isScreenshotSlice() }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val plan = context.resolveScreenshots()
            assertEquals("${build.name}: ${plan.missing}", null, plan.missing)
            assertEquals(build.name, listOf(ScreenshotSite.CONDITION, ScreenshotSite.CONDITION, ScreenshotSite.CELL,
                ScreenshotSite.VIEWER, ScreenshotSite.STORY, ScreenshotSite.TRANSLATE), plan.targets.map { it.second })
            val before = plan.targets.map { (method, _) -> method.controlBody().map(::operand) }
            plan.apply()
            plan.targets.forEachIndexed { n, (method, site) ->
                val after = method.controlBody()
                val hooks = after.indices.filter { after[it].controlRef()?.startsWith(SCREENSHOTS) == true }
                val wanted = when (site) {
                    ScreenshotSite.VIEWER -> List(3) { SCREENSHOTS_PROTECTED } + SCREENSHOTS_SECRET
                    ScreenshotSite.STORY -> listOf(SCREENSHOTS_STORY)
                    ScreenshotSite.CONDITION -> listOf(SCREENSHOTS_PROTECTED, SCREENSHOTS_SECRET)
                    else -> listOf(SCREENSHOTS_PROTECTED)
                }
                assertEquals("${build.name} $site", wanted.sorted(), hooks.mapNotNull { after[it].controlRef() }.sorted())
                val added = mutableSetOf<Int>()
                for (at in hooks) {
                    val invoke = after[at] as RegisterRangeInstruction
                    val secret = after[at].controlRef() == SCREENSHOTS_SECRET
                    assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, after[at].opcode)
                    assertEquals(build.name, 1, invoke.registerCount)
                    assertEquals(build.name, if (secret) Opcode.MOVE_RESULT_OBJECT else Opcode.MOVE_RESULT, after[at + 1].opcode)
                    assertEquals(build.name, invoke.startRegister, (after[at + 1] as OneRegisterInstruction).registerA)
                    added += listOf(at, at + 1)
                    if (secret) {
                        // Cast back, so the verifier still sees the secret chat Telegram read.
                        assertEquals(build.name, Opcode.CHECK_CAST, after[at + 2].opcode)
                        assertEquals(build.name, ENCRYPTED_CHAT, after[at + 2].controlRef())
                        assertEquals(build.name, invoke.startRegister, (after[at + 2] as OneRegisterInstruction).registerA)
                        added += at + 2
                    }
                    val next = after[if (secret) at + 3 else at + 2]
                    when {
                        site == ScreenshotSite.STORY -> assertEquals("${build.name}: the story's answer goes over first", 0, at)
                        site == ScreenshotSite.VIEWER || secret -> {
                            assertEquals(build.name, Opcode.IF_NEZ, next.opcode)
                            assertEquals(build.name, invoke.startRegister, (next as OneRegisterInstruction).registerA)
                        }
                        // 13.4's conditions jump to `return true` on a yes; 13.3's jumped to `return false` on a no.
                        site == ScreenshotSite.CONDITION -> {
                            assertEquals(build.name, true, next.opcode == Opcode.IF_NEZ || next.opcode == Opcode.IF_EQZ)
                            assertEquals(build.name, invoke.startRegister, (next as OneRegisterInstruction).registerA)
                        }
                        else -> {
                            assertEquals(build.name, Opcode.IF_EQZ, next.opcode)
                            assertEquals(build.name, invoke.startRegister, (next as OneRegisterInstruction).registerA)
                        }
                    }
                    if (secret) {
                        // Handed over straight from the secret chat field Telegram reads.
                        val read = after[at - 1]
                        assertEquals(build.name, Opcode.IGET_OBJECT, read.opcode)
                        assertEquals(build.name, ENCRYPTED_CHAT, ((read as ReferenceInstruction).reference as FieldReference).type)
                        assertEquals(build.name, invoke.startRegister, (read as OneRegisterInstruction).registerA)
                    }
                }
                val without = after.indices.filter { it !in added }.map { operand(after[it]) }
                assertEquals("${build.name} $site: stock code stays", before[n], without)
            }
            // In each condition the secret chat goes over first, then the chat's own answer.
            for ((method, site) in plan.targets.filter { it.second == ScreenshotSite.CONDITION }) {
                val after = method.controlBody()
                val hook = after.indexOfFirst { it.controlRef() == SCREENSHOTS_PROTECTED }
                val secret = after.indexOfFirst { it.controlRef() == SCREENSHOTS_SECRET }
                assertEquals("${build.name} $site", true, secret in 0 until hook)
            }
            // The message cell hands over the message's noforwards answer, read right before the hook.
            // Its paid media and view-once checks come after and are left as they were.
            val (cell, _) = plan.targets.single { it.second == ScreenshotSite.CELL }
            val after = cell.controlBody()
            val hook = after.indexOfFirst { it.controlRef() == SCREENSHOTS_PROTECTED }
            assertEquals(build.name, Opcode.IGET_BOOLEAN, after[hook - 1].opcode)
            assertEquals(build.name, "Lorg/telegram/tgnet/TLRPC\$Message;->noforwards:Z", after[hook - 1].controlRef())
            assertEquals(build.name, (after[hook - 1] as OneRegisterInstruction).registerA, (after[hook] as RegisterRangeInstruction).startRegister)
        }
    }

    @Test fun `the timed viewer hands its window and message over before anything else runs`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classesWhere(build, { true }) { it.isScreenshotSlice() }
            val plan = PatchContexts.of(ExtensionDex.classes() + classes).resolveTimedViewer()
            assertEquals("${build.name}: ${plan.missing}", null, plan.missing)
            val method = plan.method!!
            assertEquals(build.name, SECRET_VIEWER, method.definingClass)
            assertEquals(build.name, "Landroid/view/WindowManager\$LayoutParams;", plan.params!!.type)
            // Moving the code can add or drop the padding in front of its data tables.
            fun stock(code: List<Instruction>) = code.filter { it.opcode != Opcode.NOP }.map(::operand)
            val before = stock(method.controlBody())
            plan.apply()
            val after = method.controlBody()
            assertEquals(build.name, listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC),
                after.take(4).map { it.opcode })
            val self = method.implementation!!.registerCount - method.parameterTypes.size - 1
            assertEquals("${build.name}: this", listOf(0, self), after[0].namedRegisters())
            assertEquals("${build.name}: the window's params", plan.params.toString(), (after[1] as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the message", listOf(1, self + 1), after[2].namedRegisters())
            assertEquals(build.name, SCREENSHOTS_TIMED, after[3].controlRef())
            assertEquals("${build.name}: stock code stays", before, stock(after.drop(4)))
        }
    }

    @Test fun `a protected video Telegram plays in another quality meets the same checks, since none of them reads the quality`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classesWhere(build, { true }) { it.isScreenshotSlice() || it.readsVideoQualities() }
            val plan = PatchContexts.of(ExtensionDex.classes() + classes).resolveScreenshots()
            assertEquals("${build.name}: ${plan.missing}", null, plan.missing)
            // PhotoViewer and the preloader pick a quality from these; the checks decide from the message and its chat alone.
            val readers = classes.flatMap { it.methods }.filter { it.readsVideoQualities() }
            assertTrue("${build.name}: Telegram reads a video's other qualities", readers.isNotEmpty())
            assertEquals(build.name, emptyList<String>(), plan.targets.filter { it.first.readsVideoQualities() }.map { it.first.toString() })
            assertEquals(build.name, emptyList<String>(), readers.filter { it.isScreenshotSlice() }.map { it.toString() })
        }
    }

    private fun Method.readsVideoQualities() = implementation?.instructions?.any {
        (it as? ReferenceInstruction)?.reference?.toString() == "Lorg/telegram/tgnet/TLRPC\$MessageMedia;->alt_documents:Ljava/util/ArrayList;"
    } == true

    @Test fun `a build without the timed viewer's window says so and changes nothing`() {
        val build = Fixtures.declaredBuilds().first()
        val classes = FixtureDex.classesWhere(build, { true }) { it.isScreenshotSlice() }.filter { it.type != SECRET_VIEWER }
        assertNotNull(PatchContexts.of(ExtensionDex.classes() + classes).resolveTimedViewer().missing)
    }
}
