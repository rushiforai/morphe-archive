package app.notknownn.patches.batteryguru

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.registersUsed
import app.notknownn.patches.batteryguru.Constants.COMPATIBILITY_BATTERY_GURU
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val premiumPatch = patch(
    name = "Enable premium",
    description = "Unlocks premium features and removes the premium entry points.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTERY_GURU)

    execute {
        // --- Premium class (SKU constructor) ---------------------------------
        val classMatches = PremiumClassFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru premium class (SKU constructor).")
        if (classMatches.size != 1) {
            throw PatchException("Expected exactly one Battery Guru premium class, found ${classMatches.size}.")
        }
        val premiumClassType = classMatches.single().classDef.type

        // --- Premium state writer: derive the flow field and post method -----
        val setterMatches = PremiumSetterFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru premium state writer (t(Boolean)).")
        if (setterMatches.size != 1) {
            throw PatchException("Expected exactly one premium state writer, found ${setterMatches.size}.")
        }
        val setter = setterMatches.single().method
        val setterInstructions = setter.implementation?.instructions
            ?: throw PatchException("The premium state writer has no body.")

        val flowField = setterInstructions
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? FieldReference }
            .firstOrNull { it.definingClass == premiumClassType }
            ?: throw PatchException("Could not resolve the premium flow field in t(Boolean).")
        val flowType = flowField.type

        val postMethod = setterInstructions
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? MethodReference }
            .firstOrNull {
                it.definingClass == flowType &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Object;") &&
                    it.returnType.toString() == "V"
            }
            ?: throw PatchException("Could not resolve the premium flow post method in t(Boolean).")

        if (setter.implementation?.registerCount != 2) {
            throw PatchException(
                "Unexpected premium writer register count ${setter.implementation?.registerCount}; expected 2 (.locals 0)."
            )
        }

        setter.addInstructions(
            0,
            """
                sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                iget-object p0, p0, $premiumClassType->${flowField.name}:$flowType
                invoke-virtual {p0, p1}, $flowType->${postMethod.name}(Ljava/lang/Object;)V
                return-void
            """
        )

        // --- Constructor seed: TRUE before <flow>-><init>(Object)V -----------
        val ctorMatches = PremiumCtorFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru premium constructor.")
        if (ctorMatches.size != 1) {
            throw PatchException("Expected exactly one premium constructor, found ${ctorMatches.size}.")
        }
        val ctor = ctorMatches.single().method
        val ctorInstructions = ctor.implementation?.instructions?.toList()
            ?: throw PatchException("The premium constructor has no body.")

        val initIndices = ctorInstructions.indices.filter { index ->
            val reference = (ctorInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            reference != null &&
                reference.definingClass == flowType &&
                reference.name == "<init>" &&
                reference.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;")
        }
        if (initIndices.size != 1) {
            throw PatchException(
                "Expected exactly one $flowType.<init>(Object) call in the premium constructor, found ${initIndices.size}."
            )
        }
        val initIndex = initIndices.single()
        val argumentRegister = when (val init = ctorInstructions[initIndex]) {
            is FiveRegisterInstruction -> init.registerD
            is RegisterRangeInstruction -> init.startRegister + 1
            else -> throw PatchException("Could not read the premium flow constructor argument register.")
        }
        ctor.addInstructions(
            initIndex,
            "sget-object v$argumentRegister, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"
        )

        // --- Optional parity: billing getter returns the premium flow --------
        val getterMatches = BillingGetterFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru billing getter (q()).")
        if (getterMatches.size != 1) {
            throw PatchException("Expected exactly one billing getter, found ${getterMatches.size}.")
        }
        val getter = getterMatches.single().method
        if (getter.implementation?.registerCount != 1) {
            throw PatchException(
                "Unexpected billing getter register count ${getter.implementation?.registerCount}; expected 1 (.locals 0)."
            )
        }
        getter.addInstructions(
            0,
            """
                iget-object p0, p0, $premiumClassType->${flowField.name}:$flowType
                return-object p0
            """
        )

        // ====================================================================
        // Premium entry points
        // ====================================================================

        // ----------------------------------------------------------------------
        // 1. Resolve the premium route object (no hardcoded class names).
        //    The click bundle is the only `invoke()` lambda with .locals 3
        //    (registerCount 4), a packed-switch, and a navigation pair.
        //    Version-locked case index (748) locates the premium navigation,
        //    whose route is then validated structurally.
        // ----------------------------------------------------------------------
        val clickBundleFingerprint = Fingerprint(
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = emptyList(),
            interfaces = listOf("Lie3;"),
            custom = { method, _ ->
                val implementation = method.implementation
                implementation != null &&
                    implementation.registerCount == 4 &&
                    implementation.instructions.toList().let { instructions ->
                        // Any navigation pair (route resolved below from the version-locked case).
                        instructions.indices.any { isNavCallPair(instructions, it, null, "b") }
                    }
            },
        )

        val clickBundles = clickBundleFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru premium click bundle.")
        if (clickBundles.size != 1) {
            throw PatchException(
                "Expected exactly one premium click bundle, found ${clickBundles.size}: " +
                    clickBundles.joinToString { it.method.definingClass }
            )
        }
        val referenceMethod = clickBundles.single().method
        val referenceInstructions = instructionsOf(referenceMethod)
            ?: throw PatchException("${referenceMethod.definingClass}->invoke() has no body.")
        if (referenceInstructions.size <= PREMIUM_NAV_INVOKE_INDEX) {
            throw PatchException(
                "${referenceMethod.definingClass}->invoke(): too few instructions for the " +
                    "version-locked premium nav index $PREMIUM_NAV_INVOKE_INDEX."
            )
        }

        // Identify the premium route type from the version-locked premium case (748: index 40).
        val routeLoad = referenceInstructions[PREMIUM_NAV_INVOKE_INDEX - 1] as? ReferenceInstruction
            ?: throw PatchException(
                "No route load at invoke() index ${PREMIUM_NAV_INVOKE_INDEX - 1}."
            )
        val routeField = routeLoad.reference as? FieldReference
            ?: throw PatchException(
                "Invoke() index ${PREMIUM_NAV_INVOKE_INDEX - 1} does not load a route object."
            )
        if (routeLoad.opcode != Opcode.SGET_OBJECT || routeField.name != "INSTANCE") {
            throw PatchException(
                "Unexpected route load at invoke() index ${PREMIUM_NAV_INVOKE_INDEX - 1}; " +
                    "expected sget-object ..., <route>->INSTANCE."
            )
        }
        val premiumRouteType = routeField.definingClass

        // Validate the resolved route is the serialized premium route.
        val routeClass = classDefByOrNull(premiumRouteType)
            ?: throw PatchException("The premium route object $premiumRouteType is not present.")
        if (!routeClass.interfaces.contains("Lwb5;")) {
            throw PatchException("The premium route ${routeClass.type} does not implement Lwb5.")
        }
        if (routeClass.fields.none { it.name == "INSTANCE" && it.type == premiumRouteType }) {
            throw PatchException("The premium route ${routeClass.type} has no INSTANCE field.")
        }
        if (routeClass.methods.none {
                it.name == "serializer" &&
                    it.returnType == "Lkotlinx/serialization/KSerializer;"
            }
        ) {
            throw PatchException("The premium route ${routeClass.type} has no serializer().")
        }
        val serializerFactoryTypes = classDefByStrings(PREMIUM_ROUTE_SERIAL_NAME)
            .map { it.type }
            .toSet()
        if (serializerFactoryTypes.isEmpty()) {
            throw PatchException(
                "Could not find the class holding the serial name \"$PREMIUM_ROUTE_SERIAL_NAME\"."
            )
        }
        val routeBuildsFactory = routeClass.methods
            .firstOrNull { it.name == "<clinit>" }
            ?.implementation
            ?.instructions
            ?.any { instruction ->
                val typeReference = (instruction as? ReferenceInstruction)?.reference as? TypeReference
                instruction.opcode == Opcode.NEW_INSTANCE &&
                    typeReference != null &&
                    typeReference.type in serializerFactoryTypes
            } ?: false
        if (!routeBuildsFactory) {
            throw PatchException(
                "The premium route ${routeClass.type} does not build the premium serializer " +
                    "factory (${serializerFactoryTypes.joinToString()})."
            )
        }

        // ----------------------------------------------------------------------
        // 2. Neutralise every premium click case in the `Lie3` click bundles
        //    (aj0, qb7).
        // ----------------------------------------------------------------------
        val clickLambdaFingerprint = Fingerprint(
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = emptyList(),
            interfaces = listOf("Lie3;"),
            custom = { method, _ ->
                method.implementation?.instructions?.toList()?.let { instructions ->
                    instructions.indices.any { isNavCallPair(instructions, it, premiumRouteType, "b") }
                } ?: false
            },
        )
        val clickLambdas = clickLambdaFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the premium click bundles.")
        if (clickLambdas.isEmpty()) {
            throw PatchException("No premium click bundle (Lie3) contains a premium navigation.")
        }

        var clickCases = 0
        clickLambdas.forEach { match ->
            clickCases += neutraliseClickCase(match.method, premiumRouteType)
        }
        if (clickCases == 0) {
            throw PatchException("No premium click case was neutralised; aborting.")
        }

        // ----------------------------------------------------------------------
        // 3. Neutralise the premium event dispatch in the `Lke3` bundle (bj0).
        //    Required for 748: the event path also navigates to the premium route.
        // ----------------------------------------------------------------------
        val eventLambdaFingerprint = Fingerprint(
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;"),
            interfaces = listOf("Lke3;"),
            custom = { method, _ ->
                method.implementation?.instructions?.toList()?.let { instructions ->
                    instructions.indices.any { isNavCallPair(instructions, it, premiumRouteType, "c") }
                } ?: false
            },
        )
        val eventLambdas = eventLambdaFingerprint.matchAllOrNull().orEmpty()
        if (eventLambdas.size > 1) {
            throw PatchException(
                "Expected at most one premium event bundle, found ${eventLambdas.size}: " +
                    eventLambdas.joinToString { it.method.definingClass }
            )
        }
        var eventCases = 0
        eventLambdas.forEach { match ->
            eventCases += neutraliseEventCase(match.method, premiumRouteType)
        }

        // Version-locked sanity: 748 has 6 (aj0) + 7 (qb7) = 13 click cases and 1 event case.
        if (clickCases != EXPECTED_CLICK_CASES) {
            throw PatchException(
                "Neutralised $clickCases premium click cases; expected $EXPECTED_CLICK_CASES for " +
                    "2.5.1.3 (748). The bundle layout changed; review before shipping."
            )
        }
        if (eventCases != EXPECTED_EVENT_CASES) {
            throw PatchException(
                "Neutralised $eventCases premium event cases; expected $EXPECTED_EVENT_CASES for " +
                    "2.5.1.3 (748). The event bundle layout changed; review before shipping."
            )
        }

        // ----------------------------------------------------------------------
        // 4. Remove the premium diamond glyph from the top bar.
        //    Path-based and id-independent. The <vector> wrapper is kept so the
        //    id still resolves.
        // ----------------------------------------------------------------------
        resourceXml("res/drawable/ic_premium.xml").use { drawable ->
            drawable.elements("path").toList().forEach { it.remove() }
        }
    }
}

