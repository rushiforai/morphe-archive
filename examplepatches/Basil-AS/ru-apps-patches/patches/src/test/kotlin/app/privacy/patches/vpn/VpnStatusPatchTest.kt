package app.privacy.patches.vpn

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.shared.methodReferenceOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.*

class VpnStatusPatchTest {
    private val caps = "Landroid/net/NetworkCapabilities;"
    private val info = "Landroid/net/NetworkInfo;"
    private val manager = "Landroid/net/ConnectivityManager;"
    private val iface = "Ljava/net/NetworkInterface;"
    private val text = "Ljava/lang/String;"
    private val end = ImmutableInstruction10x(Opcode.RETURN_VOID)

    private fun method(
        body: List<Instruction>,
        registers: Int = 16,
        owner: String = "Ltest/NetworkChecks;",
        tries: List<ImmutableTryBlock> = emptyList(),
    ) = MutableMethod(ImmutableMethod(
        owner, "probe", emptyList(), "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        emptySet(), emptySet(), ImmutableMethodImplementation(registers, body, tries, emptyList()),
    ))

    private fun call(
        owner: String, name: String, parameters: List<String> = emptyList(), result: String = "Z",
        args: List<Int> = listOf(0), opcode: Opcode = Opcode.INVOKE_VIRTUAL,
    ): Instruction {
        val words = args + List(5 - args.size) { 0 }
        return ImmutableInstruction35c(opcode, args.size, words[0], words[1], words[2], words[3], words[4],
            ImmutableMethodReference(owner, name, parameters, result))
    }

