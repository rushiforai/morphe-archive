package me.toidicakhia.patches.gnav.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

private const val FALLBACK_CLASS = "Lme/toidicakhia/extension/gnav/GnavRouteFallback;"
private const val HTTP_UNAUTHORIZED = 0x191

internal object RouteGatewayRequestFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = listOf(
        "Ly03;",
        "Ly03;",
        "Lzh8;",
        "Ljava/util/Set;",
        "I",
        "Ljava/lang/Double;",
    ),
    strings = listOf(
        "ROUTING_SIGN_IN_REQUIRED",
        "ROUTING_ENDPOINT_NOT_HTTPS",
        "/v1/route",
        "X-GNav-Route-Ticket",
    ),
)

internal object TrafficRulesSignInFingerprint : Fingerprint(
    definingClass = "Lmn0;",
    name = "j",
    returnType = "Z",
    parameters = listOf("Lx76;", "Lzh8;"),
    strings = listOf(
        "ROUTING_SIGN_IN_REQUIRED",
        "ROUTING_ENDPOINT_NOT_HTTPS",
        "ROUTING_TRAFFIC_RULES_INVALID",
    ),
)

private fun constString(insn: Instruction): String? =
    if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
    } else {
        null
    }

private fun findSignInRequiredTarget(insns: List<Instruction>): Int {
    val stringIndex = insns.indexOfFirst { constString(it) == "ROUTING_SIGN_IN_REQUIRED" }
    if (stringIndex < 0) {
        throw PatchException("Missing ROUTING_SIGN_IN_REQUIRED in route gateway request method")
    }
    val target = stringIndex - 1
    if (target < 0 || insns[target].opcode != Opcode.CONST_16 && insns[target].opcode != Opcode.CONST_4) {
        throw PatchException(
            "Expected a constant null before ROUTING_SIGN_IN_REQUIRED in route gateway request method",
        )
    }
    return target
}

private fun findGatewayErrorTarget(insns: List<Instruction>): Int =
    insns.indices.firstOrNull { index ->
        val insn = insns[index]
        val next = insns.getOrNull(index + 1)
        insn.opcode == Opcode.NEW_INSTANCE &&
            (insn as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/IllegalStateException;" &&
            next?.opcode == Opcode.INVOKE_STATIC &&
            (next as? ReferenceInstruction)?.reference?.toString() ==
                "Lzv4;->A(ILjava/lang/String;)Ljava/lang/String;"
    } ?: throw PatchException(
        "Missing gateway error throw in route gateway request method",
    )

/**
 * Captures the route request coordinates/profile so a fallback provider can rebuild it
 * when the G Navigation routing gateway rejects the request.
 */
internal fun injectRouteRequestCapture(method: MutableMethod): Int {
    val implementation = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (implementation.registerCount < 10) {
        throw PatchException(
            "Expected at least 10 registers in ${method.definingClass}->${method.name}, " +
                "found ${implementation.registerCount}",
        )
    }
    val smali = """
        iget-wide v0, p1, Ly03;->a:D
        iget-wide v2, p1, Ly03;->b:D
        iget-wide v4, p2, Ly03;->a:D
        iget-wide v6, p2, Ly03;->b:D
        invoke-virtual {p3}, Ljava/lang/Enum;->name()Ljava/lang/String;
        move-result-object v8
        move/from16 v9, p5
        invoke-static/range {v0 .. v9}, $FALLBACK_CLASS->remember(DDDDLjava/lang/String;I)V
    """.trimIndent()
    method.addInstructions(0, smali)
    return 1
}

/**
 * Makes a failed route request without an access token try the public OSRM fallback
 * instead of throwing ROUTING_SIGN_IN_REQUIRED.
 */
internal fun injectOsrmFallbackWithoutSession(method: MutableMethod): Int {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    val target = findSignInRequiredTarget(insns)
    method.replaceInstruction(target, "invoke-static {}, $FALLBACK_CLASS->fallbackOsrmRoute()Ljava/lang/Object;")
    val smali = """
        move-result-object v0
        if-eqz v0, :original_route_sign_in
        check-cast v0, Lmn4;
        return-object v0
        :original_route_sign_in
        const/16 v16, 0x0
    """.trimIndent()
    method.addInstructions(target + 1, smali)
    return 1
}

/**
 * Makes an HTTP 401 (including SIGNED_IN_ELSEWHERE) from the routing gateway try the
 * public OSRM fallback before raising the route error.
 */
internal fun injectOsrmFallbackOnUnauthorized(method: MutableMethod): Int {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    val target = findGatewayErrorTarget(insns)
    method.replaceInstruction(target, "const/16 v1, $HTTP_UNAUTHORIZED")
    val smali = """
        if-ne v3, v1, :error_path
        invoke-static {}, $FALLBACK_CLASS->fallbackOsrmRoute()Ljava/lang/Object;
        move-result-object v1
        if-eqz v1, :error_path
        check-cast v1, Lmn4;
        invoke-virtual {v4}, Ljava/net/HttpURLConnection;->disconnect()V
        return-object v1
        :error_path
        new-instance v0, Ljava/lang/IllegalStateException;
    """.trimIndent()
    method.addInstructions(target + 1, smali)
    return 1
}

/**
 * Lets routes produced by the OSRM fallback skip the G Navigation traffic-rules validation,
 * which needs a live account session and would otherwise reject the fallback route with
 * ROUTING_SIGN_IN_REQUIRED.
 */
internal fun injectFallbackValidationBypass(method: MutableMethod): Int {
    val implementation = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (implementation.registerCount < 1) {
        throw PatchException("Method has no registers: ${method.definingClass}->${method.name}")
    }
    val smali = """
        invoke-static {}, $FALLBACK_CLASS->consumeFallbackRoute()Z
        move-result v0
        if-eqz v0, :continue_normal_validation
        const/4 v0, 0x1
        return v0
        :continue_normal_validation
    """.trimIndent()
    method.addInstructions(0, smali)
    return 1
}

@Suppress("unused")
val gnavRoutingFallbackPatch = patch(
    name = "Fallback to OSRM when routing returns 401",
    description = "Routes calculations through public OpenStreetMap OSRM when G Navigation's routing gateway " +
        "rejects a route request with HTTP 401 (for example after a single-device sign-out or an unverified " +
        "session), so initial route calculation and Recalculate route still work.",
    default = true,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val requestMethod = RouteGatewayRequestFingerprint.method
        val captured = injectRouteRequestCapture(requestMethod)
        val signInFallback = injectOsrmFallbackWithoutSession(requestMethod)
        val unauthorizedFallback = injectOsrmFallbackOnUnauthorized(requestMethod)
        if (captured != 1 || signInFallback != 1 || unauthorizedFallback != 1) {
            throw PatchException(
                "Routing fallback injection expected 1 site each in " +
                    "${requestMethod.definingClass}->${requestMethod.name}, " +
                    "found capture=$captured signIn=$signInFallback unauthorized=$unauthorizedFallback",
            )
        }
        val trafficRulesMethod = TrafficRulesSignInFingerprint.method
        val validationBypass = injectFallbackValidationBypass(trafficRulesMethod)
        if (validationBypass != 1) {
            throw PatchException(
                "Expected 1 fallback validation bypass in " +
                    "${trafficRulesMethod.definingClass}->${trafficRulesMethod.name}, " +
                    "found $validationBypass",
            )
        }
    }
}
