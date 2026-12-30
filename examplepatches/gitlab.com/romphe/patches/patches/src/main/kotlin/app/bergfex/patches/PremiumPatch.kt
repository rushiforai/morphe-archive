package app.bergfex.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val statusNames = setOf("Free", "Lifetime", "Subscription")

// 4.13.0: merged R8 dispatcher whose Function1 invoke(Object) loads the three
// non-obfuscated Pro-status enum fields.
private val premiumStatusMapper4130 = Fingerprint(
    name = "invoke",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, classDef ->
        val fields = method.implementation?.instructions
            ?.filter { it.opcode == Opcode.SGET_OBJECT }
            ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            ?.filter { it.name in statusNames }
            .orEmpty()
        "Lkotlin/jvm/functions/Function1;" in classDef.interfaces &&
            fields.size == 3 && fields.map { it.name }.toSet() == statusNames &&
            fields.all { it.type == it.definingClass && it.type == fields.first().type }
    },
)

// 4.20.0+ (4.20.0, 4.21.4, 4.22.0, 4.22.1, 4.22.2, 4.22.5): dedicated resolve(License, ProStatus)ProStatus
// method loading the three obfuscated Pro-status enum fields. The enum type is
// not hardcoded; it is whatever self-typed enum the method loads and returns.
private val premiumStatusMapper4200 = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        val parameters = method.parameterTypes
        val fields = method.implementation?.instructions
            ?.filter { it.opcode == Opcode.SGET_OBJECT }
            ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            ?.filter { it.definingClass == method.returnType && it.type == method.returnType }
            .orEmpty()
        parameters.size == 2 && parameters[1] == method.returnType &&
            fields.size == 3 && fields.map { it.name }.toSet().size == 3
    },
)

val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Use local Subscription Pro status. Does not grant server-side entitlements.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "bergfex/Ski",
            packageName = "com.bergfex.mobile.android",
            appIconColor = 0xE64033,
            targets = listOf(
                AppTarget(version = "4.13.0", versionCode = 358, isExperimental = false, minSdk = 32),
                AppTarget(version = "4.20.0", versionCode = 468, isExperimental = false, minSdk = 29),
                AppTarget(version = "4.21.4", versionCode = 481, isExperimental = false, minSdk = 29),
                AppTarget(version = "4.22.0", versionCode = 507, isExperimental = false, minSdk = 29),
                AppTarget(version = "4.22.1", versionCode = 509, isExperimental = false, minSdk = 29),
                AppTarget(version = "4.22.2", versionCode = 513, isExperimental = false, minSdk = 32),
                AppTarget(version = "4.22.5", versionCode = 520, isExperimental = false, minSdk = 29),
            ),
        ),
    )

    execute {
        val supported = mapOf(
            "4.13.0" to "358",
            "4.20.0" to "468",
            "4.21.4" to "481",
            "4.22.0" to "507",
            "4.22.1" to "509",
            "4.22.2" to "513",
            "4.22.5" to "520",
        )
        if (packageMetadata.packageName != "com.bergfex.mobile.android" ||
            supported[packageMetadata.versionName] != packageMetadata.versionCode
        ) {
            throw PatchException(
                "Unlock premium supports only bergfex/Ski 4.13.0 (version code 358), " +
                    "4.20.0 (version code 468), 4.21.4 (version code 481), " +
                    "4.22.0 (version code 507), 4.22.1 (version code 509), " +
                    "4.22.2 (version code 513), and 4.22.5 (version code 520).",
            )
        }

        val method = when (packageMetadata.versionName) {
            "4.13.0" -> premiumStatusMapper4130.matchAll(1..1).single().method
            else -> premiumStatusMapper4200.matchAll(1..1).single().method
        }
        val implementation = method.implementation!!

        // Identify the Pro-status enum from the mapper's own field loads.
        val enumType = implementation.instructions
            .filter { it.opcode == Opcode.SGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .first { it.name in statusNames || (it.definingClass == method.returnType && it.type == method.returnType) }
            .definingClass

        // Resolve the obfuscated or plain enum field names through the enum's
        // static initializer, which pairs each status name string with its field.
        val enumClass = classDefBy(enumType)
        val clinit = enumClass.methods.firstOrNull { it.name == "<clinit>" }
            ?: throw PatchException("Pro-status enum has no static initializer.")
        val statusFields = mutableMapOf<String, FieldReference>()
        var pendingStatus: String? = null
        for (instruction in clinit.implementation!!.instructions) {
            if (instruction.opcode == Opcode.CONST_STRING) {
                val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                pendingStatus = if (value in statusNames) value else null
            } else if (pendingStatus != null && instruction.opcode == Opcode.SPUT_OBJECT) {
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                if (field?.definingClass == enumType && field.type == enumType) {
                    statusFields.putIfAbsent(pendingStatus!!, field)
                }
                pendingStatus = null
            }
        }
        if (statusFields.keys != statusNames) {
            throw PatchException("Could not resolve the Pro-status enum fields.")
        }

        val subscription = statusFields.getValue("Subscription")
        val replacedStatuses = setOf(
            statusFields.getValue("Free").name,
            statusFields.getValue("Lifetime").name,
        )
        val replacements = implementation.instructions.withIndex().filter { (_, instruction) ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SGET_OBJECT &&
                field?.definingClass == enumType &&
                field.type == enumType &&
                field.name in replacedStatuses
        }
        if (replacements.size != 2) {
            throw PatchException("Unexpected status loads in the Pro-status mapper.")
        }
        replacements.forEach { (index, instruction) ->
            method.replaceInstruction(
                index,
                BuilderInstruction21c(
                    Opcode.SGET_OBJECT,
                    (instruction as OneRegisterInstruction).registerA,
                    subscription,
                ),
            )
        }
    }
}
