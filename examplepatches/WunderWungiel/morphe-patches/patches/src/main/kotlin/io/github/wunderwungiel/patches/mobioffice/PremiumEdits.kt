package io.github.wunderwungiel.patches.mobioffice

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

/**
 * MobiOffice stores its premium entitlement in the R8-obfuscated license state class `Lyve`
 * (`g` boolean) and pricing plan `dad`. The reference mod forces every premium flag read to true,
 * normalizes the license level to premium, exposes every add-on feature, hides the trial state and
 * skips the Go Premium purchase checks. The same behavior is applied here without touching the
 * native libraries or unrelated app code.
 *
 * `LicenseLevel.a(String)` must keep returning null for null. `Lyve.U()` uses it to detect the app's
 * internal test activation, which would replace the stored license and show a toast on every load.
 */
internal object PremiumEdits {
    const val premiumOwner = "Lyve;"
    const val premiumFlag = "g"
    const val licenseLevelType = "Lcom/mobisystems/registration2/types/LicenseLevel;"
    const val pricingPlanType = "Ldad;"
    const val serialNumberType = "Lcom/mobisystems/registration2/SerialNumber2Office;"
    const val goPremiumBaseType = "Lcom/mobisystems/office/GoPremium/a;"
    const val goPremiumActivityType = "Lcom/mobisystems/office/GoPremium/GoPremium;"

    fun hasPremiumFlagRead(classDef: ClassDef): Boolean =
        classDef.methods.any { it.premiumReadIndices().isNotEmpty() }

    fun premiumReadCount(classDef: ClassDef): Int =
        classDef.methods.sumOf { it.premiumReadIndices().size }

    fun apply(classBy: (String) -> MutableClass, premiumReaders: Iterable<String>) {
        val readTargets = premiumReaders.map { type ->
            val owner = classBy(type)
            val methods = owner.methods.mapNotNull { method ->
                val indices = method.premiumReadIndices()
                if (indices.isEmpty()) null else method to indices
            }
            if (methods.isEmpty()) {
                throw PatchException("MobiOffice premium reader $type has no premium flag read.")
            }
            methods
        }.flatten()
        readTargets.forEach { (method, indices) ->
            val instructions = method.implementation?.instructions ?: throw failure("premium reader")
            indices.forEach { index ->
                val destination = (instructions[index] as TwoRegisterInstruction).registerA
                if (instructions.isConstAt(index + 1, destination, 1)) throw alreadyPatched()
            }
        }

        val level = classBy(licenseLevelType)
        val levelFields = level.fields.filter { it.type == licenseLevelType }.map { it.name }.toSet()
        if (levelFields != setOf("a", "b", "c")) throw failure("license levels")
        val levelInit = level.requireMethod("<init>", listOf("Ljava/lang/String;", "I", "I"), "V")
        val initBody = levelInit.implementation ?: throw failure("license level constructor")
        val typeField = ImmutableFieldReference(licenseLevelType, "_oldLicenseType", "I")
        val fieldWrites = initBody.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IPUT &&
                (instruction as? ReferenceInstruction)?.reference == typeField
        }
        if (fieldWrites.size != 1) throw failure("license level constructor")
        val (initIndex, initInstruction) = fieldWrites.single()
        val initRegister = (initInstruction as? TwoRegisterInstruction)?.registerA
            ?: throw failure("license level constructor")
        if (initBody.instructions.isConstAt(initIndex - 1, initRegister, 2)) throw alreadyPatched()

        val licenseLevelOldType = level.requireMethod("d", emptyList(), "I")
        val pricingPlan = classBy(pricingPlanType)
        val pricingPlanLicense = pricingPlan.requireMethod(
            "j", listOf(licenseLevelType, "Ljava/util/Map;"), licenseLevelType)
        val pricingPlanFeature = pricingPlan.requireMethod(
            "e", listOf("Ljava/lang/String;"), "Ljava/lang/String;")
        val premiumCheck = classBy(serialNumberType).requireMethod(
            "isLicenseLevelPremium", emptyList(), "Z")
        val trialCheck = classBy(premiumOwner).requireMethod("x", emptyList(), "Z")
        val purchaseCheck = classBy(goPremiumBaseType).requireMethod("shouldCheckIfPurchased", emptyList(), "Z")
        val addOnsFinish = classBy(goPremiumActivityType).requireMethod(
            "startAddOnsIfPremiumAndFinish", emptyList(), "V")

