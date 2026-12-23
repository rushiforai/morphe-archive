/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.misc.analytics

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.PatchLogCapture
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File

/**
 * Disable analytics on each declared build: all three kinds of address site are there, and after
 * the patch every address Threads gets from them has been through the extension, with nothing
 * else in those methods moved. The two server flags that could hand the sending to native code ask
 * the extension too.
 */
class DisableAnalyticsFixtureTest {
    private val endpoint = "$EXTENSION_PACKAGE/misc/Analytics;->endpoint(Ljava/lang/String;)Ljava/lang/String;"
    private val loggingUrl = "https://graph.facebook.com/logging_client_events"
    private val markers = setOf(loggingUrl, "/pigeon_nest", "analytics_endpoint")
    private val nativeUploads = "$EXTENSION_PACKAGE/misc/Analytics;->nativeUploads()Z"
    private val appUploader = "$EXTENSION_PACKAGE/misc/Analytics;->appUploader(I)Z"
    private val nativeSwitch = "Lcom/facebook/falco/fabric/FFSingletonJNILogger;->setOneFabricV2Upload()V"
    private val bridge = "Lcom/facebook/falco/sampling/FFSamplingBridgeJava;"

    @Test
    fun `the extension's endpoint takes and answers a string, and never names the real address`() {
        val analytics = ExtensionDex.classDef("$EXTENSION_PACKAGE/misc/Analytics;")
        val method = analytics.methods.single { it.name == "endpoint" }
        assertTrue(AccessFlags.STATIC.isSet(method.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags))
        assertEquals(listOf("Ljava/lang/String;"), method.parameterTypes.map { it.toString() })
        assertEquals("Ljava/lang/String;", method.returnType)
        val strings = ExtensionDex.classes().flatMap { it.methods }.flatMap { it.instructions() }.mapNotNull { it.string() }
        assertTrue("the extension loads $loggingUrl, which the patch would wrap too", loggingUrl !in strings)
    }

