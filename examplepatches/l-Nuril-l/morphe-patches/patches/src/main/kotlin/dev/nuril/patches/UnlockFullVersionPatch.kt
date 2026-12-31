package dev.nuril.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SERVER_PREMIUM_PLAN_KEY = "server_premium_plan"

private val COMPATIBILITY_REWORD = Compatibility(
    name = "ReWord: Learn English Language",
    packageName = "ru.poas.englishwords",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2E7D32,
    targets = listOf(
        AppTarget(version = "4.5.0"),
        // Strings and instruction shapes are stable, so newer versions are expected
        // to work, but each one still needs a check.
        AppTarget(version = null, isExperimental = true),
    ),
)

@Suppress("unused")
val unlockFullVersionPatch = bytecodePatch(
    name = "Unlock Full Version",
    description = "Unlocks the full version (premium features, no ads, full-version UI state) by making " +
        "the premium state check return true and every plan lookup report a lifetime purchase.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REWORD)

    execute {
        // The premium state class is the one with a no-arg boolean getter that reads
        // the server_premium_plan key from SharedPreferences and checks the stored
        // product id for emptiness.
        val premiumClass = mutableClassDefByOrNull { classDef ->
            classDef.methods.any { it.isPremiumStateCheck() }
        } ?: throw PatchException("Premium state class not found; the app may have changed")

        val isPremium = premiumClass.methods.singleOrNull { it.isPremiumStateCheck() }
            ?: throw PatchException("Premium state check not found; the app may have changed")
        isPremium.apply {
            removeInstructions(0, instructions.count())
            addInstructions(
                0,
                """
                const/4 v0, 0x1
                return v0
                """.trimIndent(),
            )
        }

        // The same class maps the stored premium plan to its public status enum.
        val premiumPlan = premiumClass.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.containsString(SERVER_PREMIUM_PLAN_KEY) &&
                method.returnsEnum()
        } ?: throw PatchException("Premium plan getter not found; the app may have changed")

        val planType = premiumPlan.returnType
        val foreverField = findEnumConstantField(planType, "FOREVER")
        premiumPlan.apply {
            removeInstructions(0, instructions.count())
            addInstructions(
                0,
                """
                sget-object v0, $planType->$foreverField:$planType
                return-object v0
                """.trimIndent(),
            )
        }

        // The reactive entitlement refresh maps billing/server state to Pair(plan, source).
        // Pin it too, otherwise the UI flips back to the free state after the first refresh.
        val planMapper = mutableClassDefByOrNull { classDef ->
            classDef.methods.any { it.isPlanMapper(planType) }
        } ?: throw PatchException("Premium plan mapper not found; the app may have changed")

        val mapMethod = planMapper.methods.singleOrNull { it.isPlanMapper(planType) }
            ?: throw PatchException("Premium plan mapping method not found; the app may have changed")
        val sourceType = mapMethod.findSourceEnumType(planType)
            ?: throw PatchException("Premium source enum not found; the app may have changed")
        val serverField = findEnumConstantField(sourceType, "SERVER")
        mapMethod.apply {
            removeInstructions(0, instructions.count())
            addInstructions(
                0,
                """
                new-instance v0, Landroid/util/Pair;
                sget-object v1, $planType->$foreverField:$planType
                sget-object v2, $sourceType->$serverField:$sourceType
                invoke-direct {v0, v1, v2}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
                return-object v0
                """.trimIndent(),
            )
        }
    }
}

private fun Method.containsString(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true

private fun Method.isPremiumStateCheck(): Boolean =
    returnType == "Z" &&
        parameterTypes.isEmpty() &&
        containsString(SERVER_PREMIUM_PLAN_KEY)

private fun Method.returnsEnum(): Boolean =
    classDefByOrNull(returnType)?.superclass == "Ljava/lang/Enum;"

private fun Method.isPlanMapper(planType: String): Boolean {
    if (name != "apply" || returnType != "Ljava/lang/Object;" ||
        parameterTypes != listOf("Ljava/lang/Object;")
    ) return false
    var hasPair = false
    var hasPlan = false
    var hasSourceEnum = false
    for (instruction in implementation?.instructions ?: emptyList()) {
        val reference = (instruction as? ReferenceInstruction)?.reference ?: continue
        if (reference is MethodReference && reference.definingClass == "Landroid/util/Pair;" &&
            reference.name == "<init>"
        ) {
            hasPair = true
        }
        if (reference is FieldReference && reference.type == reference.definingClass) {
            if (reference.definingClass == planType) {
                hasPlan = true
            } else if (classDefByOrNull(reference.definingClass)?.superclass == "Ljava/lang/Enum;") {
                hasSourceEnum = true
            }
        }
    }
    return hasPair && hasPlan && hasSourceEnum
}

private fun Method.findSourceEnumType(planType: String): String? =
    (implementation?.instructions ?: emptyList())
        .filterIsInstance<ReferenceInstruction>()
        .mapNotNull { it.reference as? FieldReference }
        .firstOrNull { reference ->
            reference.type == reference.definingClass &&
                reference.definingClass != planType &&
                classDefByOrNull(reference.definingClass)?.superclass == "Ljava/lang/Enum;"
        }?.definingClass

private fun findEnumConstantField(enumType: String, constantName: String): String {
    val enumClass = classDefBy(enumType)
    val initializer = enumClass.methods.firstOrNull { it.name == "<clinit>" }
        ?: throw PatchException("Enum initializer not found for $enumType; the app may have changed")
    var sawConstant = false
    for (instruction in initializer.implementation?.instructions ?: emptyList()) {
        val reference = (instruction as? ReferenceInstruction)?.reference
        if (reference is StringReference && reference.string == constantName) {
            sawConstant = true
        } else if (sawConstant && reference is FieldReference &&
            reference.definingClass == enumType && reference.type == enumType
        ) {
            return reference.name
        }
    }
    throw PatchException("Enum constant $constantName not found in $enumType; the app may have changed")
}