/**
 * Serialization name of the premium route; the premium route factory holds this literal.
 * (748: `uj5` case `0xe`, referenced from `w86.<clinit>`.)
 */
private const val PREMIUM_ROUTE_SERIAL_NAME =
    "com.paget96.batteryguru.ui.screens.premium.PremiumRoute"

/**
 * The diamond / premium entry points all end in a navigation call to the premium route object.
 * There are exactly three navigation bundles that reference the premium route `INSTANCE`:
 *
 * - `aj0` (implements `Lie3`, no-arg click)         -> 6 `tc5.b(premiumRoute)` cases
 * - `qb7` (implements `Lie3`, no-arg click)         -> 7 `tc5.b(premiumRoute)` cases
 * - `bj0` (implements `Lke3`, event dispatch)       -> 1 `tc5.c(premiumRoute)` case
 *
 * The previous version of this patch only replaced a single `aj0` selector case (`0xe`, the
 * premium-panel CTA). The home/top-bar diamond is a *different* selector of the same bundles, so
 * this patch neutralises every premium-route navigation in all three bundles. Back navigation
 * (`tc5.a()`) and every other route are left untouched; the shared dispatcher `tc5` and the route
 * object itself are never edited.
 */

/**
 * Shape of a premium navigation pair: `sget-object <reg>, <routeType>->INSTANCE` immediately
 * followed by `invoke-virtual {p0, <reg>}, <dispatcher>-><methodName>(Lwb5;)V`.
 * `methodName` is `b` in the click bundles (`aj0`, `qb7`) and `c` in the event bundle (`bj0`).
 */