    private fun literal(register: Int, value: String) =
        ImmutableInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(value))

    private fun interfaceComparison(
        owner: String = iface, getter: String = "getName", comparison: String = "equals", token: String = "tun0",
    ): MutableMethod = method(listOf(
        call(owner, getter, result = text, args = listOf(3)),
        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
        literal(1, token),
        call(text, comparison, listOf(if (comparison == "equals") "Ljava/lang/Object;" else text), args = listOf(0, 1)),
        ImmutableInstruction11x(Opcode.MOVE_RESULT, 2), end,
    ))

    @Test
    fun `transport wrapper keeps dynamic argument registers and result alias`() {
        val target = method(listOf(
            call(caps, "hasTransport", listOf("I"), args = listOf(15, 4)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 4), end,
        ))
        val planned = target.vpnStatusEdits()
        assertEquals(listOf(VpnEditKind.TRANSPORT), planned.map { it.kind })
        target.applyVpnStatusEdits(planned)
        val code = target.implementation!!.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC, code[0].opcode)
        assertEquals(listOf(15, 4), code[0].invokeRegisters())
        assertEquals(listOf(caps, "I"), code[0].methodReferenceOrNull()!!.parameterTypes.map { it.toString() })
        assertEquals(VPN_RUNTIME, code[0].methodReferenceOrNull()!!.definingClass)
        assertEquals(Opcode.MOVE_RESULT, code[1].opcode)
        assertEquals(4, (code[1] as OneRegisterInstruction).registerA)
        assertEquals(16, target.implementation!!.registerCount)
        assertEquals(3, code.size)
    }

    @Test
    fun `range wrapper accepts receiver and argument beyond byte registers`() {
        val target = method(listOf(
            ImmutableInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, 300, 2,
                ImmutableMethodReference(caps, "hasCapability", listOf("I"), "Z")),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end,
        ), registers = 302)
        assertEquals(VpnEditKind.CAPABILITY, target.vpnStatusEdits().single().kind)
        target.applyVpnStatusEdits(target.vpnStatusEdits())
        val first = target.implementation!!.instructions.first()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, first.opcode)
        assertEquals(listOf(300, 301), first.invokeRegisters())
        assertEquals("hasCapability", first.methodReferenceOrNull()!!.name)
        assertEquals(302, target.implementation!!.registerCount)
    }

    @Test
    fun `helper implementation is excluded to avoid wrapper recursion`() {
        val target = method(listOf(call(caps, "hasTransport", listOf("I"), args = listOf(0, 1)), end), owner = VPN_RUNTIME)
        assertTrue(target.vpnStatusEdits().isEmpty())
    }

    @Test
    fun `same method names on other APIs and wrong signatures are untouched`() {
        for (reference in listOf(
            Triple("Lcustom/Transport;", listOf("I"), "Z"),
            Triple(caps, listOf("J"), "Z"),
            Triple(caps, listOf("I"), "I"),
        )) {
            val target = method(listOf(call(reference.first, "hasTransport", reference.second, reference.third, listOf(0, 1)), end))
            assertTrue(target.vpnStatusEdits().isEmpty())
        }
        val nonVirtual = method(listOf(call(caps, "hasTransport", listOf("I"), args = listOf(0, 1), opcode = Opcode.INVOKE_STATIC), end))
        assertTrue(nonVirtual.vpnStatusEdits().isEmpty())
    }

    @Test
    fun `network enumeration callbacks requests routing and DNS retain original calls`() {
        val calls = listOf(
            call(manager, "registerDefaultNetworkCallback", listOf("Landroid/net/ConnectivityManager\$NetworkCallback;"), "V", listOf(0, 1)),
            call(manager, "requestNetwork", listOf("Landroid/net/NetworkRequest;", "Landroid/net/ConnectivityManager\$NetworkCallback;"), "V", listOf(0, 1, 2)),
            call(manager, "getAllNetworks", result = "[Landroid/net/Network;"),
            call(manager, "getActiveNetwork", result = "Landroid/net/Network;"),
            call(iface, "getNetworkInterfaces", result = "Ljava/util/Enumeration;", args = emptyList(), opcode = Opcode.INVOKE_STATIC),
            call(iface, "getInetAddresses", result = "Ljava/util/Enumeration;"),
            call(iface, "isUp"),
            call("Landroid/net/LinkProperties;", "getDnsServers", result = "Ljava/util/List;"),
            call("Landroid/net/LinkProperties;", "getRoutes", result = "Ljava/util/List;"),
            call("Landroid/net/LinkProperties;", "getHttpProxy", result = "Landroid/net/ProxyInfo;"),
            call(caps, "getTransportTypes", result = "[I"),
            call("Landroid/net/NetworkRequest\$Builder;", "addTransportType", listOf("I"), "Landroid/net/NetworkRequest\$Builder;", listOf(0, 1)),
        )
        val target = method(calls + end)
        assertTrue(target.vpnStatusEdits().isEmpty())
        target.applyVpnStatusEdits(emptyList())
        assertEquals(calls.map { it.methodReferenceOrNull().toString() },
            target.implementation!!.instructions.dropLast(1).map { it.methodReferenceOrNull().toString() })
    }

    private fun legacyComparison(branch: Opcode, kind: Int = 17): MutableMethod = method(listOf(
        call(info, "getType", result = "I", args = listOf(3)),
        ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
        ImmutableInstruction21s(Opcode.CONST_16, 1, kind),
        ImmutableInstruction22t(branch, 0, 1, 3),
        ImmutableInstruction10x(Opcode.NOP), end,
    ))

    @Test
    fun `legacy TYPE VPN equality is false without replacing NetworkInfo type`() {
        val target = legacyComparison(Opcode.IF_EQ)
        assertEquals(VpnEditKind.LEGACY_COMPARISON, target.vpnStatusEdits().single().kind)
        target.applyVpnStatusEdits(target.vpnStatusEdits())
        val code = target.implementation!!.instructions.toList()
        assertEquals("getType", code[0].methodReferenceOrNull()!!.name)
        assertEquals(Opcode.MOVE_RESULT, code[1].opcode)
        assertEquals(Opcode.NOP, code[3].opcode)
    }

    @Test
    fun `legacy TYPE VPN inequality jumps to the same original branch target`() {
        val target = legacyComparison(Opcode.IF_NE)
        target.applyVpnStatusEdits(target.vpnStatusEdits())
        val code = target.implementation!!.instructions.toList()
        val branch = code[3]
        assertEquals(Opcode.GOTO_32, branch.opcode)
        val branchAddress = code.take(3).sumOf { it.codeUnits }
        val targetAddress = branchAddress + (branch as OffsetInstruction).codeOffset
        assertEquals(code.dropLast(1).sumOf { it.codeUnits }, targetAddress)
        assertEquals(Opcode.RETURN_VOID, code.last().opcode)
    }

    @Test
    fun `non VPN type comparison and unrelated literal seventeen are preserved`() {
        assertTrue(legacyComparison(Opcode.IF_EQ, 1).vpnStatusEdits().isEmpty())
        val target = method(listOf(
            ImmutableInstruction21s(Opcode.CONST_16, 0, 3),
            ImmutableInstruction21s(Opcode.CONST_16, 1, 17),
            ImmutableInstruction22t(Opcode.IF_EQ, 0, 1, 3),
            ImmutableInstruction10x(Opcode.NOP), end,
        ))
        assertTrue(target.vpnStatusEdits().isEmpty())
    }

    private fun legacyConnected(kind: Int, getter: String = "isConnected"): MutableMethod = method(listOf(
        ImmutableInstruction21s(Opcode.CONST_16, 1, kind),
        call(manager, "getNetworkInfo", listOf("I"), info, listOf(0, 1)),
        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
        call(info, getter, args = listOf(2)),
        ImmutableInstruction11x(Opcode.MOVE_RESULT, 20), end,
    ), registers = 24)

    @Test
    fun `only connection checks on proven VPN NetworkInfo return false`() {
        for (getter in listOf("isConnected", "isConnectedOrConnecting", "isAvailable")) {
            val target = legacyConnected(17, getter)
            assertEquals(VpnEditKind.LEGACY_CONNECTED, target.vpnStatusEdits().single().kind)
            target.applyVpnStatusEdits(target.vpnStatusEdits())
            val changed = target.implementation!!.instructions.elementAt(4)
            assertEquals(Opcode.CONST_16, changed.opcode)
            assertEquals(20, (changed as OneRegisterInstruction).registerA)
            assertEquals(0, (changed as NarrowLiteralInstruction).narrowLiteral)
        }
        assertTrue(legacyConnected(1).vpnStatusEdits().isEmpty())
    }

    @Test
    fun `interface and LinkProperties getter provenance permits precise tunnel comparisons`() {
        for ((owner, getter) in listOf(iface to "getName", iface to "getDisplayName", "Landroid/net/LinkProperties;" to "getInterfaceName")) {
            for (token in listOf("tun0", "tap1", "ppp0", "wg0", "utun2", "ipsec0", "ip_vti0", "tailscale0")) {
                val target = interfaceComparison(owner, getter, token = token)
                assertEquals(VpnEditKind.INTERFACE_COMPARISON, target.vpnStatusEdits().single().kind)
                target.applyVpnStatusEdits(target.vpnStatusEdits())
                val changed = target.implementation!!.instructions.elementAt(4)
                assertEquals(Opcode.CONST_4, changed.opcode)
                assertEquals(0, (changed as NarrowLiteralInstruction).narrowLiteral)
                assertEquals(getter, target.implementation!!.instructions.first().methodReferenceOrNull()!!.name)
            }
        }
    }

    @Test
    fun `startsWith and contains use interface as receiver and exact tunnel token`() {
        assertEquals(1, interfaceComparison(comparison = "startsWith", token = "tun").vpnStatusEdits().size)
        assertEquals(1, interfaceComparison(comparison = "contains", token = "wg").vpnStatusEdits().size)
        assertTrue(interfaceComparison(comparison = "startsWith", token = "wlan").vpnStatusEdits().isEmpty())
        val ref = ImmutableMethodReference(text, "startsWith", listOf(text), "Z")
        assertFalse(isVpnNameComparison(ref, listOf(VpnValue.Text("tun"), VpnValue.InterfaceName)))
    }

    @Test
    fun `equals accepts reversed token but ordinary string literals are not evidence`() {
        val equal = ImmutableMethodReference(text, "equals", listOf("Ljava/lang/Object;"), "Z")
        assertTrue(isVpnNameComparison(equal, listOf(VpnValue.Text("tun0"), VpnValue.InterfaceName)))
        assertFalse(isVpnNameComparison(equal, listOf(VpnValue.Text("tun0"), VpnValue.Text("tun0"))))
        val target = method(listOf(
            literal(0, "tun0"), literal(1, "tun0"),
            call(text, "equals", listOf("Ljava/lang/Object;"), args = listOf(0, 1)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 2), end,
        ))
        assertTrue(target.vpnStatusEdits().isEmpty())
    }

    @Test
    fun `network type name accepts VPN but arbitrary strings and tunnel names do not`() {
        assertEquals(1, interfaceComparison(info, "getTypeName", token = "VPN").vpnStatusEdits().size)
        assertTrue(interfaceComparison(info, "getTypeName", token = "tun0").vpnStatusEdits().isEmpty())
        assertTrue(interfaceComparison(token = "vpn").vpnStatusEdits().isEmpty())
        assertTrue(interfaceComparison("Lcustom/Record;", "getName").vpnStatusEdits().isEmpty())
    }

    @Test
    fun `moves and case normalization retain interface provenance`() {
        val target = method(listOf(
            call(iface, "getName", result = text, args = listOf(3)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 4, 0),
            call(text, "toLowerCase", result = text, args = listOf(4)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 5), literal(1, "tun0"),
            call(text, "equals", listOf("Ljava/lang/Object;"), args = listOf(5, 1)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 2), end,
        ))
        assertEquals(VpnEditKind.INTERFACE_COMPARISON, target.vpnStatusEdits().single().kind)
    }

    @Test
    fun `field overwrite kills interface provenance before comparison`() {
        val target = method(listOf(
            call(iface, "getName", result = text, args = listOf(3)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 3, ImmutableFieldReference("Lother;", "label", text)),
            literal(1, "tun0"), call(text, "equals", listOf("Ljava/lang/Object;"), args = listOf(0, 1)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 2), end,
        ))
        assertTrue(target.vpnStatusEdits().isEmpty())
    }

    @Test
    fun `wide write overlapping a token register kills the literal`() {
        val code = listOf<Instruction>(literal(1, "tun0"), ImmutableInstruction21s(Opcode.CONST_WIDE_16, 0, 0), end)
        assertEquals(VpnValue.Unknown, VpnInstructionFlow(method(code), code).valueBefore(2, 1))
    }

    @Test
    fun `incoming branch joins reject skipped literal definitions`() {
        val code = listOf<Instruction>(
            ImmutableInstruction10t(Opcode.GOTO, 3), literal(1, "tun0"), end,
        )
        assertEquals(VpnValue.Unknown, VpnInstructionFlow(method(code), code).valueBefore(2, 1))
    }

    @Test
    fun `switch case entry cannot inherit a linear literal definition`() {
        val code = listOf<Instruction>(
            literal(1, "tun0"), // address 0
            ImmutableInstruction31t(Opcode.PACKED_SWITCH, 0, 6), // address 2; payload at 8
            ImmutableInstruction10x(Opcode.NOP), // address 5
            ImmutableInstruction10x(Opcode.NOP), // address 6; case target
            end, // address 7
            ImmutablePackedSwitchPayload(listOf(ImmutableSwitchElement(0, 4))),
        )
        assertEquals(VpnValue.Unknown, VpnInstructionFlow(method(code), code).valueBefore(3, 1))
    }

    @Test
    fun `exception handler entries and move exception are inference barriers`() {
        val code = listOf<Instruction>(
            literal(1, "tun0"), // address 0
            ImmutableInstruction10t(Opcode.GOTO, 3), // address 2 -> 5
            ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0), // address 3, handler
            ImmutableInstruction10x(Opcode.NOP), // address 4
            end, // address 5
        )
        val target = method(code, tries = listOf(ImmutableTryBlock(0, 2, listOf(ImmutableExceptionHandler("Ljava/lang/Exception;", 3)))))
        val flow = VpnInstructionFlow(target, code)
        assertEquals(VpnValue.Unknown, flow.valueBefore(2, 1))
        assertEquals(VpnValue.Unknown, flow.valueBefore(3, 1))
    }
}
