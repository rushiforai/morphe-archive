package app.template.patches.expertplayer.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_EXPERTPLAYER
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val SYNTHETIC_HELPER = "morpheSyntheticEntitlement"
private const val WITH_ENTITLEMENT_HELPER = "morpheWithEntitlement"
private const val SYNTHETIC_ENTITLEMENT_ID = "premium"

/**
 * The Dart app reads premium from RevenueCat's `CustomerInfo.entitlements.active` map. RevenueCat
 * builds that map by filtering the parsed entitlement entries on `EntitlementInfo.isActive`, so
 * forcing the constructor's isActive argument only helps accounts that already have an entitlement
 * entry (for example an expired subscription). A never-subscribed account has no EntitlementInfo
 * objects at all, leaving the active map empty.
 *
 * This patch forces isActive for existing entries and injects one synthetic active EntitlementInfo
 * into RevenueCat's EntitlementInfos constructor, in both the `all` and `active` maps. The helper
 * is added to the already-resolved EntitlementInfo class, and the EntitlementInfos constructor is
 * found by shape (a Map first parameter plus an isActive field read of EntitlementInfo), so no R8
 * class or field name is pinned. Purchases and RevenueCat keep running; server features stay
 * locked.
 */
@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Experimental: unlocks premium features. Server features stay locked.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EXPERTPLAYER)

    execute {
        val entitlementInfoClass = EntitlementInfoToStringFingerprint.classDef
        val entitlementInfoType = entitlementInfoClass.type

        // EntitlementInfo has a single constructor, (String identifier, Z isActive, Z willRenew, ...).
        // Fails loudly if the toString anchor or that constructor shape changes.
        val constructors = entitlementInfoClass.methods.filter {
            val parameters = it.parameterTypes.map { type -> type.toString() }
            it.name == "<init>" && it.implementation != null && parameters.size > 2 &&
                parameters[0] == "Ljava/lang/String;" && parameters[1] == "Z"
        }
        val constructor = constructors.singleOrNull()
            ?: throw PatchException("expected one EntitlementInfo(String, Z, ...) constructor, found ${constructors.size}")

        // Writes isActive = true before the original field store, so the value stored is always true.
        constructor.addInstructionsChecked(0, "const/4 p2, 0x1")

        val parameters = constructor.parameterTypes.map { it.toString() }
        if (parameters.size != 16 ||
            parameters[0] != "Ljava/lang/String;" || parameters[1] != "Z" || parameters[2] != "Z" ||
            parameters[4] != "Ljava/util/Date;" || parameters[5] != "Ljava/util/Date;" ||
            parameters[6] != "Ljava/util/Date;" ||
            parameters[8] != "Ljava/lang/String;" || parameters[9] != "Ljava/lang/String;" ||
            parameters[10] != "Z" ||
            parameters[11] != "Ljava/util/Date;" || parameters[12] != "Ljava/util/Date;" ||
            parameters[14] != "Lorg/json/JSONObject;" ||
            listOf(3, 7, 13, 15).any { !parameters[it].startsWith("L") }
        ) {
            throw PatchException("unexpected EntitlementInfo constructor parameters: $parameters")
        }

        fun enumConstant(type: String, name: String): String {
            val owner = classDefBy(type)
            val field = owner.staticFields.singleOrNull { it.name == name && it.type == type }
                ?: throw PatchException("$type has no static field $name of its own type")
            return "$type->${field.name}:${field.type}"
        }

        val periodType = enumConstant(parameters[3], "NORMAL")
        val store = enumConstant(parameters[7], "PLAY_STORE")
        val ownershipType = enumConstant(parameters[13], "PURCHASED")
        val verification = enumConstant(parameters[15], "VERIFIED")
        val ctorDescriptor = parameters.joinToString("")

        val syntheticHelper = ImmutableMethod(
            entitlementInfoType,
            SYNTHETIC_HELPER,
            emptyList(),
            entitlementInfoType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(17),
        ).toMutable().apply {
            addInstructionsChecked(
                0,
                """
                    new-instance v0, $entitlementInfoType
                    const-string v1, "$SYNTHETIC_ENTITLEMENT_ID"
                    const/4 v2, 0x1
                    const/4 v3, 0x1
                    sget-object v4, $periodType
                    new-instance v5, Ljava/util/Date;
                    invoke-direct {v5}, Ljava/util/Date;-><init>()V
                    new-instance v6, Ljava/util/Date;
                    invoke-direct {v6}, Ljava/util/Date;-><init>()V
                    const/4 v7, 0x0
                    sget-object v8, $store
                    const-string v9, "$SYNTHETIC_ENTITLEMENT_ID"
                    const/4 v10, 0x0
                    const/4 v11, 0x0
                    const/4 v12, 0x0
                    const/4 v13, 0x0
                    sget-object v14, $ownershipType
                    new-instance v15, Lorg/json/JSONObject;
                    invoke-direct {v15}, Lorg/json/JSONObject;-><init>()V
                    sget-object v16, $verification
                    invoke-direct/range {v0 .. v16}, $entitlementInfoType-><init>($ctorDescriptor)V
                    return-object v0
                """.trimIndent(),
            )
        }
        val withEntitlementHelper = ImmutableMethod(
            entitlementInfoType,
            WITH_ENTITLEMENT_HELPER,
            listOf(
                ImmutableMethodParameter("Ljava/util/Map;", null, null),
                ImmutableMethodParameter(entitlementInfoType, null, null),
            ),
            "Ljava/util/Map;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructionsChecked(
                0,
                """
                    new-instance v0, Ljava/util/LinkedHashMap;
                    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V
                    invoke-interface {v0, v2}, Ljava/util/Map;->putAll(Ljava/util/Map;)V
                    const-string v1, "$SYNTHETIC_ENTITLEMENT_ID"
                    invoke-interface {v0, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v1
                    return-object v0
                """.trimIndent(),
            )
        }
        entitlementInfoClass.methods.add(syntheticHelper)
        entitlementInfoClass.methods.add(withEntitlementHelper)

        // Find EntitlementInfos by its constructor shape: (Map all, Verification), reading
        // EntitlementInfo.isActive while building the active map.
        val candidates = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (method.isEntitlementInfosConstructor(entitlementInfoType)) {
                    candidates += classDef to method
                }
            }
        }
        val infosRef = candidates.singleOrNull()
            ?: throw PatchException("expected one EntitlementInfos(Map, ...) constructor, found ${candidates.size}")
        val infosClassDef = infosRef.first
        val instanceFields = infosClassDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
        val allField = instanceFields.singleOrNull { it.type == "Ljava/util/Map;" }
            ?: throw PatchException("${infosClassDef.type} has no single Map field")
        val activeField = instanceFields.singleOrNull { it.type == "Ljava/util/LinkedHashMap;" }
            ?: throw PatchException("${infosClassDef.type} has no single LinkedHashMap field")

        val infosClass = mutableClassDefBy(infosClassDef.type)
        val infosCtor = infosClass.methods.filter {
            it.isEntitlementInfosConstructor(entitlementInfoType)
        }.singleOrNull()
            ?: throw PatchException("could not resolve ${infosClassDef.type} constructor")
        val instructions = infosCtor.implementation!!.instructions.toList()
        val returnIndex = instructions.indexOfLast { it.opcode != Opcode.NOP }
        if (instructions.count { it.opcode == Opcode.RETURN_VOID } != 1 ||
            returnIndex < 0 || instructions[returnIndex].opcode != Opcode.RETURN_VOID
        ) {
            throw PatchException("unexpected ${infosClassDef.type} constructor return shape")
        }
        infosCtor.requireNoBranchTargetAt(returnIndex, "inject synthetic active entitlement")

        val allFieldRef = "${infosClassDef.type}->${allField.name}:${allField.type}"
        val activeFieldRef = "${infosClassDef.type}->${activeField.name}:${activeField.type}"
        infosCtor.addInstructionsChecked(
            returnIndex,
            """
                invoke-static {}, $entitlementInfoType->$SYNTHETIC_HELPER()$entitlementInfoType
                move-result-object v0
                iget-object v1, p0, $activeFieldRef
                const-string p2, "$SYNTHETIC_ENTITLEMENT_ID"
                invoke-interface {v1, p2, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                iget-object v1, p0, $allFieldRef
                invoke-static {v1, v0}, $entitlementInfoType->$WITH_ENTITLEMENT_HELPER(Ljava/util/Map;$entitlementInfoType)Ljava/util/Map;
                move-result-object v1
                iput-object v1, p0, $allFieldRef
            """.trimIndent(),
        )
    }
}

private fun Method.isEntitlementInfosConstructor(entitlementInfoType: String): Boolean {
    if (name != "<init>" || implementation == null) return false
    val params = parameterTypes.map { it.toString() }
    if (params.size != 2 || params[0] != "Ljava/util/Map;") return false
    return implementation!!.instructions.any { instruction ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == Opcode.IGET_BOOLEAN && field?.definingClass == entitlementInfoType
    }
}
