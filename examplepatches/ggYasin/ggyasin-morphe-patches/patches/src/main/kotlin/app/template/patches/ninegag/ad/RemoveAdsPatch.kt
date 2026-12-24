package app.template.patches.ninegag.ad

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.template.patches.ninegag.util.returnBoxedBooleanEarly
import app.template.patches.ninegag.util.returnEarly
import app.template.patches.ninegag.hosts.HostsBlocker
import app.template.patches.ninegag.hosts.HostsBlockerConfig
import app.template.patches.ninegag.hosts.baseHostsBlockerPatch
import app.template.patches.ninegag.shared.COMPATIBILITY_NINEGAG
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove 9GAG ads, promoted posts and trackers",
    description = "Disables ad gates and bottom-banner initialization, filters promoted feed posts, and blocks listed ad/tracking hosts."
) {
    compatibleWith(COMPATIBILITY_NINEGAG)

    dependsOn(
        baseHostsBlockerPatch {
            HostsBlockerConfig(
                hostsBlocker = HostsBlocker.fromString(AD_HOSTS)
            )
        },
        hideAdContainersPatch,
        hidePromotedPostsPatch,
        hideBottomBannerPatch
    )

    execute {
        check(packageMetadata.versionName in setOf("8.23.0", "8.26.1", "8.30.07")) {
            "Unaudited 9GAG version: ${packageMetadata.versionName}"
        }
        if (packageMetadata.versionName != "8.23.0") {
            val newest = packageMetadata.versionName == "8.30.07"
            val policyType = if (newest) "Lnb;" else "Lgb;"
            val blockerType = if (newest) "Lma;" else "Lfa;"
            val paidAccessType = if (newest) "Lhk7;" else "Lo57;"
            val entitlementType = if (newest) "Lpb;" else "Lib;"
            // 8.26.1 uses a nullable block reason: null ENABLES ads. The shared
            // base policy feeds startup, synchronous checks and the runtime flow.
            // Return its real NotInitialized blocker; never forge entitlement.
            val policyClass = classDefBy(policyType)
            val policy = policyClass.methods.single {
                it.name == "b" && it.returnType == blockerType &&
                    it.parameterTypes.map { type -> type.toString() } ==
                    listOf("Z", paidAccessType, entitlementType) &&
                    it.accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value)
            }
            val body = checkNotNull(policy.implementation)
            val instructions = body.instructions.toList()
            val fields = instructions.mapNotNull {
                (it as? ReferenceInstruction)?.reference as? FieldReference
            }
            val enumClass = classDefBy(blockerType)
            val enumStrings = enumClass.methods.flatMap { method ->
                method.implementation?.instructions?.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                } ?: emptyList()
            }
            check(body.registerCount == 3 && instructions.size == 22 &&
                instructions[20].opcode == Opcode.CONST_4 &&
                instructions[21].opcode == Opcode.RETURN_OBJECT &&
                setOf("NotInitialized", "ConsentUnresolved", "PaidAccessUnresolved", "PaidAccess", "Nsfw", "Subscription")
                    .all { it in enumStrings } &&
                fields.filter { it.definingClass == entitlementType && it.type == "Z" }
                    .map { it.name }.toSet() == setOf("a", "b") &&
                fields.filter { it.definingClass == blockerType && it.type == blockerType }
                    .map { it.name }.toSet() == setOf("b", "c", "d", "f") &&
                enumClass.fields.any { it.name == "a" && it.type == blockerType }
            ) { "9GAG ${packageMetadata.versionName} ad-block policy no longer has its validated structure" }
            if (newest) {
                // Pin the nullable policy's control-flow, not merely its return type.
                check(instructions.map { it.opcode } == listOf(
                    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL, Opcode.IF_NEZ, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT,
                    Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT, Opcode.SGET_OBJECT,
                    Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT, Opcode.IGET_BOOLEAN,
                    Opcode.IF_EQZ, Opcode.IGET_BOOLEAN, Opcode.IF_EQZ, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT,
                    Opcode.CONST_4, Opcode.RETURN_OBJECT
                )) { "9GAG nullable policy control-flow changed" }
                val enumInit = checkNotNull(enumClass.methods.single { it.name == "<clinit>" }.implementation)
                    .instructions.toList()
                check(enumInit.size == 34 && enumInit[0].opcode == Opcode.NEW_INSTANCE &&
                    ((enumInit[1] as? ReferenceInstruction)?.reference as? StringReference)?.string == "NotInitialized" &&
                    enumInit[4].opcode == Opcode.SPUT_OBJECT &&
                    ((enumInit[4] as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == blockerType && it.name == "a" && it.type == blockerType
                    } == true
                ) { "9GAG NotInitialized is not the audited enum singleton" }
                val wrapper = policyClass.methods.single {
                    it.name == "a" && it.returnType == blockerType &&
                        it.parameterTypes.map { type -> type.toString() } ==
                        listOf("Z", "Z", paidAccessType, "Z", entitlementType)
                }
                val wrapperBody = checkNotNull(wrapper.implementation).instructions.toList()
                check(wrapperBody.size == 15 && wrapperBody.map { it.opcode } == listOf(
                    Opcode.IF_NEZ, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT, Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.SGET_OBJECT,
                    Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.SGET_OBJECT, Opcode.IF_EQ,
                    Opcode.GOTO, Opcode.IF_EQZ, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT
                ) && ((wrapperBody[9] as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                    it.definingClass == blockerType && it.name == "f" && it.type == blockerType
                } == true) { "9GAG wrapper no longer preserves NotInitialized as a blocker" }
            }
            mutableClassDefBy(policyClass).methods.single {
                it.name == policy.name && it.parameterTypes == policy.parameterTypes &&
                    it.returnType == policy.returnType
            }.addInstructions(0, """
                sget-object p0, $blockerType->a:$blockerType
                return-object p0
            """)
        } else {
            AdGateFingerprint.method.returnEarly(false)
            RuntimeAdGateFingerprint.method.returnBoxedBooleanEarly(false)
        }
    }
}
