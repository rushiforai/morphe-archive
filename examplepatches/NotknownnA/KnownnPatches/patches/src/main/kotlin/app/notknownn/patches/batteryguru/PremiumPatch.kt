package app.notknownn.patches.batteryguru

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.batteryguru.Constants.COMPATIBILITY_BATTERY_GURU
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val premiumPatch = patch(
    name = "Enable premium",
    description = "Unlocks premium features locally.",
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
    }
}
