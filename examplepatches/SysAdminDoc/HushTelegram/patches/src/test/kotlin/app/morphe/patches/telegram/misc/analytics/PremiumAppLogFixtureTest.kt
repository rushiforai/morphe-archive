/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.analytics

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.util.names.origRef
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.insertAtControlFlowLabel
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy

/** A whole-fixture census, followed by mutation of only the handful of report-owning classes. */
class PremiumAppLogFixtureTest {
    @Test
    fun `every app-log constructor has a classified payload and operational callers remain explicit`() {
        for (build in Fixtures.declaredBuilds()) {
            val builders = hosts(build).flatMap { it.methods }.filter(::buildsAppLog)
            assertEquals("${build.name}: complete constructor census", 6, builders.size)
            assertEquals(6, builders.sumOf { method -> method.instructions().count { it.call()?.let { call ->
                call.origDefiningClass == SAVE_APP_LOG && call.origName == "<init>"
            } == true } })
            val classified = builders.filter { method -> method.strings().any { it in CLASSIFIED_TYPES } }
            assertEquals("five literal types and one dynamic push-token batch", 5, classified.size)
            assertEquals(CLASSIFIED_TYPES, classified.flatMap { it.strings().filter { type -> type in CLASSIFIED_TYPES } }.toSet())
            for (event in AppLogEvent.entries) {
                val method = builders.single { event.type in it.strings() }
                val strings = method.strings()
                when (event) {
                    AppLogEvent.SHOW -> assertTrue("view origin", "source" in strings)
                    AppLogEvent.TAP -> assertTrue("chosen feature", "item" in strings)
                    AppLogEvent.DUAL_CAMERA -> assertTrue("phone maker and model", "device" in strings)
                    else -> assertTrue("accept/cancellation carry JSON null", method.instructions().any {
                        it.opcode == Opcode.NEW_INSTANCE && it.reference() == JSON_NULL
                    })
                }
            }
            val push = (builders - classified.toSet()).single()
            assertEquals("operational registration owner", "Lorg/telegram/messenger/PushListenerController;", push.definingClass)
            assertTrue(push.strings().containsAll(listOf("fcm", "hcm", "_token_request", "_token_response")))
            assertEquals("both token timing events share one batch", 2, push.instructions().count {
                it.opcode == Opcode.NEW_INSTANCE && it.reference() == APP_EVENT
            })
            assertEquals(2, push.instructions().count { it.opcode == Opcode.NEW_INSTANCE && it.reference() == JSON_NULL })
            assertTrue(push.instructions().any { it.call()?.origName == "setRegId" })
            assertTrue(push.instructions().any { it.reference() == "Lorg/telegram/messenger/SharedConfig;->pushStringGetTimeStart:J" })
            assertTrue(push.instructions().any { it.reference() == "Lorg/telegram/messenger/SharedConfig;->pushStringGetTimeEnd:J" })
            val camera = builders.single { "android_dual_camera" in it.strings() }
            assertTrue("camera support payload", "device" in camera.strings())
            for (field in listOf("MANUFACTURER", "MODEL")) assertTrue(camera.instructions().any {
                it.reference() == "Landroid/os/Build;->$field:Ljava/lang/String;"
            })
            assertTrue("camera state logging stays after the request", camera.instructions().indices.any {
                stateSave(camera.instructions().drop(it)) > 0
            })
        }
    }

