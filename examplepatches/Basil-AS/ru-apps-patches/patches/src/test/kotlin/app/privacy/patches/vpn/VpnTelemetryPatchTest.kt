package app.privacy.patches.vpn

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.shared.methodReferenceOrNull
import app.shared.stringReferenceOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.*

class VpnTelemetryPatchTest {
    private val map = "Ljava/util/Map;"
    private val obj = "Ljava/lang/Object;"
    private val text = "Ljava/lang/String;"
    private val headerBuilder = "Lokhttp3/Request\$Builder;"
    private val end = ImmutableInstruction10x(Opcode.RETURN_VOID)

    private fun method(body: List<Instruction>, registers: Int = 16, owner: String = "Ltest/Telemetry;") =
        MutableMethod(ImmutableMethod(owner, "probe", emptyList(), "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(registers, body, emptyList(), emptyList())))

    private fun literal(register: Int, value: String) =
        ImmutableInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(value))

    private fun call(owner: String, name: String, parameters: List<String>, result: String, args: List<Int>,
        opcode: Opcode = Opcode.INVOKE_VIRTUAL): Instruction {
        val words = args + List(5 - args.size) { 0 }
        return ImmutableInstruction35c(opcode, args.size, words[0], words[1], words[2], words[3], words[4],
            ImmutableMethodReference(owner, name, parameters, result))
    }

    private fun put(owner: String = map, args: List<Int> = listOf(0, 1, 2)) =
        call(owner, "put", listOf(obj, obj), obj, args, Opcode.INVOKE_INTERFACE)

    private fun apply(target: MutableMethod): List<VpnTelemetryEdit> = target.vpnTelemetryEdits().also { edits ->
        edits.forEach { target.replaceInstruction(it.index, it.replacement) }
    }

    @Test
    fun `exact VPN map key is guarded at sink with all original arguments intact`() {
        val target = method(listOf(literal(1, "is_vpn"), put(),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3), end))
        assertEquals("boolean_map_guard", apply(target).single().kind)
        val code = target.implementation!!.instructions.toList()
        assertEquals("is_vpn", code[0].stringReferenceOrNull())
        assertEquals(Opcode.INVOKE_STATIC, code[1].opcode)
        assertEquals(listOf(0, 1, 2), code[1].invokeRegisters())
        assertEquals(VPN_RUNTIME, code[1].methodReferenceOrNull()!!.definingClass)
        assertEquals("putVpnFlag", code[1].methodReferenceOrNull()!!.name)
        assertEquals(listOf(map, obj, obj), code[1].methodReferenceOrNull()!!.parameterTypes.map { it.toString() })
        assertEquals(Opcode.MOVE_RESULT_OBJECT, code[2].opcode)
        assertEquals(3, (code[2] as OneRegisterInstruction).registerA)
        assertEquals(16, target.implementation!!.registerCount)
    }

    @Test
    fun `map key match is exact and case insensitive rather than a substring`() {
        for (key in listOf("VPN", "vpn_active", "network_check_vpn_detected", "isVpNConnected")) {
            assertEquals(1, method(listOf(literal(1, key), put(), end)).vpnTelemetryEdits().size)
        }
        for (key in listOf("vpn_help_url", "vpn_reason", "vpn_settings", "user", "wireguard")) {
            assertTrue(method(listOf(literal(1, key), put(), end)).vpnTelemetryEdits().isEmpty())
        }
    }

    @Test
    fun `nearby VPN key in another register does not select unrelated map field`() {
        val target = method(listOf(literal(4, "is_vpn"), literal(1, "device_model"), put(), end))
        assertTrue(target.vpnTelemetryEdits().isEmpty())
        val unknownKey = method(listOf(literal(4, "is_vpn"), put(), end))
        assertTrue(unknownKey.vpnTelemetryEdits().isEmpty())
    }

    @Test
    fun `Room schema and arbitrary put methods cannot be mistaken for Map`() {
        for (owner in listOf("Landroidx/room/util/TableInfo;", "Lcustom/Builder;", "Landroid/os/Bundle;")) {
            assertTrue(method(listOf(literal(1, "vpn"), put(owner), end)).vpnTelemetryEdits().isEmpty())
        }
        val wrongSignature = call(map, "put", listOf(text, "Z"), "V", listOf(0, 1, 2), Opcode.INVOKE_INTERFACE)
        assertTrue(method(listOf(literal(1, "vpn"), wrongSignature, end)).vpnTelemetryEdits().isEmpty())
    }

    @Test
    fun `map wrapper preserves source value aliases and does not clobber Boolean input`() {
        val target = method(listOf(literal(1, "vpn"), put(args = listOf(0, 1, 1)), end))
        apply(target)
        val code = target.implementation!!.instructions.toList()
        assertEquals(listOf(0, 1, 1), code[1].invokeRegisters())
        assertEquals("vpn", code[0].stringReferenceOrNull())
        assertEquals(3, code.size)
    }

