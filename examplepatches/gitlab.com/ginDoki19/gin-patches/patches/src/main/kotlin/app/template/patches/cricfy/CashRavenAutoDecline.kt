package app.template.patches.cricfy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val APP_TYPE = "Lcom/android/vending/App;"
private const val SPLASH_TYPE = "Lcom/android/vending/activities/Splash;"
private const val CASH_RAVEN_TYPE = "Lio/cashraven/sdk/CashRaven;"
private const val CR_SHARE_TYPE = "Luniffi/cr_android/CrShare;"
private const val CONSENT_RESULT_TYPE = "Lio/cashraven/sdk/CrConsentResult;"
private const val CONSENT_LISTENER_TYPE = "Lio/cashraven/sdk/CrConsentListener;"
private const val LISTENER_TYPE = "Lkx1;"
private const val LISTENER_SWITCH_TYPE = "Lo9;"
private const val SDK_SWITCH_TYPE = "Lio/cashraven/sdk/CashRaven\$WhenMappings;"
private const val DECLINE_MAPPER = "requestConsent\$lambda\$4\$lambda\$3\$lambda\$2"
private const val AUTO_DECLINE_DONE = "gin_cashraven_auto_decline_done"
private const val INSERTION_INDEX = 9
private const val PROLOGUE_INSTRUCTION_COUNT = 15

private val consentParameters = listOf(
    "Landroid/app/Activity;", "Z", "Ltz0;",
)
private val declineParameters = listOf(
    CASH_RAVEN_TYPE, CONSENT_LISTENER_TYPE, CONSENT_RESULT_TYPE,
)

private fun MutableMethod.body(): List<Instruction> =
    implementation?.instructions?.toList()
        ?: error("${definingClass}->${name} has no implementation")

private fun methodReference(instruction: Instruction): MethodReference? =
    (instruction as? ReferenceInstruction)?.reference as? MethodReference

private fun fieldReference(instruction: Instruction): FieldReference? =
    (instruction as? ReferenceInstruction)?.reference as? FieldReference

private fun typeReference(instruction: Instruction): TypeReference? =
    (instruction as? ReferenceInstruction)?.reference as? TypeReference

private fun registers(instruction: Instruction): List<Int> = instruction.registers()

private fun isConsentCall(reference: MethodReference?): Boolean =
    reference?.definingClass == APP_TYPE && reference.name == "f" &&
        reference.returnType == "V" &&
        reference.parameterTypes.map { it.toString() } == consentParameters

private fun checkCall(
    instructions: List<Instruction>,
    index: Int,
    opcode: Opcode,
    owner: String,
    name: String,
    returnType: String,
    parameters: List<String>,
) {
    val instruction = instructions[index]
    check(instruction.opcode == opcode) {
        "Expected $opcode at instruction $index, found ${instruction.opcode}"
    }
    val reference = methodReference(instruction)
    check(reference?.definingClass == owner && reference.name == name &&
        reference.returnType == returnType &&
        reference.parameterTypes.map { it.toString() } == parameters) {
        "Unexpected method reference at instruction $index: $reference"
    }
}

private fun checkField(
    instruction: Instruction,
    opcode: Opcode,
    owner: String,
    name: String,
    type: String,
) {
    check(instruction.opcode == opcode)
    val reference = fieldReference(instruction)
    check(reference?.definingClass == owner && reference.name == name && reference.type == type) {
        "Unexpected field reference: $reference"
    }
}

private fun oneRegister(instruction: Instruction): OneRegisterInstruction =
    instruction as? OneRegisterInstruction ?: error("Expected one-register instruction: $instruction")

private fun twoRegisters(instruction: Instruction, first: Int, second: Int) {
    val registers = instruction as? TwoRegisterInstruction
        ?: error("Expected two-register instruction: $instruction")
    check(registers.registerA == first && registers.registerB == second) {
        "Unexpected registers in $instruction"
    }
}

private fun threeRegisters(instruction: Instruction, first: Int, second: Int, third: Int) {
    val registers = instruction as? ThreeRegisterInstruction
        ?: error("Expected three-register instruction: $instruction")
    check(registers.registerA == first && registers.registerB == second && registers.registerC == third) {
        "Unexpected registers in $instruction"
    }
}