    @Test
    fun `all verified interactions gain send guards while every stock operation branch and payload survives`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = hosts(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val hooks = context.resolveAppLogHooks()
            assertEquals(AppLogEvent.entries.toSet(), hooks.keys)
            val before = hooks.mapValues { ImmutableMethod.of(it.value.method) }
            val stock = classes.flatMap { it.methods }.filter { method -> buildsAppLog(method) &&
                method.strings().none { it in CLASSIFIED_TYPES } }
            assertEquals("push-token reporting is retained", 1, stock.size)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { disableAnalyticsPatch.execute(context) })
            for ((event, hook) in hooks) {
                val original = before.getValue(event)
                val old = original.instructions()
                val after = hook.method.instructions()
                assertEquals("$event injects exactly four instructions", old.size + 4, after.size)
                assertTrue(after[hook.index].opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO))
                assertEquals(event.type, after[hook.index].string())
                assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_NEZ),
                    after.subList(hook.index + 1, hook.index + 4).map { it.opcode })
                assertEquals("$ANALYTICS->${event.hook}(Ljava/lang/String;)Z", after[hook.index + 1].reference())
                assertEquals("$event retains every original operand and reference", old.map(::operation),
                    (after.take(hook.index) + after.drop(hook.index + 4)).map(::operation))
                assertEquals(original.implementation!!.registerCount, hook.method.implementation!!.registerCount)
                val oldFlow = ControlFlow.of(original)
                val newFlow = ControlFlow.of(hook.method)
                fun moved(index: Int) = index + if (index >= hook.index) 4 else 0
                fun entry(index: Int) = if (index == hook.index) hook.index else moved(index)
                for (index in old.indices) {
                    assertEquals("$event original branch $index enters the guard when needed",
                        oldFlow.normal[index].map(::entry), newFlow.normal[moved(index)])
                    assertEquals("$event retains handler $index",
                        oldFlow.exceptional[index].map(::entry), newFlow.exceptional[moved(index)])
                }
                assertEquals("false sends; true reaches stock cleanup/return", setOf(hook.index + 4, moved(hook.continuation)),
                    newFlow.normal[hook.index + 3].toSet())
                assertFalse("$event cannot send without its guard", hook.index + 4 in reachable(newFlow, 0, hook.index))
                val oldPayloads = payloadTargets(original)
                val newPayloads = payloadTargets(hook.method)
                for ((index, target) in oldPayloads) assertEquals("$event retains payload target $index", moved(target), newPayloads[moved(index)])
            }
            val fail = hooks.getValue(AppLogEvent.FAIL)
            val cleanup = fail.method.instructions().drop(fail.continuation + 4)
            assertEquals("billing cleanup stays the true destination", "Lorg/telegram/messenger/BillingController;->onCanceled:Ljava/lang/Runnable;",
                cleanup[0].reference())
            assertTrue("cancellation handler is still cleared", cleanup.any {
                it.opcode == Opcode.IPUT_OBJECT && it.reference() == cleanup[0].reference()
            })
            // 13.2 runs the callback through the one Runnable class its R8 narrowed the parameter to.
            val callbacks = setOf("Ljava/lang/Runnable;", fail.method.parameterTypes[2].toString())
            assertTrue("both completion paths keep their callbacks", cleanup.count { it.call()?.let { call ->
                call.definingClass in callbacks && call.name == "run" && call.parameterTypes.isEmpty() && call.returnType == "V"
            } == true } >= 2)
            assertTrue("payment assignment is retained", cleanup.any { it.reference() == "Lorg/telegram/tgnet/TLRPC\$TL_payments_assignPlayMarketTransaction;" })
            val camera = hooks.getValue(AppLogEvent.DUAL_CAMERA)
            val saved = camera.method.instructions().drop(camera.continuation + 4)
            val save = stateSave(saved)
            assertTrue("a skipped camera report still saves the camera's own state", save > 0)
            assertEquals(listOf(Opcode.RETURN_VOID), saved.drop(save).map { it.opcode })
            assertDeviceStatsGate(build, camera.method.instructions())
            for (method in stock) assertEquals("${build.name}: operational path stays stock", method.instructions().map(::operation),
                context.tgMutableClassDefBy(method.definingClass).methods.single { it.sameSignature(method) }.instructions().map(::operation))
            assertFlags(context, AppLogEvent.entries.toSet())
        }
    }

    @Test
    fun `changed known payload or billing continuation refuses before any analytics target is edited`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = hosts(build)
            for (event in AppLogEvent.entries) {
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val hook = context.resolveAppLogHooks().getValue(event)
                val at = if (event == AppLogEvent.FAIL) hook.continuation else hook.method.instructions().indexOfFirst {
                    it.opcode == Opcode.IPUT_OBJECT && it.reference() == "$APP_EVENT->data:Lorg/telegram/tgnet/TLRPC\$JSONValue;"
                }
                assertTrue(at >= 0)
                hook.method.replaceInstruction(at, "nop")
                val before = snapshots(context, classes)
                try {
                    disableAnalyticsPatch.execute(context)
                    fail("changed $event geometry was accepted")
                } catch (expected: PatchException) {
                    assertTrue(expected.message.orEmpty().contains("before editing"))
                }
                assertEquals("$event must not partly mutate another target", before, snapshots(context, classes))
                assertFlags(context, emptySet(), oldTargets = false, family = false)
            }
        }
    }

    @Test
    fun `a camera report that no longer ends in its state save refuses before editing`() {
        for (build in Fixtures.declaredBuilds()) for (change in listOf("state save gone", "code after the state save", "state save skipped")) {
            val classes = hosts(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val hook = context.resolveAppLogHooks().getValue(AppLogEvent.DUAL_CAMERA)
            val method = hook.method
            val save = stateSave(method.instructions().drop(hook.continuation))
            assertTrue("the report continues into its state save", save > 0)
            when (change) {
                "state save gone" -> method.replaceInstruction(hook.continuation, "nop")
                "code after the state save" -> method.addInstructionsAtControlFlowLabel(hook.continuation + save, "const/4 v0, 0x0")
                "state save skipped" -> {
                    method.addInstructionsAtControlFlowLabel(hook.continuation, "if-eqz v0, :past_state_save",
                        ExternalLabel("past_state_save", method.implementation!!.instructions[hook.continuation + save]))
                    assertEquals(2, ControlFlow.of(method).normal[hook.continuation].size)
                }
            }
            assertRefusesUnchanged(context, classes, "camera $change")
        }
    }

    @Test
    fun `an alternate event type cannot branch around the verified literal`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = hosts(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val method = context.resolveAppLogHooks().getValue(AppLogEvent.SHOW).method
            val body = method.instructions()
            val type = body.indexOfFirst { it.reference() == "$APP_EVENT->type:Ljava/lang/String;" }
            val value = body[type].namedRegisters()[0]
            val sourceParameter = method.implementation!!.registerCount - 1
            method.addInstructionsWithLabels(type - 1,
                "const-string v$value, \"support.report\"\nif-eqz v$sourceParameter, :unverified_type",
                ExternalLabel("unverified_type", method.implementation!!.instructions[type]))
            val flow = ControlFlow.of(method)
            assertTrue("the null source path really bypasses the expected literal", type + 2 in flow.normal[type])
            assertRefusesUnchanged(context, classes, "alternate event type")
        }
    }

    @Test
    fun `every event request payload and batch binding requires its verified definition`() {
        val changes = listOf("request bypass", "event bypass", "data bypass", "batch bypass", "type store bypass",
            "data store bypass", "batch add bypass", "event data overwrite", "event batch overwrite", "wide data overlap")
        for (build in Fixtures.declaredBuilds()) for (event in AppLogEvent.entries) for (change in changes) {
            val classes = hosts(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val method = context.resolveAppLogHooks().getValue(event).method
            val body = method.instructions()
            val request = body.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.reference() == SAVE_APP_LOG }
            val allocation = body.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.reference() == APP_EVENT }
            val type = body.indexOfFirst { it.reference() == "$APP_EVENT->type:Ljava/lang/String;" }
            val data = body.indexOfFirst { it.reference() == "$APP_EVENT->data:Lorg/telegram/tgnet/TLRPC\$JSONValue;" }
            val batch = body.indexOfFirst { it.reference() == "$SAVE_APP_LOG->events:Ljava/util/ArrayList;" }
            val dataObject = (0 until data).last { body[it].opcode == Opcode.NEW_INSTANCE &&
                body[it].namedRegisters()[0] == body[data].namedRegisters()[0] }
            val eventRegister = body[allocation].namedRegisters()[0]
            fun bypass(at: Int, target: Int, register: Int? = null) {
                val prefix = register?.let { "const/4 v$it, 0x0\n" }.orEmpty()
                method.addInstructionsAtControlFlowLabel(at, "${prefix}if-eqz v0, :unverified_binding",
                    ExternalLabel("unverified_binding", method.implementation!!.instructions[target]))
                val branch = at + if (register == null) 0 else 1
                assertEquals("$change has a real alternate entry", 2, ControlFlow.of(method).normal[branch].size)
            }
            when (change) {
                "request bypass" -> bypass(request, allocation, body[request].namedRegisters()[0])
                "event bypass" -> bypass(allocation, type - 1, eventRegister)
                "data bypass" -> bypass(dataObject, data, body[data].namedRegisters()[0])
                "batch bypass" -> bypass(batch, batch + 1, body[batch].namedRegisters()[0])
                "type store bypass" -> bypass(type - 1, type + 1)
                "data store bypass" -> bypass(data, data + 1)
                "batch add bypass" -> bypass(batch, batch + 2)
                "event data overwrite" -> method.addInstructionsAtControlFlowLabel(data, "const/4 v$eventRegister, 0x0")
                "event batch overwrite" -> method.addInstructionsAtControlFlowLabel(batch, "const/4 v$eventRegister, 0x0")
                "wide data overlap" -> method.addInstructionsAtControlFlowLabel(data,
                    "const-wide/16 v${body[data].namedRegisters()[0] - 1}, 0x0")
            }
            assertRefusesUnchanged(context, classes, "$event $change")
        }
    }

    @Test
    fun `exceptional entries and later backedges cannot replace event provenance`() {
        for (build in Fixtures.declaredBuilds()) for (change in listOf("literal exception", "request handler", "event backedge", "type backedge")) {
            val classes = hosts(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val hook = context.resolveAppLogHooks().getValue(AppLogEvent.SHOW)
            val method = hook.method
            val body = method.instructions()
            val type = body.indexOfFirst { it.reference() == "$APP_EVENT->type:Ljava/lang/String;" }
            val batch = body.indexOfFirst { it.reference() == "$SAVE_APP_LOG->events:Ljava/util/ArrayList;" }
            val typeRegister = body[type].namedRegisters()[0]
            val eventRegister = body[type].namedRegisters()[1]
            val request = body[hook.index].namedRegisters()[1]
            if (change.endsWith("backedge")) {
                val target = if (change == "event backedge") batch + 1 else type
                val write = if (change == "event backedge") "const/4 v$eventRegister, 0x0" else
                    "const-string v$typeRegister, \"support.report\""
                // The reentry carries the batch's registers back to the type store, which ART would
                // refuse at class load. The patch must still turn it down, so build it unchecked.
                method.insertAtControlFlowLabel(batch + 2, "$write\ngoto/32 :unverified_reentry",
                    ExternalLabel("unverified_reentry", method.implementation!!.instructions[target]))
                assertTrue("the overwrite can reenter an already visited use",
                    target in ControlFlow.of(method).normal[batch + 3])
            } else {
                if (change == "literal exception") method.addInstructionsAtControlFlowLabel(type - 1,
                    "const-string v$typeRegister, \"support.report\"")
                val now = method.instructions()
                val literal = now.indexOfFirst { it.string() == AppLogEvent.SHOW.type }
                val send = now.indexOfFirst { it.call()?.origName == "sendRequest" }
                val protected = if (change == "literal exception") literal else send - 3
                val target = if (change == "literal exception") literal + 1 else send
                val handler = now.size
                val write = if (change == "request handler") "const/4 v$request, 0x0\n" else ""
                method.addInstructionsWithLabels(handler, "move-exception v5\n${write}goto/32 :unverified_handler_entry",
                    ExternalLabel("unverified_handler_entry", method.implementation!!.instructions[target]))
                val implementation = method.implementation!!
                implementation.addCatch("Ljava/lang/Exception;", implementation.newLabelForIndex(protected),
                    implementation.newLabelForIndex(protected + 1), implementation.newLabelForIndex(handler))
                assertEquals("the handler is a real exceptional successor", listOf(handler), ControlFlow.of(method).exceptional[protected])
            }
            assertRefusesUnchanged(context, classes, change)
        }
    }

    @Test
    fun `an unrelated alternate entry still reaches the verified literal and keeps all positive controls`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val method = context.resolveAppLogHooks().getValue(AppLogEvent.SHOW).method
            val literal = method.instructions().indexOfFirst { it.string() == AppLogEvent.SHOW.type }
            val value = method.instructions()[literal].namedRegisters()[0]
            method.addInstructionsWithLabels(literal,
                "const-string v$value, \"support.report\"\nif-eqz v0, :verified_type\nnop",
                ExternalLabel("verified_type", method.implementation!!.instructions[literal]))
            assertEquals(AppLogEvent.entries.toSet(), context.resolveAppLogHooks().keys)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { disableAnalyticsPatch.execute(context) })
            assertFlags(context, AppLogEvent.entries.toSet())
        }
    }

    @Test
    fun `an absent verified type keeps the other capabilities and reports exactly what is absent`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = hosts(build)
            for (event in AppLogEvent.entries) {
                // Only the classes that lose a method are rebuilt: the rest stay backed by their dex,
                // which is how the patch tells which build's names it reads.
                val reduced = classes.map { owner ->
                    if (owner.methods.none { event.type in it.strings() }) owner
                    else withMethods(owner, owner.methods.filter { event.type !in it.strings() })
                }
                val context = PatchContexts.of(ExtensionDex.classes() + reduced)
                val warnings = PatchLogCapture.warnings { disableAnalyticsPatch.execute(context) }
                assertEquals("${build.name} without ${event.type}: $warnings", 1, warnings.size)
                assertTrue(warnings.single(), warnings.single().contains(event.type))
                assertFlags(context, AppLogEvent.entries.toSet() - event)
            }
        }
    }

    @Test
    fun `unknown type in an otherwise familiar builder stays stock and loses only its capability`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = hosts(build)
            val setup = PatchContexts.of(ExtensionDex.classes() + classes)
            val show = setup.resolveAppLogHooks().getValue(AppLogEvent.SHOW)
            val at = show.method.instructions().indexOfFirst { it.string() == AppLogEvent.SHOW.type }
            val register = show.method.instructions()[at].namedRegisters().single()
            show.method.replaceInstruction(at, "const-string v$register, \"support.report\"")
            val replaced = classes.map { if (it.origType == show.method.origDefiningClass) ImmutableClassDef.of(setup.tgMutableClassDefBy(it.type)) else it }
            val context = PatchContexts.of(ExtensionDex.classes() + replaced)
            val unknown = context.tgMutableClassDefBy(show.method.definingClass).methods.single { it.sameSignature(show.method) }
            val before = unknown.instructions().map(::operation)
            val warnings = PatchLogCapture.warnings { disableAnalyticsPatch.execute(context) }
            assertEquals(1, warnings.size)
            assertTrue(warnings.single().contains(AppLogEvent.SHOW.type))
            assertEquals(before, unknown.instructions().map(::operation))
            assertFlags(context, AppLogEvent.entries.toSet() - AppLogEvent.SHOW)
        }
    }

    @Test
    fun `ambiguous telemetry builders and no surviving target refuse without partial edits`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = hosts(build)
            val owner = classes.single { it.methods.any { method -> AppLogEvent.SHOW.type in method.strings() } }
            val type = "Lorg/telegram/ui/PremiumInteractionReplica;"
            val duplicate = ImmutableClassDef(type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
                emptyList(), owner.methods.filter(::buildsAppLog).map { method -> ImmutableMethod(type, method.name, method.parameters,
                    method.returnType, method.accessFlags, method.annotations, method.hiddenApiRestrictions, method.implementation) })
            val context = PatchContexts.of(ExtensionDex.classes() + classes + duplicate)
            val before = snapshots(context, classes)
            try { disableAnalyticsPatch.execute(context); fail("ambiguous builder accepted") }
            catch (expected: PatchException) { assertTrue(expected.message.orEmpty().contains("ambiguous")) }
            assertEquals(before, snapshots(context, classes))
            assertFlags(context, emptySet(), oldTargets = false, family = false)
        }
        val empty = PatchContexts.of(ExtensionDex.classes())
        try { disableAnalyticsPatch.execute(empty); fail("empty coverage accepted") }
        catch (expected: PatchException) { assertTrue(expected.message.orEmpty().contains("none of the ${1 + AppLogEvent.entries.size}")) }
        assertFlags(empty, emptySet(), oldTargets = false, family = false)
    }

    private fun hosts(build: File) = (FixtureDex.classesWhere(build, HOST_CENSUS, { true }) { method -> buildsAppLog(method) || method.instructions().any {
        it.opcode == Opcode.NEW_INSTANCE && it.reference() == REPORT_READ_METRICS
    } } + ghostModeHosts(build) + instantLockHosts(build) + quietSignUpHosts(build) + deleteAccountHosts(build) +
        readsMenuHosts(build) + folderReadsHosts(build) + duressWipeHosts(build) + sentPhotosHosts(build) +
        decoyAccountsHosts(build)).distinctBy { it.type }
    private fun buildsAppLog(method: Method) = method.instructions().any { it.opcode == Opcode.NEW_INSTANCE && it.reference() == SAVE_APP_LOG }
    private fun snapshots(context: BytecodePatchContext, classes: List<ClassDef>) =
        (classes.map { it.type } + listOf(ANALYTICS, SETTINGS_STATUS)).distinct().flatMap { owner ->
        context.tgMutableClassDefBy(owner).methods.filter { owner in listOf(ANALYTICS, SETTINGS_STATUS) || buildsAppLog(it) || it.instructions().any { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE && instruction.reference() == REPORT_READ_METRICS
        } }.map { method ->
            val flow = method.implementation?.let { ControlFlow.of(method) }
            method.toString() to listOf(method.accessFlags, method.implementation?.registerCount, method.instructions().map(::operation),
                flow?.normal?.map { it.toList() }, flow?.exceptional?.map { it.toList() })
        }
    }.toMap()
    private fun assertRefusesUnchanged(context: BytecodePatchContext, classes: List<ClassDef>, reason: String) {
        val before = snapshots(context, classes)
        try { disableAnalyticsPatch.execute(context); fail("$reason was accepted") }
        catch (expected: PatchException) { assertTrue(expected.message.orEmpty(), expected.message.orEmpty().contains("before editing")) }
        assertEquals("$reason must preserve all hosts and runtime/status methods", before, snapshots(context, classes))
        assertFlags(context, emptySet(), oldTargets = false, family = false)
    }
    private fun withMethods(owner: ClassDef, methods: Iterable<Method>) = ImmutableClassDef(owner.type, owner.accessFlags,
        owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations, owner.fields, methods)
    private fun assertFlags(context: BytecodePatchContext, covered: Set<AppLogEvent>, oldTargets: Boolean = true, family: Boolean = true) {
        val expected = AppLogEvent.entries.associate { it.capability to (it in covered) } +
            mapOf("readMetrics" to oldTargets, "disableAnalytics" to family, "ghostMode" to family, "instantLock" to family,
                "quietSignUp" to family, "sessionDevice" to family, "deleteAccount" to family, "duressWipe" to family,
                "sentPhotoDetails" to family)
        for ((flag, enabled) in expected) {
            val body = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.instructions()
            assertEquals(flag, if (enabled) 1 else 0, (body[0] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.RETURN, body[1].opcode)
        }
    }
    private fun payloadTargets(method: Method): Map<Int, Int> {
        val body = method.instructions()
        var address = 0
        val addresses = body.map { instruction -> address.also { address += instruction.codeUnits } }
        return body.indices.filter { body[it].opcode in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA) }.associateWith {
            addresses.indexOf(addresses[it] + (body[it] as OffsetInstruction).codeOffset).also { target -> assertTrue(target >= 0) }
        }
    }
    private fun reachable(flow: ControlFlow, from: Int, blocked: Int): Set<Int> {
        val found = mutableSetOf<Int>()
        val pending = ArrayDeque<Int>()
        pending.add(from)
        while (pending.isNotEmpty()) {
            val index = pending.removeFirst()
            if (index == blocked || !found.add(index)) continue
            pending.addAll(flow.normal[index])
        }
        return found
    }
    private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    /**
     * How many instructions the camera's state save takes at the start of [body], or 0: the
     * logDualCamera call, or the instance read and null check 13.2's R8 inlined that empty call to.
     */
    private fun stateSave(body: List<Instruction>): Int = when {
        body.firstOrNull()?.call()?.toString() == LOG_DUAL_CAMERA -> 1
        body.size >= 2 && body[0].opcode == Opcode.SGET_OBJECT && body[0].reference() == APP_LOADER_INSTANCE &&
            body[1].call()?.toString() == "Ljava/lang/Object;->getClass()Ljava/lang/Class;" &&
            body[1].namedRegisters() == body[0].namedRegisters() -> 2
        else -> 0
    }
    private fun Method.strings() = instructions().mapNotNull { it.string() }
    /**
     * The camera report's first flag is the server's device stats switch: MessagesController's own
     * collectDeviceStats on 13.3, the global config's boolean built from android_collect_device_stats on 13.4.
     */
    private fun assertDeviceStatsGate(build: File, body: List<Instruction>) {
        val what = "${build.name}: the camera report only runs when the server asks for device stats"
        val flag = body.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
        if (body[flag].reference() == "Lorg/telegram/messenger/MessagesController;->collectDeviceStats:Z") return
        assertEquals(what, "Lorg/telegram/messenger/AppGlobalConfig\$ConfigBoolean;->value:Z", body[flag].reference())
        val held = body[flag - 1].reference().orEmpty()
        assertTrue("$what: $held", body[flag - 1].opcode == Opcode.IGET_OBJECT && held.startsWith("Lorg/telegram/messenger/AppGlobalConfig;->"))
        assertEquals(what, "Lorg/telegram/messenger/MessagesController;->config:Lorg/telegram/messenger/AppGlobalConfig;", body[flag - 2].reference())
        val config = FixtureDex.classes(build, setOf("Lorg/telegram/messenger/AppGlobalConfig;")).values.single()
        val built = config.methods.filter { it.origName == "<init>" }.flatMap { it.instructions() }
        val put = built.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT && it.reference() == held }
        assertTrue("$what: the config builds $held", put > 0)
        val key = built.subList(0, put).last { it.opcode == Opcode.CONST_STRING }
        assertEquals(what, "android_collect_device_stats", ((key as ReferenceInstruction).reference as StringReference).string)
    }

    private fun Instruction.reference() = origRef()
    private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
    private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
    private fun operation(instruction: Instruction) = listOf(instruction.opcode, instruction.reference(), instruction.namedRegisters(),
        (instruction as? WideLiteralInstruction)?.wideLiteral)
    private fun Method.sameSignature(other: Method) = name == other.name && returnType == other.returnType &&
        parameterTypes.map { it.toString() } == other.parameterTypes.map { it.toString() }
    private companion object {
        val HOST_CENSUS = FixtureDex.ClassCensus()
        const val ANALYTICS = "Lapp/hushtelegram/extension/telegram/misc/Analytics;"
        const val APP_EVENT = "Lorg/telegram/tgnet/TLRPC\$TL_inputAppEvent;"
        const val JSON_NULL = "Lorg/telegram/tgnet/TLRPC\$TL_jsonNull;"
        val CLASSIFIED_TYPES = AppLogEvent.entries.map { it.type }.toSet() + setOf("android_dual_camera")
    }
}