    @Test
    fun `range map invoke preserves high registers and explicit moved key`() {
        val target = method(listOf(
            literal(1, "vpn"), ImmutableInstruction32x(Opcode.MOVE_OBJECT_16, 301, 1),
            ImmutableInstruction3rc(Opcode.INVOKE_INTERFACE_RANGE, 300, 3,
                ImmutableMethodReference(map, "put", listOf(obj, obj), obj)), end,
        ), registers = 303)
        apply(target)
        val transformed = target.implementation!!.instructions.elementAt(2)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, transformed.opcode)
        assertEquals(listOf(300, 301, 302), transformed.invokeRegisters())
        assertEquals(303, target.implementation!!.registerCount)
    }

    @Test
    fun `overwritten key and branch join are unknown instead of trusting proximity`() {
        val overwritten = method(listOf(literal(1, "vpn"),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 1, 0, ImmutableFieldReference("Lrecord;", "key", text)), put(), end))
        assertTrue(overwritten.vpnTelemetryEdits().isEmpty())
        val joined = method(listOf(ImmutableInstruction10t(Opcode.GOTO, 3), literal(1, "vpn"), put(), end))
        assertTrue(joined.vpnTelemetryEdits().isEmpty())
    }

    @Test
    fun `runtime helper map method cannot instrument itself`() {
        val target = method(listOf(literal(1, "vpn"), put(), end), owner = VPN_RUNTIME)
        assertTrue(target.vpnTelemetryEdits().isEmpty())
    }

    private fun header(
        name: String = "X-VPN-Connected",
        api: String = "header",
        valueParameter: String = "Z",
        args: List<Int> = listOf(0, 1, 2),
        next: Instruction = ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
        owner: String = headerBuilder,
    ) = method(listOf(
        call(text, "valueOf", listOf(valueParameter), text, listOf(3), Opcode.INVOKE_STATIC),
        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
        literal(1, name), call(owner, api, listOf(text, text), headerBuilder, args), next, end,
    ))

    @Test
    fun `only two exact boolean VPN headers replace the isolated string result`() {
        for (name in listOf("X-VPN-Connected", "X-Mobile-IsVpnEnable")) {
            for (api in listOf("header", "addHeader")) {
                val target = header(name, api)
                val edit = apply(target).single()
                assertEquals("http_vpn_header", edit.kind)
                assertEquals(1, edit.index)
                val code = target.implementation!!.instructions.toList()
                assertEquals(Opcode.CONST_STRING, code[1].opcode)
                assertEquals("false", code[1].stringReferenceOrNull())
                assertEquals(2, (code[1] as OneRegisterInstruction).registerA)
                assertEquals(listOf(0, 1, 2), code[3].invokeRegisters())
                assertEquals(name, code[2].stringReferenceOrNull())
                assertEquals(Opcode.MOVE_RESULT_OBJECT, code[4].opcode)
            }
        }
    }

    @Test
    fun `unrelated headers non boolean conversion and other builders are untouched`() {
        for (name in listOf("Authorization", "X-VPN-Reason", "X-VPN-Connected-Debug", "x-vpn-connected")) {
            assertTrue(header(name).vpnTelemetryEdits().isEmpty())
        }
        assertTrue(header(valueParameter = "I").vpnTelemetryEdits().isEmpty())
        assertTrue(header(valueParameter = obj).vpnTelemetryEdits().isEmpty())
        assertTrue(header(owner = "Lcustom/RequestBuilder;").vpnTelemetryEdits().isEmpty())
    }

    @Test
    fun `header value with later uses and aliased receiver or key is not rewritten`() {
        assertTrue(header(next = ImmutableInstruction10x(Opcode.NOP)).vpnTelemetryEdits().isEmpty())
        assertTrue(header(next = ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 5)).vpnTelemetryEdits().isEmpty())
        assertTrue(header(args = listOf(2, 1, 2)).vpnTelemetryEdits().isEmpty())
        assertTrue(header(args = listOf(0, 2, 2)).vpnTelemetryEdits().isEmpty())
    }

    @Test
    fun `post-header write which reads the old string first is not a lifetime boundary`() {
        val readsReceiver = ImmutableInstruction22c(Opcode.IGET_OBJECT, 2, 2,
            ImmutableFieldReference(text, "value", "[B"))
        assertTrue(header(next = readsReceiver).vpnTelemetryEdits().isEmpty())
        assertTrue(header(next = ImmutableInstruction12x(Opcode.MOVE_OBJECT, 2, 2)).vpnTelemetryEdits().isEmpty())
        assertTrue(header(next = ImmutableInstruction21c(Opcode.CHECK_CAST, 2,
            com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference(text))).vpnTelemetryEdits().isEmpty())
    }

    @Test
    fun `post-header constant and field read from a different receiver end string lifetime`() {
        assertEquals(1, header(next = literal(2, "later independent value")).vpnTelemetryEdits().size)
        val independentField = ImmutableInstruction22c(Opcode.IGET_OBJECT, 2, 3,
            ImmutableFieldReference("Lrecord;", "name", text))
        assertEquals(1, header(next = independentField).vpnTelemetryEdits().size)
    }
}
