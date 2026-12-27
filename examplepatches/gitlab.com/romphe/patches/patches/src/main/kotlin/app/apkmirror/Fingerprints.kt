package app.apkmirror

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val supportedSkus = setOf(
    "monthly_1",
    "monthly_2",
    "monthly_3",
    "yearly_1",
    "yearly_2",
    "yearly_3",
)

// 3.0.2 resolves subscriptions and coupons in one dedicated static method.
// Anchor on the six SKU strings in its owning class, the subscription
// constructor, the allowed-SKU list, and the coupon expiration clock instead
// of hardcoding obfuscated class or method names.
internal val entitlementResolverFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/util/List;", "Ljava/util/List;"),
    custom = { method, classDef ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val initializerStrings = classDef.methods
            .firstOrNull { it.name == "<clinit>" }
            ?.implementation?.instructions
            ?.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
            }
            .orEmpty()
        val references = instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference
        }
        val constructors = references.filterIsInstance<MethodReference>().filter {
            it.name == "<init>" &&
                it.parameterTypes == listOf("Ljava/lang/String;") &&
                it.returnType == "V"
        }
        method.returnType.startsWith("L") &&
            supportedSkus.all { it in initializerStrings } &&
            constructors.size == 1 &&
            references.filterIsInstance<FieldReference>().any {
                it.definingClass == classDef.type && it.type == "Ljava/util/List;"
            } &&
            references.filterIsInstance<MethodReference>().any {
                it.definingClass == "Lj$/time/LocalDate;" && it.name == "now"
            }
    },
)
