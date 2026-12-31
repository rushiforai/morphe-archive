package me.toidicakhia.patches.gnav

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import me.toidicakhia.patches.gnav.misc.RouteGatewayRequestFingerprint
import me.toidicakhia.patches.gnav.misc.TrafficRulesSignInFingerprint
import me.toidicakhia.patches.gnav.misc.injectOsrmFallbackOnUnauthorized
import me.toidicakhia.patches.gnav.misc.injectOsrmFallbackWithoutSession
import me.toidicakhia.patches.gnav.misc.injectRouteRequestCapture
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GNavRoutingFallbackPatchTest {
    private val fallbackRememberRef =
        "Lme/toidicakhia/extension/gnav/GnavRouteFallback;->remember(DDDDLjava/lang/String;I)V"
    private val fallbackRouteRef =
        "Lme/toidicakhia/extension/gnav/GnavRouteFallback;->fallbackOsrmRoute()Ljava/lang/Object;"
    private val gbThrowRef = ImmutableMethodReference("Lgb;", "o", listOf("Ljava/lang/String;"), "V")
    private val zv4ARef = ImmutableMethodReference(
        "Lzv4;",
        "A",
        listOf("I", "Ljava/lang/String;"),
        "Ljava/lang/String;",
    )

    private fun mutableMethod(
        instructions: List<Instruction>,
        registerCount: Int = 8,
        paramTypes: List<String> = emptyList(),
        returnType: String = "V",
        isStatic: Boolean = true,
    ): MutableMethod {
        val flags = AccessFlags.PUBLIC.value or if (isStatic) AccessFlags.STATIC.value else 0
        val impl = ImmutableMethodImplementation(registerCount, instructions, emptyList(), emptyList())
        return MutableMethod(
            ImmutableMethod(
                "LTestRouteProvider;",
                "request",
                paramTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
                returnType,
                flags,
                emptySet(),
                emptySet(),
                impl,
            ),
        )
    }

    private fun MutableMethod.references(): List<String> =
        implementation!!.instructions.mapNotNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference ?: return@mapNotNull null
            ref.toString()
        }

    private fun Fingerprint.readReturnType(): String? =
        Fingerprint::class.java.getMethod("getReturnType").invoke(this) as String?

    @Suppress("UNCHECKED_CAST")
    private fun Fingerprint.readParameters(): List<String>? =
        Fingerprint::class.java.getMethod("getParameters").invoke(this) as List<String>?

    @Test
    fun `RouteGatewayRequestFingerprint targets the gateway route request method`() {
        assertEquals("Ljava/util/List;", RouteGatewayRequestFingerprint.readReturnType())
        assertEquals(
            listOf(
                "Ly03;",
                "Ly03;",
                "Lzh8;",
                "Ljava/util/Set;",
                "I",
                "Ljava/lang/Double;",
            ),
            RouteGatewayRequestFingerprint.readParameters(),
        )
        assertTrue(
            RouteGatewayRequestFingerprint.strings?.containsAll(
                listOf(
                    "ROUTING_SIGN_IN_REQUIRED",
                    "ROUTING_ENDPOINT_NOT_HTTPS",
                    "/v1/route",
                    "X-GNav-Route-Ticket",
                ),
            ) == true,
        )
    }

    @Test
    fun `injectRouteRequestCapture saves coordinates profile and alternatives`() {
        val method = mutableMethod(
            instructions = listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)),
            registerCount = 29,
            paramTypes = listOf(
                "Ly03;",
                "Ly03;",
                "Lzh8;",
                "Ljava/util/Set;",
                "I",
                "Ljava/lang/Double;",
            ),
            returnType = "Ljava/util/List;",
            isStatic = false,
        )

        assertEquals(1, injectRouteRequestCapture(method))
        assertTrue(method.implementation!!.instructions.count() >= 9)
        assertTrue(fallbackRememberRef in method.references())
    }

    @Test
    fun `injectOsrmFallbackWithoutSession returns OSRM routes before sign-in error`() {
        val method = mutableMethod(
            instructions = listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                ImmutableInstruction21c(
                    Opcode.CONST_STRING,
                    0,
                    ImmutableStringReference("ROUTING_SIGN_IN_REQUIRED"),
                ),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0, gbThrowRef),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )

        assertEquals(1, injectOsrmFallbackWithoutSession(method))
        assertTrue(fallbackRouteRef in method.references())
        assertTrue(method.implementation!!.instructions.any { it.opcode == Opcode.IF_EQZ })
        assertTrue(method.implementation!!.instructions.any { it.opcode == Opcode.RETURN_OBJECT })
    }

    @Test
    fun `injectOsrmFallbackOnUnauthorized catches 401 gateway error`() {
        val method = mutableMethod(
            instructions = listOf(
                ImmutableInstruction21c(
                    Opcode.NEW_INSTANCE,
                    0,
                    ImmutableTypeReference("Ljava/lang/IllegalStateException;"),
                ),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, zv4ARef),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )

        assertEquals(1, injectOsrmFallbackOnUnauthorized(method))
        assertTrue(fallbackRouteRef in method.references())
        assertTrue(
            method.implementation!!.instructions.count { it.opcode == Opcode.IF_EQZ } == 1,
        )
        assertTrue(method.implementation!!.instructions.any { it.opcode == Opcode.RETURN_OBJECT })
    }

    @Test
    fun `fallback injections fail loudly when the route method shape changes`() {
        val empty = mutableMethod(listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        assertFailsWith<PatchException> { injectOsrmFallbackWithoutSession(empty) }
        assertFailsWith<PatchException> { injectOsrmFallbackOnUnauthorized(empty) }
    }

    @Test
    fun `TrafficRulesSignInFingerprint targets the traffic rules sign-in strings`() {
        assertEquals(
            listOf("ROUTING_SIGN_IN_REQUIRED", "ROUTING_ENDPOINT_NOT_HTTPS", "ROUTING_TRAFFIC_RULES_INVALID"),
            TrafficRulesSignInFingerprint.strings,
        )
    }
}
