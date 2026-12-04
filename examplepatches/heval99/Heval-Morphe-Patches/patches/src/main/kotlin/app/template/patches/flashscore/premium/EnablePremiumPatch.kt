package app.template.patches.flashscore.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FLASHSCORE
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SUBSCRIPTION_KEY = "HAS_ACTIVE_SUBSCRIPTION"

/**
 * The static field holding enum constant [name] of [enumType]: R8 builds this enum with a direct
 * `Enum.<init>(String, int)` call, so the shared scan (which expects the enum's own constructor) does
 * not apply. Follows `new-instance vI, enum` ... `const-string vN, name` ... `sput-object vI, enum.field`.
 */
internal fun subscriptionKeyField(enumType: String, insns: List<Instruction>, name: String = SUBSCRIPTION_KEY): FieldReference? {
    val nameIndex = insns.indexOfFirst {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as StringReference).string == name
    }
    if (nameIndex < 0) return null
    val created = (nameIndex - 1 downTo 0).firstOrNull {
        insns[it].opcode == Opcode.NEW_INSTANCE && ((insns[it] as ReferenceInstruction).reference as TypeReference).type == enumType
    } ?: return null
    val instance = (insns[created] as OneRegisterInstruction).registerA
    for (i in nameIndex + 1 until insns.size) {
        val insn = insns[i]
        if (insn.opcode != Opcode.SPUT_OBJECT) continue
        if ((insn as OneRegisterInstruction).registerA != instance) continue
        val field = (insn as ReferenceInstruction).reference as FieldReference
        if (field.definingClass == enumType && field.type == enumType) return field
    }
    return null
}

// Flashscore Plus is a client-side flag: the app stores the Play purchase check's result under the
// DataStore key HAS_ACTIVE_SUBSCRIPTION, and the ads gate, the offers and the paywall read it back.
// The writer is the only suspend (Z, Continuation)Object method that loads that key constant; the
// readers use another DataStore call. Forcing its Z argument to true makes every write store true,
// including the copy kept in its continuation and the one handed to the analytics user property.
@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Makes the app treat you as a Flashscore Plus subscriber.",
) {
    compatibleWith(COMPATIBILITY_FLASHSCORE)

    execute {
        val keyEnum = SubscriptionKeyEnumFingerprint.classDef
        val clinit = SubscriptionKeyEnumFingerprint.method.implementation?.instructions?.toList()
            ?: throw PatchException("${keyEnum.type}.<clinit> has no body")
        val key = subscriptionKeyField(keyEnum.type, clinit)
            ?: throw PatchException("${keyEnum.type} has no static field for $SUBSCRIPTION_KEY")

        fun Method.writes(): Boolean =
            returnType == "Ljava/lang/Object;" && parameterTypes.size == 2 &&
                parameterTypes[0].toString() == "Z" && !AccessFlags.STATIC.isSet(accessFlags) &&
                implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    insn.opcode == Opcode.SGET_OBJECT && ref?.definingClass == key.definingClass &&
                        ref.name == key.name && ref.type == key.type
                } == true

        val writers = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            classDef.methods.filter { it.writes() }.forEach { writers += classDef.type to it }
        }
        val (type, writer) = writers.singleOrNull()
            ?: throw PatchException("Enable Premium: expected one $SUBSCRIPTION_KEY writer, found ${writers.size}: ${writers.map { "${it.first}.${it.second.name}" }}")

        // p1 is the Z argument (p0 = this, p2 = the continuation). On a resumed call the stock body
        // reads the flag back from the continuation, which the first call filled with true.
        mutableClassDefBy(type).methods.single {
            it.name == writer.name && it.parameterTypes == writer.parameterTypes && it.returnType == writer.returnType
        }.addInstructionsChecked(0, "const/4 p1, 0x1")
    }
}
