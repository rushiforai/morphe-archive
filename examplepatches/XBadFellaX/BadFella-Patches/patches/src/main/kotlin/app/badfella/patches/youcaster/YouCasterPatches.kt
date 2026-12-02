package app.badfella.patches.youcaster

import app.badfella.patches.util.commitAll
import app.badfella.patches.util.loadDexHandles
import app.badfella.patches.util.resolveUniqueClass
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

private val youcaster = Compatibility(
    name = "YouCaster",
    packageName = "com.plusw.youcaster",
    description = "Reviewed on 1.10.1 build 11001. Preserves native libraries.",
    apkFileType = ApkFileType.XAPK,
)

private fun replaceMethodBody(
    cls: ClassDef,
    target: Method,
    registerCount: Int,
    instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
): ClassDef {
    val updated = ImmutableMethod(
        target.definingClass,
        target.name,
        target.parameters,
        target.returnType,
        target.accessFlags,
        target.annotations,
        target.hiddenApiRestrictions,
        ImmutableMethodImplementation(registerCount, instructions, emptyList(), emptyList()),
    )
    val methods = cls.methods.map { if (it == target) updated else it }
    return ImmutableClassDef(
        cls.type,
        cls.accessFlags,
        cls.superclass,
        cls.interfaces,
        cls.sourceFile,
        cls.annotations,
        cls.fields,
        methods,
    )
}

@Suppress("unused")
val youcasterUnlockPro = resourcePatch(
    name = "YouCaster unlock Pro",
    description = "Unlocks Pro features and removes local play and livestream limits.",
) {
    compatibleWith(youcaster)

    execute {
        val dexes = loadDexHandles(this)
        val prefsType = "Lcom/plusw/youcaster/data/local/preferences/SubscriptionPreferences;"
        val (prefsHandle, prefsClass) = dexes.resolveUniqueClass(prefsType)
        val getStatus = prefsClass.methods.singleOrNull {
            it.name == "getSubscriptionStatus" && it.parameterTypes.isEmpty()
        } ?: error("Missing getSubscriptionStatus() on $prefsType")

        val statusType = getStatus.returnType.also {
            check(it.startsWith("L") && it.endsWith(";")) { "Unexpected status type: $it" }
        }
        val (statusHandle, statusClass) = dexes.resolveUniqueClass(statusType)

        val toStringMethod = statusClass.methods.singleOrNull {
            it.name == "toString" && it.parameterTypes.isEmpty()
        } ?: error("Missing toString() on $statusType")
        val hasStatusMarker = toStringMethod.implementation?.instructions?.any { insn ->
            ((insn as? ReferenceInstruction)?.reference as? StringReference)
                ?.string?.contains("SubscriptionStatus(tier=") == true
        } ?: false
        check(hasStatusMarker) { "Unexpected SubscriptionStatus layout on $statusType" }

        val initMethod = statusClass.methods.singleOrNull {
            it.name == "<init>" &&
                it.parameterTypes.size == 4 &&
                it.parameterTypes[1] == "Ljava/lang/Long;" &&
                it.parameterTypes[2] == "Z" &&
                it.parameterTypes[3] == "Z"
        } ?: error("Missing SubscriptionStatus constructor on $statusType")

        val tierType = initMethod.parameterTypes[0].toString()
        val (_, tierClass) = dexes.resolveUniqueClass(tierType)
        val valueOfMethod = tierClass.methods.singleOrNull {
            it.name == "valueOf" &&
                it.parameterTypes == listOf("Ljava/lang/String;") &&
                it.returnType == tierType
        } ?: error("Missing valueOf(String) on $tierType")

        val isProMethod = statusClass.methods.singleOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: error("Missing isPro() method on $statusType")

        val valueOfRef = ImmutableMethodReference(
            tierType,
            valueOfMethod.name,
            listOf("Ljava/lang/String;"),
            tierType,
        )
        val initRef = ImmutableMethodReference(
            statusType,
            "<init>",
            listOf(tierType, "Ljava/lang/Long;", "Z", "Z"),
            "V",
        )
        val getStatusInstructions = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("PRO")),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0, valueOfRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference(statusType)),
            ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
            ImmutableInstruction11n(Opcode.CONST_4, 3, 1),
            ImmutableInstruction35c(Opcode.INVOKE_DIRECT, 5, 1, 0, 2, 3, 3, initRef),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
        )
        val isProInstructions = listOf(
            ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
            ImmutableInstruction11x(Opcode.RETURN, 0),
        )

        prefsHandle.replaceClass(
            prefsClass,
            replaceMethodBody(prefsClass, getStatus, 5, getStatusInstructions),
        )
        statusHandle.replaceClass(
            statusClass,
            replaceMethodBody(statusClass, isProMethod, 2, isProInstructions),
        )
        dexes.commitAll()
    }
}