private fun isNavCallPair(
    instructions: List<Instruction>,
    index: Int,
    routeType: String?,
    methodName: String,
): Boolean {
    val load = instructions.getOrNull(index) as? ReferenceInstruction ?: return false
    if (load.opcode != Opcode.SGET_OBJECT) return false
    val routeField = load.reference as? FieldReference ?: return false
    if (routeField.name != "INSTANCE") return false
    if (routeType != null && routeField.definingClass != routeType) return false

    val call = instructions.getOrNull(index + 1) as? ReferenceInstruction ?: return false
    if (call.opcode != Opcode.INVOKE_VIRTUAL) return false
    val target = call.reference as? MethodReference ?: return false

    return target.name == methodName &&
        target.returnType.toString() == "V" &&
        target.parameterTypes.map { it.toString() } == listOf("Lwb5;")
}

private fun instructionsOf(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): List<Instruction>? =
    method.implementation?.instructions?.toList()

/**
 * Neutralise every premium click (`tc5.b`) inside the resolved click bundle. Each premium case is
 * `sget premium; invoke b; return-object <unit>`; replacing the `invoke` with
 * `return-object <unit>` makes the case a no-op while keeping the `sget` (dead) and the switch
 * case label intact. The Unit register is read from the existing trailing `return-object`, so no
 * register/`.locals` change is required.
 */
