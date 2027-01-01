package me.toidicakhia.patches.gnav.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.extractInvokeRegisters
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.referencesString
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

private const val FALLBACK_CLASS = "Lme/toidicakhia/extension/gnav/GnavRouteFallback;"

internal object RouteGatewayRequestFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = listOf(
        "Lc23;",
        "Lc23;",
        "Lzj8;",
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
    returnType = "Z",
    strings = listOf(
        "ROUTING_SIGN_IN_REQUIRED",
        "ROUTING_ENDPOINT_NOT_HTTPS",
        "ROUTING_TRAFFIC_RULES_INVALID",
    ),
    custom = { method, _ ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.size == 2 &&
            method.referencesString("/v1/route/validate")
    },
)

internal object TrafficValidationErrorMapperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf("I", "Ljava/lang/String;"),
    strings = listOf(
        "PREMIUM_REQUIRED",
        "UNAUTHORIZED",
        "SIGNED_IN_ELSEWHERE",
        "ROUTE_DAILY_LIMIT",
    ),
    custom = { method, _ ->
        method.referencesString("ROUTING_SIGN_IN_REQUIRED") &&
            method.referencesString("ROUTING_PREMIUM_REQUIRED") &&
            method.referencesString("ROUTING_ACCOUNT_DAILY_LIMIT")
    },
)

internal object TrafficRulesValidationParserFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf(
        "ROUTING_TRAFFIC_RULES_INVALID",
        "violations",
        "revision",
        "valid",
        "version",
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

private fun methodRefMatches(
    ref: MethodReference?,
    returnType: String,
    parameterTypes: List<String>,
): Boolean = ref != null &&
    ref.returnType == returnType &&
    ref.parameterTypes.map { it.toString() } == parameterTypes

private fun findGatewayErrorTarget(insns: List<Instruction>): Int =
    insns.indices.firstOrNull { index ->
        val insn = insns[index]
        val next = insns.getOrNull(index + 1)
        insn.opcode == Opcode.NEW_INSTANCE &&
            (insn as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/IllegalStateException;" &&
            next?.opcode == Opcode.INVOKE_STATIC &&
            methodRefMatches(
                (next as? ReferenceInstruction)?.reference as? MethodReference,
                "Ljava/lang/String;",
                listOf("I", "Ljava/lang/String;"),
            )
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
    val originType = method.parameterTypes.getOrNull(0)?.toString()
        ?: throw PatchException("Missing origin parameter in ${method.definingClass}->${method.name}")
    val destinationType = method.parameterTypes.getOrNull(1)?.toString()
        ?: throw PatchException("Missing destination parameter in ${method.definingClass}->${method.name}")
    val smali = """
        iget-wide v0, p1, $originType->a:D
        iget-wide v2, p1, $originType->b:D
        iget-wide v4, p2, $destinationType->a:D
        iget-wide v6, p2, $destinationType->b:D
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
    val nullRegister = (insns[target] as? OneRegisterInstruction)?.registerA
        ?: throw PatchException(
            "Missing null-result register before ROUTING_SIGN_IN_REQUIRED in " +
                "${method.definingClass}->${method.name}",
        )
    method.replaceInstruction(target, "invoke-static {}, $FALLBACK_CLASS->fallbackOsrmRoute()Ljava/lang/Object;")
    val smali = """
        move-result-object v$nullRegister
        if-eqz v$nullRegister, :original_route_sign_in
        check-cast v$nullRegister, Ljava/util/List;
        return-object v$nullRegister
        :original_route_sign_in
        const/16 v$nullRegister, 0x0
    """.trimIndent()
    method.addInstructions(target + 1, smali)
    return 1
}

/**
 * Makes any failed route response (HTTP 401 from the gateway, a 403 PREMIUM_REQUIRED
 * ticket rejection that leaves the account-limited provider erroring out, or a 5xx from
 * the routing endpoint) try the public OSRM fallback before raising the route error.
 * The app already falls back from the ticket gateway to the direct Bearer endpoint, but
 * when that endpoint or the provider chain fails (for example a free account whose
 * `gnav`/`valhalla` upstream returns errors) the route otherwise ends in
 * "The routing server is temporarily unavailable".
 */
internal fun injectOsrmFallbackOnUnauthorized(method: MutableMethod): Int {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    val target = findGatewayErrorTarget(insns)
    val exceptionReg = (insns[target] as OneRegisterInstruction).registerA
    val connectionReg = findDisconnectRegisterAfter(insns, target + 1)
    method.replaceInstruction(target, "invoke-static {}, $FALLBACK_CLASS->fallbackOsrmRoute()Ljava/lang/Object;")
    val smali = """
        move-result-object v$exceptionReg
        if-eqz v$exceptionReg, :gnav_fallback_error
        check-cast v$exceptionReg, Ljava/util/List;
        invoke-virtual {v$connectionReg}, Ljava/net/HttpURLConnection;->disconnect()V
        return-object v$exceptionReg
        :gnav_fallback_error
        new-instance v$exceptionReg, Ljava/lang/IllegalStateException;
    """.trimIndent()
    method.addInstructions(target + 1, smali)
    return 1
}

private fun findDisconnectRegisterAfter(insns: List<Instruction>, startIdx: Int): Int {
    for (index in startIdx until insns.size) {
        val insn = insns[index]
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass == "Ljava/net/HttpURLConnection;" &&
            ref.name == "disconnect" &&
            ref.parameterTypes.isEmpty() &&
            ref.returnType == "V"
        ) {
            val registers = extractInvokeRegisters(insn)
            if (registers?.size == 1) return registers[0]
        }
    }
    throw PatchException("Missing HttpURLConnection.disconnect call after gateway error throw")
}

/**
 * Lets routes produced by the OSRM fallback skip the G Navigation traffic-rules validation,
 * which needs a live account session and would otherwise reject the fallback route with
 * ROUTING_SIGN_IN_REQUIRED. The validated route object (first parameter) is passed to the
 * extension so the bypass applies only to routes produced by the fallback, never to an
 * account-produced route that happens to share the process.
 */
internal fun injectFallbackValidationBypass(method: MutableMethod): Int {
    val implementation = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException("Expected instance traffic validation method ${method.definingClass}->${method.name}")
    }
    val routeParameter = method.parameterTypes.firstOrNull()?.toString()
    if (routeParameter == null || !routeParameter.startsWith("L") || routeParameter == "Ljava/lang/String;") {
        throw PatchException(
            "Expected object route parameter in ${method.definingClass}->${method.name}, found $routeParameter",
        )
    }
    if (implementation.registerCount < 1) {
        throw PatchException("Method has no registers: ${method.definingClass}->${method.name}")
    }
    val smali = """
        move-object/from16 v0, p1
        invoke-static {v0}, $FALLBACK_CLASS->shouldBypassTrafficValidation(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :continue_normal_validation
        const/4 v0, 0x1
        return v0
        :continue_normal_validation
    """.trimIndent()
    method.addInstructions(0, smali)
    return 1
}

private fun findTrafficValidationConnectionRegister(insns: List<Instruction>): Int {
    for (insn in insns) {
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass != "Ljava/net/HttpURLConnection;" || ref.name != "getResponseCode") continue
        val five = insn as? FiveRegisterInstruction ?: continue
        if (five.registerCount == 1) return five.registerC
    }
    throw PatchException(
        "Missing HttpURLConnection getResponseCode call in traffic validation method",
    )
}

/**
 * Makes the traffic-rules validation fail open when the validation endpoint fails.
 * G Navigation posts validated routes to /v1/route/validate with the account token; when
 * the session is missing/rejected or the server returns an error, blocking navigation
 * leaves the user stranded (for example after an OSRM fallback route was calculated).
 * The error mapper call carries the branch label used by the non-2xx paths, so it is
 * replaced (not preceded) by `disconnect()` + `return true`: inserting instructions before
 * a labelled instruction leaves direct branches to that label jumping past them. A
 * successful 2xx response still goes through the normal parser and violation rules.
 */
internal fun injectTrafficValidationFailOpen(
    method: MutableMethod,
    errorMapperClass: String,
    errorMapperName: String,
): Int {
    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (impl.registerCount < 1) {
        throw PatchException("Method has no registers: ${method.definingClass}->${method.name}")
    }
    val insns = impl.instructions.toList()
    val target = insns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null &&
            ref.definingClass == errorMapperClass &&
            ref.name == errorMapperName &&
            methodRefMatches(ref, "Ljava/lang/String;", listOf("I", "Ljava/lang/String;"))
    }
    if (target < 0) {
        throw PatchException(
            "Missing traffic validation error mapper call " +
                "$errorMapperClass->$errorMapperName in ${method.definingClass}->${method.name}",
        )
    }
    val resultInsn = insns.getOrNull(target + 1)
    if (resultInsn == null ||
        (resultInsn.opcode != Opcode.MOVE_RESULT_OBJECT && resultInsn.opcode != Opcode.MOVE_RESULT)
    ) {
        throw PatchException(
            "Expected move-result after traffic validation error mapper call in " +
                "${method.definingClass}->${method.name}",
        )
    }
    val resultRegister = (resultInsn as OneRegisterInstruction).registerA
    if (resultRegister > 15) {
        throw PatchException(
            "Result register v$resultRegister is too high for const/4 in " +
                "${method.definingClass}->${method.name}",
        )
    }
    val connectionRegister = findTrafficValidationConnectionRegister(insns)
    method.replaceInstruction(
        target,
        "invoke-virtual {v$connectionRegister}, Ljava/net/HttpURLConnection;->disconnect()V",
    )
    method.replaceInstruction(target + 1, "const/4 v$resultRegister, 0x1")
    method.addInstructions(target + 2, "return v$resultRegister")
    return 1
}

/**
 * Makes G Navigation's traffic-rule validation parser return a permissive result when the
 * response body cannot be parsed (for example an HTTP 200 HTML error page from a proxy or
 * a changed schema), instead of throwing ROUTING_TRAFFIC_RULES_INVALID and blocking the route.
 */
internal fun injectTrafficRulesParserFailureBypass(method: MutableMethod): Int {
    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val parameterWords = (if (isStatic) 0 else 1) + method.parameterTypes.sumOf {
        val type = it.toString()
        if (type == "J" || type == "D") 2 else 1
    }
    val localRegisters = impl.registerCount - parameterWords
    if (localRegisters < 5) {
        throw PatchException(
            "Expected at least 5 local registers in ${method.definingClass}->${method.name}, " +
                "found $localRegisters",
        )
    }
    val insns = impl.instructions.toList()
    val returnType = method.returnType
    val resultCtor = insns
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { ref ->
            ref.definingClass == returnType &&
                ref.name == "<init>" &&
                ref.parameterTypes.size == 3 &&
                ref.parameterTypes[0].toString() == "J" &&
                ref.parameterTypes[1].toString() == "Z"
        }
        ?: throw PatchException(
            "Missing traffic validation result constructor on $returnType in " +
                "${method.definingClass}->${method.name}",
        )
    val setType = resultCtor.parameterTypes[2].toString()
    val ctorParams = resultCtor.parameterTypes.joinToString("") { it.toString() }
    val invalidIdx = insns.indexOfFirst { constString(it) == "ROUTING_TRAFFIC_RULES_INVALID" }
    if (invalidIdx < 0) {
        throw PatchException(
            "Missing ROUTING_TRAFFIC_RULES_INVALID in ${method.definingClass}->${method.name}",
        )
    }
    val throwStart = (invalidIdx downTo maxOf(0, invalidIdx - 4)).firstOrNull { index ->
        val insn = insns[index]
        insn.opcode == Opcode.NEW_INSTANCE &&
            (insn as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/IllegalStateException;"
    } ?: throw PatchException(
        "Missing ROUTING_TRAFFIC_RULES_INVALID throw in ${method.definingClass}->${method.name}",
    )
    val smali = """
        new-instance v1, $setType
        invoke-direct {v1}, $setType-><init>()V
        const-wide/16 v2, 0x0
        const/4 v4, 0x1
        new-instance v0, $returnType
        invoke-direct {v0, v2, v3, v4, v1}, $returnType-><init>($ctorParams)V
        return-object v0
    """.trimIndent()
    method.addInstructions(throwStart, smali)
    return 1
}

@Suppress("unused")
val gnavRoutingFallbackPatch = patch(
    name = "Fallback to OSRM when routing returns 401",
    description = "Routes calculations through public OpenStreetMap OSRM when G Navigation's routing gateway " +
        "or routing endpoint rejects a route request (HTTP 401, a ticket rejected with HTTP 403 for a free " +
        "account, or an upstream error), so initial route calculation and Recalculate route still work. " +
        "Routes produced by the fallback skip the account-only traffic-rules check, and a failed traffic-rules " +
        "validation no longer blocks starting navigation or sending the route to the watch.",
    default = true,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val requestMethod = RouteGatewayRequestFingerprint.method
        val trafficRulesMethod = TrafficRulesSignInFingerprint.method
        val errorMapperMethod = TrafficValidationErrorMapperFingerprint.method
        val parserMethod = TrafficRulesValidationParserFingerprint.method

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
        val validationBypass = injectFallbackValidationBypass(trafficRulesMethod)
        val validationFailOpen = injectTrafficValidationFailOpen(
            trafficRulesMethod,
            errorMapperMethod.definingClass,
            errorMapperMethod.name,
        )
        val parserFailOpen = injectTrafficRulesParserFailureBypass(parserMethod)
        if (validationBypass != 1 || validationFailOpen != 1 || parserFailOpen != 1) {
            throw PatchException(
                "Expected 1 traffic validation bypass each in " +
                    "${trafficRulesMethod.definingClass}->${trafficRulesMethod.name} and " +
                    "${parserMethod.definingClass}->${parserMethod.name}, found bypass=$validationBypass " +
                    "failOpen=$validationFailOpen parserFailOpen=$parserFailOpen",
            )
        }
    }
}