private fun checkLiteral(instruction: Instruction, register: Int, literal: Int) {
    check(instruction.opcode == Opcode.CONST_4)
    check(oneRegister(instruction).registerA == register)
    check((instruction as NarrowLiteralInstruction).narrowLiteral == literal) {
        "Unexpected literal in $instruction"
    }
}

private fun checkMappingTable(method: MutableMethod, switchField: String) {
    check(method.name == "<clinit>" && method.returnType == "V" && method.parameters.isEmpty())
    val xs = method.body()
    check(xs.size == 21) { "Unexpected consent switch-table size: ${xs.size}" }
    checkCall(
        xs, 0, Opcode.INVOKE_STATIC, CONSENT_RESULT_TYPE, "values",
        "[Lio/cashraven/sdk/CrConsentResult;", emptyList(),
    )
    checkField(xs[9], Opcode.SGET_OBJECT, CONSENT_RESULT_TYPE, "DECLINED", CONSENT_RESULT_TYPE)
    check(oneRegister(xs[9]).registerA == 1)
    checkCall(xs, 10, Opcode.INVOKE_VIRTUAL, "Ljava/lang/Enum;", "ordinal", "I", emptyList())
    check(registers(xs[10]) == listOf(1))
    check(xs[11].opcode == Opcode.MOVE_RESULT && oneRegister(xs[11]).registerA == 1)
    checkLiteral(xs[12], 2, 2)
    threeRegisters(xs[13], 2, 0, 1)
    check(xs[13].opcode == Opcode.APUT)
    checkField(xs[19], Opcode.SPUT_OBJECT, method.definingClass, switchField, "[I")
    check(oneRegister(xs[19]).registerA == 0)
}

private fun checkDeclineFlow(
    wrapper: MutableMethod,
    mapper: MutableMethod,
    switchTable: MutableMethod,
) {
    check(AccessFlags.PUBLIC.isSet(wrapper.accessFlags) && AccessFlags.STATIC.isSet(wrapper.accessFlags))
    check(AccessFlags.PRIVATE.isSet(mapper.accessFlags) && AccessFlags.STATIC.isSet(mapper.accessFlags))
    checkMappingTable(switchTable, "\$EnumSwitchMapping\$0")

    val wrapperXs = wrapper.body()
    check(wrapperXs.size == 3 && wrapper.implementation?.registerCount == 3)
    checkCall(
        wrapperXs, 0, Opcode.INVOKE_STATIC, CASH_RAVEN_TYPE, DECLINE_MAPPER,
        "Lrl3;", declineParameters,
    )
    check(registers(wrapperXs[0]) == listOf(0, 1, 2))
    check(wrapperXs[1].opcode == Opcode.MOVE_RESULT_OBJECT && oneRegister(wrapperXs[1]).registerA == 0)
    check(wrapperXs[2].opcode == Opcode.RETURN_OBJECT)

    check(mapper.implementation?.registerCount == 5)
    check(mapper.parameterRegister(0) == 2 && mapper.parameterRegister(1) == 3 &&
        mapper.parameterRegister(2) == 4)
    val xs = mapper.body()
    check(xs.size == 23) { "Unexpected CashRaven DECLINED mapper size: ${xs.size}" }
    checkCall(xs, 0, Opcode.INVOKE_VIRTUAL, "Ljava/lang/Object;", "getClass", "Ljava/lang/Class;", emptyList())
    check(registers(xs[0]) == listOf(4))
    checkField(xs[1], Opcode.SGET_OBJECT, SDK_SWITCH_TYPE, "\$EnumSwitchMapping\$0", "[I")
    checkCall(xs, 2, Opcode.INVOKE_VIRTUAL, "Ljava/lang/Enum;", "ordinal", "I", emptyList())
    check(registers(xs[2]) == listOf(4))
    check(xs[3].opcode == Opcode.MOVE_RESULT && oneRegister(xs[3]).registerA == 1)
    threeRegisters(xs[4], 0, 0, 1)
    check(xs[4].opcode == Opcode.AGET)
    checkLiteral(xs[5], 1, 1)
    twoRegisters(xs[6], 0, 1)
    check(mapper.implementation!!.branchTargetIndex(6) == 18) { "GRANTED branch no longer reaches optIn" }
    checkLiteral(xs[7], 1, 2)
    twoRegisters(xs[8], 0, 1)
    check(mapper.implementation!!.branchTargetIndex(8) == 15) { "DECLINED branch no longer reaches optOut" }
    checkField(xs[15], Opcode.IGET_OBJECT, CASH_RAVEN_TYPE, "inner", CR_SHARE_TYPE)
    check(registers(xs[15]) == listOf(2, 2))
    checkCall(xs, 16, Opcode.INVOKE_VIRTUAL, CR_SHARE_TYPE, "optOut", "V", emptyList())
    check(registers(xs[16]) == listOf(2))
    check(xs[17].opcode == Opcode.GOTO && mapper.implementation!!.branchTargetIndex(17) == 20)
    checkField(xs[18], Opcode.IGET_OBJECT, CASH_RAVEN_TYPE, "inner", CR_SHARE_TYPE)
    checkCall(xs, 19, Opcode.INVOKE_VIRTUAL, CR_SHARE_TYPE, "optIn", "V", emptyList())
    checkCall(
        xs, 20, Opcode.INVOKE_INTERFACE, CONSENT_LISTENER_TYPE, "onConsent", "V",
        listOf(CONSENT_RESULT_TYPE),
    )
    check(registers(xs[20]) == listOf(3, 4))
    checkField(xs[21], Opcode.SGET_OBJECT, "Lrl3;", "a", "Lrl3;")
    check(xs[22].opcode == Opcode.RETURN_OBJECT)
}