        val replacements = listOf(
            replacement(level, licenseLevelOldType, "license level code") {
                body(licenseLevelOldType, "license level code").apply {
                    addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 2))
                    addInstruction(BuilderInstruction11x(Opcode.RETURN, 0))
                }
            },
            replacement(pricingPlan, pricingPlanLicense, "pricing plan license") {
                body(pricingPlanLicense, "pricing plan license").apply {
                    addInstruction(BuilderInstruction21c(Opcode.SGET_OBJECT, 0,
                        ImmutableFieldReference(licenseLevelType, "c", licenseLevelType)))
                    addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
                }
            },
            replacement(pricingPlan, pricingPlanFeature, "pricing plan feature") {
                body(pricingPlanFeature, "pricing plan feature").apply {
                    addInstruction(BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 0,
                        ImmutableStringReference("yes")))
                    addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
                }
            },
            replacement(classBy(serialNumberType), premiumCheck, "license level check") {
                body(premiumCheck, "license level check").apply {
                    addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 1))
                    addInstruction(BuilderInstruction11x(Opcode.RETURN, 0))
                }
            },
            replacement(classBy(premiumOwner), trialCheck, "trial check") {
                body(trialCheck, "trial check").apply {
                    addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 0))
                    addInstruction(BuilderInstruction11x(Opcode.RETURN, 0))
                }
            },
            replacement(classBy(goPremiumBaseType), purchaseCheck, "purchase check") {
                body(purchaseCheck, "purchase check").apply {
                    addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 0))
                    addInstruction(BuilderInstruction11x(Opcode.RETURN, 0))
                }
            },
            replacement(classBy(goPremiumActivityType), addOnsFinish, "add-ons finish") {
                MutableMethodImplementation(addOnsFinish.implementation!!.registerCount).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                }
            },
        )

        // All checks passed; apply the edits.
        readTargets.forEach { (method, indices) ->
            val implementation = method.implementation!!
            indices.sortedDescending().forEach { index ->
                val destination = (implementation.instructions[index] as TwoRegisterInstruction).registerA
                implementation.addInstruction(index + 1, BuilderInstruction11n(Opcode.CONST_4, destination, 1))
            }
        }
        initBody.addInstruction(initIndex, BuilderInstruction11n(Opcode.CONST_4, initRegister, 2))
        replacements.forEach { (owner, method, replacementBody) -> owner.replaceBody(method, replacementBody) }
    }

    private fun replacement(
        owner: MutableClass,
        method: MutableMethod,
        label: String,
        create: () -> MutableMethodImplementation,
    ): Triple<MutableClass, MutableMethod, MutableMethodImplementation> {
        val replacementBody = create()
        val current = method.implementation?.instructions
        if (current != null && sameBody(current, replacementBody.instructions)) throw alreadyPatched()
        return Triple(owner, method, replacementBody)
    }

    private fun sameBody(actual: List<BuilderInstruction>, expected: List<BuilderInstruction>): Boolean =
        actual.size == expected.size && actual.indices.all { sameInstruction(actual[it], expected[it]) }

    private fun sameInstruction(actual: Instruction, expected: Instruction): Boolean {
        if (actual.opcode != expected.opcode) return false
        if (actual is OneRegisterInstruction && expected is OneRegisterInstruction &&
            actual.registerA != expected.registerA) return false
        if (actual is TwoRegisterInstruction && expected is TwoRegisterInstruction &&
            (actual.registerA != expected.registerA || actual.registerB != expected.registerB)) return false
        if (actual is NarrowLiteralInstruction && expected is NarrowLiteralInstruction &&
            actual.narrowLiteral != expected.narrowLiteral) return false
        if (actual is WideLiteralInstruction && expected is WideLiteralInstruction &&
            actual.wideLiteral != expected.wideLiteral) return false
        if (actual is ReferenceInstruction && expected is ReferenceInstruction &&
            actual.reference.toString() != expected.reference.toString()) return false
        return (actual is ReferenceInstruction) == (expected is ReferenceInstruction)
    }

    private fun MutableClass.requireMethod(name: String, parameters: List<String>, result: String): MutableMethod {
        val method = methods.singleOrNull {
            it.name == name && it.returnType == result && it.parameterTypes.map(CharSequence::toString) == parameters
        } ?: throw PatchException("Missing or ambiguous MobiOffice method: $type->$name.")
        if (method.implementation == null) throw PatchException("Missing MobiOffice method body: $type->$name.")
        return method
    }

    private fun body(method: MutableMethod, label: String) =
        MutableMethodImplementation((method.implementation ?: throw failure(label)).registerCount)

    private fun Method.premiumReadIndices(): List<Int> =
        implementation?.instructions?.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode != Opcode.IGET_BOOLEAN) return@mapIndexedNotNull null
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapIndexedNotNull null
            if (field.definingClass == premiumOwner && field.name == premiumFlag && field.type == "Z") index else null
        }.orEmpty()

    private fun List<BuilderInstruction>.isConstAt(index: Int, register: Int, value: Int): Boolean {
        val instruction = getOrNull(index) ?: return false
        return instruction.opcode == Opcode.CONST_4 && instruction is OneRegisterInstruction &&
            instruction.registerA == register && instruction is NarrowLiteralInstruction &&
            instruction.narrowLiteral == value
    }

    private fun MutableClass.replaceBody(method: Method, body: MutableMethodImplementation) {
        val replacement = ImmutableMethod(type, method.name, method.parameters, method.returnType,
            method.accessFlags, method.annotations, method.hiddenApiRestrictions, body).toMutable()
        if (!methods.remove(method)) throw PatchException("MobiOffice method to replace is missing: $type->${method.name}.")
        methods.add(replacement)
    }

    private fun alreadyPatched() =
        PatchException("MobiOffice premium is already patched; the input is not the analyzed original.")

    private fun failure(label: String) =
        PatchException("Unexpected MobiOffice $label; the input is not the analyzed original.")
}
