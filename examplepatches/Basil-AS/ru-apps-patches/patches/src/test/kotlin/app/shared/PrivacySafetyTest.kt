package app.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.privacy.patches.analytics.jl4ctuk.disableSendingBeforeConstructorReturns
import app.privacy.patches.analytics.jl4ctuk.forceBooleanArgumentFalse
import app.privacy.patches.analytics.jl4ctuk.isTelemetryProducer
import app.privacy.patches.emulator.isProvenEmulatorFileProbe
import app.privacy.patches.usb.isUsbDebugIntegerSetting
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*

class PrivacySafetyTest {
    private val config = "Lio/appmetrica/analytics/AppMetricaConfig;"

    private fun method(
        name: String = "<init>",
        registers: Int = 3,
        parameters: List<String> = listOf("Lio/appmetrica/analytics/AppMetricaConfig\$Builder;"),
        static: Boolean = false,
        body: List<Instruction> = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
    ) = MutableMethod(
        ImmutableMethod(
            config, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) }, "V",
            AccessFlags.PUBLIC.value or (if (static) AccessFlags.STATIC.value else 0),
            emptySet(), emptySet(), ImmutableMethodImplementation(registers, body, emptyList(), emptyList()),
        ),
    )

    @Test
    fun `config field is written legally inside its constructor before return`() {
        val target = method()
        assertEquals(1, target.disableSendingBeforeConstructorReturns())
        val instructions = target.implementation!!.instructions.toList()
        assertEquals(listOf(Opcode.SGET_OBJECT, Opcode.IPUT_OBJECT, Opcode.RETURN_VOID), instructions.map { it.opcode })
        assertEquals("FALSE", instructions[0].fieldReferenceOrNull()!!.name)
        assertEquals(target.definingClass, instructions[1].fieldReferenceOrNull()!!.definingClass)
        assertEquals("dataSendingEnabled", instructions[1].fieldReferenceOrNull()!!.name)
        assertEquals(1, (instructions[1] as TwoRegisterInstruction).registerB)
    }

    @Test
    fun `synthetic forwarding constructor does not need a new local register`() {
        val target = method(parameters = listOf("Lconfig/Builder;", "I"))
        target.disableSendingBeforeConstructorReturns()
        val put = target.implementation!!.instructions.first { it.opcode == Opcode.IPUT_OBJECT } as TwoRegisterInstruction
        assertEquals(0, put.registerB) // this = v0; v1 is dead after the original constructor.
        assertNotEquals(put.registerA, put.registerB)
        assertEquals(3, target.implementation!!.registerCount)
    }

    @Test
    fun `every normal constructor return receives the sending gate`() {
        val target = method(body = listOf(
            ImmutableInstruction10x(Opcode.RETURN_VOID),
            ImmutableInstruction10x(Opcode.NOP),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ))
        assertEquals(2, target.disableSendingBeforeConstructorReturns())
        val instructions = target.implementation!!.instructions.toList()
        instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.forEach {
            assertEquals(Opcode.IPUT_OBJECT, instructions[it.index - 1].opcode)
        }
    }

    @Test
    fun `branch to constructor return enters sending gate instead of bypassing it`() {
        val target = method(body = listOf(
            ImmutableInstruction10t(Opcode.GOTO, 1),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ))
        target.disableSendingBeforeConstructorReturns()
        val instructions = target.implementation!!.instructions.toList()
        assertEquals(1, (instructions.first() as OffsetInstruction).codeOffset)
        assertEquals(Opcode.SGET_OBJECT, instructions[1].opcode)
        assertEquals(Opcode.IPUT_OBJECT, instructions[2].opcode)
        assertEquals(Opcode.RETURN_VOID, instructions[3].opcode)
    }

    @Test
    fun `high constructor this register is copied before nibble encoded iput`() {
        val target = method(registers = 20)
        target.disableSendingBeforeConstructorReturns()
        val instructions = target.implementation!!.instructions.toList()
        assertEquals(Opcode.MOVE_OBJECT_FROM16, instructions[0].opcode)
        val put = instructions.first { it.opcode == Opcode.IPUT_OBJECT } as TwoRegisterInstruction
        assertTrue(put.registerA <= 15 && put.registerB <= 15)
    }

    @Test
    fun `activation and static initializers cannot receive a final field write`() {
        for (name in listOf("activate", "<clinit>")) {
            val target = method(name = name, static = true)
            assertFailsWith<PatchException> { target.disableSendingBeforeConstructorReturns() }
            assertEquals(listOf(Opcode.RETURN_VOID), target.implementation!!.instructions.map { it.opcode })
        }
    }

    @Test
    fun `telemetry selection preserves static initialization and asynchronous callbacks`() {
        for (name in listOf("<clinit>", "<init>", "activate", "requestStartupParams", "requestDeferredDeeplink")) {
            assertFalse(method(name = name).isTelemetryProducer())
        }
        assertTrue(method(name = "reportEvent").isTelemetryProducer())
    }

    @Test
    fun `constructor with no reusable register is rejected instead of clobbering this`() {
        assertFailsWith<PatchException> {
            method(registers = 1, parameters = emptyList()).disableSendingBeforeConstructorReturns()
        }
    }

    @Test
    fun `high boolean argument uses const16 and preserves receiver`() {
        val target = method(name = "setDataSendingEnabled", registers = 18, parameters = listOf("Z"))
        target.forceBooleanArgumentFalse()
        val first = target.implementation!!.instructions.first()
        assertEquals(Opcode.CONST_16, first.opcode)
        assertEquals(17, (first as OneRegisterInstruction).registerA)
    }

    @Test
    fun `integer constants assemble at nibble boundary and reject inaccessible registers`() {
        val target = method(registers = 32)
        target.addInstructions(0, intConstant(16))
        target.addInstructions(0, intConstant(15))
        assertEquals(listOf(Opcode.CONST_4, Opcode.CONST_16), target.implementation!!.instructions.take(2).map { it.opcode })
        assertFailsWith<PatchException> { intConstant(256) }
    }

    @Test
    fun `unknown settings and unrelated setting keys are never USB targets`() {
        assertFalse(isUsbDebugIntegerSetting(null))
        assertFalse(isUsbDebugIntegerSetting("screen_brightness"))
        assertTrue(isUsbDebugIntegerSetting("adb_enabled"))
    }

    @Test
    fun `an iget overwrite invalidates an earlier setting string`() {
        val instructions = listOf<Instruction>(
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("adb_enabled")),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 1, 0, ImmutableFieldReference("Lsettings;", "key", "Ljava/lang/String;")),
            ImmutableInstruction10x(Opcode.NOP),
        )
        assertNull(instructions.constantStringBefore(2, 1))
    }

    @Test
    fun `incoming branch makes linear setting inference unsafe`() {
        val instructions = listOf<Instruction>(
            ImmutableInstruction10t(Opcode.GOTO, 3),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("adb_enabled")),
            ImmutableInstruction10x(Opcode.NOP),
        )
        assertNull(instructions.constantStringBefore(2, 1))
    }

    private fun fileProbe(path: String): List<Instruction> = listOf(
        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(path)),
        ImmutableInstruction35c(
            Opcode.INVOKE_DIRECT, 2, 0, 1, 0, 0, 0,
            ImmutableMethodReference("Ljava/io/File;", "<init>", listOf("Ljava/lang/String;"), "V"),
        ),
        ImmutableInstruction35c(
            Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0,
            ImmutableMethodReference("Ljava/io/File;", "exists", emptyList(), "Z"),
        ),
    )

    @Test
    fun `only proven emulator specific files are hidden`() {
        assertTrue(fileProbe("/dev/qemu_pipe").isProvenEmulatorFileProbe(2))
        assertFalse(fileProbe("/proc/cpuinfo").isProvenEmulatorFileProbe(2))
        assertFalse(fileProbe("/data/user/0/app/config").isProvenEmulatorFileProbe(2))
    }

    @Test
    fun `collection flag replacement removes conflicting resource attribute`() {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
        val application = document.createElement("application")
        val meta = document.createElement("meta-data")
        meta.setAttribute("android:name", "firebase_analytics_collection_enabled")
        meta.setAttribute("android:resource", "@bool/enabled")
        application.appendChild(meta)
        application.setApplicationMetaData("firebase_analytics_collection_enabled", "false")
        assertEquals("false", meta.getAttribute("android:value"))
        assertFalse(meta.hasAttribute("android:resource"))
        assertEquals(1, application.childrenNamed("meta-data").size)
    }
}