private fun neutraliseClickCase(
    method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    routeType: String,
): Int {
    val implementation = method.implementation
        ?: throw PatchException("${method.definingClass}->invoke() has no body.")
    val instructions = implementation.instructions.toList()
    val registerCount = implementation.registerCount

    var count = 0
    var index = 0
    while (index <= instructions.size - 2) {
        if (isNavCallPair(instructions, index, routeType, "b")) {
            val routeLoad = instructions[index] as OneRegisterInstruction
            val navCall = instructions[index + 1]
            val operands = navCall.registersUsed
            if (operands.size != 2 || operands[0] != registerCount - 1 || operands[1] != routeLoad.registerA) {
                throw PatchException(
                    "${method.definingClass}->invoke(): unexpected operands at premium nav " +
                        "${operands.joinToString(prefix = "{", postfix = "}")}; aborting."
                )
            }
            val following = instructions.getOrNull(index + 2)
            val unit = following as? OneRegisterInstruction
            if (following == null ||
                following.opcode != Opcode.RETURN_OBJECT ||
                unit == null
            ) {
                throw PatchException(
                    "${method.definingClass}->invoke(): premium nav is not followed by a " +
                        "return-object; cannot derive the Unit register. Aborting."
                )
            }
            method.replaceInstruction(index + 1, "return-object v${unit.registerA}")
            count++
        }
        index++
    }
    return count
}

/** Neutralise the single premium event dispatch (`tc5.c`) inside the event bundle (`bj0`). */
private fun neutraliseEventCase(
    method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    routeType: String,
): Int {
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("${method.definingClass}->invoke() has no body.")

    var count = 0
    var index = 0
    while (index <= instructions.size - 2) {
        if (isNavCallPair(instructions, index, routeType, "c")) {
            // `sget premium; invoke c; goto <epilogue>`. A label-free `nop` lets execution fall
            // through to the existing goto and skip the premium navigation.
            method.replaceInstruction(index + 1, "nop")
            count++
        }
        index++
    }
    return count
}

/**
 * Version-locked (2.5.1.3 / 748) 0-based opcode index of the premium navigation `invoke-virtual`
 * inside the click bundle (`aj0.invoke`, line 218): `sget-object w86->INSTANCE` (index 39) +
 * `invoke-virtual {p0, v0}, Ltc5;->b(Lwb5;)V` (index 40). Re-validated by the surrounding shape
 * assertions; a shifted layout throws instead of editing the wrong instruction.
 */
private const val PREMIUM_NAV_INVOKE_INDEX = 40

/** 748: `aj0` has 6 premium `tc5.b(w86)` cases, `qb7` has 7. */
private const val EXPECTED_CLICK_CASES = 13

/** 748: `bj0` has 1 premium `tc5.c(w86)` case. */
private const val EXPECTED_EVENT_CASES = 1
