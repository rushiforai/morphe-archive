package me.toidicakhia.patches.gnav

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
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
import me.toidicakhia.patches.gnav.misc.TrafficRulesValidationParserFingerprint
import me.toidicakhia.patches.gnav.misc.TrafficValidationErrorMapperFingerprint
import me.toidicakhia.patches.gnav.misc.injectFallbackValidationBypass
import me.toidicakhia.patches.gnav.misc.injectOsrmFallbackOnUnauthorized
import me.toidicakhia.patches.gnav.misc.injectOsrmFallbackWithoutSession
import me.toidicakhia.patches.gnav.misc.injectRouteRequestCapture
import me.toidicakhia.patches.gnav.misc.injectTrafficRulesParserFailureBypass
import me.toidicakhia.patches.gnav.misc.injectTrafficValidationFailOpen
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
                "Lc23;",
                "Lc23;",
                "Lzj8;",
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
                "Lc23;",
                "Lc23;",
                "Lzj8;",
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
        val disconnectRef = ImmutableMethodReference(
            "Ljava/net/HttpURLConnection;",
            "disconnect",
            emptyList(),
            "V",
        )
        val method = mutableMethod(
            instructions = listOf(
                ImmutableInstruction21c(
                    Opcode.NEW_INSTANCE,
                    0,
                    ImmutableTypeReference("Ljava/lang/IllegalStateException;"),
                ),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, zv4ARef),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
                ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, disconnectRef),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )

        assertEquals(1, injectOsrmFallbackOnUnauthorized(method))
        assertTrue(fallbackRouteRef in method.references())
        assertTrue(
            method.implementation!!.instructions.count { it.opcode == Opcode.IF_EQZ } == 1,
        )
        assertTrue(method.implementation!!.instructions.any { it.opcode == Opcode.RETURN_OBJECT })
        assertTrue(
            "Ljava/net/HttpURLConnection;->disconnect()V" in method.references(),
        )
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

    @Test
    fun `TrafficValidationErrorMapperFingerprint targets route error mapping strings`() {
        assertEquals(
            listOf("PREMIUM_REQUIRED", "UNAUTHORIZED", "SIGNED_IN_ELSEWHERE", "ROUTE_DAILY_LIMIT"),
            TrafficValidationErrorMapperFingerprint.strings,
        )
        assertEquals("Ljava/lang/String;", TrafficValidationErrorMapperFingerprint.readReturnType())
        assertEquals(
            listOf("I", "Ljava/lang/String;"),
            TrafficValidationErrorMapperFingerprint.readParameters(),
        )
    }

    @Test
    fun `TrafficRulesValidationParserFingerprint targets the validation response parser`() {
        assertEquals(
            listOf("ROUTING_TRAFFIC_RULES_INVALID", "violations", "revision", "valid", "version"),
            TrafficRulesValidationParserFingerprint.strings,
        )
        assertEquals(listOf("Ljava/lang/String;"), TrafficRulesValidationParserFingerprint.readParameters())
    }

    @Test
    fun `injectTrafficValidationFailOpen replaces the labelled error mapper with disconnect and true`() {
        val getResponseCodeRef = ImmutableMethodReference(
            "Ljava/net/HttpURLConnection;",
            "getResponseCode",
            emptyList(),
            "I",
        )
        val method = mutableMethod(
            returnType = "Z",
            registerCount = 4,
            instructions = listOf(
                ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, getResponseCodeRef),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, zv4ARef),
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )

        assertEquals(1, injectTrafficValidationFailOpen(method, "Lzv4;", "A"))
        val insns = method.implementation!!.instructions.toList()
        assertEquals(Opcode.INVOKE_VIRTUAL, insns[1].opcode)
        assertEquals(
            "Ljava/net/HttpURLConnection;->disconnect()V",
            (insns[1] as ReferenceInstruction).reference.toString(),
        )
        assertEquals(Opcode.CONST_4, insns[2].opcode)
        assertEquals(1, (insns[2] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.RETURN, insns[3].opcode)
        assertTrue(method.references().none { it.startsWith("Lzv4;->A") })
        // A move-result instruction must directly follow an invoke for ART to verify the dex.
        insns.forEachIndexed { index, insn ->
            if (insn.opcode == Opcode.MOVE_RESULT || insn.opcode == Opcode.MOVE_RESULT_OBJECT) {
                assertTrue(
                    index > 0 && insns[index - 1].opcode.name.startsWith("INVOKE_"),
                    "move-result at index $index does not follow an invoke",
                )
            }
        }
    }

    @Test
    fun `injectTrafficValidationFailOpen fails loudly without connection or move-result`() {
        val methodWithoutConnection = mutableMethod(
            returnType = "Z",
            registerCount = 4,
            instructions = listOf(
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, zv4ARef),
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFailsWith<PatchException> {
            injectTrafficValidationFailOpen(methodWithoutConnection, "Lzv4;", "A")
        }
        val methodWithoutMoveResult = mutableMethod(
            returnType = "Z",
            registerCount = 4,
            instructions = listOf(
                ImmutableInstruction35c(
                    Opcode.INVOKE_VIRTUAL,
                    1,
                    2,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference("Ljava/net/HttpURLConnection;", "getResponseCode", emptyList(), "I"),
                ),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, zv4ARef),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFailsWith<PatchException> {
            injectTrafficValidationFailOpen(methodWithoutMoveResult, "Lzv4;", "A")
        }
    }

    @Test
    fun `injectFallbackValidationBypass passes the validated route to the extension`() {
        val method = mutableMethod(
            instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
            registerCount = 28,
            paramTypes = listOf("Ln96;", "Lzj8;"),
            returnType = "Z",
            isStatic = false,
        )

        assertEquals(1, injectFallbackValidationBypass(method))
        assertTrue(
            "Lme/toidicakhia/extension/gnav/GnavRouteFallback;->shouldBypassTrafficValidation(Ljava/lang/Object;)Z" in
                method.references(),
        )
        val insns = method.implementation!!.instructions.toList()
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[0].opcode)
    }

    @Test
    fun `injectFallbackValidationBypass fails loudly on a static or non-route method`() {
        val staticMethod = mutableMethod(
            instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
            registerCount = 4,
            paramTypes = listOf("Ln96;", "Lzj8;"),
            returnType = "Z",
            isStatic = true,
        )
        assertFailsWith<PatchException> { injectFallbackValidationBypass(staticMethod) }
        val otherMethod = mutableMethod(
            instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
            registerCount = 4,
            paramTypes = listOf("Ljava/lang/String;", "Lzj8;"),
            returnType = "Z",
            isStatic = false,
        )
        assertFailsWith<PatchException> { injectFallbackValidationBypass(otherMethod) }
    }

    @Test
    fun `injectTrafficValidationFailOpen fails loudly when mapper call is missing`() {
        val method = mutableMethod(instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        assertFailsWith<PatchException> { injectTrafficValidationFailOpen(method, "Lzv4;", "A") }
    }

    @Test
    fun `injectTrafficRulesParserFailureBypass returns permissive validation result on parse failure`() {
        val lf8Ctor = ImmutableMethodReference(
            "Llf8;",
            "<init>",
            listOf("J", "Z", "Lyl7;"),
            "V",
        )
        val method = mutableMethod(
            returnType = "Llf8;",
            paramTypes = listOf("Ljava/lang/String;"),
            registerCount = 14,
            instructions = listOf(
                ImmutableInstruction35c(Opcode.INVOKE_DIRECT, 5, 0, 1, 2, 3, 4, lf8Ctor),
                ImmutableInstruction21c(
                    Opcode.NEW_INSTANCE,
                    0,
                    ImmutableTypeReference("Ljava/lang/IllegalStateException;"),
                ),
                ImmutableInstruction21c(
                    Opcode.CONST_STRING,
                    1,
                    ImmutableStringReference("ROUTING_TRAFFIC_RULES_INVALID"),
                ),
                ImmutableInstruction35c(
                    Opcode.INVOKE_DIRECT,
                    2,
                    0,
                    1,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(
                        "Ljava/lang/IllegalStateException;",
                        "<init>",
                        listOf("Ljava/lang/String;"),
                        "V",
                    ),
                ),
                ImmutableInstruction11x(Opcode.THROW, 0),
            ),
        )

        assertEquals(1, injectTrafficRulesParserFailureBypass(method))
        val insns = method.implementation!!.instructions.toList()
        val bypassStart = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.NEW_INSTANCE &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Lyl7;"
        }
        assertTrue(bypassStart >= 0)
        assertTrue(insns.any { it.opcode == Opcode.RETURN_OBJECT })
        val bypassReturn = insns.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        assertEquals(Opcode.INVOKE_DIRECT, insns[bypassReturn - 1].opcode)
        assertEquals(bypassStart + 6, bypassReturn)
    }

    @Test
    fun `injectTrafficRulesParserFailureBypass fails loudly when result constructor is missing`() {
        val method = mutableMethod(
            returnType = "Llf8;",
            paramTypes = listOf("Ljava/lang/String;"),
            instructions = listOf(
                ImmutableInstruction21c(
                    Opcode.CONST_STRING,
                    1,
                    ImmutableStringReference("ROUTING_TRAFFIC_RULES_INVALID"),
                ),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFailsWith<PatchException> { injectTrafficRulesParserFailureBypass(method) }
    }
}
