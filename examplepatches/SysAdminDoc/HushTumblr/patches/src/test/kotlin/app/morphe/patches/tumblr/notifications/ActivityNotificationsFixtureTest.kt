/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.notifications

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

@Category(FixtureTests::class)
class ActivityNotificationsFixtureTest {
    @Test
    fun `a missing response refuses before adding the interface bridge or enabling either build fact`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, setOf(ACTIVITY_MODEL, ACTIVITY_TYPE))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            assertThrows(PatchException::class.java) { filterActivityNotificationsPatch.execute(context) }
            val native = context.mutableClassDefBy(ACTIVITY_MODEL)
            assertFalse(HUSH_ACTIVITY in native.interfaces)
            assertFalse(native.methods.any { it.name == "hushNotificationType" })
            for (status in listOf("filterActivityNotifications", "activityNotificationList")) {
                val enabled = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == status }
                assertEquals(0, (enabled.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    @Test
    fun `the activity list is filtered while its pagination and the separate push response stay intact`() {
        for (build in Fixtures.declaredBuilds()) {
            val push = "Lcom/tumblr/rumblr/response/NotificationsResponse;"
            val classes = FixtureDex.classes(build, setOf(ACTIVITY_RESPONSE, ACTIVITY_MODEL, ACTIVITY_TYPE, push) + mutualClasses(build))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            val original = classes.getValue(ACTIVITY_RESPONSE).methods.single {
                it.name == "<init>" && it.parameterTypes.size == 2
            }
            filterActivityNotificationsPatch.execute(context)
            val patched = context.mutableClassDefBy(ACTIVITY_RESPONSE).methods.single {
                it.name == "<init>" && it.parameterTypes.size == 2
            }.instructionList()
            assertEquals(Opcode.INVOKE_STATIC_RANGE, patched[0].opcode)
            assertEquals(ACTIVITY_FILTER_HOOK, patched[0].methodRef().toString())
            assertEquals(1, (patched[0] as RegisterRangeInstruction).startRegister)
            assertEquals(1, (patched[0] as RegisterRangeInstruction).registerCount)
            assertEquals(Opcode.MOVE_RESULT_OBJECT, patched[1].opcode)
            assertEquals(1, (patched[1] as OneRegisterInstruction).registerA)
            assertEquals(original.instructionList().map { it.opcode }, patched.drop(2).map { it.opcode })
            val pagination = patched.single { it.fieldRef()?.name == "links" }
            assertEquals(2, (pagination as TwoRegisterInstruction).registerA)
            assertEquals("Lcom/tumblr/rumblr/model/PaginationLink;", pagination.fieldRef()!!.type)
            for (method in context.mutableClassDefBy(push).methods) {
                assertFalse("${build.name}: push response remains unfiltered", method.instructionList().any {
                    it.methodRef()?.definingClass == ACTIVITY_FILTER
                })
            }
            for (status in listOf("filterActivityNotifications", "activityNotificationList", "mutualActivity", "mutedActivity")) {
                val enabled = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == status }
                assertEquals(1, (enabled.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    @Test
    fun `one nullable enum-name default on the native interface serves every activity implementation`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, setOf(ACTIVITY_RESPONSE, ACTIVITY_MODEL, ACTIVITY_TYPE) + mutualClasses(build))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            filterActivityNotificationsPatch.execute(context)
            val native = context.mutableClassDefBy(ACTIVITY_MODEL)
            assertTrue(HUSH_ACTIVITY in native.interfaces)
            val bridge = native.methods.single { it.name == "hushNotificationType" }
            assertTrue(AccessFlags.PUBLIC.isSet(bridge.accessFlags))
            assertFalse(AccessFlags.ABSTRACT.isSet(bridge.accessFlags))
            val body = bridge.instructionList()
            assertEquals(listOf(Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ,
                Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4,
                Opcode.RETURN_OBJECT), body.map { it.opcode })
            assertEquals("$ACTIVITY_MODEL->getType()$ACTIVITY_TYPE", body[0].methodRef().toString())
            assertEquals("Ljava/lang/Enum;->name()Ljava/lang/String;", body[3].methodRef().toString())
            val absentAddress = body.take(6).sumOf { it.codeUnits }
            assertEquals(absentAddress, body.take(2).sumOf { it.codeUnits } + (body[2] as OffsetInstruction).codeOffset)
            assertEquals(0, (body[6] as NarrowLiteralInstruction).narrowLiteral)
        }
    }

    @Test
    fun `each item about one blog hands over its mutual flag, and the request and the filter button reach the extension`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, setOf(ACTIVITY_RESPONSE, ACTIVITY_MODEL, ACTIVITY_TYPE) + mutualClasses(build))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            val plan = context.resolveMutualActivity()
            val request = plan.request.instructionList().map { it.toString() to it.opcode }
            val button = plan.button.instructionList().map { it.opcode }

            filterActivityNotificationsPatch.execute(context)

            for (bridge in MUTUAL_ACTIVITY_BRIDGES) {
                val model = context.mutableClassDefBy(bridge.model)
                assertTrue("${build.name}: ${bridge.model}", HUSH_MUTUAL_ACTIVITY in model.interfaces)
                val body = model.methods.single { it.name == "hushFromMutual" }.instructionList()
                assertEquals(listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN), body.map { it.opcode })
                val getter = model.methods.single { it.toString() == body[0].methodRef().toString() }
                val flag = getter.instructionList().first().fieldRef()
                assertEquals("${build.name}: ${bridge.model} reads one flag of its own", "Z", flag?.type)
            }
            val asked = plan.request.instructionList()
            assertEquals(ACTIVITY_REQUEST_HOOK, asked[plan.requestAt].methodRef().toString())
            assertEquals(plan.options, (asked[plan.requestAt] as RegisterRangeInstruction).startRegister)
            assertEquals(Opcode.MOVE_RESULT_OBJECT, asked[plan.requestAt + 1].opcode)
            assertEquals(plan.options, (asked[plan.requestAt + 1] as OneRegisterInstruction).registerA)
            val sent = asked[plan.requestAt + 2]
            assertEquals(ACTIVITY_SERVICE, sent.methodRef()!!.definingClass)
            assertEquals("${build.name}: the options are the request's second argument, after the service and the blog",
                plan.options, sent.namedRegisters()[2])
            assertEquals(request.map { it.second }, asked.filterIndexed { index, _ -> index != plan.requestAt && index != plan.requestAt + 1 }.map { it.opcode })
            assertTrue("${build.name}: rollups is the option Tumblr's own Custom filter sets", rollups.getValue(build))
            val drawn = plan.button.instructionList()
            assertEquals(ACTIVITY_LABEL_HOOK, drawn[plan.labelAt].methodRef().toString())
            assertEquals(Opcode.MOVE_RESULT_OBJECT, drawn[plan.labelAt + 1].opcode)
            assertEquals(plan.label, (drawn[plan.labelAt + 1] as OneRegisterInstruction).registerA)
            assertEquals(button, drawn.filterIndexed { index, _ -> index != plan.labelAt && index != plan.labelAt + 1 }.map { it.opcode })
        }
    }

    @Test
    fun `each item about one post hands over its mute flag and the post it's on`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, setOf(ACTIVITY_RESPONSE, ACTIVITY_MODEL, ACTIVITY_TYPE) + mutualClasses(build))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            filterActivityNotificationsPatch.execute(context)

            for (bridge in MUTED_ACTIVITY_BRIDGES) {
                val model = context.mutableClassDefBy(bridge.model)
                assertTrue("${build.name}: ${bridge.model}", HUSH_MUTED_ACTIVITY in model.interfaces)
                // Tumblr's own toString reads its fields in the order it names them.
                val text = model.methods.single { it.name == "toString" }
                val fields = text.instructionList().mapNotNull { it.fieldRef()?.toString() }
                val labels = text.strings().filter { it.endsWith("=") }
                assertEquals("${build.name}: ${bridge.model}", labels.size, fields.size)
                for ((name, label) in listOf("hushPostMuted" to ", isMuted=", "hushTargetPost" to ", targetPostId=")) {
                    val getter = model.methods.single { it.name == name }.instructionList().first().methodRef().toString()
                    val field = model.methods.single { it.toString() == getter }.instructionList().first().fieldRef().toString()
                    assertEquals("${build.name}: ${bridge.model} $name", fields[labels.indexOf(label)], field)
                }
            }
        }
    }

    @Test
    fun `the activity screen asks about its empty list and its next link once both are known`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = FixtureDex.classes(build, setOf(ACTIVITY_RESPONSE, ACTIVITY_MODEL, ACTIVITY_TYPE) + mutualClasses(build))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            val plan = context.resolveActivityPaging()
            val before = plan.state.instructionList().map { it.opcode }

            filterActivityNotificationsPatch.execute(context)

            val body = plan.state.instructionList()
            assertEquals("isEmpty", body[plan.at - 2].methodRef()!!.name)
            assertEquals(ACTIVITY_EMPTY_HOOK, body[plan.at].methodRef().toString())
            assertEquals(listOf(plan.empty, plan.next), body[plan.at].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT, body[plan.at + 1].opcode)
            assertEquals(plan.empty, (body[plan.at + 1] as OneRegisterInstruction).registerA)
            assertEquals(ACTIVITY_NEXT_HOOK, body[plan.at + 2].methodRef().toString())
            assertEquals(listOf(plan.next), body[plan.at + 2].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT_OBJECT, body[plan.at + 3].opcode)
            assertEquals(plan.next, (body[plan.at + 3] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: the answer is what the state keeps", plan.empty, (body[plan.at + 4] as TwoRegisterInstruction).registerA)
            assertEquals(before, body.filterIndexed { index, _ -> index !in plan.at until plan.at + 4 }.map { it.opcode })
            val stored = body.indices.single { body[it].opcode == Opcode.IPUT_OBJECT && (body[it] as TwoRegisterInstruction).registerA == plan.next }
            assertTrue("${build.name}: the state keeps the link Tumblr's server sent", stored < plan.at)
        }
    }

    @Test
    fun `a model that lost its mutual flag refuses before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val gone = "Lcom/tumblr/rumblr/model/activity/BoopActivityNotificationJsonAdapter;"
            val classes = FixtureDex.classes(build, setOf(ACTIVITY_RESPONSE, ACTIVITY_MODEL, ACTIVITY_TYPE) + mutualClasses(build) - gone)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            assertThrows(PatchException::class.java) { filterActivityNotificationsPatch.execute(context) }
            assertFalse(HUSH_ACTIVITY in context.mutableClassDefBy(ACTIVITY_MODEL).interfaces)
            assertFalse(HUSH_MUTUAL_ACTIVITY in context.mutableClassDefBy(MUTUAL_ACTIVITY_BRIDGES.first().model).interfaces)
        }
    }

    /** The models with a mutual flag and their adapters, then the request, the screen's state and the filter button, which R8 renames. */
    private fun mutualClasses(build: File): Set<String> = mutualClasses.getOrPut(build) {
        (MUTUAL_ACTIVITY_BRIDGES + MUTED_ACTIVITY_BRIDGES).flatMap { listOf(it.model, it.adapter) }.toSet() +
            FixtureDex.methodsWhere(build, { true }) { method ->
                val strings = method.strings()
                if ("rollups" in strings) rollups[build] = true
                strings.any { it == ACTIVITY_STATE_TEXT || it.startsWith(ACTIVITY_FILTER_NOTE) } ||
                    method.instructionList().any { it.methodRef()?.definingClass == ACTIVITY_SERVICE }
            }.map { it.definingClass }
    }

    private companion object {
        /** One read through the whole APK for each build, not one for each test. */
        val mutualClasses = mutableMapOf<File, Set<String>>()

        /** The builds whose own code still sets the rollups option. */
        val rollups = mutableMapOf<File, Boolean>()
    }
}