    @Test
    fun `each declared build has all three address sites, and each address goes through the extension`() {
        for (build in Fixtures.declaredBuilds()) {
            PigeonUrlFingerprint.clearMatch()
            MqttSettingsFingerprint.clearMatch()
            val where = build.name
            val uploader = uploaderOf(build)
            val classes = appClasses(build, uploader)
            val methods = classes.flatMap { it.methods }
            val pigeon = methods.filter { it.isPigeonBuilder() }
            assertEquals("$where: the Pigeon logger's address builders", 1, pigeon.size)
            val mqtt = methods.filter { it.isMqttSettings() }
            assertEquals("$where: the MQTT settings constructors", 1, mqtt.size)
            val defaults = methods.associateWith { it.defaultAnswers() }.filterValues { it.isNotEmpty() }
            // One provider or two answer it as it is, and so does the shared-string pool. A build whose
            // MQTT settings don't ask the pool load it themselves, and their answer is wrapped too.
            assertTrue("$where: ${defaults.keys.map { it.definingClass }}", defaults.values.sumOf { it.size } in 2..3)
            val holders = methods.filter { method -> method.instructions().any { it.string() == loggingUrl } }
            assertEquals("$where: places that load $loggingUrl and aren't covered", emptyList<Method>(), holders - defaults.keys - mqtt.toSet())

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            // Every kind of site is on the declared build, so the patch has nothing to warn about.
            // A found site once still read as missing, and this is where that shows.
            val warnings = PatchLogCapture.warnings { disableAnalyticsPatch.execute(context) }
            assertEquals("$where: the patch log", emptyList<String>(), warnings)

            fun after(method: Method): List<Instruction> = context.mutableClassDefBy(method.definingClass).methods
                .single { it.name == method.name && it.params() == method.params() && it.returnType == method.returnType }
                .instructions()

            val builder = after(pigeon.single())
            val returns = pigeon.single().instructions().count { it.opcode == Opcode.RETURN_OBJECT }
            assertEquals("$where: every return of the Pigeon builder is wrapped", returns, builder.count { it.isEndpointCall() })
            builder.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.forEach { (index, answer) ->
                assertWrapped("$where: the Pigeon builder's return at $index", builder, index - 2, (answer as OneRegisterInstruction).registerA)
            }

            defaults.forEach { (method, loads) ->
                val now = after(method)
                assertEquals("$where: ${method.name}: two added per answer", method.instructions().size + 2 * loads.size, now.size)
                val wrapped = now.indices.filter { now[it].string() == loggingUrl && now.getOrNull(it + 1)?.isEndpointCall() == true }
                assertEquals("$where: ${method.name}: answers wrapped", loads.size, wrapped.size)
                wrapped.forEach { index ->
                    val register = (now[index] as OneRegisterInstruction).registerA
                    assertWrapped("$where: ${method.name}'s answer at $index", now, index + 1, register)
                    assertEquals(Opcode.RETURN_OBJECT, now[index + 3].opcode)
                    assertEquals(register, (now[index + 3] as OneRegisterInstruction).registerA)
                }
            }

            val settings = after(mqtt.single())
            val key = settings.indexOfFirst { it.string() == "analytics_endpoint" }
            // The setting itself is what the JSON object answers, not the pool's default handed to it.
            val read = (key until settings.size).first {
                (settings[it] as? ReferenceInstruction)?.reference.toString().startsWith("Lorg/json/JSONObject;->")
            } + 1
            assertEquals("$where: the setting's result", Opcode.MOVE_RESULT_OBJECT, settings[read].opcode)
            assertWrapped("$where: the MQTT analytics address", settings, read + 1, (settings[read] as OneRegisterInstruction).registerA)
            assertEquals("$where: one call in the MQTT settings", 1, settings.count { it.isEndpointCall() })

            val appCalls = classes.flatMap { it.methods }.sumOf { method -> after(method).count { it.isEndpointCall() } }
            assertEquals("$where: every call the patch added, and no others", returns + defaults.values.sumOf { it.size } + 1, appCalls)
            val extensionCalls = ExtensionDex.classes().sumOf { classDef -> context.mutableClassDefBy(classDef.type).callCount() }
            assertEquals("$where: calls put into the extension", 0, extensionCalls)

            // The queue is set up in two classes, and one method makes both.
            val switches = methods.filter { it.calls(nativeSwitch).isNotEmpty() }
            assertEquals("$where: classes that can tell native code to upload", 2, switches.map { it.definingClass }.toSet().size)
            switches.forEach { method ->
                val now = after(method)
                val at = now.indices.single { now[it].reference() == nativeSwitch }
                assertEquals("$where: ${method.definingClass}: three added", method.instructions().size + 3, now.size)
                assertEquals("$where: asked right before", nativeUploads, now[at - 3].reference())
                assertEquals(Opcode.MOVE_RESULT, now[at - 2].opcode)
                val answer = (now[at - 2] as OneRegisterInstruction).registerA
                assertEquals(Opcode.IF_EQZ, now[at - 1].opcode)
                assertEquals(answer, (now[at - 1] as OneRegisterInstruction).registerA)
                assertEquals("$where: a no steps over the call and nothing else",
                    now[at - 1].codeUnits + now[at].codeUnits, (now[at - 1] as OffsetInstruction).codeOffset)
                assertTrue("$where: v$answer is still wanted after the call",
                    answer !in RegisterLiveness.of(method).liveInto(at - 2))
            }
            val maker = methods.single { it.creations(uploader).isNotEmpty() }
            val made = after(maker)
            assertEquals("$where: uploaders made", 2, made.count { it.creates(uploader) })
            assertEquals("$where: two added per uploader", maker.instructions().size + 4, made.size)
            made.indices.filter { made[it].creates(uploader) }.forEach { at ->
                val flag = (made[at - 1] as OneRegisterInstruction).registerA
                assertEquals(Opcode.IF_EQZ, made[at - 1].opcode)
                assertEquals("$where: back in the same register", flag, (made[at - 2] as OneRegisterInstruction).registerA)
                assertEquals(Opcode.MOVE_RESULT, made[at - 2].opcode)
                assertEquals("$where: the flag goes through the extension", appUploader, made[at - 3].reference())
                assertEquals(flag, (made[at - 3] as RegisterRangeInstruction).startRegister)
                assertEquals(Opcode.IGET_BOOLEAN, made[at - 4].opcode)
                assertEquals("$where: the flag it read", flag, (made[at - 4] as OneRegisterInstruction).registerA)
            }

            val status = context.mutableClassDefBy(SETTINGS_STATUS).methods
                .single { it.name == "disableAnalytics" }.instructions()
            assertEquals("$where: SettingsStatus.disableAnalytics() answers true", Opcode.CONST_4, status[0].opcode)
            assertEquals(1, (status[0] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.RETURN, status[1].opcode)
            val coverage = context.mutableClassDefBy(SETTINGS_STATUS).methods
                .single { it.name == "analyticsAddressMask" }.instructions()
            assertEquals("$where: all address kinds and the native route recorded", 15, (coverage.first() as NarrowLiteralInstruction).narrowLiteral)
        }
    }

    @Test
    fun `each partial address selection persists its exact coverage and zero matches refuse`() {
        for (build in Fixtures.declaredBuilds()) {
            val uploader = uploaderOf(build)
            val classes = appClasses(build, uploader)
            for (mask in 0..15) {
                PigeonUrlFingerprint.clearMatch()
                MqttSettingsFingerprint.clearMatch()
                val selected = classes.map { source ->
                    val methods = source.methods.filter { method ->
                        (mask and 1 != 0 && method.isPigeonBuilder()) ||
                            (mask and 2 != 0 && method.defaultAnswers().isNotEmpty()) ||
                            (mask and 4 != 0 && method.isMqttSettings()) ||
                            (mask and 8 != 0 && (source.type == bridge || method.calls(nativeSwitch).isNotEmpty() ||
                                method.creations(uploader).isNotEmpty()))
                    }
                    ImmutableClassDef(source.type, source.accessFlags, source.superclass, source.interfaces,
                        source.sourceFile, source.annotations, source.fields, methods)
                }.filter { it.methods.any() }
                val context = PatchContexts.of(ExtensionDex.classes() + selected)
                // Keeping native code out stops nothing while no address is replaced.
                if (mask and 7 == 0) {
                    assertThrows(PatchException::class.java) { disableAnalyticsPatch.execute(context) }
                } else {
                    var output = emptyList<String>()
                    val warnings = PatchLogCapture.warnings {
                        output = PatchLogCapture.info { disableAnalyticsPatch.execute(context) }
                    }
                    assertEquals("mask $mask: missing target kinds", 4 - Integer.bitCount(mask), warnings.size)
                    val kinds = listOf("PIGEON", "DEFAULT", "MQTT", "NATIVE")
                    val found = kinds.filterIndexed { i, _ -> mask and (1 shl i) != 0 }.joinToString()
                    val missing = kinds.filterIndexed { i, _ -> mask and (1 shl i) == 0 }.joinToString().ifEmpty { "none" }
                    assertEquals(listOf("Disable analytics: matched $found; missing $missing."), output)
                    kinds.forEachIndexed { i, kind ->
                        assertEquals("mask $mask: $kind warning", mask and (1 shl i) == 0,
                            warnings.any { it.startsWith("Disable analytics: $kind:") })
                    }
                    val coverage = context.mutableClassDefBy(SETTINGS_STATUS).methods
                        .single { it.name == "analyticsAddressMask" }.instructions()
                    assertEquals("mask $mask: persisted coverage", mask, (coverage.first() as NarrowLiteralInstruction).narrowLiteral)
                    assertEquals(Opcode.RETURN, coverage.last().opcode)
                    val status = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == "disableAnalytics" }.instructions()
                    assertEquals("partial selection remains included", 1, (status.first() as NarrowLiteralInstruction).narrowLiteral)
                }
            }
        }
    }