private fun checkListenerFlow(
    listener: MutableMethod,
    listenerSwitch: MutableMethod,
    constructor: MutableMethod,
    declineHandler: MutableMethod,
) {
    checkMappingTable(listenerSwitch, "a")
    check(AccessFlags.PUBLIC.isSet(constructor.accessFlags) &&
        AccessFlags.CONSTRUCTOR.isSet(constructor.accessFlags) &&
        AccessFlags.SYNTHETIC.isSet(constructor.accessFlags))
    check(constructor.implementation?.registerCount == 5)

    check(AccessFlags.PUBLIC.isSet(listener.accessFlags))
    check(listener.receiverRegister() == 4 && listener.parameterRegister(0) == 5)
    val xs = listener.body()
    check(xs.size == 37) { "Unexpected CashRaven listener size: ${xs.size}" }
    checkField(xs[7], Opcode.SGET_OBJECT, LISTENER_SWITCH_TYPE, "a", "[I")
    check(oneRegister(xs[7]).registerA == 2)
    checkCall(xs, 8, Opcode.INVOKE_VIRTUAL, "Ljava/lang/Enum;", "ordinal", "I", emptyList())
    check(registers(xs[8]) == listOf(5))
    check(xs[9].opcode == Opcode.MOVE_RESULT && oneRegister(xs[9]).registerA == 3)
    threeRegisters(xs[10], 2, 2, 3)
    check(xs[10].opcode == Opcode.AGET)
    checkLiteral(xs[11], 3, 1)
    twoRegisters(xs[12], 2, 3)
    check(listener.implementation!!.branchTargetIndex(12) == 28)
    checkLiteral(xs[13], 3, 2)
    twoRegisters(xs[14], 2, 3)
    check(listener.implementation!!.branchTargetIndex(14) == 26) { "DECLINED listener branch no longer reaches App.h" }
    checkCall(
        xs, 26, Opcode.INVOKE_VIRTUAL, APP_TYPE, "h", "V", listOf("Landroid/content/Context;"),
    )
    check(registers(xs[26]) == listOf(1, 0))
    checkCall(
        xs, 29, Opcode.INVOKE_VIRTUAL, APP_TYPE, "g", "V", listOf("Landroid/content/Context;"),
    )
    checkCall(
        xs, 30, Opcode.INVOKE_INTERFACE, "Ltz0;", "invoke", "Ljava/lang/Object;",
        listOf("Ljava/lang/Object;"),
    )

    val handlerXs = declineHandler.body()
    fun hasCall(owner: String, name: String): Boolean = handlerXs.any { instruction ->
        methodReference(instruction)?.let {
            it.definingClass == owner && it.name == name
        } == true
    }
    check(hasCall(CASH_RAVEN_TYPE, "optOut") &&
        hasCall("Lio/cashraven/sdk/CashRavenService\$Companion;", "stop")) {
        "App.h no longer contains the verified opt-out/service-stop path"
    }
}

