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
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val premiumPatch = patch(
    name = "Enable premium",
    description = "Unlocks premium features.",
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
        val premiumClassMatch = classMatches.single()
        val premiumClassType = premiumClassMatch.classDef.type
        val premiumClassDef = classDefByOrNull(premiumClassType)
            ?: throw PatchException("The premium class $premiumClassType is not present.")

        // --- Premium state writer: derive the flow field and post method -----
        val setterMatches = PremiumSetterFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru premium state writer ((Boolean)V).")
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
            ?: throw PatchException("Could not resolve the premium flow field in the premium state writer.")
        val flowType = flowField.type

        val postMethod = setterInstructions
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? MethodReference }
            .firstOrNull {
                it.definingClass == flowType &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Object;") &&
                    it.returnType.toString() == "V"
            }
            ?: throw PatchException("Could not resolve the premium flow post method in the premium state writer.")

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
        // The SKU constructor is the PremiumClassFingerprint match itself.
        val ctor = premiumClassMatch.method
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

        // --- Billing getter: repoint the billing flow to the premium flow ----
        // Resolved by shape, not by name: a zero-arg getter returning the flow type whose whole
        // body reads another field of the premium class and returns it (2.5.1.5 Play q() reads
        // `n`, Community m() reads `l`). The premium getter (s()/o()) reads the flow field itself
        // and is excluded by the field-name check.
        val getterMatches = premiumClassDef.methods.filter { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType.toString() == flowType &&
                method.implementation?.registerCount == 1 &&
                method.implementation?.instructions?.toList()?.let { instructions ->
                    val readField =
                        (instructions.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
                    instructions.size == 2 &&
                        instructions[0].opcode == Opcode.IGET_OBJECT &&
                        instructions[1].opcode == Opcode.RETURN_OBJECT &&
                        readField != null &&
                        readField.definingClass == premiumClassType &&
                        readField.type == flowType &&
                        readField.name != flowField.name
                } ?: false
        }
        if (getterMatches.size != 1) {
            throw PatchException("Expected exactly one Battery Guru billing getter, found ${getterMatches.size}.")
        }
        val getterSignature = getterMatches.single()
        val getter = premiumClassMatch.classDef.methods.firstOrNull { method ->
            method.name == getterSignature.name &&
                method.parameterTypes.isEmpty() &&
                method.returnType.toString() == flowType
        } ?: throw PatchException(
            "Could not resolve the billing getter ${getterSignature.definingClass}->${getterSignature.name}() for editing."
        )
        getter.addInstructions(
            0,
            """
                iget-object p0, p0, $premiumClassType->${flowField.name}:$flowType
                return-object p0
            """
        )

        // ====================================================================
        // Premium navigation
        // ====================================================================

        // ----------------------------------------------------------------------
        // 1. Resolve the premium route singleton (no hardcoded class names).
        //    The class holding the PremiumRoute serial name builds the route's
        //    `@Serializable` annotation; the case for PremiumRoute loads
        //    `<route>->INSTANCE` right before the serial-name literal.
        // ----------------------------------------------------------------------
        val serializerFactoryTypes = classDefByStrings(PREMIUM_ROUTE_SERIAL_NAME)
            .map { it.type }
            .toSet()
        if (serializerFactoryTypes.isEmpty()) {
            throw PatchException(
                "Could not find the class holding the serial name \"$PREMIUM_ROUTE_SERIAL_NAME\"."
            )
        }
        val routeTypes = mutableSetOf<String>()
        for (factoryType in serializerFactoryTypes) {
            val factoryClass = classDefByOrNull(factoryType) ?: continue
            for (method in factoryClass.methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                val labelIndex = instructions.indexOfFirst { instruction ->
                    val isConstString =
                        instruction.opcode == Opcode.CONST_STRING ||
                            instruction.opcode == Opcode.CONST_STRING_JUMBO
                    if (!isConstString) return@indexOfFirst false
                    ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                        ?.string == PREMIUM_ROUTE_SERIAL_NAME
                }
                if (labelIndex < 0) continue
                for (index in (labelIndex - 1) downTo maxOf(0, labelIndex - 8)) {
                    val load = instructions[index]
                    if (load.opcode != Opcode.SGET_OBJECT) continue
                    val field = (load as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (field.name == "INSTANCE" && field.type == field.definingClass) {
                        routeTypes += field.definingClass
                        break
                    }
                }
            }
        }
        if (routeTypes.size != 1) {
            throw PatchException(
                "Expected exactly one Battery Guru premium route, found ${routeTypes.size}: " +
                    routeTypes.joinToString()
            )
        }
        val premiumRouteType = routeTypes.single()
        val routeClass = classDefByOrNull(premiumRouteType)
            ?: throw PatchException("The premium route object $premiumRouteType is not present.")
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
        val routeInterface = routeClass.interfaces.singleOrNull()
            ?: throw PatchException(
                "The premium route ${routeClass.type} does not implement exactly one route interface."
            )

        // ----------------------------------------------------------------------
        // 2. Neutralise every premium navigation call.
        //    Any method that loads `<premium route>->INSTANCE` and calls
        //    `invoke-virtual(..., <route interface>)V` navigates to the premium
        //    screen (click handlers and the event dispatch). Replacing the
        //    `invoke-virtual` with a label-free `nop` keeps the switch labels
        //    and the following return/goto intact while skipping the navigation.
        // ----------------------------------------------------------------------
        val navFingerprint = Fingerprint(
            custom = { method, _ ->
                premiumNavInvokeIndices(
                    method.implementation?.instructions?.toList(),
                    premiumRouteType,
                    routeInterface
                ).isNotEmpty()
            },
        )
        val navSites = navFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find any Battery Guru premium navigation call.")
        var neutralised = 0
        navSites.forEach { match ->
            val method = match.method
            val instructions = method.implementation?.instructions?.toList()
            premiumNavInvokeIndices(instructions, premiumRouteType, routeInterface).forEach { index ->
                method.replaceInstruction(index, "nop")
                neutralised++
            }
        }
        if (neutralised !in 14..15) {
            throw PatchException(
                "Neutralised $neutralised premium navigation calls; expected 14 (Play) or 15 (Community)."
            )
        }

        // ----------------------------------------------------------------------
        // 3. Remove the premium diamond glyph from the top bar.
        //    Path-based and id-independent. The <vector> wrapper is kept so the
        //    id still resolves.
        // ----------------------------------------------------------------------
        resourceXml("res/drawable/ic_premium.xml").use { drawable ->
            drawable.elements("path").toList().forEach { it.remove() }
        }
    }
}