    /** The type of the app's own uploader, which the class native code hands its batches to keeps. */
    private fun uploaderOf(build: File): String =
        FixtureDex.classes(build, setOf(bridge)).getValue(bridge).fields.single { it.name == "sUploader" }.type

    /** Every class with something Disable analytics works on, and the one that keeps the uploader. */
    private fun appClasses(build: File, uploader: String): List<ClassDef> =
        FixtureDex.classesWhere(build, { dex ->
            markers.any { it in dex.stringSection } || "setOneFabricV2Upload" in dex.stringSection || uploader in dex.typeSection
        }) { method ->
            method.definingClass == bridge || method.instructions().any {
                it.string() in markers || it.reference() == nativeSwitch || it.creates(uploader)
            }
        }

    private fun Method.calls(callee: String): List<Int> =
        instructions().let { body -> body.indices.filter { body[it].reference() == callee } }

    private fun Method.creations(type: String): List<Int> =
        instructions().let { body -> body.indices.filter { body[it].creates(type) } }

    private fun Instruction.creates(type: String): Boolean = opcode == Opcode.NEW_INSTANCE && reference() == type

    private fun Instruction.reference(): String? = (this as? ReferenceInstruction)?.reference?.toString()

    /** At [index], the endpoint call on [register] and its result back into the same register. */
    private fun assertWrapped(where: String, instructions: List<Instruction>, index: Int, register: Int) {
        val call = instructions[index]
        assertTrue("$where: ${call.opcode} ${(call as? ReferenceInstruction)?.reference}", call.isEndpointCall())
        assertEquals("$where: the call reads the address", register, (call as RegisterRangeInstruction).startRegister)
        assertEquals(1, call.registerCount)
        assertEquals("$where: then its result", Opcode.MOVE_RESULT_OBJECT, instructions[index + 1].opcode)
        assertEquals("$where: back in the same register", register, (instructions[index + 1] as OneRegisterInstruction).registerA)
    }

    private fun Method.isPigeonBuilder(): Boolean {
        if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "Ljava/lang/String;") return false
        if (params() != listOf("Ljava/lang/String;", "Z")) return false
        val strings = instructions().mapNotNull { it.string() }.toSet()
        return "/pigeon_nest" in strings && "/logging_client_events" in strings
    }

    private fun Method.isMqttSettings(): Boolean {
        if (name != "<init>" || params() != listOf("Lorg/json/JSONObject;")) return false
        return instructions().any { it.string() == "analytics_endpoint" }
    }

    /** The indexes where this method loads the default address and returns it at once. */
    private fun Method.defaultAnswers(): List<Int> {
        val instructions = instructions()
        return (1 until instructions.size).filter { index ->
            val load = instructions[index - 1]
            val answer = instructions[index]
            answer.opcode == Opcode.RETURN_OBJECT && load.string() == loggingUrl &&
                (load as OneRegisterInstruction).registerA == (answer as OneRegisterInstruction).registerA
        }
    }

    private fun ClassDef.callCount(): Int = methods.sumOf { method -> method.instructions().count { it.isEndpointCall() } }

    private fun Instruction.isEndpointCall(): Boolean =
        (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) &&
            (this as ReferenceInstruction).reference.toString() == endpoint

    private fun Instruction.string(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

    private fun Method.params(): List<String> = parameterTypes.map { it.toString() }

    private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
}