private fun checkCallSiteFlag(method: MutableMethod, expected: Int) {
    val xs = method.body()
    val calls = xs.withIndex().filter { (_, instruction) -> isConsentCall(methodReference(instruction)) }
    check(calls.size == 1) { "Expected one App.f call in ${method.definingClass}->${method.name}" }
    val (index, instruction) = calls.single()
    check(index > 0 && instruction is FiveRegisterInstruction)
    val callRegisters = registers(instruction)
    check(callRegisters.size == 4)
    val previous = xs[index - 1]
    checkLiteral(previous, callRegisters[2], expected)
}

private fun BytecodePatchContext.requireExactConsentCallers() {
    val calls = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEach { instruction ->
                if (isConsentCall(methodReference(instruction))) calls += classDef.type to method.name
            }
        }
    }
    check(calls.size == 2 && calls.toSet() == setOf(SPLASH_TYPE to "b0", "Lan1;" to "onClick")) {
        "Expected exactly the verified Splash.b0 and Lan1.onClick App.f callers, found $calls"
    }
}

private fun checkStockAppFlow(method: MutableMethod) {
    check(method.definingClass == APP_TYPE && method.name == "f" && method.returnType == "V" &&
        method.parameters.map { it.type.toString() } == consentParameters)
    check(method.implementation?.registerCount == 7)
    check(method.receiverRegister() == 3 && method.parameterRegister(0) == 4 &&
        method.parameterRegister(1) == 5 && method.parameterRegister(2) == 6)
    val xs = method.body()
    check(xs.size == 35) { "Unexpected App.f instruction count: ${xs.size}" }
    checkCall(xs, 0, Opcode.INVOKE_VIRTUAL, APP_TYPE, "d", "Z", emptyList())
    check(xs[1].opcode == Opcode.MOVE_RESULT && oneRegister(xs[1]).registerA == 0)
    check(xs[2].opcode == Opcode.IF_NEZ && oneRegister(xs[2]).registerA == 0)
    checkCall(xs, 6, Opcode.INVOKE_VIRTUAL, APP_TYPE, "b", "Z", emptyList())
    check(xs[7].opcode == Opcode.MOVE_RESULT && oneRegister(xs[7]).registerA == 0)
    check(xs[8].opcode == Opcode.IF_EQZ && oneRegister(xs[8]).registerA == 0)
    check(xs[9].opcode == Opcode.IF_NEZ && oneRegister(xs[9]).registerA == 5)
    checkCall(xs, 10, Opcode.INVOKE_VIRTUAL, APP_TYPE, "c", CASH_RAVEN_TYPE, emptyList())
    check(xs[11].opcode == Opcode.MOVE_RESULT_OBJECT && oneRegister(xs[11]).registerA == 5)
    checkCall(
        xs, 12, Opcode.INVOKE_VIRTUAL, CASH_RAVEN_TYPE, "hasConsentDecision", "Z", emptyList(),
    )
    check(xs[13].opcode == Opcode.MOVE_RESULT && oneRegister(xs[13]).registerA == 5)
    checkLiteral(xs[20], 5, 1)
    checkCall(xs, 21, Opcode.INVOKE_VIRTUAL, APP_TYPE, "c", CASH_RAVEN_TYPE, emptyList())
    check(xs[22].opcode == Opcode.MOVE_RESULT_OBJECT && oneRegister(xs[22]).registerA == 0)
    check(xs[23].opcode == Opcode.NEW_INSTANCE && oneRegister(xs[23]).registerA == 1 &&
        typeReference(xs[23])?.type == LISTENER_TYPE)
    checkLiteral(xs[24], 2, 4)
    checkCall(
        xs, 25, Opcode.INVOKE_DIRECT, LISTENER_TYPE, "<init>", "V",
        listOf("I", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    )
    check(registers(xs[25]) == listOf(1, 2, 3, 4, 6))
    checkCall(
        xs, 26, Opcode.INVOKE_VIRTUAL, CASH_RAVEN_TYPE, "requestConsent", "V",
        listOf("Landroid/app/Activity;", "Z", CONSENT_LISTENER_TYPE),
    )
    check(xs[27].opcode == Opcode.RETURN_VOID)
}

private fun checkTryRegionsAfterInsert(
    oldRegions: List<Pair<Int, Int>>,
    after: MutableMethodImplementation,
    insertionAddress: Int,
    insertedUnits: Int,
) {
    val newRegions = after.tryBlocks.map { it.startCodeAddress to it.codeUnitCount }
    check(oldRegions.size == newRegions.size) { "CashRaven prologue changed the exception-region count" }
    oldRegions.zip(newRegions).forEachIndexed { index, (old, new) ->
        val (oldStart, oldCount) = old
        val oldEnd = oldStart + oldCount
        val expectedStart = if (oldStart >= insertionAddress) oldStart + insertedUnits else oldStart
        val expectedEnd = if (oldEnd > insertionAddress) oldEnd + insertedUnits else oldEnd
        check(new.first == expectedStart && new.first + new.second == expectedEnd) {
            "CashRaven exception region $index moved unexpectedly: $old -> $new"
        }
    }
}

private fun insertAutoDeclinePrologue(method: MutableMethod) {
    checkStockAppFlow(method)
    val beforeImplementation = method.implementation!!
    val before = beforeImplementation.instructions.toList()
    val oldBranches = before.indices.mapNotNull { index ->
        beforeImplementation.branchTargetIndex(index)?.let { index to it }
    }
    val oldTryRegions = beforeImplementation.tryBlocks.map { it.startCodeAddress to it.codeUnitCount }
    val insertionAddress = beforeImplementation.codeAddressAt(INSERTION_INDEX)
    val target = method.getInstruction(INSERTION_INDEX)

    // v0, v1 and v2 are dead at this point and are overwritten before their next stock use.
    // p2 is overwritten only on the auto-decline path, which returns immediately afterwards.
    val prologue = """
        instance-of v0, p1, Lcom/android/vending/activities/Splash;
        if-eqz v0, :$AUTO_DECLINE_DONE
        if-nez p2, :$AUTO_DECLINE_DONE
        invoke-virtual {p0}, Lcom/android/vending/App;->c()Lio/cashraven/sdk/CashRaven;
        move-result-object v1
        invoke-virtual {v1}, Lio/cashraven/sdk/CashRaven;->hasConsentDecision()Z
        move-result v0
        if-nez v0, :$AUTO_DECLINE_DONE
        new-instance v2, Lkx1;
        const/4 v0, 0x4
        invoke-direct {v2, v0, p0, p1, p3}, Lkx1;-><init>(ILjava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
        sget-object p2, Lio/cashraven/sdk/CrConsentResult;->DECLINED:Lio/cashraven/sdk/CrConsentResult;
        invoke-static {v1, v2, p2}, Lio/cashraven/sdk/CashRaven;->a(Lio/cashraven/sdk/CashRaven;Lio/cashraven/sdk/CrConsentListener;Lio/cashraven/sdk/CrConsentResult;)Lrl3;
        move-result-object p2
        return-void
    """.trimIndent()

    method.addInstructionsWithLabels(
        INSERTION_INDEX,
        prologue,
        ExternalLabel(AUTO_DECLINE_DONE, target),
    )

    val afterImplementation = method.implementation!!
    val after = afterImplementation.instructions.toList()
    check(afterImplementation.registerCount == 7)
    check(after.size == before.size + PROLOGUE_INSTRUCTION_COUNT) {
        "Unexpected prologue size: ${after.size - before.size} instructions"
    }
    val rejoinedIndex = INSERTION_INDEX + PROLOGUE_INSTRUCTION_COUNT
    check(after[rejoinedIndex].opcode == Opcode.IF_NEZ && oneRegister(after[rejoinedIndex]).registerA == 5)
    check(after[INSERTION_INDEX + 14].opcode == Opcode.RETURN_VOID)
    checkCall(
        after, INSERTION_INDEX + 12, Opcode.INVOKE_STATIC, CASH_RAVEN_TYPE, "a", "Lrl3;",
        declineParameters,
    )
    listOf(1, 2, 7).forEach { prologueIndex ->
        check(afterImplementation.branchTargetIndex(INSERTION_INDEX + prologueIndex) == rejoinedIndex) {
            "Auto-decline skip branch $prologueIndex does not rejoin the stock method"
        }
    }

    // Every pre-existing branch must retain its original target, shifted by the insertion.
    oldBranches.forEach { (oldIndex, oldTarget) ->
        val newIndex = oldIndex + if (oldIndex >= INSERTION_INDEX) PROLOGUE_INSTRUCTION_COUNT else 0
        val newTarget = oldTarget + if (oldTarget >= INSERTION_INDEX) PROLOGUE_INSTRUCTION_COUNT else 0
        check(afterImplementation.branchTargetIndex(newIndex) == newTarget) {
            "Original branch $oldIndex -> $oldTarget became $newIndex -> " +
                afterImplementation.branchTargetIndex(newIndex)
        }
    }
    before.indices.forEach { oldIndex ->
        val newIndex = oldIndex + if (oldIndex >= INSERTION_INDEX) PROLOGUE_INSTRUCTION_COUNT else 0
        check(after[newIndex].opcode == before[oldIndex].opcode) {
            "Original instruction $oldIndex changed opcode during prologue insertion"
        }
        check(methodReference(after[newIndex])?.toString() == methodReference(before[oldIndex])?.toString()) {
            "Original instruction $oldIndex changed reference during prologue insertion"
        }
    }

    val insertedUnits = after.subList(INSERTION_INDEX, rejoinedIndex).sumOf { it.codeUnits }
    checkTryRegionsAfterInsert(oldTryRegions, afterImplementation, insertionAddress, insertedUnits)
    after.forEachIndexed { index, instruction ->
        val targetIndex = (instruction as? BuilderOffsetInstruction)?.target?.location?.index
        check(targetIndex == null || targetIndex in after.indices) {
            "Out-of-range branch at instruction $index"
        }
    }
    after.subList(INSERTION_INDEX, rejoinedIndex).forEach { instruction ->
        registers(instruction).forEach { register ->
            check(register in 0 until afterImplementation.registerCount) {
                "Prologue uses out-of-range register $register"
            }
        }
    }
    check(oldTryRegions.size == beforeImplementation.tryBlocks.size)
}

/** Install the optional startup-only decline path after all stock 7.6 anchors have been verified. */
internal fun BytecodePatchContext.installCashRavenAutoDecline() {
    requireExactConsentCallers()

    check(SplashConsentStartupFingerprint.matchOrNull() != null) {
        "Could not locate the verified Splash.b0 consent caller."
    }
    check(MainActivityConsentMenuFingerprint.matchOrNull() != null) {
        "Could not locate the verified Lan1.onClick consent caller."
    }
    checkCallSiteFlag(SplashConsentStartupFingerprint.repairedMethod, 0)
    checkCallSiteFlag(MainActivityConsentMenuFingerprint.repairedMethod, 1)

    check(AppConsentFlowFingerprint.matchOrNull() != null) {
        "Could not locate the verified App.f consent flow."
    }
    check(CashRavenDeclineWrapperFingerprint.matchOrNull() != null) {
        "Could not locate the public CashRaven DECLINED wrapper."
    }
    check(CashRavenDeclineMapperFingerprint.matchOrNull() != null) {
        "Could not locate the private CashRaven DECLINED mapper."
    }
    check(CashRavenSwitchTableFingerprint.matchOrNull() != null) {
        "Could not locate the CashRaven consent switch table."
    }
    check(CashRavenListenerSwitchTableFingerprint.matchOrNull() != null) {
        "Could not locate the listener consent switch table."
    }
    check(CashRavenListenerFingerprint.matchOrNull() != null) {
        "Could not locate the app consent listener."
    }
    check(CashRavenListenerConstructorFingerprint.matchOrNull() != null) {
        "Could not locate the app consent listener constructor."
    }
    check(AppConsentDeclineHandlerFingerprint.matchOrNull() != null) {
        "Could not locate the app consent decline handler."
    }
    check(classDefBy(LISTENER_TYPE).interfaces.any { it.toString() == CONSENT_LISTENER_TYPE }) {
        "The verified listener does not implement CrConsentListener."
    }

    val appFlow = AppConsentFlowFingerprint.repairedMethod
    checkDeclineFlow(
        CashRavenDeclineWrapperFingerprint.repairedMethod,
        CashRavenDeclineMapperFingerprint.repairedMethod,
        CashRavenSwitchTableFingerprint.repairedMethod,
    )
    checkListenerFlow(
        CashRavenListenerFingerprint.repairedMethod,
        CashRavenListenerSwitchTableFingerprint.repairedMethod,
        CashRavenListenerConstructorFingerprint.repairedMethod,
        AppConsentDeclineHandlerFingerprint.repairedMethod,
    )
    insertAutoDeclinePrologue(appFlow)
}