/**
 * Serialization name of the premium route. The class holding this literal builds the route's
 * `@Serializable` annotation, so the literal anchors the route object without hardcoded names.
 */
private const val PREMIUM_ROUTE_SERIAL_NAME =
    "com.paget96.batteryguru.ui.screens.premium.PremiumRoute"

/**
 * Indices of every premium navigation call inside a method: an `invoke-virtual` with the route
 * interface parameter and `V` return that follows `sget-object <route>->INSTANCE` within four
 * instructions and passes the register the route object was loaded into. The dispatcher methods
 * (`b(Route)` / `c(Route)`) are not matched because their `sget-object` is followed by an
 * identity comparison instead of a navigation call.
 */
private fun premiumNavInvokeIndices(
    instructions: List<Instruction>?,
    premiumRouteType: String,
    routeInterface: String
): List<Int> {
    if (instructions == null) return emptyList()
    val indices = mutableListOf<Int>()
    for (index in instructions.indices) {
        val load = instructions[index]
        if (load.opcode != Opcode.SGET_OBJECT) continue
        val field = (load as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (field.definingClass != premiumRouteType || field.name != "INSTANCE") continue
        val loadedRegister = (load as? OneRegisterInstruction)?.registerA ?: continue
        val limit = minOf(index + 5, instructions.size)
        for (nextIndex in (index + 1) until limit) {
            val call = instructions[nextIndex] as? ReferenceInstruction ?: continue
            val target = call.reference as? MethodReference ?: continue
            if (call.opcode == Opcode.INVOKE_VIRTUAL &&
                target.returnType.toString() == "V" &&
                target.parameterTypes.map { it.toString() } == listOf(routeInterface) &&
                call.registersUsed.contains(loadedRegister)
            ) {
                indices.add(nextIndex)
                break
            }
        }
    }
    return indices
}
