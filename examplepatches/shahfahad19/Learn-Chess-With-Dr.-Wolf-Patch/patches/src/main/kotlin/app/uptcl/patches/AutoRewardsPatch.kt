package patches.uptcl

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ENTRY_POINT = "Lapp/proxma/uptcl/EntryPoint;"
private const val AUTO_CLAIM = "Lapp/proxma/uptcl/AutoClaim;"
private const val ACTIVITY = "Landroid/app/Activity;"

@Suppress("unused")
private val autoRewardsPatch = bytecodePatch(
    name = "Auto-claim daily rewards & spin wheel",
    description = "Automatically claims Daily Rewards and Spin the Wheel once a day on app open " +
        "or when mobile data/network connects, retrying on subsequent app opens until claimed.",
    default = false
) {
    compatibleWith(COMPATIBILITY_UPTCL)
    extendWith("extensions/extension.mpe")

    execute {
        val onCreate = userActivityOnCreateFingerprint.method
        val impl = onCreate.implementation
            ?: throw PatchException("UserActivity.onCreate has no implementation")
        val onCreateInsns = impl.instructions.toList()
        val anySuperCall = onCreateInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_SUPER &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onCreate"
        }
        val insertIndex = if (anySuperCall >= 0) {
            (anySuperCall + 1).coerceAtMost(onCreateInsns.size)
        } else {
            0
        }
        onCreate.addInstructions(
            insertIndex,
            """
                move-object/from16 v0, p0
                invoke-static {v0}, $ENTRY_POINT->onActivityCreate($ACTIVITY)V
            """.trimIndent(),
        )

        val dailyRewardsVm = mutableClassDefBy(DAILY_REWARDS_VIEW_MODEL)
        val listCoroutineClass = dailyRewardsListCoroutineFingerprint.method.definingClass.removeSuffix(";")
        val claimCoroutineClass = dailyRewardsClaimCoroutineFingerprint.method.definingClass.removeSuffix(";")

        val dailyInit = dailyRewardsVm.methods.single { it.name == "<init>" && it.parameterTypes.isEmpty() }
        val dailyInitReturn = dailyInit.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        dailyInit.addInstructions(
            dailyInitReturn,
            "invoke-static {p0}, $AUTO_CLAIM->onDailyViewModelCreated(Ljava/lang/Object;)V",
        )

        val listCollectorClass = mutableClassDefBy("$listCoroutineClass\$invoke;")
        val listEmit = listCollectorClass.methods.single {
            it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes.firstOrNull()?.toString() == "Lwork/space/superapp/config/constants/BaseResult;"
        }
        val listReturnIdx = listEmit.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val listVmField = listCollectorClass.fields.single { it.type == DAILY_REWARDS_VIEW_MODEL }
        listEmit.addInstructions(
            listReturnIdx,
            """
                iget-object v0, p0, ${listCollectorClass.type}->${listVmField.name}:$DAILY_REWARDS_VIEW_MODEL
                invoke-static {v0}, $AUTO_CLAIM->onDailyListUpdated(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        val claimCollectorClass = mutableClassDefBy("$claimCoroutineClass\$DateRangePickerKtExternalSyntheticLambda2;")
        val claimEmit = claimCollectorClass.methods.single {
            it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes.firstOrNull()?.toString() == "Lwork/space/superapp/config/constants/BaseResult;"
        }
        val claimReturnIdx = claimEmit.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val claimVmField = claimCollectorClass.fields.single { it.type == DAILY_REWARDS_VIEW_MODEL }
        claimEmit.addInstructions(
            claimReturnIdx,
            """
                iget-object v0, p0, ${claimCollectorClass.type}->${claimVmField.name}:$DAILY_REWARDS_VIEW_MODEL
                invoke-static {v0}, $AUTO_CLAIM->onDailyClaimFinished(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        val spinWheelVm = mutableClassDefBy(SPIN_WHEEL_VIEW_MODEL)
        val spinInit = spinWheelVm.methods.single { it.name == "<init>" && it.parameterTypes.isEmpty() }
        val spinInitReturn = spinInit.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        spinInit.addInstructions(
            spinInitReturn,
            "invoke-static {p0}, $AUTO_CLAIM->onSpinViewModelCreated(Ljava/lang/Object;)V",
        )

        val spinLoadClass = spinWheelLoadCoroutineFingerprint.method.definingClass.removeSuffix(";")
        val spinLoadCollectorClass = mutableClassDefBy("$spinLoadClass\$DateRangePickerKtExternalSyntheticLambda3;")
        val spinLoadEmit = spinLoadCollectorClass.methods.single {
            it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes.firstOrNull()?.toString() == "Lwork/space/superapp/config/constants/BaseResult;"
        }
        val spinLoadReturnIdx = spinLoadEmit.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val spinVmField = spinLoadCollectorClass.fields.single { it.type == SPIN_WHEEL_VIEW_MODEL }
        spinLoadEmit.addInstructions(
            spinLoadReturnIdx,
            """
                iget-object v0, p0, ${spinLoadCollectorClass.type}->${spinVmField.name}:$SPIN_WHEEL_VIEW_MODEL
                invoke-static {v0}, $AUTO_CLAIM->onSpinWheelLoaded(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        val spinResponseHandler = spinWheelResponseHandlerFingerprint.method
        val spinRespReturnIdx = spinResponseHandler.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        spinResponseHandler.addInstructions(
            spinRespReturnIdx,
            "invoke-static {p0}, $AUTO_CLAIM->onSpinResponseHandled(Ljava/lang/Object;)V",
        )
    }
}
