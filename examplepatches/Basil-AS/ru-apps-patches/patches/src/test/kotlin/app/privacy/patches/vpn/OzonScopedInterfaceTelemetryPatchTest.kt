package app.privacy.patches.vpn

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.shared.intConstant
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.*

class OzonScopedInterfaceTelemetryPatchTest {
    private val serializer = "Lfixture/Header;->serialize(Ljava/util/List;)Ljava/lang/String;"
    private val originalHash = "46db15ac09dc4d0b46d560e833817cec60a1069113d0ac138a4147ab7860ee4a"
    private val wrappedHash = "3719a2e2fb57b548203274da2a6965760e922205bf26b9c3533344fd65fd6202"
    private val spec = OzonScopedTelemetryFingerprint(
        "Lfixture/Header;->header(Ljava/util/List;Ljava/util/List;Landroid/net/NetworkCapabilities;)Lkotlin/Pair;",
        17, setOf(originalHash, wrappedHash),
        AppInterfaceFingerprint(serializer, 0, 0, "unused by the caller-only planner"),
        scopedCallIndex = 7,
    )

    /** Independent fixture with two uses of the same serializer and two API calls. */
    private fun fixture() = MutableMethod(ImmutableMethod(
        "Lfixture/Header;", "header", listOf(
            ImmutableMethodParameter("Ljava/util/List;", emptySet(), null),
            ImmutableMethodParameter("Ljava/util/List;", emptySet(), null),
            ImmutableMethodParameter("Landroid/net/NetworkCapabilities;", emptySet(), null),
        ), "Lkotlin/Pair;", 9,
        emptySet(), emptySet(), ImmutableMethodImplementation(12, emptyList(), emptyList(), emptyList()),
    )).also { method ->
        method.addInstructions(0, """
            const/4 v1, 0x4
            invoke-virtual {v11, v1}, Landroid/net/NetworkCapabilities;->hasTransport(I)Z
            move-result v1
            const/16 v1, 0xf
            invoke-virtual {v11, v1}, Landroid/net/NetworkCapabilities;->hasCapability(I)Z
            move-result v1
            const-string v0, "scoped"
            invoke-static {v9}, $serializer
            move-result-object v2
            new-instance v3, Lkotlin/Pair;
            invoke-direct {v3, v0, v2}, Lkotlin/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
            const-string v0, "dns"
            invoke-static {v10}, $serializer
            move-result-object v2
            new-instance v4, Lkotlin/Pair;
            invoke-direct {v4, v0, v2}, Lkotlin/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
            return-object v3
        """.trimIndent())
    }

    @Test
    fun `only scoped result becomes null while serializer calls and DNS result survive`() {
        val method = fixture()
        // Hashes were independently calculated from canonical text with hashlib.
        assertEquals(originalHash, method.appInterfaceHash(0, 16))
        val before = method.implementation!!.instructions.toList()
        val edit = method.prepareOzonScopedTelemetryEdit(spec)
        assertEquals(8 to 2, edit)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, before[edit.first].opcode)
        method.replaceInstruction(edit.first, intConstant(edit.second))
        val after = method.implementation!!.instructions.toList()
        before.indices.filter { it != 8 }.forEach { assertSame(before[it], after[it]) }
        assertEquals(Opcode.CONST_4, after[8].opcode)
        assertEquals(0L, (after[8] as WideLiteralInstruction).wideLiteral)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, after[13].opcode)
        assertEquals(12, method.implementation!!.registerCount)
    }

    @Test
    fun `complete approved generic VPN transformation is accepted in either patch order`() {
        val method = fixture()
        val vpnEdits = method.vpnStatusEdits()
        assertEquals(2, vpnEdits.size)
        method.applyVpnStatusEdits(vpnEdits)
        assertEquals(wrappedHash, method.appInterfaceHash(0, 16))
        val edit = method.prepareOzonScopedTelemetryEdit(spec)
        method.replaceInstruction(edit.first, intConstant(edit.second))

        val reversed = fixture()
        val firstEdit = reversed.prepareOzonScopedTelemetryEdit(spec)
        reversed.replaceInstruction(firstEdit.first, intConstant(firstEdit.second))
        reversed.applyVpnStatusEdits(reversed.vpnStatusEdits())
        assertEquals(method.appInterfaceCanonical(0, 16), reversed.appInterfaceCanonical(0, 16))
    }

    @Test
    fun `partial API transformation and unrelated changes fail without mutation`() {
        val variants = listOf(
            fixture().also { it.applyVpnStatusEdits(it.vpnStatusEdits().take(1)) },
            fixture().also { it.replaceInstruction(11, "const-string v0, \"different-field\"") },
            fixture().also { it.replaceInstruction(7, "invoke-static {v10}, $serializer") },
        )
        variants.forEach { method ->
            val before = method.appInterfaceCanonical(0, 16)
            assertFailsWith<IllegalArgumentException> { method.prepareOzonScopedTelemetryEdit(spec) }
            assertEquals(before, method.appInterfaceCanonical(0, 16))
        }
    }

    @Test
    fun `wrong field result type or pair dataflow is rejected even with refreshed hash`() {
        val variants = listOf(
            fixture().also { it.replaceInstruction(6, "const-string v0, \"dns\"") },
            fixture().also { it.replaceInstruction(8, "move-result v2") },
            fixture().also {
                it.replaceInstruction(10,
                    "invoke-direct {v3, v0, v1}, Lkotlin/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V")
            },
        )
        variants.forEach { method ->
            val refreshed = spec.copy(hashes = setOf(method.appInterfaceHash(0, 16)))
            assertFailsWith<IllegalArgumentException> { method.prepareOzonScopedTelemetryEdit(refreshed) }
        }
    }
}
